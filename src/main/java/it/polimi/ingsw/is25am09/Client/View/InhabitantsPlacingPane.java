package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.View.Components.ShipBoardView;
import it.polimi.ingsw.is25am09.Client.View.MainGamePane.HasShipBoard;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.paint.Color;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

public class InhabitantsPlacingPane extends GameStatePane implements HasShipBoard {
    private final ShipBoardView shipBoardView;
    private final Button finishButton;
    private final Label resourcesLabel;
    private final ScrollPane scrollPane;

    public InhabitantsPlacingPane(GameGUI gameGUI) {
        super(gameGUI);

        // Apply space theme background
        setBackground(createSpaceBackground());

        // Create title with space theme
        Label titleLabel = new Label("Place Inhabitants");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.LIGHTSKYBLUE);
        titleLabel.setEffect(new DropShadow(10, Color.BLUE));

        // Create ship board view
        shipBoardView = new ShipBoardView(gameGUI, gameGUI.getPlayerName());

        // Apply margins to the ship board to add spacing
        VBox.setMargin(shipBoardView, new Insets(60, 0, 40, 0)); // Top, Right, Bottom, Left

        // Create resources label with improved styling
        resourcesLabel = new Label("Available Inhabitants: Humans, Purple Aliens, Brown Aliens");
        resourcesLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        resourcesLabel.setTextFill(Color.LIGHTGREEN);
        resourcesLabel.setPadding(new Insets(5, 0, 15, 0));

        // Add legend as requested
        Label legendLabel = new Label("Tip: Just click on any cabin component to open placement options!");
        legendLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        legendLabel.setTextFill(Color.YELLOW);
        legendLabel.setEffect(new DropShadow(5, Color.ORANGE));
        legendLabel.setPadding(new Insets(15, 0, 10, 0));

        // Create finish button with improved styling
        finishButton = new Button("Finish Placing Inhabitants");
        finishButton.setOnAction(e -> onFinish());
        finishButton.setPrefWidth(250);
        finishButton.setPrefHeight(40);

        // Style the button
        finishButton.setStyle(
                "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                        "-fx-background-radius: 15; " +
                        "-fx-border-color: #81C784; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 15; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold;"
        );

        // Add drop shadow to button
        DropShadow buttonShadow = new DropShadow(5, Color.rgb(0, 100, 0));
        finishButton.setEffect(buttonShadow);

        // Add hover effects to button
        finishButton.setOnMouseEntered(e -> {
            finishButton.setStyle(
                    "-fx-background-color: linear-gradient(#66BB6A, #388E3C); " +
                            "-fx-background-radius: 15; " +
                            "-fx-border-color: #A5D6A7; " +
                            "-fx-border-width: 2; " +
                            "-fx-border-radius: 15; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold;"
            );
            buttonShadow.setRadius(8);
            finishButton.setEffect(buttonShadow);
        });

        finishButton.setOnMouseExited(e -> {
            finishButton.setStyle(
                    "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                            "-fx-background-radius: 15; " +
                            "-fx-border-color: #81C784; " +
                            "-fx-border-width: 2; " +
                            "-fx-border-radius: 15; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold;"
            );
            buttonShadow.setRadius(5);
            finishButton.setEffect(buttonShadow);
        });

        // Add margin to button
        VBox.setMargin(finishButton, new Insets(20, 0, 30, 0));

        // Create main container with proper styling and padding
        VBox mainContainer = new VBox(15);
        mainContainer.setPadding(new Insets(30));
        mainContainer.setAlignment(Pos.TOP_CENTER);
        mainContainer.getChildren().addAll(
                titleLabel,
                legendLabel,
                resourcesLabel,
                shipBoardView,
                finishButton
        );

        // Add subtle glow effect to the entire container
        mainContainer.setEffect(new DropShadow(15, Color.rgb(100, 100, 255, 0.5)));

        // Wrap the main container in a scroll pane
        scrollPane = new ScrollPane(mainContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        // Style the scroll pane to match the theme
        scrollPane.setStyle(
                "-fx-background: transparent;" +
                        "-fx-background-color: transparent;" +
                        "-fx-padding: 0;" +
                        "-fx-border-width: 0;"
        );

        // Make sure the content doesn't get clipped
        VBox.setVgrow(mainContainer, Priority.ALWAYS);

        // Set the scroll pane as the center content
        setCenter(scrollPane);

        // Initial update
        updateState();
    }

    private Background createSpaceBackground() {
        // Create a deep space gradient background
        Stop[] stops = new Stop[] {
                new Stop(0, Color.rgb(10, 10, 40, 0.9)),
                new Stop(0.5, Color.rgb(20, 20, 70, 0.9)),
                new Stop(1, Color.rgb(5, 5, 20, 0.9))
        };

        LinearGradient gradient = new LinearGradient(0, 0, 1, 1, true, null, stops);
        return new Background(new BackgroundFill(gradient, CornerRadii.EMPTY, Insets.EMPTY));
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
        resourcesLabel.setText("Available Inhabitants: Humans, Purple Aliens, Brown Aliens");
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