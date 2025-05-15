package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.View.MainGamePane.HasShipBoard;
import it.polimi.ingsw.is25am09.Client.View.Components.AssemblingBoardView;
import it.polimi.ingsw.is25am09.Client.View.Components.BookedComponentsView;
import it.polimi.ingsw.is25am09.Client.View.Components.HandledComponentView;
import it.polimi.ingsw.is25am09.Client.View.Components.ShipBoardView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Pair;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class AssemblingPane extends GameStatePane implements HasShipBoard {
    private final AssemblingBoardView assemblingBoardView;
    private final ShipBoardView shipBoardView;
    private final BookedComponentsView bookedComponentsView;
    private final HandledComponentView handledComponentView;
    private final VBox controlPanel;
    private final ProgressBar hourglassBar;

    public AssemblingPane(GameGUI gameGUI) {
        super(gameGUI);

        setPadding(new Insets(10));

        // Create main views
        assemblingBoardView = new AssemblingBoardView(gameGUI);
        shipBoardView = new ShipBoardView(gameGUI);
        bookedComponentsView = new BookedComponentsView(gameGUI);
        handledComponentView = new HandledComponentView(gameGUI);

        // Create hourglass progress bar
        hourglassBar = new ProgressBar(0);
        hourglassBar.setPrefWidth(Double.MAX_VALUE);
        HBox hourglassBox = new HBox(5);
        hourglassBox.setAlignment(Pos.CENTER);
        hourglassBox.getChildren().addAll(new Label("Hourglass:"), hourglassBar);

        // Create controls panel
        controlPanel = createControlPanel();

        // Layout the components
        BorderPane topPane = new BorderPane();
        topPane.setTop(hourglassBox);
        topPane.setCenter(assemblingBoardView);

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
        setBottom(controlPanel);
    }

    private VBox createControlPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setBorder(new Border(new BorderStroke(javafx.scene.paint.Color.LIGHTGRAY,
                BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderWidths.DEFAULT)));

        HBox buttonRow1 = new HBox(10);
        HBox buttonRow2 = new HBox(10);
        HBox buttonRow3 = new HBox(10);

        // Create buttons for all assembling actions
        Button pickButton = new Button("Pick Component");
        pickButton.setOnAction(e -> onPickComponent());

        Button placeButton = new Button("Place Component");
        placeButton.setOnAction(e -> onPlaceComponent());

        Button rotateButton = new Button("Rotate Component");
        rotateButton.setOnAction(e -> onRotateComponent());

        Button throwButton = new Button("Throw Component");
        throwButton.setOnAction(e -> onThrowComponent());

        Button bookButton = new Button("Book Component");
        bookButton.setOnAction(e -> onBookComponent());

        Button pickBookedButton = new Button("Pick Booked");
        pickBookedButton.setOnAction(e -> onPickBooked());

        Button pickFromShipButton = new Button("Pick From Ship");
        pickFromShipButton.setOnAction(e -> onPickFromShip());

        Button moveHourglassButton = new Button("Move Hourglass");
        moveHourglassButton.setOnAction(e -> onMoveHourglass());

        Button finishButton = new Button("Finish Assembling");
        finishButton.setOnAction(e -> onFinishAssembling());

        // Make all buttons the same width
        pickButton.setPrefWidth(150);
        placeButton.setPrefWidth(150);
        rotateButton.setPrefWidth(150);
        throwButton.setPrefWidth(150);
        bookButton.setPrefWidth(150);
        pickBookedButton.setPrefWidth(150);
        pickFromShipButton.setPrefWidth(150);
        moveHourglassButton.setPrefWidth(150);
        finishButton.setPrefWidth(150);

        // Add buttons to rows
        buttonRow1.getChildren().addAll(pickButton, placeButton, rotateButton);
        buttonRow2.getChildren().addAll(throwButton, bookButton, pickBookedButton);
        buttonRow3.getChildren().addAll(pickFromShipButton, moveHourglassButton, finishButton);

        buttonRow1.setAlignment(Pos.CENTER);
        buttonRow2.setAlignment(Pos.CENTER);
        buttonRow3.setAlignment(Pos.CENTER);

        // Add rows to panel
        panel.getChildren().addAll(buttonRow1, buttonRow2, buttonRow3);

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
}