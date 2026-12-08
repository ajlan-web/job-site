package com.jobsite.servlet;

import com.jobsite.dao.ThoughtDAO;
import com.jobsite.model.User;
import com.jobsite.util.HashtagUtil;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/** Thoughts feed: read, post (max 280 chars, #hashtags), like, delete own. */
@WebServlet("/feed")
public class FeedServlet extends HttpServlet {
    private final ThoughtDAO dao = new ThoughtDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        show(req, resp);
    }

    private void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        String tag = cleanTag(req.getParameter("tag"));
        try {
            boolean following = "following".equals(req.getParameter("view"));
            req.setAttribute("view", following ? "following" : "all");
            req.setAttribute("thoughts", dao.feed(u.getId(), tag, following));
            req.setAttribute("trending", dao.trendingTags(8));
        } catch (Exception e) {
            throw new ServletException(e);
        }
        req.setAttribute("tag", tag);
        req.setAttribute("backPath", tag != null ? "/feed?tag=" + tag
            : "following".equals(req.getParameter("view")) ? "/feed?view=following" : "/feed");
        req.getRequestDispatcher("/WEB-INF/views/feed.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User u = (User) req.getSession().getAttribute("user");
        String action = req.getParameter("action");
        try {
            if ("post".equals(action)) {
                String content = req.getParameter("content") == null ? "" : req.getParameter("content").trim();
                String error = null;
                if (content.isEmpty()) error = "Write something first.";
                else if (content.codePointCount(0, content.length()) > 280) error = "A thought can be at most 280 characters.";
                if (error != null) {
                    req.setAttribute("error", error);
                    req.setAttribute("draft", content);
                    show(req, resp);
                    return;
                }
                dao.create(u.getId(), content, HashtagUtil.toColumn(HashtagUtil.extract(content)));
                resp.sendRedirect(req.getContextPath() + "/feed");
                return;
            }
            int id = Integer.parseInt(req.getParameter("id"));
            if ("like".equals(action)) dao.toggleLike(id, u.getId());
            else if ("delete".equals(action)) dao.delete(id, u.getId());
        } catch (NumberFormatException e) {
            // ignore bad input
        } catch (Exception e) {
            throw new ServletException(e);
        }
        resp.sendRedirect(req.getContextPath() + safeBack(req.getParameter("back")));
    }

    /** Only same-site paths like /feed?tag=java or /profile?id=3 are allowed (no open redirect). */
    static String safeBack(String back) {
        if (back != null && back.startsWith("/") && !back.startsWith("//")
                && back.indexOf('\r') < 0 && back.indexOf('\n') < 0 && back.length() < 100) return back;
        return "/feed";
    }

    private static String cleanTag(String t) {
        if (t == null) return null;
        t = t.trim().toLowerCase();
        return t.matches("[a-z0-9_]{1,30}") ? t : null;
    }
}
