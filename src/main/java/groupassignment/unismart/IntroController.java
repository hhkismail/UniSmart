package groupassignment.unismart;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class IntroController {

    @FXML
    void handleGoToStudentLogin(ActionEvent event) {
        // This line matches the button click and changes the scene
        SceneSwitcher.switchTo(event, "LoginLayout.fxml");
    }

    @FXML
    void handleGoToAdminLogin(ActionEvent event) {
        SceneSwitcher.switchTo(event, "AdminLogin.fxml");
    }
}