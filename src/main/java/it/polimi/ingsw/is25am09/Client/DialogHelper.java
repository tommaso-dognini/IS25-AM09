package it.polimi.ingsw.is25am09.Client;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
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
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Utility class to create space-themed dialogs for Galaxy Trucker
 */
public class DialogHelper {
    private static final Color TEXT_COLOR = Color.LIGHTBLUE;
    private static final Color HIGHLIGHT_COLOR = Color.YELLOW;
    private static final Color ERROR_COLOR = Color.rgb(255, 80, 80);
    private static final String BASE_FONT = "System";

    /**
     * Shows a styled error dialog
     * @param title The title of the error dialog
     * @param message The error message
     */
    public static void showErrorDialog(String title, String message) {
        showStyledDialog(
                title,
                message,
                ERROR_COLOR,
                new ButtonType("OK", ButtonBar.ButtonData.OK_DONE),
                null
        );
    }

    /**
     * Shows a stylized waiting dialog
     * @param title The title of the waiting dialog
     * @param message The waiting message
     * @param cancelCallback Callback for when the dialog is cancelled/closed
     * @return A callback to close the dialog and report success
     */
    public static Consumer<Boolean> showWaitingDialog(String title, String message, Runnable cancelCallback) {
        AtomicBoolean dialogResult = new AtomicBoolean(false);
        Stage dialogStage = createStyledWaitingDialog(title, message, dialogResult, cancelCallback);
        dialogStage.show();

        // Return a callback function that can be used to close the dialog with a result
        return (success) -> {
            dialogResult.set(success);
            Platform.runLater(dialogStage::close);
        };
    }

    /**
     * Shows a styled dialog with the given parameters
     * @param title Dialog title
     * @param message Dialog message
     * @param accentColor Accent color for the dialog
     * @param primaryButton Primary button (OK, YES, etc.)
     * @param secondaryButton Secondary button (CANCEL, NO, etc.) or null if not needed
     * @return True if the primary button was clicked, false otherwise
     */
    public static boolean showStyledDialog(
            String title,
            String message,
            Color accentColor,
            ButtonType primaryButton,
            ButtonType secondaryButton) {

        // Create a custom dialog using JavaFX Stage
        Stage dialogStage = new Stage();
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle(title);
        dialogStage.initStyle(StageStyle.UNDECORATED);

        // Create dialog content
        VBox dialogVbox = createDialogContent(title, message, accentColor);

        // Create button bar
        HBox buttonBar = new HBox(20);
        buttonBar.setAlignment(Pos.CENTER);
        buttonBar.setPadding(new Insets(20, 10, 20, 10));

        // Result variable
        AtomicBoolean result = new AtomicBoolean(false);

        // Create primary button
        Button primaryBtn = createStyledButton(
                primaryButton.getText(),
                Color.rgb(0, 150, 0),
                event -> {
                    result.set(true);
                    dialogStage.close();
                }
        );

        buttonBar.getChildren().add(primaryBtn);

        // Add secondary button if provided
        if (secondaryButton != null) {
            Button secondaryBtn = createStyledButton(
                    secondaryButton.getText(),
                    Color.rgb(150, 0, 0),
                    event -> {
                        result.set(false);
                        dialogStage.close();
                    }
            );
            buttonBar.getChildren().add(secondaryBtn);
        }

        // Add the button bar to the dialog content
        dialogVbox.getChildren().add(buttonBar);

        // Create animated background
        StackPane dialogRoot = createAnimatedDialogBackground(dialogVbox);

        // Final setup
        Scene dialogScene = new Scene(dialogRoot, 450, 250);
        dialogScene.setFill(Color.TRANSPARENT);
        dialogStage.setScene(dialogScene);

        // Set focus on primary button
        Platform.runLater(primaryBtn::requestFocus);

        // Show and wait for result
        dialogStage.showAndWait();

        return result.get();
    }

    /**
     * Creates a waiting dialog with animation
     */
    private static Stage createStyledWaitingDialog(
            String title,
            String message,
            AtomicBoolean result,
            Runnable cancelCallback) {

        Stage dialogStage = new Stage();
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle(title);
        dialogStage.initStyle(StageStyle.UNDECORATED);

        // Create dialog content
        VBox dialogVbox = createDialogContent(title, message, Color.rgb(0, 150, 200));

        // Create loading animation
        HBox loadingContainer = new HBox(20);
        loadingContainer.setAlignment(Pos.CENTER);
        loadingContainer.setPadding(new Insets(10));

        // Add animated loading indicator
        Pane loadingAnimation = createLoadingAnimation();
        loadingContainer.getChildren().add(loadingAnimation);

        // Add cancel button
        Button cancelButton = createStyledButton(
                "CANCEL",
                Color.rgb(150, 0, 0),
                event -> {
                    result.set(false);
                    dialogStage.close();
                    if (cancelCallback != null) {
                        cancelCallback.run();
                    }
                }
        );

        loadingContainer.getChildren().add(cancelButton);

        // Add the loading animation to the dialog content
        dialogVbox.getChildren().add(loadingContainer);

        // Create animated background
        StackPane dialogRoot = createAnimatedDialogBackground(dialogVbox);

        // Add window close handler
        dialogStage.setOnCloseRequest(e -> {
            if (cancelCallback != null) {
                cancelCallback.run();
            }
        });

        // Final setup
        Scene dialogScene = new Scene(dialogRoot, 450, 300);
        dialogScene.setFill(Color.TRANSPARENT);
        dialogStage.setScene(dialogScene);

        return dialogStage;
    }

    /**
     * Creates the dialog content with the title and message
     */
    private static VBox createDialogContent(String title, String message, Color accentColor) {
        VBox dialogVbox = new VBox(15);
        dialogVbox.setAlignment(Pos.TOP_CENTER);
        dialogVbox.setPadding(new Insets(20));
        dialogVbox.setMaxWidth(400);

        // Create title
        Text titleText = new Text(title);
        titleText.setFont(Font.font(BASE_FONT, FontWeight.BOLD, 20));
        titleText.setFill(HIGHLIGHT_COLOR);

        DropShadow glow = new DropShadow();
        glow.setColor(accentColor);
        glow.setRadius(10);
        titleText.setEffect(glow);

        // Create message
        Text messageText = new Text(message);
        messageText.setFont(Font.font(BASE_FONT, FontWeight.NORMAL, 14));
        messageText.setFill(TEXT_COLOR);
        messageText.setTextAlignment(TextAlignment.CENTER);
        messageText.setWrappingWidth(360);

        // Add components to the dialog
        dialogVbox.getChildren().addAll(titleText, messageText);

        return dialogVbox;
    }

    /**
     * Creates an animated space background with stars and elements
     */
    private static StackPane createAnimatedDialogBackground(VBox content) {
        // Create a semi-transparent panel with rounded corners
        Rectangle bgRect = new Rectangle(400, 300);
        bgRect.setArcWidth(30);
        bgRect.setArcHeight(30);
        bgRect.setFill(Color.rgb(20, 30, 60, 0.95));
        bgRect.setStroke(Color.LIGHTBLUE);
        bgRect.setStrokeWidth(2);
        bgRect.setEffect(new DropShadow(15, Color.BLUE));

        // Create a deep space background
        Region spaceBackground = new Region();

        Stop[] stops = new Stop[] {
                new Stop(0, Color.rgb(10, 10, 40)),
                new Stop(0.5, Color.rgb(20, 20, 70)),
                new Stop(1, Color.rgb(5, 5, 30))
        };

        LinearGradient gradient = new LinearGradient(0, 0, 1, 1, true, null, stops);
        spaceBackground.setBackground(new Background(new BackgroundFill(gradient, new CornerRadii(15), Insets.EMPTY)));

        // Create animated stars
        Pane starsPane = createStarryBackground(400, 300);

        // Stack everything together
        StackPane background = new StackPane(spaceBackground, starsPane, bgRect, content);

        // Make rectangle resize with the container
        bgRect.widthProperty().bind(background.widthProperty().subtract(40));
        bgRect.heightProperty().bind(background.heightProperty().subtract(40));

        return background;
    }

    /**
     * Creates a starry background with animated stars
     */
    private static Pane createStarryBackground(double width, double height) {
        Pane starsPane = new Pane();
        starsPane.setPrefSize(width, height);

        Random random = new Random();
        List<Node> animatedElements = new ArrayList<>();

        // Add stars
        for (int i = 0; i < 30; i++) {
            Circle star = new Circle(
                    random.nextDouble() * width,
                    random.nextDouble() * height,
                    random.nextDouble() * 1.5 + 0.5
            );

            star.setFill(Color.WHITE);
            star.setOpacity(random.nextDouble() * 0.7 + 0.3);

            starsPane.getChildren().add(star);

            // Animate larger stars
            if (star.getRadius() > 1.0) {
                animatedElements.add(star);
            }
        }

        // Add some colored elements
        Color[] themeColors = {
                Color.rgb(255, 215, 0, 0.4),  // Gold
                Color.rgb(255, 165, 0, 0.4),  // Orange
                Color.rgb(135, 206, 250, 0.4), // Light blue
                Color.rgb(50, 205, 50, 0.4),   // Lime green
        };

        // Add some decorative shapes
        for (int i = 0; i < 5; i++) {
            Node element;

            if (random.nextBoolean()) {
                Rectangle rect = new Rectangle(
                        random.nextDouble() * (width - 50) + 25,
                        random.nextDouble() * (height - 50) + 25,
                        random.nextDouble() * 15 + 5,
                        random.nextDouble() * 15 + 5
                );

                rect.setArcWidth(5);
                rect.setArcHeight(5);
                rect.setRotate(random.nextDouble() * 360);

                if (random.nextBoolean()) {
                    rect.setFill(Color.TRANSPARENT);
                    rect.setStroke(themeColors[random.nextInt(themeColors.length)]);
                    rect.setStrokeWidth(1);
                } else {
                    rect.setFill(themeColors[random.nextInt(themeColors.length)]);
                }

                element = rect;
            } else {
                Circle circle = new Circle(
                        random.nextDouble() * (width - 50) + 25,
                        random.nextDouble() * (height - 50) + 25,
                        random.nextDouble() * 6 + 3
                );

                if (random.nextBoolean()) {
                    circle.setFill(Color.TRANSPARENT);
                    circle.setStroke(themeColors[random.nextInt(themeColors.length)]);
                    circle.setStrokeWidth(1);
                } else {
                    circle.setFill(themeColors[random.nextInt(themeColors.length)]);
                }

                element = circle;
            }

            starsPane.getChildren().add(element);
            animatedElements.add(element);
        }

        // Animate elements
        animateElements(animatedElements);

        return starsPane;
    }

    /**
     * Animates the given elements with translation and rotation
     */
    private static void animateElements(List<Node> elements) {
        ParallelTransition animation = new ParallelTransition();
        Random random = new Random();

        for (Node element : elements) {
            // Create a floating motion
            TranslateTransition translate = new TranslateTransition(
                    Duration.seconds(random.nextDouble() * 10 + 5),
                    element
            );
            translate.setByX(random.nextDouble() * 20 - 10);
            translate.setByY(random.nextDouble() * 20 - 10);
            translate.setCycleCount(TranslateTransition.INDEFINITE);
            translate.setAutoReverse(true);

            // Create a rotation for non-circle elements
            if (!(element instanceof Circle)) {
                RotateTransition rotate = new RotateTransition(
                        Duration.seconds(random.nextDouble() * 15 + 10),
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
                        Duration.seconds(random.nextDouble() * 3 + 2),
                        element
                );
                fade.setFromValue(element.getOpacity());
                fade.setToValue(Math.max(0.2, element.getOpacity() - 0.3));
                fade.setCycleCount(FadeTransition.INDEFINITE);
                fade.setAutoReverse(true);

                animation.getChildren().add(fade);
            }

            animation.getChildren().add(translate);
        }

        animation.play();
    }

    /**
     * Creates a styled button
     */
    private static Button createStyledButton(String text, Color baseColor, javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        Button button = new Button(text);
        button.setPrefWidth(150);
        button.setPrefHeight(40);

        // Convert Color to RGB strings for CSS
        String darkColor = String.format("rgb(%d, %d, %d)",
                (int)(baseColor.getRed() * 0.7 * 255),
                (int)(baseColor.getGreen() * 0.7 * 255),
                (int)(baseColor.getBlue() * 0.7 * 255));

        String lightColor = String.format("rgb(%d, %d, %d)",
                Math.min(255, (int)(baseColor.getRed() * 1.3 * 255)),
                Math.min(255, (int)(baseColor.getGreen() * 1.3 * 255)),
                Math.min(255, (int)(baseColor.getBlue() * 1.3 * 255)));

        String borderColor = String.format("rgb(%d, %d, %d)",
                Math.min(255, (int)(baseColor.getRed() * 1.8 * 255)),
                Math.min(255, (int)(baseColor.getGreen() * 1.8 * 255)),
                Math.min(255, (int)(baseColor.getBlue() * 1.8 * 255)));

        // Apply custom styling
        button.setStyle(
                "-fx-background-color: linear-gradient(" + lightColor + ", " + darkColor + ");" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: " + borderColor + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 20;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 14px;"
        );

        // Add effect
        DropShadow shadow = new DropShadow(10, baseColor);
        button.setEffect(shadow);

        // Add hover effect
        button.setOnMouseEntered(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(" + lightColor + ", " + darkColor + ");" +
                            "-fx-background-radius: 20;" +
                            "-fx-border-color: " + borderColor + ";" +
                            "-fx-border-width: 2;" +
                            "-fx-border-radius: 20;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 14px;" +
                            "-fx-effect: dropshadow(gaussian, " + borderColor + ", 10, 0, 0, 0);"
            );
            shadow.setRadius(15);
        });

        button.setOnMouseExited(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(" + lightColor + ", " + darkColor + ");" +
                            "-fx-background-radius: 20;" +
                            "-fx-border-color: " + borderColor + ";" +
                            "-fx-border-width: 2;" +
                            "-fx-border-radius: 20;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 14px;"
            );
            shadow.setRadius(10);
        });

        // Add action
        button.setOnAction(action);

        return button;
    }

    /**
     * Creates an animated loading indicator
     */
    private static Pane createLoadingAnimation() {
        Pane loadingPane = new Pane();
        loadingPane.setPrefSize(60, 60);

        // Create 3 concentric circles
        Circle outerCircle = new Circle(30, 30, 25);
        outerCircle.setFill(Color.TRANSPARENT);
        outerCircle.setStroke(Color.rgb(100, 180, 255, 0.6));
        outerCircle.setStrokeWidth(2);

        Circle middleCircle = new Circle(30, 30, 17);
        middleCircle.setFill(Color.TRANSPARENT);
        middleCircle.setStroke(Color.rgb(100, 255, 180, 0.6));
        middleCircle.setStrokeWidth(2);

        Circle innerCircle = new Circle(30, 30, 9);
        innerCircle.setFill(Color.TRANSPARENT);
        innerCircle.setStroke(Color.rgb(255, 180, 100, 0.6));
        innerCircle.setStrokeWidth(2);

        // Add circles to the pane
        loadingPane.getChildren().addAll(outerCircle, middleCircle, innerCircle);

        // Create rotation animations
        RotateTransition outerRotation = new RotateTransition(Duration.seconds(3), outerCircle);
        outerRotation.setByAngle(360);
        outerRotation.setCycleCount(RotateTransition.INDEFINITE);
        outerRotation.setAutoReverse(false);

        RotateTransition middleRotation = new RotateTransition(Duration.seconds(2), middleCircle);
        middleRotation.setByAngle(-360);
        middleRotation.setCycleCount(RotateTransition.INDEFINITE);
        middleRotation.setAutoReverse(false);

        RotateTransition innerRotation = new RotateTransition(Duration.seconds(1), innerCircle);
        innerRotation.setByAngle(360);
        innerRotation.setCycleCount(RotateTransition.INDEFINITE);
        innerRotation.setAutoReverse(false);

        // Start animations
        outerRotation.play();
        middleRotation.play();
        innerRotation.play();

        return loadingPane;
    }

    public static void closeCurrentDialogs() {
        // Close any open dialogs
        List<Window> windows = new ArrayList<>(Window.getWindows());
        for (Window window : windows) {
            if (window instanceof Stage) {
                Stage stage = (Stage) window;
                if (stage.isShowing() && stage.getModality() == Modality.APPLICATION_MODAL) {
                    stage.close();
                }
            }
        }
    }
}