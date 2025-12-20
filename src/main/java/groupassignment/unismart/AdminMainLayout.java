package groupassignment.unismart;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class AdminMainLayout {

    private Stage stage;

    private FileDataStore dataStore;
    private AuthService authService;

    private DocumentService documentService;
    private BlogService blogService;
    private ChatService chatService;
    private DashboardService dashboardService;

    private Admin admin;

    private BorderPane root;
    private BorderPane contentPane;

    public AdminMainLayout(Stage stage,
                           FileDataStore dataStore,
                           AuthService authService,
                           DocumentService documentService,
                           BlogService blogService,
                           ChatService chatService,
                           DashboardService dashboardService,
                           Admin admin) {

        this.stage = stage;

        this.dataStore = dataStore;
        this.authService = authService;

        this.documentService = documentService;
        this.blogService = blogService;
        this.chatService = chatService;
        this.dashboardService = dashboardService;

        this.admin = admin;

        buildUI();
        showDashboard();
    }

    public Parent getRoot() {
        return root;
    }

    // ================= UI =================

    private void buildUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: white;");

        // ===== Sidebar =====
        VBox side = new VBox(14);
        side.setPadding(new Insets(25));
        side.setPrefWidth(240);
        side.setStyle("-fx-background-color: #3F3F3F;");

        Label lblApp = new Label("UniSmart");
        lblApp.setStyle("-fx-font-size: 22px; -fx-text-fill: white; -fx-font-weight: bold;");

        Label lblRole = new Label("Admin");
        lblRole.setStyle("-fx-font-size: 14px; -fx-text-fill: white;");

        Button btnDashboard = sideBtn("Dashboard");
        Button btnDocuments = sideBtn("Documents");
        Button btnBlogs = sideBtn("Blogs");
        Button btnSettings = sideBtn("Settings");

        btnDashboard.setOnAction(e -> showDashboard());
        btnDocuments.setOnAction(e -> showDocuments());
        btnBlogs.setOnAction(e -> showBlogs());
        btnSettings.setOnAction(e -> showSettings());

        VBox spacer = new VBox();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnLogout = sideBtn("Log out");
        btnLogout.setOnAction(e -> logout());

        side.getChildren().addAll(lblApp, lblRole, btnDashboard, btnDocuments, btnBlogs, btnSettings, spacer, btnLogout);

        // ===== Center area =====
        contentPane = new BorderPane();
        contentPane.setPadding(new Insets(20));
        contentPane.setStyle("-fx-background-color: white;");

        root.setLeft(side);
        root.setCenter(contentPane);
    }

    private Button sideBtn(String text) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setPrefHeight(42);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setStyle(
                "-fx-background-color: #5A5A5A;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 0 0 0 16;"
        );
        return b;
    }

    // ================= PAGE SWITCH =================

    private void showDashboard() {
        AdminDashboardView view = new AdminDashboardView(authService, documentService, blogService);
        contentPane.setCenter(view.getRoot());
    }

    private void showDocuments() {
        AdminDocumentsView view = new AdminDocumentsView(dataStore, documentService, chatService);
        contentPane.setCenter(view.getRoot());
    }

    private void showBlogs() {
        // Placeholder now — next step we will implement full AdminBlogsView matching wireframe
        VBox box = new VBox(12);
        Label lbl = new Label("Admin Blogs (Next)");
        lbl.setStyle("-fx-font-size: 22px; -fx-text-fill: #3F3F3F; -fx-font-weight: bold;");
        box.getChildren().add(lbl);
        contentPane.setCenter(box);
    }

    private void showSettings() {
        // Placeholder now — next step we will implement full AdminSettingsView matching wireframe
        VBox box = new VBox(12);
        Label lbl = new Label("Admin Settings (Next)");
        lbl.setStyle("-fx-font-size: 22px; -fx-text-fill: #3F3F3F; -fx-font-weight: bold;");
        box.getChildren().add(lbl);
        contentPane.setCenter(box);
    }

    private void logout() {
        stage.setScene(new Scene(
                new AdminLoginView(stage, dataStore, authService, documentService, blogService, chatService, dashboardService).getRoot(),
                1100,
                720
        ));
    }
}
