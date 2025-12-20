package groupassignment.unismart;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;

public class AdminAddingDocumentsController {

    @FXML
    private TextField titleField;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private ComboBox<String> categoryComboBox;

    @FXML
    private Label fileNameLabel;

    @FXML
    public void initialize() {
        // Populating the ComboBox with options seen in your wireframe
        categoryComboBox.setItems(FXCollections.observableArrayList(
                "Campus Central", "Visa Requirements", "IT & LMS", "Facilities"
        ));
    }

    @FXML
    void handleUploadFile(ActionEvent event) {
        // Logic to trigger a FileChooser would go here
        System.out.println("Opening File Chooser...");
        fileNameLabel.setText("New_Document.pdf");
    }

    @FXML
    void handleSave(ActionEvent event) {
        String title = titleField.getText();
        String desc = descriptionArea.getText();
        String category = categoryComboBox.getValue();

        if (title.isEmpty() || desc.isEmpty() || category == null) {
            System.out.println("Error: Please fill in all fields.");
        } else {
            System.out.println("Saving Document: " + title + " in " + category);
            // Add your Database or File storage logic here
        }
    }

    @FXML
    void handleCancel(ActionEvent event) {
        // Logic to close the window or clear fields
        titleField.clear();
        descriptionArea.clear();
        System.out.println("Operation Cancelled.");
    }

    @FXML
    void handleDelete(ActionEvent event) {
        // Logic to delete the record from your data source
        System.out.println("Deleting Document: " + titleField.getText());
    }
    @FXML
    void handleReturn(ActionEvent event) {
        System.out.println("Returning to Document List...");
    }
}