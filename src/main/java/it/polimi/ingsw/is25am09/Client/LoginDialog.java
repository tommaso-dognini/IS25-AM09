package it.polimi.ingsw.is25am09.Client;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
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
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

public class LoginDialog {
    private final Dialog<String> dialog;
    private final TextField nameField;
    private String errorMessage = null;
    private final List<Node> animatedElements = new ArrayList<>();
    private ParallelTransition animation;

    public LoginDialog() {
        dialog = new Dialog<>();
        dialog.setTitle("Galaxy Trucker - Login");

        // Utilizziamo un dialogPane standard
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setPrefSize(500, 400);
        
        // Importante: non aggiungiamo ButtonTypes qui, creeremo i nostri bottoni custom
        
        // Crea un contenitore principale con StackPane
        StackPane root = new StackPane();
        root.setPadding(new Insets(0));

        // Sfondo spaziale
        Region spaceBackground = createSpaceBackground();
        root.getChildren().add(spaceBackground);

        // Elementi animati
        Pane spaceElements = createSpaceElements();
        root.getChildren().add(spaceElements);

        // Contenitore principale per il contenuto
        VBox mainContent = new VBox(20);
        mainContent.setAlignment(Pos.CENTER);
        mainContent.setPadding(new Insets(30));
        mainContent.setMaxWidth(450);
        mainContent.setMaxHeight(370);  // Aumentato per fare spazio ai bottoni custom

        // Creiamo il pannello semi-trasparente
        Rectangle bgRect = new Rectangle(450, 370);
        bgRect.setArcWidth(30);
        bgRect.setArcHeight(30);
        bgRect.setFill(Color.rgb(20, 30, 60, 0.85));
        bgRect.setStroke(Color.LIGHTBLUE);
        bgRect.setStrokeWidth(2);
        bgRect.setEffect(new DropShadow(15, Color.BLUE));

        // Contenitore per il pannello e il contenuto
        StackPane contentWithBg = new StackPane(bgRect, mainContent);
        StackPane.setMargin(mainContent, new Insets(20));
        root.getChildren().add(contentWithBg);

        // Titolo
        HBox titleContainer = createTitleContainer();
        mainContent.getChildren().add(titleContainer);

        // Area del form
        GridPane formGrid = new GridPane();
        formGrid.setHgap(15);
        formGrid.setVgap(10);
        formGrid.setAlignment(Pos.CENTER);

        // Etichetta del nome
        Label nameLabel = new Label("ASTRONAUT NAME:");
        nameLabel.setTextFill(Color.LIGHTBLUE);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        nameLabel.setEffect(new DropShadow(3, Color.BLUE));

        // Campo di testo personalizzato
        nameField = createStylizedTextField();

        // Configura la griglia
        formGrid.add(nameLabel, 0, 0);
        formGrid.add(nameField, 0, 1);

        // Messaggio di benvenuto
        Text welcomeText = new Text("Enter your name to begin your cosmic adventure!");
        welcomeText.setFont(Font.font("System", FontWeight.NORMAL, 14));
        welcomeText.setFill(Color.WHITE);
        welcomeText.setTextAlignment(TextAlignment.CENTER);

        // Messaggio di errore
        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.ORANGE);
        errorLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(350);
        errorLabel.setTextAlignment(TextAlignment.CENTER);
        errorLabel.setVisible(false);

        // Contenitore per i bottoni personalizzati
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);
        
        // Riferimento al risultato del dialogo
        AtomicReference<String> resultRef = new AtomicReference<>(null);
        
        // Creiamo bottoni personalizzati
        Region launchButton = createCustomButton("LAUNCH", Color.rgb(76, 175, 80), Color.rgb(46, 125, 50));
        Region abortButton = createCustomButton("ABORT", Color.rgb(244, 67, 54), Color.rgb(198, 40, 40));
        
        // Inizialmente il bottone di lancio è disabilitato
        launchButton.setOpacity(0.5);
        launchButton.setDisable(true);
        
        // Azioni per i bottoni
        launchButton.setOnMouseClicked(e -> {
            if (!launchButton.isDisable()) {
                resultRef.set(nameField.getText().trim());
                dialog.setResult(nameField.getText().trim());
                dialog.close();
            }
        });
        
        abortButton.setOnMouseClicked(e -> {
            resultRef.set(null);
            dialog.setResult(null);
            dialog.close();
        });
        
        // Validazione del campo nome
        nameField.textProperty().addListener((observable, oldValue, newValue) -> {
            boolean isEmpty = newValue.trim().isEmpty();
            launchButton.setDisable(isEmpty);
            launchButton.setOpacity(isEmpty ? 0.5 : 1.0);
        });
        
        buttonBox.getChildren().addAll(launchButton, abortButton);
        
        // Aggiungi i componenti al contenuto principale
        mainContent.getChildren().addAll(
                welcomeText,
                formGrid,
                errorLabel,
                buttonBox
        );

        // Focus iniziale sul campo di testo
        Platform.runLater(() -> nameField.requestFocus());

        // Mostra il messaggio di errore se presente
        if (errorMessage != null) {
            errorLabel.setText(errorMessage);
            errorLabel.setVisible(true);
        }

        // Imposta il contenuto del dialogPane
        dialogPane.setContent(root);
        
        // Stile del dialog per renderlo trasparente
        dialogPane.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-effect: dropshadow(gaussian, rgba(0, 100, 255, 0.4), 20, 0, 0, 0);"
        );

        // Avvia le animazioni
        startAnimations();
        
        // Configura il convertitore di risultato
        dialog.setResultConverter(buttonType -> resultRef.get());
    }

    private Region createCustomButton(String text, Color baseColor, Color darkColor) {
        // Crea un contenitore per il bottone
        StackPane button = new StackPane();
        button.setPrefSize(150, 40);
        button.setCursor(javafx.scene.Cursor.HAND);
        
        // Sfondo del bottone
        Rectangle background = new Rectangle(150, 40);
        background.setArcWidth(40);
        background.setArcHeight(40);
        
        // Crea il gradiente di base
        Stop[] stops = new Stop[] {
                new Stop(0, baseColor),
                new Stop(1, darkColor)
        };
        LinearGradient gradient = new LinearGradient(0, 0, 0, 1, true, null, stops);
        background.setFill(gradient);
        background.setStroke(baseColor.brighter());
        background.setStrokeWidth(2);
        
        // Testo del bottone
        Text buttonText = new Text(text);
        buttonText.setFont(Font.font("System", FontWeight.BOLD, 14));
        buttonText.setFill(Color.WHITE);
        buttonText.setEffect(new DropShadow(3, Color.BLACK));
        
        // Aggiungi gli elementi al contenitore
        button.getChildren().addAll(background, buttonText);
        
        // Effetti di hover
        button.setOnMouseEntered(e -> {
            if (!button.isDisabled()) {
                Stop[] hoverStops = new Stop[] {
                        new Stop(0, baseColor.brighter()),
                        new Stop(1, darkColor.brighter())
                };
                background.setFill(new LinearGradient(0, 0, 0, 1, true, null, hoverStops));
                background.setStroke(baseColor.brighter().brighter());
                button.setEffect(new DropShadow(10, baseColor));
            }
        });
        
        button.setOnMouseExited(e -> {
            if (!button.isDisabled()) {
                background.setFill(gradient);
                background.setStroke(baseColor.brighter());
                button.setEffect(null);
            }
        });
        
        button.setOnMousePressed(e -> {
            if (!button.isDisabled()) {
                Stop[] pressedStops = new Stop[] {
                        new Stop(0, darkColor),
                        new Stop(1, baseColor)
                };
                background.setFill(new LinearGradient(0, 0, 0, 1, true, null, pressedStops));
                buttonText.setTranslateY(2);
            }
        });
        
        button.setOnMouseReleased(e -> {
            if (!button.isDisabled()) {
                background.setFill(gradient);
                buttonText.setTranslateY(0);
            }
        });
        
        return button;
    }

    private Region createSpaceBackground() {
        // Create a deep space gradient background
        Region background = new Region();
        background.setPrefSize(500, 400);

        Stop[] stops = new Stop[] {
                new Stop(0, Color.rgb(10, 10, 40)),
                new Stop(0.5, Color.rgb(20, 20, 70)),
                new Stop(1, Color.rgb(5, 5, 30))
        };

        LinearGradient gradient = new LinearGradient(0, 0, 1, 1, true, null, stops);
        background.setBackground(new Background(new BackgroundFill(gradient, new CornerRadii(15), Insets.EMPTY)));

        return background;
    }

    private Pane createSpaceElements() {
        Pane elementsPane = new Pane();
        elementsPane.setPrefSize(500, 400);
        Random random = new Random();

        // Add stars
        for (int i = 0; i < 50; i++) {
            Circle star = new Circle(
                    random.nextDouble() * 500,
                    random.nextDouble() * 400,
                    random.nextDouble() * 1.5 + 0.5
            );

            star.setFill(Color.WHITE);
            star.setOpacity(random.nextDouble() * 0.7 + 0.3);

            elementsPane.getChildren().add(star);

            // Animate larger stars
            if (star.getRadius() > 1.0) {
                animatedElements.add(star);
            }
        }

        // Add some cosmic elements in galaxy trucker style
        Color[] themeColors = {
                Color.rgb(255, 215, 0, 0.8),  // Gold
                Color.rgb(255, 165, 0, 0.8),  // Orange
                Color.rgb(135, 206, 250, 0.8), // Light blue
                Color.rgb(50, 205, 50, 0.8),  // Lime green
                Color.rgb(255, 105, 180, 0.8) // Pink
        };

        // Add some decorative shapes
        for (int i = 0; i < 8; i++) {
            Node element;

            if (random.nextBoolean()) {
                Rectangle rect = new Rectangle(
                        random.nextDouble() * 450 + 25,
                        random.nextDouble() * 350 + 25,
                        random.nextDouble() * 15 + 5,
                        random.nextDouble() * 15 + 5
                );

                rect.setArcWidth(5);
                rect.setArcHeight(5);
                rect.setRotate(random.nextDouble() * 360);

                if (random.nextBoolean()) {
                    rect.setFill(Color.TRANSPARENT);
                    rect.setStroke(themeColors[random.nextInt(themeColors.length)]);
                    rect.setStrokeWidth(2);
                } else {
                    rect.setFill(themeColors[random.nextInt(themeColors.length)]);
                }

                element = rect;
            } else {
                Circle circle = new Circle(
                        random.nextDouble() * 450 + 25,
                        random.nextDouble() * 350 + 25,
                        random.nextDouble() * 8 + 3
                );

                if (random.nextBoolean()) {
                    circle.setFill(Color.TRANSPARENT);
                    circle.setStroke(themeColors[random.nextInt(themeColors.length)]);
                    circle.setStrokeWidth(2);
                } else {
                    circle.setFill(themeColors[random.nextInt(themeColors.length)]);
                }

                element = circle;
            }

            elementsPane.getChildren().add(element);
            animatedElements.add(element);
        }

        return elementsPane;
    }

    private void startAnimations() {
        animation = new ParallelTransition();
        Random random = new Random();

        for (Node element : animatedElements) {
            // Create a floating motion
            TranslateTransition translate = new TranslateTransition(
                    Duration.seconds(random.nextDouble() * 15 + 10),
                    element
            );
            translate.setByX(random.nextDouble() * 30 - 15);
            translate.setByY(random.nextDouble() * 30 - 15);
            translate.setCycleCount(TranslateTransition.INDEFINITE);
            translate.setAutoReverse(true);

            // Create a rotation for non-circle elements
            if (!(element instanceof Circle)) {
                RotateTransition rotate = new RotateTransition(
                        Duration.seconds(random.nextDouble() * 20 + 15),
                        element
                );
                rotate.setByAngle(random.nextDouble() * 360 - 180);
                rotate.setCycleCount(RotateTransition.INDEFINITE);
                rotate.setAutoReverse(true);

                animation.getChildren().add(rotate);
            }

            // Create a fade effect for some elements
            if (random.nextBoolean()) {
                FadeTransition fade = new FadeTransition(
                        Duration.seconds(random.nextDouble() * 5 + 3),
                        element
                );
                fade.setFromValue(element.getOpacity());
                fade.setToValue(Math.max(0.3, element.getOpacity() - 0.3));
                fade.setCycleCount(FadeTransition.INDEFINITE);
                fade.setAutoReverse(true);

                animation.getChildren().add(fade);
            }

            animation.getChildren().add(translate);
        }

        animation.play();
    }

    private HBox createTitleContainer() {
        HBox titleBox = new HBox(10);
        titleBox.setAlignment(Pos.CENTER);

        Text titleText = new Text("GALAXY TRUCKER");
        titleText.setFont(Font.font("System", FontWeight.BOLD, 28));
        titleText.setFill(Color.YELLOW);
        titleText.setStroke(Color.ORANGE);
        titleText.setStrokeWidth(1.5);

        DropShadow glow = new DropShadow();
        glow.setColor(Color.rgb(255, 150, 0));
        glow.setRadius(15);
        titleText.setEffect(glow);

        titleBox.getChildren().add(titleText);

        return titleBox;
    }

    private TextField createStylizedTextField() {
        TextField field = new TextField();
        field.setPrefWidth(300);
        field.setPrefHeight(40);
        field.setPromptText("Enter your astronaut name");

        // Apply custom styling
        field.setStyle(
                "-fx-background-color: rgba(0, 20, 50, 0.7);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #29B6F6;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 10;" +
                        "-fx-text-fill: white;" +
                        "-fx-prompt-text-fill: lightgray;" +
                        "-fx-font-size: 14px;" +
                        "-fx-padding: 8;"
        );

        // Add an inner glow effect when focused
        field.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
            if (isFocused) {
                field.setStyle(
                        "-fx-background-color: rgba(0, 30, 60, 0.7);" +
                                "-fx-background-radius: 10;" +
                                "-fx-border-color: #40C4FF;" +
                                "-fx-border-width: 2;" +
                                "-fx-border-radius: 10;" +
                                "-fx-text-fill: white;" +
                                "-fx-prompt-text-fill: lightgray;" +
                                "-fx-font-size: 14px;" +
                                "-fx-padding: 8;" +
                                "-fx-effect: dropshadow(gaussian, #40C4FF, 10, 0, 0, 0);"
                );
            } else {
                field.setStyle(
                        "-fx-background-color: rgba(0, 20, 50, 0.7);" +
                                "-fx-background-radius: 10;" +
                                "-fx-border-color: #29B6F6;" +
                                "-fx-border-width: 2;" +
                                "-fx-border-radius: 10;" +
                                "-fx-text-fill: white;" +
                                "-fx-prompt-text-fill: lightgray;" +
                                "-fx-font-size: 14px;" +
                                "-fx-padding: 8;"
                );
            }
        });

        return field;
    }

    public Optional<String> showAndWait() {
        Optional<String> result = dialog.showAndWait();
        // Clean up animations
        if (animation != null) {
            animation.stop();
        }
        return result;
    }

    public void setErrorMessage(String message) {
        this.errorMessage = message;
        // If dialog is already created, find error label and update
        if (dialog != null && dialog.getDialogPane() != null) {
            dialog.getDialogPane().lookupAll(".label").stream()
                    .filter(node -> node instanceof Label &&
                            ((Label) node).getTextFill() != null &&
                            ((Label) node).getTextFill().equals(Color.ORANGE))
                    .findFirst()
                    .ifPresent(label -> {
                        ((Label) label).setText(message);
                        label.setVisible(message != null && !message.isEmpty());
                    });
        }
    }
}