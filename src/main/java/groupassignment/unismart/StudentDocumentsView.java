package groupassignment.unismart;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

public class StudentDocumentsView {

    private BorderPane root;
    private DocumentService documentService;

    private VBox documentsContainer;
    private TextField tfSearch;

    public StudentDocumentsView(DocumentService documentService) {
        this.documentService = documentService;
        buildUI();
        loadDocuments(documentService.getAllDocuments());
    }

    public Parent getRoot() {
        return root;
    }

    private void buildUI() {

        root = new BorderPane();
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: white;");

        // ===== TOP BAR =====
        Label lblTitle = new Label("Documents");
        lblTitle.setStyle("-fx-font-size: 26px; -fx-text-fill: #3F3F3F;");

        tfSearch = new TextField();
        tfSearch.setPromptText("Search documents...");
        tfSearch.setPrefWidth(320);
        tfSearch.setStyle(
                "-fx-border-color: #3F3F3F;" +
                        "-fx-border-width: 2;" +
                        "-fx-font-size: 14px;"
        );

        tfSearch.setOnKeyReleased(e -> search());

        HBox top = new HBox(20, lblTitle, tfSearch);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(10, 0, 20, 0));

        // ===== DOCUMENT LIST =====
        documentsContainer = new VBox(18);
        documentsContainer.setPadding(new Insets(10));

        ScrollPane scroll = new ScrollPane(documentsContainer);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color: white;");

        root.setTop(top);
        root.setCenter(scroll);
    }

    private void loadDocuments(ArrayList<Document> documents) {

        documentsContainer.getChildren().clear();

        if (documents == null || documents.isEmpty()) {
            Label empty = new Label("No documents available.");
            empty.setStyle("-fx-font-size: 16px; -fx-text-fill: #777777;");
            documentsContainer.getChildren().add(empty);
            return;
        }

        for (int i = 0; i < documents.size(); i++) {
            Document d = documents.get(i);
            documentsContainer.getChildren().add(createDocumentCard(d));
        }
    }

    private VBox createDocumentCard(Document doc) {

        Label lblCategory = new Label(doc.getCategory());
        lblCategory.setStyle("-fx-font-size: 13px; -fx-text-fill: #666666;");

        Label lblTitle = new Label(doc.getTitle());
        lblTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #3F3F3F;");
        lblTitle.setWrapText(true);

        Label lblDesc = new Label(doc.getDescription());
        lblDesc.setStyle("-fx-font-size: 14px; -fx-text-fill: #3F3F3F;");
        lblDesc.setWrapText(true);

        Label lblDownload = new Label("Download Document");
        lblDownload.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #3F3F3F;" +
                        "-fx-underline: true;"
        );

        lblDownload.setOnMouseClicked(e -> downloadDocument(doc));

        VBox card = new VBox(10, lblCategory, lblTitle, lblDesc, lblDownload);
        card.setPadding(new Insets(15));
        card.setStyle(
                "-fx-background-color: #F5F5F5;" +
                        "-fx-border-color: #BDBDBD;" +
                        "-fx-border-width: 2;"
        );

        return card;
    }

    private void search() {

        String q = tfSearch.getText();

        if (q == null || q.trim().isEmpty()) {
            loadDocuments(documentService.getAllDocuments());
            return;
        }

        ArrayList<Document> results = new ArrayList<>();
        String keyword = q.toLowerCase();

        for (int i = 0; i < documentService.getAllDocuments().size(); i++) {

            Document d = documentService.getAllDocuments().get(i);

            if ((d.getTitle() != null && d.getTitle().toLowerCase().contains(keyword)) ||
                    (d.getDescription() != null && d.getDescription().toLowerCase().contains(keyword)) ||
                    (d.getCategory() != null && d.getCategory().toLowerCase().contains(keyword))) {

                results.add(d);
            }
        }

        loadDocuments(results);
    }

    // ================= DOWNLOAD LOGIC =================

    private void downloadDocument(Document doc) {

        try {
            File source = new File(doc.getContentPath());

            // Handle relative paths like "uploads/visa.pdf"
            if (!source.isAbsolute()) {
                source = new File(System.getProperty("user.dir"), doc.getContentPath());
            }

            if (!source.exists()) {
                showError("File not found:\n" + source.getAbsolutePath());
                return;
            }

            FileChooser fc = new FileChooser();
            fc.setTitle("Save Document");
            fc.setInitialFileName(makeSafeFileName(doc.getTitle()) + getExtension(source.getName()));

            File dest = fc.showSaveDialog(root.getScene().getWindow());

            if (dest == null) {
                return; // user cancelled
            }

            Files.copy(source.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);

            showInfo("Document saved successfully:\n" + dest.getAbsolutePath());

        } catch (Exception ex) {
            ex.printStackTrace();
            showError("Failed to download the document.");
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
