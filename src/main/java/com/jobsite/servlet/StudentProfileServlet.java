package com.jobsite.servlet;

import com.jobsite.dao.UserDAO;
import com.jobsite.model.User;
import com.jobsite.util.SkillCatalog;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/student/profile")
public class StudentProfileServlet extends HttpServlet {
    private final UserDAO dao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        show(req, resp, SkillCatalog.selectedMap(((User) req.getSession().getAttribute("user")).getSkills()));
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, java.util.Map<String, Boolean> selected)
            throws ServletException, IOException {
        req.setAttribute("catalog", SkillCatalog.SKILLS);
        req.setAttribute("selectedMap", selected);
        req.getRequestDispatcher("/WEB-INF/views/student-profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User u = (User) req.getSession().getAttribute("user");
        String name = t(req, "name");
        java.util.List<String> skillList = SkillCatalog.pick(req.getParameterValues("skill"));
        String skills = String.join(", ", skillList);
        String phone = t(req, "phone");

        String error = null;
        if (name.isEmpty()) error = "Name cannot be empty.";
        else if (name.length() > 100) error = "Name is too long (max 100 characters).";
        else if (skillList.size() > 20) error = "Select at most 20 skills.";
        else if (!phone.isEmpty() && !phone.matches("^\\+?[0-9 \\-]{10,15}$"))
            error = "Enter a valid phone number (10 to 15 digits).";

        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("formName", name);
            req.setAttribute("formPhone", phone);
            show(req, resp, SkillCatalog.selectedMap(skillList));
            return;
        }
        try {
            dao.updateProfile(u.getId(), name, skills.isEmpty() ? null : skills, phone.isEmpty() ? null : phone);
            // keep the logged-in user object in sync
            u.setName(name);
            u.setSkills(skills.isEmpty() ? null : skills);
            u.setPhone(phone.isEmpty() ? null : phone);
            resp.sendRedirect(req.getContextPath() + "/student/profile?saved=1");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private static String t(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
}
