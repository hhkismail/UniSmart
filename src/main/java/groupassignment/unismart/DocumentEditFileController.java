package groupassignment.unismart;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.geometry.Insets;
import javafx.stage.Stage;

import java.io.IOException;

public class DocumentEditFileController {

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> categoryFilter;

    @FXML
    private FlowPane documentFlowPane;

    @FXML
    public void initialize() {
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
        
        // Load initial documents
        loadDocuments();
    }

    @FXML
    void handleAddDocument(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AddingDocuments.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            System.err.println("Error loading AddingDocuments.fxml: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    void handleEditDocument(ActionEvent event) {
        System.out.println("Opening Document Editor...");
        // Navigate to document edit view
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("EdditingDocs.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            System.err.println("Error loading EdditingDocs.fxml: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    void handleSearch(ActionEvent event) {
        String query = searchField != null ? searchField.getText() : "";
        System.out.println("Searching for: " + query);
        filterDocuments(query);
    }
    
    private void handleCategoryFilter() {
        String category = categoryFilter != null ? categoryFilter.getValue() : "All";
        System.out.println("Filtering by category: " + category);
        filterDocuments(searchField != null ? searchField.getText() : "");
    }
    
    private void loadDocuments() {
        if (documentFlowPane != null) {
            documentFlowPane.getChildren().clear();
            // Add sample document cards
            addDocumentCard("Campus Location and Facilities", "Details about the campus community...");
            addDocumentCard("Visa Requirements", "Information about visa application process...");
            addDocumentCard("IT & LMS Guide", "Guide to using IT services and LMS...");
        }
    }
    
    private void addDocumentCard(String title, String description) {
        VBox card = new VBox(10);
        card.setPrefWidth(300);
        card.setStyle("-fx-border-color: #999; -fx-background-color: white;");
        
        // Image placeholder
        VBox imagePlaceholder = new VBox();
        imagePlaceholder.setPrefHeight(180);
        imagePlaceholder.setStyle("-fx-background-color: #E0E0E0;");
        imagePlaceholder.getChildren().add(new Label("📷"));
        
        // Content
        VBox content = new VBox(10);
        content.setPadding(new Insets(15));
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        titleLabel.setWrapText(true);
        Label descLabel = new Label(description);
        descLabel.setStyle("-fx-text-fill: #444;");
        descLabel.setWrapText(true);
        content.getChildren().addAll(titleLabel, descLabel);
        
        card.getChildren().addAll(imagePlaceholder, content);
        documentFlowPane.getChildren().add(card);
    }
    
    private void filterDocuments(String searchQuery) {
        // Implementation for filtering documents
        // This would filter the documentFlowPane children based on search query and category
    }
}