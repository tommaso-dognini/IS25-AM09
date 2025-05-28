package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.DialogHelper;
import it.polimi.ingsw.is25am09.Client.GameGUI;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.util.*;

public class RewardPane extends GameStatePane {
    private final Text winnersTitleText;
    private final VBox winnersListBox;
    private final Text rewardsTitleText;
    private final VBox rewardsInfoBox;
    private final Text instructionText;
    private final ListView<String> playersListView;
    private final Button chooseBestShipButton;
    private final BorderPane mainContainer;
    private final List<Node> animatedElements = new ArrayList<>();
    private ParallelTransition animation;
    private boolean hasVoted = false;

    // Trophies and medals for visual interest
    private final List<Node> trophyElements = new ArrayList<>();

    public RewardPane(GameGUI gameGUI) {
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

        // Create instruction text
        instructionText = new Text("The race is over! Choose the player with the best designed spacecraft to award additional cosmic credits.");
        instructionText.setFont(Font.font("System", FontWeight.NORMAL, 16));
        instructionText.setFill(Color.WHITE);
        instructionText.setWrappingWidth(750);
        instructionText.setTextAlignment(TextAlignment.CENTER);

        // Style the instruction panel
        VBox instructionBox = new VBox(instructionText);
        instructionBox.setPadding(new Insets(15));
        instructionBox.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-background-radius: 10; -fx-border-color: #29B6F6; -fx-border-width: 1; -fx-border-radius: 10;");
        instructionBox.setEffect(new DropShadow(5, Color.rgb(0, 150, 255, 0.6)));

        // Create winners section
        winnersTitleText = new Text("WINNERS");
        winnersTitleText.setFont(Font.font("System", FontWeight.BOLD, 20));
        winnersTitleText.setFill(Color.GOLD);
        winnersTitleText.setEffect(new DropShadow(5, Color.ORANGE));

        HBox winnersTitleBox = new HBox(winnersTitleText);
        winnersTitleBox.setAlignment(Pos.CENTER);
        winnersTitleBox.setPadding(new Insets(10, 0, 5, 0));

        // Winners content
        winnersListBox = new VBox(10);
        winnersListBox.setPadding(new Insets(15));
        winnersListBox.setAlignment(Pos.TOP_CENTER);
        winnersListBox.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-background-radius: 10; -fx-border-color: #FFD700; -fx-border-width: 2; -fx-border-radius: 10;");
        winnersListBox.setEffect(new DropShadow(10, Color.rgb(255, 215, 0, 0.6)));

        // Create rewards section
        rewardsTitleText = new Text("REWARDS");
        rewardsTitleText.setFont(Font.font("System", FontWeight.BOLD, 20));
        rewardsTitleText.setFill(Color.LIGHTGREEN);
        rewardsTitleText.setEffect(new DropShadow(5, Color.GREEN));

        HBox rewardsTitleBox = new HBox(rewardsTitleText);
        rewardsTitleBox.setAlignment(Pos.CENTER);
        rewardsTitleBox.setPadding(new Insets(10, 0, 5, 0));

        // Rewards content
        rewardsInfoBox = new VBox(10);
        rewardsInfoBox.setPadding(new Insets(15));
        rewardsInfoBox.setAlignment(Pos.TOP_CENTER);
        rewardsInfoBox.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-background-radius: 10; -fx-border-color: #4CAF50; -fx-border-width: 2; -fx-border-radius: 10;");
        rewardsInfoBox.setEffect(new DropShadow(10, Color.rgb(0, 150, 0, 0.6)));

        // Create best ship selection section
        Text selectionTitleText = new Text("SELECT BEST SPACECRAFT");
        selectionTitleText.setFont(Font.font("System", FontWeight.BOLD, 20));
        selectionTitleText.setFill(Color.LIGHTSKYBLUE);
        selectionTitleText.setEffect(new DropShadow(5, Color.BLUE));

        HBox selectionTitleBox = new HBox(selectionTitleText);
        selectionTitleBox.setAlignment(Pos.CENTER);
        selectionTitleBox.setPadding(new Insets(10, 0, 5, 0));

        // Players list with custom styling
        playersListView = createStylizedPlayersList();

        // Selection button
        chooseBestShipButton = createStylizedButton("Award Best Ship Credits", e -> onChooseBestShip());

        // Selection content
        VBox selectionBox = new VBox(15);
        selectionBox.setPadding(new Insets(15));
        selectionBox.setAlignment(Pos.TOP_CENTER);
        selectionBox.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-background-radius: 10; -fx-border-color: #2196F3; -fx-border-width: 2; -fx-border-radius: 10;");
        selectionBox.getChildren().addAll(playersListView, chooseBestShipButton);
        selectionBox.setEffect(new DropShadow(10, Color.rgb(0, 100, 255, 0.6)));

        // Combine all sections into a VBox
        VBox leftContent = new VBox(15);
        leftContent.setAlignment(Pos.CENTER);
        leftContent.setPadding(new Insets(10));
        leftContent.getChildren().addAll(winnersTitleBox, winnersListBox, rewardsTitleBox, rewardsInfoBox);

        VBox rightContent = new VBox(15);
        rightContent.setAlignment(Pos.CENTER);
        rightContent.setPadding(new Insets(10));
        rightContent.getChildren().addAll(selectionTitleBox, selectionBox);

        // Create horizontal layout
        HBox contentSplit = new HBox(20);
        contentSplit.setAlignment(Pos.CENTER);
        contentSplit.setPadding(new Insets(10));
        contentSplit.getChildren().addAll(leftContent, rightContent);

        // Create the trophy display above the split
        VBox trophyDisplay = createTrophyDisplay();

        // Create the central content area
        VBox centralContent = new VBox(20, instructionBox, trophyDisplay, contentSplit);
        centralContent.setAlignment(Pos.CENTER);
        centralContent.setPadding(new Insets(15));

        // Centra tutto il contenuto inserendolo in uno StackPane
        StackPane centeredContent = new StackPane(centralContent);
        centeredContent.setAlignment(Pos.CENTER);

        // Create a scroll pane for the entire content
        ScrollPane mainScrollPane = new ScrollPane(centeredContent);
        mainScrollPane.setFitToWidth(true);
        mainScrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        mainScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        mainScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        mainContainer.setCenter(mainScrollPane);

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
                new Stop(0.5, Color.rgb(20, 20, 70)),
                new Stop(1, Color.rgb(5, 5, 20))
        };

        LinearGradient gradient = new LinearGradient(0, 0, 1, 1, true, null, stops);
        return new Background(new BackgroundFill(gradient, CornerRadii.EMPTY, Insets.EMPTY));
    }

    private HBox createTitleBar() {
        HBox titleBar = new HBox();
        titleBar.setAlignment(Pos.CENTER);
        titleBar.setPadding(new Insets(15));
        titleBar.setStyle("-fx-background-color: rgba(20, 30, 60, 0.8);");

        Text title = new Text("MISSION COMPLETE - REWARDS PHASE");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setFill(Color.YELLOW);
        title.setStroke(Color.ORANGE);
        title.setStrokeWidth(1.5);
        title.setEffect(new DropShadow(10, Color.rgb(255, 150, 0)));

        titleBar.getChildren().add(title);
        return titleBar;
    }

    private ListView<String> createStylizedPlayersList() {
        ListView<String> listView = new ListView<>();
        listView.setPrefHeight(200);
        listView.setPrefWidth(350);

        // Styling
        listView.setStyle(
                "-fx-background-color: rgba(0, 20, 50, 0.7);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #2196F3;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;" +
                        "-fx-control-inner-background: transparent;" +
                        "-fx-font-size: 14px;"
        );

        // Custom cell factory for better styling
        listView.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                } else {
                    setText(null);

                    // Create a better styled cell with an icon
                    HBox cellBox = new HBox(10);
                    cellBox.setAlignment(Pos.CENTER_LEFT);
                    cellBox.setPadding(new Insets(5));

                    // Spaceship icon
                    Circle shipIcon = new Circle(10, Color.LIGHTBLUE);

                    // Text with player name
                    Label nameLabel = new Label(item);
                    nameLabel.setTextFill(Color.WHITE);
                    nameLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));

                    cellBox.getChildren().addAll(shipIcon, nameLabel);

                    setGraphic(cellBox);

                    // Hover effect
                    cellBox.setOnMouseEntered(e -> {
                        cellBox.setStyle("-fx-background-color: rgba(33, 150, 243, 0.3);");
                        shipIcon.setFill(Color.LIGHTCYAN);
                    });

                    cellBox.setOnMouseExited(e -> {
                        cellBox.setStyle("");
                        shipIcon.setFill(Color.LIGHTBLUE);
                    });

                    // Selection style
                    selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
                        if (isNowSelected) {
                            cellBox.setStyle("-fx-background-color: rgba(33, 150, 243, 0.5);");
                            nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
                            shipIcon.setFill(Color.CYAN);
                            shipIcon.setEffect(new Glow(0.5));
                        } else {
                            cellBox.setStyle("");
                            nameLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
                            shipIcon.setFill(Color.LIGHTBLUE);
                            shipIcon.setEffect(null);
                        }
                    });
                }
            }
        });

        return listView;
    }

    private Button createStylizedButton(String text, javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        Button button = new Button(text);
        button.setOnAction(action);
        button.setPrefWidth(250);
        button.setPrefHeight(40);

        // Apply styling
        button.setStyle(
                "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                        "-fx-background-radius: 15; " +
                        "-fx-border-color: #81C784; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 15; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold;");

        // Add drop shadow
        DropShadow shadow = new DropShadow(5, Color.rgb(0, 100, 0));
        button.setEffect(shadow);

        // Hover effects
        button.setOnMouseEntered(e -> {
            button.setStyle("-fx-background-color: linear-gradient(#66BB6A, #388E3C); " +
                    "-fx-background-radius: 15; " +
                    "-fx-border-color: #A5D6A7; " +
                    "-fx-border-width: 1; " +
                    "-fx-border-radius: 15; " +
                    "-fx-text-fill: white; " +
                    "-fx-font-weight: bold;");
            shadow.setRadius(8);
            button.setEffect(shadow);
        });

        button.setOnMouseExited(e -> {
            button.setStyle("-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                    "-fx-background-radius: 15; " +
                    "-fx-border-color: #81C784; " +
                    "-fx-border-width: 1; " +
                    "-fx-border-radius: 15; " +
                    "-fx-text-fill: white; " +
                    "-fx-font-weight: bold;");
            shadow.setRadius(5);
            button.setEffect(shadow);
        });

        return button;
    }

    private VBox createTrophyDisplay() {
        VBox trophyBox = new VBox(10);
        trophyBox.setAlignment(Pos.CENTER);
        trophyBox.setPadding(new Insets(15));

        // Trophy title
        Text trophyTitle = new Text("GALAXY TRUCKER HALL OF FAME");
        trophyTitle.setFont(Font.font("System", FontWeight.BOLD, 22));
        trophyTitle.setFill(Color.GOLD);
        trophyTitle.setStroke(Color.ORANGERED);
        trophyTitle.setStrokeWidth(0.5);
        trophyTitle.setEffect(new DropShadow(5, Color.ORANGE));

        // Trophy icons container
        HBox trophies = new HBox(30);
        trophies.setAlignment(Pos.CENTER);
        trophies.setPadding(new Insets(10));

        // Create trophy elements
        Node goldTrophy = createTrophy(Color.GOLD, 1);
        Node silverTrophy = createTrophy(Color.SILVER, 2);
        Node bronzeTrophy = createTrophy(Color.SANDYBROWN, 3);

        trophies.getChildren().addAll(silverTrophy, goldTrophy, bronzeTrophy);

        // Add elements to trophy display
        trophyBox.getChildren().addAll(trophyTitle, trophies);

        return trophyBox;
    }

    private Node createTrophy(Color color, int place) {
        VBox trophyBox = new VBox(5);
        trophyBox.setAlignment(Pos.CENTER);

        // Trophy cup
        Rectangle base = new Rectangle(30, 10);
        base.setFill(color);

        Rectangle stem = new Rectangle(10, 20);
        stem.setFill(color);
        stem.setTranslateX(10);

        Rectangle cup = new Rectangle(40, 30);
        cup.setFill(color);
        cup.setTranslateY(-20);
        cup.setArcWidth(20);
        cup.setArcHeight(20);

        StackPane trophy = new StackPane();
        trophy.getChildren().addAll(base, stem, cup);

        // Place number
        Label placeLabel = new Label("" + place);
        placeLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        placeLabel.setTextFill(Color.WHITE);

        // Add to VBox
        trophyBox.getChildren().addAll(trophy, placeLabel);

        // Add glow effect
        trophy.setEffect(new Glow(0.6));

        // Add to animated elements
        trophyElements.add(trophy);

        return trophyBox;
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

        // Add reward-themed elements like coins and small treasure chests
        for (int i = 0; i < 10; i++) {
            Node element;

            // Create either a coin or treasure element
            if (random.nextBoolean()) {
                // Coin
                Circle coin = new Circle(
                        random.nextDouble() * 700 + 50,
                        random.nextDouble() * 500 + 50,
                        random.nextDouble() * 8 + 5
                );

                coin.setFill(Color.GOLD);
                coin.setStroke(Color.ORANGE);
                coin.setStrokeWidth(1.2);
                coin.setOpacity(0.7);

                element = coin;
            } else {
                // Small chest/box
                Rectangle chest = new Rectangle(
                        random.nextDouble() * 700 + 50,
                        random.nextDouble() * 500 + 50,
                        random.nextDouble() * 15 + 10,
                        random.nextDouble() * 10 + 8
                );

                chest.setFill(Color.rgb(139, 69, 19, 0.7)); // Brown
                chest.setStroke(Color.GOLD);
                chest.setStrokeWidth(1);
                chest.setArcWidth(5);
                chest.setArcHeight(5);

                element = chest;
            }

            container.getChildren().add(element);
            animatedElements.add(element);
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

        // Trophy elements animations
        for (Node element : trophyElements) {
            // Create a subtle pulsating effect
            ScaleTransition scale = new ScaleTransition(
                    Duration.seconds(random.nextDouble() * 2 + 1),
                    element
            );
            scale.setFromX(1.0);
            scale.setFromY(1.0);
            scale.setToX(1.1);
            scale.setToY(1.1);
            scale.setCycleCount(ScaleTransition.INDEFINITE);
            scale.setAutoReverse(true);

            // Add glow effect that changes intensity
            Glow glow = new Glow(0.5);
            element.setEffect(glow);

            Timeline glowTimeline = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(glow.levelProperty(), 0.3)),
                    new KeyFrame(Duration.seconds(random.nextDouble() * 2 + 1), new KeyValue(glow.levelProperty(), 0.8))
            );
            glowTimeline.setCycleCount(Timeline.INDEFINITE);
            glowTimeline.setAutoReverse(true);

            animation.getChildren().addAll(scale);
            glowTimeline.play();
        }

        // Start the animation
        animation.play();
    }

    @Override
    public void updateState() {
        updateWinners();
        updateRewards();
        updatePlayer();

        // Update instruction text based on game state
        updateInstructionText();
        chooseBestShipButton.setDisable(hasVoted);
        chooseBestShipButton.setOpacity(hasVoted ? 0.6 : 1.0);

        if (hasVoted) {
            chooseBestShipButton.setText("Vote Already Cast");
        } else {
            chooseBestShipButton.setText("Award Best Ship Credits");
        }
    }

    private boolean hasPlayerAlreadyVoted() {
        // ✅ Questo dovrebbe essere tracciato nel model o dedotto dai messaggi ricevuti
        // Per ora usiamo una variabile locale, ma idealmente dovrebbe venire dal server
        Map<String, Object> localModel = gameGUI.getLocalModel();
        Object votedPlayers = localModel.get("players_who_voted");

        if (votedPlayers instanceof List) {
            List<?> voted = (List<?>) votedPlayers;
            return voted.contains(gameGUI.getPlayerName());
        }

        return false; // Se non abbiamo l'informazione, assumiamo che non abbia votato
    }

    private void updateInstructionText() {
        if (hasVoted) {
            instructionText.setText("You have cast your vote! Waiting for other players to vote for the best spacecraft design.");
            instructionText.setFill(Color.LIGHTGRAY);
        } else {
            instructionText.setText("The race is over! Choose the player with the best designed spacecraft to award additional cosmic credits.");
            instructionText.setFill(Color.WHITE);
        }
    }

    @Override
    public void handleModelUpdate(String key, Object value) {
        if ("players".equals(key) || "all_players".equals(key) ||
                "flightboard_positions".equals(key) ||
                "reward_for_winners".equals(key) ||
                "reward_for_best_ship".equals(key) ||
                "players_who_voted".equals(key) ||  // ✅ Nuovo: traccia chi ha votato
                "voting_results".equals(key)) {     // ✅ Nuovo: risultati del voto
            updateState();
        }

        // ✅ Gestisci messaggi di shutdown del gioco
        if ("game_ending".equals(key) && Boolean.TRUE.equals(value)) {
            handleGameEnding();
        }
    }

    private void handleGameEnding() {
        Platform.runLater(() -> {
            // Disabilita tutte le interazioni
            chooseBestShipButton.setDisable(true);
            playersListView.setDisable(true);

            // Mostra messaggio di fine gioco
            instructionText.setText("🎉 Game completed! Final results have been calculated. The game will close automatically.");
            instructionText.setFill(Color.GOLD);

            // Crea effetto finale più elaborato
            createFinalCelebrationEffect();
        });
    }

    private void createFinalCelebrationEffect() {
        // ✅ Effetto di celebrazione finale più elaborato
        Pane celebrationPane = new Pane();
        celebrationPane.setPrefSize(mainContainer.getWidth(), mainContainer.getHeight());
        celebrationPane.setMouseTransparent(true);
        mainContainer.getChildren().add(celebrationPane);

        // Crea fuochi d'artificio
        Random random = new Random();
        for (int i = 0; i < 200; i++) {
            Circle firework = new Circle(
                    random.nextDouble() * mainContainer.getWidth(),
                    random.nextDouble() * mainContainer.getHeight(),
                    random.nextDouble() * 5 + 2
            );

            firework.setFill(Color.rgb(
                    random.nextInt(255),
                    random.nextInt(255),
                    random.nextInt(255),
                    0.8
            ));

            celebrationPane.getChildren().add(firework);

            // Animazione esplosiva
            ScaleTransition scale = new ScaleTransition(Duration.seconds(2), firework);
            scale.setFromX(0.1);
            scale.setFromY(0.1);
            scale.setToX(random.nextDouble() * 3 + 1);
            scale.setToY(random.nextDouble() * 3 + 1);

            FadeTransition fade = new FadeTransition(Duration.seconds(3), firework);
            fade.setFromValue(0.8);
            fade.setToValue(0);

            ParallelTransition fireworkAnim = new ParallelTransition(scale, fade);
            fireworkAnim.setDelay(Duration.seconds(random.nextDouble() * 5));
            fireworkAnim.play();
        }

        // Testo di congratulazioni
        Text congratsText = new Text("🎉 GAME COMPLETE 🎉");
        congratsText.setFont(Font.font("System", FontWeight.BOLD, 48));
        congratsText.setFill(Color.GOLD);
        congratsText.setStroke(Color.ORANGE);
        congratsText.setStrokeWidth(2);
        congratsText.setEffect(new DropShadow(10, Color.rgb(255, 150, 0)));

        congratsText.setX(mainContainer.getWidth() / 2 - 200);
        congratsText.setY(mainContainer.getHeight() / 2);

        celebrationPane.getChildren().add(congratsText);

        // Animazione del testo
        ScaleTransition textScale = new ScaleTransition(Duration.seconds(2), congratsText);
        textScale.setFromX(0);
        textScale.setFromY(0);
        textScale.setToX(1);
        textScale.setToY(1);
        textScale.play();
    }


    private void updateWinners() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        winnersListBox.getChildren().clear();

        Object flightboardPositionsObj = localModel.get("flightboard_positions");

        if (flightboardPositionsObj instanceof Map) {
            Map<String, Integer> positions = (Map<String, Integer>) flightboardPositionsObj;

            if (positions.isEmpty()) {
                Label noWinnersLabel = new Label("Race winners not determined yet");
                noWinnersLabel.setTextFill(Color.LIGHTGRAY);
                winnersListBox.getChildren().add(noWinnersLabel);
            } else {
                // Sort players by position
                List<Map.Entry<String, Integer>> sortedEntries = new ArrayList<>(positions.entrySet());
                sortedEntries.sort(Map.Entry.comparingByValue());

                // Create entry for each position
                int rank = 1;
                for (Map.Entry<String, Integer> entry : sortedEntries) {
                    HBox winnerEntry = createWinnerEntry(rank, entry.getKey(), entry.getValue());
                    winnersListBox.getChildren().add(winnerEntry);
                    rank++;
                }
            }
        } else {
            Label formatErrorLabel = new Label("Position data format not recognized");
            formatErrorLabel.setTextFill(Color.ORANGE);
            winnersListBox.getChildren().add(formatErrorLabel);
        }
    }

    private HBox createWinnerEntry(int rank, String playerName, int position) {
        HBox entry = new HBox(10);
        entry.setAlignment(Pos.CENTER_LEFT);
        entry.setPadding(new Insets(5));

        // Medal based on rank
        Node medal = createPositionMedal(rank);

        // Player name and position
        VBox playerInfo = new VBox(3);

        Label nameLabel = new Label(playerName);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        nameLabel.setTextFill(Color.WHITE);

        Label positionLabel = new Label("Position: " + position);
        positionLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        positionLabel.setTextFill(Color.LIGHTGRAY);

        playerInfo.getChildren().addAll(nameLabel, positionLabel);

        // If this is the current player, highlight
        String currentPlayerName = gameGUI.getPlayerName();
        if (playerName.equals(currentPlayerName)) {
            entry.setStyle("-fx-background-color: rgba(255, 215, 0, 0.2); -fx-background-radius: 5;");
            nameLabel.setText(playerName + " (YOU)");
        }

        entry.getChildren().addAll(medal, playerInfo);
        return entry;
    }

    private Node createPositionMedal(int position) {
        Circle medal = new Circle(15);

        // Set color based on position
        if (position == 1) {
            medal.setFill(Color.GOLD);
            medal.setStroke(Color.ORANGE);
        } else if (position == 2) {
            medal.setFill(Color.SILVER);
            medal.setStroke(Color.GRAY);
        } else if (position == 3) {
            medal.setFill(Color.SANDYBROWN);
            medal.setStroke(Color.SADDLEBROWN);
        } else {
            medal.setFill(Color.LIGHTSLATEGRAY);
            medal.setStroke(Color.DARKGRAY);
        }

        medal.setStrokeWidth(2);

        // Position number
        Label posLabel = new Label(String.valueOf(position));
        posLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        posLabel.setTextFill(Color.WHITE);

        StackPane medalStack = new StackPane(medal, posLabel);

        // Add glow effect for top 3
        if (position <= 3) {
            medal.setEffect(new Glow(0.5));
        }

        return medalStack;
    }

    private void updateRewards() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        rewardsInfoBox.getChildren().clear();

        Object rewardForWinners = localModel.get("reward_for_winners");
        Object rewardForBestShip = localModel.get("reward_for_best_ship");

        // Winners reward
        HBox winnersRewardBox = new HBox(10);
        winnersRewardBox.setAlignment(Pos.CENTER_LEFT);
        winnersRewardBox.setPadding(new Insets(5));

        Circle trophyIcon = new Circle(12, Color.GOLD);
        trophyIcon.setStroke(Color.ORANGE);
        trophyIcon.setStrokeWidth(1.5);

        VBox winnerRewardInfo = new VBox(3);

        Label winnerLabel = new Label("Winners' Reward:");
        winnerLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        winnerLabel.setTextFill(Color.WHITE);

        Label winnerValueLabel = new Label(rewardForWinners != null ? rewardForWinners.toString() : "Not determined yet");
        winnerValueLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        winnerValueLabel.setTextFill(Color.LIGHTGREEN);

        winnerRewardInfo.getChildren().addAll(winnerLabel, winnerValueLabel);
        winnersRewardBox.getChildren().addAll(trophyIcon, winnerRewardInfo);

        // Best ship reward
        HBox bestShipRewardBox = new HBox(10);
        bestShipRewardBox.setAlignment(Pos.CENTER_LEFT);
        bestShipRewardBox.setPadding(new Insets(5));

        Circle medalIcon = new Circle(12, Color.SILVER);
        medalIcon.setStroke(Color.GRAY);
        medalIcon.setStrokeWidth(1.5);

        VBox bestShipRewardInfo = new VBox(3);

        Label bestShipLabel = new Label("Best Ship Award:");
        bestShipLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        bestShipLabel.setTextFill(Color.WHITE);

        Label bestShipValueLabel = new Label(rewardForBestShip != null ? rewardForBestShip.toString() : "Not determined yet");
        bestShipValueLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        bestShipValueLabel.setTextFill(Color.LIGHTGREEN);

        bestShipRewardInfo.getChildren().addAll(bestShipLabel, bestShipValueLabel);
        bestShipRewardBox.getChildren().addAll(medalIcon, bestShipRewardInfo);

        // Add reward boxes to container
        rewardsInfoBox.getChildren().addAll(
                winnersRewardBox,
                new Separator(),
                bestShipRewardBox
        );
    }

    private void updatePlayer() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        Object playersObj = localModel.get("all_players");

        playersListView.getItems().clear();

        if (playersObj instanceof List) {
            List<?> players = (List<?>) playersObj;

            for (Object player : players) {
                if (player instanceof String) {
                    playersListView.getItems().add((String) player);
                }
            }
        }
    }

    private void onChooseBestShip() {
        String selectedPlayer = playersListView.getSelectionModel().getSelectedItem();

        if (selectedPlayer == null || selectedPlayer.isEmpty()) {
            // Use Platform.runLater to show error outside of animation cycle
            Platform.runLater(() -> gameGUI.showError("Please select a player's spacecraft to award the best design prize"));
            return;
        }

        // Check if already voted
        if (hasVoted) {
            Platform.runLater(() -> gameGUI.showError("You have already cast your vote!"));
            return;
        }

        // Set voted flag immediately
        hasVoted = true;

        // Update UI
        chooseBestShipButton.setDisable(true);
        chooseBestShipButton.setText("Voting...");
        updateInstructionText();

        // Create celebration effect
        createCelebrationEffect();

        // Process command after a delay, but don't use animation handlers directly
        // Instead, schedule it separately with Platform.runLater
        new Thread(() -> {
            try {
                // Wait a bit for visual effect
                Thread.sleep(800);

                // Use Platform.runLater to run UI updates and game commands on JavaFX thread
                Platform.runLater(() -> {
                    gameGUI.processCommand("chooseBestShip", selectedPlayer);
                    chooseBestShipButton.setText("Vote Cast!");
                });
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }


    private void createCelebrationEffect() {
        // Find the selected item's cell
        int selectedIndex = playersListView.getSelectionModel().getSelectedIndex();
        if (selectedIndex < 0) return;

        // Create celebration effects
        Pane celebrationPane = new Pane();
        celebrationPane.setPrefSize(mainContainer.getWidth(), mainContainer.getHeight());
        celebrationPane.setMouseTransparent(true);

        mainContainer.getChildren().add(celebrationPane);

        // Create confetti
        Random random = new Random();
        for (int i = 0; i < 100; i++) {
            Rectangle confetti = new Rectangle(
                    random.nextDouble() * mainContainer.getWidth(),
                    -20,
                    random.nextDouble() * 10 + 5,
                    random.nextDouble() * 10 + 5
            );

            // Random colors for confetti
            confetti.setFill(Color.rgb(
                    random.nextInt(255),
                    random.nextInt(255),
                    random.nextInt(255)
            ));

            celebrationPane.getChildren().add(confetti);

            // Animate falling confetti
            TranslateTransition fall = new TranslateTransition(
                    Duration.seconds(random.nextDouble() * 3 + 2),
                    confetti
            );
            fall.setByY(mainContainer.getHeight() + 50);
            fall.setByX(random.nextDouble() * 200 - 100);

            RotateTransition spin = new RotateTransition(
                    Duration.seconds(random.nextDouble() * 2 + 1),
                    confetti
            );
            spin.setByAngle(random.nextDouble() * 720 - 360);
            spin.setCycleCount(2);

            ParallelTransition confettiAnim = new ParallelTransition(fall, spin);
            confettiAnim.play();
        }

        // Remove celebration after animation
        PauseTransition cleanup = new PauseTransition(Duration.seconds(5));
        cleanup.setOnFinished(e -> mainContainer.getChildren().remove(celebrationPane));
        cleanup.play();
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