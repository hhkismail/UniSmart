package groupassignment.unismart;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // 1. Tell Java to load your Intro.fxml file
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("RoleInterface.fxml"));

        // 2. Set the window size (800x500 matches your VBox design)
        Scene scene = new Scene(fxmlLoader.load(), 800, 500);

        // 3. Set the Title and Show the window
        stage.setTitle("UniSmart - Welcome");
        stage.setScene(scene);
        stage.show();
    }
}
