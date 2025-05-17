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
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

public class AssemblingPane extends GameStatePane implements HasShipBoard {
    // Componenti principali della vista
    private final AssemblingBoardView assemblingBoardView;
    private final ShipBoardView shipBoardView;
    private final BookedComponentsView bookedComponentsView;
    private final HandledComponentView handledComponentView;

    // Elementi UI
    private final ProgressBar hourglassBar;
    private final BorderPane mainContainer;
    private final VBox controlsPanel;
    private final List<Node> animatedElements = new ArrayList<>();
    private ParallelTransition animation;

    // Costanti per gli stili e colori
    private static final Color ACCENT_COLOR_PRIMARY = Color.rgb(41, 182, 246);    // Blu chiaro
    private static final Color ACCENT_COLOR_SECONDARY = Color.rgb(123, 31, 162);  // Viola
    private static final Color ACCENT_COLOR_TERTIARY = Color.rgb(255, 160, 0);    // Arancione/ambra
    private static final Color ACCENT_COLOR_QUATERNARY = Color.rgb(67, 160, 71);  // Verde

    // Costanti per le dimensioni e spaziature
    private static final int DEFAULT_SPACING = 15;
    private static final int PADDING_SMALL = 10;
    private static final int PADDING_MEDIUM = 15;
    private static final int PADDING_LARGE = 20;
    private static final int BORDER_RADIUS = 15;

    public AssemblingPane(GameGUI gameGUI) {
        super(gameGUI);

        // Dimensioni responsive iniziali con vincoli minimi chiari
        setPrefSize(1280, 900);
        setMinSize(960, 720);

        // Crea il contenitore principale con uno sfondo spaziale migliorato
        mainContainer = new BorderPane();
        mainContainer.setBackground(createEnhancedSpaceBackground());
        mainContainer.setMinSize(960, 720);
        mainContainer.setPrefSize(1280, 900);

        // Pannello per gli elementi spaziali animati
        Pane spaceElementsPane = new Pane();
        spaceElementsPane.setMinSize(960, 720);
        spaceElementsPane.setPrefSize(1280, 900);

        // Aggiungi stelle ed elementi celesti animati
        createCelestialElements(spaceElementsPane);
        mainContainer.getChildren().add(spaceElementsPane);

        // Crea le viste principali
        assemblingBoardView = new AssemblingBoardView(gameGUI);
        shipBoardView = new ShipBoardView(gameGUI);
        bookedComponentsView = new BookedComponentsView(gameGUI);
        handledComponentView = new HandledComponentView(gameGUI);

        // Imposta le dimensioni minime per le viste
        // Questi valori sono cruciali per evitare sovrapposizioni
        assemblingBoardView.setMinSize(520, 300);
        assemblingBoardView.setPrefSize(600, 320);

        shipBoardView.setMinSize(420, 220);
        shipBoardView.setPrefSize(480, 240);

        bookedComponentsView.setMinSize(220, 220);
        bookedComponentsView.setPrefSize(240, 240);

        handledComponentView.setMinSize(240, 240);
        handledComponentView.setPrefSize(260, 260);

        // Applica stili alle viste
        styleComponentViews();

        // Crea la barra del timer cosmico
        hourglassBar = createCosmicTimerBar();

        // Crea il pannello dei controlli
        controlsPanel = createControlsPanel();
        controlsPanel.setMinSize(240, 180);
        controlsPanel.setPrefSize(260, 200);

        // Avvia le animazioni spaziali
        startAnimations();

        // Disponi tutti i componenti con layout migliorato
        createLayout();

        // Imposta il contenitore principale come centro
        setCenter(mainContainer);

        // Configura il comportamento responsive
        setupResponsiveBehavior();

        // Applica spaziature fisse per evitare sovrapposizioni di componenti
        Platform.runLater(this::applyFixedSpacing);
    }

    /**
     * Crea un background spaziale migliorato con gradiente
     */
    private Background createEnhancedSpaceBackground() {
        Stop[] stops = new Stop[] {
                new Stop(0, Color.rgb(5, 5, 20)),
                new Stop(0.3, Color.rgb(15, 15, 40)),
                new Stop(0.5, Color.rgb(25, 25, 60)),
                new Stop(0.7, Color.rgb(40, 30, 70)),
                new Stop(0.9, Color.rgb(20, 10, 50)),
                new Stop(1, Color.rgb(10, 5, 30))
        };

        LinearGradient gradient = new LinearGradient(
                0, 0, 1, 1,
                true,
                CycleMethod.NO_CYCLE,
                stops
        );

        return new Background(new BackgroundFill(gradient, CornerRadii.EMPTY, Insets.EMPTY));
    }

    /**
     * Crea elementi celesti per lo sfondo
     */
    private void createCelestialElements(Pane container) {
        Random random = new Random();
        double containerWidth = container.getPrefWidth();
        double containerHeight = container.getPrefHeight();

        // Aggiungi stelle (piccole e medie)
        for (int i = 0; i < 140; i++) {
            double size = random.nextDouble() * 2 + 0.5; // 0.5-2.5px
            double xPos = random.nextDouble() * containerWidth;
            double yPos = random.nextDouble() * containerHeight;

            Circle star = new Circle(xPos, yPos, size);

            // Varia i colori delle stelle (principalmente bianche con sfumature blu/gialle)
            double colorVariation = random.nextDouble();
            if (colorVariation > 0.85) {
                // Stelle bluastre (più fredde)
                star.setFill(Color.rgb(220, 235, 255, random.nextDouble() * 0.3 + 0.7));
            } else if (colorVariation > 0.7) {
                // Stelle giallastre (più calde)
                star.setFill(Color.rgb(255, 255, 220, random.nextDouble() * 0.3 + 0.7));
            } else {
                // Stelle bianche (più comuni)
                star.setFill(Color.rgb(255, 255, 255, random.nextDouble() * 0.3 + 0.7));
            }

            // Aggiungi effetto luminoso alle stelle più grandi
            if (size > 1.5) {
                Glow glow = new Glow(0.8);
                star.setEffect(glow);
                animatedElements.add(star);
            }

            container.getChildren().add(star);
        }

        // Aggiungi regioni nebulari colorate (3-5)
        for (int i = 0; i < 4; i++) {
            Circle nebula = new Circle(
                    random.nextDouble() * (containerWidth - 200) + 100,
                    random.nextDouble() * (containerHeight - 200) + 100,
                    random.nextDouble() * 120 + 80
            );

            // Crea nebulose con colori tenui
            Color nebulaColor;
            switch(i % 4) {
                case 0: nebulaColor = Color.rgb(100, 50, 200, 0.1); break; // Viola
                case 1: nebulaColor = Color.rgb(50, 100, 200, 0.1); break; // Blu
                case 2: nebulaColor = Color.rgb(200, 80, 50, 0.1); break;  // Rosso-arancione
                default: nebulaColor = Color.rgb(50, 150, 100, 0.1); break; // Verde acqua
            }

            nebula.setFill(nebulaColor);
            container.getChildren().add(nebula);
        }

        // Aggiungi elementi spaziali (parti di astronavi, meteoriti, ecc.)
        for (int i = 0; i < 12; i++) {
            Node element;

            // Crea vari oggetti spaziali
            if (random.nextBoolean()) {
                // Detriti spaziali o parti di astronavi (rettangoli)
                Rectangle rect = new Rectangle(
                        random.nextDouble() * (containerWidth - 100) + 50,
                        random.nextDouble() * (containerHeight - 100) + 50,
                        random.nextDouble() * 25 + 15,
                        random.nextDouble() * 25 + 15
                );

                rect.setArcWidth(8);
                rect.setArcHeight(8);
                rect.setRotate(random.nextDouble() * 360);

                if (random.nextBoolean()) {
                    // Oggetti metallici delineati
                    rect.setFill(Color.TRANSPARENT);
                    rect.setStroke(Color.rgb(200, 200, 220));
                    rect.setStrokeWidth(2);
                } else {
                    // Oggetti colorati solidi
                    rect.setFill(Color.rgb(
                            150 + random.nextInt(105),
                            150 + random.nextInt(105),
                            150 + random.nextInt(105),
                            0.7
                    ));
                }

                element = rect;
            } else {
                // Pianeti, asteroidi (cerchi)
                Circle circle = new Circle(
                        random.nextDouble() * (containerWidth - 100) + 50,
                        random.nextDouble() * (containerHeight - 100) + 50,
                        random.nextDouble() * 12 + 8
                );

                if (random.nextBoolean()) {
                    // Cerchi delineati
                    circle.setFill(Color.TRANSPARENT);
                    circle.setStroke(Color.rgb(220, 220, 220));
                    circle.setStrokeWidth(2);
                } else {
                    // Pianeti/asteroidi colorati
                    circle.setFill(Color.rgb(
                            100 + random.nextInt(155),
                            100 + random.nextInt(155),
                            100 + random.nextInt(155),
                            0.8
                    ));
                }

                element = circle;
            }

            container.getChildren().add(element);
            animatedElements.add(element);
        }

        // Aggiungi speciali elementi componenti di astronavi
        for (int i = 0; i < 7; i++) {
            Rectangle shipPart = new Rectangle(
                    random.nextDouble() * (containerWidth - 150) + 75,
                    random.nextDouble() * (containerHeight - 150) + 75,
                    random.nextDouble() * 35 + 25,
                    random.nextDouble() * 35 + 25
            );

            // Usa colori che corrispondono alla palette dei componenti del gioco
            Color[] componentColors = {
                    Color.rgb(200, 100, 50, 0.8),   // Motore (arancione-rosso)
                    Color.rgb(50, 150, 200, 0.8),   // Scudo (blu)
                    Color.rgb(200, 180, 40, 0.8),   // Carico (giallo)
                    Color.rgb(80, 180, 80, 0.8),    // Equipaggio (verde)
                    Color.rgb(180, 80, 180, 0.8)    // Cannone (viola)
            };

            shipPart.setFill(componentColors[random.nextInt(componentColors.length)]);
            shipPart.setArcWidth(12);
            shipPart.setArcHeight(12);
            shipPart.setRotate(random.nextDouble() * 360);

            // Aggiungi effetto luminoso
            Glow glow = new Glow(0.4);
            shipPart.setEffect(glow);

            container.getChildren().add(shipPart);
            animatedElements.add(shipPart);
        }
    }

    /**
     * Avvia le animazioni degli elementi spaziali
     */
    private void startAnimations() {
        animation = new ParallelTransition();
        Random random = new Random();

        // Limita il range di animazione per evitare espansione oltre l'area visibile
        double maxMovement = 50;

        for (Node element : animatedElements) {
            // Animazione di fluttuazione
            TranslateTransition translate = new TranslateTransition(
                    Duration.seconds(random.nextDouble() * 20 + 15),
                    element
            );

            // Limita i movimenti per prevenire espansione oltre il contenitore
            translate.setByX(random.nextDouble() * maxMovement - maxMovement/2);
            translate.setByY(random.nextDouble() * maxMovement - maxMovement/2);
            translate.setCycleCount(TranslateTransition.INDEFINITE);
            translate.setAutoReverse(true);

            // Aggiungi animazioni più complesse per elementi non circolari
            if (!(element instanceof Circle)) {
                // Animazione di rotazione
                RotateTransition rotate = new RotateTransition(
                        Duration.seconds(random.nextDouble() * 30 + 20),
                        element
                );
                rotate.setByAngle(random.nextDouble() * 360 - 180);
                rotate.setCycleCount(RotateTransition.INDEFINITE);
                rotate.setAutoReverse(true);
                animation.getChildren().add(rotate);

                // Aggiungi animazione di scalatura per alcuni elementi per maggiore profondità
                if (random.nextDouble() > 0.7) {
                    ScaleTransition scale = new ScaleTransition(
                            Duration.seconds(random.nextDouble() * 15 + 15),
                            element
                    );
                    double scaleFactor = random.nextDouble() * 0.3 + 0.85; // Scala tra 0.85-1.15
                    scale.setToX(scaleFactor);
                    scale.setToY(scaleFactor);
                    scale.setCycleCount(ScaleTransition.INDEFINITE);
                    scale.setAutoReverse(true);
                    animation.getChildren().add(scale);
                }
            }

            // Aggiungi effetto di dissolvenza ad alcuni elementi
            if (random.nextDouble() > 0.4) {
                FadeTransition fade = new FadeTransition(
                        Duration.seconds(random.nextDouble() * 10 + 8),
                        element
                );
                fade.setFromValue(element.getOpacity());
                fade.setToValue(Math.max(0.3, element.getOpacity() * 0.6));
                fade.setCycleCount(FadeTransition.INDEFINITE);
                fade.setAutoReverse(true);
                animation.getChildren().add(fade);
            }

            animation.getChildren().add(translate);
        }

        // Avvia tutte le animazioni
        animation.play();
    }

    /**
     * Imposta stili alle viste dei componenti
     */
    private void styleComponentViews() {
        // Proprietà di stile comuni
        String baseStyle =
                "-fx-background-radius: " + BORDER_RADIUS + ";" +
                        "-fx-border-radius: " + BORDER_RADIUS + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-padding: " + PADDING_LARGE + ";" +
                        "-fx-spacing: " + DEFAULT_SPACING + ";";

        // Assembling board - Accento blu
        assemblingBoardView.setStyle(
                "-fx-background-color: rgba(15, 25, 55, 0.75);" +
                        "-fx-border-color: " + toRgbString(ACCENT_COLOR_PRIMARY) + ";" +
                        baseStyle
        );
        DropShadow assemblingBoardShadow = new DropShadow(12, Color.rgb(41, 182, 246, 0.8));
        assemblingBoardShadow.setBlurType(BlurType.GAUSSIAN);
        assemblingBoardView.setEffect(assemblingBoardShadow);

        // Ship board - Accento viola
        shipBoardView.setStyle(
                "-fx-background-color: rgba(15, 25, 55, 0.75);" +
                        "-fx-border-color: " + toRgbString(ACCENT_COLOR_SECONDARY) + ";" +
                        baseStyle
        );
        DropShadow shipBoardShadow = new DropShadow(12, Color.rgb(123, 31, 162, 0.8));
        shipBoardShadow.setBlurType(BlurType.GAUSSIAN);
        shipBoardView.setEffect(shipBoardShadow);

        // Booked components - Accento arancione/ambra
        bookedComponentsView.setStyle(
                "-fx-background-color: rgba(15, 25, 55, 0.75);" +
                        "-fx-border-color: " + toRgbString(ACCENT_COLOR_TERTIARY) + ";" +
                        baseStyle
        );
        DropShadow bookedCompShadow = new DropShadow(12, Color.rgb(255, 160, 0, 0.8));
        bookedCompShadow.setBlurType(BlurType.GAUSSIAN);
        bookedComponentsView.setEffect(bookedCompShadow);

        // Handled component - Accento verde
        handledComponentView.setStyle(
                "-fx-background-color: rgba(15, 25, 55, 0.75);" +
                        "-fx-border-color: " + toRgbString(ACCENT_COLOR_QUATERNARY) + ";" +
                        baseStyle
        );
        DropShadow handledCompShadow = new DropShadow(12, Color.rgb(67, 160, 71, 0.8));
        handledCompShadow.setBlurType(BlurType.GAUSSIAN);
        handledComponentView.setEffect(handledCompShadow);
    }

    /**
     * Crea la barra del timer cosmico
     */
    private ProgressBar createCosmicTimerBar() {
        ProgressBar bar = new ProgressBar(0);
        bar.setPrefWidth(Double.MAX_VALUE);
        bar.setPrefHeight(22);

        // Stile personalizzato con colori solidi per maggiore compatibilità
        bar.setStyle(
                "-fx-accent: " + toRgbString(ACCENT_COLOR_TERTIARY) + ";" +
                        "-fx-control-inner-background: rgba(15, 25, 55, 0.6);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: rgba(255, 180, 0, 0.6);" +
                        "-fx-border-width: 1;"
        );

        // Aggiungi effetto luminoso
        Glow glow = new Glow(0.4);
        bar.setEffect(glow);

        return bar;
    }

    /**
     * Crea un pulsante stilizzato
     */
    private Button createStyledButton(String text, String colorHex) {
        Button button = new Button(text);

        // Calcola sfumature più chiare e più scure per il gradiente
        Color baseColor = Color.web(colorHex);
        Color darkerColor = baseColor.darker();
        Color lighterColor = baseColor.brighter();

        // Crea stile con corretta sintassi del gradiente
        button.setStyle(
                "-fx-background-color: linear-gradient(to bottom, " +
                        toRgbString(lighterColor) + ", " +
                        toRgbString(baseColor) + ", " +
                        toRgbString(darkerColor) + ");" +
                        "-fx-background-radius: 20;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: " + toRgbString(lighterColor) + ";" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 20;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 8 16 8 16;"
        );

        // Aggiungi effetto ombra
        DropShadow shadow = new DropShadow(6, Color.rgb(0, 0, 0, 0.7));
        button.setEffect(shadow);

        // Effetti hover
        button.setOnMouseEntered(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(to bottom, " +
                            toRgbString(lighterColor.brighter()) + ", " +
                            toRgbString(lighterColor) + ", " +
                            toRgbString(baseColor) + ");" +
                            "-fx-background-radius: 20;" +
                            "-fx-text-fill: white;" +
                            "-fx-border-color: white;" +
                            "-fx-border-width: 1.5;" +
                            "-fx-border-radius: 20;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 13px;" +
                            "-fx-padding: 8 16 8 16;"
            );

            shadow.setRadius(8);
            button.setEffect(shadow);
        });

        button.setOnMouseExited(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(to bottom, " +
                            toRgbString(lighterColor) + ", " +
                            toRgbString(baseColor) + ", " +
                            toRgbString(darkerColor) + ");" +
                            "-fx-background-radius: 20;" +
                            "-fx-text-fill: white;" +
                            "-fx-border-color: " + toRgbString(lighterColor) + ";" +
                            "-fx-border-width: 1.5;" +
                            "-fx-border-radius: 20;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 13px;" +
                            "-fx-padding: 8 16 8 16;"
            );

            shadow.setRadius(6);
            button.setEffect(shadow);
        });

        // Aggiunge effetto al click
        button.setOnMousePressed(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(to bottom, " +
                            toRgbString(darkerColor) + ", " +
                            toRgbString(baseColor) + ", " +
                            toRgbString(baseColor) + ");" +
                            "-fx-background-radius: 20;" +
                            "-fx-text-fill: white;" +
                            "-fx-border-color: " + toRgbString(baseColor) + ";" +
                            "-fx-border-width: 1.5;" +
                            "-fx-border-radius: 20;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 13px;" +
                            "-fx-padding: 8 16 8 16;"
            );

            shadow.setRadius(3);
            shadow.setOffsetX(1);
            shadow.setOffsetY(1);
            button.setEffect(shadow);
        });

        button.setOnMouseReleased(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(to bottom, " +
                            toRgbString(lighterColor) + ", " +
                            toRgbString(baseColor) + ", " +
                            toRgbString(darkerColor) + ");" +
                            "-fx-background-radius: 20;" +
                            "-fx-text-fill: white;" +
                            "-fx-border-color: " + toRgbString(lighterColor) + ";" +
                            "-fx-border-width: 1.5;" +
                            "-fx-border-radius: 20;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 13px;" +
                            "-fx-padding: 8 16 8 16;"
            );

            shadow.setRadius(6);
            shadow.setOffsetX(0);
            shadow.setOffsetY(0);
            button.setEffect(shadow);
        });

        return button;
    }

    /**
     * Assicura che i componenti all'interno di una vista non si sovrappongano
     */
    private void ensureComponentsDoNotOverlap(Node container) {
        if (container instanceof Parent) {
            Parent parent = (Parent) container;
            for (Node node : parent.getChildrenUnmodifiable()) {
                if (node instanceof Region) {
                    Region region = (Region) node;

                    // Imposta dimensione minima garantita per ogni componente interno
                    region.setMinSize(45, 45);

                    // Aggiungi un margine adeguato
                    Insets currentMargin = StackPane.getMargin(region);
                    if (currentMargin == null ||
                            currentMargin.getTop() < PADDING_SMALL ||
                            currentMargin.getRight() < PADDING_SMALL ||
                            currentMargin.getBottom() < PADDING_SMALL ||
                            currentMargin.getLeft() < PADDING_SMALL) {

                        StackPane.setMargin(region, new Insets(PADDING_SMALL));
                    }
                }

                // Applica ricorsivamente ai figli
                if (node instanceof Parent) {
                    ensureComponentsDoNotOverlap(node);
                }
            }
        }
    }

    /**
     * Crea il layout principale dell'interfaccia
     */
    /**
     * Crea il layout principale dell'interfaccia con spaziature corrette e senza sovrapposizioni
     */
    private void createLayout() {
        // Crea i contenitori principali con padding costanti
        BorderPane contentContainer = new BorderPane();
        contentContainer.setPadding(new Insets(PADDING_LARGE));

        // Crea il pannello dell'intestazione
        VBox headerBox = createHeaderBox();
        contentContainer.setTop(headerBox);

        // Aggiungi spazio dopo l'intestazione
        BorderPane.setMargin(headerBox, new Insets(0, 0, PADDING_MEDIUM, 0));

        // -------- STRUTTURA PRINCIPALE RIORGANIZZATA --------

        // Usa GridPane invece di BorderPane annidati per un miglior controllo del layout
        GridPane mainGrid = new GridPane();
        mainGrid.setPadding(new Insets(PADDING_MEDIUM));
        mainGrid.setHgap(PADDING_LARGE);  // Spazio orizzontale tra colonne
        mainGrid.setVgap(PADDING_LARGE);  // Spazio verticale tra righe

        // Configura le colonne - 70% per la colonna sinistra, 30% per la destra
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(70);
        col1.setHgrow(Priority.ALWAYS);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(30);

        mainGrid.getColumnConstraints().addAll(col1, col2);

        // Configura le righe - top row per assemblingBoard, bottom row per shipBoard e bookedComponents
        RowConstraints row1 = new RowConstraints();
        row1.setPercentHeight(60);
        row1.setVgrow(Priority.ALWAYS);

        RowConstraints row2 = new RowConstraints();
        row2.setPercentHeight(40);

        mainGrid.getRowConstraints().addAll(row1, row2);

        // Crea contenitori per ogni vista con padding appropriato
        StackPane assemblingBoardContainer = createPanelWithPadding(assemblingBoardView, PADDING_MEDIUM);
        // Imposta un minimo assoluto per prevenire il ridimensionamento estremo
        assemblingBoardContainer.setMinSize(520, 300);
        GridPane.setHgrow(assemblingBoardContainer, Priority.ALWAYS);
        GridPane.setVgrow(assemblingBoardContainer, Priority.ALWAYS);

        // Crea un HBox per organizzare shipBoard e bookedComponents orizzontalmente
        HBox bottomLeftContainer = new HBox(PADDING_LARGE);
        bottomLeftContainer.setAlignment(Pos.CENTER);

        StackPane shipBoardContainer = createPanelWithPadding(shipBoardView, PADDING_MEDIUM);
        shipBoardContainer.setMinSize(320, 200);
        HBox.setHgrow(shipBoardContainer, Priority.ALWAYS);

        StackPane bookedComponentsContainer = createPanelWithPadding(bookedComponentsView, PADDING_MEDIUM);
        bookedComponentsContainer.setMinSize(200, 200);

        bottomLeftContainer.getChildren().addAll(shipBoardContainer, bookedComponentsContainer);

        // Contenitore destro per il componente in mano
        StackPane handledComponentContainer = createPanelWithPadding(handledComponentView, PADDING_MEDIUM);
        handledComponentContainer.setMinSize(240, 240);
        GridPane.setRowSpan(handledComponentContainer, 2);  // Occupa entrambe le righe
        GridPane.setVgrow(handledComponentContainer, Priority.ALWAYS);

        // Aggiungi tutti i contenitori al mainGrid
        mainGrid.add(assemblingBoardContainer, 0, 0);
        mainGrid.add(bottomLeftContainer, 0, 1);
        mainGrid.add(handledComponentContainer, 1, 0);

        contentContainer.setCenter(mainGrid);

        // -------- FINE STRUTTURA PRINCIPALE RIORGANIZZATA --------

        // Crea il pannello dei comandi in basso
        HBox commandsBox = createCommandConsoleBox();
        contentContainer.setBottom(commandsBox);

        // Aggiungi spazio prima del pannello comandi
        BorderPane.setMargin(commandsBox, new Insets(PADDING_MEDIUM, 0, 0, 0));

        // Crea un contenitore con sfondo semitrasparente
        StackPane contentWithBg = createEnhancedPanel(contentContainer);
        contentWithBg.setMinSize(960, 720);

        // Imposta come centro del contenitore principale con margini
        mainContainer.setCenter(contentWithBg);
        BorderPane.setMargin(contentWithBg, new Insets(PADDING_LARGE));
    }

    /**
     * Applica spaziature fisse per evitare sovrapposizioni
     */
    private void applyFixedSpacing() {
        // Assicura che ogni componente abbia dimensioni e padding adeguati
        ensureComponentHasMinSize(assemblingBoardView, 520, 300);
        ensureComponentHasMinSize(shipBoardView, 320, 200);
        ensureComponentHasMinSize(bookedComponentsView, 200, 200);
        ensureComponentHasMinSize(handledComponentView, 240, 240);

        // Cerca tutti i container che potrebbero contenere le nostre viste
        for (Node node : mainContainer.lookupAll(".stack-pane")) {
            if (node instanceof StackPane) {
                StackPane stackPane = (StackPane) node;

                // Imposta padding consistente su tutti gli StackPane
                stackPane.setPadding(new Insets(PADDING_MEDIUM));

                // Applica margini specifici per ogni vista
                for (Node child : stackPane.getChildren()) {
                    if (child == assemblingBoardView) {
                        StackPane.setMargin(child, new Insets(PADDING_MEDIUM));
                    }
                    else if (child == shipBoardView) {
                        StackPane.setMargin(child, new Insets(PADDING_MEDIUM));
                    }
                    else if (child == bookedComponentsView) {
                        StackPane.setMargin(child, new Insets(PADDING_MEDIUM));
                    }
                    else if (child == handledComponentView) {
                        StackPane.setMargin(child, new Insets(PADDING_MEDIUM));
                    }
                }
            }
        }

        // Assicura che ogni vista abbia il proprio spazio all'interno dei contenitori
        ensureComponentsDoNotOverlap(assemblingBoardView);
        ensureComponentsDoNotOverlap(shipBoardView);
        ensureComponentsDoNotOverlap(bookedComponentsView);
        ensureComponentsDoNotOverlap(handledComponentView);
    }

    /**
     * Assicura che un componente abbia almeno le dimensioni minime specificate
     */
    private void ensureComponentHasMinSize(Region component, double minWidth, double minHeight) {
        if (component.getMinWidth() < minWidth) {
            component.setMinWidth(minWidth);
        }
        if (component.getMinHeight() < minHeight) {
            component.setMinHeight(minHeight);
        }
    }

    /**
     * Configura il comportamento responsive
     */
    private void setupResponsiveBehavior() {
        // Aggiungi listener per gestire il layout responsive
        widthProperty().addListener((obs, oldVal, newVal) -> {
            Platform.runLater(this::applyFixedSpacing);
            updateAnimations();
        });

        heightProperty().addListener((obs, oldVal, newVal) -> {
            Platform.runLater(this::applyFixedSpacing);
            updateAnimations();
        });

        // Aggiungi listener ai componenti principali per garantire layout corretto
        assemblingBoardView.layoutBoundsProperty().addListener((obs, old, newBounds) ->
                Platform.runLater(this::applyFixedSpacing));
        shipBoardView.layoutBoundsProperty().addListener((obs, old, newBounds) ->
                Platform.runLater(this::applyFixedSpacing));
        bookedComponentsView.layoutBoundsProperty().addListener((obs, old, newBounds) ->
                Platform.runLater(this::applyFixedSpacing));
        handledComponentView.layoutBoundsProperty().addListener((obs, old, newBounds) ->
                Platform.runLater(this::applyFixedSpacing));
    }
    /**
     * Crea un pannello con padding attorno a un nodo
     */
    private StackPane createPanelWithPadding(Node content, int padding) {
        StackPane container = new StackPane(content);
        container.setPadding(new Insets(padding));
        container.getStyleClass().add("stack-pane"); // Per trovarlo facilmente con CSS lookups
        return container;
    }

    /**
     * Crea il box dell'intestazione con titolo e timer
     */
    private VBox createHeaderBox() {
        VBox headerBox = new VBox(DEFAULT_SPACING);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setMinHeight(110);
        headerBox.setPadding(new Insets(PADDING_MEDIUM, 0, PADDING_LARGE, 0));

        // Crea il titolo con effetto luminoso
        Text title = new Text("SHIP ASSEMBLY PHASE");
        title.setFont(Font.font("System", FontWeight.BOLD, 32));
        title.setFill(Color.YELLOW);
        title.setStroke(Color.ORANGE);
        title.setStrokeWidth(1.5);

        // Aggiungi effetto luminoso e ombra migliorati
        DropShadow titleShadow = new DropShadow(15, Color.rgb(255, 150, 0, 0.8));
        Glow titleGlow = new Glow(0.8);
        titleShadow.setInput(titleGlow);
        title.setEffect(titleShadow);

        // Crea timer cosmico con stile migliorato
        HBox hourglassBox = new HBox(DEFAULT_SPACING);
        hourglassBox.setAlignment(Pos.CENTER);
        hourglassBox.setMinWidth(380);
        hourglassBox.setPadding(new Insets(PADDING_SMALL, PADDING_MEDIUM, PADDING_SMALL, PADDING_MEDIUM));
        hourglassBox.setStyle(
                "-fx-background-color: rgba(10, 20, 40, 0.7);" +
                        "-fx-background-radius: " + BORDER_RADIUS + ";" +
                        "-fx-border-color: rgba(100, 180, 255, 0.5);" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: " + BORDER_RADIUS + ";"
        );

        Label hourglassLabel = new Label("COSMIC TIMER:");
        hourglassLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        hourglassLabel.setTextFill(Color.LIGHTSKYBLUE);
        hourglassLabel.setEffect(new DropShadow(3, Color.BLUE));

        hourglassBar.setMinWidth(280);
        hourglassBar.setPrefWidth(300);
        HBox.setHgrow(hourglassBar, Priority.ALWAYS);
        hourglassBox.getChildren().addAll(hourglassLabel, hourglassBar);

        // Aggiungi titolo e timer all'intestazione
        headerBox.getChildren().addAll(title, hourglassBox);

        return headerBox;
    }

    /**
     * Crea il box della console di comando in basso
     */
    private HBox createCommandConsoleBox() {
        HBox commandsBox = new HBox(PADDING_LARGE);
        commandsBox.setAlignment(Pos.CENTER);
        commandsBox.setPadding(new Insets(PADDING_LARGE));
        commandsBox.setMinHeight(180);
        commandsBox.setPrefHeight(200);
        commandsBox.setMaxHeight(220);

        // Stile con accento verde per la console di comando
        commandsBox.setStyle(
                "-fx-background-color: rgba(15, 30, 15, 0.8);" +
                        "-fx-background-radius: " + BORDER_RADIUS + ";" +
                        "-fx-border-color: " + toRgbString(ACCENT_COLOR_QUATERNARY) + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: " + BORDER_RADIUS + ";" +
                        "-fx-spacing: " + PADDING_LARGE + ";"
        );

        // Aggiungi effetto luminoso e ombra migliorati
        DropShadow consoleShadow = new DropShadow(12, Color.rgb(30, 120, 30, 0.8));
        consoleShadow.setBlurType(BlurType.GAUSSIAN);
        commandsBox.setEffect(consoleShadow);

        // Aggiungi il pannello dei controlli
        commandsBox.getChildren().add(controlsPanel);
        HBox.setHgrow(controlsPanel, Priority.ALWAYS);

        return commandsBox;
    }

    /**
     * Crea un pannello migliorato con sfondo e bordo luminoso
     */
    private StackPane createEnhancedPanel(Node content) {
        // Crea sfondo del pannello migliorato con bordo luminoso
        Rectangle bgRect = new Rectangle();
        bgRect.setFill(Color.rgb(10, 20, 40, 0.85));
        bgRect.setStroke(Color.rgb(100, 150, 255, 0.7));
        bgRect.setStrokeWidth(1.5);
        bgRect.setArcWidth(BORDER_RADIUS * 2);
        bgRect.setArcHeight(BORDER_RADIUS * 2);

        // Aggiungi ombra interna per maggiore profondità
        InnerShadow innerShadow = new InnerShadow(BlurType.GAUSSIAN, Color.rgb(0, 0, 30, 0.7), 10, 0, 0, 0);
        bgRect.setEffect(innerShadow);

        // Aggiungi contenuto al pannello con margine
        StackPane panel = new StackPane(bgRect, content);
        panel.setMinSize(920, 650);

        // Collega dimensione del rettangolo a quella del pannello
        bgRect.widthProperty().bind(panel.widthProperty());
        bgRect.heightProperty().bind(panel.heightProperty());

        // Imposta margine attorno al contenuto
        StackPane.setMargin(content, new Insets(BORDER_RADIUS));

        return panel;
    }

    /**
     * Crea il pannello dei controlli
     */
    private VBox createControlsPanel() {
        VBox panel = new VBox(DEFAULT_SPACING);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(PADDING_MEDIUM));
        panel.setMinHeight(140);
        panel.setStyle(
                "-fx-background-color: rgba(10, 25, 10, 0.6);" +
                        "-fx-background-radius: " + BORDER_RADIUS + ";" +
                        "-fx-border-color: rgba(80, 180, 80, 0.5);" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: " + BORDER_RADIUS + ";"
        );

        // Titolo del pannello con stile migliorato
        Text controlsTitle = new Text("COMMAND CONSOLE");
        controlsTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        controlsTitle.setFill(Color.LIGHTGREEN);
        controlsTitle.setTextAlignment(TextAlignment.CENTER);

        // Aggiungi effetto luminoso
        Glow titleGlow = new Glow(0.6);
        DropShadow titleShadow = new DropShadow(5, Color.GREEN);
        titleShadow.setInput(titleGlow);
        controlsTitle.setEffect(titleShadow);

        // Contenitore per i controlli
        HBox mainControls = new HBox(DEFAULT_SPACING);
        mainControls.setAlignment(Pos.CENTER);
        mainControls.setSpacing(PADDING_LARGE);
        mainControls.setPadding(new Insets(PADDING_SMALL, 0, 0, 0));

        panel.getChildren().addAll(controlsTitle, mainControls);

        return panel;
    }

    /**
     * Aggiorna le animazioni in base alle dimensioni del contenitore
     */
    private void updateAnimations() {
        // Ottieni le dimensioni attuali del contenitore
        double containerWidth = mainContainer.getWidth();
        double containerHeight = mainContainer.getHeight();

        if (containerWidth <= 0 || containerHeight <= 0) {
            return; // Salta se le dimensioni non sono valide
        }

        // Limita il movimento delle animazioni in base alle dimensioni del contenitore
        double newMaxMovement = Math.min(containerWidth, containerHeight) * 0.05;

        // Aggiorna le animazioni per rispettare le nuove dimensioni del contenitore
        if (animation != null) {
            animation.stop();
            animation.getChildren().clear();

            Random random = new Random();

            for (Node element : animatedElements) {
                // Controlla se l'elemento è ancora entro i confini visibili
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

                // Riposiziona se fuori dall'area visibile
                if (elementX < 0 || elementY < 0 ||
                        elementX > containerWidth || elementY > containerHeight) {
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

                // Limita il movimento in base alle dimensioni del contenitore
                translate.setByX(random.nextDouble() * newMaxMovement - newMaxMovement/2);
                translate.setByY(random.nextDouble() * newMaxMovement - newMaxMovement/2);
                translate.setCycleCount(TranslateTransition.INDEFINITE);
                translate.setAutoReverse(true);

                // Aggiungi animazioni specifiche per elementi non circolari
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

                // Aggiungi effetto di dissolvenza ad alcuni elementi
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
    }

    /**
     * Aggiorna il pannello dei controlli in base al contesto attuale
     */
    private void updateControlsPanel() {
        // Ottieni il contenitore dei controlli principali
        HBox mainControls = (HBox) controlsPanel.getChildren().get(1);
        mainControls.getChildren().clear();
        mainControls.setSpacing(PADDING_LARGE);

        // Verifica se il giocatore ha un componente in mano
        Map<String, Object> handledComponent = (Map<String, Object>) gameGUI.getLocalModel().get("your_handled_component");
        boolean hasComponentInHand = handledComponent != null && !handledComponent.isEmpty();

        // Crea pannelli verticali per categorie di azioni
        VBox pickActions = createActionPanel("PICK ACTIONS", ACCENT_COLOR_PRIMARY);
        VBox placeActions = createActionPanel("PLACEMENT ACTIONS", ACCENT_COLOR_SECONDARY);
        VBox utilityActions = createActionPanel("UTILITY ACTIONS", ACCENT_COLOR_TERTIARY);
        VBox systemActions = createActionPanel("SYSTEM ACTIONS", Color.rgb(200, 50, 50));

        // Pulsanti per azioni di sistema comuni
        Button moveHourglassBtn = createStyledButton("Move Hourglass", "#DB4437");
        moveHourglassBtn.setOnAction(e -> onMoveHourglass());
        moveHourglassBtn.setPrefWidth(180);

        Button finishAssemblingBtn = createStyledButton("Finish Assembling", "#0F9D58");
        finishAssemblingBtn.setOnAction(e -> onFinishAssembling());
        finishAssemblingBtn.setPrefWidth(180);

        // Aggiungi pulsanti al pannello delle azioni di sistema
        systemActions.getChildren().addAll(
                moveHourglassBtn,
                finishAssemblingBtn
        );

        if (hasComponentInHand) {
            // Pulsanti per quando il giocatore ha un componente in mano
            Button placeComponentBtn = createStyledButton("Place Component", "#0F9D58");
            placeComponentBtn.setOnAction(e -> onPlaceComponent());
            placeComponentBtn.setPrefWidth(180);

            Button rotateComponentBtn = createStyledButton("Rotate Component", "#4285F4");
            rotateComponentBtn.setOnAction(e -> onRotateComponent());
            rotateComponentBtn.setPrefWidth(180);

            Button throwComponentBtn = createStyledButton("Throw Component", "#DB4437");
            throwComponentBtn.setOnAction(e -> onThrowComponent());
            throwComponentBtn.setPrefWidth(180);

            Button setBookedBtn = createStyledButton("Book Component", "#F4B400");
            setBookedBtn.setOnAction(e -> onBookComponent());
            setBookedBtn.setPrefWidth(180);

            Button pickComponentBtn = createStyledButton("Pick Component", "#4285F4");
            pickComponentBtn.setOnAction(e -> gameGUI.processCommand("pickComponent"));
            pickComponentBtn.setPrefWidth(180);

            // Organizza i pulsanti per categoria
            pickActions.getChildren().add(pickComponentBtn);

            placeActions.getChildren().addAll(
                    placeComponentBtn,
                    rotateComponentBtn
            );

            utilityActions.getChildren().addAll(
                    throwComponentBtn,
                    setBookedBtn
            );

            // Aggiungi tutte le categorie di azioni al pannello dei controlli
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
            // Pulsanti per quando il giocatore non ha un componente in mano
            Button pickComponentBtn = createStyledButton("Pick Component", "#4285F4");
            pickComponentBtn.setOnAction(e -> gameGUI.processCommand("pickComponent"));
            pickComponentBtn.setPrefWidth(180);

            Button pickFlippedBtn = createStyledButton("Pick Flipped", "#4285F4");
            pickFlippedBtn.setOnAction(e -> onPickFlippedComponent());
            pickFlippedBtn.setPrefWidth(180);

            Button pickFromShipBtn = createStyledButton("Pick From Ship", "#0F9D58");
            pickFromShipBtn.setOnAction(e -> onPickFromShip());
            pickFromShipBtn.setPrefWidth(180);

            Button pickBookedBtn = createStyledButton("Pick Booked", "#F4B400");
            pickBookedBtn.setOnAction(e -> onPickBooked());
            pickBookedBtn.setPrefWidth(180);

            Button rotateShipCompBtn = createStyledButton("Rotate Ship Comp", "#4285F4");
            rotateShipCompBtn.setOnAction(e -> onRotateShipBoardComponent());
            rotateShipCompBtn.setPrefWidth(180);

            Button checkPileBtn = createStyledButton("Check Card Pile", "#7B1FA2");
            checkPileBtn.setOnAction(e -> onCheckCardPile());
            checkPileBtn.setPrefWidth(180);

            // Organizza i pulsanti per categoria
            pickActions.getChildren().addAll(
                    pickComponentBtn,
                    pickFlippedBtn,
                    pickBookedBtn
            );

            placeActions.getChildren().addAll(
                    pickFromShipBtn,
                    rotateShipCompBtn
            );

            utilityActions.getChildren().add(checkPileBtn);

            // Aggiungi tutte le categorie di azioni al pannello dei controlli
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

    /**
     * Crea un pannello per le azioni
     */
    private VBox createActionPanel(String title, Color accentColor) {
        VBox panel = new VBox(PADDING_SMALL);
        panel.setAlignment(Pos.CENTER);
        panel.setPrefWidth(220);
        panel.setMinWidth(200);
        panel.setStyle(
                "-fx-background-color: rgba(10, 20, 30, 0.4);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: " + toRgbString(accentColor.deriveColor(0, 1, 1, 0.5)) + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;" +
                        "-fx-padding: 8 5 8 5;"
        );

        // Testo del titolo con colore di accento
        Text titleText = new Text(title);
        titleText.setFont(Font.font("System", FontWeight.BOLD, 14));
        titleText.setFill(accentColor.brighter());
        titleText.setEffect(new DropShadow(3, accentColor.darker()));

        panel.getChildren().add(titleText);

        return panel;
    }

    /**
     * Crea un separatore verticale
     */
    private Separator createVerticalSeparator() {
        Separator separator = new Separator();
        separator.setOrientation(Orientation.VERTICAL);
        separator.setStyle(
                "-fx-background-color: rgba(120, 200, 120, 0.3);" +
                        "-fx-opacity: 0.8;" +
                        "-fx-padding: 1;" +
                        "-fx-min-height: 130;" +
                        "-fx-pref-height: 140;" +
                        "-fx-max-height: 150;"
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

        // Assicura una corretta spaziatura dei componenti dopo gli aggiornamenti
        Platform.runLater(this::applyFixedSpacing);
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
        // Aggiorna i controlli in base a se il giocatore ha un componente in mano
        updateControlsPanel();
    }

    public void updateHourglassPosition() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        int position = (int) localModel.getOrDefault("hourglass_position", 0);
        int maxPosition = 8; // Supponiamo che il massimo sia 8
        double progress = (double) position / maxPosition;

        // Aggiorna la barra di progresso
        hourglassBar.setProgress(progress);

        // Cambia colore in base al progresso (più urgente quando il tempo sta finendo)
        if (progress > 0.75) {
            hourglassBar.setStyle(
                    "-fx-accent: #F44336;" +  // Rosso quando quasi alla fine
                            "-fx-control-inner-background: rgba(15, 25, 55, 0.6);" +
                            "-fx-background-radius: 10;" +
                            "-fx-border-radius: 10;" +
                            "-fx-border-color: rgba(244, 67, 54, 0.6);" +
                            "-fx-border-width: 1;"
            );
        } else if (progress > 0.5) {
            hourglassBar.setStyle(
                    "-fx-accent: #FF9800;" +  // Arancione a metà
                            "-fx-control-inner-background: rgba(15, 25, 55, 0.6);" +
                            "-fx-background-radius: 10;" +
                            "-fx-border-radius: 10;" +
                            "-fx-border-color: rgba(255, 152, 0, 0.6);" +
                            "-fx-border-width: 1;"
            );
        } else {
            hourglassBar.setStyle(
                    "-fx-accent: " + toRgbString(ACCENT_COLOR_TERTIARY) + ";" +  // Predefinito giallo/ambra
                            "-fx-control-inner-background: rgba(15, 25, 55, 0.6);" +
                            "-fx-background-radius: 10;" +
                            "-fx-border-radius: 10;" +
                            "-fx-border-color: rgba(255, 180, 0, 0.6);" +
                            "-fx-border-width: 1;"
            );
        }
    }

    // Gestori azioni per i pulsanti
    private void onPickComponent() {
        showEnhancedCoordinateDialog("Pick Component", "Enter coordinates to pick a component", (x, y) -> {
            gameGUI.processCommand("pickComponent", x, y);
        });
    }

    private void onPlaceComponent() {
        showEnhancedCoordinateDialog("Place Component", "Enter coordinates to place the component", (x, y) -> {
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
        showEnhancedIndexDialog("Pick Booked Component", "Enter the index of the booked component to pick", index -> {
            gameGUI.processCommand("pickComponentFromBookedComponents", index);
        });
    }

    private void onPickFromShip() {
        showEnhancedCoordinateDialog("Pick From Ship", "Enter coordinates on your ship to pick from", (x, y) -> {
            gameGUI.processCommand("pickComponentFromShipBoard", x, y);
        });
    }

    private void onMoveHourglass() {
        gameGUI.processCommand("moveHourGlass");
    }

    private void onFinishAssembling() {
        List<String> players = (List<String>) gameGUI.getLocalModel().getOrDefault("players", new ArrayList<>());
        int playerCount = players.size();

        showEnhancedIndexDialog("Finish Assembling",
                "Enter your desired position (1-" + playerCount + ")",
                position -> {
                    gameGUI.processCommand("finishAssembling", position);
                });
    }

    private void onPickFlippedComponent() {
        showEnhancedCoordinateDialog("Pick Flipped Component", "Enter coordinates to pick a flipped component", (x, y) -> {
            gameGUI.processCommand("pickFlippedComponent", x, y);
        });
    }

    private void onRotateShipBoardComponent() {
        showEnhancedCoordinateDialog("Rotate Ship Board Component", "Enter coordinates of the component to rotate", (x, y) -> {
            gameGUI.processCommand("rotateShipBoardComponent", x, y);
        });
    }

    private void onCheckCardPile() {
        showEnhancedIndexDialog("Check Card Pile", "Enter the index of the pile to check (2-4)", index -> {
            gameGUI.processCommand("checkCardPile", index);
        });
    }

    // Dialog migliorati con stile elaborato
    private void showEnhancedCoordinateDialog(String title, String headerText, CoordinateHandler handler) {
        Dialog<Pair<Integer, Integer>> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(headerText);

        // Applica stile a tema spaziale al dialog
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStyleClass().add("dialog-pane");
        dialogPane.setStyle(
                "-fx-background-color: rgba(15, 25, 55, 0.95);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: " + toRgbString(ACCENT_COLOR_PRIMARY) + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 20;" +
                        "-fx-padding: 20;"
        );

        // Aggiungi effetto luminoso al dialog
        DropShadow dialogShadow = new DropShadow(15, Color.rgb(41, 182, 246, 0.8));
        dialogShadow.setBlurType(BlurType.GAUSSIAN);
        dialogPane.setEffect(dialogShadow);

        // Stile testuale dell'intestazione migliorato
        Text headerTextNode = new Text(headerText);
        headerTextNode.setFont(Font.font("System", FontWeight.BOLD, 16));
        headerTextNode.setFill(Color.LIGHTBLUE);

        Glow textGlow = new Glow(0.5);
        DropShadow textShadow = new DropShadow(5, Color.BLUE);
        textShadow.setInput(textGlow);
        headerTextNode.setEffect(textShadow);

        // Contenitore intestazione personalizzato
        VBox headerBox = new VBox(10);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.getChildren().add(headerTextNode);
        headerBox.setPadding(new Insets(10, 0, 20, 0));
        dialogPane.setHeader(headerBox);

        // Tipi di pulsanti
        ButtonType actionButtonType = new ButtonType(title.split(" ")[0], ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(actionButtonType, ButtonType.CANCEL);

        // Griglia di input con stile migliorato
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20, 20, 10, 10));
        grid.setAlignment(Pos.CENTER);

        // Campi di input stilizzati
        TextField xField = createStyledTextField("X");
        TextField yField = createStyledTextField("Y");

        // Etichette con stile coerente
        Label xLabel = new Label("X Coordinate:");
        xLabel.setTextFill(Color.LIGHTBLUE);
        xLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));

        Label yLabel = new Label("Y Coordinate:");
        yLabel.setTextFill(Color.LIGHTBLUE);
        yLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));

        // Aggiungi alla griglia
        grid.add(xLabel, 0, 0);
        grid.add(xField, 1, 0);
        grid.add(yLabel, 0, 1);
        grid.add(yField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        // Stile pulsanti
        Button okButton = (Button) dialog.getDialogPane().lookupButton(actionButtonType);
        okButton.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #64B5F6, #2196F3, #1976D2);" +
                        "-fx-background-radius: 15;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #90CAF9;" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 15;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 8 20 8 20;"
        );
        okButton.setEffect(new DropShadow(5, Color.rgb(0, 100, 200, 0.7)));

        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
        cancelButton.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #757575, #616161, #424242);" +
                        "-fx-background-radius: 15;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #9E9E9E;" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 15;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 8 20 8 20;"
        );
        cancelButton.setEffect(new DropShadow(5, Color.rgb(0, 0, 0, 0.5)));

        // Converti il risultato del dialog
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

        // Mostra dialog ed elabora risultato
        Optional<Pair<Integer, Integer>> result = dialog.showAndWait();
        result.ifPresent(pair -> {
            handler.handle(pair.getKey(), pair.getValue());
        });
    }

    private void showEnhancedIndexDialog(String title, String headerText, IndexHandler handler) {
        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(headerText);

        // Applica stile a tema spaziale al dialog
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStyleClass().add("dialog-pane");
        dialogPane.setStyle(
                "-fx-background-color: rgba(15, 25, 55, 0.95);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: " + toRgbString(ACCENT_COLOR_TERTIARY) + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 20;" +
                        "-fx-padding: 20;"
        );

        // Aggiungi effetto luminoso al dialog
        DropShadow dialogShadow = new DropShadow(15, Color.rgb(255, 160, 0, 0.8));
        dialogShadow.setBlurType(BlurType.GAUSSIAN);
        dialogPane.setEffect(dialogShadow);

        // Stile testuale dell'intestazione migliorato
        Text headerTextNode = new Text(headerText);
        headerTextNode.setFont(Font.font("System", FontWeight.BOLD, 16));
        headerTextNode.setFill(Color.LIGHTYELLOW);

        Glow textGlow = new Glow(0.5);
        DropShadow textShadow = new DropShadow(5, Color.ORANGE);
        textShadow.setInput(textGlow);
        headerTextNode.setEffect(textShadow);

        // Contenitore intestazione personalizzato
        VBox headerBox = new VBox(10);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.getChildren().add(headerTextNode);
        headerBox.setPadding(new Insets(10, 0, 20, 0));
        dialogPane.setHeader(headerBox);

        // Tipi di pulsanti
        ButtonType actionButtonType = new ButtonType(title.split(" ")[0], ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(actionButtonType, ButtonType.CANCEL);

        // Griglia di input con stile migliorato
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20, 20, 10, 10));
        grid.setAlignment(Pos.CENTER);

        // Campo di input stilizzato
        TextField indexField = createStyledTextField("Value");
        indexField.setPrefWidth(100);

        // Etichetta con stile coerente
        Label indexLabel = new Label("Value:");
        indexLabel.setTextFill(Color.LIGHTYELLOW);
        indexLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));

        // Aggiungi alla griglia
        grid.add(indexLabel, 0, 0);
        grid.add(indexField, 1, 0);

        dialog.getDialogPane().setContent(grid);

        // Stile pulsanti
        Button okButton = (Button) dialog.getDialogPane().lookupButton(actionButtonType);
        okButton.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #FFB74D, #FF9800, #F57C00);" +
                        "-fx-background-radius: 15;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #FFCC80;" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 15;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 8 20 8 20;"
        );
        okButton.setEffect(new DropShadow(5, Color.rgb(200, 100, 0, 0.7)));

        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
        cancelButton.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #757575, #616161, #424242);" +
                        "-fx-background-radius: 15;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #9E9E9E;" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 15;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 8 20 8 20;"
        );
        cancelButton.setEffect(new DropShadow(5, Color.rgb(0, 0, 0, 0.5)));

        // Converti il risultato del dialog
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

        // Mostra dialog ed elabora risultato
        Optional<Integer> result = dialog.showAndWait();
        result.ifPresent(handler::handle);
    }

    /**
     * Crea un campo di testo stilizzato in modo coerente
     */
    private TextField createStyledTextField(String promptText) {
        TextField field = new TextField();
        field.setPromptText(promptText);
        field.setPrefWidth(150);
        field.setPrefHeight(35);
        field.setStyle(
                "-fx-background-color: rgba(30, 40, 70, 0.8);" +
                        "-fx-text-fill: white;" +
                        "-fx-prompt-text-fill: lightgray;" +
                        "-fx-border-color: rgba(100, 180, 255, 0.6);" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 5 10 5 10;" +
                        "-fx-font-size: 14px;"
        );

        // Aggiungi effetto luminoso interno quando focalizzato
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                field.setStyle(
                        "-fx-background-color: rgba(40, 60, 100, 0.8);" +
                                "-fx-text-fill: white;" +
                                "-fx-prompt-text-fill: lightgray;" +
                                "-fx-border-color: rgba(150, 200, 255, 0.8);" +
                                "-fx-border-width: 2;" +
                                "-fx-border-radius: 8;" +
                                "-fx-background-radius: 8;" +
                                "-fx-padding: 5 10 5 10;" +
                                "-fx-font-size: 14px;"
                );
                field.setEffect(new InnerShadow(BlurType.GAUSSIAN, Color.rgb(100, 150, 255, 0.5), 5, 0, 0, 0));
            } else {
                field.setStyle(
                        "-fx-background-color: rgba(30, 40, 70, 0.8);" +
                                "-fx-text-fill: white;" +
                                "-fx-prompt-text-fill: lightgray;" +
                                "-fx-border-color: rgba(100, 180, 255, 0.6);" +
                                "-fx-border-width: 1;" +
                                "-fx-border-radius: 8;" +
                                "-fx-background-radius: 8;" +
                                "-fx-padding: 5 10 5 10;" +
                                "-fx-font-size: 14px;"
                );
                field.setEffect(null);
            }
        });

        return field;
    }

    /**
     * Converti un colore in stringa RGB per uso negli stili
     */
    private String toRgbString(Color color) {
        return String.format("rgba(%d, %d, %d, %.1f)",
                (int)(color.getRed() * 255),
                (int)(color.getGreen() * 255),
                (int)(color.getBlue() * 255),
                color.getOpacity());
    }

    // Interfacce per gestori di dialog
    private interface CoordinateHandler {
        void handle(int x, int y);
    }

    private interface IndexHandler {
        void handle(int index);
    }

    // Metodo di pulizia per fermare le animazioni quando il componente non è più necessario
    public void cleanup() {
        if (animation != null) {
            animation.stop();
        }
    }
}