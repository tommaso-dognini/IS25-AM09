package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

public class CheckTurnPane extends GameStatePane {
    private final Label transitionLabel;

    public CheckTurnPane(GameGUI gameGUI) {
        super(gameGUI);

        // Apply space theme background
        setBackground(createSpaceBackground());

        // Create the main container
        StackPane mainContainer = new StackPane();
        mainContainer.setPadding(new Insets(50));

        // Create decorative background panel
        Rectangle panel = new Rectangle(500, 200);
        panel.setArcWidth(30);
        panel.setArcHeight(30);
        panel.setFill(Color.rgb(20, 30, 60, 0.7));
        panel.setStroke(Color.rgb(0, 150, 255, 0.6));
        panel.setStrokeWidth(2);
        panel.setEffect(new DropShadow(20, Color.rgb(0, 100, 255, 0.5)));

        // Create content container
        VBox contentBox = new VBox(20);
        contentBox.setAlignment(Pos.CENTER);

        // Create title with space theme
        Text titleText = new Text("UPDATING MISSION STATUS");
        titleText.setFont(Font.font("System", FontWeight.BOLD, 28));
        titleText.setFill(Color.LIGHTSKYBLUE);
        titleText.setTextAlignment(TextAlignment.CENTER);
        titleText.setEffect(new DropShadow(10, Color.BLUE));

        // Create transition message with blinking effect
        transitionLabel = new Label("Please stand by...");
        transitionLabel.setFont(Font.font("System", FontWeight.NORMAL, 18));
        transitionLabel.setTextFill(Color.WHITE);
        transitionLabel.setAlignment(Pos.CENTER);

        // Add a subtle glow effect
        Glow glow = new Glow(0.4);
        DropShadow textShadow = new DropShadow(8, Color.BLUE);
        textShadow.setInput(glow);
        transitionLabel.setEffect(textShadow);

        // Create a blinking effect for the status message
        createBlinkEffect(transitionLabel);

        // Add elements to the content box
        contentBox.getChildren().addAll(titleText, transitionLabel);

        // Add panel and content to the container
        mainContainer.getChildren().addAll(panel, contentBox);

        // Set as center content
        setCenter(mainContainer);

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

    private void createBlinkEffect(Label label) {
        // Create a subtle blinking effect
        Timeline blink = new Timeline(
                new KeyFrame(Duration.seconds(0), e -> label.setOpacity(1.0)),
                new KeyFrame(Duration.seconds(0.8), e -> label.setOpacity(0.6)),
                new KeyFrame(Duration.seconds(1.6), e -> label.setOpacity(1.0))
        );
        blink.setCycleCount(Timeline.INDEFINITE);
        blink.play();
    }

    @Override
    public void updateState() {
        // Non necessario, poiché la schermata è puramente visiva
    }
}