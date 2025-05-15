package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class CheckTurnPane extends GameStatePane {
    private final Button checkTurnButton;

    public CheckTurnPane(GameGUI gameGUI) {
        super(gameGUI);

        // Create title
        Label titleLabel = new Label("Check Turn");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        // Create instructions
        Label instructionsLabel = new Label(
                "Check your turn to continue with the game.");
        instructionsLabel.setWrapText(true);

        // Create button
        checkTurnButton = new Button("Check Turn");
        checkTurnButton.setOnAction(e -> onCheckTurn());
        checkTurnButton.setPrefWidth(150);

        // Create main container
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(20));
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.getChildren().addAll(
                titleLabel,
                instructionsLabel,
                checkTurnButton
        );

        setCenter(mainContainer);

        // Disable button if it's not the player's turn
        checkTurnButton.setDisable(!gameGUI.isCurrentPlayer());
    }

    @Override
    public void updateState() {
        // Update button state based on current player
        checkTurnButton.setDisable(!gameGUI.isCurrentPlayer());
    }

    private void onCheckTurn() {
        gameGUI.processCommand("checkTurn");
    }
}