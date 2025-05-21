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
        String host = "localhost";
        int port = 5002;

        System.out.println("Choose connection type: Socket or RMI?");
        Scanner sc = new Scanner(System.in);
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
                System.out.println("Using Socket connection to " + host + ":" + port);
            }
            case "rmi" -> {
                connectionFactory = new RmiConnectionFactory(host, port);
                System.out.println("Using RMI connection to " + host);
            }
            default -> {
                System.err.println("Unknown connection type: " + connectionType + ". Using Socket as default.");
                connectionFactory = new SocketConnectionFactory(host, port);
            }
        }

        System.out.println("Choose user interface: TUI or GUI?");
        String uiChoice = sc.nextLine().trim();

        if ("TUI".equalsIgnoreCase(uiChoice)) {
            startCLIWithLobby();
        } else {
            startGUIWithLobby(args);
        }
    }

    private static void startCLIWithLobby() {
        GameCLI gameCLI = new GameCLI();

        connectionFactory.createConnection(gameCLI);

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        LobbyInterface lobby = new LobbyInterface(connectionFactory.createMessageSender());
        selectedGameId = lobby.runLobby();

        gameCLI.setGameId(selectedGameId);
        gameCLI.run();
    }

    private static void startGUIWithLobby(String[] args) {
        selectedGameId = null;

        System.out.println("Starting GUI with lobby interface...");
        System.out.println("The lobby will appear after GUI initialization...");

        // Avvia JavaFX direttamente - la lobby sarà gestita in GameGUI.start()
        launch(args);
    }
}
