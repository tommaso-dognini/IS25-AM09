package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.View.Components.ShipBoardView;
import it.polimi.ingsw.is25am09.Client.View.MainGamePane.HasShipBoard;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class ShipCheckingPane extends GameStatePane implements HasShipBoard {
    private final ShipBoardView shipBoardView;

    public ShipCheckingPane(GameGUI gameGUI) {
        super(gameGUI);

        // Create title
        Label titleLabel = new Label("Ship Checking Phase");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        // Create ship board view
        shipBoardView = new ShipBoardView(gameGUI);

        // Create instructions label
        Label instructionsLabel = new Label(
                "Check your ship for invalid components. Right-click on a component to remove it if needed.");
        instructionsLabel.setWrapText(true);

        // Create main container
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(20));
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.getChildren().addAll(
                titleLabel,
                instructionsLabel,
                shipBoardView
        );

        setCenter(mainContainer);
    }

    @Override
    public void updateState() {
        updateShipBoard();
    }

    @Override
    public void updateShipBoard() {
        shipBoardView.updateView();
    }
}