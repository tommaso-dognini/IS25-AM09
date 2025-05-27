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
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.Objects;
import java.util.Set;
import java.util.HashSet;

import java.io.InputStream;
import java.util.*;

public class ShipBoardView extends BorderPane {
    private final GameGUI gameGUI;
    private final Canvas canvas;
    private final int cellSize = 65; // Slightly larger cells for better visibility
    private int gridWidth = 0;
    private final String player;
    private final boolean isCurrentPlayer;
    private int gridHeight = 0;
    private Map<String, Object> shipBoardData;
    private List<List<Map<String, Object>>> grid;
    private List<List<String>> cellTypes;
    private final Color invalidCellColor = Color.rgb(255, 0, 0, 0.7);
    private Set<Point> invalidCells = new HashSet<>();
    private ContextMenu activeContextMenu = null;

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

    // UI components for displaying maps
    private VBox mapsPanel;
    private Label batteryMapLabel;
    private Label resourceMapLabel;
    private Label crewMapLabel;

    private Label cosmicCreditsLabel;

    public ShipBoardView(GameGUI gameGUI, String playerName) {
        this.gameGUI = gameGUI;
        this.player = playerName;
        this.isCurrentPlayer = playerName != null && playerName.equals(gameGUI.getPlayerName());

        // Use a set size for the canvas with more space
        this.canvas = new Canvas(800, 600);

        // Set size constraints to prevent infinite growth
// Set size constraints to prevent infinite growth
        setMinWidth(400);
        setPrefWidth(800);
        setMaxWidth(1000);

        setMinHeight(300);
        setPrefHeight(500);
        setMaxHeight(800);

// Create main layout
        setupLayout();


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
        String titleText = (playerName == null || isCurrentPlayer) ? "YOUR SPACECRAFT" : playerName.toUpperCase() + "'S SPACECRAFT";
        Text title = new Text(titleText);
        title.setFont(Font.font("System", FontWeight.BOLD, 16));
        title.setFill(isCurrentPlayer ? Color.rgb(209, 196, 233) : Color.rgb(255, 215, 0)); // Gold for others
        title.setEffect(new DropShadow(5, isCurrentPlayer ? Color.PURPLE : Color.ORANGE));

        BorderPane titlePane = new BorderPane(title);
        titlePane.setStyle("-fx-padding: 5 0 10 0;");
        setTop(titlePane);

        // Add mouse click handler only for current player
        if (isCurrentPlayer) {
            canvas.addEventHandler(MouseEvent.MOUSE_CLICKED, this::handleCanvasClick);
        }
    }

    private void setupLayout() {
        // Create title
        String titleText = (player == null || isCurrentPlayer) ? "YOUR SPACECRAFT" : player.toUpperCase() + "'S SPACECRAFT";
        Text title = new Text(titleText);
        title.setFont(Font.font("System", FontWeight.BOLD, 16));
        title.setFill(isCurrentPlayer ? Color.rgb(209, 196, 233) : Color.rgb(255, 215, 0));
        title.setEffect(new DropShadow(5, isCurrentPlayer ? Color.PURPLE : Color.ORANGE));

        BorderPane titlePane = new BorderPane(title);
        titlePane.setStyle("-fx-padding: 5 0 10 0;");
        setTop(titlePane);

        // Create main content area with canvas and maps panel
        HBox mainContent = new HBox(10);

        // Canvas container
        VBox canvasContainer = new VBox(canvas);
        canvasContainer.setStyle("-fx-padding: 5;");

        // Maps panel
        createMapsPanel();

        mainContent.getChildren().addAll(canvasContainer, mapsPanel);
        setCenter(mainContent);
    }

    private void createMapsPanel() {
        mapsPanel = new VBox(15);
        mapsPanel.setStyle(
                "-fx-background-color: rgba(30, 40, 70, 0.8);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #7B1FA2;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;" +
                        "-fx-padding: 15;" +
                        "-fx-min-width: 250;" +
                        "-fx-max-width: 300;"
        );

        // Title for maps section
        Text mapsTitle = new Text("SHIP STATUS");
        mapsTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        mapsTitle.setFill(Color.WHITE);
        mapsTitle.setEffect(new DropShadow(3, Color.PURPLE));

        // Create label for cosmic credits (adding this new one)
        cosmicCreditsLabel = createMapLabel("💰 COSMIC CREDITS", "Credits unknown");

        // Create labels for each map (existing ones)
        batteryMapLabel = createMapLabel("⚡ ENERGY SYSTEMS", "No energy systems detected");
        resourceMapLabel = createMapLabel("📦 CARGO HOLDS", "No cargo detected");
        crewMapLabel = createMapLabel("👥 CREW QUARTERS", "No crew detected");

        // Add all components to the panel (note: cosmic credits first for prominence)
        mapsPanel.getChildren().addAll(mapsTitle, cosmicCreditsLabel, batteryMapLabel, resourceMapLabel, crewMapLabel);
    }

    private Label createMapLabel(String title, String emptyMessage) {
        Label label = new Label();
        label.setWrapText(true);
        label.setFont(Font.font("System", FontWeight.NORMAL, 11));
        label.setTextFill(Color.WHITE);
        label.setStyle(
                "-fx-background-color: rgba(40, 50, 80, 0.6);" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 8;" +
                        "-fx-border-color: rgba(123, 31, 162, 0.5);" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 8;"
        );

        label.setText(title + "\n" + emptyMessage);
        return label;
    }

    public void updateView() {
        Map<String, Object> localModel = gameGUI.getLocalModel();

        // SOLUZIONE SEMPLICE: Se player è null, usa sempre your_ship_board
        if (player == null) {
            shipBoardData = (Map<String, Object>) localModel.get("your_ship_board");
        } else if (isCurrentPlayer) {
            // Use your_ship_board for current player
            shipBoardData = (Map<String, Object>) localModel.get("your_ship_board");
        } else {
            // Use other_ship_boards for other players
            Object otherShipBoardsObj = localModel.get("other_ship_boards");
            if (otherShipBoardsObj instanceof Map) {
                Map<String, Map<String, Object>> otherShipBoards = (Map<String, Map<String, Object>>) otherShipBoardsObj;
                shipBoardData = otherShipBoards.get(player);
            }
        }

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
        updateMapsDisplay();
    }

    /**
     * Determina dinamicamente se questa ShipBoardView rappresenta il giocatore corrente
     */
    private boolean isDynamicallyCurrentPlayer() {
        String currentGamePlayerName = gameGUI.getPlayerName();
        // Se player è null O se corrisponde al nome del giocatore corrente
        return (player == null) || (currentGamePlayerName != null && player.equals(currentGamePlayerName));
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
        Color messageColor = isCurrentPlayer ? Color.rgb(209, 196, 233) : Color.rgb(255, 215, 0);
        gc.setFill(messageColor);
        gc.setFont(Font.font("System", FontWeight.BOLD, 24));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);

        String message = (player == null || isCurrentPlayer) ? "Awaiting Ship Data..." : "Awaiting " + player + "'s Ship Data...";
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

        // Create a space background with different colors for other players
        Stop[] stops;
        if (isCurrentPlayer) {
            stops = new Stop[] {
                    new Stop(0, Color.rgb(10, 10, 40, 0.8)),
                    new Stop(0.5, Color.rgb(40, 20, 80, 0.7)),
                    new Stop(1, Color.rgb(5, 5, 20, 0.8))
            };
        } else {
            stops = new Stop[] {
                    new Stop(0, Color.rgb(40, 20, 10, 0.8)),
                    new Stop(0.5, Color.rgb(80, 40, 20, 0.7)),
                    new Stop(1, Color.rgb(20, 10, 5, 0.8))
            };
        }

        LinearGradient gradient = new LinearGradient(0, 0, 1, 1, true,
                javafx.scene.paint.CycleMethod.NO_CYCLE, stops);

        gc.setFill(gradient);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Draw some "stars"
        gc.setFill(Color.WHITE);
        java.util.Random random = new java.util.Random(456 + (player != null ? player.hashCode() : 0)); // Different stars for different players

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
            Color messageColor = isCurrentPlayer ? Color.rgb(209, 196, 233) : Color.rgb(255, 215, 0);
            gc.setFill(messageColor);
            gc.setFont(Font.font("System", FontWeight.BOLD, 16));
            gc.fillText("Ship board not initialized", 10, 20);
            return;
        }

        // Get offset values from shipBoardData
        int boardXOffset = 0;
        int boardYOffset = 0;

        if (shipBoardData != null &&
                shipBoardData.containsKey("x_offset") &&
                shipBoardData.containsKey("y_offset")) {
            boardXOffset = ((Number) shipBoardData.get("x_offset")).intValue();
            boardYOffset = ((Number) shipBoardData.get("y_offset")).intValue();
        }

        // Additional space for coordinate labels
        int labelSpace = cellSize;

        // Calcola lo spazio totale necessario includendo le etichette
        double totalWidth = gridWidth * cellSize + labelSpace;
        double totalHeight = gridHeight * cellSize + labelSpace;

        // Calcola l'offset per centrare l'intera griglia (incluse le etichette)
        double xOffset = (canvas.getWidth() - totalWidth) / 2 + labelSpace;
        double yOffset = (canvas.getHeight() - totalHeight) / 2 + labelSpace;

        // Draw grid cells
        for (int y = 0; y < gridHeight; y++) {
            for (int x = 0; x < gridWidth; x++) {
                String cellType = cellTypes.get(y).get(x);
                Map<String, Object> componentData = grid.get(y).get(x);

                drawCell(gc, x, y, cellType, componentData, xOffset, yOffset);
            }
        }

        // Draw grid lines with glow effect
        Color gridColor = isCurrentPlayer ? gridLineColor : Color.rgb(162, 100, 31, 0.7); // Orange for others
        gc.setStroke(gridColor);
        gc.setLineWidth(1.5);
        gc.setEffect(new Glow(0.3));

        // Draw vertical grid lines
        for (int i = 0; i <= gridWidth; i++) {
            gc.strokeLine(
                    xOffset + i * cellSize,
                    yOffset,
                    xOffset + i * cellSize,
                    yOffset + gridHeight * cellSize
            );

            // Add column numbers (starting from boardXOffset)
            if (i < gridWidth) {
                gc.setFill(Color.WHITE);
                gc.setFont(Font.font("System", FontWeight.BOLD, 12));
                gc.fillText(
                        String.valueOf(i + boardXOffset),
                        xOffset + i * cellSize + cellSize/2 - 5,
                        yOffset - 10
                );
            }
        }

        // Draw horizontal grid lines
        for (int i = 0; i <= gridHeight; i++) {
            gc.strokeLine(
                    xOffset,
                    yOffset + i * cellSize,
                    xOffset + gridWidth * cellSize,
                    yOffset + i * cellSize
            );

            // Add row numbers (starting from boardYOffset)
            if (i < gridHeight) {
                gc.setFill(Color.WHITE);
                gc.setFont(Font.font("System", FontWeight.BOLD, 12));
                gc.fillText(
                        String.valueOf(i + boardYOffset),
                        xOffset - 20,
                        yOffset + i * cellSize + cellSize/2 + 5
                );
            }
        }

        gc.setEffect(null);

        // Draw selection highlight only for current player
        if (isCurrentPlayer && selectedX >= 0 && selectedY >= 0 && selectedX < gridWidth && selectedY < gridHeight) {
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

        // Only draw invalid cell highlights for current player
        if (isCurrentPlayer) {
            drawInvalidCellHighlights(gc);
        }
    }

    // Updated version of the drawInvalidCellHighlights method with more debugging
    private void drawInvalidCellHighlights(GraphicsContext gc) {
        if (invalidCells.isEmpty()) {
            return;
        }

        System.out.println("[DEBUG] Drawing " + invalidCells.size() + " invalid cell highlights");

        // Get offset values
        int boardXOffset = 0;
        int boardYOffset = 0;

        if (shipBoardData != null &&
                shipBoardData.containsKey("x_offset") &&
                shipBoardData.containsKey("y_offset")) {
            boardXOffset = ((Number) shipBoardData.get("x_offset")).intValue();
            boardYOffset = ((Number) shipBoardData.get("y_offset")).intValue();
            System.out.println("[DEBUG] Board offsets: " + boardXOffset + "," + boardYOffset);
        }

        // Additional space for coordinate labels
        int labelSpace = cellSize;

        // Calcola lo spazio totale necessario includendo le etichette
        double totalWidth = gridWidth * cellSize + labelSpace;
        double totalHeight = gridHeight * cellSize + labelSpace;

        // Calcola l'offset per centrare l'intera griglia (incluse le etichette)
        double xOffset = (canvas.getWidth() - totalWidth) / 2 + labelSpace;
        double yOffset = (canvas.getHeight() - totalHeight) / 2 + labelSpace;

        System.out.println("[DEBUG] Grid dimensions: " + gridWidth + "x" + gridHeight);
        System.out.println("[DEBUG] Grid drawing offsets: " + xOffset + "," + yOffset);

        // Draw invalid cell highlights with a very visible style
        gc.save(); // Save current state

        // Draw all invalid cells, including those outside the visible grid
        for (Point point : invalidCells) {
            // Convert from absolute coordinates to grid coordinates
            int gridX = point.x - boardXOffset;
            int gridY = point.y - boardYOffset;

            System.out.println("[DEBUG] Invalid cell at grid coords: " + gridX + "," + gridY +
                    " from absolute: " + point.x + "," + point.y);

            // First attempt: If the cell is outside the visible grid, still try to show
            // some visual indication at the edge of the grid
            if (gridX < 0 || gridX >= gridWidth || gridY < 0 || gridY >= gridHeight) {
                System.out.println("[DEBUG] Cell outside visible grid, showing indicator");

                // Calculate position for an indicator at the grid edge
                int edgeX = Math.min(Math.max(gridX, 0), gridWidth-1);
                int edgeY = Math.min(Math.max(gridY, 0), gridHeight-1);

                // Draw a special indicator at the edge of the grid
                gc.setFill(Color.RED);
                gc.fillOval(
                        xOffset + edgeX * cellSize + cellSize/4,
                        yOffset + edgeY * cellSize + cellSize/4,
                        cellSize/2,
                        cellSize/2
                );
                gc.setStroke(Color.YELLOW);
                gc.setLineWidth(2.0);
                gc.strokeOval(
                        xOffset + edgeX * cellSize + cellSize/4,
                        yOffset + edgeY * cellSize + cellSize/4,
                        cellSize/2,
                        cellSize/2
                );
            } else {
                // Regular cell highlight for cells in the visible grid
                gc.setFill(Color.rgb(255, 0, 0, 0.5));
                gc.fillRect(
                        xOffset + gridX * cellSize,
                        yOffset + gridY * cellSize,
                        cellSize,
                        cellSize
                );
                gc.setStroke(Color.RED);
                gc.setLineWidth(3.0);
                gc.strokeRect(
                        xOffset + gridX * cellSize,
                        yOffset + gridY * cellSize,
                        cellSize,
                        cellSize
                );

                // Add an X pattern for extra visibility
                gc.setStroke(Color.YELLOW);
                gc.setLineWidth(2.0);
                gc.strokeLine(
                        xOffset + gridX * cellSize,
                        yOffset + gridY * cellSize,
                        xOffset + (gridX + 1) * cellSize,
                        yOffset + (gridY + 1) * cellSize
                );
                gc.strokeLine(
                        xOffset + (gridX + 1) * cellSize,
                        yOffset + gridY * cellSize,
                        xOffset + gridX * cellSize,
                        yOffset + (gridY + 1) * cellSize
                );
            }
        }

        gc.restore(); // Restore previous state
    }

    // Modifica anche il metodo handleCanvasClick per tener conto del nuovo offset per le coordinate
    private void handleCanvasClick(MouseEvent event) {
        // Only handle clicks for current player
        if (!isDynamicallyCurrentPlayer()) {
            return;
        }

        // Additional space for coordinate labels
        int labelSpace = cellSize;

        // Calcola lo spazio totale necessario includendo le etichette
        double totalWidth = gridWidth * cellSize + labelSpace;
        double totalHeight = gridHeight * cellSize + labelSpace;

        // Calcola l'offset per centrare l'intera griglia (incluse le etichette)
        double xOffset = (canvas.getWidth() - totalWidth) / 2 + labelSpace;
        double yOffset = (canvas.getHeight() - totalHeight) / 2 + labelSpace;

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

    private void drawCell(GraphicsContext gc, int x, int y, String cellType, Map<String, Object> componentData, double xOffset, double yOffset) {
        // Set base color based on cell type and player
        Color baseEmptyColor = isCurrentPlayer ? emptyColor : Color.rgb(100, 60, 40, 0.7);
        Color baseOccupiedColor = isCurrentPlayer ? occupiedColor : Color.rgb(120, 80, 60, 0.7);
        Color baseUnusableColor = isCurrentPlayer ? unusableColor : Color.rgb(30, 20, 20, 0.7);

        switch (cellType) {
            case "EMPTY":
                gc.setFill(baseEmptyColor);
                break;
            case "OCCUPIED":
                gc.setFill(baseOccupiedColor);
                break;
            case "UNUSABLE":
                gc.setFill(baseUnusableColor);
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
                System.out.println(imageUrl);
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

            // Get rotation parameter from component data
            int rotated = 0;
            if (grid != null && y < grid.size() && x < grid.get(y).size()) {
                Map<String, Object> componentData = grid.get(y).get(x);
                if (componentData != null) {
                    rotated = (int) componentData.getOrDefault("rotated", 0);
                }
            }

            // Calculate position and size
            double imageX = xOffset + x * cellSize + 2;
            double imageY = yOffset + y * cellSize + 2;
            double imageSize = cellSize - 4;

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

            // Add a subtle glow effect with different colors for different players
            Color strokeColor = isCurrentPlayer ? Color.rgb(150, 120, 220, 0.7) : Color.rgb(220, 150, 120, 0.7);
            gc.setStroke(strokeColor);
            gc.setLineWidth(1.0);
            gc.strokeRect(imageX, imageY, imageSize, imageSize);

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

    private boolean isValidCell(int x, int y) {
        return cellTypes != null &&
                y >= 0 && y < cellTypes.size() &&
                x >= 0 && x < cellTypes.get(y).size() &&
                !"UNUSABLE".equals(cellTypes.get(y).get(x));
    }

    private void showCellMenu(double x, double y) {
        // Only show context menu for current player
        if (!isDynamicallyCurrentPlayer()) {
            return;
        }

        // Close any existing context menu first
        if (activeContextMenu != null) {
            activeContextMenu.hide();
        }

        String currentState = gameGUI.getCurrentState();
        if ("ASSEMBLING".equals(currentState)) {
            return;
        }

        ContextMenu contextMenu = new ContextMenu();

        // Add menu items based on current state and cell content
        Map<String, Object> localModel = gameGUI.getLocalModel();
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
        }

        // Show the menu if it has items and style it
        if (!contextMenu.getItems().isEmpty()) {
            contextMenu.setStyle("-fx-background-color: rgba(20, 30, 60, 0.9); -fx-background-radius: 8; -fx-border-color: #7B1FA2; -fx-border-width: 1; -fx-border-radius: 8;");

            // Store the active context menu reference
            activeContextMenu = contextMenu;

            // Add a handler when the menu is hidden to clear the reference
            contextMenu.setOnHidden(e -> {
                if (activeContextMenu == contextMenu) {
                    activeContextMenu = null;
                }
            });

            contextMenu.show(canvas, x, y);
        }
    }

    public void markInvalidCells(List<Point> points) {
        if (isDynamicallyCurrentPlayer()) {
            invalidCells.clear();
            invalidCells.addAll(points);
            drawShipBoard();
        }
    }

    // Add a method to clear invalid cell highlights
    public void clearInvalidCells() {
        if (isDynamicallyCurrentPlayer()) {
            invalidCells.clear();
            drawShipBoard();
        }
    }

    private void updateMapsDisplay() {
        if (shipBoardData == null) {
            cosmicCreditsLabel.setText("💰 COSMIC CREDITS\nCredits unknown");
            batteryMapLabel.setText("⚡ ENERGY SYSTEMS\nNo energy systems detected");
            resourceMapLabel.setText("📦 CARGO HOLDS\nNo cargo detected");
            crewMapLabel.setText("👥 CREW QUARTERS\nNo crew detected");
            return;
        }

        updateCosmicCreditsDisplay();
        updateBatteryMapDisplay();
        updateResourceMapDisplay();
        updateCrewMapDisplay();
    }

    private void updateCosmicCreditsDisplay() {
        StringBuilder creditsText = new StringBuilder("💰 COSMIC CREDITS\n");

        Object creditsObj = shipBoardData.get("num_cosmic_credits");
        if (creditsObj == null) {
            creditsText.append("Credits unknown");
        } else {
            String creditsStr = creditsObj.toString();
            try {
                // Try to parse as number for better formatting
                int credits = Integer.parseInt(creditsStr);
                creditsText.append(String.format("%,d credits", credits));

                // Add a status message based on credit amount
                if (credits >= 30) {
                    creditsText.append("\n✨ Wealthy commander!");
                } else if (credits >= 20) {
                    creditsText.append("\n⭐ Well-funded mission");
                } else if (credits >= 10) {
                    creditsText.append("\n💫 Modest resources");
                } else if (credits > 3) {
                    creditsText.append("\n🌟 Limited budget");
                } else {
                    creditsText.append("\n💸 Broke commander!");
                }
            } catch (NumberFormatException e) {
                // If it's not a valid number, just display as string
                creditsText.append(creditsStr).append(" credits");
            }
        }

        cosmicCreditsLabel.setText(creditsText.toString());
    }

    private void updateBatteryMapDisplay() {
        StringBuilder batteryText = new StringBuilder("⚡ ENERGY SYSTEMS\n");

        Object batteryMapObj = shipBoardData.get("battery_map");
        if (batteryMapObj == null || !(batteryMapObj instanceof Map)) {
            batteryText.append("No energy systems detected");
        } else {
            Map<?, Integer> batteryMap = (Map<?, Integer>) batteryMapObj;

            if (batteryMap.isEmpty()) {
                batteryText.append("No active energy systems");
            } else {
                int totalBatteries = 0;
                int systemCount = 0;

                for (Map.Entry<?, Integer> entry : batteryMap.entrySet()) {
                    Object coordObj = entry.getKey();
                    Integer batteries = entry.getValue();

                    if (batteries != null && batteries > 0) {
                        String coordStr = formatCoordinates(coordObj);
                        batteryText.append(String.format("• %s: %d batteries\n", coordStr, batteries));
                        totalBatteries += batteries;
                        systemCount++;
                    }
                }

                if (systemCount > 0) {
                    batteryText.append(String.format("\nTotal: %d batteries in %d systems", totalBatteries, systemCount));
                } else {
                    batteryText.append("No charged energy systems");
                }
            }
        }

        batteryMapLabel.setText(batteryText.toString());
    }

    private void updateResourceMapDisplay() {
        StringBuilder resourceText = new StringBuilder("📦 CARGO HOLDS\n");

        Object resourceMapObj = shipBoardData.get("resource_map");
        if (resourceMapObj == null || !(resourceMapObj instanceof Map)) {
            resourceText.append("No cargo detected");
        } else {
            Map<?, ?> resourceMap = (Map<?, ?>) resourceMapObj;

            if (resourceMap.isEmpty()) {
                resourceText.append("All cargo holds empty");
            } else {
                int totalResources = 0;
                int holdCount = 0;

                for (Map.Entry<?, ?> entry : resourceMap.entrySet()) {
                    Object coordObj = entry.getKey();
                    Object resourcesObj = entry.getValue();

                    if (resourcesObj instanceof Map) {
                        Map<String, Integer> resources = (Map<String, Integer>) resourcesObj;
                        String coordStr = formatCoordinates(coordObj);

                        StringBuilder holdResources = new StringBuilder();
                        int holdTotal = 0;

                        for (Map.Entry<String, Integer> resEntry : resources.entrySet()) {
                            if (resEntry.getValue() > 0) {
                                if (holdResources.length() > 0) holdResources.append(", ");
                                holdResources.append(String.format("%s %s:%d",
                                        getResourceEmoji(resEntry.getKey()),
                                        resEntry.getKey(),
                                        resEntry.getValue()));
                                holdTotal += resEntry.getValue();
                            }
                        }

                        if (holdTotal > 0) {
                            resourceText.append(String.format("• %s: %s\n", coordStr, holdResources.toString()));
                            totalResources += holdTotal;
                            holdCount++;
                        }
                    }
                }

                if (holdCount > 0) {
                    resourceText.append(String.format("\nTotal: %d resources in %d holds", totalResources, holdCount));
                } else {
                    resourceText.append("All cargo holds empty");
                }
            }
        }

        resourceMapLabel.setText(resourceText.toString());
    }

    private void updateCrewMapDisplay() {
        StringBuilder crewText = new StringBuilder("👥 CREW QUARTERS\n");

        Object crewMapObj = shipBoardData.get("crew_map");
        if (crewMapObj == null || !(crewMapObj instanceof Map)) {
            crewText.append("No crew detected");
        } else {
            Map<?, ?> crewMap = (Map<?, ?>) crewMapObj;

            if (crewMap.isEmpty()) {
                crewText.append("All quarters empty");
            } else {
                int totalCrew = 0;
                int quarterCount = 0;

                for (Map.Entry<?, ?> entry : crewMap.entrySet()) {
                    Object coordObj = entry.getKey();
                    Object crewObj = entry.getValue();

                    if (crewObj instanceof List) {
                        List<String> crew = (List<String>) crewObj;
                        String coordStr = formatCoordinates(coordObj);

                        if (!crew.isEmpty()) {
                            StringBuilder crewList = new StringBuilder();
                            Map<String, Integer> crewCount = new HashMap<>();

                            for (String crewMember : crew) {
                                crewCount.put(crewMember, crewCount.getOrDefault(crewMember, 0) + 1);
                            }

                            for (Map.Entry<String, Integer> crewEntry : crewCount.entrySet()) {
                                if (crewList.length() > 0) crewList.append(", ");
                                crewList.append(String.format("%s %s:%d",
                                        getCrewEmoji(crewEntry.getKey()),
                                        crewEntry.getKey(),
                                        crewEntry.getValue()));
                            }

                            crewText.append(String.format("• %s: %s\n", coordStr, crewList.toString()));
                            totalCrew += crew.size();
                            quarterCount++;
                        }
                    }
                }

                if (quarterCount > 0) {
                    crewText.append(String.format("\nTotal: %d crew in %d quarters", totalCrew, quarterCount));
                } else {
                    crewText.append("All quarters empty");
                }
            }
        }

        crewMapLabel.setText(crewText.toString());
    }

    private String formatCoordinates(Object coordObj) {
        if (coordObj instanceof String) {
            String coordStr = (String) coordObj;
            if (coordStr.contains(",")) {
                String[] parts = coordStr.split(",");
                if (parts.length >= 2) {
                    return String.format("(%s,%s)", parts[0].trim(), parts[1].trim());
                }
            }
        }
        return coordObj.toString();
    }

    private String getResourceEmoji(String resourceType) {
        switch (resourceType.toUpperCase()) {
            case "RED": return "🔴";
            case "BLUE": return "🔵";
            case "GREEN": return "🟢";
            case "YELLOW": return "🟡";
            default: return "⚪";
        }
    }

    private String getCrewEmoji(String crewType) {
        switch (crewType.toUpperCase()) {
            case "NORMAL": return "👤";
            case "PURPLE_ALIEN": return "👽";
            case "BROWN_ALIEN": return "👾";
            default: return "👤";
        }
    }


    public static class Point {
        public final int x;
        public final int y;

        public Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Point point = (Point) o;
            return x == point.x && y == point.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }
    }
}