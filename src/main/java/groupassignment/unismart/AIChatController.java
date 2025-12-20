package groupassignment.unismart;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class AIChatController {

    @FXML private VBox chatContainer;
    @FXML private TextField chatInputField;
    @FXML private Label sourceTitleLabel;
    @FXML private Button SendBtn;
    @FXML private Button HomeBtn;
    @FXML private Button DocBtn;
    @FXML private Button BlogBtn;
    @FXML private ImageView sourceImageView;
    @FXML private Button ViewBtnTransfer;

    @FXML
    public void initialize() {
        // Initial AI message
        addMessage("AI: How can I help you today?", false);
        
        // Set up navigation buttons
        if (HomeBtn != null) {
            HomeBtn.setOnAction(this::handleHome);
        }
        if (DocBtn != null) {
            DocBtn.setOnAction(this::handleDocuments);
        }
        if (BlogBtn != null) {
            BlogBtn.setOnAction(this::handleBlogs);
        }
        if (ViewBtnTransfer != null) {
            ViewBtnTransfer.setOnAction(this::handleViewDocument);
        }
    }
    
    // Method to set a question from external navigation (e.g., from HomePage)
    public void setQuestion(String question) {
        if (chatInputField != null && question != null) {
            chatInputField.setText(question);
            // Optionally trigger send automatically
            // handleSendMessage(new ActionEvent());
        }
    }

    @FXML
    void handleSendMessage(ActionEvent event) {
        String text = chatInputField.getText();
        if (!text.isEmpty()) {
            addMessage("User: " + text, true);
            chatInputField.clear();

            // Simulate AI response and document sourcing
            simulateAIResponse(text);
        }
    }

    private void addMessage(String message, boolean isUser) {
        HBox messageRow = new HBox();
        messageRow.setAlignment(isUser ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        Label bubble = new Label(message);
        bubble.setWrapText(true);
        bubble.setMaxWidth(300);
        bubble.setStyle(isUser ?
                "-fx-background-color: #404040; -fx-text-fill: white; -fx-padding: 10; -fx-background-radius: 10;" :
                "-fx-background-color: #F0F0F0; -fx-padding: 10; -fx-border-color: #DDD; -fx-background-radius: 10;");

        messageRow.getChildren().add(bubble);
        chatContainer.getChildren().add(messageRow);
    }

    private void simulateAIResponse(String userQuery) {
        // Simple logic to change the "Sourced from" based on query
        if (userQuery.toLowerCase().contains("facilities")) {
            addMessage("AI: The University has many facilities including the Student Life Centre...", false);
            if (sourceTitleLabel != null) {
                sourceTitleLabel.setText("Campus Location and Facilities");
            }
        } else {
            addMessage("AI: I am searching our documents for that information.", false);
        }
    }
    
    @FXML
    private void handleHome(ActionEvent event) {
        navigateToFXML("HomePage.fxml", event);
    }
    
    @FXML
    private void handleDocuments(ActionEvent event) {
        navigateToFXML("Document.fxml", event);
    }
    
    @FXML
    private void handleBlogs(ActionEvent event) {
        navigateToFXML("BlogView.fxml", event);
    }
    
    @FXML
    private void handleViewDocument(ActionEvent event) {
        // Navigate to document view or open document
        System.out.println("Viewing document: " + (sourceTitleLabel != null ? sourceTitleLabel.getText() : "Unknown"));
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