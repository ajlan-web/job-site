package com.jobsite.servlet;

import com.jobsite.dao.JobDAO;
import com.jobsite.model.Job;
import com.jobsite.model.User;
import com.jobsite.util.SkillCatalog;
import com.jobsite.util.SkillUtil;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;

@WebServlet("/employer/post-job")
public class PostJobServlet extends HttpServlet {
    private final JobDAO dao = new JobDAO();
    private static final int MAX_SKILLS = 10;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<String, Object> fv = new HashMap<>();
        List<String> chosen = Collections.<String>emptyList();
        if (req.getParameter("id") != null) {
            // edit mode: fill the form with the saved job
            try {
                User u = (User) req.getSession().getAttribute("user");
                Job j = dao.findOwned(Integer.parseInt(req.getParameter("id")), u.getId());
                if (j == null) { resp.sendRedirect(req.getContextPath() + "/employer/jobs"); return; }
                fv.put("id", j.getId());
                fv.put("titleChoice", SkillCatalog.isRole(j.getTitle()) ? j.getTitle() : "OTHER");
                fv.put("customTitle", SkillCatalog.isRole(j.getTitle()) ? "" : j.getTitle());
                fv.put("jobType", j.getJobType());
                fv.put("location", j.getLocation());
                fv.put("salaryMin", j.getSalaryMin());
                fv.put("salaryMax", j.getSalaryMax());
                fv.put("lastDate", j.getLastDate());
                fv.put("description", j.getDescription());
                chosen = SkillUtil.split(j.getRequiredSkills());
                req.setAttribute("editing", true);
            } catch (NumberFormatException e) {
                resp.sendRedirect(req.getContextPath() + "/employer/jobs");
                return;
            } catch (Exception e) {
                throw new ServletException(e);
            }
        }
        req.setAttribute("fv", fv);
        prepare(req, chosen);
        req.getRequestDispatcher("/WEB-INF/views/post-job.jsp").forward(req, resp);
    }

    /** Lists shown in the form (job roles dropdown + skill checkboxes). */
    private void prepare(HttpServletRequest req, List<String> chosenSkills) {
        req.setAttribute("roles", SkillCatalog.ROLES);
        req.setAttribute("catalog", SkillCatalog.SKILLS);
        req.setAttribute("selectedMap", SkillCatalog.selectedMap(chosenSkills));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User u = (User) req.getSession().getAttribute("user");

        String titleChoice = t(req, "titleChoice");
        String customTitle = t(req, "customTitle");
        String title = "OTHER".equals(titleChoice) ? customTitle : titleChoice;
        String description = t(req, "description");
        String type = t(req, "jobType");
        String location = t(req, "location");
        List<String> skillList = SkillCatalog.pick(req.getParameterValues("skill"));
        String skills = String.join(", ", skillList);
        String minS = t(req, "salaryMin");
        String maxS = t(req, "salaryMax");
        String lastS = t(req, "lastDate");

        String error = null;
        int min = 0, max = 0;
        LocalDate last = null;

        if (title.isEmpty()) {
            error = "Select a job role (or choose Other and type the title).";
        } else if (!"OTHER".equals(titleChoice) && !SkillCatalog.isRole(title)) {
            error = "Select a job role from the list.";
        } else if (title.length() > 150) {
            error = "Job title is too long.";
        } else if (description.isEmpty() || location.isEmpty() || minS.isEmpty() || maxS.isEmpty() || lastS.isEmpty()) {
            error = "Please fill all the fields. Salary / stipend is mandatory.";
        } else if (skillList.isEmpty()) {
            error = "Select at least one required skill.";
        } else if (skillList.size() > MAX_SKILLS) {
            error = "Select at most " + MAX_SKILLS + " skills, only the most important ones.";
        } else if (!type.equals("INTERNSHIP") && !type.equals("FULL_TIME") && !type.equals("PART_TIME")) {
            error = "Select a job type.";
        } else {
            try {
                min = Integer.parseInt(minS);
                max = Integer.parseInt(maxS);
            } catch (NumberFormatException e) {
                error = "Enter salary as plain numbers (for example 15000).";
            }
            if (error == null && (min <= 0 || max <= 0)) error = "Salary must be greater than 0.";
            if (error == null && max < min) error = "Maximum salary cannot be less than minimum salary.";
            if (error == null) {
                try {
                    last = LocalDate.parse(lastS);
                    if (last.isBefore(LocalDate.now())) error = "Last date cannot be in the past.";
                } catch (DateTimeParseException e) {
                    error = "Enter a valid last date.";
                }
            }
        }

        int editId = 0;
        try { if (!t(req, "id").isEmpty()) editId = Integer.parseInt(t(req, "id")); }
        catch (NumberFormatException e) { error = "Invalid job."; }

        if (error != null) {
            Map<String, Object> fv = new HashMap<>();
            for (String k : new String[]{"id", "titleChoice", "customTitle", "jobType", "location", "salaryMin", "salaryMax", "lastDate", "description"})
                fv.put(k, t(req, k));
            req.setAttribute("fv", fv);
            req.setAttribute("editing", editId > 0);
            req.setAttribute("error", error);
            prepare(req, skillList);
            req.getRequestDispatcher("/WEB-INF/views/post-job.jsp").forward(req, resp);
            return;
        }

        try {
            Job j = new Job();
            j.setEmployerId(u.getId());
            j.setTitle(title);
            j.setDescription(description);
            j.setJobType(type);
            j.setLocation(location);
            j.setSalaryMin(min);
            j.setSalaryMax(max);
            j.setRequiredSkills(skills);
            j.setLastDate(Date.valueOf(last));
            if (editId > 0) {
                j.setId(editId);
                dao.update(j);   // only changes the job if it belongs to this employer
                resp.sendRedirect(req.getContextPath() + "/employer/jobs?updated=1");
            } else {
                dao.create(j);
                resp.sendRedirect(req.getContextPath() + "/employer/jobs?posted=1");
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private static String t(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
}
