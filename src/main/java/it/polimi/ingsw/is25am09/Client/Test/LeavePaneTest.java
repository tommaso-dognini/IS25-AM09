package it.polimi.ingsw.is25am09.Client.Test;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.View.LeavePane;
import it.polimi.ingsw.is25am09.Client.StatusPanel;
import javafx.application.Application;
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
 * Test class for LeavePane.
 * Simulates a real game environment with StatusBar and fake data.
 */
public class LeavePaneTest extends Application {

    private TestGameGUI mockGameGUI;
    private LeavePane leavePane;
    private StatusPanel statusPanel;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Galaxy Trucker - Leave Pane Test");

        // Create a mock GameGUI with fake data
        mockGameGUI = createMockGameGUI();

        // Create the main layout
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Create status panel
        statusPanel = new StatusPanel(mockGameGUI);
        root.setTop(statusPanel);

        // Create LeavePane
        leavePane = new LeavePane(mockGameGUI);

        // Create test control panel
        VBox controlPanel = createControlPanel();

        // Layout with leave pane and controls
        BorderPane centerContent = new BorderPane();
        centerContent.setCenter(leavePane);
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
        leavePane.updateState();
        statusPanel.updateStatus();
    }

    /**
     * Creates a panel with buttons to simulate different game states and scenarios
     */
    private VBox createControlPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-border-color: #7B1FA2; -fx-border-width: 2;");

        HBox row1 = new HBox(10);
        HBox row2 = new HBox(10);

        // Create test buttons
        Button togglePlayerBtn = createButton("Toggle Current Player", () -> {
            mockGameGUI.testToggleCurrentPlayer();
            leavePane.updateState();
            statusPanel.updateStatus();
        });

        Button simulateContinueBtn = createButton("Simulate Continue Game", () -> {
            System.out.println("=== Simulating Continue Game Action ===");
            mockGameGUI.processCommand("continueGame");
        });

        Button simulateLeaveBtn = createButton("Simulate Leave Game", () -> {
            System.out.println("=== Simulating Leave Game Action ===");
            mockGameGUI.processCommand("leaveGame");
        });

        Button changeCurrentPlayerBtn = createButton("Change Current Player", () -> {
            mockGameGUI.testChangeCurrentPlayer();
            leavePane.updateState();
            statusPanel.updateStatus();
        });

        Button enableAllPlayersBtn = createButton("Enable All Players", () -> {
            mockGameGUI.testEnableAllPlayers();
            leavePane.updateState();
            statusPanel.updateStatus();
        });

        Button disableCurrentBtn = createButton("Disable Current Player", () -> {
            mockGameGUI.testDisableCurrentPlayer();
            leavePane.updateState();
            statusPanel.updateStatus();
        });

        Button showGameStateBtn = createButton("Show Game State", () -> {
            mockGameGUI.testShowGameState();
        });

        Button resetTestBtn = createButton("Reset Test State", () -> {
            mockGameGUI.testResetState();
            leavePane.updateState();
            statusPanel.updateStatus();
        });

        // Arrange buttons
        row1.getChildren().addAll(togglePlayerBtn, simulateContinueBtn, simulateLeaveBtn, changeCurrentPlayerBtn);
        row2.getChildren().addAll(enableAllPlayersBtn, disableCurrentBtn, showGameStateBtn, resetTestBtn);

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
        return new TestGameGUI();
    }

    /**
     * Extension of GameGUI for testing with fake data
     */
    private class TestGameGUI extends GameGUI {
        private final Map<String, Object> fakeModel = new HashMap<>();
        private String testCurrentPlayer = "TestPlayer";
        private boolean isCurrentPlayerActive = true;
        private int commandCallCount = 0;

        public TestGameGUI() {
            super();
            initializeFakeData();
        }

        private void initializeFakeData() {
            // Add players
            List<String> players = new ArrayList<>();
            players.add("TestPlayer");
            players.add("Opponent1");
            players.add("Opponent2");
            players.add("Opponent3");
            fakeModel.put("players", players);

            // Add flight positions
            Map<String, Integer> positions = new HashMap<>();
            positions.put("TestPlayer", 2);
            positions.put("Opponent1", 1);
            positions.put("Opponent2", 3);
            positions.put("Opponent3", 4);
            fakeModel.put("flightboard_positions", positions);

            // Add some game state data
            fakeModel.put("your_cosmic_credits", 15);
            fakeModel.put("num_cosmic_credits", 15);
        }

        @Override
        public Map<String, Object> getLocalModel() {
            return fakeModel;
        }

        @Override
        public String getCurrentState() {
            return "LEAVE";
        }

        @Override
        public String getCurrentPlayer() {
            return testCurrentPlayer;
        }

        @Override
        public String getCurrentCard() {
            return ""; // No specific card for leave state
        }

        @Override
        public String getCurrentCardImage() {
            return "";
        }

        @Override
        public int getInternalState() {
            return 0; // Default internal state for leave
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
            commandCallCount++;
            System.out.println("=== COMMAND #" + commandCallCount + " ===");
            System.out.println("Action: " + action);

            if (params != null && params.length > 0) {
                System.out.print("Parameters: ");
                for (Object param : params) {
                    System.out.print(param + " ");
                }
                System.out.println();
            }

            // Simulate command processing
            switch (action.toLowerCase()) {
                case "continuegame":
                    System.out.println("✅ Continue Game command processed successfully!");
                    System.out.println("→ Player " + getPlayerName() + " chooses to continue the mission");
                    break;
                case "leavegame":
                    System.out.println("⚠️ Leave Game command processed!");
                    System.out.println("→ Player " + getPlayerName() + " is returning to base");
                    System.out.println("→ Mission will end for this player");
                    break;
                default:
                    System.out.println("❓ Unknown command: " + action);
                    break;
            }
            System.out.println("==================");
        }

        @Override
        public void showError(String errorMessage) {
            System.err.println("ERROR: " + errorMessage);
        }

        // Test helper methods
        public void testToggleCurrentPlayer() {
            this.isCurrentPlayerActive = !this.isCurrentPlayerActive;
            System.out.println("Current player active: " + this.isCurrentPlayerActive);
        }

        public void testChangeCurrentPlayer() {
            List<String> players = (List<String>) fakeModel.get("players");
            int currentIndex = players.indexOf(testCurrentPlayer);
            int nextIndex = (currentIndex + 1) % players.size();
            this.testCurrentPlayer = players.get(nextIndex);
            this.isCurrentPlayerActive = this.testCurrentPlayer.equals("TestPlayer");
            System.out.println("Current player changed to: " + this.testCurrentPlayer);
            System.out.println("Is current player active: " + this.isCurrentPlayerActive);
        }

        public void testEnableAllPlayers() {
            this.isCurrentPlayerActive = true;
            this.testCurrentPlayer = "TestPlayer";
            System.out.println("All players enabled, current player: " + this.testCurrentPlayer);
        }

        public void testDisableCurrentPlayer() {
            this.isCurrentPlayerActive = false;
            System.out.println("Current player disabled");
        }

        public void testShowGameState() {
            System.out.println("=== CURRENT GAME STATE ===");
            System.out.println("State: " + getCurrentState());
            System.out.println("Current Player: " + getCurrentPlayer());
            System.out.println("Is Current Player Active: " + isCurrentPlayer());
            System.out.println("Player Name: " + getPlayerName());
            System.out.println("Players: " + fakeModel.get("players"));
            System.out.println("Flight Positions: " + fakeModel.get("flightboard_positions"));
            System.out.println("Cosmic Credits: " + fakeModel.get("your_cosmic_credits"));
            System.out.println("Commands Called: " + commandCallCount);
            System.out.println("========================");
        }

        public void testResetState() {
            this.testCurrentPlayer = "TestPlayer";
            this.isCurrentPlayerActive = true;
            this.commandCallCount = 0;
            System.out.println("Test state reset to initial values");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}