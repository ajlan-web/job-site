package com.jobsite.model;

import java.sql.Date;
import java.time.LocalDate;
import java.time.Period;

public class User {
    private int id, photoVer;
    private String name, email, passwordHash, salt, role, companyName, skills, phone, bio;
    // v5 profile ("bio data")
    private String username, headline, city, gender, college, degree, languages, github, linkedin, portfolio,
                   industry, companySize, website;
    private Date dob;
    private Integer gradYear, prefSalary;
    // v5 settings
    private boolean privateAccount, showEmail, showPhone, discoverable = true, likesVisible = true, openToWork, profileDone;
    private String prefJobType, prefCity, theme = "light", accent = "purple", textSize = "md", lang = "en";
    // filled only in people lists: null / PENDING / ACCEPTED
    private String followStatus;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String p) { this.passwordHash = p; }
    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String c) { this.companyName = c; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public Date getDob() { return dob; }
    public void setDob(Date dob) { this.dob = dob; }
    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }
    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }
    public Integer getGradYear() { return gradYear; }
    public void setGradYear(Integer gradYear) { this.gradYear = gradYear; }
    public String getLanguages() { return languages; }
    public void setLanguages(String languages) { this.languages = languages; }
    public String getGithub() { return github; }
    public void setGithub(String github) { this.github = github; }
    public String getLinkedin() { return linkedin; }
    public void setLinkedin(String linkedin) { this.linkedin = linkedin; }
    public String getPortfolio() { return portfolio; }
    public void setPortfolio(String portfolio) { this.portfolio = portfolio; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public String getCompanySize() { return companySize; }
    public void setCompanySize(String companySize) { this.companySize = companySize; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public int getPhotoVer() { return photoVer; }
    public void setPhotoVer(int photoVer) { this.photoVer = photoVer; }

    public boolean isPrivateAccount() { return privateAccount; }
    public void setPrivateAccount(boolean v) { this.privateAccount = v; }
    public boolean isShowEmail() { return showEmail; }
    public void setShowEmail(boolean v) { this.showEmail = v; }
    public boolean isShowPhone() { return showPhone; }
    public void setShowPhone(boolean v) { this.showPhone = v; }
    public boolean isDiscoverable() { return discoverable; }
    public void setDiscoverable(boolean v) { this.discoverable = v; }
    public boolean isLikesVisible() { return likesVisible; }
    public void setLikesVisible(boolean v) { this.likesVisible = v; }
    public boolean isOpenToWork() { return openToWork; }
    public void setOpenToWork(boolean v) { this.openToWork = v; }
    public boolean isProfileDone() { return profileDone; }
    public void setProfileDone(boolean v) { this.profileDone = v; }
    public String getPrefJobType() { return prefJobType; }
    public void setPrefJobType(String v) { this.prefJobType = v; }
    public String getPrefCity() { return prefCity; }
    public void setPrefCity(String v) { this.prefCity = v; }
    public Integer getPrefSalary() { return prefSalary; }
    public void setPrefSalary(Integer v) { this.prefSalary = v; }
    public String getTheme() { return theme; }
    public void setTheme(String v) { this.theme = v; }
    public String getAccent() { return accent; }
    public void setAccent(String v) { this.accent = v; }
    public String getTextSize() { return textSize; }
    public void setTextSize(String v) { this.textSize = v; }
    public String getLang() { return lang; }
    public void setLang(String v) { this.lang = v; }
    public String getFollowStatus() { return followStatus; }
    public void setFollowStatus(String v) { this.followStatus = v; }

    /** Company name for employers, personal name for students. */
    public String getDisplayName() {
        return (isEmployer() && companyName != null && !companyName.trim().isEmpty()) ? companyName : name;
    }
    public String getInitial() {
        String d = getDisplayName();
        return (d == null || d.isEmpty()) ? "?" : d.substring(0, 1).toUpperCase();
    }
    public boolean isStudent() { return "STUDENT".equals(role); }
    public boolean isEmployer() { return "EMPLOYER".equals(role); }
    public boolean isHasPhoto() { return photoVer > 0; }
    public Integer getAge() {
        return dob == null ? null : Period.between(dob.toLocalDate(), LocalDate.now()).getYears();
    }
    public String getDobValue() { return dob == null ? "" : dob.toString(); }
    /** How much of the bio data is filled (for the "profile strength" bar). */
    public int getCompletion() {
        String[] common = {username, headline, city, bio, phone};
        String[] extra = isStudent()
            ? new String[]{college, degree, skills, languages, github, linkedin, dob == null ? null : "x"}
            : new String[]{companyName, industry, companySize, website, linkedin};
        int filled = photoVer > 0 ? 1 : 0, total = 1 + common.length + extra.length;
        for (String s : common) if (s != null && !s.trim().isEmpty()) filled++;
        for (String s : extra) if (s != null && !s.trim().isEmpty()) filled++;
        return Math.round(filled * 100f / total);
    }
}
