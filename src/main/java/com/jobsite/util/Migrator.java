package com.jobsite.util;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.sql.*;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Runs automatically when the server starts and upgrades the database to v5.
 * Safe to run any number of times: tables are created only if missing and
 * columns are added only if missing. Old users keep their data and get default settings.
 */
@WebListener
public class Migrator implements ServletContextListener {

    private static final String[] TABLES = {
        "CREATE TABLE IF NOT EXISTS projects (id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL, "
      + "title VARCHAR(100) NOT NULL, description VARCHAR(600) NOT NULL, tech_tags VARCHAR(300), link VARCHAR(300), "
      + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)",

        "CREATE TABLE IF NOT EXISTS thoughts (id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL, "
      + "content VARCHAR(600) NOT NULL, tags VARCHAR(300) NOT NULL DEFAULT '', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
      + "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)",

        "CREATE TABLE IF NOT EXISTS likes (thought_id INT NOT NULL, user_id INT NOT NULL, PRIMARY KEY (thought_id, user_id), "
      + "FOREIGN KEY (thought_id) REFERENCES thoughts(id) ON DELETE CASCADE, FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)",

        // v5: follow system (PENDING = request sent to a private account)
        "CREATE TABLE IF NOT EXISTS follows (follower_id INT NOT NULL, following_id INT NOT NULL, "
      + "status ENUM('PENDING','ACCEPTED') NOT NULL DEFAULT 'ACCEPTED', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
      + "PRIMARY KEY (follower_id, following_id), KEY idx_following (following_id, status), "
      + "FOREIGN KEY (follower_id) REFERENCES users(id) ON DELETE CASCADE, FOREIGN KEY (following_id) REFERENCES users(id) ON DELETE CASCADE)",

        // v5: profile photos are kept in their own table so normal user queries stay light
        "CREATE TABLE IF NOT EXISTS user_photos (user_id INT PRIMARY KEY, mime VARCHAR(30) NOT NULL, data MEDIUMBLOB NOT NULL, "
      + "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)"
    };

    /** New columns on users: name -> definition. */
    private static final Map<String, String> USER_COLUMNS = new LinkedHashMap<>();
    static {
        USER_COLUMNS.put("bio", "VARCHAR(300) NULL");
        USER_COLUMNS.put("username", "VARCHAR(30) NULL UNIQUE");
        USER_COLUMNS.put("headline", "VARCHAR(120) NULL");
        USER_COLUMNS.put("city", "VARCHAR(80) NULL");
        USER_COLUMNS.put("dob", "DATE NULL");
        USER_COLUMNS.put("gender", "VARCHAR(20) NULL");
        USER_COLUMNS.put("college", "VARCHAR(150) NULL");
        USER_COLUMNS.put("degree", "VARCHAR(100) NULL");
        USER_COLUMNS.put("grad_year", "SMALLINT NULL");
        USER_COLUMNS.put("languages", "VARCHAR(200) NULL");
        USER_COLUMNS.put("github", "VARCHAR(200) NULL");
        USER_COLUMNS.put("linkedin", "VARCHAR(200) NULL");
        USER_COLUMNS.put("portfolio", "VARCHAR(200) NULL");
        USER_COLUMNS.put("industry", "VARCHAR(80) NULL");
        USER_COLUMNS.put("company_size", "VARCHAR(20) NULL");
        USER_COLUMNS.put("website", "VARCHAR(200) NULL");
        USER_COLUMNS.put("photo_ver", "INT NOT NULL DEFAULT 0");
        USER_COLUMNS.put("is_private", "TINYINT(1) NOT NULL DEFAULT 0");
        USER_COLUMNS.put("show_email", "TINYINT(1) NOT NULL DEFAULT 0");
        USER_COLUMNS.put("show_phone", "TINYINT(1) NOT NULL DEFAULT 0");
        USER_COLUMNS.put("discoverable", "TINYINT(1) NOT NULL DEFAULT 1");
        USER_COLUMNS.put("likes_visible", "TINYINT(1) NOT NULL DEFAULT 1");
        USER_COLUMNS.put("open_to_work", "TINYINT(1) NOT NULL DEFAULT 0");
        USER_COLUMNS.put("pref_job_type", "VARCHAR(20) NULL");
        USER_COLUMNS.put("pref_city", "VARCHAR(80) NULL");
        USER_COLUMNS.put("pref_salary", "INT NULL");
        USER_COLUMNS.put("theme", "VARCHAR(10) NOT NULL DEFAULT 'light'");
        USER_COLUMNS.put("accent", "VARCHAR(10) NOT NULL DEFAULT 'purple'");
        USER_COLUMNS.put("text_size", "VARCHAR(4) NOT NULL DEFAULT 'md'");
        USER_COLUMNS.put("lang", "VARCHAR(2) NOT NULL DEFAULT 'en'");
        USER_COLUMNS.put("profile_done", "TINYINT(1) NOT NULL DEFAULT 0");
    }

    @Override
    public void contextInitialized(ServletContextEvent e) {
        try {
            int added = migrate();
            e.getServletContext().log("JobSite DB migration OK (" + added + " new columns)");
        } catch (SQLException ex) {
            e.getServletContext().log("JobSite DB migration FAILED. Did you run sql/schema.sql and is MySQL running?", ex);
        }
    }

    /** Returns how many columns were added. */
    public static int migrate() throws SQLException {
        int added = 0;
        try (Connection c = DBUtil.getConnection(); Statement st = c.createStatement()) {
            for (String sql : TABLES) st.executeUpdate(sql);
            Set<String> have = new HashSet<>();
            try (ResultSet rs = st.executeQuery("SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS "
                    + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users'")) {
                while (rs.next()) have.add(rs.getString(1).toLowerCase());
            }
            for (Map.Entry<String, String> col : USER_COLUMNS.entrySet()) {
                if (!have.contains(col.getKey())) {
                    st.executeUpdate("ALTER TABLE users ADD COLUMN " + col.getKey() + " " + col.getValue());
                    added++;
                }
            }
            // stronger password hashes are longer than the old ones (only changed once)
            try (ResultSet rs = st.executeQuery("SELECT CHARACTER_MAXIMUM_LENGTH FROM INFORMATION_SCHEMA.COLUMNS "
                    + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'password_hash'")) {
                if (rs.next() && rs.getInt(1) < 120) {
                    rs.close();
                    st.executeUpdate("ALTER TABLE users MODIFY password_hash VARCHAR(120) NOT NULL");
                }
            }
        }
        return added;
    }

    @Override
    public void contextDestroyed(ServletContextEvent e) { }
}
