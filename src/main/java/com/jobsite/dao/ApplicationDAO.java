package com.jobsite.dao;

import com.jobsite.model.JobApplication;
import com.jobsite.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ApplicationDAO {

    /** Applicants of one job, best skill match first. */
    public List<JobApplication> findByJob(int jobId) throws SQLException {
        String sql = "SELECT a.*, u.name AS sname, u.email AS semail, u.phone AS sphone, u.skills AS sskills, u.open_to_work AS sopen, u.photo_ver AS sphoto, u.headline AS shead "
                   + "FROM applications a JOIN users u ON a.student_id=u.id "
                   + "WHERE a.job_id=? ORDER BY a.match_percent DESC, a.applied_at ASC";
        List<JobApplication> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JobApplication a = new JobApplication();
                    a.setId(rs.getInt("id"));
                    a.setJobId(rs.getInt("job_id"));
                    a.setStudentId(rs.getInt("student_id"));
                    a.setNote(rs.getString("note"));
                    a.setMatchPercent(rs.getInt("match_percent"));
                    a.setStatus(rs.getString("status"));
                    a.setAppliedAt(rs.getTimestamp("applied_at"));
                    a.setStudentName(rs.getString("sname"));
                    a.setStudentEmail(rs.getString("semail"));
                    a.setStudentPhone(rs.getString("sphone"));
                    a.setStudentSkills(rs.getString("sskills"));
                    a.setStudentOpenToWork(rs.getBoolean("sopen"));
                    a.setStudentPhotoVer(rs.getInt("sphoto"));
                    a.setStudentHeadline(rs.getString("shead"));
                    list.add(a);
                }
            }
        }
        return list;
    }

    /** When the employer opens the applicants page, new applications become "Viewed" (status tracker). */
    public void markViewed(int jobId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE applications SET status='VIEWED' WHERE job_id=? AND status='APPLIED'")) {
            ps.setInt(1, jobId);
            ps.executeUpdate();
        }
    }

    /** Update status, but only if the application is for a job owned by this employer. */
    public boolean updateStatus(int applicationId, int employerId, String status) throws SQLException {
        String sql = "UPDATE applications a JOIN jobs j ON a.job_id=j.id SET a.status=? WHERE a.id=? AND j.employer_id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, applicationId);
            ps.setInt(3, employerId);
            return ps.executeUpdate() > 0;
        }
    }

    // ====================== STUDENT SIDE ======================

    /** Student applies. Returns false if he had already applied to this job. */
    public boolean apply(int jobId, int studentId, String note, int matchPercent) throws SQLException {
        String sql = "INSERT INTO applications(job_id, student_id, note, match_percent) VALUES(?,?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            ps.setInt(2, studentId);
            ps.setString(3, note == null || note.isEmpty() ? null : note);
            ps.setInt(4, matchPercent);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) return false;   // duplicate (job_id, student_id)
            throw e;
        }
    }

    /** All applications of one student with job + company info, newest first. */
    public List<JobApplication> findByStudent(int studentId) throws SQLException {
        String sql = "SELECT a.*, j.title, j.job_type, j.location, j.salary_min, j.salary_max, j.last_date, "
                   + "u.company_name AS company "
                   + "FROM applications a JOIN jobs j ON a.job_id=j.id JOIN users u ON j.employer_id=u.id "
                   + "WHERE a.student_id=? ORDER BY a.applied_at DESC, a.id DESC";
        List<JobApplication> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JobApplication a = new JobApplication();
                    a.setId(rs.getInt("id"));
                    a.setJobId(rs.getInt("job_id"));
                    a.setStudentId(rs.getInt("student_id"));
                    a.setNote(rs.getString("note"));
                    a.setMatchPercent(rs.getInt("match_percent"));
                    a.setStatus(rs.getString("status"));
                    a.setAppliedAt(rs.getTimestamp("applied_at"));
                    a.setJobTitle(rs.getString("title"));
                    a.setCompanyName(rs.getString("company"));
                    a.setJobLocation(rs.getString("location"));
                    a.setJobType(rs.getString("job_type"));
                    a.setSalaryMin(rs.getInt("salary_min"));
                    a.setSalaryMax(rs.getInt("salary_max"));
                    a.setLastDate(rs.getDate("last_date"));
                    list.add(a);
                }
            }
        }
        return list;
    }

    /** Returns {applied, shortlisted, selected} for the student dashboard. */
    public int[] studentStats(int studentId) throws SQLException {
        String sql = "SELECT COUNT(*), "
                   + "COALESCE(SUM(status IN ('SHORTLISTED','SELECTED')),0), "
                   + "COALESCE(SUM(status='SELECTED'),0) "
                   + "FROM applications WHERE student_id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new int[] { rs.getInt(1), rs.getInt(2), rs.getInt(3) };
            }
        }
    }

    /** True if the student applied to any job of this employer (employers may then see a private profile). */
    public boolean hasAppliedTo(int studentId, int employerId) throws SQLException {
        return DBUtil.queryInt("SELECT COUNT(*) FROM applications a JOIN jobs j ON a.job_id=j.id "
            + "WHERE a.student_id=? AND j.employer_id=?", studentId, employerId) > 0;
    }
}
