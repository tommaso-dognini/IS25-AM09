package it.polimi.ingsw.is25am09.Client.GUI;

import it.polimi.ingsw.is25am09.Client.*;
import it.polimi.ingsw.is25am09.Client.ConnectionFactory.ConnectionFactory;
import it.polimi.ingsw.is25am09.Client.GUI.View.GameStatePane;
import it.polimi.ingsw.is25am09.Client.GUI.View.MainGamePane;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * The type Game gui.
 */
public class GameGUI extends Application implements UI {
    private final CommandProcessor commandProcessor;
    private String playerName;
    private boolean running;
    private List<String> currentBatch;
    private final Serializer serializer;
    private boolean registrationPending = false;
    private boolean registrationSuccess = false;
    private final Object registrationLock = new Object();
    private String pendingShipErrorMessage = null;

    // JavaFX components
    private Stage primaryStage;
    private BorderPane root;
    private StatusPanel statusPanel;
    private MainGamePane gamePane;
    private ScrollPane scrollPane;

    // Game state variables
    private String currentCard = "";
    private String currentCardImage = "";
    private String currentPlayer = "";
    private int internalState = 0;
    private String currentState = "WAITING";
    private Map<String, List<String>> validActionsPerState;
    private Map<String, Object> localModel;
    private VirtualServer messageSender;

    // New fields for connection management
    private ConnectionFactory connectionFactory;
    private ServerUpdateQueue updateQueue;

    private String gameId;
    private GUILobbyInterface lobbyInterface;
    private boolean inLobby = true;

    private ConnectionFactory connectionFactoryToUse;

    private String tempPlayerName;
    private String connectionId;

    /**
     * Test set internal state.
     *
     * @param i the
     */
    public void testSetInternalState(int i) {
        this.internalState = i;
    }

    /**
     * Sets connection factory.
     *
     * @param factory the factory
     */
    public void setConnectionFactory(ConnectionFactory factory) {
        this.connectionFactoryToUse = factory;
    }

    /**
     * Instantiates a new Game gui.
     */
    public GameGUI() {
        this.commandProcessor = new CommandProcessor();
        this.running = false;
        this.currentBatch = new ArrayList<>();
        this.validActionsPerState = initValidActionsPerState();
        this.serializer = new Serializer();
        this.inLobby = true;
        this.gameId = null;
        this.connectionId = null;


        // Initialize local model (same as in GameCLI)
        this.localModel = new ConcurrentHashMap<>();
        initLocalModel();
    }

    @Override
    public void createConnectionWith(ConnectionFactory factory) {
        factory.createGUIConnection(this);
    }


    /**
     * Sets game id.
     *
     * @param gameId the game id
     */
    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    /**
     * Clean error message string.
     *
     * @param message the message
     * @return the string
     */
    public String cleanErrorMessage(String message) {
        if (message == null || message.trim().isEmpty()) {
            return "Connection error occurred";
        }

        try {
            String cleanedMessage = message;
            
            // Rimuovi nomi completi delle eccezioni Java
            cleanedMessage = cleanedMessage.replaceAll("(?i)java\\.[a-zA-Z.]*Exception[:\\s]*", "");
            cleanedMessage = cleanedMessage.replaceAll("(?i)java\\.[a-zA-Z.]*Error[:\\s]*", "");
            
            // Rimuovi qualsiasi riga che contiene sia "java" che "exception"
            cleanedMessage = cleanedMessage.replaceAll("(?i).*java.*exception.*\\n?", "");
            cleanedMessage = cleanedMessage.replaceAll("(?i).*exception.*java.*\\n?", "");
            
            // Rimuovi stack trace completo
            cleanedMessage = cleanedMessage.replaceAll("(?s)\\s*at\\s+.*", "");
            cleanedMessage = cleanedMessage.replaceAll("(?s)\\s*Caused by:.*", "");
            
            // Rimuovi messaggi tecnici comuni e sostituiscili con messaggi user-friendly
            cleanedMessage = cleanedMessage.replaceAll("(?i)connection\\s+reset", "Connection lost");
            cleanedMessage = cleanedMessage.replaceAll("(?i)socket\\s+closed", "Connection closed");
            cleanedMessage = cleanedMessage.replaceAll("(?i)connection\\s+refused", "Server unavailable");
            
            // Pulisci spazi extra
            cleanedMessage = cleanedMessage.replaceAll("\\s+", " ").trim();
            
            // Se il messaggio è vuoto o contiene solo punteggiatura, usa messaggio di default
            if (cleanedMessage.isEmpty() || cleanedMessage.matches("[\\s\\p{Punct}]*")) {
                return "Connection error occurred";
            }
            
            return cleanedMessage;
            
        } catch (Exception e) {
            // Fallback in caso di errori nel cleaning stesso
            return "Connection error occurred";
        }
    }

    private void shutdown(String details) {
        if (updateQueue != null) {
            updateQueue.shutdown();
        }
        if (connectionFactory != null) {
            connectionFactory.closeConnection();
        }

        Platform.runLater(() -> {
            DialogHelper.showErrorDialog("Shutting down", details);
        });

        if (primaryStage != null) {
            primaryStage.close();
        }

        Platform.exit();
    }

    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Galaxy Trucker");

        // DEBUG: Traccia eventi della finestra
        primaryStage.setOnCloseRequest(e -> {
            if (running) {
//                if (messageSender != null) {
//                    GameMessage quitMessage = commandProcessor.createQuitGameMessage(playerName);
//                    try {
//                        messageSender.execute(quitMessage);
//                    } catch (Exception ex) {
//                        System.err.println("Error sending quit message: " + ex.getMessage());
//                    }
//                }

                if (updateQueue != null) {
                    updateQueue.shutdown();
                }

                if (connectionFactory != null) {
                    connectionFactory.closeConnection();
                }
            }
        });

        // Create root layout
        root = new BorderPane();
        root.setPadding(new Insets(10));

        // Create status panel with fixed height
        statusPanel = new StatusPanel(this);
        root.setTop(statusPanel);

        // Create main game pane
        gamePane = new MainGamePane(this);

        // Wrap the gamePane in a ScrollPane to make it scrollable
        scrollPane = new ScrollPane();
        scrollPane.setContent(gamePane);
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.getStyleClass().add("game-scroll-pane");

        // Create a VBox to hold the ScrollPane and make it fill available space
        VBox scrollContainer = new VBox(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        // Add the scroll container to the center of the root
        root.setCenter(scrollContainer);

        // Create scene
        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.show();
        addScrollPaneStyles();
    }

    private void addScrollPaneStyles() {
        scrollPane.setStyle(
                "-fx-background: transparent;" +
                        "-fx-background-color: transparent;" +
                        "-fx-padding: 0;" +
                        "-fx-border-width: 0;"
        );

        // Make sure the content isn't clipped
        gamePane.setMinSize(800, 600);

        // Set a good fit policy for the ScrollPane
        scrollPane.setFitToHeight(false);
        scrollPane.setFitToWidth(true);
    }

    /**
     * Gets pending ship error message.
     *
     * @return the pending ship error message
     */
    public String getPendingShipErrorMessage() {
        String message = pendingShipErrorMessage;
        pendingShipErrorMessage = null;
        return message;
    }

    private void initLocalModel() {
        localModel.put("flightboard_positions", new HashMap<>());
        localModel.put("hourglass_position", 0);
        localModel.put("assembling_board", new HashMap<>());
        localModel.put("your_ship_board", new HashMap<>());
        localModel.put("other_ship_boards", new HashMap<>());
        localModel.put("day_to_use", 0);
        localModel.put("price_in_crew", 0);
        localModel.put("num_cosmic_credits", 0);
        localModel.put("crew_number_needed", 0);
        localModel.put("firePower", 0);
        localModel.put("meteorList", new HashMap<>());
        localModel.put("planetsMap", new HashMap<>());
        localModel.put("crew_number_to_remove", 0);
        localModel.put("penalty_points", 0);
        localModel.put("reward", new HashMap<>());
        localModel.put("rarest", "");
        localModel.put("war_zone_lines", new ArrayList<>());
        localModel.put("penalty_lines", new ArrayList<>());
        localModel.put("penalty_values", new ArrayList<>());
        localModel.put("shots_list", new HashMap<>());
        localModel.put("price_in_resources", 0);
        localModel.put("shots_direction", new ArrayList<>());
        localModel.put("shot_index", 0);
        localModel.put("penalty_line", 0);
        localModel.put("your_cosmic_credits", 0);
        localModel.put("players", new ArrayList<>());
        localModel.put("your_booked_components", new ArrayList<>());
        localModel.put("your_handled_component", new HashMap<>());
        localModel.put("all_players", new ArrayList<>());
        localModel.put("rarest_holder", new ArrayList<>());
        localModel.put("double_engines", new ArrayList<>());
        localModel.put("double_cannons", new ArrayList<>());
        localModel.put("card_resources", new HashMap<>());
        localModel.put("planets_list", new HashMap<>());

        localModel.put("players_who_voted", new ArrayList<>());
        localModel.put("current_votes", new HashMap<>());
        localModel.put("final_ranking", new ArrayList<>());
        localModel.put("best_ship_votes", new HashMap<>());
        localModel.put("best_ship_winner", new ArrayList<>());
        localModel.put("score_breakdown", new HashMap<>());
        localModel.put("reward_for_winners", new ArrayList<>());
        localModel.put("reward_for_best_ship", 0);
        localModel.put("reward_for_resources", new HashMap<>());

        localModel.put("game_level", 2);
    }

    public void initialize(ConnectionFactory connectionFactory) {


        // Se abbiamo già connectionFactoryToUse, usa quella
        if (this.connectionFactoryToUse != null) {
            connectionFactory = this.connectionFactoryToUse;

        }

        this.connectionFactory = connectionFactory;

        if (running) {
            return;
        }

        // Per modalità lobby, aspetta che la connessione sia stabilita
        if (inLobby && gameId == null) {

            // Inizializza updateQueue e messageSender dalle connection factory
            this.updateQueue = connectionFactory.getUpdateQueue();
            this.messageSender = connectionFactory.createMessageSender();

            // Se il messageSender è ancora null, aspetta
            if (this.messageSender == null) {

                // Aspetta che la connessione si stabilisca
                ConnectionFactory finalConnectionFactory = connectionFactory;
                new Thread(() -> {
                    int attempts = 0;
                    while (attempts < 10 && this.messageSender == null) {
                        try {
                            Thread.sleep(500);
                            this.messageSender = finalConnectionFactory.createMessageSender();
                            attempts++;
                        } catch (Exception e) {
                            System.err.println("[ERROR] Errore durante attesa connessione: " + e.getMessage());
                            break;
                        }
                    }

                    if (this.messageSender != null) {
                        Platform.runLater(() -> showLobbyInterface());
                    } else {
                        System.err.println("[ERROR] Timeout aspettando connessione");
                        Platform.runLater(() ->
                                DialogHelper.showErrorDialog("Connection Timeout",
                                        "Could not establish connection to server"));
                    }
                }).start();
            } else {
                // messageSender disponibile subito
                Platform.runLater(() -> showLobbyInterface());
            }

            return; // Non procedere oltre per lobby
        }

        // Connettiti normalmente se abbiamo un gameId specifico
        if (gameId != null && connectionFactory != null) {
            this.updateQueue = connectionFactory.getUpdateQueue();
            this.messageSender = connectionFactory.createMessageSender();
            showLoginDialogAndWaitForConfirmation();
        }
        primaryStage.show();
    }


    private void showLobbyInterface() {
        if (primaryStage == null || messageSender == null) {
            return;
        }

        lobbyInterface = new GUILobbyInterface(messageSender, this);

        lobbyInterface.showLobby(primaryStage).thenAccept(selectedGameId -> {;
            this.inLobby = false;

            // Stop any animations before proceeding to avoid conflicts
            if (lobbyInterface != null) {
                lobbyInterface.cleanup();
            }

            // Use a sequential approach to avoid animation conflicts
            Platform.runLater(() -> {
                // Recreate the game scene first
                recreateGameScene();

                // Allow the scene to render
                Platform.runLater(() -> {
                    // Now it's safe to show login
                    showLoginDialogAndWaitForConfirmation();
                });
            });
        });
    }

    private void recreateGameScene() {

        if (!primaryStage.isShowing()) {
            primaryStage.show();
        }

        // Ricrea tutti i componenti della UI del gioco
        root = new BorderPane();
        root.setPadding(new Insets(10));

        // Create status panel with fixed height
        statusPanel = new StatusPanel(this);
        root.setTop(statusPanel);

        // Create main game pane
        gamePane = new MainGamePane(this);

        // Wrap the gamePane in a ScrollPane to make it scrollable
        scrollPane = new ScrollPane();
        scrollPane.setContent(gamePane);
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.getStyleClass().add("game-scroll-pane");

        // Create a VBox to hold the ScrollPane and make it fill available space
        VBox scrollContainer = new VBox(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        // Add the scroll container to the center of the root
        root.setCenter(scrollContainer);

                Scene gameScene = new Scene(root, 1200, 800);
        gameScene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

        primaryStage.setScene(gameScene);

        // Assicurati che la finestra sia visibile
        primaryStage.toFront();
        primaryStage.requestFocus();

        addScrollPaneStyles();
    }


    /**
     * Gets current card image.
     *
     * @return the current card image
     */
    public String getCurrentCardImage() {
        return this.currentCardImage;
    }

    /**
     * Show login dialog and wait for confirmation.
     */
    public void showLoginDialogAndWaitForConfirmation() {
        Platform.runLater(() -> {
            try {
                Thread.sleep(50);
            } catch (InterruptedException ignored) {}

            LoginDialog loginDialog = new LoginDialog();
            Optional<String> result = loginDialog.showAndWait();

            primaryStage.show();
            primaryStage.toFront();

            if (!result.isPresent()) {
                Platform.exit();
                return;
            }

            tempPlayerName = result.get().trim();
            int maxLength = 20; // o il numero di caratteri che preferisci
            if (tempPlayerName.length() > maxLength) {
                tempPlayerName = tempPlayerName.substring(0, maxLength);
            }
            if (tempPlayerName.isEmpty()) {
                DialogHelper.showErrorDialog("Login Error", "Player name cannot be empty");
                showLoginDialogAndWaitForConfirmation();
                return;
            }

                        // commandProcessor.setPlayerName(tempPlayerName); // RIMUOVI QUESTA RIGA!

                        System.out.println(this.gameId + " - " + tempPlayerName);
            GameMessage addPlayerMessage = commandProcessor.createAddPlayerMessage(tempPlayerName, this.gameId);
            try {
                synchronized (registrationLock) {
                    registrationPending = true;
                    registrationSuccess = false;
                }

                if (messageSender != null) {
                    messageSender.execute(addPlayerMessage);
                } else {
                    throw new IllegalStateException("MessageHandler or ServerHandler is null");
                }

                showStyledWaitingDialog();
            } catch (Exception er) {
                DialogHelper.showErrorDialog("Connection Error", "Error during login: " + er.getMessage());
                DialogHelper.closeCurrentDialogs();
                showLoginDialogAndWaitForConfirmation();
            }
        });
    }


    private void showStyledWaitingDialog() {
        Consumer<Boolean> closeDialog = DialogHelper.showWaitingDialog(
                "Registering Astronaut",
                "Establishing connection with the space station...\nPlease stand by while your login is processed.",
                () -> {
                    synchronized (registrationLock) {
                        registrationSuccess = false;
                        registrationPending = false;
                        registrationLock.notify();
                    }
                    Platform.runLater(this::showLoginDialogAndWaitForConfirmation);
                }
        );

        // se si vuole aumentare il temo del popup (in caso di errore)

        new Thread(() -> {
            boolean confirmed = false;
            for (int i = 0; i < 6 && !confirmed; i++) {
                synchronized (registrationLock) {
                    confirmed = registrationSuccess;
                }

                if (confirmed) {
                    break;
                }

                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }

            Platform.runLater(() -> {
                synchronized (registrationLock) {
                    closeDialog.accept(registrationSuccess);

                    if (registrationSuccess) {
                                                playerName = tempPlayerName;
                        commandProcessor.setPlayerName(tempPlayerName); 
                        running = true;
                        inLobby = false;

                        if (lobbyInterface != null) {
                            lobbyInterface = null;
                        }

                        primaryStage.setTitle("Galaxy Trucker - " + playerName);

                        if (!primaryStage.isShowing()) {
                            primaryStage.show();
                        }

                        primaryStage.requestFocus();

                        Platform.runLater(() -> {
                            statusPanel.updateStatus();
                        });
                    } else {
                                                tempPlayerName = null;

                        DialogHelper.showErrorDialog(
                                "Registration Failed",
                                "Could not register with the server. Please try again."
                        );
                        showLoginDialogAndWaitForConfirmation();
                    }
                }
            });
        }).start();
    }

    /**
     * Process command.
     *
     * @param action the action
     * @param params the params
     */
    public void processCommand(String action, Object... params) {
        GameMessage message = commandProcessor.createMessage(action, playerName, params);
        if (message != null) {
            processMessage(message);
        }
    }

    /**
     * Process message.
     *
     * @param message the message
     */
    public void processMessage(GameMessage message) {
        if (message == null) return;

        String action = message.getAction();

        // Check if action is valid for current state
        if (!isActionValidForCurrentState(action)) {
            DialogHelper.showErrorDialog(
                    "Invalid Action",
                    "Action '" + action + "' is not valid in the " + currentState + " state!"
            );
            return;
        }

        // Check if current player for states that require it
        if (!Objects.equals(currentState, "WAITING") &&
                !Objects.equals(currentState, "ASSEMBLING") &&
                !Objects.equals(currentState, "LEAVE") &&
                !Objects.equals(currentState, "SHIPCHECKING") &&
                !Objects.equals(currentState, "REWARD") &&
                !Objects.equals(currentState, "INHABITANTSPLACING")) {

            if (!message.getPlayerName().equals(currentPlayer)) {
                DialogHelper.showErrorDialog(
                        "Not Your Turn",
                        "It's not your turn! Current player is: " + currentPlayer
                );
                return;
            }
        }

        // Additional validation for TURN state based on internalState
        if (Objects.equals(currentState, "TURN")) {
            boolean isValid = validateTurnStateAction(action);
            if (!isValid) {
                DialogHelper.showErrorDialog(
                        "Invalid Action",
                        "Action '" + action + "' is not valid with the current internal state: " + internalState
                );
                return;
            }
        }

        // Additional validation for ACTIVATE state
        if (Objects.equals(currentState, "ACTIVATE")) {
            boolean isValid = validateActivateStateAction(action);
            if (!isValid) {
                DialogHelper.showErrorDialog(
                        "Invalid Action",
                        "Action '" + action + "' is not valid with the current internal state: " + internalState
                );
                return;
            }
        }

        String jsonMessage = null;

        // Send the current message
        try {
            this.messageSender.execute(message);
        } catch (Exception e) {
            DialogHelper.showErrorDialog(
                    "Communication Error",
                    "Error serializing message: " + e.getMessage()
            );
        }
    }

    /**
     * Show update.
     *
     * @param update the update
     */
    public void showUpdate(Object update) {
        if (update instanceof String) {
            String jsonMessage = (String) update;

            try {
                // First, deserialize as base GameMessage to get the action and identify the type
                GameMessage baseMessage = serializer.deserializeMessage(jsonMessage);

                if ("stateUpdate".equals(baseMessage.getAction())) {
                    StateUpdateMessage stateUpdate = serializer.deserializeStateUpdateMessage(jsonMessage);
                    handleStateUpdate(stateUpdate);
                } else {
                    GameUpdateMessage gameUpdate = serializer.deserializeGameUpdateMessage(jsonMessage);
                    handleGameUpdate(gameUpdate);
                }
            } catch (Exception e) {
                DialogHelper.showErrorDialog(
                        "Update Error",
                        "Error processing update: " + e.getMessage()
                );
                e.printStackTrace(); // For debugging
            }
        }
    }

    /**
     * Gets connection id.
     *
     * @return the connection id
     */
    public String getConnectionId() {
        return connectionId;
    }

    /**
     * Sets connection id.
     *
     * @param connectionId the connection id
     */
    public void setConnectionId(String connectionId) {
        System.err.println("Setting connectionId: " + connectionId);
        this.connectionId = connectionId;
    }

    public void reportError(String details) {
        if(details.equals("CONNECTION_TEST"))
        {
            return;
        }

        String cleanedDetails = cleanErrorMessage(details);


        if (inLobby && lobbyInterface != null) {
            lobbyInterface.handleLobbyResponse(cleanedDetails);
        } else {
            Platform.runLater(() -> {
                DialogHelper.showErrorDialog("Game Error", cleanedDetails);
            });
            if (cleanedDetails.toLowerCase().contains("shutting down")) {
                primaryStage.close();
                Platform.runLater(() -> {
                    DialogHelper.showErrorDialog("Game Error", cleanedDetails);
                });
            }
        }
    }

    /**
     * Gets player name.
     *
     * @return the player name
     */
    public String getPlayerName() {
        // Durante la registrazione, ritorna tempPlayerName se playerName non è ancora confermato
        return playerName != null ? playerName : tempPlayerName;
    }

    /**
     * Gets update queue.
     *
     * @return the update queue
     */
    public ServerUpdateQueue getUpdateQueue() {
        return updateQueue;
    }

    /**
     * Sets update queue.
     *
     * @param updateQueue the update queue
     */
    public void setUpdateQueue(ServerUpdateQueue updateQueue) {
        this.updateQueue = updateQueue;
    }

    /**
     * On game state changed.
     *
     * @param newState the new state
     */
// Methods to handle state updates
    public void onGameStateChanged(String newState) {
        try {
            this.currentState = newState;
            Platform.runLater(() -> {
                gamePane.showState(newState);
                statusPanel.updateStatus();
            });
        } catch (IllegalArgumentException e) {
            DialogHelper.showErrorDialog(
                    "Invalid Game State",
                    "Unknown game state: " + newState
            );
        }
    }

    /**
     * On current player changed.
     *
     * @param newPlayer the new player
     */
    public void onCurrentPlayerChanged(String newPlayer) {
        this.currentPlayer = newPlayer;
        Platform.runLater(() -> statusPanel.updateStatus());
    }

    /**
     * On current card changed.
     *
     * @param newCard      the new card
     * @param newCardImage the new card image
     */
    public void onCurrentCardChanged(String newCard, String newCardImage) {
        this.currentCard = newCard;
        this.currentCardImage = newCardImage;
        Platform.runLater(() -> statusPanel.updateStatus());
    }

    /**
     * On internal state changed.
     *
     * @param newInternalState the new internal state
     */
    public void onInternalStateChanged(int newInternalState) {
        this.internalState = newInternalState;
        Platform.runLater(() -> statusPanel.updateStatus());
    }

    private boolean checkActivationMessage(GameUpdateMessage update) {
        if (update == null || update.getDescription() == null) {
            return false;
        }

        String description = update.getDescription();
        String currentState = getCurrentState();

        // Controlla se siamo nello stato ACTIVATE
        if (!"ACTIVATE".equals(currentState)) {
            return false;
        }

        boolean isActivationMessage = false;

        // Verifica se è un messaggio di attivazione motore/cannone
        if (description.contains("Found double engine at coordinates") ||
                description.contains("Found double cannon at coordinates") ||
                description.contains("No double engine to activate") ||
                description.contains("No double cannon to activate") ||
                description.contains("Actual engine power:") ||
                description.contains("Actual fire power:")) {

            isActivationMessage = true;

            // Inoltra il messaggio all'ActivatePane
            MainGamePane mainPane = getGamePane();
            if (mainPane != null) {
                GameStatePane currentPane = mainPane.getCurrentPane();
                currentPane.processActivationMessage(description);
            }
        }

        return isActivationMessage;
    }

    // Handlers for different message types
    public void handleStateUpdate(StateUpdateMessage update) {
        onGameStateChanged(update.getGameState());
        onCurrentPlayerChanged(update.getCurrentPlayer());
        onCurrentCardChanged(update.getCurrentCard(), update.getCurrentCardImage());
        onInternalStateChanged(update.getInternalState());
    }

    public void handleGameUpdate(GameUpdateMessage update) {
        String originalDescription = update.getDescription();
        String cleanedDescription = cleanErrorMessage(originalDescription);

        if(cleanedDescription.contains("SHUTDOWN") ||
                cleanedDescription.contains("shutting down")){
            this.shutdown(cleanedDescription);
        }
        // Se siamo in lobby, inoltra i messaggi alla lobby interface
        if (inLobby && lobbyInterface != null &&
                !"PLAYER_JOIN".equals(update.getMessageType()) &&
                !"PLAYER_RECONNECTED".equals(update.getMessageType()) &&
                !"REGISTRATION_ERROR".equals(update.getMessageType())) {
            lobbyInterface.handleLobbyResponse(cleanedDescription);
            return;
        }
        boolean isActivationMessage = checkActivationMessage(update);

        // Gestione speciale per PLAYER_JOIN
        if ("PLAYER_JOIN".equals(update.getMessageType()) ||
                (cleanedDescription != null && cleanedDescription.contains("join the game"))) {

            Map<String, Object> modelUpdates = update.getModelUpdates();
            if (modelUpdates.containsKey("players")) {
                List<String> players = (List<String>) modelUpdates.get("players");

                                if (players != null && tempPlayerName != null && players.contains(tempPlayerName)) {
                    synchronized (registrationLock) {
                        registrationSuccess = true;
                        registrationPending = false;
                        registrationLock.notify();
                    }
                }
            }
        }else if ("PLAYER_RECONNECTED".equals(update.getMessageType())) {
            Map<String, Object> modelUpdates = update.getModelUpdates();

            // Controlla se la riconnessione riguarda questo player
            if (cleanedDescription != null) {
                String nameToCheck = tempPlayerName != null ? tempPlayerName : playerName;

                if (nameToCheck != null && cleanedDescription.contains(nameToCheck + " has reconnected")) {
                    synchronized (registrationLock) {
                        registrationSuccess = true;
                        registrationPending = false;
                        registrationLock.notify();
                    }
                }
            }

            // Aggiorna UI per tutti
            Platform.runLater(() ->
                    statusPanel.showNotification("🔄 " + cleanedDescription, Color.GREEN));

            // Aggiorna model
            for (Map.Entry<String, Object> entry : modelUpdates.entrySet()) {
                updateLocalModel(entry.getKey(), entry.getValue());
            }
            return;
        } else if ("REGISTRATION_ERROR".equals(update.getMessageType())) {
            synchronized (registrationLock) {
                registrationSuccess = false;
                registrationPending = false;
                registrationLock.notify();
            }

            DialogHelper.closeCurrentDialogs();

            if(cleanedDescription.contains("already started")) {
                DialogHelper.closeCurrentDialogs();
                Platform.runLater(() -> DialogHelper.showErrorDialog(
                        "Registration Error",
                        cleanedDescription
                ));
                primaryStage.close();
                return;
            }

            final String errorMessage = cleanedDescription;
            Platform.runLater(() -> {
                                tempPlayerName = null;

                DialogHelper.showErrorDialog(
                        "Registration Error",
                        errorMessage
                );
                showLoginDialogAndWaitForConfirmation();
            });
        }
        else if((cleanedDescription).contains("Connection reset"))
        {
            primaryStage.close();
            return;
        }
        else if((cleanedDescription).contains("seconds left to"))
        {
            GameStatePane currentPane = gamePane.getCurrentPane();
            currentPane.disableLaunchButton("Launch countdown already in progress");
        }
        else if ("CONFIRM".equals(update.getMessageType()) &&
                cleanedDescription != null &&
                cleanedDescription.contains("Pile") &&
                cleanedDescription.contains("contains:")) {
            String description = cleanedDescription;
            String pileNumberStr = description.substring(description.indexOf("Pile ") + 5, description.indexOf(" contains:"));
            int pileNumber = Integer.parseInt(pileNumberStr);

            Platform.runLater(() -> {
                GameStatePane currentPane = gamePane.getCurrentPane();
                currentPane.showCardInfoForPile(pileNumber, description);
            });
            return;
        }
        else if ("PLAYER_RECONNECTED".equals(update.getMessageType())) {
            Platform.runLater(() ->
                    statusPanel.showNotification("🔄 " + cleanedDescription, Color.GREEN));
        } else if ("PLAYER_DISCONNECTED".equals(update.getMessageType())) {
            Platform.runLater(() ->
                    statusPanel.showNotification("⚠️ " + cleanedDescription, Color.ORANGE));
        } else if ("SHIP_BOARD_RECONNECT".equals(update.getMessageType())) {
            Platform.runLater(() ->
                    statusPanel.showNotification("🔄 Game state restored", Color.CYAN));
        }
        else if ("CONFIRM".equals(update.getMessageType()) &&
                cleanedDescription != null &&
                cleanedDescription.contains("wrong components")) {

            pendingShipErrorMessage = cleanedDescription;

            final String errorMsg = cleanedDescription;
            Platform.runLater(() -> {
                if (gamePane != null) {
                    GameStatePane currentPane = gamePane.getCurrentPane();
                    currentPane.processShipErrorMessage(errorMsg);
                }
            });
            return;
        }
        else if ("CONFIRM".equals(update.getMessageType()) &&
                cleanedDescription != null &&
                cleanedDescription.startsWith("Planet: ")) {

            try {
                String desc = cleanedDescription;
                int startIdx = "Planet: ".length();
                int endIdx = desc.indexOf(" - ");
                if (endIdx > startIdx) {
                    int planetIndex = Integer.parseInt(desc.substring(startIdx, endIdx).trim());
                    String occupationStatus = desc.substring(endIdx + 3).trim();

                    Map<Integer, String> planetOccupationMap;
                    if (localModel.containsKey("planet_occupation")) {
                        planetOccupationMap = (Map<Integer, String>) localModel.get("planet_occupation");
                    } else {
                        planetOccupationMap = new HashMap<>();
                        localModel.put("planet_occupation", planetOccupationMap);
                    }

                    planetOccupationMap.put(planetIndex, occupationStatus);
                    return;
                }
            } catch (NumberFormatException e) {
                // Non è un messaggio valido di pianeta, continua con l'elaborazione normale
            }
        }
        else if ("CONFIRM".equals(update.getMessageType()) &&
                cleanedDescription != null &&
                cleanedDescription.contains("To land on a planet, enter the corresponding index")) {

            Platform.runLater(() -> {
                if (gamePane != null) {
                    GameStatePane currentPane = gamePane.getCurrentPane();
                    currentPane.updatePlanetOccupation();
                }
            });
        }
        else if ("ASSEMBLING_BOARD_UPDATE".equals(update.getMessageType()) ||
                "SHIP_BOARD_INIT".equals(update.getMessageType()) ||
                "UPDATE_POSITIONS".equals(update.getMessageType()) ||
                "POSITIONS_UPDATED".equals(update.getMessageType()) ||
                "OTHER_PLAYER_UPDATED_SHIPBOARD".equals(update.getMessageType()) ||
                "SHIP_BOARD_UPDATE".equals(update.getMessageType())) {
            Map<String, Object> modelUpdates = update.getModelUpdates();
            for (Map.Entry<String, Object> entry : modelUpdates.entrySet()) {
                updateLocalModel(entry.getKey(), entry.getValue());
            }

            if (gamePane != null) {
                GameStatePane currentPane = gamePane.getCurrentPane();
                currentPane.updateAllPopupViews();
            }
            return;
        }

        if (!inLobby) {
            Platform.runLater(() -> statusPanel.showNotification(update.getMessageType() + ": " + cleanedDescription, Color.GREEN));

            Map<String, Object> modelUpdates = update.getModelUpdates();
            for (Map.Entry<String, Object> entry : modelUpdates.entrySet()) {
                updateLocalModel(entry.getKey(), entry.getValue());
            }

            if (gamePane != null) {
                GameStatePane currentPane = gamePane.getCurrentPane();
                currentPane.updateAllPopupViews();
            }
        }
    }

    @Override
    public void setServer(VirtualServer server) {
        this.messageSender = server;
    }

    @Override
    public void run() {

    }

    // Update local model
    private void updateLocalModel(String key, Object value) {
        // Update the value
        if (key.equals("other_ship_boards")) {
            Map<String, Map<String, Object>> castedValue = (Map<String, Map<String, Object>>) value;
            Map<String, Map<String, Object>> otherShipBoards = (Map<String, Map<String, Object>>) localModel.get("other_ship_boards");
            otherShipBoards.putAll(castedValue);
        } else {
            if (key != null) {
                if (value != null) {
                    localModel.put(key, value);
                } else {
                    // Log del valore null per debug
                    System.err.println("Warning: Received null value for key: " + key);
                    // Rimuovi la chiave se esiste (invece di inserire null)
                    localModel.remove(key);
                }
            } else {
                System.err.println("Warning: Received null key in updateLocalModel");
            }
        }

        // Process specific updates based on key
        Platform.runLater(() -> {
            switch (key) {
                case "assembling_board":
                    gamePane.updateAssemblingBoard();
                    break;
                case "your_ship_board":
                    gamePane.updateShipBoard();
                    // Update ship buttons when your ship board changes
                    statusPanel.updateShipButtons();
                    break;
                case "your_booked_components":
                    gamePane.updateBookedComponents();
                    break;
                case "your_handled_component":
                    gamePane.updateHandledComponent();
                    break;
                case "hourglass_position":
                    gamePane.updateHourglassPosition();
                    break;
                case "flightboard_positions":
                    statusPanel.updatePositions();
                    break;
                case "players":
                    gamePane.updatePlayers();
                    statusPanel.updateStatus();
                    break;
                case "game_level":
                    statusPanel.updateStatus(); // Aggiorna lo status panel quando cambia il game level
                    updateUIForGameLevel();
                    break;
                case "double_engines":
                case "double_cannons":
                case "battery_holder":
                case "cabin_inhabitants":
                case "hold_resources":
                case "rarest_holder":
                case "card_resources":
                case "planets_list":
                    // Notifica al pane corrente che i parametri sono cambiati
                    if (gamePane != null) {
                        GameStatePane currentPane = gamePane.getCurrentPane();
                        if (currentPane != null) {
                            currentPane.handleParameterUpdate(key, value);
                        }
                    }
                    break;
                default:
                    // Generic update for any other keys
                    gamePane.updateState(key, value);
                    break;
            }
        });
    }

    /**
     * Gets game pane.
     *
     * @return the game pane
     */
// In GameGUI class
    public MainGamePane getGamePane() {
        return gamePane;
    }

    // Helper methods for validation
    private boolean isActionValidForCurrentState(String action) {
        List<String> validActions = validActionsPerState.get(currentState);
        return validActions != null && validActions.contains(action);
    }

    private boolean validateTurnStateAction(String action) {
        // Per tutti i tipi di carte
        if (internalState == -5) {
            return action.equalsIgnoreCase("removeBattery");
        }

        // Validazioni specifiche per carta e stato interno
        switch (currentCard) {
            case "AbandonedShip":
                return validateAbandonedShipAction(action, internalState);
            case "AbandonedStation":
                return validateAbandonedStationAction(action, internalState);
            case "MeteorShower":
                return validateMeteorShowerAction(action, internalState);
            case "Pirates":
                return validatePiratesAction(action, internalState);
            case "Planets":
                return validatePlanetsAction(action, internalState);
            case "Slavers":
                return validateSlaversAction(action, internalState);
            case "Smugglers":
                return validateSmugglersAction(action, internalState);
            case "WarZone":
                return validateWarZoneAction(action, internalState);
            case "Epidemy":
            case "OpenSpace":
            case "StarDust":
                return false; // Effetti automatici
            default:
                return false;
        }
    }

    private boolean validateAbandonedShipAction(String action, int state) {
        switch (state) {
            case 0:
                return action.equalsIgnoreCase("acceptPaymentAndReward") ||
                        action.equalsIgnoreCase("decline");
            case 2:
                return action.equalsIgnoreCase("removeAstro");
            default:
                return false;
        }
    }

    private boolean validateAbandonedStationAction(String action, int state) {
        switch (state) {
            case 0:
                return action.equalsIgnoreCase("accept") ||
                        action.equalsIgnoreCase("decline");
            case 1:
                return action.equalsIgnoreCase("removeResources") ||
                        action.equalsIgnoreCase("addResources") ||
                        action.equalsIgnoreCase("stopEffect");
            default:
                return false;
        }
    }

    private boolean validateMeteorShowerAction(String action, int state) {
        switch (state) {
            case 0:
                return action.equalsIgnoreCase("rollMeteorDice");
            case 1:
                return action.equalsIgnoreCase("applyEffect");
            case 2:
                return action.equalsIgnoreCase("activateShield") ||
                        action.equalsIgnoreCase("declineShield");
            case 3:
                return action.equalsIgnoreCase("activateDoubleCannon") ||
                        action.equalsIgnoreCase("declineDoubleCannon");
            default:
                return false;
        }
    }

    private boolean validatePiratesAction(String action, int state) {
        switch (state) {
            case 1:
                return action.equalsIgnoreCase("rollShotDice");
            case 2:
                return action.equalsIgnoreCase("applyEffect");
            case 3:
                return action.equalsIgnoreCase("activateShield") ||
                        action.equalsIgnoreCase("declineShield");
            case 4:
                return action.equalsIgnoreCase("acceptReward") ||
                        action.equalsIgnoreCase("declineReward");
            default:
                return false;
        }
    }

    private boolean validatePlanetsAction(String action, int state) {
        switch (state) {
            case 0:
                return action.equalsIgnoreCase("choosePlanet") ||
                        action.equalsIgnoreCase("decline");
            case 2:
                return action.equalsIgnoreCase("addResources") ||
                        action.equalsIgnoreCase("removeResources") ||
                        action.equalsIgnoreCase("stopEffect");
            default:
                return false;
        }
    }

    private boolean validateSlaversAction(String action, int state) {
        switch (state) {
            case 1:
                return action.equalsIgnoreCase("removeAnInhabitant");
            case 4:
                return action.equalsIgnoreCase("acceptReward") ||
                        action.equalsIgnoreCase("declineReward");
            default:
                return false;
        }
    }

    private boolean validateSmugglersAction(String action, int state) {
        switch (state) {
            case 1:
                return action.equalsIgnoreCase("accept") ||
                        action.equalsIgnoreCase("decline");
            case 2:
                return action.equalsIgnoreCase("removeRare");
            case 3:
                return action.equalsIgnoreCase("removeBatteryFromComponent");
            case 4:
                return action.equalsIgnoreCase("addResources") ||
                        action.equalsIgnoreCase("removeResources") ||
                        action.equalsIgnoreCase("stopEffect");
            default:
                return false;
        }
    }

    private boolean validateWarZoneAction(String action, int state) {
        switch (state) {
            case 2:
                return action.equalsIgnoreCase("removeAstro");
            case 3:
                return action.equalsIgnoreCase("removeResources");
            case 4:
                return action.equalsIgnoreCase("rollShotDice");
            case 5:
                return action.equalsIgnoreCase("activateShield") ||
                        action.equalsIgnoreCase("declineShield");
            case 6:
                return action.equalsIgnoreCase("applyEffect");
            default:
                return false;
        }
    }


    private boolean validateActivateStateAction(String action) {
        // Per tutti i tipi di carte
        if (internalState == -5) {
            return action.equalsIgnoreCase("removeBattery");
        }

        switch (internalState) {
            case 0:
                // Engine power activation state
                return action.equalsIgnoreCase("acceptEnginePower") || action.equalsIgnoreCase("declineEnginePower");
            case 1:
                // Fire power activation state
                return action.equalsIgnoreCase("acceptFirePower") || action.equalsIgnoreCase("declineFirePower");
            default:
                // Per qualsiasi altro stato interno
                return false;
        }
    }

    /**
     * Gets local model.
     *
     * @return the local model
     */
// Getters for use by panels
    public Map<String, Object> getLocalModel() {
        return Collections.unmodifiableMap(localModel);
    }

    /**
     * Gets current state.
     *
     * @return the current state
     */
    public String getCurrentState() {
        return currentState;
    }

    /**
     * Gets current player.
     *
     * @return the current player
     */
    public String getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Gets current card.
     *
     * @return the current card
     */
    public String getCurrentCard() {
        return currentCard;
    }

    /**
     * Gets internal state.
     *
     * @return the internal state
     */
    public int getInternalState() {
        return internalState;
    }

    /**
     * Is current player boolean.
     *
     * @return the boolean
     */
    public boolean isCurrentPlayer() {
        String nameToCheck = playerName != null ? playerName : tempPlayerName;
        return nameToCheck != null && nameToCheck.equals(currentPlayer);
    }


    private Map<String, List<String>> initValidActionsPerState() {
        Map<String, List<String>> validActions = new HashMap<>();

        // WAITING state actions
        List<String> waitingActions = new ArrayList<>();
        waitingActions.add("addPlayer");
        waitingActions.add("startGame");
        validActions.put("WAITING", waitingActions);

        // ASSEMBLING state actions
        List<String> assemblingActions = new ArrayList<>();
        assemblingActions.add("setBookedComponent");
        assemblingActions.add("placeComponent");
        assemblingActions.add("pickComponent");
        assemblingActions.add("pickFlippedComponent");
        assemblingActions.add("throwComponent");
        assemblingActions.add("throwComponentInCoordinates");
        assemblingActions.add("pickComponentFromShipBoard");
        assemblingActions.add("pickComponentFromBookedComponents");
        assemblingActions.add("rotateHandlingComponent");
        assemblingActions.add("rotateHandlingComponentNTimes");
        assemblingActions.add("rotateShipBoardComponent");
        assemblingActions.add("rotateShipBoardComponentNTimes");
        assemblingActions.add("checkCardPile");
        assemblingActions.add("moveHourGlass");
        assemblingActions.add("finishAssembling");
        assemblingActions.add("skipAssembling");
        validActions.put("ASSEMBLING", assemblingActions);

        // SHIP_CHECKING state actions
        List<String> shipCheckingActions = new ArrayList<>();
        shipCheckingActions.add("removeComponent");
        validActions.put("SHIPCHECKING", shipCheckingActions);

        // INHABITANTS_PLACING state actions
        List<String> inhabitantsPlacingActions = new ArrayList<>();
        inhabitantsPlacingActions.add("placeInhabitant");
        inhabitantsPlacingActions.add("finishPlacingInhabitants");
        validActions.put("INHABITANTSPLACING", inhabitantsPlacingActions);

        // LEAVE state actions
        List<String> leaveActions = new ArrayList<>();
        leaveActions.add("leaveGame");
        leaveActions.add("continueGame");
        validActions.put("LEAVE", leaveActions);

        // DRAWING state actions
        List<String> drawingActions = new ArrayList<>();
        drawingActions.add("getFirstCard");
        validActions.put("DRAWING", drawingActions);

        // TURN state actions
        List<String> turnActions = new ArrayList<>();
        turnActions.add("acceptPaymentAndReward");
        turnActions.add("removeAstro");
        turnActions.add("decline");
        turnActions.add("accept");
        turnActions.add("stopEffect");
        turnActions.add("removeResources");
        turnActions.add("addResources");
        turnActions.add("choosePlanet");
        turnActions.add("removeBatteryFromComponent");
        turnActions.add("removeRare");
        turnActions.add("rollShotDice");
        turnActions.add("declineShield");
        turnActions.add("activateShield");
        turnActions.add("rollMeteorDice");
        turnActions.add("activateDoubleCannon");
        turnActions.add("declineDoubleCannon");
        turnActions.add("acceptReward");
        turnActions.add("declineReward");
        turnActions.add("removeAnInhabitant");
        turnActions.add("removeBattery");
        turnActions.add("applyEffect");
        validActions.put("TURN", turnActions);

        // ACTIVATE state actions
        List<String> activateActions = new ArrayList<>();
        activateActions.add("acceptEnginePower");
        activateActions.add("declineEnginePower");
        activateActions.add("acceptFirePower");
        activateActions.add("declineFirePower");
        activateActions.add("removeBattery");
        validActions.put("ACTIVATE", activateActions);

        // CHECK_TURN state actions
        List<String> checkTurnActions = new ArrayList<>();
        checkTurnActions.add("checkTurn");
        validActions.put("CHECKTURN", checkTurnActions);

        // REWARD state actions
        List<String> rewardActions = new ArrayList<>();
        rewardActions.add("chooseBestShip");
        validActions.put("REWARD", rewardActions);

        return validActions;
    }

    /**
     * Show error.
     *
     * @param errorMessage the error message
     */
    public void showError(String errorMessage) {
        DialogHelper.showErrorDialog("Error", errorMessage);
    }

    /**
     * The entry point of application.
     *
     * @param args the input arguments
     */
    public static void main(String[] args) {
        AppLauncher.main(args);
    }

    /**
     * Gets primary stage.
     *
     * @return the primary stage
     */
    public Window getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Update ui for game level.
     */
// Aggiungi questo metodo alla classe GameGUI
    public void updateUIForGameLevel() {
        Map<String, Object> localModel = getLocalModel();
        int gameLevel = (Integer) localModel.getOrDefault("game_level", 2);

        Platform.runLater(() -> {
            if (gamePane != null) {
                gamePane.updateVisibilityForGameLevel(gameLevel);
            }
        });
    }
}