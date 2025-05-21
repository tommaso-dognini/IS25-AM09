package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.concurrent.CompletableFuture;

public class GUILobbyInterface {
    private final VirtualServer server;
    private String selectedGameId;
    private TextArea gamesListArea;
    private TextField gameNameField;
    private TextField joinGameField;
    private Button listButton, createButton, joinButton;
    private Stage stage;
    private CompletableFuture<String> resultFuture;

    public GUILobbyInterface(VirtualServer server) {
        this.server = server;
        this.selectedGameId = null;
        this.resultFuture = new CompletableFuture<>();
    }

    public CompletableFuture<String> showLobby(Stage primaryStage) {
        Platform.runLater(() -> {
            initializeUI(primaryStage);  // Passa primaryStage direttamente
            primaryStage.show();
        });

        return resultFuture;
    }

    private void initializeUI(Stage stage) {
        this.stage = stage;
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));

        // Title
        Label titleLabel = new Label("Galaxy Trucker - Game Lobby");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Games list area
        Label gamesLabel = new Label("Available Games:");
        gamesListArea = new TextArea();
        gamesListArea.setEditable(false);
        gamesListArea.setPrefRowCount(8);

        // List games button
        listButton = new Button("Refresh Games List");
        listButton.setOnAction(e -> listGames());

        // Create game section
        Label createLabel = new Label("Create New Game:");
        gameNameField = new TextField();
        gameNameField.setPromptText("Enter game name");
        createButton = new Button("Create Game");
        createButton.setOnAction(e -> createGame());

        // Join game section
        Label joinLabel = new Label("Join Existing Game:");
        joinGameField = new TextField();
        joinGameField.setPromptText("Enter game name to join");
        joinButton = new Button("Join Game");
        joinButton.setOnAction(e -> joinGame());

        // Add all components
        root.getChildren().addAll(
                titleLabel,
                new Separator(),
                gamesLabel,
                gamesListArea,
                listButton,
                new Separator(),
                createLabel,
                gameNameField,
                createButton,
                new Separator(),
                joinLabel,
                joinGameField,
                joinButton
        );

        Scene scene = new Scene(root, 500, 600);
        stage.setTitle("Galaxy Trucker - Lobby");
        stage.setScene(scene);

        // Auto-refresh games list
        listGames();
    }

    private void listGames() {
        try {
            GameMessage message = new GameMessage("listGames", null);
            server.send(message);
            gamesListArea.setText("Loading...");
        } catch (Exception e) {
            gamesListArea.setText("Error loading games: " + e.getMessage());
        }
    }

    private void createGame() {
        String gameName = gameNameField.getText().trim();
        if (gameName.isEmpty()) {
            showAlert("Game name cannot be empty.");
            return;
        }

        try {
            GameMessage message = new GameMessage("createGame", gameName);
            server.send(message);
            gameNameField.clear();
        } catch (Exception e) {
            showAlert("Error creating game: " + e.getMessage());
        }
    }

    private void joinGame() {
        String gameName = joinGameField.getText().trim();
        if (gameName.isEmpty()) {
            showAlert("Game name cannot be empty.");
            return;
        }

        try {
            GameMessage message = new GameMessage("joinGame", gameName);
            server.send(message);
            joinGameField.clear();
        } catch (Exception e) {
            showAlert("Error joining game: " + e.getMessage());
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void handleLobbyResponse(String message) {
        Platform.runLater(() -> {
            if (message.startsWith("GAMES_LIST:")) {
                String gamesList = message.substring("GAMES_LIST:".length());
                gamesListArea.setText(gamesList);
            } else if (message.startsWith("GAME_CREATED:")) {
                String gameId = message.substring("GAME_CREATED:".length());
                showAlert("Game '" + gameId + "' created successfully!");
                listGames(); // Refresh list
            } else if (message.startsWith("JOINED_GAME:")) {
                String gameId = message.substring("JOINED_GAME:".length());
                selectedGameId = gameId;
                resultFuture.complete(gameId);
                stage.close();
            } else {
                showAlert("Server: " + message);
            }
        });
    }
}