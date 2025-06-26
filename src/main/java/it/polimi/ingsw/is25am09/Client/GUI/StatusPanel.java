package it.polimi.ingsw.is25am09.Client.GUI;

import it.polimi.ingsw.is25am09.Client.GUI.View.AssemblingPane;
import it.polimi.ingsw.is25am09.Client.GUI.View.Components.ShipBoardView;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Map;

/**
 * The type Status panel.
 */
public class StatusPanel extends BorderPane {
    private final GameGUI gameGUI;
    private final Label stateLabel;
    private final Label playerLabel;
    private final Label cardLabel;
    private final Label turnLabel;
    private final Label positionsLabel;
    private final Text notificationText;
    private SequentialTransition notificationAnimation;
    private FlowPane shipButtonsContainer;

    // Style constants
    private static final Color TEXT_COLOR = Color.LIGHTBLUE;
    private static final Color HIGHLIGHT_COLOR = Color.YELLOW;
    private static final Color NOTIFICATION_COLOR = Color.WHITE;
    private static final String BASE_FONT = "System";

    /**
     * Instantiates a new Status panel.
     *
     * @param gameGUI the game gui
     */
    public StatusPanel(GameGUI gameGUI) {
        this.gameGUI = gameGUI;

        // Apply background and border
        setBackground(createSpaceBackground());
        setBorder(createFancyBorder());
        setPadding(new Insets(5));

        // Set a preferred (but not maximum) height to maintain vertical size
        setPrefHeight(280); // Slightly increased to accommodate ship buttons
        setMinHeight(280);
        setMaxHeight(280);

        // Create the main content container that will adapt to width
        VBox mainContent = new VBox(10);
        mainContent.setPadding(new Insets(5));
        mainContent.setAlignment(Pos.TOP_CENTER);
        mainContent.setPrefHeight(220); // Adjusted for ship buttons
        mainContent.setMaxHeight(220);
        VBox.setVgrow(mainContent, Priority.NEVER);

        // Create header that adapts to width
        StackPane headerPane = new StackPane();
        Text title = new Text("MISSION CONTROL");
        title.setFont(Font.font(BASE_FONT, FontWeight.BOLD, 18));
        title.setFill(HIGHLIGHT_COLOR);
        title.setEffect(new DropShadow(8, Color.ORANGE));
        headerPane.getChildren().add(title);
        headerPane.setPadding(new Insets(0, 0, 5, 0));

        // Game state info grid that adapts to width
        GridPane infoGrid = new GridPane();
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        infoGrid.getColumnConstraints().addAll(col1, col2);

        infoGrid.setHgap(10);
        infoGrid.setVgap(10);
        infoGrid.setPadding(new Insets(10));
        infoGrid.setAlignment(Pos.CENTER);

        // Background for info grid with rounded corners
        Rectangle infoBg = new Rectangle();
        infoBg.setArcWidth(15);
        infoBg.setArcHeight(15);
        infoBg.setFill(Color.rgb(0, 15, 40, 0.7));
        infoBg.setStroke(Color.rgb(100, 180, 255, 0.6));
        infoBg.setStrokeWidth(1);

        // Create labels
        stateLabel = createStyledLabel("State: " + gameGUI.getCurrentState());
        playerLabel = createStyledLabel(" ");
        cardLabel = createStyledLabel(" ");
        turnLabel = createStyledLabel(" ");

        // Add the labels to the grid
        infoGrid.add(stateLabel, 0, 0);
        infoGrid.add(playerLabel, 1, 0);
        infoGrid.add(cardLabel, 0, 1);
        infoGrid.add(turnLabel, 1, 1);

        // Create ship buttons container
        shipButtonsContainer = new FlowPane();
        shipButtonsContainer.setHgap(5);
        shipButtonsContainer.setVgap(5);
        shipButtonsContainer.setAlignment(Pos.CENTER);
        shipButtonsContainer.setPrefWrapLength(400); // Wrap after reasonable width
        shipButtonsContainer.setVisible(false);
        shipButtonsContainer.setManaged(false);

        // Add the ship buttons container to the infoGrid
        infoGrid.add(shipButtonsContainer, 0, 2, 2, 1); // Span across both columns

        // Create a stack pane for the info section that adapts to width
        StackPane infoPane = new StackPane();
        infoPane.getChildren().addAll(infoBg, infoGrid);
        infoPane.setPrefHeight(100); // Increased to accommodate ship buttons
        infoPane.setMaxHeight(100);
        infoBg.widthProperty().bind(infoPane.widthProperty().subtract(20));
        infoBg.heightProperty().bind(infoPane.heightProperty().subtract(10));

        // Positions section
        Text positionsTitle = new Text("FLIGHT POSITIONS");
        positionsTitle.setFont(Font.font(BASE_FONT, FontWeight.BOLD, 14));
        positionsTitle.setFill(HIGHLIGHT_COLOR);
        positionsTitle.setEffect(new DropShadow(5, Color.ORANGE));

        // Scrollable positions display to handle overflow
        positionsLabel = new Label("Positions: Not available");
        positionsLabel.setTextFill(TEXT_COLOR);
        positionsLabel.setFont(Font.font(BASE_FONT, 12));
        positionsLabel.setWrapText(true);

        // Use scroll pane to contain positions without expanding
        ScrollPane positionsScroll = new ScrollPane(positionsLabel);
        positionsScroll.setFitToWidth(true);
        positionsScroll.setPrefHeight(65);
        positionsScroll.setMaxHeight(65);
        positionsScroll.setStyle(
                "-fx-background-color: rgba(0, 20, 40, 0.4);" +
                        "-fx-background: rgba(0, 20, 40, 0.4);" +
                        "-fx-background-radius: 5;" +
                        "-fx-border-color: #29B6F6;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 5;" +
                        "-fx-control-inner-background: rgba(0, 20, 40, 0.4);" +
                        "-fx-viewport-background: rgba(0, 20, 40, 0.4);" +
                        "-fx-background-insets: 0;" +
                        "-fx-padding: 0;"
        );

        positionsScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        positionsScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        // Container for positions section
        VBox positionsContainer = new VBox(5);
        positionsContainer.setPadding(new Insets(5));
        positionsContainer.getChildren().addAll(positionsTitle, positionsScroll);

        // Background for positions with rounded corners
        Rectangle positionsBg = new Rectangle();
        positionsBg.setArcWidth(15);
        positionsBg.setArcHeight(15);
        positionsBg.setFill(Color.rgb(0, 15, 40, 0.7));
        positionsBg.setStroke(Color.rgb(100, 180, 255, 0.6));
        positionsBg.setStrokeWidth(1);

        // Stack pane for positions that adapts to width
        StackPane positionsPane = new StackPane();
        positionsPane.getChildren().addAll(positionsBg, positionsContainer);
        positionsPane.setPrefHeight(80); // Reduced to make room for ship buttons
        positionsPane.setMaxHeight(80);
        positionsBg.widthProperty().bind(positionsPane.widthProperty().subtract(20));
        positionsBg.heightProperty().bind(positionsPane.heightProperty().subtract(10));

        // Add components to main content
        mainContent.getChildren().addAll(headerPane, infoPane, positionsPane);

        // Create notification area that adapts to width
        StackPane notificationPane = new StackPane();
        notificationPane.setPrefHeight(40);
        notificationPane.setMaxHeight(40);
        notificationPane.setMinHeight(40);
        notificationPane.setPadding(new Insets(5, 5, 10, 5));
        BorderPane.setAlignment(notificationPane, Pos.CENTER);

        Rectangle notificationBg = new Rectangle();
        notificationBg.setArcWidth(15);
        notificationBg.setArcHeight(15);
        notificationBg.setFill(Color.rgb(0, 15, 40, 0.6));
        notificationBg.setStroke(Color.rgb(100, 180, 255, 0.5));
        notificationBg.setStrokeWidth(1);

        notificationText = new Text(" ");
        notificationText.setFill(NOTIFICATION_COLOR);
        notificationText.setFont(Font.font(BASE_FONT, FontWeight.BOLD, 14));
        notificationText.setTextAlignment(TextAlignment.CENTER);
        notificationText.setEffect(new DropShadow(5, Color.BLUE));
        notificationText.setOpacity(0);

        BorderPane.setMargin(notificationPane, new Insets(10, 0, 0, 0));

        notificationPane.getChildren().addAll(notificationBg, notificationText);
        notificationBg.widthProperty().bind(notificationPane.widthProperty().subtract(20));
        notificationBg.heightProperty().bind(notificationPane.heightProperty().subtract(10));

        // Set up notification animations
        setupNotificationAnimations();

        mainContent.setSpacing(15);

        // Add components to main layout
        setCenter(mainContent);
        setBottom(notificationPane);

        updateStatus();
        updatePositions();
        updateShipButtons();
    }

    private Background createSpaceBackground() {
        Stop[] stops = new Stop[] {
                new Stop(0, Color.rgb(20, 25, 45, 0.9)),
                new Stop(1, Color.rgb(5, 10, 30, 0.9))
        };

        LinearGradient gradient = new LinearGradient(0, 0, 0, 1, true, null, stops);
        return new Background(new BackgroundFill(gradient, CornerRadii.EMPTY, Insets.EMPTY));
    }

    private Border createFancyBorder() {
        BorderStroke stroke = new BorderStroke(
                Color.LIGHTBLUE,
                BorderStrokeStyle.SOLID,
                new CornerRadii(5),
                new BorderWidths(2)
        );

        return new Border(stroke);
    }

    private Label createStyledLabel(String text) {
        Label label = new Label(text);
        label.setTextFill(TEXT_COLOR);
        label.setFont(Font.font(BASE_FONT, 12));
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 150, 255, 0.5));
        shadow.setRadius(5);
        label.setEffect(shadow);

        return label;
    }

    private Button createShipButton(String playerName, boolean isCurrentPlayer) {
        String buttonText = isCurrentPlayer ? "Your Ship" : playerName + "'s Ship";
        Button button = new Button(buttonText);

        String baseStyle = "-fx-background-radius: 12; " +
                "-fx-border-width: 1; " +
                "-fx-border-radius: 12; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-font-size: 10px; " +
                "-fx-padding: 3 8 3 8;";

        if (isCurrentPlayer) {
            button.setStyle("-fx-background-color: linear-gradient(#1A237E, #0D47A1); " +
                    "-fx-border-color: #5C6BC0; " + baseStyle);
        } else {
            button.setStyle("-fx-background-color: linear-gradient(#424242, #212121); " +
                    "-fx-border-color: #9E9E9E; " + baseStyle);
        }

        DropShadow buttonShadow = new DropShadow(3, Color.rgb(0, 0, 100));
        button.setEffect(buttonShadow);

        // Hover effects
        button.setOnMouseEntered(e -> {
            if (isCurrentPlayer) {
                button.setStyle("-fx-background-color: linear-gradient(#303F9F, #1565C0); " +
                        "-fx-border-color: #7986CB; " + baseStyle);
            } else {
                button.setStyle("-fx-background-color: linear-gradient(#616161, #424242); " +
                        "-fx-border-color: #BDBDBD; " + baseStyle);
            }
            buttonShadow.setRadius(5);
        });

        button.setOnMouseExited(e -> {
            if (isCurrentPlayer) {
                button.setStyle("-fx-background-color: linear-gradient(#1A237E, #0D47A1); " +
                        "-fx-border-color: #5C6BC0; " + baseStyle);
            } else {
                button.setStyle("-fx-background-color: linear-gradient(#424242, #212121); " +
                        "-fx-border-color: #9E9E9E; " + baseStyle);
            }
            buttonShadow.setRadius(3);
        });

        // Button action
        button.setOnAction(e -> {
            if (isCurrentPlayer) {
                // Use existing AssemblingPane method for current player
                AssemblingPane assemblingPane = (AssemblingPane) gameGUI.getGamePane().getStatePanes().get("ASSEMBLING");
                if (assemblingPane != null) {
                    assemblingPane.openShipBoard();
                }
            } else {
                // Open other player's ship board in a new window
                openOtherPlayerShipBoard(playerName);
            }
        });

        return button;
    }

    private void openOtherPlayerShipBoard(String playerName) {
        // Create a new stage for the other player's ship board
        Stage shipStage = new Stage();
        shipStage.setTitle(playerName + "'s Spacecraft");
        shipStage.initModality(Modality.NONE);
        shipStage.initOwner(gameGUI.getPrimaryStage());

        // Create a ShipBoardView for the other player
        ShipBoardView shipBoardView = new ShipBoardView(gameGUI, playerName);

        // Create scene
        ScrollPane scrollPane = new ScrollPane(shipBoardView);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setPannable(true);
        scrollPane.setStyle("-fx-background-color: transparent;");

        Scene scene = new Scene(scrollPane, 900, 700);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

        shipStage.setScene(scene);
        shipStage.show();

        // Update the view with other player's data
        shipBoardView.updateView();
    }

    /**
     * Update ship buttons.
     */
    public void updateShipButtons() {
        shipButtonsContainer.getChildren().clear();

        Map<String, Object> localModel = gameGUI.getLocalModel();

        // Always add current player's button first if ship board exists
        Object yourShipBoard = localModel.get("your_ship_board");
        if (yourShipBoard != null) {
            String currentPlayerName = gameGUI.getPlayerName();
            if (currentPlayerName != null) {
                Button yourShipButton = createShipButton(currentPlayerName, true);
                shipButtonsContainer.getChildren().add(yourShipButton);
            }
        }

        // Add other players' buttons
        Object otherShipBoardsObj = localModel.get("other_ship_boards");
        if (otherShipBoardsObj instanceof Map) {
            Map<String, Map<String, Object>> otherShipBoards = (Map<String, Map<String, Object>>) otherShipBoardsObj;

            for (String playerName : otherShipBoards.keySet()) {
                Map<String, Object> shipBoardData = otherShipBoards.get(playerName);
                if (shipBoardData != null && !shipBoardData.isEmpty()) {
                    Button otherShipButton = createShipButton(playerName, false);
                    shipButtonsContainer.getChildren().add(otherShipButton);
                }
            }
        }

        // Show/hide the buttons container based on current state and content
        String currentState = gameGUI.getCurrentState();
        boolean showExtendedInfo = !currentState.equals("WAITING") &&
                !currentState.equals("INHABITANTPLACING") &&
                !currentState.equals("SHIPCHECKING");

        boolean hasButtons = !shipButtonsContainer.getChildren().isEmpty();
        shipButtonsContainer.setVisible(showExtendedInfo && hasButtons);
        shipButtonsContainer.setManaged(showExtendedInfo && hasButtons);
    }

    private void setupNotificationAnimations() {
        FadeTransition fadeIn = new FadeTransition(Duration.millis(500), notificationText);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        ScaleTransition scale = new ScaleTransition(Duration.millis(200), notificationText);
        scale.setFromX(0.8);
        scale.setFromY(0.8);
        scale.setToX(1.1);
        scale.setToY(1.1);
        scale.setCycleCount(2);
        scale.setAutoReverse(true);

        FadeTransition hold = new FadeTransition(Duration.seconds(3), notificationText);
        hold.setFromValue(1.0);
        hold.setToValue(1.0);

        FadeTransition fadeOut = new FadeTransition(Duration.seconds(1.5), notificationText);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        notificationAnimation = new SequentialTransition(fadeIn, scale, hold, fadeOut);
    }

    /**
     * Update status.
     */
    public void updateStatus() {
        String state = gameGUI.getCurrentState();

        Map<String, Object> localModel = gameGUI.getLocalModel();
        int gameLevel = (Integer) localModel.getOrDefault("game_level",  0);
        stateLabel.setText("State: " + state + " | Level: " + gameLevel);

        boolean showExtendedInfo = !state.equals("WAITING") &&
                !state.equals("ASSEMBLING") &&
                !state.equals("INHABITANTPLACING") &&
                !state.equals("SHIPCHECKING");

        if (showExtendedInfo) {
            playerLabel.setText("Player: " + gameGUI.getCurrentPlayer());
            cardLabel.setText("Card: " + gameGUI.getCurrentCard());

            boolean isYourTurn = gameGUI.isCurrentPlayer();
            turnLabel.setText("Turn: " + (isYourTurn ? "YES" : "NO"));

            if (isYourTurn) {
                turnLabel.setTextFill(Color.LIMEGREEN);
                turnLabel.setFont(Font.font(BASE_FONT, FontWeight.BOLD, 14));

                Glow glow = new Glow(0.8);
                DropShadow shadow = new DropShadow(10, Color.GREEN);
                shadow.setInput(glow);
                turnLabel.setEffect(shadow);
            } else {
                turnLabel.setTextFill(TEXT_COLOR);
                turnLabel.setFont(Font.font(BASE_FONT, 12));

                DropShadow shadow = new DropShadow();
                shadow.setColor(Color.rgb(0, 150, 255, 0.5));
                shadow.setRadius(5);
                turnLabel.setEffect(shadow);
            }
        }

        // Update ship buttons visibility
        updateShipButtons();
    }

    /**
     * Update positions.
     */
    public void updatePositions() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        Object positionsObj = localModel.get("flightboard_positions");

        if (positionsObj instanceof Map) {
            Map<String, Integer> positions = (Map<String, Integer>) positionsObj;

            if (positions.isEmpty()) {
                positionsLabel.setText("No positions available yet");
                return;
            }

            StringBuilder builder = new StringBuilder();
            boolean first = true;
            for (Map.Entry<String, Integer> entry : positions.entrySet()) {
                if (!first) {
                    builder.append("   |   ");
                }
                builder.append(entry.getKey())
                        .append(": ")
                        .append(entry.getValue())
                        .append(" ");
                first = false;
            }

            positionsLabel.setText(builder.toString());
        } else {
            positionsLabel.setText("Positions: Not available");
        }
    }

    /**
     * Show notification.
     *
     * @param message the message
     * @param color   the color
     */
    public void showNotification(String message, Color color) {
        if (notificationAnimation.getStatus() == javafx.animation.Animation.Status.RUNNING) {
            notificationAnimation.stop();
        }

        // Pulisci il messaggio di errore se contiene dettagli tecnici Java
        int attempts = 0;
        while (message.toLowerCase().contains("java") && message.toLowerCase().contains("exception") && attempts < 3) {
            System.out.println("Cleaning error message, attempt " + (attempts + 1) + ": " + message);
            String previousMessage = message;
            message = gameGUI.cleanErrorMessage(message);
            attempts++;
            
            // Interrompi se non si fanno progressi per evitare loop infiniti
            if (message.equals(previousMessage)) {
                System.out.println("No progress made in cleaning message, using fallback");
                message = "Connection error occurred";
                break;
            }
        }
        notificationText.setText(message);
        notificationAnimation.playFromStart();
    }
}