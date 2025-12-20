package groupassignment.unismart;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.ArrayList;

public class AdminDashboardView {

    private VBox root;

    private AuthService authService;
    private DocumentService documentService;
    private BlogService blogService;

    public AdminDashboardView(AuthService authService,
                              DocumentService documentService,
                              BlogService blogService) {

        this.authService = authService;
        this.documentService = documentService;
        this.blogService = blogService;

        buildUI();
    }

    public Parent getRoot() {
        return root;
    }

    private void buildUI() {

        root = new VBox(18);
        root.setPadding(new Insets(10));
        root.setStyle("-fx-background-color: white;");

        Label lblTitle = new Label("Dashboard");
        lblTitle.setStyle("-fx-font-size: 28px; -fx-text-fill: #3F3F3F; -fx-font-weight: bold;");

        HBox row = new HBox(18);
        row.setAlignment(Pos.CENTER_LEFT);

        int students = countStudents();
        int admins = countAdmins();
        int docs = countDocuments();
        int blogs = countBlogs();

        row.getChildren().addAll(
                statCard("Students", String.valueOf(students)),
                statCard("Admins", String.valueOf(admins)),
                statCard("Documents", String.valueOf(docs)),
                statCard("Blogs", String.valueOf(blogs))
        );

        root.getChildren().addAll(lblTitle, row);
    }

    private VBox statCard(String title, String value) {

        VBox card = new VBox(8);
        card.setPadding(new Insets(18));
        card.setPrefWidth(220);
        card.setStyle(
                "-fx-background-color: #D9D9D9;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #BDBDBD;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 12;"
        );

        Label t = new Label(title);
        t.setStyle("-fx-font-size: 16px; -fx-text-fill: #3F3F3F;");

        Label v = new Label(value);
        v.setStyle("-fx-font-size: 34px; -fx-text-fill: #3F3F3F; -fx-font-weight: bold;");

        card.getChildren().addAll(t, v);
        return card;
    }

    private int countStudents() {

        int c = 0;
        ArrayList<UserAccount> list = authService.getAllAccounts();

        for (int i = 0; i < list.size(); i++) {
            User u = list.get(i).getUser();
            if (u instanceof Student) {
                c++;
            }
        }

        return c;
    }

    private int countAdmins() {

        int c = 0;
        ArrayList<UserAccount> list = authService.getAllAccounts();

        for (int i = 0; i < list.size(); i++) {
            User u = list.get(i).getUser();
            if (u instanceof Admin) {
                c++;
            }
        }

        return c;
    }

    private int countDocuments() {

        if (documentService == null) {
            return 0;
        }

        ArrayList<Document> docs = documentService.getAllDocuments();
        return docs == null ? 0 : docs.size();
    }

    private int countBlogs() {

        if (blogService == null) {
            return 0;
        }

        ArrayList<BlogPost> posts = blogService.getAllPosts();
        return posts == null ? 0 : posts.size();
    }
}
