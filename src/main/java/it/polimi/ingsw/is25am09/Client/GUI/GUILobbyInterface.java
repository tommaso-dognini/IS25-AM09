package it.polimi.ingsw.is25am09.Client.GUI;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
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
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

/**
 * The type Gui lobby interface.
 */
public class GUILobbyInterface {
    private final VirtualServer server;
    private String selectedGameId;
    private TextArea gamesListArea;
    private TextField gameNameField;
    private TextField joinGameField;
    private Button listButton, createButton, joinButton;
    private Stage stage;
    private CompletableFuture<String> resultFuture;
    private GameGUI gameGUI;

    private ComboBox<String> gameLevelChoice;

    // Animation elements
    private final List<Node> animatedElements = new ArrayList<>();
    private ParallelTransition animation;

    /**
     * Instantiates a new Gui lobby interface.
     *
     * @param server  the server
     * @param gameGUI the game gui
     */
    public GUILobbyInterface(VirtualServer server, GameGUI gameGUI) {
        this.server = server;
        this.selectedGameId = null;
        this.gameGUI = gameGUI;
        this.resultFuture = new CompletableFuture<>();
    }

    /**
     * Show lobby completable future.
     *
     * @param primaryStage the primary stage
     * @return the completable future
     */
    public CompletableFuture<String> showLobby(Stage primaryStage) {
        Platform.runLater(() -> {
            initializeUI(primaryStage);
            primaryStage.show();
        });

        return resultFuture;
    }

    private void initializeUI(Stage stage) {
        this.stage = stage;

        // Create main container with space background
        BorderPane mainContainer = new BorderPane();
        mainContainer.setBackground(createSpaceBackground());

        // Add animated stars and space elements
        Pane spaceElementsPane = new Pane();
        createStarsAndElements(spaceElementsPane);
        mainContainer.getChildren().add(spaceElementsPane);

        // Create title bar
        HBox titleBar = createTitleBar();
        mainContainer.setTop(titleBar);

        // Create main content
        VBox mainContent = createMainContent();

        // Center the content
        StackPane centeredContent = new StackPane(mainContent);
        centeredContent.setAlignment(Pos.CENTER);
        centeredContent.setPadding(new Insets(30));

        // Create scroll pane for the content
        ScrollPane scrollPane = new ScrollPane(centeredContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        mainContainer.setCenter(scrollPane);

        // Create scene
        Scene scene = new Scene(mainContainer, 800, 700);
        stage.setTitle("Galaxy Trucker - Mission Control");
        stage.setScene(scene);

        // Start animations
        startAnimations();

        // Auto-refresh games list
        listGames();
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

    /**
     * Gets selected game id.
     *
     * @return the selected game id
     */
    public String getSelectedGameId() {
        return selectedGameId;
    }

    private void createStarsAndElements(Pane container) {
        Random random = new Random();

        // Add stars
        for (int i = 0; i < 120; i++) {
            Circle star = new Circle(
                    random.nextDouble() * 800,
                    random.nextDouble() * 700,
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

        // Add space elements (space stations, ships)
        for (int i = 0; i < 15; i++) {
            Node element;

            // Create either a rectangle or circle element
            if (random.nextBoolean()) {
                Rectangle rect = new Rectangle(
                        random.nextDouble() * 750 + 25,
                        random.nextDouble() * 650 + 25,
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
                        random.nextDouble() * 750 + 25,
                        random.nextDouble() * 650 + 25,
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

        // Add some themed elements (space stations and ships)
        for (int i = 0; i < 8; i++) {
            // Create space station-like elements
            Rectangle station = new Rectangle(
                    random.nextDouble() * 600 + 100,
                    random.nextDouble() * 500 + 100,
                    random.nextDouble() * 25 + 15,
                    random.nextDouble() * 25 + 15
            );

            station.setFill(Color.rgb(
                    200 + random.nextInt(55),
                    130 + random.nextInt(125),
                    random.nextInt(100),
                    0.8
            ));

            station.setArcWidth(8);
            station.setArcHeight(8);
            station.setRotate(random.nextDouble() * 360);
            station.setEffect(new Glow(0.4));

            container.getChildren().add(station);
            animatedElements.add(station);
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

            // Create a rotation if the element is not a circle
            if (!(element instanceof Circle)) {
                RotateTransition rotate = new RotateTransition(
                        Duration.seconds(random.nextDouble() * 25 + 20),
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
                        Duration.seconds(random.nextDouble() * 10 + 5),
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
        titleBar.setPadding(new Insets(20));
        titleBar.setStyle("-fx-background-color: rgba(20, 30, 60, 0.8);");

        Text title = new Text("MISSION CONTROL CENTER");
        title.setFont(Font.font("System", FontWeight.BOLD, 32));
        title.setFill(Color.YELLOW);
        title.setStroke(Color.ORANGE);
        title.setStrokeWidth(1.5);
        title.setEffect(new DropShadow(10, Color.rgb(255, 150, 0)));

        Text subtitle = new Text("Select or Create Your Space Mission");
        subtitle.setFont(Font.font("System", FontWeight.NORMAL, 16));
        subtitle.setFill(Color.LIGHTBLUE);
        subtitle.setEffect(new DropShadow(5, Color.BLUE));

        VBox titleBox = new VBox(5);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.getChildren().addAll(title, subtitle);

        titleBar.getChildren().add(titleBox);
        return titleBar;
    }

    private VBox createMainContent() {
        VBox mainContent = new VBox(25);
        mainContent.setAlignment(Pos.CENTER);
        mainContent.setPadding(new Insets(20));
        mainContent.setMaxWidth(650);

        // Create games list section
        VBox gamesSection = createGamesListSection();

        // Create action sections in a horizontal layout
        HBox actionsLayout = new HBox(20);
        actionsLayout.setAlignment(Pos.CENTER);

        VBox createSection = createGameSection();
        VBox joinSection = createJoinSection();

        actionsLayout.getChildren().addAll(createSection, joinSection);

        mainContent.getChildren().addAll(gamesSection, actionsLayout);

        return mainContent;
    }

    private VBox createGamesListSection() {
        VBox section = new VBox(15);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(20));
        section.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.8); " +
                        "-fx-background-radius: 15; " +
                        "-fx-border-color: #29B6F6; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 15;"
        );
        section.setEffect(new DropShadow(10, Color.rgb(0, 150, 255, 0.6)));

        // Title
        Text title = new Text("ACTIVE MISSIONS");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));
        title.setFill(Color.LIGHTGREEN);
        title.setEffect(new DropShadow(5, Color.GREEN));

        // Games list area with custom styling
        gamesListArea = new TextArea();
        gamesListArea.setEditable(false);
        gamesListArea.setPrefRowCount(8);
        gamesListArea.setPrefWidth(580);
        gamesListArea.setWrapText(true);

        gamesListArea.setStyle(
                "-fx-control-inner-background: rgba(0, 20, 50, 0.8); " +
                        "-fx-background-color: rgba(0, 20, 50, 0.8); " +
                        "-fx-background-radius: 10; " +
                        "-fx-border-color: #1E88E5; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 10; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-size: 13px; " +
                        "-fx-font-family: 'Consolas', 'Courier New', monospace;"
        );

        // Refresh button
        listButton = createStyledButton("🔄 SCAN FOR MISSIONS", Color.rgb(66, 133, 244), e -> listGames());

        section.getChildren().addAll(title, gamesListArea, listButton);
        return section;
    }

    private VBox createGameSection() {
        VBox section = new VBox(15);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(20));
        section.setPrefWidth(300);
        section.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.8); " +
                        "-fx-background-radius: 15; " +
                        "-fx-border-color: #4CAF50; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 15;"
        );
        section.setEffect(new DropShadow(10, Color.rgb(0, 150, 0, 0.6)));

        // Title
        Text title = new Text("START NEW MISSION");
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        title.setFill(Color.LIGHTGREEN);
        title.setEffect(new DropShadow(5, Color.GREEN));
        title.setTextAlignment(TextAlignment.CENTER);

        // Instructions
        Text instructions = new Text("Create a new space mission and invite other astronauts to join your crew");
        instructions.setFont(Font.font("System", FontWeight.NORMAL, 12));
        instructions.setFill(Color.WHITE);
        instructions.setWrappingWidth(260);
        instructions.setTextAlignment(TextAlignment.CENTER);

        // Game name field
        gameNameField = createStyledTextField("Enter mission name...");

        gameLevelChoice = new ComboBox<>();
        gameLevelChoice.getItems().addAll("Level 1 - Learning Flight", "Level 2 - Standard Mission");
        gameLevelChoice.setValue("Level 1 - Learning Flight"); // Default
        gameLevelChoice.setPrefWidth(250);
        gameLevelChoice.setPrefHeight(40);
        gameLevelChoice.setStyle(
                "-fx-background-color: rgba(0, 20, 50, 0.8); " +
                        "-fx-background-radius: 10; " +
                        "-fx-border-color: #29B6F6; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 10; " +
                        "-fx-text-fill: white; " +  // Testo selezionato bianco
                        "-fx-font-size: 14px;"
        );

// AGGIUNGI: Stile per le celle del dropdown
        gameLevelChoice.setCellFactory(listView -> new javafx.scene.control.ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle(
                            "-fx-background-color: rgba(0, 20, 50, 0.9); " +
                                    "-fx-text-fill: white; " +
                                    "-fx-font-size: 14px;"
                    );
                }
            }
        });

// AGGIUNGI: Stile per la cella che mostra la selezione corrente (button cell)
        gameLevelChoice.setButtonCell(new javafx.scene.control.ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle(
                            "-fx-background-color: transparent; " +
                                    "-fx-text-fill: white; " +  // Questo è il più importante
                                    "-fx-font-size: 14px;"
                    );
                }
            }
        });

        // Create button
        createButton = createStyledButton("🚀 LAUNCH MISSION", Color.rgb(76, 175, 80), e -> createGame());

        section.getChildren().addAll(title, instructions, gameNameField, gameLevelChoice, createButton);
        return section;
    }

    private VBox createJoinSection() {
        VBox section = new VBox(15);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(20));
        section.setPrefWidth(300);
        section.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.8); " +
                        "-fx-background-radius: 15; " +
                        "-fx-border-color: #FF9800; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 15;"
        );
        section.setEffect(new DropShadow(10, Color.rgb(255, 150, 0, 0.6)));

        // Title
        Text title = new Text("JOIN EXISTING MISSION");
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        title.setFill(Color.ORANGE);
        title.setEffect(new DropShadow(5, Color.DARKORANGE));
        title.setTextAlignment(TextAlignment.CENTER);

        // Instructions
        Text instructions = new Text("Join an existing mission by entering the mission name from the list above");
        instructions.setFont(Font.font("System", FontWeight.NORMAL, 12));
        instructions.setFill(Color.WHITE);
        instructions.setWrappingWidth(260);
        instructions.setTextAlignment(TextAlignment.CENTER);

        // Join game field
        joinGameField = createStyledTextField("Enter mission name to join...");

        // Join button
        joinButton = createStyledButton("⚡ JOIN CREW", Color.rgb(255, 152, 0), e -> joinGame());

        section.getChildren().addAll(title, instructions, joinGameField, joinButton);
        return section;
    }

    private TextField createStyledTextField(String promptText) {
        TextField field = new TextField();
        field.setPromptText(promptText);
        field.setPrefWidth(250);
        field.setPrefHeight(40);

        field.setStyle(
                "-fx-background-color: rgba(0, 20, 50, 0.8); " +
                        "-fx-background-radius: 10; " +
                        "-fx-border-color: #29B6F6; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 10; " +
                        "-fx-text-fill: white; " +
                        "-fx-prompt-text-fill: lightgray; " +
                        "-fx-font-size: 14px; " +
                        "-fx-padding: 8;"
        );

        // Add focus effects
        field.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
            if (isFocused) {
                field.setStyle(
                        "-fx-background-color: rgba(0, 30, 60, 0.9); " +
                                "-fx-background-radius: 10; " +
                                "-fx-border-color: #40C4FF; " +
                                "-fx-border-width: 2; " +
                                "-fx-border-radius: 10; " +
                                "-fx-text-fill: white; " +
                                "-fx-prompt-text-fill: lightgray; " +
                                "-fx-font-size: 14px; " +
                                "-fx-padding: 8; " +
                                "-fx-effect: dropshadow(gaussian, #40C4FF, 10, 0, 0, 0);"
                );
            } else {
                field.setStyle(
                        "-fx-background-color: rgba(0, 20, 50, 0.8); " +
                                "-fx-background-radius: 10; " +
                                "-fx-border-color: #29B6F6; " +
                                "-fx-border-width: 2; " +
                                "-fx-border-radius: 10; " +
                                "-fx-text-fill: white; " +
                                "-fx-prompt-text-fill: lightgray; " +
                                "-fx-font-size: 14px; " +
                                "-fx-padding: 8;"
                );
            }
        });

        return field;
    }

    private Button createStyledButton(String text, Color baseColor, javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        Button button = new Button(text);
        button.setOnAction(action);
        button.setPrefWidth(220);
        button.setPrefHeight(45);

        // Convert Color to RGB strings for CSS
        String darkColor = String.format("rgb(%d, %d, %d)",
                (int)(baseColor.getRed() * 0.7 * 255),
                (int)(baseColor.getGreen() * 0.7 * 255),
                (int)(baseColor.getBlue() * 0.7 * 255));

        String lightColor = String.format("rgb(%d, %d, %d)",
                Math.min(255, (int)(baseColor.getRed() * 1.2 * 255)),
                Math.min(255, (int)(baseColor.getGreen() * 1.2 * 255)),
                Math.min(255, (int)(baseColor.getBlue() * 1.2 * 255)));

        String borderColor = String.format("rgb(%d, %d, %d)",
                Math.min(255, (int)(baseColor.getRed() * 1.5 * 255)),
                Math.min(255, (int)(baseColor.getGreen() * 1.5 * 255)),
                Math.min(255, (int)(baseColor.getBlue() * 1.5 * 255)));

        // Apply custom styling
        button.setStyle(
                "-fx-background-color: linear-gradient(" + lightColor + ", " + darkColor + "); " +
                        "-fx-background-radius: 20; " +
                        "-fx-border-color: " + borderColor + "; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 20; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 14px;"
        );

        // Add effect
        DropShadow shadow = new DropShadow(8, baseColor);
        button.setEffect(shadow);

        // Add hover effect
        button.setOnMouseEntered(e -> {
            String hoverLight = String.format("rgb(%d, %d, %d)",
                    Math.min(255, (int)(baseColor.getRed() * 1.4 * 255)),
                    Math.min(255, (int)(baseColor.getGreen() * 1.4 * 255)),
                    Math.min(255, (int)(baseColor.getBlue() * 1.4 * 255)));

            button.setStyle(
                    "-fx-background-color: linear-gradient(" + hoverLight + ", " + lightColor + "); " +
                            "-fx-background-radius: 20; " +
                            "-fx-border-color: " + borderColor + "; " +
                            "-fx-border-width: 2; " +
                            "-fx-border-radius: 20; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold; " +
                            "-fx-font-size: 14px;"
            );
            shadow.setRadius(12);
            button.setEffect(shadow);
        });

        button.setOnMouseExited(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(" + lightColor + ", " + darkColor + "); " +
                            "-fx-background-radius: 20; " +
                            "-fx-border-color: " + borderColor + "; " +
                            "-fx-border-width: 2; " +
                            "-fx-border-radius: 20; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold; " +
                            "-fx-font-size: 14px;"
            );
            shadow.setRadius(8);
            button.setEffect(shadow);
        });

        return button;
    }

    private void listGames() {
        try {
            GameMessage message = new GameMessage("listGames", null, gameGUI.getConnectionId());
            server.execute(message);
            gamesListArea.setText("🔍 Scanning space for active missions...");
        } catch (Exception e) {
            gamesListArea.setText("❌ Error scanning for missions: " + e.getMessage());
        }
    }

    private void createGame() {
        String gameName = gameNameField.getText().trim();
        if (gameName.isEmpty()) {
            Platform.runLater(() -> {
                DialogHelper.showErrorDialog("Error", "Mission name cannot be empty.");
            });
            return;
        }

        try {
            // Estrai il livello dalla scelta
            String levelChoice = gameLevelChoice.getValue();
            int gameLevel = 1; // Default
            if (levelChoice.contains("Level 2")) {
                gameLevel = 2;
            } else if (levelChoice.contains("Level 3")) {
                gameLevel = 3;
            }

            // MODIFICA: Usa i parameters invece di concatenare nel gameId
            GameMessage message = new GameMessage("createGame", gameName, gameGUI.getConnectionId());
            message.getParameters().put("gameLevel", gameLevel);

            server.execute(message);
            gameNameField.clear();
            gameLevelChoice.setValue("Level 1 - Learning Flight"); // Reset
        } catch (Exception e) {
            Platform.runLater(() -> {
                DialogHelper.showErrorDialog("Error", "Error creating mission: " + e.getMessage());
            });
        }
    }

    private void joinGame() {
        String gameName = joinGameField.getText().trim();
        if (gameName.isEmpty()) {
            Platform.runLater(() -> {
                DialogHelper.showErrorDialog("Error", "Mission name cannot be empty.");
            });
            return;
        }

        try {
            GameMessage message = new GameMessage("joinGame", gameName, gameGUI.getConnectionId());

            this.selectedGameId = gameName; // Store the selected game ID
            this.gameGUI.setGameId(gameName
            );

            server.execute(message);
            joinGameField.clear();
        } catch (Exception e) {
            Platform.runLater(() -> {
                DialogHelper.showErrorDialog("Error", "Error joining mission: " + e.getMessage());
            });
        }
    }

    /**
     * Handle lobby response.
     *
     * @param message the message
     */
    public void handleLobbyResponse(String message) {
        Platform.runLater(() -> {
            if (message.startsWith("GAMES_LIST:")) {
                String gamesList = message.substring("GAMES_LIST:".length());
                if (gamesList.trim().isEmpty()) {
                    gamesListArea.setText("📡 No active missions detected.\n\nThe space is quiet... Why not start a new mission?");
                } else {
                    gamesListArea.setText("🌌 ACTIVE MISSIONS DETECTED:\n\n" + formatGamesList(gamesList));
                }
            } else if (message.startsWith("GAME_CREATED:")) {
                String gameId = message.substring("GAME_CREATED:".length());
                Platform.runLater(() -> {
                    DialogHelper.showErrorDialog("🚀 Mission launched!", "🚀 Mission '" + gameId + "' successfully launched!\nBroadcasting to all space stations...");
                });
                listGames(); // Refresh list
            } else if (message.startsWith("JOINED_GAME:")) {
                String gameId = message.substring("JOINED_GAME:".length());
                selectedGameId = gameId;
                resultFuture.complete(gameId);

                // Add a nice closing effect
                FadeTransition fade = new FadeTransition(Duration.seconds(0.5), stage.getScene().getRoot());
                fade.setFromValue(1.0);
                fade.setToValue(0.0);
                fade.setOnFinished(e -> {
                    // Just complete the future, don't close the stage
                    resultFuture.complete(gameId);
                });
                fade.play();
            }
            else if (message.toLowerCase().contains("shutting down")) {
                Platform.runLater(() -> {
                    DialogHelper.showErrorDialog("Game Error", message);
                });
                stage.close();
            }
            else {
                Platform.runLater(() -> {
                    DialogHelper.showErrorDialog("Command Center: ", message);
                });
            }
        });
    }

    private String formatGamesList(String gamesList) {
        StringBuilder formatted = new StringBuilder();

        // Il server invia tutto su una riga: "Available Games:- game1 [...]- game2 [...]- game3 [...]"
        String cleanList = gamesList.trim();

        // Remove the "Available Games:" header
        if (cleanList.startsWith("Available Games:")) {
            cleanList = cleanList.substring("Available Games:".length()).trim();
        }

        // Handle "No active games" message
        if (cleanList.contains("No active games")) {
            return "📡 No active missions detected.\n\nThe space is quiet... Why not start a new mission?";
        }

        // Split by "- " to get individual games (but keep first empty element if starts with -)
        String[] games = cleanList.split("- ");

        for (String game : games) {
            game = game.trim();
            if (game.isEmpty()) continue;

            // Parse format: "gameName [Players: X/4, Status: STATUS, Joinable: Yes/No]"
            int bracketStart = game.indexOf(" [");
            if (bracketStart > 0) {
                String gameName = game.substring(0, bracketStart).trim();
                String details = game.substring(bracketStart + 2); // Skip " ["

                // Extract information
                String playersInfo = "?/?";
                String status = "UNKNOWN";
                String joinable = "Unknown";

                // Extract Players: X/4
                if (details.contains("Players: ")) {
                    int start = details.indexOf("Players: ") + 9;
                    int end = details.indexOf(",", start);
                    if (end > start) {
                        playersInfo = details.substring(start, end).trim();
                    }
                }

                // Extract Status: STATUS
                if (details.contains("Status: ")) {
                    int start = details.indexOf("Status: ") + 8;
                    int end = details.indexOf(",", start);
                    if (end > start) {
                        status = details.substring(start, end).trim();
                    }
                }

                // Extract Joinable: Yes/No
                if (details.contains("Joinable: ")) {
                    int start = details.indexOf("Joinable: ") + 10;
                    int end = details.indexOf("]", start);
                    if (end > start) {
                        joinable = details.substring(start, end).trim();
                    }
                }

                // Create a nicely formatted game entry
                String statusIcon = getStatusIcon(status);
                String joinableIcon = "Yes".equals(joinable) ? "✅" : "🚫";
                String joinableText = "Yes".equals(joinable) ? "READY TO JOIN" : "MISSION ACTIVE";

                // Create a structured card-like format
                formatted.append("┌─────────────────────────────────────────────────\n");
                String levelInfo = "";
                if (details.contains("Level: ")) {
                    int start = details.indexOf("Level: ") + 7;
                    int end = details.indexOf(",", start);
                    if (end > start) {
                        String level = details.substring(start, end).trim();
                        levelInfo = " 📊 LV" + level;
                    }
                }
                formatted.append(String.format("│ 🚀 MISSION: %-20s%s %s %s\n",
                        gameName, levelInfo, statusIcon, status.toUpperCase()));
                formatted.append(String.format("│ 👥 CREW: %-8s  %s %s\n",
                        playersInfo, joinableIcon, joinableText));
                formatted.append("└─────────────────────────────────────────────────\n");
                formatted.append("\n");

            } else if (!game.isEmpty()) {
                // Fallback for any unexpected format
                formatted.append("🎯 ").append(game).append("\n\n");
            }
        }

        if (formatted.length() == 0) {
            return "📡 No missions detected in this sector of space...\n\nCreate a new mission to start your adventure!";
        }

        return formatted.toString();
    }

    private String getStatusIcon(String status) {
        switch (status.toUpperCase()) {
            case "WAITING":
                return "⏳";
            case "ASSEMBLING":
                return "🔧";
            case "PLAYING":
            case "TURN":
            case "ACTIVATE":
                return "🎮";
            case "FINISHED":
            case "COMPLETED":
                return "🏁";
            default:
                return "❓";
        }
    }

    /**
     * Cleanup.
     */
    public void cleanup() {
        if (animation != null) {
            animation.stop();
        }
    }
}