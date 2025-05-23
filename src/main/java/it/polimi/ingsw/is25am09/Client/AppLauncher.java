package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.Client.ConnectionFactory.ConnectionFactory;
import it.polimi.ingsw.is25am09.Client.ConnectionFactory.RmiConnectionFactory;
import it.polimi.ingsw.is25am09.Client.ConnectionFactory.SocketConnectionFactory;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.util.Scanner;
import java.util.concurrent.CompletableFuture;

/**
 * Application launcher that handles both GUI and CLI interfaces.
 * Supports Socket and RMI connection types for client-server communication.
 */
public class AppLauncher extends Application {
    private static ConnectionFactory connectionFactory;
    private static String[] appArgs;
    private static String selectedGameId;

    @Override
    public void start(Stage primaryStage) {
        GameGUI gameGUI = new GameGUI();

        // Only set gameId if it's available
        if (selectedGameId != null) {
            gameGUI.setGameId(selectedGameId);
        }

        // Set connection factory before starting the GUI
        if (connectionFactory != null) {
            gameGUI.setConnectionFactory(connectionFactory);
        }

        gameGUI.start(primaryStage);

        // Handle connection based on lobby mode
        if (selectedGameId != null && connectionFactory != null) {
            // Connect to specific game when gameId is available
            connectionFactory.createConnection(gameGUI);
        } else if (selectedGameId == null && connectionFactory != null) {
            // Create lobby connection to enable initialization
            System.out.println("[DEBUG] Lobby mode - creating connection for lobby");
            connectionFactory.createConnection(gameGUI);
        }
    }

    @Override
    public void stop() {
        if (connectionFactory != null) {
            connectionFactory.closeConnection();
        }
    }

    /**
     * Main entry point for the application.
     * Prompts user for connection type and interface preference.
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        appArgs = args;
        String host = "";
        int port = 5002;

        Scanner sc = new Scanner(System.in);

        System.out.println("🌌 GALAXY TRUCKER LAUNCHER");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        System.out.println("🔗 Choose connection type:");
        System.out.println("   Socket (default) / RMI");
        System.out.print("🚀 > ");

        String connectionChoice = sc.nextLine().trim();
        String connectionType = null;

        if ("rmi".equalsIgnoreCase(connectionChoice)) {
            connectionType = "rmi";
            port = 1099;
        } else {
            connectionType = "socket";
        }

        switch (connectionType) {
            case "socket" -> {
                connectionFactory = new SocketConnectionFactory(host, port);
                System.out.println("✅ Using Socket connection to " + host + ":" + port);
            }
            case "rmi" -> {
                connectionFactory = new RmiConnectionFactory(host, port);
                System.out.println("✅ Using RMI connection to " + host);
            }
            default -> {
                System.err.println("❌ Unknown connection type: " + connectionType + ". Using Socket as default.");
                connectionFactory = new SocketConnectionFactory(host, port);
            }
        }

        System.out.println("\n💻 Choose user interface:");
        System.out.println("   GUI (default) / TUI");
        System.out.print("🚀 > ");

        String uiChoice = sc.nextLine().trim();

        // Keep scanner open to avoid closing System.in
        // which would break subsequent input operations

        if ("TUI".equalsIgnoreCase(uiChoice)) {
            System.out.println("✅ Starting Terminal User Interface...");
            startCLIWithLobby();
        } else {
            System.out.println("✅ Starting Graphical User Interface...");
            startGUIWithLobby(args);
        }
    }

    /**
     * Starts the command-line interface with lobby support.
     */
    private static void startCLIWithLobby() {
        System.out.println("🔗 Establishing connection to mission control...");
        System.out.println("📡 Initializing lobby interface...");

        // Create GameCLI instance similar to GameGUI approach
        GameCLI gameCLI = new GameCLI();
        // Leave gameId unset to maintain lobby mode

        System.out.println("[DEBUG] Creating GameCLI: SUCCESS");
        System.out.println("[DEBUG] ConnectionFactory type: " + connectionFactory.getClass().getSimpleName());

        try {
            System.out.println("[DEBUG] About to call createConnection()...");

            // Establish connection using the same approach as GUI
            connectionFactory.createConnection(gameCLI);

            System.out.println("[DEBUG] createConnection() call completed");

        } catch (Exception e) {
            System.err.println("[ERROR] Exception in startCLIWithLobby: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Starts the graphical user interface with lobby support.
     * 
     * @param args command line arguments to pass to JavaFX
     */
    private static void startGUIWithLobby(String[] args) {
        selectedGameId = null;

        System.out.println("🖥️ Initializing GUI interface...");
        System.out.println("🌌 The lobby will appear after GUI initialization...");

        // Launch JavaFX directly - lobby will be handled in GameGUI.start()
        launch(args);
    }
}
