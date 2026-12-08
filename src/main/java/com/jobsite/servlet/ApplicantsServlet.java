package com.jobsite.servlet;

import com.jobsite.dao.ApplicationDAO;
import com.jobsite.dao.JobDAO;
import com.jobsite.model.Job;
import com.jobsite.model.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/employer/applicants")
public class ApplicantsServlet extends HttpServlet {
    private final JobDAO jobDao = new JobDAO();
    private final ApplicationDAO appDao = new ApplicationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            int jobId = Integer.parseInt(req.getParameter("jobId"));
            Job job = jobDao.findOwned(jobId, u.getId());
            if (job == null) {
                resp.sendRedirect(req.getContextPath() + "/employer/jobs");
                return;
            }
            appDao.markViewed(jobId);
            req.setAttribute("job", job);
            java.util.List<com.jobsite.model.JobApplication> list = appDao.findByJob(jobId);
            req.setAttribute("applicants", list);
            req.setAttribute("applicantTotal", list.size());
            req.getRequestDispatcher("/WEB-INF/views/applicants.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/employer/jobs");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        String status = req.getParameter("status");
        String jobId = req.getParameter("jobId");
        try {
            int appId = Integer.parseInt(req.getParameter("appId"));
            if ("SHORTLISTED".equals(status) || "REJECTED".equals(status) || "SELECTED".equals(status)) {
                appDao.updateStatus(appId, u.getId(), status);
            }
        } catch (NumberFormatException e) {
            // ignore bad input
        } catch (Exception e) {
            throw new ServletException(e);
        }
        resp.sendRedirect(req.getContextPath() + "/employer/applicants?jobId=" + jobId);
    }
}
