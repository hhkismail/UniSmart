package groupassignment.unismart;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class BlogViewController {

    @FXML
    private Label postTitleLabel;
    @FXML
    private VBox replyContainer;
    @FXML
    private Button HomeBtn;
    @FXML
    private Button AIChatBtn;
    @FXML
    private Button DocsBtn;
    @FXML
    private Button SettingsBtn;
    @FXML
    private Button BackBtn;
    @FXML
    private Hyperlink ReplyBtn;

    @FXML
    public void initialize() {
        // This runs when the page loads
        System.out.println("Discussion view initialized.");
        
        // Set up navigation buttons
        if (HomeBtn != null) {
            HomeBtn.setOnAction(this::handleHome);
        }
        if (AIChatBtn != null) {
            AIChatBtn.setOnAction(this::handleAIChat);
        }
        if (DocsBtn != null) {
            DocsBtn.setOnAction(this::handleDocuments);
        }
        if (SettingsBtn != null) {
            SettingsBtn.setOnAction(this::goToSettings);
        }
    }

    @FXML
    void handleBack(ActionEvent event) {
        navigateToFXML("Blog.fxml", event);
    }

    @FXML
    void handleReply(ActionEvent event) {
        System.out.println("User clicked reply on a post.");
        // Show reply input area
        showReplyInput();
    }

    @FXML
    void goToSettings(ActionEvent event) {
        navigateToFXML("Settings.fxml", event);
    }
    
    @FXML
    void handleHome(ActionEvent event) {
        navigateToFXML("HomePage.fxml", event);
    }
    
    @FXML
    void handleAIChat(ActionEvent event) {
        navigateToFXML("AIChat.fxml", event);
    }
    
    @FXML
    void handleDocuments(ActionEvent event) {
        navigateToFXML("Document.fxml", event);
    }

    // Method to dynamically set the post content from the previous screen
    public void setPostData(String title) {
        if (postTitleLabel != null) {
            postTitleLabel.setText(title);
        }
    }
    
    private void showReplyInput() {
        if (replyContainer != null) {
            VBox replyBox = new VBox(10);
            replyBox.setStyle("-fx-border-color: #999; -fx-padding: 15;");
            
            TextArea replyText = new TextArea();
            replyText.setPromptText("Write your reply...");
            replyText.setPrefRowCount(3);
            
            Button submitBtn = new Button("Submit Reply");
            submitBtn.setOnAction(e -> {
                String reply = replyText.getText();
                if (!reply.trim().isEmpty()) {
                    addReply("Current User", reply);
                    replyContainer.getChildren().remove(replyBox);
                }
            });
            
            replyBox.getChildren().addAll(new Label("Your Reply:"), replyText, submitBtn);
            replyContainer.getChildren().add(replyBox);
        }
    }
    
    private void addReply(String author, String content) {
        if (replyContainer != null) {
            VBox replyBox = new VBox(5);
            Label authorLabel = new Label(author + " replies:");
            authorLabel.setStyle("-fx-text-fill: #666;");
            
            VBox contentBox = new VBox(5);
            contentBox.setStyle("-fx-border-color: #999; -fx-padding: 15;");
            Label contentLabel = new Label(content);
            contentLabel.setWrapText(true);
            contentBox.getChildren().add(contentLabel);
            
            Hyperlink replyLink = new Hyperlink("Reply");
            replyLink.setOnAction(e -> showReplyInput());
            
            replyBox.getChildren().addAll(authorLabel, contentBox, replyLink);
            replyContainer.getChildren().add(replyBox);
        }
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