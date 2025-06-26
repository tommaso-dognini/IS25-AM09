package it.polimi.ingsw.is25am09.Client.GUI.View;

import it.polimi.ingsw.is25am09.Client.GUI.GameGUI;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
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
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.*;

/**
 * The type Turn pane.
 */
public class TurnPane extends GameStatePane {
    private final Label cardTitleLabel;
    private final Text cardDescriptionText;
    private final ImageView cardImageView;
    private final FlowPane actionsContainer;
    private final BorderPane mainContainer;
    //private final ScrollPane actionsScrollPane;
    private final VBox infoContainer;
    private ParallelTransition cardAnimation;
    private final Label turnStatusLabel;
    private Map<Integer, String> planetOccupationStatus = new HashMap<>();

    // Cache for loaded card images
    private final Map<String, Image> cardImageCache = new HashMap<>();

    /**
     * Instantiates a new Turn pane.
     *
     * @param gameGUI the game gui
     */
    public TurnPane(GameGUI gameGUI) {
        super(gameGUI);

        // Create main container with space background
        mainContainer = new BorderPane();
        mainContainer.setBackground(createSpaceBackground());

        // Create title bar
        HBox titleBar = createTitleBar();
        mainContainer.setTop(titleBar);

        // Create the container for card info
        infoContainer = new VBox(15);
        infoContainer.setAlignment(Pos.TOP_CENTER);
        infoContainer.setPadding(new Insets(20));
        infoContainer.setMaxWidth(800);

        // Create stylized card title
        cardTitleLabel = new Label("CURRENT MISSION: WAITING...");
        cardTitleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        cardTitleLabel.setTextFill(Color.LIGHTYELLOW);
        cardTitleLabel.setEffect(new DropShadow(10, Color.ORANGE));
        cardTitleLabel.setAlignment(Pos.CENTER);
        cardTitleLabel.setMaxWidth(Double.MAX_VALUE);

        // Create card image view
        cardImageView = new ImageView();
        cardImageView.setFitWidth(300);
        cardImageView.setFitHeight(200);
        cardImageView.setPreserveRatio(true);
        cardImageView.setSmooth(true);

        // Create a placeholder for the card image
        StackPane cardImageContainer = new StackPane();
        cardImageContainer.getChildren().add(cardImageView);
        cardImageContainer.setMinHeight(200);
        cardImageContainer.setStyle("-fx-background-color: rgba(20, 30, 60, 0.5); -fx-background-radius: 10;");
        cardImageContainer.setPadding(new Insets(10));
        cardImageContainer.setEffect(new DropShadow(15, Color.rgb(0, 0, 100, 0.7)));

        // Turn status label
        turnStatusLabel = new Label("Waiting for your turn...");
        turnStatusLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        turnStatusLabel.setTextFill(Color.LIGHTGRAY);
        turnStatusLabel.setAlignment(Pos.CENTER);
        turnStatusLabel.setMaxWidth(Double.MAX_VALUE);

        // Create card description
        cardDescriptionText = new Text("Your mission details will appear here when a card is drawn.");
        cardDescriptionText.setFont(Font.font("System", FontWeight.NORMAL, 16));
        cardDescriptionText.setFill(Color.WHITE);
        cardDescriptionText.setWrappingWidth(750);
        cardDescriptionText.setTextAlignment(TextAlignment.CENTER);

        // Style the description panel
        VBox descriptionBox = new VBox(cardDescriptionText);
        descriptionBox.setPadding(new Insets(15));
        descriptionBox.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-background-radius: 10; -fx-border-color: #29B6F6; -fx-border-width: 1; -fx-border-radius: 10;");
        descriptionBox.setEffect(new DropShadow(5, Color.rgb(0, 150, 255, 0.6)));

        // Add elements to info container
        infoContainer.getChildren().addAll(cardTitleLabel, cardImageContainer, descriptionBox, turnStatusLabel);

        // Create actions section title
        Text actionTitle = new Text("AVAILABLE ACTIONS");
        actionTitle.setFont(Font.font("System", FontWeight.BOLD, 20));
        actionTitle.setFill(Color.LIGHTGREEN);
        actionTitle.setEffect(new DropShadow(5, Color.GREEN));

        // Container for action title
        HBox actionTitleBox = new HBox(actionTitle);
        actionTitleBox.setAlignment(Pos.CENTER);
        actionTitleBox.setPadding(new Insets(20, 0, 10, 0));

        // Create actions container
        actionsContainer = new FlowPane(15, 15);
        actionsContainer.setPadding(new Insets(15));
        actionsContainer.setAlignment(Pos.CENTER);
        actionsContainer.setPrefWidth(800);
        actionsContainer.setMaxWidth(800);
        actionsContainer.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-background-radius: 10; -fx-border-color: #4CAF50; -fx-border-width: 1; -fx-border-radius: 10;");

        // Create wrapper with centered actions
        HBox actionsWrapper = new HBox();
        actionsWrapper.setAlignment(Pos.CENTER);
        actionsWrapper.getChildren().add(actionsContainer);

        // Create actions section
        VBox actionsSection = new VBox(10, actionTitleBox, actionsWrapper);
        actionsSection.setPadding(new Insets(0, 20, 20, 20));

        // Add both sections to content container
        VBox contentContainer = new VBox(10, infoContainer, actionsSection);
        contentContainer.setMaxWidth(800);
        contentContainer.setAlignment(Pos.TOP_CENTER);

        // Create a wrapper to center the entire content horizontally
        HBox centerWrapper = new HBox();
        centerWrapper.setAlignment(Pos.CENTER);
        centerWrapper.getChildren().add(contentContainer);

        // Create a scroll pane for the entire content
        ScrollPane mainScrollPane = new ScrollPane(centerWrapper);
        mainScrollPane.setFitToWidth(true);
        mainScrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        mainScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        mainScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        mainContainer.setCenter(mainScrollPane);

        // Set the main container as the center of this BorderPane
        setCenter(mainContainer);

        // Setup card animation
        setupCardAnimation();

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

    private HBox createTitleBar() {
        HBox titleBar = new HBox();
        titleBar.setAlignment(Pos.CENTER);
        titleBar.setPadding(new Insets(15));
        titleBar.setStyle("-fx-background-color: rgba(20, 30, 60, 0.8);");

        Text title = new Text("MISSION EXECUTION PHASE");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setFill(Color.YELLOW);
        title.setStroke(Color.ORANGE);
        title.setStrokeWidth(1.5);
        title.setEffect(new DropShadow(10, Color.rgb(255, 150, 0)));

        titleBar.getChildren().add(title);
        return titleBar;
    }

    private void setupCardAnimation() {
        if (cardAnimation != null) {
            cardAnimation.stop();
        }

        // Create a subtle floating animation for the card
        RotateTransition rotate = new RotateTransition(Duration.seconds(6), cardImageView);
        rotate.setByAngle(3);
        rotate.setAutoReverse(true);
        rotate.setCycleCount(RotateTransition.INDEFINITE);

        ScaleTransition scale = new ScaleTransition(Duration.seconds(4), cardImageView);
        scale.setFromX(0.98);
        scale.setFromY(0.98);
        scale.setToX(1.02);
        scale.setToY(1.02);
        scale.setAutoReverse(true);
        scale.setCycleCount(ScaleTransition.INDEFINITE);

        FadeTransition glow = new FadeTransition(Duration.seconds(3), cardImageView);
        glow.setFromValue(0.9);
        glow.setToValue(1.0);
        glow.setAutoReverse(true);
        glow.setCycleCount(FadeTransition.INDEFINITE);

        cardAnimation = new ParallelTransition(rotate, scale, glow);
        cardAnimation.play();
    }

    @Override
    public void updateState() {
        updateCardInfo();
        updateActions();
        updateTurnStatus();
    }

    private void updateTurnStatus() {
        boolean isCurrentPlayer = gameGUI.isCurrentPlayer();

        if (isCurrentPlayer) {
            turnStatusLabel.setText("IT'S YOUR TURN! Select an action below.");
            turnStatusLabel.setTextFill(Color.LIGHTGREEN);
            turnStatusLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

            // Add a glow effect
            Glow glow = new Glow(0.6);
            turnStatusLabel.setEffect(glow);
        } else {
            turnStatusLabel.setText("Waiting for " + gameGUI.getCurrentPlayer() + " to make a move...");
            turnStatusLabel.setTextFill(Color.LIGHTGRAY);
            turnStatusLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: normal;");
            turnStatusLabel.setEffect(null);
        }
    }

    private void updateCardInfo() {
        String currentCard = gameGUI.getCurrentCard();

        if (currentCard == null || currentCard.isEmpty()) {
            cardTitleLabel.setText("AWAITING MISSION");
            cardDescriptionText.setText("No mission card drawn yet.");
            return;
        }

        cardTitleLabel.setText("CURRENT MISSION: " + formatCardName(currentCard));

        // Load card image if available
        String imagePath = this.gameGUI.getCurrentCardImage();
        boolean imageLoaded = false;

        if (!imagePath.isEmpty()) {
            try {
                // Check image cache first
                Image cardImage = cardImageCache.get(imagePath);
                if (cardImage == null) {
                    InputStream imageStream = getClass().getResourceAsStream(imagePath);
                    if (imageStream != null) {
                        cardImage = new Image(imageStream);
                        cardImageCache.put(imagePath, cardImage);
                    }
                }

                if (cardImage != null && !cardImage.isError()) {
                    cardImageView.setImage(cardImage);
                    imageLoaded = true;

                    // Reset animation when image changes
                    setupCardAnimation();
                }
            } catch (Exception e) {
                System.err.println("Error loading card image: " + e.getMessage());
            }
        }

        // If no image was loaded, create a placeholder
        if (!imageLoaded) {
            createCardPlaceholder(currentCard);
        }

        // Update description based on card type
        updateCardDescription(currentCard);
    }

    private void createCardPlaceholder(String cardType) {
        // Create a placeholder for the missing card image
        Rectangle cardPlaceholder = new Rectangle(280, 180);
        cardPlaceholder.setArcWidth(20);
        cardPlaceholder.setArcHeight(20);

        // Create a gradient for the card based on type
        Color cardColor1;
        Color cardColor2;

        switch (cardType) {
            case "AbandonedShip":
            case "AbandonedStation":
                cardColor1 = Color.rgb(100, 100, 170);
                cardColor2 = Color.rgb(70, 70, 120);
                break;
            case "MeteorShower":
                cardColor1 = Color.rgb(180, 70, 70);
                cardColor2 = Color.rgb(120, 40, 40);
                break;
            case "Pirates":
            case "Slavers":
                cardColor1 = Color.rgb(170, 50, 50);
                cardColor2 = Color.rgb(100, 30, 30);
                break;
            case "Planets":
                cardColor1 = Color.rgb(70, 150, 70);
                cardColor2 = Color.rgb(40, 100, 40);
                break;
            case "OpenSpace":
                cardColor1 = Color.rgb(70, 70, 150);
                cardColor2 = Color.rgb(40, 40, 100);
                break;
            default:
                cardColor1 = Color.rgb(120, 120, 120);
                cardColor2 = Color.rgb(70, 70, 70);
        }

        Stop[] cardStops = new Stop[] {
                new Stop(0, cardColor1),
                new Stop(1, cardColor2)
        };

        LinearGradient cardGradient = new LinearGradient(0, 0, 1, 1, true, null, cardStops);
        cardPlaceholder.setFill(cardGradient);
        cardPlaceholder.setStroke(Color.LIGHTGRAY);
        cardPlaceholder.setStrokeWidth(2);

        // Add card label
        StackPane cardStack = new StackPane();
        cardStack.getChildren().add(cardPlaceholder);

        Text cardText = new Text(formatCardName(cardType));
        cardText.setFont(Font.font("System", FontWeight.BOLD, 20));
        cardText.setFill(Color.WHITE);
        cardText.setTextAlignment(TextAlignment.CENTER);
        cardText.setWrappingWidth(250);

        cardStack.getChildren().add(cardText);

        // Convert to image
        cardStack.setMinSize(280, 180);
        cardStack.setPrefSize(280, 180);
        cardImageView.setImage(null);
    }

    private String formatCardName(String cardName) {
        // Add spaces before capital letters and uppercase the first letter
        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < cardName.length(); i++) {
            char c = cardName.charAt(i);
            if (i > 0 && Character.isUpperCase(c)) {
                formatted.append(' ');
            }
            formatted.append(i == 0 ? Character.toUpperCase(c) : c);
        }
        return formatted.toString();
    }

    private void updateCardDescription(String currentCard) {
        switch (currentCard) {
            case "AbandonedShip":
                cardDescriptionText.setText(
                        "An abandoned ship has been discovered floating in space! You can salvage crew members and cosmic credits, " +
                                "but you'll need to assign some of your own crew to the operation. The riskier the mission, the greater the potential reward."
                );
                break;
            case "AbandonedStation":
                cardDescriptionText.setText(
                        "You've encountered an abandoned space station. Its corridors are filled with valuable resources " +
                                "that you can collect to enhance your journey. However, be careful about what you take - " +
                                "some sections may be unstable or contain hazardous materials."
                );
                break;
            case "Epidemy":
                cardDescriptionText.setText(
                        "A mysterious disease is spreading through your ship! You must remove some crew members " +
                                "to contain the outbreak and prevent it from affecting the entire crew. Act quickly to " +
                                "minimize the impact on your mission."
                );
                break;
            case "MeteorShower":
                cardDescriptionText.setText(
                        "A meteor shower is approaching your ship! You must roll dice to determine the paths of incoming meteors " +
                                "and try to protect your ship using shields or cannons. Each meteor that hits your ship could cause " +
                                "significant damage to your components."
                );
                break;
            case "OpenSpace":
                cardDescriptionText.setText(
                        "You're traveling through open space, the perfect opportunity to test your ship's systems. " +
                                "You can activate your engines to gain flight advantages and your cannons to prepare for " +
                                "potential threats ahead."
                );
                break;
            case "Pirates":
                cardDescriptionText.setText(
                        "Space pirates are attacking! You'll need to compare your defensive capabilities with other players. " +
                                "If you have strong cannons, you may defeat the pirates and claim rewards. If not, you'll face " +
                                "penalties as they raid your ship."
                );
                break;
            case "Planets":
                cardDescriptionText.setText(
                        "You've reached a system of planets rich with resources. Choose a planet to land on and collect " +
                                "valuable materials for your journey. Different planets offer different resource types - " +
                                "choose wisely based on your ship's needs."
                );
                break;
            case "Slavers":
                cardDescriptionText.setText(
                        "Slave traders are approaching your ship! They'll attempt to kidnap members of your crew unless " +
                                "you can defend your ship effectively. Use the buttons below to select crew members to remove."
                );
                break;
            case "Smugglers":
                cardDescriptionText.setText(
                        "Smugglers want to trade with you. They'll exchange common resources for your rare ones, " +
                                "or batteries for resources. This could be an opportunity to rebalance your inventory, " +
                                "but be careful not to give away too much."
                );
                break;
            case "StarDust":
                cardDescriptionText.setText(
                        "You're passing through a star dust cloud. The microscopic particles can clog exposed components " +
                                "of your ship, potentially affecting their functionality. Check which parts of your ship might be at risk."
                );
                break;
            case "WarZone":
                cardDescriptionText.setText(
                        "You've entered a war zone! Multiple threats will test your ship's defenses. You'll need to manage " +
                                "crew losses, resource depletion, and ship damage while navigating through this dangerous area of space."
                );
                break;
            default:
                cardDescriptionText.setText("Prepare for your space mission. The universe is full of wonders and dangers!");
                break;
        }
    }

    private void updateActions() {
        System.out.println("=== DEBUG updateActions ===");
        System.out.println("Current card: " + gameGUI.getCurrentCard());
        System.out.println("Internal state: " + gameGUI.getInternalState());
        System.out.println("Is current player: " + gameGUI.isCurrentPlayer());
        System.out.println("Current state: " + gameGUI.getCurrentState());
        System.out.println("============================");
        // Clear current buttons
        actionsContainer.getChildren().clear();

        // If it's not the player's turn, show a message
        if (!gameGUI.isCurrentPlayer()) {
            return;
        }

        String currentCard = gameGUI.getCurrentCard();
        int internalState = gameGUI.getInternalState();

        // Special case for battery removal state
        if (internalState == -5) {
            addBatteryRemovalButtons();
            return;
        }

        // Add appropriate action buttons based on current card and internal state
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
            case "OpenSpace":
                addOpenSpaceActions(internalState);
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
            case "Epidemy":
            case "StarDust":
                addInfoLabel("This event is automatically resolved. Please wait...", false);
                break;
            default:
                addInfoLabel("Waiting for mission to start...", false);
                break;
        }
    }

    private void addOpenSpaceActions(int internalState) {
        switch (internalState) {
            case 0:
                addInfoLabel("You're in open space! Your ship systems will be activated to determine movement.", false);
                break;

            default:
                addInfoLabel("Processing open space effects...", false);
                break;
        }
    }

    private void addInfoLabel(String message, boolean isAlert) {
        Label infoLabel = new Label(message);
        infoLabel.setWrapText(true);
        infoLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
        infoLabel.setTextFill(isAlert ? Color.YELLOW : Color.WHITE);
        infoLabel.setPadding(new Insets(15));
        infoLabel.setMaxWidth(Double.MAX_VALUE);
        infoLabel.setAlignment(Pos.CENTER);

        String borderColor = isAlert ? "#FFC107" : "#29B6F6";
        infoLabel.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.8); " +
                        "-fx-background-radius: 10; " +
                        "-fx-border-color: " + borderColor + "; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 10;"
        );

        DropShadow shadow = new DropShadow(10, isAlert ? Color.rgb(255, 193, 7, 0.5) : Color.rgb(41, 182, 246, 0.5));
        infoLabel.setEffect(shadow);

        actionsContainer.getChildren().add(infoLabel);

        // If it's an alert, add a blinking animation
        if (isAlert) {
            FadeTransition fade = new FadeTransition(Duration.seconds(1), infoLabel);
            fade.setFromValue(1.0);
            fade.setToValue(0.7);
            fade.setCycleCount(FadeTransition.INDEFINITE);
            fade.setAutoReverse(true);
            fade.play();
        }
    }

    private void addBatteryRemovalButtons() {
        Map<String, Object> shipBoardData = getYourShipBoardData();

        if (shipBoardData == null) {
            addInfoLabel("⚠️ Ship data not available. Please wait for synchronization.", true);
            return;
        }

        Map<String, Integer> batteryMap = safeCastToStringIntegerMap(shipBoardData.get("battery_map"));

        if (batteryMap == null || batteryMap.isEmpty()) {
            addInfoLabel("⚠️ No energy holders with batteries available.", true);
            return;
        }

        // Titolo più prominente
        Label batteryTitle = new Label("🔋 SELECT ENERGY HOLDER TO REMOVE BATTERY:");
        batteryTitle.setStyle("-fx-text-fill: #FFC107; -fx-font-weight: bold; -fx-font-size: 18px;");
        batteryTitle.setPadding(new Insets(15));
        batteryTitle.setEffect(new DropShadow(5, Color.ORANGE));
        actionsContainer.getChildren().add(batteryTitle);

        Label instructionLabel = new Label("💡 Choose an energy holder below to remove a battery from it:");
        instructionLabel.setStyle("-fx-text-fill: lightyellow; -fx-font-size: 14px; -fx-font-style: italic;");
        instructionLabel.setPadding(new Insets(0, 15, 15, 15));
        instructionLabel.setWrapText(true);
        actionsContainer.getChildren().add(instructionLabel);

        // Itera sulla battery_map usando coordinate come stringa
        for (Map.Entry<String, Integer> entry : batteryMap.entrySet()) {
            String coordString = entry.getKey(); // "x,y"
            int batteryCount = entry.getValue();

            // Parsa le coordinate dalla stringa
            String[] coords = coordString.split(",");
            int x = Integer.parseInt(coords[0]);
            int y = Integer.parseInt(coords[1]);

            Button batteryButton = createActionButton(
                    "🔋 REMOVE BATTERY from (" + x + ", " + y + ") - " + batteryCount + " batteries",
                    e -> gameGUI.processCommand("removeBattery", x, y),
                    "Remove a battery from energy holder at coordinates " + x + ", " + y + " (has " + batteryCount + " batteries)"
            );

            batteryButton.setPrefWidth(400);
            batteryButton.setPrefHeight(50);
            batteryButton.setStyle(
                    "-fx-background-color: linear-gradient(#FF9800, #E65100); " +
                            "-fx-background-radius: 12; " +
                            "-fx-border-color: #FFB74D; " +
                            "-fx-border-width: 2; " +
                            "-fx-border-radius: 12; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold; " +
                            "-fx-font-size: 16px;"
            );

            HBox buttonContainer = new HBox(batteryButton);
            buttonContainer.setAlignment(Pos.CENTER);
            buttonContainer.setPadding(new Insets(5));

            actionsContainer.getChildren().add(buttonContainer);
        }
    }

    private void addAbandonedShipActions(int internalState) {
        switch (internalState) {
            case 0:
                Button acceptButton = createActionButton("Accept Salvage Mission",
                        e -> gameGUI.processCommand("acceptPaymentAndReward"),
                        "Accept the mission to salvage the abandoned ship");

                Button declineButton = createActionButton("Decline Mission",
                        e -> gameGUI.processCommand("decline"),
                        "Decline the mission and continue your journey");

                addInfoLabel("An abandoned ship has been found! Do you want to salvage it?", false);
                actionsContainer.getChildren().addAll(acceptButton, declineButton);
                break;

            case 2:
                addInfoLabel("Select crew to assign to the salvage operation:", true);

                Map<String, Object> shipBoardData = getYourShipBoardData();

                if (shipBoardData == null) {
                    addInfoLabel("⚠️ Ship data not available. Please wait for synchronization.", true);
                    addGenericCrewInterface();
                    return;
                }

                Map<String, List<String>> crewMap = safeCastToStringListMap(shipBoardData.get("crew_map"));

                if (crewMap != null && !crewMap.isEmpty()) {
                    for (Map.Entry<String, List<String>> entry : crewMap.entrySet()) {
                        String coordString = entry.getKey(); // "x,y"
                        List<String> inhabitants = entry.getValue();

                        String[] coords = coordString.split(",");
                        int x = Integer.parseInt(coords[0]);
                        int y = Integer.parseInt(coords[1]);

                        createCrewRemovalCard(x, y, inhabitants);
                    }
                } else {
                    addGenericCrewInterface();
                }
                break;

            case 3:
                addInfoLabel("Processing salvage rewards. Cosmic credits are being added to your account.", false);
                break;

            default:
                addInfoLabel("Processing salvage operation...", false);
                break;
        }
    }


    private void addAbandonedStationActions(int internalState) {
        switch (internalState) {
            case 0:
                Button acceptButton = createActionButton("Explore Station",
                        e -> gameGUI.processCommand("accept"),
                        "Explore the abandoned station for resources");

                Button declineButton = createActionButton("Ignore Station",
                        e -> gameGUI.processCommand("decline"),
                        "Continue your journey without exploring");

                addInfoLabel("You've discovered an abandoned station. Do you want to explore it?", false);

                actionsContainer.getChildren().addAll(acceptButton, declineButton);
                break;

            case 1:
                // SOLO il pulsante stopEffect, non il finish resource management
                Button stopButton = createActionButton("Finish Collection",
                        e -> gameGUI.processCommand("stopEffect"),
                        "Stop collecting resources and continue journey");

                // Add resource selection UI - le risorse della carta appaiono SUBITO
                addResourceSelectionUIFromModel("Add resources to your ship:", true);

                // Il pulsante stop va alla fine, dopo le risorse
                actionsContainer.getChildren().add(stopButton);
                break;

            default:
                addInfoLabel("Processing station exploration...", false);
                break;
        }
    }


    private void addMeteorShowerActions(int internalState) {
        switch (internalState) {
            case 0:
                Button rollButton = createActionButton("Roll Meteor Dice",
                        e -> gameGUI.processCommand("rollMeteorDice"),
                        "Roll dice to determine meteor paths");

                addInfoLabel("A meteor shower is approaching! Roll dice to determine meteor paths.", false);
                actionsContainer.getChildren().add(rollButton);
                break;

            case 1:
                Button applyButton = createActionButton("Apply Meteor Effects",
                        e -> gameGUI.processCommand("applyEffect"),
                        "Apply the effects of the meteor shower");

                addInfoLabel("Meteor paths determined. Apply their effects on your ship.", false);
                actionsContainer.getChildren().add(applyButton);
                break;

            case 2:
                addShieldSelectionUI();
                break;

            case 3:
                addDoubleCannonSelectionUI();
                break;

            default:
                addInfoLabel("Processing meteor shower effects...", false);
                break;
        }
    }

    /*
    private void addPiratesActions(int internalState) {
        switch (internalState) {
            case 0:
                addInfoLabel("Pirates are approaching! Your ship's fire power is being calculated...", true);
                break;

            case 1:
                Button acceptButton = createActionButton("Fight Pirates",
                        e -> gameGUI.processCommand("accept"),
                        "Engage in battle with the space pirates");

                Button declineButton = createActionButton("Surrender",
                        e -> gameGUI.processCommand("decline"),
                        "Surrender to avoid a fight (you may lose resources)");

                addInfoLabel("Pirates are approaching! Do you want to fight them?", false);

                actionsContainer.getChildren().addAll(acceptButton, declineButton);
                break;

            case 2:
            case 3:
                Button rollButton = createActionButton("Roll Attack Dice",
                        e -> gameGUI.processCommand("rollShotDice"),
                        "Roll to determine your attack strength");

                addInfoLabel("Roll dice to determine your attack strength against the pirates.", false);

                actionsContainer.getChildren().add(rollButton);
                break;

            case 4:
                Button acceptRewardButton = createActionButton("Claim Reward",
                        e -> gameGUI.processCommand("acceptReward"),
                        "Claim your reward for defeating the pirates");

                Button declineRewardButton = createActionButton("Decline Reward",
                        e -> gameGUI.processCommand("declineReward"),
                        "Continue without claiming the reward");

                addInfoLabel("You defeated the pirates! Do you want to claim your reward?", false);

                actionsContainer.getChildren().addAll(acceptRewardButton, declineRewardButton);
                break;

            case 5:
                addShieldSelectionUI();
                break;

            case 6:
                Button applyButton = createActionButton("Apply Pirate Attack",
                        e -> gameGUI.processCommand("applyEffect"),
                        "Apply the effects of the pirate attack");

                addInfoLabel("Pirates are attacking! Apply the effects to your ship.", false);

                actionsContainer.getChildren().add(applyButton);
                break;

            default:
                addInfoLabel("Engaging with pirates...", false);
                break;
        }
    }

     */

    private void addPiratesActions(int internalState) {
        Map<String, Object> localModel = gameGUI.getLocalModel();

        switch (internalState) {
            case 0:
                addInfoLabel("Pirates are approaching! Your ship's fire power is being calculated...", true);
                break;

            case 1:
                // State 1: Rolling shot dice
                Button rollDiceButton = createActionButton("Roll Shot Dice",
                        e -> gameGUI.processCommand("rollShotDice"),
                        "Roll dice to determine your attack strength");

                addInfoLabel("Roll dice to determine your attack strength against the pirates.", true);
                actionsContainer.getChildren().add(rollDiceButton);
                break;

            case 2:
                // State 2: Applying effect after dice roll
                Button applyEffectButton = createActionButton("Apply Effect",
                        e -> gameGUI.processCommand("applyEffect"),
                        "Apply the effects of the pirate attack based on dice results");

                addInfoLabel("Pirates attack result determined. Apply the effects on your ship.", true);
                actionsContainer.getChildren().add(applyEffectButton);
                break;

            case 3:
                // State 3: Shield activation decision
                addShieldSelectionUI();
                break;

            case 4:
                // State 4: Reward decision
                Button acceptRewardButton = createActionButton("Accept Reward",
                        e -> gameGUI.processCommand("acceptReward"),
                        "Claim your reward for defeating the pirates");

                Button declineRewardButton = createActionButton("Decline Reward",
                        e -> gameGUI.processCommand("declineReward"),
                        "Continue without claiming the reward");

                addInfoLabel("You defeated the pirates! Do you want to claim your reward?", true);
                actionsContainer.getChildren().addAll(acceptRewardButton, declineRewardButton);
                break;

            default:
                addInfoLabel("Engaging with pirates...", false);
                break;
        }
    }

    private void addPlanetsActions(int internalState) {
        switch (internalState) {
            case 0:
                Button choosePlanetButton = createActionButton("Choose Planet",
                        e -> showPlanetSelectionDialog(),
                        "Select a planet to visit for resources");

                Button declineButton = createActionButton("Skip Planet System",
                        e -> gameGUI.processCommand("decline"),
                        "Continue your journey without visiting a planet");

                addInfoLabel("You've reached a planet system. Do you want to visit a planet?", false);

                actionsContainer.getChildren().addAll(choosePlanetButton, declineButton);
                break;

            case 2:
                // SOLO il pulsante stopEffect, non il finish resource management
                Button stopButton = createActionButton("Finish Collection",
                        e -> gameGUI.processCommand("stopEffect"),
                        "Stop collecting resources and continue journey");

                // Le risorse della carta appaiono SUBITO
                addResourceSelectionUIFromModel("Collect resources from the planet:", true);

                // Il pulsante stop va alla fine
                actionsContainer.getChildren().add(stopButton);
                break;

            default:
                addInfoLabel("Preparing for planetary landing...", false);
                break;
        }
    }
    private void addSlaversActions(int internalState) {
        switch (internalState) {
            case 0:
                addInfoLabel("Slavers are attacking! Your ship's fire power is being calculated...", true);
                break;

            case 1:
                addInfoLabel("Slavers are kidnapping crew! Select crew members to remove:", true);

                Map<String, Object> shipBoardData = getYourShipBoardData();

                if (shipBoardData == null) {
                    addInfoLabel("⚠️ Ship data not available. Please wait for synchronization.", true);
                    addGenericCrewInterface();
                    return;
                }

                Map<String, List<String>> crewMap = safeCastToStringListMap(shipBoardData.get("crew_map"));

                if (crewMap != null && !crewMap.isEmpty()) {
                    for (Map.Entry<String, List<String>> entry : crewMap.entrySet()) {
                        String coordString = entry.getKey(); // "x,y"
                        List<String> inhabitants = entry.getValue();

                        String[] coords = coordString.split(",");
                        int x = Integer.parseInt(coords[0]);
                        int y = Integer.parseInt(coords[1]);

                        createCrewRemovalCard(x, y, inhabitants);
                    }
                } else {
                    addGenericCrewInterface();
                }
                break;

            case 4:
                Button acceptRewardButton = createActionButton("Claim Reward",
                        e -> gameGUI.processCommand("acceptReward"),
                        "Claim your reward for defeating the slavers");

                Button declineRewardButton = createActionButton("Decline Reward",
                        e -> gameGUI.processCommand("declineReward"),
                        "Continue without claiming the reward");

                addInfoLabel("You defeated the slavers! Do you want to claim your reward?", false);
                actionsContainer.getChildren().addAll(acceptRewardButton, declineRewardButton);
                break;

            default:
                addInfoLabel("Dealing with slavers...", false);
                break;
        }
    }


    private void addSmugglersActions(int internalState) {
        Map<String, Object> localModel = gameGUI.getLocalModel();

        switch (internalState) {
            case 0:
                addInfoLabel("Smugglers want to negotiate! Your ship's fire power is being calculated...", true);
                break;

            case 1:
                Button acceptButton = createActionButton("Trade with Smugglers",
                        e -> gameGUI.processCommand("accept"),
                        "Trade resources with the smugglers");

                Button declineButton = createActionButton("Decline Trade",
                        e -> gameGUI.processCommand("decline"),
                        "Continue without trading with smugglers");

                addInfoLabel("Smugglers want to trade with you. Do you accept?", false);
                actionsContainer.getChildren().addAll(acceptButton, declineButton);
                break;

            case 2:
                addInfoLabel("Select rare resources to trade:", true);

                // Debug per capire il formato dei dati
                debugCoordinateData("rarest_holder", localModel.get("rarest_holder"));

                List<int[]> rarestHolders = safeCastToIntArrayList(localModel.get("rarest_holder"));
                String rarestType = (String) localModel.get("rarest");

                if (rarestHolders != null && !rarestHolders.isEmpty() && rarestType != null) {
                    System.err.println("Successfully parsed " + rarestHolders.size() + " coordinate pairs");
                    for (int[] coord : rarestHolders) {
                        System.err.println("Creating card for coordinates: [" + coord[0] + ", " + coord[1] + "]");
                        createRareResourceCard(coord[0], coord[1], rarestType);
                    }
                } else {
                    System.err.println("No rare resources available for trade.");
                    System.err.println("rarestHolders: " + rarestHolders);
                    System.err.println("rarestType: " + rarestType);

                    // Fornisci interfaccia generica come fallback
                    addGenericRareResourceInterface();
                }
                break;

            case 3:
                addInfoLabel("Select batteries to trade:", true);

                Map<String, Object> shipBoardData = getYourShipBoardData();

                if (shipBoardData == null) {
                    addInfoLabel("⚠️ Ship data not available. Please wait for synchronization.", true);
                    addGenericBatteryInterface();
                    return;
                }

                Map<String, Integer> batteryMap = safeCastToStringIntegerMap(shipBoardData.get("battery_map"));

                if (batteryMap != null && !batteryMap.isEmpty()) {
                    for (Map.Entry<String, Integer> entry : batteryMap.entrySet()) {
                        String coordString = entry.getKey(); // "x,y"

                        String[] coords = coordString.split(",");
                        int x = Integer.parseInt(coords[0]);
                        int y = Integer.parseInt(coords[1]);

                        createBatteryRemovalCard(x, y);
                    }
                } else {
                    addGenericBatteryInterface();
                }
                break;

            case 4:
                // SOLO il pulsante stopEffect, non il finish resource management
                Button stopButton = createActionButton("Finish Trading",
                        e -> gameGUI.processCommand("stopEffect"),
                        "Complete the trade and continue journey");

                // Le risorse della carta appaiono SUBITO
                addResourceSelectionUIFromModel("Choose resources to receive from smugglers:", true);

                // Il pulsante stop va alla fine
                actionsContainer.getChildren().add(stopButton);
                break;

            default:
                addInfoLabel("Negotiating with smugglers...", false);
                break;
        }
    }


    private void addWarZoneActions(int internalState) {
        switch (internalState) {
            case 0:
                addInfoLabel("Entering war zone! Finding the most vulnerable player...", true);
                break;

            case 1:
                addInfoLabel("War zone penalties are being applied. Please wait...", true);
                break;

            case 2:
                addInfoLabel("You're in a war zone! Remove crew members:", true);

                Map<String, Object> shipBoardData = getYourShipBoardData();

                if (shipBoardData == null) {
                    addInfoLabel("⚠️ Ship data not available. Please wait for synchronization.", true);
                    addGenericCrewInterface();
                    return;
                }

                Map<String, List<String>> crewMap = safeCastToStringListMap(shipBoardData.get("crew_map"));

                if (crewMap != null && !crewMap.isEmpty()) {
                    for (Map.Entry<String, List<String>> entry : crewMap.entrySet()) {
                        String coordString = entry.getKey(); // "x,y"
                        List<String> inhabitants = entry.getValue();

                        String[] coords = coordString.split(",");
                        int x = Integer.parseInt(coords[0]);
                        int y = Integer.parseInt(coords[1]);

                        createCrewRemovalCard(x, y, inhabitants);
                    }
                } else {
                    addGenericCrewInterface();
                }
                break;

            case 3:
                addInfoLabel("Resources are being depleted! Remove resources:", true);
                addResourceRemovalUI();
                break;

            case 4:
                Button rollButton = createActionButton("Roll Defense Dice",
                        e -> gameGUI.processCommand("rollShotDice"),
                        "Roll to determine your defense strength");

                addInfoLabel("Roll dice to determine your defense in the war zone.", false);
                actionsContainer.getChildren().add(rollButton);
                break;

            case 5:
                addShieldSelectionUI();
                break;

            case 6:
                Button applyButton = createActionButton("Apply War Zone Effects",
                        e -> gameGUI.processCommand("applyEffect"),
                        "Apply the effects of the war zone");

                addInfoLabel("Apply the effects of the war zone to your ship.", false);
                actionsContainer.getChildren().add(applyButton);
                break;

            default:
                addInfoLabel("Navigating through war zone...", false);
                break;
        }
    }



    private void addShieldSelectionUI() {
        addInfoLabel("Do you want to activate a shield against incoming attacks?", true);

        Map<String, Object> localModel = gameGUI.getLocalModel();

        // Verifica se ci sono scudi disponibili nelle coordinate della ship board
        // Per ora usa l'interfaccia generica, ma potrebbe essere migliorata
        // con informazioni specifiche sugli scudi disponibili

        GridPane shieldGrid = new GridPane();
        shieldGrid.setHgap(10);
        shieldGrid.setVgap(10);
        shieldGrid.setAlignment(Pos.CENTER);

        Label xLabel = new Label("Shield X:");
        xLabel.setTextFill(Color.WHITE);
        TextField xField = new TextField();
        xField.setPromptText("X");
        xField.setPrefWidth(80);

        Label yLabel = new Label("Shield Y:");
        yLabel.setTextFill(Color.WHITE);
        TextField yField = new TextField();
        yField.setPromptText("Y");
        yField.setPrefWidth(80);

        Button activateShieldButton = createActionButton("Activate Shield", e -> {
            try {
                int x = Integer.parseInt(xField.getText());
                int y = Integer.parseInt(yField.getText());
                gameGUI.processCommand("activateShield", x, y);
            } catch (NumberFormatException ex) {
                gameGUI.showError("Please enter valid coordinates");
            }
        }, "Activate a shield at the specified coordinates");

        Button declineShieldButton = createActionButton("Decline Shield",
                e -> gameGUI.processCommand("declineShield"),
                "Continue without activating a shield");

        shieldGrid.add(xLabel, 0, 0);
        shieldGrid.add(xField, 1, 0);
        shieldGrid.add(yLabel, 2, 0);
        shieldGrid.add(yField, 3, 0);
        shieldGrid.add(activateShieldButton, 0, 1, 2, 1);
        shieldGrid.add(declineShieldButton, 2, 1, 2, 1);

        shieldGrid.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.6); " +
                        "-fx-background-radius: 10; " +
                        "-fx-padding: 15px; " +
                        "-fx-border-color: #29B6F6; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 10;"
        );

        actionsContainer.getChildren().add(shieldGrid);
    }

    private void addDoubleCannonSelectionUI() {
        addInfoLabel("Do you want to activate a double cannon against incoming meteors?", true);

        Map<String, Object> localModel = gameGUI.getLocalModel();

        List<int[]> doubleCannons = safeCastToIntArrayList(localModel.get("double_cannons"));

        if (doubleCannons != null && !doubleCannons.isEmpty()) {
            for (int[] coord : doubleCannons) {
                createDoubleCannonCard(coord[0], coord[1]);
            }

            Button declineCannonButton = createActionButton("Decline Cannon",
                    e -> gameGUI.processCommand("declineDoubleCannon"),
                    "Continue without using a cannon");
            actionsContainer.getChildren().add(declineCannonButton);
        } else {
            addGenericDoubleCannonInterface();
        }
    }

    private void addResourceSelectionUIFromModel(String message, boolean allowAddingResources) {
        // Prima aggiungi il messaggio di istruzioni più visibile
        Label mainInstructionLabel = new Label("🎯 " + message);
        mainInstructionLabel.setWrapText(true);
        mainInstructionLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        mainInstructionLabel.setTextFill(Color.LIGHTGREEN);
        mainInstructionLabel.setPadding(new Insets(15));
        mainInstructionLabel.setMaxWidth(Double.MAX_VALUE);
        mainInstructionLabel.setAlignment(Pos.CENTER);
        mainInstructionLabel.setStyle(
                "-fx-background-color: rgba(0, 100, 0, 0.3); " +
                        "-fx-background-radius: 10; " +
                        "-fx-border-color: lightgreen; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 10;"
        );
        mainInstructionLabel.setEffect(new DropShadow(5, Color.GREEN));
        actionsContainer.getChildren().add(mainInstructionLabel);

        Map<String, Object> localModel = gameGUI.getLocalModel();
        Map<String, Object> shipBoardData = getYourShipBoardData();

        // Gestisci il caso in cui i dati della ship non sono disponibili
        Map<String, Map<String, Integer>> resourceMap = null;
        if (shipBoardData != null) {
            resourceMap = safeCastToStringResourceMap(shipBoardData.get("resource_map"));
        }

        Map<String, Integer> cardResources = safeCastToResourceMap(localModel.get("card_resources"));

        // PRIMA: Mostra sempre le risorse della carta se disponibili (molto visibile e SUBITO)
        if (cardResources != null && !cardResources.isEmpty()) {
            createCardResourceInterface(cardResources);
        }

        // SECONDO: Crea interfaccia per ogni hold con risorse
        boolean hasSpecificHolds = false;
        if (resourceMap != null && !resourceMap.isEmpty()) {
            hasSpecificHolds = true;

            Label holdsTitle = new Label("📦 YOUR SHIP'S HOLDS:");
            holdsTitle.setStyle("-fx-text-fill: #29B6F6; -fx-font-weight: bold; -fx-font-size: 16px;");
            holdsTitle.setPadding(new Insets(10, 0, 5, 0));
            actionsContainer.getChildren().add(holdsTitle);

            for (Map.Entry<String, Map<String, Integer>> entry : resourceMap.entrySet()) {
                String coordString = entry.getKey(); // "x,y"
                Map<String, Integer> resources = entry.getValue();

                String[] coords = coordString.split(",");
                int x = Integer.parseInt(coords[0]);
                int y = Integer.parseInt(coords[1]);

                createHoldResourceCard(x, y, resources);
            }
        } else if (shipBoardData != null) {
            // Se shipBoardData è disponibile ma resourceMap è vuoto
            Label noResourcesLabel = new Label("📦 No resources found in your ship's holds");
            noResourcesLabel.setStyle("-fx-text-fill: #FF9800; -fx-font-size: 14px; -fx-font-style: italic;");
            noResourcesLabel.setPadding(new Insets(10, 0, 5, 0));
            actionsContainer.getChildren().add(noResourcesLabel);
        } else {
            // Se shipBoardData non è disponibile
            Label syncLabel = new Label("⚠️ Ship data synchronization in progress...");
            syncLabel.setStyle("-fx-text-fill: #FFC107; -fx-font-size: 14px; -fx-font-weight: bold;");
            syncLabel.setPadding(new Insets(10, 0, 5, 0));
            actionsContainer.getChildren().add(syncLabel);
        }

        // SEMPRE: Mostra anche interfaccia generica per permettere azioni su qualsiasi hold
        Label genericTitle = new Label("🔧 MANUAL RESOURCE MANAGEMENT:");
        genericTitle.setStyle("-fx-text-fill: #FF9800; -fx-font-weight: bold; -fx-font-size: 16px;");
        genericTitle.setPadding(new Insets(15, 0, 5, 0));
        actionsContainer.getChildren().add(genericTitle);

        Label genericInstruction = new Label("💡 Use this section to add/remove resources from any hold on your ship:");
        genericInstruction.setStyle("-fx-text-fill: lightyellow; -fx-font-size: 14px; -fx-font-style: italic;");
        genericInstruction.setPadding(new Insets(0, 15, 10, 15));
        genericInstruction.setWrapText(true);
        actionsContainer.getChildren().add(genericInstruction);

        addGenericResourceInterface(allowAddingResources);
    }



    private void showPlanetSelectionDialog() {
        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle("Choose Planet");
        dialog.setHeaderText("Select a planet to visit");

        // Apply space theme styling
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setStyle(
                "-fx-background-color: #1a2746; " +
                        "-fx-background-radius: 15; " +
                        "-fx-border-color: #29B6F6; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 15;"
        );

        // Button types
        ButtonType selectButtonType = new ButtonType("Select Planet", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(selectButtonType, ButtonType.CANCEL);

        // Create container for planets
        VBox planetsBox = new VBox(15);
        planetsBox.setPadding(new Insets(20));
        planetsBox.setStyle("-fx-background-color: #1a2746;");

        // Get planet data from correct model
        Map<String, Object> localModel = gameGUI.getLocalModel();


        Map<String, String> planetsList = safeCastToStringMap(localModel.get("planets_list"));

        if (planetsList == null || planetsList.isEmpty()) {
            // Show error message
            Label errorLabel = new Label("Planet data is not available.\nPlease try again.");
            errorLabel.setStyle("-fx-text-fill: #FF9800; -fx-font-size: 16px; -fx-font-weight: bold;");
            errorLabel.setAlignment(Pos.CENTER);
            errorLabel.setWrapText(true);

            planetsBox.setAlignment(Pos.CENTER);
            planetsBox.getChildren().add(errorLabel);

            dialog.getDialogPane().lookupButton(selectButtonType).setDisable(true);
        } else {
            ToggleGroup planetsGroup = new ToggleGroup();

            for (Map.Entry<String, String> entry : planetsList.entrySet()) {
                String planetIndex = entry.getKey();
                String occupationStatus = entry.getValue();

                // Create UI components for the planet
                RadioButton planetButton = new RadioButton();
                planetButton.setUserData(Integer.parseInt(planetIndex));
                planetButton.setToggleGroup(planetsGroup);

                // Container for planet information
                HBox planetInfoBox = new HBox(10);

                // Colored circle to represent the planet
                Circle planetCircle = new Circle(20);
                planetCircle.setFill(getPlanetColor(planetIndex));
                planetCircle.setStroke(Color.WHITE);
                planetCircle.setStrokeWidth(1);

                // Determine if the planet is free
                boolean isFree = "free".equalsIgnoreCase(occupationStatus);

                if (!isFree) {
                    planetCircle.setFill(getPlanetColor(planetIndex).darker());
                    planetButton.setDisable(true);
                    planetInfoBox.setOpacity(0.5);
                }

                // Label with planet information
                String statusText = isFree ? "Available" : "Occupied by " + occupationStatus;
                Label planetLabel = new Label("Planet " + planetIndex + " - Status: " + statusText);
                planetLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

                if (!isFree) {
                    planetLabel.setText(planetLabel.getText() + " (Unavailable)");
                }

                planetInfoBox.getChildren().addAll(planetButton, planetCircle, planetLabel);
                planetInfoBox.setAlignment(Pos.CENTER_LEFT);

                // Hover effects only for available planets
                if (isFree) {
                    planetInfoBox.setOnMouseEntered(e ->
                            planetInfoBox.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1); -fx-background-radius: 5;"));
                    planetInfoBox.setOnMouseExited(e ->
                            planetInfoBox.setStyle(""));
                    planetInfoBox.setOnMouseClicked(e ->
                            planetButton.setSelected(true));
                }

                planetsBox.getChildren().add(planetInfoBox);
            }

            // Enable/disable selection button
            Node selectButton = dialog.getDialogPane().lookupButton(selectButtonType);
            selectButton.setDisable(true);

            planetsGroup.selectedToggleProperty().addListener((observable, oldValue, newValue) ->
                    selectButton.setDisable(newValue == null));
        }

        // Wrap in scroll pane
        ScrollPane scrollPane = new ScrollPane(planetsBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-padding: 0;");
        scrollPane.setPrefHeight(300);

        dialog.getDialogPane().setContent(scrollPane);

        // Style buttons
        dialogPane.lookupButton(selectButtonType).setStyle(
                "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                        "-fx-background-radius: 5; -fx-border-color: #81C784; " +
                        "-fx-border-width: 1; -fx-border-radius: 5; " +
                        "-fx-text-fill: white; -fx-font-weight: bold;"
        );

        dialogPane.lookupButton(ButtonType.CANCEL).setStyle(
                "-fx-background-color: linear-gradient(#455A64, #263238); " +
                        "-fx-background-radius: 5; -fx-border-color: #78909C; " +
                        "-fx-border-width: 1; -fx-border-radius: 5; " +
                        "-fx-text-fill: white; -fx-font-weight: bold;"
        );

        // Convert result
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == selectButtonType) {
                for (Node node : planetsBox.getChildren()) {
                    if (node instanceof HBox) {
                        for (Node child : ((HBox) node).getChildren()) {
                            if (child instanceof RadioButton) {
                                RadioButton rb = (RadioButton) child;
                                if (rb.isSelected()) {
                                    return (Integer) rb.getUserData();
                                }
                            }
                        }
                    }
                }
            }
            return null;
        });

        // Process result
        Optional<Integer> result = dialog.showAndWait();
        result.ifPresent(planetIndex -> gameGUI.processCommand("choosePlanet", planetIndex));
    }

    // Helper methods for creating specialized card interfaces

    private void createRareResourceCard(int x, int y, String rarestType) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15));
        card.setMinHeight(100);

        card.setStyle(
                "-fx-background-color: rgba(60, 20, 60, 0.9); " + // Colore diverso per rare
                        "-fx-background-radius: 12; " +
                        "-fx-border-color: #FF9800; " +
                        "-fx-border-width: 3; " +
                        "-fx-border-radius: 12;"
        );

        // Icona risorsa rara più prominente
        VBox iconBox = new VBox(5);
        iconBox.setAlignment(Pos.CENTER);

        Rectangle resourceIcon = new Rectangle(50, 50);
        resourceIcon.setArcWidth(8);
        resourceIcon.setArcHeight(8);
        resourceIcon.setFill(getResourceColor(rarestType));
        resourceIcon.setEffect(new Glow(1.0)); // Massimo glow per rare

        // Etichetta "RARE" animata
        Label rareLabel = new Label("💎 RARE");
        rareLabel.setStyle("-fx-text-fill: #FF9800; -fx-font-weight: bold; -fx-font-size: 12px;");

        // Animazione per "RARE"
        FadeTransition rareAnimation = new FadeTransition(Duration.seconds(1), rareLabel);
        rareAnimation.setFromValue(0.5);
        rareAnimation.setToValue(1.0);
        rareAnimation.setCycleCount(FadeTransition.INDEFINITE);
        rareAnimation.setAutoReverse(true);
        rareAnimation.play();

        iconBox.getChildren().addAll(resourceIcon, rareLabel);

        // Informazioni miglioriate
        VBox infoBox = new VBox(8);

        Label typeLabel = new Label("💎 RARE RESOURCE: " + rarestType);
        typeLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        typeLabel.setTextFill(Color.WHITE);
        typeLabel.setEffect(new DropShadow(3, Color.ORANGE));

        // Coordinate più visibili
        Label coordLabel = new Label("📍 LOCATION: (" + x + ", " + y + ")");
        coordLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        coordLabel.setTextFill(Color.CYAN);
        coordLabel.setEffect(new DropShadow(3, Color.CYAN));

        HBox coordBox = new HBox(coordLabel);
        coordBox.setPadding(new Insets(5, 10, 5, 10));
        coordBox.setStyle(
                "-fx-background-color: rgba(0, 255, 255, 0.2); " +
                        "-fx-background-radius: 6; " +
                        "-fx-border-color: cyan; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 6;"
        );

        infoBox.getChildren().addAll(typeLabel, coordBox);

        // Controlli per trading
        VBox controlsBox = new VBox(10);
        controlsBox.setAlignment(Pos.CENTER_RIGHT);

        TextField quantityField = new TextField();
        quantityField.setPromptText("Quantity");
        quantityField.setPrefWidth(80);
        quantityField.setStyle("-fx-font-size: 14px;");

        Button tradeButton = createActionButton("💰 TRADE", e -> {
            try {
                int quantity = Integer.parseInt(quantityField.getText());
                gameGUI.processCommand("removeRare", x, y, quantity);
                quantityField.clear(); // Reset campo per nuove azioni
            } catch (NumberFormatException ex) {
                gameGUI.showError("Please enter a valid quantity");
            }
        }, "Trade the specified amount of rare resources");

        controlsBox.getChildren().addAll(quantityField, tradeButton);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll(iconBox, infoBox, spacer, controlsBox);

        DropShadow shadow = new DropShadow(15, Color.ORANGE);
        card.setEffect(shadow);

        // Hover effects
        card.setOnMouseEntered(e -> {
            shadow.setRadius(20);
            card.setEffect(shadow);
            card.setScaleX(1.02);
            card.setScaleY(1.02);
        });

        card.setOnMouseExited(e -> {
            shadow.setRadius(15);
            card.setEffect(shadow);
            card.setScaleX(1.0);
            card.setScaleY(1.0);
        });

        actionsContainer.getChildren().add(card);
    }

    private void createBatteryRemovalCard(int x, int y) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15));
        card.setMinHeight(100);

        card.setStyle(
                "-fx-background-color: rgba(60, 40, 20, 0.9); " +
                        "-fx-background-radius: 12; " +
                        "-fx-border-color: #FFC107; " +
                        "-fx-border-width: 3; " +
                        "-fx-border-radius: 12;"
        );

        // Icona batteria più prominente
        VBox iconBox = new VBox(5);
        iconBox.setAlignment(Pos.CENTER);

        Rectangle batteryIcon = new Rectangle(50, 50);
        batteryIcon.setArcWidth(8);
        batteryIcon.setArcHeight(8);

        Stop[] stops = new Stop[] {
                new Stop(0, Color.rgb(255, 193, 7)),
                new Stop(1, Color.rgb(255, 152, 0))
        };
        LinearGradient gradient = new LinearGradient(0, 0, 1, 1, true, null, stops);
        batteryIcon.setFill(gradient);
        batteryIcon.setStroke(Color.WHITE);
        batteryIcon.setStrokeWidth(2);
        batteryIcon.setEffect(new Glow(0.8));

        Label batteryLabel = new Label("🔋");
        batteryLabel.setStyle("-fx-font-size: 16px;");

        iconBox.getChildren().addAll(batteryIcon, batteryLabel);

        // Informazioni miglioriate
        VBox infoBox = new VBox(8);

        Label typeLabel = new Label("🔋 ENERGY HOLDER");
        typeLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        typeLabel.setTextFill(Color.WHITE);
        typeLabel.setEffect(new DropShadow(3, Color.ORANGE));

        // Coordinate molto visibili
        Label coordLabel = new Label("📍 POSITION: (" + x + ", " + y + ")");
        coordLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        coordLabel.setTextFill(Color.CYAN);
        coordLabel.setEffect(new DropShadow(5, Color.CYAN));

        HBox coordBox = new HBox(coordLabel);
        coordBox.setPadding(new Insets(6, 10, 6, 10));
        coordBox.setStyle(
                "-fx-background-color: rgba(0, 255, 255, 0.2); " +
                        "-fx-background-radius: 8; " +
                        "-fx-border-color: cyan; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 8;"
        );

        infoBox.getChildren().addAll(typeLabel, coordBox);

        Button removeBatteryButton = createActionButton("🔋➖ REMOVE BATTERY", e -> {
            gameGUI.processCommand("removeBatteryFromComponent", x, y);
            // Il pulsante potrebbe essere usato più volte se necessario
        }, "Remove a battery from this energy holder for trade");

        removeBatteryButton.setPrefWidth(160);
        removeBatteryButton.setPrefHeight(45);
        removeBatteryButton.setStyle(
                "-fx-background-color: linear-gradient(#FF9800, #E65100); " +
                        "-fx-background-radius: 10; -fx-border-color: #FFB74D; " +
                        "-fx-border-width: 2; -fx-border-radius: 10; " +
                        "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll(iconBox, infoBox, spacer, removeBatteryButton);

        DropShadow shadow = new DropShadow(15, Color.ORANGE);
        card.setEffect(shadow);

        // Hover effects
        card.setOnMouseEntered(e -> {
            shadow.setRadius(20);
            card.setEffect(shadow);
            card.setScaleX(1.02);
            card.setScaleY(1.02);
        });

        card.setOnMouseExited(e -> {
            shadow.setRadius(15);
            card.setEffect(shadow);
            card.setScaleX(1.0);
            card.setScaleY(1.0);
        });

        actionsContainer.getChildren().add(card);
    }

    private void createCrewRemovalCard(int x, int y, List<String> inhabitants) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15));
        card.setMinHeight(120);

        card.setStyle(
                "-fx-background-color: rgba(60, 20, 20, 0.9); " +
                        "-fx-background-radius: 12; " +
                        "-fx-border-color: #E91E63; " +
                        "-fx-border-width: 3; " +
                        "-fx-border-radius: 12;"
        );

        // Icona cabina migliorata
        VBox iconBox = new VBox(5);
        iconBox.setAlignment(Pos.CENTER);

        Rectangle cabinIcon = new Rectangle(55, 55);
        cabinIcon.setArcWidth(8);
        cabinIcon.setArcHeight(8);
        cabinIcon.setFill(Color.rgb(233, 30, 99, 0.8));
        cabinIcon.setStroke(Color.WHITE);
        cabinIcon.setStrokeWidth(2);
        cabinIcon.setEffect(new Glow(0.7));

        // Numero abitanti visibile
        Label crewCountLabel = new Label(String.valueOf(inhabitants.size()));
        crewCountLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 18px;");
        crewCountLabel.setEffect(new DropShadow(3, Color.WHITE));

        iconBox.getChildren().addAll(cabinIcon, crewCountLabel);

        // Informazioni miglioriate
        VBox infoBox = new VBox(10);

        Label typeLabel = new Label("👥 CABIN WITH CREW");
        typeLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        typeLabel.setTextFill(Color.WHITE);
        typeLabel.setEffect(new DropShadow(3, Color.PINK));

        // Coordinate molto visibili
        Label coordLabel = new Label("📍 CABIN LOCATION: (" + x + ", " + y + ")");
        coordLabel.setFont(Font.font("System", FontWeight.BOLD, 15));
        coordLabel.setTextFill(Color.CYAN);
        coordLabel.setEffect(new DropShadow(5, Color.CYAN));

        HBox coordBox = new HBox(coordLabel);
        coordBox.setPadding(new Insets(8, 12, 8, 12));
        coordBox.setStyle(
                "-fx-background-color: rgba(0, 255, 255, 0.25); " +
                        "-fx-background-radius: 8; " +
                        "-fx-border-color: cyan; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 8;"
        );

        // Lista equipaggio visibile
        StringBuilder crewText = new StringBuilder("Crew Members: ");
        for (int i = 0; i < inhabitants.size(); i++) {
            crewText.append(inhabitants.get(i));
            if (i < inhabitants.size() - 1) {
                crewText.append(", ");
            }
        }

        Label crewLabel = new Label(crewText.toString());
        crewLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        crewLabel.setTextFill(Color.LIGHTBLUE);
        crewLabel.setWrapText(true);
        crewLabel.setMaxWidth(250);

        infoBox.getChildren().addAll(typeLabel, coordBox, crewLabel);

        // Pulsante azione migliorato - supporta azioni multiple
        VBox actionBox = new VBox(10);
        actionBox.setAlignment(Pos.CENTER_RIGHT);

        Label actionInstruction = new Label("⚠️ Remove crew member:");
        actionInstruction.setStyle("-fx-text-fill: yellow; -fx-font-size: 12px; -fx-font-weight: bold;");

        Button removeCrewButton = createActionButton("👤➖ REMOVE INHABITANT", e -> {
            if (this.gameGUI.getCurrentCard().equals("AbandonedShip") || this.gameGUI.getCurrentCard().equals("WarZone")) {
                gameGUI.processCommand("removeAstro", x, y);
            }else{
                gameGUI.processCommand("removeAnInhabitant", x, y);
            }
        }, "Remove an inhabitant from this cabin (you may need to remove multiple)");

        removeCrewButton.setPrefWidth(180);
        removeCrewButton.setPrefHeight(45);
        removeCrewButton.setStyle(
                "-fx-background-color: linear-gradient(#F44336, #B71C1C); " +
                        "-fx-background-radius: 10; -fx-border-color: #E57373; " +
                        "-fx-border-width: 2; -fx-border-radius: 10; " +
                        "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
        );

        actionBox.getChildren().addAll(actionInstruction, removeCrewButton);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll(iconBox, infoBox, spacer, actionBox);

        DropShadow shadow = new DropShadow(15, Color.rgb(233, 30, 99));
        card.setEffect(shadow);

        // Hover effects
        card.setOnMouseEntered(e -> {
            shadow.setRadius(20);
            shadow.setColor(Color.RED);
            card.setEffect(shadow);
            card.setScaleX(1.02);
            card.setScaleY(1.02);
        });

        card.setOnMouseExited(e -> {
            shadow.setRadius(15);
            shadow.setColor(Color.rgb(233, 30, 99));
            card.setEffect(shadow);
            card.setScaleX(1.0);
            card.setScaleY(1.0);
        });

        // Set vertical stack
        // Opzione 3: Combinazione - massimo 600px ma si adatta se il contenitore è più piccolo
        card.prefWidthProperty().bind(
                Bindings.min(600, actionsContainer.widthProperty().subtract(100))
        );

        actionsContainer.getChildren().add(card);
    }


    private void createHoldResourceCard(int x, int y, Map<String, Integer> resources) {
        VBox holdCard = new VBox(15);
        holdCard.setPadding(new Insets(20));
        holdCard.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.8); " +
                        "-fx-background-radius: 12; " +
                        "-fx-border-color: #4CAF50; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 12;"
        );

        // Header migliorato
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Label holdLabel = new Label("📦 HOLD at (" + x + ", " + y + ")");
        holdLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16px;");
        holdLabel.setEffect(new DropShadow(3, Color.WHITE));

        headerBox.getChildren().add(holdLabel);

        // Risorse disponibili con layout migliorato
        FlowPane resourcesFlow = new FlowPane(10, 5);
        resourcesFlow.setAlignment(Pos.CENTER_LEFT);

        Label availableLabel = new Label("Current Resources:");
        availableLabel.setStyle("-fx-text-fill: lightgray; -fx-font-size: 14px; -fx-font-weight: bold;");

        for (Map.Entry<String, Integer> resource : resources.entrySet()) {
            if (resource.getValue() > 0) {
                HBox resourceItem = new HBox(5);
                resourceItem.setAlignment(Pos.CENTER);
                resourceItem.setPadding(new Insets(3, 8, 3, 8));
                resourceItem.setStyle(
                        "-fx-background-color: rgba(0, 0, 0, 0.5); " +
                                "-fx-background-radius: 15; " +
                                "-fx-border-color: " + getResourceColorString(resource.getKey()) + "; " +
                                "-fx-border-width: 1; " +
                                "-fx-border-radius: 15;"
                );

                Circle resourceDot = new Circle(5);
                resourceDot.setFill(getResourceColor(resource.getKey()));

                Label resourceText = new Label(resource.getKey() + ": " + resource.getValue());
                resourceText.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");

                resourceItem.getChildren().addAll(resourceDot, resourceText);
                resourcesFlow.getChildren().add(resourceItem);
            }
        }

        // Controlli azione con layout migliorato
        GridPane controlsGrid = new GridPane();
        controlsGrid.setHgap(15);
        controlsGrid.setVgap(15);
        controlsGrid.setAlignment(Pos.CENTER);
        controlsGrid.setPadding(new Insets(15, 0, 0, 0));

        ComboBox<String> resourceTypeCombo = new ComboBox<>();
        resourceTypeCombo.getItems().addAll("RED", "BLUE", "GREEN", "YELLOW");
        resourceTypeCombo.setPromptText("Resource Type");
        resourceTypeCombo.setPrefWidth(120);

        TextField quantityField = new TextField();
        quantityField.setPromptText("Qty");
        quantityField.setPrefWidth(60);

        // Pulsanti con hover effects corretti
        Button addButton = new Button("➕ ADD");
        addButton.setPrefWidth(100);
        addButton.setPrefHeight(35);

        // STILE INIZIALE ADD - Verde
        addButton.setStyle(
                "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                        "-fx-background-radius: 8; -fx-border-color: #81C784; " +
                        "-fx-border-width: 1; -fx-border-radius: 8; " +
                        "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
        );

        // HOVER EFFECTS ADD
        addButton.setOnMouseEntered(e -> {
            addButton.setStyle(
                    "-fx-background-color: linear-gradient(#66BB6A, #388E3C); " +
                            "-fx-background-radius: 8; -fx-border-color: #A5D6A7; " +
                            "-fx-border-width: 1; -fx-border-radius: 8; " +
                            "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
            );
        });

        addButton.setOnMouseExited(e -> {
            addButton.setStyle(
                    "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                            "-fx-background-radius: 8; -fx-border-color: #81C784; " +
                            "-fx-border-width: 1; -fx-border-radius: 8; " +
                            "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
            );
        });

        Button removeButton = new Button("➖ REMOVE");
        removeButton.setPrefWidth(100);
        removeButton.setPrefHeight(35);

        // STILE INIZIALE REMOVE - Rosso
        removeButton.setStyle(
                "-fx-background-color: linear-gradient(#F44336, #B71C1C); " +
                        "-fx-background-radius: 8; -fx-border-color: #E57373; " +
                        "-fx-border-width: 1; -fx-border-radius: 8; " +
                        "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
        );

        // HOVER EFFECTS REMOVE - Rosso più chiaro (NON VERDE!)
        removeButton.setOnMouseEntered(e -> {
            removeButton.setStyle(
                    "-fx-background-color: linear-gradient(#EF5350, #D32F2F); " +
                            "-fx-background-radius: 8; -fx-border-color: #FFAB91; " +
                            "-fx-border-width: 1; -fx-border-radius: 8; " +
                            "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
            );
        });

        removeButton.setOnMouseExited(e -> {
            removeButton.setStyle(
                    "-fx-background-color: linear-gradient(#F44336, #B71C1C); " +
                            "-fx-background-radius: 8; -fx-border-color: #E57373; " +
                            "-fx-border-width: 1; -fx-border-radius: 8; " +
                            "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
            );
        });

        // Actions
        addButton.setOnAction(e -> {
            try {
                String resourceType = resourceTypeCombo.getValue();
                int quantity = Integer.parseInt(quantityField.getText());

                if (resourceType == null || resourceType.isEmpty()) {
                    gameGUI.showError("Please select a resource type");
                    return;
                }

                gameGUI.processCommand("addResources", x, y, resourceType, quantity);
                quantityField.clear();
                resourceTypeCombo.setValue(null);

            } catch (NumberFormatException ex) {
                gameGUI.showError("Please enter a valid quantity");
            }
        });

        removeButton.setOnAction(e -> {
            try {
                String resourceType = resourceTypeCombo.getValue();
                int quantity = Integer.parseInt(quantityField.getText());

                if (resourceType == null || resourceType.isEmpty()) {
                    gameGUI.showError("Please select a resource type");
                    return;
                }

                gameGUI.processCommand("removeResources", x, y, resourceType, quantity);
                quantityField.clear();
                resourceTypeCombo.setValue(null);

            } catch (NumberFormatException ex) {
                gameGUI.showError("Please enter a valid quantity");
            }
        });

        // Layout griglia
        controlsGrid.add(new Label("Resource:"), 0, 0);
        controlsGrid.add(resourceTypeCombo, 1, 0);
        controlsGrid.add(new Label("Quantity:"), 2, 0);
        controlsGrid.add(quantityField, 3, 0);
        controlsGrid.add(addButton, 0, 1, 2, 1);
        controlsGrid.add(removeButton, 2, 1, 2, 1);

        // Istruzioni chiare
        Label instructionLabel = new Label("💡 Select resource type and quantity, then choose ADD or REMOVE. You can repeat these actions multiple times.");
        instructionLabel.setStyle("-fx-text-fill: lightyellow; -fx-font-size: 12px; -fx-font-style: italic;");
        instructionLabel.setWrapText(true);
        instructionLabel.setTextAlignment(TextAlignment.CENTER);

        holdCard.getChildren().addAll(headerBox, availableLabel, resourcesFlow, controlsGrid, instructionLabel);

        DropShadow shadow = new DropShadow(10, Color.GREEN);
        holdCard.setEffect(shadow);

        // RIMUOVERE eventuali ScrollPane - tutto direttamente nel container principale
        actionsContainer.getChildren().add(holdCard);
    }

    private void createCardResourceInterface(Map<String, Integer> cardResources) {
        VBox cardResourceBox = new VBox(15);
        cardResourceBox.setPadding(new Insets(20));
        cardResourceBox.setStyle(
                "-fx-background-color: rgba(60, 30, 20, 0.9); " +
                        "-fx-background-radius: 15; " +
                        "-fx-border-color: #FFD700; " +
                        "-fx-border-width: 3; " +
                        "-fx-border-radius: 15;"
        );

        // Titolo più prominente
        Label cardLabel = new Label("🎴 MISSION RESOURCES AVAILABLE:");
        cardLabel.setStyle("-fx-text-fill: #FFD700; -fx-font-weight: bold; -fx-font-size: 18px;");
        cardLabel.setEffect(new DropShadow(5, Color.GOLD));

        // Crea una griglia per le risorse
        GridPane resourceGrid = new GridPane();
        resourceGrid.setHgap(15);
        resourceGrid.setVgap(10);
        resourceGrid.setAlignment(Pos.CENTER);

        int col = 0;
        for (Map.Entry<String, Integer> resource : cardResources.entrySet()) {
            if (resource.getValue() > 0) {
                VBox resourceBox = new VBox(5);
                resourceBox.setAlignment(Pos.CENTER);
                resourceBox.setPadding(new Insets(10));
                resourceBox.setStyle(
                        "-fx-background-color: rgba(0, 0, 0, 0.5); " +
                                "-fx-background-radius: 10; " +
                                "-fx-border-color: " + getResourceColorString(resource.getKey()) + "; " +
                                "-fx-border-width: 2; " +
                                "-fx-border-radius: 10;"
                );

                // Icona risorsa (cerchio colorato)
                Circle resourceIcon = new Circle(15);
                resourceIcon.setFill(getResourceColor(resource.getKey()));
                resourceIcon.setStroke(Color.WHITE);
                resourceIcon.setStrokeWidth(2);
                resourceIcon.setEffect(new Glow(0.3));

                // Nome risorsa
                Label resourceName = new Label(resource.getKey());
                resourceName.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");

                // Quantità risorsa - molto visibile
                Label resourceQuantity = new Label(String.valueOf(resource.getValue()));
                resourceQuantity.setStyle("-fx-text-fill: " + getResourceColorString(resource.getKey()) +
                        "; -fx-font-weight: bold; -fx-font-size: 20px;");
                resourceQuantity.setEffect(new DropShadow(3, getResourceColor(resource.getKey())));

                resourceBox.getChildren().addAll(resourceIcon, resourceName, resourceQuantity);
                resourceGrid.add(resourceBox, col, 0);
                col++;
            }
        }

        // Messaggio di istruzioni
        Label instructionLabel = new Label("💡 Use these resources to enhance your ship during this mission");
        instructionLabel.setStyle("-fx-text-fill: lightyellow; -fx-font-size: 14px; -fx-font-style: italic;");
        instructionLabel.setWrapText(true);
        instructionLabel.setTextAlignment(TextAlignment.CENTER);

        cardResourceBox.getChildren().addAll(cardLabel, resourceGrid, instructionLabel);

        // Effetto animato per attirare l'attenzione
        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(2), cardResourceBox);
        fadeTransition.setFromValue(0.7);
        fadeTransition.setToValue(1.0);
        fadeTransition.setCycleCount(FadeTransition.INDEFINITE);
        fadeTransition.setAutoReverse(true);
        fadeTransition.play();

        actionsContainer.getChildren().add(0, cardResourceBox); // Aggiungi in cima per visibilità
    }

    private String getResourceColorString(String resourceType) {
        switch (resourceType.toUpperCase()) {
            case "RED": return "#F44336";
            case "BLUE": return "#2196F3";
            case "GREEN": return "#4CAF50";
            case "YELLOW": return "#FFEB3B";
            default: return "#9E9E9E";
        }
    }

    private void createDoubleCannonCard(int x, int y) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(10));
        card.setMinHeight(80);

        card.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.8); " +
                        "-fx-background-radius: 10; " +
                        "-fx-border-color: #FF5722; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 10;"
        );

        // Icona cannone
        Rectangle cannonIcon = new Rectangle(40, 40);
        cannonIcon.setArcWidth(5);
        cannonIcon.setArcHeight(5);

        Stop[] stops = new Stop[] {
                new Stop(0, Color.rgb(255, 87, 34)),
                new Stop(1, Color.rgb(183, 28, 28))
        };
        LinearGradient gradient = new LinearGradient(0, 0, 1, 1, true, null, stops);
        cannonIcon.setFill(gradient);
        cannonIcon.setEffect(new Glow(0.5));

        VBox infoBox = new VBox(5);
        Label typeLabel = new Label("DOUBLE CANNON");
        typeLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        typeLabel.setTextFill(Color.WHITE);

        Label coordLabel = new Label("Position: (" + x + ", " + y + ")");
        coordLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        coordLabel.setTextFill(Color.LIGHTGRAY);

        infoBox.getChildren().addAll(typeLabel, coordLabel);

        Button activateCannonButton = createActionButton("Activate", e -> {
            gameGUI.processCommand("activateDoubleCannon", x, y);
        }, "Activate this double cannon against meteors");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll(cannonIcon, infoBox, spacer, activateCannonButton);

        DropShadow shadow = new DropShadow(10, Color.BLACK);
        card.setEffect(shadow);

        actionsContainer.getChildren().add(card);
    }

    // Generic fallback interfaces

    private void addResourceRemovalUI() {
        // Resource types
        ComboBox<String> resourceTypeComboBox = new ComboBox<>();
        resourceTypeComboBox.getItems().addAll("RED", "BLUE", "GREEN", "YELLOW");
        resourceTypeComboBox.setPromptText("Resource Type");
        resourceTypeComboBox.setPrefWidth(150);

        // Add resource selection UI
        GridPane resourceGrid = new GridPane();
        resourceGrid.setHgap(10);
        resourceGrid.setVgap(10);
        resourceGrid.setAlignment(Pos.CENTER);

        Label xLabel = new Label("Hold X:");
        xLabel.setTextFill(Color.WHITE);
        TextField xField = new TextField();
        xField.setPromptText("X");
        xField.setPrefWidth(80);

        Label yLabel = new Label("Hold Y:");
        yLabel.setTextFill(Color.WHITE);
        TextField yField = new TextField();
        yField.setPromptText("Y");
        yField.setPrefWidth(80);

        Label quantityLabel = new Label("Quantity:");
        quantityLabel.setTextFill(Color.WHITE);
        TextField quantityField = new TextField();
        quantityField.setPromptText("Qty");
        quantityField.setPrefWidth(80);

        Button removeResourceButton = createActionButton("Remove Resource", e -> {
            try {
                int x = Integer.parseInt(xField.getText());
                int y = Integer.parseInt(yField.getText());
                String resourceType = resourceTypeComboBox.getValue();
                int quantity = Integer.parseInt(quantityField.getText());

                if (resourceType == null || resourceType.isEmpty()) {
                    gameGUI.showError("Please select a resource type");
                    return;
                }

                gameGUI.processCommand("removeResources", x, y, resourceType, quantity);
            } catch (NumberFormatException ex) {
                gameGUI.showError("Please enter valid values");
            }
        }, "Remove resources from the specified hold");

        resourceGrid.add(xLabel, 0, 0);
        resourceGrid.add(xField, 1, 0);
        resourceGrid.add(yLabel, 2, 0);
        resourceGrid.add(yField, 3, 0);
        resourceGrid.add(resourceTypeComboBox, 0, 1, 2, 1);
        resourceGrid.add(quantityLabel, 2, 1);
        resourceGrid.add(quantityField, 3, 1);
        resourceGrid.add(removeResourceButton, 0, 2, 4, 1);

        resourceGrid.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.6); " +
                        "-fx-background-radius: 10; " +
                        "-fx-padding: 15px; " +
                        "-fx-border-color: #F44336; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 10;"
        );

        actionsContainer.getChildren().add(resourceGrid);
    }

    private void addGenericResourceInterface(boolean allowAddingResources) {
        VBox genericResourceBox = new VBox(15);
        genericResourceBox.setPadding(new Insets(20));
        genericResourceBox.setStyle(
                "-fx-background-color: rgba(40, 30, 60, 0.8); " +
                        "-fx-background-radius: 12; " +
                        "-fx-border-color: #FF9800; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 12;"
        );

        Label titleLabel = new Label("⚙️ MANUAL HOLD MANAGEMENT");
        titleLabel.setStyle("-fx-text-fill: #FF9800; -fx-font-weight: bold; -fx-font-size: 16px;");
        titleLabel.setAlignment(Pos.CENTER);
        titleLabel.setMaxWidth(Double.MAX_VALUE);

        // Grid per i controlli
        GridPane controlsGrid = new GridPane();
        controlsGrid.setHgap(15);
        controlsGrid.setVgap(15);
        controlsGrid.setAlignment(Pos.CENTER);
        controlsGrid.setPadding(new Insets(15));

        // Labels
        Label xLabel = new Label("Hold X:");
        xLabel.setTextFill(Color.WHITE);
        xLabel.setStyle("-fx-font-weight: bold;");

        Label yLabel = new Label("Hold Y:");
        yLabel.setTextFill(Color.WHITE);
        yLabel.setStyle("-fx-font-weight: bold;");

        Label resourceLabel = new Label("Resource:");
        resourceLabel.setTextFill(Color.WHITE);
        resourceLabel.setStyle("-fx-font-weight: bold;");

        Label quantityLabel = new Label("Quantity:");
        quantityLabel.setTextFill(Color.WHITE);
        quantityLabel.setStyle("-fx-font-weight: bold;");

        // Input fields
        TextField xField = new TextField();
        xField.setPromptText("X coord");
        xField.setPrefWidth(80);

        TextField yField = new TextField();
        yField.setPromptText("Y coord");
        yField.setPrefWidth(80);

        ComboBox<String> resourceTypeComboBox = new ComboBox<>();
        resourceTypeComboBox.getItems().addAll("RED", "BLUE", "GREEN", "YELLOW");
        resourceTypeComboBox.setPromptText("Resource Type");
        resourceTypeComboBox.setPrefWidth(120);

        TextField quantityField = new TextField();
        quantityField.setPromptText("Amount");
        quantityField.setPrefWidth(80);

        // Buttons con hover effects corretti
        Button addResourceButton = new Button("➕ ADD RESOURCE");
        addResourceButton.setPrefWidth(160);
        addResourceButton.setPrefHeight(40);

        // STILE INIZIALE ADD - Verde
        addResourceButton.setStyle(
                "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                        "-fx-background-radius: 8; -fx-border-color: #81C784; " +
                        "-fx-border-width: 1; -fx-border-radius: 8; " +
                        "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
        );

        // HOVER EFFECTS ADD - Verde più chiaro
        addResourceButton.setOnMouseEntered(e -> {
            addResourceButton.setStyle(
                    "-fx-background-color: linear-gradient(#66BB6A, #388E3C); " +
                            "-fx-background-radius: 8; -fx-border-color: #A5D6A7; " +
                            "-fx-border-width: 1; -fx-border-radius: 8; " +
                            "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
            );
        });

        addResourceButton.setOnMouseExited(e -> {
            addResourceButton.setStyle(
                    "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                            "-fx-background-radius: 8; -fx-border-color: #81C784; " +
                            "-fx-border-width: 1; -fx-border-radius: 8; " +
                            "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
            );
        });

        Button removeResourceButton = new Button("➖ REMOVE RESOURCE");
        removeResourceButton.setPrefWidth(160);
        removeResourceButton.setPrefHeight(40);

        // STILE INIZIALE REMOVE - Rosso
        removeResourceButton.setStyle(
                "-fx-background-color: linear-gradient(#F44336, #B71C1C); " +
                        "-fx-background-radius: 8; -fx-border-color: #E57373; " +
                        "-fx-border-width: 1; -fx-border-radius: 8; " +
                        "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
        );

        // HOVER EFFECTS REMOVE - Rosso più chiaro (NON VERDE!)
        removeResourceButton.setOnMouseEntered(e -> {
            removeResourceButton.setStyle(
                    "-fx-background-color: linear-gradient(#EF5350, #D32F2F); " +
                            "-fx-background-radius: 8; -fx-border-color: #FFAB91; " +
                            "-fx-border-width: 1; -fx-border-radius: 8; " +
                            "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
            );
        });

        removeResourceButton.setOnMouseExited(e -> {
            removeResourceButton.setStyle(
                    "-fx-background-color: linear-gradient(#F44336, #B71C1C); " +
                            "-fx-background-radius: 8; -fx-border-color: #E57373; " +
                            "-fx-border-width: 1; -fx-border-radius: 8; " +
                            "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
            );
        });

        // Actions
        addResourceButton.setOnAction(e -> {
            try {
                int x = Integer.parseInt(xField.getText());
                int y = Integer.parseInt(yField.getText());
                String resourceType = resourceTypeComboBox.getValue();
                int quantity = Integer.parseInt(quantityField.getText());

                if (resourceType == null || resourceType.isEmpty()) {
                    gameGUI.showError("Please select a resource type");
                    return;
                }

                gameGUI.processCommand("addResources", x, y, resourceType, quantity);
                quantityField.clear();

            } catch (NumberFormatException ex) {
                gameGUI.showError("Please enter valid coordinates and quantity");
            }
        });

        removeResourceButton.setOnAction(e -> {
            try {
                int x = Integer.parseInt(xField.getText());
                int y = Integer.parseInt(yField.getText());
                String resourceType = resourceTypeComboBox.getValue();
                int quantity = Integer.parseInt(quantityField.getText());

                if (resourceType == null || resourceType.isEmpty()) {
                    gameGUI.showError("Please select a resource type");
                    return;
                }

                gameGUI.processCommand("removeResources", x, y, resourceType, quantity);
                quantityField.clear();

            } catch (NumberFormatException ex) {
                gameGUI.showError("Please enter valid coordinates and quantity");
            }
        });

        // Layout grid
        controlsGrid.add(xLabel, 0, 0);
        controlsGrid.add(xField, 1, 0);
        controlsGrid.add(yLabel, 2, 0);
        controlsGrid.add(yField, 3, 0);

        controlsGrid.add(resourceLabel, 0, 1);
        controlsGrid.add(resourceTypeComboBox, 1, 1);
        controlsGrid.add(quantityLabel, 2, 1);
        controlsGrid.add(quantityField, 3, 1);

        if (allowAddingResources) {
            controlsGrid.add(addResourceButton, 0, 2, 2, 1);
            controlsGrid.add(removeResourceButton, 2, 2, 2, 1);
        } else {
            controlsGrid.add(removeResourceButton, 1, 2, 2, 1);
        }

        // Instructions
        Label instructionLabel = new Label("💡 Enter the coordinates of any hold on your ship to add or remove resources. You can repeat these actions multiple times.");
        instructionLabel.setStyle("-fx-text-fill: lightyellow; -fx-font-size: 12px; -fx-font-style: italic;");
        instructionLabel.setWrapText(true);
        instructionLabel.setTextAlignment(TextAlignment.CENTER);
        instructionLabel.setPadding(new Insets(10, 0, 0, 0));

        genericResourceBox.getChildren().addAll(titleLabel, controlsGrid, instructionLabel);

        DropShadow shadow = new DropShadow(10, Color.ORANGE);
        genericResourceBox.setEffect(shadow);

        actionsContainer.getChildren().add(genericResourceBox);
    }

    private void addGenericDoubleCannonInterface() {
        GridPane cannonGrid = new GridPane();
        cannonGrid.setHgap(10);
        cannonGrid.setVgap(10);
        cannonGrid.setAlignment(Pos.CENTER);

        Label xLabel = new Label("Cannon X:");
        xLabel.setTextFill(Color.WHITE);
        TextField xField = new TextField();
        xField.setPromptText("X");
        xField.setPrefWidth(80);

        Label yLabel = new Label("Cannon Y:");
        yLabel.setTextFill(Color.WHITE);
        TextField yField = new TextField();
        yField.setPromptText("Y");
        yField.setPrefWidth(80);

        Button activateCannonButton = createActionButton("Activate Cannon", e -> {
            try {
                int x = Integer.parseInt(xField.getText());
                int y = Integer.parseInt(yField.getText());
                gameGUI.processCommand("activateDoubleCannon", x, y);
            } catch (NumberFormatException ex) {
                gameGUI.showError("Please enter valid coordinates");
            }
        }, "Activate a double cannon at the specified coordinates");

        Button declineCannonButton = createActionButton("Decline Cannon",
                e -> gameGUI.processCommand("declineDoubleCannon"),
                "Continue without using a cannon");

        cannonGrid.add(xLabel, 0, 0);
        cannonGrid.add(xField, 1, 0);
        cannonGrid.add(yLabel, 2, 0);
        cannonGrid.add(yField, 3, 0);
        cannonGrid.add(activateCannonButton, 0, 1, 2, 1);
        cannonGrid.add(declineCannonButton, 2, 1, 2, 1);

        cannonGrid.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.6); " +
                        "-fx-background-radius: 10; " +
                        "-fx-padding: 15px; " +
                        "-fx-border-color: #FF5722; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 10;"
        );

        actionsContainer.getChildren().add(cannonGrid);
    }

    private void addGenericRareResourceInterface() {
        GridPane resourceGrid = new GridPane();
        resourceGrid.setHgap(10);
        resourceGrid.setVgap(10);
        resourceGrid.setAlignment(Pos.CENTER);

        Label xLabel = new Label("Hold X:");
        xLabel.setTextFill(Color.WHITE);
        TextField xField = new TextField();
        xField.setPromptText("X");
        xField.setPrefWidth(80);

        Label yLabel = new Label("Hold Y:");
        yLabel.setTextFill(Color.WHITE);
        TextField yField = new TextField();
        yField.setPromptText("Y");
        yField.setPrefWidth(80);

        Label quantityLabel = new Label("Quantity:");
        quantityLabel.setTextFill(Color.WHITE);
        TextField quantityField = new TextField();
        quantityField.setPromptText("Qty");
        quantityField.setPrefWidth(80);

        Button selectRareButton = createActionButton("Trade Rare Resource", e -> {
            try {
                int x = Integer.parseInt(xField.getText());
                int y = Integer.parseInt(yField.getText());
                int quantity = Integer.parseInt(quantityField.getText());
                gameGUI.processCommand("removeRare", x, y, quantity);
            } catch (NumberFormatException ex) {
                gameGUI.showError("Please enter valid values");
            }
        }, "Select rare resources to trade");

        resourceGrid.add(xLabel, 0, 0);
        resourceGrid.add(xField, 1, 0);
        resourceGrid.add(yLabel, 2, 0);
        resourceGrid.add(yField, 3, 0);
        resourceGrid.add(quantityLabel, 0, 1);
        resourceGrid.add(quantityField, 1, 1);
        resourceGrid.add(selectRareButton, 2, 1, 2, 1);

        resourceGrid.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.6); " +
                        "-fx-background-radius: 10; " +
                        "-fx-padding: 15px; " +
                        "-fx-border-color: #FFC107; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 10;"
        );

        actionsContainer.getChildren().add(resourceGrid);
    }

    private void addGenericBatteryInterface() {
        GridPane batteryGrid = new GridPane();
        batteryGrid.setHgap(10);
        batteryGrid.setVgap(10);
        batteryGrid.setAlignment(Pos.CENTER);

        Label batteryXLabel = new Label("Energy X:");
        batteryXLabel.setTextFill(Color.WHITE);
        TextField batteryXField = new TextField();
        batteryXField.setPromptText("X");
        batteryXField.setPrefWidth(80);

        Label batteryYLabel = new Label("Energy Y:");
        batteryYLabel.setTextFill(Color.WHITE);
        TextField batteryYField = new TextField();
        batteryYField.setPromptText("Y");
        batteryYField.setPrefWidth(80);

        Button selectBatteryButton = createActionButton("Remove Battery", e -> {
            try {
                int x = Integer.parseInt(batteryXField.getText());
                int y = Integer.parseInt(batteryYField.getText());
                gameGUI.processCommand("removeBatteryFromComponent", x, y);
            } catch (NumberFormatException ex) {
                gameGUI.showError("Please enter valid coordinates");
            }
        }, "Select batteries to trade");

        batteryGrid.add(batteryXLabel, 0, 0);
        batteryGrid.add(batteryXField, 1, 0);
        batteryGrid.add(batteryYLabel, 2, 0);
        batteryGrid.add(batteryYField, 3, 0);
        batteryGrid.add(selectBatteryButton, 4, 0);

        batteryGrid.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.6); " +
                        "-fx-background-radius: 10; " +
                        "-fx-padding: 15px; " +
                        "-fx-border-color: #FFC107; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 10;"
        );

        actionsContainer.getChildren().add(batteryGrid);
    }

    private void addGenericCrewInterface() {
        GridPane crewGrid = new GridPane();
        crewGrid.setHgap(10);
        crewGrid.setVgap(10);
        crewGrid.setAlignment(Pos.CENTER);

        Label xLabel = new Label("Cabin X:");
        xLabel.setTextFill(Color.WHITE);
        TextField xField = new TextField();
        xField.setPromptText("X");
        xField.setPrefWidth(80);

        Label yLabel = new Label("Cabin Y:");
        yLabel.setTextFill(Color.WHITE);
        TextField yField = new TextField();
        yField.setPromptText("Y");
        yField.setPrefWidth(80);

        Button selectCrewButton = createActionButton("Remove Inhabitant", e -> {
            try {
                int x = Integer.parseInt(xField.getText());
                int y = Integer.parseInt(yField.getText());
                gameGUI.processCommand("removeAnInhabitant", x, y);
            } catch (NumberFormatException ex) {
                gameGUI.showError("Please enter valid coordinates");
            }
        }, "Remove an inhabitant from the specified cabin");

        crewGrid.add(xLabel, 0, 0);
        crewGrid.add(xField, 1, 0);
        crewGrid.add(yLabel, 2, 0);
        crewGrid.add(yField, 3, 0);
        crewGrid.add(selectCrewButton, 4, 0);

        crewGrid.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.6); " +
                        "-fx-background-radius: 10; " +
                        "-fx-padding: 15px; " +
                        "-fx-border-color: #FFC107; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 10;"
        );

        actionsContainer.getChildren().add(crewGrid);
    }

    // Utility methods

    private Button createActionButton(String text, javafx.event.EventHandler<javafx.event.ActionEvent> action, String tooltipText) {
        Button button = new Button(text);
        button.setOnAction(action);
        button.setPrefWidth(220);
        button.setPrefHeight(50);

        // Apply styling
        button.setStyle(
                "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                        "-fx-background-radius: 15; " +
                        "-fx-border-color: #81C784; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 15; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 14px;"
        );

        // Add drop shadow
        DropShadow shadow = new DropShadow(5, Color.rgb(0, 100, 0));
        button.setEffect(shadow);

        // Add tooltip
        Tooltip tooltip = new Tooltip(tooltipText);
        tooltip.setStyle("-fx-font-size: 12px;");
        button.setTooltip(tooltip);

        // Hover effects
        button.setOnMouseEntered(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(#66BB6A, #388E3C); " +
                            "-fx-background-radius: 15; " +
                            "-fx-border-color: #A5D6A7; " +
                            "-fx-border-width: 1; " +
                            "-fx-border-radius: 15; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold; " +
                            "-fx-font-size: 14px;"
            );
            shadow.setRadius(8);
            button.setEffect(shadow);
        });

        button.setOnMouseExited(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                            "-fx-background-radius: 15; " +
                            "-fx-border-color: #81C784; " +
                            "-fx-border-width: 1; " +
                            "-fx-border-radius: 15; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold; " +
                            "-fx-font-size: 14px;"
            );
            shadow.setRadius(5);
            button.setEffect(shadow);
        });

        return button;
    }

    private Color getPlanetColor(String planetIndex) {
        // Generate a distinctive color for each planet
        switch (planetIndex) {
            case "0":
                return Color.LIGHTBLUE; // Blue planet
            case "1":
                return Color.LIGHTGREEN; // Green planet
            case "2":
                return Color.LIGHTSALMON; // Orange planet
            case "3":
                return Color.LIGHTCORAL; // Red planet
            case "4":
                return Color.MEDIUMPURPLE; // Purple planet
            case "5":
                return Color.GOLD; // Gold planet
            default:
                // Mix colors for other indices
                return Color.rgb(
                        100 + (Integer.parseInt(planetIndex) * 37) % 155,
                        100 + (Integer.parseInt(planetIndex) * 73) % 155,
                        100 + (Integer.parseInt(planetIndex) * 51) % 155
                );
        }
    }

    private Color getResourceColor(String resourceType) {
        switch (resourceType.toUpperCase()) {
            case "RED":
                return Color.rgb(244, 67, 54);
            case "BLUE":
                return Color.rgb(33, 150, 243);
            case "GREEN":
                return Color.rgb(76, 175, 80);
            case "YELLOW":
                return Color.rgb(255, 235, 59);
            default:
                return Color.GRAY;
        }
    }

    // Interface implementation methods

    @Override
    public void updateCardParameters() {
        // Aggiorna le azioni basandosi sui nuovi parametri
        updateActions();
    }

    @Override
    public void handleParameterUpdate(String parameterName, Object value) {
        switch (parameterName) {
            case "planets_list":
                // Se siamo nella selezione pianeti, aggiorna le informazioni
                if (gameGUI.getCurrentCard().equals("Planets") && gameGUI.getInternalState() == 0) {
                    updateActions();
                }
                break;

            case "cabin_inhabitants":
                // Se stiamo gestendo equipaggio (Slavers, AbandonedShip, WarZone)
                if (isCrewManagementState()) {
                    updateActions();
                }
                break;

            case "hold_resources":
                // Se stiamo gestendo risorse
                if (isResourceManagementState()) {
                    updateActions();
                }
                break;

            case "rarest_holder":
            case "card_resources":
                // Se stiamo commerciando (Smugglers, AbandonedStation, Planets)
                if (isTradingState()) {
                    updateActions();
                }
                break;

            case "battery_holder":
                // Se stiamo rimuovendo batterie
                if (gameGUI.getInternalState() == -5 ||
                        (gameGUI.getCurrentCard().equals("Smugglers") && gameGUI.getInternalState() == 3)) {
                    updateActions();
                }
                break;

            default:
                super.handleParameterUpdate(parameterName, value);
                break;
        }
    }

    private boolean isCrewManagementState() {
        String currentCard = gameGUI.getCurrentCard();
        int internalState = gameGUI.getInternalState();

        return (currentCard.equals("Slavers") && internalState == 1) ||
                (currentCard.equals("AbandonedShip") && internalState == 2) ||
                (currentCard.equals("WarZone") && internalState == 2);
    }

    private boolean isResourceManagementState() {
        String currentCard = gameGUI.getCurrentCard();
        int internalState = gameGUI.getInternalState();

        return (currentCard.equals("AbandonedStation") && internalState == 1) ||
                (currentCard.equals("Planets") && internalState == 2) ||
                (currentCard.equals("Smugglers") && internalState == 4) ||
                (currentCard.equals("WarZone") && internalState == 3);
    }

    private boolean isTradingState() {
        String currentCard = gameGUI.getCurrentCard();
        int internalState = gameGUI.getInternalState();

        return (currentCard.equals("Smugglers") && (internalState == 2 || internalState == 4)) ||
                (currentCard.equals("AbandonedStation") && internalState == 1) ||
                (currentCard.equals("Planets") && internalState == 2);
    }

    @Override
    public void updatePlanetOccupation() {
        if (gameGUI.getLocalModel().containsKey("planet_occupation")) {
            planetOccupationStatus = (Map<Integer, String>) gameGUI.getLocalModel().get("planet_occupation");
            // Force redraw of actions if we're currently in planet selection state
            if (gameGUI.getCurrentCard().equals("Planets") && gameGUI.getInternalState() == 0) {
                updateActions();
            }
        }
    }

    @Override
    public void handleModelUpdate(String key, Object value) {
        if ("your_ship_board".equals(key)) {
            updateState();
        }
    }

    /**
     * Cleanup.
     */
    public void cleanup() {
        if (cardAnimation != null) {
            cardAnimation.stop();
        }
    }

    private List<int[]> safeCastToIntArrayList(Object obj) {
        if (obj instanceof List) {
            try {
                List<?> list = (List<?>) obj;
                List<int[]> result = new ArrayList<>();

                for (Object item : list) {
                    if (item instanceof int[]) {
                        // Caso 1: è già un array di int
                        result.add((int[]) item);
                    } else if (item instanceof String) {
                        // Caso 2: è una stringa nel formato "x,y"
                        String coordString = (String) item;
                        try {
                            String[] coords = coordString.split(",");
                            if (coords.length == 2) {
                                int x = Integer.parseInt(coords[0].trim());
                                int y = Integer.parseInt(coords[1].trim());
                                result.add(new int[]{x, y});
                            } else {
                                System.err.println("Warning: Invalid coordinate string format: " + coordString);
                            }
                        } catch (NumberFormatException e) {
                            System.err.println("Warning: Cannot parse coordinates from string: " + coordString);
                        }
                    } else if (item instanceof List) {
                        // Caso 3: è una lista (potrebbe essere [x, y])
                        List<?> coordList = (List<?>) item;
                        if (coordList.size() == 2) {
                            try {
                                int x = ((Number) coordList.get(0)).intValue();
                                int y = ((Number) coordList.get(1)).intValue();
                                result.add(new int[]{x, y});
                            } catch (Exception e) {
                                System.err.println("Warning: Cannot parse coordinates from list: " + coordList);
                            }
                        }
                    } else {
                        System.err.println("Warning: Unsupported coordinate format: " +
                                (item != null ? item.getClass() : "null") + " - " + item);
                    }
                }

                return result;

            } catch (Exception e) {
                System.err.println("Error processing coordinate list: " + e.getMessage());
                return new ArrayList<>();
            }
        }

        System.err.println("Warning: Expected List for coordinates, found: " +
                (obj != null ? obj.getClass() : "null"));
        return new ArrayList<>();
    }

    // Aggiungi anche questo metodo helper per debug:
    private void debugCoordinateData(String context, Object data) {
        System.err.println("=== DEBUG " + context + " ===");
        System.err.println("Data type: " + (data != null ? data.getClass() : "null"));
        System.err.println("Data content: " + data);

        if (data instanceof List) {
            List<?> list = (List<?>) data;
            System.err.println("List size: " + list.size());
            for (int i = 0; i < Math.min(list.size(), 3); i++) {
                Object item = list.get(i);
                System.err.println("Item " + i + " type: " + (item != null ? item.getClass() : "null"));
                System.err.println("Item " + i + " content: " + item);
            }
        }
        System.err.println("===================");
    }

    private Map<String, String> safeCastToStringMap(Object obj) {
        if (obj instanceof Map) {
            try {
                Map<?, ?> map = (Map<?, ?>) obj;
                // Verifica che chiavi e valori siano stringhe
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    if (!(entry.getKey() instanceof String) || !(entry.getValue() instanceof String)) {
                        System.err.println("Warning: Map contains non-String keys/values");
                        return new HashMap<>();
                    }
                }
                return (Map<String, String>) obj;
            } catch (Exception e) {
                System.err.println("Error casting to Map<String, String>: " + e.getMessage());
                return new HashMap<>();
            }
        }
        return new HashMap<>();
    }

    private Map<String, Integer> safeCastToResourceMap(Object obj) {
        if (obj instanceof Map) {
            try {
                Map<?, ?> map = (Map<?, ?>) obj;
                Map<String, Integer> result = new HashMap<>();

                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    if (entry.getKey() instanceof String && entry.getValue() instanceof Number) {
                        result.put((String) entry.getKey(), ((Number) entry.getValue()).intValue());
                    } else {
                        System.err.println("Warning: Non-String/Integer key/value in resource map - key: " +
                                (entry.getKey() != null ? entry.getKey().getClass() : "null") +
                                ", value: " + (entry.getValue() != null ? entry.getValue().getClass() : "null"));
                    }
                }
                return result;
            } catch (Exception e) {
                System.err.println("Error casting to resource map: " + e.getMessage());
                return new HashMap<>();
            }
        }
        System.err.println("Warning: Expected Map for resource map, found: " +
                (obj != null ? obj.getClass() : "null"));
        return new HashMap<>();
    }

    private Map<String, Integer> safeCastToStringIntegerMap(Object obj) {
        if (obj instanceof Map) {
            try {
                return (Map<String, Integer>) obj;
            } catch (ClassCastException e) {
                System.err.println("Error casting to Map<String, Integer>: " + e.getMessage());
                return new HashMap<>();
            }
        }
        return new HashMap<>();
    }

    private Map<String, List<String>> safeCastToStringListMap(Object obj) {
        if (obj instanceof Map) {
            try {
                return (Map<String, List<String>>) obj;
            } catch (ClassCastException e) {
                System.err.println("Error casting to Map<String, List<String>>: " + e.getMessage());
                return new HashMap<>();
            }
        }
        return new HashMap<>();
    }

    private Map<String, Map<String, Integer>> safeCastToStringResourceMap(Object obj) {
        if (obj instanceof Map) {
            try {
                return (Map<String, Map<String, Integer>>) obj;
            } catch (ClassCastException e) {
                System.err.println("Error casting to Map<String, Map<String, Integer>>: " + e.getMessage());
                return new HashMap<>();
            }
        }
        return new HashMap<>();
    }

    private Map<String, Object> getYourShipBoardData() {
        Map<String, Object> localModel = gameGUI.getLocalModel();

        // Usa la stessa logica della ShipBoardView per recuperare i dati
        Map<String, Object> shipBoardData = (Map<String, Object>) localModel.get("your_ship_board");

        // Verifica se shipBoardData esiste e contiene i campi necessari
        if (shipBoardData == null ||
                !shipBoardData.containsKey("battery_map") ||
                !shipBoardData.containsKey("resource_map") ||
                !shipBoardData.containsKey("crew_map")) {

            System.err.println("Warning: your_ship_board data is incomplete or missing");
            System.err.println("Available keys in localModel: " + localModel.keySet());
            if (shipBoardData != null) {
                System.err.println("Available keys in shipBoardData: " + shipBoardData.keySet());
            }

            return null;
        }

        return shipBoardData;
    }
}