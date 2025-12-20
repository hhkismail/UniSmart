package groupassignment.unismart;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class StudentHomeView {

    private VBox root;

    private Consumer<String> onAsk;

    public StudentHomeView(Consumer<String> onAsk) {
        this.onAsk = onAsk;
        buildUI();
    }

    private void buildUI() {

        Label lblWelcome = new Label("Welcome to UniSmart");
        lblWelcome.setStyle("-fx-font-size: 28px; -fx-text-fill: #3F3F3F;");

        Label lblSub = new Label("Clear your doubts and share your experience");
        lblSub.setStyle("-fx-font-size: 16px; -fx-text-fill: #3F3F3F;");

        Label lblHelp = new Label("How to help you today ?");
        lblHelp.setStyle("-fx-font-size: 18px; -fx-text-fill: #3F3F3F;");

        TextField txtSearch = new TextField();
        txtSearch.setPrefWidth(420);
        txtSearch.setPrefHeight(36);
        txtSearch.setStyle("-fx-border-color: #3F3F3F; -fx-border-width: 2;");

        // ✅ NEW: Enter sends to AI chat
        txtSearch.setOnAction(e -> {
            String q = txtSearch.getText();

            if (q != null && !q.trim().isEmpty() && onAsk != null) {
                onAsk.accept(q.trim());
                txtSearch.clear();
            }
        });

        Label lblQuick = new Label("Quick Buttons:");
        lblQuick.setStyle("-fx-font-size: 16px; -fx-text-fill: #3F3F3F;");

        Button btnVisa = createDarkButton("Visa Requirments");
        Button btnIT = createDarkButton("IT & LMS");
        Button btnCampus = createDarkButton("Campups Facilities");

        // ✅ Optional: Quick buttons also open chat with preset text
        btnVisa.setOnAction(e -> onAsk.accept("Visa requirements"));
        btnIT.setOnAction(e -> onAsk.accept("IT and LMS"));
        btnCampus.setOnAction(e -> onAsk.accept("Campus facilities"));

        VBox buttons = new VBox(18, btnVisa, btnIT, btnCampus);
        buttons.setPadding(new Insets(10, 0, 0, 0));

        root = new VBox(18);
        root.setPadding(new Insets(35));
        root.setAlignment(Pos.TOP_CENTER);

        root.getChildren().addAll(lblWelcome, lblSub, lblHelp, txtSearch, lblQuick, buttons);
    }

    private Button createDarkButton(String text) {

        Button btn = new Button(text);
        btn.setPrefWidth(260);
        btn.setPrefHeight(58);

        btn.setStyle(
                "-fx-background-color: #3F3F3F;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 15px;"
        );

        return btn;
    }

    public Parent getRoot() {
        return root;
    }
}
