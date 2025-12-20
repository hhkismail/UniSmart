package groupassignment.unismart;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginView {

    private BorderPane root;

    private Stage stage;
    private FileDataStore dataStore;
    private AuthService authService;
    private DocumentService documentService;
    private BlogService blogService;
    private ChatService chatService;
    private DashboardService dashboardService;

    private boolean adminMode;

    private TextField txtIdentifier;
    private PasswordField txtPassword;

    private Button btnLogin;
    private Button btnModeSwitch;

    public LoginView(Stage stage,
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

        adminMode = false; // start as Student Mode like the wireframe

        buildUI();
        updateModeUI();
        hookEvents();
    }

    private void buildUI() {

        root = new BorderPane();

        // LEFT PANEL (dark)
        VBox leftPanel = new VBox(18);
        leftPanel.setPadding(new Insets(60, 30, 30, 40));
        leftPanel.setStyle("-fx-background-color: #3F3F3F;");
        leftPanel.setPrefWidth(380);

        Label lblBrand = new Label("UniSmart");
        lblBrand.setStyle("-fx-text-fill: white; -fx-font-size: 44px; -fx-font-style: italic;");

        Label lblLine1 = new Label("Clear your doubts.");
        lblLine1.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");

        Label lblLine2 = new Label("Share your experience.");
        lblLine2.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");

        VBox leftText = new VBox(12, lblBrand, lblLine1, lblLine2);
        leftText.setPadding(new Insets(180, 0, 0, 0));

        btnModeSwitch = new Button("Admin Mode");
        btnModeSwitch.setPrefWidth(160);
        btnModeSwitch.setStyle(
                "-fx-background-radius: 25;" +
                        "-fx-background-color: #BDBDBD;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;"
        );

        VBox leftBottom = new VBox(btnModeSwitch);
        leftBottom.setAlignment(Pos.BOTTOM_LEFT);
        leftBottom.setPadding(new Insets(0, 0, 15, 0));
        leftBottom.setPrefHeight(400);

        leftPanel.getChildren().addAll(leftText, leftBottom);

        // RIGHT PANEL (light grey with centered login box)
        BorderPane rightPanel = new BorderPane();
        rightPanel.setStyle("-fx-background-color: #BDBDBD;");

        VBox loginBox = new VBox(22);
        loginBox.setAlignment(Pos.CENTER);
        loginBox.setPadding(new Insets(20));

        Label lblLoginTitle = new Label("Log in");
        lblLoginTitle.setStyle("-fx-font-size: 26px; -fx-text-fill: #3F3F3F; -fx-font-weight: bold;");

        txtIdentifier = new TextField();
        txtIdentifier.setPrefWidth(320);
        txtIdentifier.setPrefHeight(34);

        txtPassword = new PasswordField();
        txtPassword.setPrefWidth(320);
        txtPassword.setPrefHeight(34);
        txtPassword.setPromptText("Password");

        btnLogin = new Button("Log in");
        btnLogin.setPrefWidth(120);
        btnLogin.setPrefHeight(38);
        btnLogin.setStyle(
                "-fx-background-color: #3F3F3F;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;"
        );

        Label lblForgot = new Label("Forgot Password");
        lblForgot.setStyle("-fx-text-fill: #3F3F3F; -fx-font-size: 12px;");

        loginBox.getChildren().addAll(lblLoginTitle, txtIdentifier, txtPassword, btnLogin, lblForgot);

        rightPanel.setCenter(loginBox);

        root.setLeft(leftPanel);
        root.setCenter(rightPanel);
    }

    private void hookEvents() {

        btnModeSwitch.setOnAction(e -> {
            adminMode = !adminMode;
            updateModeUI();
            clearInputs();
        });

        btnLogin.setOnAction(e -> attemptLogin());

        // Enter key on password triggers login (nice UX)
        txtPassword.setOnAction(e -> attemptLogin());
    }

    private void updateModeUI() {

        if (adminMode) {
            txtIdentifier.setPromptText("Admin ID");
            btnModeSwitch.setText("Student Mode");
        } else {
            txtIdentifier.setPromptText("Student ID or Email");
            btnModeSwitch.setText("Admin Mode");
        }
    }

    private void clearInputs() {
        txtIdentifier.clear();
        txtPassword.clear();
    }

    private void attemptLogin() {

        String identifier = txtIdentifier.getText();
        String password = txtPassword.getText();

        if (identifier == null || identifier.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {

            showError("Please enter your ID/Email and password.");
            return;
        }

        UserAccount acc = authService.login(identifier, password);

        if (acc == null) {
            showError("Invalid login details.");
            return;
        }

        User user = acc.getUser();

        // Enforce mode matches role
        if (adminMode && user.getRole() != Role.ADMIN) {
            showError("This is Admin Mode. Please switch to Student Mode.");
            return;
        }

        if (!adminMode && user.getRole() != Role.STUDENT) {
            showError("This is Student Mode. Please switch to Admin Mode.");
            return;
        }

        // Navigate
        if (user.getRole() == Role.STUDENT) {
            openStudentHome((Student) user);
        } else {
            openAdminHome((Admin) user);
        }
    }

    private void openStudentHome(Student student) {

        StudentMainLayout view = new StudentMainLayout(
                stage,
                dataStore,
                authService,
                documentService,
                blogService,
                chatService,
                dashboardService,
                student
        );

        Scene scene = new Scene(view.getRoot(), 1100, 700);
        stage.setScene(scene);
    }

    private void openAdminHome(Admin admin) {

        AdminMainLayout view = new AdminMainLayout(
                stage,
                dataStore,
                authService,
                documentService,
                blogService,
                chatService,
                dashboardService,
                admin
        );

        Scene scene = new Scene(view.getRoot(), 1100, 700);
        stage.setScene(scene);
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    public Parent getRoot() {
        return root;
    }
}
