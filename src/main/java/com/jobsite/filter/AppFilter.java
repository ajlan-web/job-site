package com.jobsite.filter;

import com.jobsite.model.User;
import com.jobsite.util.DBUtil;
import com.jobsite.util.I18n;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Runs for every request:
 *  1. UTF-8 for all form data (needed for Hindi text).
 *  2. Security headers.
 *  3. CSRF protection: every POST must carry the secret token of the session
 *     (forms include it as a hidden field named _csrf). A fake form on another site cannot know it.
 *  4. User preferences for the pages: language texts (t), theme, accent color, text size.
 */
@WebFilter(urlPatterns = "/*", dispatcherTypes = {DispatcherType.REQUEST, DispatcherType.ERROR})
public class AppFilter implements Filter {
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public void doFilter(ServletRequest r, ServletResponse s, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) r;
        HttpServletResponse resp = (HttpServletResponse) s;
        req.setCharacterEncoding("UTF-8");

        String path = req.getServletPath();
        if (path.startsWith("/css/")) { chain.doFilter(r, s); return; }

        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "DENY");
        resp.setHeader("Referrer-Policy", "same-origin");

        HttpSession session = req.getSession(true);
        String token = (String) session.getAttribute("csrf");
        if (token == null) {
            byte[] b = new byte[24];
            RANDOM.nextBytes(b);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
            session.setAttribute("csrf", token);
        }

        if (req.getDispatcherType() == DispatcherType.ERROR) {   // error page: only texts + theme
            req.setAttribute("csrf", token);
            setPrefs(req, session);
            chain.doFilter(r, s);
            return;
        }
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String sent = isMultipart(req) ? fromQuery(req.getQueryString(), "_csrf") : req.getParameter("_csrf");
            if (sent == null || !MessageDigest.isEqual(sent.getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8))) {
                resp.setStatus(403);
                req.setAttribute("errorTitle", "Session expired");
                req.setAttribute("errorText", "This form was open for too long or came from another site. Go back, refresh the page and try again.");
                setPrefs(req, session);
                req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
                return;
            }
        }

        req.setAttribute("csrf", token);
        setPrefs(req, session);
        chain.doFilter(r, s);
    }

    private void setPrefs(HttpServletRequest req, HttpSession session) {
        User u = (User) session.getAttribute("user");
        String lang = u != null ? u.getLang() : cookie(req, "lang");
        if (!"hi".equals(lang)) lang = "en";
        req.setAttribute("lang", lang);
        req.setAttribute("t", I18n.texts(lang));
        req.setAttribute("theme", u != null ? u.getTheme() : "light");
        req.setAttribute("accent", u != null ? u.getAccent() : "purple");
        req.setAttribute("textSize", u != null ? u.getTextSize() : "md");

        // pending follow requests -> red dot on the People link
        if (u != null && "GET".equalsIgnoreCase(req.getMethod()) && !req.getServletPath().startsWith("/photo")) {
            try {
                req.setAttribute("requestCount", DBUtil.queryInt(
                    "SELECT COUNT(*) FROM follows WHERE following_id=? AND status='PENDING'", u.getId()));
            } catch (Exception ignored) { req.setAttribute("requestCount", 0); }
        }
    }

    private static boolean isMultipart(HttpServletRequest req) {
        String ct = req.getContentType();
        return ct != null && ct.toLowerCase().startsWith("multipart/");
    }

    /** Reads one parameter from the URL only (so the multipart body is left for the servlet). */
    private static String fromQuery(String query, String name) {
        if (query == null) return null;
        for (String pair : query.split("&")) {
            int i = pair.indexOf('=');
            if (i > 0 && pair.substring(0, i).equals(name))
                return URLDecoder.decode(pair.substring(i + 1), StandardCharsets.UTF_8);
        }
        return null;
    }

    private static String cookie(HttpServletRequest req, String name) {
        if (req.getCookies() != null)
            for (Cookie c : req.getCookies()) if (name.equals(c.getName())) return c.getValue();
        return null;
    }
}
