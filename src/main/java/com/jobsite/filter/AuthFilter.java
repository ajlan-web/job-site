package com.jobsite.filter;

import com.jobsite.model.User;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;
import java.io.IOException;

// Login required for these URLs. /employer/* only for employers, /student/* only for students.
@WebFilter(urlPatterns = {"/dashboard", "/feed", "/profile", "/people", "/settings", "/welcome", "/photo",
                          "/employer/*", "/student/*"})
public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest r, ServletResponse s, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) r;
        HttpServletResponse resp = (HttpServletResponse) s;
        HttpSession session = req.getSession(false);
        User u = session == null ? null : (User) session.getAttribute("user");
        if (u == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        String path = req.getServletPath();
        if ((path.startsWith("/employer") && !u.isEmployer()) || (path.startsWith("/student") && !u.isStudent())) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }
        chain.doFilter(r, s);
    }
}
