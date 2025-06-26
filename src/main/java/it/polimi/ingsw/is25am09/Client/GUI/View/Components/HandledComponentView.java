package it.polimi.ingsw.is25am09.Client.GUI.View.Components;

import it.polimi.ingsw.is25am09.Client.GUI.GameGUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The type Handled component view.
 */
public class HandledComponentView extends BorderPane {
    private final GameGUI gameGUI;
    private final Canvas canvas;
    private Map<String, Object> handledComponent;

    // Button references for dynamic control
    private final Button bookButton;
    private final HBox bookPickButtonRow;

    // Cache for loaded images
    private final Map<String, Image> imageCache = new HashMap<>();

    /**
     * Instantiates a new Handled component view.
     *
     * @param gameGUI the game gui
     */
    public HandledComponentView(GameGUI gameGUI) {
        this.gameGUI = gameGUI;

        // Create canvas for drawing the component with more space
        this.canvas = new Canvas(330, 330);

        // Set size constraints to prevent infinite growth
        setMinWidth(300);
        setPrefWidth(350);
        setMaxWidth(400);

        setMinHeight(430);
        setPrefHeight(530);
        setMaxHeight(630);

        // Apply space-themed styling
        setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.6);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: #43A047;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 15;" +
                        "-fx-padding: 10;"
        );

        // Add drop shadow effect
        setEffect(new DropShadow(10, Color.GREEN));

        // Add stylish title
        Text titleText = new Text("HANDLED COMPONENT");
        titleText.setFont(Font.font("System", FontWeight.BOLD, 16));
        titleText.setFill(Color.LIGHTGREEN);
        titleText.setEffect(new DropShadow(5, Color.GREEN));

        BorderPane titlePane = new BorderPane(titleText);
        titlePane.setStyle("-fx-padding: 5 0 10 0;");
        setTop(titlePane);

        // Create control buttons with space theme
        Button rotateButton = createSpaceButton("Rotate", "#4285F4");
        rotateButton.setOnAction(e -> onRotate());

        Button rotateNTimesButton = createSpaceButton("Rotate N Times", "#4285F4");
        rotateNTimesButton.setOnAction(e -> onRotateNTimes());

        Button throwButton = createSpaceButton("Throw", "#DB4437");
        throwButton.setOnAction(e -> onThrow());

        Button placeButton = createSpaceButton("Place", "#0F9D58");
        placeButton.setOnAction(e -> onPlace());

        // AGGIUNTO: Salva il riferimento al bottone Book per il controllo dinamico
        bookButton = createSpaceButton("Book", "#F4B400");
        bookButton.setOnAction(e -> onBookComponent());

        Button pickButton = createSpaceButton("Pick", "#4B6D41");
        pickButton.setOnAction(e -> onPickComponent());

        // Create a label mentioning rotation direction
        Text rotationLabel = new Text("* All rotations are clockwise");
        rotationLabel.setFill(Color.LIGHTGREEN);
        rotationLabel.setFont(Font.font("System", 12));

        // Update the layout - split buttons into two rows for better spacing
        VBox controlsBox = new VBox(15);
        controlsBox.setAlignment(Pos.CENTER);
        controlsBox.setPadding(new Insets(15, 10, 10, 10));

        // First row of buttons
        HBox topButtonsRow = new HBox(15, rotateButton, rotateNTimesButton);
        topButtonsRow.setAlignment(Pos.CENTER);

        // Second row of buttons
        HBox bottomButtonsRow = new HBox(15, placeButton, throwButton);
        bottomButtonsRow.setAlignment(Pos.CENTER);

        // Third row for Book and Pick Component buttons
        // AGGIUNTO: Salva il riferimento per il controllo dinamico
        bookPickButtonRow = new HBox(15, bookButton, pickButton);
        bookPickButtonRow.setAlignment(Pos.CENTER);
        bookPickButtonRow.setPadding(new Insets(5, 0, 5, 0));

        // Add everything to the controls box
        controlsBox.getChildren().addAll(topButtonsRow, bottomButtonsRow, bookPickButtonRow, rotationLabel);

        // Create main container
        VBox mainContainer = new VBox(10, canvas, controlsBox);
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.setMinHeight(380);
        mainContainer.setPrefHeight(470);
        mainContainer.setMaxHeight(550);

        setCenter(mainContainer);
    }

    private Button createSpaceButton(String text, String colorId) {
        Button button = new Button(text);

        // Mappa i colori a valori esadecimali specifici
        String baseColor;
        String lightColor;
        String darkColor;

        switch (colorId) {
            case "#4285F4": // Blue
                baseColor = "#4285F4";
                lightColor = "#90CAF9";
                darkColor = "#1A73E8";
                break;
            case "#DB4437": // Red
                baseColor = "#DB4437";
                lightColor = "#EF9A9A";
                darkColor = "#C62828";
                break;
            case "#0F9D58": // Green
                baseColor = "#0F9D58";
                lightColor = "#81C784";
                darkColor = "#2E7D32";
                break;
            case "#F4B400": // Yellow/Amber
                baseColor = "#F4B400";
                lightColor = "#FFECB3";
                darkColor = "#E65100";
                break;
            default: // Fallback to blue
                baseColor = "#4285F4";
                lightColor = "#90CAF9";
                darkColor = "#1A73E8";
        }

        // Set space-themed styling
        button.setStyle(
                "-fx-background-color: linear-gradient(" + baseColor + ", " + darkColor + ");" +
                        "-fx-background-radius: 20;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: " + lightColor + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 20;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 14px;" +
                        "-fx-padding: 10 20 10 20;"
        );

        // Add shadow effect
        DropShadow shadow = new DropShadow(5, Color.rgb(0, 0, 0, 0.7));
        button.setEffect(shadow);

        // Add hover effects
        button.setOnMouseEntered(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(" + lightColor + ", " + baseColor + ");" +
                            "-fx-background-radius: 20;" +
                            "-fx-text-fill: white;" +
                            "-fx-border-color: white;" +
                            "-fx-border-width: 1;" +
                            "-fx-border-radius: 20;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 14px;" +
                            "-fx-padding: 10 20 10 20;"
            );

            // Enhance shadow on hover
            shadow.setRadius(7);
            button.setEffect(shadow);

            // Add gentle pulse effect
            javafx.animation.ScaleTransition scaleTransition =
                    new javafx.animation.ScaleTransition(javafx.util.Duration.millis(200), button);
            scaleTransition.setFromX(1.0);
            scaleTransition.setFromY(1.0);
            scaleTransition.setToX(1.05);
            scaleTransition.setToY(1.05);
            scaleTransition.setCycleCount(1);
            scaleTransition.play();
        });

        button.setOnMouseExited(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(" + baseColor + ", " + darkColor + ");" +
                            "-fx-background-radius: 20;" +
                            "-fx-text-fill: white;" +
                            "-fx-border-color: " + lightColor + ";" +
                            "-fx-border-width: 1;" +
                            "-fx-border-radius: 20;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 14px;" +
                            "-fx-padding: 10 20 10 20;"
            );

            // Restore normal shadow
            shadow.setRadius(5);
            button.setEffect(shadow);

            // Restore normal scale
            javafx.animation.ScaleTransition scaleTransition =
                    new javafx.animation.ScaleTransition(javafx.util.Duration.millis(200), button);
            scaleTransition.setFromX(1.05);
            scaleTransition.setFromY(1.05);
            scaleTransition.setToX(1.0);
            scaleTransition.setToY(1.0);
            scaleTransition.setCycleCount(1);
            scaleTransition.play();
        });

        return button;
    }

    /**
     * Update view.
     */
    public void updateView() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        handledComponent = (Map<String, Object>) localModel.get("your_handled_component");

        drawHandledComponent();
        updateBookButtonVisibility(); // AGGIUNTO: Aggiorna la visibilità del bottone Book
    }

    private void updateBookButtonVisibility() {
        int gameLevel = getGameLevel();

        if (gameLevel == 1) {
            // Game Level 1: nasconde il bottone Book
            bookButton.setVisible(false);
            bookButton.setManaged(false); // Non occupa spazio nel layout
        } else {
            // Game Level 2+: mostra il bottone Book
            bookButton.setVisible(true);
            bookButton.setManaged(true);
        }
    }

    private int getGameLevel() {
        try {
            // Sostituisci con il metodo appropriato per ottenere il game_level dal tuo modello
            // Esempi possibili:
            // return gameGUI.getLocalModel().getGameLevel();
            // return gameGUI.getGameLevel();
            // return (Integer) gameGUI.getModelValue("game_level");

            Map<String, Object> localModel = gameGUI.getLocalModel();
            Object gameLevelObj = localModel.get("game_level");
            if (gameLevelObj instanceof Integer) {
                return (Integer) gameLevelObj;
            }

            // Valore di default se non trovato
            return 2;
        } catch (Exception e) {
            // In caso di errore, usa il valore di default (level 2 = mostra Book button)
            System.err.println("Errore nel recuperare game_level: " + e.getMessage());
            return 2;
        }
    }

    /**
     * Handle model update.
     *
     * @param key   the key
     * @param value the value
     */
    public void handleModelUpdate(String key, Object value) {
        if ("your_handled_component".equals(key)) {
            updateView();
        } else if ("game_level".equals(key)) {
            // Reagisce ai cambiamenti del game_level
            updateBookButtonVisibility();
        }
    }

    private void drawHandledComponent() {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Create a nice space background with stars
        createSpaceBackground(gc);

        if (handledComponent == null || handledComponent.isEmpty()) {
            drawEmptyState(gc);
            return;
        }

        // Get component type
        String type = (String) handledComponent.get("type");

        // Try to use image if available
        String imageUrl = (String) handledComponent.getOrDefault("imageUrl", "");
        boolean imageDrawn = false;

        if (imageUrl != null && !imageUrl.isEmpty()) {
            imageDrawn = drawComponentImage(gc, imageUrl);
        }

        // Fallback to color coding if image not available
        if (!imageDrawn) {
            drawComponentFallback(gc, handledComponent);
        }
    }

    private void createSpaceBackground(GraphicsContext gc) {
        // Clear canvas
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Create a space background
        Stop[] stops = new Stop[] {
                new Stop(0, Color.rgb(10, 10, 40, 0.8)),
                new Stop(0.5, Color.rgb(20, 20, 70, 0.7)),
                new Stop(1, Color.rgb(5, 5, 20, 0.8))
        };

        LinearGradient gradient = new LinearGradient(0, 0, 1, 1, true,
                javafx.scene.paint.CycleMethod.NO_CYCLE, stops);

        gc.setFill(gradient);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Draw some "stars"
        gc.setFill(Color.WHITE);
        java.util.Random random = new java.util.Random(123); // Fixed seed for consistent stars

        for (int i = 0; i < 50; i++) {
            double x = random.nextDouble() * canvas.getWidth();
            double y = random.nextDouble() * canvas.getHeight();
            double size = random.nextDouble() * 2 + 0.5;

            gc.fillOval(x, y, size, size);
        }
    }

    private void drawEmptyState(GraphicsContext gc) {
        // Add a message
        gc.setFill(Color.LIGHTGREEN);
        gc.setFont(Font.font("System", FontWeight.BOLD, 16));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);

        String message = "No component in hand\nPickup a component\nfrom the depot";
        gc.fillText(message, canvas.getWidth() / 2, canvas.getHeight() / 2);

        // Add a slight glow effect
        gc.setEffect(new Glow(0.3));
        gc.fillText(message, canvas.getWidth() / 2, canvas.getHeight() / 2);
        gc.setEffect(null);

        // Draw a helpful indicator arrow pointing up
        gc.setStroke(Color.LIGHTGREEN);
        gc.setLineWidth(2.0);

        double arrowX = canvas.getWidth() / 2;
        double arrowY = canvas.getHeight() / 2 + 50;
        double arrowSize = 20;

        // Arrow
        gc.strokeLine(arrowX, arrowY - arrowSize, arrowX, arrowY + arrowSize);
        gc.strokeLine(arrowX, arrowY - arrowSize, arrowX - arrowSize/2, arrowY - arrowSize/2);
        gc.strokeLine(arrowX, arrowY - arrowSize, arrowX + arrowSize/2, arrowY - arrowSize/2);
    }

    private boolean drawComponentImage(GraphicsContext gc, String imageUrl) {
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

            // Get rotation parameter
            int rotated = (int) handledComponent.getOrDefault("rotated", 0);

            // Calculate position and size
            double imageX = (canvas.getWidth() - 150) / 2;
            double imageY = 40;
            double imageSize = 150;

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

            // Restore graphics context state
            gc.restore();

            // Add a subtle glowing effect
            DropShadow glow = new DropShadow(15, Color.LIGHTGREEN);
            gc.setEffect(glow);
            gc.setStroke(Color.LIGHTGREEN);
            gc.setLineWidth(2.0);
            gc.strokeRoundRect(imageX - 5, imageY - 5, imageSize + 10, imageSize + 10, 15, 15);
            gc.setEffect(null);

            // Add component details below the image
            drawComponentDetails(gc);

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
        gc.fillRoundRect(
                (canvas.getWidth() - 150) / 2,
                40,
                150,
                150,
                20,
                20
        );

        // Add a subtle glow/border effect
        gc.setStroke(componentColor.brighter());
        gc.setLineWidth(3.0);
        gc.strokeRoundRect(
                (canvas.getWidth() - 150) / 2,
                40,
                150,
                150,
                20,
                20
        );

        // Add inner details
        gc.setStroke(componentColor.darker());
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(
                (canvas.getWidth() - 130) / 2,
                50,
                110,
                130,
                15,
                15
        );

        // Draw component identifier
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("System", FontWeight.BOLD, 50));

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
        gc.setEffect(new DropShadow(5, Color.BLACK));
        gc.fillText(
                identifier,
                canvas.getWidth() / 2 - gc.getFont().getSize() / 4,
                115
        );
        gc.setEffect(null);

        // Add component details
        drawComponentDetails(gc);
    }

    private void drawComponentDetails(GraphicsContext gc) {
        if (handledComponent == null || handledComponent.isEmpty()) {
            return;
        }

        String type = (String) handledComponent.get("type");

        // Draw component details at the bottom of canvas
        gc.setFill(Color.LIGHTGREEN);
        gc.setFont(Font.font("System", FontWeight.BOLD, 16));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.fillText(
                "Component Type: " + formatTypeForDisplay(type),
                canvas.getWidth() / 2,
                210
        );

        // Add type-specific details
        gc.setFont(Font.font("System", FontWeight.NORMAL, 14));
        int y = 230;

        switch (type) {
            case "ENGINE":
                String pointing = (String) handledComponent.get("pointing");
                boolean isDouble = (boolean) handledComponent.getOrDefault("is_double", false);
                gc.fillText("Pointing: " + pointing, canvas.getWidth() / 2, y);
                if (isDouble) {
                    gc.fillText("Double Engine", canvas.getWidth() / 2, y + 20);
                }
                break;

            case "CANNON":
                pointing = (String) handledComponent.get("pointing");
                isDouble = (boolean) handledComponent.getOrDefault("is_double", false);
                gc.fillText("Pointing: " + pointing, canvas.getWidth() / 2, y);
                if (isDouble) {
                    gc.fillText("Double Cannon", canvas.getWidth() / 2, y + 20);
                }
                break;

            case "HOLD":
                int size = (int) handledComponent.getOrDefault("size", 0);
                boolean isSpecial = (boolean) handledComponent.getOrDefault("is_special", false);
                gc.fillText("Size: " + size, canvas.getWidth() / 2, y);
                if (isSpecial) {
                    gc.fillText("Special Hold", canvas.getWidth() / 2, y + 20);
                }
                break;

            case "CABIN":
                int maxInhabitants = 2; // Default value
                gc.fillText("Max inhabitants: " + maxInhabitants, canvas.getWidth() / 2, y);
                break;

            case "SHIELD":
                Object protectedSides = handledComponent.get("protected_sides");
                if (protectedSides != null) {
                    gc.fillText("Protected sides: " + protectedSides, canvas.getWidth() / 2, y);
                }
                break;

            case "ENERGY_HOLDER":
                int maxBatteries = (int) handledComponent.getOrDefault("max_batteries", 0);
                gc.fillText("Max batteries: " + maxBatteries, canvas.getWidth() / 2, y);
                break;

            case "VITAL_SUPPORT":
                String color = (String) handledComponent.getOrDefault("color", "");
                gc.fillText("For: " + color + " aliens", canvas.getWidth() / 2, y);
                break;
        }
    }

    private String formatTypeForDisplay(String type) {
        if (type == null) return "";

        // Convert SNAKE_CASE to Title Case
        String[] words = type.split("_");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (word.length() > 0) {
                result.append(word.substring(0, 1).toUpperCase());
                result.append(word.substring(1).toLowerCase());
                result.append(" ");
            }
        }

        return result.toString().trim();
    }

    private void onRotate() {
        gameGUI.processCommand("rotateHandlingComponent", true);
    }

    private void onThrow() {
        gameGUI.processCommand("throwComponent");
    }

    private void onPlace() {
        // Show dialog to get coordinates
        Dialog<javafx.util.Pair<Integer, Integer>> dialog = new Dialog<>();
        dialog.setTitle("Place Component");
        dialog.setHeaderText("Enter coordinates to place the component");

        // Apply space styling to dialog
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStyleClass().add("dialog-pane");
        dialogPane.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.9);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: #43A047;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 15;"
        );

        dialogPane.setEffect(new DropShadow(15, Color.GREEN));

        // Set header styling
        Text headerTextNode = new Text(dialog.getHeaderText());
        headerTextNode.setFont(Font.font("System", FontWeight.BOLD, 14));
        headerTextNode.setFill(Color.LIGHTGREEN);
        headerTextNode.setEffect(new DropShadow(5, Color.GREEN));
        dialogPane.setHeader(new HBox(10, headerTextNode));

        // Set button types
        ButtonType placeButtonType = new ButtonType("Place", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(placeButtonType, ButtonType.CANCEL);

        // Create grid for inputs
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 10));

        TextField xField = new TextField();
        xField.setPromptText("X");
        xField.setStyle(
                "-fx-background-color: rgba(40, 60, 100, 0.8);" +
                        "-fx-text-fill: white;" +
                        "-fx-prompt-text-fill: lightgray;" +
                        "-fx-border-color: #43A047;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 5;"
        );

        TextField yField = new TextField();
        yField.setPromptText("Y");
        yField.setStyle(
                "-fx-background-color: rgba(40, 60, 100, 0.8);" +
                        "-fx-text-fill: white;" +
                        "-fx-prompt-text-fill: lightgray;" +
                        "-fx-border-color: #43A047;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 5;"
        );

        Label xLabel = new Label("X:");
        xLabel.setTextFill(Color.LIGHTGREEN);
        Label yLabel = new Label("Y:");
        yLabel.setTextFill(Color.LIGHTGREEN);

        grid.add(xLabel, 0, 0);
        grid.add(xField, 1, 0);
        grid.add(yLabel, 0, 1);
        grid.add(yField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        // Style buttons
        Button okButton = (Button) dialog.getDialogPane().lookupButton(placeButtonType);
        okButton.setStyle(
                "-fx-background-color: linear-gradient(#43A047, #2E7D32);" +
                        "-fx-background-radius: 15;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #81C784;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 15;" +
                        "-fx-font-weight: bold;"
        );

        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
        cancelButton.setStyle(
                "-fx-background-color: linear-gradient(#616161, #212121);" +
                        "-fx-background-radius: 15;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #9E9E9E;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 15;" +
                        "-fx-font-weight: bold;"
        );

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == placeButtonType) {
                try {
                    int x = Integer.parseInt(xField.getText());
                    int y = Integer.parseInt(yField.getText());
                    return new javafx.util.Pair<>(x, y);
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        });

        java.util.Optional<javafx.util.Pair<Integer, Integer>> result = dialog.showAndWait();

        result.ifPresent(pair -> {
            gameGUI.processCommand("placeComponent", pair.getKey(), pair.getValue());
        });
    }

    private void onRotateNTimes() {
        // Create a dialog to get the number of rotations
        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Rotate N Times");
        dialog.setHeaderText("Enter number of rotations");
        dialog.setContentText("Number of rotations (clockwise):");

        // Apply space-themed styling
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.9);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: #4285F4;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 15;"
        );
        dialogPane.setEffect(new DropShadow(10, Color.BLUE));

        // Set text color
        dialogPane.lookupAll(".label").forEach(label -> {
            if (label instanceof Label) {
                ((Label) label).setTextFill(Color.WHITE);
            }
        });

        // Style the text field
        TextField textField = dialog.getEditor();
        textField.setStyle(
                "-fx-background-color: rgba(40, 60, 100, 0.8);" +
                        "-fx-text-fill: white;" +
                        "-fx-prompt-text-fill: lightgray;" +
                        "-fx-border-color: #4285F4;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 5;"
        );

        // Style the buttons
        dialog.getDialogPane().getButtonTypes().forEach(buttonType -> {
            Button button = (Button) dialog.getDialogPane().lookupButton(buttonType);
            String color = buttonType == ButtonType.OK ? "#4285F4" : "#616161";
            String hoverColor = buttonType == ButtonType.OK ? "#5C9CFF" : "#9E9E9E";

            button.setStyle(
                    "-fx-background-color: " + color + ";" +
                            "-fx-background-radius: 15;" +
                            "-fx-text-fill: white;" +
                            "-fx-border-color: " + hoverColor + ";" +
                            "-fx-border-width: 1;" +
                            "-fx-border-radius: 15;" +
                            "-fx-font-weight: bold;"
            );

            button.setOnMouseEntered(e -> button.setStyle(
                    "-fx-background-color: " + hoverColor + ";" +
                            "-fx-background-radius: 15;" +
                            "-fx-text-fill: white;" +
                            "-fx-border-color: white;" +
                            "-fx-border-width: 1;" +
                            "-fx-border-radius: 15;" +
                            "-fx-font-weight: bold;"
            ));

            button.setOnMouseExited(e -> button.setStyle(
                    "-fx-background-color: " + color + ";" +
                            "-fx-background-radius: 15;" +
                            "-fx-text-fill: white;" +
                            "-fx-border-color: " + hoverColor + ";" +
                            "-fx-border-width: 1;" +
                            "-fx-border-radius: 15;" +
                            "-fx-font-weight: bold;"
            ));
        });

        // Show dialog and wait for input
        Optional<String> result = dialog.showAndWait();

        result.ifPresent(numStr -> {
            try {
                int numRotations = Integer.parseInt(numStr);
                if (numRotations > 0) {
                    // Call the command with the number of rotations and true for clockwise
                    gameGUI.processCommand("rotateHandlingComponentNTimes", numRotations, true);
                } else {
                    gameGUI.showError("Number of rotations must be positive");
                }
            } catch (NumberFormatException e) {
                gameGUI.showError("Please enter a valid number");
            }
        });
    }

    private void onBookComponent() {
        gameGUI.processCommand("setBookedComponent");
    }

    private void onPickComponent() {
        gameGUI.processCommand("pickComponent");
    }
}