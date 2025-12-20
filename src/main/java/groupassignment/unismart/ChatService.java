package groupassignment.unismart;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class ChatService {

    private ArrayList<ChatMessage> messages;
    private Document lastSourcedDocument;

    // ✅ NEW: The AI Engine
    private RagEngine ragEngine;
    private DocumentService documentService; // For finding matching documents

    // ================= CONSTRUCTOR =================
    public ChatService(ArrayList<ChatMessage> messages) {
        this(messages, null);
    }

    public ChatService(ArrayList<ChatMessage> messages, DocumentService documentService) {
        if (messages == null) {
            this.messages = new ArrayList<>();
        } else {
            this.messages = messages;
        }
        
        this.documentService = documentService;

        // ✅ Initialize AI Engine
        try {
            this.ragEngine = new RagEngine();
        } catch (Exception e) {
            System.err.println("❌ Failed to start AI Engine: " + e.getMessage());
            e.printStackTrace();
            this.ragEngine = null;
        }
    }

    // ================= GETTERS =================
    public ArrayList<ChatMessage> getAllMessages() {
        return messages;
    }

    public Document getLastSourcedDocument() {
        return lastSourcedDocument;
    }

    public void addMessage(ChatMessage msg) {
        if (msg != null) {
            messages.add(msg);
        }
    }

    public ArrayList<ChatMessage> getMessagesByConversation(String conversationId) {
        ArrayList<ChatMessage> result = new ArrayList<>();
        if (conversationId == null) return result;
        for (ChatMessage m : messages) {
            if (conversationId.equals(m.getConversationId())) {
                result.add(m);
            }
        }
        return result;
    }

    // ================= AI RESPONSE LOGIC =================
    public ChatResponse generateResponse(String question) {
        System.out.println("📨 ChatService.generateResponse called with: " + question);
        
        String aiText;
        Document sourceDoc = null;

        if (ragEngine != null) {
            System.out.println("✅ RagEngine is available, calling ask()...");
            // ✅ Use the AI to answer
            aiText = ragEngine.ask(question);
            System.out.println("✅ RagEngine.ask() returned: " + (aiText != null ? aiText.substring(0, Math.min(100, aiText.length())) + "..." : "null"));
            
            // Find matching document based on question
            if (documentService != null && aiText != null && !aiText.contains("AI Engine is not initialized")) {
                sourceDoc = documentService.findBestMatch(question);
                if (sourceDoc != null) {
                    System.out.println("📄 Found matching document: " + sourceDoc.getTitle());
                } else {
                    System.out.println("ℹ️ No matching document found for question");
                }
            }
        } else {
            System.err.println("❌ RagEngine is null!");
            aiText = "AI is not active. Please check your API Key and data folder.";
        }

        // Update state
        this.lastSourcedDocument = sourceDoc;

        ChatMessage aiMsg = new ChatMessage(
                "AI-" + System.currentTimeMillis(),
                "default",
                "",
                MessageRole.AI,
                aiText,
                LocalDateTime.now()
        );

        System.out.println("✅ Returning ChatResponse with message: " + (aiMsg.getContent() != null ? aiMsg.getContent().substring(0, Math.min(50, aiMsg.getContent().length())) + "..." : "null"));
        return new ChatResponse(aiMsg, sourceDoc);
    }

    public void saveToFile(FileDataStore store) {
        // Stub
    }

    /**
     * Reloads the RAG engine to pick up new documents
     */
    public void reloadRagEngine() {
        if (ragEngine != null) {
            ragEngine.reload();
        } else {
            // If engine was never initialized, try to initialize it now
            try {
                this.ragEngine = new RagEngine();
            } catch (Exception e) {
                System.err.println("❌ Failed to reload RAG Engine: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    public static class ChatResponse {
        private ChatMessage aiMessage;
        private Document sourcedDocument;

        public ChatResponse(ChatMessage aiMessage, Document sourcedDocument) {
            this.aiMessage = aiMessage;
            this.sourcedDocument = sourcedDocument;
        }

        public ChatMessage getAiMessage() { return aiMessage; }
        public Document getSourcedDocument() { return sourcedDocument; }
    }
}