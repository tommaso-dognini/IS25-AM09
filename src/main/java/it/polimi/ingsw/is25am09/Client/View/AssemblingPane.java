package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.View.MainGamePane.HasShipBoard;
import it.polimi.ingsw.is25am09.Client.View.Components.AssemblingBoardView;
import it.polimi.ingsw.is25am09.Client.View.Components.BookedComponentsView;
import it.polimi.ingsw.is25am09.Client.View.Components.HandledComponentView;
import it.polimi.ingsw.is25am09.Client.View.Components.ShipBoardView;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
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
import javafx.util.Duration;
import javafx.util.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

public class AssemblingPane extends GameStatePane implements HasShipBoard {
    private final AssemblingBoardView assemblingBoardView;
    private final ShipBoardView shipBoardView;
    private final BookedComponentsView bookedComponentsView;
    private final HandledComponentView handledComponentView;
    private final ProgressBar hourglassBar;
    private final BorderPane mainContainer;
    private final VBox controlsPanel;
    private final List<Node> animatedElements = new ArrayList<>();
    private ParallelTransition animation;

// In your constructor, remove any calls to addCustomStyles() if present
// Make sure this method or any similar stylesheet loading is not being called

    public AssemblingPane(GameGUI gameGUI) {
        super(gameGUI);

        // Initial responsive dimensions with clear minimum constraints
        setPrefSize(1200, 850);  // Increased from 1000x700 to 1200x850
        setMinSize(900, 700);    // Increased from 800x600 to 900x700

        // Create the main container with space background
        mainContainer = new BorderPane();
        mainContainer.setBackground(createSpaceBackground());

        // Minimum constraints to prevent collapse
        mainContainer.setMinSize(900, 700);  // Increased from 800x600 to 900x700
        mainContainer.setPrefSize(1200, 850);  // Increased from 1000x700 to 1200x850

        // Panel for space elements
        Pane spaceElementsPane = new Pane();
        spaceElementsPane.setMinSize(900, 700);  // Increased from 800x600 to 900x700

        // Add stars with limited movement
        createStarsAndElements(spaceElementsPane);
        mainContainer.getChildren().add(spaceElementsPane);

        // Create the main views
        assemblingBoardView = new AssemblingBoardView(gameGUI);
        shipBoardView = new ShipBoardView(gameGUI);
        bookedComponentsView = new BookedComponentsView(gameGUI);
        handledComponentView = new HandledComponentView(gameGUI);

        // Set minimum sizes for views - INCREASED
        assemblingBoardView.setMinSize(500, 250);  // Increased from 400x200 to 500x250
        shipBoardView.setMinSize(400, 200);        // Increased from 300x150 to 400x200
        bookedComponentsView.setMinSize(200, 200); // Increased from 150x150 to 200x200
        handledComponentView.setMinSize(220, 200); // Increased from 180x150 to 220x200

        // Apply style to views
        styleViews();

        // Create the hourglass progress bar
        hourglassBar = createStyledHourglassBar();

        // Create the controls panel
        controlsPanel = createControlsPanel();
        controlsPanel.setMinSize(220, 180);  // Increased from 180x150 to 220x180

        // Arrange components
        layoutComponents();

        // Start animations
        startAnimations();

        // Set the main container
        setCenter(mainContainer);

        // Monitor dimensions but don't modify them directly
        mainContainer.widthProperty().addListener((obs, oldVal, newVal) -> {
            updateComponentSizes();
        });

        mainContainer.heightProperty().addListener((obs, oldVal, newVal) -> {
            updateComponentSizes();
        });

        // DO NOT add any custom stylesheets here
        fixComponentSpacing();

        // Add a listener to update component spacing when components update
        assemblingBoardView.layoutBoundsProperty().addListener((obs, old, newBounds) -> fixComponentSpacing());
        shipBoardView.layoutBoundsProperty().addListener((obs, old, newBounds) -> fixComponentSpacing());
        bookedComponentsView.layoutBoundsProperty().addListener((obs, old, newBounds) -> fixComponentSpacing());
        handledComponentView.layoutBoundsProperty().addListener((obs, old, newBounds) -> fixComponentSpacing());
    }

    // Add this method to the class
    private void addCustomStyles() {
        // Add a custom stylesheet to prevent component overlapping
        String customCss =
                ".split-pane > .split-pane-divider {\n" +
                        "    -fx-padding: 0 4 0 4;\n" +  // Increase divider thickness
                        "    -fx-background-color: rgba(60, 120, 160, 0.5);\n" +
                        "}\n" +
                        ".split-pane {\n" +
                        "    -fx-background-insets: 0, 0;\n" +
                        "    -fx-padding: 5;\n" +  // Add padding around the split pane
                        "}\n";

        getStylesheets().add(customCss);
    }

    /**
     * Aggiorna le dimensioni dei componenti in base al ridimensionamento del contenitore principale.
     * Questo metodo mantiene proporzioni corrette e limita il movimento delle animazioni.
     */
    private void updateComponentSizes() {
        // Ottieni le dimensioni attuali del contenitore
        double containerWidth = mainContainer.getWidth();
        double containerHeight = mainContainer.getHeight();

        if (containerWidth <= 0 || containerHeight <= 0) {
            return; // Evita calcoli su dimensioni non valide
        }

        // Aggiorna i limiti di movimento per le animazioni
        // Calcola la nuova ampiezza massima di movimento in base alle dimensioni del contenitore
        double newMaxMovement = Math.min(containerWidth, containerHeight) * 0.05;

        // Aggiorna le animazioni per limitarle al nuovo spazio
        if (animation != null) {
            animation.stop();
            animation.getChildren().clear();

            Random random = new Random();

            for (Node element : animatedElements) {
                // Verifica se l'elemento è ancora all'interno dei bordi visibili
                double elementX = 0;
                double elementY = 0;
                double elementWidth = 0;
                double elementHeight = 0;

                if (element instanceof Circle) {
                    Circle circle = (Circle) element;
                    elementX = circle.getCenterX();
                    elementY = circle.getCenterY();
                    elementWidth = circle.getRadius() * 2;
                    elementHeight = circle.getRadius() * 2;
                } else if (element instanceof Rectangle) {
                    Rectangle rect = (Rectangle) element;
                    elementX = rect.getX();
                    elementY = rect.getY();
                    elementWidth = rect.getWidth();
                    elementHeight = rect.getHeight();
                }

                // Verifica che l'elemento sia nel campo visibile
                if (elementX < 0 || elementY < 0 ||
                        elementX > containerWidth || elementY > containerHeight) {
                    // Riposiziona l'elemento all'interno del contenitore
                    if (element instanceof Circle) {
                        Circle circle = (Circle) element;
                        circle.setCenterX(random.nextDouble() * (containerWidth - 20) + 10);
                        circle.setCenterY(random.nextDouble() * (containerHeight - 20) + 10);
                    } else if (element instanceof Rectangle) {
                        Rectangle rect = (Rectangle) element;
                        rect.setX(random.nextDouble() * (containerWidth - rect.getWidth() - 20) + 10);
                        rect.setY(random.nextDouble() * (containerHeight - rect.getHeight() - 20) + 10);
                    }
                }

                // Crea nuove animazioni con limiti appropriati
                TranslateTransition translate = new TranslateTransition(
                        Duration.seconds(random.nextDouble() * 15 + 10),
                        element
                );

                // Limita i movimenti in base alle nuove dimensioni
                translate.setByX(random.nextDouble() * newMaxMovement - newMaxMovement/2);
                translate.setByY(random.nextDouble() * newMaxMovement - newMaxMovement/2);
                translate.setCycleCount(TranslateTransition.INDEFINITE);
                translate.setAutoReverse(true);

                // Aggiungi altre animazioni come rotazione e dissolvenza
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

            animation.play();
        }

        // Trova SplitPane nel layout ma non forzare il ridimensionamento
        // Questo garantisce che i divisori mantengano le proporzioni corrette
        SplitPane rootSplitPane = null;
        SplitPane mainSplitPane = null;
        SplitPane bottomSplitPane = null;

        // Cerca nei figli del contenitore principale
        for (Node node : mainContainer.getChildren()) {
            if (node instanceof StackPane) {
                StackPane stackPane = (StackPane) node;
                for (Node innerNode : stackPane.getChildren()) {
                    if (innerNode instanceof BorderPane) {
                        BorderPane borderPane = (BorderPane) innerNode;
                        Node centerNode = borderPane.getCenter();
                        if (centerNode instanceof SplitPane) {
                            rootSplitPane = (SplitPane) centerNode;
                            break;
                        }
                    }
                }
            }
        }

        // Aggiorna le posizioni dei divisori solo se necessario
        // Questo non forza un nuovo layout ma mantiene proporzioni corrette
        if (rootSplitPane != null && rootSplitPane.getItems().size() > 0) {
            // Non modificare direttamente le posizioni dei divisori qui
            // Questo potrebbe causare conflitti con il ridimensionamento manuale

            // Trova i SplitPane annidati
            Node firstItem = rootSplitPane.getItems().get(0);
            if (firstItem instanceof SplitPane) {
                mainSplitPane = (SplitPane) firstItem;

                if (mainSplitPane.getItems().size() > 1) {
                    Node secondItem = mainSplitPane.getItems().get(1);
                    if (secondItem instanceof SplitPane) {
                        bottomSplitPane = (SplitPane) secondItem;
                    }
                }
            }
        }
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

        // Limita l'ampiezza delle animazioni per prevenire l'espansione
        double maxMovement = 40;

        // Create animations for each element
        for (Node element : animatedElements) {
            // Create a floating motion
            TranslateTransition translate = new TranslateTransition(
                    Duration.seconds(random.nextDouble() * 15 + 10),
                    element
            );

            // Limita i movimenti per evitare espansione infinita
            translate.setByX(random.nextDouble() * maxMovement - maxMovement/2);
            translate.setByY(random.nextDouble() * maxMovement - maxMovement/2);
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

    // First, let's update the styleViews() method to include margins for each view
    private void styleViews() {
        // Apply space-themed styles to main views with increased padding
        assemblingBoardView.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.6);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: #29B6F6;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 15;" +
                        "-fx-padding: 20;" +  // Increased padding
                        "-fx-spacing: 15;"    // Add spacing between internal components
        );

        shipBoardView.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.6);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: #7B1FA2;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 15;" +
                        "-fx-padding: 20;" +   // Increased padding
                        "-fx-spacing: 15;"     // Add spacing between internal components
        );

        bookedComponentsView.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.6);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: #FFA000;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 15;" +
                        "-fx-padding: 20;" +   // Increased padding
                        "-fx-spacing: 15;"     // Add spacing between internal components
        );

        handledComponentView.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.6);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: #43A047;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 15;" +
                        "-fx-padding: 20;" +   // Increased padding
                        "-fx-spacing: 15;"     // Add spacing between internal components
        );

        // Add drop shadows
        DropShadow assemblingBoardShadow = new DropShadow(10, Color.DEEPSKYBLUE);
        DropShadow shipBoardShadow = new DropShadow(10, Color.PURPLE);
        DropShadow bookedCompShadow = new DropShadow(10, Color.ORANGE);
        DropShadow handledCompShadow = new DropShadow(10, Color.GREEN);

        assemblingBoardView.setEffect(assemblingBoardShadow);
        shipBoardView.setEffect(shipBoardShadow);
        bookedComponentsView.setEffect(bookedCompShadow);
        handledComponentView.setEffect(handledCompShadow);
    }

    private ProgressBar createStyledHourglassBar() {
        ProgressBar bar = new ProgressBar(0);
        bar.setPrefWidth(Double.MAX_VALUE);

        // Usa colori solidi invece di gradients per evitare conflitti
        bar.setStyle(
                "-fx-accent: #FFA000;" +
                        "-fx-control-inner-background: rgba(20, 30, 60, 0.6);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;"
        );

        return bar;
    }

    // Modifica il metodo createStyledButton
    private Button createStyledButton(String text, String color) {
        Button button = new Button(text);

        // Corretta sintassi per i gradienti
        button.setStyle(
                "-fx-background-color: linear-gradient(" + color + ", derive(" + color + ", -20%));" +
                        "-fx-background-radius: 20;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: derive(" + color + ", 20%);" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 20;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 8 15 8 15;"
        );

        // Aggiungi shadow effect
        DropShadow shadow = new DropShadow(5, Color.rgb(0, 0, 0, 0.7));
        button.setEffect(shadow);

        // Correggi anche l'effetto hover
        button.setOnMouseEntered(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(derive(" + color + ", 20%), " + color + ");" +
                            "-fx-background-radius: 20;" +
                            "-fx-text-fill: white;" +
                            "-fx-border-color: white;" +
                            "-fx-border-width: 1;" +
                            "-fx-border-radius: 20;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 12px;" +
                            "-fx-padding: 8 15 8 15;"
            );

            shadow.setRadius(7);
            button.setEffect(shadow);
        });

        button.setOnMouseExited(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(" + color + ", derive(" + color + ", -20%));" +
                            "-fx-background-radius: 20;" +
                            "-fx-text-fill: white;" +
                            "-fx-border-color: derive(" + color + ", 20%);" +
                            "-fx-border-width: 1;" +
                            "-fx-border-radius: 20;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 12px;" +
                            "-fx-padding: 8 15 8 15;"
            );

            shadow.setRadius(5);
            button.setEffect(shadow);
        });

        return button;
    }

    // Add this method to your AssemblingPane class
    private void fixComponentSpacing() {
        // This method will be called after all components are initialized and displayed
        // It will adjust the layout to ensure no overlapping

        Platform.runLater(() -> {
            // 1. Add explicit margins to assemblingBoardView items
            if (assemblingBoardView instanceof Parent) {
                Parent parent = (Parent) assemblingBoardView;
                for (Node node : parent.getChildrenUnmodifiable()) {
                    if (node instanceof Region) {
                        Region region = (Region) node;
                        // Set a minimum size for each component
                        region.setMinSize(40, 40);
                        // Add a margin around each component
                        Insets currentMargin = StackPane.getMargin(region);
                        if (currentMargin == null) {
                            StackPane.setMargin(region, new Insets(8));
                        }
                    }
                }
            }

            // 2. Add explicit margins to shipBoardView items
            if (shipBoardView instanceof Parent) {
                Parent parent = (Parent) shipBoardView;
                for (Node node : parent.getChildrenUnmodifiable()) {
                    if (node instanceof Region) {
                        Region region = (Region) node;
                        region.setMinSize(40, 40);
                        Insets currentMargin = StackPane.getMargin(region);
                        if (currentMargin == null) {
                            StackPane.setMargin(region, new Insets(8));
                        }
                    }
                }
            }

            // 3. Add explicit margins to bookedComponentsView items
            if (bookedComponentsView instanceof Parent) {
                Parent parent = (Parent) bookedComponentsView;
                for (Node node : parent.getChildrenUnmodifiable()) {
                    if (node instanceof Region) {
                        Region region = (Region) node;
                        region.setMinSize(40, 40);
                        Insets currentMargin = StackPane.getMargin(region);
                        if (currentMargin == null) {
                            StackPane.setMargin(region, new Insets(8));
                        }
                    }
                }
            }

            // 4. Add explicit margins to handledComponentView items
            if (handledComponentView instanceof Parent) {
                Parent parent = (Parent) handledComponentView;
                for (Node node : parent.getChildrenUnmodifiable()) {
                    if (node instanceof Region) {
                        Region region = (Region) node;
                        region.setMinSize(40, 40);
                        Insets currentMargin = StackPane.getMargin(region);
                        if (currentMargin == null) {
                            StackPane.setMargin(region, new Insets(8));
                        }
                    }
                }
            }
        });
    }

    private void layoutComponents() {
        // Create header with title and hourglass
        VBox headerBox = new VBox(15);  // Increased spacing from 10 to 15
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setMinHeight(90);     // Increased from 70 to 90
        headerBox.setPadding(new Insets(15, 0, 20, 0));  // Increased padding

        Text title = new Text("SHIP ASSEMBLY PHASE");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));  // Increased from 24 to 28
        title.setFill(Color.YELLOW);
        title.setStroke(Color.ORANGE);
        title.setStrokeWidth(1);
        title.setEffect(new DropShadow(10, Color.rgb(255, 150, 0)));

        HBox hourglassBox = new HBox(15);  // Increased spacing from 10 to 15
        hourglassBox.setAlignment(Pos.CENTER);
        hourglassBox.setMinWidth(350);    // Increased from 300 to 350
        hourglassBox.setPadding(new Insets(10, 0, 10, 0));  // Increased padding

        Label hourglassLabel = new Label("COSMIC TIMER:");
        hourglassLabel.setFont(Font.font("System", FontWeight.BOLD, 16));  // Increased from 14 to 16
        hourglassLabel.setTextFill(Color.LIGHTSKYBLUE);
        hourglassLabel.setEffect(new DropShadow(3, Color.BLUE));

        hourglassBar.setMinWidth(250);  // Increased from 200 to 250
        HBox.setHgrow(hourglassBar, Priority.ALWAYS);
        hourglassBox.getChildren().addAll(hourglassLabel, hourglassBar);

        headerBox.getChildren().addAll(title, hourglassBox);

        // Create main content split panes with increased heights
        SplitPane mainSplitPane = new SplitPane();
        mainSplitPane.setOrientation(javafx.geometry.Orientation.VERTICAL);
        mainSplitPane.getStyleClass().add("dark-split-pane");
        mainSplitPane.setMinHeight(550);  // Increased from 450 to 550

        // Expand vertically
        VBox.setVgrow(mainSplitPane, Priority.ALWAYS);

        // Top split pane for assembling board (component depot)
        BorderPane assemblingPane = new BorderPane();
        assemblingPane.setCenter(assemblingBoardView);
        assemblingPane.setMinHeight(300);  // Increased from 250 to 300
        assemblingPane.setPadding(new Insets(15));  // Increased from 10 to 15

        // Add margins around assemblingBoardView to prevent component overlap
        BorderPane.setMargin(assemblingBoardView, new Insets(10));

        // Bottom split pane for ship board and booked components
        SplitPane bottomSplitPane = new SplitPane();
        bottomSplitPane.getStyleClass().add("dark-split-pane");

        // IMPORTANT: Add padding to prevent component overlap
        StackPane shipBoardContainer = new StackPane(shipBoardView);
        shipBoardContainer.setPadding(new Insets(10));

        StackPane bookedComponentsContainer = new StackPane(bookedComponentsView);
        bookedComponentsContainer.setPadding(new Insets(10));

        bottomSplitPane.getItems().addAll(shipBoardContainer, bookedComponentsContainer);
        bottomSplitPane.setDividerPositions(0.7);
        bottomSplitPane.setMinHeight(250);  // Increased from 200 to 250

        mainSplitPane.getItems().addAll(assemblingPane, bottomSplitPane);
        mainSplitPane.setDividerPositions(0.58);  // Adjusted to give more space to the top part

        // Right pane for handledComponentView
        VBox rightPane = new VBox(25);  // Increased spacing from 20 to 25
        rightPane.setAlignment(Pos.TOP_CENTER);
        rightPane.setPadding(new Insets(20));  // Increased from 15 to 20
        rightPane.setMinWidth(250);  // Increased from 200 to 250
        rightPane.setMinHeight(500);  // Increased from 400 to 500

        // Add more spacing to handledComponentView
        StackPane handledComponentContainer = new StackPane(handledComponentView);
        handledComponentContainer.setPadding(new Insets(10));

        // Manage vertical expansion
        VBox.setVgrow(handledComponentContainer, Priority.ALWAYS);
        rightPane.getChildren().add(handledComponentContainer);

        // Final layout with main content and right pane
        SplitPane rootSplitPane = new SplitPane();
        rootSplitPane.getStyleClass().add("dark-split-pane");

        // Wrap the mainSplitPane in a container with padding
        StackPane mainSplitPaneContainer = new StackPane(mainSplitPane);
        mainSplitPaneContainer.setPadding(new Insets(10));

        rootSplitPane.getItems().addAll(mainSplitPaneContainer, rightPane);
        rootSplitPane.setDividerPositions(0.78);
        rootSplitPane.setMinSize(900, 650);  // Increased from 800x550 to 900x650

        // Expand within container limits
        VBox.setVgrow(rootSplitPane, Priority.ALWAYS);
        HBox.setHgrow(rootSplitPane, Priority.ALWAYS);

        // COMMANDS PANEL - INCREASED
        HBox commandsBox = new HBox(25);  // Increased spacing from 20 to 25
        commandsBox.setAlignment(Pos.CENTER);
        commandsBox.setPadding(new Insets(20));  // Increased from 15 to 20
        commandsBox.setMinHeight(180);  // Increased from 150 to 180
        commandsBox.setPrefHeight(200);  // Increased from 180 to 200
        commandsBox.setMaxHeight(220);  // Increased from 200 to 220

        // Style for commands panel
        commandsBox.setStyle(
                "-fx-background-color: rgba(20, 40, 20, 0.7);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: #43A047;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 15;" +
                        "-fx-spacing: 20;"  // Added spacing between child nodes
        );
        commandsBox.setEffect(new DropShadow(10, Color.rgb(0, 100, 0)));

        // Adjust the control panel
        commandsBox.getChildren().add(controlsPanel);
        HBox.setHgrow(controlsPanel, Priority.ALWAYS);

        // Set up layout in main container
        BorderPane contentContainer = new BorderPane();
        contentContainer.setPadding(new Insets(25));  // Increased from 20 to 25
        contentContainer.setTop(headerBox);
        contentContainer.setCenter(rootSplitPane);

        // Add space between rootSplitPane and commandsBox
        BorderPane.setMargin(rootSplitPane, new Insets(0, 0, 20, 0));  // Increased from 15 to 20

        contentContainer.setBottom(commandsBox);
        BorderPane.setMargin(commandsBox, new Insets(20, 0, 0, 0));  // Increased from 15 to 20
        contentContainer.setMinSize(900, 750);  // Increased from 800x650 to 900x750

        // Create the semi-transparent background panel
        StackPane contentWithBg = createPanelWithBackground(contentContainer, 10);  // Increased arc radius from 8 to 10
        contentWithBg.setMinSize(900, 750);  // Increased sizes

        mainContainer.setCenter(contentWithBg);
        BorderPane.setMargin(contentWithBg, new Insets(20));  // Increased from 15 to 20
    }

    private StackPane createPanelWithBackground(Node content, double arcRadius) {
        Rectangle bgRect = new Rectangle();
        bgRect.setFill(Color.rgb(20, 30, 60, 0.7));
        bgRect.setStroke(Color.LIGHTBLUE);
        bgRect.setStrokeWidth(1);
        bgRect.setArcWidth(arcRadius * 2);
        bgRect.setArcHeight(arcRadius * 2);
        bgRect.setEffect(new DropShadow(10, Color.BLUE));

        StackPane panel = new StackPane(bgRect, content);
        panel.setMinSize(750, 550);

        // Binding dinamico ma controllato
        bgRect.widthProperty().bind(panel.widthProperty());
        bgRect.heightProperty().bind(panel.heightProperty());

        StackPane.setMargin(content, new Insets(arcRadius));

        return panel;
    }

    private VBox createControlsPanel() {
        VBox panel = new VBox(15);  // Aumentato spacing
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(12));  // Aumentato
        panel.setMinHeight(120);  // Aumentato

        // Title for the panel
        Text controlsTitle = new Text("COMMAND CONSOLE");
        controlsTitle.setFont(Font.font("System", FontWeight.BOLD, 18));  // Aumentato
        controlsTitle.setFill(Color.LIGHTGREEN);
        controlsTitle.setEffect(new DropShadow(5, Color.GREEN));

        // Main control buttons
        HBox mainControls = new HBox(15);  // Aumentato spacing
        mainControls.setAlignment(Pos.CENTER);
        mainControls.setSpacing(25);  // Aumentato
        mainControls.setPadding(new Insets(10, 0, 0, 0));  // Aggiunto padding

        // We will dynamically update these buttons based on context
        panel.getChildren().addAll(controlsTitle, mainControls);

        return panel;
    }

    /**
     * Updates the control panel based on current context
     * (if player has a component in hand or not)
     */
    /**
     * Updates the control panel based on current context
     * (if player has a component in hand or not)
     */
    private void updateControlsPanel() {
        // Get the main controls container
        HBox mainControls = (HBox) controlsPanel.getChildren().get(1);
        mainControls.getChildren().clear();
        mainControls.setSpacing(30);  // Aumentato lo spacing tra i pannelli

        // Check if player has a component in hand
        Map<String, Object> handledComponent = (Map<String, Object>) gameGUI.getLocalModel().get("your_handled_component");
        boolean hasComponentInHand = handledComponent != null && !handledComponent.isEmpty();

        // Creiamo pannelli verticali con spazio maggiore
        VBox pickActions = new VBox(10);  // Aumentato spacing
        pickActions.setAlignment(Pos.CENTER);
        pickActions.setPrefWidth(220);

        VBox placeActions = new VBox(10);  // Aumentato spacing
        placeActions.setAlignment(Pos.CENTER);
        placeActions.setPrefWidth(220);

        VBox utilityActions = new VBox(10);  // Aumentato spacing
        utilityActions.setAlignment(Pos.CENTER);
        utilityActions.setPrefWidth(220);

        VBox systemActions = new VBox(10);  // Aumentato spacing
        systemActions.setAlignment(Pos.CENTER);
        systemActions.setPrefWidth(220);

        // Titoli per le sezioni con font più grande
        Text pickTitle = new Text("PICK ACTIONS");
        pickTitle.setFont(Font.font("System", FontWeight.BOLD, 14));  // Aumentato
        pickTitle.setFill(Color.LIGHTCYAN);

        Text placeTitle = new Text("PLACEMENT ACTIONS");
        placeTitle.setFont(Font.font("System", FontWeight.BOLD, 14));  // Aumentato
        placeTitle.setFill(Color.LIGHTCYAN);

        Text utilityTitle = new Text("UTILITY ACTIONS");
        utilityTitle.setFont(Font.font("System", FontWeight.BOLD, 14));  // Aumentato
        utilityTitle.setFill(Color.LIGHTCYAN);

        Text systemTitle = new Text("SYSTEM ACTIONS");
        systemTitle.setFont(Font.font("System", FontWeight.BOLD, 14));  // Aumentato
        systemTitle.setFill(Color.LIGHTCYAN);

        // Common buttons
        Button moveHourglassBtn = createStyledButton("Move Hourglass", "#DB4437");
        moveHourglassBtn.setOnAction(e -> onMoveHourglass());
        moveHourglassBtn.setPrefWidth(180);  // Larghezza fissa per allineamento

        Button finishAssemblingBtn = createStyledButton("Finish Assembling", "#0F9D58");
        finishAssemblingBtn.setOnAction(e -> onFinishAssembling());
        finishAssemblingBtn.setPrefWidth(180);  // Larghezza fissa per allineamento

        // Buttons for system actions
        systemActions.getChildren().addAll(
                systemTitle,
                moveHourglassBtn,
                finishAssemblingBtn
        );

        if (hasComponentInHand) {
            // Buttons for when the player has a component in hand
            Button placeComponentBtn = createStyledButton("Place Component", "#0F9D58");
            placeComponentBtn.setOnAction(e -> onPlaceComponent());
            placeComponentBtn.setPrefWidth(180);  // Larghezza fissa

            Button rotateComponentBtn = createStyledButton("Rotate Component", "#4285F4");
            rotateComponentBtn.setOnAction(e -> onRotateComponent());
            rotateComponentBtn.setPrefWidth(180);  // Larghezza fissa

            Button throwComponentBtn = createStyledButton("Throw Component", "#DB4437");
            throwComponentBtn.setOnAction(e -> onThrowComponent());
            throwComponentBtn.setPrefWidth(180);  // Larghezza fissa

            Button setBookedBtn = createStyledButton("Book Component", "#F4B400");
            setBookedBtn.setOnAction(e -> onBookComponent());
            setBookedBtn.setPrefWidth(180);  // Larghezza fissa

            // Bottone Pick Component senza dialog
            Button pickComponentBtn = createStyledButton("Pick Component", "#4285F4");
            pickComponentBtn.setOnAction(e -> gameGUI.processCommand("pickComponent"));
            pickComponentBtn.setPrefWidth(180);  // Larghezza fissa

            // Organizza i bottoni in categorie
            pickActions.getChildren().addAll(
                    pickTitle,
                    pickComponentBtn
            );

            placeActions.getChildren().addAll(
                    placeTitle,
                    placeComponentBtn,
                    rotateComponentBtn
            );

            utilityActions.getChildren().addAll(
                    utilityTitle,
                    throwComponentBtn,
                    setBookedBtn
            );

            // Aggiungi i gruppi alla barra orizzontale
            mainControls.getChildren().addAll(
                    pickActions,
                    createVerticalSeparator(),
                    placeActions,
                    createVerticalSeparator(),
                    utilityActions,
                    createVerticalSeparator(),
                    systemActions
            );
        } else {
            // Bottone Pick Component senza dialog
            Button pickComponentBtn = createStyledButton("Pick Component", "#4285F4");
            pickComponentBtn.setOnAction(e -> gameGUI.processCommand("pickComponent"));
            pickComponentBtn.setPrefWidth(180);  // Larghezza fissa

            // Altri bottoni per quando non si ha un componente in mano
            Button pickFlippedBtn = createStyledButton("Pick Flipped", "#4285F4");
            pickFlippedBtn.setOnAction(e -> onPickFlippedComponent());
            pickFlippedBtn.setPrefWidth(180);  // Larghezza fissa

            Button pickFromShipBtn = createStyledButton("Pick From Ship", "#0F9D58");
            pickFromShipBtn.setOnAction(e -> onPickFromShip());
            pickFromShipBtn.setPrefWidth(180);  // Larghezza fissa

            Button pickBookedBtn = createStyledButton("Pick Booked", "#F4B400");
            pickBookedBtn.setOnAction(e -> onPickBooked());
            pickBookedBtn.setPrefWidth(180);  // Larghezza fissa

            Button rotateShipCompBtn = createStyledButton("Rotate Ship Comp", "#4285F4");
            rotateShipCompBtn.setOnAction(e -> onRotateShipBoardComponent());
            rotateShipCompBtn.setPrefWidth(180);  // Larghezza fissa

            Button checkPileBtn = createStyledButton("Check Card Pile", "#7B1FA2");
            checkPileBtn.setOnAction(e -> onCheckCardPile());
            checkPileBtn.setPrefWidth(180);  // Larghezza fissa

            // Organizza i bottoni in categorie
            pickActions.getChildren().addAll(
                    pickTitle,
                    pickComponentBtn,
                    pickFlippedBtn,
                    pickBookedBtn
            );

            placeActions.getChildren().addAll(
                    placeTitle,
                    pickFromShipBtn,
                    rotateShipCompBtn
            );

            utilityActions.getChildren().addAll(
                    utilityTitle,
                    checkPileBtn
            );

            // Aggiungi i gruppi alla barra orizzontale
            mainControls.getChildren().addAll(
                    pickActions,
                    createVerticalSeparator(),
                    placeActions,
                    createVerticalSeparator(),
                    utilityActions,
                    createVerticalSeparator(),
                    systemActions
            );
        }
    }

    // Metodo di supporto per creare separatori verticali più alti
    private Separator createVerticalSeparator() {
        Separator separator = new Separator();
        separator.setOrientation(Orientation.VERTICAL);
        separator.setStyle(
                "-fx-background-color: rgba(100, 200, 100, 0.3);" +
                        "-fx-opacity: 0.7;" +
                        "-fx-padding: 1;" +
                        "-fx-min-height: 120;" +  // Aumentato
                        "-fx-pref-height: 130;" +  // Aumentato
                        "-fx-max-height: 140;"  // Aumentato
        );
        return separator;
    }

    @Override
    public void updateState() {
        updateAssemblingBoard();
        updateShipBoard();
        updateBookedComponents();
        updateHandledComponent();
        updateHourglassPosition();
        updateControlsPanel();

        // Fix component spacing after state update
        fixComponentSpacing();
    }

    public void updateAssemblingBoard() {
        assemblingBoardView.updateView();
    }

    @Override
    public void updateShipBoard() {
        shipBoardView.updateView();
    }

    public void updateBookedComponents() {
        bookedComponentsView.updateView();
    }

    public void updateHandledComponent() {
        handledComponentView.updateView();
        // Update controls panel based on whether player has component in hand
        updateControlsPanel();
    }

    public void updateHourglassPosition() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        int position = (int) localModel.getOrDefault("hourglass_position", 0);
        int maxPosition = 8; // Assuming max position is 8
        double progress = (double) position / maxPosition;
        hourglassBar.setProgress(progress);
    }

    // Action handlers
    private void onPickComponent() {
        // Show styled dialog to get coordinates
        showCoordinateDialog("Pick Component", "Enter coordinates to pick a component", (x, y) -> {
            gameGUI.processCommand("pickComponent", x, y);
        });
    }

    private void onPlaceComponent() {
        showCoordinateDialog("Place Component", "Enter coordinates to place the component", (x, y) -> {
            gameGUI.processCommand("placeComponent", x, y);
        });
    }

    private void onRotateComponent() {
        gameGUI.processCommand("rotateHandlingComponent");
    }

    private void onThrowComponent() {
        gameGUI.processCommand("throwComponent");
    }

    private void onBookComponent() {
        gameGUI.processCommand("setBookedComponent");
    }

    private void onPickBooked() {
        showIndexDialog("Pick Booked Component", "Enter the index of the booked component to pick", index -> {
            gameGUI.processCommand("pickComponentFromBookedComponents", index);
        });
    }

    private void onPickFromShip() {
        showCoordinateDialog("Pick From Ship", "Enter coordinates on your ship to pick from", (x, y) -> {
            gameGUI.processCommand("pickComponentFromShipBoard", x, y);
        });
    }

    private void onMoveHourglass() {
        gameGUI.processCommand("moveHourGlass");
    }

    private void onFinishAssembling() {
        // Get player count
        List<String> players = (List<String>) gameGUI.getLocalModel().getOrDefault("players", new ArrayList<>());
        int playerCount = players.size();

        showIndexDialog("Finish Assembling",
                "Enter your desired position (1-" + playerCount + ")",
                position -> {
                    gameGUI.processCommand("finishAssembling", position);
                });
    }

    private void onPickFlippedComponent() {
        showCoordinateDialog("Pick Flipped Component", "Enter coordinates to pick a flipped component", (x, y) -> {
            gameGUI.processCommand("pickFlippedComponent", x, y);
        });
    }

    private void onRotateShipBoardComponent() {
        showCoordinateDialog("Rotate Ship Board Component", "Enter coordinates of the component to rotate", (x, y) -> {
            gameGUI.processCommand("rotateShipBoardComponent", x, y);
        });
    }

    private void onCheckCardPile() {
        showIndexDialog("Check Card Pile", "Enter the index of the pile to check (2-4)", index -> {
            gameGUI.processCommand("checkCardPile", index);
        });
    }

    // Helper methods for styled dialogs
    private void showCoordinateDialog(String title, String headerText, CoordinateHandler handler) {
        Dialog<Pair<Integer, Integer>> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(headerText);

        // Apply space styling to dialog
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStyleClass().add("dialog-pane");
        dialogPane.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.9);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: #29B6F6;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 15;"
        );

        dialogPane.setEffect(new DropShadow(15, Color.BLUE));

        // Set header styling
        Text headerTextNode = new Text(headerText);
        headerTextNode.setFont(Font.font("System", FontWeight.BOLD, 14));
        headerTextNode.setFill(Color.LIGHTBLUE);
        headerTextNode.setEffect(new DropShadow(5, Color.BLUE));
        dialogPane.setHeader(new HBox(10, headerTextNode));

        // Set button types
        ButtonType actionButtonType = new ButtonType(title.split(" ")[0], ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(actionButtonType, ButtonType.CANCEL);

        // Create grid for inputs
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 10));

        TextField xField = new TextField();
        xField.setPromptText("X");
        xField.setStyle(
                "-fx-background-color: rgba(40, 60, 100, 0.8);" +
                        "-fx-text-fill: white;" +
                        "-fx-prompt-text-fill: lightgray;" +
                        "-fx-border-color: #29B6F6;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 5;"
        );

        TextField yField = new TextField();
        yField.setPromptText("Y");
        yField.setStyle(
                "-fx-background-color: rgba(40, 60, 100, 0.8);" +
                        "-fx-text-fill: white;" +
                        "-fx-prompt-text-fill: lightgray;" +
                        "-fx-border-color: #29B6F6;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 5;"
        );

        Label xLabel = new Label("X:");
        xLabel.setTextFill(Color.LIGHTBLUE);
        Label yLabel = new Label("Y:");
        yLabel.setTextFill(Color.LIGHTBLUE);

        grid.add(xLabel, 0, 0);
        grid.add(xField, 1, 0);
        grid.add(yLabel, 0, 1);
        grid.add(yField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        // Style buttons
        Button okButton = (Button) dialog.getDialogPane().lookupButton(actionButtonType);
        okButton.setStyle(
                "-fx-background-color: linear-gradient(#4285F4, #0d47a1);" +
                        "-fx-background-radius: 15;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #90CAF9;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 15;" +
                        "-fx-font-weight: bold;"
        );

        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
        cancelButton.setStyle(
                "-fx-background-color: linear-gradient(#616161, #212121);" +
                        "-fx-background-radius: 15;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #9E9E9E;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 15;" +
                        "-fx-font-weight: bold;"
        );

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

        Optional<Pair<Integer, Integer>> result = dialog.showAndWait();

        result.ifPresent(pair -> {
            handler.handle(pair.getKey(), pair.getValue());
        });
    }

    private void showIndexDialog(String title, String headerText, IndexHandler handler) {
        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(headerText);

        // Apply space styling to dialog
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStyleClass().add("dialog-pane");
        dialogPane.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.9);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: #F4B400;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 15;"
        );

        dialogPane.setEffect(new DropShadow(15, Color.rgb(244, 180, 0)));

        // Set header styling
        Text headerTextNode = new Text(headerText);
        headerTextNode.setFont(Font.font("System", FontWeight.BOLD, 14));
        headerTextNode.setFill(Color.LIGHTYELLOW);
        headerTextNode.setEffect(new DropShadow(5, Color.ORANGE));
        dialogPane.setHeader(new HBox(10, headerTextNode));

        // Set button types
        ButtonType actionButtonType = new ButtonType(title.split(" ")[0], ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(actionButtonType, ButtonType.CANCEL);

        // Create grid for inputs
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 10));

        TextField indexField = new TextField();
        indexField.setPromptText("Index");
        indexField.setStyle(
                "-fx-background-color: rgba(40, 60, 100, 0.8);" +
                        "-fx-text-fill: white;" +
                        "-fx-prompt-text-fill: lightgray;" +
                        "-fx-border-color: #F4B400;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 5;"
        );

        Label indexLabel = new Label("Value:");
        indexLabel.setTextFill(Color.LIGHTYELLOW);

        grid.add(indexLabel, 0, 0);
        grid.add(indexField, 1, 0);

        dialog.getDialogPane().setContent(grid);

        // Style buttons
        Button okButton = (Button) dialog.getDialogPane().lookupButton(actionButtonType);
        okButton.setStyle(
                "-fx-background-color: linear-gradient(#F4B400, #E65100);" +
                        "-fx-background-radius: 15;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #FFECB3;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 15;" +
                        "-fx-font-weight: bold;"
        );

        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
        cancelButton.setStyle(
                "-fx-background-color: linear-gradient(#616161, #212121);" +
                        "-fx-background-radius: 15;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #9E9E9E;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 15;" +
                        "-fx-font-weight: bold;"
        );

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == actionButtonType) {
                try {
                    return Integer.parseInt(indexField.getText());
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        });

        Optional<Integer> result = dialog.showAndWait();

        result.ifPresent(handler::handle);
    }

    // Interfaces for dialog handlers
    private interface CoordinateHandler {
        void handle(int x, int y);
    }

    private interface IndexHandler {
        void handle(int index);
    }

    // Cleanup method
    public void cleanup() {
        if (animation != null) {
            animation.stop();
        }
    }
}