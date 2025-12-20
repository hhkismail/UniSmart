package groupassignment.unismart;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.ArrayList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class LoginLayoutController {

    @FXML
    private TextField idField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginBtn;

    @FXML
    private Button returnBtn;

    @FXML
    private Hyperlink ForgetBtn;

    @FXML
    private Label errorLabel;

    // 1. Create the Gatekeeper (AuthService)
    private AuthService authService = new AuthService(new ArrayList<>());

    @FXML
    public void initialize() {
        // 2. Clear error label and LOAD the students from the file immediately
        if (errorLabel != null) {
            errorLabel.setText("");
        }

        // This fills the list so the login actually has data to compare
        authService.loadUsersFromFile("data");
    }

    @FXML
    void handleLogin(ActionEvent event) {
        String input = idField.getText();
        String password = passwordField.getText();

        if (input.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Error: Please fill in all fields.");
            return;
        }

        UserAccount account = authService.login(input, password);

        if (account != null) {
            if (account.getUser() instanceof Student) {
                Student student = (Student) account.getUser();
                // Store current student in ServiceManager
                ServiceManager.getInstance().setCurrentStudent(student);
                
                // Use StudentMainLayout like before, but it will use FXML for content
                try {
                    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                    
                    // Create services (they should already be in ServiceManager, but ensure they're available)
                    FileDataStore dataStore = ServiceManager.getInstance().getDataStore();
                    AuthService authSvc = ServiceManager.getInstance().getAuthService();
                    DocumentService docSvc = ServiceManager.getInstance().getDocumentService();
                    BlogService blogSvc = ServiceManager.getInstance().getBlogService();
                    ChatService chatSvc = ServiceManager.getInstance().getChatService();
                    DashboardService dashSvc = ServiceManager.getInstance().getDashboardService();
                    
                    // Create StudentMainLayout which will handle navigation
                    StudentMainLayout mainLayout = new StudentMainLayout(
                        stage, dataStore, authSvc, docSvc, blogSvc, chatSvc, dashSvc, student
                    );
                    
                    Scene scene = new Scene(mainLayout.getRoot(), 1100, 700);
                    stage.setScene(scene);
                    stage.setTitle("UniSmart - Student Portal");
                    stage.show();
                    
                } catch (Exception e) {
                    e.printStackTrace();
                    errorLabel.setText("Error: Could not initialize student portal.");
                }
            } else {
                errorLabel.setText("Admins must use the Admin Login.");
            }
        } else {
            errorLabel.setText("Invalid ID/Email or Password!");
        }
    }
    @FXML
    void handleReturn(ActionEvent event) {
        SceneSwitcher.switchTo(event, "RoleInterface.fxml");
    }

    @FXML
    void handleForgotPassword(ActionEvent event) {
        // 1. Create an Information Alert
        Alert alert = new Alert(AlertType.INFORMATION);

        // 2. Set the window title and header
        alert.setTitle("Account Recovery");
        alert.setHeaderText("Forgot your Password?");

        // 3. Provide the instruction for the student
        alert.setContentText("For security reasons, password resets must be handled by the IT Department.\n\n" +
                "Please email: it-support@taylors.edu.my\n" +
                "Or visit the IT helpdesk at Block A, Level 2.");

        // 4. Show the alert and wait for the user to click "OK"
        alert.showAndWait();
    }


}