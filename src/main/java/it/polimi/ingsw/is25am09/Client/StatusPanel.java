package it.polimi.ingsw.is25am09.Client;

import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.Map;

public class StatusPanel extends BorderPane {
    private final GameGUI gameGUI;
    private final Label stateLabel;
    private final Label playerLabel;
    private final Label cardLabel;
    private final Label turnLabel;
    private final Label positionsLabel;
    private final Label notificationLabel;
    private FadeTransition notificationFade;

    public StatusPanel(GameGUI gameGUI) {
        this.gameGUI = gameGUI;

        setPadding(new Insets(10));

        // Game state info panel
        GridPane infoPane = new GridPane();
        infoPane.setHgap(20);
        infoPane.setVgap(5);
        infoPane.setPadding(new Insets(5));

        stateLabel = new Label("State: " + gameGUI.getCurrentState());
        playerLabel = new Label("Current Player: " + gameGUI.getCurrentPlayer());
        cardLabel = new Label("Current Card: " + gameGUI.getCurrentCard());
        turnLabel = new Label("Your Turn: " + (gameGUI.isCurrentPlayer() ? "YES" : "NO"));
        positionsLabel = new Label("Positions: ");

        infoPane.add(stateLabel, 0, 0);
        infoPane.add(playerLabel, 1, 0);
        infoPane.add(cardLabel, 2, 0);
        infoPane.add(turnLabel, 3, 0);
        infoPane.add(positionsLabel, 0, 1, 4, 1);

        // Notification panel
        HBox notificationPane = new HBox();
        notificationPane.setAlignment(Pos.CENTER);
        notificationPane.setPadding(new Insets(5));

        notificationLabel = new Label(" ");
        notificationLabel.setTextFill(javafx.scene.paint.Color.BLUE);
        notificationPane.getChildren().add(notificationLabel);

        // Setup fade transition for notifications
        notificationFade = new FadeTransition(Duration.seconds(5), notificationLabel);
        notificationFade.setFromValue(1.0);
        notificationFade.setToValue(0.0);

        // Add components to the main panel
        setTop(infoPane);
        setBottom(notificationPane);

        updateStatus();
    }

    public void updateStatus() {
        stateLabel.setText("State: " + gameGUI.getCurrentState());
        playerLabel.setText("Current Player: " + gameGUI.getCurrentPlayer());
        cardLabel.setText("Current Card: " + gameGUI.getCurrentCard());

        boolean isYourTurn = gameGUI.isCurrentPlayer();
        turnLabel.setText("Your Turn: " + (isYourTurn ? "YES" : "NO"));

        if (isYourTurn) {
            turnLabel.setTextFill(Color.GREEN);
            turnLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        } else {
            turnLabel.setTextFill(Color.BLACK);
            turnLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        }
    }

    public void updatePositions() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        Object positionsObj = localModel.get("flightboard_positions");

        if (positionsObj instanceof Map) {
            Map<String, Integer> positions = (Map<String, Integer>) positionsObj;
            StringBuilder builder = new StringBuilder("Positions: ");

            for (Map.Entry<String, Integer> entry : positions.entrySet()) {
                builder.append(entry.getKey())
                        .append("=")
                        .append(entry.getValue())
                        .append(" ");
            }

            positionsLabel.setText(builder.toString());
        } else {
            positionsLabel.setText("Positions: N/A");
        }
    }

    public void showNotification(String message) {
        // Stop any ongoing fade
        if (notificationFade.getStatus() == FadeTransition.Status.RUNNING) {
            notificationFade.stop();
        }

        // Set text and make visible
        notificationLabel.setText(message);
        notificationLabel.setOpacity(1.0);

        // Start fade after delay
        notificationFade.playFromStart();
    }
}