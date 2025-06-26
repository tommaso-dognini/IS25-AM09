package it.polimi.ingsw.is25am09.Client.TUI;

import it.polimi.ingsw.is25am09.Client.CommandProcessor;
import it.polimi.ingsw.is25am09.Client.ConnectionFactory.ConnectionFactory;
import it.polimi.ingsw.is25am09.Client.GUI.View.GameStatePane;
import it.polimi.ingsw.is25am09.Client.TUI.View.Components.TUIShipBoardView;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;
import it.polimi.ingsw.is25am09.Client.TUI.View.TUIGameStatePane;
import it.polimi.ingsw.is25am09.Client.TUI.View.TUIMainGamePane;
import it.polimi.ingsw.is25am09.Client.UI;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;
import javafx.application.Platform;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * The type Game tui.
 */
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
    private String pendingShipErrorMessage = null;

    private String connectionId; // ID for the connection, if needed

    private GlobalInputHandler globalInputHandler;

    private Thread inputThread;

    private boolean registrationPending = false;
    private boolean registrationSuccess = false;
    private final Object registrationLock = new Object();

    // Message queue for notifications
    private final Queue<String> messageQueue = new LinkedList<>();
    private final Queue<String> messageColors = new LinkedList<>();

    /**
     * Instantiates a new Game tui.
     *
     * @param globalInputHandler the global input handler
     */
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
        this.statusPanel = new TUIStatusPanel(this);
        this.globalInputHandler = globalInputHandler;
        this.mainGamePane = new TUIMainGamePane(this, this.globalInputHandler);

        this.connectionId = null;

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
        localModel.put("fire_power", 0);
        localModel.put("planets_map", new HashMap<>());
        localModel.put("resources", new HashMap<>());
        localModel.put("meteor_list", new HashMap<>());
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

    private void showLobbyInterface() {
        if (lobbyInterface != null) {
            lobbyInterface.cleanup();
            lobbyInterface = null;
        }

        // MODIFICA: passa il GlobalInputHandler invece di this.inputHandler
        lobbyInterface = new TUILobbyInterface(messageSender, globalInputHandler, this);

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
        int maxLength = 20; // o il numero di caratteri che preferisci
        if (tempPlayerName.length() > maxLength) {
            tempPlayerName = tempPlayerName.substring(0, maxLength);
        }
        GameMessage addPlayerMessage = commandProcessor.createAddPlayerMessage(tempPlayerName, this.gameId);

        try {
            if (messageSender != null) {
                synchronized (registrationLock) {
                    registrationPending = true;
                    registrationSuccess = false;
                }

                messageSender.execute(addPlayerMessage);
                showWaitingForRegistration();
            } else {
                TUIDialogHelper.showErrorDialog("Connection Error", "No connection to server");
                System.exit(1);
            }
        } catch (Exception e) {
            TUIDialogHelper.showErrorDialog("Login Error", "Error during login: " + e.getMessage());
            showLoginDialog();
        }
    }

    private void showWaitingForRegistration() {
        System.out.println(TUIColors.BRIGHT_CYAN + "⚡ Connecting to space station..." + TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_YELLOW + "Please wait while your registration is processed..." + TUIColors.RESET);

        // Aspetta in un thread separato
        new Thread(() -> {
            boolean confirmed = false;
            for (int i = 0; i < 10 && !confirmed; i++) { // Max 5 secondi
                synchronized (registrationLock) {
                    confirmed = registrationSuccess || !registrationPending;
                }

                if (confirmed)
                {
                    inLobby = false;
                    break;
                }

                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }

            synchronized (registrationLock) {
                if (registrationSuccess) {
                                        playerName.set(tempPlayerName);
                    commandProcessor.setPlayerName(tempPlayerName);
                    startMainGameLoop();
                } else {
                    // Errore o timeout - torna al login
                    tempPlayerName = null;
                    System.out.println(TUIColors.RED + "Server unreachable or name already used, retry." + TUIColors.RESET);
                    showLoginDialog();
                }
            }
        }).start();
    }

    private void startMainGameLoop() {
        running.set(true);
        playerName.set(tempPlayerName);
        commandProcessor.setPlayerName(tempPlayerName);

        renderScreen();

        // Start input thread
        inputThread = new Thread(this::inputLoop);
        inputThread.setDaemon(true);
        inputThread.setName("TUI-Input");
        inputThread.start();
    }

    private void inputLoop() {
        while (running.get()) {
            try {
                String input = globalInputHandler.getInput();
                if (input != null && !input.trim().isEmpty()) {
                    handleUserInput(input.trim());
                    renderScreen();
                }
                Thread.sleep(50);
            } catch (Exception e) {
                System.err.println("Input error: " + e.getMessage());
            }
        }
    }

    /**
     * Render screen.
     */
    public void renderScreen() {
        TUIUtils.clearScreen();

        int terminalWidth = 80;
        int terminalHeight = 24;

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
        int gameAreaHeight = terminalHeight - statusPanelText.split("\n").length - 6; // More space for commands
        String gamePaneText = mainGamePane.renderCurrentPane(terminalWidth, gameAreaHeight);
        System.out.println(gamePaneText);

                System.out.println();
        System.out.println(TUIColors.BOX_HORIZONTAL.repeat(terminalWidth));
        System.out.println(renderGlobalCommands(terminalWidth));
        System.out.println(TUIColors.BOX_HORIZONTAL.repeat(terminalWidth));

        // Input prompt
        System.out.println();
        System.out.print(TUIColors.COSMIC_CYAN + "Command> " + TUIColors.RESET);
        System.out.flush();
        TUIUtils.showCursor();
    }

    private void handleUserInput(String input) {
        if (inLobby && lobbyInterface != null) {
            return;
        }

        if (input.isEmpty()) {
            return;
        }

        // Global commands
        if (input.equalsIgnoreCase("quit") || input.equalsIgnoreCase("exit")) {
//            if (messageSender != null) {
//                GameMessage quitMessage = commandProcessor.createQuitGameMessage(tempPlayerName);
//                try {
//                    messageSender.execute(quitMessage);
//                } catch (Exception ex) {
//                    System.err.println("Error sending quit message: " + ex.getMessage());
//                }
//            }
            shutdown();
            return;
        }

        if (input.equalsIgnoreCase("help")) {
            showMessage("Global commands: quit, help, ship [player], refresh", TUIColors.BRIGHT_YELLOW);
            return;
        }

        if (input.toLowerCase().startsWith("ship ")) {
            if (currentState.equals("WAITING")){
                showMessage("Not available in waiting state", TUIColors.BRIGHT_YELLOW);
                return;
            }
            String[] parts = input.split("\\s+", 2);
            if (parts.length == 2) {
                String targetPlayer = parts[1].trim();
                showOtherPlayerShip(targetPlayer);
                return;
            }
        }

        if (input.equalsIgnoreCase("ship")) {
            if (currentState.equals("WAITING")){
                showMessage("Not available in waiting state", TUIColors.BRIGHT_YELLOW);
                return;
            }
            showOtherPlayerShip(this.tempPlayerName);
            return;
        }

        if (input.equalsIgnoreCase("refresh")) {
            return;
        }
        // Delegate to current pane
        mainGamePane.handleInput(input);
    }

    /**
     * Show other player ship.
     *
     * @param targetPlayerName the target player name
     */
    public void showOtherPlayerShip(String targetPlayerName) {
        // Find the correct player name (case-insensitive)
        Map<String, Object> localModel = getLocalModel();
        Object otherShipBoardsObj = localModel.get("other_ship_boards");

        if (targetPlayerName.equals(tempPlayerName))
        {
            TUIShipBoardView otherShipView = new TUIShipBoardView(this, tempPlayerName);
            TUIUtils.clearScreen();
            otherShipView.updateView();
            otherShipView.display();
            return;
        }

        if (!(otherShipBoardsObj instanceof Map)) {
            showMessage("❌ No other player ships available", TUIColors.BRIGHT_RED);
            return;
        }

        Map<String, Map<String, Object>> otherShipBoards = (Map<String, Map<String, Object>>) otherShipBoardsObj;
        String actualPlayerName = null;

        // Find matching player name (case-insensitive)
        for (String playerName : otherShipBoards.keySet()) {
            if (playerName.equalsIgnoreCase(targetPlayerName)) {
                actualPlayerName = playerName;
                break;
            }
        }

        if (actualPlayerName == null) {
            showMessage("❌ Player '" + targetPlayerName + "' not found", TUIColors.BRIGHT_RED);
            showAvailablePlayerShips(otherShipBoards);
            return;
        }

        Map<String, Object> shipBoardData = otherShipBoards.get(actualPlayerName);
        if (shipBoardData == null || shipBoardData.isEmpty()) {
            showMessage("❌ " + actualPlayerName + "'s ship data not available", TUIColors.BRIGHT_RED);
            return;
        }

        // Create and display the other player's ship view
        TUIShipBoardView otherShipView = new TUIShipBoardView(this, actualPlayerName);

        TUIUtils.clearScreen();
        otherShipView.updateView();
        otherShipView.display();
    }

    private void showAvailablePlayerShips(Map<String, Map<String, Object>> otherShipBoards) {
        if (otherShipBoards.isEmpty()) {
            showMessage("No other player ships available", TUIColors.BRIGHT_YELLOW);
            return;
        }

        StringBuilder availableShips = new StringBuilder();
        availableShips.append("Available ships: ");
        boolean first = true;

        for (String playerName : otherShipBoards.keySet()) {
            Map<String, Object> shipData = otherShipBoards.get(playerName);
            if (shipData != null && !shipData.isEmpty()) {
                if (!first) availableShips.append(", ");
                availableShips.append("'ship ").append(playerName.toLowerCase()).append("'");
                first = false;
            }
        }

        showMessage(availableShips.toString(), TUIColors.BRIGHT_CYAN);
    }

    /**
     * Process command.
     *
     * @param action the action
     * @param params the params
     */
    public void processCommand(String action, Object... params) {
        GameMessage message = commandProcessor.createMessage(action, playerName.get(), params);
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

        try {
            this.messageSender.execute(message);
        } catch (Exception e) {
            showMessage("Communication error: " + e.getMessage(), TUIColors.BRIGHT_RED);
        }
    }

    /**
     * Show message.
     *
     * @param message the message
     * @param color   the color
     */
    public void showMessage(String message, String color) {
        messageQueue.offer(message);
        messageColors.offer(color);
    }

    /**
     * Show ship board.
     */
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

//        if (messageSender != null) {
//            try {
//                GameMessage quitMessage = commandProcessor.createQuitGameMessage(playerName.get());
//                messageSender.execute(quitMessage);
//            } catch (Exception e) {
//                System.err.println("Error sending quit message: " + e.getMessage());
//            }
//        }

        if (updateListener != null) {
            updateListener.shutdown();
        }

        if (connectionFactory != null) {
            connectionFactory.closeConnection();
        }

        if (globalInputHandler != null) {
            globalInputHandler.shutdown();
        }

        TUIUtils.showCursor();
        TUIUtils.clearScreen();

        System.out.println(TUIColors.STELLAR_YELLOW + TUIColors.BOLD +
                "Thanks for playing Galaxy Trucker!" + TUIColors.RESET);


        System.exit(0);
        renderScreen();
    }

    /**
     * Show update.
     *
     * @param update the update
     */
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

    /**
     * Sets connection id.
     *
     * @param connectionId the connection id
     */
    public void setConnectionId(String connectionId) {
        this.connectionId = connectionId;
    }

    /**
     * Gets connection id.
     *
     * @return the connection id
     */
    public String getConnectionId() {
        return connectionId;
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

    /**
     * Gets player name.
     *
     * @return the player name
     */
    public String getPlayerName() {
        return playerName.get() != null ? playerName.get() : tempPlayerName;
    }

    /**
     * Gets update listener.
     *
     * @return the update listener
     */
    public ServerUpdateListener getUpdateListener() {
        return updateListener;
    }

    /**
     * Sets update queue.
     *
     * @param updateQueue the update queue
     */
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
        renderScreen();
    }

    private void waitForUserInput() {
        try {
            globalInputHandler.getInput();
        } catch (Exception e) {
            // Continua comunque
        }
    }

    private String getFieldEmoji(String field) {
        String lower = field.toLowerCase();
        if (lower.contains("name")) return "🏷️";
        if (lower.contains("day")) return "📅";
        if (lower.contains("cosmic") || lower.contains("credits")) return "💰";
        if (lower.contains("crew") || lower.contains("price")) return "👥";
        if (lower.contains("war")) return "⚔️";
        if (lower.contains("penalty")) return "💥";
        if (lower.contains("shots")) return "🎯";
        if (lower.contains("meteor")) return "☄️";
        if (lower.contains("fire")) return "🔫";
        return "🔹";
    }

    private void displayCard(CardData card, int cardNumber, int width) {
        // Card header
        String header = "🃏 CARD " + cardNumber;
        System.out.println(TUIColors.BRIGHT_CYAN + TUIColors.DOUBLE_VERTICAL + " " +
                TUIColors.BRIGHT_YELLOW + TUIColors.BOLD + header + TUIColors.RESET +
                " ".repeat(width - 4 - header.length()) +
                TUIColors.BRIGHT_CYAN + TUIColors.DOUBLE_VERTICAL + TUIColors.RESET);

        // Card fields
        for (java.util.Map.Entry<String, String> entry : card.getFields().entrySet()) {
            String field = entry.getKey();
            String value = entry.getValue();
            String emoji = getFieldEmoji(field);

            String line = "   " + emoji + " " + TUIColors.BRIGHT_WHITE + field + ": " +
                    TUIColors.STELLAR_YELLOW + value + TUIColors.RESET;

            // Remove ANSI codes for length calculation
            String cleanLine = line.replaceAll("\\033\\[[0-9;]*m", "");
            int padding = width - 4 - cleanLine.length();

            System.out.println(TUIColors.BRIGHT_CYAN + TUIColors.DOUBLE_VERTICAL + " " +
                    line + " ".repeat(Math.max(0, padding)) +
                    TUIColors.BRIGHT_CYAN + TUIColors.DOUBLE_VERTICAL + TUIColors.RESET);
        }
    }


    private void displayCardPile(String pileNumber, java.util.List<CardData> cards) {
        int width = 80;

        // Header
        System.out.println(TUIColors.STELLAR_YELLOW + TUIColors.BOLD +
                TUIUtils.centerText("📚 CARD PILE " + pileNumber + " CONTENTS 📚", width) +
                TUIColors.RESET);
        System.out.println();

        // Frame top
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIColors.DOUBLE_TOP_LEFT + TUIColors.DOUBLE_HORIZONTAL.repeat(width - 2) + TUIColors.DOUBLE_TOP_RIGHT +
                TUIColors.RESET);

        // Cards
        for (int i = 0; i < cards.size(); i++) {
            CardData card = cards.get(i);
            displayCard(card, i + 1, width);

            // Separator between cards (except after last)
            if (i < cards.size() - 1) {
                System.out.println(TUIColors.BRIGHT_CYAN +
                        TUIColors.DOUBLE_VERTICAL + " " +
                        TUIColors.BOX_HORIZONTAL.repeat(width - 4) +
                        " " + TUIColors.DOUBLE_VERTICAL +
                        TUIColors.RESET);
            }
        }

        // Frame bottom
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIColors.DOUBLE_BOTTOM_LEFT + TUIColors.DOUBLE_HORIZONTAL.repeat(width - 2) + TUIColors.DOUBLE_BOTTOM_RIGHT +
                TUIColors.RESET);

        System.out.println();
    }

    private String cleanCardText(String cardText) {
        // Rimuovi i separatori "-------------------"
        cardText = cardText.replaceAll("-{10,}", " ");

        // Rimuovi "Card X:" all'inizio
        cardText = cardText.replaceAll("Card\\s+\\d+:\\s*", "");

        // Rimuovi URLs delle immagini
        cardText = cardText.replaceAll("imageUrl:\\s*[^\\s]+", "");

        // Rimuovi spazi multipli
        cardText = cardText.replaceAll("\\s+", " ").trim();

        return cardText;
    }


    private CardData parseCard(String cardText) {
        CardData card = new CardData();

        // Prima pulisci il testo dai separatori
        cardText = cleanCardText(cardText);

        // Lista dei campi multi-parola conosciuti (ordinati dal più lungo al più corto)
        String[] multiWordFields = {
                "Day to use",
                "War zone lines",
                "Penalty lines",
                "Price in crew",
                "Planets map",
                "Cosmic credits",
                "Fire power",
                "Engine power",
                "Penalty points",
                "Crew to remove",
                "Crew needed"
        };

        // Prima cerca i campi multi-parola
        for (String field : multiWordFields) {
            String pattern = field + ":\\s*([^:]*?)(?=\\s+(?:" + String.join("|", multiWordFields) + "|\\w+):|$)";
            java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher m = p.matcher(cardText);

            if (m.find()) {
                String value = m.group(1).trim();
                // Pulisci il valore da eventuali residui
                value = value.replaceAll("-+", "").trim();
                if (!value.isEmpty()) {
                    card.addField(field, value);
                }
                // Rimuovi il campo trovato dal testo per evitare sovrapposizioni
                cardText = cardText.replaceFirst(java.util.regex.Pattern.quote(m.group(0)), "");
            }
        }

        // Poi cerca i campi singoli rimanenti
        java.util.regex.Pattern singlePattern = java.util.regex.Pattern.compile("(\\w+):\\s*([^:]*?)(?=\\s+\\w+:|$)");
        java.util.regex.Matcher singleMatcher = singlePattern.matcher(cardText);

        while (singleMatcher.find()) {
            String field = singleMatcher.group(1).trim();
            String value = singleMatcher.group(2).trim();

            // Salta campi che non vogliamo
            if (field.equalsIgnoreCase("Type") ||
                    field.equalsIgnoreCase("imageUrl") ||
                    field.equalsIgnoreCase("Card") ||
                    value.contains("/images/cards/") ||
                    value.contains("---")) {
                continue;
            }

            // Pulisci il valore da eventuali residui
            value = value.replaceAll("-+", "").trim();
            if (!value.isEmpty()) {
                card.addField(field, value);
            }
        }

        return card.hasFields() ? card : null;
    }


    private java.util.List<CardData> parseCards(String message) {
        java.util.List<CardData> cards = new java.util.ArrayList<>();

        // Trova tutte le posizioni di "Name:"
        java.util.List<Integer> namePositions = new java.util.ArrayList<>();
        int searchFrom = 0;
        while (true) {
            int pos = message.indexOf("Name:", searchFrom);
            if (pos == -1) break;
            namePositions.add(pos);
            searchFrom = pos + 1;
        }

        // Estrai ogni carta
        for (int i = 0; i < namePositions.size(); i++) {
            int start = namePositions.get(i);
            int end = (i + 1 < namePositions.size()) ? namePositions.get(i + 1) : message.length();

            String cardText = message.substring(start, end);
            CardData card = parseCard(cardText);
            if (card != null) {
                cards.add(card);
            }
        }

        return cards;
    }

    private String extractPileNumber(String message) {
        if (message.contains("Pile ") && message.contains(" contains:")) {
            int start = message.indexOf("Pile ") + 5;
            int end = message.indexOf(" contains:", start);
            if (end > start) {
                return message.substring(start, end);
            }
        }
        return "Unknown";
    }

    private void showCardPileDisplay(String confirmMessage) {
        try {
            // Parse delle carte
            java.util.List<CardData> cards = parseCards(confirmMessage);
            String pileNumber = extractPileNumber(confirmMessage);

            // Mostra display
            TUIUtils.clearScreen();
            displayCardPile(pileNumber, cards);
            waitForUserInput();
            renderScreen();

        } catch (Exception e) {
            // Fallback: mostra messaggio pulito
            String clean = confirmMessage.replaceAll("imageUrl: [^\\s]+", "");
            showMessage("📚 Pile contents: " + clean, TUIColors.BRIGHT_CYAN);
        }
    }

    public void handleGameUpdate(GameUpdateMessage update) {
        String originalDescription = update.getDescription();
        String cleanedDescription = cleanErrorMessage(originalDescription);

        if(cleanedDescription.contains("SHUTDOWN") ||
                cleanedDescription.contains("shutting down")){
            this.shutdown();
        }

        if (originalDescription != null &&
                originalDescription.contains("Pile") &&
                originalDescription.contains("contains:")) {
            showCardPileDisplay(originalDescription);
            return; // Non processare come normale notifica
        }

        if (inLobby && lobbyInterface != null &&
                !"PLAYER_JOIN".equals(update.getMessageType()) &&
                !"PLAYER_RECONNECTED".equals(update.getMessageType()) &&
                !"REGISTRATION_ERROR".equals(update.getMessageType())) {
            lobbyInterface.handleLobbyResponse(cleanedDescription);
            return;
        }

                if ("PLAYER_RECONNECTED".equals(update.getMessageType())) {
            Map<String, Object> modelUpdates = update.getModelUpdates();

            // Controlla se la riconnessione riguarda questo player
            if (cleanedDescription != null) {
                String nameToCheck = tempPlayerName != null ? tempPlayerName : playerName.get();

                if (nameToCheck != null && cleanedDescription.contains(nameToCheck + " has reconnected")) {
                    synchronized (registrationLock) {
                        registrationSuccess = true;
                        registrationPending = false;
                        registrationLock.notify();
                    }
                }
            }

            // Aggiorna model per tutti
            if (modelUpdates != null) {
                for (Map.Entry<String, Object> entry : modelUpdates.entrySet()) {
                    updateLocalModel(entry.getKey(), entry.getValue());
                }
            }

            // Mostra notifica
            if (!inLobby) {
                showMessage("🔄 " + cleanedDescription, TUIColors.BRIGHT_GREEN);
            }

            renderScreen();
            return;
        }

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

            // Aggiorna model
            if (modelUpdates != null) {
                for (Map.Entry<String, Object> entry : modelUpdates.entrySet()) {
                    updateLocalModel(entry.getKey(), entry.getValue());
                }
            }

            // Mostra notifica
            if (!inLobby) {
                showMessage(update.getMessageType() + ": " + cleanedDescription, TUIColors.BRIGHT_GREEN);
            }

            renderScreen();
            return;
        }

                if ("REGISTRATION_ERROR".equals(update.getMessageType()) ||
                (cleanedDescription != null && cleanedDescription.contains("Player name already exists"))) {
            synchronized (registrationLock) {
                registrationSuccess = false;
                registrationPending = false;
                registrationLock.notify();
            }

            if (!inLobby) {
                showMessage("❌ Registration failed: " + cleanedDescription, TUIColors.BRIGHT_RED);
            }
            return;
        }

        if ("ASSEMBLING_BOARD_UPDATE".equals(update.getMessageType()) ||
                "SHIP_BOARD_INIT".equals(update.getMessageType()) ||
                "UPDATE_POSITIONS".equals(update.getMessageType()) ||
                "POSITIONS_UPDATED".equals(update.getMessageType()) ||
                "OTHER_PLAYER_UPDATED_SHIPBOARD".equals(update.getMessageType()) ||
                "SHIP_BOARD_UPDATE".equals(update.getMessageType())) {
            Map<String, Object> modelUpdates = update.getModelUpdates();
            for (Map.Entry<String, Object> entry : modelUpdates.entrySet()) {
                updateLocalModel(entry.getKey(), entry.getValue());
            }

            if (mainGamePane != null) {
                TUIGameStatePane currentPane = mainGamePane.getCurrentPane();
                currentPane.updateAllPopupViews();
            }
            return;
        }

        if ("CONFIRM".equals(update.getMessageType()) &&
                cleanedDescription != null &&
                cleanedDescription.contains("wrong components")) {

            pendingShipErrorMessage = cleanedDescription;

            final String errorMsg = cleanedDescription;
            Platform.runLater(() -> {
                if (mainGamePane != null) {
                    TUIGameStatePane currentPane = mainGamePane.getCurrentPane();
                    currentPane.processShipErrorMessage(errorMsg);
                }
            });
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
            showMessage(update.getMessageType() + ": " + cleanedDescription, TUIColors.BRIGHT_GREEN);
        }

        renderScreen();
    }

    private void updateLocalModel(String key, Object value) {
        if ("other_ship_boards".equals(key)) {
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

        // Notify current pane of updates
        TUIGameStatePane currentPane = mainGamePane.getCurrentPane();
        if (currentPane != null) {
            currentPane.handleModelUpdate(key, value);
        }
    }

    /**
     * Gets local model.
     *
     * @return the local model
     */
// Getters
    public Map<String, Object> getLocalModel() {
        return Collections.unmodifiableMap(localModel);
    }

    /**
     * Gets current state.
     *
     * @return the current state
     */
    public String getCurrentState() {
        return currentState.get();
    }

    /**
     * Gets current player.
     *
     * @return the current player
     */
    public String getCurrentPlayer() {
        return currentPlayer.get();
    }

    /**
     * Gets current card.
     *
     * @return the current card
     */
    public String getCurrentCard() {
        return currentCard.get();
    }

    /**
     * Gets internal state.
     *
     * @return the internal state
     */
    public int getInternalState() {
        return internalState.get();
    }

    /**
     * Is current player boolean.
     *
     * @return the boolean
     */
    public boolean isCurrentPlayer() {
        String nameToCheck = playerName.get() != null ? playerName.get() : tempPlayerName;
        return nameToCheck != null && nameToCheck.equals(currentPlayer.get());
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
     * Gets current card image.
     *
     * @return the current card image
     */
    public String getCurrentCardImage() {
        return currentCardImage.get();
    }

    /**
     * Test set internal state.
     *
     * @param i the
     */
    public void testSetInternalState(int i) {
        this.internalState.set(i);
    }

    /**
     * Sets connection factory.
     *
     * @param factory the factory
     */
    public void setConnectionFactory(ConnectionFactory factory) {
        this.connectionFactory = factory;
    }

    private String renderGlobalCommands(int width) {
        StringBuilder commands = new StringBuilder();

        // Title
        commands.append(TUIColors.BRIGHT_YELLOW).append(TUIColors.BOLD)
                .append("GLOBAL COMMANDS:").append(TUIColors.RESET).append(" ");

        // Commands list
        List<String> globalCommands = new ArrayList<>();
        globalCommands.add(TUIColors.BRIGHT_RED + "'quit'" + TUIColors.RESET + " - Exit game");
        globalCommands.add(TUIColors.BRIGHT_GREEN + "'help'" + TUIColors.RESET + " - Show help");
        globalCommands.add(TUIColors.BRIGHT_CYAN + "'ship'" + TUIColors.RESET + " - Your spacecraft");

        // Add other players' ships if available
        Map<String, Object> localModel = getLocalModel();
        Object otherShipBoardsObj = localModel.get("other_ship_boards");
        if (otherShipBoardsObj instanceof Map) {
            Map<String, Map<String, Object>> otherShipBoards = (Map<String, Map<String, Object>>) otherShipBoardsObj;
            globalCommands.add(TUIColors.BRIGHT_PURPLE + "'ship <player>'" + TUIColors.RESET + " - Other ships: " + this.localModel.get("players"));
        }

        globalCommands.add(TUIColors.BRIGHT_BLUE + "'refresh'" + TUIColors.RESET + " - Refresh screen");

        // Join commands in a single line or wrap if too long
        String commandsText = String.join(" | ", globalCommands);
        if (commandsText.length() > width - 20) {
            // Wrap to multiple lines if too long
            commands.append("\n");
            for (int i = 0; i < globalCommands.size(); i++) {
                if (i % 2 == 0 && i > 0) commands.append("\n");
                commands.append(globalCommands.get(i));
                if (i < globalCommands.size() - 1 && i % 2 == 0) commands.append(" | ");
            }
        } else {
            commands.append(commandsText);
        }

        return commands.toString();
    }

    private static class CardData {
        private final java.util.LinkedHashMap<String, String> fields = new java.util.LinkedHashMap<>();

        /**
         * Add field.
         *
         * @param field the field
         * @param value the value
         */
        public void addField(String field, String value) {
            fields.put(field, value);
        }

        /**
         * Gets fields.
         *
         * @return the fields
         */
        public java.util.Map<String, String> getFields() {
            return fields;
        }

        /**
         * Has fields boolean.
         *
         * @return the boolean
         */
        public boolean hasFields() {
            return !fields.isEmpty();
        }
    }

}