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

    @FXML
    void handleAdminLogin(ActionEvent event) {
        String username = adminUsernameField.getText();
        String password = adminPasswordField.getText();

        // Basic validation logic
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Required fields are empty.");
        } else if (username.equals("admin") && password.equals("admin123")) {
            errorLabel.setText("");
            System.out.println("Admin Login Successful! Loading Dashboard...");

            try {
                // Create Admin object and store in ServiceManager
                Admin admin = new Admin("ADMIN001", username, username + "@unismart.edu", "STAFF001");
                ServiceManager.getInstance().setCurrentAdmin(admin);

                // Switch to AdminDashBoard using FXML
                SceneSwitcher.switchTo(event, "AdminLogin.fxml");

            } catch (Exception e) {
                e.printStackTrace();
                errorLabel.setText("Error: Could not initialize admin portal.");
            }
        } else {
            errorLabel.setText("Invalid Admin ID or Password.");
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