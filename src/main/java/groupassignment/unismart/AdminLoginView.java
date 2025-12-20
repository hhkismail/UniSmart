package groupassignment.unismart;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class AdminLoginView {

    private Stage stage;

    private FileDataStore dataStore;
    private AuthService authService;

    private DocumentService documentService;
    private BlogService blogService;
    private ChatService chatService;
    private DashboardService dashboardService;

    private BorderPane root;

    private TextField tfStaffOrEmail;
    private PasswordField pfPassword;

    public AdminLoginView(Stage stage,
                          FileDataStore dataStore,
                          AuthService authService,
                          DocumentService documentService,
                          BlogService blogService,
                          ChatService chatService,
                          DashboardService dashboardService) {

        this.stage = stage;
        this.dataStore = dataStore;
        this.authService = authService;

        this.documentService = documentService;
        this.blogService = blogService;
        this.chatService = chatService;
        this.dashboardService = dashboardService;

        buildUI();
    }

    public Parent getRoot() {
        return root;
    }

    // ================= UI =================

    private void buildUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: white;");

        // ===== Left gray panel (wireframe feel) =====
        VBox left = new VBox();
        left.setPrefWidth(420);
        left.setStyle("-fx-background-color: #D9D9D9;");
        root.setLeft(left);

        // ===== Center login card =====
        VBox card = new VBox(14);
        card.setPadding(new Insets(40));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(420);

        Label lblTitle = new Label("Admin Log In");
        lblTitle.setStyle("-fx-font-size: 26px; -fx-text-fill: #3F3F3F; -fx-font-weight: bold;");

        Label lblSub = new Label("Enter your staff ID or university email.");
        lblSub.setStyle("-fx-font-size: 14px; -fx-text-fill: #3F3F3F;");

        tfStaffOrEmail = new TextField();
        tfStaffOrEmail.setPromptText("Staff ID / Email");
        tfStaffOrEmail.setPrefHeight(40);
        tfStaffOrEmail.setStyle("-fx-border-color: #3F3F3F; -fx-border-width: 2px; -fx-font-size: 14px;");

        pfPassword = new PasswordField();
        pfPassword.setPromptText("Password");
        pfPassword.setPrefHeight(40);
        pfPassword.setStyle("-fx-border-color: #3F3F3F; -fx-border-width: 2px; -fx-font-size: 14px;");

        Button btnLogin = new Button("Log In");
        btnLogin.setPrefHeight(42);
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.setStyle(
                "-fx-background-color: #3F3F3F;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-background-radius: 8;"
        );
        btnLogin.setOnAction(e -> doLogin());

        // Enter key submit
        pfPassword.setOnAction(e -> doLogin());
        tfStaffOrEmail.setOnAction(e -> doLogin());

        Hyperlink linkStudent = new Hyperlink("Back to Student Login");
        linkStudent.setStyle("-fx-text-fill: #3F3F3F;");
        linkStudent.setOnAction(e -> goStudentLogin());

        card.getChildren().addAll(lblTitle, lblSub, tfStaffOrEmail, pfPassword, btnLogin, linkStudent);

        BorderPane.setMargin(card, new Insets(0, 0, 0, 60));
        root.setCenter(card);
    }

    // ================= LOGIC =================

    private void doLogin() {

        String id = tfStaffOrEmail.getText();
        String pw = pfPassword.getText();

        UserAccount acc = authService.login(id, pw);

        if (acc == null || !(acc.getUser() instanceof Admin)) {
            showError("Invalid admin credentials.");
            return;
        }

        Admin admin = (Admin) acc.getUser();

        AdminMainLayout layout = new AdminMainLayout(
                stage,
                dataStore,
                authService,
                documentService,
                blogService,
                chatService,
                dashboardService,
                admin
        );

        stage.setScene(new Scene(layout.getRoot(), 1100, 720));
    }

    private void goStudentLogin() {
        stage.setScene(new Scene(
                new LoginView(stage, dataStore, authService, documentService, blogService, chatService, dashboardService).getRoot(),
                1100,
                720
        ));
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
