package com.jobsite.dao;

import com.jobsite.model.User;
import com.jobsite.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    /** Every column except the password fields and the photo bytes. */
    private static final String COLS = "id,name,email,role,company_name,skills,phone,bio,username,headline,city,dob,gender,"
        + "college,degree,grad_year,languages,github,linkedin,portfolio,industry,company_size,website,photo_ver,"
        + "is_private,show_email,show_phone,discoverable,likes_visible,open_to_work,pref_job_type,pref_city,pref_salary,"
        + "theme,accent,text_size,lang,profile_done";

    static User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setRole(rs.getString("role"));
        u.setCompanyName(rs.getString("company_name"));
        u.setSkills(rs.getString("skills"));
        u.setPhone(rs.getString("phone"));
        u.setBio(rs.getString("bio"));
        u.setUsername(rs.getString("username"));
        u.setHeadline(rs.getString("headline"));
        u.setCity(rs.getString("city"));
        u.setDob(rs.getDate("dob"));
        u.setGender(rs.getString("gender"));
        u.setCollege(rs.getString("college"));
        u.setDegree(rs.getString("degree"));
        u.setGradYear(rs.getObject("grad_year") == null ? null : rs.getInt("grad_year"));
        u.setLanguages(rs.getString("languages"));
        u.setGithub(rs.getString("github"));
        u.setLinkedin(rs.getString("linkedin"));
        u.setPortfolio(rs.getString("portfolio"));
        u.setIndustry(rs.getString("industry"));
        u.setCompanySize(rs.getString("company_size"));
        u.setWebsite(rs.getString("website"));
        u.setPhotoVer(rs.getInt("photo_ver"));
        u.setPrivateAccount(rs.getBoolean("is_private"));
        u.setShowEmail(rs.getBoolean("show_email"));
        u.setShowPhone(rs.getBoolean("show_phone"));
        u.setDiscoverable(rs.getBoolean("discoverable"));
        u.setLikesVisible(rs.getBoolean("likes_visible"));
        u.setOpenToWork(rs.getBoolean("open_to_work"));
        u.setPrefJobType(rs.getString("pref_job_type"));
        u.setPrefCity(rs.getString("pref_city"));
        u.setPrefSalary(rs.getObject("pref_salary") == null ? null : rs.getInt("pref_salary"));
        u.setTheme(rs.getString("theme"));
        u.setAccent(rs.getString("accent"));
        u.setTextSize(rs.getString("text_size"));
        u.setLang(rs.getString("lang"));
        u.setProfileDone(rs.getBoolean("profile_done"));
        return u;
    }

    private User one(String where, Object param, boolean withPassword) throws SQLException {
        String sql = "SELECT " + COLS + (withPassword ? ",password_hash,salt" : "") + " FROM users WHERE " + where;
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                User u = map(rs);
                if (withPassword) {
                    u.setPasswordHash(rs.getString("password_hash"));
                    u.setSalt(rs.getString("salt"));
                }
                return u;
            }
        }
    }

    public boolean emailExists(String email) throws SQLException {
        return DBUtil.queryInt("SELECT COUNT(*) FROM users WHERE email=?", email) > 0;
    }

    /** True if another account already uses this @username. */
    public boolean usernameTaken(String username, int exceptId) throws SQLException {
        return DBUtil.queryInt("SELECT COUNT(*) FROM users WHERE username=? AND id<>?", username, exceptId) > 0;
    }

    /** Creates the account and returns its new id. */
    public int create(User u) throws SQLException {
        String sql = "INSERT INTO users(name,email,password_hash,salt,role,company_name,skills) VALUES(?,?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            DBUtil.bind(ps, u.getName(), u.getEmail(), u.getPasswordHash(), u.getSalt(), u.getRole(), u.getCompanyName(), u.getSkills());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { return rs.next() ? rs.getInt(1) : 0; }
        }
    }

    /** For login (includes password hash + salt). */
    public User findByEmail(String email) throws SQLException { return one("email=?", email, true); }
    /** For password checks in Settings. */
    public User findAuthById(int id) throws SQLException { return one("id=?", id, true); }
    /** Full profile without password fields. */
    public User findById(int id) throws SQLException { return one("id=?", id, false); }
    public User findByUsername(String username) throws SQLException { return one("username=?", username, false); }

    /** Saves everything from the profile wizard. */
    public void saveProfile(User u) throws SQLException {
        DBUtil.update("UPDATE users SET name=?, company_name=?, username=?, headline=?, city=?, dob=?, gender=?, phone=?, bio=?, "
            + "college=?, degree=?, grad_year=?, languages=?, skills=?, github=?, linkedin=?, portfolio=?, industry=?, "
            + "company_size=?, website=?, open_to_work=?, pref_job_type=?, pref_city=?, pref_salary=?, profile_done=1 WHERE id=?",
            u.getName(), u.getCompanyName(), u.getUsername(), u.getHeadline(), u.getCity(), u.getDob(), u.getGender(), u.getPhone(),
            u.getBio(), u.getCollege(), u.getDegree(), u.getGradYear(), u.getLanguages(), u.getSkills(), u.getGithub(),
            u.getLinkedin(), u.getPortfolio(), u.getIndustry(), u.getCompanySize(), u.getWebsite(), u.isOpenToWork(),
            u.getPrefJobType(), u.getPrefCity(), u.getPrefSalary(), u.getId());
    }

    public void saveAppearance(int id, String theme, String accent, String size) throws SQLException {
        DBUtil.update("UPDATE users SET theme=?, accent=?, text_size=? WHERE id=?", theme, accent, size, id);
    }

    public void saveLanguage(int id, String lang) throws SQLException {
        DBUtil.update("UPDATE users SET lang=? WHERE id=?", lang, id);
    }

    public void savePrivacy(int id, boolean priv, boolean email, boolean phone, boolean discoverable, boolean likes) throws SQLException {
        DBUtil.update("UPDATE users SET is_private=?, show_email=?, show_phone=?, discoverable=?, likes_visible=? WHERE id=?",
            priv, email, phone, discoverable, likes, id);
    }

    public void saveJobPrefs(int id, boolean open, String type, String city, Integer salary) throws SQLException {
        DBUtil.update("UPDATE users SET open_to_work=?, pref_job_type=?, pref_city=?, pref_salary=? WHERE id=?",
            open, type, city, salary, id);
    }

    public void updatePassword(int id, String hash, String salt) throws SQLException {
        DBUtil.update("UPDATE users SET password_hash=?, salt=? WHERE id=?", hash, salt, id);
    }

    /** Deletes the account; jobs, applications, thoughts, likes, projects, follows and photo go with it (ON DELETE CASCADE). */
    public void delete(int id) throws SQLException {
        DBUtil.update("DELETE FROM users WHERE id=?", id);
    }

    /** Student "Skills" page (name, skills, phone). */
    public void updateProfile(int id, String name, String skills, String phone) throws SQLException {
        DBUtil.update("UPDATE users SET name=?, skills=?, phone=? WHERE id=?", name, skills, phone, id);
    }

    // ---------------- photos ----------------

    public void savePhoto(int userId, String mime, byte[] data) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO user_photos(user_id,mime,data) VALUES(?,?,?) ON DUPLICATE KEY UPDATE mime=VALUES(mime), data=VALUES(data)");
                 PreparedStatement up = c.prepareStatement("UPDATE users SET photo_ver=photo_ver+1 WHERE id=?")) {
                ps.setInt(1, userId);
                ps.setString(2, mime);
                ps.setBytes(3, data);
                ps.executeUpdate();
                up.setInt(1, userId);
                up.executeUpdate();
                c.commit();
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }

    public void removePhoto(int userId) throws SQLException {
        DBUtil.update("DELETE FROM user_photos WHERE user_id=?", userId);
        DBUtil.update("UPDATE users SET photo_ver=0 WHERE id=?", userId);
    }

    /** Returns {mime, bytes} or null. */
    public Object[] getPhoto(int userId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT mime,data FROM user_photos WHERE user_id=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Object[]{rs.getString(1), rs.getBytes(2)} : null;
            }
        }
    }

    // ---------------- people search ----------------

    /**
     * Search people by name, @username, headline, company, city or skill.
     * Hidden ("not discoverable") accounts only appear for an exact @username search.
     * Empty query = suggestions (newest people you don't follow yet).
     */
    public List<User> search(int viewerId, String q, int limit) throws SQLException {
        String base = "SELECT " + prefixed() + ", f.status AS fstatus FROM users u "
                    + "LEFT JOIN follows f ON f.follower_id=? AND f.following_id=u.id WHERE u.id<>? ";
        List<Object> p = new ArrayList<>();
        p.add(viewerId);
        p.add(viewerId);
        String sql;
        if (q == null || q.isEmpty()) {
            sql = base + "AND u.discoverable=1 AND f.status IS NULL ORDER BY u.profile_done DESC, u.id DESC LIMIT " + limit;
        } else {
            String like = "%" + q.replace("@", "") + "%";
            sql = base + "AND ((u.discoverable=1 AND (u.name LIKE ? OR u.username LIKE ? OR u.headline LIKE ? OR u.company_name LIKE ? "
                + "OR u.city LIKE ? OR u.skills LIKE ?)) OR u.username=?) ORDER BY (u.username=?) DESC, u.name LIMIT " + limit;
            for (int i = 0; i < 6; i++) p.add(like);
            p.add(q.replace("@", ""));
            p.add(q.replace("@", ""));
        }
        return list(sql, p.toArray());
    }

    /** People who sent a follow request to this (private) account. */
    public List<User> pendingRequests(int userId) throws SQLException {
        return list("SELECT " + prefixed() + ", NULL AS fstatus FROM follows f JOIN users u ON u.id=f.follower_id "
                  + "WHERE f.following_id=? AND f.status='PENDING' ORDER BY f.created_at DESC", userId);
    }

    /** Accepted followers of userId, with the viewer's own follow status for each. */
    public List<User> followers(int viewerId, int userId) throws SQLException {
        return list("SELECT " + prefixed() + ", mf.status AS fstatus FROM follows f JOIN users u ON u.id=f.follower_id "
                  + "LEFT JOIN follows mf ON mf.follower_id=? AND mf.following_id=u.id "
                  + "WHERE f.following_id=? AND f.status='ACCEPTED' ORDER BY f.created_at DESC", viewerId, userId);
    }

    /** Accounts userId follows, with the viewer's own follow status for each. */
    public List<User> following(int viewerId, int userId) throws SQLException {
        return list("SELECT " + prefixed() + ", mf.status AS fstatus FROM follows f JOIN users u ON u.id=f.following_id "
                  + "LEFT JOIN follows mf ON mf.follower_id=? AND mf.following_id=u.id "
                  + "WHERE f.follower_id=? AND f.status='ACCEPTED' ORDER BY f.created_at DESC", viewerId, userId);
    }

    private static String prefixed() {
        return "u." + COLS.replace(",", ",u.");
    }

    private List<User> list(String sql, Object... params) throws SQLException {
        List<User> out = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            DBUtil.bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    User u = map(rs);
                    u.setFollowStatus(rs.getString("fstatus"));
                    out.add(u);
                }
            }
        }
        return out;
    }
}
