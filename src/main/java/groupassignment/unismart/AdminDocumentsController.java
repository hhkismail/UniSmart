package groupassignment.unismart;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;

public class AdminDocumentsController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private VBox documentListContainer;
    @FXML private Button logout;
    @FXML private Button BlogTransfer;
    @FXML private Button DashTransfer;
    @FXML private Label adminLabel;

    private DocumentService documentService;

    @FXML
    public void initialize() {
        // Get DocumentService from ServiceManager
        documentService = ServiceManager.getInstance().getDocumentService();

        // Initialize categories
        if (categoryFilter != null) {
            categoryFilter.setItems(FXCollections.observableArrayList(
                "All", "Academic", "Administration", "Technology", "Financial", "Student Services", "Campus Life", "IT & LMS"
            ));
            categoryFilter.setValue("All");
            categoryFilter.setOnAction(e -> loadDocuments());
        }

        // Set up search field listener
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> loadDocuments());
        }

        // Set up navigation buttons
        if (logout != null) {
            logout.setOnAction(this::handleLogout);
        }
        if (BlogTransfer != null) {
            BlogTransfer.setOnAction(this::handleGoToBlogs);
        }
        if (DashTransfer != null) {
            DashTransfer.setOnAction(this::handleGoToDashboard);
        }

        // Display admin name
        Admin currentAdmin = ServiceManager.getInstance().getCurrentAdmin();
        if (adminLabel != null && currentAdmin != null) {
            adminLabel.setText("Admin: " + currentAdmin.getName());
        }

        // Load documents
        loadDocuments();
    }

    private void loadDocuments() {
        if (documentListContainer == null) return;

        documentListContainer.getChildren().clear();

        if (documentService == null) {
            Label noService = new Label("Document service not available.");
            noService.setStyle("-fx-text-fill: red;");
            documentListContainer.getChildren().add(noService);
            return;
        }

        ArrayList<Document> allDocs = documentService.getAllDocuments();

        if (allDocs == null || allDocs.isEmpty()) {
            Label noDocs = new Label("No documents found. Click '+ Add New' to add a document.");
            noDocs.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
            documentListContainer.getChildren().add(noDocs);
            return;
        }

        // Filter by search and category
        String searchQuery = searchField != null ? searchField.getText().toLowerCase().trim() : "";
        String selectedCategory = categoryFilter != null ? categoryFilter.getValue() : "All";

        for (Document doc : allDocs) {
            // Category filter
            if (selectedCategory != null && !selectedCategory.equals("All")) {
                if (doc.getCategory() == null || !doc.getCategory().equalsIgnoreCase(selectedCategory)) {
                    continue;
                }
            }

            // Search filter
            if (!searchQuery.isEmpty()) {
                String title = doc.getTitle() != null ? doc.getTitle().toLowerCase() : "";
                String desc = doc.getDescription() != null ? doc.getDescription().toLowerCase() : "";
                if (!title.contains(searchQuery) && !desc.contains(searchQuery)) {
                    continue;
                }
            }

            HBox row = createDocumentRow(doc);
            documentListContainer.getChildren().add(row);
        }

        if (documentListContainer.getChildren().isEmpty()) {
            Label noMatch = new Label("No documents match your search criteria.");
            noMatch.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
            documentListContainer.getChildren().add(noMatch);
        }
    }

    private HBox createDocumentRow(Document doc) {
        HBox row = new HBox(15);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-border-color: #DDD; -fx-border-radius: 5; -fx-background-color: #f9f9f9; -fx-background-radius: 5;");
        row.setPadding(new Insets(15));

        // Title and description
        VBox infoBox = new VBox(5);
        Label titleLabel = new Label(doc.getTitle() != null ? doc.getTitle() : "Untitled");
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

        Label descLabel = new Label(doc.getDescription() != null ? doc.getDescription() : "No description");
        descLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
        descLabel.setWrapText(true);
        descLabel.setMaxWidth(400);

        Label categoryLabel = new Label("Category: " + (doc.getCategory() != null ? doc.getCategory() : "N/A"));
        categoryLabel.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");

        infoBox.getChildren().addAll(titleLabel, descLabel, categoryLabel);
        HBox.setHgrow(infoBox, Priority.ALWAYS);

        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Edit button
        Button editBtn = new Button("Edit");
        editBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 5;");
        editBtn.setOnAction(e -> handleEditDocument(doc));

        // Delete button
        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle("-fx-background-color: #FF5252; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 5;");
        deleteBtn.setOnAction(e -> handleDeleteDocument(doc.getDocumentId()));

        row.getChildren().addAll(infoBox, spacer, editBtn, deleteBtn);
        return row;
    }

    private void handleEditDocument(Document doc) {
        System.out.println("Editing document: " + doc.getTitle());
        // Store the document ID for editing
        // Navigate to AddingDocuments.fxml (which can be used for editing too)
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AddingDocuments.fxml"));
            Parent root = loader.load();
            
            // Get the controller and set the document for editing
            AdminAddingDocumentsController controller = loader.getController();
            if (controller != null) {
                controller.setDocumentForEditing(doc);
            }
            
            Stage stage = (Stage) documentListContainer.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            System.err.println("Error loading AddingDocuments.fxml: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleDeleteDocument(String documentId) {
        if (documentService == null || documentId == null) return;

        // Confirmation dialog
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Document");
        alert.setHeaderText("Are you sure you want to delete this document?");
        alert.setContentText("This action cannot be undone.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean deleted = documentService.deleteDocument(documentId);
                if (deleted) {
                    // Save to file
                    FileDataStore dataStore = ServiceManager.getInstance().getDataStore();
                    if (dataStore != null) {
                        dataStore.saveDocuments(documentService.getAllDocuments());
                    }
                    System.out.println("Document deleted: " + documentId);
                    loadDocuments(); // Refresh the list
                } else {
                    System.err.println("Failed to delete document: " + documentId);
                }
            }
        });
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
    void handleRefresh(ActionEvent event) {
        // Reload documents from file
        FileDataStore dataStore = ServiceManager.getInstance().getDataStore();
        if (dataStore != null && documentService != null) {
            ArrayList<Document> reloaded = dataStore.loadDocuments();
            documentService.getAllDocuments().clear();
            documentService.getAllDocuments().addAll(reloaded);
        }
        loadDocuments();
    }

    @FXML
    void handleLogout(ActionEvent event) {
        navigateToFXML("AdminLogin.fxml", event);
    }

    @FXML
    void handleGoToBlogs(ActionEvent event) {
        navigateToFXML("AdminBlog.fxml", event);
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
