package groupassignment.unismart;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class BlogController {

    @FXML
    private VBox blogListContainer;
    @FXML
    private Button AddPostBtn;
    @FXML
    private Button HomeBtn;
    @FXML
    private Button AIChatBtn;
    @FXML
    private Button docBtn;
    @FXML
    private Button SettingsBtn;

    private BlogService blogService;
    private Student currentStudent;
    private int currentPage = 1;
    private static final int POSTS_PER_PAGE = 3;
    private ArrayList<BlogPost> allApprovedPosts = new ArrayList<>();
    @FXML
    private HBox paginationContainer;

    @FXML
    public void initialize() {
        // Get services from ServiceManager
        blogService = ServiceManager.getInstance().getBlogService();
        currentStudent = ServiceManager.getInstance().getCurrentStudent();
        
        // Set up navigation buttons
        if (HomeBtn != null) {
            HomeBtn.setOnAction(this::handleHome);
        }
        if (AIChatBtn != null) {
            AIChatBtn.setOnAction(this::handleAIChat);
        }
        if (docBtn != null) {
            docBtn.setOnAction(this::handleDocuments);
        }
        if (SettingsBtn != null) {
            SettingsBtn.setOnAction(this::handleSettings);
        }
        if (AddPostBtn != null) {
            AddPostBtn.setOnAction(this::handleAddBlog);
        }
        
        // Load blog posts
        loadBlogs();
    }

    private void loadBlogs() {
        if (blogListContainer == null) return;
        
        blogListContainer.getChildren().clear();
        
        if (blogService != null) {
            ArrayList<BlogPost> allPosts = blogService.getAllPosts();
            // Filter approved posts and reverse to show latest first
            allApprovedPosts.clear();
            for (int i = allPosts.size() - 1; i >= 0; i--) {
                BlogPost post = allPosts.get(i);
                if (post.getStatus() == BlogStatus.APPROVED) {
                    allApprovedPosts.add(post);
                }
            }
            
            if (allApprovedPosts.isEmpty()) {
                Label emptyLabel = new Label("No blog posts yet. Click the '+' button to add one!");
                emptyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #999999;");
                blogListContainer.getChildren().add(emptyLabel);
                updatePagination(0);
            } else {
                // Calculate pagination
                int totalPages = (int) Math.ceil((double) allApprovedPosts.size() / POSTS_PER_PAGE);
                if (currentPage > totalPages) {
                    currentPage = totalPages > 0 ? totalPages : 1;
                }
                
                // Get posts for current page
                int startIndex = (currentPage - 1) * POSTS_PER_PAGE;
                int endIndex = Math.min(startIndex + POSTS_PER_PAGE, allApprovedPosts.size());
                
                for (int i = startIndex; i < endIndex; i++) {
                    BlogPost post = allApprovedPosts.get(i);
                    blogListContainer.getChildren().add(createBlogCard(post));
                }
                
                updatePagination(totalPages);
            }
        }
    }
    
    private void updatePagination(int totalPages) {
        // Ensure paginationContainer is found
        if (paginationContainer == null) {
            // Try to find it in the scene
            if (blogListContainer != null && blogListContainer.getScene() != null) {
                Parent root = blogListContainer.getScene().getRoot();
                paginationContainer = findPaginationContainer(root);
            }
        }
        
        if (paginationContainer == null) {
            System.err.println("Warning: Pagination container not found");
            return;
        }
        
        paginationContainer.getChildren().clear();
        
        if (totalPages == 0) {
            paginationContainer.getChildren().add(new Label("Page: "));
            return;
        }
        
        Label pageLabel = new Label("Page: ");
        paginationContainer.getChildren().add(pageLabel);
        
        // Show page numbers (max 5 visible at a time)
        int startPage = Math.max(1, currentPage - 2);
        int endPage = Math.min(totalPages, startPage + 4);
        
        // Previous button if not on first page
        if (currentPage > 1) {
            Button prevBtn = new Button("˂");
            prevBtn.setStyle("-fx-background-color: #888; -fx-text-fill: WHITE;");
            prevBtn.setOnAction(e -> {
                currentPage--;
                loadBlogs();
            });
            paginationContainer.getChildren().add(prevBtn);
        }
        
        // Page number buttons
        for (int i = startPage; i <= endPage; i++) {
            final int pageNum = i;
            Button pageBtn = new Button(String.valueOf(pageNum));
            if (pageNum == currentPage) {
                pageBtn.setStyle("-fx-background-color: white; -fx-border-color: #ccc;");
            } else {
                pageBtn.setStyle("-fx-background-color: #888; -fx-text-fill: WHITE;");
            }
            pageBtn.setOnAction(e -> {
                currentPage = pageNum;
                loadBlogs();
            });
            paginationContainer.getChildren().add(pageBtn);
        }
        
        // Next button if not on last page
        if (currentPage < totalPages) {
            Button nextBtn = new Button("˃");
            nextBtn.setStyle("-fx-background-color: #888; -fx-text-fill: WHITE;");
            nextBtn.setOnAction(e -> {
                currentPage++;
                loadBlogs();
            });
            paginationContainer.getChildren().add(nextBtn);
        }
    }
    
    private HBox findPaginationContainer(Parent root) {
        if (root == null) return null;
        
        // Search for HBox with pagination
        if (root instanceof HBox) {
            HBox hbox = (HBox) root;
            // Check if this HBox contains pagination elements
            for (javafx.scene.Node child : hbox.getChildrenUnmodifiable()) {
                if (child instanceof Label) {
                    Label label = (Label) child;
                    if (label.getText() != null && label.getText().contains("Page:")) {
                        return hbox;
                    }
                }
            }
        }
        
        // Recursively search children
        if (root instanceof Parent) {
            for (javafx.scene.Node child : ((Parent) root).getChildrenUnmodifiable()) {
                if (child instanceof Parent) {
                    HBox found = findPaginationContainer((Parent) child);
                    if (found != null) return found;
                }
            }
        }
        
        return null;
    }

    private VBox createBlogCard(BlogPost post) {
        VBox card = new VBox(10);
        card.setStyle("-fx-border-color: #ccc; -fx-padding: 20; -fx-background-color: white;");
        card.setPrefWidth(Region.USE_COMPUTED_SIZE);
        
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label titleLabel = new Label(post.getTitle());
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        titleLabel.setWrapText(true);
        HBox.setHgrow(titleLabel, Priority.ALWAYS);
        
        Label arrowLabel = new Label("˃");
        arrowLabel.setStyle("-fx-text-fill: #999;");
        
        header.getChildren().addAll(titleLabel, arrowLabel);
        
        // Make the card clickable
        card.setOnMouseClicked(e -> viewBlogPost(post));
        card.setStyle("-fx-border-color: #ccc; -fx-padding: 20; -fx-background-color: white; -fx-cursor: hand;");
        
        card.getChildren().add(header);
        
        return card;
    }

    @FXML
    void handleAddBlog(ActionEvent event) {
        showAddBlogForm();
    }

    private void showAddBlogForm() {
        if (blogListContainer == null) return;
        
        // Save current content
        // Clear and show form
        VBox form = new VBox(12);
        form.setPadding(new Insets(20));
        form.setStyle("-fx-background-color: white;");
        
        Label lblHeader = new Label("Add New Blog");
        lblHeader.setStyle("-fx-font-size: 22px; -fx-text-fill: #3F3F3F;");
        
        TextField tfTitle = new TextField();
        tfTitle.setPromptText("Blog title");
        tfTitle.setPrefWidth(600);
        
        TextArea taContent = new TextArea();
        taContent.setPromptText("Write your blog content...");
        taContent.setPrefRowCount(10);
        taContent.setPrefWidth(600);
        
        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        
        Button btnCancel = new Button("Cancel");
        btnCancel.setStyle("-fx-background-color: #BDBDBD; -fx-text-fill: #222222;");
        btnCancel.setOnAction(e -> loadBlogs());
        
        Button btnPost = new Button("Post");
        btnPost.setStyle("-fx-background-color: #404040; -fx-text-fill: white;");
        
        btnPost.setOnAction(e -> {
            String title = tfTitle.getText();
            String content = taContent.getText();
            
            if (title == null || title.trim().isEmpty() || content == null || content.trim().isEmpty()) {
                showError("Title and content are required.");
                return;
            }
            
            if (currentStudent == null) {
                showError("Student information not available.");
                return;
            }
            
            BlogPost post = new BlogPost(
                    "B-" + System.currentTimeMillis(),
                    currentStudent.getUserID(),
                    currentStudent.getName(),
                    title.trim(),
                    content.trim(),
                    BlogStatus.APPROVED,
                    LocalDateTime.now()
            );
            
            blogService.addPost(post);
            blogService.saveToFile();
            
            loadBlogs();
            showInfo("Blog posted successfully!");
        });
        
        buttons.getChildren().addAll(btnCancel, btnPost);
        form.getChildren().addAll(lblHeader, tfTitle, taContent, buttons);
        
        // Replace blog list with form
        blogListContainer.getChildren().clear();
        blogListContainer.getChildren().add(form);
    }

    private void viewBlogPost(BlogPost post) {
        try {
            // Load BlogView.fxml (the detail view)
            FXMLLoader loader = new FXMLLoader(getClass().getResource("BlogView.fxml"));
            Parent blogViewRoot = loader.load();
            BlogViewController controller = loader.getController();
            
            if (controller != null) {
                controller.setPostData(post);
            }
            
            // Extract center content from BlogView.fxml
            Parent centerContent = extractCenterContent(blogViewRoot);
            
            // Find the parent content area and update it
            if (blogListContainer != null) {
                Scene scene = blogListContainer.getScene();
                if (scene != null) {
                    Parent root = scene.getRoot();
                    if (root instanceof BorderPane) {
                        BorderPane mainLayout = (BorderPane) root;
                        Parent center = (Parent) mainLayout.getCenter();
                        if (center instanceof StackPane) {
                            StackPane contentArea = (StackPane) center;
                            contentArea.getChildren().clear();
                            contentArea.getChildren().add(centerContent);
                        } else {
                            mainLayout.setCenter(centerContent);
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading BlogView.fxml: " + e.getMessage());
            e.printStackTrace();
            showError("Failed to load blog post view.");
        }
    }

    private Parent extractCenterContent(Parent root) {
        if (root instanceof BorderPane) {
            BorderPane bp = (BorderPane) root;
            Parent center = (Parent) bp.getCenter();
            if (center != null) {
                return center;
            }
        }
        return root;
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

    @FXML
    void handleSettings(ActionEvent event) {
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
