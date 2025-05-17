package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.Client.View.AssemblingPane;
import it.polimi.ingsw.is25am09.Client.View.MainGamePane;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
import javafx.util.Duration;

import java.util.Map;

public class StatusPanel extends BorderPane {
    private final GameGUI gameGUI;
    private final Label stateLabel;
    private final Label playerLabel;
    private final Label cardLabel;
    private final Label turnLabel;
    private final Label positionsLabel;
    private final Text notificationText;
    private SequentialTransition notificationAnimation;
    private final Button viewShipButton;

    // Style constants
    private static final Color TEXT_COLOR = Color.LIGHTBLUE;
    private static final Color HIGHLIGHT_COLOR = Color.YELLOW;
    private static final Color NOTIFICATION_COLOR = Color.WHITE;
    private static final String BASE_FONT = "System";

    public StatusPanel(GameGUI gameGUI) {
        this.gameGUI = gameGUI;

        // Apply background and border
        setBackground(createSpaceBackground());
        setBorder(createFancyBorder());
        setPadding(new Insets(5));

        // Set a preferred (but not maximum) height to maintain vertical size
        setPrefHeight(260);
        setMinHeight(260);
        setMaxHeight(260);

        // Create the main content container that will adapt to width
        VBox mainContent = new VBox(10);
        mainContent.setPadding(new Insets(5));
        mainContent.setAlignment(Pos.TOP_CENTER);
        mainContent.setPrefHeight(200);
        mainContent.setMaxHeight(200);
        // Let the VBox fill the width of its parent, but with a maximum height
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
        // Use percentage-based column constraints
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

        viewShipButton = new Button("View Your Ship");
        viewShipButton.setStyle(
                "-fx-background-color: linear-gradient(#1A237E, #0D47A1); " +
                        "-fx-background-radius: 15; " +
                        "-fx-border-color: #5C6BC0; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 15; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold;"
        );
        viewShipButton.setMaxWidth(Double.MAX_VALUE); // Allow button to stretch
        DropShadow buttonShadow = new DropShadow(5, Color.rgb(0, 0, 100));
        viewShipButton.setEffect(buttonShadow);

// Add hover effects
        viewShipButton.setOnMouseEntered(e -> {
            viewShipButton.setStyle(
                    "-fx-background-color: linear-gradient(#303F9F, #1565C0); " +
                            "-fx-background-radius: 15; " +
                            "-fx-border-color: #7986CB; " +
                            "-fx-border-width: 1; " +
                            "-fx-border-radius: 15; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold;"
            );
            buttonShadow.setRadius(8);
            viewShipButton.setEffect(buttonShadow);
        });

        viewShipButton.setOnMouseExited(e -> {
            viewShipButton.setStyle(
                    "-fx-background-color: linear-gradient(#1A237E, #0D47A1); " +
                            "-fx-background-radius: 15; " +
                            "-fx-border-color: #5C6BC0; " +
                            "-fx-border-width: 1; " +
                            "-fx-border-radius: 15; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold;"
            );
            buttonShadow.setRadius(5);
            viewShipButton.setEffect(buttonShadow);
        });

// Set the button action - simple approach that works with AssemblingPane
        viewShipButton.setOnAction(e -> {
            if (gameGUI.getGamePane().getCurrentPane() instanceof AssemblingPane) {
                AssemblingPane assemblingPane = (AssemblingPane) gameGUI.getGamePane().getCurrentPane();
                assemblingPane.openShipBoard();
            }
        });

// Initially hide the button
        viewShipButton.setVisible(false);
        viewShipButton.setManaged(false);

// Add the button to the infoGrid
        infoGrid.add(viewShipButton, 0, 2, 2, 1); // Span across both columns

        // Create a stack pane for the info section that adapts to width
        StackPane infoPane = new StackPane();
        infoPane.getChildren().addAll(infoBg, infoGrid);
        infoPane.setPrefHeight(80);
        infoPane.setMaxHeight(80);
        // Make rectangle adapt to pane size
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
        positionsPane.setPrefHeight(100);
        positionsPane.setMaxHeight(100);
        // Make rectangle adapt to pane size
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
        // Make rectangle adapt to pane size
        notificationBg.widthProperty().bind(notificationPane.widthProperty().subtract(20));
        notificationBg.heightProperty().bind(notificationPane.heightProperty().subtract(10));

        // Set up notification animations
        setupNotificationAnimations();

        mainContent.setSpacing(15);  // Increased from 10

        // Add components to main layout
        setCenter(mainContent);
        setBottom(notificationPane);

        updateStatus();
        updatePositions();
    }

    private Background createSpaceBackground() {
        // Create a deep space gradient background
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
        label.setMaxWidth(Double.MAX_VALUE); // Allow label to stretch

        // Create a gentle glow effect
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 150, 255, 0.5));
        shadow.setRadius(5);
        label.setEffect(shadow);

        return label;
    }

    private void setupNotificationAnimations() {
        // Create a fade in transition
        FadeTransition fadeIn = new FadeTransition(Duration.millis(500), notificationText);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        // Create a scale transition for emphasis
        ScaleTransition scale = new ScaleTransition(Duration.millis(200), notificationText);
        scale.setFromX(0.8);
        scale.setFromY(0.8);
        scale.setToX(1.1);
        scale.setToY(1.1);
        scale.setCycleCount(2);
        scale.setAutoReverse(true);

        // Create a pause to display the message
        FadeTransition hold = new FadeTransition(Duration.seconds(3), notificationText);
        hold.setFromValue(1.0);
        hold.setToValue(1.0);

        // Create a fade out transition
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(1.5), notificationText);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        // Combine all animations in sequence
        notificationAnimation = new SequentialTransition(
                fadeIn, scale, hold, fadeOut);
    }

    public void updateStatus() {
        // Set text with short labels to avoid expansion
        String state = gameGUI.getCurrentState();
        stateLabel.setText("State: " + state);

        // Check if we're in a state where we should show player, card, and turn info
        boolean showExtendedInfo = !state.equals("WAITING") &&
                !state.equals("ASSEMBLING") &&
                !state.equals("INHABITANTPLACING") &&
                !state.equals("SHIPCHECKING");

        // Only show the button when in a playing state AND the current pane is AssemblingPane
        boolean showShipButton = showExtendedInfo &&
                gameGUI.getGamePane().getCurrentPane() instanceof AssemblingPane;

        viewShipButton.setVisible(showShipButton);
        viewShipButton.setManaged(showShipButton);

        if (showShipButton) {
            playerLabel.setText("Player: " + gameGUI.getCurrentPlayer());
            cardLabel.setText("Card: " + gameGUI.getCurrentCard());

            boolean isYourTurn = gameGUI.isCurrentPlayer();
            turnLabel.setText("Turn: " + (isYourTurn ? "YES" : "NO"));

            if (isYourTurn) {
                turnLabel.setTextFill(Color.LIMEGREEN);
                turnLabel.setFont(Font.font(BASE_FONT, FontWeight.BOLD, 14));

                // Add glow effect for emphasis
                Glow glow = new Glow(0.8);
                DropShadow shadow = new DropShadow(10, Color.GREEN);
                shadow.setInput(glow);
                turnLabel.setEffect(shadow);
            } else {
                turnLabel.setTextFill(TEXT_COLOR);
                turnLabel.setFont(Font.font(BASE_FONT, 12));

                // Remove special effects
                DropShadow shadow = new DropShadow();
                shadow.setColor(Color.rgb(0, 150, 255, 0.5));
                shadow.setRadius(5);
                turnLabel.setEffect(shadow);
            }
        }
    }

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

            // Use a horizontal layout to save vertical space
            boolean first = true;
            for (Map.Entry<String, Integer> entry : positions.entrySet()) {
                if (!first) {
                    builder.append("   |   ");
                }
                builder.append(entry.getKey())
                        .append(": ")
                        .append(entry.getValue())
                        .append(" LY");
                first = false;
            }

            positionsLabel.setText(builder.toString());
        } else {
            positionsLabel.setText("Positions: Not available");
        }
    }

    public void showNotification(String message) {
        // Stop any ongoing animation
        if (notificationAnimation.getStatus() == javafx.animation.Animation.Status.RUNNING) {
            notificationAnimation.stop();
        }

        // Set text
        notificationText.setText(message);

        // Play animation sequence
        notificationAnimation.playFromStart();
    }
}