package com.jobsite.servlet;

import com.jobsite.dao.ApplicationDAO;
import com.jobsite.model.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/student/applications")
public class MyApplicationsServlet extends HttpServlet {
    private final ApplicationDAO dao = new ApplicationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            req.setAttribute("applications", dao.findByStudent(u.getId()));
        } catch (Exception e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/views/my-applications.jsp").forward(req, resp);
    }
}
