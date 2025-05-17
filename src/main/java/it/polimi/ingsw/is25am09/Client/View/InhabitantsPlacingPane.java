package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.View.Components.ShipBoardView;
import it.polimi.ingsw.is25am09.Client.View.MainGamePane.HasShipBoard;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class InhabitantsPlacingPane extends GameStatePane implements HasShipBoard {
    private final ShipBoardView shipBoardView;
    private final Button finishButton;
    private final Label resourcesLabel;

    public InhabitantsPlacingPane(GameGUI gameGUI) {
        super(gameGUI);

        // Create title
        Label titleLabel = new Label("Place Inhabitants");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        // Create ship board view
        shipBoardView = new ShipBoardView(gameGUI);

        // Create resources label
        resourcesLabel = new Label("Available Inhabitants:");

        // Create instructions
        Label instructionsLabel = new Label(
                "Place your crew members and aliens in cabins. Right-click on a cabin to place inhabitants.");
        instructionsLabel.setWrapText(true);

        // Create finish button
        finishButton = new Button("Finish Placing Inhabitants");
        finishButton.setOnAction(e -> onFinish());
        finishButton.setPrefWidth(200);

        // Create main container
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(20));
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.getChildren().addAll(
                titleLabel,
                instructionsLabel,
                resourcesLabel,
                shipBoardView,
                finishButton
        );

        setCenter(mainContainer);

        // Initial update
        updateState();
    }

    @Override
    public void updateState() {
        updateShipBoard();
        updateResources();
    }

    @Override
    public void updateShipBoard() {
        shipBoardView.updateView();
    }

    private void updateResources() {
        // Update available inhabitants count (if this information is in the model)
        resourcesLabel.setText("Available Inhabitants: Humans (unlimited), Purple Aliens, Brown Aliens");
    }

    private void onFinish() {
        gameGUI.processCommand("finishPlacingInhabitants");
    }

    @Override
    public void handleModelUpdate(String key, Object value) {
        if ("your_ship_board".equals(key)) {
            updateShipBoard();
        }
    }
}