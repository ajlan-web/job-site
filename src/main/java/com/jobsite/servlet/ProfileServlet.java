package com.jobsite.servlet;

import com.jobsite.dao.*;
import com.jobsite.model.Job;
import com.jobsite.model.User;
import com.jobsite.util.Web;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Instagram-style public profile: /profile?id=5 or /profile?u=username
 * Header (photo ring, @username, stats, follow button) is always visible.
 * Projects / thoughts / about are hidden for a private account unless the viewer is allowed (see canView).
 */
@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private final UserDAO userDao = new UserDAO();
    private final ProjectDAO projectDao = new ProjectDAO();
    private final ThoughtDAO thoughtDao = new ThoughtDAO();
    private final JobDAO jobDao = new JobDAO();
    private final FollowDAO followDao = new FollowDAO();
    private final ApplicationDAO appDao = new ApplicationDAO();

    /**
     * Who may see the content of a profile:
     * the owner, anyone for a public account, accepted followers,
     * and an employer the student has applied to (so hiring still works with private accounts).
     */
    static boolean canView(User viewer, User owner, FollowDAO follows, ApplicationDAO apps) throws SQLException {
        if (viewer.getId() == owner.getId() || !owner.isPrivateAccount()) return true;
        if ("ACCEPTED".equals(follows.status(viewer.getId(), owner.getId()))) return true;
        return viewer.isEmployer() && owner.isStudent() && apps.hasAppliedTo(owner.getId(), viewer.getId());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User me = Web.user(req);
        try {
            User p;
            String uname = req.getParameter("u");
            if (uname != null) {
                p = userDao.findByUsername(uname.trim().toLowerCase().replace("@", ""));
            } else {
                int id = me.getId();
                try { if (req.getParameter("id") != null) id = Integer.parseInt(req.getParameter("id")); }
                catch (NumberFormatException e) { id = me.getId(); }
                p = userDao.findById(id);
            }
            if (p == null) {
                resp.sendRedirect(req.getContextPath() + "/people");
                return;
            }
            boolean owner = p.getId() == me.getId();
            boolean allowed = canView(me, p, followDao, appDao);
            req.setAttribute("profile", p);
            req.setAttribute("isOwner", owner);
            req.setAttribute("canView", allowed);
            req.setAttribute("followStatus", owner ? null : followDao.status(me.getId(), p.getId()));
            req.setAttribute("followsMe", !owner && "ACCEPTED".equals(followDao.status(p.getId(), me.getId())));
            req.setAttribute("followerCount", followDao.followerCount(p.getId()));
            req.setAttribute("followingCount", followDao.followingCount(p.getId()));
            req.setAttribute("thoughtCount", thoughtDao.countByUser(p.getId()));
            // counts are public (like Instagram), the content itself is not
            req.setAttribute("workCount", p.isStudent()
                ? com.jobsite.util.DBUtil.queryInt("SELECT COUNT(*) FROM projects WHERE user_id=?", p.getId())
                : com.jobsite.util.DBUtil.queryInt("SELECT COUNT(*) FROM jobs WHERE employer_id=? AND last_date>=CURDATE()", p.getId()));
            if (allowed) {
                req.setAttribute("thoughts", thoughtDao.byUser(me.getId(), p.getId()));
                if (p.isStudent()) {
                    req.setAttribute("projects", projectDao.byUser(p.getId()));
                } else {
                    List<Job> open = new ArrayList<>();
                    for (Job j : jobDao.findByEmployer(p.getId())) if (!j.isExpired()) open.add(j);
                    req.setAttribute("openJobs", open);
                }
            }
            req.setAttribute("backPath", "/profile?id=" + p.getId());
        } catch (Exception e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(req, resp);
    }
}
