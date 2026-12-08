package com.jobsite.servlet;

import com.jobsite.dao.ApplicationDAO;
import com.jobsite.dao.FollowDAO;
import com.jobsite.dao.UserDAO;
import com.jobsite.model.User;
import com.jobsite.util.Web;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * People page: search + suggestions, follow requests, and followers / following lists.
 * POST = follow actions (follow, unfollow / cancel request, accept, decline, remove follower).
 */
@WebServlet("/people")
public class PeopleServlet extends HttpServlet {
    private final UserDAO userDao = new UserDAO();
    private final FollowDAO followDao = new FollowDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User me = Web.user(req);
        String tab = Web.p(req, "tab");
        try {
            if ("requests".equals(tab)) {
                req.setAttribute("people", userDao.pendingRequests(me.getId()));
            } else if ("followers".equals(tab) || "following".equals(tab)) {
                int id = me.getId();
                try { if (req.getParameter("id") != null) id = Integer.parseInt(req.getParameter("id")); }
                catch (NumberFormatException ignored) { }
                User owner = userDao.findById(id);
                if (owner == null || !ProfileServlet.canView(me, owner, followDao, new ApplicationDAO())) {
                    resp.sendRedirect(req.getContextPath() + "/profile?id=" + id);
                    return;
                }
                req.setAttribute("owner", owner);
                req.setAttribute("people", "followers".equals(tab) ? userDao.followers(me.getId(), id) : userDao.following(me.getId(), id));
            } else {
                tab = "search";
                String q = Web.p(req, "q");
                if (q.length() > 60) q = q.substring(0, 60);
                req.setAttribute("q", q);
                req.setAttribute("people", userDao.search(me.getId(), q, 30));
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
        req.setAttribute("tab", tab);
        req.setAttribute("backPath", req.getServletPath() + (req.getQueryString() == null ? "" : "?" + req.getQueryString()));
        req.getRequestDispatcher("/WEB-INF/views/people.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User me = Web.user(req);
        String action = Web.p(req, "action");
        try {
            int other = Integer.parseInt(req.getParameter("id"));
            switch (action) {
                case "follow":   followDao.follow(me.getId(), other); break;
                case "unfollow": followDao.unfollow(me.getId(), other); break;
                case "accept":   followDao.accept(me.getId(), other); break;
                case "decline":
                case "remove":   followDao.removeFollower(me.getId(), other); break;
                default: break;
            }
        } catch (NumberFormatException ignored) {
            // bad id: just go back
        } catch (Exception e) {
            throw new ServletException(e);
        }
        resp.sendRedirect(req.getContextPath() + Web.safeBack(req.getParameter("back"), "/people"));
    }
}
