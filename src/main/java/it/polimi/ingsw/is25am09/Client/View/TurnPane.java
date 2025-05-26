package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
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
import javafx.util.Pair;

import java.io.InputStream;
import java.util.*;

public class TurnPane extends GameStatePane {
    private final Label cardTitleLabel;
    private final Text cardDescriptionText;
    private final ImageView cardImageView;
    private final FlowPane actionsContainer;
    private final BorderPane mainContainer;
    private final ScrollPane actionsScrollPane;
    private final VBox infoContainer;
    private ParallelTransition cardAnimation;
    private final Label turnStatusLabel;
    private Map<Integer, String> planetOccupationStatus = new HashMap<>();

    // Cache for loaded card images
    private final Map<String, Image> cardImageCache = new HashMap<>();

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
        actionsContainer.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-background-radius: 10; -fx-border-color: #4CAF50; -fx-border-width: 1; -fx-border-radius: 10;");

        // Wrap in scroll pane
        actionsScrollPane = new ScrollPane(actionsContainer);
        actionsScrollPane.setFitToWidth(true);
        actionsScrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        actionsScrollPane.setPrefHeight(200);

        // Create actions section
        VBox actionsSection = new VBox(10, actionTitleBox, actionsScrollPane);
        actionsSection.setPadding(new Insets(0, 20, 20, 20));

        // Add both sections to a container
        VBox contentContainer = new VBox(10, infoContainer, actionsSection);

        // Create a scroll pane for the entire content
        ScrollPane mainScrollPane = new ScrollPane(contentContainer);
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

    /**
     * Modifica del metodo addBatteryRemovalButtons() - riga circa 516
     */
    private void addBatteryRemovalButtons() {
        Map<String, Object> localModel = gameGUI.getLocalModel();

        // VECCHIO (SOSTITUIRE):
        // List<int[]> batteryHolders = (List<int[]>) localModel.get("battery_holder");

        // NUOVO (SICURO):
        List<int[]> batteryHolders = safeCastToIntArrayList(localModel.get("battery_holder"));

        if (batteryHolders == null || batteryHolders.isEmpty()) {
            addInfoLabel("No energy holders with batteries available.", true);
            return;
        }

        addInfoLabel("Select an energy holder to remove a battery from:", true);

        for (int[] coord : batteryHolders) {
            Button batteryButton = createActionButton(
                    "Remove Battery from (" + coord[0] + ", " + coord[1] + ")",
                    e -> gameGUI.processCommand("removeBattery", coord[0], coord[1]),
                    "Remove a battery from energy holder at coordinates " + coord[0] + ", " + coord[1]
            );

            batteryButton.setStyle(
                    "-fx-background-color: linear-gradient(#FF9800, #E65100); " +
                            "-fx-background-radius: 15; " +
                            "-fx-border-color: #FFB74D; " +
                            "-fx-border-width: 1; " +
                            "-fx-border-radius: 15; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold; " +
                            "-fx-font-size: 14px;"
            );

            actionsContainer.getChildren().add(batteryButton);
        }
    }

    /**
     * Modifica del metodo addAbandonedShipActions() - riga circa 550
     */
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

                Map<String, Object> localModel = gameGUI.getLocalModel();

                // VECCHIO (SOSTITUIRE):
                // Map<int[], List<String>> cabinInhabitants =
                //         (Map<int[], List<String>>) localModel.get("cabin_inhabitants");

                // NUOVO (SICURO):
                Map<int[], List<String>> cabinInhabitants =
                        safeCastToCabinInhabitants(localModel.get("cabin_inhabitants"));

                if (cabinInhabitants != null && !cabinInhabitants.isEmpty()) {
                    for (Map.Entry<int[], List<String>> entry : cabinInhabitants.entrySet()) {
                        int[] coord = entry.getKey();
                        List<String> inhabitants = entry.getValue();
                        createCrewRemovalCard(coord[0], coord[1], inhabitants);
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
                Button stopButton = createActionButton("Finish Collection",
                        e -> gameGUI.processCommand("stopEffect"),
                        "Stop collecting resources and continue journey");

                // Add resource selection UI
                addResourceSelectionUIFromModel("Add resources to your ship:", true);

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
                Button activateShieldButton = createActionButton("Activate Shield",
                        e -> gameGUI.processCommand("activateShield"),
                        "Use a shield to protect your ship from the pirate attack");

                Button declineShieldButton = createActionButton("Decline Shield",
                        e -> gameGUI.processCommand("declineReward"),
                        "Continue without using shield protection");

                addInfoLabel("Do you want to activate a shield to protect against the pirates?", true);
                actionsContainer.getChildren().addAll(activateShieldButton, declineShieldButton);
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

    /**
     * Aggiorna le azioni per la carta Planets usando i parametri corretti
     */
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
                Button stopButton = createActionButton("Finish Collection",
                        e -> gameGUI.processCommand("stopEffect"),
                        "Stop collecting resources and continue journey");

                addResourceSelectionUIFromModel("Collect resources from the planet:", true);
                actionsContainer.getChildren().add(stopButton);
                break;

            default:
                addInfoLabel("Preparing for planetary landing...", false);
                break;
        }
    }

    /**
     * Gestione della carta Slavers con parametri corretti
     */
    private void addSlaversActions(int internalState) {
        Map<String, Object> localModel = gameGUI.getLocalModel();

        switch (internalState) {
            case 0:
                addInfoLabel("Slavers are attacking! Your ship's fire power is being calculated...", true);
                break;

            case 1:
                addInfoLabel("Slavers are kidnapping crew! Select crew members to remove:", true);

                // VECCHIO (SOSTITUIRE):
                // Map<int[], List<String>> cabinInhabitants =
                //         (Map<int[], List<String>>) localModel.get("cabin_inhabitants");

                // NUOVO (SICURO):
                Map<int[], List<String>> cabinInhabitants =
                        safeCastToCabinInhabitants(localModel.get("cabin_inhabitants"));

                if (cabinInhabitants != null && !cabinInhabitants.isEmpty()) {
                    for (Map.Entry<int[], List<String>> entry : cabinInhabitants.entrySet()) {
                        int[] coord = entry.getKey();
                        List<String> inhabitants = entry.getValue();
                        createCrewRemovalCard(coord[0], coord[1], inhabitants);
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


    /**
     * Gestione della carta Smugglers con parametri corretti
     */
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

                // VECCHIO (SOSTITUIRE):
                // List<int[]> rarestHolders = (List<int[]>) localModel.get("rarest_holder");

                // NUOVO (SICURO):
                List<int[]> rarestHolders = safeCastToIntArrayList(localModel.get("rarest_holder"));
                String rarestType = (String) localModel.get("rarest");

                if (rarestHolders != null && !rarestHolders.isEmpty() && rarestType != null) {
                    for (int[] coord : rarestHolders) {
                        createRareResourceCard(coord[0], coord[1], rarestType);
                    }
                } else {
                    System.err.println("No rare resources available for trade. You should not be here!");
                }
                break;

            case 3:
                addInfoLabel("Select batteries to trade:", true);

                // VECCHIO (SOSTITUIRE):
                // List<int[]> batteryHolders = (List<int[]>) localModel.get("battery_holder");

                // NUOVO (SICURO):
                List<int[]> batteryHolders = safeCastToIntArrayList(localModel.get("battery_holder"));

                if (batteryHolders != null && !batteryHolders.isEmpty()) {
                    for (int[] coord : batteryHolders) {
                        createBatteryRemovalCard(coord[0], coord[1]);
                    }
                } else {
                    addGenericBatteryInterface();
                }
                break;

            case 4:
                Button stopButton = createActionButton("Finish Trading",
                        e -> gameGUI.processCommand("stopEffect"),
                        "Complete the trade and continue journey");

                addResourceSelectionUIFromModel("Choose resources to receive from smugglers:", true);
                actionsContainer.getChildren().add(stopButton);
                break;

            default:
                addInfoLabel("Negotiating with smugglers...", false);
                break;
        }
    }

    private void addWarZoneActions(int internalState) {
        Map<String, Object> localModel = gameGUI.getLocalModel();

        switch (internalState) {
            case 0:
                addInfoLabel("Entering war zone! Finding the most vulnerable player...", true);
                break;

            case 1:
                addInfoLabel("War zone penalties are being applied. Please wait...", true);
                break;

            case 2:
                addInfoLabel("You're in a war zone! Remove crew members:", true);

                // VECCHIO (SOSTITUIRE):
                // Map<int[], List<String>> cabinInhabitants =
                //         (Map<int[], List<String>>) localModel.get("cabin_inhabitants");

                // NUOVO (SICURO):
                Map<int[], List<String>> cabinInhabitants =
                        safeCastToCabinInhabitants(localModel.get("cabin_inhabitants"));

                if (cabinInhabitants != null && !cabinInhabitants.isEmpty()) {
                    for (Map.Entry<int[], List<String>> entry : cabinInhabitants.entrySet()) {
                        int[] coord = entry.getKey();
                        List<String> inhabitants = entry.getValue();
                        createCrewRemovalCard(coord[0], coord[1], inhabitants);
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


    /**
     * Aggiorna la selezione scudi basata sui parametri corretti
     */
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

    /**
     * Selezione doppi cannoni basata sui parametri corretti
     */
    private void addDoubleCannonSelectionUI() {
        addInfoLabel("Do you want to activate a double cannon against incoming meteors?", true);

        Map<String, Object> localModel = gameGUI.getLocalModel();

        // VECCHIO (SOSTITUIRE):
        // List<int[]> doubleCannons = (List<int[]>) localModel.get("double_cannons");

        // NUOVO (SICURO):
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

    /**
     * Aggiunta interfaccia di selezione risorse basata sui parametri del model
     */
    private void addResourceSelectionUIFromModel(String message, boolean allowAddingResources) {
        addInfoLabel(message, true);

        Map<String, Object> localModel = gameGUI.getLocalModel();

        // VECCHIO (SOSTITUIRE):
        // Map<int[], Map<String, Integer>> holdResources =
        //         (Map<int[], Map<String, Integer>>) localModel.get("hold_resources");
        // Map<String, Integer> cardResources =
        //         (Map<String, Integer>) localModel.get("card_resources");

        // NUOVO (SICURO):
        Map<int[], Map<String, Integer>> holdResources =
                safeCastToHoldResources(localModel.get("hold_resources"));
        Map<String, Integer> cardResources =
                safeCastToResourceMap(localModel.get("card_resources"));

        // Create interface for each hold with resources (if removing)
        if (!allowAddingResources && holdResources != null) {
            for (Map.Entry<int[], Map<String, Integer>> entry : holdResources.entrySet()) {
                int[] coord = entry.getKey();
                Map<String, Integer> resources = entry.getValue();
                createHoldResourceCard(coord[0], coord[1], resources, false);
            }
        }

        // Create interface for adding resources (if applicable)
        if (allowAddingResources && cardResources != null && !cardResources.isEmpty()) {
            createCardResourceInterface(cardResources);
        }

        // If no specific parameters, show generic interface
        if ((holdResources == null || holdResources.isEmpty()) &&
                (cardResources == null || cardResources.isEmpty())) {
            addGenericResourceInterface(allowAddingResources);
        }
    }

    /**
     * Dialog di selezione pianeta corretto usando planets_list
     */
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

        // VECCHIO (SOSTITUIRE):
        // Map<String, String> planetsList = (Map<String, String>) localModel.get("planets_list");

        // NUOVO (SICURO):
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

    /**
     * Crea una card per le risorse rare
     */
    private void createRareResourceCard(int x, int y, String rarestType) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(10));
        card.setMinHeight(80);

        card.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.8); " +
                        "-fx-background-radius: 10; " +
                        "-fx-border-color: #FF9800; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 10;"
        );

        // Icona per risorsa rara
        Rectangle resourceIcon = new Rectangle(40, 40);
        resourceIcon.setArcWidth(5);
        resourceIcon.setArcHeight(5);
        resourceIcon.setFill(getResourceColor(rarestType));
        resourceIcon.setEffect(new Glow(0.7));

        // Informazioni
        VBox infoBox = new VBox(5);
        Label typeLabel = new Label("RARE RESOURCE: " + rarestType);
        typeLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        typeLabel.setTextFill(Color.WHITE);

        Label coordLabel = new Label("Hold at: (" + x + ", " + y + ")");
        coordLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        coordLabel.setTextFill(Color.LIGHTGRAY);

        infoBox.getChildren().addAll(typeLabel, coordLabel);

        // Controlli per quantità
        HBox controlsBox = new HBox(10);
        controlsBox.setAlignment(Pos.CENTER_RIGHT);

        TextField quantityField = new TextField();
        quantityField.setPromptText("Qty");
        quantityField.setPrefWidth(60);

        Button tradeButton = createActionButton("Trade", e -> {
            try {
                int quantity = Integer.parseInt(quantityField.getText());
                gameGUI.processCommand("removeRare", x, y, quantity);
            } catch (NumberFormatException ex) {
                gameGUI.showError("Please enter a valid quantity");
            }
        }, "Trade the specified amount of rare resources");

        controlsBox.getChildren().addAll(quantityField, tradeButton);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll(resourceIcon, infoBox, spacer, controlsBox);

        DropShadow shadow = new DropShadow(10, Color.BLACK);
        card.setEffect(shadow);

        actionsContainer.getChildren().add(card);
    }

    /**
     * Crea una card per rimuovere batteria
     */
    private void createBatteryRemovalCard(int x, int y) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(10));
        card.setMinHeight(80);

        card.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.8); " +
                        "-fx-background-radius: 10; " +
                        "-fx-border-color: #FFC107; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 10;"
        );

        // Icona batteria
        Rectangle batteryIcon = new Rectangle(40, 40);
        batteryIcon.setArcWidth(5);
        batteryIcon.setArcHeight(5);

        Stop[] stops = new Stop[] {
                new Stop(0, Color.rgb(255, 193, 7)),
                new Stop(1, Color.rgb(255, 152, 0))
        };
        LinearGradient gradient = new LinearGradient(0, 0, 1, 1, true, null, stops);
        batteryIcon.setFill(gradient);
        batteryIcon.setEffect(new Glow(0.5));

        VBox infoBox = new VBox(5);
        Label typeLabel = new Label("ENERGY HOLDER");
        typeLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        typeLabel.setTextFill(Color.WHITE);

        Label coordLabel = new Label("Position: (" + x + ", " + y + ")");
        coordLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        coordLabel.setTextFill(Color.LIGHTGRAY);

        infoBox.getChildren().addAll(typeLabel, coordLabel);

        Button removeBatteryButton = createActionButton("Remove Battery", e -> {
            gameGUI.processCommand("removeBatteryFromComponent", x, y);
        }, "Remove a battery from this energy holder for trade");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll(batteryIcon, infoBox, spacer, removeBatteryButton);

        DropShadow shadow = new DropShadow(10, Color.BLACK);
        card.setEffect(shadow);

        actionsContainer.getChildren().add(card);
    }

    /**
     * Crea una card per rimuovere equipaggio
     */
    private void createCrewRemovalCard(int x, int y, List<String> inhabitants) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(10));
        card.setMinHeight(80);

        card.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.8); " +
                        "-fx-background-radius: 10; " +
                        "-fx-border-color: #E91E63; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 10;"
        );

        // Icona cabina
        Rectangle cabinIcon = new Rectangle(40, 40);
        cabinIcon.setArcWidth(5);
        cabinIcon.setArcHeight(5);
        cabinIcon.setFill(Color.rgb(233, 30, 99, 0.7));
        cabinIcon.setEffect(new Glow(0.5));

        VBox infoBox = new VBox(5);
        Label typeLabel = new Label("CABIN WITH CREW");
        typeLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        typeLabel.setTextFill(Color.WHITE);

        Label coordLabel = new Label("Position: (" + x + ", " + y + ")");
        coordLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        coordLabel.setTextFill(Color.LIGHTGRAY);

        StringBuilder crewText = new StringBuilder("Crew: ");
        for (String inhabitant : inhabitants) {
            crewText.append(inhabitant).append(", ");
        }
        if (crewText.length() > 6) {
            crewText.setLength(crewText.length() - 2);
        }

        Label crewLabel = new Label(crewText.toString());
        crewLabel.setFont(Font.font("System", FontWeight.NORMAL, 10));
        crewLabel.setTextFill(Color.LIGHTBLUE);

        infoBox.getChildren().addAll(typeLabel, coordLabel, crewLabel);

        Button removeCrewButton = createActionButton("Remove Inhabitant", e -> {
            gameGUI.processCommand("removeAnInhabitant", x, y);
        }, "Remove an inhabitant from this cabin");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll(cabinIcon, infoBox, spacer, removeCrewButton);

        DropShadow shadow = new DropShadow(10, Color.BLACK);
        card.setEffect(shadow);

        actionsContainer.getChildren().add(card);
    }

    /**
     * Crea una card per gestire le risorse di un hold specifico
     */
    private void createHoldResourceCard(int x, int y, Map<String, Integer> resources, boolean isAdding) {
        VBox holdCard = new VBox(10);
        holdCard.setPadding(new Insets(15));
        holdCard.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.6); " +
                        "-fx-background-radius: 10; " +
                        "-fx-border-color: " + (isAdding ? "#4CAF50" : "#F44336") + "; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 10;"
        );

        Label holdLabel = new Label("Hold at (" + x + ", " + y + ")");
        holdLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");

        // Mostra le risorse disponibili
        StringBuilder resourceText = new StringBuilder("Available: ");
        for (Map.Entry<String, Integer> resource : resources.entrySet()) {
            if (resource.getValue() > 0) {
                resourceText.append(resource.getKey()).append(": ").append(resource.getValue()).append(", ");
            }
        }
        if (resourceText.length() > 12) {
            resourceText.setLength(resourceText.length() - 2); // Rimuovi ", " finale
        }

        Label resourceLabel = new Label(resourceText.toString());
        resourceLabel.setStyle("-fx-text-fill: lightgray; -fx-font-size: 12px;");

        // Controlli per tipo di risorsa e quantità
        HBox controlsBox = new HBox(10);
        controlsBox.setAlignment(Pos.CENTER);

        ComboBox<String> resourceTypeCombo = new ComboBox<>();
        resourceTypeCombo.getItems().addAll("RED", "BLUE", "GREEN", "YELLOW");
        resourceTypeCombo.setPromptText("Resource Type");

        TextField quantityField = new TextField();
        quantityField.setPromptText("Qty");
        quantityField.setPrefWidth(60);

        Button actionButton = createActionButton(
                isAdding ? "Add" : "Remove",
                e -> {
                    try {
                        String resourceType = resourceTypeCombo.getValue();
                        int quantity = Integer.parseInt(quantityField.getText());

                        if (resourceType == null || resourceType.isEmpty()) {
                            gameGUI.showError("Please select a resource type");
                            return;
                        }

                        if (isAdding) {
                            gameGUI.processCommand("addResources", x, y, resourceType, quantity);
                        } else {
                            gameGUI.processCommand("removeResources", x, y, resourceType, quantity);
                        }
                    } catch (NumberFormatException ex) {
                        gameGUI.showError("Please enter a valid quantity");
                    }
                },
                (isAdding ? "Add" : "Remove") + " resources " + (isAdding ? "to" : "from") + " this hold"
        );

        controlsBox.getChildren().addAll(resourceTypeCombo, quantityField, actionButton);
        holdCard.getChildren().addAll(holdLabel, resourceLabel, controlsBox);

        actionsContainer.getChildren().add(holdCard);
    }

    /**
     * Crea interfaccia per le risorse della carta
     */
    private void createCardResourceInterface(Map<String, Integer> cardResources) {
        VBox cardResourceBox = new VBox(10);
        cardResourceBox.setPadding(new Insets(15));
        cardResourceBox.setStyle(
                "-fx-background-color: rgba(60, 30, 20, 0.6); " +
                        "-fx-background-radius: 10; " +
                        "-fx-border-color: #FFD700; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 10;"
        );

        Label cardLabel = new Label("Available from Current Mission:");
        cardLabel.setStyle("-fx-text-fill: gold; -fx-font-weight: bold; -fx-font-size: 14px;");

        StringBuilder cardResourceText = new StringBuilder();
        for (Map.Entry<String, Integer> resource : cardResources.entrySet()) {
            if (resource.getValue() > 0) {
                cardResourceText.append(resource.getKey()).append(": ").append(resource.getValue()).append(", ");
            }
        }
        if (cardResourceText.length() > 0) {
            cardResourceText.setLength(cardResourceText.length() - 2);
        }

        Label cardResourceLabel = new Label(cardResourceText.toString());
        cardResourceLabel.setStyle("-fx-text-fill: lightyellow; -fx-font-size: 12px;");

        cardResourceBox.getChildren().addAll(cardLabel, cardResourceLabel);
        actionsContainer.getChildren().add(cardResourceBox);
    }

    /**
     * Crea una card per doppio cannone
     */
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

    /**
     * Aggiunge interfaccia generica per risorse quando non ci sono parametri specifici
     */
    private void addGenericResourceInterface(boolean allowAddingResources) {
        // Implementazione dell'interfaccia generica già esistente
        ComboBox<String> resourceTypeComboBox = new ComboBox<>();
        resourceTypeComboBox.getItems().addAll("RED", "BLUE", "GREEN", "YELLOW");
        resourceTypeComboBox.setPromptText("Resource Type");
        resourceTypeComboBox.setPrefWidth(150);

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

        Button addResourceButton = createActionButton("Add Resource", e -> {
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
            } catch (NumberFormatException ex) {
                gameGUI.showError("Please enter valid values");
            }
        }, "Add resources to the specified hold");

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

        if (allowAddingResources) {
            resourceGrid.add(addResourceButton, 0, 2, 2, 1);
        }
        resourceGrid.add(removeResourceButton, allowAddingResources ? 2 : 0, 2, 2, 1);

        resourceGrid.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.6); " +
                        "-fx-background-radius: 10; " +
                        "-fx-padding: 15px; " +
                        "-fx-border-color: #4CAF50; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 10;"
        );

        actionsContainer.getChildren().add(resourceGrid);
    }

    /**
     * Interfaccia generica per doppi cannoni
     */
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

    /**
     * Metodi di utilità per i colori
     */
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

    /**
     * Metodi per aggiornare l'interfaccia quando cambiano i parametri delle carte
     */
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

    /**
     * Metodi helper per determinare lo stato corrente
     */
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
     * Clean up method to stop animations when no longer needed
     */
    public void cleanup() {
        if (cardAnimation != null) {
            cardAnimation.stop();
        }
    }

    // Metodo helper per controllare i tipi in modo sicuro
    private Map<int[], List<String>> safeCastToCabinInhabitants(Object obj) {
        if (obj instanceof Map) {
            try {
                Map<?, ?> map = (Map<?, ?>) obj;
                // Verifica che le chiavi siano array di int e i valori siano liste di stringhe
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    if (!(entry.getKey() instanceof int[])) {
                        System.err.println("Warning: cabin_inhabitants key is not int[], found: " +
                                (entry.getKey() != null ? entry.getKey().getClass() : "null"));
                        return new HashMap<>();
                    }
                    if (!(entry.getValue() instanceof List)) {
                        System.err.println("Warning: cabin_inhabitants value is not List, found: " +
                                (entry.getValue() != null ? entry.getValue().getClass() : "null"));
                        return new HashMap<>();
                    }
                }
                return (Map<int[], List<String>>) obj;
            } catch (Exception e) {
                System.err.println("Error casting to cabin_inhabitants: " + e.getMessage());
                return new HashMap<>();
            }
        }
        return new HashMap<>();
    }

    private List<int[]> safeCastToIntArrayList(Object obj) {
        if (obj instanceof List) {
            try {
                List<?> list = (List<?>) obj;
                // Verifica che tutti gli elementi siano array di int
                for (Object item : list) {
                    if (!(item instanceof int[])) {
                        System.err.println("Warning: List item is not int[], found: " +
                                (item != null ? item.getClass() : "null"));
                        return new ArrayList<>();
                    }
                }
                return (List<int[]>) obj;
            } catch (Exception e) {
                System.err.println("Error casting to List<int[]>: " + e.getMessage());
                return new ArrayList<>();
            }
        }
        return new ArrayList<>();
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

    private Map<int[], Map<String, Integer>> safeCastToHoldResources(Object obj) {
        if (obj instanceof Map) {
            try {
                Map<?, ?> map = (Map<?, ?>) obj;
                Map<int[], Map<String, Integer>> result = new HashMap<>();

                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    if (entry.getKey() instanceof int[] && entry.getValue() instanceof Map) {
                        Map<String, Integer> resourceMap = safeCastToResourceMap(entry.getValue());
                        if (!resourceMap.isEmpty()) {
                            result.put((int[]) entry.getKey(), resourceMap);
                        }
                    } else {
                        System.err.println("Warning: hold_resources key/value type mismatch - key: " +
                                (entry.getKey() != null ? entry.getKey().getClass() : "null") +
                                ", value: " + (entry.getValue() != null ? entry.getValue().getClass() : "null"));
                    }
                }
                return result;
            } catch (Exception e) {
                System.err.println("Error casting to hold_resources: " + e.getMessage());
                return new HashMap<>();
            }
        }
        System.err.println("Warning: Expected Map for hold_resources, found: " +
                (obj != null ? obj.getClass() : "null"));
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


}