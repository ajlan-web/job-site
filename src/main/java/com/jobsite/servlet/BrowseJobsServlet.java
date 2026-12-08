package com.jobsite.servlet;

import com.jobsite.dao.JobDAO;
import com.jobsite.model.Job;
import com.jobsite.model.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;

@WebServlet("/student/jobs")
public class BrowseJobsServlet extends HttpServlet {
    private final JobDAO dao = new JobDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User u = (User) req.getSession().getAttribute("user");

        String q = t(req, "q");
        String type = t(req, "type");
        String location = t(req, "location");
        String sort = t(req, "sort");
        boolean includeExpired = "1".equals(req.getParameter("expired"));
        int minSalary = 0;
        try { minSalary = Math.max(0, Integer.parseInt(t(req, "minSalary"))); }
        catch (NumberFormatException e) { /* empty or bad value = no salary filter */ }
        if (!type.equals("INTERNSHIP") && !type.equals("FULL_TIME") && !type.equals("PART_TIME")) type = "";

        try {
            List<Job> jobs = dao.browse(u.getId(), u.getSkills(), q, type, location, minSalary, includeExpired);
            if ("match".equals(sort)) jobs.sort(Comparator.comparingInt(Job::getMatchPercent).reversed());
            else if ("salary".equals(sort)) jobs.sort(Comparator.comparingInt(Job::getSalaryMax).reversed());
            // default = newest first (already ordered by the query)
            req.setAttribute("jobs", jobs);
        } catch (Exception e) {
            throw new ServletException(e);
        }
        req.setAttribute("q", q);
        req.setAttribute("type", type);
        req.setAttribute("location", location);
        req.setAttribute("minSalary", minSalary > 0 ? String.valueOf(minSalary) : "");
        req.setAttribute("sort", sort);
        req.setAttribute("includeExpired", includeExpired);
        req.getRequestDispatcher("/WEB-INF/views/browse-jobs.jsp").forward(req, resp);
    }

    private static String t(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
}
