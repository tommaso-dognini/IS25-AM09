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
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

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
        addInfoLabel("You need to remove a battery from an energy holder. Please select coordinates:", true);

        // Add a grid-style UI for selecting coordinates
        GridPane coordGrid = new GridPane();
        coordGrid.setHgap(10);
        coordGrid.setVgap(10);
        coordGrid.setAlignment(Pos.CENTER);

        Label xLabel = new Label("X Coordinate:");
        xLabel.setTextFill(Color.WHITE);
        TextField xField = new TextField();
        xField.setPromptText("X");
        xField.setPrefWidth(80);

        Label yLabel = new Label("Y Coordinate:");
        yLabel.setTextFill(Color.WHITE);
        TextField yField = new TextField();
        yField.setPromptText("Y");
        yField.setPrefWidth(80);

        Button removeButton = createActionButton("Remove Battery", e -> {
            try {
                int x = Integer.parseInt(xField.getText());
                int y = Integer.parseInt(yField.getText());
                gameGUI.processCommand("removeBattery", x, y);
            } catch (NumberFormatException ex) {
                gameGUI.showError("Please enter valid coordinates");
            }
        }, "Remove a battery from the specified energy holder");

        coordGrid.add(xLabel, 0, 0);
        coordGrid.add(xField, 1, 0);
        coordGrid.add(yLabel, 2, 0);
        coordGrid.add(yField, 3, 0);
        coordGrid.add(removeButton, 4, 0);

        // Style the grid
        coordGrid.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.6); " +
                        "-fx-background-radius: 10; " +
                        "-fx-padding: 15px; " +
                        "-fx-border-color: #FFC107; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 10;"
        );

        actionsContainer.getChildren().add(coordGrid);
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

                // Add coordinate selection UI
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

                Button selectCrewButton = createActionButton("Select Crew", e -> {
                    try {
                        int x = Integer.parseInt(xField.getText());
                        int y = Integer.parseInt(yField.getText());
                        gameGUI.processCommand("removeAstro", x, y);
                    } catch (NumberFormatException ex) {
                        gameGUI.showError("Please enter valid coordinates");
                    }
                }, "Select crew from the specified cabin");

                crewGrid.add(xLabel, 0, 0);
                crewGrid.add(xField, 1, 0);
                crewGrid.add(yLabel, 2, 0);
                crewGrid.add(yField, 3, 0);
                crewGrid.add(selectCrewButton, 4, 0);

                // Style the grid
                crewGrid.setStyle(
                        "-fx-background-color: rgba(20, 30, 60, 0.6); " +
                                "-fx-background-radius: 10; " +
                                "-fx-padding: 15px; " +
                                "-fx-border-color: #FFC107; " +
                                "-fx-border-width: 1; " +
                                "-fx-border-radius: 10;"
                );

                actionsContainer.getChildren().add(crewGrid);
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
                addResourceSelectionUI("Add resources to your ship:", true);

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

    private void addPiratesActions(int internalState) {
        switch (internalState) {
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

                // Add resource selection UI
                addResourceSelectionUI("Collect resources from the planet:", true);

                actionsContainer.getChildren().add(stopButton);
                break;

            default:
                addInfoLabel("Preparing for planetary landing...", false);
                break;
        }
    }

    private void addSlaversActions(int internalState) {
        switch (internalState) {
            case 1:
                addInfoLabel("Slavers are kidnapping crew! Select crew members to remove:", true);

                // Add crew selection UI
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

                // Style the grid
                crewGrid.setStyle(
                        "-fx-background-color: rgba(20, 30, 60, 0.6); " +
                                "-fx-background-radius: 10; " +
                                "-fx-padding: 15px; " +
                                "-fx-border-color: #FFC107; " +
                                "-fx-border-width: 1; " +
                                "-fx-border-radius: 10;"
                );

                actionsContainer.getChildren().add(crewGrid);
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
        switch (internalState) {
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

                // Add rare resource selection UI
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

                // Style the grid
                resourceGrid.setStyle(
                        "-fx-background-color: rgba(20, 30, 60, 0.6); " +
                                "-fx-background-radius: 10; " +
                                "-fx-padding: 15px; " +
                                "-fx-border-color: #FFC107; " +
                                "-fx-border-width: 1; " +
                                "-fx-border-radius: 10;"
                );

                actionsContainer.getChildren().add(resourceGrid);
                break;

            case 3:
                addInfoLabel("Select batteries to trade:", true);

                // Add battery selection UI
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

                // Style the grid
                batteryGrid.setStyle(
                        "-fx-background-color: rgba(20, 30, 60, 0.6); " +
                                "-fx-background-radius: 10; " +
                                "-fx-padding: 15px; " +
                                "-fx-border-color: #FFC107; " +
                                "-fx-border-width: 1; " +
                                "-fx-border-radius: 10;"
                );

                actionsContainer.getChildren().add(batteryGrid);
                break;

            case 4:
                Button stopButton = createActionButton("Finish Trading",
                        e -> gameGUI.processCommand("stopEffect"),
                        "Complete the trade and continue journey");

                // Add resource selection UI
                addResourceSelectionUI("Choose resources to receive from smugglers:", true);

                actionsContainer.getChildren().add(stopButton);
                break;

            default:
                addInfoLabel("Negotiating with smugglers...", false);
                break;
        }
    }

    private void addWarZoneActions(int internalState) {
        switch (internalState) {
            case 2:
                addInfoLabel("You're in a war zone! Remove crew members:", true);

                // Add crew selection UI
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

                Button selectCrewButton = createActionButton("Remove Crew", e -> {
                    try {
                        int x = Integer.parseInt(xField.getText());
                        int y = Integer.parseInt(yField.getText());
                        gameGUI.processCommand("removeAstro", x, y);
                    } catch (NumberFormatException ex) {
                        gameGUI.showError("Please enter valid coordinates");
                    }
                }, "Remove crew from the specified cabin");

                crewGrid.add(xLabel, 0, 0);
                crewGrid.add(xField, 1, 0);
                crewGrid.add(yLabel, 2, 0);
                crewGrid.add(yField, 3, 0);
                crewGrid.add(selectCrewButton, 4, 0);

                // Style the grid
                crewGrid.setStyle(
                        "-fx-background-color: rgba(20, 30, 60, 0.6); " +
                                "-fx-background-radius: 10; " +
                                "-fx-padding: 15px; " +
                                "-fx-border-color: #FFC107; " +
                                "-fx-border-width: 1; " +
                                "-fx-border-radius: 10;"
                );

                actionsContainer.getChildren().add(crewGrid);
                break;

            case 3:
                addInfoLabel("Resources are being depleted! Remove resources:", true);

                // Add resource removal UI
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

        // Add shield selection UI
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

        // Style the grid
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

        // Add cannon selection UI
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

        // Style the grid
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

    private void addResourceSelectionUI(String message, boolean allowAddingResources) {
        addInfoLabel(message, true);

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

        // Style the grid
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

        // Style the grid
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


    /*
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
        dialogPane.getStyleClass().add("custom-dialog");

        // Button types
        ButtonType selectButtonType = new ButtonType("Select Planet", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(selectButtonType, ButtonType.CANCEL);

        // Get planet information from model
        Map<String, Object> planetsMap = (Map<String, Object>) gameGUI.getLocalModel().get("planetsMap");

        VBox planetsBox = new VBox(15);
        planetsBox.setPadding(new Insets(20));
        planetsBox.setStyle("-fx-background-color: #1a2746;");

        ToggleGroup planetsGroup = new ToggleGroup();

        // A label to show if no planets are available
        Label noPlanetsLabel = new Label("No planets available to visit");
        noPlanetsLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
        noPlanetsLabel.setVisible(false);

        if (planetsMap != null && !planetsMap.isEmpty()) {
            for (Map.Entry<String, Object> entry : planetsMap.entrySet()) {
                String planetIndex = entry.getKey();
                Map<String, Object> planetData = (Map<String, Object>) entry.getValue();

                // Create a stylized radio button for each planet
                RadioButton planetButton = new RadioButton();
                planetButton.setUserData(Integer.parseInt(planetIndex));
                planetButton.setToggleGroup(planetsGroup);
                planetButton.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

                // Create a more descriptive label for the planet
                StringBuilder resourceDesc = new StringBuilder();
                Map<String, Integer> resources = (Map<String, Integer>) planetData.get("resources");
                if (resources != null) {
                    for (Map.Entry<String, Integer> resource : resources.entrySet()) {
                        resourceDesc.append(resource.getKey()).append(": ").append(resource.getValue()).append(", ");
                    }
                    // Remove trailing comma and space
                    if (resourceDesc.length() > 0) {
                        resourceDesc.setLength(resourceDesc.length() - 2);
                    }
                }

                // Create a container for the planet info
                HBox planetInfoBox = new HBox(10);

                // Get occupation status if available
                String occupationStatus = "Unknown";
                int planetIdx = Integer.parseInt(planetIndex);
                if (planetOccupationStatus.containsKey(planetIdx)) {
                    occupationStatus = planetOccupationStatus.get(planetIdx);
                }

                // Create a colorful circle representing the planet
                Circle planetCircle = new Circle(20);

                // Adjust planet color based on occupation
                boolean isFree = occupationStatus.contains("(libero)");
                if (isFree) {
                    planetCircle.setFill(getPlanetColor(planetIndex)); // Original color for free planets
                } else {
                    // Darker color for occupied planets
                    Color originalColor = getPlanetColor(planetIndex);
                    planetCircle.setFill(originalColor.darker());
                }

                planetCircle.setStroke(Color.WHITE);
                planetCircle.setStrokeWidth(1);

                // Label with planet info including occupation status
                Label planetLabel = new Label("Planet " + planetIndex +
                        " - Resources: " + resourceDesc.toString() +
                        " - Status: " + occupationStatus);
                planetLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

                // Disable already occupied planets
                if (!isFree) {
                    planetButton.setDisable(true);
                    planetInfoBox.setOpacity(0.5);
                    planetLabel.setText(planetLabel.getText() + " (Occupied)");
                }

                planetInfoBox.getChildren().addAll(planetButton, planetCircle, planetLabel);
                planetInfoBox.setAlignment(Pos.CENTER_LEFT);

                // Style for hover
                planetInfoBox.setOnMouseEntered(e -> {
                    if (isFree) {
                        planetInfoBox.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1); -fx-background-radius: 5;");
                    }
                });

                planetInfoBox.setOnMouseExited(e -> {
                    planetInfoBox.setStyle("");
                });

                // Make the whole box select the radio button if the planet is free
                if (isFree) {
                    planetInfoBox.setOnMouseClicked(e -> {
                        planetButton.setSelected(true);
                    });
                }

                planetsBox.getChildren().add(planetInfoBox);
            }
        } else {
            noPlanetsLabel.setVisible(true);
            planetsBox.getChildren().add(noPlanetsLabel);
        }

        // Wrap in a scroll pane if there are many planets
        ScrollPane scrollPane = new ScrollPane(planetsBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: transparent; " +
                        "-fx-background-color: transparent; " +
                        "-fx-padding: 0;"
        );
        scrollPane.setPrefHeight(300);

        dialog.getDialogPane().setContent(scrollPane);

        // Enable/Disable select button depending on selection
        Node selectButton = dialog.getDialogPane().lookupButton(selectButtonType);
        selectButton.setDisable(true);

        planetsGroup.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
            selectButton.setDisable(newValue == null);
        });

        // Style buttons
        dialogPane.lookupButton(selectButtonType).setStyle(
                "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                        "-fx-background-radius: 5; " +
                        "-fx-border-color: #81C784; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 5; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold;"
        );

        dialogPane.lookupButton(ButtonType.CANCEL).setStyle(
                "-fx-background-color: linear-gradient(#455A64, #263238); " +
                        "-fx-background-radius: 5; " +
                        "-fx-border-color: #78909C; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 5; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold;"
        );

        // Convert the result
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == selectButtonType && planetsGroup.getSelectedToggle() != null) {
                return (Integer) planetsGroup.getSelectedToggle().getUserData();
            }
            return null;
        });

        // Process the result
        Optional<Integer> result = dialog.showAndWait();
        result.ifPresent(planetIndex -> {
            gameGUI.processCommand("choosePlanet", planetIndex);
        });
    }
    */

    /*
    test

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
        dialogPane.getStyleClass().add("custom-dialog");

        // Button types
        ButtonType selectButtonType = new ButtonType("Select Planet", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(selectButtonType, ButtonType.CANCEL);

        // Create a container for the planets
        VBox planetsBox = new VBox(15);
        planetsBox.setPadding(new Insets(20));
        planetsBox.setStyle("-fx-background-color: #1a2746;");

        ToggleGroup planetsGroup = new ToggleGroup();

        // Get available planets from the model
        // For Planets card, we should have planets 0-5 available
        int numberOfPlanets = 6; // Default value for planets card

        // Check if we have planets data in local model
        Map<String, Object> localModel = gameGUI.getLocalModel();
        Map<String, Object> planetsMap = (Map<String, Object>) localModel.get("planetsMap");

        if (planetsMap == null) {
            // Create default planets if not available in model
            for (int i = 0; i < numberOfPlanets; i++) {
                final int planetIndex = i;

                RadioButton planetButton = new RadioButton();
                planetButton.setUserData(planetIndex);
                planetButton.setToggleGroup(planetsGroup);

                // Create a container for the planet info
                HBox planetInfoBox = new HBox(10);

                // Create a colorful circle representing the planet
                Circle planetCircle = new Circle(20);
                planetCircle.setFill(getPlanetColor(String.valueOf(planetIndex)));
                planetCircle.setStroke(Color.WHITE);
                planetCircle.setStrokeWidth(1);

                // Planet label with default information
                Label planetLabel = new Label("Planet " + planetIndex);
                planetLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

                planetInfoBox.getChildren().addAll(planetButton, planetCircle, planetLabel);
                planetInfoBox.setAlignment(Pos.CENTER_LEFT);

                // Style for hover
                planetInfoBox.setOnMouseEntered(e -> {
                    planetInfoBox.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1); -fx-background-radius: 5;");
                });

                planetInfoBox.setOnMouseExited(e -> {
                    planetInfoBox.setStyle("");
                });

                // Make the whole box select the radio button
                planetInfoBox.setOnMouseClicked(e -> {
                    planetButton.setSelected(true);
                });

                planetsBox.getChildren().add(planetInfoBox);
            }
        } else {
            // Use planets from the model
            for (Map.Entry<String, Object> entry : planetsMap.entrySet()) {
                String planetIndex = entry.getKey();
                Map<String, Object> planetData = (Map<String, Object>) entry.getValue();

                // Create a radio button for each planet
                RadioButton planetButton = new RadioButton();
                planetButton.setUserData(Integer.parseInt(planetIndex));
                planetButton.setToggleGroup(planetsGroup);

                // Create a container for the planet info
                HBox planetInfoBox = new HBox(10);

                // Create a colorful circle representing the planet
                Circle planetCircle = new Circle(20);
                planetCircle.setFill(getPlanetColor(planetIndex));
                planetCircle.setStroke(Color.WHITE);
                planetCircle.setStrokeWidth(1);

                // Build resource description if available
                StringBuilder resourceDesc = new StringBuilder();
                Map<String, Integer> resources = (Map<String, Integer>) planetData.get("resources");
                if (resources != null) {
                    for (Map.Entry<String, Integer> resource : resources.entrySet()) {
                        resourceDesc.append(resource.getKey()).append(": ").append(resource.getValue()).append(", ");
                    }
                    // Remove trailing comma and space
                    if (resourceDesc.length() > 0) {
                        resourceDesc.setLength(resourceDesc.length() - 2);
                    }
                }

                // Planet label with resources
                Label planetLabel = new Label("Planet " + planetIndex +
                        (resourceDesc.length() > 0 ? " - Resources: " + resourceDesc.toString() : ""));
                planetLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

                planetInfoBox.getChildren().addAll(planetButton, planetCircle, planetLabel);
                planetInfoBox.setAlignment(Pos.CENTER_LEFT);

                // Style for hover
                planetInfoBox.setOnMouseEntered(e -> {
                    planetInfoBox.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1); -fx-background-radius: 5;");
                });

                planetInfoBox.setOnMouseExited(e -> {
                    planetInfoBox.setStyle("");
                });

                // Make the whole box select the radio button
                planetInfoBox.setOnMouseClicked(e -> {
                    planetButton.setSelected(true);
                });

                planetsBox.getChildren().add(planetInfoBox);
            }
        }


        // Wrap in a scroll pane if there are many planets
        ScrollPane scrollPane = new ScrollPane(planetsBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: transparent; " +
                        "-fx-background-color: transparent; " +
                        "-fx-padding: 0;"
        );
        scrollPane.setPrefHeight(300);

        dialog.getDialogPane().setContent(scrollPane);

        // Enable/Disable select button depending on selection
        Node selectButton = dialog.getDialogPane().lookupButton(selectButtonType);
        selectButton.setDisable(true);

        planetsGroup.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
            selectButton.setDisable(newValue == null);
        });

        // Style buttons
        dialogPane.lookupButton(selectButtonType).setStyle(
                "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                        "-fx-background-radius: 5; " +
                        "-fx-border-color: #81C784; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 5; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold;"
        );

        dialogPane.lookupButton(ButtonType.CANCEL).setStyle(
                "-fx-background-color: linear-gradient(#455A64, #263238); " +
                        "-fx-background-radius: 5; " +
                        "-fx-border-color: #78909C; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 5; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold;"
        );

        // Convert the result
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == selectButtonType && planetsGroup.getSelectedToggle() != null) {
                return (Integer) planetsGroup.getSelectedToggle().getUserData();
            }
            return null;
        });

        // Process the result
        Optional<Integer> result = dialog.showAndWait();
        result.ifPresent(planetIndex -> {
            gameGUI.processCommand("choosePlanet", planetIndex);
        });
    }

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
        dialogPane.getStyleClass().add("custom-dialog");

        // Button types
        ButtonType selectButtonType = new ButtonType("Select Planet", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(selectButtonType, ButtonType.CANCEL);

        // Create a container for the planets
        VBox planetsBox = new VBox(15);
        planetsBox.setPadding(new Insets(20));
        planetsBox.setStyle("-fx-background-color: #1a2746;");

        // Get available planets from the model
        Map<String, Object> localModel = gameGUI.getLocalModel();
        Map<String, Object> planetsMap = (Map<String, Object>) localModel.get("planetsMap");

        // Check if planets data is available
        if (planetsMap == null || planetsMap.isEmpty()) {
            // Display error message when planets aren't loaded correctly
            Label errorLabel = new Label("Planet data could not be loaded correctly.\n"
                    + "Please try again or continue your journey.");
            errorLabel.setStyle("-fx-text-fill: #FF9800; -fx-font-size: 16px; -fx-font-weight: bold;");
            errorLabel.setAlignment(Pos.CENTER);
            errorLabel.setWrapText(true);

            // Add a space-themed warning icon
            StackPane iconPane = new StackPane();
            Circle warningCircle = new Circle(30);
            warningCircle.setFill(Color.rgb(255, 152, 0, 0.3));
            warningCircle.setStroke(Color.rgb(255, 152, 0, 0.8));
            warningCircle.setStrokeWidth(2);

            Text warningIcon = new Text("!");
            warningIcon.setFill(Color.WHITE);
            warningIcon.setFont(Font.font("System", FontWeight.BOLD, 30));

            iconPane.getChildren().addAll(warningCircle, warningIcon);

            // Add components to the dialog
            planetsBox.setAlignment(Pos.CENTER);
            planetsBox.setSpacing(20);
            planetsBox.getChildren().addAll(iconPane, errorLabel);

            // Disable the select button
            dialog.getDialogPane().lookupButton(selectButtonType).setDisable(true);
        } else {
            // Original planet selection code
            ToggleGroup planetsGroup = new ToggleGroup();

            for (Map.Entry<String, Object> entry : planetsMap.entrySet()) {
                String planetIndex = entry.getKey();
                Map<String, Object> planetData = (Map<String, Object>) entry.getValue();

                // Create planet UI components
                RadioButton planetButton = new RadioButton();
                planetButton.setUserData(Integer.parseInt(planetIndex));
                planetButton.setToggleGroup(planetsGroup);

                // Create a container for the planet info
                HBox planetInfoBox = new HBox(10);

                // Create a colorful circle representing the planet
                Circle planetCircle = new Circle(20);
                planetCircle.setFill(getPlanetColor(planetIndex));
                planetCircle.setStroke(Color.WHITE);
                planetCircle.setStrokeWidth(1);

                // Build resource description if available
                StringBuilder resourceDesc = new StringBuilder();
                Map<String, Integer> resources = (Map<String, Integer>) planetData.get("resources");
                if (resources != null) {
                    for (Map.Entry<String, Integer> resource : resources.entrySet()) {
                        resourceDesc.append(resource.getKey()).append(": ").append(resource.getValue()).append(", ");
                    }
                    // Remove trailing comma and space
                    if (resourceDesc.length() > 0) {
                        resourceDesc.setLength(resourceDesc.length() - 2);
                    }
                }

                // Planet label with resources
                Label planetLabel = new Label("Planet " + planetIndex +
                        (resourceDesc.length() > 0 ? " - Resources: " + resourceDesc.toString() : ""));
                planetLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

                planetInfoBox.getChildren().addAll(planetButton, planetCircle, planetLabel);
                planetInfoBox.setAlignment(Pos.CENTER_LEFT);

                // Style for hover
                planetInfoBox.setOnMouseEntered(e -> {
                    planetInfoBox.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1); -fx-background-radius: 5;");
                });

                planetInfoBox.setOnMouseExited(e -> {
                    planetInfoBox.setStyle("");
                });

                // Make the whole box select the radio button
                planetInfoBox.setOnMouseClicked(e -> {
                    planetButton.setSelected(true);
                });

                planetsBox.getChildren().add(planetInfoBox);
            }

            // Enable/disable select button depending on selection
            Node selectButton = dialog.getDialogPane().lookupButton(selectButtonType);
            selectButton.setDisable(true);

            planetsGroup.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
                selectButton.setDisable(newValue == null);
            });
        }

        // Wrap in a scroll pane
        ScrollPane scrollPane = new ScrollPane(planetsBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: transparent; " +
                        "-fx-background-color: transparent; " +
                        "-fx-padding: 0;"
        );
        scrollPane.setPrefHeight(300);

        dialog.getDialogPane().setContent(scrollPane);

        // Style buttons
        dialogPane.lookupButton(selectButtonType).setStyle(
                "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                        "-fx-background-radius: 5; " +
                        "-fx-border-color: #81C784; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 5; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold;"
        );

        dialogPane.lookupButton(ButtonType.CANCEL).setStyle(
                "-fx-background-color: linear-gradient(#455A64, #263238); " +
                        "-fx-background-radius: 5; " +
                        "-fx-border-color: #78909C; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 5; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold;"
        );

        // Convert the result
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == selectButtonType &&
                    dialog.getDialogPane().lookupButton(selectButtonType).isDisable() == false) {
                ToggleGroup group = null;
                for (Node node : planetsBox.getChildren()) {
                    if (node instanceof HBox) {
                        for (Node child : ((HBox) node).getChildren()) {
                            if (child instanceof RadioButton) {
                                RadioButton rb = (RadioButton) child;
                                if (rb.isSelected()) {
                                    return (Integer) rb.getUserData();
                                }
                                group = rb.getToggleGroup();
                            }
                        }
                    }
                }
                return group != null && group.getSelectedToggle() != null ?
                        (Integer) group.getSelectedToggle().getUserData() : null;
            }
            return null;
        });

        // Process the result
        Optional<Integer> result = dialog.showAndWait();
        result.ifPresent(planetIndex -> {
            gameGUI.processCommand("choosePlanet", planetIndex);
        });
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
}