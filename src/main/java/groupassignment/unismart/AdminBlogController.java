package groupassignment.unismart;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class AdminBlogController {
    @FXML private VBox blogContainer;
    @FXML private Button logout;
    @FXML private Button DocTransfer;
    @FXML private Button DashTransfer;

    @FXML
    public void initialize() {
        // Set up navigation buttons
        if (logout != null) {
            logout.setOnAction(this::handleLogout);
        }
        if (DocTransfer != null) {
            DocTransfer.setOnAction(this::handleGoToDocuments);
        }
        if (DashTransfer != null) {
            DashTransfer.setOnAction(this::handleGoToDashboard);
        }
    }

    @FXML
    void handleDeletePost(ActionEvent event) {
        // Get the specific HBox row that contains the button clicked
        Node node = (Node) event.getSource();
        HBox row = (HBox) node.getParent();

        // Remove the row from the container
        if (blogContainer != null) {
            blogContainer.getChildren().remove(row);
            System.out.println("Blog post removed successfully.");
        }
    }

    @FXML
    void handleLogout(ActionEvent event) {
        navigateToFXML("AdminLogin.fxml", event);
    }
    
    @FXML
    void handleGoToDocuments(ActionEvent event) {
        navigateToFXML("AddingDocuments.fxml", event);
    }
    
    @FXML
    void handleGoToDashboard(ActionEvent event) {
        navigateToFXML("AdminDashBoard.fxml", event);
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
}