package groupassignment.unismart;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;

public class AdminBlogController {
    @FXML private VBox blogContainer;
    @FXML private Button logout;
    @FXML private Button DocTransfer;
    @FXML private Button DashTransfer;
    @FXML private Label adminLabel;

    private BlogService blogService;

    @FXML
    public void initialize() {
        // Get BlogService from ServiceManager
        blogService = ServiceManager.getInstance().getBlogService();

        // Display admin name
        Admin currentAdmin = ServiceManager.getInstance().getCurrentAdmin();
        if (adminLabel != null && currentAdmin != null) {
            adminLabel.setText("Admin: " + currentAdmin.getName());
        }

        // Set up navigation buttons
        if (logout != null) {
            logout.setOnAction(this::handleLogout);
        }
        if (DocTransfer != null) {
            DocTransfer.setOnAction(this::handleGoToDocuments);
        }
        if (DashTransfer != null) {
            DashTransfer.setOnAction(this::handleGoToDashboard);
        }

        // Load all blogs
        loadBlogs();
    }

    private void loadBlogs() {
        if (blogContainer == null) return;

        blogContainer.getChildren().clear();

        if (blogService == null) {
            Label noService = new Label("Blog service not available.");
            noService.setStyle("-fx-text-fill: red;");
            blogContainer.getChildren().add(noService);
            return;
        }

        ArrayList<BlogPost> allPosts = blogService.getAllPosts();

        if (allPosts == null || allPosts.isEmpty()) {
            Label noPosts = new Label("No blog posts found.");
            noPosts.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
            blogContainer.getChildren().add(noPosts);
            return;
        }

        for (BlogPost post : allPosts) {
            HBox row = createBlogRow(post);
            blogContainer.getChildren().add(row);
        }
    }

    private HBox createBlogRow(BlogPost post) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-border-color: #DDD; -fx-border-radius: 5; -fx-background-color: #f9f9f9; -fx-background-radius: 5;");
        row.setPadding(new Insets(10));

        // Delete button
        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle("-fx-background-color: #FF5252; -fx-text-fill: white; -fx-cursor: hand;");
        deleteBtn.setOnAction(e -> handleDeletePost(post.getPostId()));

        // Title label
        Label titleLabel = new Label(post.getTitle());
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        titleLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(titleLabel, Priority.ALWAYS);

        // Author label
        Label authorLabel = new Label("by " + post.getAuthorName());
        authorLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");

        // Status label
        Label statusLabel = new Label("[" + post.getStatus() + "]");
        statusLabel.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");

        row.getChildren().addAll(deleteBtn, titleLabel, authorLabel, statusLabel);
        return row;
    }

    private void handleDeletePost(String postId) {
        if (blogService == null || postId == null) return;

        // Find and remove the post
        ArrayList<BlogPost> posts = blogService.getAllPosts();
        BlogPost toRemove = null;

        for (BlogPost post : posts) {
            if (postId.equals(post.getPostId())) {
                toRemove = post;
                break;
            }
        }

        if (toRemove != null) {
            posts.remove(toRemove);
            blogService.saveToFile();
            System.out.println("Blog post deleted: " + postId);

            // Refresh the list
            loadBlogs();
        }
    }

    @FXML
    void handleRefresh(ActionEvent event) {
        if (blogService != null) {
            blogService.reloadFromFile();
        }
        loadBlogs();
    }

    @FXML
    void handleDeletePost(ActionEvent event) {
        // Legacy handler - kept for compatibility but not used with new dynamic rows
        Node node = (Node) event.getSource();
        HBox row = (HBox) node.getParent();

        if (blogContainer != null) {
            blogContainer.getChildren().remove(row);
            System.out.println("Blog post removed from UI.");
        }
    }

    @FXML
    void handleLogout(ActionEvent event) {
        navigateToFXML("AdminLogin.fxml", event);
    }
    
    @FXML
    void handleGoToDocuments(ActionEvent event) {
        navigateToFXML("AdminDocuments.fxml", event);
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