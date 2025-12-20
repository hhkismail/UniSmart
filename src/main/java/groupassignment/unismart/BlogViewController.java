package groupassignment.unismart;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class BlogViewController {

    @FXML
    private Label postTitleLabel;
    @FXML
    private VBox replyContainer;
    @FXML
    private Button HomeBtn;
    @FXML
    private Button AIChatBtn;
    @FXML
    private Button DocsBtn;
    @FXML
    private Button SettingsBtn;
    @FXML
    private Button BackBtn;
    @FXML
    private Hyperlink ReplyBtn;

    private BlogService blogService;
    private Student currentStudent;
    private BlogPost currentPost;
    
    @FXML
    public void initialize() {
        // Get services from ServiceManager
        blogService = ServiceManager.getInstance().getBlogService();
        currentStudent = ServiceManager.getInstance().getCurrentStudent();
        
        // This runs when the page loads
        System.out.println("Discussion view initialized.");
        
        // Set up navigation buttons
        if (HomeBtn != null) {
            HomeBtn.setOnAction(this::handleHome);
        }
        if (AIChatBtn != null) {
            AIChatBtn.setOnAction(this::handleAIChat);
        }
        if (DocsBtn != null) {
            DocsBtn.setOnAction(this::handleDocuments);
        }
        if (SettingsBtn != null) {
            SettingsBtn.setOnAction(this::goToSettings);
        }
        
        // Don't load default post - wait for setPostData to be called
    }

    @FXML
    void handleBack(ActionEvent event) {
        try {
            // Load the blog list view (Blog.fxml)
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Blog.fxml"));
            Parent blogListRoot = loader.load();
            
            // Extract center content from Blog.fxml (which is a BorderPane)
            Parent centerContent = extractCenterContent(blogListRoot);
            
            // Find the parent content area (StackPane in StudentMainLayout)
            Node source = (Node) event.getSource();
            Scene scene = source.getScene();
            Parent root = scene.getRoot();
            
            // Traverse up to find the BorderPane and update its center
            if (root instanceof BorderPane) {
                BorderPane mainLayout = (BorderPane) root;
                // Find the StackPane content area and update it
                Parent center = (Parent) mainLayout.getCenter();
                if (center instanceof StackPane) {
                    StackPane contentArea = (StackPane) center;
                    contentArea.getChildren().clear();
                    contentArea.getChildren().add(centerContent);
                } else {
                    // Fallback: set directly as center
                    mainLayout.setCenter(centerContent);
                }
            } else {
                // Fallback: if we can't find the layout, navigate normally
                navigateToFXML("Blog.fxml", event);
            }
        } catch (IOException e) {
            System.err.println("Error loading Blog.fxml: " + e.getMessage());
            e.printStackTrace();
            // Fallback: navigate normally
            navigateToFXML("Blog.fxml", event);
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
    void handleReply(ActionEvent event) {
        System.out.println("User clicked reply on a post.");
        // Show reply input area
        showReplyInput();
    }

    @FXML
    void goToSettings(ActionEvent event) {
        navigateToFXML("Settings.fxml", event);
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

    // Method to dynamically set the post content from the previous screen
    public void setPostData(String title) {
        if (postTitleLabel != null) {
            postTitleLabel.setText(title);
        }
        // Load the full post by title
        if (blogService != null && title != null) {
            var posts = blogService.getAllPosts();
            for (BlogPost post : posts) {
                if (title.equals(post.getTitle())) {
                    setPostData(post);
                    break;
                }
            }
        }
    }
    
    // Method to set the post using BlogPost object
    public void setPostData(BlogPost post) {
        if (post == null) return;
        
        currentPost = post;
        
        // Update title
        if (postTitleLabel != null) {
            postTitleLabel.setText(post.getTitle());
        }
        
        // Clear existing replies and add the post content
        if (replyContainer != null) {
            replyContainer.getChildren().clear();
            
            // Add the original post content as the first "reply"
            VBox postContentBox = new VBox(5);
            Label authorLabel = new Label("By " + post.getAuthorName());
            authorLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
            
            VBox contentBox = new VBox(5);
            contentBox.setStyle("-fx-border-color: #999; -fx-padding: 15; -fx-background-color: #f9f9f9;");
            Label contentLabel = new Label(post.getContent());
            contentLabel.setWrapText(true);
            contentLabel.setStyle("-fx-font-size: 14px;");
            contentBox.getChildren().add(contentLabel);
            
            postContentBox.getChildren().addAll(authorLabel, contentBox);
            replyContainer.getChildren().add(postContentBox);
        }
    }
    
    private void showReplyInput() {
        if (replyContainer != null) {
            VBox replyBox = new VBox(10);
            replyBox.setStyle("-fx-border-color: #999; -fx-padding: 15;");
            
            TextArea replyText = new TextArea();
            replyText.setPromptText("Write your reply...");
            replyText.setPrefRowCount(3);
            
            Button submitBtn = new Button("Submit Reply");
            submitBtn.setOnAction(e -> {
                String reply = replyText.getText();
                if (!reply.trim().isEmpty()) {
                    addReply("Current User", reply);
                    replyContainer.getChildren().remove(replyBox);
                }
            });
            
            replyBox.getChildren().addAll(new Label("Your Reply:"), replyText, submitBtn);
            replyContainer.getChildren().add(replyBox);
        }
    }
    
    private void addReply(String author, String content) {
        if (replyContainer != null) {
            VBox replyBox = new VBox(5);
            Label authorLabel = new Label(author + " replies:");
            authorLabel.setStyle("-fx-text-fill: #666;");
            
            VBox contentBox = new VBox(5);
            contentBox.setStyle("-fx-border-color: #999; -fx-padding: 15;");
            Label contentLabel = new Label(content);
            contentLabel.setWrapText(true);
            contentBox.getChildren().add(contentLabel);
            
            Hyperlink replyLink = new Hyperlink("Reply");
            replyLink.setOnAction(e -> showReplyInput());
            
            replyBox.getChildren().addAll(authorLabel, contentBox, replyLink);
            replyContainer.getChildren().add(replyBox);
        }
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