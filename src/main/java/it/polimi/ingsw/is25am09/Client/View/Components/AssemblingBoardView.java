package it.polimi.ingsw.is25am09.Client.View.Components;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.Map;

public class AssemblingBoardView extends BorderPane {
    private final GameGUI gameGUI;
    private final Canvas canvas;
    private final int cellSize = 40;
    private int gridSize = 0;
    private List<Map<String, Object>> flippedComponents;
    private int unflippedCount = 0;

    // Colors
    private final Color backgroundColor = Color.LIGHTBLUE;
    private final Color gridLineColor = Color.BLACK;
    private final Color highlightColor = Color.YELLOW.deriveColor(1, 1, 1, 0.3);

    // Cell selection
    private int selectedX = -1;
    private int selectedY = -1;

    public AssemblingBoardView(GameGUI gameGUI) {
        this.gameGUI = gameGUI;

        // Use a set size for the canvas
        this.canvas = new Canvas(600, 400);

        setCenter(canvas);
        setBorder(new javafx.scene.layout.Border(new javafx.scene.layout.BorderStroke(
                javafx.scene.paint.Color.BLACK,
                javafx.scene.layout.BorderStrokeStyle.SOLID,
                new javafx.scene.layout.CornerRadii(5),
                javafx.scene.layout.BorderWidths.DEFAULT)));

        // Add title
        Label titleLabel = new Label("Assembling Board");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        setTop(titleLabel);

        // Add mouse click handler
        canvas.addEventHandler(MouseEvent.MOUSE_CLICKED, this::handleCanvasClick);
    }

    public void updateView() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        Map<String, Object> assemblingBoardData = (Map<String, Object>) localModel.get("assembling_board");

        if (assemblingBoardData != null) {
            flippedComponents = (List<Map<String, Object>>) assemblingBoardData.get("flipped_components");
            unflippedCount = (int) assemblingBoardData.getOrDefault("unflipped_count", 0);
            gridSize = (int) assemblingBoardData.getOrDefault("grid_size", 0);

            drawAssemblingBoard();
        }
    }

    private void drawAssemblingBoard() {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Clear the canvas
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setFill(backgroundColor);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        if (flippedComponents == null) {
            gc.setFill(Color.BLACK);
            gc.fillText("Assembling board not initialized", 10, 20);
            return;
        }

        // Draw grid lines (assuming a 8x8 grid for flipped components)
        int boardSize = 8;
        gc.setStroke(gridLineColor);
        for (int i = 0; i <= boardSize; i++) {
            gc.strokeLine(i * cellSize, 0, i * cellSize, boardSize * cellSize);
            gc.strokeLine(0, i * cellSize, boardSize * cellSize, i * cellSize);
        }

        // Draw flipped components
        for (Map<String, Object> component : flippedComponents) {
            int x = (int) component.get("x");
            int y = (int) component.get("y");
            drawComponent(gc, x, y, component);
        }

        // Draw selection highlight
        if (selectedX >= 0 && selectedY >= 0) {
            gc.setFill(highlightColor);
            gc.fillRect(selectedX * cellSize, selectedY * cellSize, cellSize, cellSize);
            gc.setStroke(Color.RED);
            gc.strokeRect(selectedX * cellSize, selectedY * cellSize, cellSize, cellSize);
        }

        // Draw unflipped count
        gc.setFill(Color.BLACK);
        gc.fillText("Unflipped components: " + unflippedCount, 10, boardSize * cellSize + 20);
    }

    private void drawComponent(GraphicsContext gc, int x, int y, Map<String, Object> componentData) {
        String type = (String) componentData.get("type");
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
        gc.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);

        // Draw component identifier
        gc.setFill(Color.BLACK);
        Font originalFont = gc.getFont();
        gc.setFont(Font.font("System", FontWeight.BOLD, 12));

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

        // Draw the identifier in the center of the cell
        gc.fillText(identifier,
                x * cellSize + cellSize/2 - gc.getFont().getSize()/4,
                y * cellSize + cellSize/2 + gc.getFont().getSize()/4);

        gc.setFont(originalFont);
    }

    private void handleCanvasClick(MouseEvent event) {
        int cellX = (int) (event.getX() / cellSize);
        int cellY = (int) (event.getY() / cellSize);

        if (isValidCell(cellX, cellY)) {
            selectedX = cellX;
            selectedY = cellY;

            // Show context menu for cell actions
            showCellMenu(event.getX(), event.getY());
            drawAssemblingBoard();
        }
    }

    private boolean isValidCell(int x, int y) {
        if (flippedComponents == null) return false;

        // Check if there's a component at this position
        for (Map<String, Object> component : flippedComponents) {
            int compX = (int) component.get("x");
            int compY = (int) component.get("y");
            if (compX == x && compY == y) {
                return true;
            }
        }
        return false;
    }

    private void showCellMenu(double x, double y) {
        ContextMenu contextMenu = new ContextMenu();

        // Get the component at selected position
        Map<String, Object> selectedComponent = null;
        for (Map<String, Object> component : flippedComponents) {
            int compX = (int) component.get("x");
            int compY = (int) component.get("y");
            if (compX == selectedX && compY == selectedY) {
                selectedComponent = component;
                break;
            }
        }

        if (selectedComponent != null) {
            // Add menu items for component actions
            MenuItem pickItem = new MenuItem("Pick Component");
            pickItem.setOnAction(e ->
                    gameGUI.processCommand("pickFlippedComponent", selectedX, selectedY));
            contextMenu.getItems().add(pickItem);

            MenuItem bookItem = new MenuItem("Book Component");
            bookItem.setOnAction(e ->
                    gameGUI.processCommand("setBookedComponent", selectedX, selectedY));
            contextMenu.getItems().add(bookItem);

            // Show the menu
            contextMenu.show(canvas, x, y);
        }
    }
}