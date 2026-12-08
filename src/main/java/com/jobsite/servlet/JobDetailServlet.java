package com.jobsite.servlet;

import com.jobsite.dao.ApplicationDAO;
import com.jobsite.dao.JobDAO;
import com.jobsite.model.Job;
import com.jobsite.model.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/** GET = job detail page, POST = apply to the job. */
@WebServlet("/student/job")
public class JobDetailServlet extends HttpServlet {
    private final JobDAO jobDao = new JobDAO();
    private final ApplicationDAO appDao = new ApplicationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            Job job = jobDao.findForStudent(Integer.parseInt(req.getParameter("id")), u.getId(), u.getSkills());
            if (job == null) {
                resp.sendRedirect(req.getContextPath() + "/student/jobs");
                return;
            }
            req.setAttribute("job", job);
            req.getRequestDispatcher("/WEB-INF/views/job-detail.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/student/jobs");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User u = (User) req.getSession().getAttribute("user");
        String note = req.getParameter("note") == null ? "" : req.getParameter("note").trim();
        try {
            Job job = jobDao.findForStudent(Integer.parseInt(req.getParameter("id")), u.getId(), u.getSkills());
            if (job == null) {
                resp.sendRedirect(req.getContextPath() + "/student/jobs");
                return;
            }
            String error = null;
            if (job.isExpired()) error = "This job has expired. Applications are closed.";
            else if (job.isApplied()) error = "You have already applied to this job.";
            else if (note.length() > 500) error = "Note is too long (max 500 characters).";

            if (error == null) {
                // match % is calculated now and saved with the application
                boolean ok = appDao.apply(job.getId(), u.getId(), note, job.getMatchPercent());
                if (ok) {
                    resp.sendRedirect(req.getContextPath() + "/student/applications?applied=1");
                    return;
                }
                error = "You have already applied to this job.";
            }
            req.setAttribute("error", error);
            req.setAttribute("note", note);
            req.setAttribute("job", job);
            req.getRequestDispatcher("/WEB-INF/views/job-detail.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/student/jobs");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
