package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.View.MainGamePane.HasShipBoard;
import it.polimi.ingsw.is25am09.Client.View.Components.AssemblingBoardView;
import it.polimi.ingsw.is25am09.Client.View.Components.BookedComponentsView;
import it.polimi.ingsw.is25am09.Client.View.Components.HandledComponentView;
import it.polimi.ingsw.is25am09.Client.View.Components.ShipBoardView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Pair;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class AssemblingPane extends GameStatePane implements HasShipBoard {
    private final AssemblingBoardView assemblingBoardView;
    private final ShipBoardView shipBoardView;
    private final BookedComponentsView bookedComponentsView;
    private final HandledComponentView handledComponentView;
    private final ProgressBar hourglassBar;

    public AssemblingPane(GameGUI gameGUI) {
        super(gameGUI);

        setPadding(new Insets(10));

        // Create main views
        assemblingBoardView = new AssemblingBoardView(gameGUI);
        shipBoardView = new ShipBoardView(gameGUI);
        bookedComponentsView = new BookedComponentsView(gameGUI);
        handledComponentView = new HandledComponentView(gameGUI);

// Nel costruttore di AssemblingPane, modifica la creazione del topPane

// Create hourglass progress bar
        hourglassBar = new ProgressBar(0);
        hourglassBar.setPrefWidth(Double.MAX_VALUE);
        HBox hourglassBox = new HBox(5);
        hourglassBox.setAlignment(Pos.CENTER);
        hourglassBox.getChildren().addAll(new Label("Hourglass:"), hourglassBar);

// Crea pulsante Pick Component da posizionare sopra l'assemblingBoardView
        Button pickComponentButton = new Button("Pick Component");
        pickComponentButton.setStyle("-fx-background-color: #4a7ba7; -fx-text-fill: white; -fx-font-weight: bold;");
        pickComponentButton.setPrefWidth(150);
        pickComponentButton.setOnAction(e -> onPickComponent());
        pickComponentButton.setTooltip(new Tooltip("Pick a component from the assembling board"));

// Crea un contenitore per il pulsante
        HBox pickButtonContainer = new HBox(pickComponentButton);
        pickButtonContainer.setPadding(new Insets(10));
        pickButtonContainer.setAlignment(Pos.CENTER);

// Crea un VBox per contenere l'assemblingBoardView e il pulsante
        VBox assemblingBoardContainer = new VBox(5);
        assemblingBoardContainer.getChildren().addAll(assemblingBoardView, pickButtonContainer);

// Layout the components
        BorderPane topPane = new BorderPane();
        topPane.setTop(hourglassBox);
        topPane.setCenter(assemblingBoardContainer); // Usa il contenitore invece di assemblingBoardView direttamente

        SplitPane shipSplitPane = new SplitPane();
        shipSplitPane.getItems().addAll(shipBoardView, bookedComponentsView);
        shipSplitPane.setDividerPositions(0.7);

        SplitPane mainSplitPane = new SplitPane();
        mainSplitPane.setOrientation(javafx.geometry.Orientation.VERTICAL);
        mainSplitPane.getItems().addAll(topPane, shipSplitPane);
        mainSplitPane.setDividerPositions(0.5);

        SplitPane rightSplitPane = new SplitPane();
        rightSplitPane.getItems().addAll(mainSplitPane, handledComponentView);
        rightSplitPane.setDividerPositions(0.8);

        setCenter(rightSplitPane);
        setBottom(createCommandBar());
    }

    private ScrollPane createCommandBar() {
        // Creiamo una VBox invece di HBox per organizzare i controlli in più righe verticali
        VBox commandsContainer = new VBox(10);
        commandsContainer.setPadding(new Insets(10));
        commandsContainer.setStyle("-fx-background-color: #e0e0e0;");

        // Prima riga - azioni principali
        HBox row1 = new HBox(10);
        row1.setAlignment(Pos.CENTER);

        // Seconda riga - azioni aggiuntive
        HBox row2 = new HBox(10);
        row2.setAlignment(Pos.CENTER);

        // Terza riga - azioni speciali
        HBox row3 = new HBox(10);
        row3.setAlignment(Pos.CENTER);

        // Crea i pulsanti per le azioni principali
        Button pickButton = new Button("Pick Component");
        Button placeButton = new Button("Place Component");
        Button rotateButton = new Button("Rotate");
        Button throwButton = new Button("Throw");
        Button bookButton = new Button("Book Component");
        Button pickBookedButton = new Button("Pick Booked");

        // Seconda riga di pulsanti
        Button pickFlippedButton = new Button("Pick Flipped");
        Button rotateNTimesButton = new Button("Rotate N Times");
        Button pickFromShipButton = new Button("Pick From Ship");
        Button rotateShipButton = new Button("Rotate Ship");
        Button throwCoordsButton = new Button("Throw At Coords");

        // Terza riga di pulsanti
        Button rotateShipNButton = new Button("Rotate Ship N Times");
        Button checkPileButton = new Button("Check Card Pile");
        Button moveHourglassButton = new Button("Move Hourglass");
        Button finishButton = new Button("Finish Assembling");

        // Stile per i pulsanti
        String buttonStyle = "-fx-background-color: #4a7ba7; -fx-text-fill: white; -fx-font-weight: bold;";

        // Applica stile e action a tutti i pulsanti
        List<Button> allButtons = List.of(
                pickButton, placeButton, rotateButton, throwButton, bookButton, pickBookedButton,
                pickFlippedButton, rotateNTimesButton, pickFromShipButton, rotateShipButton, throwCoordsButton,
                rotateShipNButton, checkPileButton, moveHourglassButton, finishButton
        );

        for (Button button : allButtons) {
            button.setStyle(buttonStyle);
            button.setMinWidth(130); // Larghezza fissa per tutti i pulsanti
        }

        // Aggiungi action handlers
        pickButton.setOnAction(e -> onPickComponent());
        placeButton.setOnAction(e -> onPlaceComponent());
        rotateButton.setOnAction(e -> onRotateComponent());
        throwButton.setOnAction(e -> onThrowComponent());
        bookButton.setOnAction(e -> onBookComponent());
        pickBookedButton.setOnAction(e -> onPickBooked());
        pickFlippedButton.setOnAction(e -> onPickFlippedComponent());
        rotateNTimesButton.setOnAction(e -> onRotateComponentNTimes());
        pickFromShipButton.setOnAction(e -> onPickFromShip());
        rotateShipButton.setOnAction(e -> onRotateShipBoardComponent());
        throwCoordsButton.setOnAction(e -> onThrowComponentInCoordinates());
        rotateShipNButton.setOnAction(e -> onRotateShipBoardComponentNTimes());
        checkPileButton.setOnAction(e -> onCheckCardPile());
        moveHourglassButton.setOnAction(e -> onMoveHourglass());
        finishButton.setOnAction(e -> onFinishAssembling());

        // Aggiungi i pulsanti alle righe
        row1.getChildren().addAll(pickButton, placeButton, rotateButton, throwButton, bookButton);
        row2.getChildren().addAll(pickFlippedButton, rotateNTimesButton, pickFromShipButton, rotateShipButton, throwCoordsButton);
        row3.getChildren().addAll(rotateShipNButton, checkPileButton, moveHourglassButton, finishButton, pickBookedButton);

        // Aggiungi le righe al contenitore
        commandsContainer.getChildren().addAll(row1, row2, row3);

        // Crea lo ScrollPane e aggiungi il contenitore
        ScrollPane scrollPane = new ScrollPane(commandsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(150); // Altezza preferita dello ScrollPane
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED); // Mostra scrollbar verticale solo se necessario
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); // Non mostrare mai scrollbar orizzontale

        return scrollPane;
    }

    private void showMoreActionsMenu(Button sourceButton) {
        ContextMenu menu = new ContextMenu();

        // Crea le voci di menu per le azioni aggiuntive
        MenuItem pickFlippedItem = new MenuItem("Pick Flipped Component");
        MenuItem rotateNTimesItem = new MenuItem("Rotate N Times");
        MenuItem throwCoordsItem = new MenuItem("Throw at Coordinates");
        MenuItem pickBookedItem = new MenuItem("Pick Booked Component");
        MenuItem pickShipItem = new MenuItem("Pick from Ship");
        MenuItem rotateShipItem = new MenuItem("Rotate Ship Component");
        MenuItem rotateShipNItem = new MenuItem("Rotate Ship Component N Times");
        MenuItem checkPileItem = new MenuItem("Check Card Pile");
        MenuItem hourglassItem = new MenuItem("Move Hourglass");
        MenuItem finishItem = new MenuItem("Finish Assembling");

        // Aggiungi gli handler per gli eventi
        pickFlippedItem.setOnAction(e -> onPickFlippedComponent());
        rotateNTimesItem.setOnAction(e -> onRotateComponentNTimes());
        throwCoordsItem.setOnAction(e -> onThrowComponentInCoordinates());
        pickBookedItem.setOnAction(e -> onPickBooked());
        pickShipItem.setOnAction(e -> onPickFromShip());
        rotateShipItem.setOnAction(e -> onRotateShipBoardComponent());
        rotateShipNItem.setOnAction(e -> onRotateShipBoardComponentNTimes());
        checkPileItem.setOnAction(e -> onCheckCardPile());
        hourglassItem.setOnAction(e -> onMoveHourglass());
        finishItem.setOnAction(e -> onFinishAssembling());

        // Aggiungi le voci al menu
        menu.getItems().addAll(
                pickFlippedItem, rotateNTimesItem, throwCoordsItem,
                new SeparatorMenuItem(),
                pickBookedItem, pickShipItem,
                new SeparatorMenuItem(),
                rotateShipItem, rotateShipNItem,
                new SeparatorMenuItem(),
                checkPileItem, hourglassItem, finishItem
        );

        // Mostra il menu contestuale
        menu.show(sourceButton, Side.BOTTOM, 0, 0);
    }

    private VBox createControlPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setBorder(new Border(new BorderStroke(javafx.scene.paint.Color.LIGHTGRAY,
                BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderWidths.DEFAULT)));

        // Crea 4 righe di pulsanti invece di 3
        HBox buttonRow1 = new HBox(10);
        HBox buttonRow2 = new HBox(10);
        HBox buttonRow3 = new HBox(10);
        HBox buttonRow4 = new HBox(10);

        // Aggiungi tutti i pulsanti per le azioni di assemblaggio
        Button pickButton = new Button("Pick Component");
        pickButton.setOnAction(e -> onPickComponent());

        Button pickFlippedButton = new Button("Pick Flipped");
        pickFlippedButton.setOnAction(e -> onPickFlippedComponent());

        Button placeButton = new Button("Place Component");
        placeButton.setOnAction(e -> onPlaceComponent());

        Button rotateButton = new Button("Rotate Component");
        rotateButton.setOnAction(e -> onRotateComponent());

        Button rotateNTimesButton = new Button("Rotate N Times");
        rotateNTimesButton.setOnAction(e -> onRotateComponentNTimes());

        Button throwButton = new Button("Throw Component");
        throwButton.setOnAction(e -> onThrowComponent());

        Button throwAtCoordsButton = new Button("Throw At Coords");
        throwAtCoordsButton.setOnAction(e -> onThrowComponentInCoordinates());

        Button bookButton = new Button("Book Component");
        bookButton.setOnAction(e -> onBookComponent());

        Button pickBookedButton = new Button("Pick Booked");
        pickBookedButton.setOnAction(e -> onPickBooked());

        Button pickFromShipButton = new Button("Pick From Ship");
        pickFromShipButton.setOnAction(e -> onPickFromShip());

        Button rotateShipCompButton = new Button("Rotate Ship Comp");
        rotateShipCompButton.setOnAction(e -> onRotateShipBoardComponent());

        Button rotateShipCompNTimesButton = new Button("Rotate Ship N");
        rotateShipCompNTimesButton.setOnAction(e -> onRotateShipBoardComponentNTimes());

        Button checkCardPileButton = new Button("Check Card Pile");
        checkCardPileButton.setOnAction(e -> onCheckCardPile());

        Button moveHourglassButton = new Button("Move Hourglass");
        moveHourglassButton.setOnAction(e -> onMoveHourglass());

        Button finishButton = new Button("Finish Assembling");
        finishButton.setOnAction(e -> onFinishAssembling());

        // Imposta una larghezza uniforme per tutti i pulsanti
        int buttonWidth = 140;
        pickButton.setPrefWidth(buttonWidth);
        pickFlippedButton.setPrefWidth(buttonWidth);
        placeButton.setPrefWidth(buttonWidth);
        rotateButton.setPrefWidth(buttonWidth);
        rotateNTimesButton.setPrefWidth(buttonWidth);
        throwButton.setPrefWidth(buttonWidth);
        throwAtCoordsButton.setPrefWidth(buttonWidth);
        bookButton.setPrefWidth(buttonWidth);
        pickBookedButton.setPrefWidth(buttonWidth);
        pickFromShipButton.setPrefWidth(buttonWidth);
        rotateShipCompButton.setPrefWidth(buttonWidth);
        rotateShipCompNTimesButton.setPrefWidth(buttonWidth);
        checkCardPileButton.setPrefWidth(buttonWidth);
        moveHourglassButton.setPrefWidth(buttonWidth);
        finishButton.setPrefWidth(buttonWidth);

        // Aggiungi i pulsanti alle righe
        buttonRow1.getChildren().addAll(pickButton, pickFlippedButton, placeButton);
        buttonRow2.getChildren().addAll(rotateButton, rotateNTimesButton, throwButton);
        buttonRow3.getChildren().addAll(throwAtCoordsButton, bookButton, pickBookedButton);
        buttonRow4.getChildren().addAll(pickFromShipButton, rotateShipCompButton, rotateShipCompNTimesButton);

        // Crea un'ulteriore riga per i pulsanti rimanenti
        HBox buttonRow5 = new HBox(10);
        buttonRow5.getChildren().addAll(checkCardPileButton, moveHourglassButton, finishButton);

        // Centra le righe
        buttonRow1.setAlignment(Pos.CENTER);
        buttonRow2.setAlignment(Pos.CENTER);
        buttonRow3.setAlignment(Pos.CENTER);
        buttonRow4.setAlignment(Pos.CENTER);
        buttonRow5.setAlignment(Pos.CENTER);

        // Aggiungi le righe al pannello
        panel.getChildren().addAll(buttonRow1, buttonRow2, buttonRow3, buttonRow4, buttonRow5);

        // Aggiungi dopo aver creato ogni pulsante
        pickButton.setTooltip(new Tooltip("Pick a component from the assembling board"));
        pickFlippedButton.setTooltip(new Tooltip("Pick a flipped component from the assembling board"));
        placeButton.setTooltip(new Tooltip("Place the currently handled component on your ship"));
        rotateButton.setTooltip(new Tooltip("Rotate the currently handled component once"));
        rotateNTimesButton.setTooltip(new Tooltip("Rotate the currently handled component multiple times"));
        throwButton.setTooltip(new Tooltip("Discard the currently handled component"));
        throwAtCoordsButton.setTooltip(new Tooltip("Discard a component at specific coordinates"));
        bookButton.setTooltip(new Tooltip("Book a component for later use"));
        pickBookedButton.setTooltip(new Tooltip("Pick a component from your booked components"));
        pickFromShipButton.setTooltip(new Tooltip("Pick a component from your ship board"));
        rotateShipCompButton.setTooltip(new Tooltip("Rotate a component on your ship board once"));
        rotateShipCompNTimesButton.setTooltip(new Tooltip("Rotate a component on your ship board multiple times"));
        checkCardPileButton.setTooltip(new Tooltip("Check the remaining card pile"));
        moveHourglassButton.setTooltip(new Tooltip("Move the hourglass forward"));
        finishButton.setTooltip(new Tooltip("Finish the assembling phase"));

        return panel;
    }

    @Override
    public void updateState() {
        updateAssemblingBoard();
        updateShipBoard();
        updateBookedComponents();
        updateHandledComponent();
        updateHourglassPosition();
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
    }

    public void updateHourglassPosition() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        int position = (int) localModel.getOrDefault("hourglass_position", 0);
        // Assuming hourglass position is 0-8 (or whatever your game uses)
        int maxPosition = 8;
        double progress = (double) position / maxPosition;

        hourglassBar.setProgress(progress);
    }

    // Action handlers
    private void onPickComponent() {
        // Show dialog to get coordinates
        Dialog<Pair<Integer, Integer>> dialog = new Dialog<>();
        dialog.setTitle("Pick Component");
        dialog.setHeaderText("Enter coordinates to pick a component");

        ButtonType pickButtonType = new ButtonType("Pick", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(pickButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField xField = new TextField();
        xField.setPromptText("X");
        TextField yField = new TextField();
        yField.setPromptText("Y");

        grid.add(new Label("X:"), 0, 0);
        grid.add(xField, 1, 0);
        grid.add(new Label("Y:"), 0, 1);
        grid.add(yField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == pickButtonType) {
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
            gameGUI.processCommand("pickComponent", pair.getKey(), pair.getValue());
        });
    }

    private void onPlaceComponent() {
        // Similar dialog for place component
        Dialog<Pair<Integer, Integer>> dialog = new Dialog<>();
        dialog.setTitle("Place Component");
        dialog.setHeaderText("Enter coordinates to place the component");

        ButtonType placeButtonType = new ButtonType("Place", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(placeButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField xField = new TextField();
        xField.setPromptText("X");
        TextField yField = new TextField();
        yField.setPromptText("Y");

        grid.add(new Label("X:"), 0, 0);
        grid.add(xField, 1, 0);
        grid.add(new Label("Y:"), 0, 1);
        grid.add(yField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == placeButtonType) {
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
            gameGUI.processCommand("placeComponent", pair.getKey(), pair.getValue());
        });
    }

    private void onRotateComponent() {
        gameGUI.processCommand("rotateHandlingComponent");
    }

    private void onThrowComponent() {
        gameGUI.processCommand("throwComponent");
    }

    private void onBookComponent() {
        // Similar dialog for booking component
        Dialog<Pair<Integer, Integer>> dialog = new Dialog<>();
        dialog.setTitle("Book Component");
        dialog.setHeaderText("Enter coordinates of component to book");

        ButtonType bookButtonType = new ButtonType("Book", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(bookButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField xField = new TextField();
        xField.setPromptText("X");
        TextField yField = new TextField();
        yField.setPromptText("Y");

        grid.add(new Label("X:"), 0, 0);
        grid.add(xField, 1, 0);
        grid.add(new Label("Y:"), 0, 1);
        grid.add(yField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == bookButtonType) {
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
            gameGUI.processCommand("setBookedComponent", pair.getKey(), pair.getValue());
        });
    }

    private void onPickBooked() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Pick Booked Component");
        dialog.setHeaderText("Enter the index of the booked component to pick");
        dialog.setContentText("Index:");

        Optional<String> result = dialog.showAndWait();

        result.ifPresent(index -> {
            try {
                int i = Integer.parseInt(index);
                gameGUI.processCommand("pickComponentFromBookedComponents", i);
            } catch (NumberFormatException e) {
                gameGUI.showError("Please enter a valid number");
            }
        });
    }

    private void onPickFromShip() {
        // Similar dialog for picking from ship
        Dialog<Pair<Integer, Integer>> dialog = new Dialog<>();
        dialog.setTitle("Pick From Ship");
        dialog.setHeaderText("Enter coordinates on your ship to pick from");

        ButtonType pickButtonType = new ButtonType("Pick", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(pickButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField xField = new TextField();
        xField.setPromptText("X");
        TextField yField = new TextField();
        yField.setPromptText("Y");

        grid.add(new Label("X:"), 0, 0);
        grid.add(xField, 1, 0);
        grid.add(new Label("Y:"), 0, 1);
        grid.add(yField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == pickButtonType) {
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
            gameGUI.processCommand("pickComponentFromShipBoard", pair.getKey(), pair.getValue());
        });
    }

    private void onMoveHourglass() {
        gameGUI.processCommand("moveHourGlass");
    }

    private void onFinishAssembling() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Finish Assembling");
        dialog.setHeaderText("Enter your desired position (1-" + gameGUI.getLocalModel().get("players") + ")");
        dialog.setContentText("Position:");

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
        // Dialog per ottenere le coordinate
        Dialog<Pair<Integer, Integer>> dialog = new Dialog<>();
        dialog.setTitle("Pick Flipped Component");
        dialog.setHeaderText("Enter coordinates to pick a flipped component");

        ButtonType pickButtonType = new ButtonType("Pick", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(pickButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField xField = new TextField();
        xField.setPromptText("X");
        TextField yField = new TextField();
        yField.setPromptText("Y");

        grid.add(new Label("X:"), 0, 0);
        grid.add(xField, 1, 0);
        grid.add(new Label("Y:"), 0, 1);
        grid.add(yField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == pickButtonType) {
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
            gameGUI.processCommand("pickFlippedComponent", pair.getKey(), pair.getValue());
        });
    }

    private void onRotateComponentNTimes() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Rotate Component N Times");
        dialog.setHeaderText("Enter the number of rotations (clockwise)");
        dialog.setContentText("Number of rotations:");

        Optional<String> result = dialog.showAndWait();

        result.ifPresent(n -> {
            try {
                int rotations = Integer.parseInt(n);
                gameGUI.processCommand("rotateHandlingComponentNTimes", rotations);
            } catch (NumberFormatException e) {
                gameGUI.showError("Please enter a valid number");
            }
        });
    }

    private void onThrowComponentInCoordinates() {
        Dialog<Pair<Integer, Integer>> dialog = new Dialog<>();
        dialog.setTitle("Throw Component at Coordinates");
        dialog.setHeaderText("Enter coordinates where to throw the component");

        ButtonType throwButtonType = new ButtonType("Throw", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(throwButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField xField = new TextField();
        xField.setPromptText("X");
        TextField yField = new TextField();
        yField.setPromptText("Y");

        grid.add(new Label("X:"), 0, 0);
        grid.add(xField, 1, 0);
        grid.add(new Label("Y:"), 0, 1);
        grid.add(yField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == throwButtonType) {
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
            gameGUI.processCommand("throwComponentInCoordinates", pair.getKey(), pair.getValue());
        });
    }

    private void onRotateShipBoardComponent() {
        Dialog<Pair<Integer, Integer>> dialog = new Dialog<>();
        dialog.setTitle("Rotate Ship Board Component");
        dialog.setHeaderText("Enter coordinates of the component to rotate");

        ButtonType rotateButtonType = new ButtonType("Rotate", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(rotateButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField xField = new TextField();
        xField.setPromptText("X");
        TextField yField = new TextField();
        yField.setPromptText("Y");

        grid.add(new Label("X:"), 0, 0);
        grid.add(xField, 1, 0);
        grid.add(new Label("Y:"), 0, 1);
        grid.add(yField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == rotateButtonType) {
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
            gameGUI.processCommand("rotateShipBoardComponent", pair.getKey(), pair.getValue());
        });
    }

    private void onRotateShipBoardComponentNTimes() {
        Dialog<Triple<Integer, Integer, Integer>> dialog = new Dialog<>();
        dialog.setTitle("Rotate Ship Board Component N Times");
        dialog.setHeaderText("Enter coordinates and number of rotations");

        ButtonType rotateButtonType = new ButtonType("Rotate", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(rotateButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField xField = new TextField();
        xField.setPromptText("X");
        TextField yField = new TextField();
        yField.setPromptText("Y");
        TextField nField = new TextField();
        nField.setPromptText("Number of rotations");

        grid.add(new Label("X:"), 0, 0);
        grid.add(xField, 1, 0);
        grid.add(new Label("Y:"), 0, 1);
        grid.add(yField, 1, 1);
        grid.add(new Label("Rotations:"), 0, 2);
        grid.add(nField, 1, 2);

        dialog.getDialogPane().setContent(grid);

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
            gameGUI.processCommand("rotateShipBoardComponentNTimes", triple.getFirst(), triple.getSecond(), triple.getThird());
        });
    }

    private void onCheckCardPile() {
        gameGUI.processCommand("checkCardPile");
    }

    // Classe di supporto per i tre parametri
    private static class Triple<A, B, C> {
        private final A first;
        private final B second;
        private final C third;

        public Triple(A first, B second, C third) {
            this.first = first;
            this.second = second;
            this.third = third;
        }

        public A getFirst() {
            return first;
        }

        public B getSecond() {
            return second;
        }

        public C getThird() {
            return third;
        }
    }
}