package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.Client.ConnectionFactory.ConnectionFactory;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;
import it.polimi.ingsw.is25am09.View.Color;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.*;


public class GameCLI implements UI{
    // technology
    private VirtualServer server; // Reference to the communication technology

    private final CommandProcessor commandProcessor;
    private String playerName;
    private boolean running;
    //private final MessageHandler messageHandler;
    private List<GameMessage> currentBatch;
    private boolean registrationPending = false;
    private boolean registrationSuccess = false;
    private final Object registrationLock = new Object();

    // variabili di stato (mandate dal game per aggiornamento)
    private String currentCard;
    private String currentPlayer;
    private int internalState;
    private String currentState;
    private Serializer serializer;

    // Map of valid actions for each game state
    private final Map<String, List<String>> validActionsPerState;
    private Map<String, Object> localModel;

    private String gameId;
    private CLILobbyInterface lobbyInterface;
    private boolean inLobby = true;

    public void setServer(VirtualServer server) {
        this.server = server;
    }



    public GameCLI() {
        this.commandProcessor = new CommandProcessor();
        //this.messageHandler = messageHandler;
        this.running = false;
        this.currentState = "WAITING";
        this.currentBatch = new ArrayList<>();
        this.validActionsPerState = initValidActionsPerState();
        this.currentCard = "";
        this.currentPlayer = "";
        this.internalState = 0;
        this.localModel = new HashMap<>();
        this.serializer = new Serializer();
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

        Runtime.getRuntime().addShutdownHook(new Thread(this::performQuit));
    }

    /**
 * Handles graceful termination when application is shut down
 */
private void performQuit() {
    if (!running || server == null || commandProcessor == null) {
        return; // Nothing to do if not running or server not initialized
    }
    
    System.out.println("\n🚀 Gracefully shutting down...");
    
    // Send any pending batch commands
    if (!currentBatch.isEmpty()) {
        try {
            sendBatch(currentBatch);
        } catch (Exception e) {
            System.out.println(Color.RED + "Error sending batched commands during shutdown: " + e.getMessage() + Color.RESET);
        }
    }
    
    // Send quit message
    try {
        String playerName = commandProcessor.getPlayerName();
        if (playerName != null && !playerName.isEmpty()) {
            GameMessage quitMessage = commandProcessor.createQuitGameMessage(playerName);
            server.send(quitMessage);
            System.out.println("🌌 Goodbye, space traveler! Quit message sent.");
        }
    } catch (Exception e) {
        System.out.println(Color.RED + "Error sending quit message during shutdown: " + e.getMessage() + Color.RESET);
    }
}

    public void onGameStateChanged(String newState) {
        try {
            this.currentState = newState;
            System.out.println( Color.RED  + "[STATE UPDATE] Game state: " + this.currentState+Color.RESET);
        } catch (IllegalArgumentException e) {
            System.out.println( Color.RED  +  "Unknown game state: " + newState+Color.RESET);
        }
    }

    public void onCurrentPlayerChanged(String newPlayer) {
        this.currentPlayer = newPlayer;
        if (!currentState.equals("WAITING") &&  !currentState.equals("ASSEMBLING") && !currentState.equals("INHABITANTSPLACING") && !currentState.equals("SHIPCHECKING")) {
            System.out.println( Color.RED + "[STATE UPDATE] Current player: " + newPlayer+Color.RESET);
        }
    }

    public void onCurrentCardChanged(String newCard) {
        this.currentCard = newCard;
        if (!currentState.equals("WAITING") &&  !currentState.equals("ASSEMBLING") && !currentState.equals("INHABITANTSPLACING") && !currentState.equals("SHIPCHECKING")) {
            System.out.println( Color.RED + "[STATE UPDATE] Current card: " + newCard+Color.RESET);
        }
    }

    public void onInternalStateChanged(int newInternalState) {
        this.internalState = newInternalState;
    }


    @Override
    public void reportError(String details) {
        if (inLobby && lobbyInterface != null) {
            lobbyInterface.handleLobbyResponse(details);
        } else {
            System.err.print("\n[ERROR] " + details + "\n> ");
            if (details.toLowerCase().contains("shutting down")) {
                System.out.println("❌ Server is shutting down. Exiting...");
                System.exit(0);
            }
        }
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
        this.inLobby = false;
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
        turnActions.add("removeBattery");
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

    private boolean waitForRegistrationConfirmation() {
        synchronized (registrationLock) {
            try {
                // Aspetta fino a 3 secondi per la risposta
                if (registrationPending) {
                    registrationLock.wait(3000);
                }
                
                // Save the success status before resetting
                boolean wasSuccessful = registrationSuccess;
                
                // Reset the flags
                registrationPending = false;
                registrationSuccess = false;
                registrationLock.notify();

                // Return the status we saved
                return wasSuccessful;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                // Reset dei flags dopo l'attesa
                registrationPending = false;
                registrationSuccess = false;
                registrationLock.notify();
                return false;
            }
        }
    }

    @Override
    public void run() {
        System.out.println("[DEBUG] GameCLI.run() called, gameId=" + gameId);

        if (gameId != null) {
            System.out.println("[DEBUG] GameCLI: Direct game mode via run()");
            this.inLobby = false;
            runGame(); // ✅ Solo runGame(), non più initializeGame()
        } else {
            System.out.println("[DEBUG] GameCLI: Connection-only mode, not starting game flow");
        }
    }

    public void initialize(ConnectionFactory connectionFactory) {
        System.out.println("[DEBUG] GameCLI.initialize() called, inLobby=" + inLobby + ", gameId=" + gameId);

        if (inLobby && gameId == null) {
            System.out.println("[DEBUG] Lobby mode - showing lobby interface");
            showLobbyInterface();
        } else if (gameId != null) {
            System.out.println("[DEBUG] Direct game mode");
            this.inLobby = false;
            runGame(); // ✅ Solo runGame(), non più initializeGame()
        } else {
            System.out.println("[DEBUG] Connection-only mode");
        }
    }

    private void showLobbyInterface() {
        System.out.println("[DEBUG] Creating CLILobbyInterface...");
        lobbyInterface = new CLILobbyInterface(server);

        lobbyInterface.showLobby().thenAccept(selectedGameId -> {
            System.out.println("[DEBUG] Game selected: " + selectedGameId);
            this.gameId = selectedGameId;

            // ✅ IMPORTANTE: NON impostare subito inLobby = false
            // Lo faremo solo DOPO aver registrato il player
            System.out.println("[DEBUG] Mantengo inLobby=true fino alla registrazione del player");

            System.out.println("[DEBUG] Continuing with game for gameId: " + selectedGameId);
            runGame(); // ✅ Solo runGame(), non più initializeGame()
        });
    }

    private void runGame() {
        Scanner scanner = new Scanner(System.in);

        // ===== FASE REGISTRAZIONE NOME (da initializeGame) =====
        if (commandProcessor.getPlayerName() == null) {
            boolean nameAccepted = false;
            String tempPlayerName = "";

            // Mostra ASCII art solo se non abbiamo già un nome
            System.out.println("........................................................................................................................\n" +
                    "....................................................@@.............@@@@@@......@@@@@....@@@@..@@@@@@...@@@@@............\n" +
                    "...............@@@@@@@@@@@@@.....@@@@@@@@@......@@@@@@...........@@@@@@@@@....@@@@@@@..@@@@@@.@@@@@@...@@@@@............\n" +
                    ".............@@@@@@@@@@@@@@@@....@@@@@@@@@@.....@@@@@@...........@@@@@@@@@.....@@@@@@.@@@@@@...@@@@@..@@@@@.............\n" +
                    ".............@@@@@@@@@@@@@@@....@@@@@@@@@@@.....@@@@@@..........@@@@@@@@@@......@@@@@@@@@@@....@@@@@@.@@@@@.............\n" +
                    ".............@@@@@@...@@@@@@....@@@@@@@@@@@.....@@@@@@..........@@@@@@@@@@@......@@@@@@@@@.....@@@@@@@@@@@..............\n" +
                    ".............@@@@@@...@@.......@@@@@@.@@@@@.....@@@@@@.........@@@@@@.@@@@@.......@@@@@@@.......@@@@@@@@@@..............\n" +
                    ".............@@@@@@............@@@@@@.@@@@@@....@@@@@..........@@@@@..@@@@@.......@@@@@@@.......@@@@@@@@@...............\n" +
                    ".............@@@@@@.@@@@@@@@...@@@@@..@@@@@@....@@@@@..........@@@@@..@@@@@......@@@@@@@@........@@@@@@@@...............\n" +
                    ".............@@@@@@.@@@@@@@...@@@@@@...@@@@@....@@@@@.........@@@@@@@@@@@@@@....@@@@@@@@@@........@@@@@..............@..\n" +
                    ".............@@@@@@..@@@@@@...@@@@@@@@@@@@@@@...@@@@@...@@@...@@@@@@@@@@@@@@...@@@@@@@@@@@@.......@@@@@.................\n" +
                    ".............@@@@@@...@@@@@...@@@@@@@@@@@@@@@...@@@@@@@@@@@...@@@@@....@@@@@..@@@@@@..@@@@@@......@@@@@.................\n" +
                    ".............@@@@@@@@@@@@@@..@@@@@@....@@@@@@..@@@@@@@@@@@@..@@@@@@....@@@@@@@@@@@@....@@@@@......@@@@@.................\n" +
                    "..............@@@@@@@@@@@@...@@@@@@.....@@@@@..@@@@@@@@@@@...@@@@@..............@@.....@@........@@@@@..@@@@@@@@@@@@....\n" +
                    "...............@@@@@@@@@.....@@@..............................@@@@@@@@.....@@@@@...@@@@@..@@@@@@@@@@@@..@@@@@@@@@@@@@...\n" +
                    ".................@.......@@@@@@@@@@.....@@@@@....@@@@@@....@@@@@@@@@@@@@..@@@@@@..@@@@@@..@@@@@@@@@@@@..@@@@@@@@@@@@@...\n" +
                    "......@@@@@@@@@@@@..@@@@@@@@@@@@@@@@...@@@@@@....@@@@@@...@@@@@@@@@@@@@@..@@@@@...@@@@@...@@@@@@@@@@@...@@@@@@@@@@@@@...\n" +
                    ".@@@@@@@@@@@@@@@@@.@@@@@@@@@@@@@@@@@@..@@@@@@....@@@@@@...@@@@@@@@@@@@@@..@@@@@..@@@@@.....@@@@@.........@@@@@..@@@@@...\n" +
                    ".@@@@@@@@@@@@@@@@@.@@@@@@@@@@@@@@@@@@..@@@@@@....@@@@@@...@@@@@@..@@@@@...@@@@@.@@@@@@.....@@@@@@@@@.....@@@@@.@@@@@....\n" +
                    ".@@@@@@@@@@@@@@@@....@@@@@@@..@@@@@@...@@@@@@....@@@@@@...@@@@@...........@@@@@@@@@@@......@@@@@@@@@.....@@@@@@@@@@.....\n" +
                    "......@@@@@@@........@@@@@@...@@@@@@...@@@@@@....@@@@@...@@@@@@...........@@@@@@@@@@......@@@@@@@@@@.....@@@@@@@@@@.....\n" +
                    "......@@@@@@@........@@@@@@..@@@@@@....@@@@@@...@@@@@@...@@@@@@...........@@@@@@@@@@......@@@@@..........@@@@@@@@@@@....\n" +
                    "......@@@@@@@........@@@@@@.@@@@@@.....@@@@@@...@@@@@@...@@@@@@...@@@@@...@@@@@@@@@@@.....@@@@@@@@@@.....@@@@..@@@@@@...\n" +
                    "......@@@@@@@........@@@@@@@@@@@@@.....@@@@@@...@@@@@@...@@@@@@..@@@@@...@@@@@.@@@@@@.....@@@@@@@@@@.....@@@....@@@@....\n" +
                    "......@@@@@@.........@@@@@@@@@@@@@@....@@@@@@..@@@@@@....@@@@@@@@@@@@@...@@@@@..@@@@@@....@@@@@@@@@@....@@@@............\n" +
                    "......@@@@@@.........@@@@@@.@@@@@@@@@...@@@@@@@@@@@@@.....@@@@@@@@@@@....@@@@@...@@@......@@............................\n" +
                    "......@@@@@@.........@@@@@....@@@@@@@...@@@@@@@@@@@@.......@@@@@@@@.....................................................\n" +
                    "......@@@@@@.........@@@@@.....@@@........@@@@@.........................................................................\n" +
                    "......@@@@@@.........@@.................................................................................................\n" +
                    "...............................................................................................@........................\n" +
                    "..............................................................................................@.........................");

            while (!nameAccepted) {
                System.out.print("Enter your player name: ");
                tempPlayerName = scanner.nextLine().trim();

                if (tempPlayerName.isEmpty()) {
                    System.out.println(Color.RED + "Player name cannot be empty" + Color.RESET);
                    continue;
                }

                commandProcessor.setPlayerName(tempPlayerName);

                // Invia il messaggio di aggiunta del giocatore
                GameMessage addPlayerMessage = commandProcessor.createAddPlayerMessage(tempPlayerName);
                try {
                    // Imposta lo stato di attesa PRIMA di inviare il messaggio
                    synchronized (registrationLock) {
                        registrationPending = true;
                        registrationSuccess = false;
                    }

                    // Invia il messaggio
                    send(addPlayerMessage);

                    // Attendi la risposta
                    if (waitForRegistrationConfirmation()) {
                        playerName = tempPlayerName;
                        System.out.println("Player name set to: " + playerName);
                        running = true;
                        nameAccepted = true;
                    }
                } catch (Exception e) {
                    System.out.println(Color.RED + "Error serializing add player message: " + e.getMessage() + Color.RESET);
                    continue;
                }
            }
        } else {
            // Nome già impostato, solo per gameId mode
            if (gameId != null) {
                String playerName = commandProcessor.getPlayerName();
                GameMessage addPlayerMessage = commandProcessor.createAddPlayerMessage(playerName);
                try {
                    server.send(addPlayerMessage);
                    System.out.println("🔗 Sent player registration for existing game: " + gameId);
                } catch (Exception e) {
                    System.err.println("❌ Error adding player to game: " + e.getMessage());
                    return;
                }
            }
            running = true;
        }

        // ===== LOOP PRINCIPALE DEL GIOCO =====
        String input;
        System.out.println("🌌 Welcome to Galaxy Trucker!");
        System.out.println("Type 'help' for available commands or 'exit' to quit.");

        while (running) {
            printHelp();
            input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("exit")) {
                running = false;
                performQuit();
                System.out.println("🌌 Goodbye, space traveler!");
                continue;
            }

            if (input.equalsIgnoreCase("debug")) {
                printDebugInfo();
                continue;
            }

            if (input.equalsIgnoreCase("sendbatch")) {
                sendBatch(currentBatch);
                continue;
            }

            if (input.equalsIgnoreCase("showmodel")) {
                showLocalModelStatus();
                continue;
            }

            if (input.equalsIgnoreCase("showassembling") && currentState.equals("ASSEMBLING")) {
                showAssemblingBoard();
                continue;
            }

            if (input.equalsIgnoreCase("showbooked") && currentState.equals("ASSEMBLING")) {
                showBookedComponents();
                continue;
            }

            if (input.equalsIgnoreCase("showhandled") && currentState.equals("ASSEMBLING")) {
                showHandledComponent();
                continue;
            }

            if (input.equalsIgnoreCase("showship")) {
                showShipBoard();
                continue;
            }

            if (input.equalsIgnoreCase("showpositions")) {
                System.out.println("📍 Positions: " + localModel.get("flightboard_positions"));
                continue;
            }

            // Processa il comando normale
            GameMessage message = commandProcessor.parseCommand(input);
            if (message != null) {
                processMessage(message);
            }
        }
    }

    // Metodo per gestire gli update da Socket (per CLI)
    public void showUpdate(String jsonMessage) {
        System.out.println("[GAMECLI] showUpdate() called - inLobby=" + inLobby + ", gameId=" + gameId);

        // Special cases for registration updates
        String playerName = commandProcessor.getPlayerName();

        // ✅ FIX: Process registration messages quando abbiamo un gameId (transizione lobby→game)
        if (gameId != null && playerName != null && !playerName.isEmpty()) {

            // Se abbiamo un gameId ma siamo ancora inLobby, significa che stiamo facendo la transizione
            if (inLobby) {
                System.out.println("[GAMECLI] Processing transition from lobby to game");

                // Processa tutti i messaggi durante la transizione
                if (jsonMessage.contains("PLAYER_JOIN") ||
                        jsonMessage.contains("REGISTRATION_ERROR") ||
                        jsonMessage.contains("has join the game") ||
                        jsonMessage.contains("REGISTRATION_SUCCESS") ||
                        jsonMessage.contains("\"playerName\":\"" + playerName + "\"")) {

                    System.out.println("[GAMECLI] Processing registration message during transition");
                    // Continua con il processing normale
                } else {
                    System.out.println("[GAMECLI] Processing general game message during transition");
                    // Processa anche messaggi generali del gioco durante la transizione
                }
            }
        }
        // Messaggi di lobby normale (quando gameId è null)
        else if (inLobby && gameId == null) {
            // If our player name is in the message, it's likely about our registration
            if (playerName != null && !playerName.isEmpty() &&
                    jsonMessage.contains("\"playerName\":\"" + playerName + "\"")) {
                System.out.println("[GAMECLI] Found our player name in lobby message - processing");
                // Continue processing
            }
            // Standard registration message types
            else if (jsonMessage.contains("PLAYER_JOIN") ||
                    jsonMessage.contains("REGISTRATION_ERROR") ||
                    jsonMessage.contains("has join the game") ||
                    jsonMessage.contains("REGISTRATION_SUCCESS")) {
                System.out.println("[GAMECLI] Found registration keyword in lobby message - processing");
                // Continue processing
            }
            else {
                System.out.println("[GAMECLI] Ignoring non-registration message in pure lobby mode: " +
                        (jsonMessage.length() > 50 ? jsonMessage.substring(0, 50) + "..." : jsonMessage));
                return; // Ignore other game updates when in pure lobby mode
            }
        }

        // Regular processing continues...
        try {
            System.out.println("[GAMECLI] Attempting to deserialize message...");
            GameMessage baseMessage = serializer.deserializeMessage(jsonMessage);
            System.out.println("[GAMECLI] Deserialized base message, action: " + baseMessage.getAction());

            if ("stateUpdate".equals(baseMessage.getAction())) {
                System.out.println("[GAMECLI] Processing as StateUpdateMessage");
                StateUpdateMessage stateUpdate = serializer.deserializeStateUpdateMessage(jsonMessage);
                handleStateUpdate(stateUpdate);
            } else {
                System.out.println("[GAMECLI] Processing as GameUpdateMessage");
                GameUpdateMessage gameUpdate = serializer.deserializeGameUpdateMessage(jsonMessage);
                System.out.println("[GAMECLI] GameUpdate type: " + gameUpdate.getMessageType());
                handleGameUpdate(gameUpdate);
            }
            System.out.println("[GAMECLI] Message processing completed successfully");
        } catch (IOException e) {
            System.err.println("[GAMECLI] Error in message processing: " + e.getMessage());
            e.printStackTrace();
            System.err.println("[GAMECLI] Problematic JSON: " + jsonMessage);
        } catch (Exception e) {
            System.err.println("[GAMECLI] Unexpected error in message processing: " + e.getMessage());
            e.printStackTrace();
            System.err.println("[GAMECLI] Problematic JSON: " + jsonMessage);
        }
    }

    public void send(GameMessage message) throws RemoteException {
        if (message == null) return;

        try {
            server.send(message);
            System.out.println("[DEBUG] Message created: " + message);
        } catch (RemoteException e) {
            System.err.println("Server connection error when sending message: " + e.getMessage());
        }
    }

    /**
     * Sends a batch of GameMessages using the configured technology (Socket or RMI)
     * @param messages List of GameMessages to send as a batch
     */
    public void sendBatch(List<GameMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            return;
        }

        System.out.println("Sending batch with " + messages.size() + " commands:");
        for (GameMessage message : messages) {
            try {
                server.send(message);
                System.out.println("[DEBUG]   - " + message);
            } catch (RemoteException e) {
                System.err.println("Server connection error when sending message: " + e.getMessage());
            }
        }
        currentBatch.clear();
    }

    /**
     * Processes a message, checking if it's valid for the current game state, player,
     * and internal state before sending it to the server.
     *
     * @param message The GameMessage to process
     */
    public void processMessage(GameMessage message) {
        if (message == null) return;

        String action = message.getAction();

        // Check if action is valid for current state
        if (!isActionValidForCurrentState(action)) {
            System.out.println( Color.RED + "Action '" + action + "' is not valid in the " + currentState + " state!"+Color.RESET);
            return;
        }

        // Check if current player for states that require it
        if (!Objects.equals(currentState, "WAITING") &&
                !Objects.equals(currentState, "ASSEMBLING") &&
                !Objects.equals(currentState, "SHIPCHECKING") &&
                !Objects.equals(currentState, "INHABITANTSPLACING")) {

            if (!message.getPlayerName().equals(currentPlayer)) {
                System.out.println( Color.RED + "It's not your turn! Current player is: " + currentPlayer+Color.RESET);
                return;
            }
        }

        // Additional validation for TURN state based on internalState
        if (Objects.equals(currentState, "TURN")) {
            boolean isValid = validateTurnStateAction(action);
            if (!isValid) {
                System.out.println( Color.RED + "Action '" + action + "' is not valid with the current internal state: " + internalState+Color.RESET);
                return;
            }
        }

        // Additional validation for ACTIVATE state
        if (Objects.equals(currentState, "ACTIVATE")) {
            boolean isValid = validateActivateStateAction(action);
            if (!isValid) {
                System.out.println( Color.RED + "Action '" + action + "' is not valid with the current internal state: " + internalState+Color.RESET);
                return;
            }
        }
        // Special case for batch handling of rotations


        // If non-rotation command, send any batched rotation commands first
        if (!currentBatch.isEmpty()) {
            sendBatch(currentBatch);
        }

        // Send the current message according to the set technology
        try {
            send(message);
        } catch (RemoteException e) {
            System.out.println("Error sending message: " + e.getMessage());
        }

    }

    /**
     * Validates if an action is valid for the current internal state in TURN state
     *
     * @param action The action to validate
     * @return true if the action is valid for the current internal state
     */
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

    /**
     * Validates if an action is valid for the current internal state in ACTIVATE state
     *
     * @param action The action to validate
     * @return true if the action is valid for the current internal state
     */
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
     * Filters actions available in the TURN state based on the current internal state and card
     *
     * @param actions The list of actions available in the TURN state
     * @return The filtered list of actions
     */
    private List<String> filterTurnStateActions(List<String> actions) {
        List<String> filtered = new ArrayList<>();

        // Per tutti i tipi di carte
        if (internalState == -5) {
            for (String action : actions) {
                if (action.equalsIgnoreCase("removeBattery")) {
                    filtered.add(action);
                }
            }
            return filtered;
        }

        // Filtraggio specifico per carta e stato interno
        switch (currentCard) {
            case "AbandonedShip":
                switch (internalState) {
                    case 0:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("acceptPaymentAndReward") || action.equalsIgnoreCase("decline")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 2:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("removeAstro")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 3:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("addCosmicCredits")) {
                                filtered.add(action);
                            }
                        }
                        break;
                }
                break;

            case "AbandonedStation":
                switch (internalState) {
                    case 0:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("accept") || action.equalsIgnoreCase("decline")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 1:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("removeResources") || action.equalsIgnoreCase("addResources") ||
                                    action.equalsIgnoreCase("stopEffect")) {
                                filtered.add(action);
                            }
                        }
                        break;
                }
                break;

            case "Epidemy":
            case "StarDust":
                // Non ci sono azioni manuali per queste carte
                break;

            case "MeteorShower":
                switch (internalState) {
                    case 0:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("rollMeteorDice")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 1:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("applyEffect")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 2:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("activateShield") || action.equalsIgnoreCase("declineShield")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 3:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("activateDoubleCannon") || action.equalsIgnoreCase("declineDoubleCannon")) {
                                filtered.add(action);
                            }
                        }
                        break;
                }
                break;

            case "Pirates":
                switch (internalState) {
                    case 0:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("attackResult")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 1:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("accept") || action.equalsIgnoreCase("decline")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 2:
                    case 3:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("rollShotDice")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 4:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("acceptReward") || action.equalsIgnoreCase("declineReward")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 5:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("activateShield") || action.equalsIgnoreCase("declineShield")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 6:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("applyEffect")) {
                                filtered.add(action);
                            }
                        }
                        break;
                }
                break;

            case "Planets":
                switch (internalState) {
                    case 0:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("choosePlanet") || action.equalsIgnoreCase("decline")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 2:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("addResources") || action.equalsIgnoreCase("removeResources") ||
                                    action.equalsIgnoreCase("stopEffect")) {
                                filtered.add(action);
                            }
                        }
                        break;
                }
                break;

            case "Slavers":
                switch (internalState) {
                    case 0:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("attackResult")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 1:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("removeAnInhabitant")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 4:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("acceptReward") || action.equalsIgnoreCase("declineReward")) {
                                filtered.add(action);
                            }
                        }
                        break;
                }
                break;

            case "Smugglers":
                switch (internalState) {
                    case 0:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("attackResult")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 1:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("accept") || action.equalsIgnoreCase("decline")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 2:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("removeRare")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 3:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("removeBatteryFromComponent")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 4:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("addResources") || action.equalsIgnoreCase("removeResources") ||
                                    action.equalsIgnoreCase("stopEffect")) {
                                filtered.add(action);
                            }
                        }
                        break;
                }
                break;

            case "WarZone":
                switch (internalState) {
                    case 2:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("removeAstro")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 3:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("removeResources")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 4:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("rollShotDice")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 5:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("activateShield") || action.equalsIgnoreCase("declineShield")) {
                                filtered.add(action);
                            }
                        }
                        break;
                    case 6:
                        for (String action : actions) {
                            if (action.equalsIgnoreCase("applyEffect")) {
                                filtered.add(action);
                            }
                        }
                        break;
                }
                break;
        }

        return filtered;
    }

    /**
     * Filters actions available in the ACTIVATE state based on the current internal state
     *
     * @param actions The list of actions available in the ACTIVATE state
     * @return The filtered list of actions
     */
    private List<String> filterActivateStateActions(List<String> actions) {
        List<String> filtered = new ArrayList<>();

        // Per tutti i tipi di carte
        if (internalState == -5) {
            for (String action : actions) {
                if (action.equalsIgnoreCase("removeBattery")) {
                    filtered.add(action);
                }
            }
            return filtered;
        }

        switch (internalState) {
            case 0:
                // Engine power activation state
                for (String action : actions) {
                    if (action.equalsIgnoreCase("acceptEnginePower") || action.equalsIgnoreCase("declineEnginePower")) {
                        filtered.add(action);
                    }
                }
                break;
            case 1:
                // Fire power activation state
                for (String action : actions) {
                    if (action.equalsIgnoreCase("acceptFirePower") || action.equalsIgnoreCase("declineFirePower")) {
                        filtered.add(action);
                    }
                }
                break;
        }

        return filtered;
    }

    /**
     * Checks if an action is valid for the current game state
     *
     * @param action The action to check
     * @return true if the action is valid for the current state
     */
    private boolean isActionValidForCurrentState(String action) {
        List<String> validActions = validActionsPerState.get(currentState);
        if (validActions == null) {
            return false;
        }

        return validActions.contains(action);
    }


    /**
     * Prints help information based on the current game state and internal state
     */
    private void printHelp() {
        if (inLobby) {
            System.out.println("\n=== LOBBY COMMANDS ===");
            System.out.println("Use the menu options to:");
            System.out.println("1. List available games");
            System.out.println("2. Create a new game");
            System.out.println("3. Join an existing game");
            System.out.println("4. Quit");
            return;
        }

        System.out.println("\n=== GALAXY TRUCKER ===");
        System.out.println("Current state: " + currentState);
        System.out.println("Internal state: " + internalState);

        if (currentPlayer != null && !currentPlayer.isEmpty()) {
            System.out.println("Current player: " + currentPlayer);
            if (currentPlayer.equals(playerName)) {
                System.out.println("IT'S YOUR TURN!");
            } else {
                System.out.println("Waiting for " + currentPlayer + " to make a move...");
            }
        }

        if (currentCard != null && !currentCard.isEmpty()) {
            System.out.println("Current card: " + currentCard);
        }

        System.out.println("\n=== AVAILABLE COMMANDS ===");
        System.out.println("(You can ignore case)");
        System.out.println("Commands available in the current state:");

        List<String> validActions = validActionsPerState.get(currentState);
        if (validActions != null) {
            List<String> filteredActions = validActions;

            if (Objects.equals(currentState, "TURN")) {
                filteredActions = filterTurnStateActions(validActions);
            } else if (Objects.equals(currentState, "ACTIVATE")) {
                filteredActions = filterActivateStateActions(validActions);
            }

            for (String action : filteredActions) {
                String syntax = commandProcessor.getCommandSyntax().get(action.toLowerCase());
                if (syntax != null) {
                    System.out.println("  " + syntax);
                }
            }
        }

        if (internalState == -5) {
            System.out.println("  removeBattery <x> <y> - Remove a battery from a component at the specified coordinates");
        }

        printContextHelp();

        System.out.println("\nSpecial commands:");
        System.out.println("  debug - Show current state and batch information");
        System.out.println("  sendbatch - Force send current batch (for testing)");
        System.out.println("  showmodel - Show local model state");
        if (currentState.equals("ASSEMBLING")){
            System.out.println("  showassembling - Show assembling board");
            System.out.println("  showbooked - Show your booked components");
            System.out.println("  showhandled - Show your currently handled component");
        }
        System.out.println("  showship - Show your shipboard");
        System.out.println("  showpositions - Show position on flightboard");
        System.out.println("  help - Show this help");
        System.out.println("  exit - Quit the game");
        System.out.println();
    }

    /**
     * Prints context-specific help based on current state and card
     */
    private void printContextHelp() {
        if (currentCard != null && !currentCard.isEmpty()) {
            if (currentState == "TURN") {
                switch (currentCard) {
                    case "AbandonedShip":
                        if (internalState == 0) {
                            System.out.println("\nAbandonedShip Card: You can accept payment and reward or decline.");
                        } else if (internalState == 2) {
                            System.out.println("\nAbandonedShip Card: You need to remove crew members. Use 'removeAstro' command.");
                        }
                        break;
                    case "AbandonedStation":
                        if (internalState == 0) {
                            System.out.println("\nAbandonedStation Card: You can accept or decline the card.");
                        } else if (internalState == 1) {
                            System.out.println("\nAbandonedStation Card: You can add/remove resources and stop the effect.");
                        }
                        break;
                    case "MeteorShower":
                        if (internalState == 0) {
                            System.out.println("\nMeteorShower Card: Roll dice for each meteor.");
                        } else if (internalState == 1) {
                            System.out.println("\nMeteorShower Card: Apply effect for each meteor.");
                        } else if (internalState == 2) {
                            System.out.println("\nMeteorShower Card: You can activate or decline shield.");
                        } else if (internalState == 3) {
                            System.out.println("\nMeteorShower Card: You can activate or decline double cannon.");
                        }
                        break;
                    case "Pirates":
                    case "Slavers":
                    case "Smugglers":
                        if (internalState == 0) {
                            System.out.println("\n" + currentCard + " Card: Attack result will be calculated.");
                        } else if (internalState == 4) {
                            System.out.println("\n" + currentCard + " Card: You can accept or decline reward.");
                        }
                        break;
                    case "Planets":
                        if (internalState == 0) {
                            System.out.println("\nPlanets Card: Choose a planet or decline.");
                        } else if (internalState == 2) {
                            System.out.println("\nPlanets Card: You can add/remove resources and stop the effect.");
                        }
                        break;
                    case "WarZone":
                        System.out.println("\nWarZone Card: Follow instructions for the current penalty line.");
                        break;
                }
            } else if (currentState == "ACTIVATE") {
                if (internalState == 0) {
                    System.out.println("\nYou need to accept or decline engine power for each engine.");
                } else if (internalState == 1) {
                    System.out.println("\nYou need to accept or decline fire power for each cannon.");
                }
            }
        }

        if (internalState == -5) {
            System.out.println("\nYou need to remove a battery to activate a component. Choose an energy holder.");
        }
    }

    /**
     * Prints debug information about the current game state
     */
    private void printDebugInfo() {
        System.out.println("\n=== DEBUG INFO ===");
        System.out.println("Player name: " + playerName);
        System.out.println("Current state: " + currentState);
        System.out.println("Current player: " + currentPlayer);
        System.out.println("Current card: " + currentCard);
        System.out.println("Internal state: " + internalState);
        System.out.println("Batch commands: " + currentBatch.size());

        if (!currentBatch.isEmpty()) {
            System.out.println("Batch contents:");
            for (GameMessage message : currentBatch) {
                System.out.println("  - " + message);
            }
        }
        System.out.println();
    }

    // Setter methods for game state updates
    public void setCurrentCard(String currentCard) {
        this.currentCard = currentCard;
    }

    public void setCurrentPlayer(String currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    public void setInternalState(int internalState) {
        this.internalState = internalState;
    }

    public void setCurrentState(String currentState) {
        this.currentState = currentState;
    }

    // Metodi helper per mostrare stato del model
    private void showShipBoard() {
        Object shipBoardData = localModel.get("your_ship_board");
        if (shipBoardData == null) {
            System.out.println("Shipboard not available");
            return;
        }

        if (!(shipBoardData instanceof Map)) {
            System.out.println("Invalid shipboard data format");
            return;
        }

        displayShipBoardTable((Map<String, Object>) shipBoardData);
    }

    private void displayShipBoardTable(Map<String, Object> shipData) {
        System.out.println("\n=== YOUR SHIPBOARD ===");

        int width = ((Number) shipData.get("width")).intValue();
        int height = ((Number) shipData.get("height")).intValue();
        int xOffset = ((Number) shipData.get("x_offset")).intValue();
        int yOffset = ((Number) shipData.get("y_offset")).intValue();

        List<List<Map<String, Object>>> grid = (List<List<Map<String, Object>>>) shipData.get("grid");
        List<List<String>> cellTypes = (List<List<String>>) shipData.get("cell_types");

        // Stampa la griglia con simboli
        System.out.println("\nShip grid:");
        // ... (mantieni la visualizzazione della griglia come prima) ...
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                String cellType = cellTypes.get(i).get(j);
                switch(cellType) {
                    case "ENGINE":
                        System.out.print("E ");
                        break;
                    case "CANNON":
                        System.out.print("C ");
                        break;
                    case "HOLD":
                        System.out.print("H ");
                        break;
                    case "CABIN":
                        System.out.print("B ");
                        break;
                    case "VITAL_SUPPORT":
                        System.out.print("V ");
                        break;
                    case "ENERGY_HOLDER":
                        System.out.print("G ");
                        break;
                    case "SHIELD":
                        System.out.print("S ");
                        break;
                    case "OCCUPIED":
                        System.out.print("■ ");
                        break;
                    case "EMPTY":
                        System.out.print("□ ");
                        break;
                    default:
                        System.out.print("X ");
                }
            }
            System.out.println();
        }

        // Aggiungi la sezione di dettagli dei componenti
        System.out.println("\n=== COMPONENTS DETAIL ===");

        boolean hasComponents = false;
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if ("OCCUPIED".equals(cellTypes.get(i).get(j))) {
                    Map<String, Object> component = grid.get(i).get(j);
                    if (component != null) {
                        hasComponents = true;
                        displayComponentDetails(component, j + xOffset, i + yOffset);
                    }
                }
            }
        }

        if (!hasComponents) {
            System.out.println("No components found on the ship.");
        }

        // Stampa info aggiuntive
        System.out.println("\nShip info:");
        System.out.println("Total batteries: " + shipData.get("total_battery"));

        // Stampa legenda
        System.out.println("\nLegenda:");
        System.out.println("■ = Usable cell    □ = Not usable cell");
        System.out.println("E = Engine    C = Cannon    H = Hold    B = Cabin");
        System.out.println("V = Vital Support    G = Energy Holder    S = Shield");
        System.out.println("D = Double Cannon    ? = Unkonown");
        System.out.println("==========================\n");
    }

    private void displayComponentDetails(Map<String, Object> component, int x, int y) {
        String type = (String) component.get("type");
        System.out.printf("\n[%d,%d] %s", x, y, type);

        switch (type) {
            case "CABIN":
                List<String> inhabitants = (List<String>) component.get("inhabitants");
                int count = ((Number) component.get("inhabitants_count")).intValue();
                System.out.printf(" - Inhabitants: %d", count);
                if (count > 0) {
                    System.out.print(" (");
                    for (int i = 0; i < inhabitants.size(); i++) {
                        if (i > 0) System.out.print(", ");
                        System.out.print(getInhabitantDisplayName(inhabitants.get(i)));
                    }
                    System.out.print(")");
                }
                if (component.containsKey("color")) {
                    System.out.printf(" - Color: %s", component.get("color"));
                }
                break;

            case "CANNON":
                String pointing = (String) component.get("pointing");
                boolean isDouble = Boolean.TRUE.equals(component.get("is_double"));
                System.out.printf(" - Pointing to: %s", getSideDisplayName(pointing));
                if (isDouble) {
                    System.out.print(" - Double cannon");
                }
                break;

            case "ENERGY_HOLDER":
                int current = ((Number) component.get("current_batteries")).intValue();
                int max = ((Number) component.get("max_batteries")).intValue();
                System.out.printf(" - Batteries: %d/%d", current, max);
                break;

            case "ENGINE":
                String enginePointing = (String) component.get("pointing");
                boolean isDoubleEngine = Boolean.TRUE.equals(component.get("is_double"));
                System.out.printf(" - Pointing to: %s", getSideDisplayName(enginePointing));
                if (isDoubleEngine) {
                    System.out.print(" - Double engine");
                }
                break;

            case "HOLD":
                Map<String, Integer> resources = (Map<String, Integer>) component.get("resources");
                boolean isSpecial = Boolean.TRUE.equals(component.get("is_special"));
                if (isSpecial) {
                    System.out.print(" - Special hold");
                }
                System.out.print(" - Resources: ");
                if (resources == null || resources.isEmpty()) {
                    System.out.print("Empty");
                } else {
                    boolean first = true;
                    for (Map.Entry<String, Integer> entry : resources.entrySet()) {
                        if (!first) System.out.print(", ");
                        System.out.printf("%s: %d", getResourceDisplayName(entry.getKey()), entry.getValue());
                        first = false;
                    }
                }
                break;

            case "SHIELD":
                List<String> protectedSides = (List<String>) component.get("protected_sides");
                System.out.print(" - Protect: ");
                if (protectedSides == null || protectedSides.isEmpty()) {
                    System.out.print("No protection");
                } else {
                    for (int i = 0; i < protectedSides.size(); i++) {
                        if (i > 0) System.out.print(", ");
                        System.out.print(getSideDisplayName(protectedSides.get(i)));
                    }
                }
                break;

            case "VITAL_SUPPORT":
                String color = (String) component.get("color");
                System.out.printf(" - Color: %s", getAlienDisplayName(color));
                break;
        }

        if (Boolean.TRUE.equals(component.get("welded"))) {
            System.out.print(" - Welded");
        }
    }

    private String getInhabitantDisplayName(String inhabitant) {
        switch (inhabitant) {
            case "NORMAL": return "Human";
            case "PURPLE_ALIEN": return "Purple alien";
            case "BROWN_ALIEN": return "Brown alien";
            default: return inhabitant;
        }
    }

    private String getSideDisplayName(String side) {
        switch (side) {
            case "NORTH": return "North";
            case "SOUTH": return "South";
            case "EAST": return "East";
            case "WEST": return "West";
            default: return side;
        }
    }

    private String getResourceDisplayName(String resource) {
        switch (resource) {
            case "YELLOW": return "Yellow";
            case "GREEN": return "Green";
            case "BLUE": return "Blue";
            case "RED": return "Red";
            default: return resource;
        }
    }

    private String getAlienDisplayName(String alien) {
        switch (alien) {
            case "PURPLE": return "Purple";
            case "BROWN": return "Brown";
            default: return alien;
        }
    }

    public void showLocalModelStatus() {
        System.out.println("\n=== ACTUAL STATE ===");
        if (localModel.isEmpty()) {
            System.out.println("No actual state available");
            return;
        }

        for (String key : localModel.keySet()) {
            Object value = localModel.get(key);
            if (value != null) {
                System.out.println(key + ": " + (value.toString().length() > 50 ?
                        "[Complex object]" : value.toString()));
            }
        }
        System.out.println("=========================\n");
    }

    private void showAssemblingBoard() {
        Object assemblingBoardData = localModel.get("assembling_board");
        if (assemblingBoardData == null) {
            System.out.println("Assembling board not available");
            return;
        }

        if (!(assemblingBoardData instanceof Map)) {
            System.out.println("Invalid assembling board data format");
            return;
        }

        displayAssemblingBoard((Map<String, Object>) assemblingBoardData);
    }

    // In GameCLI.java
    private void displayAssemblingBoard(Map<String, Object> boardData) {
        System.out.println("\n=== ASSEMBLING BOARD ===");

        List<Map<String, Object>> flippedComponents =
                (List<Map<String, Object>>) boardData.get("flipped_components");

        int unflippedCount = ((Number) boardData.get("unflipped_count")).intValue();
        int gridSize = ((Number) boardData.get("grid_size")).intValue();

        System.out.println("Available components (flipped):");

        if (flippedComponents == null || flippedComponents.isEmpty()) {
            System.out.println("  No available components");
        } else {
            // Raggruppa i componenti per tipo
            Map<String, Integer> componentCounts = new HashMap<>();
            for (Map<String, Object> component : flippedComponents) {
                String type = (String) component.get("type");
                componentCounts.put(type, componentCounts.getOrDefault(type, 0) + 1);
            }

            // Visualizza riepilogo
            System.out.println("\nSummary of available components:");
            componentCounts.forEach((type, count) ->
                    System.out.printf("  %-20s: %d\n", type, count)
            );

            // Visualizza i dettagli di ogni componente
            System.out.println("\n=== AVAILABLE COMPONENTS DETAILS ===");
            for (Map<String, Object> component : flippedComponents) {
                int x = ((Number) component.get("x")).intValue();
                int y = ((Number) component.get("y")).intValue();
                displayComponentDetailsForAssembling(component, x, y);
            }
        }

        System.out.println("\nUnflipped components: " + unflippedCount);
        System.out.println("Total components on grid: " + gridSize);
        System.out.println("=======================\n");
    }

    private void displayComponentDetailsForAssembling(Map<String, Object> component, int x, int y) {
        String type = (String) component.get("type");
        System.out.printf("\n[%d,%d] %s", x, y, type);

        // Mostra dettagli generali
        if (Boolean.TRUE.equals(component.get("flipped"))) {
            System.out.print(" (flipped)");
        }

        // Mostra dettagli specifici per tipo
        switch (type) {
            case "CABIN":
                List<String> inhabitants = (List<String>) component.get("inhabitants");
                int count = ((Number) component.get("inhabitants_count")).intValue();
                System.out.printf("\n   Available seat: %d", 2 - count);
                if (component.containsKey("color")) {
                    System.out.printf("\n   Cabin color: %s", component.get("color"));
                }
                break;

            case "CANNON":
                String pointing = (String) component.get("pointing");
                boolean isDouble = Boolean.TRUE.equals(component.get("is_double"));
                System.out.printf("\n   Pointing to: %s", getSideDisplayName(pointing));
                if (isDouble) {
                    System.out.printf("\n   Type: Double cannon");
                }
                break;

            case "ENERGY_HOLDER":
                int current = ((Number) component.get("current_batteries")).intValue();
                int max = ((Number) component.get("max_batteries")).intValue();
                System.out.printf("\n   Battery capacity: %d", max);
                break;

            case "ENGINE":
                String enginePointing = (String) component.get("pointing");
                boolean isDoubleEngine = Boolean.TRUE.equals(component.get("is_double"));
                System.out.printf("\n   Pointing to: %s", getSideDisplayName(enginePointing));
                if (isDoubleEngine) {
                    System.out.printf("\n   Type: Double engine");
                }
                break;

            case "HOLD":
                int capacity = ((Number) component.get("size")).intValue();
                boolean isSpecial = Boolean.TRUE.equals(component.get("is_special"));
                System.out.printf("\n   Size: %d", capacity);
                if (isSpecial) {
                    System.out.printf("\n   Type: Special (you can add red resources)");
                }
                break;

            case "SHIELD":
                List<String> protectedSides = (List<String>) component.get("protected_sides");
                System.out.print("\n   Protect: ");
                if (protectedSides == null || protectedSides.isEmpty()) {
                    System.out.print("No protection");
                } else {
                    for (int i = 0; i < protectedSides.size(); i++) {
                        if (i > 0) System.out.print(", ");
                        System.out.print(getSideDisplayName(protectedSides.get(i)));
                    }
                }
                break;

            case "VITAL_SUPPORT":
                String color = (String) component.get("color");
                System.out.printf("\n   Can host alien: %s", getAlienDisplayName(color));
                break;
        }

        // Mostra informazioni sui connettori
        showConnectorInfo(component);
    }

    private void showConnectorInfo(Map<String, Object> component) {
        System.out.println("\n   Connectors:");
        for (String side : new String[]{"NORTH", "SOUTH", "EAST", "WEST"}) {
            if (component.containsKey("connectors")) {
                Map<String, Integer> connectors = (Map<String, Integer>) component.get("connectors");
                if (connectors != null && connectors.containsKey(side)) {
                    int connectorType = connectors.get(side);
                    String connectorDesc = getConnectorDescription(connectorType);
                    System.out.printf("      %s: %s\n", getSideDisplayName(side), connectorDesc);
                }
            }
        }
    }

    private String getConnectorDescription(int type) {
        switch (type) {
            case 0: return "No connectors";
            case 1: return "Single connettor";
            case 2: return "Double connettore";
            case 3: return "Triple connector";
            case 4: return "Universal connector";
            default: return "Unknown";
        }
    }

    private void showBookedComponents() {
        Object bookedComponentsData = localModel.get("your_booked_components");
        if (bookedComponentsData == null) {
            System.out.println("No booked components available");
            return;
        }

        if (!(bookedComponentsData instanceof List)) {
            System.out.println("Invalid booked components data format");
            return;
        }

        List<Map<String, Object>> bookedComponents = (List<Map<String, Object>>) bookedComponentsData;

        System.out.println("\n=== YOUR BOOKED COMPONENTS ===");

        if (bookedComponents == null || bookedComponents.isEmpty()) {
            System.out.println("You have no booked components.");
        } else {
            System.out.printf("Total booked components: %d\n\n", bookedComponents.size());

            for (int i = 0; i < bookedComponents.size(); i++) {
                Map<String, Object> component = bookedComponents.get(i);
                System.out.printf("Booked Component #%d:\n", i);
                displayComponentDetails(component, -1, -1);  // -1 per posizione non applicabile
                System.out.println("------------------------");
            }
        }
        System.out.println("==============================\n");
    }

    private void showHandledComponent() {
        Object handledComponentData = localModel.get("your_handled_component");
        if (handledComponentData == null) {
            System.out.println("No handled component available");
            return;
        }

        if (!(handledComponentData instanceof Map)) {
            System.out.println("Invalid handled component data format");
            return;
        }

        Map<String, Object> handledComponent = (Map<String, Object>) handledComponentData;

        System.out.println("\n=== YOUR HANDLED COMPONENT ===");

        if (handledComponent.isEmpty()) {
            System.out.println("You are not currently handling any component.");
        } else {
            displayComponentDetailsForAssembling(handledComponent, -1, -1);  // -1 per posizione non applicabile
        }
        System.out.println("=============================\n");
    }

    public void handleStateUpdate(StateUpdateMessage stateUpdate){
        this.onGameStateChanged(stateUpdate.getGameState());
        this.onCurrentPlayerChanged(stateUpdate.getCurrentPlayer());
        this.onCurrentCardChanged(stateUpdate.getCurrentCard());
        this.onInternalStateChanged(stateUpdate.getInternalState());
    }


    // FUNZIONI PER GESTIRE I COMANDI RICEVUTI DAL MODEL (ANCHE NELLA GUI)



    // funzione per gestire gli update mandati dal server (da utilizzare anche nella GUI)
    public void handleGameUpdate(GameUpdateMessage update) {
        System.out.println("[GAMECLI] handleGameUpdate: type=" + update.getMessageType() + ", inLobby=" + inLobby + ", gameId=" + gameId);

        // ✅ Se siamo in lobby PURA (senza gameId), inoltra alla lobby interface
        if (inLobby && gameId == null && lobbyInterface != null &&
                !"PLAYER_JOIN".equals(update.getMessageType()) &&
                !"REGISTRATION_ERROR".equals(update.getMessageType())) {

            System.out.println("[GAMECLI] Forwarding to lobby interface: " + update.getMessageType());
            String lobbyResponse = convertGameUpdateToLobbyResponse(update.getMessageType(),
                    update.getDescription(), update);
            lobbyInterface.handleLobbyResponse(lobbyResponse);
            return;
        }

        if (registrationPending) {
            synchronized (registrationLock) {
                System.out.println("[GAMECLI] Processing registration update: " + update.getMessageType());

                switch (update.getMessageType()) {
                    case "REGISTRATION_ERROR" -> {
                        System.out.println("[GAMECLI] Registration error received");
                        System.out.println(Color.RED + "\n[ERROR] " + update.getDescription()+Color.RESET);
                        registrationSuccess = false;
                        registrationPending = false;
                        registrationLock.notify();
                        return;
                    }
                    case "REGISTRATION_SUCCESS" -> {
                        System.out.println("[GAMECLI] Registration success confirmed");
                        registrationSuccess = true;
                        registrationPending = false;

                        // ✅ IMPORTANTE: Solo ora esci dalla modalità lobby
                        inLobby = false;
                        System.out.println("[GAMECLI] Successfully transitioned from lobby to game mode");

                        registrationLock.notify();
                        // Continua con il processing normale per questo messaggio
                    }
                    case "PLAYER_JOIN" -> {
                        // Se non c'è un messaggio di conferma specifico, usa questo
                        System.out.println("[GAMECLI] Player join message received");
                        Map<String, Object> modelUpdates = update.getModelUpdates();
                        List<String> players = (List<String>) modelUpdates.get("players");
                        if (players != null && !players.isEmpty()) {
                            String lastJoinedPlayer = players.get(players.size() - 1);
                            System.out.println("[GAMECLI] Last joined player: " + lastJoinedPlayer +
                                    ", our player: " + commandProcessor.getPlayerName());
                            if (lastJoinedPlayer.equals(commandProcessor.getPlayerName())) {
                                System.out.println("[GAMECLI] Registration confirmed via player join");
                                registrationSuccess = true;
                                registrationPending = false;

                                // ✅ IMPORTANTE: Solo ora esci dalla modalità lobby
                                inLobby = false;
                                System.out.println("[GAMECLI] Successfully transitioned from lobby to game mode");

                                registrationLock.notify();
                            }
                        }
                    }
                }
            }
        }

        // Mostra il messaggio descrittivo
        System.out.println(Color.RED + "\n[" + update.getMessageType() + "] " + update.getDescription()+Color.RESET);

        // Aggiorna il model locale
        Map<String, Object> modelUpdates = update.getModelUpdates();
        for (Map.Entry<String, Object> entry : modelUpdates.entrySet()) {
            updateLocalModel(entry.getKey(), entry.getValue());
        }
    }

    private String convertGameUpdateToLobbyResponse(String messageType, String description, GameUpdateMessage update) {
        switch (messageType) {
            case "GAMES_LIST":
                return "GAMES_LIST:" + description;
            case "GAME_CREATED":
                return "GAME_CREATED:" + extractGameIdFromDescription(description);
            case "JOINED_GAME":
                return "JOINED_GAME:" + extractGameIdFromDescription(description);
            case "REGISTRATION_ERROR":
            case "ERROR":
                return "ERROR: " + description;
            default:
                return description;
        }
    }

    private String extractGameIdFromDescription(String description) {
        // Extract game ID from description
        if (description.contains("'")) {
            int start = description.indexOf("'") + 1;
            int end = description.indexOf("'", start);
            if (end > start) {
                return description.substring(start, end);
            }
        }
        return description;
    }

    // tutti i parametri, si basa sul nome della key della mappa
    private void updateLocalModel(String key, Object value) {
        // aggiorna il valore
        localModel.put(key, value);

        // Gestisci aggiornamenti specifici se necessario
        switch (key) {
            case "flightboard_positions":
                System.out.println( Color.RED + "  New positions: " + value+Color.RESET);
                break;
            case "hourglass_position":
                System.out.println( Color.RED + "  New hourglass position: " + value+Color.RESET);
                break;
            case "reward_for_winners":
                System.out.println( Color.RED + "  Reward for winners: " + value+Color.RESET);
                break;
            case "reward_for_best_ship":
                System.out.println( Color.RED + "  Reward for best ship: " + value+Color.RESET);
                break;
            case "reward_for_resources":
                System.out.println( Color.RED + "  Reward for resources: " + value+Color.RESET);
                break;
            case "assembling_board":
                showAssemblingBoard();
                break;
            case "your_ship_board":
                showShipBoard();
                break;
            case "day_to_use":
                System.out.println( Color.RED + "  Day to use: " + value+Color.RESET);
                break;
            case "price_in_crew":
                System.out.println( Color.RED + "  Price in crew: " + value+Color.RESET);
                break;
            case "num_cosmic_credits":
                System.out.println( Color.RED + "  Number of cosmic credits: " + value+Color.RESET);
                break;
            case "crew_number_needed":
                System.out.println( Color.RED + "  Crew number needed: " + value+Color.RESET);
                break;
            case "resources":
                System.out.println( Color.RED + "  Resources: " + value+Color.RESET);
                break;
            case "fire_power":
                System.out.println( Color.RED + "  Fire power: " + value+Color.RESET);
                break;
            case "meteor_list":
                System.out.println( Color.RED + "  Meteor list: " + value+Color.RESET);
                break;
            case "planets_map":
                System.out.println( Color.RED + "  Planets map: " + value+Color.RESET);
                break;
            case "crew_number_to_remove":
                System.out.println( Color.RED + "  Crew number to remove: " + value+Color.RESET);
                break;
            case "penalty_points":
                System.out.println( Color.RED + "  Penalty points: " + value+Color.RESET);
                break;
            case "reward":
                System.out.println( Color.RED + "  Reward: " + value+Color.RESET);
                break;
            case "rarest":
                System.out.println( Color.RED + "  Rarest resource: " + value+Color.RESET);
                break;
            case "war_zone_lines":
                System.out.println( Color.RED + "  Warzone lines: " + value+Color.RESET);
                break;
            case "penalty_lines":
                System.out.println( Color.RED + "  Penalty lines: " + value+Color.RESET);
                break;
            case "penalty_values":
                System.out.println( Color.RED + "  Penalty values: " + value+Color.RESET);
                break;
            case "shots_list":
                System.out.println( Color.RED + "  Shots list: " + value+Color.RESET);
                break;
            case "price_in_resources":
                System.out.println( Color.RED + "  Price in resources: " + value+Color.RESET);
                break;
            case "shots_direction":
                System.out.println( Color.RED + "  Shots direction: " + value+Color.RESET);
                break;
            case "shot_index":
                System.out.println( Color.RED + "  Shot index: " + value+Color.RESET);
                break;
            case "penalty_line":
                System.out.println( Color.RED + "  Penalty line: " + value+Color.RESET);
                break;
            case "your_booked_component":
                showBookedComponents();
                break;
            case "your_handled_component":
                showHandledComponent();
                break;
            case "your_cosmic_credits":
                System.out.println( Color.RED + "  Current cosmic credits: " + value+Color.RESET);
                break;
            case "players":

                System.out.println( Color.RED + "  New player added. Player in game: " + value+Color.RESET);
                break;
            default:
                System.out.println( Color.RED + "Invalid key: " + key+Color.RESET);
        }
    }

    /**
     * Metodo per disabilitare completamente la lobby interna
     */
    public void setLobbyMode(boolean lobbyMode) {
        this.inLobby = lobbyMode;
        System.out.println("🔧 GameCLI: Lobby mode set to " + lobbyMode);
    }
}