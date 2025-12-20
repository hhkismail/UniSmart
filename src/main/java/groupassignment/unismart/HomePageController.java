package groupassignment.unismart;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class HomePageController {

    @FXML private Button AIChatBtn;
    @FXML private Button DocsBtn;
    @FXML private Button BlogBtn;
    @FXML private Button SettingBtn;
    @FXML private TextField SearchBar;
    @FXML private Button VisaBtn;
    @FXML private Button ITBtn;
    @FXML private Button CampusBtn;

    @FXML
    private Label studentIdLabel; // This matches the fx:id we just added
    
    private java.util.function.Consumer<String> onQuestionCallback;

    // This method receives the ID and name and displays in format: "Student Id: value Name: value"
    public void setDisplayName(String studentId, String name) {
        if (studentIdLabel != null) {
            studentIdLabel.setText("Student Id: " + studentId + " Name: " + name);
        }
    }
    
    // Overloaded method for backward compatibility (only receives ID)
    public void setDisplayName(String id) {
        setDisplayName(id, ""); // Call the main method with empty name
    }
    
    // Set callback for when user asks a question (from quick buttons or search)
    public void setOnQuestionCallback(java.util.function.Consumer<String> callback) {
        this.onQuestionCallback = callback;
    }
    
    @FXML
    public void initialize() {
        // This runs as soon as the Home Page opens
        System.out.println("Home Page Loaded!");
        
        // Set up button handlers to use FXML navigation
        if (AIChatBtn != null) {
            AIChatBtn.setOnAction(this::handleAIChat);
        }
        if (DocsBtn != null) {
            DocsBtn.setOnAction(this::handleDocuments);
        }
        if (BlogBtn != null) {
            BlogBtn.setOnAction(this::handleBlogs);
        }
        if (SettingBtn != null) {
            SettingBtn.setOnAction(this::handleSettings);
        }
        if (VisaBtn != null) {
            VisaBtn.setOnAction(e -> {
                if (onQuestionCallback != null) {
                    onQuestionCallback.accept("Visa requirements");
                } else {
                    navigateToAIChat("Visa requirements");
                }
            });
        }
        if (ITBtn != null) {
            ITBtn.setOnAction(e -> {
                if (onQuestionCallback != null) {
                    onQuestionCallback.accept("IT and LMS");
                } else {
                    navigateToAIChat("IT and LMS");
                }
            });
        }
        if (CampusBtn != null) {
            CampusBtn.setOnAction(e -> {
                if (onQuestionCallback != null) {
                    onQuestionCallback.accept("Campus facilities");
                } else {
                    navigateToAIChat("Campus facilities");
                }
            });
        }
        if (SearchBar != null) {
            SearchBar.setOnAction(e -> {
                String query = SearchBar.getText();
                if (onQuestionCallback != null && query != null && !query.trim().isEmpty()) {
                    onQuestionCallback.accept(query.trim());
                } else {
                    navigateToAIChat(query);
                }
            });
        }
    }
    
    @FXML
    private void handleAIChat(ActionEvent event) {
        navigateToFXML("AIChat.fxml", event);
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
    private void handleSettings(ActionEvent event) {
        navigateToFXML("Settings.fxml", event);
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
    
    private void navigateToAIChat(String question) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AIChat.fxml"));
            Parent root = loader.load();
            AIChatController controller = loader.getController();
            if (controller != null && question != null && !question.trim().isEmpty()) {
                // Set the question in the input field if controller supports it
                controller.setQuestion(question);
            }
            Stage stage = (Stage) SearchBar.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            System.err.println("Error loading AIChat.fxml: " + e.getMessage());
            e.printStackTrace();
        }
    }
}