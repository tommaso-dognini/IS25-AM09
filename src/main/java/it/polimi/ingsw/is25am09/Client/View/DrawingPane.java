package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

public class DrawingPane extends GameStatePane {
    private final Button drawCardButton;
    private final ScrollPane scrollPane;
    private ParallelTransition cardAnimation;
    private StackPane cardPlaceholder;

    public DrawingPane(GameGUI gameGUI) {
        super(gameGUI);

        // Apply space theme background
        setBackground(createSpaceBackground());

        // Create title with space theme
        Label titleLabel = new Label("Drawing Phase");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.LIGHTSKYBLUE);
        titleLabel.setEffect(new DropShadow(10, Color.BLUE));

        // Create instructions with improved styling
        Label instructionsLabel = new Label(
                "It's time to draw your first card! Click the button when you're ready to see what challenges await you in space.");
        instructionsLabel.setWrapText(true);
        instructionsLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
        instructionsLabel.setTextFill(Color.WHITE);
        instructionsLabel.setMaxWidth(700);
        instructionsLabel.setPadding(new Insets(10, 0, 20, 0));
        instructionsLabel.setTextAlignment(TextAlignment.CENTER);

        // Create animated card placeholder
        cardPlaceholder = createCardPlaceholder();
        VBox.setMargin(cardPlaceholder, new Insets(20, 0, 30, 0));

        // Create draw button with improved styling
        drawCardButton = new Button("Draw First Card");
        drawCardButton.setOnAction(e -> onDrawCard());
        drawCardButton.setPrefWidth(250);
        drawCardButton.setPrefHeight(50);

        // Style the button
        drawCardButton.setStyle(
                "-fx-background-color: linear-gradient(#FF9800, #E65100); " +
                        "-fx-background-radius: 15; " +
                        "-fx-border-color: #FFB74D; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 15; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 16px;"
        );

        // Add drop shadow to button
        DropShadow buttonShadow = new DropShadow(8, Color.rgb(150, 50, 0, 0.8));
        drawCardButton.setEffect(buttonShadow);

        // Add hover effects to button
        drawCardButton.setOnMouseEntered(e -> {
            drawCardButton.setStyle(
                    "-fx-background-color: linear-gradient(#FFA726, #F57C00); " +
                            "-fx-background-radius: 15; " +
                            "-fx-border-color: #FFCC80; " +
                            "-fx-border-width: 2; " +
                            "-fx-border-radius: 15; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold; " +
                            "-fx-font-size: 16px;"
            );
            buttonShadow.setRadius(12);
            drawCardButton.setEffect(buttonShadow);
        });

        drawCardButton.setOnMouseExited(e -> {
            drawCardButton.setStyle(
                    "-fx-background-color: linear-gradient(#FF9800, #E65100); " +
                            "-fx-background-radius: 15; " +
                            "-fx-border-color: #FFB74D; " +
                            "-fx-border-width: 2; " +
                            "-fx-border-radius: 15; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold; " +
                            "-fx-font-size: 16px;"
            );
            buttonShadow.setRadius(8);
            drawCardButton.setEffect(buttonShadow);
        });

        // Add a hint for non-current players
        Label turnHintLabel = new Label("Waiting for your turn...");
        turnHintLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        turnHintLabel.setTextFill(Color.LIGHTGRAY);
        turnHintLabel.setVisible(false); // Initially hidden

        // Create main container with proper styling and padding
        VBox mainContainer = new VBox(15);
        mainContainer.setPadding(new Insets(50));
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.getChildren().addAll(
                titleLabel,
                instructionsLabel,
                cardPlaceholder,
                drawCardButton,
                turnHintLabel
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

        // Start card animation
        setupCardAnimation();

        // Initial state update for button state
        updateTurnState(turnHintLabel);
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

    private StackPane createCardPlaceholder() {
        StackPane cardStack = new StackPane();
        cardStack.setPrefHeight(200);

        // Create card back
        Rectangle cardBack = new Rectangle(140, 200);
        cardBack.setArcWidth(20);
        cardBack.setArcHeight(20);

        // Create a gradient for the card
        Stop[] cardStops = new Stop[] {
                new Stop(0, Color.rgb(70, 40, 120)),
                new Stop(0.5, Color.rgb(100, 70, 180)),
                new Stop(1, Color.rgb(50, 30, 100))
        };
        LinearGradient cardGradient = new LinearGradient(0, 0, 1, 1, true, null, cardStops);
        cardBack.setFill(cardGradient);
        cardBack.setStroke(Color.GOLD);
        cardBack.setStrokeWidth(2);

        // Add a text
        Text cardText = new Text("?");
        cardText.setFont(Font.font("System", FontWeight.BOLD, 60));
        cardText.setFill(Color.GOLD);
        cardText.setStroke(Color.BLACK);
        cardText.setStrokeWidth(1);

        // Add a glow effect
        Glow glow = new Glow(0.6);
        cardText.setEffect(glow);

        cardStack.getChildren().addAll(cardBack, cardText);
        return cardStack;
    }

    private void setupCardAnimation() {
        if (cardAnimation != null) {
            cardAnimation.stop();
        }

        // Create a gentle floating animation
        RotateTransition rotate = new RotateTransition(Duration.seconds(4), cardPlaceholder);
        rotate.setByAngle(8);
        rotate.setAutoReverse(true);
        rotate.setCycleCount(RotateTransition.INDEFINITE);

        ScaleTransition scale = new ScaleTransition(Duration.seconds(3), cardPlaceholder);
        scale.setFromX(0.95);
        scale.setFromY(0.95);
        scale.setToX(1.05);
        scale.setToY(1.05);
        scale.setAutoReverse(true);
        scale.setCycleCount(ScaleTransition.INDEFINITE);

        FadeTransition glow = new FadeTransition(Duration.seconds(2), cardPlaceholder);
        glow.setFromValue(0.8);
        glow.setToValue(1.0);
        glow.setAutoReverse(true);
        glow.setCycleCount(FadeTransition.INDEFINITE);

        cardAnimation = new ParallelTransition(rotate, scale, glow);
        cardAnimation.play();
    }

    @Override
    public void updateState() {
        // Find the turn hint label
        Label turnHintLabel = null;
        VBox mainContainer = (VBox) scrollPane.getContent();
        for (javafx.scene.Node node : mainContainer.getChildren()) {
            if (node instanceof Label && ((Label) node).getText().equals("Waiting for your turn...")) {
                turnHintLabel = (Label) node;
                break;
            }
        }

        if (turnHintLabel != null) {
            updateTurnState(turnHintLabel);
        }
    }

    private void updateTurnState(Label turnHintLabel) {
        boolean isCurrentPlayer = gameGUI.isCurrentPlayer();
        drawCardButton.setDisable(!isCurrentPlayer);

        // Show/hide turn hint
        turnHintLabel.setVisible(!isCurrentPlayer);

        // Special effects when it's the player's turn
        if (isCurrentPlayer) {
            // Add an exciting glow effect to the button
            Glow glow = new Glow(0.5);
            DropShadow shadow = new DropShadow(15, Color.ORANGE);
            shadow.setInput(glow);
            drawCardButton.setEffect(shadow);

            // Increase animation intensity
            setupCardAnimation();
        } else {
            // Reduce animation intensity when waiting
            if (cardAnimation != null) {
                cardAnimation.setRate(0.5);
            }

            // Remove special button effects
            DropShadow shadow = new DropShadow(8, Color.rgb(150, 50, 0, 0.8));
            drawCardButton.setEffect(shadow);
        }
    }

    private void onDrawCard() {
        gameGUI.processCommand("getFirstCard");

        // Visual feedback when button is clicked
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), cardPlaceholder);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.1);
        fadeOut.setCycleCount(2);
        fadeOut.setAutoReverse(true);
        fadeOut.play();
    }
}