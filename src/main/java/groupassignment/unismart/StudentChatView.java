package groupassignment.unismart;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

public class StudentChatView {

    private BorderPane root;

    public StudentChatView() {
        root = new BorderPane();
        root.setPadding(new Insets(20));

        Label lbl = new Label("AI Chat Assistance (Wireframe page will be implemented next)");
        lbl.setStyle("-fx-font-size: 18px;");

        root.setTop(lbl);
    }

    public Parent getRoot() {
        return root;
    }
}

