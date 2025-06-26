package it.polimi.ingsw.is25am09.Client.GUI.View.Components;

import it.polimi.ingsw.is25am09.Client.GUI.GameGUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The type Booked components view.
 */
public class BookedComponentsView extends BorderPane {
    private final GameGUI gameGUI;
    private final VBox componentsBox;
    private final ScrollPane scrollPane;
    private List<Map<String, Object>> bookedComponents;
    private int selectedIndex = -1;

    // Cache for loaded images
    private final Map<String, Image> imageCache = new HashMap<>();

    /**
     * Instantiates a new Booked components view.
     *
     * @param gameGUI the game gui
     */
    public BookedComponentsView(GameGUI gameGUI) {
        this.gameGUI = gameGUI;

        // Create components container with space-themed styling
        componentsBox = new VBox(15);
        componentsBox.setPadding(new Insets(15));
        componentsBox.setStyle("-fx-background-color: rgba(20, 30, 60, 0.4);");

        // Create scroll pane for components with space-themed styling
        scrollPane = new ScrollPane(componentsBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setPrefViewportHeight(300);
        scrollPane.setStyle(
                "-fx-background: transparent;" +
                        "-fx-background-color: transparent;" +
                        "-fx-control-inner-background: rgba(20, 30, 60, 0.4);" +
                        "-fx-border-color: transparent;"
        );

        // Remove scrollpane border
        scrollPane.getStyleClass().add("edge-to-edge");

        setCenter(scrollPane);

        // Apply space-themed styling
        setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.6);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: #FFA000;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 15;" +
                        "-fx-padding: 10;"
        );

        // Set size constraints to prevent infinite growth
        setMinWidth(200);
        setPrefWidth(250);
        setMaxWidth(300);

        setMinHeight(200);
        setPrefHeight(400);
        setMaxHeight(Region.USE_COMPUTED_SIZE);

        // Add drop shadow effect
        setEffect(new DropShadow(10, Color.rgb(255, 160, 0)));

        // Add stylish title
        Text titleText = new Text("BOOKED COMPONENTS");
        titleText.setFont(Font.font("System", FontWeight.BOLD, 16));
        titleText.setFill(Color.rgb(255, 236, 179));
        titleText.setEffect(new DropShadow(5, Color.rgb(255, 160, 0)));

        BorderPane titlePane = new BorderPane(titleText);
        titlePane.setStyle("-fx-padding: 5 0 10 0;");
        setTop(titlePane);
    }

    /**
     * Update view.
     */
    public void updateView() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        bookedComponents = (List<Map<String, Object>>) localModel.get("your_booked_components");

        componentsBox.getChildren().clear();

        if (bookedComponents == null || bookedComponents.isEmpty()) {
            Label emptyLabel = new Label("No booked components");
            emptyLabel.setFont(Font.font("System", 14));
            emptyLabel.setTextFill(Color.LIGHTYELLOW);
            emptyLabel.setAlignment(Pos.CENTER);
            emptyLabel.setPrefWidth(Double.MAX_VALUE);

            BorderPane emptyContainer = new BorderPane(emptyLabel);
            emptyContainer.setPadding(new Insets(20));
            componentsBox.getChildren().add(emptyContainer);
            return;
        }

        // Create a display for each booked component
        for (int i = 0; i < bookedComponents.size(); i++) {
            Map<String, Object> component = bookedComponents.get(i);
            BorderPane componentPane = createComponentPane(component, i);
            componentsBox.getChildren().add(componentPane);
        }
    }

    private BorderPane createComponentPane(Map<String, Object> component, int index) {
        // Create a canvas to draw the component
        Canvas canvas = new Canvas(150, 150);
        drawComponent(canvas.getGraphicsContext2D(), component);

        // Create a label for the component
        String type = (String) component.get("type");
        Label typeLabel = new Label("Component #" + (index + 1) + ": " + type);
        typeLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        typeLabel.setTextFill(Color.LIGHTYELLOW);
        typeLabel.setAlignment(Pos.CENTER);

        // Create a pick button
        Button pickButton = new Button("Pick Component");
        pickButton.setOnAction(e ->
                gameGUI.processCommand("pickComponentFromBookedComponents", index + 1));

        // Style the button
        pickButton.setStyle(
                "-fx-background-color: linear-gradient(#F4B400, #E65100);" +
                        "-fx-background-radius: 15;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #FFECB3;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 15;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 7 15 7 15;"
        );

        // Add shadow effect to button
        pickButton.setEffect(new DropShadow(5, Color.rgb(230, 81, 0)));

        // Add hover effects to button
        pickButton.setOnMouseEntered(e -> {
            pickButton.setStyle(
                    "-fx-background-color: linear-gradient(#FFA000, #E65100);" +
                            "-fx-background-radius: 15;" +
                            "-fx-text-fill: white;" +
                            "-fx-border-color: white;" +
                            "-fx-border-width: 1;" +
                            "-fx-border-radius: 15;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 12px;" +
                            "-fx-padding: 7 15 7 15;"
            );

            // Enhance shadow on hover
            DropShadow shadow = new DropShadow(7, Color.rgb(230, 81, 0));
            pickButton.setEffect(shadow);
        });

        pickButton.setOnMouseExited(e -> {
            pickButton.setStyle(
                    "-fx-background-color: linear-gradient(#F4B400, #E65100);" +
                            "-fx-background-radius: 15;" +
                            "-fx-text-fill: white;" +
                            "-fx-border-color: #FFECB3;" +
                            "-fx-border-width: 1;" +
                            "-fx-border-radius: 15;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 12px;" +
                            "-fx-padding: 7 15 7 15;"
            );

            // Restore normal shadow
            DropShadow shadow = new DropShadow(5, Color.rgb(230, 81, 0));
            pickButton.setEffect(shadow);
        });

        // Add components to a VBox
        VBox componentContent = new VBox(10, canvas, typeLabel, pickButton);
        componentContent.setAlignment(Pos.CENTER);
        componentContent.setPadding(new Insets(10));

        // Create the component pane with space-themed styling
        BorderPane componentPane = new BorderPane(componentContent);
        componentPane.setStyle(
                "-fx-background-color: rgba(40, 50, 80, 0.6);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #FFA000;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;" +
                        "-fx-padding: 5;"
        );

        // Highlight if selected
        if (selectedIndex == index) {
            componentPane.setStyle(
                    "-fx-background-color: rgba(60, 70, 100, 0.7);" +
                            "-fx-background-radius: 10;" +
                            "-fx-border-color: #FFECB3;" +
                            "-fx-border-width: 2;" +
                            "-fx-border-radius: 10;" +
                            "-fx-padding: 5;"
            );
            componentPane.setEffect(new Glow(0.3));
        }

        // Add click action to select component
        componentPane.setOnMouseClicked(e -> {
            selectedIndex = index;
            updateView(); // Refresh view to show selection

            // Create a gentle pulse animation for feedback
            javafx.animation.ScaleTransition scaleTransition =
                    new javafx.animation.ScaleTransition(javafx.util.Duration.millis(200), componentPane);
            scaleTransition.setFromX(1.0);
            scaleTransition.setFromY(1.0);
            scaleTransition.setToX(1.05);
            scaleTransition.setToY(1.05);
            scaleTransition.setCycleCount(2);
            scaleTransition.setAutoReverse(true);
            scaleTransition.play();
        });

        return componentPane;
    }

    private void drawComponent(GraphicsContext gc, Map<String, Object> component) {
        // Clear canvas
        gc.clearRect(0, 0, 150, 150);

        // Draw a nice background
        gc.setFill(Color.rgb(20, 30, 60, 0.8));
        gc.fillRoundRect(0, 0, 150, 150, 15, 15);

        String type = (String) component.get("type");

        // Try to use image if available
        String imageUrl = (String) component.getOrDefault("imageUrl", "");
        boolean imageDrawn = false;

        if (imageUrl != null && !imageUrl.isEmpty()) {
            imageDrawn = drawComponentImage(gc, imageUrl, component);

        }

        // Fallback to color coding if image not available
        if (!imageDrawn) {
            drawComponentFallback(gc, component);
        }
    }

    private boolean drawComponentImage(GraphicsContext gc, String imageUrl, Map<String, Object> component) {
        try {
            // Check image cache first
            Image image = imageCache.get(imageUrl);
            if (image == null) {
                InputStream stream = getClass().getResourceAsStream(imageUrl);
                if (stream != null) {
                    image = new Image(stream);
                    imageCache.put(imageUrl, image);
                } else {
                    return false;
                }
            }

            if (image.isError()) {
                return false;
            }

            // *** AGGIUNGI QUESTA PARTE PER LA ROTAZIONE ***
            // Get rotation parameter
            int rotated = (int) component.getOrDefault("rotated", 0);

            // Calculate position and size
            double imageX = 25;
            double imageY = 15;
            double imageSize = 100;

            // Save graphics context state
            gc.save();

            if (rotated != 0) {
                // Calculate center point for rotation
                double centerX = imageX + imageSize / 2;
                double centerY = imageY + imageSize / 2;

                // Translate to center, rotate, translate back
                gc.translate(centerX, centerY);
                gc.rotate(rotated * 90); // rotated * 90 degrees
                gc.translate(-imageSize / 2, -imageSize / 2);

                // Draw image at origin (0,0) since we've translated
                gc.drawImage(image, 0, 0, imageSize, imageSize);
            } else {
                // Draw image normally
                gc.drawImage(image, imageX, imageY, imageSize, imageSize);
            }

            // Restore graphics context state SUBITO DOPO aver disegnato l'immagine
            gc.restore();
            // *** FINE PARTE ROTAZIONE ***

            // Add a subtle glow effect (questo NON è ruotato)
            DropShadow glow = new DropShadow(10, Color.GOLD);
            gc.setEffect(glow);
            gc.setStroke(Color.GOLD);
            gc.setLineWidth(1.5);
            gc.strokeRoundRect(24, 14, 102, 102, 10, 10);
            gc.setEffect(null);

            return true;
        } catch (Exception e) {
            System.err.println("Error loading component image: " + e.getMessage());
            return false;
        }
    }

    private void drawComponentFallback(GraphicsContext gc, Map<String, Object> component) {
        String type = (String) component.get("type");
        Color componentColor;

        // Set color based on component type
        switch (type) {
            case "ENGINE":
                componentColor = Color.rgb(66, 133, 244, 0.8); // Blue
                break;
            case "CANNON":
                componentColor = Color.rgb(219, 68, 55, 0.8); // Red
                break;
            case "HOLD":
                componentColor = Color.rgb(244, 180, 0, 0.8); // Amber
                break;
            case "CABIN":
                componentColor = Color.rgb(123, 31, 162, 0.8); // Purple
                break;
            case "VITAL_SUPPORT":
                componentColor = Color.rgb(15, 157, 88, 0.8); // Green
                break;
            case "ENERGY_HOLDER":
                componentColor = Color.rgb(255, 193, 7, 0.8); // Yellow
                break;
            case "SHIELD":
                componentColor = Color.rgb(66, 66, 244, 0.8); // Deep Blue
                break;
            default:
                componentColor = Color.rgb(97, 97, 97, 0.8); // Gray
        }

        // Draw component with cool space-themed effect
        gc.setFill(componentColor);
        gc.fillRoundRect(25, 15, 100, 100, 15, 15);

        // Add a subtle glow/border effect
        gc.setStroke(componentColor.brighter());
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(25, 15, 100, 100, 15, 15);

        // Draw component identifier
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("System", FontWeight.BOLD, 30));

        String identifier = "";
        switch (type) {
            case "ENGINE":
                identifier = "E";
                break;
            case "CANNON":
                identifier = "C";
                break;
            case "HOLD":
                identifier = "H";
                break;
            case "CABIN":
                identifier = "B";
                break;
            case "VITAL_SUPPORT":
                identifier = "V";
                break;
            case "ENERGY_HOLDER":
                identifier = "G";
                break;
            case "SHIELD":
                identifier = "S";
                break;
        }

        // Draw the identifier in the center
        gc.setEffect(new DropShadow(3, Color.BLACK));
        gc.fillText(identifier, 75 - gc.getFont().getSize()/4, 70);
        gc.setEffect(null);

        // Add type-specific details
        gc.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        int y = 120;
        gc.setFill(Color.LIGHTYELLOW);

        switch (type) {
            case "ENGINE":
                String pointing = (String) component.get("pointing");
                boolean isDouble = (boolean) component.getOrDefault("is_double", false);
                gc.fillText("Pointing: " + pointing, 35, y);
                if (isDouble) {
                    gc.fillText("Double Engine", 35, y + 15);
                }
                break;

            case "CANNON":
                pointing = (String) component.get("pointing");
                isDouble = (boolean) component.getOrDefault("is_double", false);
                gc.fillText("Pointing: " + pointing, 35, y);
                if (isDouble) {
                    gc.fillText("Double Cannon", 35, y + 15);
                }
                break;

            case "HOLD":
                int size = (int) component.getOrDefault("size", 0);
                boolean isSpecial = (boolean) component.getOrDefault("is_special", false);
                gc.fillText("Size: " + size, 35, y);
                if (isSpecial) {
                    gc.fillText("Special Hold", 35, y + 15);
                }
                break;

            case "CABIN":
                gc.fillText("Max inhabitants: 2", 35, y);
                break;

            case "SHIELD":
                gc.fillText("Protects from attacks", 35, y);
                break;

            case "ENERGY_HOLDER":
                int maxBatteries = (int) component.getOrDefault("max_batteries", 0);
                gc.fillText("Max batteries: " + maxBatteries, 35, y);
                break;

            case "VITAL_SUPPORT":
                String alien = (String) component.getOrDefault("color", "");
                gc.fillText("For: " + alien + " aliens", 35, y);
                break;
        }
    }
}