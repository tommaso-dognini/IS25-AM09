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

public class DrawingPane extends GameStatePane {
    private final Button drawCardButton;

    public DrawingPane(GameGUI gameGUI) {
        super(gameGUI);

        // Create title
        Label titleLabel = new Label("Drawing Phase");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        // Create instructions
        Label instructionsLabel = new Label(
                "It's time to draw your first card! Click the button when you're ready.");
        instructionsLabel.setWrapText(true);

        // Create draw button
        drawCardButton = new Button("Draw First Card");
        drawCardButton.setOnAction(e -> onDrawCard());
        drawCardButton.setPrefWidth(150);

        // Create main container
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(20));
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.getChildren().addAll(
                titleLabel,
                instructionsLabel,
                drawCardButton
        );

        setCenter(mainContainer);

        // Disable button if it's not the player's turn
        drawCardButton.setDisable(!gameGUI.isCurrentPlayer());
    }

    @Override
    public void updateState() {
        // Update button state based on current player
        drawCardButton.setDisable(!gameGUI.isCurrentPlayer());
    }

    private void onDrawCard() {
        gameGUI.processCommand("getFirstCard");
    }
}