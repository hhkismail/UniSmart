package groupassignment.unismart;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

public class DocumentController {

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> categoryFilter;

    @FXML
    private FlowPane documentFlowPane;
    
    private DocumentService documentService;

    @FXML
    public void initialize() {
        // Get services from ServiceManager
        documentService = ServiceManager.getInstance().getDocumentService();
        
        // Initialize categories
        if (categoryFilter != null) {
            categoryFilter.setItems(FXCollections.observableArrayList(
                "All", "Campus Central", "Visa Requirements", "IT & LMS", "Facilities"
            ));
            categoryFilter.setValue("All");
        }
        
        // Set up search field listener
        if (searchField != null) {
            searchField.setOnAction(this::handleSearch);
        }
        
        // Set up category filter listener
        if (categoryFilter != null) {
            categoryFilter.setOnAction(e -> handleCategoryFilter());
        }
        
        // Load documents from service
        loadDocuments();
    }

    private void loadDocuments() {
        if (documentFlowPane == null) return;
        
        documentFlowPane.getChildren().clear();
        
        if (documentService != null) {
            ArrayList<Document> documents = documentService.getAllDocuments();
            for (Document doc : documents) {
                addDocumentCard(doc);
            }
        } else {
            // Fallback: Add sample documents (create dummy Document objects)
            addDocumentCard("Campus Location and Facilities", "Details about the campus community...", null);
            addDocumentCard("Visa Requirements", "Information about visa application process...", null);
            addDocumentCard("IT & LMS Guide", "Guide to using IT services and LMS...", null);
        }
    }
    
    private void addDocumentCard(Document doc) {
        addDocumentCard(doc.getTitle(), 
                       doc.getDescription() != null ? doc.getDescription() : "No description available",
                       doc);
    }
    
    private void addDocumentCard(String title, String description, Document doc) {
        VBox card = new VBox(10);
        card.setPrefWidth(300);
        card.setStyle("-fx-border-color: #999; -fx-background-color: white;");
        
        // Image placeholder
        VBox imagePlaceholder = new VBox();
        imagePlaceholder.setPrefHeight(180);
        imagePlaceholder.setStyle("-fx-background-color: #E0E0E0;");
        Label cameraIcon = new Label("📷");
        cameraIcon.setStyle("-fx-font-size: 48px; -fx-text-fill: #999;");
        imagePlaceholder.getChildren().add(cameraIcon);
        
        // Content
        VBox content = new VBox(10);
        content.setPadding(new Insets(15));
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        titleLabel.setWrapText(true);
        Label descLabel = new Label(description);
        descLabel.setStyle("-fx-text-fill: #444;");
        descLabel.setWrapText(true);
        
        // Download button
        Button downloadBtn = new Button("Download PDF");
        downloadBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #0066cc; -fx-underline: true;");
        downloadBtn.setOnAction(e -> {
            if (doc != null) {
                downloadDocument(doc);
            } else {
                showError("Document information not available.");
            }
        });
        
        content.getChildren().addAll(titleLabel, descLabel, downloadBtn);
        card.getChildren().addAll(imagePlaceholder, content);
        documentFlowPane.getChildren().add(card);
    }

    @FXML
    void handleSearch(ActionEvent event) {
        String query = searchField != null ? searchField.getText() : "";
        System.out.println("Searching for: " + query);
        // Filter documents based on search query
        filterDocuments(query);
    }
    
    private void handleCategoryFilter() {
        String category = categoryFilter != null ? categoryFilter.getValue() : "All";
        System.out.println("Filtering by category: " + category);
        // Filter documents by category
        filterDocuments(searchField != null ? searchField.getText() : "");
    }
    
    private void filterDocuments(String searchQuery) {
        if (documentFlowPane == null) return;
        
        String category = categoryFilter != null ? categoryFilter.getValue() : "All";
        
        documentFlowPane.getChildren().clear();
        
        if (documentService != null) {
            ArrayList<Document> documents = documentService.getAllDocuments();
            for (Document doc : documents) {
                // Filter by search query
                if (searchQuery != null && !searchQuery.trim().isEmpty()) {
                    String query = searchQuery.toLowerCase();
                    if (!doc.getTitle().toLowerCase().contains(query) &&
                        (doc.getDescription() == null || !doc.getDescription().toLowerCase().contains(query))) {
                        continue;
                    }
                }
                
                // Filter by category
                if (category != null && !category.equals("All")) {
                    if (doc.getCategory() == null || !doc.getCategory().equals(category)) {
                        continue;
                    }
                }
                
                addDocumentCard(doc);
            }
        }
    }
    
    private void downloadDocument(Document doc) {
        if (doc == null || doc.getContentPath() == null) {
            showError("No document available to download.");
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
                showError("File not found:\n" + source.getAbsolutePath());
                return;
            }
            
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save PDF Document");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            fileChooser.setInitialFileName(makeSafeFileName(doc.getTitle()) + getExtension(source.getName()));
            
            // Get the stage from the flow pane
            Stage stage = (Stage) documentFlowPane.getScene().getWindow();
            File dest = fileChooser.showSaveDialog(stage);
            
            if (dest == null) {
                return; // User cancelled
            }
            
            Files.copy(
                    source.toPath(),
                    dest.toPath(),
                    StandardCopyOption.REPLACE_EXISTING
            );
            
            showInfo("Document saved successfully:\n" + dest.getAbsolutePath());
            
        } catch (Exception ex) {
            ex.printStackTrace();
            showError("Failed to download the document:\n" + ex.getMessage());
        }
    }
    
    private String getExtension(String name) {
        int idx = name.lastIndexOf('.');
        if (idx >= 0) {
            return name.substring(idx);
        }
        return "";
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
}