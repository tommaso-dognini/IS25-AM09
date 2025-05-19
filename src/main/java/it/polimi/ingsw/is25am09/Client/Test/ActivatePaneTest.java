package it.polimi.ingsw.is25am09.Client.Test;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.View.ActivatePane;
import it.polimi.ingsw.is25am09.Client.View.MainGamePane;
import it.polimi.ingsw.is25am09.Client.StatusPanel;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Test class for ActivatePane.
 * Simulates a real game environment with StatusBar and fake data.
 */
public class ActivatePaneTest extends Application {

    private TestGameGUI mockGameGUI;
    private ActivatePane activatePane;
    private StatusPanel statusPanel;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Galaxy Trucker - Activate Pane Test");

        // Create a mock GameGUI with fake data
        mockGameGUI = createMockGameGUI();

        // Create the main layout
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Create status panel with fixed height
        statusPanel = new StatusPanel(mockGameGUI);
        root.setTop(statusPanel);

        // Create ActivatePane
        activatePane = new ActivatePane(mockGameGUI);

        // Create test control panel
        VBox controlPanel = createControlPanel();

        // Layout with activate pane and controls
        BorderPane centerContent = new BorderPane();
        centerContent.setCenter(activatePane);
        centerContent.setBottom(controlPanel);

        root.setCenter(centerContent);

        // Create scene
        Scene scene = new Scene(root, 1200, 900);
        String cssPath = getClass().getResource("/styles/main.css").toExternalForm();
        if (cssPath != null) {
            scene.getStylesheets().add(cssPath);
        }

        primaryStage.setScene(scene);
        primaryStage.show();

        // Update the state after GUI is initialized
        activatePane.updateState();
        statusPanel.updateStatus();
    }

    /**
     * Creates a panel with buttons to simulate different game states and messages
     */
    private VBox createControlPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-border-color: #7B1FA2; -fx-border-width: 2;");

        HBox row1 = new HBox(10);
        HBox row2 = new HBox(10);

        // Create test buttons
        Button activateEnginesBtn = createButton("Activate Engines (State 0)", () -> {
            mockGameGUI.testSetInternalState(0);
            activatePane.updateState();
            statusPanel.updateStatus();
        });

        Button activateCannonsBtn = createButton("Activate Cannons (State 1)", () -> {
            mockGameGUI.testSetInternalState(1);
            activatePane.updateState();
            statusPanel.updateStatus();
        });

        Button batteryRemoveBtn = createButton("Battery Removal (State -5)", () -> {
            mockGameGUI.testSetInternalState(-5);
            activatePane.updateState();
            statusPanel.updateStatus();
        });

        Button addEngineBtn = createButton("Add Double Engine", () -> {
            activatePane.processActivationMessage("Found double engine at coordinates: 2, 3");
            activatePane.updateState();
        });

        Button addCannonBtn = createButton("Add Double Cannon", () -> {
            activatePane.processActivationMessage("Found double cannon at coordinates: 4, 2");
            activatePane.updateState();
        });

        Button setEnginePowerBtn = createButton("Set Engine Power: 2", () -> {
            activatePane.processActivationMessage("Actual engine power: 2");
            activatePane.updateState();
        });

        Button setFirePowerBtn = createButton("Set Fire Power: 3", () -> {
            activatePane.processActivationMessage("Actual fire power: 3");
            activatePane.updateState();
        });

        Button togglePlayerBtn = createButton("Toggle Current Player", () -> {
            mockGameGUI.testToggleCurrentPlayer();
            activatePane.updateState();
            statusPanel.updateStatus();
        });

        // Arrange buttons
        row1.getChildren().addAll(activateEnginesBtn, activateCannonsBtn, batteryRemoveBtn, togglePlayerBtn);
        row2.getChildren().addAll(addEngineBtn, addCannonBtn, setEnginePowerBtn, setFirePowerBtn);

        panel.getChildren().addAll(row1, row2);
        return panel;
    }

    private Button createButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setOnAction(e -> action.run());
        button.setStyle("-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                "-fx-background-radius: 5; " +
                "-fx-border-color: #81C784; " +
                "-fx-border-width: 1; " +
                "-fx-border-radius: 5; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold;");
        return button;
    }

    /**
     * Creates a mock GameGUI with fake game data for testing
     */
    private TestGameGUI createMockGameGUI() {
        // Create a special test version of GameGUI
        return new TestGameGUI();
    }

    /**
     * Extension of GameGUI for testing with fake data
     */
    private class TestGameGUI extends GameGUI {
        private final Map<String, Object> fakeModel = new HashMap<>();
        private int testInternalState = 0;
        private String testCurrentPlayer = "TestPlayer";
        private boolean isCurrentPlayerActive = true;

        public TestGameGUI() {
            super();
            initializeFakeData();
        }

        private void initializeFakeData() {
            // Create a fake ship board
            Map<String, Object> shipBoard = new HashMap<>();
            shipBoard.put("width", 5);
            shipBoard.put("height", 5);
            shipBoard.put("x_offset", 0);
            shipBoard.put("y_offset", 0);
            shipBoard.put("total_battery", 3);

            // Create grid and cell types
            List<List<Map<String, Object>>> grid = createFakeGrid();
            List<List<String>> cellTypes = createFakeCellTypes();

            shipBoard.put("grid", grid);
            shipBoard.put("cell_types", cellTypes);

            // Add to model
            fakeModel.put("your_ship_board", shipBoard);

            // Add players
            List<String> players = new ArrayList<>();
            players.add("TestPlayer");
            players.add("Opponent1");
            players.add("Opponent2");
            fakeModel.put("players", players);

            // Add positions
            Map<String, Integer> positions = new HashMap<>();
            positions.put("TestPlayer", 1);
            positions.put("Opponent1", 2);
            positions.put("Opponent2", 3);
            fakeModel.put("flightboard_positions", positions);
        }

        private List<List<Map<String, Object>>> createFakeGrid() {
            List<List<Map<String, Object>>> grid = new ArrayList<>();

            for (int i = 0; i < 5; i++) {
                List<Map<String, Object>> row = new ArrayList<>();
                for (int j = 0; j < 5; j++) {
                    // By default, empty cell
                    Map<String, Object> cell = new HashMap<>();

                    // Add some components for testing
                    if (i == 2 && j == 3) {
                        // Double engine
                        cell.put("type", "ENGINE");
                        cell.put("pointing", "NORTH");
                        cell.put("is_double", true);
                    } else if (i == 4 && j == 2) {
                        // Double cannon
                        cell.put("type", "CANNON");
                        cell.put("pointing", "EAST");
                        cell.put("is_double", true);
                    } else if (i == 1 && j == 1) {
                        // Energy holder
                        cell.put("type", "ENERGY_HOLDER");
                        cell.put("current_batteries", 2);
                        cell.put("max_batteries", 3);
                    }

                    row.add(cell);
                }
                grid.add(row);
            }

            return grid;
        }

        private List<List<String>> createFakeCellTypes() {
            List<List<String>> cellTypes = new ArrayList<>();

            for (int i = 0; i < 5; i++) {
                List<String> row = new ArrayList<>();
                for (int j = 0; j < 5; j++) {
                    // Set occupied cells where we have components
                    if ((i == 2 && j == 3) || (i == 4 && j == 2) || (i == 1 && j == 1)) {
                        row.add("OCCUPIED");
                    } else {
                        row.add("EMPTY");
                    }
                }
                cellTypes.add(row);
            }

            return cellTypes;
        }

        @Override
        public Map<String, Object> getLocalModel() {
            return fakeModel;
        }

        @Override
        public int getInternalState() {
            return testInternalState;
        }

        @Override
        public String getCurrentState() {
            return "ACTIVATE";
        }

        @Override
        public String getCurrentPlayer() {
            return testCurrentPlayer;
        }

        @Override
        public String getCurrentCard() {
            return "OpenSpace";
        }

        @Override
        public String getCurrentCardImage() {
            return "/images/cards/openspace.png";
        }

        @Override
        public boolean isCurrentPlayer() {
            return isCurrentPlayerActive;
        }

        @Override
        public String getPlayerName() {
            return "TestPlayer";
        }

        @Override
        public void processCommand(String action, Object... params) {
            System.out.println("Command: " + action);
            if (params != null && params.length > 0) {
                System.out.print("Params: ");
                for (Object param : params) {
                    System.out.print(param + " ");
                }
                System.out.println();
            }
        }

        @Override
        public void showError(String errorMessage) {
            System.err.println("ERROR: " + errorMessage);
        }

        // Test helper methods
        public void testSetInternalState(int state) {
            this.testInternalState = state;
        }

        public void testToggleCurrentPlayer() {
            this.isCurrentPlayerActive = !this.isCurrentPlayerActive;
            if (!this.isCurrentPlayerActive) {
                this.testCurrentPlayer = "Opponent1";
            } else {
                this.testCurrentPlayer = "TestPlayer";
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}