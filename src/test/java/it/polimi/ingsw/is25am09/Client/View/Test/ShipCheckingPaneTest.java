package it.polimi.ingsw.is25am09.Client.View.Test;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.View.Components.ShipBoardView;
import it.polimi.ingsw.is25am09.Client.View.ShipCheckingPane;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/**
 * Test application for ShipCheckingPane
 * This allows direct testing of the ShipCheckingPane without starting a full game
 */
public class ShipCheckingPaneTest extends Application {

    private ShipCheckingPane shipCheckingPane;
    private GameGUIMock mockGameGUI;

    @Override
    public void start(Stage primaryStage) {
        // Create a mock GameGUI with minimal functionality
        mockGameGUI = new GameGUIMock();

        // Create the ShipCheckingPane with our mock
        shipCheckingPane = new ShipCheckingPane(mockGameGUI);

        // Create test buttons for different scenarios
        HBox testButtons = createTestButtons();

        // Create the main layout
        BorderPane root = new BorderPane();
        root.setCenter(shipCheckingPane);
        root.setBottom(testButtons);

        // Create and show the scene
        Scene scene = new Scene(root, 1200, 900);
        primaryStage.setTitle("ShipCheckingPane Test");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox createTestButtons() {
        HBox buttonBox = new HBox(10);
        buttonBox.setStyle("-fx-padding: 10; -fx-background-color: #333333;");

        // Button to simulate a normal error
        Button normalErrorButton = new Button("Test Normal Error");
        normalErrorButton.setOnAction(e -> {
            String errorMsg = "Ship of player TestUser has wrong components:\n" +
                    "Component at position (3,5)\n" +
                    "Component at position (7,2)";
            shipCheckingPane.processShipErrorMessage(errorMsg);
        });

        // Button to simulate disconnected components
        Button disconnectedButton = new Button("Test Disconnected Components");
        disconnectedButton.setOnAction(e -> {
            String errorMsg = "Ship of player TestUser has wrong components:\n" +
                    "Component at position (-7,-5)\n" +
                    "Component at position (9,7)";
            shipCheckingPane.processShipErrorMessage(errorMsg);
        });

        // Button with multiple error positions
        Button multipleErrorsButton = new Button("Test Multiple Errors");
        multipleErrorsButton.setOnAction(e -> {
            String errorMsg = "Ship of player TestUser has wrong components:\n" +
                    "Component at position (3,5)\n" +
                    "Component at position (7,2)\n" +
                    "Component at position (9,7)\n" +
                    "Component at position (11,3)\n" +
                    "Component at position (4,8)";
            shipCheckingPane.processShipErrorMessage(errorMsg);
        });

        // Button to clear errors
        Button clearButton = new Button("Clear Errors");
        clearButton.setOnAction(e -> shipCheckingPane.clearInvalidCells());

        // Add all buttons to the container
        buttonBox.getChildren().addAll(normalErrorButton, disconnectedButton, multipleErrorsButton, clearButton);

        return buttonBox;
    }

    // Simple mock implementation of GameGUI
    public static class GameGUIMock extends GameGUI {
        private final Map<String, Object> mockModel = new HashMap<>();

        public GameGUIMock() {
            // Initialize mock model with some test data
            initMockModel();
        }

        private void initMockModel() {
            // Mock ship board data
            Map<String, Object> shipBoard = new HashMap<>();
            shipBoard.put("width", 15);
            shipBoard.put("height", 15);
            shipBoard.put("x_offset", 0);
            shipBoard.put("y_offset", 0);

            // Create a mock grid
            List<List<Map<String, Object>>> grid = new ArrayList<>();
            List<List<String>> cellTypes = new ArrayList<>();

            for (int i = 0; i < 15; i++) {
                List<Map<String, Object>> gridRow = new ArrayList<>();
                List<String> typesRow = new ArrayList<>();

                for (int j = 0; j < 15; j++) {
                    // Some sample occupied cells to visualize
                    if ((i == 3 && j == 5) || (i == 7 && j == 2) || (i == 9 && j == 7)) {
                        Map<String, Object> component = new HashMap<>();
                        component.put("type", "ENGINE");
                        gridRow.add(component);
                        typesRow.add("OCCUPIED");
                    } else {
                        gridRow.add(new HashMap<>());
                        typesRow.add("EMPTY");
                    }
                }

                grid.add(gridRow);
                cellTypes.add(typesRow);
            }

            shipBoard.put("grid", grid);
            shipBoard.put("cell_types", cellTypes);

            // Add to mock model
            mockModel.put("your_ship_board", shipBoard);
        }

        @Override
        public Map<String, Object> getLocalModel() {
            return mockModel;
        }

        @Override
        public String getCurrentState() {
            return "SHIPCHECKING";
        }

        // Necessary override to prevent NullPointerException
        @Override
        public void processCommand(String action, Object... params) {
            System.out.println("Mock command processed: " + action);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}