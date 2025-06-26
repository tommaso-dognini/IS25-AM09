package it.polimi.ingsw.is25am09.Client.GUI.View;

import it.polimi.ingsw.is25am09.Client.GUI.GameGUI;
import it.polimi.ingsw.is25am09.Client.GUI.View.MainGamePane.HasShipBoard;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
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
import javafx.util.Pair;

import java.util.*;

/**
 * The type Assembling pane.
 */
public class AssemblingPane extends GameStatePane implements HasShipBoard {
    // PopUp views manager
    private final GameViewManager viewManager;

    private ProgressIndicator hourglassBar = new ProgressIndicator();
    private final VBox buttonsContainer;
    private final FlowPane contextButtonPane;
    private final BorderPane mainContainer;
    private final List<Node> animatedElements = new ArrayList<>();
    private ParallelTransition animation;

    /**
     * Instantiates a new Assembling pane.
     *
     * @param gameGUI the game gui
     */
    public AssemblingPane(GameGUI gameGUI) {
        super(gameGUI);

        // Creazione del gestore dei PopUp
        viewManager = new GameViewManager(gameGUI);

        // Create main container with space background
        mainContainer = new BorderPane();
        mainContainer.setBackground(createSpaceBackground());

        // Add animated stars and space elements
        Pane spaceElementsPane = new Pane();
        createStarsAndElements(spaceElementsPane);
        mainContainer.getChildren().add(spaceElementsPane);

        // Create game phase title bar
        HBox titleBar = createTitleBar();
        mainContainer.setTop(titleBar);

        // Titolo per i bottoni di azione
        Text actionTitle = new Text("AVAILABLE ACTIONS");
        actionTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        actionTitle.setFill(Color.LIGHTGREEN);
        actionTitle.setEffect(new DropShadow(5, Color.GREEN));

        // Container per il titolo
        HBox actionTitleBox = new HBox();
        actionTitleBox.setAlignment(Pos.CENTER);
        actionTitleBox.setPadding(new Insets(10, 0, 5, 0));
        actionTitleBox.getChildren().add(actionTitle);

        // Context-sensitive button pane
        contextButtonPane = new FlowPane(10, 10);
        contextButtonPane.setPadding(new Insets(15));
        contextButtonPane.setAlignment(Pos.CENTER);
        contextButtonPane.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); " +
                "-fx-background-radius: 10; " +
                "-fx-border-color: #29B6F6; " +
                "-fx-border-width: 1; " +
                "-fx-border-radius: 10;");


        // Create view buttons - Pulsanti per aprire i PopUp
        VBox viewButtons = new VBox(15);
        viewButtons.setAlignment(Pos.CENTER);
        viewButtons.setPadding(new Insets(15));
        viewButtons.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); " +
                "-fx-background-radius: 10; " +
                "-fx-border-color: #FFA000; " +
                "-fx-border-width: 1; " +
                "-fx-border-radius: 10;");

        Button openAssemblingBoardButton = createViewButton("Open Components Depot", e -> openAssemblingBoard());
        Button openShipBoardButton = createViewButton("Open Your Shipboard", e -> openShipBoard());
        Button openBookedComponentsButton = createViewButton("Open Booked Components", e -> openBookedComponents());
        Button openHandledComponentButton = createViewButton("Open Handled Component", e -> openHandledComponent());
        Button openAllViewsButton = createViewButton("Open All Views", e -> openAllViews());
        Button skipAssemblingButton = createViewButton("Skip Assembling Phase", e -> {
            gameGUI.processCommand("skipAssembling");
            viewManager.showView("shipBoard");
        });

        // Add descriptive text for each view
        Text assemblingBoardText = createDescriptionText("View and pick components from the common depot");
        Text shipBoardText = createDescriptionText("Manage components on your ship under construction");
        Text bookedComponentsText = createDescriptionText("Access your reserved components for later use");
        Text handledComponentText = createDescriptionText("Interact with the component in your hand");
        Text openAllText = createDescriptionText("Open all views in separate windows for a better overview");
        Text skipAssemblingText = createDescriptionText("Skip the assembling phase and proceed to the next step");

        viewButtons.getChildren().addAll(
                openAssemblingBoardButton, assemblingBoardText,
                openShipBoardButton, shipBoardText,
                openBookedComponentsButton, bookedComponentsText,
                openHandledComponentButton, handledComponentText,
                new Separator(),
                openAllViewsButton, openAllText,
                new Separator(),
                skipAssemblingButton, skipAssemblingText
        );

        // Main buttons container
        buttonsContainer = new VBox(20);
        buttonsContainer.setAlignment(Pos.CENTER);
        buttonsContainer.setPadding(new Insets(20));

        // IMPORTANTE: Aggiungere i componenti al buttonsContainer
        buttonsContainer.getChildren().addAll(
                viewButtons,
                new Separator(),
                new Separator(),
                actionTitleBox,
                contextButtonPane
        );

        // Add styled container to the center
        ScrollPane scrollPane = new ScrollPane(buttonsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; " +
                "-fx-background-color: transparent; " +
                "-fx-padding: 0;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        mainContainer.setCenter(scrollPane);

        // Set main container as the center of this BorderPane
        setCenter(mainContainer);

        // Start animations
        startAnimations();

        // Update buttons based on initial state
        updateContextButtons();
    }

    private Text createDescriptionText(String text) {
        Text descriptionText = new Text(text);
        descriptionText.setFont(Font.font("System", FontWeight.NORMAL, 12));
        descriptionText.setFill(Color.LIGHTGREY);
        descriptionText.setWrappingWidth(300);
        return descriptionText;
    }

    private Button createViewButton(String text, javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        Button button = new Button(text);
        button.setOnAction(action);
        button.setPrefWidth(300);
        button.setPrefHeight(40);

        // Apply styling
        button.setStyle("-fx-background-color: linear-gradient(#1A237E, #0D47A1); " +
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

        Text title = new Text("SHIP ASSEMBLING PHASE");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setFill(Color.YELLOW);
        title.setStroke(Color.ORANGE);
        title.setStrokeWidth(1.5);
        title.setEffect(new DropShadow(10, Color.rgb(255, 150, 0)));

        titleBar.getChildren().add(title);
        return titleBar;
    }

    // Metodi per aprire i popup
    private void openAssemblingBoard() {
        viewManager.showView("assemblingBoard");
    }

    /**
     * Open ship board.
     */
    public void openShipBoard() {
        viewManager.showView("shipBoard");
    }

    /**
     * Gets view manager.
     *
     * @return the view manager
     */
    public GameViewManager getViewManager() {
        return viewManager;
    }

    @Override
    public void updateAllPopupViews() {
        // Use the viewManager to update all views
        viewManager.updateAllViews();
    }

    private void openBookedComponents() {
        viewManager.showView("bookedComponents");
    }

    private void openHandledComponent() {
        viewManager.showView("handledComponent");
    }

    private void openAllViews() {
        viewManager.showView("assemblingBoard");
        viewManager.showView("shipBoard");
        if ((Integer) this.gameGUI.getLocalModel().get("game_level") == 2)
        {
            viewManager.showView("bookedComponents");
        }
        viewManager.showView("handledComponent");
    }

    @Override
    public void updateState() {
        updateAssemblingBoard();
        updateShipBoard();
        updateBookedComponents();
        updateHandledComponent();
        updateContextButtons();
        updateHourglassPosition();
    }

    @Override
    public void updateAssemblingBoard() {
        // La view verrà aggiornata solo quando il popup viene mostrato
    }

    @Override
    public void updateHourglassPosition() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        int position = (int) localModel.getOrDefault("hourglass_position", 0);
        // Assuming hourglass position is 0-8 (or whatever your game uses)
        int maxPosition = 2;
        double progress = (double) position / maxPosition;

        hourglassBar.setProgress(progress);
    }

    @Override
    public void updateShipBoard() {
        // La view verrà aggiornata solo quando il popup viene mostrato
    }

    @Override
    public void updateBookedComponents() {
        // La view verrà aggiornata solo quando il popup viene mostrato
    }

    @Override
    public void updateHandledComponent() {
        // La view verrà aggiornata solo quando il popup viene mostrato
    }



    private void updateContextButtons() {
        // Clear existing buttons
        contextButtonPane.getChildren().clear();

        // Check if player has component in hand
        boolean hasComponentInHand = hasComponentInHand();

        // AGGIUNGI: Check game level
        Map<String, Object> localModel = gameGUI.getLocalModel();
        int gameLevel = (Integer) localModel.getOrDefault("game_level", 2);
        boolean isLearningFlight = (gameLevel == 1);

        // Always available buttons
        Button pickComponentButton = createActionButton("Pick Component", e -> onPickComponent(),
                "Pick an unflipped component from the assembling board");
        Button pickFlippedButton = createActionButton("Pick Flipped", e -> onPickFlippedComponent(),
                "Pick a flipped component from the assembling board at specific coordinates");
        Button finishButton = createActionButton("Finish Assembling", e -> onFinishAssembling(),
                "Finish the assembling phase");

        // Add always available buttons
        contextButtonPane.getChildren().addAll(pickComponentButton, pickFlippedButton, finishButton);

        // MODIFICA: moveHourglass solo se NON è volo di prova
        if (!isLearningFlight) {
            Button moveHourglassButton = createActionButton("Move Hourglass", e -> onMoveHourglass(),
                    "Move the hourglass forward");
            contextButtonPane.getChildren().add(moveHourglassButton);
        }

        // Buttons available when component is in hand
        if (hasComponentInHand) {
            Button placeButton = createActionButton("Place Component", e -> onPlaceComponent(),
                    "Place the currently handled component on your ship");
            Button rotateButton = createActionButton("Rotate", e -> onRotateComponent(),
                    "Rotate the currently handled component once");
            Button rotateNTimesButton = createActionButton("Rotate N Times", e -> onRotateComponentNTimes(),
                    "Rotate the currently handled component multiple times");
            Button throwButton = createActionButton("Throw", e -> onThrowComponent(),
                    "Discard the currently handled component");

            contextButtonPane.getChildren().addAll(placeButton, rotateButton, rotateNTimesButton, throwButton);

            // MODIFICA: bookButton solo se NON è volo di prova
            if (!isLearningFlight) {
                Button bookButton = createActionButton("Book Component", e -> onBookComponent(),
                        "Book the currently handled component for later use");
                contextButtonPane.getChildren().add(bookButton);
            }
        } else {
            // Buttons available when no component is in hand
            Button pickFromShipButton = createActionButton("Pick From Ship", e -> onPickFromShip(),
                    "Pick a component from your ship board");
            Button rotateShipButton = createActionButton("Rotate Ship Comp", e -> onRotateShipBoardComponent(),
                    "Rotate a component on your ship board once");
            Button rotateShipNButton = createActionButton("Rotate Ship N Times", e -> onRotateShipBoardComponentNTimes(),
                    "Rotate a component on your ship board multiple times");
            Button throwCoordsButton = createActionButton("Throw At Coords", e -> onThrowComponentInCoordinates(),
                    "Throw a component at specific coordinates");

            contextButtonPane.getChildren().addAll(pickFromShipButton, rotateShipButton, rotateShipNButton, throwCoordsButton);

            // MODIFICA: pickBookedButton e checkPileButton solo se NON è volo di prova
            if (!isLearningFlight) {
                Button pickBookedButton = createActionButton("Pick Booked", e -> onPickBooked(),
                        "Pick a component from your booked components");
                Button checkPileButton = createActionButton("Check Card Pile", e -> onCheckCardPile(),
                        "Check the remaining card pile");
                contextButtonPane.getChildren().addAll(pickBookedButton, checkPileButton);
            }
        }
    }

    private Button createActionButton(String text, javafx.event.EventHandler<javafx.event.ActionEvent> action, String tooltipText) {
        Button button = new Button(text);
        button.setOnAction(action);
        button.setPrefWidth(150);
        button.setPrefHeight(40);

        // Apply styling
        button.setStyle("-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                "-fx-background-radius: 15; " +
                "-fx-border-color: #81C784; " +
                "-fx-border-width: 1; " +
                "-fx-border-radius: 15; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold;");

        // Add drop shadow
        DropShadow shadow = new DropShadow(5, Color.rgb(0, 100, 0));
        button.setEffect(shadow);

        // Add tooltip
        button.setTooltip(new Tooltip(tooltipText));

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

    private boolean hasComponentInHand() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        Map<String, Object> component = (Map<String, Object>) localModel.get("your_handled_component");
        // Check if "handling_component" exists and is not null in the model
        return component != null && !component.isEmpty();
    }

    // Action handlers
    private void onPickComponent() {
        gameGUI.processCommand("pickComponent");
        viewManager.showView("handledComponent");
    }

    private void onPlaceComponent() {
        Dialog<Pair<Integer, Integer>> dialog = createCoordinateDialog("Place Component",
                "Enter coordinates to place the component", "Place");

        Optional<Pair<Integer, Integer>> result = dialog.showAndWait();

        result.ifPresent(pair -> {
            gameGUI.processCommand("placeComponent", pair.getKey(), pair.getValue());
            // After processing the command, open the ship board view to see the result
            viewManager.showView("shipBoard");
        });
    }

    private void onRotateComponent() {
        gameGUI.processCommand("rotateHandlingComponent");
        // After rotating, update and show the handled component view
        viewManager.showView("handledComponent");
    }

    private void onThrowComponent() {
        gameGUI.processCommand("throwComponent");
    }

    private void onBookComponent() {
        gameGUI.processCommand("setBookedComponent");
        // After booking, show the booked components view
        viewManager.showView("bookedComponents");
    }

    private void onPickBooked() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Pick Booked Component");
        dialog.setHeaderText("Enter the index of the booked component to pick");
        dialog.setContentText("Index:");

        // Apply styling to match the theme
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #1a2746; -fx-text-fill: white;");
        dialogPane.getStyleClass().add("custom-dialog");

        Optional<String> result = dialog.showAndWait();

        result.ifPresent(index -> {
            try {
                int i = Integer.parseInt(index);
                gameGUI.processCommand("pickComponentFromBookedComponents", i);
                // After picking, show the handled component view
                viewManager.showView("handledComponent");
            } catch (NumberFormatException e) {
                gameGUI.showError("Please enter a valid number");
            }
        });
    }

    private void onPickFromShip() {
        Dialog<Pair<Integer, Integer>> dialog = createCoordinateDialog("Pick From Ship",
                "Enter coordinates on your ship to pick from", "Pick");

        Optional<Pair<Integer, Integer>> result = dialog.showAndWait();

        result.ifPresent(pair -> {
            gameGUI.processCommand("pickComponentFromShipBoard", pair.getKey(), pair.getValue());
            // After picking, show both the ship board and handled component views
            viewManager.showView("shipBoard");
            viewManager.showView("handledComponent");
        });
    }

    private void onMoveHourglass() {
        gameGUI.processCommand("moveHourGlass");
    }

    private void onFinishAssembling() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Finish Assembling");
        dialog.setHeaderText("Enter your desired position (1-4)");
        dialog.setContentText("Position:");

        // Apply styling to match the theme
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #1a2746; -fx-text-fill: white;");
        dialogPane.getStyleClass().add("custom-dialog");

        Optional<String> result = dialog.showAndWait();

        result.ifPresent(position -> {
            try {
                int pos = Integer.parseInt(position);
                gameGUI.processCommand("finishAssembling", pos);
            } catch (NumberFormatException e) {
                gameGUI.showError("Please enter a valid number");
            }
        });
    }

    private void onPickFlippedComponent() {
        Dialog<Pair<Integer, Integer>> dialog = createCoordinateDialog("Pick Flipped Component",
                "Enter coordinates to pick a flipped component", "Pick");

        Optional<Pair<Integer, Integer>> result = dialog.showAndWait();

        result.ifPresent(pair -> {
            gameGUI.processCommand("pickFlippedComponent", pair.getKey(), pair.getValue());
            // After picking, show the handled component view
            viewManager.showView("handledComponent");
        });
    }

    private void onRotateComponentNTimes() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Rotate Component N Times");
        dialog.setHeaderText("Enter the number of rotations (clockwise)");
        dialog.setContentText("Number of rotations:");

        // Apply styling to match the theme
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #1a2746; -fx-text-fill: white;");
        dialogPane.getStyleClass().add("custom-dialog");

        Optional<String> result = dialog.showAndWait();

        result.ifPresent(n -> {
            try {
                int rotations = Integer.parseInt(n);
                gameGUI.processCommand("rotateHandlingComponentNTimes", rotations);
                // After rotating, show the handled component view
                viewManager.showView("handledComponent");
            } catch (NumberFormatException e) {
                gameGUI.showError("Please enter a valid number");
            }
        });
    }

    private void onThrowComponentInCoordinates() {
        Dialog<Pair<Integer, Integer>> dialog = createCoordinateDialog("Throw Component at Coordinates",
                "Enter coordinates where to throw the component", "Throw");

        Optional<Pair<Integer, Integer>> result = dialog.showAndWait();

        result.ifPresent(pair -> {
            gameGUI.processCommand("throwComponentInCoordinates", pair.getKey(), pair.getValue());
            // After throwing, update the assembling board view
            viewManager.showView("assemblingBoard");
        });
    }

    private void onRotateShipBoardComponent() {
        Dialog<Pair<Integer, Integer>> dialog = createCoordinateDialog("Rotate Ship Board Component",
                "Enter coordinates of the component to rotate (clockwise)", "Rotate");

        Optional<Pair<Integer, Integer>> result = dialog.showAndWait();

        result.ifPresent(pair -> {
            // Passa true per la rotazione in senso orario
            gameGUI.processCommand("rotateShipBoardComponent", pair.getKey(), pair.getValue(), true);
            // After rotating, show the ship board view
            viewManager.showView("shipBoard");
        });
    }

    private void onRotateShipBoardComponentNTimes() {
        Dialog<Triple<Integer, Integer, Integer>> dialog = new Dialog<>();
        dialog.setTitle("Rotate Ship Board Component N Times");
        dialog.setHeaderText("Enter coordinates and number of rotations (clockwise)");

        ButtonType rotateButtonType = new ButtonType("Rotate", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(rotateButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        grid.setStyle("-fx-background-color: #1a2746;");

        TextField xField = new TextField();
        xField.setPromptText("X");
        TextField yField = new TextField();
        yField.setPromptText("Y");
        TextField nField = new TextField();
        nField.setPromptText("Number of rotations");

        // Style the text fields
        String textFieldStyle = "-fx-background-color: #2a3756; -fx-text-fill: white; -fx-prompt-text-fill: lightgray;";
        xField.setStyle(textFieldStyle);
        yField.setStyle(textFieldStyle);
        nField.setStyle(textFieldStyle);

        // Style the labels
        Label xLabel = new Label("X:");
        Label yLabel = new Label("Y:");
        Label nLabel = new Label("Rotations:");
        String labelStyle = "-fx-text-fill: white;";
        xLabel.setStyle(labelStyle);
        yLabel.setStyle(labelStyle);
        nLabel.setStyle(labelStyle);

        grid.add(xLabel, 0, 0);
        grid.add(xField, 1, 0);
        grid.add(yLabel, 0, 1);
        grid.add(yField, 1, 1);
        grid.add(nLabel, 0, 2);
        grid.add(nField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        // Apply styling to the dialog pane
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #1a2746;");
        dialogPane.getStyleClass().add("custom-dialog");

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == rotateButtonType) {
                try {
                    int x = Integer.parseInt(xField.getText());
                    int y = Integer.parseInt(yField.getText());
                    int n = Integer.parseInt(nField.getText());
                    return new Triple<>(x, y, n);
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        });

        Optional<Triple<Integer, Integer, Integer>> result = dialog.showAndWait();

        result.ifPresent(triple -> {
            // Passa true per la rotazione in senso orario
            gameGUI.processCommand("rotateShipBoardComponentNTimes",
                    triple.getFirst(), triple.getSecond(), triple.getThird(), true);
            // After rotating, show the ship board view
            viewManager.showView("shipBoard");
        });
    }

    private void onCheckCardPile() {
        TextInputDialog dialog = new TextInputDialog("2");
        dialog.setTitle("Check Card Pile");
        dialog.setHeaderText("Enter the index of the card pile to check (2-4)");
        dialog.setContentText("Index:");

        // Apply styling to match the theme
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #1a2746; -fx-text-fill: white;");
        dialogPane.getStyleClass().add("custom-dialog");

        Optional<String> result = dialog.showAndWait();

        result.ifPresent(index -> {
            try {
                int cardIndex = Integer.parseInt(index);
                // Verifica che l'indice sia nell'intervallo corretto (2-4)
                if (cardIndex < 2 || cardIndex > 4) {
                    gameGUI.showError("Index should be between 2 and 4");
                    return;
                }

                // Invia il comando per controllare il mazzo
                gameGUI.processCommand("checkCardPile", cardIndex);

                // Il popup verrà mostrato dal GameGUI quando riceverà la risposta
            } catch (NumberFormatException e) {
                gameGUI.showError("Please enter a valid number");
            }
        });
    }

    private Dialog<Pair<Integer, Integer>> createCoordinateDialog(String title, String headerText, String actionButtonText) {
        Dialog<Pair<Integer, Integer>> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(headerText);

        ButtonType actionButtonType = new ButtonType(actionButtonText, ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(actionButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        grid.setStyle("-fx-background-color: #1a2746;");

        TextField xField = new TextField();
        xField.setPromptText("X");
        TextField yField = new TextField();
        yField.setPromptText("Y");

        // Style the text fields
        String textFieldStyle = "-fx-background-color: #2a3756; -fx-text-fill: white; -fx-prompt-text-fill: lightgray;";
        xField.setStyle(textFieldStyle);
        yField.setStyle(textFieldStyle);

        // Style the labels
        Label xLabel = new Label("X:");
        Label yLabel = new Label("Y:");
        String labelStyle = "-fx-text-fill: white;";
        xLabel.setStyle(labelStyle);
        yLabel.setStyle(labelStyle);

        grid.add(xLabel, 0, 0);
        grid.add(xField, 1, 0);
        grid.add(yLabel, 0, 1);
        grid.add(yField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        // Apply styling to the dialog pane
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #1a2746;");
        dialogPane.getStyleClass().add("custom-dialog");

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == actionButtonType) {
                try {
                    int x = Integer.parseInt(xField.getText());
                    int y = Integer.parseInt(yField.getText());
                    return new Pair<>(x, y);
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        });

        return dialog;
    }

    /**
     * Cleanup.
     */
    public void cleanup() {
        if (animation != null) {
            animation.stop();
        }

        // Chiudi tutti i popup quando si cambia schermata
        viewManager.closeAllViews();
    }

    // Helper class for three parameters
    private static class Triple<A, B, C> {
        private final A first;
        private final B second;
        private final C third;

        /**
         * Instantiates a new Triple.
         *
         * @param first  the first
         * @param second the second
         * @param third  the third
         */
        public Triple(A first, B second, C third) {
            this.first = first;
            this.second = second;
            this.third = third;
        }

        /**
         * Gets first.
         *
         * @return the first
         */
        public A getFirst() {
            return first;
        }

        /**
         * Gets second.
         *
         * @return the second
         */
        public B getSecond() {
            return second;
        }

        /**
         * Gets third.
         *
         * @return the third
         */
        public C getThird() {
            return third;
        }
    }

    private List<Map<String, Object>> parseCardInfoMessage(String message) {
        List<Map<String, Object>> cards = new ArrayList<>();

        // Trova il primo segno di utilizzo della carta
        int startIndex = message.indexOf("Card 1:");
        if (startIndex == -1) return cards; // Non ci sono carte

        // Estrai la parte del messaggio che contiene le carte
        String cardsData = message.substring(startIndex);

        // Dividi per ogni carta
        String[] cardTexts = cardsData.split("Card \\d+:");

        // Il primo elemento è vuoto, quindi iniziamo dal secondo
        for (int i = 1; i < cardTexts.length; i++) {
            String cardText = cardTexts[i].trim();
            Map<String, Object> cardInfo = new HashMap<>();

            // Analizza le righe della carta
            String[] lines = cardText.split("\n");
            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty() || line.equals("-------------------")) continue;

                // Estrai la chiave e il valore (formato "Chiave: Valore")
                int separatorIndex = line.indexOf(":");
                if (separatorIndex > 0) {
                    String key = line.substring(0, separatorIndex).trim().toLowerCase().replace(" ", "_");
                    String value = line.substring(separatorIndex + 1).trim();

                    // Gestisci casi speciali come le mappe
                    if (value.startsWith("{") && value.endsWith("}")) {
                        Map<String, Integer> rewardMap = new HashMap<>();
                        String mapContent = value.substring(1, value.length() - 1);
                        String[] entries = mapContent.split(", ");
                        for (String entry : entries) {
                            String[] keyValue = entry.split("=");
                            if (keyValue.length == 2) {
                                rewardMap.put(keyValue[0], Integer.parseInt(keyValue[1]));
                            }
                        }
                        cardInfo.put(key, rewardMap);
                    } else {
                        // Per gli altri valori, gestisci numeri e booleani
                        if (value.matches("\\d+")) {
                            cardInfo.put(key, Integer.parseInt(value));
                        } else if (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false")) {
                            cardInfo.put(key, Boolean.parseBoolean(value));
                        } else {
                            cardInfo.put(key, value);
                        }
                    }
                }
            }

            if (cardText.contains("/images")) {
                int urlStart = cardText.indexOf("/images");
                int urlEnd = cardText.indexOf(".jpg", urlStart) + 4;
                if (urlEnd > urlStart) {
                    String imageUrl = cardText.substring(urlStart, urlEnd);
                    cardInfo.put("imageUrl", imageUrl);
                }
            }

            cards.add(cardInfo);
        }

        return cards;
    }

    private void showCardInfoPopup(List<Map<String, Object>> cards, String title) {
        CardInfoPopUp popup = new CardInfoPopUp(gameGUI, title);
        popup.clearCards();

        // Aggiungi ogni carta al popup
        for (Map<String, Object> card : cards) {
            popup.addCard(card);
        }

        popup.show();
    }

    @Override
    public void updateVisibilityForGameLevel(int gameLevel) {
        boolean isLearningFlight = (gameLevel == 1);

        // Nascondi il bottone "Open Booked Components" per volo di prova
        hideBookedComponentsViewButton(isLearningFlight);

        // Aggiorna i bottoni contestuali
        updateContextButtons();
    }

    private void hideBookedComponentsViewButton(boolean isLearningFlight) {
        // Trova il bottone "Open Booked Components" nel viewButtons container
        for (Node node : buttonsContainer.getChildren()) {
            if (node instanceof VBox) {
                VBox vbox = (VBox) node;
                for (Node child : vbox.getChildren()) {
                    if (child instanceof Button) {
                        Button button = (Button) child;
                        if (button.getText().equals("Open Booked Components")) {
                            button.setVisible(!isLearningFlight);
                            button.setManaged(!isLearningFlight);
                            // Nascondi anche il testo descrittivo successivo
                            int index = vbox.getChildren().indexOf(button);
                            if (index + 1 < vbox.getChildren().size()) {
                                Node nextNode = vbox.getChildren().get(index + 1);
                                if (nextNode instanceof Text) {
                                    nextNode.setVisible(!isLearningFlight);
                                    nextNode.setManaged(!isLearningFlight);
                                }
                            }
                            break;
                        }
                    }
                }
            }
        }
    }


    @Override
    public void showCardInfoForPile(int pileNumber, String message) {
        List<Map<String, Object>> cards = parseCardInfoMessage(message);
        showCardInfoPopup(cards, "Card Pile " + pileNumber);
    }
}