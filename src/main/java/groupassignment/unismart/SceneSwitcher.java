package groupassignment.unismart;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class SceneSwitcher {

    public static void switchTo(ActionEvent event, String fxmlFile) {
        try {
            // This line loads the new FXML file from your resources
            Parent root = FXMLLoader.load(SceneSwitcher.class.getResource(fxmlFile));

            // This line finds the current window (Stage) using the button click event
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            // This replaces the old screen with the new one
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            System.err.println("Error: Could not find or load " + fxmlFile);
            e.printStackTrace();
        } catch (NullPointerException e) {
            System.err.println("Error: FXML file path is wrong. Check the name: " + fxmlFile);
        }
    }
}