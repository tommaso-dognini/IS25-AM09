package it.polimi.ingsw.is25am09.Client;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.is25am09.Client.ConnectionFactory.ConnectionFactory;
import it.polimi.ingsw.is25am09.Client.ConnectionFactory.SocketConnectionFactory;
import it.polimi.ingsw.is25am09.Client.View.*;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Client.SocketServerHandler;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class GameGUI extends Application implements UI{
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

    public void testSetInternalState(int i) {
        this.internalState = i;
    }

    public void setConnectionFactory(ConnectionFactory factory) {
        this.connectionFactoryToUse = factory;
    }

    public GameGUI() {
        this.commandProcessor = new CommandProcessor();
        this.running = false;
        this.currentBatch = new ArrayList<>();
        this.validActionsPerState = initValidActionsPerState();
        this.serializer = new Serializer();
        this.inLobby = true;
        this.gameId = null;

        // Initialize local model (same as in GameCLI)
        this.localModel = new ConcurrentHashMap<>();
        initLocalModel();
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
        this.inLobby = false;
    }

    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Galaxy Trucker");

        // ✅ DEBUG: Traccia eventi della finestra
        primaryStage.setOnCloseRequest(e -> {
            System.err.println("[DEBUG] ❌ primaryStage.onCloseRequest chiamato!");
            System.err.println("[DEBUG] running: " + running + ", inLobby: " + inLobby);

            if (running) {
                if (messageSender != null) {
                    GameMessage quitMessage = commandProcessor.createQuitGameMessage(playerName);
                    try {
                        messageSender.send(quitMessage);
                    } catch (Exception ex) {
                        System.err.println("Error sending quit message: " + ex.getMessage());
                    }
                }

                if (updateQueue != null) {
                    updateQueue.shutdown();
                }

                if (connectionFactory != null) {
                    connectionFactory.closeConnection();
                }
            }
        });

        primaryStage.setOnHidden(e -> {
            System.err.println("[DEBUG] ❌ primaryStage.onHidden chiamato!");
        });

        primaryStage.setOnShown(e -> {
            System.out.println("[DEBUG] ✅ primaryStage.onShown chiamato!");
        });

        // ✅ Aggiungi exception handler globale
        Thread.setDefaultUncaughtExceptionHandler((thread, ex) -> {
            System.err.println("[ERROR] ❌ Uncaught exception in thread " + thread.getName() + ": " + ex.getMessage());
            ex.printStackTrace();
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

        System.out.println("[DEBUG] ✅ primaryStage.show() completato");

        addScrollPaneStyles();
        System.out.println("[DEBUG] start() completato - aspettando initialize()");
    }

    /**
     * Add CSS styles for the ScrollPane to match the game's theme
     */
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

    public String getPendingShipErrorMessage() {
        String message = pendingShipErrorMessage;
        pendingShipErrorMessage = null;
        return message;
    }

    private void initLocalModel() {
        localModel.put("flightboard_positions", new HashMap<>());
        localModel.put("hourglass_position", 0);
        localModel.put("reward_for_winners", new ArrayList<>());
        localModel.put("reward_for_best_ship", 0);
        localModel.put("reward_for_resources", new HashMap<>());
        localModel.put("assembling_board", new HashMap<>());
        localModel.put("your_ship_board", new HashMap<>());
        localModel.put("day_to_use", 0);
        localModel.put("price_in_crew", 0);
        localModel.put("num_cosmic_credits", 0);
        localModel.put("crew_number_needed", 0);
        localModel.put("resources", new HashMap<>());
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
    }

    /**
     * Inizializza il gioco con la factory di connessione fornita
     */
    public void initialize(ConnectionFactory connectionFactory) {
        System.out.println("[DEBUG] Initialize chiamato - inLobby: " + inLobby + ", gameId: " + gameId);

        // Se abbiamo già connectionFactoryToUse, usa quella
        if (this.connectionFactoryToUse != null) {
            connectionFactory = this.connectionFactoryToUse;
            System.out.println("[DEBUG] Usando connectionFactoryToUse in initialize");
        }

        this.connectionFactory = connectionFactory;

        if (running) {
            System.out.println("[DEBUG] Già in esecuzione, saltando inizializzazione");
            return;
        }

        // Per modalità lobby, aspetta che la connessione sia stabilita
        if (inLobby && gameId == null) {
            System.out.println("[DEBUG] Initialize: Modalità lobby - connessione in corso");

            // Inizializza updateQueue e messageSender dalle connection factory
            this.updateQueue = connectionFactory.getUpdateQueue();
            this.messageSender = connectionFactory.createMessageSender();

            System.out.println("[DEBUG] Dopo initialize - messageSender: " +
                    (messageSender != null ? "NOT NULL" : "NULL"));

            // Se il messageSender è ancora null, aspetta
            if (this.messageSender == null) {
                System.out.println("[DEBUG] messageSender null, aspettando connessione...");

                // Aspetta che la connessione si stabilisca
                ConnectionFactory finalConnectionFactory = connectionFactory;
                new Thread(() -> {
                    int attempts = 0;
                    while (attempts < 10 && this.messageSender == null) {
                        try {
                            Thread.sleep(500);
                            this.messageSender = finalConnectionFactory.createMessageSender();
                            attempts++;
                            System.out.println("[DEBUG] Tentativo " + attempts + " - messageSender: " +
                                    (messageSender != null ? "SUCCESS" : "NULL"));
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
            System.out.println("[DEBUG] GameId specifico - connessione normale");
            this.updateQueue = connectionFactory.getUpdateQueue();
            this.messageSender = connectionFactory.createMessageSender();
            showLoginDialogAndWaitForConfirmation();
        }
    }


    private void showLobbyInterface() {
        if (primaryStage == null) {
            System.err.println("[ERROR] primaryStage è null in showLobbyInterface()");
            return;
        }

        if (messageSender == null) {
            System.err.println("[ERROR] messageSender è null in showLobbyInterface()");
            return;
        }

        System.out.println("[DEBUG] Creando GUILobbyInterface...");
        lobbyInterface = new GUILobbyInterface(messageSender);

        lobbyInterface.showLobby(primaryStage).thenAccept(selectedGameId -> {
            System.out.println("[DEBUG] Partita selezionata: " + selectedGameId);
            this.gameId = selectedGameId;
            this.inLobby = false;

            Platform.runLater(() -> {
                System.out.println("[DEBUG] Continuando con la connessione esistente per gameId: " + selectedGameId);

                // ✅ IMPORTANTE: Ricrea la scena del gioco invece di quella della lobby
                recreateGameScene();

                // Ora mostra login per entrare nel gioco con la stessa connessione
                showLoginDialogAndWaitForConfirmation();
            });
        });
    }

    private void recreateGameScene() {
        System.out.println("[DEBUG] Ricreando scena del gioco...");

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

        // ✅ Sostituisci la scena esistente con quella del gioco
        Scene gameScene = new Scene(root, 1200, 800);
        gameScene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

        primaryStage.setScene(gameScene);

        // Assicurati che la finestra sia visibile
        if (!primaryStage.isShowing()) {
            primaryStage.show();
        }

        addScrollPaneStyles();

        System.out.println("[DEBUG] Scena del gioco ricreata e impostata");
    }



    public String getCurrentCardImage() {
        return this.currentCardImage;
    }

    /**
     * Mostra il dialog di login e attende la conferma della registrazione
     */
    public void showLoginDialogAndWaitForConfirmation() {
        // Mostra il dialog di login
        LoginDialog loginDialog = new LoginDialog();
        Optional<String> result = loginDialog.showAndWait();

        if (!result.isPresent()) {
            // User cancelled
            Platform.exit();
            return;
        }

        String tempPlayerName = result.get().trim();
        if (tempPlayerName.isEmpty()) {
            DialogHelper.showErrorDialog("Login Error", "Player name cannot be empty");
            // Riprova
            showLoginDialogAndWaitForConfirmation();
            return;
        }

        // Salva il nome
        commandProcessor.setPlayerName(tempPlayerName);
        System.out.println("[DEBUG] Tentativo di login con: " + tempPlayerName);

        // Invia il messaggio
        GameMessage addPlayerMessage = commandProcessor.createAddPlayerMessage(tempPlayerName);
        try {

            // Imposta flag di registrazione in corso
            synchronized (registrationLock) {
                registrationPending = true;
                registrationSuccess = false;
            }

            // Invia il messaggio
            if (messageSender != null) {
                messageSender.send(addPlayerMessage);
            } else {
                throw new IllegalStateException("MessageHandler or ServerHandler is null");
            }

            // Mostro un dialog di attesa con stile spaziale
            showStyledWaitingDialog();
        } catch (Exception e) {
            DialogHelper.showErrorDialog("Connection Error", "Error during login: " + e.getMessage());
            // Riprova
            DialogHelper.closeCurrentDialogs();
            showLoginDialogAndWaitForConfirmation();
        }
    }

    private void showStyledWaitingDialog() {
        // Usa il DialogHelper per mostrare un dialog di attesa animato
        Consumer<Boolean> closeDialog = DialogHelper.showWaitingDialog(
                "Registering Astronaut",
                "Establishing connection with the space station...\nPlease stand by while your login is processed.",
                () -> {
                    // Callback per la cancellazione
                    synchronized (registrationLock) {
                        registrationSuccess = false;
                        registrationPending = false;
                        registrationLock.notify();
                    }

                    // Riprova il login
                    Platform.runLater(this::showLoginDialogAndWaitForConfirmation);
                }
        );

        // Creo un thread che controlla periodicamente lo stato di registrazione
        new Thread(() -> {
            boolean confirmed = false;
            // Attende fino a 30 secondi (con controlli ogni 500ms)
            for (int i = 0; i < 60 && !confirmed; i++) {
                synchronized (registrationLock) {
                    confirmed = registrationSuccess;
                }

                if (confirmed) {
                    break;
                }

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }

            // Chiudi il dialog e gestisci il risultato
            Platform.runLater(() -> {
                synchronized (registrationLock) {
                    // Chiudi il dialog di attesa
                    closeDialog.accept(registrationSuccess);

                    if (registrationSuccess) {
                        // ✅ Registrazione confermata
                        playerName = commandProcessor.getPlayerName();
                        running = true;

                        // ✅ IMPORTANTE: Esci dalla modalità lobby
                        inLobby = false;

                        // ✅ Chiudi la lobby interface
                        if (lobbyInterface != null) {
                            lobbyInterface = null; // Non più necessaria
                        }

                        primaryStage.setTitle("Galaxy Trucker - " + playerName);

                        System.out.println("[DEBUG] ✅ Login confermato - running: " + running);
                        System.out.println("[DEBUG] PlayerName: " + playerName);
                        System.out.println("[DEBUG] CurrentState: " + currentState);
                        System.out.println("[DEBUG] inLobby: " + inLobby); // Dovrebbe essere false
                        System.out.println("[DEBUG] PrimaryStage showing: " + primaryStage.isShowing());
                        System.out.println("[DEBUG] PrimaryStage focused: " + primaryStage.isFocused());

                        // ✅ Verifica che la finestra sia ancora aperta
                        if (!primaryStage.isShowing()) {
                            System.err.println("[ERROR] ❌ primaryStage non è più visibile!");
                            primaryStage.show(); // Prova a riaprirla
                        }

                        primaryStage.requestFocus();

                        // ✅ IMPORTANTE: Forza l'aggiornamento dello stato del gioco
                        Platform.runLater(() -> {
                            System.out.println("[DEBUG] Forzando aggiornamento UI per stato WAITING");
                            onGameStateChanged("WAITING");
                            statusPanel.updateStatus();
                        });
                    } else {
                        // Timeout o errore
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
     * Process a command from the UI and send it to the server
     */
    public void processCommand(String action, Object... params) {
        GameMessage message = commandProcessor.createMessage(action, playerName, params);
        if (message != null) {
            processMessage(message);
        }
    }

    /**
     * Process a message, validating it for current game state and player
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
                !Objects.equals(currentState, "SHIPCHECKING") &&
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
            this.messageSender.send(message);
        } catch (Exception e) {
            DialogHelper.showErrorDialog(
                    "Communication Error",
                    "Error serializing message: " + e.getMessage()
            );
        }
    }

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

    public void reportError(String details) {
        if (inLobby && lobbyInterface != null) {
            lobbyInterface.handleLobbyResponse(details);
        } else {
            Platform.runLater(() -> {
                DialogHelper.showErrorDialog("Game Error", details);
            });
            System.err.println("[ERROR] " + details);
            if (details.toLowerCase().contains("shutting down")) {
                primaryStage.close();
                Platform.runLater(() -> {
                    DialogHelper.showErrorDialog("Game Error", details);
                });
            }
        }
    }

    public String getPlayerName() {
        return playerName;
    }

    /**
     * Gets the update queue for this GUI
     * @return The ServerUpdateQueue instance
     */
    public ServerUpdateQueue getUpdateQueue() {
        return updateQueue;
    }

    /**
     * Sets the update queue for this GUI
     * @param updateQueue The ServerUpdateQueue to set
     */
    public void setUpdateQueue(ServerUpdateQueue updateQueue) {
        this.updateQueue = updateQueue;
    }

    // Methods to handle state updates
    public void onGameStateChanged(String newState) {
        try {
            this.currentState = newState;
            Platform.runLater(() -> {
                gamePane.showState(newState);
                statusPanel.updateStatus();

                // When the state changes, scroll to the top to ensure
                // the user sees the new content
                scrollPane.setVvalue(0);
            });
        } catch (IllegalArgumentException e) {
            DialogHelper.showErrorDialog(
                    "Invalid Game State",
                    "Unknown game state: " + newState
            );
        }
    }

    public void onCurrentPlayerChanged(String newPlayer) {
        this.currentPlayer = newPlayer;
        Platform.runLater(() -> statusPanel.updateStatus());
    }

    public void onCurrentCardChanged(String newCard, String newCardImage) {
        this.currentCard = newCard;
        this.currentCardImage = newCardImage;
        Platform.runLater(() -> statusPanel.updateStatus());
    }

    public void onInternalStateChanged(int newInternalState) {
        this.internalState = newInternalState;
        Platform.runLater(() -> statusPanel.updateStatus());
    }

    /**
     * Verifica se un messaggio è di attivazione e lo inoltra all'ActivatePane se necessario.
     * @return true se il messaggio è stato gestito come messaggio di attivazione
     */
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
                if (currentPane instanceof ActivatePane) {
                    System.out.println("[DEBUG] Inoltrando messaggio di attivazione all'ActivatePane: " + description);
                    ((ActivatePane) currentPane).processActivationMessage(description);
                }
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
        // Log di debug
        System.out.println("[DEBUG] Ricevuto messaggio: tipo=" + update.getMessageType() +
                ", descrizione=" + update.getDescription());

        // Se siamo in lobby, inoltra i messaggi alla lobby interface
        if (inLobby && lobbyInterface != null &&
                !"PLAYER_JOIN".equals(update.getMessageType()) &&
                !"REGISTRATION_ERROR".equals(update.getMessageType())) {

            System.out.println("[DEBUG] Inoltrando a lobby interface");
            lobbyInterface.handleLobbyResponse(update.getDescription());
            return;
        }
        boolean isActivationMessage = checkActivationMessage(update);

        // Gestione speciale per PLAYER_JOIN
        if ("PLAYER_JOIN".equals(update.getMessageType()) ||
                (update.getDescription() != null && update.getDescription().contains("join the game"))) {

            Map<String, Object> modelUpdates = update.getModelUpdates();
            if (modelUpdates.containsKey("players")) {
                List<String> players = (List<String>) modelUpdates.get("players");
                String attemptedPlayerName = commandProcessor.getPlayerName();

                if (players != null && players.contains(attemptedPlayerName)) {
                    synchronized (registrationLock) {
                        System.out.println("[DEBUG] Registrazione confermata!");
                        registrationSuccess = true;
                        registrationPending = false;
                        registrationLock.notify();
                    }
                }
            }
        } else if ("REGISTRATION_ERROR".equals(update.getMessageType())) {
            synchronized (registrationLock) {
                registrationSuccess = false;
                registrationPending = false;
                registrationLock.notify();
            }

            if(update.getDescription().contains("already started")) {
                DialogHelper.closeCurrentDialogs();
                Platform.runLater(() -> DialogHelper.showErrorDialog(
                        "Registration Error",
                        update.getDescription()
                ));
                primaryStage.close();
                return;
            }
            Platform.runLater(() -> DialogHelper.showErrorDialog(
                    "Registration Error",
                    update.getDescription()
            ));
        }
        else if((update.getDescription()).contains("Connection reset"))
        {
            primaryStage.close();
            return;
        }
        else if((update.getDescription()).contains("seconds left to"))
        {
            if (gamePane.getCurrentPane() instanceof WaitingPane) {
                WaitingPane waitingPane = (WaitingPane) gamePane.getCurrentPane();
                waitingPane.disableLaunchButton("Launch countdown already in progress");
            }
        }
        else if ("CONFIRM".equals(update.getMessageType()) &&
                update.getDescription() != null &&
                update.getDescription().contains("Pile") &&
                update.getDescription().contains("contains:")) {
            String description = update.getDescription();
            String pileNumberStr = description.substring(description.indexOf("Pile ") + 5, description.indexOf(" contains:"));
            int pileNumber = Integer.parseInt(pileNumberStr);

            Platform.runLater(() -> {
                if (gamePane != null && gamePane.getCurrentPane() instanceof AssemblingPane) {
                    AssemblingPane assemblingPane = (AssemblingPane) gamePane.getCurrentPane();
                    assemblingPane.showCardInfoForPile(pileNumber, description);
                }
            });
            return;
        }
        else if ("CONFIRM".equals(update.getMessageType()) &&
                update.getDescription() != null &&
                update.getDescription().contains("wrong components")) {

            System.out.println("[DEBUG] Detected ship error message: " + update.getDescription());

            pendingShipErrorMessage = update.getDescription();

            final String errorMsg = update.getDescription();
            Platform.runLater(() -> {
                if (gamePane != null) {
                    GameStatePane currentPane = gamePane.getCurrentPane();
                    if (currentPane instanceof ShipCheckingPane) {
                        System.out.println("[DEBUG] Already in ShipCheckingPane, processing error");
                        ShipCheckingPane checkingPane = (ShipCheckingPane) currentPane;
                        checkingPane.processShipErrorMessage(errorMsg);
                    } else {
                        System.out.println("[DEBUG] Current pane is not ShipCheckingPane, storing message for later");
                    }
                }
            });
            return;
        }
        else if ("CONFIRM".equals(update.getMessageType()) &&
                update.getDescription() != null &&
                update.getDescription().startsWith("Planet: ")) {

            try {
                String desc = update.getDescription();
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
                update.getDescription() != null &&
                update.getDescription().contains("To land on a planet, enter the corresponding index")) {

            Platform.runLater(() -> {
                if (gamePane != null && gamePane.getCurrentPane() instanceof TurnPane) {
                    ((TurnPane) gamePane.getCurrentPane()).updatePlanetOccupation();
                }
            });
        }
        else if ("ASSEMBLING_BOARD_UPDATE".equals(update.getMessageType()) ||
                "SHIP_BOARD_INIT".equals(update.getMessageType()) ||
                "SHIP_BOARD_UPDATE".equals(update.getMessageType())) {
            Map<String, Object> modelUpdates = update.getModelUpdates();
            for (Map.Entry<String, Object> entry : modelUpdates.entrySet()) {
                updateLocalModel(entry.getKey(), entry.getValue());
            }

            if (gamePane != null && gamePane.getCurrentPane() instanceof AssemblingPane) {
                AssemblingPane assemblingPane = (AssemblingPane) gamePane.getCurrentPane();
                assemblingPane.updateAllPopupViews();
            }
            return;
        }

        if (!inLobby) {
            Platform.runLater(() -> statusPanel.showNotification(update.getMessageType() + ": " + update.getDescription()));

            Map<String, Object> modelUpdates = update.getModelUpdates();
            for (Map.Entry<String, Object> entry : modelUpdates.entrySet()) {
                updateLocalModel(entry.getKey(), entry.getValue());
            }

            if (gamePane != null && gamePane.getCurrentPane() instanceof AssemblingPane) {
                AssemblingPane assemblingPane = (AssemblingPane) gamePane.getCurrentPane();
                assemblingPane.updateAllPopupViews();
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
        localModel.put(key, value);

        // Process specific updates based on key
        Platform.runLater(() -> {
            switch (key) {
                case "assembling_board":
                    gamePane.updateAssemblingBoard();
                    break;
                case "your_ship_board":
                    gamePane.updateShipBoard();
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
                default:
                    // Generic update for any other keys
                    gamePane.updateState(key, value);
                    break;
            }
        });
    }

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
                switch (internalState) {
                    case 0:
                        return action.equalsIgnoreCase("acceptPaymentAndReward") || action.equalsIgnoreCase("decline");
                    case 2:
                        return action.equalsIgnoreCase("removeAstro");
                    case 3:
                        return action.equalsIgnoreCase("addCosmicCredits");
                    default:
                        return false;
                }

            case "AbandonedStation":
                switch (internalState) {
                    case 0:
                        return action.equalsIgnoreCase("accept") || action.equalsIgnoreCase("decline");
                    case 1:
                        return action.equalsIgnoreCase("removeResources") || action.equalsIgnoreCase("addResources") ||
                                action.equalsIgnoreCase("stopEffect");
                    default:
                        return false;
                }

            case "Epidemy":
            case "StarDust":
                // Applica automaticamente l'effetto, nessuna azione richiesta
                return false;

            case "MeteorShower":
                switch (internalState) {
                    case 0:
                        return action.equalsIgnoreCase("rollMeteorDice");
                    case 1:
                        return action.equalsIgnoreCase("applyEffect");
                    case 2:
                        return action.equalsIgnoreCase("activateShield") || action.equalsIgnoreCase("declineShield");
                    case 3:
                        return action.equalsIgnoreCase("activateDoubleCannon") || action.equalsIgnoreCase("declineDoubleCannon");
                    default:
                        return false;
                }

            case "OpenSpace":
                // Gestita nello stato ACTIVATE
                return false;

            case "Pirates":
                switch (internalState) {
                    case 0:
                        return action.equalsIgnoreCase("attackResult");
                    case 1:
                        // Dopo attacco riuscito
                        return action.equalsIgnoreCase("accept") || action.equalsIgnoreCase("decline");
                    case 2:
                        // Primo giocatore sconfitto
                        return action.equalsIgnoreCase("rollShotDice");
                    case 3:
                        // Altri giocatori sconfitti
                        return action.equalsIgnoreCase("rollShotDice");
                    case 4:
                        return action.equalsIgnoreCase("acceptReward") || action.equalsIgnoreCase("declineReward");
                    case 5:
                        return action.equalsIgnoreCase("activateShield") || action.equalsIgnoreCase("declineShield");
                    case 6:
                        return action.equalsIgnoreCase("applyEffect");
                    default:
                        return false;
                }

            case "Planets":
                switch (internalState) {
                    case 0:
                        return action.equalsIgnoreCase("choosePlanet") || action.equalsIgnoreCase("decline");
                    case 1:
                        // Non usato per planets
                        return false;
                    case 2:
                        return action.equalsIgnoreCase("addResources") || action.equalsIgnoreCase("removeResources") ||
                                action.equalsIgnoreCase("stopEffect");
                    default:
                        return false;
                }

            case "Slavers":
                switch (internalState) {
                    case 0:
                        return action.equalsIgnoreCase("attackResult");
                    case 1:
                        return action.equalsIgnoreCase("removeAnInhabitant");
                    case 4:
                        return action.equalsIgnoreCase("acceptReward") || action.equalsIgnoreCase("declineReward");
                    default:
                        return false;
                }

            case "Smugglers":
                switch (internalState) {
                    case 0:
                        return action.equalsIgnoreCase("attackResult");
                    case 1:
                        return action.equalsIgnoreCase("accept") || action.equalsIgnoreCase("decline");
                    case 2:
                        return action.equalsIgnoreCase("removeRare");
                    case 3:
                        return action.equalsIgnoreCase("removeBatteryFromComponent");
                    case 4:
                        return action.equalsIgnoreCase("addResources") || action.equalsIgnoreCase("removeResources") ||
                                action.equalsIgnoreCase("stopEffect");
                    default:
                        return false;
                }

            case "WarZone":
                switch (internalState) {
                    case 0:
                        return false; // Stato automatico
                    case 1:
                        return false; // Stato automatico
                    case 2:
                        return action.equalsIgnoreCase("removeAstro");
                    case 3:
                        return action.equalsIgnoreCase("removeResources");
                    case 4:
                        return action.equalsIgnoreCase("rollShotDice");
                    case 5:
                        return action.equalsIgnoreCase("activateShield") || action.equalsIgnoreCase("declineShield");
                    case 6:
                        return action.equalsIgnoreCase("applyEffect");
                    default:
                        return false;
                }

            default:
                // Comportamento di default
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

    // Getters for use by panels
    public Map<String, Object> getLocalModel() {
        return Collections.unmodifiableMap(localModel);
    }

    public String getCurrentState() {
        return currentState;
    }

    public String getCurrentPlayer() {
        return currentPlayer;
    }

    public String getCurrentCard() {
        return currentCard;
    }

    public int getInternalState() {
        return internalState;
    }

    public boolean isCurrentPlayer() {
        return playerName != null && playerName.equals(currentPlayer);
    }

    /**
     * Initialize valid actions for each game state
     */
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

    public void showError(String errorMessage) {
        DialogHelper.showErrorDialog("Error", errorMessage);
    }

    public static void main(String[] args) {
        AppLauncher.main(args);
    }
}