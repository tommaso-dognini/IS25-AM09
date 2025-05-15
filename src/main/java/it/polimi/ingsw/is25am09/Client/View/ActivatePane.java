package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.View.Components.ShipBoardView;
import it.polimi.ingsw.is25am09.Client.View.MainGamePane.HasShipBoard;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class ActivatePane extends GameStatePane implements HasShipBoard {
    private final ShipBoardView shipBoardView;
    private final Label instructionLabel;
    private final VBox actionsBox;

    public ActivatePane(GameGUI gameGUI) {
        super(gameGUI);

        // Create title
        Label titleLabel = new Label("Activate Components");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        // Create instruction label
        instructionLabel = new Label("Activate your engines and cannons");

        // Create ship board view
        shipBoardView = new ShipBoardView(gameGUI);

        // Create actions container
        actionsBox = new VBox(10);
        actionsBox.setPadding(new Insets(10));
        actionsBox.setBorder(new Border(new BorderStroke(
                javafx.scene.paint.Color.LIGHTGRAY,
                BorderStrokeStyle.SOLID,
                new CornerRadii(5),
                BorderWidths.DEFAULT)));

        ScrollPane actionsScroll = new ScrollPane(actionsBox);
        actionsScroll.setFitToWidth(true);
        actionsScroll.setPrefHeight(200);

        // Create main layout
        BorderPane mainLayout = new BorderPane();

        // Create top section with instructions
        VBox topSection = new VBox(10);
        topSection.setPadding(new Insets(10));
        topSection.getChildren().addAll(titleLabel, instructionLabel);
        mainLayout.setTop(topSection);

        // Create center section with ship board
        mainLayout.setCenter(shipBoardView);

        // Create bottom section with actions
        VBox bottomSection = new VBox(10);
        bottomSection.setPadding(new Insets(10));
        bottomSection.getChildren().addAll(new Label("Available Actions:"), actionsScroll);
        mainLayout.setBottom(bottomSection);

        setCenter(mainLayout);

        // Initial update
        updateState();
    }

    @Override
    public void updateState() {
        updateShipBoard();
        updateInstructions();
        updateActions();
    }

    @Override
    public void updateShipBoard() {
        shipBoardView.updateView();
    }

    private void updateInstructions() {
        int internalState = gameGUI.getInternalState();

        if (internalState == -5) {
            instructionLabel.setText("You need to remove a battery. Click on an energy holder component on your ship.");
        } else if (internalState == 0) {
            instructionLabel.setText("Activate your engines. You can accept or decline engine power for each engine.");
        } else if (internalState == 1) {
            instructionLabel.setText("Activate your cannons. You can accept or decline fire power for each cannon.");
        } else {
            instructionLabel.setText("Activate your components (current internal state: " + internalState + ")");
        }
    }

    private void updateActions() {
        actionsBox.getChildren().clear();

        // If it's not the player's turn, show a message
        if (!gameGUI.isCurrentPlayer()) {
            Label waitLabel = new Label("Waiting for " + gameGUI.getCurrentPlayer() + " to make a move...");
            actionsBox.getChildren().add(waitLabel);
            return;
        }

        int internalState = gameGUI.getInternalState();

        // Special case for battery removal state
        if (internalState == -5) {
            Label batteryLabel = new Label("You need to remove a battery. Click on an energy holder on your ship.");
            actionsBox.getChildren().add(batteryLabel);
            return;
        }

        if (internalState == 0) {
            // Engine activation
            Button acceptButton = new Button("Accept Engine Power");
            acceptButton.setOnAction(e -> showCoordinateDialog("Accept Engine Power", "acceptEnginePower"));

            Button declineButton = new Button("Decline Engine Power");
            declineButton.setOnAction(e -> showCoordinateDialog("Decline Engine Power", "declineEnginePower"));

            actionsBox.getChildren().addAll(
                    new Label("Engine Activation:"),
                    new HBox(10, acceptButton, declineButton)
            );
        } else if (internalState == 1) {
            // Cannon activation
            Button acceptButton = new Button("Accept Fire Power");
            acceptButton.setOnAction(e -> showCoordinateDialog("Accept Fire Power", "acceptFirePower"));

            Button declineButton = new Button("Decline Fire Power");
            declineButton.setOnAction(e -> showCoordinateDialog("Decline Fire Power", "declineFirePower"));

            actionsBox.getChildren().addAll(
                    new Label("Cannon Activation:"),
                    new HBox(10, acceptButton, declineButton)
            );
        } else {
            Label noActionsLabel = new Label("No actions available for this state.");
            actionsBox.getChildren().add(noActionsLabel);
        }
    }

    private void showCoordinateDialog(String title, String command) {
        Dialog<javafx.util.Pair<Integer, Integer>> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText("Enter coordinates");

        ButtonType okButton = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField xField = new TextField();
        TextField yField = new TextField();

        grid.add(new Label("X:"), 0, 0);
        grid.add(xField, 1, 0);
        grid.add(new Label("Y:"), 0, 1);
        grid.add(yField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButton) {
                try {
                    int x = Integer.parseInt(xField.getText());
                    int y = Integer.parseInt(yField.getText());
                    return new javafx.util.Pair<>(x, y);
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(pair -> {
            gameGUI.processCommand(command, pair.getKey(), pair.getValue());
        });
    }

    @Override
    public void handleModelUpdate(String key, Object value) {
        if ("your_ship_board".equals(key)) {
            updateShipBoard();
        }
    }
}