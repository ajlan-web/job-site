package com.jobsite.model;

public class Project {
    private int id, userId;
    private String title, description, techTags, link;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getTechTags() { return techTags; }
    public void setTechTags(String techTags) { this.techTags = techTags; }
    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
}
