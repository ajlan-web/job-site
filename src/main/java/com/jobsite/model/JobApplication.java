package com.jobsite.model;

import java.sql.Timestamp;

public class JobApplication {
    private int id, jobId, studentId, matchPercent, salaryMin, salaryMax;
    private String studentName, studentEmail, studentPhone, studentSkills, note, status;
    private String jobTitle, companyName, jobLocation, jobType;
    private java.sql.Date lastDate;
    private Timestamp appliedAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getJobId() { return jobId; }
    public void setJobId(int jobId) { this.jobId = jobId; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public int getMatchPercent() { return matchPercent; }
    public void setMatchPercent(int matchPercent) { this.matchPercent = matchPercent; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
    public String getStudentPhone() { return studentPhone; }
    public void setStudentPhone(String studentPhone) { this.studentPhone = studentPhone; }
    public String getStudentSkills() { return studentSkills; }
    public void setStudentSkills(String studentSkills) { this.studentSkills = studentSkills; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Timestamp getAppliedAt() { return appliedAt; }
    public void setAppliedAt(Timestamp appliedAt) { this.appliedAt = appliedAt; }

    // ---- job info (used on the student's "My Applications" page) ----
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getJobLocation() { return jobLocation; }
    public void setJobLocation(String jobLocation) { this.jobLocation = jobLocation; }
    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = jobType; }
    public int getSalaryMin() { return salaryMin; }
    public void setSalaryMin(int salaryMin) { this.salaryMin = salaryMin; }
    public int getSalaryMax() { return salaryMax; }
    public void setSalaryMax(int salaryMax) { this.salaryMax = salaryMax; }
    public java.sql.Date getLastDate() { return lastDate; }
    public void setLastDate(java.sql.Date lastDate) { this.lastDate = lastDate; }

    public String getSalaryLabel() { return Job.formatSalary(salaryMin, salaryMax); }

    public String getTypeLabel() {
        if ("INTERNSHIP".equals(jobType)) return "Internship";
        if ("FULL_TIME".equals(jobType)) return "Full-time";
        if ("PART_TIME".equals(jobType)) return "Part-time";
        return jobType;
    }

    /** Status tracker: how many steps are done. Applied=1, Viewed=2, Shortlisted=3, Selected/Rejected=4 */
    public int getStep() {
        switch (status) {
            case "APPLIED": return 1;
            case "VIEWED": return 2;
            case "SHORTLISTED": return 3;
            case "SELECTED": case "REJECTED": return 4;
            default: return 1;
        }
    }

    public boolean isRejected() { return "REJECTED".equals(status); }

    /** Contact details are hidden until the employer shortlists the student (anti-spam feature). */
    public boolean isContactVisible() {
        return "SHORTLISTED".equals(status) || "SELECTED".equals(status);
    }

    public String getAppliedLabel() {
        return appliedAt == null ? "" : appliedAt.toLocalDateTime()
            .format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", java.util.Locale.ENGLISH));
    }

    public String getStatusLabel() {
        switch (status) {
            case "APPLIED": return "Applied";
            case "VIEWED": return "Viewed";
            case "SHORTLISTED": return "Shortlisted";
            case "SELECTED": return "Selected";
            case "REJECTED": return "Rejected";
            default: return status;
        }
    }

    public String getBadgeClass() {
        switch (status) {
            case "SHORTLISTED": case "SELECTED": return "b-green";
            case "REJECTED": return "b-red";
            case "VIEWED": return "b-yellow";
            default: return "b-blue";
        }
    }

    // v5: extra applicant info for the employer
    private boolean studentOpenToWork;
    private int studentPhotoVer;
    private String studentHeadline;
    public boolean isStudentOpenToWork() { return studentOpenToWork; }
    public void setStudentOpenToWork(boolean v) { this.studentOpenToWork = v; }
    public int getStudentPhotoVer() { return studentPhotoVer; }
    public void setStudentPhotoVer(int v) { this.studentPhotoVer = v; }
    public String getStudentHeadline() { return studentHeadline; }
    public void setStudentHeadline(String v) { this.studentHeadline = v; }
}
