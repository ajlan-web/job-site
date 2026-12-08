package com.jobsite.servlet;

import com.jobsite.dao.JobDAO;
import com.jobsite.model.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/employer/jobs")
public class MyJobsServlet extends HttpServlet {
    private final JobDAO dao = new JobDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            req.setAttribute("jobs", dao.findByEmployer(u.getId()));
        } catch (Exception e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/views/my-jobs.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        String action = req.getParameter("action");
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            if ("close".equals(action)) dao.close(id, u.getId());
            else if ("delete".equals(action)) dao.delete(id, u.getId());
        } catch (NumberFormatException e) {
            // ignore bad input
        } catch (Exception e) {
            throw new ServletException(e);
        }
        resp.sendRedirect(req.getContextPath() + "/employer/jobs");
    }
}
