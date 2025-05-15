package it.polimi.ingsw.is25am09.Client.View.Components;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.Map;

public class HandledComponentView extends BorderPane {
    private final GameGUI gameGUI;
    private final Canvas canvas;
    private Map<String, Object> handledComponent;

    public HandledComponentView(GameGUI gameGUI) {
        this.gameGUI = gameGUI;

        // Create canvas for drawing the component
        this.canvas = new Canvas(200, 200);

        // Create control buttons
        Button rotateButton = new Button("Rotate");
        rotateButton.setOnAction(e -> onRotate());

        Button throwButton = new Button("Throw");
        throwButton.setOnAction(e -> onThrow());

        // Create controls container
        HBox controlsBox = new HBox(10, rotateButton, throwButton);
        controlsBox.setAlignment(Pos.CENTER);
        controlsBox.setPadding(new Insets(10));

        // Create main container
        VBox mainContainer = new VBox(10, canvas, controlsBox);
        mainContainer.setAlignment(Pos.CENTER);

        setCenter(mainContainer);
        setBorder(new javafx.scene.layout.Border(new javafx.scene.layout.BorderStroke(
                javafx.scene.paint.Color.BLACK,
                javafx.scene.layout.BorderStrokeStyle.SOLID,
                new javafx.scene.layout.CornerRadii(5),
                javafx.scene.layout.BorderWidths.DEFAULT)));

        // Add title
        Label titleLabel = new Label("Current Handled Component");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        setTop(titleLabel);
    }

    public void updateView() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        handledComponent = (Map<String, Object>) localModel.get("your_handled_component");

        drawHandledComponent();
    }

    private void drawHandledComponent() {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Clear canvas
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        if (handledComponent == null || handledComponent.isEmpty()) {
            gc.setFill(Color.BLACK);
            gc.fillText("No component in hand", 10, 20);
            return;
        }

        String type = (String) handledComponent.get("type");
        Color componentColor;

        // Set color based on component type
        switch (type) {
            case "ENGINE":
                componentColor = Color.BLUE;
                break;
            case "CANNON":
                componentColor = Color.RED;
                break;
            case "HOLD":
                componentColor = Color.BROWN;
                break;
            case "CABIN":
                componentColor = Color.PINK;
                break;
            case "VITAL_SUPPORT":
                componentColor = Color.GREEN;
                break;
            case "ENERGY_HOLDER":
                componentColor = Color.YELLOW;
                break;
            case "SHIELD":
                componentColor = Color.PURPLE;
                break;
            default:
                componentColor = Color.GRAY;
        }

        // Draw component
        gc.setFill(componentColor);
        gc.fillRect(50, 50, 100, 100);

        // Draw component identifier
        gc.setFill(Color.BLACK);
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
        gc.fillText(identifier, 100, 110);

        // Draw component details
        gc.setFont(Font.font("System", 14));
        int y = 170;

        // Type
        gc.fillText("Type: " + type, 10, y);
        y += 20;

        // Add type-specific details
        switch (type) {
            case "ENGINE":
                String pointing = (String) handledComponent.get("pointing");
                boolean isDouble = (boolean) handledComponent.getOrDefault("is_double", false);
                gc.fillText("Pointing: " + pointing, 10, y);
                y += 20;
                if (isDouble) {
                    gc.fillText("Double Engine", 10, y);
                }
                break;

            case "CANNON":
                pointing = (String) handledComponent.get("pointing");
                isDouble = (boolean) handledComponent.getOrDefault("is_double", false);
                gc.fillText("Pointing: " + pointing, 10, y);
                y += 20;
                if (isDouble) {
                    gc.fillText("Double Cannon", 10, y);
                }
                break;

            case "HOLD":
                int size = (int) handledComponent.getOrDefault("size", 0);
                boolean isSpecial = (boolean) handledComponent.getOrDefault("is_special", false);
                gc.fillText("Size: " + size, 10, y);
                y += 20;
                if (isSpecial) {
                    gc.fillText("Special Hold", 10, y);
                }
                break;

            case "CABIN":
                int maxInhabitants = 2; // Default value
                gc.fillText("Max inhabitants: " + maxInhabitants, 10, y);
                break;

            case "SHIELD":
                Object protectedSides = handledComponent.get("protected_sides");
                if (protectedSides != null) {
                    gc.fillText("Protected sides: " + protectedSides, 10, y);
                }
                break;

            case "ENERGY_HOLDER":
                int maxBatteries = (int) handledComponent.getOrDefault("max_batteries", 0);
                gc.fillText("Max batteries: " + maxBatteries, 10, y);
                break;

            case "VITAL_SUPPORT":
                String color = (String) handledComponent.getOrDefault("color", "");
                gc.fillText("For: " + color + " aliens", 10, y);
                break;
        }
    }

    private void onRotate() {
        gameGUI.processCommand("rotateHandlingComponent", true);
    }

    private void onThrow() {
        gameGUI.processCommand("throwComponent");
    }
}