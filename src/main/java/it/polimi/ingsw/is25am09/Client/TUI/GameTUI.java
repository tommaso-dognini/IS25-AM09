package it.polimi.ingsw.is25am09.Client.TUI;

import it.polimi.ingsw.is25am09.Client.*;
import it.polimi.ingsw.is25am09.Client.ConnectionFactory.ConnectionFactory;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class GameTUI implements UI {
    private final CommandProcessor commandProcessor;
    private final Serializer serializer;
    private final AtomicBoolean running;
    private final AtomicReference<String> playerName;
    private final AtomicReference<String> currentState;
    private final AtomicReference<String> currentPlayer;
    private final AtomicReference<String> currentCard;
    private final AtomicReference<String> currentCardImage;
    private final AtomicReference<Integer> internalState;
    private final Map<String, Object> localModel;
    private final TUIStatusPanel statusPanel;
    private final TUIMainGamePane mainGamePane;

    private VirtualServer messageSender;
    private ServerUpdateListener updateListener;
    private ConnectionFactory connectionFactory;
    private String gameId;
    private TUILobbyInterface lobbyInterface;
    private boolean inLobby = true;
    private String tempPlayerName;

    private GlobalInputHandler globalInputHandler;

    private Thread displayThread;
    private Thread inputThread;

    // Message queue for notifications
    private final Queue<String> messageQueue = new LinkedList<>();
    private final Queue<String> messageColors = new LinkedList<>();

    public GameTUI(GlobalInputHandler globalInputHandler) {
        this.commandProcessor = new CommandProcessor();
        this.serializer = new Serializer();
        this.running = new AtomicBoolean(false);
        this.playerName = new AtomicReference<>("");
        this.currentState = new AtomicReference<>("WAITING");
        this.currentPlayer = new AtomicReference<>("");
        this.currentCard = new AtomicReference<>("");
        this.currentCardImage = new AtomicReference<>("");
        this.internalState = new AtomicReference<>(0);
        this.localModel = new ConcurrentHashMap<>();
        this.statusPanel = new TUIStatusPanel();
        this.mainGamePane = new TUIMainGamePane(this);
        // USA il GlobalInputHandler passato da AppLauncher
        this.globalInputHandler = globalInputHandler;
        this.inLobby = true;
        initLocalModel();
        setupTerminal();
    }

    private void setupTerminal() {
        TUIUtils.clearScreen();
        TUIUtils.hideCursor();

        // Enable UTF-8 and set terminal title
        System.out.print("\033]0;Galaxy Trucker - TUI\007");
        System.out.flush();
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
        localModel.put("best_ship_winner", "");
        localModel.put("score_breakdown", new HashMap<>());
        localModel.put("reward_for_winners", new ArrayList<>());
        localModel.put("reward_for_best_ship", 0);
        localModel.put("reward_for_resources", new HashMap<>());
        localModel.put("game_level", 2);
    }

    @Override
    public void createConnectionWith(ConnectionFactory factory) {
        this.connectionFactory = factory;
        factory.createCLIConnection(this);
    }

    public void initialize(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;

        if (running.get()) {
            return;
        }

        if (inLobby && gameId == null) {
            // Per modalità lobby, usa ServerUpdateListener invece dell'adapter
            this.updateListener = connectionFactory.getUpdateListener();
            this.messageSender = connectionFactory.createMessageSender();

            if (this.messageSender != null) {
                showLobbyInterface();
            } else {
                // Wait for connection establishment
                new Thread(() -> {
                    int attempts = 0;
                    while (attempts < 10 && this.messageSender == null) {
                        try {
                            Thread.sleep(500);
                            this.messageSender = connectionFactory.createMessageSender();
                            attempts++;
                        } catch (Exception e) {
                            System.err.println("Error waiting for connection: " + e.getMessage());
                            break;
                        }
                    }

                    if (this.messageSender != null) {
                        showLobbyInterface();
                    } else {
                        TUIDialogHelper.showErrorDialog("Connection Timeout",
                                "Could not establish connection to server");
                        System.exit(1);
                    }
                }).start();
            }
            return;
        }

        if (gameId != null && connectionFactory != null) {
            this.updateListener = connectionFactory.getUpdateListener();
            this.messageSender = connectionFactory.createMessageSender();
            showLoginDialog();
        }
    }

    private void showLobbyInterface() {
        if (lobbyInterface != null) {
            lobbyInterface.cleanup();
            lobbyInterface = null;
        }

        // MODIFICA: passa il GlobalInputHandler invece di this.inputHandler
        lobbyInterface = new TUILobbyInterface(messageSender, globalInputHandler);

        lobbyInterface.showLobby().thenAccept(selectedGameId -> {
            this.inLobby = false;
            this.gameId = selectedGameId;

            if (selectedGameId != null) {
                showLoginDialog();
            } else {
                System.exit(0);
            }
        });
    }

    private void showLoginDialog() {
        TUILoginDialog loginDialog = new TUILoginDialog(globalInputHandler);
        String name = loginDialog.showAndWait();

        if (name == null) {
            System.exit(0);
            return;
        }

        tempPlayerName = name;
        GameMessage addPlayerMessage = commandProcessor.createAddPlayerMessage(tempPlayerName, this.gameId);

        try {
            if (messageSender != null) {
                messageSender.execute(addPlayerMessage);
                startMainGameLoop();
            } else {
                TUIDialogHelper.showErrorDialog("Connection Error", "No connection to server");
                System.exit(1);
            }
        } catch (Exception e) {
            TUIDialogHelper.showErrorDialog("Login Error", "Error during login: " + e.getMessage());
            showLoginDialog();
        }
    }

    private void startMainGameLoop() {
        running.set(true);
        playerName.set(tempPlayerName);
        commandProcessor.setPlayerName(tempPlayerName);

        // Start display thread
        displayThread = new Thread(this::displayLoop);
        displayThread.setDaemon(true);
        displayThread.setName("TUI-Display");
        displayThread.start();

        // Start input thread
        inputThread = new Thread(this::inputLoop);
        inputThread.setDaemon(true);
        inputThread.setName("TUI-Input");
        inputThread.start();
    }

    private void displayLoop() {
        while (running.get()) {
            try {
                renderScreen();
                Thread.sleep(100); // 10 FPS update rate
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                System.err.println("Display error: " + e.getMessage());
            }
        }
    }

    private void inputLoop() {
        while (running.get()) {
            try {
                // MODIFICA: usa GlobalInputHandler invece di inputHandler
                String input = globalInputHandler.getInput();
                if (input != null && !input.trim().isEmpty()) {
                    handleUserInput(input.trim());
                }
                Thread.sleep(50);
            } catch (Exception e) {
                System.err.println("Input error: " + e.getMessage());
            }
        }
    }

    private void renderScreen() {
        TUIUtils.clearScreen();

        int terminalWidth = 80;  // Standard terminal width
        int terminalHeight = 24; // Standard terminal height

        // Update status panel
        statusPanel.updateStatus(
                currentState.get(),
                currentPlayer.get(),
                currentCard.get(),
                internalState.get(),
                playerName.get(),
                new HashMap<>(localModel)
        );

        // Show any pending messages
        if (!messageQueue.isEmpty()) {
            String message = messageQueue.poll();
            String color = messageColors.poll();
            statusPanel.showNotification(message, color != null ? color : TUIColors.BRIGHT_WHITE);
        }

        // Render status panel
        String statusPanelText = statusPanel.renderStatusPanel(terminalWidth);
        System.out.println(statusPanelText);

        System.out.println(); // Separator

        // Render main game pane
        int gameAreaHeight = terminalHeight - statusPanelText.split("\n").length - 3;
        String gamePaneText = mainGamePane.renderCurrentPane(terminalWidth, gameAreaHeight);
        System.out.println(gamePaneText);

        // Input prompt
        System.out.println();
        System.out.print(TUIColors.COSMIC_CYAN + "Command> " + TUIColors.RESET);
        System.out.flush();
        TUIUtils.showCursor();
    }

    private void handleUserInput(String input) {
        if (inLobby && lobbyInterface != null) {
            // Handle lobby commands separately
            return;
        }

        // Global commands
        if (input.equalsIgnoreCase("quit") || input.equalsIgnoreCase("exit")) {
            shutdown();
            return;
        }

        if (input.equalsIgnoreCase("help")) {
            showMessage("Global commands: quit, help, ship, refresh", TUIColors.BRIGHT_YELLOW);
            return;
        }

        if (input.equalsIgnoreCase("ship")) {
            showShipBoard();
            return;
        }

        if (input.equalsIgnoreCase("refresh")) {
            // Force screen refresh
            return;
        }

        // Delegate to current pane
        mainGamePane.handleInput(input);
    }

    public void processCommand(String action, Object... params) {
        GameMessage message = commandProcessor.createMessage(action, playerName.get(), params);
        if (message != null) {
            processMessage(message);
        }
    }

    public void processMessage(GameMessage message) {
        if (message == null) return;

        try {
            this.messageSender.execute(message);
        } catch (Exception e) {
            showMessage("Communication error: " + e.getMessage(), TUIColors.BRIGHT_RED);
        }
    }

    public void showMessage(String message, String color) {
        messageQueue.offer(message);
        messageColors.offer(color);
    }

    public void showShipBoard() {
        // Create a text representation of the ship board
        StringBuilder shipDisplay = new StringBuilder();

        shipDisplay.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                .append("YOUR SPACECRAFT").append(TUIColors.RESET).append("\n");
        shipDisplay.append(TUIColors.BOX_HORIZONTAL.repeat(40)).append("\n");

        Object shipBoardObj = localModel.get("your_ship_board");
        if (shipBoardObj instanceof Map) {
            Map<String, Object> shipBoard = (Map<String, Object>) shipBoardObj;

            if (shipBoard.isEmpty()) {
                shipDisplay.append("No ship components placed yet\n");
            } else {
                shipDisplay.append("Ship components:\n");
                for (Map.Entry<String, Object> entry : shipBoard.entrySet()) {
                    shipDisplay.append("- ").append(entry.getKey())
                            .append(": ").append(entry.getValue()).append("\n");
                }
            }
        } else {
            shipDisplay.append("Ship board not available\n");
        }

        shipDisplay.append(TUIColors.BOX_HORIZONTAL.repeat(40));

        showMessage(shipDisplay.toString(), TUIColors.BRIGHT_CYAN);
    }

    private void shutdown() {
        running.set(false);

        if (messageSender != null) {
            try {
                GameMessage quitMessage = commandProcessor.createQuitGameMessage(playerName.get());
                messageSender.execute(quitMessage);
            } catch (Exception e) {
                System.err.println("Error sending quit message: " + e.getMessage());
            }
        }

        if (updateListener != null) {
            updateListener.shutdown();
        }

        if (connectionFactory != null) {
            connectionFactory.closeConnection();
        }

        // MODIFICA: shutdown del GlobalInputHandler invece di inputHandler
        if (globalInputHandler != null) {
            globalInputHandler.shutdown();
        }

        TUIUtils.showCursor();
        TUIUtils.clearScreen();

        System.out.println(TUIColors.STELLAR_YELLOW + TUIColors.BOLD +
                "Thanks for playing Galaxy Trucker!" + TUIColors.RESET);

        System.exit(0);
    }

    // UI interface implementations
    public void showUpdate(Object update) {
        if (update instanceof String) {
            String jsonMessage = (String) update;

            try {
                GameMessage baseMessage = serializer.deserializeMessage(jsonMessage);

                if ("stateUpdate".equals(baseMessage.getAction())) {
                    StateUpdateMessage stateUpdate = serializer.deserializeStateUpdateMessage(jsonMessage);
                    handleStateUpdate(stateUpdate);
                } else {
                    GameUpdateMessage gameUpdate = serializer.deserializeGameUpdateMessage(jsonMessage);
                    handleGameUpdate(gameUpdate);
                }
            } catch (Exception e) {
                showMessage("Update error: " + e.getMessage(), TUIColors.BRIGHT_RED);
            }
        }
    }

    @Override
    public void reportError(String details) {
        if ("CONNECTION_TEST".equals(details)) {
            return;
        }

        if (inLobby && lobbyInterface != null) {
            lobbyInterface.handleLobbyResponse(details);
        } else {
            showMessage("Error: " + details, TUIColors.BRIGHT_RED);
        }

        if (details.toLowerCase().contains("shutting down")) {
            shutdown();
        }
    }

    public String getPlayerName() {
        return playerName.get() != null ? playerName.get() : tempPlayerName;
    }

    public ServerUpdateListener getUpdateListener() {
        return updateListener;
    }

    public void setUpdateQueue(ServerUpdateListener updateQueue) {
        this.updateListener = updateQueue;
    }

    @Override
    public void setServer(VirtualServer server) {
        this.messageSender = server;
    }

    @Override
    public void run() {
        // Main run method - called by application framework
    }

    // Event handlers
    public void handleStateUpdate(StateUpdateMessage update) {
        currentState.set(update.getGameState());
        currentPlayer.set(update.getCurrentPlayer());
        currentCard.set(update.getCurrentCard());
        currentCardImage.set(update.getCurrentCardImage());
        internalState.set(update.getInternalState());

        mainGamePane.showState(update.getGameState());
    }

    public void handleGameUpdate(GameUpdateMessage update) {
        if (inLobby && lobbyInterface != null &&
                !"PLAYER_JOIN".equals(update.getMessageType()) &&
                !"REGISTRATION_ERROR".equals(update.getMessageType())) {
            lobbyInterface.handleLobbyResponse(update.getDescription());
            return;
        }

        // Handle player registration
        if ("PLAYER_JOIN".equals(update.getMessageType()) ||
                (update.getDescription() != null && update.getDescription().contains("join the game"))) {

            Map<String, Object> modelUpdates = update.getModelUpdates();
            if (modelUpdates.containsKey("players")) {
                List<String> players = (List<String>) modelUpdates.get("players");
                if (players != null && tempPlayerName != null && players.contains(tempPlayerName)) {
                    playerName.set(tempPlayerName);
                    commandProcessor.setPlayerName(tempPlayerName);
                    inLobby = false;

                    if (!running.get()) {
                        startMainGameLoop();
                    }
                }
            }
        }

        if ("REGISTRATION_ERROR".equals(update.getMessageType())) {
            TUIDialogHelper.showErrorDialog("Registration Error", update.getDescription());
            showLoginDialog();
            return;
        }

        // Update local model
        if (update.getModelUpdates() != null) {
            for (Map.Entry<String, Object> entry : update.getModelUpdates().entrySet()) {
                updateLocalModel(entry.getKey(), entry.getValue());
            }
        }

        // Show notification
        if (!inLobby) {
            showMessage(update.getMessageType() + ": " + update.getDescription(), TUIColors.BRIGHT_GREEN);
        }
    }

    private void updateLocalModel(String key, Object value) {
        if ("other_ship_boards".equals(key)) {
            Map<String, Map<String, Object>> castedValue = (Map<String, Map<String, Object>>) value;
            Map<String, Map<String, Object>> otherShipBoards = (Map<String, Map<String, Object>>) localModel.get("other_ship_boards");
            otherShipBoards.putAll(castedValue);
        } else {
            localModel.put(key, value);
        }

        // Notify current pane of updates
        TUIGameStatePane currentPane = mainGamePane.getCurrentPane();
        if (currentPane != null) {
            currentPane.handleModelUpdate(key, value);
        }
    }

    // Getters
    public Map<String, Object> getLocalModel() {
        return Collections.unmodifiableMap(localModel);
    }

    public String getCurrentState() {
        return currentState.get();
    }

    public String getCurrentPlayer() {
        return currentPlayer.get();
    }

    public String getCurrentCard() {
        return currentCard.get();
    }

    public int getInternalState() {
        return internalState.get();
    }

    public boolean isCurrentPlayer() {
        String nameToCheck = playerName.get() != null ? playerName.get() : tempPlayerName;
        return nameToCheck != null && nameToCheck.equals(currentPlayer.get());
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public String getCurrentCardImage() {
        return currentCardImage.get();
    }

    public void testSetInternalState(int i) {
        this.internalState.set(i);
    }

    public void setConnectionFactory(ConnectionFactory factory) {
        this.connectionFactory = factory;
    }

}