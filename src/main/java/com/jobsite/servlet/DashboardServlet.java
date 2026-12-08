package com.jobsite.servlet;

import com.jobsite.dao.ApplicationDAO;
import com.jobsite.dao.JobDAO;
import com.jobsite.model.Job;
import com.jobsite.model.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private final JobDAO jobDao = new JobDAO();
    private final ApplicationDAO appDao = new ApplicationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        if (!u.isProfileDone() && req.getSession().getAttribute("skipWizard") == null) {
            resp.sendRedirect(req.getContextPath() + "/welcome");
            return;
        }
        if (u.isEmployer()) {
            try {
                int[] s = jobDao.stats(u.getId());
                req.setAttribute("activeJobs", s[0]);
                req.setAttribute("totalApplicants", s[1]);
                req.setAttribute("shortlisted", s[2]);
                List<Job> jobs = jobDao.findByEmployer(u.getId());
                req.setAttribute("recentJobs", jobs.size() > 5 ? jobs.subList(0, 5) : jobs);
            } catch (Exception e) {
                throw new ServletException(e);
            }
            req.getRequestDispatcher("/WEB-INF/views/employer-dashboard.jsp").forward(req, resp);
        } else {
            try {
                int[] s = appDao.studentStats(u.getId());
                req.setAttribute("appliedCount", s[0]);
                req.setAttribute("shortlistedCount", s[1]);
                req.setAttribute("selectedCount", s[2]);
                req.setAttribute("recommended", jobDao.recommended(u, 5));
            } catch (Exception e) {
                throw new ServletException(e);
            }
            req.getRequestDispatcher("/WEB-INF/views/student-dashboard.jsp").forward(req, resp);
        }
    }
}
