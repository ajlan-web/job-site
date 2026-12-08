package com.jobsite.model;

import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

public class Job {
    private int id, employerId, salaryMin, salaryMax, applicantCount, matchPercent;
    private String title, description, jobType, location, requiredSkills, companyName;
    private Date lastDate;
    private boolean applied;                       // has the logged-in student already applied?
    private List<String> matchedSkills, missingSkills;   // for the student's skill match view

    private int score;
    private boolean prefMatch;
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    /** True when the job fits the student's saved job preferences. */
    public boolean isPrefMatch() { return prefMatch; }
    public void setPrefMatch(boolean prefMatch) { this.prefMatch = prefMatch; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getEmployerId() { return employerId; }
    public void setEmployerId(int employerId) { this.employerId = employerId; }
    public int getSalaryMin() { return salaryMin; }
    public void setSalaryMin(int salaryMin) { this.salaryMin = salaryMin; }
    public int getSalaryMax() { return salaryMax; }
    public void setSalaryMax(int salaryMax) { this.salaryMax = salaryMax; }
    public int getApplicantCount() { return applicantCount; }
    public void setApplicantCount(int applicantCount) { this.applicantCount = applicantCount; }
    public int getMatchPercent() { return matchPercent; }
    public void setMatchPercent(int matchPercent) { this.matchPercent = matchPercent; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = jobType; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(String requiredSkills) { this.requiredSkills = requiredSkills; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public Date getLastDate() { return lastDate; }
    public void setLastDate(Date lastDate) { this.lastDate = lastDate; }
    public boolean isApplied() { return applied; }
    public void setApplied(boolean applied) { this.applied = applied; }
    public List<String> getMatchedSkills() { return matchedSkills; }
    public void setMatchedSkills(List<String> matchedSkills) { this.matchedSkills = matchedSkills; }
    public List<String> getMissingSkills() { return missingSkills; }
    public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }

    /** A job is expired once its last date has passed (auto-expiry feature). */
    public boolean isExpired() {
        return lastDate != null && lastDate.toLocalDate().isBefore(LocalDate.now());
    }

    /** Days left to apply (0 = last day is today, negative = expired). */
    public long getDaysLeft() {
        return lastDate == null ? 0 : ChronoUnit.DAYS.between(LocalDate.now(), lastDate.toLocalDate());
    }

    public String getDeadlineLabel() {
        long d = getDaysLeft();
        if (d < 0) return "Expired";
        if (d == 0) return "Last day today";
        if (d == 1) return "1 day left";
        return d + " days left";
    }

    public String getTypeLabel() {
        if ("INTERNSHIP".equals(jobType)) return "Internship";
        if ("FULL_TIME".equals(jobType)) return "Full-time";
        if ("PART_TIME".equals(jobType)) return "Part-time";
        return jobType;
    }

    public static String formatSalary(int min, int max) {
        return "₹" + String.format(Locale.US, "%,d", min)
             + " – ₹" + String.format(Locale.US, "%,d", max) + " / month";
    }

    public String getSalaryLabel() {
        return formatSalary(salaryMin, salaryMax);
    }
}
