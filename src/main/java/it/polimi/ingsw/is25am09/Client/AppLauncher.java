package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.Client.ConnectionFactory.ConnectionFactory;
import it.polimi.ingsw.is25am09.Client.ConnectionFactory.RmiConnectionFactory;
import it.polimi.ingsw.is25am09.Client.ConnectionFactory.SocketConnectionFactory;
import javafx.application.Application;
import javafx.stage.Stage;

public class AppLauncher extends Application {
    private static ConnectionFactory connectionFactory;
    private static String[] appArgs;

    @Override
    public void start(Stage primaryStage) {
        // Create the GUI
        GameGUI gameGUI = new GameGUI();

        // Setup the GUI first (this is safe since we're in the JavaFX thread)
        gameGUI.start(primaryStage);

        // Then establish connection using the factory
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

        // Default to socket, but can be changed based on command line args
        String connectionType = "socket";
        String host = "localhost";
        int port = 5002;

        // Parse arguments for connection type and details
        if (args.length > 0) {
            connectionType = args[0];
            if (args.length > 2) {
                host = args[1];
                port = Integer.parseInt(args[2]);
            }
        }

        // Create the appropriate connection factory
        if ("socket".equalsIgnoreCase(connectionType)) {
            connectionFactory = new SocketConnectionFactory(host, port);
        } else if ("rmi".equalsIgnoreCase(connectionType)) {
            connectionFactory = new RmiConnectionFactory(host, port);
        }

        // Launch the JavaFX application
        launch(args);
    }
}