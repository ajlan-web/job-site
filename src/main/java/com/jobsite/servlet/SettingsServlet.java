package com.jobsite.servlet;

import com.jobsite.dao.FollowDAO;
import com.jobsite.dao.UserDAO;
import com.jobsite.model.User;
import com.jobsite.util.PasswordUtil;
import com.jobsite.util.Web;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Settings: appearance (dark mode, accent color, text size), language (Hindi / English),
 * privacy (private account, contact visibility, search visibility, like counts),
 * job preferences (open to work), password, delete account.
 * Each section is its own small form with a hidden "section" field.
 */
@WebServlet("/settings")
public class SettingsServlet extends HttpServlet {
    private final UserDAO dao = new UserDAO();
    private final FollowDAO followDao = new FollowDAO();

    public static final List<String> THEMES = Arrays.asList("light", "dark", "system");
    public static final List<String> ACCENTS = Arrays.asList("purple", "blue", "green", "orange", "pink", "teal");
    public static final List<String> SIZES = Arrays.asList("sm", "md", "lg");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try { Web.refreshUser(req); } catch (Exception e) { throw new ServletException(e); }
        req.setAttribute("themes", THEMES);
        req.setAttribute("accents", ACCENTS);
        req.setAttribute("sizes", SIZES);
        req.getRequestDispatcher("/WEB-INF/views/settings.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User me = Web.user(req);
        String section = Web.p(req, "section");
        String error = null;
        try {
            switch (section) {
                case "appearance": {
                    String theme = Web.p(req, "theme"), accent = Web.p(req, "accent"), size = Web.p(req, "textSize");
                    dao.saveAppearance(me.getId(), THEMES.contains(theme) ? theme : "light",
                        ACCENTS.contains(accent) ? accent : "purple", SIZES.contains(size) ? size : "md");
                    break;
                }
                case "language":
                    dao.saveLanguage(me.getId(), "hi".equals(Web.p(req, "lang")) ? "hi" : "en");
                    break;
                case "privacy": {
                    boolean priv = "on".equals(req.getParameter("private"));
                    dao.savePrivacy(me.getId(), priv, "on".equals(req.getParameter("showEmail")),
                        "on".equals(req.getParameter("showPhone")), "on".equals(req.getParameter("discoverable")),
                        "on".equals(req.getParameter("likesVisible")));
                    if (!priv && me.isPrivateAccount()) followDao.acceptAll(me.getId());
                    break;
                }
                case "job": {
                    if (!me.isStudent()) break;
                    String type = Web.p(req, "prefJobType");
                    String city = Web.p(req, "prefCity");
                    Integer salary = null;
                    if (!Web.p(req, "prefSalary").isEmpty()) {
                        try {
                            salary = Integer.parseInt(Web.p(req, "prefSalary"));
                            if (salary < 0 || salary > 10_000_000) error = "Enter a sensible expected salary.";
                        } catch (NumberFormatException e) { error = "Expected salary must be a number."; }
                    }
                    if (city.length() > 80) error = "City name is too long.";
                    if (error == null) dao.saveJobPrefs(me.getId(), "on".equals(req.getParameter("openToWork")),
                        type.matches("INTERNSHIP|FULL_TIME|PART_TIME") ? type : null, Web.emptyToNull(city), salary);
                    break;
                }
                case "password": {
                    User auth = dao.findAuthById(me.getId());
                    String cur = req.getParameter("current"), nw = req.getParameter("newPassword"), again = req.getParameter("confirm");
                    if (!PasswordUtil.verify(cur, auth.getSalt(), auth.getPasswordHash())) error = "Current password is wrong.";
                    else if (nw == null || nw.length() < 8) error = "New password must be at least 8 characters.";
                    else if (!nw.matches(".*[A-Za-z].*") || !nw.matches(".*[0-9].*")) error = "New password needs at least one letter and one number.";
                    else if (!nw.equals(again)) error = "The two new passwords do not match.";
                    else {
                        String salt = PasswordUtil.newSalt();
                        dao.updatePassword(me.getId(), PasswordUtil.hash(nw, salt), salt);
                    }
                    break;
                }
                case "delete": {
                    User auth = dao.findAuthById(me.getId());
                    if (!"DELETE".equals(Web.p(req, "confirmWord"))) error = "Type DELETE in capital letters to confirm.";
                    else if (!PasswordUtil.verify(req.getParameter("password"), auth.getSalt(), auth.getPasswordHash())) error = "Password is wrong.";
                    else {
                        dao.delete(me.getId());
                        req.getSession().invalidate();
                        resp.sendRedirect(req.getContextPath() + "/?deleted=1");
                        return;
                    }
                    break;
                }
                default:
                    error = "Unknown settings section.";
            }
            Web.refreshUser(req);
        } catch (Exception e) {
            throw new ServletException(e);
        }
        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("errorSection", section);
            doGet(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/settings?saved=" + section + "#" + section);
    }
}
