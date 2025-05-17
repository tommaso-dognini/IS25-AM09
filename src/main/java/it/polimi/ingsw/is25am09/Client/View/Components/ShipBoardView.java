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
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShipBoardView extends BorderPane {
    private final GameGUI gameGUI;
    private final Canvas canvas;
    private final int cellSize = 45; // Slightly larger cells for better visibility
    private int gridWidth = 0;
    private int gridHeight = 0;
    private Map<String, Object> shipBoardData;
    private List<List<Map<String, Object>>> grid;
    private List<List<String>> cellTypes;

    // Cache for loaded images
    private final Map<String, Image> imageCache = new HashMap<>();

    // Colors for different cell types with space theme
    private final Color emptyColor = Color.rgb(40, 60, 100, 0.7);
    private final Color occupiedColor = Color.rgb(60, 80, 120, 0.7);
    private final Color unusableColor = Color.rgb(20, 20, 30, 0.7);
    private final Color highlightColor = Color.rgb(255, 255, 0, 0.3);
    private final Color gridLineColor = Color.rgb(123, 31, 162, 0.7);

    // Cell selection
    private int selectedX = -1;
    private int selectedY = -1;

    public ShipBoardView(GameGUI gameGUI) {
        this.gameGUI = gameGUI;

        // Use a set size for the canvas with more space
        this.canvas = new Canvas(800, 600);

        // Set size constraints to prevent infinite growth
        setMinWidth(400);
        setPrefWidth(600);
        setMaxWidth(800);

        setMinHeight(300);
        setPrefHeight(400);
        setMaxHeight(600);

        setCenter(canvas);

        // Apply space-themed styling
        setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.6);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: #7B1FA2;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 15;" +
                        "-fx-padding: 10;"
        );

        // Add drop shadow effect
        setEffect(new DropShadow(10, Color.PURPLE));

        // Add stylish title
        Text titleText = new Text("YOUR SPACECRAFT");
        titleText.setFont(Font.font("System", FontWeight.BOLD, 16));
        titleText.setFill(Color.rgb(209, 196, 233)); // Light purple
        titleText.setEffect(new DropShadow(5, Color.PURPLE));

        BorderPane titlePane = new BorderPane(titleText);
        titlePane.setStyle("-fx-padding: 5 0 10 0;");
        setTop(titlePane);

        // Add mouse click handler
        canvas.addEventHandler(MouseEvent.MOUSE_CLICKED, this::handleCanvasClick);
    }

    public void updateView() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        shipBoardData = (Map<String, Object>) localModel.get("your_ship_board");

        // Verifica se shipBoardData esiste e se contiene tutti i campi necessari
        if (shipBoardData == null ||
                !shipBoardData.containsKey("width") ||
                !shipBoardData.containsKey("height") ||
                !shipBoardData.containsKey("grid") ||
                !shipBoardData.containsKey("cell_types") ||
                !shipBoardData.containsKey("x_offset") ||
                !shipBoardData.containsKey("y_offset")) {

            // Inizializza con dati temporanei
            initializeEmptyShipBoard();
            return;
        }

        // Ora possiamo accedere in sicurezza ai campi
        gridWidth = ((Number) shipBoardData.get("width")).intValue();
        gridHeight = ((Number) shipBoardData.get("height")).intValue();
        grid = (List<List<Map<String, Object>>>) shipBoardData.get("grid");
        cellTypes = (List<List<String>>) shipBoardData.get("cell_types");

        // Resize canvas if needed
        if (canvas.getWidth() < gridWidth * cellSize || canvas.getHeight() < gridHeight * cellSize) {
            canvas.setWidth(Math.max(800, gridWidth * cellSize + 50));
            canvas.setHeight(Math.max(600, gridHeight * cellSize + 50));
        }

        drawShipBoard();
    }

    private void initializeEmptyShipBoard() {
        // Crea una struttura temporanea per la shipBoard
        gridWidth = 5;
        gridHeight = 5;

        // Crea una griglia vuota
        grid = new java.util.ArrayList<>();
        cellTypes = new java.util.ArrayList<>();

        for (int i = 0; i < gridHeight; i++) {
            java.util.List<Map<String, Object>> gridRow = new java.util.ArrayList<>();
            java.util.List<String> typesRow = new java.util.ArrayList<>();

            for (int j = 0; j < gridWidth; j++) {
                gridRow.add(new java.util.HashMap<>());
                typesRow.add("EMPTY");
            }

            grid.add(gridRow);
            cellTypes.add(typesRow);
        }

        // Create a space background
        GraphicsContext gc = canvas.getGraphicsContext2D();
        createSpaceBackground(gc);

        // Draw waiting message
        gc.setFill(Color.rgb(209, 196, 233)); // Light purple
        gc.setFont(Font.font("System", FontWeight.BOLD, 24));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);

        String message = "Awaiting Ship Data...";
        gc.fillText(message, canvas.getWidth() / 2, canvas.getHeight() / 2);

        // Add a slight glow effect
        gc.setEffect(new Glow(0.4));
        gc.fillText(message, canvas.getWidth() / 2, canvas.getHeight() / 2);
        gc.setEffect(null);

        // Add a cool animation effect
        javafx.animation.FadeTransition fadeTransition =
                new javafx.animation.FadeTransition(javafx.util.Duration.seconds(1.5), this);
        fadeTransition.setFromValue(0.8);
        fadeTransition.setToValue(1.0);
        fadeTransition.setCycleCount(javafx.animation.Animation.INDEFINITE);
        fadeTransition.setAutoReverse(true);
        fadeTransition.play();
    }

    private void createSpaceBackground(GraphicsContext gc) {
        // Clear the canvas
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Create a space background
        Stop[] stops = new Stop[] {
                new Stop(0, Color.rgb(10, 10, 40, 0.8)),
                new Stop(0.5, Color.rgb(40, 20, 80, 0.7)),
                new Stop(1, Color.rgb(5, 5, 20, 0.8))
        };

        LinearGradient gradient = new LinearGradient(0, 0, 1, 1, true,
                javafx.scene.paint.CycleMethod.NO_CYCLE, stops);

        gc.setFill(gradient);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Draw some "stars"
        gc.setFill(Color.WHITE);
        java.util.Random random = new java.util.Random(456); // Fixed seed for consistent stars

        for (int i = 0; i < 100; i++) {
            double x = random.nextDouble() * canvas.getWidth();
            double y = random.nextDouble() * canvas.getHeight();
            double size = random.nextDouble() * 2 + 0.5;

            gc.fillOval(x, y, size, size);
        }
    }

    private void drawShipBoard() {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Create space background
        createSpaceBackground(gc);

        if (grid == null || cellTypes == null || gridWidth == 0 || gridHeight == 0) {
            gc.setFill(Color.rgb(209, 196, 233)); // Light purple
            gc.setFont(Font.font("System", FontWeight.BOLD, 16));
            gc.fillText("Ship board not initialized", 10, 20);
            return;
        }

        // Calculate offset to center the grid
        double xOffset = (canvas.getWidth() - gridWidth * cellSize) / 2;
        double yOffset = (canvas.getHeight() - gridHeight * cellSize) / 2;

        // Draw grid cells
        for (int y = 0; y < gridHeight; y++) {
            for (int x = 0; x < gridWidth; x++) {
                String cellType = cellTypes.get(y).get(x);
                Map<String, Object> componentData = grid.get(y).get(x);

                drawCell(gc, x, y, cellType, componentData, xOffset, yOffset);
            }
        }

        // Draw grid lines with glow effect
        gc.setStroke(gridLineColor);
        gc.setLineWidth(1.5);
        gc.setEffect(new Glow(0.3));

        for (int i = 0; i <= gridWidth; i++) {
            gc.strokeLine(
                    xOffset + i * cellSize,
                    yOffset,
                    xOffset + i * cellSize,
                    yOffset + gridHeight * cellSize
            );
        }

        for (int i = 0; i <= gridHeight; i++) {
            gc.strokeLine(
                    xOffset,
                    yOffset + i * cellSize,
                    xOffset + gridWidth * cellSize,
                    yOffset + i * cellSize
            );
        }

        gc.setEffect(null);

        // Draw selection highlight
        if (selectedX >= 0 && selectedY >= 0 && selectedX < gridWidth && selectedY < gridHeight) {
            gc.setFill(highlightColor);
            gc.fillRect(
                    xOffset + selectedX * cellSize,
                    yOffset + selectedY * cellSize,
                    cellSize,
                    cellSize
            );
            gc.setStroke(Color.YELLOW);
            gc.setLineWidth(2.0);
            gc.strokeRect(
                    xOffset + selectedX * cellSize,
                    yOffset + selectedY * cellSize,
                    cellSize,
                    cellSize
            );
        }

        // Draw ship stats if available
        if (shipBoardData != null) {
            drawShipStats(gc);
        }
    }

    private void drawCell(GraphicsContext gc, int x, int y, String cellType, Map<String, Object> componentData, double xOffset, double yOffset) {
        // Set base color based on cell type
        switch (cellType) {
            case "EMPTY":
                gc.setFill(emptyColor);
                break;
            case "OCCUPIED":
                gc.setFill(occupiedColor);
                break;
            case "UNUSABLE":
                gc.setFill(unusableColor);
                break;
            default:
                gc.setFill(Color.rgb(60, 60, 60, 0.7));
        }

        // Draw cell background with rounded corners for better aesthetics
        gc.fillRoundRect(
                xOffset + x * cellSize,
                yOffset + y * cellSize,
                cellSize,
                cellSize,
                8,
                8
        );

        // Draw component if present
        if ("OCCUPIED".equals(cellType) && componentData != null) {
            drawComponent(gc, x, y, componentData, xOffset, yOffset);
        }
    }

    private void drawComponent(GraphicsContext gc, int x, int y, Map<String, Object> componentData, double xOffset, double yOffset) {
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
    }

    private boolean drawComponentImage(GraphicsContext gc, int x, int y, String imageUrl, double xOffset, double yOffset) {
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

            // Draw image with slight padding
            gc.drawImage(
                    image,
                    xOffset + x * cellSize + 2,
                    yOffset + y * cellSize + 2,
                    cellSize - 4,
                    cellSize - 4
            );

            // Add a subtle glow effect
            gc.setStroke(Color.rgb(150, 120, 220, 0.7));
            gc.setLineWidth(1.0);
            gc.strokeRect(
                    xOffset + x * cellSize + 2,
                    yOffset + y * cellSize + 2,
                    cellSize - 4,
                    cellSize - 4
            );

            return true;
        } catch (Exception e) {
            System.err.println("Error loading component image: " + e.getMessage());
            return false;
        }
    }

    private void drawComponentFallback(GraphicsContext gc, int x, int y, Map<String, Object> componentData, double xOffset, double yOffset) {
        String type = (String) componentData.get("type");
        Color componentColor;

        // Set color based on component type with better colors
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

        // Draw component with 3D effect
        gc.setFill(componentColor);
        gc.fillRoundRect(
                xOffset + x * cellSize + 4,
                yOffset + y * cellSize + 4,
                cellSize - 8,
                cellSize - 8,
                10,
                10
        );

        // Add inner details for 3D effect
        gc.setStroke(componentColor.brighter().brighter());
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(
                xOffset + x * cellSize + 7,
                yOffset + y * cellSize + 7,
                cellSize - 14,
                cellSize - 14,
                6,
                6
        );

        // Draw component identifier
        gc.setFill(Color.WHITE);
        Font originalFont = gc.getFont();
        gc.setFont(Font.font("System", FontWeight.BOLD, 16));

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

        // Add indicator marks for specific component types
        drawComponentIndicators(gc, x, y, componentData, xOffset, yOffset);

        // Draw the identifier in the center of the cell with a shadow
        gc.setEffect(new DropShadow(2, Color.BLACK));
        gc.fillText(
                identifier,
                xOffset + x * cellSize + cellSize/2 - gc.getFont().getSize()/4,
                yOffset + y * cellSize + cellSize/2 + gc.getFont().getSize()/4
        );
        gc.setEffect(null);

        gc.setFont(originalFont);
    }

    private void drawComponentIndicators(GraphicsContext gc, int x, int y, Map<String, Object> componentData, double xOffset, double yOffset) {
        String type = (String) componentData.get("type");

        switch (type) {
            case "ENGINE":
            case "CANNON":
                // Draw an arrow indicating direction
                String pointing = (String) componentData.getOrDefault("pointing", "NORTH");
                boolean isDouble = (boolean) componentData.getOrDefault("is_double", false);

                if (isDouble) {
                    gc.setFill(Color.YELLOW);
                    gc.fillOval(
                            xOffset + x * cellSize + cellSize/2 - 4,
                            yOffset + y * cellSize + cellSize/2 - 4,
                            8,
                            8
                    );
                }

                // Draw direction indicator
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(1.5);

                double centerX = xOffset + x * cellSize + cellSize/2;
                double centerY = yOffset + y * cellSize + cellSize/2;
                double arrowSize = cellSize / 4;

                switch(pointing) {
                    case "NORTH":
                        gc.strokeLine(centerX, centerY - arrowSize, centerX, centerY + arrowSize/2);
                        gc.strokeLine(centerX, centerY - arrowSize, centerX - arrowSize/2, centerY - arrowSize/2);
                        gc.strokeLine(centerX, centerY - arrowSize, centerX + arrowSize/2, centerY - arrowSize/2);
                        break;
                    case "SOUTH":
                        gc.strokeLine(centerX, centerY + arrowSize, centerX, centerY - arrowSize/2);
                        gc.strokeLine(centerX, centerY + arrowSize, centerX - arrowSize/2, centerY + arrowSize/2);
                        gc.strokeLine(centerX, centerY + arrowSize, centerX + arrowSize/2, centerY + arrowSize/2);
                        break;
                    case "EAST":
                        gc.strokeLine(centerX + arrowSize, centerY, centerX - arrowSize/2, centerY);
                        gc.strokeLine(centerX + arrowSize, centerY, centerX + arrowSize/2, centerY - arrowSize/2);
                        gc.strokeLine(centerX + arrowSize, centerY, centerX + arrowSize/2, centerY + arrowSize/2);
                        break;
                    case "WEST":
                        gc.strokeLine(centerX - arrowSize, centerY, centerX + arrowSize/2, centerY);
                        gc.strokeLine(centerX - arrowSize, centerY, centerX - arrowSize/2, centerY - arrowSize/2);
                        gc.strokeLine(centerX - arrowSize, centerY, centerX - arrowSize/2, centerY + arrowSize/2);
                        break;
                }
                break;

            case "CABIN":
                // Show inhabitants with small icons
                List<String> inhabitants = (List<String>) componentData.getOrDefault("inhabitants", new java.util.ArrayList<>());
                if (inhabitants != null && !inhabitants.isEmpty()) {
                    double iconSize = 8;
                    double startX = xOffset + x * cellSize + cellSize/2 - (inhabitants.size() * iconSize)/2;
                    double iconY = yOffset + y * cellSize + cellSize - 12;

                    for (int i = 0; i < inhabitants.size(); i++) {
                        String inhabitant = inhabitants.get(i);
                        if ("PURPLE_ALIEN".equals(inhabitant)) {
                            gc.setFill(Color.PURPLE);
                        } else if ("BROWN_ALIEN".equals(inhabitant)) {
                            gc.setFill(Color.BROWN);
                        } else {
                            gc.setFill(Color.WHITE);
                        }

                        gc.fillOval(startX + i * iconSize, iconY, iconSize, iconSize);
                    }
                }
                break;

            case "HOLD":
                // Show resource indicator
                boolean isSpecial = (boolean) componentData.getOrDefault("is_special", false);
                if (isSpecial) {
                    // Special hold marker
                    gc.setFill(Color.rgb(255, 215, 0, 0.7)); // Gold color
                    gc.fillOval(
                            xOffset + x * cellSize + cellSize - 10,
                            yOffset + y * cellSize + 6,
                            8,
                            8
                    );
                }

                // Show resources if any
                Map<String, Integer> resources = (Map<String, Integer>) componentData.getOrDefault("resources", new HashMap<>());
                if (resources != null && !resources.isEmpty()) {
                    int totalResources = resources.values().stream().mapToInt(Integer::intValue).sum();
                    gc.setFill(Color.WHITE);
                    gc.fillText(
                            String.valueOf(totalResources),
                            xOffset + x * cellSize + 8,
                            yOffset + y * cellSize + 14
                    );
                }
                break;

            case "ENERGY_HOLDER":
                // Show battery indicators
                int currentBatteries = ((Number) componentData.getOrDefault("current_batteries", 0)).intValue();
                int maxBatteries = ((Number) componentData.getOrDefault("max_batteries", 0)).intValue();

                if (currentBatteries > 0) {
                    double batteryWidth = cellSize - 16;
                    double batteryHeight = 6;
                    double fillWidth = batteryWidth * ((double) currentBatteries / maxBatteries);

                    // Battery outline
                    gc.setStroke(Color.WHITE);
                    gc.strokeRect(
                            xOffset + x * cellSize + 8,
                            yOffset + y * cellSize + cellSize - 12,
                            batteryWidth,
                            batteryHeight
                    );

                    // Battery fill
                    gc.setFill(Color.rgb(255, 215, 0, 0.8)); // Gold
                    gc.fillRect(
                            xOffset + x * cellSize + 9,
                            yOffset + y * cellSize + cellSize - 11,
                            fillWidth - 2,
                            batteryHeight - 2
                    );
                }
                break;
        }
    }

    private void drawShipStats(GraphicsContext gc) {
        // Draw ship statistics at the bottom of the canvas
        double statsY = (canvas.getHeight() - gridHeight * cellSize) / 2 + gridHeight * cellSize + 20;

        gc.setFill(Color.rgb(209, 196, 233)); // Light purple
        gc.setFont(Font.font("System", FontWeight.BOLD, 14));

        // Draw total battery info
        int totalBattery = ((Number) shipBoardData.getOrDefault("total_battery", 0)).intValue();
        gc.fillText("Total Batteries: " + totalBattery, 20, statsY);

        // Draw assembly status
        boolean assemblingTerminated = (boolean) shipBoardData.getOrDefault("assembling_terminated", false);
        boolean noConstructionErrors = (boolean) shipBoardData.getOrDefault("no_construction_errors", false);

        String statusText = "Status: ";
        if (assemblingTerminated) {
            if (noConstructionErrors) {
                statusText += "Ship Ready for Flight";
                gc.setFill(Color.LIGHTGREEN);
            } else {
                statusText += "Construction Errors Detected";
                gc.setFill(Color.ORANGE);
            }
        } else {
            statusText += "Assembly in Progress";
            gc.setFill(Color.LIGHTSKYBLUE);
        }

        gc.fillText(statusText, canvas.getWidth() - 250, statsY);
    }

    private void handleCanvasClick(MouseEvent event) {
        // Calculate offset to center the grid
        double xOffset = (canvas.getWidth() - gridWidth * cellSize) / 2;
        double yOffset = (canvas.getHeight() - gridHeight * cellSize) / 2;

        // Convert to grid coordinates
        int cellX = (int) ((event.getX() - xOffset) / cellSize);
        int cellY = (int) ((event.getY() - yOffset) / cellSize);

        if (isValidCell(cellX, cellY)) {
            selectedX = cellX;
            selectedY = cellY;

            // Show context menu for cell actions
            showCellMenu(event.getX(), event.getY());
            drawShipBoard();
        }
    }

    private boolean isValidCell(int x, int y) {
        return cellTypes != null &&
                y >= 0 && y < cellTypes.size() &&
                x >= 0 && x < cellTypes.get(y).size() &&
                !"UNUSABLE".equals(cellTypes.get(y).get(x));
    }

    private void showCellMenu(double x, double y) {
        ContextMenu contextMenu = new ContextMenu();

        // Add menu items based on current state and cell content
        Map<String, Object> localModel = gameGUI.getLocalModel();
        String currentState = gameGUI.getCurrentState();

        // Get real x,y with offsets - con controllo per evitare NullPointerException
        int xOffset = 0;
        int yOffset = 0;

        if (shipBoardData != null &&
                shipBoardData.containsKey("x_offset") &&
                shipBoardData.containsKey("y_offset")) {
            xOffset = ((Number) shipBoardData.get("x_offset")).intValue();
            yOffset = ((Number) shipBoardData.get("y_offset")).intValue();
        }

        int realX = selectedX + xOffset;
        int realY = selectedY + yOffset;

        // Controllo di sicurezza prima di accedere a cellTypes
        if (cellTypes == null || selectedY >= cellTypes.size() ||
                selectedX >= cellTypes.get(selectedY).size()) {
            return;
        }

        // Style for menu items
        String menuItemStyle = "-fx-text-fill: white; -fx-font-weight: bold; -fx-background-color: rgba(20, 30, 60, 0.9);";

        if ("OCCUPIED".equals(cellTypes.get(selectedY).get(selectedX))) {
            // Cell has a component
            switch (currentState) {
                case "ASSEMBLING":
                    MenuItem pickItem = new MenuItem("Pick Component");
                    pickItem.setOnAction(e ->
                            gameGUI.processCommand("pickComponentFromShipBoard", realX, realY));
                    pickItem.setStyle(menuItemStyle);

                    MenuItem rotateItem = new MenuItem("Rotate Component");
                    rotateItem.setOnAction(e ->
                            gameGUI.processCommand("rotateShipBoardComponent", realX, realY));
                    rotateItem.setStyle(menuItemStyle);

                    contextMenu.getItems().addAll(pickItem, rotateItem);
                    break;

                case "SHIPCHECKING":
                    MenuItem removeItem = new MenuItem("Remove Component");
                    removeItem.setOnAction(e ->
                            gameGUI.processCommand("removeComponent", realX, realY));
                    removeItem.setStyle(menuItemStyle);

                    contextMenu.getItems().add(removeItem);
                    break;

                case "INHABITANTSPLACING":
                    Map<String, Object> component = grid.get(selectedY).get(selectedX);
                    if ("CABIN".equals(component.get("type"))) {
                        MenuItem humanItem = new MenuItem("Place Human");
                        humanItem.setOnAction(e ->
                                gameGUI.processCommand("placeInhabitant", "NORMAL", realX, realY));
                        humanItem.setStyle(menuItemStyle);

                        contextMenu.getItems().add(humanItem);

                        Menu alienMenu = new Menu("Place Alien");
                        alienMenu.setStyle(menuItemStyle);

                        MenuItem purpleAlien = new MenuItem("Purple Alien");
                        purpleAlien.setOnAction(e ->
                                gameGUI.processCommand("placeInhabitant", "PURPLE_ALIEN", realX, realY));
                        purpleAlien.setStyle(menuItemStyle);

                        MenuItem brownAlien = new MenuItem("Brown Alien");
                        brownAlien.setOnAction(e ->
                                gameGUI.processCommand("placeInhabitant", "BROWN_ALIEN", realX, realY));
                        brownAlien.setStyle(menuItemStyle);

                        alienMenu.getItems().addAll(purpleAlien, brownAlien);
                        contextMenu.getItems().add(alienMenu);
                    }
                    break;
            }
        } else {
            // Empty cell
            if ("ASSEMBLING".equals(currentState)) {
                // Only "Place Component" is applicable for empty cells in ASSEMBLING state
                if (localModel.containsKey("your_handled_component") &&
                        !((Map<String, Object>)localModel.get("your_handled_component")).isEmpty()) {

                    MenuItem placeItem = new MenuItem("Place Component");
                    placeItem.setOnAction(e ->
                            gameGUI.processCommand("placeComponent", realX, realY));
                    placeItem.setStyle(menuItemStyle);

                    contextMenu.getItems().add(placeItem);
                }
            }
        }

        // Show the menu if it has items and style it
        if (!contextMenu.getItems().isEmpty()) {
            contextMenu.setStyle("-fx-background-color: rgba(20, 30, 60, 0.9); -fx-background-radius: 8; -fx-border-color: #7B1FA2; -fx-border-width: 1; -fx-border-radius: 8;");
            contextMenu.show(canvas, x, y);
        }
    }
}