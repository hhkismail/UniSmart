package groupassignment.unismart;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class StudentBlogsView {

    private BorderPane root;

    private BlogService blogService;
    private Student student;

    private VBox blogsContainer;
    private TextField tfSearch;

    public StudentBlogsView(BlogService blogService, Student student) {
        this.blogService = blogService;
        this.student = student;
        buildUI();
        loadBlogs(blogService.getAllPosts());
    }

    public Parent getRoot() {
        return root;
    }

    private void buildUI() {

        root = new BorderPane();
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: white;");

        Label lblTitle = new Label("Blogs");
        lblTitle.setStyle("-fx-font-size: 26px; -fx-text-fill: #3F3F3F;");

        tfSearch = new TextField();
        tfSearch.setPromptText("Search blogs...");
        tfSearch.setPrefWidth(300);
        tfSearch.setStyle("-fx-border-color: #3F3F3F; -fx-border-width: 2;");

        tfSearch.setOnKeyReleased(e -> search());

        Button btnAdd = new Button("+ Add Blog");
        btnAdd.setStyle("-fx-background-color: #3F3F3F; -fx-text-fill: white; -fx-font-size: 14px;");
        btnAdd.setOnAction(e -> openAddBlog());

        HBox top = new HBox(20, lblTitle, tfSearch, btnAdd);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(10, 0, 20, 0));

        blogsContainer = new VBox(18);
        blogsContainer.setPadding(new Insets(10));

        ScrollPane scroll = new ScrollPane(blogsContainer);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color: white;");

        root.setTop(top);
        root.setCenter(scroll);
    }

    private void loadBlogs(ArrayList<BlogPost> posts) {

        blogsContainer.getChildren().clear();

        if (posts == null || posts.isEmpty()) {
            Label empty = new Label("No blog posts yet.");
            empty.setStyle("-fx-font-size: 16px; -fx-text-fill: #777777;");
            blogsContainer.getChildren().add(empty);
            return;
        }

        // show latest first
        for (int i = posts.size() - 1; i >= 0; i--) {
            blogsContainer.getChildren().add(createBlogCard(posts.get(i)));
        }
    }

    private VBox createBlogCard(BlogPost post) {

        Label lblTitle = new Label(post.getTitle());
        lblTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #3F3F3F;");
        lblTitle.setWrapText(true);

        Label lblAuthor = new Label("By " + post.getAuthorName());
        lblAuthor.setStyle("-fx-font-size: 13px; -fx-text-fill: #777777;");

        Label lblContent = new Label(trim(post.getContent(), 140));
        lblContent.setStyle("-fx-font-size: 14px; -fx-text-fill: #3F3F3F;");
        lblContent.setWrapText(true);

        Label lblReadMore = new Label("Read more");
        lblReadMore.setStyle("-fx-text-fill: #3F3F3F; -fx-underline: true;");
        lblReadMore.setOnMouseClicked(e -> openViewBlog(post));

        VBox card = new VBox(8, lblTitle, lblAuthor, lblContent, lblReadMore);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: #F5F5F5; -fx-border-color: #BDBDBD; -fx-border-width: 2;");

        return card;
    }

    private void search() {

        String q = tfSearch.getText();

        if (q == null || q.trim().isEmpty()) {
            loadBlogs(blogService.getAllPosts());
            return;
        }

        String keyword = q.toLowerCase();
        ArrayList<BlogPost> results = new ArrayList<>();

        ArrayList<BlogPost> all = blogService.getAllPosts();
        for (int i = 0; i < all.size(); i++) {
            BlogPost p = all.get(i);

            if ((p.getTitle() != null && p.getTitle().toLowerCase().contains(keyword)) ||
                    (p.getContent() != null && p.getContent().toLowerCase().contains(keyword))) {
                results.add(p);
            }
        }

        loadBlogs(results);
    }

    private void openAddBlog() {

        VBox form = new VBox(12);
        form.setPadding(new Insets(20));
        form.setStyle("-fx-background-color: white;");

        Label lblHeader = new Label("Add New Blog");
        lblHeader.setStyle("-fx-font-size: 22px; -fx-text-fill: #3F3F3F;");

        TextField tfTitle = new TextField();
        tfTitle.setPromptText("Blog title");

        TextArea taContent = new TextArea();
        taContent.setPromptText("Write your blog content...");
        taContent.setPrefRowCount(10);

        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        Button btnCancel = new Button("Cancel");
        btnCancel.setStyle("-fx-background-color: #BDBDBD; -fx-text-fill: #222222;");
        btnCancel.setOnAction(e -> loadBlogs(blogService.getAllPosts()));

        Button btnPost = new Button("Post");
        btnPost.setStyle("-fx-background-color: #3F3F3F; -fx-text-fill: white;");

        btnPost.setOnAction(e -> {

            String title = tfTitle.getText();
            String content = taContent.getText();

            if (title == null || title.trim().isEmpty() || content == null || content.trim().isEmpty()) {
                showError("Title and description are required.");
                return;
            }

            // If BlogPost still has BlogStatus in constructor, keep it but set APPROVED so it's live immediately.
            BlogPost post = new BlogPost(
                    "B-" + System.currentTimeMillis(),
                    title.trim(),
                    content.trim(),
                    student.getUserID(),
                    student.getName(),
                    BlogStatus.APPROVED,
                    LocalDateTime.now()
            );

            blogService.addPost(post);
            blogService.saveToFile();

            loadBlogs(blogService.getAllPosts());
            showInfo("Blog posted.");
        });

        buttons.getChildren().addAll(btnCancel, btnPost);

        form.getChildren().addAll(lblHeader, tfTitle, taContent, buttons);
        root.setCenter(form);
    }

    private void openViewBlog(BlogPost post) {

        VBox view = new VBox(12);
        view.setPadding(new Insets(20));
        view.setStyle("-fx-background-color: white;");

        Button btnBack = new Button("← Back");
        btnBack.setOnAction(e -> loadBlogs(blogService.getAllPosts()));

        Label lblTitle = new Label(post.getTitle());
        lblTitle.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #3F3F3F;");
        lblTitle.setWrapText(true);

        Label lblAuthor = new Label("By " + post.getAuthorName());
        lblAuthor.setStyle("-fx-font-size: 14px; -fx-text-fill: #777777;");

        Label lblContent = new Label(post.getContent());
        lblContent.setWrapText(true);
        lblContent.setStyle("-fx-font-size: 14px; -fx-text-fill: #3F3F3F;");

        view.getChildren().addAll(btnBack, lblTitle, lblAuthor, new Separator(), lblContent);
        root.setCenter(view);
    }

    private String trim(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max) + "...";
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