package com.jobsite.dao;

import com.jobsite.model.Thought;
import com.jobsite.util.DBUtil;
import java.sql.*;
import java.util.*;

public class ThoughtDAO {

    private static final String SELECT =
        "SELECT t.id, t.user_id, t.content, t.created_at, u.name, u.company_name, u.role, u.username, u.photo_ver, u.likes_visible, "
      + "(SELECT COUNT(*) FROM likes l WHERE l.thought_id=t.id) AS lc, "
      + "(SELECT COUNT(*) FROM likes l WHERE l.thought_id=t.id AND l.user_id=?) AS mine "
      + "FROM thoughts t JOIN users u ON t.user_id=u.id ";
    private static final String ORDER = " ORDER BY t.created_at DESC, t.id DESC LIMIT 50";

    public void create(int userId, String content, String tagsColumn) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO thoughts(user_id,content,tags) VALUES(?,?,?)")) {
            ps.setInt(1, userId);
            ps.setString(2, content);
            ps.setString(3, tagsColumn);
            ps.executeUpdate();
        }
    }

    /** Thoughts of private accounts are shown only to their accepted followers (and the author). */
    private static final String VISIBLE =
        "(u.is_private=0 OR t.user_id=? OR EXISTS (SELECT 1 FROM follows f WHERE f.follower_id=? AND f.following_id=t.user_id AND f.status='ACCEPTED'))";

    /**
     * Latest thoughts. If tag != null only thoughts with that hashtag.
     * followingOnly = only my own thoughts and thoughts of people I follow.
     */
    public List<Thought> feed(int viewerId, String tag, boolean followingOnly) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE ").append(VISIBLE);
        List<Object> p = new ArrayList<>(Arrays.asList(viewerId, viewerId, viewerId));
        if (followingOnly) {
            sql.append(" AND (t.user_id=? OR EXISTS (SELECT 1 FROM follows f2 WHERE f2.follower_id=? AND f2.following_id=t.user_id AND f2.status='ACCEPTED'))");
            p.add(viewerId);
            p.add(viewerId);
        }
        if (tag != null) { sql.append(" AND t.tags LIKE ?"); p.add("%," + tag + ",%"); }
        return run(sql + ORDER, p.toArray());
    }

    public List<Thought> byUser(int viewerId, int userId) throws SQLException {
        return run(SELECT + "WHERE t.user_id=?" + ORDER, viewerId, userId);
    }

    public int countByUser(int userId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM thoughts WHERE user_id=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        }
    }

    private List<Thought> run(String sql, Object... params) throws SQLException {
        List<Thought> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Thought t = new Thought();
                    t.setId(rs.getInt("id"));
                    t.setUserId(rs.getInt("user_id"));
                    t.setContent(rs.getString("content"));
                    t.setCreatedAt(rs.getTimestamp("created_at"));
                    String role = rs.getString("role");
                    String company = rs.getString("company_name");
                    boolean useCompany = "EMPLOYER".equals(role) && company != null && !company.trim().isEmpty();
                    t.setAuthorName(useCompany ? company : rs.getString("name"));
                    t.setAuthorRole(role);
                    t.setAuthorUsername(rs.getString("username"));
                    t.setAuthorPhotoVer(rs.getInt("photo_ver"));
                    t.setLikesVisible(rs.getBoolean("likes_visible"));
                    t.setLikeCount(rs.getInt("lc"));
                    t.setLikedByMe(rs.getInt("mine") > 0);
                    list.add(t);
                }
            }
        }
        return list;
    }

    /** Like if not liked yet, otherwise remove the like. */
    public void toggleLike(int thoughtId, int userId) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            int removed;
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM likes WHERE thought_id=? AND user_id=?")) {
                ps.setInt(1, thoughtId);
                ps.setInt(2, userId);
                removed = ps.executeUpdate();
            }
            if (removed == 0) {
                // you can only like a thought you are allowed to see
                try (PreparedStatement ps = c.prepareStatement("INSERT IGNORE INTO likes(thought_id,user_id) "
                        + "SELECT t.id, ? FROM thoughts t JOIN users u ON t.user_id=u.id WHERE t.id=? AND " + VISIBLE)) {
                    DBUtil.bind(ps, userId, thoughtId, userId, userId);
                    ps.executeUpdate();
                }
            }
        }
    }

    /** Only the author can delete their own thought. */
    public void delete(int thoughtId, int userId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM thoughts WHERE id=? AND user_id=?")) {
            ps.setInt(1, thoughtId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    /** Most used hashtags in the latest 300 thoughts: list of (tag, count). */
    public List<Map.Entry<String, Integer>> trendingTags(int limit) throws SQLException {
        Map<String, Integer> counts = new HashMap<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT tags FROM thoughts WHERE tags<>'' ORDER BY id DESC LIMIT 300");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                for (String tag : rs.getString(1).split(",")) {
                    if (!tag.isEmpty()) counts.merge(tag, 1, Integer::sum);
                }
            }
        }
        List<Map.Entry<String, Integer>> list = new ArrayList<>(counts.entrySet());
        list.sort((a, b) -> b.getValue() != a.getValue().intValue() ? b.getValue() - a.getValue() : a.getKey().compareTo(b.getKey()));
        return list.size() > limit ? new ArrayList<>(list.subList(0, limit)) : list;
    }
}
