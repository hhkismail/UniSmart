package groupassignment.unismart;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.chart.*;
import javafx.stage.Stage;

import java.io.IOException;

import javafx.scene.control.Label;

public class DashboardController {

    @FXML private LineChart<String, Number> activeUsersChart;
    @FXML private BarChart<Number, String> studentStatusChart;
    @FXML private PieChart contributorPieChart;
    @FXML private Button logout;
    @FXML private Button DocTransfer;
    @FXML private Button BlogTransfer;
    @FXML private Label adminLabel;

    @FXML
    public void initialize() {
        // Display admin name
        Admin currentAdmin = ServiceManager.getInstance().getCurrentAdmin();
        if (adminLabel != null && currentAdmin != null) {
            adminLabel.setText("Admin: " + currentAdmin.getName());
        }

        setupLineChart();
        setupBarChart();
        setupPieChart();
    }

    private void setupLineChart() {
        if (activeUsersChart != null) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Users");
            series.getData().add(new XYChart.Data<>("Jan", 10));
            series.getData().add(new XYChart.Data<>("Feb", 50));
            series.getData().add(new XYChart.Data<>("Mar", 55));
            series.getData().add(new XYChart.Data<>("Apr", 80));
            activeUsersChart.getData().add(series);
        }
    }

    private void setupBarChart() {
        if (studentStatusChart != null) {
            XYChart.Series<Number, String> series = new XYChart.Series<>();
            series.getData().add(new XYChart.Data<>(100, "Total Users"));
            series.getData().add(new XYChart.Data<>(70, "Active Monthly"));
            series.getData().add(new XYChart.Data<>(40, "Active Weekly"));
            studentStatusChart.getData().add(series);
        }
    }

    private void setupPieChart() {
        if (contributorPieChart != null) {
            contributorPieChart.getData().add(new PieChart.Data("Posted", 50));
            contributorPieChart.getData().add(new PieChart.Data("Never Posted", 25));
            contributorPieChart.getData().add(new PieChart.Data("Commented", 25));
        }
    }

    @FXML 
    void handleLogout(ActionEvent event) { 
        System.out.println("Logging out Admin...");
        navigateToFXML("AdminLogin.fxml", event);
    }
    
    @FXML 
    void goToDocuments(ActionEvent event) { 
        navigateToFXML("AdminDocuments.fxml", event);
    }
    
    @FXML 
    void goToBlogs(ActionEvent event) { 
        navigateToFXML("AdminBlog.fxml", event);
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