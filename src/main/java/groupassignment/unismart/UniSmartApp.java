package groupassignment.unismart;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.ArrayList;

public class UniSmartApp extends Application {

    private FileDataStore dataStore;

    private AuthService authService;
    private DocumentService documentService;
    private BlogService blogService;
    private ChatService chatService;
    private DashboardService dashboardService;

    @Override
    public void start(Stage primaryStage) {

        dataStore = new FileDataStore("data");

        authService = new AuthService(dataStore.loadAccounts());
        documentService = new DocumentService(dataStore.loadDocuments());

        // ✅ FIXED: Passed 'dataStore' as the first argument
        blogService = new BlogService(dataStore, dataStore.loadBlogs());

        chatService = new ChatService(new ArrayList<>(), documentService);

        dashboardService = new DashboardService(authService, documentService, blogService, chatService);

        LoginView loginView = new LoginView(primaryStage,
                dataStore, authService, documentService, blogService, chatService, dashboardService);

        Scene scene = new Scene(loginView.getRoot(), 1100, 700);

        primaryStage.setTitle("UniSmart");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}