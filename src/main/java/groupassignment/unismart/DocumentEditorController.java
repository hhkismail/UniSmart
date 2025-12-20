package groupassignment.unismart;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class DocumentEditorController {
    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private ComboBox<String> categoryBox;
    @FXML private Label fileNameLabel;

    @FXML
    public void initialize() {
        categoryBox.getItems().addAll("Campus Central", "Visa Requirements", "IT & LMS");
    }

    @FXML
    void handleSave(ActionEvent event) {
        System.out.println("Saving document: " + titleField.getText());
        // Add database update logic here
    }

    @FXML
    void handleDelete(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Delete this document?", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                System.out.println("Document Deleted.");
            }
        });
    }

    @FXML void handleCancel(ActionEvent event) { System.out.println("Editing Cancelled."); }
    @FXML void handleLogout(ActionEvent event) { System.out.println("Admin Logging out..."); }
    @FXML void handleFileUpload(ActionEvent event) { fileNameLabel.setText("New_Upload.pdf"); }
}