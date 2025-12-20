package groupassignment.unismart;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class StudentSettingsView {

    private VBox root;

    private Stage stage;
    private FileDataStore dataStore;
    private AuthService authService;
    // ✅ FIXED: Added missing services
    private DocumentService documentService;
    private BlogService blogService;
    private ChatService chatService;
    private DashboardService dashboardService;

    private Student student;

    private TextField tfPhone;
    private TextArea taAddress;

    // ✅ FIXED: Constructor now accepts all services
    public StudentSettingsView(Stage stage,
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
    }

    public Parent getRoot() {
        return root;
    }

    private void buildUI() {

        root = new VBox(18);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: white;");

        Label lblTitle = new Label("Settings");
        lblTitle.setStyle("-fx-font-size: 26px; -fx-text-fill: #3F3F3F;");

        // ===== PROFILE GRID =====
        Label lblProfile = new Label("Profile");
        lblProfile.setStyle("-fx-font-size: 18px; -fx-text-fill: #3F3F3F;");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(10, 0, 10, 0));

        TextField tfName = readonlyField(student.getName());
        TextField tfId = readonlyField(student.getStudentID());
        TextField tfUniEmail = readonlyField(student.getEmail());
        TextField tfPersonalEmail = readonlyField(student.getPersonalEmail());

        tfPhone = new TextField(nullToEmpty(student.getPhoneNumber()));

        taAddress = new TextArea(nullToEmpty(student.getAddress()));
        taAddress.setPrefRowCount(3);
        taAddress.setWrapText(true);

        grid.addRow(0, new Label("Name:"), tfName, new Label("ID:"), tfId);
        grid.addRow(1, new Label("University Email:"), tfUniEmail);
        grid.addRow(2, new Label("Personal Email:"), tfPersonalEmail);
        grid.addRow(3, new Label("Phone Number:"), tfPhone);
        grid.addRow(4, new Label("Address:"), taAddress);

        Button btnSaveProfile = new Button("Save");
        btnSaveProfile.setStyle("-fx-background-color: #3F3F3F; -fx-text-fill: white;");
        btnSaveProfile.setOnAction(e -> saveProfile());

        // ===== PASSWORD =====
        Label lblPassword = new Label("Change Password");
        lblPassword.setStyle("-fx-font-size: 18px; -fx-text-fill: #3F3F3F;");

        PasswordField pfOld = new PasswordField();
        pfOld.setPromptText("Current password");

        PasswordField pfNew = new PasswordField();
        pfNew.setPromptText("New password");

        PasswordField pfConfirm = new PasswordField();
        pfConfirm.setPromptText("Confirm new password");

        Button btnChange = new Button("Change Password");
        btnChange.setStyle("-fx-background-color: #3F3F3F; -fx-text-fill: white;");
        btnChange.setOnAction(e -> changePassword(pfOld.getText(), pfNew.getText(), pfConfirm.getText()));

        // ===== LOGOUT =====
        Button btnLogout = new Button("Log out");
        btnLogout.setStyle(
                "-fx-background-color: #3F3F3F;" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 10 22 10 22;" +
                        "-fx-background-radius: 20;"
        );
        btnLogout.setOnAction(e -> logout());

        HBox bottom = new HBox(btnLogout);
        bottom.setAlignment(Pos.BOTTOM_RIGHT);
        bottom.setPadding(new Insets(25, 0, 0, 0));

        root.getChildren().addAll(
                lblTitle,
                lblProfile,
                grid,
                btnSaveProfile,
                new Separator(),
                lblPassword,
                pfOld,
                pfNew,
                pfConfirm,
                btnChange,
                bottom
        );
    }

    private TextField readonlyField(String text) {
        TextField tf = new TextField(nullToEmpty(text));
        tf.setEditable(false);
        tf.setFocusTraversable(false);
        tf.setStyle("-fx-background-color: #EFEFEF; -fx-border-color: #BDBDBD;");
        return tf;
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    // ================= LOGIC =================

    private void saveProfile() {

        String phone = tfPhone.getText() == null ? "" : tfPhone.getText().trim();
        String addr = taAddress.getText() == null ? "" : taAddress.getText().trim();

        student.setPhoneNumber(phone);
        student.setAddress(addr);

        dataStore.updateStudentProfile(student, authService.getAccounts());

        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText("Profile updated.");
        a.showAndWait();
    }

    private void changePassword(String oldPw, String newPw, String confirmPw) {

        if (oldPw == null) oldPw = "";
        if (newPw == null) newPw = "";
        if (confirmPw == null) confirmPw = "";

        if (oldPw.trim().isEmpty() || newPw.trim().isEmpty() || confirmPw.trim().isEmpty()) {
            showError("All password fields are required.");
            return;
        }

        if (!newPw.equals(confirmPw)) {
            showError("New passwords do not match.");
            return;
        }

        boolean ok = authService.changePassword(student.getUserID(), oldPw, newPw);

        if (!ok) {
            showError("Current password is incorrect.");
            return;
        }

        dataStore.saveAccounts(authService.getAccounts());
        showInfo("Password changed successfully.");
    }

    private void logout() {
        // ✅ FIXED: Passing all arguments to LoginView
        stage.setScene(new javafx.scene.Scene(
                new LoginView(
                        stage,
                        dataStore,
                        authService,
                        documentService,
                        blogService,
                        chatService,
                        dashboardService
                ).getRoot(),
                1000,
                700
        ));
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}