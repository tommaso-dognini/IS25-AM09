package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.Client.ConnectionFactory.ConnectionFactory;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;
import it.polimi.ingsw.is25am09.Client.View.Color;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.*;


public class GameCLI implements UI{
    // ═══════════════════════════════════════════════════════════════════════════════
    // 🛠️  CONFIGURATION & CORE COMPONENTS
    // ═══════════════════════════════════════════════════════════════════════════════

    // Technology components
    private VirtualServer server; // Reference to the communication technology

    private final CommandProcessor commandProcessor;
    private String playerName;
    private boolean running;
    private List<GameMessage> currentBatch;
    private boolean registrationPending = false;
    private boolean registrationSuccess = false;
    private final Object registrationLock = new Object();

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🎮  GAME STATE VARIABLES
    // ═══════════════════════════════════════════════════════════════════════════════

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

    private Thread gameThread;

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🎨  VISUAL CONSTANTS FOR MODERN CLI
    // ═══════════════════════════════════════════════════════════════════════════════

    private static final String BORDER_THICK = "═══════════════════════════════════════════════════════════════════════════════";
    private static final String BORDER_THIN = "───────────────────────────────────────────────────────────────────────────────";
    private static final String BORDER_DOTTED = "┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅┅";

    // Icons and symbols
    private static final String ICON_ROCKET = "🚀";
    private static final String ICON_GALAXY = "🌌";
    private static final String ICON_WARNING = "⚠️";
    private static final String ICON_ERROR = "❌";
    private static final String ICON_SUCCESS = "✅";
    private static final String ICON_INFO = "ℹ️";
    private static final String ICON_LOADING = "⏳";
    private static final String ICON_PLAYER = "👤";
    private static final String ICON_GAME = "🎮";
    private static final String ICON_SHIP = "🛸";
    private static final String ICON_CARD = "🃏";
    private static final String ICON_BATTERY = "🔋";
    private static final String ICON_SHIELD = "🛡️";
    private static final String ICON_CANNON = "💥";
    private static final String ICON_ENGINE = "⚡";
    private static final String ICON_CARGO = "📦";
    private static final String ICON_ALIEN = "👽";
    private static final String ICON_DISCONNECT = "🔌";
    private static final String ICON_RECONNECT = "🔄";

    public void setServer(VirtualServer server) {
        this.server = server;
    }

    public GameCLI() {
        this.commandProcessor = new CommandProcessor();
        this.running = false;
        this.currentState = "WAITING";
        this.currentBatch = new ArrayList<>();
        this.validActionsPerState = initValidActionsPerState();
        this.currentCard = "";
        this.currentPlayer = "";
        this.internalState = 0;
        this.localModel = new HashMap<>();
        this.serializer = new Serializer();

        // Initialize local model with default values
        initializeLocalModel();

        Runtime.getRuntime().addShutdownHook(new Thread(this::performQuit));
    }

    /**
     * 🔧 Initialize the local model with default values
     */
    private void initializeLocalModel() {
        localModel.put("flightboard_positions", new HashMap<>());
        localModel.put("hourglass_position", 0);
        localModel.put("assembling_board", new HashMap<>());
        localModel.put("your_ship_board", new HashMap<>());
        localModel.put("other_ship_boards", new HashMap<>());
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
        localModel.put("all_players", new ArrayList<>());
        localModel.put("rarest_holder", new ArrayList<>());
        localModel.put("battery_holder", new ArrayList<>());
        localModel.put("double_engines", new ArrayList<>());
        localModel.put("double_cannons", new ArrayList<>());
        localModel.put("card_resources", new HashMap<>());
        localModel.put("planets_list", new HashMap<>());
        localModel.put("resource_map", new HashMap<>());
        localModel.put("battery_map", new HashMap<>());
        localModel.put("crew_map", new HashMap<>());

        localModel.put("players_who_voted", new ArrayList<>());
        localModel.put("current_votes", new HashMap<>());
        localModel.put("final_ranking", new ArrayList<>());
        localModel.put("best_ship_votes", new HashMap<>());
        localModel.put("best_ship_winner", "");
        localModel.put("score_breakdown", new HashMap<>());
        localModel.put("reward_for_winners", new ArrayList<>());
        localModel.put("reward_for_best_ship", 0);
        localModel.put("reward_for_resources", new HashMap<>());
    }

    @Override
    public void createConnectionWith(ConnectionFactory factory) {
        factory.createCLIConnection(this);
    }

    /**
     * 🛑 Handles graceful termination when application is shut down
     */
    private void performQuit() {
        if (server == null || commandProcessor == null) {
            return; // Nothing to do if not running or server not initialized
        }

        printStyledMessage("SHUTDOWN", ICON_ROCKET + " Gracefully shutting down Galaxy Trucker...", String.valueOf(Color.CYAN));

        // Send any pending batch commands
        if (!currentBatch.isEmpty()) {
            try {
                sendBatch(currentBatch);
            } catch (Exception e) {
                printError("Error sending batched commands during shutdown: " + e.getMessage());
            }
        }

        // Send quit message
        try {
            String playerName = commandProcessor.getPlayerName();
            if (playerName != null && !playerName.isEmpty()) {
                GameMessage quitMessage = commandProcessor.createQuitGameMessage(playerName);
                server.execute(quitMessage);
                printSuccess(ICON_GALAXY + " Goodbye, space traveler! Quit message sent.");
            }
        } catch (Exception e) {
            printError("Error sending quit message during shutdown: " + e.getMessage());
        }

        // Interrupt the game thread if it exists
        if (gameThread != null && gameThread.isAlive()) {
            gameThread.interrupt();
            try {
                // Wait for the thread to terminate (with timeout)
                gameThread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🎨  MODERN OUTPUT FORMATTING METHODS
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 📝 Print a styled message with borders and icons
     */
    private void printStyledMessage(String title, String message, String color) {
        System.out.println();
        System.out.println(color + "╔" + BORDER_THICK + "╗" + Color.RESET);
        System.out.println(color + "║ " + String.format("%-77s", title.toUpperCase()) + " ║" + Color.RESET);
        System.out.println(color + "╠" + BORDER_THIN + "╣" + Color.RESET);
        System.out.println(color + "║ " + String.format("%-77s", message) + " ║" + Color.RESET);
        System.out.println(color + "╚" + BORDER_THICK + "╝" + Color.RESET);
        System.out.println();
    }

    /**
     * ✅ Print success message
     */
    private void printSuccess(String message) {
        System.out.println(Color.GREEN + ICON_SUCCESS + " " + message + Color.RESET);
    }

    /**
     * ❌ Print error message
     */
    private void printError(String message) {
        System.out.println(Color.RED + ICON_ERROR + " " + message + Color.RESET);
    }

    /**
     * ⚠️ Print warning message
     */
    private void printWarning(String message) {
        System.out.println(Color.YELLOW + ICON_WARNING + " " + message + Color.RESET);
    }

    /**
     * ℹ️ Print info message
     */
    private void printInfo(String message) {
        System.out.println(Color.CYAN + ICON_INFO + " " + message + Color.RESET);
    }

    /**
     * 🎮 Print game state update with style
     */
    private void printStateUpdate(String type, String message) {
        System.out.println();
        System.out.println(Color.BLUE + "╔══ " + ICON_GAME + " STATE UPDATE ════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.BLUE + "║ " + type + ": " + String.format("%-65s", message) + " ║" + Color.RESET);
        System.out.println(Color.BLUE + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);
        System.out.println();
    }

    public void onGameStateChanged(String newState) {
        try {
            this.currentState = newState;
            printStateUpdate("GAME STATE", newState);
        } catch (IllegalArgumentException e) {
            printError("Unknown game state: " + newState);
        }
    }

    public void onCurrentPlayerChanged(String newPlayer) {
        this.currentPlayer = newPlayer;
        if (!currentState.equals("WAITING") &&  !currentState.equals("ASSEMBLING") &&
                !currentState.equals("INHABITANTSPLACING") && !currentState.equals("SHIPCHECKING")) {
            printStateUpdate("CURRENT PLAYER", ICON_PLAYER + " " + newPlayer);
        }
    }

    public void onCurrentCardChanged(String newCard) {
        this.currentCard = newCard;
        if (!currentState.equals("WAITING") &&  !currentState.equals("ASSEMBLING") &&
                !currentState.equals("INHABITANTSPLACING") && !currentState.equals("SHIPCHECKING")) {
            printStateUpdate("CURRENT CARD", ICON_CARD + " " + newCard);
        }
    }

    public void onInternalStateChanged(int newInternalState) {
        this.internalState = newInternalState;
    }

    @Override
    public void reportError(String details) {
        // Se siamo in modalità lobby e abbiamo la lobbyInterface, inoltra lì
        if (inLobby && lobbyInterface != null) {
            // Gestione speciale per i messaggi di lobbying
            lobbyInterface.handleLobbyResponse(details);
        } else {
            // Visualizza normalmente l'errore
            printError(details);

            // Gestione speciale per "shutting down"
            if (details.toLowerCase().contains("shutting down")) {
                printWarning("Server is shutting down. Exiting...");
                System.exit(0);
            }
        }
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
        this.inLobby = false;
    }

    /**
     * 🎯 Initialize valid actions for each game state
     */
    private Map<String, List<String>> initValidActionsPerState() {
        Map<String, List<String>> validActions = new HashMap<>();

        // WAITING state actions
        List<String> waitingActions = new ArrayList<>();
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
        validActions.put("DRAWING", leaveActions);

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

    /**
     * ⏳ Wait for registration confirmation with enhanced feedback
     */
    private boolean waitForRegistrationConfirmation() {
        synchronized (registrationLock) {
            try {
                printInfo(ICON_LOADING + " Waiting for server response...");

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
        printInfo("[DEBUG] GameCLI.run() called, gameId=" + gameId);

        if (gameId != null) {
            printInfo("[DEBUG] GameCLI: Direct game mode via run()");
            this.inLobby = false;
            runGame(); // ✅ Solo runGame(), non più initializeGame()
        } else {
            printInfo("[DEBUG] GameCLI: Connection-only mode, not starting game flow");
        }
    }

    /**
     * 🚀 Initialize the game connection and interface
     */
    public void initialize(ConnectionFactory connectionFactory) {
        printInfo("[DEBUG] GameCLI.initialize() called, inLobby=" + inLobby + ", gameId=" + gameId);

        if (inLobby && gameId == null) {
            printInfo("[DEBUG] Lobby mode - showing lobby interface");
            showLobbyInterface();
        } else if (gameId != null) {
            printInfo("[DEBUG] Direct game mode");
            this.inLobby = false;
            runGame(); // ✅ Solo runGame(), non più initializeGame()
        } else {
            printInfo("[DEBUG] Connection-only mode");
        }
    }

    /**
     * 🏛️ Display the lobby interface with modern styling
     */
    private void showLobbyInterface() {
        printInfo("[DEBUG] Creating CLILobbyInterface...");

        printStyledMessage("LOBBY", ICON_GALAXY + " Welcome to Galaxy Trucker Lobby!", String.valueOf(Color.MAGENTA));

        lobbyInterface = new CLILobbyInterface(server);

        lobbyInterface.showLobby().thenAccept(selectedGameId -> {
            printSuccess("[DEBUG] Game selected: " + selectedGameId);
            this.gameId = selectedGameId;

            // 🔧 CRITICAL FIX: Stop lobby thread explicitly
            if (lobbyInterface != null) {
                lobbyInterface.stopLobby();
                lobbyInterface = null; // Mark as terminated
            }

            try {
                Thread.sleep(300); // Give lobby thread time to clean up completely
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            runGame(); // ✅ Solo runGame(), non più initializeGame()
        });
    }

    /**
     * 🎯 Start the game thread
     */
    private void runGame() {
        this.gameThread = new Thread(this::runGames);
        this.gameThread.start();
    }

    /**
     * 🎮 Main game loop with enhanced UI
     */
    private void runGames() {
        Scanner scanner = new Scanner(System.in);

        // ═══════════════════════════════════════════════════════════════════════════════
        // 👤 PLAYER REGISTRATION PHASE
        // ═══════════════════════════════════════════════════════════════════════════════

        if (commandProcessor.getPlayerName() == null) {
            // 🔧 CRITICAL FIX: Ensure lobby is completely terminated before starting registration
            try {
                Thread.sleep(300); // Extra time for lobby cleanup
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            boolean nameAccepted = false;
            String tempPlayerName = "";

            // 🎨 Enhanced ASCII art with modern styling
            displayWelcomeArt();

            // 🔧 Clear any remaining input buffer thoroughly
            try {
                while (System.in.available() > 0) {
                    System.in.read();
                }
                // Additional buffer clearing
                Thread.sleep(100);
                while (System.in.available() > 0) {
                    System.in.read();
                }
            } catch (Exception e) {
                // Ignore - input clearing is best effort
            }

            while (!nameAccepted) {
                System.out.println();
                System.out.println(Color.CYAN + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
                System.out.println(Color.CYAN + "║ " + ICON_PLAYER + " PLAYER REGISTRATION                                                    ║" + Color.RESET);
                System.out.println(Color.CYAN + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);
                System.out.print(Color.YELLOW + ICON_ROCKET + " Enter your space commander name: " + Color.RESET);

                tempPlayerName = scanner.nextLine().trim();

                if (tempPlayerName.isEmpty()) {
                    printError("Player name cannot be empty! Please choose a name for your space adventure.");
                    continue;
                }

                commandProcessor.setPlayerName(tempPlayerName);

                // Invia il messaggio di aggiunta del giocatore
                GameMessage addPlayerMessage = commandProcessor.createAddPlayerMessage(tempPlayerName, this.gameId);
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
                        printSuccess("Welcome aboard, Commander " + playerName + "! " + ICON_SHIP);
                        running = true;
                        nameAccepted = true;
                    }
                } catch (Exception e) {
                    printError("Error during registration: " + e.getMessage());
                    continue;
                }
            }
        } else {
            // Nome già impostato, solo per gameId mode
            if (gameId != null) {
                String playerName = commandProcessor.getPlayerName();
                GameMessage addPlayerMessage = commandProcessor.createAddPlayerMessage(playerName, this.gameId);
                try {
                    server.execute(addPlayerMessage);
                    printSuccess(ICON_RECONNECT + " Reconnected player to existing game: " + gameId);
                } catch (Exception e) {
                    printError("Error adding player to game: " + e.getMessage());
                    return;
                }
            }
            running = true;
        }

        // ═══════════════════════════════════════════════════════════════════════════════
        // 🎮 MAIN GAME LOOP
        // ═══════════════════════════════════════════════════════════════════════════════

        String input;
        displayGameStart();

        while (running) {
            printHelp();
            System.out.print(Color.GREEN + "Command " + ICON_ROCKET + " " + Color.RESET);
            input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("exit")) {
                running = false;
                performQuit();
                printStyledMessage("FAREWELL", ICON_GALAXY + " Goodbye, space traveler! Safe travels!", String.valueOf(Color.MAGENTA));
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

            if (input.equalsIgnoreCase("showplayers")) {
                showOtherShipBoards();
                continue;
            }

            if (input.equalsIgnoreCase("showpositions")) {
                printInfo(ICON_SHIP + " Flight positions: " + localModel.get("flightboard_positions"));
                continue;
            }

            // Processa il comando normale
            GameMessage message = commandProcessor.parseCommand(input);
            if (message != null) {
                processMessage(message);
            }
        }
    }

    /**
     * 🎨 Display enhanced welcome ASCII art
     */
    private void displayWelcomeArt() {
        System.out.println(Color.CYAN + "\n" +
                "╔════════════════════════════════════════════════════════════════════════════════════════════════════════╗\n" +
                "║                                    🌌 GALAXY TRUCKER 🌌                                                ║\n" +
                "╠════════════════════════════════════════════════════════════════════════════════════════════════════════╣\n" +
                "║                                                                                                        ║\n" +
                "║     ░██████╗░░█████╗░██╗░░░░░░█████╗░██╗░░██╗██╗░░░██╗  ████████╗██████╗░██╗░░░██╗░█████╗░██╗░░██╗     ║\n" +
                "║     ██╔════╝░██╔══██╗██║░░░░░██╔══██╗╚██╗██╔╝╚██╗░██╔╝  ╚══██╔══╝██╔══██╗██║░░░██║██╔══██╗██║░██╔╝     ║\n" +
                "║     ██║░░██╗░███████║██║░░░░░███████║░╚███╔╝░░╚████╔╝░  ░░░██║░░░██████╔╝██║░░░██║██║░░╚═╝█████═╝░     ║\n" +
                "║     ██║░░╚██╗██╔══██║██║░░░░░██╔══██║░██╔██╗░░░╚██╔╝░░  ░░░██║░░░██╔══██╗██║░░░██║██║░░██╗██╔═██╗░     ║\n" +
                "║     ╚██████╔╝██║░░██║███████╗██║░░██║██╔╝╚██╗░░░██║░░░  ░░░██║░░░██║░░██║╚██████╔╝╚█████╔╝██║░╚██╗     ║\n" +
                "║     ░╚═════╝░╚═╝░░╚═╝╚══════╝╚═╝░░╚═╝╚═╝░░╚═╝░░░╚═╝░░░  ░░░╚═╝░░░╚═╝░░╚═╝░╚═════╝░░╚════╝░╚═╝░░╚═╝     ║\n" +
                "║                                                                                                        ║\n" +
                "║                               🚀 Build your ship • Explore the galaxy • Win! 🚀                        ║\n" +
                "║                                                                                                        ║\n" +
                "╚════════════════════════════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);
        System.out.println(Color.CYAN + "\n\n" + "🌌 Press enter to continue..."+ Color.RESET);
    }

    /**
     * 🎯 Display game start interface
     */
    private void displayGameStart() {
        System.out.println();
        printStyledMessage("GAME READY", ICON_GALAXY + " Welcome to Galaxy Trucker, Commander!", String.valueOf(Color.GREEN));
        printInfo("Type 'help' for available commands or start exploring the galaxy!");
        System.out.println();
    }

    /**
     * 📨 Handle update messages from Socket (for CLI)
     */
    public void showUpdate(String jsonMessage) {
        printInfo("[GAMECLI] Processing update message...");

        try {
            // Deserializza il messaggio per capire il tipo
            GameMessage baseMessage = serializer.deserializeMessage(jsonMessage);

            if ("stateUpdate".equals(baseMessage.getAction())) {
                // Gestisci gli aggiornamenti di stato
                StateUpdateMessage stateUpdate = serializer.deserializeStateUpdateMessage(jsonMessage);
                handleStateUpdate(stateUpdate);
            } else {
                // Gestisci gli aggiornamenti di gioco
                GameUpdateMessage gameUpdate = serializer.deserializeGameUpdateMessage(jsonMessage);
                handleGameUpdate(gameUpdate);
            }
        } catch (IOException e) {
            printError("[GAMECLI] Error deserializing message: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            printError("[GAMECLI] Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 📤 Send message to server
     */
    public void send(GameMessage message) throws RemoteException {
        if (message == null) return;

        try {
            server.execute(message);
            printInfo("[DEBUG] Message sent: " + message.getAction());
        } catch (RemoteException e) {
            printError("Server connection error when sending message: " + e.getMessage());
        }
    }

    /**
     * 📦 Send a batch of GameMessages using the configured technology
     */
    public void sendBatch(List<GameMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            printWarning("No messages to execute in batch");
            return;
        }

        printInfo("📦 Sending batch with " + messages.size() + " commands:");
        for (GameMessage message : messages) {
            try {
                server.execute(message);
                printSuccess("  ✓ " + message.getAction());
            } catch (RemoteException e) {
                printError("  ✗ Error sending: " + message.getAction() + " - " + e.getMessage());
            }
        }
        currentBatch.clear();
        printSuccess("Batch processing completed!");
    }

    /**
     * 🔍 Process a message with enhanced validation and feedback
     */
    public void processMessage(GameMessage message) {
        if (message == null) return;

        String action = message.getAction();

        // Check if action is valid for current state
        if (!isActionValidForCurrentState(action)) {
            printError("Action '" + action + "' is not valid in the " + currentState + " state!");
            printWarning("Use 'help' to see available actions for the current state.");
            return;
        }

        // Check if current player for states that require it
        if (!Objects.equals(currentState, "WAITING") &&
                !Objects.equals(currentState, "ASSEMBLING") &&
                !Objects.equals(currentState, "SHIPCHECKING") &&
                !Objects.equals(currentState, "INHABITANTSPLACING")) {

            if (!message.getPlayerName().equals(currentPlayer)) {
                printWarning("It's not your turn! Current player is: " + ICON_PLAYER + " " + currentPlayer);
                return;
            }
        }

        // Additional validation for TURN state based on internalState
        if (Objects.equals(currentState, "TURN")) {
            boolean isValid = validateTurnStateAction(action);
            if (!isValid) {
                printError("Action '" + action + "' is not valid with the current internal state: " + internalState);
                printInfo("Current card: " + ICON_CARD + " " + currentCard);
                return;
            }
        }

        // Additional validation for ACTIVATE state
        if (Objects.equals(currentState, "ACTIVATE")) {
            boolean isValid = validateActivateStateAction(action);
            if (!isValid) {
                printError("Action '" + action + "' is not valid with the current internal state: " + internalState);
                return;
            }
        }

        // If non-rotation command, execute any batched rotation commands first
        if (!currentBatch.isEmpty()) {
            sendBatch(currentBatch);
        }

        // Send the current message according to the set technology
        try {
            send(message);
            printSuccess("Command executed: " + action);
        } catch (RemoteException e) {
            printError("Error sending message: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🔍 GAME VALIDATION SYSTEM
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * ✅ Validates if an action is valid for the current internal state in TURN state
     */
    private boolean validateTurnStateAction(String action) {
        // Universal battery removal state
        if (internalState == -5) {
            return action.equalsIgnoreCase("removeBattery");
        }

        // Card-specific validations with enhanced feedback
        switch (currentCard) {
            case "AbandonedShip":
                return validateAbandonedShipAction(action);
            case "AbandonedStation":
                return validateAbandonedStationAction(action);
            case "Epidemy":
            case "StarDust":
                return false; // Auto-applied effects
            case "MeteorShower":
                return validateMeteorShowerAction(action);
            case "OpenSpace":
                return false; // Handled in ACTIVATE state
            case "Pirates":
                return validatePiratesAction(action);
            case "Planets":
                return validatePlanetsAction(action);
            case "Slavers":
                return validateSlaversAction(action);
            case "Smugglers":
                return validateSmugglersAction(action);
            case "WarZone":
                return validateWarZoneAction(action);
            default:
                return false;
        }
    }

    /**
     * 🚢 Validate AbandonedShip card actions
     */
    private boolean validateAbandonedShipAction(String action) {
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
    }

    /**
     * 🏛️ Validate AbandonedStation card actions
     */
    private boolean validateAbandonedStationAction(String action) {
        switch (internalState) {
            case 0:
                return action.equalsIgnoreCase("accept") || action.equalsIgnoreCase("decline");
            case 1:
                return action.equalsIgnoreCase("removeResources") ||
                        action.equalsIgnoreCase("addResources") ||
                        action.equalsIgnoreCase("stopEffect");
            default:
                return false;
        }
    }

    /**
     * ☄️ Validate MeteorShower card actions
     */
    private boolean validateMeteorShowerAction(String action) {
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
    }

    /**
     * 🏴‍☠️ Validate Pirates card actions
     */
    private boolean validatePiratesAction(String action) {
        switch (internalState) {
            case 0:
                return action.equalsIgnoreCase("attackResult");
            case 1:
                return action.equalsIgnoreCase("accept") || action.equalsIgnoreCase("decline");
            case 2:
            case 3:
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
    }

    /**
     * 🪐 Validate Planets card actions
     */
    private boolean validatePlanetsAction(String action) {
        switch (internalState) {
            case 0:
                return action.equalsIgnoreCase("choosePlanet") || action.equalsIgnoreCase("decline");
            case 2:
                return action.equalsIgnoreCase("addResources") ||
                        action.equalsIgnoreCase("removeResources") ||
                        action.equalsIgnoreCase("stopEffect");
            default:
                return false;
        }
    }

    /**
     * 👥 Validate Slavers card actions
     */
    private boolean validateSlaversAction(String action) {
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
    }

    /**
     * 🕴️ Validate Smugglers card actions
     */
    private boolean validateSmugglersAction(String action) {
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
                return action.equalsIgnoreCase("addResources") ||
                        action.equalsIgnoreCase("removeResources") ||
                        action.equalsIgnoreCase("stopEffect");
            default:
                return false;
        }
    }

    /**
     * ⚔️ Validate WarZone card actions
     */
    private boolean validateWarZoneAction(String action) {
        switch (internalState) {
            case 0:
            case 1:
                return false; // Auto states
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
    }

    /**
     * ⚡ Validates if an action is valid for the current internal state in ACTIVATE state
     */
    private boolean validateActivateStateAction(String action) {
        // Universal battery removal state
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
                return false;
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🔧 ACTION FILTERING SYSTEM
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 🎯 Filters actions available in the TURN state based on current context
     */
    private List<String> filterTurnStateActions(List<String> actions) {
        List<String> filtered = new ArrayList<>();

        // Universal battery removal state
        if (internalState == -5) {
            actions.stream()
                    .filter(action -> action.equalsIgnoreCase("removeBattery"))
                    .forEach(filtered::add);
            return filtered;
        }

        // Card-specific filtering
        switch (currentCard) {
            case "AbandonedShip":
                filterAbandonedShipActions(actions, filtered);
                break;
            case "AbandonedStation":
                filterAbandonedStationActions(actions, filtered);
                break;
            case "MeteorShower":
                filterMeteorShowerActions(actions, filtered);
                break;
            case "Pirates":
                filterPiratesActions(actions, filtered);
                break;
            case "Planets":
                filterPlanetsActions(actions, filtered);
                break;
            case "Slavers":
                filterSlaversActions(actions, filtered);
                break;
            case "Smugglers":
                filterSmugglersActions(actions, filtered);
                break;
            case "WarZone":
                filterWarZoneActions(actions, filtered);
                break;
        }

        return filtered;
    }

    // Individual filter methods for each card type
    private void filterAbandonedShipActions(List<String> actions, List<String> filtered) {
        switch (internalState) {
            case 0:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("acceptPaymentAndReward") ||
                                action.equalsIgnoreCase("decline"))
                        .forEach(filtered::add);
                break;
            case 2:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("removeAstro"))
                        .forEach(filtered::add);
                break;
            case 3:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("addCosmicCredits"))
                        .forEach(filtered::add);
                break;
        }
    }

    private void filterAbandonedStationActions(List<String> actions, List<String> filtered) {
        switch (internalState) {
            case 0:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("accept") ||
                                action.equalsIgnoreCase("decline"))
                        .forEach(filtered::add);
                break;
            case 1:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("removeResources") ||
                                action.equalsIgnoreCase("addResources") ||
                                action.equalsIgnoreCase("stopEffect"))
                        .forEach(filtered::add);
                break;
        }
    }

    private void filterMeteorShowerActions(List<String> actions, List<String> filtered) {
        switch (internalState) {
            case 0:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("rollMeteorDice"))
                        .forEach(filtered::add);
                break;
            case 1:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("applyEffect"))
                        .forEach(filtered::add);
                break;
            case 2:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("activateShield") ||
                                action.equalsIgnoreCase("declineShield"))
                        .forEach(filtered::add);
                break;
            case 3:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("activateDoubleCannon") ||
                                action.equalsIgnoreCase("declineDoubleCannon"))
                        .forEach(filtered::add);
                break;
        }
    }

    private void filterPiratesActions(List<String> actions, List<String> filtered) {
        switch (internalState) {
            case 0:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("attackResult"))
                        .forEach(filtered::add);
                break;
            case 1:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("accept") ||
                                action.equalsIgnoreCase("decline"))
                        .forEach(filtered::add);
                break;
            case 2:
            case 3:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("rollShotDice"))
                        .forEach(filtered::add);
                break;
            case 4:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("acceptReward") ||
                                action.equalsIgnoreCase("declineReward"))
                        .forEach(filtered::add);
                break;
            case 5:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("activateShield") ||
                                action.equalsIgnoreCase("declineShield"))
                        .forEach(filtered::add);
                break;
            case 6:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("applyEffect"))
                        .forEach(filtered::add);
                break;
        }
    }

    private void filterPlanetsActions(List<String> actions, List<String> filtered) {
        switch (internalState) {
            case 0:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("choosePlanet") ||
                                action.equalsIgnoreCase("decline"))
                        .forEach(filtered::add);
                break;
            case 2:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("addResources") ||
                                action.equalsIgnoreCase("removeResources") ||
                                action.equalsIgnoreCase("stopEffect"))
                        .forEach(filtered::add);
                break;
        }
    }

    private void filterSlaversActions(List<String> actions, List<String> filtered) {
        switch (internalState) {
            case 0:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("attackResult"))
                        .forEach(filtered::add);
                break;
            case 1:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("removeAnInhabitant"))
                        .forEach(filtered::add);
                break;
            case 4:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("acceptReward") ||
                                action.equalsIgnoreCase("declineReward"))
                        .forEach(filtered::add);
                break;
        }
    }

    private void filterSmugglersActions(List<String> actions, List<String> filtered) {
        switch (internalState) {
            case 0:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("attackResult"))
                        .forEach(filtered::add);
                break;
            case 1:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("accept") ||
                                action.equalsIgnoreCase("decline"))
                        .forEach(filtered::add);
                break;
            case 2:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("removeRare"))
                        .forEach(filtered::add);
                break;
            case 3:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("removeBatteryFromComponent"))
                        .forEach(filtered::add);
                break;
            case 4:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("addResources") ||
                                action.equalsIgnoreCase("removeResources") ||
                                action.equalsIgnoreCase("stopEffect"))
                        .forEach(filtered::add);
                break;
        }
    }

    private void filterWarZoneActions(List<String> actions, List<String> filtered) {
        switch (internalState) {
            case 2:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("removeAstro"))
                        .forEach(filtered::add);
                break;
            case 3:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("removeResources"))
                        .forEach(filtered::add);
                break;
            case 4:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("rollShotDice"))
                        .forEach(filtered::add);
                break;
            case 5:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("activateShield") ||
                                action.equalsIgnoreCase("declineShield"))
                        .forEach(filtered::add);
                break;
            case 6:
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("applyEffect"))
                        .forEach(filtered::add);
                break;
        }
    }

    /**
     * ⚡ Filters actions available in the ACTIVATE state
     */
    private List<String> filterActivateStateActions(List<String> actions) {
        List<String> filtered = new ArrayList<>();

        // Universal battery removal state
        if (internalState == -5) {
            actions.stream()
                    .filter(action -> action.equalsIgnoreCase("removeBattery"))
                    .forEach(filtered::add);
            return filtered;
        }

        switch (internalState) {
            case 0:
                // Engine power activation state
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("acceptEnginePower") ||
                                action.equalsIgnoreCase("declineEnginePower"))
                        .forEach(filtered::add);
                break;
            case 1:
                // Fire power activation state
                actions.stream()
                        .filter(action -> action.equalsIgnoreCase("acceptFirePower") ||
                                action.equalsIgnoreCase("declineFirePower"))
                        .forEach(filtered::add);
                break;
        }

        return filtered;
    }

    /**
     * ✅ Checks if an action is valid for the current game state
     */
    private boolean isActionValidForCurrentState(String action) {
        List<String> validActions = validActionsPerState.get(currentState);
        if (validActions == null) {
            return false;
        }

        return validActions.contains(action);
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 📖 ENHANCED HELP SYSTEM
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 📋 Prints enhanced help information based on current game state and context
     */
    private void printHelp() {
        if (inLobby) {
            displayLobbyHelp();
            return;
        }

        displayGameHelp();
    }

    /**
     * 🏛️ Display lobby-specific help
     */
    private void displayLobbyHelp() {
        System.out.println();
        System.out.println(Color.MAGENTA + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.MAGENTA + "║ " + ICON_GALAXY + " LOBBY COMMANDS                                                         ║" + Color.RESET);
        System.out.println(Color.MAGENTA + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);
        System.out.println(Color.CYAN + "  1. " + ICON_GAME + " List available games" + Color.RESET);
        System.out.println(Color.CYAN + "  2. " + ICON_ROCKET + " Create a new game" + Color.RESET);
        System.out.println(Color.CYAN + "  3. " + ICON_SHIP + " Join an existing game" + Color.RESET);
        System.out.println(Color.CYAN + "  4. " + ICON_DISCONNECT + " Quit" + Color.RESET);
        System.out.println();
    }

    /**
     * 🎮 Display main game help with enhanced formatting
     */
    private void displayGameHelp() {
        System.out.println();
        System.out.println(Color.BLUE + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.BLUE + "║ " + ICON_GALAXY + " GALAXY TRUCKER COMMAND CENTER                                          ║" + Color.RESET);
        System.out.println(Color.BLUE + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        // Game State Information
        displayCurrentGameState();

        // Available Commands
        displayAvailableCommands();

        // Context-specific help
        displayContextHelp();

        // Special Commands
        displaySpecialCommands();
    }

    /**
     * 📊 Display current game state information
     */
    private void displayCurrentGameState() {
        System.out.println();
        System.out.println(Color.YELLOW + "┌─ " + ICON_INFO + " CURRENT GAME STATUS " + "─".repeat(59) + "┐" + Color.RESET);

        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                ICON_GAME + " State: " + Color.CYAN + currentState + Color.RESET) + Color.YELLOW + " │" + Color.RESET);

        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                ICON_CARD + " Internal State: " + Color.CYAN + internalState + Color.RESET) + Color.YELLOW + " │" + Color.RESET);

        if (currentPlayer != null && !currentPlayer.isEmpty()) {
            String playerStatus = currentPlayer.equals(playerName) ?
                    Color.GREEN + "IT'S YOUR TURN! " + ICON_ROCKET + Color.RESET :
                    Color.RED + "Waiting for " + currentPlayer + "..." + Color.RESET;

            System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                    ICON_PLAYER + " Current Player: " + playerStatus) + Color.YELLOW + " │" + Color.RESET);
        }

        if (currentCard != null && !currentCard.isEmpty()) {
            System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                    ICON_CARD + " Current Card: " + Color.MAGENTA + currentCard + Color.RESET) + Color.YELLOW + " │" + Color.RESET);
        }

        System.out.println(Color.YELLOW + "└" + "─".repeat(78) + "┘" + Color.RESET);
    }

    /**
     * ⚡ Display available commands for current state
     */
    private void displayAvailableCommands() {
        System.out.println();
        System.out.println(Color.GREEN + "┌─ " + ICON_ROCKET + " AVAILABLE COMMANDS " + "─".repeat(58) + "┐" + Color.RESET);

        List<String> validActions = validActionsPerState.get(currentState);
        if (validActions != null) {
            List<String> filteredActions = validActions;

            if (Objects.equals(currentState, "TURN")) {
                filteredActions = filterTurnStateActions(validActions);
            } else if (Objects.equals(currentState, "ACTIVATE")) {
                filteredActions = filterActivateStateActions(validActions);
            }

            if (filteredActions.isEmpty()) {
                System.out.println(Color.GREEN + "│ " + Color.RESET + String.format("%-76s",
                        Color.YELLOW + "⏳ No actions available - waiting for game progression...") + Color.GREEN + " │" + Color.RESET);
            } else {
                for (String action : filteredActions) {
                    String syntax = commandProcessor.getCommandSyntax().get(action.toLowerCase());
                    if (syntax != null) {
                        String commandIcon = getCommandIcon(action);
                        System.out.println(Color.GREEN + "│ " + Color.RESET + String.format("%-76s",
                                commandIcon + " " + syntax) + Color.GREEN + " │" + Color.RESET);
                    }
                }
            }
        }

        if (internalState == -5) {
            System.out.println(Color.GREEN + "│ " + Color.RESET + String.format("%-76s",
                    ICON_BATTERY + " removeBattery <x> <y> - Remove battery from component") + Color.GREEN + " │" + Color.RESET);
        }

        System.out.println(Color.GREEN + "└" + "─".repeat(78) + "┘" + Color.RESET);
    }

    /**
     * 🎯 Get appropriate icon for command
     */
    private String getCommandIcon(String action) {
        switch (action.toLowerCase()) {
            case "startgame": return ICON_ROCKET;
            case "placecomponent": case "pickcomponent": return ICON_SHIP;
            case "activateshield": case "declineshield": return ICON_SHIELD;
            case "rollshotdice": case "activatedoublecannon": return ICON_CANNON;
            case "acceptenginepower": case "declineenginepower": return ICON_ENGINE;
            case "addresources": case "removeresources": return ICON_CARGO;
            case "placeinhabitant": case "removeastro": return ICON_ALIEN;
            case "removebattery": case "removebatteryfromcomponent": return ICON_BATTERY;
            case "accept": case "acceptreward": return ICON_SUCCESS;
            case "decline": case "declinereward": return ICON_ERROR;
            case "showship": return ICON_SHIP;
            case "showassembling": return "🔧";
            default: return "▶️";
        }
    }

    /**
     * 🎯 Display context-specific help based on current state and card
     */
    private void displayContextHelp() {
        if (currentCard != null && !currentCard.isEmpty() && currentState.equals("TURN")) {
            System.out.println();
            System.out.println(Color.MAGENTA + "┌─ " + ICON_CARD + " CARD SPECIFIC HELP " + "─".repeat(57) + "┐" + Color.RESET);

            String helpText = getCardSpecificHelp();
            if (!helpText.isEmpty()) {
                String[] lines = helpText.split("\n");
                for (String line : lines) {
                    System.out.println(Color.MAGENTA + "│ " + Color.RESET + String.format("%-76s", line) + Color.MAGENTA + " │" + Color.RESET);
                }
            }

            System.out.println(Color.MAGENTA + "└" + "─".repeat(78) + "┘" + Color.RESET);
        }

        if (currentState.equals("ACTIVATE")) {
            System.out.println();
            System.out.println(Color.MAGENTA + "┌─ " + ICON_ENGINE + " ACTIVATION HELP " + "─".repeat(60) + "┐" + Color.RESET);

            if (internalState == 0) {
                System.out.println(Color.MAGENTA + "│ " + Color.RESET + String.format("%-76s",
                        "🔋 Accept or decline engine power for each engine component") + Color.MAGENTA + " │" + Color.RESET);
            } else if (internalState == 1) {
                System.out.println(Color.MAGENTA + "│ " + Color.RESET + String.format("%-76s",
                        "💥 Accept or decline fire power for each cannon component") + Color.MAGENTA + " │" + Color.RESET);
            }

            System.out.println(Color.MAGENTA + "└" + "─".repeat(78) + "┘" + Color.RESET);
        }

        if (internalState == -5) {
            System.out.println();
            System.out.println(Color.RED + "┌─ " + ICON_BATTERY + " BATTERY REMOVAL REQUIRED " + "─".repeat(49) + "┐" + Color.RESET);
            System.out.println(Color.RED + "│ " + Color.RESET + String.format("%-76s",
                    "⚡ You need to remove a battery to activate a component!") + Color.RED + " │" + Color.RESET);
            System.out.println(Color.RED + "│ " + Color.RESET + String.format("%-76s",
                    "🎯 Choose an energy holder and remove a battery from it.") + Color.RED + " │" + Color.RESET);
            System.out.println(Color.RED + "└" + "─".repeat(78) + "┘" + Color.RESET);
        }
    }

    /**
     * 🃏 Get card-specific help text
     */
    private String getCardSpecificHelp() {
        switch (currentCard) {
            case "AbandonedShip":
                if (internalState == 0) {
                    return "🚢 AbandonedShip: Accept payment and reward or decline the offer.";
                } else if (internalState == 2) {
                    return "🚢 AbandonedShip: Remove crew members as required.";
                }
                break;
            case "AbandonedStation":
                if (internalState == 0) {
                    return "🏛️ AbandonedStation: Accept or decline to explore the station.";
                } else if (internalState == 1) {
                    return "🏛️ AbandonedStation: Add/remove resources or stop the effect.";
                }
                break;
            case "MeteorShower":
                if (internalState == 0) {
                    return "☄️ MeteorShower: Roll dice for each meteor in the field.";
                } else if (internalState == 1) {
                    return "☄️ MeteorShower: Apply the effect for each meteor hit.";
                } else if (internalState == 2) {
                    return "☄️ MeteorShower: Activate or decline shield protection.";
                } else if (internalState == 3) {
                    return "☄️ MeteorShower: Activate or decline double cannon defense.";
                }
                break;
            case "Pirates":
            case "Slavers":
            case "Smugglers":
                if (internalState == 0) {
                    return "🏴‍☠️ " + currentCard + ": Attack result will be calculated automatically.";
                } else if (internalState == 4) {
                    return "🏴‍☠️ " + currentCard + ": Accept or decline the offered reward.";
                }
                break;
            case "Planets":
                if (internalState == 0) {
                    return "🪐 Planets: Choose a planet to visit or decline exploration.";
                } else if (internalState == 2) {
                    return "🪐 Planets: Trade resources or stop the trading effect.";
                }
                break;
            case "WarZone":
                return "⚔️ WarZone: Follow the penalty line instructions carefully.";
        }
        return "";
    }

    /**
     * 🛠️ Display special commands section
     */
    private void displaySpecialCommands() {
        System.out.println();
        System.out.println(Color.CYAN + "┌─ " + ICON_INFO + " SPECIAL COMMANDS " + "─".repeat(60) + "┐" + Color.RESET);

        System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                "🔍 debug - Show detailed game state and batch information") + Color.CYAN + " │" + Color.RESET);

        System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                "📦 sendbatch - Force execute current command batch") + Color.CYAN + " │" + Color.RESET);

        System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                "📊 showmodel - Display current local model state") + Color.CYAN + " │" + Color.RESET);

        if (currentState.equals("ASSEMBLING")) {
            System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                    "🔧 showassembling - Display assembling board") + Color.CYAN + " │" + Color.RESET);
            System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                    "📋 showbooked - Show your booked components") + Color.CYAN + " │" + Color.RESET);
            System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                    "🔧 showhandled - Show currently handled component") + Color.CYAN + " │" + Color.RESET);
        }

        System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                ICON_SHIP + " showship - Display your ship board") + Color.CYAN + " │" + Color.RESET);

        System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                "📍 showpositions - Show positions on flight board") + Color.CYAN + " │" + Color.RESET);

        System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                "❓ help - Show this help information") + Color.CYAN + " │" + Color.RESET);

        System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                "🚪 exit - Quit the game gracefully") + Color.CYAN + " │" + Color.RESET);

        System.out.println(Color.CYAN + "└" + "─".repeat(78) + "┘" + Color.RESET);
        System.out.println();
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🔧 ENHANCED DEBUG SYSTEM
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 🔍 Enhanced debug information display
     */
    private void printDebugInfo() {
        System.out.println();
        System.out.println(Color.MAGENTA + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.MAGENTA + "║ " + ICON_INFO + " DEBUG INFORMATION CENTER                                               ║" + Color.RESET);
        System.out.println(Color.MAGENTA + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        // Player Information
        System.out.println();
        System.out.println(Color.YELLOW + "┌─ " + ICON_PLAYER + " PLAYER DATA " + "─".repeat(64) + "┐" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "Name: " + (playerName != null ? playerName : "Not set")) + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "Game ID: " + (gameId != null ? gameId : "Not set")) + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "In Lobby: " + (inLobby ? "Yes" : "No")) + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "└" + "─".repeat(78) + "┘" + Color.RESET);

        // Game State Information
        System.out.println();
        System.out.println(Color.BLUE + "┌─ " + ICON_GAME + " GAME STATE " + "─".repeat(63) + "┐" + Color.RESET);
        System.out.println(Color.BLUE + "│ " + Color.RESET + String.format("%-76s",
                "Current State: " + currentState) + Color.BLUE + " │" + Color.RESET);
        System.out.println(Color.BLUE + "│ " + Color.RESET + String.format("%-76s",
                "Current Player: " + (currentPlayer != null ? currentPlayer : "None")) + Color.BLUE + " │" + Color.RESET);
        System.out.println(Color.BLUE + "│ " + Color.RESET + String.format("%-76s",
                "Current Card: " + (currentCard != null ? currentCard : "None")) + Color.BLUE + " │" + Color.RESET);
        System.out.println(Color.BLUE + "│ " + Color.RESET + String.format("%-76s",
                "Internal State: " + internalState) + Color.BLUE + " │" + Color.RESET);
        System.out.println(Color.BLUE + "└" + "─".repeat(78) + "┘" + Color.RESET);

        // Batch Information
        System.out.println();
        System.out.println(Color.GREEN + "┌─ " + ICON_BATTERY + " BATCH COMMANDS " + "─".repeat(58) + "┐" + Color.RESET);
        System.out.println(Color.GREEN + "│ " + Color.RESET + String.format("%-76s",
                "Pending Commands: " + currentBatch.size()) + Color.GREEN + " │" + Color.RESET);

        if (!currentBatch.isEmpty()) {
            System.out.println(Color.GREEN + "│ " + Color.RESET + String.format("%-76s",
                    "Batch Contents:") + Color.GREEN + " │" + Color.RESET);
            for (int i = 0; i < currentBatch.size(); i++) {
                GameMessage message = currentBatch.get(i);
                System.out.println(Color.GREEN + "│ " + Color.RESET + String.format("%-76s",
                        "  " + (i + 1) + ". " + message.getAction()) + Color.GREEN + " │" + Color.RESET);
            }
        } else {
            System.out.println(Color.GREEN + "│ " + Color.RESET + String.format("%-76s",
                    "No pending commands in batch") + Color.GREEN + " │" + Color.RESET);
        }

        System.out.println(Color.GREEN + "└" + "─".repeat(78) + "┘" + Color.RESET);
        System.out.println();
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🎮 GAME STATE SETTERS WITH ENHANCED FEEDBACK
    // ═══════════════════════════════════════════════════════════════════════════════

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

    // ═══════════════════════════════════════════════════════════════════════════════
    // 📊 MODEL STATUS DISPLAY SYSTEM
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 📊 Show local model status with enhanced formatting
     */
    public void showLocalModelStatus() {
        System.out.println();
        System.out.println(Color.CYAN + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.CYAN + "║ " + ICON_INFO + " LOCAL MODEL STATE                                                      ║" + Color.RESET);
        System.out.println(Color.CYAN + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        if (localModel.isEmpty()) {
            printWarning("No local model data available");
            return;
        }

        System.out.println();
        for (String key : localModel.keySet()) {
            Object value = localModel.get(key);
            if (value != null) {
                String displayValue = value.toString().length() > 50 ?
                        "[Complex object - " + value.getClass().getSimpleName() + "]" :
                        value.toString();

                String keyIcon = getModelKeyIcon(key);
                System.out.println(Color.YELLOW + "  " + keyIcon + " " + Color.CYAN +
                        String.format("%-30s", key) + Color.RESET + ": " + displayValue);
            }
        }

        System.out.println();
        System.out.println(Color.CYAN + BORDER_THIN + Color.RESET);
        System.out.println();
    }

    /**
     * 🎯 Get appropriate icon for model key
     */
    private String getModelKeyIcon(String key) {
        switch (key) {
            case "flightboard_positions": return ICON_SHIP;
            case "your_ship_board": return ICON_SHIP;
            case "other_ship_boards": return ICON_SHIP;
            case "assembling_board": return "🔧";
            case "resources": return ICON_CARGO;
            case "your_cosmic_credits":
            case "num_cosmic_credits": return "💰";
            case "your_booked_components": return "📋";
            case "your_handled_component": return "🔧";
            case "players":
            case "all_players": return ICON_PLAYER;
            case "hourglass_position": return "⏰";
            case "penalty_points": return "⚠️";
            case "reward":
            case "reward_for_winners":
            case "reward_for_best_ship": return "🏆";
            case "firePower": return ICON_CANNON;
            case "meteorList": return "☄️";
            case "planetsMap": return "🪐";
            case "war_zone_lines": return "⚔️";
            default: return "📄";
        }
    }

// ═══════════════════════════════════════════════════════════════════════════════
    // 🛸 ENHANCED SHIP BOARD DISPLAY SYSTEM
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 🚢 Display ship board with modern styling
     */
    private void showShipBoard() {
        Object shipBoardData = localModel.get("your_ship_board");
        if (shipBoardData == null) {
            printWarning("Shipboard data not available");
            return;
        }

        if (!(shipBoardData instanceof Map)) {
            printError("Invalid shipboard data format");
            return;
        }

        displayShipBoardTable(playerName, (Map<String, Object>) shipBoardData);
    }

    /**
     * 🚢 Display ship board with modern styling
     */
    private void showOtherShipBoards() {
        Object shipBoardData = localModel.get("other_ship_boards");
        if (shipBoardData == null) {
            printWarning("Shipboard data not available");
            return;
        }

        if (!(shipBoardData instanceof Map)) {
            printError("Invalid shipboard data format");
            return;
        }

        Map<String, Map<String, Object>> otherShipBoards = (Map<String, Map<String, Object>>) shipBoardData;
        otherShipBoards.forEach((name, data) -> {
            displayShipBoardTable(name, data);
        });
    }

    /**
     * 🛸 Enhanced ship board table display with perfect grid alignment
     */
    private void displayShipBoardTable(String name, Map<String, Object> shipData) {
        System.out.println();
        System.out.println(Color.BLUE + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.BLUE + "║ " + ICON_SHIP + name + "'S SPACESHIP CONSTRUCTION                                            ║" + Color.RESET);
        System.out.println(Color.BLUE + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        int width = ((Number) shipData.get("width")).intValue();
        int height = ((Number) shipData.get("height")).intValue();
        int xOffset = ((Number) shipData.get("x_offset")).intValue();
        int yOffset = ((Number) shipData.get("y_offset")).intValue();

        List<List<Map<String, Object>>> grid = (List<List<Map<String, Object>>>) shipData.get("grid");
        List<List<String>> cellTypes = (List<List<String>>) shipData.get("cell_types");

        // Ship grid with perfect alignment
        System.out.println();
        System.out.println(Color.CYAN + "┌─ " + ICON_SHIP + " SHIP GRID LAYOUT " + "─".repeat(60) + "┐" + Color.RESET);

        displayAlignedShipGrid(cellTypes, width, height, xOffset, yOffset);

        System.out.println(Color.CYAN + "└" + "─".repeat(78) + "┘" + Color.RESET);

        // Display ship legend
        displayShipLegend();

        // Display component details
        displayShipComponentDetails(grid, cellTypes, height, width, xOffset, yOffset);

        // Display ship statistics
        displayShipStatistics(shipData);
    }

    /**
     * 📐 Display perfectly aligned ship grid
     */
    private void displayAlignedShipGrid(List<List<String>> cellTypes, int width, int height, int xOffset, int yOffset) {
        // Calculate the maximum coordinate width for proper alignment
        int maxCoordWidth = Math.max(
                String.valueOf(width + xOffset - 1).length(),
                String.valueOf(height + yOffset - 1).length()
        );
        maxCoordWidth = Math.max(maxCoordWidth, 2); // Minimum width of 2

        // Top border of grid
        System.out.print(Color.CYAN + "│ " + Color.RESET);
        System.out.print(" ".repeat(maxCoordWidth + 1)); // Space for Y coordinates
        System.out.print("┌");
        for (int j = 0; j < width; j++) {
            System.out.print("─".repeat(3));
            if (j < width - 1) System.out.print("┬");
        }
        System.out.println("┐" + Color.CYAN + " │" + Color.RESET);

        // Column headers (X coordinates)
        System.out.print(Color.CYAN + "│ " + Color.RESET);
        System.out.print(" ".repeat(maxCoordWidth + 1)); // Space for Y coordinates
        System.out.print("│");
        for (int j = 0; j < width; j++) {
            System.out.printf(Color.YELLOW + "%" + (3) + "s" + Color.RESET, (j + xOffset));
            if (j < width - 1) System.out.print("│");
        }
        System.out.println("│" + Color.CYAN + " │" + Color.RESET);

        // Separator line
        System.out.print(Color.CYAN + "│ " + Color.RESET);
        System.out.print(" ".repeat(maxCoordWidth + 1));
        System.out.print("├");
        for (int j = 0; j < width; j++) {
            System.out.print("─".repeat(3));
            if (j < width - 1) System.out.print("┼");
        }
        System.out.println("┤" + Color.CYAN + " │" + Color.RESET);

        // Grid rows with data
        for (int i = 0; i < height; i++) {
            // Row with Y coordinate and cells
            System.out.print(Color.CYAN + "│ " + Color.RESET);
            System.out.printf(Color.YELLOW + "%" + maxCoordWidth + "s" + Color.RESET + " ", (i + yOffset));
            System.out.print("│");

            for (int j = 0; j < width; j++) {
                String cellType = cellTypes.get(i).get(j);
                String cellSymbol = getCellSymbolForGrid(cellType);
                System.out.printf(" %s ", cellSymbol);
                if (j < width - 1) System.out.print("│");
            }
            System.out.println("│" + Color.CYAN + " │" + Color.RESET);

            // Row separator (except for last row)
            if (i < height - 1) {
                System.out.print(Color.CYAN + "│ " + Color.RESET);
                System.out.print(" ".repeat(maxCoordWidth + 1));
                System.out.print("├");
                for (int j = 0; j < width; j++) {
                    System.out.print("─".repeat(3));
                    if (j < width - 1) System.out.print("┼");
                }
                System.out.println("┤" + Color.CYAN + " │" + Color.RESET);
            }
        }

        // Bottom border of grid
        System.out.print(Color.CYAN + "│ " + Color.RESET);
        System.out.print(" ".repeat(maxCoordWidth + 1));
        System.out.print("└");
        for (int j = 0; j < width; j++) {
            System.out.print("─".repeat(3));
            if (j < width - 1) System.out.print("┴");
        }
        System.out.println("┘" + Color.CYAN + " │" + Color.RESET);
    }

    /**
     * 🎨 Get colored symbol for cell type (grid optimized)
     */
    private String getCellSymbolForGrid(String cellType) {
        switch(cellType) {
            case "ENGINE":
                return Color.GREEN + "E" + Color.RESET;
            case "CANNON":
                return Color.RED + "C" + Color.RESET;
            case "HOLD":
                return Color.YELLOW + "H" + Color.RESET;
            case "CABIN":
                return Color.BLUE + "B" + Color.RESET;
            case "VITAL_SUPPORT":
                return Color.MAGENTA + "V" + Color.RESET;
            case "ENERGY_HOLDER":
                return Color.CYAN + "G" + Color.RESET;
            case "SHIELD":
                return Color.MAGENTA + "S" + Color.RESET;
            case "OCCUPIED":
                return Color.WHITE + "■" + Color.RESET;
            case "EMPTY":
                return Color.RED + "□" + Color.RESET;
            default:
                return Color.RED + "?" + Color.RESET;
        }
    }

    /**
     * 🎨 Get colored symbol for cell type (legacy support)
     */
    private String getCellSymbol(String cellType) {
        return getCellSymbolForGrid(cellType);
    }

    /**
     * 📖 Display ship legend with modern styling and perfect alignment
     */
    private void displayShipLegend() {
        System.out.println();
        System.out.println(Color.GREEN + "┌─ " + ICON_INFO + " COMPONENT LEGEND " + "─".repeat(59) + "┐" + Color.RESET);

        // Create legend in a more organized table format
        String[][] legendItems = {
                {"OCCUPIED", "■", "Ship Component", "EMPTY", "□", "Empty Space"},
                {"ENGINE", "E", "Engine " + ICON_ENGINE, "CANNON", "C", "Cannon " + ICON_CANNON},
                {"HOLD", "H", "Cargo Hold " + ICON_CARGO, "CABIN", "B", "Crew Cabin " + ICON_ALIEN},
                {"VITAL_SUPPORT", "V", "Life Support", "ENERGY_HOLDER", "G", "Battery " + ICON_BATTERY},
                {"SHIELD", "S", "Shield " + ICON_SHIELD, "", "?", "Unknown"}
        };

        for (String[] row : legendItems) {
            System.out.print(Color.GREEN + "│ " + Color.RESET);

            // Left column
            if (!row[0].isEmpty()) {
                String leftSymbol = getCellSymbolForGrid(row[0]);
                System.out.printf("  %s = %-20s", leftSymbol, row[2]);
            } else {
                System.out.print("  " + " ".repeat(24));
            }

            // Right column
            if (!row[3].isEmpty()) {
                String rightSymbol = getCellSymbolForGrid(row[3]);
                System.out.printf("    %s = %-20s", rightSymbol, row[5]);
            }

            System.out.println(Color.GREEN + " │" + Color.RESET);
        }

        System.out.println(Color.GREEN + "└" + "─".repeat(78) + "┘" + Color.RESET);
    }

    /**
     * 🔄 Helper method to get cell type from symbol
     */
    private String getTypeFromSymbol(String symbol) {
        switch(symbol) {
            case "■": return "OCCUPIED";
            case "□": return "EMPTY";
            case "E": return "ENGINE";
            case "C": return "CANNON";
            case "H": return "HOLD";
            case "B": return "CABIN";
            case "V": return "VITAL_SUPPORT";
            case "G": return "ENERGY_HOLDER";
            case "S": return "SHIELD";
            default: return "UNKNOWN";
        }
    }

    /**
     * 🔧 Display detailed component information
     */
    private void displayShipComponentDetails(List<List<Map<String, Object>>> grid, List<List<String>> cellTypes,
                                             int height, int width, int xOffset, int yOffset) {
        System.out.println();
        System.out.println(Color.MAGENTA + "┌─ " + ICON_SHIP + " COMPONENT DETAILS " + "─".repeat(58) + "┐" + Color.RESET);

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
            System.out.println(Color.MAGENTA + "│ " + Color.RESET + String.format("%-76s",
                    "🚫 No components found on the ship.") + Color.MAGENTA + " │" + Color.RESET);
        }

        System.out.println(Color.MAGENTA + "└" + "─".repeat(78) + "┘" + Color.RESET);
    }

    /**
     * 📊 Display ship statistics
     */
    private void displayShipStatistics(Map<String, Object> shipData) {
        System.out.println();
        System.out.println(Color.YELLOW + "┌─ " + ICON_BATTERY + " SHIP STATISTICS " + "─".repeat(59) + "┐" + Color.RESET);

        Object totalBatteryObj = shipData.get("total_battery");
        if (totalBatteryObj != null) {
            System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                    ICON_BATTERY + " Total Batteries: " + totalBatteryObj.toString()) + Color.YELLOW + " │" + Color.RESET);
        }

        System.out.println(Color.YELLOW + "└" + "─".repeat(78) + "┘" + Color.RESET);
        System.out.println();
    }

    /**
     * 🔧 Display detailed component information with enhanced formatting
     */
    private void displayComponentDetails(Map<String, Object> component, int x, int y) {
        String type = (String) component.get("type");
        String componentIcon = getComponentIcon(type);

        System.out.println(Color.MAGENTA + "│ " + Color.RESET +
                String.format("%-76s", componentIcon + " [" + x + "," + y + "] " + type) +
                Color.MAGENTA + " │" + Color.RESET);

        String details = getComponentSpecificDetails(component, type);
        if (!details.isEmpty()) {
            String[] detailLines = details.split("\n");
            for (String line : detailLines) {
                System.out.println(Color.MAGENTA + "│ " + Color.RESET +
                        String.format("%-76s", "    " + line) + Color.MAGENTA + " │" + Color.RESET);
            }
        }

        if (Boolean.TRUE.equals(component.get("welded"))) {
            System.out.println(Color.MAGENTA + "│ " + Color.RESET +
                    String.format("%-76s", "    🔗 Status: Welded") + Color.MAGENTA + " │" + Color.RESET);
        }
    }

    /**
     * 🎯 Get appropriate icon for component type
     */
    private String getComponentIcon(String type) {
        switch (type) {
            case "CABIN": return ICON_ALIEN;
            case "CANNON": return ICON_CANNON;
            case "ENERGY_HOLDER": return ICON_BATTERY;
            case "ENGINE": return ICON_ENGINE;
            case "HOLD": return ICON_CARGO;
            case "SHIELD": return ICON_SHIELD;
            case "VITAL_SUPPORT": return "💜";
            default: return "🔧";
        }
    }

    /**
     * 📋 Get component-specific details string
     */
    private String getComponentSpecificDetails(Map<String, Object> component, String type) {
        StringBuilder details = new StringBuilder();

        switch (type) {
            case "CABIN":
                List<String> inhabitants = (List<String>) component.get("inhabitants");
                int count = ((Number) component.get("inhabitants_count")).intValue();
                details.append("👥 Inhabitants: ").append(count).append("/2");
                if (count > 0) {
                    details.append(" (");
                    for (int i = 0; i < inhabitants.size(); i++) {
                        if (i > 0) details.append(", ");
                        details.append(getInhabitantDisplayName(inhabitants.get(i)));
                    }
                    details.append(")");
                }
                if (component.containsKey("color")) {
                    details.append("\n🎨 Color: ").append(component.get("color"));
                }
                break;

            case "CANNON":
                String pointing = (String) component.get("pointing");
                boolean isDouble = Boolean.TRUE.equals(component.get("is_double"));
                details.append("🎯 Pointing: ").append(getSideDisplayName(pointing));
                if (isDouble) {
                    details.append("\n⚡ Type: Double Cannon");
                }
                break;

            case "ENERGY_HOLDER":
                int current = ((Number) component.get("current_batteries")).intValue();
                int max = ((Number) component.get("max_batteries")).intValue();
                details.append("🔋 Batteries: ").append(current).append("/").append(max);
                break;

            case "ENGINE":
                String enginePointing = (String) component.get("pointing");
                boolean isDoubleEngine = Boolean.TRUE.equals(component.get("is_double"));
                details.append("🎯 Pointing: ").append(getSideDisplayName(enginePointing));
                if (isDoubleEngine) {
                    details.append("\n⚡ Type: Double Engine");
                }
                break;

            case "HOLD":
                Map<String, Integer> resources = (Map<String, Integer>) component.get("resources");
                boolean isSpecial = Boolean.TRUE.equals(component.get("is_special"));
                if (isSpecial) {
                    details.append("⭐ Type: Special Hold");
                }
                details.append("\n📦 Resources: ");
                if (resources == null || resources.isEmpty()) {
                    details.append("Empty");
                } else {
                    boolean first = true;
                    for (Map.Entry<String, Integer> entry : resources.entrySet()) {
                        if (!first) details.append(", ");
                        details.append(getResourceDisplayName(entry.getKey())).append(": ").append(entry.getValue());
                        first = false;
                    }
                }
                break;

            case "SHIELD":
                List<String> protectedSides = (List<String>) component.get("protected_sides");
                details.append("🛡️ Protection: ");
                if (protectedSides == null || protectedSides.isEmpty()) {
                    details.append("None");
                } else {
                    for (int i = 0; i < protectedSides.size(); i++) {
                        if (i > 0) details.append(", ");
                        details.append(getSideDisplayName(protectedSides.get(i)));
                    }
                }
                break;

            case "VITAL_SUPPORT":
                String color = (String) component.get("color");
                details.append("👽 Alien Type: ").append(getAlienDisplayName(color));
                break;
        }

        return details.toString();
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🔧 ASSEMBLING BOARD DISPLAY SYSTEM
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 🔧 Show assembling board with modern styling
     */
    private void showAssemblingBoard() {
        Object assemblingBoardData = localModel.get("assembling_board");
        if (assemblingBoardData == null) {
            printWarning("Assembling board not available");
            return;
        }

        if (!(assemblingBoardData instanceof Map)) {
            printError("Invalid assembling board data format");
            return;
        }

        displayAssemblingBoard((Map<String, Object>) assemblingBoardData);
    }

    /**
     * 🏗️ Enhanced assembling board display
     */
    private void displayAssemblingBoard(Map<String, Object> boardData) {
        System.out.println();
        System.out.println(Color.GREEN + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.GREEN + "║ " + ICON_SHIP + " COMPONENT ASSEMBLY CENTER                                             ║" + Color.RESET);
        System.out.println(Color.GREEN + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        List<Map<String, Object>> flippedComponents = (List<Map<String, Object>>) boardData.get("flipped_components");
        int unflippedCount = ((Number) boardData.get("unflipped_count")).intValue();
        int gridSize = ((Number) boardData.get("grid_size")).intValue();

        // Display statistics
        displayAssemblingStatistics(flippedComponents, unflippedCount, gridSize);

        // Display component summary
        displayComponentSummary(flippedComponents);

        // Display detailed component information
        displayAvailableComponentsDetails(flippedComponents);
    }

    /**
     * 📊 Display assembling statistics
     */
    private void displayAssemblingStatistics(List<Map<String, Object>> flippedComponents, int unflippedCount, int gridSize) {
        System.out.println();
        System.out.println(Color.YELLOW + "┌─ " + ICON_INFO + " ASSEMBLY STATISTICS " + "─".repeat(56) + "┐" + Color.RESET);

        int availableCount = flippedComponents != null ? flippedComponents.size() : 0;

        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "🔧 Available Components: " + availableCount) + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "🎴 Hidden Components: " + unflippedCount) + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "📏 Total Grid Size: " + gridSize) + Color.YELLOW + " │" + Color.RESET);

        System.out.println(Color.YELLOW + "└" + "─".repeat(78) + "┘" + Color.RESET);
    }

    /**
     * 📋 Display component type summary
     */
    private void displayComponentSummary(List<Map<String, Object>> flippedComponents) {
        if (flippedComponents == null || flippedComponents.isEmpty()) {
            System.out.println();
            System.out.println(Color.RED + "┌─ " + ICON_WARNING + " NO COMPONENTS AVAILABLE " + "─".repeat(50) + "┐" + Color.RESET);
            System.out.println(Color.RED + "│ " + Color.RESET + String.format("%-76s",
                    "🚫 No components are currently available for assembly.") + Color.RED + " │" + Color.RESET);
            System.out.println(Color.RED + "└" + "─".repeat(78) + "┘" + Color.RESET);
            return;
        }

        // Group components by type
        Map<String, Integer> componentCounts = new HashMap<>();
        for (Map<String, Object> component : flippedComponents) {
            String type = (String) component.get("type");
            componentCounts.put(type, componentCounts.getOrDefault(type, 0) + 1);
        }

        System.out.println();
        System.out.println(Color.CYAN + "┌─ " + ICON_CARGO + " COMPONENT SUMMARY " + "─".repeat(58) + "┐" + Color.RESET);

        componentCounts.forEach((type, count) -> {
            String icon = getComponentIcon(type);
            System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                    icon + " " + String.format("%-20s", type) + ": " + count + " available") + Color.CYAN + " │" + Color.RESET);
        });

        System.out.println(Color.CYAN + "└" + "─".repeat(78) + "┘" + Color.RESET);
    }

    /**
     * 🔍 Display detailed available components
     */
    private void displayAvailableComponentsDetails(List<Map<String, Object>> flippedComponents) {
        if (flippedComponents == null || flippedComponents.isEmpty()) {
            return;
        }

        System.out.println();
        System.out.println(Color.MAGENTA + "┌─ " + ICON_SHIP + " AVAILABLE COMPONENTS DETAILS " + "─".repeat(47) + "┐" + Color.RESET);

        for (Map<String, Object> component : flippedComponents) {
            int x = ((Number) component.get("x")).intValue();
            int y = ((Number) component.get("y")).intValue();
            displayComponentDetailsForAssembling(component, x, y);
        }

        System.out.println(Color.MAGENTA + "└" + "─".repeat(78) + "┘" + Color.RESET);
        System.out.println();
    }

    /**
     * 🔧 Display component details for assembling phase
     */
    private void displayComponentDetailsForAssembling(Map<String, Object> component, int x, int y) {
        String type = (String) component.get("type");
        String componentIcon = getComponentIcon(type);

        System.out.println(Color.MAGENTA + "│ " + Color.RESET +
                String.format("%-76s", componentIcon + " [" + x + "," + y + "] " + type +
                        (Boolean.TRUE.equals(component.get("flipped")) ? " (Available)" : "")) +
                Color.MAGENTA + " │" + Color.RESET);

        String details = getAssemblingComponentDetails(component, type);
        if (!details.isEmpty()) {
            String[] detailLines = details.split("\n");
            for (String line : detailLines) {
                System.out.println(Color.MAGENTA + "│ " + Color.RESET +
                        String.format("%-76s", "    " + line) + Color.MAGENTA + " │" + Color.RESET);
            }
        }

        // Show connector information
        showConnectorInfo(component);
    }

    /**
     * 📋 Get assembling-specific component details
     */
    private String getAssemblingComponentDetails(Map<String, Object> component, String type) {
        StringBuilder details = new StringBuilder();

        switch (type) {
            case "CABIN":
                int count = ((Number) component.get("inhabitants_count")).intValue();
                details.append("🪑 Available Seats: ").append(2 - count);
                if (component.containsKey("color")) {
                    details.append("\n🎨 Cabin Color: ").append(component.get("color"));
                }
                break;

            case "CANNON":
                String pointing = (String) component.get("pointing");
                boolean isDouble = Boolean.TRUE.equals(component.get("is_double"));
                details.append("🎯 Direction: ").append(getSideDisplayName(pointing));
                if (isDouble) {
                    details.append("\n⚡ Type: Double Cannon");
                }
                break;

            case "ENERGY_HOLDER":
                int max = ((Number) component.get("max_batteries")).intValue();
                details.append("🔋 Battery Capacity: ").append(max);
                break;

            case "ENGINE":
                String enginePointing = (String) component.get("pointing");
                boolean isDoubleEngine = Boolean.TRUE.equals(component.get("is_double"));
                details.append("🎯 Direction: ").append(getSideDisplayName(enginePointing));
                if (isDoubleEngine) {
                    details.append("\n⚡ Type: Double Engine");
                }
                break;

            case "HOLD":
                int capacity = ((Number) component.get("size")).intValue();
                boolean isSpecial = Boolean.TRUE.equals(component.get("is_special"));
                details.append("📦 Storage Size: ").append(capacity);
                if (isSpecial) {
                    details.append("\n⭐ Type: Special (accepts rare resources)");
                }
                break;

            case "SHIELD":
                List<String> protectedSides = (List<String>) component.get("protected_sides");
                details.append("🛡️ Protection: ");
                if (protectedSides == null || protectedSides.isEmpty()) {
                    details.append("None");
                } else {
                    for (int i = 0; i < protectedSides.size(); i++) {
                        if (i > 0) details.append(", ");
                        details.append(getSideDisplayName(protectedSides.get(i)));
                    }
                }
                break;

            case "VITAL_SUPPORT":
                String color = (String) component.get("color");
                details.append("👽 Compatible Alien: ").append(getAlienDisplayName(color));
                break;
        }

        return details.toString();
    }

    /**
     * 🔗 Show connector information for component
     */
    private void showConnectorInfo(Map<String, Object> component) {
        if (component.containsKey("connectors")) {
            Map<String, Integer> connectors = (Map<String, Integer>) component.get("connectors");
            if (connectors != null && !connectors.isEmpty()) {
                System.out.println(Color.MAGENTA + "│ " + Color.RESET +
                        String.format("%-76s", "    🔗 Connectors:") + Color.MAGENTA + " │" + Color.RESET);

                for (String side : new String[]{"NORTH", "SOUTH", "EAST", "WEST"}) {
                    if (connectors.containsKey(side)) {
                        int connectorType = connectors.get(side);
                        if (connectorType > 0) {
                            String connectorDesc = getConnectorDescription(connectorType);
                            System.out.println(Color.MAGENTA + "│ " + Color.RESET +
                                    String.format("%-76s", "      " + getSideDisplayName(side) + ": " + connectorDesc) +
                                    Color.MAGENTA + " │" + Color.RESET);
                        }
                    }
                }
            }
        }
    }

    /**
     * 🔧 Get connector description
     */
    private String getConnectorDescription(int type) {
        switch (type) {
            case 0: return "❌ No connectors";
            case 1: return "🔗 Single connector";
            case 2: return "🔗🔗 Double connector";
            case 3: return "🔗🔗🔗 Triple connector";
            case 4: return "⭐ Universal connector";
            default: return "❓ Unknown (" + type + ")";
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 📋 BOOKED & HANDLED COMPONENTS DISPLAY SYSTEM
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 📋 Show booked components with enhanced styling
     */
    private void showBookedComponents() {
        Object bookedComponentsData = localModel.get("your_booked_components");
        if (bookedComponentsData == null) {
            printWarning("No booked components data available");
            return;
        }

        if (!(bookedComponentsData instanceof List)) {
            printError("Invalid booked components data format");
            return;
        }

        List<Map<String, Object>> bookedComponents = (List<Map<String, Object>>) bookedComponentsData;

        System.out.println();
        System.out.println(Color.BLUE + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.BLUE + "║ " + ICON_CARGO + " YOUR BOOKED COMPONENTS INVENTORY                                      ║" + Color.RESET);
        System.out.println(Color.BLUE + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        if (bookedComponents == null || bookedComponents.isEmpty()) {
            System.out.println();
            System.out.println(Color.YELLOW + "┌─ " + ICON_INFO + " INVENTORY STATUS " + "─".repeat(61) + "┐" + Color.RESET);
            System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                    "📦 You have no booked components in your inventory.") + Color.YELLOW + " │" + Color.RESET);
            System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                    "💡 Use 'setBookedComponent' to reserve components for later use.") + Color.YELLOW + " │" + Color.RESET);
            System.out.println(Color.YELLOW + "└" + "─".repeat(78) + "┘" + Color.RESET);
        } else {
            // Display inventory summary
            displayBookedComponentsSummary(bookedComponents);

            // Display detailed information
            displayBookedComponentsDetails(bookedComponents);
        }
        System.out.println();
    }

    /**
     * 📊 Display booked components summary
     */
    private void displayBookedComponentsSummary(List<Map<String, Object>> bookedComponents) {
        System.out.println();
        System.out.println(Color.GREEN + "┌─ " + ICON_CARGO + " INVENTORY SUMMARY " + "─".repeat(60) + "┐" + Color.RESET);

        System.out.println(Color.GREEN + "│ " + Color.RESET + String.format("%-76s",
                "📦 Total Booked Components: " + bookedComponents.size()) + Color.GREEN + " │" + Color.RESET);

        // Group by component type
        Map<String, Integer> typeCounts = new HashMap<>();
        for (Map<String, Object> component : bookedComponents) {
            String type = (String) component.get("type");
            typeCounts.put(type, typeCounts.getOrDefault(type, 0) + 1);
        }

        System.out.println(Color.GREEN + "│ " + Color.RESET + String.format("%-76s",
                "🔧 Component Types: " + typeCounts.size()) + Color.GREEN + " │" + Color.RESET);

        for (Map.Entry<String, Integer> entry : typeCounts.entrySet()) {
            String icon = getComponentIcon(entry.getKey());
            System.out.println(Color.GREEN + "│ " + Color.RESET + String.format("%-76s",
                    "  " + icon + " " + entry.getKey() + ": " + entry.getValue()) + Color.GREEN + " │" + Color.RESET);
        }

        System.out.println(Color.GREEN + "└" + "─".repeat(78) + "┘" + Color.RESET);
    }

    /**
     * 🔍 Display detailed booked components information
     */
    private void displayBookedComponentsDetails(List<Map<String, Object>> bookedComponents) {
        System.out.println();
        System.out.println(Color.MAGENTA + "┌─ " + ICON_SHIP + " DETAILED INVENTORY " + "─".repeat(58) + "┐" + Color.RESET);

        for (int i = 0; i < bookedComponents.size(); i++) {
            Map<String, Object> component = bookedComponents.get(i);
            String type = (String) component.get("type");
            String componentIcon = getComponentIcon(type);

            System.out.println(Color.MAGENTA + "│ " + Color.RESET +
                    String.format("%-76s", componentIcon + " Slot #" + (i + 1) + ": " + type) +
                    Color.MAGENTA + " │" + Color.RESET);

            String details = getComponentSpecificDetails(component, type);
            if (!details.isEmpty()) {
                String[] detailLines = details.split("\n");
                for (String line : detailLines) {
                    System.out.println(Color.MAGENTA + "│ " + Color.RESET +
                            String.format("%-76s", "    " + line) + Color.MAGENTA + " │" + Color.RESET);
                }
            }

            if (i < bookedComponents.size() - 1) {
                System.out.println(Color.MAGENTA + "│ " + Color.RESET +
                        String.format("%-76s", BORDER_DOTTED.substring(0, 70)) + Color.MAGENTA + " │" + Color.RESET);
            }
        }

        System.out.println(Color.MAGENTA + "└" + "─".repeat(78) + "┘" + Color.RESET);
    }

    /**
     * 🔧 Show currently handled component with enhanced styling
     */
    private void showHandledComponent() {
        Object handledComponentData = localModel.get("your_handled_component");
        if (handledComponentData == null) {
            printWarning("No handled component data available");
            return;
        }

        if (!(handledComponentData instanceof Map)) {
            printError("Invalid handled component data format");
            return;
        }

        Map<String, Object> handledComponent = (Map<String, Object>) handledComponentData;

        System.out.println();
        System.out.println(Color.CYAN + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.CYAN + "║ " + ICON_SHIP + " CURRENTLY HANDLED COMPONENT                                            ║" + Color.RESET);
        System.out.println(Color.CYAN + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        if (handledComponent.isEmpty()) {
            System.out.println();
            System.out.println(Color.YELLOW + "┌─ " + ICON_INFO + " HANDLING STATUS " + "─".repeat(62) + "┐" + Color.RESET);
            System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                    "🔧 You are not currently handling any component.") + Color.YELLOW + " │" + Color.RESET);
            System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                    "💡 Pick a component from the board to start handling it.") + Color.YELLOW + " │" + Color.RESET);
            System.out.println(Color.YELLOW + "└" + "─".repeat(78) + "┘" + Color.RESET);
        } else {
            displayHandledComponentDetails(handledComponent);
        }
        System.out.println();
    }

    /**
     * 🔧 Display handled component details
     */
    private void displayHandledComponentDetails(Map<String, Object> handledComponent) {
        String type = (String) handledComponent.get("type");
        String componentIcon = getComponentIcon(type);

        System.out.println();
        System.out.println(Color.GREEN + "┌─ " + ICON_SHIP + " COMPONENT IN HAND " + "─".repeat(59) + "┐" + Color.RESET);

        System.out.println(Color.GREEN + "│ " + Color.RESET +
                String.format("%-76s", componentIcon + " Type: " + type) + Color.GREEN + " │" + Color.RESET);

        String details = getAssemblingComponentDetails(handledComponent, type);
        if (!details.isEmpty()) {
            String[] detailLines = details.split("\n");
            for (String line : detailLines) {
                System.out.println(Color.GREEN + "│ " + Color.RESET +
                        String.format("%-76s", "  " + line) + Color.GREEN + " │" + Color.RESET);
            }
        }

        // Show available actions
        System.out.println(Color.GREEN + "│ " + Color.RESET +
                String.format("%-76s", "") + Color.GREEN + " │" + Color.RESET);
        System.out.println(Color.GREEN + "│ " + Color.RESET +
                String.format("%-76s", "🎯 Available Actions:") + Color.GREEN + " │" + Color.RESET);
        System.out.println(Color.GREEN + "│ " + Color.RESET +
                String.format("%-76s", "  📍 placeComponent <x> <y> - Place on ship") + Color.GREEN + " │" + Color.RESET);
        System.out.println(Color.GREEN + "│ " + Color.RESET +
                String.format("%-76s", "  🔄 rotateHandlingComponent - Rotate 90°") + Color.GREEN + " │" + Color.RESET);
        System.out.println(Color.GREEN + "│ " + Color.RESET +
                String.format("%-76s", "  🗑️ throwComponent - Discard component") + Color.GREEN + " │" + Color.RESET);

        System.out.println(Color.GREEN + "└" + "─".repeat(78) + "┘" + Color.RESET);
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🔄 STATE UPDATE MANAGEMENT SYSTEM
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 📡 Handle state updates with enhanced feedback
     */
    public void handleStateUpdate(StateUpdateMessage stateUpdate) {
        // Update game state
        onGameStateChanged(stateUpdate.getGameState());
        onCurrentPlayerChanged(stateUpdate.getCurrentPlayer());
        onCurrentCardChanged(stateUpdate.getCurrentCard());
        onInternalStateChanged(stateUpdate.getInternalState());

        printInfo("📡 Game state synchronized successfully");
    }

    /**
     * 🎮 Handle game updates with comprehensive feedback system
     */
    public void handleGameUpdate(GameUpdateMessage update) {
        // Enhanced registration handling
        if (registrationPending) {
            handleRegistrationUpdate(update);
            return;
        }

        // Display update message with styling
        displayGameUpdateMessage(update);

        // Update local model
        Map<String, Object> modelUpdates = update.getModelUpdates();
        for (Map.Entry<String, Object> entry : modelUpdates.entrySet()) {
            updateLocalModel(entry.getKey(), entry.getValue());
        }
    }

    /**
     * 👤 Handle registration-specific updates
     */
    private void handleRegistrationUpdate(GameUpdateMessage update) {
        synchronized (registrationLock) {
            String messageType = update.getMessageType();

            switch (messageType) {
                case "REGISTRATION_ERROR" -> {
                    printError("Registration failed: " + update.getDescription());
                    registrationSuccess = false;
                    registrationPending = false;
                    registrationLock.notify();
                }
                case "REGISTRATION_SUCCESS", "PLAYER_JOIN" -> {
                    if (update.getDescription().contains(commandProcessor.getPlayerName())) {
                        printSuccess("Registration successful: " + update.getDescription());
                        registrationSuccess = true;
                        registrationPending = false;
                        inLobby = false; // ✅ Exit lobby mode
                        registrationLock.notify();
                    }
                }
                case "PLAYER_DISCONNECTED" -> {
                    printWarning(ICON_DISCONNECT + " " + update.getDescription());
                }
                case "PLAYER_RECONNECTED" -> {
                    printSuccess(ICON_RECONNECT + " " + update.getDescription());
                    if (update.getDescription().contains(commandProcessor.getPlayerName())) {
                        printInfo("Reconnection successful: " + update.getDescription());
                        registrationSuccess = true;
                        registrationPending = false;
                        inLobby = false; // ✅ Exit lobby mode
                        registrationLock.notify();
                    }
                }
                case "SHIP_BOARD_RECONNECT" -> {
                    printInfo(ICON_RECONNECT + " Game state restored after reconnection");
                    showShipBoard();
                }
            }
        }
    }

    /**
     * 📢 Display game update message with enhanced styling
     */
    private void displayGameUpdateMessage(GameUpdateMessage update) {
        String messageType = update.getMessageType();
        String description = update.getDescription();

        // Choose appropriate styling based on message type
        switch (messageType) {
            case "PLAYER_JOIN":
                printSuccess(ICON_PLAYER + " " + description);
                break;
            case "PLAYER_DISCONNECTED":
                printWarning(ICON_DISCONNECT + " " + description);
                break;
            case "PLAYER_RECONNECTED":
                printSuccess(ICON_RECONNECT + " " + description);
                break;
            case "SHIP_BOARD_RECONNECT":
                printInfo(ICON_SHIP + " " + description);
                break;
            case "ERROR":
                printError(description);
                break;
            default:
                System.out.println();
                System.out.println(Color.BLUE + "╔─ " + ICON_GAME + " GAME UPDATE " + "─".repeat(63) + "╗" + Color.RESET);
                System.out.println(Color.BLUE + "║ " + Color.RESET + String.format("%-76s",
                        messageType + ": " + description) + Color.BLUE + " ║" + Color.RESET);
                System.out.println(Color.BLUE + "╚" + "─".repeat(78) + "╝" + Color.RESET);
                System.out.println();
                break;
        }
    }

    /**
     * 🔄 Update local model with enhanced visual feedback
     */
    private void updateLocalModel(String key, Object value) {
        // Update the value

        if( key.equals("other_ship_boards") ){
            Map<String, Map<String, Object>> castedValue = (Map<String, Map<String, Object>>) value;
            Map<String, Map<String, Object>> otherShipBoards = (Map<String, Map<String, Object>>) localModel.get("other_ship_boards");
            otherShipBoards.putAll(castedValue);
        }
        else localModel.put(key, value);

        // Handle specific updates with enhanced feedback
        switch (key) {
            case "flightboard_positions":
                printInfo("🚀 Updated flight positions: " + value);
                break;
            case "hourglass_position":
                printInfo("⏰ Hourglass moved to position: " + value);
                break;
            case "reward_for_winners":
                printInfo("🏆 Winners reward updated: " + value);
                break;
            case "reward_for_best_ship":
                printInfo("🛸 Best ship reward: " + value);
                break;
            case "reward_for_resources":
                printInfo("💰 Resource rewards updated: " + value);
                break;
            case "assembling_board":
                printInfo("🔧 Assembling board updated");
                showAssemblingBoard();
                break;
            case "your_ship_board":
                printInfo("🛸 Your ship has been updated");
                showShipBoard();
                break;
            case "other_ship_boards":
                break; // You don't need to notify about other ship boards
            case "day_to_use":
                printInfo("📅 Day to use: " + value);
                break;
            case "price_in_crew":
                printInfo("👥 Crew cost: " + value);
                break;
            case "num_cosmic_credits":
                printInfo("💰 Cosmic credits available: " + value);
                break;
            case "crew_number_needed":
                printInfo("👥 Crew members needed: " + value);
                break;
            case "resources":
                printInfo("📦 Resources updated: " + value);
                break;
            case "fire_power":
                printInfo("💥 Fire power: " + value);
                break;
            case "meteor_list":
                printInfo("☄️ Meteor threats: " + value);
                break;
            case "planets_map":
                printInfo("🪐 Available planets: " + value);
                break;
            case "crew_number_to_remove":
                printInfo("👥 Crew to remove: " + value);
                break;
            case "penalty_points":
                printInfo("⚠️ Penalty points: " + value);
                break;
            case "reward":
                printInfo("🎁 Reward available: " + value);
                break;
            case "rarest":
                printInfo("💎 Rarest resource: " + value);
                break;
            case "war_zone_lines":
                printInfo("⚔️ War zone configuration: " + value);
                break;
            case "penalty_lines":
                printInfo("⚠️ Penalty lines: " + value);
                break;
            case "penalty_values":
                printInfo("📊 Penalty values: " + value);
                break;
            case "shots_list":
                printInfo("💥 Shot results: " + value);
                break;
            case "price_in_resources":
                printInfo("💰 Resource cost: " + value);
                break;
            case "shots_direction":
                printInfo("🎯 Shot directions: " + value);
                break;
            case "shot_index":
                printInfo("🔢 Current shot index: " + value);
                break;
            case "penalty_line":
                printInfo("⚠️ Active penalty line: " + value);
                break;
            case "your_booked_components":
                printInfo("📋 Booked components updated");
                showBookedComponents();
                break;
            case "your_handled_component":
                printInfo("🔧 Handled component changed");
                showHandledComponent();
                break;
            case "your_cosmic_credits":
                printInfo("💰 Your cosmic credits: " + value);
                break;
            case "players":
                List<String> players = (List<String>) value;
                Map<String, Map<String, Object>> otherS = (Map<String, Map<String, Object>>)localModel.get("other_ship_boards");
                otherS.keySet().removeIf(player -> !players.contains(player));
                printInfo("👥 Players in game: " + value);
                break;
            default:
                printWarning("Unknown model key updated: " + key);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🛠️ UTILITY HELPER METHODS
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 👥 Get display name for inhabitant type
     */
    private String getInhabitantDisplayName(String inhabitant) {
        switch (inhabitant) {
            case "NORMAL": return "👤 Human";
            case "PURPLE_ALIEN": return "👽 Purple Alien";
            case "BROWN_ALIEN": return "🟤 Brown Alien";
            default: return "❓ " + inhabitant;
        }
    }

    /**
     * 🧭 Get display name for ship side/direction
     */
    private String getSideDisplayName(String side) {
        switch (side) {
            case "NORTH": return "⬆️ North";
            case "SOUTH": return "⬇️ South";
            case "EAST": return "➡️ East";
            case "WEST": return "⬅️ West";
            default: return "❓ " + side;
        }
    }

    /**
     * 💎 Get display name for resource type
     */
    private String getResourceDisplayName(String resource) {
        switch (resource) {
            case "YELLOW": return "🟡 Yellow";
            case "GREEN": return "🟢 Green";
            case "BLUE": return "🔵 Blue";
            case "RED": return "🔴 Red";
            default: return "❓ " + resource;
        }
    }

    /**
     * 👽 Get display name for alien type
     */
    private String getAlienDisplayName(String alien) {
        switch (alien) {
            case "PURPLE": return "👽 Purple";
            case "BROWN": return "🟤 Brown";
            default: return "❓ " + alien;
        }
    }

    /**
     * 🎮 Set lobby mode with enhanced feedback
     */
    public void setLobbyMode(boolean lobbyMode) {
        this.inLobby = lobbyMode;
        String status = lobbyMode ? "ENABLED" : "DISABLED";
        String icon = lobbyMode ? ICON_GALAXY : ICON_GAME;
        printInfo("🔧 GameCLI: Lobby mode " + status + " " + icon);
    }
}