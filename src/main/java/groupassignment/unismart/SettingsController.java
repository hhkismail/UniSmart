package groupassignment.unismart;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class SettingsController {

    @FXML
    private TextField userNameField;

    @FXML
    private TextField userIdDisplay;

    @FXML
    private TextField personalEmailField;

    @FXML
    private ComboBox<String> themeSelector;

    @FXML
    private Button returnBtn;

    @FXML
    private Button saveSettingsBtn;

    @FXML
    private Button logoutBtn;

    /**
     * Initializes the ComboBox and loads current user data.
     */
    @FXML
    public void initialize() {
        // Populating the theme selector
        if (themeSelector != null) {
            themeSelector.setItems(FXCollections.observableArrayList("Light Mode", "Dark Mode", "High Contrast"));
        }

        // Example: Loading current data (In a real app, this comes from a User object)
        if (userIdDisplay != null) {
            userIdDisplay.setText("STU12345");
        }
        if (userNameField != null) {
            userNameField.setText("John Doe");
        }
    }

    /**
     * Navigates back to the Dashboard.
     */
    @FXML
    void handleReturn(ActionEvent event) {
        navigateToFXML("HomePage.fxml", event);
    }

    /**
     * Logic to save user profile changes.
     */
    @FXML
    void handleSaveSettings(ActionEvent event) {
        String newName = userNameField != null ? userNameField.getText() : "";
        String newEmail = personalEmailField != null ? personalEmailField.getText() : "";
        String selectedTheme = themeSelector != null ? themeSelector.getValue() : "";

        // Validate inputs
        if (newName.isEmpty()) {
            showAlert("Error", "Please enter your full name.");
            return;
        }

        // Save settings (in real app, this would update database)
        System.out.println("Settings Saved: " + newName + " | " + newEmail + " | " + selectedTheme);
        
        // Show success message
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Settings Saved");
        alert.setHeaderText(null);
        alert.setContentText("Your settings have been saved successfully!");
        alert.showAndWait();
    }

    @FXML
    void handleLogout(ActionEvent event) {
        navigateToFXML("RoleInterface.fxml", event);
    }
    
    private void navigateToFXML(String fxmlFile, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            System.err.println("Error loading " + fxmlFile + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}