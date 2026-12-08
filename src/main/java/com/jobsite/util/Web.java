package com.jobsite.util;

import com.jobsite.dao.UserDAO;
import com.jobsite.model.User;
import javax.servlet.http.HttpServletRequest;
import java.sql.SQLException;

/** Small helpers shared by the servlets. */
public class Web {

    public static User user(HttpServletRequest req) {
        return (User) req.getSession().getAttribute("user");
    }

    /** Reloads the logged-in user from the DB after a change, so every page shows the new values. */
    public static User refreshUser(HttpServletRequest req) throws SQLException {
        User fresh = new UserDAO().findById(user(req).getId());
        if (fresh != null) req.getSession().setAttribute("user", fresh);
        return fresh;
    }

    /** Trimmed parameter, never null. */
    public static String p(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    public static String emptyToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    /** Only same-site paths like /feed?tag=java or /profile?id=3 are allowed (no open redirect). */
    public static String safeBack(String back, String fallback) {
        if (back != null && back.startsWith("/") && !back.startsWith("//") && !back.startsWith("/\\")
                && back.indexOf('\r') < 0 && back.indexOf('\n') < 0 && back.length() < 200) return back;
        return fallback;
    }

    /** http(s) link check for GitHub / LinkedIn / website fields. */
    public static boolean isLink(String s) {
        return s == null || s.isEmpty() || s.matches("(?i)^https?://[^\\s<>\"]{3,190}$");
    }
}
