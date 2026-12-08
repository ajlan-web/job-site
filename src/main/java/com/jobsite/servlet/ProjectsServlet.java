package com.jobsite.servlet;

import com.jobsite.dao.ProjectDAO;
import com.jobsite.model.Project;
import com.jobsite.model.User;
import com.jobsite.util.SkillCatalog;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

/** Project Showcase (students). URL is under /student/* so only students can open it. */
@WebServlet("/student/projects")
public class ProjectsServlet extends HttpServlet {
    private static final int MAX_PROJECTS = 10;
    private final ProjectDAO dao = new ProjectDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        show(req, resp, SkillCatalog.selectedMap(Collections.<String>emptyList()));
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, java.util.Map<String, Boolean> selected)
            throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            req.setAttribute("projects", dao.byUser(u.getId()));
        } catch (Exception e) {
            throw new ServletException(e);
        }
        req.setAttribute("catalog", SkillCatalog.SKILLS);
        req.setAttribute("selectedMap", selected);
        req.getRequestDispatcher("/WEB-INF/views/projects.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User u = (User) req.getSession().getAttribute("user");
        try {
            if ("delete".equals(req.getParameter("action"))) {
                dao.delete(Integer.parseInt(req.getParameter("id")), u.getId());
                resp.sendRedirect(req.getContextPath() + "/student/projects");
                return;
            }
            String title = t(req, "title");
            String desc = t(req, "description");
            String link = t(req, "link");
            List<String> tech = SkillCatalog.pick(req.getParameterValues("skill"));

            String error = null;
            if (title.isEmpty() || desc.isEmpty()) error = "Title and description are required.";
            else if (title.length() > 100) error = "Title is too long (max 100 characters).";
            else if (desc.length() > 600) error = "Description is too long (max 600 characters).";
            else if (tech.isEmpty()) error = "Pick at least one technology you used.";
            else if (tech.size() > 8) error = "Pick at most 8 technologies.";
            else if (!link.isEmpty() && !link.matches("(?i)^https?://[^\\s]{3,280}$"))
                error = "Link must start with http:// or https:// (for example your GitHub link).";
            else if (dao.byUser(u.getId()).size() >= MAX_PROJECTS) error = "You can add up to " + MAX_PROJECTS + " projects.";

            if (error != null) {
                req.setAttribute("error", error);
                req.setAttribute("fTitle", title);
                req.setAttribute("fDesc", desc);
                req.setAttribute("fLink", link);
                show(req, resp, SkillCatalog.selectedMap(tech));
                return;
            }
            Project p = new Project();
            p.setUserId(u.getId());
            p.setTitle(title);
            p.setDescription(desc);
            p.setTechTags(String.join(", ", tech));
            p.setLink(link.isEmpty() ? null : link);
            dao.create(p);
            resp.sendRedirect(req.getContextPath() + "/student/projects?added=1");
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/student/projects");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private static String t(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
}
