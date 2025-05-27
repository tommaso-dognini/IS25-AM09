package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;
import it.polimi.ingsw.is25am09.Client.View.Color;

import java.util.Scanner;
import java.util.concurrent.CompletableFuture;

/**
 * 🚀 Enhanced CLI Lobby Interface for Galaxy Trucker
 * Modern, user-friendly lobby management system
 * This is NOT a UI implementation, just a helper for GameCLI
 */
public class CLILobbyInterface {

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🛠️  CORE COMPONENTS & CONFIGURATION
    // ═══════════════════════════════════════════════════════════════════════════════

    private final VirtualServer server;
    private final Scanner scanner;
    private String selectedGameId;
    private boolean waitingForResponse = false;
    private long responseTimeout = 5000; // 5 seconds timeout
    private String pendingAction = null;
    private CompletableFuture<String> resultFuture;

    // 🔧 CRITICAL FIX: Add thread control
    private Thread inputThread;
    private volatile boolean shouldStop = false;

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
    private static final String ICON_MENU = "📋";
    private static final String ICON_SEARCH = "🔍";
    private static final String ICON_CREATE = "⚡";
    private static final String ICON_JOIN = "🎯";
    private static final String ICON_QUIT = "🚪";
    private static final String ICON_BROADCAST = "📡";
    private static final String ICON_MISSION = "🎯";
    private static final String ICON_CREW = "👥";
    private static final String ICON_STATUS = "📊";

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🏗️  CONSTRUCTOR & INITIALIZATION
    // ═══════════════════════════════════════════════════════════════════════════════

    public CLILobbyInterface(VirtualServer server) {
        this.server = server;
        this.scanner = new Scanner(System.in);
        this.selectedGameId = null;
        this.resultFuture = new CompletableFuture<>();
    }

    /**
     * 🚀 Start the lobby interface and return future for game selection
     */
    public CompletableFuture<String> showLobby() {
        startLobby();
        return resultFuture;
    }

    /**
     * 🌌 Initialize the lobby with enhanced welcome display
     */
    private void startLobby() {
        displayWelcomeBanner();

        // Start the input handling in a separate thread
        inputThread = new Thread(this::handleInput);
        inputThread.setDaemon(true);
        inputThread.start();
    }

    /**
     * 🎨 Display enhanced welcome banner
     */
    private void displayWelcomeBanner() {
        System.out.println();
        System.out.println(Color.CYAN + "╔════════════════════════════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.CYAN + "║                                    🌌 MISSION CONTROL CENTER 🌌                                       ║" + Color.RESET);
        System.out.println(Color.CYAN + "╠════════════════════════════════════════════════════════════════════════════════════════════════════════╣" + Color.RESET);
        System.out.println(Color.CYAN + "║                                                                                                        ║" + Color.RESET);
        System.out.println(Color.CYAN + "║    ███╗   ███╗██╗███████╗███████╗██╗ ██████╗ ███╗   ██╗     ██████╗ ██████╗ ███╗   ██╗████████╗██████╗ ║" + Color.RESET);
        System.out.println(Color.CYAN + "║    ████╗ ████║██║██╔════╝██╔════╝██║██╔═══██╗████╗  ██║    ██╔════╝██╔═══██╗████╗  ██║╚══██╔══╝██╔══██╗║" + Color.RESET);
        System.out.println(Color.CYAN + "║    ██╔████╔██║██║███████╗███████╗██║██║   ██║██╔██╗ ██║    ██║     ██║   ██║██╔██╗ ██║   ██║   ██████╔╝║" + Color.RESET);
        System.out.println(Color.CYAN + "║    ██║╚██╔╝██║██║╚════██║╚════██║██║██║   ██║██║╚██╗██║    ██║     ██║   ██║██║╚██╗██║   ██║   ██╔══██╗║" + Color.RESET);
        System.out.println(Color.CYAN + "║    ██║ ╚═╝ ██║██║███████║███████║██║╚██████╔╝██║ ╚████║    ╚██████╗╚██████╔╝██║ ╚████║   ██║   ██║  ██║║" + Color.RESET);
        System.out.println(Color.CYAN + "║    ╚═╝     ╚═╝╚═╝╚══════╝╚══════╝╚═╝ ╚═════╝ ╚═╝  ╚═══╝     ╚═════╝ ╚═════╝ ╚═╝  ╚═══╝   ╚═╝   ╚═╝  ╚═╝║" + Color.RESET);
        System.out.println(Color.CYAN + "║                                                                                                        ║" + Color.RESET);
        System.out.println(Color.CYAN + "║                        " + ICON_ROCKET + " Welcome to Galaxy Trucker Mission Control " + ICON_ROCKET + "                        ║" + Color.RESET);
        System.out.println(Color.CYAN + "║                                                                                                        ║" + Color.RESET);
        System.out.println(Color.CYAN + "╚════════════════════════════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);
        System.out.println();
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🎮  INPUT HANDLING SYSTEM
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 🔄 Main input handling loop
     */
    private void handleInput() {
        while (!resultFuture.isDone() && !shouldStop) {
            if (!waitingForResponse) {
                showLobbyMenu();

                try {
                    if (!scanner.hasNextLine()) {
                        printError("Input stream not available. Exiting...");
                        resultFuture.complete(null);
                        return;
                    }

                    String choice = scanner.nextLine().trim();

                    // 🔧 Check if we should stop before processing
                    if (shouldStop) {
                        break;
                    }

                    printInfo("Input received: '" + choice + "'");

                    if (!choice.isEmpty()) {
                        processChoice(choice);
                    }
                } catch (Exception e) {
                    printError("Error reading input: " + e.getMessage());
                    resultFuture.complete(null);
                    return;
                }
            } else {
                if (!waitForResponse()) {
                    printWarning("Response timeout. Returning to menu...");
                    waitingForResponse = false;
                    pendingAction = null;
                }
            }
        }
    }

    /**
     * 📋 Display enhanced lobby menu
     */
    private void showLobbyMenu() {
        System.out.println();
        System.out.println(Color.GREEN + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.GREEN + "║ " + ICON_MENU + " MISSION CONTROL OPERATIONS                                              ║" + Color.RESET);
        System.out.println(Color.GREEN + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        System.out.println();
        System.out.println(Color.YELLOW + "┌─ " + ICON_GALAXY + " AVAILABLE OPERATIONS " + "─".repeat(58) + "┐" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "  1. " + ICON_SEARCH + " Scan for Active Missions") + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "  2. " + ICON_CREATE + " Launch New Mission") + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "  3. " + ICON_JOIN + " Join Existing Mission") + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "  4. " + ICON_QUIT + " Exit Mission Control") + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "└" + "─".repeat(78) + "┘" + Color.RESET);

        System.out.println();
        System.out.print(Color.CYAN + ICON_ROCKET + " Command > " + Color.RESET);
    }

    /**
     * ⚡ Process user choice with enhanced feedback
     */
    private void processChoice(String choice) {
        pendingAction = null;

        switch (choice.toLowerCase()) {
            case "1":
            case "list":
            case "scan":
                pendingAction = "list";
                listGames();
                break;
            case "2":
            case "create":
            case "launch":
                pendingAction = "create";
                createGame();
                break;
            case "3":
            case "join":
                pendingAction = "join";
                joinGame();
                break;
            case "4":
            case "quit":
            case "exit":
                displayFarewell();
                System.exit(0);
                break;
            default:
                printError("Invalid command '" + choice + "'. Please enter 1, 2, 3, or 4.");
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🎯  LOBBY OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 🔍 Scan for available games
     */
    private void listGames() {
        try {
            GameMessage message = new GameMessage("listGames", null);
            server.execute(message);
            waitingForResponse = true;
            printLoading("Scanning galactic networks for active missions");
        } catch (Exception e) {
            printError("Error scanning for games: " + e.getMessage());
            waitingForResponse = false;
            pendingAction = null;
        }
    }

    /**
     * ⚡ Create a new game mission
     */
    private void createGame() {
        System.out.println();
        System.out.println(Color.MAGENTA + "┌─ " + ICON_CREATE + " MISSION CREATION PROTOCOL " + "─".repeat(50) + "┐" + Color.RESET);
        System.out.println(Color.MAGENTA + "│ " + Color.RESET + String.format("%-76s",
                "🌟 Preparing to launch a new galactic mission...") + Color.MAGENTA + " │" + Color.RESET);
        System.out.println(Color.MAGENTA + "└" + "─".repeat(78) + "┘" + Color.RESET);

        System.out.print(Color.YELLOW + ICON_SHIP + " Enter mission designation: " + Color.RESET);
        String gameName = scanner.nextLine().trim();

        if (gameName.isEmpty()) {
            printError("Mission designation cannot be empty.");
            pendingAction = null;
            return;
        }

        try {
            GameMessage message = new GameMessage("createGame", gameName);
            server.execute(message);
            waitingForResponse = true;
            printLoading("Launching mission '" + gameName + "'");
        } catch (Exception e) {
            printError("Error launching mission: " + e.getMessage());
            waitingForResponse = false;
            pendingAction = null;
        }
    }

    /**
     * 🎯 Join an existing game mission
     */
    private void joinGame() {
        System.out.println();
        System.out.println(Color.BLUE + "┌─ " + ICON_JOIN + " MISSION BOARDING PROTOCOL " + "─".repeat(49) + "┐" + Color.RESET);
        System.out.println(Color.BLUE + "│ " + Color.RESET + String.format("%-76s",
                "🛸 Preparing to board an existing mission...") + Color.BLUE + " │" + Color.RESET);
        System.out.println(Color.BLUE + "└" + "─".repeat(78) + "┘" + Color.RESET);

        System.out.print(Color.YELLOW + ICON_MISSION + " Enter mission name to board: " + Color.RESET);
        String gameName = scanner.nextLine().trim();

        if (gameName.isEmpty()) {
            printError("Mission name cannot be empty.");
            pendingAction = null;
            return;
        }

        try {
            GameMessage message = new GameMessage("joinGame", gameName);
            server.execute(message);
            waitingForResponse = true;
            printLoading("Boarding mission '" + gameName + "'");
        } catch (Exception e) {
            printError("Error boarding mission: " + e.getMessage());
            waitingForResponse = false;
            pendingAction = null;
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🔄  RESPONSE HANDLING SYSTEM
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * ⏳ Wait for server response with visual feedback
     */
    private boolean waitForResponse() {
        long startTime = System.currentTimeMillis();
        long waitTime = 0;
        int dotCount = 0;

        while (waitingForResponse && waitTime < responseTimeout) {
            try {
                Thread.sleep(500);
                waitTime = System.currentTimeMillis() - startTime;

                System.out.print(".");
                dotCount++;

                if (dotCount % 10 == 0) {
                    System.out.println();
                    printInfo("Still waiting for mission control response...");
                    System.out.print(Color.CYAN + "⏳ Processing" + Color.RESET);
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }

        if (waitTime >= responseTimeout) {
            waitingForResponse = false;
            System.out.println();
            return false;
        }

        return true;
    }

    /**
     * 📡 Handle responses from mission control
     */
    public void handleLobbyResponse(String message) {
        waitingForResponse = false;
        System.out.println();

        if (message.toLowerCase().contains("shutting down")) {
            printError("Mission Control is shutting down. Evacuating...");
            System.exit(0);
        }

        printInfo("Response received for operation: " + pendingAction);

        if (message.startsWith("GAMES_LIST:")) {
            String gamesList = message.substring("GAMES_LIST:".length());
            displayGamesList(gamesList);
        } else if (message.startsWith("GAME_CREATED:")) {
            String gameId = message.substring("GAME_CREATED:".length());
            displayGameCreated(gameId);
        } else if (message.startsWith("JOINED_GAME:")) {
            String gameId = message.substring("JOINED_GAME:".length());
            displayGameJoined(gameId);

            // 🔧 CRITICAL FIX: Stop the input thread immediately
            shouldStop = true;
            if (inputThread != null && inputThread.isAlive()) {
                inputThread.interrupt();
            }

            // Complete the future to exit the lobby
            resultFuture.complete(gameId);
            return;
        } else {
            System.out.println();
            System.out.println(Color.BLUE + "╔─ " + ICON_BROADCAST + " MISSION CONTROL TRANSMISSION " + "─".repeat(44) + "╗" + Color.RESET);
            System.out.println(Color.BLUE + "║ " + Color.RESET + String.format("%-76s", message) + Color.BLUE + " ║" + Color.RESET);
            System.out.println(Color.BLUE + "╚" + "─".repeat(78) + "╝" + Color.RESET);
        }

        pendingAction = null;
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 📊  DISPLAY RESPONSE METHODS
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 📡 Display available games list
     */
    private void displayGamesList(String gamesList) {
        System.out.println();
        System.out.println(Color.GREEN + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.GREEN + "║ " + ICON_BROADCAST + " GALACTIC NETWORK SCAN RESULTS                                       ║" + Color.RESET);
        System.out.println(Color.GREEN + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);
        System.out.println();
        System.out.println(formatGamesListCLI(gamesList));
    }

    /**
     * ✅ Display game creation success
     */
    private void displayGameCreated(String gameId) {
        System.out.println();
        System.out.println(Color.GREEN + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.GREEN + "║ " + ICON_SUCCESS + " MISSION LAUNCH SUCCESSFUL                                             ║" + Color.RESET);
        System.out.println(Color.GREEN + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        System.out.println();
        System.out.println(Color.YELLOW + "┌─ " + ICON_ROCKET + " MISSION STATUS " + "─".repeat(63) + "┐" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                ICON_SUCCESS + " Mission '" + gameId + "' successfully launched!") + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                ICON_BROADCAST + " Broadcasting mission details to all space stations...") + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                ICON_INFO + " Other commanders can now join your mission!") + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "└" + "─".repeat(78) + "┘" + Color.RESET);
    }

    /**
     * 🎉 Display game join success
     */
    private void displayGameJoined(String gameId) {
        System.out.println();
        System.out.println(Color.MAGENTA + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.MAGENTA + "║ " + ICON_SUCCESS + " MISSION BOARDING SUCCESSFUL                                          ║" + Color.RESET);
        System.out.println(Color.MAGENTA + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        System.out.println();
        System.out.println(Color.CYAN + "┌─ " + ICON_SHIP + " BOARDING CONFIRMATION " + "─".repeat(55) + "┐" + Color.RESET);
        System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                "🎉 Successfully boarded mission '" + gameId + "'!") + Color.CYAN + " │" + Color.RESET);
        System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                ICON_ROCKET + " Initializing ship systems...") + Color.CYAN + " │" + Color.RESET);
        System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                ICON_GALAXY + " Preparing for galactic adventure!") + Color.CYAN + " │" + Color.RESET);
        System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                "🔄 Transferring control to mission interface...") + Color.CYAN + " │" + Color.RESET);
        System.out.println(Color.CYAN + "└" + "─".repeat(78) + "┘" + Color.RESET);

        // Add departure countdown
        try {
            for (int i = 3; i > 0; i--) {
                System.out.print(Color.YELLOW + "\r" + ICON_LOADING + " Departing in " + i + "..." + Color.RESET);
                Thread.sleep(1000);
            }
            System.out.println(Color.GREEN + "\r" + ICON_ROCKET + " Departure initiated! Welcome aboard, Commander!" + Color.RESET);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🎨  FORMATTING & UTILITY METHODS
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 📋 Format games list with enhanced styling
     */
    private String formatGamesListCLI(String gamesList) {
        StringBuilder formatted = new StringBuilder();

        String cleanList = gamesList.trim();
        if (cleanList.startsWith("Available Games:")) {
            cleanList = cleanList.substring("Available Games:".length()).trim();
        }

        if (cleanList.contains("No active games") || cleanList.trim().isEmpty()) {
            formatted.append(Color.YELLOW + "┌─ " + ICON_INFO + " SCAN RESULTS " + "─".repeat(64) + "┐" + Color.RESET + "\n");
            formatted.append(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                    ICON_GALAXY + " No active missions detected in the galaxy.") + Color.YELLOW + " │" + Color.RESET + "\n");
            formatted.append(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                    "💡 Launch a new mission to begin your space adventure!") + Color.YELLOW + " │" + Color.RESET + "\n");
            formatted.append(Color.YELLOW + "└" + "─".repeat(78) + "┘" + Color.RESET);
            return formatted.toString();
        }

        String[] games = cleanList.split("- ");
        boolean hasGames = false;

        for (String game : games) {
            game = game.trim();
            if (game.isEmpty()) continue;

            int bracketStart = game.indexOf(" [");
            if (bracketStart > 0) {
                hasGames = true;
                String gameName = game.substring(0, bracketStart).trim();
                String details = game.substring(bracketStart + 2);

                String playersInfo = extractDetail(details, "Players:");
                String status = extractDetail(details, "Status:");
                String joinable = extractDetail(details, "Joinable:");

                String statusIcon = getStatusIconCLI(status);
                String joinableIcon = "Yes".equals(joinable) ?
                        Color.GREEN + "[✓ AVAILABLE]" + Color.RESET :
                        Color.RED + "[✗ OCCUPIED]" + Color.RESET;

                formatted.append(Color.CYAN + "┌─ " + ICON_MISSION + " MISSION DETECTED " + "─".repeat(59) + "┐" + Color.RESET + "\n");
                formatted.append(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                        ICON_ROCKET + " Mission: " + Color.YELLOW + gameName.toUpperCase() + Color.RESET) + Color.CYAN + " │" + Color.RESET + "\n");
                formatted.append(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                        ICON_STATUS + " Status: " + statusIcon + " " + status.toUpperCase()) + Color.CYAN + " │" + Color.RESET + "\n");
                formatted.append(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                        ICON_CREW + " Crew: " + playersInfo + "  " + joinableIcon) + Color.CYAN + " │" + Color.RESET + "\n");
                formatted.append(Color.CYAN + "└" + "─".repeat(78) + "┘" + Color.RESET + "\n");
                formatted.append("\n");
            }
        }

        if (!hasGames) {
            formatted.append(Color.RED + "┌─ " + ICON_ERROR + " SCAN ERROR " + "─".repeat(66) + "┐" + Color.RESET + "\n");
            formatted.append(Color.RED + "│ " + Color.RESET + String.format("%-76s",
                    "❓ Unable to parse mission data from galactic network.") + Color.RED + " │" + Color.RESET + "\n");
            formatted.append(Color.RED + "│ " + Color.RESET + String.format("%-76s",
                    "💡 Try launching a new mission to begin your adventure!") + Color.RED + " │" + Color.RESET + "\n");
            formatted.append(Color.RED + "└" + "─".repeat(78) + "┘" + Color.RESET);
        }

        return formatted.toString();
    }

    /**
     * 🔍 Extract detail from game description
     */
    private String extractDetail(String details, String field) {
        int start = details.indexOf(field);
        if (start == -1) return "Unknown";

        start += field.length();
        int end = details.indexOf(",", start);
        if (end == -1) {
            end = details.indexOf("]", start);
        }
        if (end == -1) return "Unknown";

        return details.substring(start, end).trim();
    }

    /**
     * 📊 Get status icon for game state
     */
    private String getStatusIconCLI(String status) {
        switch (status.toUpperCase()) {
            case "WAITING":
                return Color.YELLOW + ICON_LOADING + Color.RESET;
            case "ASSEMBLING":
                return Color.BLUE + "🔧" + Color.RESET;
            case "PLAYING":
            case "TURN":
            case "ACTIVATE":
                return Color.GREEN + ICON_GAME + Color.RESET;
            case "FINISHED":
            case "COMPLETED":
                return Color.MAGENTA + "🏁" + Color.RESET;
            default:
                return Color.RED + "❓" + Color.RESET;
        }
    }

    /**
     * 🌌 Display farewell message
     */
    private void displayFarewell() {
        System.out.println();
        System.out.println(Color.MAGENTA + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.MAGENTA + "║ " + ICON_GALAXY + " MISSION CONTROL DEPARTURE                                             ║" + Color.RESET);
        System.out.println(Color.MAGENTA + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        System.out.println();
        System.out.println(Color.YELLOW + "┌─ " + ICON_ROCKET + " FAREWELL MESSAGE " + "─".repeat(59) + "┐" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                ICON_GALAXY + " Thank you for visiting Mission Control, Commander!") + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                ICON_ROCKET + " May your future galactic adventures be prosperous!") + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "✨ Safe travels through the cosmos, space traveler!") + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "└" + "─".repeat(78) + "┘" + Color.RESET);
        System.out.println();
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🎨  OUTPUT FORMATTING METHODS
    // ═══════════════════════════════════════════════════════════════════════════════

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
     * ⏳ Print loading message
     */
    private void printLoading(String message) {
        System.out.print(Color.CYAN + ICON_LOADING + " " + message + Color.RESET);
    }

    /**
     * 🛑 Stop the lobby interface explicitly
     */
    public void stopLobby() {
        shouldStop = true;
        if (inputThread != null && inputThread.isAlive()) {
            inputThread.interrupt();
        }
        if (!resultFuture.isDone()) {
            resultFuture.complete(null);
        }
    }
}