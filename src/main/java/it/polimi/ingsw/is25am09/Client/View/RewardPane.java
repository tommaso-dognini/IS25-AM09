package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.Map;

public class RewardPane extends GameStatePane {
    private final Label winnerLabel;
    private final Label rewardLabel;
    private final Button chooseBestShipButton;
    private final ListView<String> playersListView;

    public RewardPane(GameGUI gameGUI) {
        super(gameGUI);

        // Create title
        Label titleLabel = new Label("Reward Phase");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        // Create winner label
        winnerLabel = new Label("Winners: ");
        winnerLabel.setFont(Font.font("System", FontWeight.BOLD, 16));

        // Create reward label
        rewardLabel = new Label("Rewards: ");

        // Create players list
        playersListView = new ListView<>();
        playersListView.setPrefHeight(200);

        // Create button
        chooseBestShipButton = new Button("Choose Best Ship");
        chooseBestShipButton.setOnAction(e -> onChooseBestShip());
        chooseBestShipButton.setPrefWidth(150);

        // Create main container
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(20));
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.getChildren().addAll(
                titleLabel,
                winnerLabel,
                rewardLabel,
                new Label("Select the player with the best ship:"),
                playersListView,
                chooseBestShipButton
        );

        setCenter(mainContainer);

        // Initial update
        updateState();
    }

    @Override
    public void updateState() {
        updateWinners();
        updatePlayers();
        updateRewards();

        // Disable button if it's not the player's turn
        chooseBestShipButton.setDisable(!gameGUI.isCurrentPlayer());
    }

    private void updateWinners() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        Object flightboardPositionsObj = localModel.get("flightboard_positions");

        // Gestisci il caso in cui flightboardPositions sia una Map e non una List
        if (flightboardPositionsObj instanceof Map) {
            Map<String, Object> positions = (Map<String, Object>) flightboardPositionsObj;
            if (positions.isEmpty()) {
                winnerLabel.setText("Winners: Not determined yet");
            } else {
                winnerLabel.setText("Winners: " + positions.toString());
            }
        } else if (flightboardPositionsObj instanceof List) {
            List<String> positions = (List<String>) flightboardPositionsObj;
            if (positions.isEmpty()) {
                winnerLabel.setText("Winners: Not determined yet");
            } else {
                winnerLabel.setText("Winners: " + positions.toString());
            }
        } else {
            // Gestisci il caso in cui flightboardPositions sia null o di un tipo inaspettato
            winnerLabel.setText("Winners: Not determined yet");
        }
    }

    private void updatePlayers() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        Object playersObj = localModel.get("players");

        playersListView.getItems().clear();

        if (playersObj instanceof List) {
            List<?> players = (List<?>) playersObj;

            for (Object player : players) {
                if (player instanceof String) {
                    playersListView.getItems().add((String) player);
                }
            }
        }
    }

    private void updateRewards() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        Object rewardForWinners = localModel.get("reward_for_winners");
        Object rewardForBestShip = localModel.get("reward_for_best_ship");

        StringBuilder rewardText = new StringBuilder("Rewards:\n");

        if (rewardForWinners != null) {
            rewardText.append("- Winners: ").append(rewardForWinners).append("\n");
        } else {
            rewardText.append("- Winners: Not determined yet\n");
        }

        if (rewardForBestShip != null) {
            rewardText.append("- Best Ship: ").append(rewardForBestShip).append("\n");
        } else {
            rewardText.append("- Best Ship: Not determined yet\n");
        }

        rewardLabel.setText(rewardText.toString());
    }

    private void onChooseBestShip() {
        String selectedPlayer = playersListView.getSelectionModel().getSelectedItem();

        if (selectedPlayer == null || selectedPlayer.isEmpty()) {
            gameGUI.showError("Please select a player");
            return;
        }

        gameGUI.processCommand("chooseBestShip", selectedPlayer);
    }

    @Override
    public void handleModelUpdate(String key, Object value) {
        if ("players".equals(key) || "flightboard_positions".equals(key) ||
                "reward_for_winners".equals(key) || "reward_for_best_ship".equals(key)) {
            updateState();
        }
    }
}