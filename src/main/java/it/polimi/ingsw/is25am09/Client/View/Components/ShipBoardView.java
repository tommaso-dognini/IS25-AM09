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

public class ShipBoardView extends BorderPane {
    private final GameGUI gameGUI;
    private final Canvas canvas;
    private final int cellSize = 40;
    private int gridWidth = 0;
    private int gridHeight = 0;
    private Map<String, Object> shipBoardData;
    private List<List<Map<String, Object>>> grid;
    private List<List<String>> cellTypes;

    // Colors for different cell types
    private final Color emptyColor = Color.LIGHTGRAY;
    private final Color occupiedColor = Color.GRAY;
    private final Color unusableColor = Color.DARKGRAY;
    private final Color highlightColor = Color.YELLOW.deriveColor(1, 1, 1, 0.3);

    // Cell selection
    private int selectedX = -1;
    private int selectedY = -1;

    public ShipBoardView(GameGUI gameGUI) {
        this.gameGUI = gameGUI;

        // Use a set size for the canvas based on expected grid size
        this.canvas = new Canvas(600, 400);

        setCenter(canvas);
        setBorder(new javafx.scene.layout.Border(new javafx.scene.layout.BorderStroke(
                javafx.scene.paint.Color.BLACK,
                javafx.scene.layout.BorderStrokeStyle.SOLID,
                new javafx.scene.layout.CornerRadii(5),
                javafx.scene.layout.BorderWidths.DEFAULT)));

        // Add title
        Label titleLabel = new Label("Your Ship");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        setTop(titleLabel);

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
            canvas.setWidth(Math.max(600, gridWidth * cellSize));
            canvas.setHeight(Math.max(400, gridHeight * cellSize));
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

        // Disegna la griglia vuota
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Disegno ogni cella vuota
        for (int y = 0; y < gridHeight; y++) {
            for (int x = 0; x < gridWidth; x++) {
                gc.setFill(emptyColor);
                gc.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);
            }
        }

        // Disegno le linee della griglia
        gc.setStroke(Color.BLACK);
        for (int i = 0; i <= gridWidth; i++) {
            gc.strokeLine(i * cellSize, 0, i * cellSize, gridHeight * cellSize);
        }
        for (int i = 0; i <= gridHeight; i++) {
            gc.strokeLine(0, i * cellSize, gridWidth * cellSize, i * cellSize);
        }

        // Aggiungi un messaggio informativo
        gc.setFill(Color.BLACK);
        gc.fillText("Waiting for ship data...", 10, gridHeight * cellSize + 20);
    }

    private void drawShipBoard() {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Clear the canvas
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        if (grid == null || cellTypes == null || gridWidth == 0 || gridHeight == 0) {
            gc.setFill(Color.BLACK);
            gc.fillText("Ship board not initialized", 10, 20);
            return;
        }

        // Draw grid cells
        for (int y = 0; y < gridHeight; y++) {
            for (int x = 0; x < gridWidth; x++) {
                String cellType = cellTypes.get(y).get(x);
                Map<String, Object> componentData = grid.get(y).get(x);

                drawCell(gc, x, y, cellType, componentData);
            }
        }

        // Draw grid lines
        gc.setStroke(Color.BLACK);
        for (int i = 0; i <= gridWidth; i++) {
            gc.strokeLine(i * cellSize, 0, i * cellSize, gridHeight * cellSize);
        }
        for (int i = 0; i <= gridHeight; i++) {
            gc.strokeLine(0, i * cellSize, gridWidth * cellSize, i * cellSize);
        }

        // Draw selection highlight
        if (selectedX >= 0 && selectedY >= 0 && selectedX < gridWidth && selectedY < gridHeight) {
            gc.setFill(highlightColor);
            gc.fillRect(selectedX * cellSize, selectedY * cellSize, cellSize, cellSize);
            gc.setStroke(Color.RED);
            gc.strokeRect(selectedX * cellSize, selectedY * cellSize, cellSize, cellSize);
        }
    }

    private void drawCell(GraphicsContext gc, int x, int y, String cellType, Map<String, Object> componentData) {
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
                gc.setFill(Color.GRAY);
        }

        // Draw cell background
        gc.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);

        // Draw component if present
        if ("OCCUPIED".equals(cellType) && componentData != null) {
            drawComponent(gc, x, y, componentData);
        }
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
        gc.fillOval(x * cellSize + 5, y * cellSize + 5, cellSize - 10, cellSize - 10);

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

        if ("OCCUPIED".equals(cellTypes.get(selectedY).get(selectedX))) {
            // Cell has a component
            switch (currentState) {
                case "ASSEMBLING":
                    MenuItem pickItem = new MenuItem("Pick Component");
                    pickItem.setOnAction(e ->
                            gameGUI.processCommand("pickComponentFromShipBoard", realX, realY));
                    contextMenu.getItems().add(pickItem);

                    MenuItem rotateItem = new MenuItem("Rotate Component");
                    rotateItem.setOnAction(e ->
                            gameGUI.processCommand("rotateShipBoardComponent", realX, realY));
                    contextMenu.getItems().add(rotateItem);
                    break;

                case "SHIPCHECKING":
                    MenuItem removeItem = new MenuItem("Remove Component");
                    removeItem.setOnAction(e ->
                            gameGUI.processCommand("removeComponent", realX, realY));
                    contextMenu.getItems().add(removeItem);
                    break;

                case "INHABITANTSPLACING":
                    Map<String, Object> component = grid.get(selectedY).get(selectedX);
                    if ("CABIN".equals(component.get("type"))) {
                        MenuItem humanItem = new MenuItem("Place Human");
                        humanItem.setOnAction(e ->
                                gameGUI.processCommand("placeInhabitant", "NORMAL", realX, realY));
                        contextMenu.getItems().add(humanItem);

                        Menu alienMenu = new Menu("Place Alien");

                        MenuItem purpleAlien = new MenuItem("Purple Alien");
                        purpleAlien.setOnAction(e ->
                                gameGUI.processCommand("placeInhabitant", "PURPLE_ALIEN", realX, realY));

                        MenuItem brownAlien = new MenuItem("Brown Alien");
                        brownAlien.setOnAction(e ->
                                gameGUI.processCommand("placeInhabitant", "BROWN_ALIEN", realX, realY));

                        alienMenu.getItems().addAll(purpleAlien, brownAlien);
                        contextMenu.getItems().add(alienMenu);
                    }
                    break;

                // Add more state-specific actions as needed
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
                    contextMenu.getItems().add(placeItem);
                }
            }
        }

        // Show the menu if it has items
        if (!contextMenu.getItems().isEmpty()) {
            contextMenu.show(canvas, x, y);
        }
    }
}