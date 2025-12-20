package groupassignment.unismart;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

public class AdminDocumentsView {

    private BorderPane root;
    private FileDataStore dataStore;
    private DocumentService documentService;
    private ChatService chatService;

    private VBox documentsContainer;
    private TextField tfSearch;
    private TextField tfTitle;
    private TextField tfCategory;
    private TextArea taDescription;
    private Label lblSelectedFile;

    private File selectedFile;

    public AdminDocumentsView(FileDataStore dataStore, DocumentService documentService, ChatService chatService) {
        this.dataStore = dataStore;
        this.documentService = documentService;
        this.chatService = chatService;
        buildUI();
        loadDocuments();
    }

    public Parent getRoot() {
        return root;
    }

    private void buildUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: white;");

        // ===== TOP: Header and Search =====
        VBox top = new VBox(15);
        top.setPadding(new Insets(20));

        HBox headerRow = new HBox(15);
        Label lblTitle = new Label("Manage Documents");
        lblTitle.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #3F3F3F;");
        
        VBox spacer = new VBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        tfSearch = new TextField();
        tfSearch.setPromptText("Search documents...");
        tfSearch.setPrefWidth(300);
        tfSearch.setPrefHeight(35);
        tfSearch.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #BDBDBD;" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 5px;"
        );
        tfSearch.textProperty().addListener((obs, oldVal, newVal) -> search());

        headerRow.getChildren().addAll(lblTitle, spacer, tfSearch);
        top.getChildren().add(headerRow);

        // ===== CENTER: Documents List =====
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: white;");

        documentsContainer = new VBox(12);
        documentsContainer.setPadding(new Insets(15));
        scrollPane.setContent(documentsContainer);

        // ===== RIGHT: Upload Form =====
        VBox uploadForm = createUploadForm();

        // ===== LAYOUT =====
        SplitPane splitPane = new SplitPane();
        splitPane.getItems().addAll(scrollPane, uploadForm);
        splitPane.setDividerPositions(0.65);

        VBox center = new VBox(10);
        center.getChildren().addAll(top, splitPane);
        VBox.setVgrow(splitPane, Priority.ALWAYS);

        root.setCenter(center);
    }

    private VBox createUploadForm() {
        VBox form = new VBox(15);
        form.setPadding(new Insets(20));
        form.setPrefWidth(400);
        form.setStyle("-fx-background-color: #F5F5F5;");

        Label lblFormTitle = new Label("Upload New Document");
        lblFormTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #3F3F3F;");

        // File selection
        Label lblFile = new Label("PDF File:");
        lblFile.setStyle("-fx-font-size: 14px; -fx-text-fill: #3F3F3F;");

        HBox fileRow = new HBox(10);
        Button btnSelectFile = new Button("Choose PDF");
        btnSelectFile.setStyle(
                "-fx-background-color: #4CAF50;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-padding: 8 15;"
        );
        btnSelectFile.setOnAction(e -> selectFile());

        lblSelectedFile = new Label("No file selected");
        lblSelectedFile.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");
        lblSelectedFile.setWrapText(true);
        HBox.setHgrow(lblSelectedFile, Priority.ALWAYS);

        fileRow.getChildren().addAll(btnSelectFile, lblSelectedFile);

        // Title
        Label lblTitle = new Label("Title:");
        lblTitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #3F3F3F;");
        tfTitle = new TextField();
        tfTitle.setPrefHeight(35);
        tfTitle.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #BDBDBD;" +
                        "-fx-border-width: 1px;"
        );

        // Category
        Label lblCategory = new Label("Category:");
        lblCategory.setStyle("-fx-font-size: 14px; -fx-text-fill: #3F3F3F;");
        tfCategory = new TextField();
        tfCategory.setPrefHeight(35);
        tfCategory.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #BDBDBD;" +
                        "-fx-border-width: 1px;"
        );

        // Description
        Label lblDescription = new Label("Description:");
        lblDescription.setStyle("-fx-font-size: 14px; -fx-text-fill: #3F3F3F;");
        taDescription = new TextArea();
        taDescription.setPrefRowCount(4);
        taDescription.setWrapText(true);
        taDescription.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #BDBDBD;" +
                        "-fx-border-width: 1px;"
        );

        // Upload button
        Button btnUpload = new Button("Upload Document");
        btnUpload.setStyle(
                "-fx-background-color: #2196F3;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 12 30;"
        );
        btnUpload.setMaxWidth(Double.MAX_VALUE);
        btnUpload.setOnAction(e -> uploadDocument());

        form.getChildren().addAll(
                lblFormTitle,
                lblFile, fileRow,
                lblTitle, tfTitle,
                lblCategory, tfCategory,
                lblDescription, taDescription,
                btnUpload
        );

        return form;
    }

    private void selectFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select PDF Document");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("PDF Files", "*.pdf")
        );

        File file = fileChooser.showOpenDialog(root.getScene().getWindow());
        if (file != null) {
            selectedFile = file;
            lblSelectedFile.setText(file.getName());
            
            // Auto-fill title if empty
            if (tfTitle.getText().trim().isEmpty()) {
                String fileName = file.getName();
                String title = fileName.substring(0, fileName.lastIndexOf('.'));
                tfTitle.setText(title);
            }
        }
    }

    private void uploadDocument() {
        // Validate inputs
        if (selectedFile == null) {
            showError("Please select a PDF file.");
            return;
        }

        if (tfTitle.getText().trim().isEmpty()) {
            showError("Please enter a document title.");
            return;
        }

        if (tfCategory.getText().trim().isEmpty()) {
            showError("Please enter a category.");
            return;
        }

        if (taDescription.getText().trim().isEmpty()) {
            showError("Please enter a description.");
            return;
        }

        try {
            // Create uploads directory if it doesn't exist
            String base = System.getProperty("user.dir");
            String uploadsDir = base + File.separator + "uploads";
            Path uploadsPath = Paths.get(uploadsDir);
            if (!Files.exists(uploadsPath)) {
                Files.createDirectories(uploadsPath);
            }

            // Copy file to uploads directory
            String fileName = selectedFile.getName();
            File destFile = new File(uploadsDir, fileName);
            
            // Handle duplicate filenames
            int counter = 1;
            String baseFileName = fileName.substring(0, fileName.lastIndexOf('.'));
            String extension = fileName.substring(fileName.lastIndexOf('.'));
            while (destFile.exists()) {
                fileName = baseFileName + "_" + counter + extension;
                destFile = new File(uploadsDir, fileName);
                counter++;
            }

            Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            String contentPath = "uploads/" + fileName;

            // Extract PDF text and save to RAG documents
            System.out.println("📄 Extracting PDF content for RAG...");
            String ragPath = PdfExtractionService.extractAndSaveToRag(destFile, tfTitle.getText().trim());
            
            if (ragPath == null) {
                System.err.println("⚠️ Warning: PDF extraction failed, but document will still be uploaded.");
            } else {
                System.out.println("✅ PDF content extracted and saved to RAG documents");
            }

            // Create document
            String documentId = "D" + String.format("%03d", documentService.getAllDocuments().size() + 1);
            Document doc = new Document(
                    documentId,
                    tfTitle.getText().trim(),
                    tfCategory.getText().trim(),
                    taDescription.getText().trim(),
                    contentPath,
                    "A001", // Admin user ID
                    LocalDateTime.now()
            );

            // Add to service
            documentService.addDocument(doc);

            // Save to file
            dataStore.saveDocuments(documentService.getAllDocuments());

            // Reload RAG engine to pick up new document
            reloadRagEngine();

            // Clear form
            selectedFile = null;
            lblSelectedFile.setText("No file selected");
            tfTitle.clear();
            tfCategory.clear();
            taDescription.clear();

            // Refresh document list
            loadDocuments();

            showInfo("Document uploaded successfully!\n\nPDF content has been extracted and added to the AI knowledge base.");

        } catch (Exception e) {
            e.printStackTrace();
            showError("Failed to upload document: " + e.getMessage());
        }
    }

    private void reloadRagEngine() {
        // Reload the RAG engine to pick up new documents
        if (chatService != null) {
            chatService.reloadRagEngine();
            System.out.println("✅ RAG engine reloaded with new documents");
        }
    }

    private void loadDocuments() {
        documentsContainer.getChildren().clear();

        ArrayList<Document> documents = documentService.getAllDocuments();

        if (documents.isEmpty()) {
            Label lblEmpty = new Label("No documents found.");
            lblEmpty.setStyle("-fx-font-size: 16px; -fx-text-fill: #999999;");
            documentsContainer.getChildren().add(lblEmpty);
            return;
        }

        for (Document doc : documents) {
            VBox card = createDocumentCard(doc);
            documentsContainer.getChildren().add(card);
        }
    }

    private VBox createDocumentCard(Document doc) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #BDBDBD;" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 5px;"
        );

        Label lblCategory = new Label(doc.getCategory());
        lblCategory.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");

        Label lblTitle = new Label(doc.getTitle());
        lblTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #3F3F3F;");
        lblTitle.setWrapText(true);

        Label lblDesc = new Label(doc.getDescription());
        lblDesc.setStyle("-fx-font-size: 14px; -fx-text-fill: #3F3F3F;");
        lblDesc.setWrapText(true);

        Label lblPath = new Label("File: " + doc.getContentPath());
        lblPath.setStyle("-fx-font-size: 12px; -fx-text-fill: #999999;");

        HBox actions = new HBox(10);
        Button btnDelete = new Button("Delete");
        btnDelete.setStyle(
                "-fx-background-color: #f44336;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 12px;"
        );
        btnDelete.setOnAction(e -> deleteDocument(doc));

        actions.getChildren().add(btnDelete);

        card.getChildren().addAll(lblCategory, lblTitle, lblDesc, lblPath, actions);

        return card;
    }

    private void deleteDocument(Document doc) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Document");
        confirm.setHeaderText("Delete Document");
        confirm.setContentText("Are you sure you want to delete '" + doc.getTitle() + "'?\n\nThis will also remove it from the AI knowledge base.");
        
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Delete from service
                documentService.deleteDocument(doc.getDocumentId());
                
                // Delete RAG document
                PdfExtractionService.deleteRagDocument(doc.getTitle());
                
                // Save to file
                dataStore.saveDocuments(documentService.getAllDocuments());
                
                // Reload display
                loadDocuments();
                
                showInfo("Document deleted successfully.");
            }
        });
    }

    private void search() {
        String query = tfSearch.getText().toLowerCase().trim();
        
        if (query.isEmpty()) {
            loadDocuments();
            return;
        }

        documentsContainer.getChildren().clear();
        ArrayList<Document> documents = documentService.getAllDocuments();

        for (Document doc : documents) {
            if (doc.getTitle().toLowerCase().contains(query) ||
                doc.getCategory().toLowerCase().contains(query) ||
                doc.getDescription().toLowerCase().contains(query)) {
                VBox card = createDocumentCard(doc);
                documentsContainer.getChildren().add(card);
            }
        }

        if (documentsContainer.getChildren().isEmpty()) {
            Label lblEmpty = new Label("No documents match your search.");
            lblEmpty.setStyle("-fx-font-size: 16px; -fx-text-fill: #999999;");
            documentsContainer.getChildren().add(lblEmpty);
        }
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}

