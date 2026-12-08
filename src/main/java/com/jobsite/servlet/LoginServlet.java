package com.jobsite.servlet;

import com.jobsite.dao.UserDAO;
import com.jobsite.model.User;
import com.jobsite.util.PasswordUtil;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final UserDAO dao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email") == null ? "" : req.getParameter("email").trim().toLowerCase();
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");
        try {
            User u = dao.findByEmail(email);
            if (u == null || !PasswordUtil.verify(password, u.getSalt(), u.getPasswordHash())) {
                req.setAttribute("error", "Invalid email or password.");
                req.setAttribute("email", email);
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }
            if (PasswordUtil.needsUpgrade(u.getPasswordHash())) {
                // old v4 account: re-save the password with the stronger PBKDF2 hash
                String salt = PasswordUtil.newSalt();
                dao.updatePassword(u.getId(), PasswordUtil.hash(password, salt), salt);
            }
            u.setPasswordHash(null);   // never keep password data in the session
            u.setSalt(null);
            HttpSession old = req.getSession(false);
            if (old != null) old.invalidate();
            req.getSession(true).setAttribute("user", u);
            resp.sendRedirect(req.getContextPath() + (u.isProfileDone() ? "/dashboard" : "/welcome"));
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
