package groupassignment.unismart;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.Parent;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

/**
 * Manages application-wide theme application
 */
public class ThemeManager {
    
    private static ThemeManager instance;
    private String currentTheme = "Light Mode";
    
    private ThemeManager() {
        // Private constructor for singleton
    }
    
    public static ThemeManager getInstance() {
        if (instance == null) {
            instance = new ThemeManager();
        }
        return instance;
    }
    
    public String getCurrentTheme() {
        return currentTheme;
    }
    
    public void setCurrentTheme(String theme) {
        this.currentTheme = theme != null ? theme : "Light Mode";
    }
    
    /**
     * Applies the current theme to a scene
     */
    public void applyTheme(Scene scene) {
        if (scene == null) return;
        applyThemeToScene(scene, currentTheme);
    }
    
    /**
     * Applies a specific theme to a scene
     */
    public void applyTheme(Scene scene, String theme) {
        if (scene == null || theme == null) return;
        currentTheme = theme;
        applyThemeToScene(scene, theme);
    }
    
    private void applyThemeToScene(Scene scene, String theme) {
        Parent root = scene.getRoot();
        if (root == null) return;
        
        // Clear existing theme styles
        root.getStyleClass().removeAll("theme-light", "theme-dark", "theme-high-contrast");
        
        // Remove inline styles that might conflict
        root.setStyle("");
        
        // Apply theme-specific styles
        switch (theme) {
            case "Dark Mode":
                applyDarkTheme(root);
                break;
            case "High Contrast":
                applyHighContrastTheme(root);
                break;
            case "Light Mode":
            default:
                applyLightTheme(root);
                break;
        }
    }
    
    private void applyLightTheme(Parent root) {
        String baseStyle = 
            "-fx-base: #ececec; " +
            "-fx-background: #ffffff; " +
            "-fx-control-inner-background: #ffffff; " +
            "-fx-text-fill: #000000;";
        
        root.setStyle(baseStyle);
        applyThemeRecursive(root, 
            "-fx-background-color: #ffffff; -fx-text-fill: #000000; -fx-border-color: #cccccc;",
            "-fx-text-fill: #333333;",
            "-fx-background-color: #f5f5f5; -fx-text-fill: #000000;",
            "-fx-background-color: #4A4A4A; -fx-text-fill: #ffffff;"
        );
    }
    
    private void applyDarkTheme(Parent root) {
        String baseStyle = 
            "-fx-base: #2b2b2b; " +
            "-fx-background: #1e1e1e; " +
            "-fx-control-inner-background: #2b2b2b; " +
            "-fx-text-fill: #ffffff;";
        
        root.setStyle(baseStyle);
        applyThemeRecursive(root,
            "-fx-background-color: #3b3b3b; -fx-text-fill: #ffffff; -fx-border-color: #555555;",
            "-fx-text-fill: #ffffff;",
            "-fx-background-color: #2b2b2b; -fx-text-fill: #ffffff;",
            "-fx-background-color: #404040; -fx-text-fill: #ffffff;"
        );
    }
    
    private void applyHighContrastTheme(Parent root) {
        String baseStyle = 
            "-fx-base: #000000; " +
            "-fx-background: #ffffff; " +
            "-fx-control-inner-background: #ffffff; " +
            "-fx-text-fill: #000000;";
        
        root.setStyle(baseStyle);
        applyThemeRecursive(root,
            "-fx-background-color: #ffffff; -fx-text-fill: #000000; -fx-border-color: #000000; -fx-border-width: 2px;",
            "-fx-text-fill: #000000; -fx-font-weight: bold;",
            "-fx-background-color: #ffffff; -fx-text-fill: #000000; -fx-border-color: #000000;",
            "-fx-background-color: #000000; -fx-text-fill: #ffffff; -fx-border-color: #000000; -fx-border-width: 2px;"
        );
    }
    
    private void applyThemeRecursive(javafx.scene.Node node, 
                                    String textFieldStyle, 
                                    String labelStyle,
                                    String buttonStyle,
                                    String darkButtonStyle) {
        if (node == null) return;
        
        // Apply styles based on node type
        if (node instanceof TextField) {
            TextField tf = (TextField) node;
            // Don't override disabled field styles
            if (!tf.isEditable() && tf.getStyle().contains("#D3D3D3")) {
                // Keep disabled style but update text color
                String disabledStyle = "-fx-background-color: #D3D3D3; -fx-text-fill: #666666;";
                if (currentTheme.equals("Dark Mode")) {
                    disabledStyle = "-fx-background-color: #3b3b3b; -fx-text-fill: #aaaaaa;";
                } else if (currentTheme.equals("High Contrast")) {
                    disabledStyle = "-fx-background-color: #e0e0e0; -fx-text-fill: #000000; -fx-border-color: #000000;";
                }
                tf.setStyle(disabledStyle);
            } else {
                tf.setStyle(textFieldStyle);
            }
        } else if (node instanceof TextArea) {
            node.setStyle(textFieldStyle);
        } else if (node instanceof ComboBox) {
            node.setStyle(textFieldStyle);
        } else if (node instanceof Label) {
            Label label = (Label) node;
            // Preserve existing styles but update text color
            String existingStyle = label.getStyle();
            if (!existingStyle.contains("text-fill")) {
                label.setStyle(labelStyle);
            } else {
                // Merge styles
                label.setStyle(existingStyle + " " + labelStyle);
            }
        } else if (node instanceof Button) {
            Button btn = (Button) node;
            String existingStyle = btn.getStyle();
            // Check if it's a special button (like logout - red)
            if (existingStyle.contains("#FF5252") || existingStyle.contains("logout")) {
                // Keep special button style but update text
                btn.setStyle(existingStyle + " -fx-text-fill: #ffffff;");
            } else if (existingStyle.contains("#4A4A4A") || existingStyle.contains("dark")) {
                btn.setStyle(darkButtonStyle);
            } else {
                btn.setStyle(buttonStyle);
            }
        } else if (node instanceof ScrollPane) {
            ScrollPane sp = (ScrollPane) node;
            if (currentTheme.equals("Dark Mode")) {
                sp.setStyle("-fx-background-color: #2b2b2b;");
            } else if (currentTheme.equals("High Contrast")) {
                sp.setStyle("-fx-background-color: #ffffff; -fx-border-color: #000000;");
            } else {
                sp.setStyle("-fx-background-color: #ffffff;");
            }
        } else if (node instanceof VBox || node instanceof HBox) {
            Region region = (Region) node;
            String existingStyle = region.getStyle();
            // Only update background if not explicitly set
            if (!existingStyle.contains("background-color") && !existingStyle.contains("background:")) {
                if (currentTheme.equals("Dark Mode")) {
                    region.setStyle(existingStyle + " -fx-background-color: #1e1e1e;");
                } else if (currentTheme.equals("High Contrast")) {
                    region.setStyle(existingStyle + " -fx-background-color: #ffffff;");
                } else {
                    region.setStyle(existingStyle + " -fx-background-color: #ffffff;");
                }
            }
        }
        
        // Recursively apply to children
        if (node instanceof Parent) {
            Parent parent = (Parent) node;
            for (javafx.scene.Node child : parent.getChildrenUnmodifiable()) {
                applyThemeRecursive(child, textFieldStyle, labelStyle, buttonStyle, darkButtonStyle);
            }
        }
    }
}

