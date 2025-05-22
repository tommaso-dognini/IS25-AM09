package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.Client.ConnectionFactory.ConnectionFactory;
import it.polimi.ingsw.is25am09.Client.ConnectionFactory.RmiConnectionFactory;
import it.polimi.ingsw.is25am09.Client.ConnectionFactory.SocketConnectionFactory;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.util.Scanner;
import java.util.concurrent.CompletableFuture;

public class AppLauncher extends Application {
    private static ConnectionFactory connectionFactory;
    private static String[] appArgs;
    private static String selectedGameId;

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
            System.out.println("[DEBUG] Lobby mode - creando connessione per lobby");
            connectionFactory.createConnection(gameGUI);
        }
    }

    @Override
    public void stop() {
        if (connectionFactory != null) {
            connectionFactory.closeConnection();
        }
    }

    public static void main(String[] args) {
        appArgs = args;
        String host = "192.168.1.165";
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

        // CRITICAL FIX: DO NOT close the scanner! This closes System.in and breaks LobbyInterface
        // sc.close(); // ❌ This line was causing the "No line found" exception

        if ("TUI".equalsIgnoreCase(uiChoice)) {
            System.out.println("✅ Starting Terminal User Interface...");
            startCLIWithLobby();
        } else {
            System.out.println("✅ Starting Graphical User Interface...");
            startGUIWithLobby(args);
        }
    }

    private static void startCLIWithLobby() {
        System.out.println("🔗 Establishing connection to mission control...");
        System.out.println("📡 Initializing lobby interface...");

        // Create GameCLI exactly like GameGUI approach
        GameCLI gameCLI = new GameCLI();
        // Don't set gameId - keep inLobby = true

        System.out.println("[DEBUG] Creating GameCLI: SUCCESS");
        System.out.println("[DEBUG] ConnectionFactory type: " + connectionFactory.getClass().getSimpleName());

        try {
            System.out.println("[DEBUG] About to call createConnection()...");

            // Use the same connection approach as GUI
            connectionFactory.createConnection(gameCLI);

            System.out.println("[DEBUG] createConnection() call completed");

        } catch (Exception e) {
            System.err.println("[ERROR] Exception in startCLIWithLobby: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void startGUIWithLobby(String[] args) {
        selectedGameId = null;

        System.out.println("🖥️ Initializing GUI interface...");
        System.out.println("🌌 The lobby will appear after GUI initialization...");

        // Avvia JavaFX direttamente - la lobby sarà gestita in GameGUI.start()
        launch(args);
    }
}