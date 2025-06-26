package it.polimi.ingsw.is25am09.Client.GUI.View;

import it.polimi.ingsw.is25am09.Client.GUI.GameGUI;
import it.polimi.ingsw.is25am09.Client.GUI.View.Components.ShipBoardView;
import it.polimi.ingsw.is25am09.Client.GUI.View.MainGamePane.HasShipBoard;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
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
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.util.Pair;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.InputStream;

/**
 * The type Activate pane.
 */
public class ActivatePane extends GameStatePane implements HasShipBoard {
    private final ShipBoardView shipBoardView;
    private final Text titleText;
    private final Text instructionText;
    private final VBox componentsListBox;
    private final BorderPane mainContainer;
    private final ScrollPane componentsScrollPane;
    private final List<Node> animatedElements = new ArrayList<>();
    private ParallelTransition animation;

    // Maps to store components that need activation
    private final Map<String, List<Pair<Integer, Integer>>> engineCoordinates = new HashMap<>();
    private final Map<String, List<Pair<Integer, Integer>>> cannonCoordinates = new HashMap<>();
    private int enginePower = 0;
    private int firePower = 0;

    private final Label cardTitleLabel;
    private final Text cardDescriptionText;
    private final ImageView cardImageView;
    private final VBox cardInfoContainer;

    // Cache for loaded card images
    private final Map<String, Image> cardImageCache = new HashMap<>();

    /**
     * Instantiates a new Activate pane.
     *
     * @param gameGUI the game gui
     */
    public ActivatePane(GameGUI gameGUI) {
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

        // Create ship board view
        shipBoardView = new ShipBoardView(gameGUI, gameGUI.getPlayerName());
        shipBoardView.setMaxWidth(500);
        shipBoardView.setMaxHeight(400);

        cardInfoContainer = new VBox(15);
        cardInfoContainer.setAlignment(Pos.TOP_CENTER);
        cardInfoContainer.setPadding(new Insets(15));
        cardInfoContainer.setMaxWidth(800);

        // Create stylized card title
        cardTitleLabel = new Label("CURRENT MISSION: WAITING...");
        cardTitleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        cardTitleLabel.setTextFill(Color.LIGHTYELLOW);
        cardTitleLabel.setEffect(new DropShadow(8, Color.ORANGE));
        cardTitleLabel.setAlignment(Pos.CENTER);
        cardTitleLabel.setMaxWidth(Double.MAX_VALUE);

        // Create card image view
        cardImageView = new ImageView();
        cardImageView.setFitWidth(250);
        cardImageView.setFitHeight(160);
        cardImageView.setPreserveRatio(true);
        cardImageView.setSmooth(true);

        // Create a container for the card image
        StackPane cardImageContainer = new StackPane();
        cardImageContainer.getChildren().add(cardImageView);
        cardImageContainer.setMinHeight(160);
        cardImageContainer.setStyle("-fx-background-color: rgba(20, 30, 60, 0.5); -fx-background-radius: 8;");
        cardImageContainer.setPadding(new Insets(8));
        cardImageContainer.setEffect(new DropShadow(12, Color.rgb(0, 0, 100, 0.7)));

        // Create card description
        cardDescriptionText = new Text("Mission context information will appear here.");
        cardDescriptionText.setFont(Font.font("System", FontWeight.NORMAL, 14));
        cardDescriptionText.setFill(Color.WHITE);
        cardDescriptionText.setWrappingWidth(650);
        cardDescriptionText.setTextAlignment(TextAlignment.CENTER);

        // Style the description panel
        VBox descriptionBox = new VBox(cardDescriptionText);
        descriptionBox.setPadding(new Insets(12));
        descriptionBox.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-background-radius: 8; -fx-border-color: #29B6F6; -fx-border-width: 1; -fx-border-radius: 8;");
        descriptionBox.setEffect(new DropShadow(5, Color.rgb(0, 150, 255, 0.6)));

        // Add elements to card info container
        cardInfoContainer.getChildren().addAll(cardTitleLabel, cardImageContainer, descriptionBox);

        // Create instruction text
        instructionText = new Text("Activate your ship's systems. Accept or decline engine and cannon power.");
        instructionText.setFont(Font.font("System", FontWeight.NORMAL, 16));
        instructionText.setFill(Color.WHITE);
        instructionText.setWrappingWidth(750);
        instructionText.setTextAlignment(TextAlignment.CENTER);

        // Style the instruction panel
        VBox instructionBox = new VBox(instructionText);
        instructionBox.setPadding(new Insets(15));
        instructionBox.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-background-radius: 10; -fx-border-color: #29B6F6; -fx-border-width: 1; -fx-border-radius: 10;");
        instructionBox.setEffect(new DropShadow(5, Color.rgb(0, 150, 255, 0.6)));

        // Create title for the components list
        titleText = new Text("COMPONENTS TO ACTIVATE");
        titleText.setFont(Font.font("System", FontWeight.BOLD, 18));
        titleText.setFill(Color.LIGHTGREEN);
        titleText.setEffect(new DropShadow(5, Color.GREEN));

        // Container for component title
        HBox componentTitleBox = new HBox(titleText);
        componentTitleBox.setAlignment(Pos.CENTER);
        componentTitleBox.setPadding(new Insets(10, 0, 5, 0));

        // Create components list container
        componentsListBox = new VBox(15);
        componentsListBox.setPadding(new Insets(15));
        componentsListBox.setAlignment(Pos.TOP_CENTER);
        componentsListBox.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-background-radius: 10; -fx-border-color: #4CAF50; -fx-border-width: 1; -fx-border-radius: 10;");

        // Wrap in scroll pane
        componentsScrollPane = new ScrollPane(componentsListBox);
        componentsScrollPane.setFitToWidth(true);
        componentsScrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        componentsScrollPane.setPrefHeight(300);

        // Components action section
        VBox centerContent = new VBox(10, componentTitleBox, componentsScrollPane);
        centerContent.setAlignment(Pos.CENTER);
        centerContent.setPadding(new Insets(15));
        centerContent.setMaxWidth(700);

        // UPDATED: Create the central content area with card info, instruction, and components
        VBox centralContent = new VBox(15, cardInfoContainer, instructionBox, centerContent);
        centralContent.setAlignment(Pos.CENTER);
        centralContent.setPadding(new Insets(15));

        // Center everything in a StackPane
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

        // Add space elements (engine/cannon-like objects)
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

        // Add engine/cannon-like elements
        for (int i = 0; i < 5; i++) {
            // Create an engine-like element
            Rectangle engine = new Rectangle(
                    random.nextDouble() * 700 + 50,
                    random.nextDouble() * 500 + 50,
                    20,
                    30
            );
            engine.setFill(Color.rgb(66, 133, 244, 0.6)); // Blue for engines
            engine.setArcWidth(10);
            engine.setArcHeight(10);
            engine.setRotate(random.nextDouble() * 360);

            // Create a cannon-like element
            Rectangle cannon = new Rectangle(
                    random.nextDouble() * 700 + 50,
                    random.nextDouble() * 500 + 50,
                    25,
                    15
            );
            cannon.setFill(Color.rgb(219, 68, 55, 0.6)); // Red for cannons
            cannon.setArcWidth(5);
            cannon.setArcHeight(5);
            cannon.setRotate(random.nextDouble() * 360);

            container.getChildren().addAll(engine, cannon);
            animatedElements.add(engine);
            animatedElements.add(cannon);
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

    private HBox createTitleBar() {
        HBox titleBar = new HBox();
        titleBar.setAlignment(Pos.CENTER);
        titleBar.setPadding(new Insets(15));
        titleBar.setStyle("-fx-background-color: rgba(20, 30, 60, 0.8);");

        Text title = new Text("SHIP SYSTEMS ACTIVATION");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setFill(Color.YELLOW);
        title.setStroke(Color.ORANGE);
        title.setStrokeWidth(1.5);
        title.setEffect(new DropShadow(10, Color.rgb(255, 150, 0)));

        titleBar.getChildren().add(title);
        return titleBar;
    }

    @Override
    public void updateState() {
        updateCardInfo(); // NEW
        updateShipBoard();
        updateInstructions();
        checkForActivationMessages();
        updateComponentsFromModel();
        updateComponentsList();
    }

    private void updateCardInfo() {
        String currentCard = gameGUI.getCurrentCard();

        if (currentCard == null || currentCard.isEmpty()) {
            cardTitleLabel.setText("CURRENT MISSION: AWAITING");
            cardDescriptionText.setText("No mission card active yet.");
            return;
        }

        cardTitleLabel.setText("CURRENT MISSION: " + formatCardName(currentCard));

        // Load card image if available
        String imagePath = gameGUI.getCurrentCardImage();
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
        Rectangle cardPlaceholder = new Rectangle(230, 140);
        cardPlaceholder.setArcWidth(15);
        cardPlaceholder.setArcHeight(15);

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
        cardText.setFont(Font.font("System", FontWeight.BOLD, 16));
        cardText.setFill(Color.WHITE);
        cardText.setTextAlignment(TextAlignment.CENTER);
        cardText.setWrappingWidth(200);

        cardStack.getChildren().add(cardText);

        // Convert to image (simplified for ActivatePane)
        cardStack.setMinSize(230, 140);
        cardStack.setPrefSize(230, 140);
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


    @Override
    public void updateCardParameters() {
        updateComponentsFromModel();
        updateComponentsList();
    }

    private void updateCardDescription(String currentCard) {
        switch (currentCard) {
            case "AbandonedShip":
                cardDescriptionText.setText(
                        "During the activation phase, you're preparing for the salvage operation. " +
                                "Your ship's engines and cannons need to be ready for potential encounters."
                );
                break;
            case "AbandonedStation":
                cardDescriptionText.setText(
                        "Approaching the abandoned station requires careful navigation. " +
                                "Activate your systems to prepare for exploration and resource collection."
                );
                break;
            case "MeteorShower":
                cardDescriptionText.setText(
                        "Meteor shower detected! Your ship's defensive systems must be online. " +
                                "Engines for evasion and cannons for protection are critical."
                );
                break;
            case "OpenSpace":
                cardDescriptionText.setText(
                        "Perfect opportunity to test your ship's systems in safe open space. " +
                                "Activate engines and cannons to gain movement and combat advantages."
                );
                break;
            case "Pirates":
                cardDescriptionText.setText(
                        "Pirate ships on the horizon! Prepare your ship for potential combat. " +
                                "Strong cannon power and swift engines may save your crew."
                );
                break;
            case "Planets":
                cardDescriptionText.setText(
                        "Planetary approach requires precise navigation and landing capabilities. " +
                                "Ensure your systems are ready for atmospheric entry and surface operations."
                );
                break;
            case "Slavers":
                cardDescriptionText.setText(
                        "Slave traders are aggressive and well-armed. Your ship's combat systems " +
                                "need to be at full capacity to protect your crew from capture."
                );
                break;
            case "Smugglers":
                cardDescriptionText.setText(
                        "Meeting with smugglers requires caution and readiness. " +
                                "Having strong systems shows you're not an easy target for betrayal."
                );
                break;
            case "WarZone":
                cardDescriptionText.setText(
                        "Entering a war zone is extremely dangerous. Every system on your ship " +
                                "must be operational to survive the crossfire and multiple threats."
                );
                break;
            case "Epidemy":
                cardDescriptionText.setText(
                        "Even during a health crisis, your ship's systems must remain functional. " +
                                "Proper activation ensures life support and emergency capabilities."
                );
                break;
            case "StarDust":
                cardDescriptionText.setText(
                        "Star dust clouds can interfere with ship systems. Proper activation " +
                                "helps protect against cosmic interference and maintains functionality."
                );
                break;
            default:
                cardDescriptionText.setText(
                        "Activate your ship's engines and cannons to prepare for the upcoming mission. " +
                                "Each system you power up will give you advantages in the challenges ahead."
                );
                break;
        }
    }

    @Override
    public void handleParameterUpdate(String parameterName, Object value) {
        switch (parameterName) {
            case "double_engines":
                // Aggiorna specificamente i doppi motori
                engineCoordinates.clear();
                List<int[]> doubleEngines = safeCastToIntArrayList(value);
                if (!doubleEngines.isEmpty()) {
                    List<Pair<Integer, Integer>> engineList = new ArrayList<>();
                    for (int[] coord : doubleEngines) {
                        engineList.add(new Pair<>(coord[0], coord[1]));
                    }
                    engineCoordinates.put("double", engineList);
                }
                updateComponentsList();
                break;

            case "double_cannons":
                // Aggiorna specificamente i doppi cannoni
                cannonCoordinates.clear();
                List<int[]> doubleCannons = safeCastToIntArrayList(value);
                if (!doubleCannons.isEmpty()) {
                    List<Pair<Integer, Integer>> cannonList = new ArrayList<>();
                    for (int[] coord : doubleCannons) {
                        cannonList.add(new Pair<>(coord[0], coord[1]));
                    }
                    cannonCoordinates.put("double", cannonList);
                }
                updateComponentsList();
                break;

            case "your_ship_board":
                // NUOVO: Gestisce l'aggiornamento completo della shipboard
                updateShipBoard();
                if (gameGUI.getInternalState() == -5) {
                    updateComponentsList(); // Aggiorna la lista batterie se siamo nello stato di rimozione
                }
                break;

            case "battery_map":
                // CAMBIATO: Questo caso ora è gestito tramite your_ship_board
                // Se arriva un aggiornamento diretto di battery_map, aggiorna comunque se necessario
                if (gameGUI.getInternalState() == -5) {
                    updateComponentsList();
                }
                break;

            default:
                super.handleParameterUpdate(parameterName, value);
                break;
        }
    }


    @Override
    public void updateShipBoard() {
        shipBoardView.updateView();
    }


    private void updateInstructions() {
        int internalState = gameGUI.getInternalState();
        boolean isCurrentPlayer = gameGUI.isCurrentPlayer();
        String currentCard = gameGUI.getCurrentCard();

        if (!isCurrentPlayer) {
            instructionText.setText("Waiting for " + gameGUI.getCurrentPlayer() + " to activate their ship's systems...");
            return;
        }

        if (internalState == -5) {
            instructionText.setText("⚠️ ENERGY CRISIS: You need to remove a battery from an energy holder component on your ship. Click on a battery holder below to proceed.");
        } else if (internalState == 0) {
            String cardContext = getEngineActivationContext(currentCard);
            instructionText.setText("🚀 ACTIVATE ENGINES: " + cardContext + " Current engine power: " + enginePower);
        } else if (internalState == 1) {
            String cardContext = getCannonActivationContext(currentCard);
            instructionText.setText("🔫 ACTIVATE CANNONS: " + cardContext + " Current fire power: " + firePower);
        } else {
            instructionText.setText("⚡ Activate your ship's systems for the upcoming mission (Internal state: " + internalState + ")");
        }
    }


    private String getEngineActivationContext(String currentCard) {
        if (currentCard == null) return "Accept or decline engine power for each engine. ";

        switch (currentCard) {
            case "MeteorShower":
                return "Fast engines will help you evade incoming meteors. ";
            case "Pirates":
            case "Slavers":
            case "WarZone":
                return "Strong engines are crucial for combat maneuvering. ";
            case "Planets":
                return "Engines provide precise landing control on planetary surfaces. ";
            case "OpenSpace":
                return "Perfect conditions to test your engine systems safely. ";
            case "AbandonedShip":
            case "AbandonedStation":
                return "Engines help with careful approach and quick escape if needed. ";
            case "Smugglers":
                return "Engine power shows you're prepared for any betrayal. ";
            default:
                return "Accept or decline engine power for each engine. ";
        }
    }

    private String getCannonActivationContext(String currentCard) {
        if (currentCard == null) return "Accept or decline fire power for each cannon. ";

        switch (currentCard) {
            case "Pirates":
            case "Slavers":
            case "WarZone":
                return "Maximum firepower is essential for survival in combat. ";
            case "MeteorShower":
                return "Cannons can destroy incoming meteors before impact. ";
            case "OpenSpace":
                return "Safe environment to calibrate your weapon systems. ";
            case "AbandonedShip":
            case "AbandonedStation":
                return "Armed preparation in case the location isn't as abandoned as it seems. ";
            case "Smugglers":
                return "Show of force to ensure fair trading terms. ";
            case "Planets":
                return "Weapons ready for any hostile planetary wildlife or defenses. ";
            default:
                return "Accept or decline fire power for each cannon. ";
        }
    }

    private void checkForActivationMessages() {
        // This method would be called from the update state and from the GameGUI when new updates arrive
        // In this implementation, we'll rely on the messages being stored in the model
        // and we'll just parse existing notifications if they haven't been parsed yet
    }

    private void updateComponentsFromModel() {
        engineCoordinates.clear();
        cannonCoordinates.clear();

        Map<String, Object> localModel = gameGUI.getLocalModel();

        // Aggiorna i doppi motori dalle coordinate del model
        if (localModel.containsKey("double_engines")) {

            // VECCHIO (SOSTITUIRE):
            // List<int[]> doubleEngines = (List<int[]>) localModel.get("double_engines");

            // NUOVO (SICURO):
            List<int[]> doubleEngines = safeCastToIntArrayList(localModel.get("double_engines"));

            if (doubleEngines != null && !doubleEngines.isEmpty()) {
                List<Pair<Integer, Integer>> engineList = new ArrayList<>();
                for (int[] coord : doubleEngines) {
                    engineList.add(new Pair<>(coord[0], coord[1]));
                }
                engineCoordinates.put("double", engineList);
            }
        }

        // Aggiorna i doppi cannoni dalle coordinate del model
        if (localModel.containsKey("double_cannons")) {

            // VECCHIO (SOSTITUIRE):
            // List<int[]> doubleCannons = (List<int[]>) localModel.get("double_cannons");

            // NUOVO (SICURO):
            List<int[]> doubleCannons = safeCastToIntArrayList(localModel.get("double_cannons"));

            if (doubleCannons != null && !doubleCannons.isEmpty()) {
                List<Pair<Integer, Integer>> cannonList = new ArrayList<>();
                for (int[] coord : doubleCannons) {
                    cannonList.add(new Pair<>(coord[0], coord[1]));
                }
                cannonCoordinates.put("double", cannonList);
            }
        }
    }

    @Override
    public void processActivationMessage(String message) {
        if (message == null || message.isEmpty()) {
            return;
        }

        // Parse engine messages
        if (message.contains("Found double engine at coordinates")) {
            Pattern pattern = Pattern.compile("Found double engine at coordinates: (\\d+), (\\d+)");
            Matcher matcher = pattern.matcher(message);
            if (matcher.find()) {
                int x = Integer.parseInt(matcher.group(1));
                int y = Integer.parseInt(matcher.group(2));

                if (!engineCoordinates.containsKey("double")) {
                    engineCoordinates.put("double", new ArrayList<>());
                }
                engineCoordinates.get("double").add(new Pair<>(x, y));
                updateComponentsList();
            }
        }
        // Parse cannon messages
        else if (message.contains("Found double cannon at coordinates")) {
            Pattern pattern = Pattern.compile("Found double cannon at coordinates: (\\d+), (\\d+)");
            Matcher matcher = pattern.matcher(message);
            if (matcher.find()) {
                int x = Integer.parseInt(matcher.group(1));
                int y = Integer.parseInt(matcher.group(2));

                if (!cannonCoordinates.containsKey("double")) {
                    cannonCoordinates.put("double", new ArrayList<>());
                }
                cannonCoordinates.get("double").add(new Pair<>(x, y));
                updateComponentsList();
            }
        }
        // Parse power messages
        else if (message.contains("Actual engine power")) {
            Pattern pattern = Pattern.compile("Actual engine power: (\\d+)");
            Matcher matcher = pattern.matcher(message);
            if (matcher.find()) {
                enginePower = Integer.parseInt(matcher.group(1));
                updateInstructions();
            }
        }
        else if (message.contains("Actual fire power")) {
            Pattern pattern = Pattern.compile("Actual fire power: (\\d+)");
            Matcher matcher = pattern.matcher(message);
            if (matcher.find()) {
                firePower = Integer.parseInt(matcher.group(1));
                updateInstructions();
            }
        }
    }

    private void updateComponentsList() {
        componentsListBox.getChildren().clear();

        int internalState = gameGUI.getInternalState();
        boolean isCurrentPlayer = gameGUI.isCurrentPlayer();

        if (!isCurrentPlayer) {
            Label waitingLabel = new Label("Waiting for " + gameGUI.getCurrentPlayer() + " to make a move...");
            waitingLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
            waitingLabel.setTextFill(Color.LIGHTGRAY);
            componentsListBox.getChildren().add(waitingLabel);
            return;
        }

        // Special case for battery removal state
        if (internalState == -5) {
            createBatteryRemovalUI();
            return;
        }

        // Engine activation state
        if (internalState == 0) {
            if (engineCoordinates.isEmpty()) {
                Label noEnginesLabel = new Label("No engines to activate found.");
                noEnginesLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
                noEnginesLabel.setTextFill(Color.LIGHTGRAY);
                componentsListBox.getChildren().add(noEnginesLabel);
            } else {
                Label engineHeaderLabel = new Label("ENGINES TO ACTIVATE");
                engineHeaderLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
                engineHeaderLabel.setTextFill(Color.rgb(66, 133, 244)); // Blue for engines
                componentsListBox.getChildren().add(engineHeaderLabel);

                // Create component cards for each engine
                for (Map.Entry<String, List<Pair<Integer, Integer>>> entry : engineCoordinates.entrySet()) {
                    String engineType = entry.getKey();
                    List<Pair<Integer, Integer>> coordinates = entry.getValue();

                    for (Pair<Integer, Integer> coord : coordinates) {
                        HBox engineCard = createComponentCard(
                                "Engine",
                                engineType,
                                coord.getKey(),
                                coord.getValue(),
                                true
                        );
                        componentsListBox.getChildren().add(engineCard);
                    }
                }
            }
        }
        // Cannon activation state
        else if (internalState == 1) {
            if (cannonCoordinates.isEmpty()) {
                Label noCannonLabel = new Label("No cannons to activate found.");
                noCannonLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
                noCannonLabel.setTextFill(Color.LIGHTGRAY);
                componentsListBox.getChildren().add(noCannonLabel);
            } else {
                Label cannonHeaderLabel = new Label("CANNONS TO ACTIVATE");
                cannonHeaderLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
                cannonHeaderLabel.setTextFill(Color.rgb(219, 68, 55)); // Red for cannons
                componentsListBox.getChildren().add(cannonHeaderLabel);

                // Create component cards for each cannon
                for (Map.Entry<String, List<Pair<Integer, Integer>>> entry : cannonCoordinates.entrySet()) {
                    String cannonType = entry.getKey();
                    List<Pair<Integer, Integer>> coordinates = entry.getValue();

                    for (Pair<Integer, Integer> coord : coordinates) {
                        HBox cannonCard = createComponentCard(
                                "Cannon",
                                cannonType,
                                coord.getKey(),
                                coord.getValue(),
                                false
                        );
                        componentsListBox.getChildren().add(cannonCard);
                    }
                }
            }
        }
    }

    private HBox createComponentCard(String componentType, String componentSubtype, int x, int y, boolean isEngine) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15)); // Aumentato padding
        card.setMinHeight(100); // Aumentato altezza minima

        // Set card style based on component type
        String cardColor = isEngine ? "#1A237E" : "#B71C1C";
        card.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.9); " +
                        "-fx-background-radius: 12; " +
                        "-fx-border-color: " + cardColor + "; " +
                        "-fx-border-width: 3; " + // Bordo più spesso
                        "-fx-border-radius: 12;"
        );

        // Icona componente più grande e visibile
        Rectangle componentIcon = new Rectangle(50, 50); // Aumentato da 40x40
        componentIcon.setArcWidth(8);
        componentIcon.setArcHeight(8);

        LinearGradient gradient;
        if (isEngine) {
            Stop[] stops = new Stop[] {
                    new Stop(0, Color.rgb(66, 133, 244)),
                    new Stop(1, Color.rgb(25, 118, 210))
            };
            gradient = new LinearGradient(0, 0, 1, 1, true, null, stops);
        } else {
            Stop[] stops = new Stop[] {
                    new Stop(0, Color.rgb(219, 68, 55)),
                    new Stop(1, Color.rgb(183, 28, 28))
            };
            gradient = new LinearGradient(0, 0, 1, 1, true, null, stops);
        }
        componentIcon.setFill(gradient);
        componentIcon.setEffect(new Glow(0.7)); // Aumentato glow

        // Box informazioni migliorato
        VBox infoBox = new VBox(8); // Aumentato spacing

        Label typeLabel = new Label(componentSubtype.toUpperCase() + " " + componentType.toUpperCase());
        typeLabel.setFont(Font.font("System", FontWeight.BOLD, 16)); // Aumentato font
        typeLabel.setTextFill(Color.WHITE);
        typeLabel.setEffect(new DropShadow(3, isEngine ? Color.BLUE : Color.RED));

        // COORDINATE MOLTO PIÙ VISIBILI
        Label coordLabel = new Label("📍 COORDINATES: (" + x + ", " + y + ")");
        coordLabel.setFont(Font.font("System", FontWeight.BOLD, 16)); // Font più grande e bold
        coordLabel.setTextFill(Color.CYAN); // Colore ciano per visibilità
        coordLabel.setEffect(new DropShadow(5, Color.CYAN));

        // Box per le coordinate con sfondo
        HBox coordBox = new HBox(coordLabel);
        coordBox.setPadding(new Insets(5, 10, 5, 10));
        coordBox.setStyle(
                "-fx-background-color: rgba(0, 255, 255, 0.2); " +
                        "-fx-background-radius: 8; " +
                        "-fx-border-color: cyan; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 8;"
        );

        infoBox.getChildren().addAll(typeLabel, coordBox);

        // Pulsanti migliorati
        HBox buttonsBox = new HBox(12); // Aumentato spacing
        buttonsBox.setAlignment(Pos.CENTER_RIGHT);

        Button acceptButton = new Button("✅ ACCEPT");
        acceptButton.setPrefWidth(120); // Larghezza fissa
        acceptButton.setPrefHeight(40); // Altezza fissa
        acceptButton.setStyle(
                "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                        "-fx-background-radius: 8; " +
                        "-fx-border-color: #81C784; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 8; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 14px;"
        );

        Button declineButton = new Button("❌ DECLINE");
        declineButton.setPrefWidth(120); // Larghezza fissa
        declineButton.setPrefHeight(40); // Altezza fissa
        declineButton.setStyle(
                "-fx-background-color: linear-gradient(#F44336, #B71C1C); " +
                        "-fx-background-radius: 8; " +
                        "-fx-border-color: #E57373; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 8; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 14px;"
        );

        // Azioni pulsanti (mantenute uguali)
        acceptButton.setOnAction(e -> {
            if (isEngine) {
                gameGUI.processCommand("acceptEnginePower", x, y);
            } else {
                gameGUI.processCommand("acceptFirePower", x, y);
            }
            if (isEngine) {
                removeComponentFromList(engineCoordinates, x, y);
            } else {
                removeComponentFromList(cannonCoordinates, x, y);
            }
            updateComponentsList();
        });

        declineButton.setOnAction(e -> {
            if (isEngine) {
                gameGUI.processCommand("declineEnginePower", x, y);
            } else {
                gameGUI.processCommand("declineFirePower", x, y);
            }
            if (isEngine) {
                removeComponentFromList(engineCoordinates, x, y);
            } else {
                removeComponentFromList(cannonCoordinates, x, y);
            }
            updateComponentsList();
        });

        buttonsBox.getChildren().addAll(acceptButton, declineButton);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll(componentIcon, infoBox, spacer, buttonsBox);

        DropShadow shadow = new DropShadow(15, Color.BLACK); // Ombra più pronunciata
        card.setEffect(shadow);

        // Effetti hover migliorati
        card.setOnMouseEntered(e -> {
            shadow.setRadius(20);
            shadow.setColor(isEngine ? Color.BLUE : Color.RED);
            card.setEffect(shadow);
            card.setScaleX(1.02);
            card.setScaleY(1.02);
        });

        card.setOnMouseExited(e -> {
            shadow.setRadius(15);
            shadow.setColor(Color.BLACK);
            card.setEffect(shadow);
            card.setScaleX(1.0);
            card.setScaleY(1.0);
        });

        return card;
    }

    private void removeComponentFromList(Map<String, List<Pair<Integer, Integer>>> componentsMap, int x, int y) {
        for (List<Pair<Integer, Integer>> coordinates : componentsMap.values()) {
            Iterator<Pair<Integer, Integer>> iterator = coordinates.iterator();
            while (iterator.hasNext()) {
                Pair<Integer, Integer> coord = iterator.next();
                if (coord.getKey() == x && coord.getValue() == y) {
                    iterator.remove();
                    return;
                }
            }
        }
    }

    private void createBatteryRemovalUI() {
        Map<String, Object> shipBoardData = getYourShipBoardData();

        if (shipBoardData == null) {
            Label errorLabel = new Label("⚠️ Ship data not available. Please wait for synchronization.");
            errorLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
            errorLabel.setTextFill(Color.ORANGE);
            errorLabel.setStyle("-fx-font-weight: bold;");
            componentsListBox.getChildren().add(errorLabel);
            return;
        }

        // Ora usa battery_map dalla shipboard invece che dal localModel direttamente
        Map<String, Integer> batteryMap = safeCastToStringIntegerMap(shipBoardData.get("battery_map"));

        if (batteryMap == null || batteryMap.isEmpty()) {
            Label noBatteryLabel = new Label("No energy holders with batteries found.");
            noBatteryLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
            noBatteryLabel.setTextFill(Color.LIGHTGRAY);
            componentsListBox.getChildren().add(noBatteryLabel);
            return;
        }

        // Titolo
        Label batteryTitle = new Label("REMOVE BATTERY FROM ENERGY HOLDER");
        batteryTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        batteryTitle.setTextFill(Color.rgb(255, 193, 7)); // Amber color for batteries

        // Crea una lista di componenti per ogni battery holder dalla mappa
        for (Map.Entry<String, Integer> entry : batteryMap.entrySet()) {
            String coordString = entry.getKey(); // "x,y"
            int batteryCount = entry.getValue();

            // Parsa le coordinate dalla stringa
            String[] coords = coordString.split(",");
            int x = Integer.parseInt(coords[0]);
            int y = Integer.parseInt(coords[1]);

            HBox batteryCard = createBatteryHolderCard(x, y, batteryCount);
            componentsListBox.getChildren().add(batteryCard);
        }

        componentsListBox.getChildren().add(0, batteryTitle);
    }

    private HBox createBatteryHolderCard(int x, int y, int batteryCount) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15));
        card.setMinHeight(100);

        // Stile migliorato
        card.setStyle(
                "-fx-background-color: rgba(60, 40, 20, 0.9); " +
                        "-fx-background-radius: 12; " +
                        "-fx-border-color: #FFC107; " +
                        "-fx-border-width: 3; " +
                        "-fx-border-radius: 12;"
        );

        // Icona batteria più prominente
        VBox iconBox = new VBox(8);
        iconBox.setAlignment(Pos.CENTER);

        Rectangle batteryIcon = new Rectangle(55, 55);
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

        // NUOVO: Mostra il numero di batterie
        Label batteryCountLabel = new Label(String.valueOf(batteryCount));
        batteryCountLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 18px;");
        batteryCountLabel.setEffect(new DropShadow(3, Color.WHITE));

        iconBox.getChildren().addAll(batteryIcon, batteryCountLabel);

        // Informazioni del componente migliorate
        VBox infoBox = new VBox(10);

        Label typeLabel = new Label("🔋 ENERGY HOLDER");
        typeLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        typeLabel.setTextFill(Color.WHITE);
        typeLabel.setEffect(new DropShadow(5, Color.ORANGE));

        // Coordinate MOLTO visibili
        Label coordLabel = new Label("📍 COORDINATES: (" + x + ", " + y + ")");
        coordLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        coordLabel.setTextFill(Color.CYAN);
        coordLabel.setEffect(new DropShadow(5, Color.CYAN));

        // Box per le coordinate con sfondo molto visibile
        HBox coordBox = new HBox(coordLabel);
        coordBox.setPadding(new Insets(10, 15, 10, 15));
        coordBox.setStyle(
                "-fx-background-color: rgba(0, 255, 255, 0.3); " +
                        "-fx-background-radius: 10; " +
                        "-fx-border-color: cyan; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 10;"
        );

        // NUOVO: Informazioni sul numero di batterie
        Label batteryInfoLabel = new Label("Available batteries: " + batteryCount);
        batteryInfoLabel.setStyle("-fx-text-fill: yellow; -fx-font-size: 13px; -fx-font-weight: bold;");

        infoBox.getChildren().addAll(typeLabel, coordBox, batteryInfoLabel);

        // Pulsante per rimuovere batteria - più grande e visibile
        Button removeBatteryButton = new Button("🔋➖ REMOVE BATTERY");
        removeBatteryButton.setPrefWidth(180);
        removeBatteryButton.setPrefHeight(50);
        removeBatteryButton.setStyle(
                "-fx-background-color: linear-gradient(#FF9800, #E65100); " +
                        "-fx-background-radius: 12; " +
                        "-fx-border-color: #FFB74D; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 12; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 16px;"
        );

        removeBatteryButton.setOnAction(e -> {
            gameGUI.processCommand("removeBattery", x, y);
            updateComponentsList(); // Aggiorna la lista dopo l'azione
        });

        // Hover effects migliorati per il pulsante
        removeBatteryButton.setOnMouseEntered(e -> {
            removeBatteryButton.setStyle(
                    "-fx-background-color: linear-gradient(#FFB74D, #FF9800); " +
                            "-fx-background-radius: 12; " +
                            "-fx-border-color: #FFD54F; " +
                            "-fx-border-width: 2; " +
                            "-fx-border-radius: 12; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold; " +
                            "-fx-font-size: 16px;"
            );
            removeBatteryButton.setScaleX(1.05);
            removeBatteryButton.setScaleY(1.05);
        });

        removeBatteryButton.setOnMouseExited(e -> {
            removeBatteryButton.setStyle(
                    "-fx-background-color: linear-gradient(#FF9800, #E65100); " +
                            "-fx-background-radius: 12; " +
                            "-fx-border-color: #FFB74D; " +
                            "-fx-border-width: 2; " +
                            "-fx-border-radius: 12; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold; " +
                            "-fx-font-size: 16px;"
            );
            removeBatteryButton.setScaleX(1.0);
            removeBatteryButton.setScaleY(1.0);
        });

        // Spacer per spingere il pulsante a destra
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Assembla la card
        card.getChildren().addAll(iconBox, infoBox, spacer, removeBatteryButton);

        // Effetto ombra migliorato
        DropShadow shadow = new DropShadow(15, Color.ORANGE);
        card.setEffect(shadow);

        // Hover effects per tutta la card
        card.setOnMouseEntered(e -> {
            shadow.setRadius(20);
            shadow.setColor(Color.GOLD);
            card.setEffect(shadow);
            card.setScaleX(1.02);
            card.setScaleY(1.02);
        });

        card.setOnMouseExited(e -> {
            shadow.setRadius(15);
            shadow.setColor(Color.ORANGE);
            card.setEffect(shadow);
            card.setScaleX(1.0);
            card.setScaleY(1.0);
        });

        return card;
    }



    @Override
    public void handleModelUpdate(String key, Object value) {
        if ("your_ship_board".equals(key)) {
            updateShipBoard();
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

    private Map<String, Object> getYourShipBoardData() {
        Map<String, Object> localModel = gameGUI.getLocalModel();

        // Usa la stessa logica della ShipBoardView per recuperare i dati
        Map<String, Object> shipBoardData = (Map<String, Object>) localModel.get("your_ship_board");

        // Verifica se shipBoardData esiste e contiene i campi necessari
        if (shipBoardData == null) {
            System.err.println("Warning: your_ship_board data is missing");
            System.err.println("Available keys in localModel: " + localModel.keySet());
            return null;
        }

        // Per l'ActivatePane, verifichiamo principalmente battery_map
        if (!shipBoardData.containsKey("battery_map")) {
            System.err.println("Warning: battery_map not found in your_ship_board");
            System.err.println("Available keys in shipBoardData: " + shipBoardData.keySet());
            return null;
        }

        return shipBoardData;
    }

    private void showShipBoard() {
        Stage shipBoardStage = new Stage();
        shipBoardStage.initModality(javafx.stage.Modality.NONE); // Non bloccante
        shipBoardStage.setTitle("Your Ship");

        BorderPane shipBoardRoot = new BorderPane();
        shipBoardRoot.setBackground(createSpaceBackground());
        shipBoardRoot.setPadding(new Insets(15));

        Text shipTitle = new Text("YOUR SPACECRAFT");
        shipTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        shipTitle.setFill(Color.LIGHTSKYBLUE);
        shipTitle.setEffect(new DropShadow(5, Color.BLUE));

        HBox shipTitleBox = new HBox(shipTitle);
        shipTitleBox.setAlignment(Pos.CENTER);
        shipTitleBox.setPadding(new Insets(10));

        shipBoardRoot.setTop(shipTitleBox);
        shipBoardRoot.setCenter(shipBoardView);

        Scene shipScene = new Scene(shipBoardRoot, 650, 550);
        shipBoardStage.setScene(shipScene);

        // Aggiorna la ship board prima di mostrarla
        shipBoardView.updateView();

        shipBoardStage.show();
    }

    private Button createStylizedButton(String text, javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        Button button = new Button(text);
        button.setOnAction(action);
        button.setPrefWidth(200);
        button.setPrefHeight(40);

        // Apply styling
        button.setStyle(
                "-fx-background-color: linear-gradient(#1A237E, #0D47A1); " +
                        "-fx-background-radius: 15; " +
                        "-fx-border-color: #5C6BC0; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 15; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold;");

        // Add drop shadow
        DropShadow shadow = new DropShadow(5, Color.rgb(0, 0, 100));
        button.setEffect(shadow);

        // Hover effects
        button.setOnMouseEntered(e -> {
            button.setStyle("-fx-background-color: linear-gradient(#303F9F, #1565C0); " +
                    "-fx-background-radius: 15; " +
                    "-fx-border-color: #7986CB; " +
                    "-fx-border-width: 1; " +
                    "-fx-border-radius: 15; " +
                    "-fx-text-fill: white; " +
                    "-fx-font-weight: bold;");
            shadow.setRadius(8);
            button.setEffect(shadow);
        });

        button.setOnMouseExited(e -> {
            button.setStyle("-fx-background-color: linear-gradient(#1A237E, #0D47A1); " +
                    "-fx-background-radius: 15; " +
                    "-fx-border-color: #5C6BC0; " +
                    "-fx-border-width: 1; " +
                    "-fx-border-radius: 15; " +
                    "-fx-text-fill: white; " +
                    "-fx-font-weight: bold;");
            shadow.setRadius(5);
            button.setEffect(shadow);
        });

        return button;
    }

    private List<int[]> safeCastToIntArrayList(Object obj) {
        if (obj == null) {
            System.err.println("Warning: Object is null, returning empty list");
            return new ArrayList<>();
        }

        if (!(obj instanceof List)) {
            System.err.println("Warning: Expected List for coordinates, found: " + obj.getClass());
            return new ArrayList<>();
        }

        try {
            List<?> list = (List<?>) obj;
            List<int[]> result = new ArrayList<>();

            for (Object item : list) {
                if (item instanceof int[]) {
                    result.add((int[]) item);
                } else if (item instanceof String) {
                    // Prova a parsare stringhe come "1,2" o "[1,2]"
                    try {
                        String str = (String) item;
                        str = str.replace("[", "").replace("]", "").trim();
                        String[] parts = str.split(",");
                        if (parts.length == 2) {
                            int x = Integer.parseInt(parts[0].trim());
                            int y = Integer.parseInt(parts[1].trim());
                            result.add(new int[]{x, y});
                            System.out.println("ActivatePane: Parsed coordinate string: " + item + " -> [" + x + ", " + y + "]");
                        }
                    } catch (NumberFormatException e) {
                        System.err.println("ActivatePane: Cannot parse coordinate string: " + item);
                    }
                } else if (item instanceof List) {
                    // Prova a parsare liste come [1, 2]
                    try {
                        List<?> coordList = (List<?>) item;
                        if (coordList.size() == 2 &&
                                coordList.get(0) instanceof Number &&
                                coordList.get(1) instanceof Number) {
                            int x = ((Number) coordList.get(0)).intValue();
                            int y = ((Number) coordList.get(1)).intValue();
                            result.add(new int[]{x, y});
                            System.out.println("ActivatePane: Parsed coordinate list: " + item + " -> [" + x + ", " + y + "]");
                        }
                    } catch (Exception e) {
                        System.err.println("ActivatePane: Cannot parse coordinate list: " + item);
                    }
                } else {
                    System.err.println("ActivatePane: List item is not int[], found: " +
                            (item != null ? item.getClass() + " = " + item : "null"));
                }
            }

            System.out.println("ActivatePane: Successfully parsed " + result.size() + " coordinates from list");
            return result;

        } catch (Exception e) {
            System.err.println("ActivatePane: Error casting to List<int[]>: " + e.getMessage());
            return new ArrayList<>();
        }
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

}