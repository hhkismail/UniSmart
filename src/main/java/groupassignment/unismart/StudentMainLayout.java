package groupassignment.unismart;

import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.collections.ObservableList;

public class StudentMainLayout {

    // Singleton instance for controllers to access
    private static StudentMainLayout instance;

    private BorderPane root;

    private Stage stage;

    private FileDataStore dataStore;
    private AuthService authService;
    private DocumentService documentService;
    private BlogService blogService;
    private ChatService chatService;
    private DashboardService dashboardService;

    private Student student;

    private StackPane contentArea;

    private Button btnHome;
    private Button btnChat;
    private Button btnDocuments;
    private Button btnBlogs;
    private Button btnSettings;

    // ✅ Keep ONE chat view instance so Home can send questions to it
    private StudentAIChatView chatView;

    public StudentMainLayout(Stage stage,
                             FileDataStore dataStore,
                             AuthService authService,
                             DocumentService documentService,
                             BlogService blogService,
                             ChatService chatService,
                             DashboardService dashboardService,
                             Student student) {

        // Set singleton instance
        instance = this;

        this.stage = stage;

        this.dataStore = dataStore;
        this.authService = authService;
        this.documentService = documentService;
        this.blogService = blogService;
        this.chatService = chatService;
        this.dashboardService = dashboardService;

        this.student = student;

        buildUI();
        hookEvents();

        // ✅ create once
        chatView = new StudentAIChatView(dataStore, chatService, documentService);

        // ✅ FIXED: Removed stray "default" keyword
        showHome();
        highlight(btnHome);
    }

    /**
     * Get the singleton instance for controllers to access navigation
     */
    public static StudentMainLayout getInstance() {
        return instance;
    }

    public Parent getRoot() {
        return root;
    }

    private void buildUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #FFFFFF;");

        root.setTop(buildHeader());
        root.setLeft(buildSidebar());
        root.setCenter(buildContentArea());
    }

    private HBox buildHeader() {
        // Match HomePage.fxml styling
        Label lblBrand = new Label("UniSmart");
        lblBrand.setStyle("-fx-text-fill: white; -fx-font-size: 36px; -fx-font-style: italic;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // User info box with circle avatar (matching HomePage.fxml)
        Circle avatarCircle = new Circle(20.0);
        avatarCircle.setFill(Color.WHITE);
        
        // Display format: "Student Id: value Name: value"
        String displayText = "Student Id: " + student.getStudentID() + " Name: " + student.getName();
        Label lblName = new Label(displayText);
        lblName.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        HBox userBox = new HBox(10);
        userBox.setAlignment(Pos.CENTER);
        userBox.getChildren().addAll(avatarCircle, lblName);

        HBox header = new HBox();
        header.getChildren().addAll(lblBrand, spacer, userBox);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 30, 0, 30));
        header.setPrefHeight(80);
        header.setStyle("-fx-background-color: #404040;");

        return header;
    }

    private VBox buildSidebar() {
        // Match HomePage.fxml styling
        btnHome = createNavButton("Home");
        btnChat = createNavButton("AI Chat Assistance");
        btnDocuments = createNavButton("Documents");
        btnBlogs = createNavButton("Blogs");
        btnSettings = createNavButton("⚙ Settings");

        VBox topButtons = new VBox(10);
        topButtons.getChildren().addAll(btnHome, btnChat, btnDocuments, btnBlogs);
        topButtons.setPadding(new Insets(40, 0, 0, 0));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox sidebar = new VBox();
        sidebar.getChildren().addAll(topButtons, spacer, btnSettings);
        sidebar.setPrefWidth(220);
        sidebar.setPadding(new Insets(0, 0, 20, 0));
        sidebar.setStyle("-fx-background-color: #B0B0B0;");

        return sidebar;
    }

    private Button createNavButton(String text) {
        // Match HomePage.fxml button styling
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(50);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #333333;" +
                        "-fx-font-size: 14px;"
        );

        return btn;
    }

    private StackPane buildContentArea() {

        contentArea = new StackPane();
        contentArea.setPadding(new Insets(25));
        contentArea.setStyle("-fx-background-color: #FFFFFF;");

        return contentArea;
    }

    private void hookEvents() {

        btnHome.setOnAction(e -> {
            showHome();
            highlight(btnHome);
        });

        btnChat.setOnAction(e -> {
            showChat();
            highlight(btnChat);
        });

        btnDocuments.setOnAction(e -> {
            showDocuments();
            highlight(btnDocuments);
        });

        btnBlogs.setOnAction(e -> {
            showBlogs();
            highlight(btnBlogs);
        });

        btnSettings.setOnAction(e -> {
            showSettings();
            highlight(btnSettings);
        });
    }

    private void setContent(Parent view) {
        contentArea.getChildren().clear();
        contentArea.getChildren().add(view);
    }

    // Helper method to extract center content from BorderPane FXML
    private Parent extractCenterContent(Parent root) {
        if (root instanceof BorderPane) {
            BorderPane bp = (BorderPane) root;
            Parent center = (Parent) bp.getCenter();
            if (center != null) {
                return center;
            }
        }
        return root;
    }

    public void showHome() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("HomePage.fxml"));
            Parent root = loader.load();
            HomePageController controller = loader.getController();
            if (controller != null && student != null) {
                controller.setDisplayName(student.getStudentID(), student.getName());
                // Set callback for quick buttons to open chat
                controller.setOnQuestionCallback(this::openChatAndAsk);
            }
            // Extract only the center content to avoid duplicate sidebar/header
            Parent centerContent = extractCenterContent(root);
            setContent(centerContent);
        } catch (Exception e) {
            System.err.println("Error loading HomePage.fxml: " + e.getMessage());
            e.printStackTrace();
            // Fallback to programmatic view
            StudentHomeView view = new StudentHomeView(q -> openChatAndAsk(q));
            setContent(view.getRoot());
        }
    }

    private void showChat() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AIChat.fxml"));
            Parent root = loader.load();
            // Extract only the center content to avoid duplicate sidebar/header
            Parent centerContent = extractCenterContent(root);
            setContent(centerContent);
        } catch (Exception e) {
            System.err.println("Error loading AIChat.fxml: " + e.getMessage());
            e.printStackTrace();
            // Fallback to programmatic view
            setContent((Parent) chatView.getRoot());
        }
    }

    // ✅ NEW: used by Home to jump to chat and ask immediately
    public void openChatAndAsk(String question) {
        showChat();
        highlight(btnChat);
        // Set question in AIChatController if it's loaded
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AIChat.fxml"));
            Parent root = loader.load();
            AIChatController controller = loader.getController();
            if (controller != null && question != null && !question.trim().isEmpty()) {
                controller.setQuestion(question);
            }
            // Extract only the center content to avoid duplicate sidebar/header
            Parent centerContent = extractCenterContent(root);
            setContent(centerContent);
        } catch (Exception e) {
            // Fallback
            if (chatView != null) {
                chatView.askQuestion(question);
            }
        }
    }

    private void showDocuments() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Document.fxml"));
            Parent root = loader.load();
            // Extract only the center content to avoid duplicate sidebar/header
            Parent centerContent = extractCenterContent(root);
            setContent(centerContent);
        } catch (Exception e) {
            System.err.println("Error loading Document.fxml: " + e.getMessage());
            e.printStackTrace();
            // Fallback to programmatic view
            StudentDocumentsView view = new StudentDocumentsView(documentService);
            setContent(view.getRoot());
        }
    }

    // ✅ FIXED: Removed stray "*/" chars
    private void showBlogs() {
        try {
            // Load Blog.fxml (the blog list view), not BlogView.fxml (the detail view)
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Blog.fxml"));
            Parent root = loader.load();
            // Extract only the center content to avoid duplicate sidebar/header
            Parent centerContent = extractCenterContent(root);
            setContent(centerContent);
        } catch (Exception e) {
            System.err.println("Error loading Blog.fxml: " + e.getMessage());
            e.printStackTrace();
            // Fallback to programmatic view
            StudentBlogsView view = new StudentBlogsView(blogService, student);
            setContent(view.getRoot());
        }
    }

    private void showSettings() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Settings.fxml"));
            Parent root = loader.load();
            // Settings.fxml uses HBox with two VBoxes (sidebar and content)
            // Extract only the content VBox (the second child)
            Parent content = extractSettingsContent(root);
            setContent(content);
        } catch (Exception e) {
            System.err.println("Error loading Settings.fxml: " + e.getMessage());
            e.printStackTrace();
            // Fallback to programmatic view
            StudentSettingsView view = new StudentSettingsView(
                    stage,
                    dataStore,
                    authService,
                    documentService,
                    blogService,
                    chatService,
                    dashboardService,
                    student
            );
            setContent(view.getRoot());
        }
    }
    
    // Helper method to extract content from Settings.fxml (which uses HBox structure)
    private Parent extractSettingsContent(Parent root) {
        if (root instanceof HBox) {
            HBox hbox = (HBox) root;
            ObservableList<Node> children = hbox.getChildren();
            // Settings.fxml has HBox with two children: sidebar VBox and content VBox
            // Return the second child (content VBox)
            if (children.size() >= 2 && children.get(1) instanceof Parent) {
                return (Parent) children.get(1);
            }
        }
        // Fallback: if not HBox, try BorderPane extraction
        return extractCenterContent(root);
    }

    private void highlight(Button active) {
        // Match HomePage.fxml highlight style
        resetHighlight(btnHome);
        resetHighlight(btnChat);
        resetHighlight(btnDocuments);
        resetHighlight(btnBlogs);
        resetHighlight(btnSettings);

        active.setStyle(
                "-fx-background-color: #D0D0D0;" +
                        "-fx-border-color: #888;" +
                        "-fx-border-width: 1 0 1 0;" +
                        "-fx-text-fill: #333333;" +
                        "-fx-font-size: 14px;" +
                        "-fx-max-width: Infinity;" +
                        "-fx-pref-height: 50;" +
                        "-fx-alignment: center-left;"
        );
    }

    private void resetHighlight(Button btn) {
        btn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #333333;" +
                        "-fx-font-size: 14px;" +
                        "-fx-max-width: Infinity;" +
                        "-fx-pref-height: 50;" +
                        "-fx-alignment: center-left;"
        );
    }
}