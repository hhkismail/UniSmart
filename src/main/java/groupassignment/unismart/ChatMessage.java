package groupassignment.unismart;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class ChatMessage {

    private String messageId;
    private String conversationId;
    private String senderUserId; // null or empty if AI
    private MessageRole role;
    private String content;
    private LocalDateTime sentAt;
    private ArrayList<String> sourceDocumentIds;  // store document ids used as sources for the answer

    public ChatMessage(String messageId, String conversationId,
                       String senderUserId, MessageRole role,
                       String content, LocalDateTime sentAt) {
        this.messageId = messageId;
        this.conversationId = conversationId;
        this.senderUserId = senderUserId;
        this.role = role;
        this.content = content;
        this.sentAt = sentAt;
        this.sourceDocumentIds = new ArrayList<>();
    }

    public String getMessageId() {
        return messageId;
    }

    public String getConversationId() {
        return conversationId;
    }

    public String getSenderUserId() {
        return senderUserId;
    }

    public MessageRole getRole() {
        return role;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public ArrayList<String> getSourceDocumentIds() {
        return sourceDocumentIds;
    }

    public void addSourceDocumentId(String documentId) {
        if (documentId != null && !documentId.trim().isEmpty()) {
            sourceDocumentIds.add(documentId.trim());
        }
    }

    @Override
    public String toString() {
        return "ChatMessage[id=" + messageId
                + ", role=" + role
                + ", content=" + content + "]";
    }
}

