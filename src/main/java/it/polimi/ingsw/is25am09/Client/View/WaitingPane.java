package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class WaitingPane extends GameStatePane {
    private final ListView<String> playerList;
    private final Button startGameButton;
    private final Label playerCountLabel;
    private final BorderPane mainContainer;
    private final List<Node> animatedElements = new ArrayList<>();
    private ParallelTransition animation;

    public WaitingPane(GameGUI gameGUI) {
        super(gameGUI);

        // Create main container with space background
        mainContainer = new BorderPane();
        mainContainer.setBackground(createSpaceBackground());

        // Add animated stars and space elements
        Pane spaceElementsPane = new Pane();
        createStarsAndElements(spaceElementsPane);
        mainContainer.getChildren().add(spaceElementsPane);

        // Create content area
        VBox contentBox = createContentBox();
        BorderPane.setAlignment(contentBox, Pos.CENTER);
        mainContainer.setCenter(contentBox);

        // Create game title
        VBox titleBox = createTitleBox();
        contentBox.getChildren().add(titleBox);

        // Create player list area
        VBox playerBox = new VBox(15);
        playerBox.setAlignment(Pos.CENTER);

        Label playersHeader = new Label("CREW MEMBERS");
        playersHeader.setFont(Font.font("System", FontWeight.BOLD, 16));
        playersHeader.setTextFill(Color.LIGHTSKYBLUE);
        playersHeader.setEffect(new DropShadow(5, Color.BLUE));

        playerList = createStylizedPlayerList();

        // Create player count label
        playerCountLabel = new Label();
        playerCountLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        playerCountLabel.setTextFill(Color.WHITE);
        playerCountLabel.setEffect(new DropShadow(3, Color.DEEPSKYBLUE));

        playerBox.getChildren().addAll(playersHeader, playerList, playerCountLabel);
        contentBox.getChildren().add(playerBox);

        // Create start button
        startGameButton = createStartButton();
        contentBox.getChildren().add(startGameButton);

        // Set main container as the center of this BorderPane
        setCenter(mainContainer);

        // Start animations
        startAnimations();

        // Initial update
        updatePlayers();
    }

    private Background createSpaceBackground() {
        // Create a deep space gradient background
        Stop[] stops = new Stop[] {
                new Stop(0, Color.rgb(10, 10, 40)),
                new Stop(0.5, Color.rgb(20, 20, 70)),
                new Stop(1, Color.rgb(5, 5, 20))
        };

        LinearGradient gradient = new LinearGradient(0, 0, 1, 1, true, null, stops);
        return new Background(new BackgroundFill(gradient, CornerRadii.EMPTY, Insets.EMPTY));
    }

    private void createStarsAndElements(Pane container) {
        Random random = new Random();

        // Add stars
        for (int i = 0; i < 100; i++) {
            Circle star = new Circle(
                    random.nextDouble() * 800,
                    random.nextDouble() * 600,
                    random.nextDouble() * 1.5 + 0.5
            );

            star.setFill(Color.WHITE);
            star.setOpacity(random.nextDouble() * 0.7 + 0.3);

            container.getChildren().add(star);

            // Only animate some of the stars (the larger ones)
            if (star.getRadius() > 1.0) {
                animatedElements.add(star);
            }
        }

        // Add space elements (ship parts, meteor-like objects)
        for (int i = 0; i < 10; i++) {
            Node element;

            // Create either a rectangle or circle element
            if (random.nextBoolean()) {
                Rectangle rect = new Rectangle(
                        random.nextDouble() * 700 + 50,
                        random.nextDouble() * 500 + 50,
                        random.nextDouble() * 20 + 10,
                        random.nextDouble() * 20 + 10
                );

                rect.setArcWidth(5);
                rect.setArcHeight(5);
                rect.setRotate(random.nextDouble() * 360);

                if (random.nextBoolean()) {
                    rect.setFill(Color.TRANSPARENT);
                    rect.setStroke(Color.GOLD);
                    rect.setStrokeWidth(2);
                } else {
                    rect.setFill(Color.rgb(
                            150 + random.nextInt(105),
                            150 + random.nextInt(105),
                            150 + random.nextInt(105),
                            0.7
                    ));
                }

                element = rect;
            } else {
                Circle circle = new Circle(
                        random.nextDouble() * 700 + 50,
                        random.nextDouble() * 500 + 50,
                        random.nextDouble() * 10 + 5
                );

                if (random.nextBoolean()) {
                    circle.setFill(Color.TRANSPARENT);
                    circle.setStroke(Color.SILVER);
                    circle.setStrokeWidth(2);
                } else {
                    circle.setFill(Color.rgb(
                            100 + random.nextInt(155),
                            100 + random.nextInt(155),
                            100 + random.nextInt(155),
                            0.7
                    ));
                }

                element = circle;
            }

            container.getChildren().add(element);
            animatedElements.add(element);
        }

        // Here we could add actual game image elements if we had them loaded
        // For now we'll just add some placeholder shapes that look like ship parts

        // Add some rectangles that look like ship components
        for (int i = 0; i < 5; i++) {
            Rectangle shipPart = new Rectangle(
                    random.nextDouble() * 600 + 100,
                    random.nextDouble() * 400 + 100,
                    random.nextDouble() * 30 + 20,
                    random.nextDouble() * 30 + 20
            );

            shipPart.setFill(Color.rgb(
                    200 + random.nextInt(55),
                    130 + random.nextInt(125),
                    random.nextInt(100),
                    0.8
            ));

            shipPart.setArcWidth(10);
            shipPart.setArcHeight(10);
            shipPart.setRotate(random.nextDouble() * 360);
            shipPart.setEffect(new Glow(0.3));

            container.getChildren().add(shipPart);
            animatedElements.add(shipPart);
        }
    }

    private void startAnimations() {
        animation = new ParallelTransition();
        Random random = new Random();

        // Create animations for each element
        for (Node element : animatedElements) {
            // Create a floating motion
            TranslateTransition translate = new TranslateTransition(
                    Duration.seconds(random.nextDouble() * 15 + 10),
                    element
            );
            translate.setByX(random.nextDouble() * 70 - 35);
            translate.setByY(random.nextDouble() * 70 - 35);
            translate.setCycleCount(TranslateTransition.INDEFINITE);
            translate.setAutoReverse(true);

            // Create a rotation if the element is not a circle
            if (!(element instanceof Circle)) {
                RotateTransition rotate = new RotateTransition(
                        Duration.seconds(random.nextDouble() * 20 + 15),
                        element
                );
                rotate.setByAngle(random.nextDouble() * 720 - 360);
                rotate.setCycleCount(RotateTransition.INDEFINITE);
                rotate.setAutoReverse(true);

                animation.getChildren().add(rotate);
            }

            // Create a fade effect for some elements
            if (random.nextBoolean()) {
                FadeTransition fade = new FadeTransition(
                        Duration.seconds(random.nextDouble() * 8 + 4),
                        element
                );
                fade.setFromValue(element.getOpacity());
                fade.setToValue(element.getOpacity() * 0.5);
                fade.setCycleCount(FadeTransition.INDEFINITE);
                fade.setAutoReverse(true);

                animation.getChildren().add(fade);
            }

            animation.getChildren().add(translate);
        }

        // Start the animation
        animation.play();
    }

    private VBox createContentBox() {
        VBox box = new VBox(30);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));
        box.setMaxWidth(550);

        // Create a semi-transparent panel background
        Rectangle bgRect = new Rectangle(550, 450);
        bgRect.setArcWidth(30);
        bgRect.setArcHeight(30);
        bgRect.setFill(Color.rgb(20, 30, 60, 0.8));
        bgRect.setStroke(Color.LIGHTBLUE);
        bgRect.setStrokeWidth(2);
        bgRect.setEffect(new DropShadow(15, Color.BLUE));

        StackPane containerWithBg = new StackPane(bgRect, box);
        StackPane.setMargin(box, new Insets(20));

        // Replace the VBox with the StackPane to include the background
        // But we'll still return the VBox for content to be added to
        mainContainer.setCenter(containerWithBg);

        return box;
    }

    private VBox createTitleBox() {
        VBox titleBox = new VBox(10);
        titleBox.setAlignment(Pos.CENTER);

        // In a real implementation, here we would add the game logo:
//         ImageView logoView = new ImageView(new Image("/Images/WaitingState/box.png"));
//         logoView.setFitWidth(400);
//         logoView.setPreserveRatio(true);
//         titleBox.getChildren().add(logoView);

        // For now, let's create a text-based title
        Text gameTitle = new Text("GALAXY TRUCKER");
        gameTitle.setFont(Font.font("System", FontWeight.BOLD, 36));
        gameTitle.setFill(Color.YELLOW);
        gameTitle.setStroke(Color.ORANGE);
        gameTitle.setStrokeWidth(1.5);
        gameTitle.setEffect(new DropShadow(10, Color.rgb(255, 150, 0)));

        Text waitingText = new Text("WAITING FOR PLAYERS");
        waitingText.setFont(Font.font("System", FontWeight.MEDIUM, 18));
        waitingText.setFill(Color.LIGHTBLUE);
        waitingText.setEffect(new DropShadow(5, Color.BLUE));

        titleBox.getChildren().addAll(gameTitle, waitingText);
        return titleBox;
    }

    private ListView<String> createStylizedPlayerList() {
        ListView<String> list = new ListView<>();
        list.setPrefHeight(200);
        list.setPrefWidth(350);

        // Apply custom styling
        list.setStyle(
                "-fx-background-color: rgba(0, 20, 50, 0.7);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #29B6F6;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 10;" +
                        "-fx-control-inner-background: transparent;" +
                        "-fx-font-size: 14px;" +
                        "-fx-text-fill: white;"
        );

        return list;
    }


    private Button createStartButton() {
        Button button = new Button("LAUNCH MISSION");
        button.setOnAction(e -> onStartGame());
        button.setPrefWidth(220);
        button.setPrefHeight(50);

        // Apply styling
        button.setStyle(
                "-fx-background-color: linear-gradient(#4CAF50, #2E7D32);" +
                        "-fx-background-radius: 25;" +
                        "-fx-border-color: #81C784;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 25;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 16px;"
        );

        // Add drop shadow
        DropShadow shadow = new DropShadow(10, Color.rgb(0, 100, 0));
        button.setEffect(shadow);

        // Hover effects
        button.setOnMouseEntered(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(#66BB6A, #388E3C);" +
                            "-fx-background-radius: 25;" +
                            "-fx-border-color: #A5D6A7;" +
                            "-fx-border-width: 2;" +
                            "-fx-border-radius: 25;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 16px;"
            );

            shadow.setRadius(15);
            button.setEffect(shadow);
        });

        button.setOnMouseExited(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(#4CAF50, #2E7D32);" +
                            "-fx-background-radius: 25;" +
                            "-fx-border-color: #81C784;" +
                            "-fx-border-width: 2;" +
                            "-fx-border-radius: 25;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 16px;"
            );

            shadow.setRadius(10);
            button.setEffect(shadow);
        });

        // Initially disable
        button.setDisable(true);

        return button;
    }

    @Override
    public void updateState() {
        updatePlayers();
    }

    @Override
    public void updatePlayers() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        List<String> players = (List<String>) localModel.get("players");

        playerList.getItems().clear();

        if (players != null && !players.isEmpty()) {
            // Add emoji spaceship/astronaut icon for each player
            for (String player : players) {
                playerList.getItems().add("👨‍🚀 " + player);
            }

            int playerCount = players.size();

            // Update player count message
            if (playerCount < 2) {
                playerCountLabel.setText("Need " + (2 - playerCount) + " more space traveler" +
                        (2 - playerCount > 1 ? "s" : "") + " to embark!");
                playerCountLabel.setTextFill(Color.ORANGE);

                // Disable start button
                startGameButton.setDisable(true);
                startGameButton.setOpacity(0.6);
            } else {
                playerCountLabel.setText("Crew assembled! Ready for launch with " + playerCount + " astronauts!");
                playerCountLabel.setTextFill(Color.LIGHTGREEN);

                // Enable start button
                startGameButton.setDisable(false);
                startGameButton.setOpacity(1.0);

                // Add glow effect to enabled button
                Glow glow = new Glow(0.5);
                DropShadow shadow = new DropShadow(10, Color.GREEN);
                shadow.setInput(glow);
                startGameButton.setEffect(shadow);
            }
        } else {
            playerCountLabel.setText("Awaiting space travelers...");
            playerCountLabel.setTextFill(Color.SILVER);
            startGameButton.setDisable(true);
            startGameButton.setOpacity(0.5);
        }
    }

    /**
     * Metodo pubblico che può essere chiamato da GameGUI per disabilitare il bottone di lancio
     * @param message Il messaggio da mostrare
     */
    @Override
    public void disableLaunchButton(String message) {
        javafx.application.Platform.runLater(() -> {
            startGameButton.setDisable(true);
            startGameButton.setOpacity(0.6);
            playerCountLabel.setText(message);
            playerCountLabel.setTextFill(Color.YELLOW);
            
            // Cambia l'effetto del bottone per indicare chiaramente che è disabilitato
            DropShadow shadow = new DropShadow(5, Color.GRAY);
            startGameButton.setEffect(shadow);
        });
    }

    private void onStartGame() {
        // Add a launch effect
        FadeTransition fade = new FadeTransition(Duration.seconds(0.5), mainContainer);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setOnFinished(e -> gameGUI.processCommand("startGame"));
        fade.play();
    }

    @Override
    public void handleModelUpdate(String key, Object value) {
        if ("players".equals(key)) {
            updatePlayers();
        }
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