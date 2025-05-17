package it.polimi.ingsw.is25am09.Client.View.Components;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AssemblingBoardView extends BorderPane {
    private final GameGUI gameGUI;
    private final Canvas canvas;
    private final int cellSize = 50; // Increased cell size for better visibility
    private int gridSize = 0;
    private List<Map<String, Object>> flippedComponents;
    private int unflippedCount = 0;

    // Cache for loaded images
    private final Map<String, Image> imageCache = new HashMap<>();

    // Colors
    private final Color backgroundColor = Color.rgb(20, 30, 60, 0.6);
    private final Color gridLineColor = Color.rgb(41, 182, 246, 0.7);
    private final Color highlightColor = Color.rgb(255, 255, 0, 0.3);

    // Cell selection
    private int selectedX = -1;
    private int selectedY = -1;

    public AssemblingBoardView(GameGUI gameGUI) {
        this.gameGUI = gameGUI;

        // Larger canvas for better visibility, with size constraints
        this.canvas = new Canvas(800, 500);

        // Set size constraints to prevent infinite growth
        setMinWidth(400);
        setPrefWidth(800);
        setMaxWidth(1000);

        setMinHeight(300);
        setPrefHeight(500);
        setMaxHeight(600);

        setCenter(canvas);

        // Apply space-themed styling
        setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.6);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: #29B6F6;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 15;" +
                        "-fx-padding: 10;"
        );

        // Add drop shadow effect
        setEffect(new DropShadow(10, Color.DEEPSKYBLUE));

        // Add stylish title
        Text titleText = new Text("COMPONENTS DEPOT");
        titleText.setFont(Font.font("System", FontWeight.BOLD, 16));
        titleText.setFill(Color.LIGHTSKYBLUE);
        titleText.setEffect(new DropShadow(5, Color.BLUE));

        BorderPane titlePane = new BorderPane(titleText);
        titlePane.setStyle("-fx-padding: 5 0 10 0;");
        setTop(titlePane);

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

        // Clear the canvas with space-themed gradient background
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setFill(backgroundColor);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        if (flippedComponents == null) {
            gc.setFill(Color.LIGHTSKYBLUE);
            gc.setFont(Font.font("System", FontWeight.BOLD, 14));
            gc.fillText("Assembling board not initialized", 10, 20);
            return;
        }

        // Draw grid lines (assuming a 8x8 grid for flipped components)
        int boardSize = 8;
        gc.setStroke(gridLineColor);
        gc.setLineWidth(1.5);

        // Draw grid with column and row numbers
        for (int i = 0; i <= boardSize; i++) {
            gc.strokeLine(i * cellSize, cellSize, i * cellSize, (boardSize + 1) * cellSize); // Vertical lines
            gc.strokeLine(cellSize, i * cellSize, (boardSize + 1) * cellSize, i * cellSize); // Horizontal lines

            // Add row numbers (0-7)
            if (i < boardSize) {
                gc.setFill(Color.WHITE);
                gc.setFont(Font.font("System", FontWeight.BOLD, 12));
                gc.fillText(String.valueOf(i), 5, (i + 1) * cellSize + cellSize/2 + 5);
            }

            // Add column numbers (0-7)
            if (i < boardSize) {
                gc.setFill(Color.WHITE);
                gc.setFont(Font.font("System", FontWeight.BOLD, 12));
                gc.fillText(String.valueOf(i), (i + 1) * cellSize + cellSize/2 - 5, 15);
            }
        }

        // Update the drawing of components to account for the offset from numbers
        int xOffset = cellSize;
        int yOffset = cellSize;

        // Draw flipped components
        for (Map<String, Object> component : flippedComponents) {
            int x = (int) component.get("x");
            int y = (int) component.get("y");
            drawComponent(gc, x, y, component, xOffset, yOffset);
        }

        // Draw selection highlight
        if (selectedX >= 0 && selectedY >= 0) {
            gc.setFill(highlightColor);
            gc.fillRect(selectedX * cellSize + xOffset, selectedY * cellSize + yOffset, cellSize, cellSize);
            gc.setStroke(Color.YELLOW);
            gc.setLineWidth(2.0);
            gc.strokeRect(selectedX * cellSize + xOffset, selectedY * cellSize + yOffset, cellSize, cellSize);
        }

        // Draw unflipped count with space-themed styling
        gc.setFill(Color.LIGHTSKYBLUE);
        gc.setFont(Font.font("System", FontWeight.BOLD, 14));
        gc.fillText("Unflipped components: " + unflippedCount, 10, (boardSize + 1) * cellSize + 25);

        // Add glow effect to text
        gc.save();
        gc.setEffect(new Glow(0.5));
        gc.fillText("Unflipped components: " + unflippedCount, 10, (boardSize + 1) * cellSize + 25);
        gc.restore();
    }

    // Update the drawComponent method to include offsets
    private void drawComponent(GraphicsContext gc, int x, int y, Map<String, Object> componentData, int xOffset, int yOffset) {
        String type = (String) componentData.get("type");

        // Try to use image if available
        String imageUrl = (String) componentData.getOrDefault("imageUrl", "");
        boolean imageDrawn = false;

        if (imageUrl != null && !imageUrl.isEmpty()) {
            imageDrawn = drawComponentImage(gc, x, y, imageUrl, xOffset, yOffset);
        }

        // Fallback to color coding if image not available
        if (!imageDrawn) {
            drawComponentFallback(gc, x, y, componentData, xOffset, yOffset);
        }

        // Add selection effect
        if (x == selectedX && y == selectedY) {
            gc.setStroke(Color.YELLOW);
            gc.setLineWidth(2.0);
            gc.strokeRect(x * cellSize + xOffset, y * cellSize + yOffset, cellSize, cellSize);
        }
    }

    private boolean drawComponentImage(GraphicsContext gc, int x, int y, String imageUrl, int xOffset, int yOffset) {
        try {
            // Check image cache first
            Image image = imageCache.get(imageUrl);
            if (image == null) {
                image = new Image(imageUrl, true); // Load image asynchronously
                imageCache.put(imageUrl, image);
            }

            if (image.isError()) {
                return false;
            }

            // Draw image with slight padding, including offsets
            gc.drawImage(
                    image,
                    x * cellSize + 2 + xOffset,
                    y * cellSize + 2 + yOffset,
                    cellSize - 4,
                    cellSize - 4
            );

            // Add a subtle glow effect
            gc.setStroke(Color.rgb(100, 200, 255, 0.7));
            gc.setLineWidth(1.0);
            gc.strokeRect(x * cellSize + 2 + xOffset, y * cellSize + 2 + yOffset, cellSize - 4, cellSize - 4);

            return true;
        } catch (Exception e) {
            System.err.println("Error loading component image: " + e.getMessage());
            return false;
        }
    }

    private void drawComponentFallback(GraphicsContext gc, int x, int y, Map<String, Object> componentData, int xOffset, int yOffset) {
        String type = (String) componentData.get("type");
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

        // Draw component with cool space-themed effect, including offsets
        gc.setFill(componentColor);
        gc.fillRoundRect(x * cellSize + 3 + xOffset, y * cellSize + 3 + yOffset, cellSize - 6, cellSize - 6, 10, 10);

        // Add a subtle glow/border effect
        gc.setStroke(componentColor.brighter());
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(x * cellSize + 3 + xOffset, y * cellSize + 3 + yOffset, cellSize - 6, cellSize - 6, 10, 10);

        // Draw component identifier
        gc.setFill(Color.WHITE);
        Font originalFont = gc.getFont();
        gc.setFont(Font.font("System", FontWeight.BOLD, 14));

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

        // Draw the identifier in the center of the cell with a slight shadow effect
        gc.setEffect(new DropShadow(2, Color.BLACK));
        gc.fillText(identifier,
                x * cellSize + cellSize/2 - gc.getFont().getSize()/4 + xOffset,
                y * cellSize + cellSize/2 + gc.getFont().getSize()/4 + yOffset);
        gc.setEffect(null);

        gc.setFont(originalFont);
    }

    private void handleCanvasClick(MouseEvent event) {
        int xOffset = cellSize;
        int yOffset = cellSize;

        int cellX = (int) ((event.getX() - xOffset) / cellSize);
        int cellY = (int) ((event.getY() - yOffset) / cellSize);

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

            MenuItem bookItem = new MenuItem("Book Component");
            bookItem.setOnAction(e ->
                    gameGUI.processCommand("setBookedComponent", selectedX, selectedY));

            // Apply styling to the menu items
            String menuItemStyle = "-fx-text-fill: white; -fx-font-weight: bold; -fx-background-color: rgba(20, 30, 60, 0.9);";
            pickItem.setStyle(menuItemStyle);
            bookItem.setStyle(menuItemStyle);

            contextMenu.getItems().addAll(pickItem, bookItem);

            // Style the context menu
            contextMenu.setStyle("-fx-background-color: rgba(20, 30, 60, 0.9); -fx-background-radius: 8; -fx-border-color: #29B6F6; -fx-border-width: 1; -fx-border-radius: 8;");

            // Show the menu
            contextMenu.show(canvas, x, y);
        }
    }
}