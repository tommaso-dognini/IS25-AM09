package it.polimi.ingsw.is25am09.Client;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.is25am09.Client.View.MainGamePane;
import it.polimi.ingsw.is25am09.Socket.Client.SocketServerHandler;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.View.Color;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class GameGUI extends Application implements ClientConnection {
    private final String technology = "socket"; // change here to "rmi" if needed
    private final CommandProcessor commandProcessor;
    private String playerName;
    private boolean running;
    private MessageHandler messageHandler;
    private List<String> currentBatch;
    private final Serializer serializer;
    private boolean registrationPending = false;
    private boolean registrationSuccess = false;
    private final Object registrationLock = new Object();

    // JavaFX components
    private Stage primaryStage;
    private BorderPane root;
    private StatusPanel statusPanel;
    private MainGamePane gamePane;

    // Game state variables
    private String currentCard = "";
    private String currentPlayer = "";
    private int internalState = 0;
    private String currentState = "WAITING";
    private Map<String, List<String>> validActionsPerState;
    private Map<String, Object> localModel;
    private SocketServerHandler serverHandler;

    // Interface for message handling (same as CLI)
    public interface MessageHandler {
        void sendMessage(String message, SocketServerHandler out);
        void sendBatchMessages(List<String> messages, SocketServerHandler out);
    }

    public GameGUI() {
        this.commandProcessor = new CommandProcessor();
        this.running = false;
        this.currentBatch = new ArrayList<>();
        this.validActionsPerState = initValidActionsPerState();
        this.serializer = new Serializer();

        // Initialize local model (same as in GameCLI)
        this.localModel = new ConcurrentHashMap<>();
        initLocalModel();
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Galaxy Trucker");

        // Create root layout
        root = new BorderPane();
        root.setPadding(new Insets(10));

        // Create status panel
        statusPanel = new StatusPanel(this);
        root.setTop(statusPanel);

        // Create main game pane
        gamePane = new MainGamePane(this);
        root.setCenter(gamePane);

        // Create scene
        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> {
            if (running && serverHandler != null) {
                GameMessage quitMessage = commandProcessor.createQuitGameMessage(playerName);
                try {
                    String jsonMessage = serializer.serializeMessage(quitMessage);
                    messageHandler.sendMessage(jsonMessage, serverHandler);
                } catch (Exception ex) {
                    System.err.println("Error sending quit message: " + ex.getMessage());
                }
            }
        });

        primaryStage.show();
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

    public void initialize(SocketServerHandler out) {
        this.serverHandler = out;
        this.messageHandler = new ConsoleMessageHandler();

        // Show login dialog
        LoginDialog loginDialog = new LoginDialog();
        Optional<String> result = loginDialog.showAndWait();

        if (result.isPresent()) {
            String tempPlayerName = result.get();
            if (tempPlayerName.isEmpty()) {
                showError("Player name cannot be empty");
                initialize(out);
                return;
            }

            commandProcessor.setPlayerName(tempPlayerName);

            // Send player addition message
            GameMessage addPlayerMessage = commandProcessor.createAddPlayerMessage(tempPlayerName);
            try {
                String jsonMessage = serializer.serializeMessage(addPlayerMessage);

                // Set waiting state before sending the message
                synchronized (registrationLock) {
                    registrationPending = true;
                    registrationSuccess = false;
                }

                // Send the message
                messageHandler.sendMessage(jsonMessage, out);

                // Wait for confirmation
                if (waitForRegistrationConfirmation()) {
                    playerName = tempPlayerName;
                    running = true;
                    primaryStage.setTitle("Galaxy Trucker - " + playerName);
                    primaryStage.show();
                } else {
                    // Registration failed, try again
                    initialize(out);
                }
            } catch (Exception e) {
                showError("Error serializing add player message: " + e.getMessage());
                initialize(out);
            }
        } else {
            // User cancelled, close application
            Platform.exit();
        }
    }

    private boolean waitForRegistrationConfirmation() {
        synchronized (registrationLock) {
            try {
                // Wait up to 3 seconds for response
                if (registrationPending) {
                    registrationLock.wait(3000);
                }

                boolean success = registrationSuccess;

                // Reset flags after waiting
                registrationPending = false;
                registrationSuccess = false;

                return success;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
    }

    public void run(SocketServerHandler out) {
        if (!running) {
            initialize(out);
            if (!running) return;
        }
    }

    /**
     * Process a command from the UI and send it to the server
     */
    public void processCommand(String action, Object... params) {
        GameMessage message = commandProcessor.createMessage(action, playerName, params);
        if (message != null) {
            processMessage(message, serverHandler);
        }
    }

    /**
     * Process a message, validating it for current game state and player
     */
    public void processMessage(GameMessage message, SocketServerHandler out) {
        if (message == null) return;

        String action = message.getAction();

        // Check if action is valid for current state
        if (!isActionValidForCurrentState(action)) {
            showError("Action '" + action + "' is not valid in the " + currentState + " state!");
            return;
        }

        // Check if current player for states that require it
        if (!Objects.equals(currentState, "WAITING") &&
                !Objects.equals(currentState, "ASSEMBLING") &&
                !Objects.equals(currentState, "SHIPCHECKING") &&
                !Objects.equals(currentState, "INHABITANTSPLACING")) {

            if (!message.getPlayerName().equals(currentPlayer)) {
                showError("It's not your turn! Current player is: " + currentPlayer);
                return;
            }
        }

        // Additional validation for TURN state based on internalState
        if (Objects.equals(currentState, "TURN")) {
            boolean isValid = validateTurnStateAction(action);
            if (!isValid) {
                showError("Action '" + action + "' is not valid with the current internal state: " + internalState);
                return;
            }
        }

        // Additional validation for ACTIVATE state
        if (Objects.equals(currentState, "ACTIVATE")) {
            boolean isValid = validateActivateStateAction(action);
            if (!isValid) {
                showError("Action '" + action + "' is not valid with the current internal state: " + internalState);
                return;
            }
        }

        String jsonMessage = null;

        // Special case for batch handling of rotations
        if (action.contains("rotate")) {
            // Rotation commands can be batched
            try {
                jsonMessage = serializer.serializeMessage(message);
                currentBatch.add(jsonMessage);
            } catch (JsonProcessingException e) {
                showError("Error serializing message: " + e.getMessage());
            }
        } else {
            // If non-rotation command, send any batched rotation commands first
            if (!currentBatch.isEmpty()) {
                sendCurrentBatch(out);
            }

            // Send the current message
            try {
                jsonMessage = serializer.serializeMessage(message);
                messageHandler.sendMessage(jsonMessage, out);
            } catch (Exception e) {
                showError("Error serializing message: " + e.getMessage());
            }
        }
    }

    private void sendCurrentBatch(SocketServerHandler out) {
        if (!currentBatch.isEmpty()) {
            messageHandler.sendBatchMessages(new ArrayList<>(currentBatch), out);
            currentBatch.clear();
        }
    }

    @Override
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
                showError("Error processing update: " + e.getMessage());
                e.printStackTrace(); // For debugging
            }
        }
    }

    @Override
    public void reportError(String details) {
        showError(details);
    }

    @Override
    public String getPlayerName() {
        return playerName;
    }

    // Methods to handle state updates
    public void onGameStateChanged(String newState) {
        try {
            this.currentState = newState;
            Platform.runLater(() -> {
                gamePane.showState(newState);
                statusPanel.updateStatus();
            });
        } catch (IllegalArgumentException e) {
            showError("Unknown game state: " + newState);
        }
    }

    public void onCurrentPlayerChanged(String newPlayer) {
        this.currentPlayer = newPlayer;
        Platform.runLater(() -> statusPanel.updateStatus());
    }

    public void onCurrentCardChanged(String newCard) {
        this.currentCard = newCard;
        Platform.runLater(() -> statusPanel.updateStatus());
    }

    public void onInternalStateChanged(int newInternalState) {
        this.internalState = newInternalState;
        Platform.runLater(() -> statusPanel.updateStatus());
    }

    // Handlers for different message types
    private void handleStateUpdate(StateUpdateMessage update) {
        onGameStateChanged(update.getGameState());
        onCurrentPlayerChanged(update.getCurrentPlayer());
        onCurrentCardChanged(update.getCurrentCard());
        onInternalStateChanged(update.getInternalState());
    }

    public void handleGameUpdate(GameUpdateMessage update) {
        // Handle registration confirmation
        if (registrationPending) {
            synchronized (registrationLock) {
                switch (update.getMessageType()) {
                    case "REGISTRATION_ERROR":
                        Platform.runLater(() -> showError(update.getDescription()));
                        registrationSuccess = false;
                        registrationPending = false;
                        registrationLock.notify();
                        return;
                    case "REGISTRATION_SUCCESS":
                        registrationSuccess = true;
                        registrationPending = false;
                        registrationLock.notify();
                        // Continue with normal processing for this message
                        break;
                    case "PLAYER_JOIN":
                        // If there's no specific confirmation message, use this
                        Map<String, Object> modelUpdates = update.getModelUpdates();
                        List<String> players = (List<String>) modelUpdates.get("players");
                        if (players != null && !players.isEmpty()) {
                            String lastJoinedPlayer = players.get(players.size() - 1);
                            if (lastJoinedPlayer.equals(commandProcessor.getPlayerName())) {
                                registrationSuccess = true;
                                registrationPending = false;
                                registrationLock.notify();
                            }
                        }
                        break;
                }
            }
        }

        // Show notification about update
        Platform.runLater(() -> statusPanel.showNotification(update.getMessageType() + ": " + update.getDescription()));

        // Update local model
        Map<String, Object> modelUpdates = update.getModelUpdates();
        for (Map.Entry<String, Object> entry : modelUpdates.entrySet()) {
            updateLocalModel(entry.getKey(), entry.getValue());
        }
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

    // UI Helper methods
    public void showError(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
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

    // Message handler implementation for console output (same as in GameCLI)
    public static class ConsoleMessageHandler implements MessageHandler {
        @Override
        public void sendMessage(String message, SocketServerHandler out) {
            System.out.println("[DEBUG] Message created: " + message);
            out.send(message);
        }

        @Override
        public void sendBatchMessages(List<String> messages, SocketServerHandler out) {
            System.out.println("[DEBUG] Batch with " + messages.size() + " messages created");
            for (String message : messages) {
                System.out.println("[DEBUG]   - " + message);
                out.send(message);
            }
        }
    }

    public static void main(String[] args) {
        AppLauncher.main(args);
    }
}