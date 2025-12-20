package groupassignment.unismart;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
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
    private Button returnBtn;

    @FXML
    private Button saveSettingsBtn;

    @FXML
    private Button logoutBtn;

    private Student currentStudent;
    private FileDataStore dataStore;
    private AuthService authService;

    /**
     * Initializes and loads current user data.
     */
    @FXML
    public void initialize() {
        // Get services and student from ServiceManager
        ServiceManager sm = ServiceManager.getInstance();
        currentStudent = sm.getCurrentStudent();
        dataStore = sm.getDataStore();
        authService = sm.getAuthService();

        // Load actual student data
        if (currentStudent != null) {
            if (userIdDisplay != null) {
                userIdDisplay.setText(currentStudent.getStudentID());
            }
            if (userNameField != null) {
                userNameField.setText(currentStudent.getName());
            }
            if (personalEmailField != null) {
                personalEmailField.setText(
                        currentStudent.getPersonalEmail() != null && !currentStudent.getPersonalEmail().isEmpty()
                                ? currentStudent.getPersonalEmail()
                                : "");
            }
        } else {
            // Fallback if no student is loaded
            if (userIdDisplay != null) {
                userIdDisplay.setText("N/A");
            }
            if (userNameField != null) {
                userNameField.setText("N/A");
            }
        }
    }

    /**
     * Navigates back to the Dashboard.
     */
    @FXML
    void handleReturn(ActionEvent event) {
        // Try to switch to the "home" tab inside the main TabPane first.
        // Replace "mainTabPane" and "homeTab" with the fx:id of your TabPane and the
        // target Tab.
    //    if(returnBtn !=null){
    //     returnBtn.setOnAction(event ->{
    //        StudentMainLayout layout = StudentMainLayout.getInstance();
    //             if (layout != null) {
    //                 // keep the sidebar and switch the center to the Home page
    //                 layout.showHome();
    //             } else {
    //                 System.err.println("StudentMainLayout instance not available; cannot navigate to Home.");
    //             } 
    //     });
    //    }
    }

    /**
     * Logic to save user profile changes.
     */
    @FXML
    void handleSaveSettings(ActionEvent event) {
        if (currentStudent == null) {
            showAlert("Error", "No student data available.");
            return;
        }

        String newEmail = personalEmailField != null ? personalEmailField.getText() : "";

        // Update student personal email
        if (newEmail != null && !newEmail.trim().isEmpty()) {
            currentStudent.setPersonalEmail(newEmail.trim());
        } else {
            currentStudent.setPersonalEmail("");
        }

        // Save student data to file
        try {
            if (dataStore != null && authService != null) {
                // Update the student in the accounts list
                var accounts = authService.getAccounts();

                // Update personal email in the account
                for (UserAccount account : accounts) {
                    if (account.getUser() instanceof Student) {
                        Student s = (Student) account.getUser();
                        if (s.getUserID().equals(currentStudent.getUserID())) {
                            // Update all student fields
                            s.setPersonalEmail(currentStudent.getPersonalEmail());
                            s.setPhoneNumber(currentStudent.getPhoneNumber());
                            s.setAddress(currentStudent.getAddress());
                            break;
                        }
                    }
                }

                // Save to file
                dataStore.saveAccounts(accounts);

                // Update ServiceManager with the updated student
                ServiceManager.getInstance().setCurrentStudent(currentStudent);
            }
        } catch (Exception e) {
            System.err.println("Error saving student data: " + e.getMessage());
            e.printStackTrace();
        }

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

    // ...existing code...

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