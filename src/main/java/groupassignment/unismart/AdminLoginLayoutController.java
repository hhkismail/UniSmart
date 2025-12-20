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
            // Switch to Dashboard logic here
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
    }
}