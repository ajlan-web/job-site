package com.jobsite.dao;

import com.jobsite.model.Project;
import com.jobsite.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProjectDAO {

    public void create(Project p) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO projects(user_id,title,description,tech_tags,link) VALUES(?,?,?,?,?)")) {
            ps.setInt(1, p.getUserId());
            ps.setString(2, p.getTitle());
            ps.setString(3, p.getDescription());
            ps.setString(4, p.getTechTags());
            ps.setString(5, p.getLink());
            ps.executeUpdate();
        }
    }

    public List<Project> byUser(int userId) throws SQLException {
        List<Project> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM projects WHERE user_id=? ORDER BY created_at DESC, id DESC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Project p = new Project();
                    p.setId(rs.getInt("id"));
                    p.setUserId(rs.getInt("user_id"));
                    p.setTitle(rs.getString("title"));
                    p.setDescription(rs.getString("description"));
                    p.setTechTags(rs.getString("tech_tags"));
                    p.setLink(rs.getString("link"));
                    list.add(p);
                }
            }
        }
        return list;
    }

    public void delete(int id, int userId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM projects WHERE id=? AND user_id=?")) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }
}
