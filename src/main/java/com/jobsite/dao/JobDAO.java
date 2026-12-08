package com.jobsite.dao;

import com.jobsite.model.Job;
import com.jobsite.model.User;
import com.jobsite.util.DBUtil;
import com.jobsite.util.SkillUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class JobDAO {

    private Job map(ResultSet rs) throws SQLException {
        Job j = new Job();
        j.setId(rs.getInt("id"));
        j.setEmployerId(rs.getInt("employer_id"));
        j.setTitle(rs.getString("title"));
        j.setDescription(rs.getString("description"));
        j.setJobType(rs.getString("job_type"));
        j.setLocation(rs.getString("location"));
        j.setSalaryMin(rs.getInt("salary_min"));
        j.setSalaryMax(rs.getInt("salary_max"));
        j.setRequiredSkills(rs.getString("required_skills"));
        j.setLastDate(rs.getDate("last_date"));
        return j;
    }

    public void create(Job j) throws SQLException {
        String sql = "INSERT INTO jobs(employer_id,title,description,job_type,location,salary_min,salary_max,required_skills,last_date) VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, j.getEmployerId());
            ps.setString(2, j.getTitle());
            ps.setString(3, j.getDescription());
            ps.setString(4, j.getJobType());
            ps.setString(5, j.getLocation());
            ps.setInt(6, j.getSalaryMin());
            ps.setInt(7, j.getSalaryMax());
            ps.setString(8, j.getRequiredSkills());
            ps.setDate(9, j.getLastDate());
            ps.executeUpdate();
        }
    }

    /** Edit a job (only the owner's job is changed). */
    public boolean update(Job j) throws SQLException {
        return DBUtil.update("UPDATE jobs SET title=?, description=?, job_type=?, location=?, salary_min=?, salary_max=?, "
            + "required_skills=?, last_date=? WHERE id=? AND employer_id=?",
            j.getTitle(), j.getDescription(), j.getJobType(), j.getLocation(), j.getSalaryMin(), j.getSalaryMax(),
            j.getRequiredSkills(), j.getLastDate(), j.getId(), j.getEmployerId()) > 0;
    }

    public List<Job> findByEmployer(int employerId) throws SQLException {
        String sql = "SELECT j.*, (SELECT COUNT(*) FROM applications a WHERE a.job_id=j.id) AS cnt "
                   + "FROM jobs j WHERE j.employer_id=? ORDER BY j.created_at DESC, j.id DESC";
        List<Job> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, employerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Job j = map(rs);
                    j.setApplicantCount(rs.getInt("cnt"));
                    list.add(j);
                }
            }
        }
        return list;
    }

    /** Returns the job only if it belongs to this employer. */
    public Job findOwned(int id, int employerId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM jobs WHERE id=? AND employer_id=?")) {
            ps.setInt(1, id);
            ps.setInt(2, employerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Close a job now by moving its last date to yesterday. */
    public void close(int id, int employerId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE jobs SET last_date = DATE_SUB(CURDATE(), INTERVAL 1 DAY) WHERE id=? AND employer_id=?")) {
            ps.setInt(1, id);
            ps.setInt(2, employerId);
            ps.executeUpdate();
        }
    }

    public void delete(int id, int employerId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM jobs WHERE id=? AND employer_id=?")) {
            ps.setInt(1, id);
            ps.setInt(2, employerId);
            ps.executeUpdate();
        }
    }

    /** Returns {activeJobs, totalApplicants, shortlisted}. */
    public int[] stats(int employerId) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            int active = count(c, "SELECT COUNT(*) FROM jobs WHERE employer_id=? AND last_date >= CURDATE()", employerId);
            int total = count(c, "SELECT COUNT(*) FROM applications a JOIN jobs j ON a.job_id=j.id WHERE j.employer_id=?", employerId);
            int shortlisted = count(c, "SELECT COUNT(*) FROM applications a JOIN jobs j ON a.job_id=j.id WHERE j.employer_id=? AND a.status IN ('SHORTLISTED','SELECTED')", employerId);
            return new int[] { active, total, shortlisted };
        }
    }

    private int count(Connection c, String sql, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // ====================== STUDENT SIDE ======================

    /** Job + company + "already applied?" + skill match for one student. */
    private Job mapForStudent(ResultSet rs, String studentSkills) throws SQLException {
        Job j = map(rs);
        j.setCompanyName(rs.getString("company"));
        j.setApplied(rs.getInt("applied") > 0);
        j.setMatchPercent(SkillUtil.matchPercent(studentSkills, j.getRequiredSkills()));
        j.setMatchedSkills(SkillUtil.matched(studentSkills, j.getRequiredSkills()));
        j.setMissingSkills(SkillUtil.missing(studentSkills, j.getRequiredSkills()));
        return j;
    }

    private static final String STUDENT_SELECT =
        "SELECT j.*, u.company_name AS company, "
      + "(SELECT COUNT(*) FROM applications a WHERE a.job_id=j.id AND a.student_id=?) AS applied "
      + "FROM jobs j JOIN users u ON j.employer_id=u.id WHERE 1=1";

    /** Browse jobs with filters. Empty / 0 filter = ignored. */
    public List<Job> browse(int studentId, String studentSkills, String q, String type,
                            String location, int minSalary, boolean includeExpired) throws SQLException {
        StringBuilder sql = new StringBuilder(STUDENT_SELECT);
        List<Object> params = new ArrayList<>();
        params.add(studentId);
        if (!includeExpired) sql.append(" AND j.last_date >= CURDATE()");
        if (q != null && !q.isEmpty()) {
            sql.append(" AND (j.title LIKE ? OR j.required_skills LIKE ? OR u.company_name LIKE ?)");
            for (int i = 0; i < 3; i++) params.add("%" + q + "%");
        }
        if (type != null && !type.isEmpty()) { sql.append(" AND j.job_type=?"); params.add(type); }
        if (location != null && !location.isEmpty()) { sql.append(" AND j.location LIKE ?"); params.add("%" + location + "%"); }
        if (minSalary > 0) { sql.append(" AND j.salary_max >= ?"); params.add(minSalary); }
        sql.append(" ORDER BY j.created_at DESC, j.id DESC");

        List<Job> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapForStudent(rs, studentSkills));
            }
        }
        return list;
    }

    /** Any job by id (expired ones too, so the page can say "expired"). Null if not found. */
    public Job findForStudent(int id, int studentId, String studentSkills) throws SQLException {
        String sql = STUDENT_SELECT + " AND j.id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapForStudent(rs, studentSkills) : null;
            }
        }
    }

    /**
     * Active jobs the student has not applied to yet, best first.
     * Score = skill match % + bonus points for the student's job preferences
     * (preferred job type +15, preferred city +10, salary at least the expected salary +10).
     */
    public List<Job> recommended(User student, int limit) throws SQLException {
        List<Job> out = new ArrayList<>();
        for (Job j : browse(student.getId(), student.getSkills(), "", "", "", 0, false)) {
            if (j.isApplied()) continue;
            int bonus = 0;
            boolean typeOk = student.getPrefJobType() != null && student.getPrefJobType().equals(j.getJobType());
            boolean cityOk = student.getPrefCity() != null && !student.getPrefCity().isEmpty()
                && j.getLocation().toLowerCase().contains(student.getPrefCity().toLowerCase());
            boolean payOk = student.getPrefSalary() != null && j.getSalaryMax() >= student.getPrefSalary();
            if (typeOk) bonus += 15;
            if (cityOk) bonus += 10;
            if (payOk) bonus += 10;
            j.setPrefMatch(typeOk || cityOk || payOk);
            j.setScore(j.getMatchPercent() + bonus);
            out.add(j);
        }
        out.sort(Comparator.comparingInt(Job::getScore).reversed());
        return out.size() > limit ? new ArrayList<>(out.subList(0, limit)) : out;
    }
}
