package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.Client.ConnectionFactory.ConnectionFactory;
import it.polimi.ingsw.is25am09.Client.ConnectionFactory.RmiConnectionFactory;
import it.polimi.ingsw.is25am09.Client.ConnectionFactory.SocketConnectionFactory;
import javafx.application.Application;
import javafx.stage.Stage;

import java.util.Scanner;

public class AppLauncher extends Application {
    private static ConnectionFactory connectionFactory;
    private static String[] appArgs;

    @Override
    public void start(Stage primaryStage) {
        // Create and start GUI
        GameGUI gameGUI = new GameGUI();
        gameGUI.start(primaryStage);

        // Establish connection using the factory for GUI
        if (connectionFactory != null) {
            connectionFactory.createConnection(gameGUI);
        }
    }

    @Override
    public void stop() {
        // Clean up resources when the application is closing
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
            port = 1099; // RMI default port
        } else {
            connectionType = "socket";
        }

        // Create the appropriate connection factory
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

        // Choose UI type
        System.out.println("Choose user interface: TUI or GUI?");
        String uiChoice = sc.nextLine().trim();

        if ("TUI".equalsIgnoreCase(uiChoice)) {
            // Start CLI directly without JavaFX
            GameCLI gameCLI = new GameCLI();
            connectionFactory.createConnection(gameCLI);
        } else {
            // Launch JavaFX application for GUI
            System.out.println("Starting GUI...");
            launch(args);
        }
    }
}