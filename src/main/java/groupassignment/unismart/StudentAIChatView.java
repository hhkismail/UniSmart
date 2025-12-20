package groupassignment.unismart;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.layout.Region;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StudentAIChatView {

    private final FileDataStore store;
    private final ChatService chatService;
    private final DocumentService documentService;

    private BorderPane root;

    private VBox chatBox;
    private ScrollPane chatScroll;
    private TextField tfQuestion;

    private Label lblSourceTitle;
    private Label lblSourcePath;
    private HBox thinkingMessageNode; // Track thinking message for removal

    public StudentAIChatView(FileDataStore store, ChatService chatService, DocumentService documentService) {
        this.store = store;
        this.chatService = chatService;
        this.documentService = documentService;

        buildUI();
        loadExistingMessages();
    }

    public Node getRoot() {
        return root;
    }

    // allow Home page to send a question directly here
    public void askQuestion(String question) {

        if (question == null || question.trim().isEmpty()) {
            return;
        }

        tfQuestion.setText(question.trim());
        sendQuestion();
    }

    private void buildUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: white;");

        // ===== CENTER AREA =====
        VBox center = new VBox(15);
        center.setPadding(new Insets(20, 20, 20, 20));

        Label lblHeader = new Label("Write your question and our AI will help you.");
        lblHeader.setStyle("-fx-font-size: 18px; -fx-text-fill: #333333;");
        lblHeader.setMaxWidth(Double.MAX_VALUE);
        lblHeader.setAlignment(Pos.CENTER);

        chatBox = new VBox(12);
        chatBox.setPadding(new Insets(15, 15, 15, 15));
        chatBox.setFillWidth(true);

        chatScroll = new ScrollPane(chatBox);
        chatScroll.setFitToWidth(true);
        chatScroll.setFitToHeight(true);
        chatScroll.setStyle("-fx-background: white; -fx-background-color: white;");
        chatScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        chatScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        VBox.setVgrow(chatScroll, Priority.ALWAYS);

        tfQuestion = new TextField();
        tfQuestion.setPromptText("Type your question...");
        tfQuestion.setPrefHeight(40);
        tfQuestion.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #222222;" +
                        "-fx-border-width: 2px;" +
                        "-fx-font-size: 14px;"
        );

        tfQuestion.setOnAction(e -> sendQuestion());

        center.getChildren().addAll(lblHeader, chatScroll, tfQuestion);

        // ===== RIGHT AREA (Sourced) =====
        VBox right = new VBox(12);
        right.setPadding(new Insets(20, 20, 20, 20));
        right.setPrefWidth(330);
        right.setStyle("-fx-background-color: #bdbdbd;");

        Label lblSourcedFrom = new Label("Sourced from:");
        lblSourcedFrom.setStyle("-fx-font-size: 18px; -fx-text-fill: #333333;");

        VBox docCard = new VBox(12);
        docCard.setPadding(new Insets(15, 15, 15, 15));
        docCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #777777;" +
                        "-fx-border-width: 2px;"
        );

        StackPane imgHolder = new StackPane();
        Rectangle rect = new Rectangle(250, 160);
        rect.setFill(Color.web("#d9d9d9"));
        rect.setStroke(Color.web("#b0b0b0"));
        rect.setStrokeWidth(2);

        imgHolder.getChildren().add(rect);

        Label lblCategory = new Label("Documents");
        lblCategory.setStyle("-fx-font-size: 14px; -fx-text-fill: #333333;");

        lblSourceTitle = new Label("—");
        lblSourceTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #222222;");
        lblSourceTitle.setWrapText(true);

        lblSourcePath = new Label("—");
        lblSourcePath.setId("lblSourcePath");
        lblSourcePath.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
        lblSourcePath.setWrapText(true);

        Label lblAction = new Label("Download PDF");
        lblAction.setStyle(
                "-fx-font-size: 14px; " +
                "-fx-text-fill: #0066cc; " +
                "-fx-underline: true; " +
                "-fx-cursor: hand;"
        );

        lblAction.setOnMouseClicked(e -> {
            Document doc = chatService.getLastSourcedDocument();
            if (doc != null && doc.getContentPath() != null && doc.getContentPath().toLowerCase().endsWith(".pdf")) {
                downloadDocument(doc);
            } else {
                showError("No PDF document available to download.");
            }
        });

        docCard.getChildren().addAll(imgHolder, lblCategory, lblSourceTitle, lblSourcePath, lblAction);
        right.getChildren().addAll(lblSourcedFrom, docCard);

        root.setCenter(center);
        root.setRight(right);
    }

    // ================= DOWNLOAD LOGIC =================

    private void downloadDocument(Document doc) {
        // Only allow PDF downloads
        if (doc == null || doc.getContentPath() == null || !doc.getContentPath().toLowerCase().endsWith(".pdf")) {
            showError("Only PDF documents can be downloaded.");
            return;
        }

        try {
            String contentPath = doc.getContentPath();
            java.io.File source = new java.io.File(contentPath);

            // Handle relative paths like "uploads/visa.pdf"
            if (!source.isAbsolute()) {
                source = new java.io.File(System.getProperty("user.dir"), contentPath);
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

            javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
            fc.setTitle("Save PDF Document");
            fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            fc.setInitialFileName(makeSafeFileName(doc.getTitle()) + ".pdf");

            java.io.File dest = fc.showSaveDialog(root.getScene().getWindow());

            if (dest == null) {
                return; // User cancelled
            }

            // Ensure .pdf extension
            if (!dest.getName().toLowerCase().endsWith(".pdf")) {
                dest = new java.io.File(dest.getParent(), dest.getName() + ".pdf");
            }

            java.nio.file.Files.copy(
                    source.toPath(),
                    dest.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );

            showInfo("PDF document saved successfully:\n" + dest.getAbsolutePath());

        } catch (Exception ex) {
            ex.printStackTrace();
            showError("Failed to download the PDF document:\n" + ex.getMessage());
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
        javafx.scene.control.Alert a =
                new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void showInfo(String msg) {
        javafx.scene.control.Alert a =
                new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void loadExistingMessages() {

        for (int i = 0; i < chatService.getAllMessages().size(); i++) {
            ChatMessage m = chatService.getAllMessages().get(i);
            addMessageToUI(m);
        }

        Document src = chatService.getLastSourcedDocument();
        if (src != null) {
            showSourcedDocument(src);
        } else {
            clearSourcedDocument();
        }

        chatScroll.layout();
        chatScroll.setVvalue(1.0);
    }

    private void sendQuestion() {

        String q = tfQuestion.getText();
        if (q == null || q.trim().isEmpty()) {
            return;
        }

        tfQuestion.clear();
        tfQuestion.setDisable(true); // Disable input while processing

        String conversationId = "default";
        String userId = "student";

        // 1) user message
        ChatMessage userMsg = new ChatMessage(
                "U-" + System.currentTimeMillis(),
                conversationId,
                userId,
                MessageRole.USER,
                q.trim(),
                LocalDateTime.now()
        );

        chatService.addMessage(userMsg);
        addMessageToUI(userMsg);

        // Add a "thinking" message
        ChatMessage thinkingMsg = new ChatMessage(
                "T-" + System.currentTimeMillis(),
                conversationId,
                "",
                MessageRole.AI,
                "Thinking...",
                LocalDateTime.now()
        );
        chatService.addMessage(thinkingMsg);
        thinkingMessageNode = createMessageNode(thinkingMsg);
        chatBox.getChildren().add(thinkingMessageNode);
        chatScroll.layout();
        chatScroll.setVvalue(1.0);

        // 2) AI response - run on background thread to avoid blocking UI
        Thread aiThread = new Thread(() -> {
            System.out.println("🤖 Starting AI response generation for: " + q.trim());
            try {
                ChatService.ChatResponse resp = chatService.generateResponse(q.trim());
                System.out.println("✅ AI response received, updating UI...");

                // Update UI on JavaFX thread
                javafx.application.Platform.runLater(() -> {
                    try {
                        System.out.println("🔄 Updating UI on JavaFX thread...");
                        // Remove thinking message
                        chatService.getAllMessages().remove(thinkingMsg);
                        if (thinkingMessageNode != null) {
                            chatBox.getChildren().remove(thinkingMessageNode);
                            thinkingMessageNode = null;
                        }

                        ChatMessage aiMsg = resp.getAiMessage();
                        System.out.println("📝 AI response text: " + (aiMsg.getContent() != null ? aiMsg.getContent().substring(0, Math.min(50, aiMsg.getContent().length())) + "..." : "null"));
                        chatService.addMessage(aiMsg);
                        addMessageToUI(aiMsg);

                        // Update sourced document in real-time
                        if (resp.getSourcedDocument() != null) {
                            showSourcedDocument(resp.getSourcedDocument());
                        } else {
                            clearSourcedDocument();
                        }

                        // 3) save (stub for now)
                        chatService.saveToFile(store);

                        chatScroll.layout();
                        chatScroll.setVvalue(1.0);
                        tfQuestion.setDisable(false); // Re-enable input
                        System.out.println("✅ UI updated successfully");
                    } catch (Exception uiEx) {
                        System.err.println("❌ Error updating UI: " + uiEx.getMessage());
                        uiEx.printStackTrace();
                        tfQuestion.setDisable(false);
                    }
                });
            } catch (Exception e) {
                System.err.println("❌ Error generating AI response: " + e.getMessage());
                e.printStackTrace();
                
                // Update UI on JavaFX thread
                javafx.application.Platform.runLater(() -> {
                    try {
                        // Remove thinking message
                        chatService.getAllMessages().remove(thinkingMsg);
                        if (thinkingMessageNode != null) {
                            chatBox.getChildren().remove(thinkingMessageNode);
                            thinkingMessageNode = null;
                        }
                        
                        // Show error message to user
                        String errorText = "Sorry, I encountered an error: " + e.getMessage();
                        if (e.getCause() != null) {
                            errorText += "\n\nCause: " + e.getCause().getMessage();
                        }
                        errorText += "\n\nPlease check:\n1. Your OpenAI API key is valid\n2. You have internet connection\n3. The console for more details";
                        
                        ChatMessage errorMsg = new ChatMessage(
                                "E-" + System.currentTimeMillis(),
                                conversationId,
                                "",
                                MessageRole.AI,
                                errorText,
                                LocalDateTime.now()
                        );
                        chatService.addMessage(errorMsg);
                        addMessageToUI(errorMsg);
                        
                        chatScroll.layout();
                        chatScroll.setVvalue(1.0);
                        tfQuestion.setDisable(false); // Re-enable input
                    } catch (Exception uiEx) {
                        System.err.println("❌ Error showing error message: " + uiEx.getMessage());
                        uiEx.printStackTrace();
                        tfQuestion.setDisable(false);
                    }
                });
            }
        });
        aiThread.setDaemon(true); // Don't prevent JVM shutdown
        aiThread.start();
    }

    private void addMessageToUI(ChatMessage msg) {
        HBox messageNode = createMessageNode(msg);
        chatBox.getChildren().add(messageNode);
        
        // Force layout update after adding message to prevent squeezing
        javafx.application.Platform.runLater(() -> {
            chatBox.requestLayout();
            chatScroll.requestLayout();
            chatScroll.setVvalue(1.0);
        });
    }

    private HBox createMessageNode(ChatMessage msg) {
        VBox bubble = new VBox(8);
        bubble.setPadding(new Insets(8));
        bubble.setFillWidth(false); // Don't fill width, let content determine size
        bubble.setMaxWidth(Double.MAX_VALUE);

        Label lblRole = new Label(msg.getRole() == MessageRole.USER ? "User" : "AI");
        lblRole.setStyle("-fx-font-size: 14px; -fx-text-fill: #333333; -fx-font-weight: bold;");

        // Create content area with support for clickable links
        Node contentNode = createContentWithLinks(msg.getContent(), msg.getRole() == MessageRole.USER);

        HBox row = new HBox(10);
        row.setPadding(new Insets(8, 0, 8, 0));
        row.setFillHeight(false); // Don't fill height, let content determine size
        row.setMaxHeight(Double.MAX_VALUE);

        if (msg.getRole() == MessageRole.USER) {
            row.setAlignment(Pos.TOP_RIGHT);
            bubble.setAlignment(Pos.TOP_RIGHT);
        } else {
            row.setAlignment(Pos.TOP_LEFT);
            bubble.setAlignment(Pos.TOP_LEFT);
        }

        bubble.getChildren().addAll(lblRole, contentNode);
        // Allow content to size itself naturally
        VBox.setVgrow(contentNode, Priority.NEVER);
        VBox.setVgrow(lblRole, Priority.NEVER);
        
        row.getChildren().add(bubble);
        // Allow bubble to size itself, but don't force it to fill
        HBox.setHgrow(bubble, Priority.NEVER);
        
        return row;
    }

    private Node createContentWithLinks(String content, boolean isUserMessage) {
        // Pattern to match markdown links: [text](url)
        Pattern linkPattern = Pattern.compile("\\[([^\\]]+)\\]\\(([^)]+)\\)");
        
        List<Node> nodes = new ArrayList<>();
        Matcher matcher = linkPattern.matcher(content);
        int lastEnd = 0;
        boolean hasLinks = false;
        
        while (matcher.find()) {
            hasLinks = true;
            // Add text before the link
            if (matcher.start() > lastEnd) {
                String textBefore = content.substring(lastEnd, matcher.start());
                if (!textBefore.trim().isEmpty()) {
                    HBox textRow = createInlineTextRow(textBefore);
                    nodes.add(textRow);
                }
            }
            
            // Create clickable hyperlink
            String linkText = matcher.group(1);
            String linkUrl = matcher.group(2);
            Hyperlink hyperlink = createDownloadableHyperlink(linkText, linkUrl);
            HBox linkRow = new HBox(hyperlink);
            linkRow.setAlignment(Pos.CENTER_LEFT);
            nodes.add(linkRow);
            
            lastEnd = matcher.end();
        }
        
        // Add remaining text after last link
        if (lastEnd < content.length()) {
            String textAfter = content.substring(lastEnd);
            if (!textAfter.trim().isEmpty()) {
                HBox textRow = createInlineTextRow(textAfter);
                nodes.add(textRow);
            }
        }
        
        // If no links found, use TextArea for plain text
        if (!hasLinks) {
            TextArea ta = new TextArea(content);
            ta.setWrapText(true);
            ta.setEditable(false);
            ta.setFocusTraversable(false);
            ta.setStyle(
                    "-fx-background-color: white;" +
                            "-fx-border-color: #222222;" +
                            "-fx-border-width: 2px;" +
                            "-fx-font-size: 14px;"
            );
            
            // Calculate actual row count based on content
            // Count newlines + estimate wrapped lines
            int newlineCount = content.split("\n", -1).length - 1;
            // Estimate wrapped lines: ~80 chars per line at 600px width
            int wrappedLines = (int) Math.ceil(content.length() / 80.0);
            int totalRows = Math.max(newlineCount, wrappedLines);
            
            // Set minimum rows for user messages, expand fully for AI messages
            if (isUserMessage) {
                ta.setPrefRowCount(Math.max(2, Math.min(totalRows, 8)));
            } else {
                // For AI messages, expand to show all content (cap at 50 rows max for very long responses)
                ta.setPrefRowCount(Math.max(3, Math.min(totalRows + 2, 50)));
            }
            
            // Set sizing properties
            ta.setMaxHeight(Double.MAX_VALUE);
            ta.setMinHeight(Region.USE_PREF_SIZE);
            ta.setPrefHeight(Region.USE_COMPUTED_SIZE);
            ta.setMaxWidth(600);
            ta.setPrefWidth(600);
            
            // Add listener to adjust height when content changes
            ta.textProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null && !newVal.equals(oldVal)) {
                    int lines = newVal.split("\n", -1).length;
                    int wrapped = (int) Math.ceil(newVal.length() / 80.0);
                    int total = Math.max(lines, wrapped);
                    int newRowCount = Math.max(3, Math.min(total + 2, 50));
                    if (ta.getPrefRowCount() != newRowCount) {
                        ta.setPrefRowCount(newRowCount);
                        ta.requestLayout();
                    }
                }
            });
            
            // Force initial layout calculation
            javafx.application.Platform.runLater(() -> {
                ta.applyCss();
                ta.layout();
            });
            
            return ta;
        }
        
        // Create VBox to hold text and links in a vertical flow
        VBox contentBox = new VBox(3);
        contentBox.setPadding(new Insets(8));
        contentBox.setMaxWidth(600);
        contentBox.setPrefWidth(600);
        contentBox.setMaxHeight(Double.MAX_VALUE); // Allow expansion
        contentBox.setMinHeight(Region.USE_PREF_SIZE);
        contentBox.setPrefHeight(Region.USE_COMPUTED_SIZE);
        contentBox.setFillWidth(true);
        contentBox.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #222222;" +
                        "-fx-border-width: 2px;"
        );
        contentBox.getChildren().addAll(nodes);
        
        // Ensure child nodes can expand properly
        for (Node node : nodes) {
            if (node instanceof TextArea) {
                VBox.setVgrow(node, Priority.NEVER);
            } else {
                VBox.setVgrow(node, Priority.NEVER);
            }
        }
        
        return contentBox;
    }

    private HBox createInlineTextRow(String text) {
        // Use TextArea for text to ensure full visibility and proper expansion
        TextArea ta = new TextArea(text);
        ta.setWrapText(true);
        ta.setEditable(false);
        ta.setFocusTraversable(false);
        ta.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-border-color: transparent;" +
                        "-fx-font-size: 14px;"
        );
        
        // Calculate rows needed
        int newlineCount = text.split("\n", -1).length - 1;
        int wrappedLines = (int) Math.ceil(text.length() / 80.0);
        int totalRows = Math.max(1, Math.max(newlineCount, wrappedLines));
        
        ta.setPrefRowCount(Math.min(totalRows + 1, 30)); // Add 1 for padding, cap at 30
        ta.setMaxHeight(Double.MAX_VALUE);
        ta.setMinHeight(Region.USE_PREF_SIZE);
        ta.setPrefHeight(Region.USE_COMPUTED_SIZE);
        ta.setMaxWidth(580);
        ta.setPrefWidth(580);
        
        // Force layout
        javafx.application.Platform.runLater(() -> {
            ta.applyCss();
            ta.layout();
        });
        
        HBox row = new HBox(ta);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(600);
        return row;
    }

    private Hyperlink createDownloadableHyperlink(String linkText, String filePath) {
        Hyperlink hyperlink = new Hyperlink(linkText);
        hyperlink.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #0066cc;" +
                        "-fx-underline: true;"
        );
        
        hyperlink.setOnAction(e -> {
            downloadFileFromPath(filePath, linkText);
        });
        
        return hyperlink;
    }

    private void downloadFileFromPath(String filePath, String displayName) {
        try {
            java.io.File source = new java.io.File(filePath);
            
            // Handle relative paths like "uploads/visa.pdf"
            if (!source.isAbsolute()) {
                source = new java.io.File(System.getProperty("user.dir"), filePath);
            }
            
            if (!source.exists()) {
                showError("File not found:\n" + source.getAbsolutePath());
                return;
            }
            
            javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
            fc.setTitle("Save Document");
            fc.setInitialFileName(makeSafeFileName(displayName) + getExtension(source.getName()));
            
            java.io.File dest = fc.showSaveDialog(root.getScene().getWindow());
            
            if (dest == null) {
                return; // User cancelled
            }
            
            java.nio.file.Files.copy(
                    source.toPath(),
                    dest.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );
            
            showInfo("Document saved successfully:\n" + dest.getAbsolutePath());
            
        } catch (Exception ex) {
            ex.printStackTrace();
            showError("Failed to download the file:\n" + ex.getMessage());
        }
    }

    private void showSourcedDocument(Document doc) {
        if (doc == null) {
            clearSourcedDocument();
            return;
        }
        
        // Update title
        lblSourceTitle.setText(doc.getTitle() != null ? doc.getTitle() : "—");
        
        // Update path - show full path for PDF files
        if (doc.getContentPath() != null && doc.getContentPath().toLowerCase().endsWith(".pdf")) {
            String contentPath = doc.getContentPath();
            java.io.File file = new java.io.File(contentPath);
            if (!file.isAbsolute()) {
                file = new java.io.File(System.getProperty("user.dir"), contentPath);
            }
            lblSourcePath.setText("Path: " + file.getAbsolutePath());
            lblSourcePath.setStyle("-fx-font-size: 11px; -fx-text-fill: #0066cc;");
        } else {
            lblSourcePath.setText("No PDF available");
            lblSourcePath.setStyle("-fx-font-size: 11px; -fx-text-fill: #999999;");
        }
    }
    
    private void clearSourcedDocument() {
        lblSourceTitle.setText("—");
        lblSourcePath.setText("—");
        lblSourcePath.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
    }
}