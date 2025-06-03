package it.polimi.ingsw.is25am09.Client.GUI.View;

import it.polimi.ingsw.is25am09.Client.GUI.GameGUI;
import it.polimi.ingsw.is25am09.Client.GUI.View.Components.ShipBoardView;
import it.polimi.ingsw.is25am09.Client.GUI.View.MainGamePane.HasShipBoard;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class InhabitantsPlacingPane extends GameStatePane implements HasShipBoard {
    private final ShipBoardView shipBoardView;
    private final Button finishButton;
    private final Label resourcesLabel;
    private final ScrollPane scrollPane;
    private final TextField xCoordField;
    private final TextField yCoordField;
    private final ComboBox<String> inhabitantTypeCombo;
    private final Button placeInhabitantButton;


    public InhabitantsPlacingPane(GameGUI gameGUI) {
        super(gameGUI);

        // Apply space theme background
        setBackground(createSpaceBackground());

        // Create title with space theme
        Label titleLabel = new Label("Place Inhabitants");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.LIGHTSKYBLUE);
        titleLabel.setEffect(new DropShadow(10, Color.BLUE));

        // Create ship board view
        shipBoardView = new ShipBoardView(gameGUI, gameGUI.getPlayerName());

        // Apply margins to the ship board to add spacing
        VBox.setMargin(shipBoardView, new Insets(60, 0, 40, 0)); // Top, Right, Bottom, Left

        // Create resources label with improved styling
        resourcesLabel = new Label("Available Inhabitants: Humans, Purple Aliens, Brown Aliens");
        resourcesLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        resourcesLabel.setTextFill(Color.LIGHTGREEN);
        resourcesLabel.setPadding(new Insets(5, 0, 15, 0));

        // Add legend as requested
        Label legendLabel = new Label("Tip: Just click on any cabin component to open placement options!");
        legendLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        legendLabel.setTextFill(Color.YELLOW);
        legendLabel.setEffect(new DropShadow(5, Color.ORANGE));
        legendLabel.setPadding(new Insets(15, 0, 10, 0));

        // Create finish button with improved styling
        finishButton = new Button("Finish Placing Inhabitants");
        finishButton.setOnAction(e -> onFinish());
        finishButton.setPrefWidth(250);
        finishButton.setPrefHeight(40);

        // Style the button
        finishButton.setStyle(
                "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                        "-fx-background-radius: 15; " +
                        "-fx-border-color: #81C784; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 15; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold;"
        );

        // Add drop shadow to button
        DropShadow buttonShadow = new DropShadow(5, Color.rgb(0, 100, 0));
        finishButton.setEffect(buttonShadow);

        // Add hover effects to button
        finishButton.setOnMouseEntered(e -> {
            finishButton.setStyle(
                    "-fx-background-color: linear-gradient(#66BB6A, #388E3C); " +
                            "-fx-background-radius: 15; " +
                            "-fx-border-color: #A5D6A7; " +
                            "-fx-border-width: 2; " +
                            "-fx-border-radius: 15; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold;"
            );
            buttonShadow.setRadius(8);
            finishButton.setEffect(buttonShadow);
        });

        finishButton.setOnMouseExited(e -> {
            finishButton.setStyle(
                    "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                            "-fx-background-radius: 15; " +
                            "-fx-border-color: #81C784; " +
                            "-fx-border-width: 2; " +
                            "-fx-border-radius: 15; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold;"
            );
            buttonShadow.setRadius(5);
            finishButton.setEffect(buttonShadow);
        });

        // Add margin to button
        VBox.setMargin(finishButton, new Insets(20, 0, 30, 0));

        // Create manual placement controls
        Label manualPlacementTitle = new Label("Manual Placement");
        manualPlacementTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        manualPlacementTitle.setTextFill(Color.CYAN);
        manualPlacementTitle.setEffect(new DropShadow(5, Color.BLUE));

// Create input grid
        GridPane inputGrid = new GridPane();
        inputGrid.setHgap(10);
        inputGrid.setVgap(10);
        inputGrid.setAlignment(Pos.CENTER);
        inputGrid.setPadding(new Insets(15));
        inputGrid.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-background-radius: 10; -fx-border-color: #29B6F6; -fx-border-width: 1; -fx-border-radius: 10;");

// X coordinate input
        Label xLabel = new Label("X:");
        xLabel.setTextFill(Color.WHITE);
        xLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        xCoordField = new TextField();
        xCoordField.setPromptText("X coordinate");
        xCoordField.setPrefWidth(80);
        xCoordField.setStyle("-fx-background-color: #2E3440; -fx-text-fill: white; -fx-border-color: #5E81AC; -fx-border-radius: 5;");

// Y coordinate input
        Label yLabel = new Label("Y:");
        yLabel.setTextFill(Color.WHITE);
        yLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        yCoordField = new TextField();
        yCoordField.setPromptText("Y coordinate");
        yCoordField.setPrefWidth(80);
        yCoordField.setStyle("-fx-background-color: #2E3440; -fx-text-fill: white; -fx-border-color: #5E81AC; -fx-border-radius: 5;");

// Inhabitant type combo
        Label typeLabel = new Label("Type:");
        typeLabel.setTextFill(Color.WHITE);
        typeLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        inhabitantTypeCombo = new ComboBox<>();

        // Inizializza con tutti i tipi, sarà aggiornata dinamicamente
        inhabitantTypeCombo.getItems().addAll("NORMAL", "PURPLE_ALIEN", "BROWN_ALIEN");
        inhabitantTypeCombo.setValue("NORMAL");
        inhabitantTypeCombo.setPrefWidth(120);

        inhabitantTypeCombo.setStyle(
                "-fx-background-color: #2E3440; " +
                        "-fx-text-fill: white; " +
                        "-fx-border-color: #5E81AC; " +
                        "-fx-border-radius: 5; " +
                        "-fx-control-inner-background: #2E3440; " +
                        "-fx-background-radius: 5;"
        );

        inhabitantTypeCombo.setCellFactory(listView -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: #2E3440;");
                } else {
                    setText(item);
                    setStyle("-fx-background-color: #2E3440; -fx-text-fill: white;");
                }
            }
        });

        inhabitantTypeCombo.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: white; -fx-background-color: #2E3440;");
                }
            }
        });

// Place button
        placeInhabitantButton = new Button("Place Inhabitant");
        placeInhabitantButton.setOnAction(e -> onPlaceInhabitant());
        placeInhabitantButton.setStyle(
                "-fx-background-color: linear-gradient(#FF9800, #E65100); " +
                        "-fx-background-radius: 10; " +
                        "-fx-border-color: #FFB74D; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 10; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold;"
        );

// Add hover effects
        DropShadow placeShadow = new DropShadow(3, Color.ORANGE);
        placeInhabitantButton.setEffect(placeShadow);

        placeInhabitantButton.setOnMouseEntered(e -> {
            placeInhabitantButton.setStyle(
                    "-fx-background-color: linear-gradient(#FFB74D, #FF9800); " +
                            "-fx-background-radius: 10; " +
                            "-fx-border-color: #FFCC02; " +
                            "-fx-border-width: 1; " +
                            "-fx-border-radius: 10; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold;"
            );
            placeShadow.setRadius(6);
        });

        placeInhabitantButton.setOnMouseExited(e -> {
            placeInhabitantButton.setStyle(
                    "-fx-background-color: linear-gradient(#FF9800, #E65100); " +
                            "-fx-background-radius: 10; " +
                            "-fx-border-color: #FFB74D; " +
                            "-fx-border-width: 1; " +
                            "-fx-border-radius: 10; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold;"
            );
            placeShadow.setRadius(3);
        });

// Add components to grid
        inputGrid.add(xLabel, 0, 0);
        inputGrid.add(xCoordField, 1, 0);
        inputGrid.add(yLabel, 2, 0);
        inputGrid.add(yCoordField, 3, 0);
        inputGrid.add(typeLabel, 0, 1);
        inputGrid.add(inhabitantTypeCombo, 1, 1, 2, 1);
        inputGrid.add(placeInhabitantButton, 3, 1);

// Create container for manual placement
        VBox manualPlacementBox = new VBox(10);
        manualPlacementBox.setAlignment(Pos.CENTER);
        manualPlacementBox.getChildren().addAll(manualPlacementTitle, inputGrid);
        VBox.setMargin(manualPlacementBox, new Insets(60, 0, 20, 0));

        // Create main container with proper styling and padding
        VBox mainContainer = new VBox(15);
        mainContainer.setPadding(new Insets(30));
        mainContainer.setAlignment(Pos.TOP_CENTER);
        mainContainer.getChildren().addAll(
                titleLabel,
                legendLabel,
                resourcesLabel,
                shipBoardView,
                manualPlacementBox,
                finishButton
        );

        // Add subtle glow effect to the entire container
        mainContainer.setEffect(new DropShadow(15, Color.rgb(100, 100, 255, 0.5)));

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

        // Set the scroll pane as the center content
        setCenter(scrollPane);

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

    @Override
    public void updateState() {
        updateShipBoard();
        updateResources();
        updateInhabitantTypeOptions(); // AGGIUNTO: Aggiorna le opzioni basandosi sul game_level
    }

    @Override
    public void updateShipBoard() {
        shipBoardView.updateView();
    }

    private void updateResources() {
        // Aggiorna il testo basandosi sul game_level
        int gameLevel = getGameLevel();
        if (gameLevel == 1) {
            resourcesLabel.setText("Available Inhabitants: Humans");
        } else {
            resourcesLabel.setText("Available Inhabitants: Humans, Purple Aliens, Brown Aliens");
        }
    }

    /**
     * Aggiorna le opzioni della ComboBox basandosi sul game_level
     */
    private void updateInhabitantTypeOptions() {
        String currentSelection = inhabitantTypeCombo.getValue();
        int gameLevel = getGameLevel();

        // Salva la selezione corrente se valida
        inhabitantTypeCombo.getItems().clear();

        if (gameLevel == 1) {
            // Game Level 1: solo umani
            inhabitantTypeCombo.getItems().add("NORMAL");
            inhabitantTypeCombo.setValue("NORMAL");
        } else {
            // Game Level 2 o superiore: tutti i tipi
            inhabitantTypeCombo.getItems().addAll("NORMAL", "PURPLE_ALIEN", "BROWN_ALIEN");

            // Ripristina la selezione precedente se ancora valida
            if (currentSelection != null && inhabitantTypeCombo.getItems().contains(currentSelection)) {
                inhabitantTypeCombo.setValue(currentSelection);
            } else {
                inhabitantTypeCombo.setValue("NORMAL");
            }
        }
    }

    /**
     * Ottiene il game_level dal modello locale
     * Assumendo che sia accessibile tramite gameGUI o il modello
     */
    private int getGameLevel() {
        return (Integer) this.gameGUI.getLocalModel().getOrDefault("game_level", 2);

    }

    private void onFinish() {
        gameGUI.processCommand("finishPlacingInhabitants");
    }

    @Override
    public void handleModelUpdate(String key, Object value) {
        if ("your_ship_board".equals(key)) {
            updateShipBoard();
        } else if ("game_level".equals(key)) {
            // AGGIUNTO: Reagisce ai cambiamenti del game_level
            updateInhabitantTypeOptions();
            updateResources();
        }
    }

    private void onPlaceInhabitant() {
        try {
            // Parse coordinates
            int x = Integer.parseInt(xCoordField.getText().trim());
            int y = Integer.parseInt(yCoordField.getText().trim());

            // Get inhabitant type
            String typeString = inhabitantTypeCombo.getValue();

            // Send command
            gameGUI.processCommand("placeInhabitant", typeString, x, y);

            // Clear fields
            xCoordField.clear();
            yCoordField.clear();
            inhabitantTypeCombo.setValue("NORMAL");

        } catch (NumberFormatException e) {
            // Show error for invalid coordinates
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Invalid Input");
            alert.setHeaderText("Invalid Coordinates");
            alert.setContentText("Please enter valid integer coordinates for X and Y.");
            alert.showAndWait();
        }
    }
}