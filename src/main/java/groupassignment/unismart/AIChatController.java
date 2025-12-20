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
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;

import java.io.IOException;
import java.io.File;
import java.awt.Desktop;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class AIChatController {

    @FXML private VBox chatContainer;
    @FXML private TextField chatInputField;
    @FXML private Label sourceTitleLabel;
    @FXML private Label sourcePathLabel;
    @FXML private Button SendBtn;
    @FXML private Button HomeBtn;
    @FXML private Button DocBtn;
    @FXML private Button BlogBtn;
    @FXML private ImageView sourceImageView;
    @FXML private Button ViewBtnTransfer;
    @FXML private Button DownloadBtn;
    
    private ChatService chatService;
    private DocumentService documentService;
    private FileDataStore dataStore;
    private Document lastSourcedDocument;

    @FXML
    public void initialize() {
        // Get services from ServiceManager
        ServiceManager sm = ServiceManager.getInstance();
        chatService = sm.getChatService();
        documentService = sm.getDocumentService();
        dataStore = sm.getDataStore();
        
        // Load existing messages
        if (chatService != null) {
            loadExistingMessages();
            // Update sourced document if one exists
            Document existingDoc = chatService.getLastSourcedDocument();
            if (existingDoc != null) {
                updateSourcedDocument(existingDoc);
            } else {
                clearSourcedDocument();
            }
        } else {
            clearSourcedDocument();
        }
        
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
        if (DownloadBtn != null) {
            DownloadBtn.setOnAction(this::handleDownloadDocument);
        }
    }
    
    private void loadExistingMessages() {
        if (chatService != null && chatContainer != null) {
            var messages = chatService.getAllMessages();
            for (ChatMessage msg : messages) {
                addMessage(msg.getContent(), msg.getRole() == MessageRole.USER);
            }
        }
    }
    
    // Method to set a question from external navigation (e.g., from HomePage)
    public void setQuestion(String question) {
        if (chatInputField != null && question != null && !question.trim().isEmpty()) {
            chatInputField.setText(question);
            // Auto-send the question
            handleSendMessage(new ActionEvent());
        }
    }

    @FXML
    void handleSendMessage(ActionEvent event) {
        String text = chatInputField != null ? chatInputField.getText() : "";
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        
        String question = text.trim();
        
        // Add user message
        addMessage(question, true);
        if (chatInputField != null) {
            chatInputField.clear();
        }
        
        // Disable input while processing
        if (chatInputField != null) {
            chatInputField.setDisable(true);
        }
        
        // Show thinking message
        addMessage("Thinking...", false);
        
        // Generate AI response in background thread
        new Thread(() -> {
            try {
                if (chatService != null) {
                    ChatService.ChatResponse response = chatService.generateResponse(question);
                    
                    // Update UI on JavaFX thread
                    javafx.application.Platform.runLater(() -> {
                        // Remove thinking message
                        if (chatContainer != null && chatContainer.getChildren().size() > 0) {
                            chatContainer.getChildren().remove(chatContainer.getChildren().size() - 1);
                        }
                        
                        // Add AI response
                        if (response != null && response.getAiMessage() != null) {
                            addMessage(response.getAiMessage().getContent(), false);
                            
                            // Update sourced document
                            if (response.getSourcedDocument() != null) {
                                updateSourcedDocument(response.getSourcedDocument());
                            } else {
                                clearSourcedDocument();
                            }
                        } else {
                            clearSourcedDocument();
                        }
                        
                        // Re-enable input
                        if (chatInputField != null) {
                            chatInputField.setDisable(false);
                        }
                    });
                }
            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    // Remove thinking message
                    if (chatContainer != null && chatContainer.getChildren().size() > 0) {
                        chatContainer.getChildren().remove(chatContainer.getChildren().size() - 1);
                    }
                    addMessage("Error: " + e.getMessage(), false);
                    if (chatInputField != null) {
                        chatInputField.setDisable(false);
                    }
                });
            }
        }).start();
    }

    private void addMessage(String message, boolean isUser) {
        if (chatContainer == null || message == null) return;
        
        HBox messageRow = new HBox(10);
        messageRow.setAlignment(isUser ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        messageRow.setPadding(new javafx.geometry.Insets(5));

        Label bubble = new Label(message);
        bubble.setWrapText(true);
        bubble.setMaxWidth(400);
        bubble.setStyle(isUser ?
                "-fx-background-color: #404040; -fx-text-fill: white; -fx-padding: 10; -fx-background-radius: 10;" :
                "-fx-background-color: #F0F0F0; -fx-padding: 10; -fx-border-color: #DDD; -fx-background-radius: 10;");

        messageRow.getChildren().add(bubble);
        chatContainer.getChildren().add(messageRow);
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
        // Get the last sourced document
        Document doc = chatService != null ? chatService.getLastSourcedDocument() : lastSourcedDocument;
        
        if (doc == null || doc.getContentPath() == null) {
            showError("No document available to view.");
            return;
        }
        
        try {
            String contentPath = doc.getContentPath();
            File file = new File(contentPath);
            
            // Handle relative paths like "uploads/visa.pdf"
            if (!file.isAbsolute()) {
                file = new File(System.getProperty("user.dir"), contentPath);
            }
            
            if (!file.exists()) {
                showError("File not found:\n" + file.getAbsolutePath());
                return;
            }
            
            // Verify it's a PDF file
            if (!file.getName().toLowerCase().endsWith(".pdf")) {
                showError("Only PDF documents can be viewed.");
                return;
            }
            
            // Open the PDF with the system's default PDF viewer
            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                if (desktop.isSupported(Desktop.Action.OPEN)) {
                    desktop.open(file);
                } else {
                    showError("Opening files is not supported on this system.");
                }
            } else {
                showError("Desktop operations are not supported on this system.");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            showError("Failed to open document:\n" + e.getMessage());
        }
    }
    
    private void updateSourcedDocument(Document doc) {
        if (doc == null) {
            clearSourcedDocument();
            return;
        }
        
        lastSourcedDocument = doc;
        
        // Update title
        if (sourceTitleLabel != null) {
            sourceTitleLabel.setText(doc.getTitle() != null ? doc.getTitle() : "—");
        }
        
        // Update path - show full path for PDF files
        if (sourcePathLabel != null) {
            if (doc.getContentPath() != null && doc.getContentPath().toLowerCase().endsWith(".pdf")) {
                String contentPath = doc.getContentPath();
                File file = new File(contentPath);
                if (!file.isAbsolute()) {
                    file = new File(System.getProperty("user.dir"), contentPath);
                }
                sourcePathLabel.setText("Path: " + file.getAbsolutePath());
                sourcePathLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
            } else {
                sourcePathLabel.setText("No PDF available");
                sourcePathLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #999999;");
            }
        }
    }
    
    private void clearSourcedDocument() {
        lastSourcedDocument = null;
        if (sourceTitleLabel != null) {
            sourceTitleLabel.setText("—");
        }
        if (sourcePathLabel != null) {
            sourcePathLabel.setText("—");
            sourcePathLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
        }
    }
    
    @FXML
    private void handleDownloadDocument(ActionEvent event) {
        // Get the last sourced document
        Document doc = chatService != null ? chatService.getLastSourcedDocument() : lastSourcedDocument;
        
        if (doc == null || doc.getContentPath() == null) {
            showError("No document available to download.");
            return;
        }
        
        // Only allow PDF downloads
        if (!doc.getContentPath().toLowerCase().endsWith(".pdf")) {
            showError("Only PDF documents can be downloaded.");
            return;
        }
        
        try {
            String contentPath = doc.getContentPath();
            File source = new File(contentPath);
            
            // Handle relative paths like "uploads/visa.pdf"
            if (!source.isAbsolute()) {
                source = new File(System.getProperty("user.dir"), contentPath);
            }
            
            if (!source.exists()) {
                showError("File not found:\n" + source.getAbsolutePath() + "\n\nPlease check if the file exists at this location.");
                return;
            }
            
            // Verify it's actually a PDF file
            if (!source.getName().toLowerCase().endsWith(".pdf")) {
                showError("This file is not a PDF document.");
                return;
            }
            
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save PDF Document");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            fileChooser.setInitialFileName(makeSafeFileName(doc.getTitle()) + ".pdf");
            
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            File dest = fileChooser.showSaveDialog(stage);
            
            if (dest == null) {
                return; // User cancelled
            }
            
            // Ensure .pdf extension
            if (!dest.getName().toLowerCase().endsWith(".pdf")) {
                dest = new File(dest.getParent(), dest.getName() + ".pdf");
            }
            
            Files.copy(
                    source.toPath(),
                    dest.toPath(),
                    StandardCopyOption.REPLACE_EXISTING
            );
            
            showInfo("PDF document saved successfully:\n" + dest.getAbsolutePath());
            
        } catch (Exception ex) {
            ex.printStackTrace();
            showError("Failed to download the PDF document:\n" + ex.getMessage());
        }
    }
    
    private String makeSafeFileName(String s) {
        if (s == null) return "document";
        return s.replaceAll("[\\\\/:*?\"<>|]", "_");
    }
    
    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
    
    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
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