package groupassignment.unismart;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class AdminLoginLayoutController {

    @FXML
    private TextField adminUsernameField;

    @FXML
    private PasswordField adminPasswordField;

    @FXML
    private Label errorLabel;

    private AuthService authService = new AuthService(null);

    @FXML
    public void initialize() {
        if (errorLabel != null) {
            errorLabel.setText("");
        }
        // Load accounts from file
        authService.loadUsersFromFile("data");
    }

    @FXML
    void handleAdminLogin(ActionEvent event) {
        String username = adminUsernameField.getText();
        String password = adminPasswordField.getText();

        // Basic validation logic
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Required fields are empty.");
            return;
        }

        // Authenticate using AuthService
        UserAccount account = authService.login(username, password);

        if (account != null) {
            if (account.getUser() instanceof Admin) {
                Admin admin = (Admin) account.getUser();
                errorLabel.setText("");
                System.out.println("Admin Login Successful! Loading Dashboard...");

                try {
                    // Store admin in ServiceManager
                    ServiceManager.getInstance().setCurrentAdmin(admin);

                    // Switch to AdminDashBoard using FXML
                    SceneSwitcher.switchTo(event, "AdminDashBoard.fxml");

                } catch (Exception e) {
                    e.printStackTrace();
                    errorLabel.setText("Error: Could not initialize admin portal.");
                }
            } else {
                errorLabel.setText("This account is not an Admin. Use Student Login.");
            }
        } else {
            errorLabel.setText("Invalid Admin ID/Email or Password.");
        }
    }

    @FXML
    void handleBack(ActionEvent event) {
        System.out.println("Forgot Password clicked.");
    }

    @FXML
    void handleReturn(ActionEvent event) {
        System.out.println("Returning to Selection Screen...");
        SceneSwitcher.switchTo(event, "RoleInterface.fxml");
    }
}