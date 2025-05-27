package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.View.Components.ShipBoardView;
import it.polimi.ingsw.is25am09.Client.View.MainGamePane.HasShipBoard;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.paint.Color;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Priority;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ShipCheckingPane extends GameStatePane implements HasShipBoard {
    private final ShipBoardView shipBoardView;
    private final Label errorMessageLabel;
    private final VBox errorContainer;
    private final ScrollPane scrollPane;
    private boolean hasDisconnectedComponents = false;

    public ShipCheckingPane(GameGUI gameGUI) {
        super(gameGUI);

        // Apply space theme background
        setBackground(createSpaceBackground());

        // Create title with space theme
        Label titleLabel = new Label("Ship Checking Phase");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.LIGHTSKYBLUE);
        titleLabel.setEffect(new DropShadow(10, Color.BLUE));

        // Create ship board view
        shipBoardView = new ShipBoardView(gameGUI, gameGUI.getPlayerName());

        // Apply margins to the ship board to add spacing
        // Ridotto il margine superiore per fare spazio all'header
        VBox.setMargin(shipBoardView, new Insets(150, 0, 180, 0)); // Top, Right, Bottom, Left

        // Create instructions label with improved styling
        Label instructionsLabel = new Label(
                "Check your ship for invalid components. Right-click on a component to remove it if needed.");
        instructionsLabel.setWrapText(true);
        instructionsLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
        instructionsLabel.setTextFill(Color.WHITE);
        instructionsLabel.setMaxWidth(700);
        instructionsLabel.setPadding(new Insets(10, 0, 10, 0));

        // Error message container
        errorContainer = new VBox(10);
        errorContainer.setAlignment(Pos.CENTER);
        errorContainer.setPadding(new Insets(15));
        errorContainer.setVisible(false);
        errorContainer.setStyle(
                "-fx-background-color: rgba(100, 0, 0, 0.3);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #FF6666;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 10;"
        );

        // Apply margin to the error container
        VBox.setMargin(errorContainer, new Insets(0, 0, 30, 0));

        // Error message label
        errorMessageLabel = new Label();
        errorMessageLabel.setWrapText(true);
        errorMessageLabel.setMaxHeight(Double.MAX_VALUE);
        errorMessageLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        errorMessageLabel.setTextFill(Color.LIGHTYELLOW);
        errorMessageLabel.setMinHeight(80);
        errorMessageLabel.setPrefWidth(650);

        // Add label to container
        errorContainer.getChildren().add(errorMessageLabel);

        // Create main container with proper styling and padding
        VBox mainContainer = new VBox(15);
        mainContainer.setPadding(new Insets(30));
        mainContainer.setAlignment(Pos.TOP_CENTER);
        mainContainer.getChildren().addAll(
                titleLabel,
                instructionsLabel,
                shipBoardView,
                errorContainer
        );

        // Wrap the main container in a scroll pane
        scrollPane = new ScrollPane(mainContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        // Style the scroll pane to match the theme
        scrollPane.setStyle(
                "-fx-background: transparent;" +
                        "-fx-background-color: transparent;" +
                        "-fx-padding: 0;" +
                        "-fx-border-width: 0;"
        );

        // Make sure the content doesn't get clipped
        VBox.setVgrow(mainContainer, Priority.ALWAYS);

        // Add subtle glow effect to the entire container
        mainContainer.setEffect(new DropShadow(15, Color.rgb(100, 100, 255, 0.5)));

        // Set the scroll pane as the center content
        setCenter(scrollPane);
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

    // TODO : verificare se servono questi metodi - non hano utilizzo.
    @Override
    public void updateState() {
        updateShipBoard();
    }

    @Override
    public void updateShipBoard() {
        shipBoardView.updateView();
    }

    /**
     * Process and display ship error message with invalid component coordinates
     * @param errorMessage The error message from the server
     */
    @Override
    public void processShipErrorMessage(String errorMessage) {
        // Reset state
        hasDisconnectedComponents = false;
        clearInvalidCells();

        // Extract coordinates using regex
        Pattern pattern = Pattern.compile("\\(([-]?\\d+),([-]?\\d+)\\)");
        Matcher matcher = pattern.matcher(errorMessage);

        List<ShipBoardView.Point> invalidPoints = new ArrayList<>();
        StringBuilder messageBuilder = new StringBuilder("Invalid components detected:\n");

        while (matcher.find()) {
            int x = Integer.parseInt(matcher.group(1));
            int y = Integer.parseInt(matcher.group(2));

            // Check for disconnected components (negative coordinates)
            if (x < 0 || y < 0) {
                hasDisconnectedComponents = true;
            }

            invalidPoints.add(new ShipBoardView.Point(x, y));
            messageBuilder.append("• At position (").append(x).append(",").append(y).append(")\n");
        }

        // Add special message for disconnected components
        if (hasDisconnectedComponents) {
            messageBuilder.append("\nSome components are disconnected from the main ship. ");
            messageBuilder.append("Removing one disconnected component will automatically remove all connected pieces that are detached from the main ship.");
        }

        // Update UI if we have invalid points
        if (!invalidPoints.isEmpty()) {
            errorMessageLabel.setText(messageBuilder.toString());
            errorContainer.setVisible(true);
            shipBoardView.markInvalidCells(invalidPoints);

            // Scroll to show the error message
            scrollPane.setVvalue(1.0);
        } else {
            errorContainer.setVisible(false);
        }
    }

    /**
     * Clear all invalid cell highlights
     */
    public void clearInvalidCells() {
        shipBoardView.clearInvalidCells();
        errorContainer.setVisible(false);

        // Scroll back to top when clearing errors
        scrollPane.setVvalue(0.0);
    }
}