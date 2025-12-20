package groupassignment.unismart;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

public class AdminAddingDocumentsController {

    @FXML
    private TextField titleField;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private ComboBox<String> categoryComboBox;

    @FXML
    private Label fileNameLabel;

    private Document editingDocument = null;
    private File selectedFile = null;

    @FXML
    public void initialize() {
        // Populating the ComboBox with categories matching document data
        categoryComboBox.setItems(FXCollections.observableArrayList(
                "Academic", "Administration", "Technology", "Financial", "Student Services", "Campus Life", "IT & LMS"
        ));
    }

    /**
     * Set document for editing (called from AdminDocumentsController)
     */
    public void setDocumentForEditing(Document doc) {
        this.editingDocument = doc;
        if (doc != null) {
            if (titleField != null) titleField.setText(doc.getTitle() != null ? doc.getTitle() : "");
            if (descriptionArea != null) descriptionArea.setText(doc.getDescription() != null ? doc.getDescription() : "");
            if (categoryComboBox != null && doc.getCategory() != null) categoryComboBox.setValue(doc.getCategory());
            if (fileNameLabel != null && doc.getContentPath() != null) {
                File f = new File(doc.getContentPath());
                fileNameLabel.setText(f.getName());
            }
        }
    }

    @FXML
    void handleUploadFile(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Document File");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("PDF Files", "*.pdf"),
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        selectedFile = fileChooser.showOpenDialog(stage);
        
        if (selectedFile != null) {
            fileNameLabel.setText(selectedFile.getName());
            System.out.println("Selected file: " + selectedFile.getAbsolutePath());
        }
    }

    @FXML
    void handleSave(ActionEvent event) {
        String title = titleField.getText();
        String desc = descriptionArea.getText();
        String category = categoryComboBox.getValue();

        if (title.isEmpty() || desc.isEmpty() || category == null) {
            System.out.println("Error: Please fill in all fields.");
            return;
        }

        DocumentService docService = ServiceManager.getInstance().getDocumentService();
        FileDataStore dataStore = ServiceManager.getInstance().getDataStore();

        if (docService == null) {
            System.err.println("Document service not available.");
            return;
        }

        String docId;
        if (editingDocument != null) {
            // Update existing document
            docId = editingDocument.getDocumentId();
            editingDocument.setTitle(title);
            editingDocument.setDescription(desc);
            editingDocument.setCategory(category);
            if (selectedFile != null) {
                editingDocument.setContentPath(selectedFile.getAbsolutePath());
            }
            System.out.println("Updated Document: " + title);
            
            // Update RAG document
            createOrUpdateRagDocument(docId, title, category, desc);
        } else {
            // Create new document
            docId = "DOC-" + System.currentTimeMillis();
            String contentPath = selectedFile != null ? selectedFile.getAbsolutePath() : "";
            Admin currentAdmin = ServiceManager.getInstance().getCurrentAdmin();
            String authorId = currentAdmin != null ? currentAdmin.getUserID() : "ADMIN";

            Document newDoc = new Document(docId, title, category, desc, contentPath, authorId, LocalDateTime.now());
            docService.addDocument(newDoc);
            System.out.println("Created new Document: " + title);
            
            // Create RAG document for AI
            createOrUpdateRagDocument(docId, title, category, desc);
        }

        // Save to file
        if (dataStore != null) {
            dataStore.saveDocuments(docService.getAllDocuments());
        }

        // Reload RAG engine to pick up new document
        ChatService chatService = ServiceManager.getInstance().getChatService();
        if (chatService != null) {
            chatService.reloadRagEngine();
            System.out.println("✅ RAG Engine reloaded with new document");
        }

        // Navigate back to document list
        navigateToFXML("AdminDocuments.fxml", event);
    }

    /**
     * Creates or updates a RAG text document in src/Data/rag_docs/
     * If a PDF file is selected, extracts text from the PDF.
     * Otherwise, uses the description.
     */
    private void createOrUpdateRagDocument(String docId, String title, String category, String description) {
        try {
            // If a PDF file is selected, extract text from it using PdfExtractionService
            if (selectedFile != null && selectedFile.getName().toLowerCase().endsWith(".pdf")) {
                String extractedPath = PdfExtractionService.extractAndSaveToRag(selectedFile, title);
                if (extractedPath != null) {
                    System.out.println("✅ PDF content extracted to RAG: " + extractedPath);
                    return; // PDF extraction successful, no need to create description-based file
                } else {
                    System.out.println("⚠️ PDF extraction failed, falling back to description-based RAG document");
                }
            }
            
            // Fallback: Create RAG document from description (if no PDF or extraction failed)
            String safeTitle = title.replaceAll("[^a-zA-Z0-9\\s]", "").replaceAll("\\s+", "_");
            String filename = safeTitle + ".txt";
            
            // RAG docs folder path
            Path ragDocsPath = Paths.get("src", "Data", "rag_docs");
            
            // Create directory if it doesn't exist
            if (!Files.exists(ragDocsPath)) {
                Files.createDirectories(ragDocsPath);
            }
            
            // Create the RAG document file
            Path filePath = ragDocsPath.resolve(filename);
            
            // Write content to the file
            StringBuilder content = new StringBuilder();
            content.append("Document: ").append(title).append("\n");
            content.append("Category: ").append(category).append("\n");
            content.append("ID: ").append(docId).append("\n");
            content.append("\n");
            content.append("Description:\n");
            content.append(description).append("\n");
            
            Files.writeString(filePath, content.toString());
            
            System.out.println("✅ Created RAG document from description: " + filePath.toAbsolutePath());
            
        } catch (Exception e) {
            System.err.println("❌ Failed to create RAG document: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    void handleCancel(ActionEvent event) {
        // Navigate back to document list
        navigateToFXML("AdminDocuments.fxml", event);
    }

    @FXML
    void handleDelete(ActionEvent event) {
        if (editingDocument != null) {
            DocumentService docService = ServiceManager.getInstance().getDocumentService();
            FileDataStore dataStore = ServiceManager.getInstance().getDataStore();

            if (docService != null) {
                docService.deleteDocument(editingDocument.getDocumentId());
                if (dataStore != null) {
                    dataStore.saveDocuments(docService.getAllDocuments());
                }
                System.out.println("Deleted Document: " + editingDocument.getTitle());
            }
        }
        // Navigate back to document list
        navigateToFXML("AdminDocuments.fxml", event);
    }

    @FXML
    void handleReturn(ActionEvent event) {
        navigateToFXML("AdminDocuments.fxml", event);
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