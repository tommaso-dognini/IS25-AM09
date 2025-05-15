package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.Map;

public class WaitingPane extends GameStatePane {
    private final ListView<String> playerList;
    private final Button startGameButton;

    public WaitingPane(GameGUI gameGUI) {
        super(gameGUI);

        // Create title
        Label titleLabel = new Label("Galaxy Trucker - Waiting for Players");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        // Create player list
        playerList = new ListView<>();
        playerList.setPrefHeight(300);

        // Create start game button
        startGameButton = new Button("Start Game");
        startGameButton.setOnAction(e -> onStartGame());
        startGameButton.setPrefWidth(150);
        // Initially disable the button until there are enough players
        startGameButton.setDisable(true);

        // Create main container
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(20));
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.getChildren().addAll(
                titleLabel,
                new Label("Current Players:"),
                playerList,
                startGameButton
        );

        setCenter(mainContainer);

        // Initial update
        updatePlayers();
    }

    @Override
    public void updateState() {
        updatePlayers();
    }

    public void updatePlayers() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        List<String> players = (List<String>) localModel.get("players");

        playerList.getItems().clear();

        if (players != null && !players.isEmpty()) {
            playerList.getItems().addAll(players);

            // Enable the start game button only if there are at least 2 players
            startGameButton.setDisable(players.size() < 2);
        } else {
            startGameButton.setDisable(true);
        }
    }

    private void onStartGame() {
        gameGUI.processCommand("startGame");
    }

    @Override
    public void handleModelUpdate(String key, Object value) {
        if ("players".equals(key)) {
            updatePlayers();
        }
    }
}