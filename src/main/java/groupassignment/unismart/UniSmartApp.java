package groupassignment.unismart;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.io.IOException;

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

        // Automatically load documents from uploads folder
        int loadedCount = documentService.loadDocumentsFromUploadsFolder();
        if (loadedCount > 0) {
            // Save newly loaded documents to persist them
            dataStore.saveDocuments(documentService.getAllDocuments());
            System.out.println("💾 Saved " + loadedCount + " new document(s) to data store");
        }

        // ✅ FIXED: Passed 'dataStore' as the first argument
        blogService = new BlogService(dataStore, dataStore.loadBlogs());

        chatService = new ChatService(new ArrayList<>(), documentService);

        dashboardService = new DashboardService(authService, documentService, blogService, chatService);
        
        // Initialize ServiceManager with all services
        ServiceManager.getInstance().initialize(
            dataStore, authService, documentService, blogService, chatService, dashboardService
        );

        // Use FXML for login screen
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("RoleInterface.fxml"));
            Scene scene = new Scene(loader.load(), 800, 500);
            primaryStage.setTitle("UniSmart - Welcome");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (IOException e) {
            System.err.println("Error loading RoleInterface.fxml: " + e.getMessage());
            e.printStackTrace();
            // Fallback to programmatic view if FXML fails
            LoginView loginView = new LoginView(primaryStage,
                    dataStore, authService, documentService, blogService, chatService, dashboardService);
            Scene scene = new Scene(loginView.getRoot(), 1100, 700);
            primaryStage.setTitle("UniSmart");
            primaryStage.setScene(scene);
            primaryStage.show();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}