package groupassignment.unismart;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.layout.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class StudentMainLayout {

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

        Label lblBrand = new Label("UniSmart");
        lblBrand.setStyle("-fx-text-fill: white; -fx-font-size: 34px; -fx-font-style: italic;");

        Label lblIcon = new Label(" \u25CF ");
        lblIcon.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 26px;" +
                        "-fx-background-color: #FFFFFF22;" +
                        "-fx-padding: 6 12 6 12;" +
                        "-fx-background-radius: 30;"
        );

        Label lblName = new Label("\"" + student.getName() + "\"");
        lblName.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");

        HBox userBox = new HBox(10, lblIcon, lblName);
        userBox.setAlignment(Pos.CENTER_RIGHT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(20, lblBrand, spacer, userBox);
        header.setPadding(new Insets(18, 28, 18, 28));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #3F3F3F;");

        return header;
    }

    private VBox buildSidebar() {

        btnHome = createNavButton("Home");
        btnChat = createNavButton("AI Chat Assistance");
        btnDocuments = createNavButton("Documents");
        btnBlogs = createNavButton("Blogs");

        btnSettings = createNavButton("Settings");

        VBox topButtons = new VBox(28, btnHome, btnChat, btnDocuments, btnBlogs);
        topButtons.setPadding(new Insets(35, 0, 0, 22));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        HBox settingsBox = new HBox(10, new Label("\u2699"), btnSettings);
        settingsBox.setAlignment(Pos.CENTER_LEFT);
        settingsBox.setPadding(new Insets(0, 0, 25, 22));
        settingsBox.getChildren().get(0).setStyle("-fx-font-size: 18px; -fx-text-fill: white;");

        VBox sidebar = new VBox(topButtons, spacer, settingsBox);
        sidebar.setPrefWidth(260);
        sidebar.setStyle("-fx-background-color: #BDBDBD; -fx-border-color: #888888; -fx-border-width: 0 1 0 0;");

        return sidebar;
    }

    private Button createNavButton(String text) {

        Button btn = new Button(text);
        btn.setPrefWidth(210);
        btn.setPrefHeight(42);
        btn.setAlignment(Pos.CENTER_LEFT);

        btn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;"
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

    private void showHome() {

        // ✅ pass callback so Home can send question to chat
        StudentHomeView view = new StudentHomeView(q -> openChatAndAsk(q));
        setContent(view.getRoot());
    }

    private void showChat() {
        setContent((Parent) chatView.getRoot());
    }

    // ✅ NEW: used by Home to jump to chat and ask immediately
    public void openChatAndAsk(String question) {
        showChat();
        highlight(btnChat);
        chatView.askQuestion(question);
    }

    private void showDocuments() {
        StudentDocumentsView view = new StudentDocumentsView(documentService);
        setContent(view.getRoot());
    }

    // ✅ FIXED: Removed stray "*/" chars
    private void showBlogs() {
        StudentBlogsView view = new StudentBlogsView(blogService, student);
        setContent(view.getRoot());
    }

    private void showSettings() {
        // ✅ FIXED: Pass all required services
        StudentSettingsView view = new StudentSettingsView(
                stage,
                dataStore,
                authService,
                documentService, // Added
                blogService,     // Added
                chatService,     // Added
                dashboardService, // Added
                student
        );
        setContent(view.getRoot());
    }

    private void highlight(Button active) {

        resetHighlight(btnHome);
        resetHighlight(btnChat);
        resetHighlight(btnDocuments);
        resetHighlight(btnBlogs);
        resetHighlight(btnSettings);

        active.setStyle(
                "-fx-background-color: #D9D9D9;" +
                        "-fx-text-fill: #3F3F3F;" +
                        "-fx-font-size: 16px;" +
                        "-fx-pref-width: 210;" +
                        "-fx-pref-height: 42;" +
                        "-fx-alignment: center-left;"
        );
    }

    private void resetHighlight(Button btn) {
        btn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-pref-width: 210;" +
                        "-fx-pref-height: 42;" +
                        "-fx-alignment: center-left;"
        );
    }
}