package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LeavePane extends GameStatePane {
    private final BorderPane mainContainer;
    private final List<Node> animatedElements = new ArrayList<>();
    private ParallelTransition animation;
    private final Button leaveButton;
    private final Button continueButton;

    // Aggiungi una variabile per tracciare se il giocatore ha già fatto una scelta
    private boolean hasPlayerMadeChoice = false;

    public LeavePane(GameGUI gameGUI) {
        super(gameGUI);

        // Create main container with space background
        mainContainer = new BorderPane();
        mainContainer.setBackground(createSpaceBackground());

        // Add animated stars and space elements
        Pane spaceElementsPane = new Pane();
        createStarsAndElements(spaceElementsPane);
        mainContainer.getChildren().add(spaceElementsPane);

        // Create title bar
        HBox titleBar = createTitleBar();
        mainContainer.setTop(titleBar);

        // Create main content area
        VBox contentArea = new VBox(30);
        contentArea.setAlignment(Pos.CENTER);
        contentArea.setPadding(new Insets(50));

        // Create mission status message
        Text statusMessage = new Text("MISSION STATUS UPDATE");
        statusMessage.setFont(Font.font("System", FontWeight.BOLD, 24));
        statusMessage.setFill(Color.LIGHTYELLOW);
        statusMessage.setEffect(new DropShadow(10, Color.ORANGE));
        statusMessage.setTextAlignment(TextAlignment.CENTER);

        // Create description text
        Text descriptionText = new Text(
                "Your current mission has reached a decision point.\n" +
                        "You can choose to continue your space journey or return to base.\n" +
                        "What would you like to do, Captain?"
        );
        descriptionText.setFont(Font.font("System", FontWeight.NORMAL, 18));
        descriptionText.setFill(Color.WHITE);
        descriptionText.setWrappingWidth(700);
        descriptionText.setTextAlignment(TextAlignment.CENTER);

        // Style the description panel
        VBox descriptionBox = new VBox(descriptionText);
        descriptionBox.setPadding(new Insets(20));
        descriptionBox.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.7); " +
                        "-fx-background-radius: 15; " +
                        "-fx-border-color: #29B6F6; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 15;"
        );
        descriptionBox.setEffect(new DropShadow(10, Color.rgb(0, 150, 255, 0.6)));

        // Create buttons container
        HBox buttonsContainer = new HBox(40);
        buttonsContainer.setAlignment(Pos.CENTER);
        buttonsContainer.setPadding(new Insets(30));

        // Create Continue button
        continueButton = createStylizedButton(
                "CONTINUE MISSION",
                e -> onContinueGame(),
                Color.rgb(76, 175, 80),  // Green
                Color.rgb(46, 125, 50),
                Color.rgb(129, 199, 132),
                "Continue your space adventure"
        );

        // Create Leave button
        leaveButton = createStylizedButton(
                "RETURN TO BASE",
                e -> onLeaveGame(),
                Color.rgb(244, 67, 54),   // Red
                Color.rgb(183, 28, 28),
                Color.rgb(229, 115, 115),
                "End the mission and return to base"
        );

        buttonsContainer.getChildren().addAll(continueButton, leaveButton);

        // Add warning message
        Label warningLabel = new Label("⚠️ Choosing 'Return to Base' will end your current mission permanently");
        warningLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        warningLabel.setTextFill(Color.YELLOW);
        warningLabel.setAlignment(Pos.CENTER);
        warningLabel.setMaxWidth(Double.MAX_VALUE);
        warningLabel.setEffect(new DropShadow(5, Color.ORANGE));

        // Create pulsing animation for warning
        FadeTransition warningAnimation = new FadeTransition(Duration.seconds(1.5), warningLabel);
        warningAnimation.setFromValue(0.7);
        warningAnimation.setToValue(1.0);
        warningAnimation.setCycleCount(FadeTransition.INDEFINITE);
        warningAnimation.setAutoReverse(true);
        warningAnimation.play();

        // Add all content to the main area
        contentArea.getChildren().addAll(
                statusMessage,
                descriptionBox,
                buttonsContainer,
                warningLabel
        );

        // Wrap content in a scroll pane for responsiveness
        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        mainContainer.setCenter(scrollPane);

        // Set the main container as the center of this BorderPane
        setCenter(mainContainer);

        // Start animations
        startAnimations();

        // Initial update
        updateState();
    }

    private Background createSpaceBackground() {
        // Create a deep space gradient background
        Stop[] stops = new Stop[] {
                new Stop(0, Color.rgb(10, 10, 40)),
                new Stop(0.3, Color.rgb(25, 25, 70)),
                new Stop(0.7, Color.rgb(15, 20, 60)),
                new Stop(1, Color.rgb(5, 5, 20))
        };

        LinearGradient gradient = new LinearGradient(0, 0, 1, 1, true, null, stops);
        return new Background(new BackgroundFill(gradient, CornerRadii.EMPTY, Insets.EMPTY));
    }

    private void createStarsAndElements(Pane container) {
        Random random = new Random();

        // Add stars
        for (int i = 0; i < 120; i++) {
            Circle star = new Circle(
                    random.nextDouble() * 800,
                    random.nextDouble() * 600,
                    random.nextDouble() * 2.0 + 0.5
            );

            star.setFill(Color.WHITE);
            star.setOpacity(random.nextDouble() * 0.8 + 0.2);

            container.getChildren().add(star);

            // Animate larger stars
            if (star.getRadius() > 1.0) {
                animatedElements.add(star);
            }
        }

        // Add space stations and ships
        for (int i = 0; i < 8; i++) {
            Node element;

            if (random.nextBoolean()) {
                // Create a space station-like rectangle
                Rectangle station = new Rectangle(
                        random.nextDouble() * 700 + 50,
                        random.nextDouble() * 500 + 50,
                        random.nextDouble() * 25 + 15,
                        random.nextDouble() * 25 + 15
                );

                station.setArcWidth(8);
                station.setArcHeight(8);
                station.setRotate(random.nextDouble() * 360);

                if (random.nextBoolean()) {
                    station.setFill(Color.TRANSPARENT);
                    station.setStroke(Color.CYAN);
                    station.setStrokeWidth(2);
                } else {
                    station.setFill(Color.rgb(
                            100 + random.nextInt(155),
                            180 + random.nextInt(75),
                            200 + random.nextInt(55),
                            0.8
                    ));
                }

                element = station;
            } else {
                // Create a ship-like circle
                Circle ship = new Circle(
                        random.nextDouble() * 700 + 50,
                        random.nextDouble() * 500 + 50,
                        random.nextDouble() * 12 + 8
                );

                if (random.nextBoolean()) {
                    ship.setFill(Color.TRANSPARENT);
                    ship.setStroke(Color.GOLD);
                    ship.setStrokeWidth(2);
                } else {
                    ship.setFill(Color.rgb(
                            150 + random.nextInt(105),
                            100 + random.nextInt(155),
                            50 + random.nextInt(205),
                            0.7
                    ));
                }

                element = ship;
            }

            container.getChildren().add(element);
            animatedElements.add(element);
        }

        // Add decision-themed elements (arrows, crossroads)
        for (int i = 0; i < 4; i++) {
            Rectangle arrow = new Rectangle(
                    random.nextDouble() * 600 + 100,
                    random.nextDouble() * 400 + 100,
                    30,
                    8
            );
            arrow.setFill(Color.rgb(255, 193, 7, 0.6)); // Amber for decision paths
            arrow.setRotate(random.nextDouble() * 360);
            arrow.setEffect(new Glow(0.4));

            container.getChildren().add(arrow);
            animatedElements.add(arrow);
        }
    }

    private void startAnimations() {
        animation = new ParallelTransition();
        Random random = new Random();

        // Create animations for each element
        for (Node element : animatedElements) {
            // Create a floating motion
            TranslateTransition translate = new TranslateTransition(
                    Duration.seconds(random.nextDouble() * 20 + 15),
                    element
            );
            translate.setByX(random.nextDouble() * 80 - 40);
            translate.setByY(random.nextDouble() * 80 - 40);
            translate.setCycleCount(TranslateTransition.INDEFINITE);
            translate.setAutoReverse(true);

            // Create rotation for non-circular elements
            if (!(element instanceof Circle)) {
                RotateTransition rotate = new RotateTransition(
                        Duration.seconds(random.nextDouble() * 25 + 20),
                        element
                );
                rotate.setByAngle(random.nextDouble() * 360 - 180);
                rotate.setCycleCount(RotateTransition.INDEFINITE);
                rotate.setAutoReverse(true);

                animation.getChildren().add(rotate);
            }

            // Create a subtle fade effect
            if (random.nextBoolean()) {
                FadeTransition fade = new FadeTransition(
                        Duration.seconds(random.nextDouble() * 10 + 6),
                        element
                );
                fade.setFromValue(element.getOpacity());
                fade.setToValue(element.getOpacity() * 0.4);
                fade.setCycleCount(FadeTransition.INDEFINITE);
                fade.setAutoReverse(true);

                animation.getChildren().add(fade);
            }

            animation.getChildren().add(translate);
        }

        // Start the animation
        animation.play();
    }

    private HBox createTitleBar() {
        HBox titleBar = new HBox();
        titleBar.setAlignment(Pos.CENTER);
        titleBar.setPadding(new Insets(15));
        titleBar.setStyle("-fx-background-color: rgba(20, 30, 60, 0.8);");

        Text title = new Text("MISSION DECISION POINT");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setFill(Color.YELLOW);
        title.setStroke(Color.ORANGE);
        title.setStrokeWidth(1.5);
        title.setEffect(new DropShadow(10, Color.rgb(255, 150, 0)));

        titleBar.getChildren().add(title);
        return titleBar;
    }

    private Button createStylizedButton(String text,
                                        javafx.event.EventHandler<javafx.event.ActionEvent> action,
                                        Color baseColor, Color darkColor, Color lightColor,
                                        String tooltipText) {
        Button button = new Button(text);
        button.setOnAction(action);
        button.setPrefWidth(250);
        button.setPrefHeight(60);

        // Create gradient colors
        String baseColorHex = String.format("#%02X%02X%02X",
                (int)(baseColor.getRed() * 255),
                (int)(baseColor.getGreen() * 255),
                (int)(baseColor.getBlue() * 255));
        String darkColorHex = String.format("#%02X%02X%02X",
                (int)(darkColor.getRed() * 255),
                (int)(darkColor.getGreen() * 255),
                (int)(darkColor.getBlue() * 255));
        String lightColorHex = String.format("#%02X%02X%02X",
                (int)(lightColor.getRed() * 255),
                (int)(lightColor.getGreen() * 255),
                (int)(lightColor.getBlue() * 255));

        // Apply styling
        button.setStyle(
                "-fx-background-color: linear-gradient(" + baseColorHex + ", " + darkColorHex + "); " +
                        "-fx-background-radius: 20; " +
                        "-fx-border-color: " + lightColorHex + "; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 20; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 16px;"
        );

        // Add drop shadow
        DropShadow shadow = new DropShadow(8, Color.rgb(0, 0, 0, 0.7));
        button.setEffect(shadow);

        // Add tooltip
        javafx.scene.control.Tooltip tooltip = new javafx.scene.control.Tooltip(tooltipText);
        tooltip.setStyle("-fx-font-size: 12px;");
        button.setTooltip(tooltip);

        // Hover effects
        button.setOnMouseEntered(e -> {
            // Solo se il pulsante non è disabilitato
            if (!button.isDisabled()) {
                String hoverBaseColorHex = String.format("#%02X%02X%02X",
                        Math.min(255, (int)(baseColor.getRed() * 255) + 30),
                        Math.min(255, (int)(baseColor.getGreen() * 255) + 30),
                        Math.min(255, (int)(baseColor.getBlue() * 255) + 30));

                button.setStyle(
                        "-fx-background-color: linear-gradient(" + hoverBaseColorHex + ", " + baseColorHex + "); " +
                                "-fx-background-radius: 20; " +
                                "-fx-border-color: " + lightColorHex + "; " +
                                "-fx-border-width: 2; " +
                                "-fx-border-radius: 20; " +
                                "-fx-text-fill: white; " +
                                "-fx-font-weight: bold; " +
                                "-fx-font-size: 16px;"
                );

                shadow.setRadius(12);
                button.setEffect(shadow);

                // Add glow effect
                Glow glow = new Glow(0.4);
                shadow.setInput(glow);
                button.setEffect(shadow);
            }
        });

        button.setOnMouseExited(e -> {
            if (!button.isDisabled()) {
                button.setStyle(
                        "-fx-background-color: linear-gradient(" + baseColorHex + ", " + darkColorHex + "); " +
                                "-fx-background-radius: 20; " +
                                "-fx-border-color: " + lightColorHex + "; " +
                                "-fx-border-width: 2; " +
                                "-fx-border-radius: 20; " +
                                "-fx-text-fill: white; " +
                                "-fx-font-weight: bold; " +
                                "-fx-font-size: 16px;"
                );

                shadow.setRadius(8);
                shadow.setInput(null);
                button.setEffect(shadow);
            }
        });

        return button;
    }

    private void onContinueGame() {
        // Controlla se il giocatore ha già fatto una scelta
        if (hasPlayerMadeChoice) {
            return;
        }

        // Segna che il giocatore ha fatto una scelta
        hasPlayerMadeChoice = true;

        // Disabilita entrambi i pulsanti
        disableButtons();

        // Visual feedback
        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(200), continueButton);
        scaleTransition.setFromX(1.0);
        scaleTransition.setFromY(1.0);
        scaleTransition.setToX(0.95);
        scaleTransition.setToY(0.95);
        scaleTransition.setCycleCount(2);
        scaleTransition.setAutoReverse(true);
        scaleTransition.play();

        // Send command to continue the game
        gameGUI.processCommand("continueGame");
    }

    private void onLeaveGame() {
        // Controlla se il giocatore ha già fatto una scelta
        if (hasPlayerMadeChoice) {
            return;
        }

        // Segna che il giocatore ha fatto una scelta
        hasPlayerMadeChoice = true;

        // Disabilita entrambi i pulsanti
        disableButtons();

        // Visual feedback
        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(200), leaveButton);
        scaleTransition.setFromX(1.0);
        scaleTransition.setFromY(1.0);
        scaleTransition.setToX(0.95);
        scaleTransition.setToY(0.95);
        scaleTransition.setCycleCount(2);
        scaleTransition.setAutoReverse(true);
        scaleTransition.play();

        // Add fade out effect
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(1), mainContainer);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.3);
        fadeOut.setOnFinished(e -> {
            // Send command to leave the game
            gameGUI.processCommand("leaveGame");
        });
        fadeOut.play();
    }

    /**
     * Ripristina lo stile originale dei pulsanti
     */
    private void resetButtonStyles() {
        // Ripristina lo stile del pulsante Continue
        continueButton.setStyle(
                "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                        "-fx-background-radius: 20; " +
                        "-fx-border-color: #81C784; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 20; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 16px;"
        );

        // Ripristina lo stile del pulsante Leave
        leaveButton.setStyle(
                "-fx-background-color: linear-gradient(#F44336, #B71C1C); " +
                        "-fx-background-radius: 20; " +
                        "-fx-border-color: #E57373; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 20; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 16px;"
        );

        // Ripristina l'effetto ombra
        DropShadow shadow = new DropShadow(8, Color.rgb(0, 0, 0, 0.7));
        continueButton.setEffect(shadow);
        leaveButton.setEffect(shadow);
    }

    /**
     * Disabilita entrambi i pulsanti e applica uno stile visivo per indicare che sono disabilitati
     */
    private void disableButtons() {
        continueButton.setDisable(true);
        leaveButton.setDisable(true);
        continueButton.setOpacity(0.5);
        leaveButton.setOpacity(0.5);

        // Applica uno stile grigio per i pulsanti disabilitati
        String disabledStyle =
                "-fx-background-color: linear-gradient(#808080, #606060); " +
                        "-fx-background-radius: 20; " +
                        "-fx-border-color: #A0A0A0; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 20; " +
                        "-fx-text-fill: #CCCCCC; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 16px;";

        continueButton.setStyle(disabledStyle);
        leaveButton.setStyle(disabledStyle);
    }

    @Override
    public void updateState() {
        // Resetta lo stato quando si ritorna al pane
        // Questo permette al giocatore di fare una nuova scelta ogni volta che si entra nel LeaveState
        hasPlayerMadeChoice = false;

        // Abilita sempre i pulsanti quando si aggiorna lo stato
        continueButton.setDisable(false);
        leaveButton.setDisable(false);
        continueButton.setOpacity(1.0);
        leaveButton.setOpacity(1.0);

        // Ripristina lo stile originale dei pulsanti
        resetButtonStyles();
    }

    @Override
    public void handleModelUpdate(String key, Object value) {
        // Handle any specific model updates if needed
        // For LeavePane, there might not be many model updates to handle

        // Se il modello viene aggiornato e indica che dovremmo resettare lo stato
        // (ad esempio, se si torna a questo pannello in una nuova sessione)
        if ("resetChoice".equals(key)) {
            hasPlayerMadeChoice = false;
            updateState();
        }
    }

    /**
     * Metodo per resettare lo stato della scelta del giocatore
     * Utile se si vuole permettere al giocatore di cambiare idea o in caso di reset
     */
    public void resetPlayerChoice() {
        hasPlayerMadeChoice = false;
        updateState();
    }

    /**
     * Clean up method to stop animations when no longer needed
     */
    public void cleanup() {
        if (animation != null) {
            animation.stop();
        }
    }
}