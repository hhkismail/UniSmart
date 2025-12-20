package groupassignment.unismart;

import java.time.LocalDateTime;

public class BlogPost {

    private String postId;
    private String authorUserId;
    private String authorName; // ✅ FIXED: Added authorName
    private String title;
    private String content;
    private LocalDateTime createdAt;
    private BlogStatus status;

    // ✅ FIXED: Updated constructor to include authorName and status
    public BlogPost(String postId, String authorUserId, String authorName,
                    String title, String content,
                    BlogStatus status, LocalDateTime createdAt) {
        this.postId = postId;
        this.authorUserId = authorUserId;
        this.authorName = authorName;
        this.title = title;
        this.content = content;
        this.createdAt = createdAt;
        this.status = status;
    }

    public String getPostId() {
        return postId;
    }

    public String getAuthorUserId() {
        return authorUserId;
    }

    // ✅ FIXED: Added getter
    public String getAuthorName() {
        return authorName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public BlogStatus getStatus() {
        return status;
    }

    public void setStatus(BlogStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "BlogPost[id=" + postId
                + ", title=" + title
                + ", status=" + status + "]";
    }
}