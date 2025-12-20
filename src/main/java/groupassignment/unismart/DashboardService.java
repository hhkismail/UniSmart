package groupassignment.unismart;

import java.util.ArrayList;
import java.util.HashSet;

public class DashboardService {

    private AuthService authService;
    private DocumentService documentService;
    private BlogService blogService;
    private ChatService chatService;

    public DashboardService(AuthService authService,
                            DocumentService documentService,
                            BlogService blogService,
                            ChatService chatService) {
        this.authService = authService;
        this.documentService = documentService;
        this.blogService = blogService;
        this.chatService = chatService;
    }

    public int getTotalUsers() {
        return authService.getAllAccounts().size();
    }

    public int getTotalDocuments() {
        return documentService.getAllDocuments().size();
    }

    public int getTotalBlogPosts() {
        return blogService.getAllPosts().size();
    }

    public int getPendingBlogPostsCount() {
        return blogService.getPostsByStatus(BlogStatus.PENDING).size();
    }

    public int getTotalChatsCount() {
        HashSet<String> conversationIds = new HashSet<>();

        ArrayList<ChatMessage> all = chatService.getAllMessages();

        for (int i = 0; i < all.size(); i++) {
            conversationIds.add(all.get(i).getConversationId());
        }

        return conversationIds.size();
    }
}
