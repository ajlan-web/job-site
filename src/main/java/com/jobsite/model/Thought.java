package com.jobsite.model;

import com.jobsite.util.HashtagUtil;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Thought {
    private int id, userId, likeCount, authorPhotoVer;
    private String content, authorName, authorRole, authorUsername;
    private boolean likedByMe;
    private Timestamp createdAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public String getAuthorRole() { return authorRole; }
    public void setAuthorRole(String authorRole) { this.authorRole = authorRole; }
    private boolean likesVisible = true;
    /** The author can hide like counts on their thoughts (Settings > Privacy). */
    public boolean isLikesVisible() { return likesVisible; }
    public void setLikesVisible(boolean v) { this.likesVisible = v; }
    public String getAuthorUsername() { return authorUsername; }
    public void setAuthorUsername(String v) { this.authorUsername = v; }
    public int getAuthorPhotoVer() { return authorPhotoVer; }
    public void setAuthorPhotoVer(int v) { this.authorPhotoVer = v; }
    public boolean isLikedByMe() { return likedByMe; }
    public void setLikedByMe(boolean likedByMe) { this.likedByMe = likedByMe; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    /** Already HTML-safe (escaped + hashtag links). Print it without c:out. */
    public String getContentHtml() { return HashtagUtil.toHtml(content); }

    public String getInitial() {
        return (authorName == null || authorName.isEmpty()) ? "?" : authorName.substring(0, 1).toUpperCase();
    }

    public String getTimeLabel() {
        return createdAt == null ? "" : createdAt.toLocalDateTime()
            .format(DateTimeFormatter.ofPattern("dd MMM, hh:mm a", Locale.ENGLISH));
    }
}
