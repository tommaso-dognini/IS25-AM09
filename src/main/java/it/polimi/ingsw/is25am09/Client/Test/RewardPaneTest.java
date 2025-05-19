package it.polimi.ingsw.is25am09.Client.Test;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.View.RewardPane;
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
 * Test class for RewardPane.
 * Simulates a real game environment with StatusBar and fake data.
 */
public class RewardPaneTest extends Application {

    private TestGameGUI mockGameGUI;
    private RewardPane rewardPane;
    private StatusPanel statusPanel;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Galaxy Trucker - Reward Pane Test");

        // Create a mock GameGUI with fake data
        mockGameGUI = createMockGameGUI();

        // Create the main layout
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Create status panel
        statusPanel = new StatusPanel(mockGameGUI);
        root.setTop(statusPanel);

        // Create RewardPane
        rewardPane = new RewardPane(mockGameGUI);

        // Create test control panel
        VBox controlPanel = createControlPanel();

        // Layout with reward pane and controls
        BorderPane centerContent = new BorderPane();
        centerContent.setCenter(rewardPane);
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
        rewardPane.updateState();
        statusPanel.updateStatus();
    }

    /**
     * Creates a panel with buttons to simulate different game states and messages
     */
    private VBox createControlPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(0));
        panel.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-border-color: #7B1FA2; -fx-border-width: 2;");

        HBox row1 = new HBox(10);
        HBox row2 = new HBox(10);

        // Create test buttons
        Button togglePlayerBtn = createButton("Toggle Current Player", () -> {
            mockGameGUI.testToggleCurrentPlayer();
            rewardPane.updateState();
            statusPanel.updateStatus();
        });

        Button updateWinnersBtn = createButton("Update Race Winners", () -> {
            mockGameGUI.testUpdateWinners();
            rewardPane.updateState();
        });

        Button updateRewardsBtn = createButton("Update Rewards", () -> {
            mockGameGUI.testUpdateRewards();
            rewardPane.updateState();
        });

        Button addPlayerBtn = createButton("Add Extra Player", () -> {
            mockGameGUI.testAddPlayer();
            rewardPane.updateState();
        });

        Button clearWinnersBtn = createButton("Clear Winners", () -> {
            mockGameGUI.testClearWinners();
            rewardPane.updateState();
        });

        Button chooseBestShipBtn = createButton("Simulate Choose Best Ship", () -> {
            mockGameGUI.testChooseBestShip();
        });

        // Arrange buttons
        row1.getChildren().addAll(togglePlayerBtn, updateWinnersBtn, updateRewardsBtn);
        row2.getChildren().addAll(addPlayerBtn, clearWinnersBtn, chooseBestShipBtn);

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
        private String testCurrentPlayer = "TestPlayer";
        private boolean isCurrentPlayerActive = true;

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
            fakeModel.put("players", players);

            // Add positions (race winners)
            Map<String, Integer> positions = new HashMap<>();
            positions.put("TestPlayer", 1);
            positions.put("Opponent1", 2);
            positions.put("Opponent2", 3);
            fakeModel.put("flightboard_positions", positions);

            // Add rewards
            fakeModel.put("reward_for_winners", 10);
            fakeModel.put("reward_for_best_ship", 5);
        }

        @Override
        public Map<String, Object> getLocalModel() {
            return fakeModel;
        }

        @Override
        public String getCurrentState() {
            return "REWARD";
        }

        @Override
        public String getCurrentPlayer() {
            return testCurrentPlayer;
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
        public void testToggleCurrentPlayer() {
            this.isCurrentPlayerActive = !this.isCurrentPlayerActive;
            if (!this.isCurrentPlayerActive) {
                this.testCurrentPlayer = "Opponent1";
            } else {
                this.testCurrentPlayer = "TestPlayer";
            }
        }

        public void testUpdateWinners() {
            Map<String, Integer> positions = new HashMap<>();
            positions.put("TestPlayer", 3); // Change position
            positions.put("Opponent1", 1);
            positions.put("Opponent2", 2);
            fakeModel.put("flightboard_positions", positions);
        }

        public void testUpdateRewards() {
            fakeModel.put("reward_for_winners", 20); // Update values
            fakeModel.put("reward_for_best_ship", 10);
        }

        public void testAddPlayer() {
            List<String> players = (List<String>) fakeModel.get("players");
            players.add("Opponent" + (players.size()));
            fakeModel.put("players", players);
        }

        public void testClearWinners() {
            fakeModel.put("flightboard_positions", new HashMap<String, Integer>());
        }

        public void testChooseBestShip() {
            processCommand("chooseBestShip", "Opponent1");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}