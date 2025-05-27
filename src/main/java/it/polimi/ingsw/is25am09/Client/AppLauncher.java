package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.Client.ConnectionFactory.ConnectionFactory;
import it.polimi.ingsw.is25am09.Client.ConnectionFactory.RmiConnectionFactory;
import it.polimi.ingsw.is25am09.Client.ConnectionFactory.SocketConnectionFactory;
import it.polimi.ingsw.is25am09.Client.View.Color;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.util.Scanner;
import java.util.concurrent.CompletableFuture;

/**
 * 🚀 Galaxy Trucker Application Launcher
 * Enhanced launcher with modern CLI interface for connection and UI selection
 */
public class AppLauncher extends Application {

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🛠️  CORE COMPONENTS & CONFIGURATION
    // ═══════════════════════════════════════════════════════════════════════════════

    private static ConnectionFactory connectionFactory;
    private static String[] appArgs;
    private static String selectedGameId;

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🎨  VISUAL CONSTANTS FOR MODERN CLI
    // ═══════════════════════════════════════════════════════════════════════════════

    private static final String BORDER_THICK = "═══════════════════════════════════════════════════════════════════════════════";
    private static final String BORDER_THIN = "───────────────────────────────────────────────────────────────────────────────";

    // Icons and symbols
    private static final String ICON_ROCKET = "🚀";
    private static final String ICON_GALAXY = "🌌";
    private static final String ICON_SUCCESS = "✅";
    private static final String ICON_ERROR = "❌";
    private static final String ICON_INFO = "ℹ️";
    private static final String ICON_LOADING = "⏳";
    private static final String ICON_NETWORK = "🔗";
    private static final String ICON_COMPUTER = "💻";
    private static final String ICON_TERMINAL = "🖥️";
    private static final String ICON_GUI = "🖼️";
    private static final String ICON_CONFIG = "⚙️";
    private static final String ICON_BROADCAST = "📡";
    private static final String ICON_CONNECTION = "🔌";

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🎮  JAVAFX APPLICATION LIFECYCLE
    // ═══════════════════════════════════════════════════════════════════════════════

    @Override
    public void start(Stage primaryStage) {
        GameGUI gameGUI = new GameGUI();

        // IMPORTANTE: Non impostare gameId se è null
        if (selectedGameId != null) {
            gameGUI.setGameId(selectedGameId);
        }

        // FIX: Passa connectionFactory PRIMA di chiamare start()
        if (connectionFactory != null) {
            gameGUI.setConnectionFactory(connectionFactory);
        }

        gameGUI.start(primaryStage);

        // MODIFICA: Gestisci la connessione basata su lobby mode
        if (selectedGameId != null && connectionFactory != null) {
            // Se abbiamo già un gameId, connettiti normalmente
            connectionFactory.createConnection(gameGUI);
        } else if (selectedGameId == null && connectionFactory != null) {
            // FIX: In modalità lobby, crea la connessione per far partire initialize()
            printDebug("Lobby mode - creating connection for lobby");
            connectionFactory.createConnection(gameGUI);
        }
    }

    @Override
    public void stop() {
        if (connectionFactory != null) {
            connectionFactory.closeConnection();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🌟  MAIN LAUNCHER ENTRY POINT
    // ═══════════════════════════════════════════════════════════════════════════════

    public static void main(String[] args) {
        appArgs = args;
        String host = "";
        int port = 5002;

        Scanner sc = new Scanner(System.in);

        // Display enhanced welcome screen
        displayWelcomeBanner();

        // Connection type selection
        String connectionType = selectConnectionType(sc);
        port = configureConnection(connectionType, host, port);

        // User interface selection
        String uiChoice = selectUserInterface(sc);

        // CRITICAL FIX: DO NOT close the scanner! This closes System.in and breaks LobbyInterface
        // sc.close(); // ❌ This line was causing the "No line found" exception

        // Launch appropriate interface
        launchInterface(uiChoice, args);
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🎨  WELCOME & DISPLAY METHODS
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 🌌 Display enhanced welcome banner
     */
    private static void displayWelcomeBanner() {
        System.out.println();
        System.out.println(Color.CYAN + "╔════════════════════════════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.CYAN + "║                                    🌌 GALAXY TRUCKER LAUNCHER 🌌                                      ║" + Color.RESET);
        System.out.println(Color.CYAN + "╠════════════════════════════════════════════════════════════════════════════════════════════════════════╣" + Color.RESET);
        System.out.println(Color.CYAN + "║                                                                                                        ║" + Color.RESET);
        System.out.println(Color.CYAN + "║     ██╗      █████╗ ██╗   ██╗███╗   ██╗ ██████╗██╗  ██╗███████╗██████╗                                ║" + Color.RESET);
        System.out.println(Color.CYAN + "║     ██║     ██╔══██╗██║   ██║████╗  ██║██╔════╝██║  ██║██╔════╝██╔══██╗                               ║" + Color.RESET);
        System.out.println(Color.CYAN + "║     ██║     ███████║██║   ██║██╔██╗ ██║██║     ███████║█████╗  ██████╔╝                               ║" + Color.RESET);
        System.out.println(Color.CYAN + "║     ██║     ██╔══██║██║   ██║██║╚██╗██║██║     ██╔══██║██╔══╝  ██╔══██╗                               ║" + Color.RESET);
        System.out.println(Color.CYAN + "║     ███████╗██║  ██║╚██████╔╝██║ ╚████║╚██████╗██║  ██║███████╗██║  ██║                               ║" + Color.RESET);
        System.out.println(Color.CYAN + "║     ╚══════╝╚═╝  ╚═╝ ╚═════╝ ╚═╝  ╚═══╝ ╚═════╝╚═╝  ╚═╝╚══════╝╚═╝  ╚═╝                               ║" + Color.RESET);
        System.out.println(Color.CYAN + "║                                                                                                        ║" + Color.RESET);
        System.out.println(Color.CYAN + "║                      " + ICON_ROCKET + " Initialize your galactic adventure " + ICON_ROCKET + "                      ║" + Color.RESET);
        System.out.println(Color.CYAN + "║                                                                                                        ║" + Color.RESET);
        System.out.println(Color.CYAN + "╚════════════════════════════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);
        System.out.println();
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🔗  CONNECTION CONFIGURATION SYSTEM
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 🔗 Select connection type with enhanced interface
     */
    private static String selectConnectionType(Scanner sc) {
        System.out.println(Color.BLUE + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.BLUE + "║ " + ICON_NETWORK + " NETWORK CONFIGURATION                                                ║" + Color.RESET);
        System.out.println(Color.BLUE + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        System.out.println();
        System.out.println(Color.YELLOW + "┌─ " + ICON_CONNECTION + " CONNECTION PROTOCOLS " + "─".repeat(56) + "┐" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "  🔌 Socket (TCP/IP) - Default recommended protocol") + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "  📡 RMI (Remote Method Invocation) - Advanced protocol") + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "└" + "─".repeat(78) + "┘" + Color.RESET);

        System.out.println();
        System.out.print(Color.CYAN + ICON_CONFIG + " Select protocol [Socket/RMI] (default: Socket): " + Color.RESET);

        String connectionChoice = sc.nextLine().trim();

        if ("rmi".equalsIgnoreCase(connectionChoice)) {
            printSuccess("RMI protocol selected - Advanced remote communication enabled");
            return "rmi";
        } else {
            printSuccess("Socket protocol selected - Standard TCP/IP communication enabled");
            return "socket";
        }
    }

    /**
     * ⚙️ Configure connection based on selected type
     */
    private static int configureConnection(String connectionType, String host, int port) {
        switch (connectionType) {
            case "socket" -> {
                connectionFactory = new SocketConnectionFactory(host, port);
                System.out.println();
                System.out.println(Color.GREEN + "┌─ " + ICON_SUCCESS + " SOCKET CONNECTION CONFIGURED " + "─".repeat(46) + "┐" + Color.RESET);
                System.out.println(Color.GREEN + "│ " + Color.RESET + String.format("%-76s",
                        "🔌 Protocol: TCP/IP Socket") + Color.GREEN + " │" + Color.RESET);
                System.out.println(Color.GREEN + "│ " + Color.RESET + String.format("%-76s",
                        "🌐 Target: " + host + ":" + port) + Color.GREEN + " │" + Color.RESET);
                System.out.println(Color.GREEN + "│ " + Color.RESET + String.format("%-76s",
                        "📊 Status: Ready for galactic communication") + Color.GREEN + " │" + Color.RESET);
                System.out.println(Color.GREEN + "└" + "─".repeat(78) + "┘" + Color.RESET);
                return port;
            }
            case "rmi" -> {
                port = 1099;
                connectionFactory = new RmiConnectionFactory(host, port);
                System.out.println();
                System.out.println(Color.GREEN + "┌─ " + ICON_SUCCESS + " RMI CONNECTION CONFIGURED " + "─".repeat(49) + "┐" + Color.RESET);
                System.out.println(Color.GREEN + "│ " + Color.RESET + String.format("%-76s",
                        "📡 Protocol: Remote Method Invocation") + Color.GREEN + " │" + Color.RESET);
                System.out.println(Color.GREEN + "│ " + Color.RESET + String.format("%-76s",
                        "🌐 Registry: " + host + ":" + port) + Color.GREEN + " │" + Color.RESET);
                System.out.println(Color.GREEN + "│ " + Color.RESET + String.format("%-76s",
                        "📊 Status: Advanced communication protocol active") + Color.GREEN + " │" + Color.RESET);
                System.out.println(Color.GREEN + "└" + "─".repeat(78) + "┘" + Color.RESET);
                return port;
            }
            default -> {
                printError("Unknown connection type: " + connectionType + ". Using Socket as fallback.");
                connectionFactory = new SocketConnectionFactory(host, 5002);
                return 5002;
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 💻  USER INTERFACE SELECTION SYSTEM
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 💻 Select user interface with enhanced presentation
     */
    private static String selectUserInterface(Scanner sc) {
        System.out.println();
        System.out.println(Color.MAGENTA + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.MAGENTA + "║ " + ICON_COMPUTER + " USER INTERFACE SELECTION                                             ║" + Color.RESET);
        System.out.println(Color.MAGENTA + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        System.out.println();
        System.out.println(Color.YELLOW + "┌─ " + ICON_TERMINAL + " INTERFACE OPTIONS " + "─".repeat(59) + "┐" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "  🖼️  GUI - Graphical User Interface (default)") + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "       ✨ Modern visual interface with full graphics") + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "") + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "  🖥️  TUI - Terminal User Interface") + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "│ " + Color.RESET + String.format("%-76s",
                "       ⚡ Enhanced command-line interface for power users") + Color.YELLOW + " │" + Color.RESET);
        System.out.println(Color.YELLOW + "└" + "─".repeat(78) + "┘" + Color.RESET);

        System.out.println();
        System.out.print(Color.CYAN + ICON_ROCKET + " Select interface [GUI/TUI] (default: GUI): " + Color.RESET);

        return sc.nextLine().trim();
    }

    /**
     * 🚀 Launch the appropriate interface
     */
    private static void launchInterface(String uiChoice, String[] args) {
        if ("TUI".equalsIgnoreCase(uiChoice)) {
            displayTUILaunch();
            startCLIWithLobby();
        } else {
            displayGUILaunch();
            startGUIWithLobby(args);
        }
    }

    /**
     * 🖥️ Display TUI launch confirmation
     */
    private static void displayTUILaunch() {
        System.out.println();
        System.out.println(Color.GREEN + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.GREEN + "║ " + ICON_SUCCESS + " TERMINAL INTERFACE INITIALIZATION                                    ║" + Color.RESET);
        System.out.println(Color.GREEN + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        System.out.println();
        System.out.println(Color.CYAN + "┌─ " + ICON_LOADING + " SYSTEM STARTUP " + "─".repeat(62) + "┐" + Color.RESET);
        System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                "🖥️  Loading Terminal User Interface...") + Color.CYAN + " │" + Color.RESET);
        System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                "🔗 Establishing connection to mission control...") + Color.CYAN + " │" + Color.RESET);
        System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                "📡 Initializing lobby interface...") + Color.CYAN + " │" + Color.RESET);
        System.out.println(Color.CYAN + "└" + "─".repeat(78) + "┘" + Color.RESET);
        System.out.println();
    }

    /**
     * 🖼️ Display GUI launch confirmation
     */
    private static void displayGUILaunch() {
        System.out.println();
        System.out.println(Color.GREEN + "╔══════════════════════════════════════════════════════════════════════════════════╗" + Color.RESET);
        System.out.println(Color.GREEN + "║ " + ICON_SUCCESS + " GRAPHICAL INTERFACE INITIALIZATION                                   ║" + Color.RESET);
        System.out.println(Color.GREEN + "╚══════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        System.out.println();
        System.out.println(Color.CYAN + "┌─ " + ICON_LOADING + " SYSTEM STARTUP " + "─".repeat(62) + "┐" + Color.RESET);
        System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                "🖼️  Initializing GUI interface...") + Color.CYAN + " │" + Color.RESET);
        System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                "🌌 The lobby will appear after GUI initialization...") + Color.CYAN + " │" + Color.RESET);
        System.out.println(Color.CYAN + "│ " + Color.RESET + String.format("%-76s",
                "✨ Preparing visual galactic experience...") + Color.CYAN + " │" + Color.RESET);
        System.out.println(Color.CYAN + "└" + "─".repeat(78) + "┘" + Color.RESET);
        System.out.println();
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🎯  INTERFACE LAUNCHING METHODS
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * 🖥️ Start CLI with enhanced lobby interface
     */
    private static void startCLIWithLobby() {
        // Create GameCLI exactly like GameGUI approach
        GameCLI gameCLI = new GameCLI();
        // Don't set gameId - keep inLobby = true

        printDebug("Creating GameCLI: SUCCESS");
        printDebug("ConnectionFactory type: " + connectionFactory.getClass().getSimpleName());

        try {
            printDebug("About to call createConnection()...");

            // Use the same connection approach as GUI
            connectionFactory.createConnection(gameCLI);

            printDebug("createConnection() call completed");

        } catch (Exception e) {
            printError("Exception in startCLIWithLobby: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 🖼️ Start GUI with enhanced setup
     */
    private static void startGUIWithLobby(String[] args) {
        selectedGameId = null;

        // Avvia JavaFX direttamente - la lobby sarà gestita in GameGUI.start()
        launch(args);
    }

    // ═══════════════════════════════════════════════════════════════════════════════
    // 🎨  OUTPUT FORMATTING METHODS
    // ═══════════════════════════════════════════════════════════════════════════════

    /**
     * ✅ Print success message
     */
    private static void printSuccess(String message) {
        System.out.println(Color.GREEN + ICON_SUCCESS + " " + message + Color.RESET);
    }

    /**
     * ❌ Print error message
     */
    private static void printError(String message) {
        System.out.println(Color.RED + ICON_ERROR + " " + message + Color.RESET);
    }

    /**
     * ℹ️ Print info message
     */
    private static void printInfo(String message) {
        System.out.println(Color.CYAN + ICON_INFO + " " + message + Color.RESET);
    }

    /**
     * 🔧 Print debug message
     */
    private static void printDebug(String message) {
        System.out.println(Color.YELLOW + "[DEBUG] " + message + Color.RESET);
    }
}