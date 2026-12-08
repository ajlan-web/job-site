package com.jobsite.servlet;

import com.jobsite.dao.UserDAO;
import com.jobsite.model.User;
import com.jobsite.util.PasswordUtil;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private final UserDAO dao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String name = trim(req.getParameter("name"));
        String email = trim(req.getParameter("email")).toLowerCase();
        String password = req.getParameter("password");
        String role = trim(req.getParameter("role"));
        String company = trim(req.getParameter("companyName"));

        String error = null;
        if (name.isEmpty() || email.isEmpty() || password == null || password.isEmpty()) error = "Please fill all required fields.";
        else if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) error = "Enter a valid email address.";
        else if (password.length() < 8) error = "Password must be at least 8 characters.";
        else if (!password.matches(".*[A-Za-z].*") || !password.matches(".*[0-9].*")) error = "Password needs at least one letter and one number.";
        else if (name.length() > 100 || email.length() > 150 || company.length() > 150) error = "Some fields are too long.";
        else if (!role.equals("STUDENT") && !role.equals("EMPLOYER")) error = "Select a role.";
        else if (role.equals("EMPLOYER") && company.isEmpty()) error = "Company name is required for employers.";

        try {
            if (error == null && dao.emailExists(email)) error = "This email is already registered.";
            if (error != null) {
                req.setAttribute("error", error);
                req.setAttribute("name", name);
                req.setAttribute("email", email);
                req.setAttribute("role", role);
                req.setAttribute("companyName", company);
                req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
                return;
            }
            User u = new User();
            u.setName(name);
            u.setEmail(email);
            u.setRole(role);
            u.setCompanyName(role.equals("EMPLOYER") ? company : null);
            String salt = PasswordUtil.newSalt();
            u.setSalt(salt);
            u.setPasswordHash(PasswordUtil.hash(password, salt));
            int id = dao.create(u);
            // log the new user in straight away and open the profile wizard
            HttpSession old = req.getSession(false);
            if (old != null) old.invalidate();
            req.getSession(true).setAttribute("user", dao.findById(id));
            resp.sendRedirect(req.getContextPath() + "/welcome");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private static String trim(String s) { return s == null ? "" : s.trim(); }
}
