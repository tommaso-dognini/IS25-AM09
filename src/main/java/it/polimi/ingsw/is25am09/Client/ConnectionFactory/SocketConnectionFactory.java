package it.polimi.ingsw.is25am09.Client.ConnectionFactory;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Socket.Client.SocketServerHandler;
import javafx.application.Platform;

import java.io.*;
import java.net.Socket;

public class SocketConnectionFactory implements ConnectionFactory {
    private final String host;
    private final int port;

    public SocketConnectionFactory(String host, int port) {
        this.host = host;
        this.port = port;
    }

    @Override
    public void createConnection(GameGUI gameGUI) {
        // Create connection in a background thread to not block JavaFX
        new Thread(() -> {
            try {
                Socket socket = new Socket(host, port);

                BufferedReader input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                BufferedWriter output = new BufferedWriter(
                        new OutputStreamWriter(socket.getOutputStream()));

                SocketServerHandler serverHandler = new SocketServerHandler(output);

                // Setup message listener
                setupMessageListener(input, gameGUI);

                // Initialize the game GUI with the server handler
                Platform.runLater(() -> gameGUI.initialize(serverHandler));

            } catch (IOException e) {
                Platform.runLater(() ->
                        gameGUI.reportError("Failed to connect to server: " + e.getMessage()));
            }
        }).start();
    }

    private void setupMessageListener(BufferedReader input, GameGUI gameGUI) {
        new Thread(() -> {
            try {
                String line;
                while ((line = input.readLine()) != null) {
                    final String message = line;
                    switch (message) {
                        case "update" -> {
                            String update = input.readLine()
                                    .replaceAll("\\n\\r|\\n|\\r|\\r\\n", "");
                            final String finalUpdate = update;
                            Platform.runLater(() -> gameGUI.showUpdate(finalUpdate));
                        }
                        case "error" -> {
                            String error = input.readLine();
                            final String finalError = error;
                            Platform.runLater(() -> gameGUI.reportError(finalError));
                        }
                        default -> System.err.println("[INVALID MESSAGE]: " + message);
                    }
                }
            } catch (IOException e) {
                Platform.runLater(() ->
                        gameGUI.reportError("Lost connection to server: " + e.getMessage()));
            }
        }).start();
    }
}