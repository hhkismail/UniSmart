package groupassignment.unismart;

import java.time.LocalDateTime;

public class Document {

    private String documentId;
    private String title;
    private String category;
    private String description;
    private String contentPath;
    private String authorUserId;
    private LocalDateTime createdAt;

    public Document(String documentId,
                    String title,
                    String category,
                    String description,
                    String contentPath,
                    String authorUserId,
                    LocalDateTime createdAt) {

        this.documentId = documentId;
        this.title = title;
        this.category = category;
        this.description = description;
        this.contentPath = contentPath;
        this.authorUserId = authorUserId;
        this.createdAt = createdAt;
    }

    public String getDocumentId() {
        return documentId;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    // ✅ REQUIRED for AI Chat response
    public String getDescription() {
        return description;
    }

    public String getContentPath() {
        return contentPath;
    }

    public String getAuthorUserId() {
        return authorUserId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setContentPath(String contentPath) {
        this.contentPath = contentPath;
    }

    @Override
    public String toString() {
        return "Document[id=" + documentId + ", title=" + title + ", category=" + category + "]";
    }
}
