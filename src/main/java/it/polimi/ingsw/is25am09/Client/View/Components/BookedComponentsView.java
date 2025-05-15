package it.polimi.ingsw.is25am09.Client.View.Components;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.Map;

public class BookedComponentsView extends BorderPane {
    private final GameGUI gameGUI;
    private final VBox componentsBox;
    private final ScrollPane scrollPane;
    private List<Map<String, Object>> bookedComponents;
    private int selectedIndex = -1;

    public BookedComponentsView(GameGUI gameGUI) {
        this.gameGUI = gameGUI;

        // Create components container
        componentsBox = new VBox(10);
        componentsBox.setPadding(new Insets(10));

        // Create scroll pane for components
        scrollPane = new ScrollPane(componentsBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(300);

        setCenter(scrollPane);
        setBorder(new javafx.scene.layout.Border(new javafx.scene.layout.BorderStroke(
                javafx.scene.paint.Color.BLACK,
                javafx.scene.layout.BorderStrokeStyle.SOLID,
                new javafx.scene.layout.CornerRadii(5),
                javafx.scene.layout.BorderWidths.DEFAULT)));

        // Add title
        Label titleLabel = new Label("Your Booked Components");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        setTop(titleLabel);
    }

    public void updateView() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        bookedComponents = (List<Map<String, Object>>) localModel.get("your_booked_components");

        componentsBox.getChildren().clear();

        if (bookedComponents == null || bookedComponents.isEmpty()) {
            Label emptyLabel = new Label("No booked components");
            componentsBox.getChildren().add(emptyLabel);
            return;
        }

        // Create a display for each booked component
        for (int i = 0; i < bookedComponents.size(); i++) {
            Map<String, Object> component = bookedComponents.get(i);
            TitledPane componentPane = createComponentPane(component, i);
            componentsBox.getChildren().add(componentPane);
        }
    }

    private TitledPane createComponentPane(Map<String, Object> component, int index) {
        // Create a canvas to draw the component
        Canvas canvas = new Canvas(120, 120);
        drawComponent(canvas.getGraphicsContext2D(), component);

        // Create a context menu for actions
        ContextMenu contextMenu = new ContextMenu();
        MenuItem pickItem = new MenuItem("Pick Component");
        pickItem.setOnAction(e ->
                gameGUI.processCommand("pickComponentFromBookedComponents", index));
        contextMenu.getItems().add(pickItem);

        // Add context menu to canvas
        canvas.setOnContextMenuRequested(e ->
                contextMenu.show(canvas, e.getScreenX(), e.getScreenY()));

        // Set click action to select component
        canvas.setOnMouseClicked(e -> {
            selectedIndex = index;
            updateView(); // Refresh view to show selection
        });

        // Create a container for the canvas
        BorderPane canvasContainer = new BorderPane(canvas);
        if (selectedIndex == index) {
            canvasContainer.setStyle("-fx-border-color: red; -fx-border-width: 2px;");
        }

        // Create titled pane
        String type = (String) component.get("type");
        TitledPane titledPane = new TitledPane("Component " + index + " - " + type, canvasContainer);
        titledPane.setExpanded(false); // Collapsed by default

        return titledPane;
    }

    private void drawComponent(GraphicsContext gc, Map<String, Object> component) {
        // Clear canvas
        gc.clearRect(0, 0, 120, 120);

        String type = (String) component.get("type");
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
        gc.fillRect(10, 10, 100, 100);

        // Draw component identifier
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("System", FontWeight.BOLD, 20));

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
        gc.fillText(identifier, 55, 65);

        // Add type-specific details
        gc.setFont(Font.font("System", 12));
        int y = 80;

        switch (type) {
            case "ENGINE":
                String pointing = (String) component.get("pointing");
                boolean isDouble = (boolean) component.getOrDefault("is_double", false);
                gc.fillText("Pointing: " + pointing, 10, y);
                if (isDouble) {
                    gc.fillText("Double Engine", 10, y + 15);
                }
                break;

            case "CANNON":
                pointing = (String) component.get("pointing");
                isDouble = (boolean) component.getOrDefault("is_double", false);
                gc.fillText("Pointing: " + pointing, 10, y);
                if (isDouble) {
                    gc.fillText("Double Cannon", 10, y + 15);
                }
                break;

            case "HOLD":
                int size = (int) component.getOrDefault("size", 0);
                boolean isSpecial = (boolean) component.getOrDefault("is_special", false);
                gc.fillText("Size: " + size, 10, y);
                if (isSpecial) {
                    gc.fillText("Special Hold", 10, y + 15);
                }
                break;
        }
    }
}