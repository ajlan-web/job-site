package com.jobsite.servlet;

import com.jobsite.dao.UserDAO;
import com.jobsite.model.User;
import com.jobsite.util.SkillCatalog;
import com.jobsite.util.Web;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.time.LocalDate;
import java.time.Year;
import java.util.*;

/**
 * Profile wizard shown after signup (4 steps, Instagram style): photo + @username, about you,
 * education / company, links + job preferences. Also used later as "Edit profile" (?edit=1).
 * One multipart form; the steps are switched in the browser, everything is checked again here.
 */
@WebServlet("/welcome")
@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 4 * 1024 * 1024, fileSizeThreshold = 512 * 1024)
public class WelcomeServlet extends HttpServlet {
    private final UserDAO dao = new UserDAO();

    public static final List<String> INDUSTRIES = Arrays.asList("IT / Software", "Finance / Banking", "Education", "Healthcare",
        "E-commerce / Retail", "Manufacturing", "Marketing / Media", "Consulting", "Startup", "Government", "Other");
    public static final List<String> SIZES = Arrays.asList("1-10", "11-50", "51-200", "201-1000", "1000+");
    public static final List<String> GENDERS = Arrays.asList("male", "female", "other", "na");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("1".equals(req.getParameter("skip"))) {
            req.getSession().setAttribute("skipWizard", Boolean.TRUE);
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }
        try {
            User u = Web.refreshUser(req);
            show(req, resp, u, 1, SkillCatalog.selectedMap(u.getSkills()));
        } catch (java.sql.SQLException e) { throw new ServletException(e); }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, User form, int step, Map<String, Boolean> skills)
            throws ServletException, IOException {
        req.setAttribute("f", form);
        req.setAttribute("step", step);
        req.setAttribute("catalog", SkillCatalog.SKILLS);
        req.setAttribute("selectedMap", skills);
        req.setAttribute("industries", INDUSTRIES);
        req.setAttribute("sizes", SIZES);
        req.setAttribute("genders", GENDERS);
        req.setAttribute("editMode", form.isProfileDone());
        req.setAttribute("thisYear", Year.now().getValue());
        req.getRequestDispatcher("/WEB-INF/views/welcome.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User me = Web.user(req);
        Map<String, String> f = new HashMap<>();
        List<String> skillValues = new ArrayList<>();
        Part photo = null;
        try {
            for (Part part : req.getParts()) {
                if ("photo".equals(part.getName())) { if (part.getSize() > 0) photo = part; continue; }
                if (part.getSubmittedFileName() != null) continue;
                String v = readText(part);
                if ("skill".equals(part.getName())) skillValues.add(v);
                else f.put(part.getName(), v.trim());
            }
        } catch (IllegalStateException tooBig) {
            req.setAttribute("error", "The photo is too big. Please choose an image under 2 MB.");
            try { show(req, resp, Web.refreshUser(req), 1, SkillCatalog.selectedMap(me.getSkills())); }
            catch (java.sql.SQLException e) { throw new ServletException(e); }
            return;
        }

        // copy into a User so the form can be shown again with the typed values if something is wrong
        User u = new User();
        u.setId(me.getId());
        u.setRole(me.getRole());
        u.setEmail(me.getEmail());
        u.setPhotoVer(me.getPhotoVer());
        u.setProfileDone(me.isProfileDone());
        u.setName(get(f, "name"));
        u.setUsername(get(f, "username").toLowerCase().replace("@", ""));
        u.setHeadline(Web.emptyToNull(get(f, "headline")));
        u.setCity(Web.emptyToNull(get(f, "city")));
        u.setPhone(Web.emptyToNull(get(f, "phone")));
        u.setBio(Web.emptyToNull(get(f, "bio")));
        u.setLanguages(Web.emptyToNull(get(f, "languages")));
        u.setGender(GENDERS.contains(get(f, "gender")) ? get(f, "gender") : null);
        u.setGithub(Web.emptyToNull(get(f, "github")));
        u.setLinkedin(Web.emptyToNull(get(f, "linkedin")));
        u.setPortfolio(Web.emptyToNull(get(f, "portfolio")));
        List<String> skills = SkillCatalog.pick(skillValues.toArray(new String[0]));
        if (me.isStudent()) {
            u.setCollege(Web.emptyToNull(get(f, "college")));
            u.setDegree(Web.emptyToNull(get(f, "degree")));
            u.setSkills(skills.isEmpty() ? null : String.join(", ", skills));
            u.setOpenToWork("on".equals(get(f, "openToWork")));
            String type = get(f, "prefJobType");
            u.setPrefJobType(type.matches("INTERNSHIP|FULL_TIME|PART_TIME") ? type : null);
            u.setPrefCity(Web.emptyToNull(get(f, "prefCity")));
        } else {
            u.setCompanyName(get(f, "companyName"));
            u.setIndustry(INDUSTRIES.contains(get(f, "industry")) ? get(f, "industry") : null);
            u.setCompanySize(SIZES.contains(get(f, "companySize")) ? get(f, "companySize") : null);
            u.setWebsite(Web.emptyToNull(get(f, "website")));
        }

        String error = null;
        int errStep = 1;
        // --- step 1: photo + username + headline
        String mime = null;
        byte[] bytes = null;
        if (photo != null) {
            bytes = readBytes(photo);
            mime = imageType(bytes);
            if (mime == null) error = "Profile photo must be a JPG, PNG, WEBP or GIF image.";
        }
        if (error == null && !u.getUsername().matches("[a-z0-9._]{3,30}"))
            error = "Username must be 3-30 characters: small letters, numbers, dot or underscore.";
        else if (error == null && u.getHeadline() != null && u.getHeadline().length() > 120)
            error = "Headline is too long (max 120 characters).";
        // --- step 2: about you
        if (error == null) {
            errStep = 2;
            if (u.getName().isEmpty() || u.getName().length() > 100) error = "Please enter your full name (max 100 characters).";
            else if (u.getCity() == null) error = "Please enter your city.";
            else if (u.getCity().length() > 80) error = "City name is too long.";
            else if (u.getPhone() != null && !u.getPhone().matches("^\\+?[0-9 \\-]{10,15}$")) error = "Enter a valid phone number (10 to 15 digits).";
            else if (u.getBio() != null && u.getBio().length() > 300) error = "Bio can be at most 300 characters.";
            else if (u.getLanguages() != null && u.getLanguages().length() > 200) error = "Languages text is too long.";
            else if (me.isStudent() && !get(f, "dob").isEmpty()) {
                try {
                    LocalDate d = LocalDate.parse(get(f, "dob"));
                    int age = java.time.Period.between(d, LocalDate.now()).getYears();
                    if (age < 14 || age > 80) error = "Please check your date of birth.";
                    else u.setDob(Date.valueOf(d));
                } catch (Exception e) { error = "Enter a valid date of birth."; }
            }
        }
        // --- step 3: education / company
        if (error == null) {
            errStep = 3;
            if (me.isStudent()) {
                if (u.getCollege() == null || u.getDegree() == null) error = "Please enter your college and degree.";
                else if (u.getCollege().length() > 150 || u.getDegree().length() > 100) error = "College or degree name is too long.";
                else {
                    try {
                        int y = Integer.parseInt(get(f, "gradYear"));
                        int now = Year.now().getValue();
                        if (y < now - 40 || y > now + 6) error = "Enter a valid passing-out year.";
                        else u.setGradYear(y);
                    } catch (NumberFormatException e) { error = "Enter your passing-out year (for example 2026)."; }
                }
                if (error == null && skills.isEmpty()) error = "Pick at least one skill. It powers your job match %.";
                else if (error == null && skills.size() > 20) error = "Pick at most 20 skills.";
            } else {
                if (u.getCompanyName().isEmpty() || u.getCompanyName().length() > 150) error = "Please enter your company name.";
                else if (u.getIndustry() == null) error = "Please select your industry.";
                else if (!Web.isLink(u.getWebsite())) error = "Website must start with http:// or https://";
            }
        }
        // --- step 4: links + preferences
        if (error == null) {
            errStep = 4;
            if (!Web.isLink(u.getGithub()) || !Web.isLink(u.getLinkedin()) || !Web.isLink(u.getPortfolio()))
                error = "Links must start with http:// or https://";
            else if (me.isStudent() && !get(f, "prefSalary").isEmpty()) {
                try {
                    int sal = Integer.parseInt(get(f, "prefSalary"));
                    if (sal < 0 || sal > 10_000_000) error = "Enter a sensible expected salary.";
                    else u.setPrefSalary(sal);
                } catch (NumberFormatException e) { error = "Expected salary must be a number (for example 15000)."; }
            }
        }
        try {
            if (error == null && dao.usernameTaken(u.getUsername(), me.getId())) { error = "@" + u.getUsername() + " is already taken. Try another username."; errStep = 1; }
            if (error != null) {
                req.setAttribute("error", error);
                show(req, resp, u, errStep, SkillCatalog.selectedMap(skills));
                return;
            }
            dao.saveProfile(u);
            if (bytes != null) dao.savePhoto(me.getId(), mime, bytes);
            else if ("on".equals(get(f, "removePhoto"))) dao.removePhoto(me.getId());
            User fresh = Web.refreshUser(req);
            resp.sendRedirect(req.getContextPath() + "/profile?id=" + fresh.getId() + "&saved=1");
        } catch (java.sql.SQLException e) {
            throw new ServletException(e);
        }
    }

    private static String get(Map<String, String> f, String k) {
        String v = f.get(k);
        return v == null ? "" : v;
    }

    private static String readText(Part p) throws IOException {
        return new String(readBytes(p), StandardCharsets.UTF_8);
    }

    private static byte[] readBytes(Part p) throws IOException {
        try (InputStream in = p.getInputStream()) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            in.transferTo(out);
            return out.toByteArray();
        }
    }

    /** Detects the real image type from the first bytes (the file name / browser type can lie). */
    static String imageType(byte[] b) {
        if (b == null || b.length < 12) return null;
        if ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) return "image/jpeg";
        if ((b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') return "image/png";
        if (b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8') return "image/gif";
        if (b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F' && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') return "image/webp";
        return null;
    }
}
