package com.jobsite.servlet;

import com.jobsite.dao.UserDAO;
import com.jobsite.model.User;
import com.jobsite.util.Web;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/** Quick language switch (the "EN / हि" button): /lang?l=hi&back=/feed */
@WebServlet("/lang")
public class LangServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String lang = "hi".equals(req.getParameter("l")) ? "hi" : "en";
        Cookie c = new Cookie("lang", lang);
        c.setPath("/");
        c.setMaxAge(60 * 60 * 24 * 365);
        c.setHttpOnly(true);
        resp.addCookie(c);
        HttpSession s = req.getSession(false);
        User u = s == null ? null : (User) s.getAttribute("user");
        if (u != null) {
            try {
                new UserDAO().saveLanguage(u.getId(), lang);
                u.setLang(lang);
            } catch (Exception e) { throw new ServletException(e); }
        }
        resp.sendRedirect(req.getContextPath() + Web.safeBack(req.getParameter("back"), "/"));
    }
}
