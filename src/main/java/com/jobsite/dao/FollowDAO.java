package com.jobsite.dao;

import com.jobsite.util.DBUtil;
import java.sql.*;

/**
 * Follow system, Instagram style.
 * Public account: follow = ACCEPTED immediately.
 * Private account: follow = PENDING request; the owner can accept or decline.
 */
public class FollowDAO {

    /** null (not following) / "PENDING" / "ACCEPTED" */
    public String status(int followerId, int followingId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT status FROM follows WHERE follower_id=? AND following_id=?")) {
            ps.setInt(1, followerId);
            ps.setInt(2, followingId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getString(1) : null; }
        }
    }

    /** Follows (or sends a request to) the target. Returns the new status. */
    public String follow(int followerId, int followingId) throws SQLException {
        if (followerId == followingId) return null;
        int isPrivate = DBUtil.queryInt("SELECT is_private FROM users WHERE id=?", followingId);
        String status = isPrivate == 1 ? "PENDING" : "ACCEPTED";
        DBUtil.update("INSERT IGNORE INTO follows(follower_id,following_id,status) "
                    + "SELECT ?,?,? FROM users WHERE id=?", followerId, followingId, status, followingId);
        return status(followerId, followingId);
    }

    /** Unfollow, or cancel a request that is still pending. */
    public void unfollow(int followerId, int followingId) throws SQLException {
        DBUtil.update("DELETE FROM follows WHERE follower_id=? AND following_id=?", followerId, followingId);
    }

    public boolean accept(int ownerId, int requesterId) throws SQLException {
        return DBUtil.update("UPDATE follows SET status='ACCEPTED' WHERE follower_id=? AND following_id=? AND status='PENDING'",
            requesterId, ownerId) > 0;
    }

    /** Decline a request, or remove someone who already follows you. */
    public void removeFollower(int ownerId, int followerId) throws SQLException {
        DBUtil.update("DELETE FROM follows WHERE follower_id=? AND following_id=?", followerId, ownerId);
    }

    /** When a private account becomes public, everyone who was waiting gets in. */
    public void acceptAll(int ownerId) throws SQLException {
        DBUtil.update("UPDATE follows SET status='ACCEPTED' WHERE following_id=? AND status='PENDING'", ownerId);
    }

    public int followerCount(int userId) throws SQLException {
        return DBUtil.queryInt("SELECT COUNT(*) FROM follows WHERE following_id=? AND status='ACCEPTED'", userId);
    }

    public int followingCount(int userId) throws SQLException {
        return DBUtil.queryInt("SELECT COUNT(*) FROM follows WHERE follower_id=? AND status='ACCEPTED'", userId);
    }
}
