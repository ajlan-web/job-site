package com.jobsite.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Database connection settings.
 * Default: local MySQL, user root, empty password (Homebrew default).
 * To change them without touching code, edit src/main/resources/db.properties
 * or set environment variables JOBSITE_DB_URL / JOBSITE_DB_USER / JOBSITE_DB_PASS.
 */
public class DBUtil {
    private static final String URL, USER, PASS;

    static {
        Properties p = new Properties();
        try (InputStream in = DBUtil.class.getResourceAsStream("/db.properties")) {
            if (in != null) p.load(in);
        } catch (Exception ignored) { }
        URL = pick("JOBSITE_DB_URL", p.getProperty("db.url",
              "jdbc:mysql://localhost:3306/jobsite?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata&characterEncoding=UTF-8"));
        USER = pick("JOBSITE_DB_USER", p.getProperty("db.user", "root"));
        PASS = pick("JOBSITE_DB_PASS", p.getProperty("db.password", ""));
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch (ClassNotFoundException e) { /* another JDBC driver on the classpath registers itself */ }
    }

    private static String pick(String env, String fallback) {
        String v = System.getenv(env);
        if (v == null) v = System.getProperty(env);
        return v == null ? fallback : v;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    /** Small helper for INSERT / UPDATE / DELETE with ? parameters. Returns affected rows. */
    public static int update(String sql, Object... params) throws SQLException {
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }

    /** Runs a COUNT(*) style query and returns the first column (0 if no row). */
    public static int queryInt(String sql, Object... params) throws SQLException {
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        }
    }

    public static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
    }
}
