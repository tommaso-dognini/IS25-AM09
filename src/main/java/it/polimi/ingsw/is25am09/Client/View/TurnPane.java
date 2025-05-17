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

import java.util.Map;

public class TurnPane extends GameStatePane implements HasShipBoard {
    private final ShipBoardView shipBoardView;
    private final Label cardLabel;
    private final Label cardDescriptionLabel;
    private final VBox actionsBox;

    public TurnPane(GameGUI gameGUI) {
        super(gameGUI);

        // Create title
        Label titleLabel = new Label("Turn Phase");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        // Create card info
        cardLabel = new Label("Current Card: ");
        cardLabel.setFont(Font.font("System", FontWeight.BOLD, 16));

        cardDescriptionLabel = new Label("Card description will appear here");
        cardDescriptionLabel.setWrapText(true);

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

        // Create top section with card info
        VBox topSection = new VBox(10);
        topSection.setPadding(new Insets(10));
        topSection.getChildren().addAll(titleLabel, cardLabel, cardDescriptionLabel);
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
        updateCardInfo();
        updateActions();
    }

    @Override
    public void updateShipBoard() {
        shipBoardView.updateView();
    }

    private void updateCardInfo() {
        String currentCard = gameGUI.getCurrentCard();
        cardLabel.setText("Current Card: " + currentCard);

        // Update description based on card type
        switch (currentCard) {
            case "AbandonedShip":
                cardDescriptionLabel.setText(
                        "An abandoned ship has been found! You can salvage crew members and cosmic credits, " +
                                "but you'll need to assign some of your own crew to the salvage operation.");
                break;
            case "AbandonedStation":
                cardDescriptionLabel.setText(
                        "You've encountered an abandoned space station. You can collect resources, " +
                                "but be careful about what you take.");
                break;
            case "Epidemy":
                cardDescriptionLabel.setText(
                        "A disease is spreading! You must remove some crew members from your ship.");
                break;
            case "MeteorShower":
                cardDescriptionLabel.setText(
                        "A meteor shower is approaching! Roll dice to determine the meteor paths " +
                                "and try to protect your ship with shields or cannons.");
                break;
            case "OpenSpace":
                cardDescriptionLabel.setText(
                        "You're in open space. Time to activate your engines and cannons.");
                break;
            case "Pirates":
                cardDescriptionLabel.setText(
                        "Pirates are attacking! Compare your cannon strength with other players. " +
                                "If you win, you'll get rewards. If you lose, you'll face penalties.");
                break;
            case "Planets":
                cardDescriptionLabel.setText(
                        "You've reached a planet system. Choose a planet to collect resources.");
                break;
            case "Slavers":
                cardDescriptionLabel.setText(
                        "Slavers are approaching! They'll kidnap some of your crew members if you can't defend your ship.");
                break;
            case "Smugglers":
                cardDescriptionLabel.setText(
                        "Smugglers want to trade with you. They'll take rare resources or batteries " +
                                "and give you other resources in exchange.");
                break;
            case "StarDust":
                cardDescriptionLabel.setText(
                        "You're passing through a star dust cloud. Some of your exposed components might get clogged.");
                break;
            case "WarZone":
                cardDescriptionLabel.setText(
                        "You've entered a war zone! Prepare for multiple threats to your ship.");
                break;
            default:
                cardDescriptionLabel.setText("No card information available.");
                break;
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

        // Add appropriate action buttons based on current card and internal state
        String currentCard = gameGUI.getCurrentCard();
        int internalState = gameGUI.getInternalState();

        // Special case for battery removal state
        if (internalState == -5) {
            Label batteryLabel = new Label("You need to remove a battery. Click on an energy holder on your ship.");
            actionsBox.getChildren().add(batteryLabel);
            return;
        }

        switch (currentCard) {
            case "AbandonedShip":
                addAbandonedShipActions(internalState);
                break;
            case "AbandonedStation":
                addAbandonedStationActions(internalState);
                break;
            case "MeteorShower":
                addMeteorShowerActions(internalState);
                break;
            case "Pirates":
                addPiratesActions(internalState);
                break;
            case "Planets":
                addPlanetsActions(internalState);
                break;
            case "Slavers":
                addSlaversActions(internalState);
                break;
            case "Smugglers":
                addSmugglersActions(internalState);
                break;
            case "WarZone":
                addWarZoneActions(internalState);
                break;
            default:
                Label noActionsLabel = new Label("No actions available for this card/state combination.");
                actionsBox.getChildren().add(noActionsLabel);
                break;
        }
    }

    private void addAbandonedShipActions(int internalState) {
        switch (internalState) {
            case 0:
                Button acceptButton = new Button("Accept Payment and Reward");
                acceptButton.setOnAction(e -> gameGUI.processCommand("acceptPaymentAndReward"));

                Button declineButton = new Button("Decline");
                declineButton.setOnAction(e -> gameGUI.processCommand("decline"));

                actionsBox.getChildren().addAll(
                        new Label("An abandoned ship has been found! Do you want to salvage it?"),
                        new HBox(10, acceptButton, declineButton)
                );
                break;

            case 2:
                Label crewLabel = new Label("Select crew to assign to the salvage operation:");
                actionsBox.getChildren().add(crewLabel);
                // The actual crew selection will be done via clicking on the ship board
                break;

            default:
                actionsBox.getChildren().add(new Label("Waiting for server..."));
                break;
        }
    }

    private void addAbandonedStationActions(int internalState) {
        switch (internalState) {
            case 0:
                Button acceptButton = new Button("Accept");
                acceptButton.setOnAction(e -> gameGUI.processCommand("accept"));

                Button declineButton = new Button("Decline");
                declineButton.setOnAction(e -> gameGUI.processCommand("decline"));

                actionsBox.getChildren().addAll(
                        new Label("Do you want to explore the abandoned station?"),
                        new HBox(10, acceptButton, declineButton)
                );
                break;

            case 1:
                Button stopButton = new Button("Stop Effect");
                stopButton.setOnAction(e -> gameGUI.processCommand("stopEffect"));

                actionsBox.getChildren().addAll(
                        new Label("Choose resources to take by clicking on your ship."),
                        stopButton
                );
                break;

            default:
                actionsBox.getChildren().add(new Label("Waiting for server..."));
                break;
        }
    }

    private void addMeteorShowerActions(int internalState) {
        switch (internalState) {
            case 0:
                Button rollButton = new Button("Roll Meteor Dice");
                rollButton.setOnAction(e -> gameGUI.processCommand("rollMeteorDice"));

                actionsBox.getChildren().addAll(
                        new Label("Roll dice to determine meteor paths:"),
                        rollButton
                );
                break;

            case 1:
                Button applyButton = new Button("Apply Effect");
                applyButton.setOnAction(e -> gameGUI.processCommand("applyEffect"));

                actionsBox.getChildren().addAll(
                        new Label("Apply meteor shower effects:"),
                        applyButton
                );
                break;

            case 2:
                Button activateShieldButton = new Button("Activate Shield");
                activateShieldButton.setOnAction(e -> showCoordinateDialog("Activate Shield", "activateShield"));

                Button declineShieldButton = new Button("Decline Shield");
                declineShieldButton.setOnAction(e -> gameGUI.processCommand("declineShield"));

                actionsBox.getChildren().addAll(
                        new Label("Do you want to activate a shield?"),
                        new HBox(10, activateShieldButton, declineShieldButton)
                );
                break;

            case 3:
                Button activateCannonButton = new Button("Activate Double Cannon");
                activateCannonButton.setOnAction(e -> showCoordinateDialog("Activate Double Cannon", "activateDoubleCannon"));

                Button declineCannonButton = new Button("Decline Double Cannon");
                declineCannonButton.setOnAction(e -> gameGUI.processCommand("declineDoubleCannon"));

                actionsBox.getChildren().addAll(
                        new Label("Do you want to activate a double cannon?"),
                        new HBox(10, activateCannonButton, declineCannonButton)
                );
                break;

            default:
                actionsBox.getChildren().add(new Label("Waiting for server..."));
                break;
        }
    }

    private void addPiratesActions(int internalState) {
        switch (internalState) {
            case 1:
                Button acceptButton = new Button("Accept");
                acceptButton.setOnAction(e -> gameGUI.processCommand("accept"));

                Button declineButton = new Button("Decline");
                declineButton.setOnAction(e -> gameGUI.processCommand("decline"));

                actionsBox.getChildren().addAll(
                        new Label("Do you want to fight the pirates?"),
                        new HBox(10, acceptButton, declineButton)
                );
                break;

            case 2:
            case 3:
                Button rollButton = new Button("Roll Shot Dice");
                rollButton.setOnAction(e -> gameGUI.processCommand("rollShotDice"));

                actionsBox.getChildren().addAll(
                        new Label("Roll to determine your attack:"),
                        rollButton
                );
                break;

            case 4:
                Button acceptRewardButton = new Button("Accept Reward");
                acceptRewardButton.setOnAction(e -> gameGUI.processCommand("acceptReward"));

                Button declineRewardButton = new Button("Decline Reward");
                declineRewardButton.setOnAction(e -> gameGUI.processCommand("declineReward"));

                actionsBox.getChildren().addAll(
                        new Label("Do you want to claim your reward?"),
                        new HBox(10, acceptRewardButton, declineRewardButton)
                );
                break;

            case 5:
                Button activateShieldButton = new Button("Activate Shield");
                activateShieldButton.setOnAction(e -> showCoordinateDialog("Activate Shield", "activateShield"));

                Button declineShieldButton = new Button("Decline Shield");
                declineShieldButton.setOnAction(e -> gameGUI.processCommand("declineShield"));

                actionsBox.getChildren().addAll(
                        new Label("Do you want to activate a shield?"),
                        new HBox(10, activateShieldButton, declineShieldButton)
                );
                break;

            case 6:
                Button applyButton = new Button("Apply Effect");
                applyButton.setOnAction(e -> gameGUI.processCommand("applyEffect"));

                actionsBox.getChildren().addAll(
                        new Label("Apply pirate attack effects:"),
                        applyButton
                );
                break;

            default:
                actionsBox.getChildren().add(new Label("Waiting for server..."));
                break;
        }
    }

    private void addPlanetsActions(int internalState) {
        switch (internalState) {
            case 0:
                Button choosePlanetButton = new Button("Choose Planet");
                choosePlanetButton.setOnAction(e -> showPlanetSelectionDialog());

                Button declineButton = new Button("Decline");
                declineButton.setOnAction(e -> gameGUI.processCommand("decline"));

                actionsBox.getChildren().addAll(
                        new Label("Do you want to visit a planet?"),
                        new HBox(10, choosePlanetButton, declineButton)
                );
                break;

            case 2:
                Button stopButton = new Button("Stop Effect");
                stopButton.setOnAction(e -> gameGUI.processCommand("stopEffect"));

                actionsBox.getChildren().addAll(
                        new Label("Collect resources from the planet:"),
                        stopButton
                );
                break;

            default:
                actionsBox.getChildren().add(new Label("Waiting for server..."));
                break;
        }
    }

    private void addSlaversActions(int internalState) {
        switch (internalState) {
            case 1:
                actionsBox.getChildren().add(
                        new Label("Slavers are kidnapping crew! Select crew to remove:")
                );
                // The actual crew selection will be done via clicking on the ship board
                break;

            case 4:
                Button acceptRewardButton = new Button("Accept Reward");
                acceptRewardButton.setOnAction(e -> gameGUI.processCommand("acceptReward"));

                Button declineRewardButton = new Button("Decline Reward");
                declineRewardButton.setOnAction(e -> gameGUI.processCommand("declineReward"));

                actionsBox.getChildren().addAll(
                        new Label("Do you want to claim your reward?"),
                        new HBox(10, acceptRewardButton, declineRewardButton)
                );
                break;

            default:
                actionsBox.getChildren().add(new Label("Waiting for server..."));
                break;
        }
    }

    private void addSmugglersActions(int internalState) {
        switch (internalState) {
            case 1:
                Button acceptButton = new Button("Accept");
                acceptButton.setOnAction(e -> gameGUI.processCommand("accept"));

                Button declineButton = new Button("Decline");
                declineButton.setOnAction(e -> gameGUI.processCommand("decline"));

                actionsBox.getChildren().addAll(
                        new Label("Smugglers want to trade with you. Accept?"),
                        new HBox(10, acceptButton, declineButton)
                );
                break;

            case 2:
                actionsBox.getChildren().add(
                        new Label("Select rare resources to trade:")
                );
                // The actual resource selection will be done via clicking on the ship board
                break;

            case 3:
                actionsBox.getChildren().add(
                        new Label("Select batteries to trade:")
                );
                // The actual battery selection will be done via clicking on the ship board
                break;

            case 4:
                Button stopButton = new Button("Stop Effect");
                stopButton.setOnAction(e -> gameGUI.processCommand("stopEffect"));

                actionsBox.getChildren().addAll(
                        new Label("Choose resources to receive:"),
                        stopButton
                );
                break;

            default:
                actionsBox.getChildren().add(new Label("Waiting for server..."));
                break;
        }
    }

    private void addWarZoneActions(int internalState) {
        switch (internalState) {
            case 2:
                actionsBox.getChildren().add(
                        new Label("Remove crew members due to war zone effect:")
                );
                // The actual crew selection will be done via clicking on the ship board
                break;

            case 3:
                actionsBox.getChildren().add(
                        new Label("Remove resources due to war zone effect:")
                );
                // The actual resource selection will be done via clicking on the ship board
                break;

            case 4:
                Button rollButton = new Button("Roll Shot Dice");
                rollButton.setOnAction(e -> gameGUI.processCommand("rollShotDice"));

                actionsBox.getChildren().addAll(
                        new Label("Roll to determine your defense:"),
                        rollButton
                );
                break;

            case 5:
                Button activateShieldButton = new Button("Activate Shield");
                activateShieldButton.setOnAction(e -> showCoordinateDialog("Activate Shield", "activateShield"));

                Button declineShieldButton = new Button("Decline Shield");
                declineShieldButton.setOnAction(e -> gameGUI.processCommand("declineShield"));

                actionsBox.getChildren().addAll(
                        new Label("Do you want to activate a shield?"),
                        new HBox(10, activateShieldButton, declineShieldButton)
                );
                break;

            case 6:
                Button applyButton = new Button("Apply Effect");
                applyButton.setOnAction(e -> gameGUI.processCommand("applyEffect"));

                actionsBox.getChildren().addAll(
                        new Label("Apply war zone effects:"),
                        applyButton
                );
                break;

            default:
                actionsBox.getChildren().add(new Label("Waiting for server..."));
                break;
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

    private void showPlanetSelectionDialog() {
        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle("Choose Planet");
        dialog.setHeaderText("Select a planet to visit");

        ButtonType okButton = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButton, ButtonType.CANCEL);

        // Get planet information from model
        Map<String, Object> planetsMap = (Map<String, Object>) gameGUI.getLocalModel().get("planetsMap");

        VBox planetsBox = new VBox(10);
        planetsBox.setPadding(new Insets(10));

        ToggleGroup planetsGroup = new ToggleGroup();

        if (planetsMap != null && !planetsMap.isEmpty()) {
            for (Map.Entry<String, Object> entry : planetsMap.entrySet()) {
                String planetIndex = entry.getKey();
                Map<String, Object> planetData = (Map<String, Object>) entry.getValue();

                RadioButton planetButton = new RadioButton("Planet " + planetIndex + ": " + planetData.toString());
                planetButton.setUserData(Integer.parseInt(planetIndex));
                planetButton.setToggleGroup(planetsGroup);
                planetsBox.getChildren().add(planetButton);
            }
        } else {
            planetsBox.getChildren().add(new Label("No planets available"));
        }

        dialog.getDialogPane().setContent(planetsBox);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButton && planetsGroup.getSelectedToggle() != null) {
                return (Integer) planetsGroup.getSelectedToggle().getUserData();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(planetIndex -> {
            gameGUI.processCommand("choosePlanet", planetIndex);
        });
    }

    @Override
    public void handleModelUpdate(String key, Object value) {
        if ("your_ship_board".equals(key)) {
            updateShipBoard();
        }
    }
}