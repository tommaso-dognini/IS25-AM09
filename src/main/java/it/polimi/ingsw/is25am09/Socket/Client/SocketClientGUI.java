package it.polimi.ingsw.is25am09.Socket.Client;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.Serializer;

import java.io.*;
import java.net.Socket;

/**
 * Socket client implementation for the GUI version
 */
public class SocketClientGUI {
    final BufferedReader input;
    final SocketServerHandler output;
    final GameGUI gui;
    final Serializer serializer;

    public SocketClientGUI(BufferedReader input, BufferedWriter output, GameGUI gui) {
        this.input = input;
        this.output = new SocketServerHandler(output);
        this.gui = gui;
        this.serializer = new Serializer();
    }

    public void run() {
        new Thread(() -> {
            try {
                runVirtualServer();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).start();
        gui.run(output);
    }

    // Communication from server to client
    private void runVirtualServer() throws IOException {
        String line;
        while ((line = input.readLine()) != null) {
            switch (line) {
                case "update" -> this.showUpdate(input.readLine().replaceAll("\\n\\r|\\n|\\r|\\r\\n", ""));
                case "error" -> this.reportError(input.readLine());
                default -> System.err.println("[INVALID MESSAGE]");
            }
        }
    }

    public void showUpdate(String jsonMessage) {
        try {
            // Pass update to GUI
            gui.showUpdate(jsonMessage);
        } catch (Exception e) {
            System.err.println("Error processing update: " + e.getMessage());
            e.printStackTrace(); // For debugging
        }
    }

    public void reportError(String details) {
        gui.reportError(details);
    }

    public static void main(String[] args) throws IOException {
        // Imposta le proprietà di sistema prima di inizializzare JavaFX
        String host = "localhost";
        int port = 5002;

        if (args.length >= 2) {
            host = args[0];
            port = Integer.parseInt(args[1]);
        }

        // Memorizza l'host e la porta come proprietà di sistema
        System.setProperty("server.host", host);
        System.setProperty("server.port", Integer.toString(port));

        // Avvia l'applicazione JavaFX (questo avvierà GameGUI.start())
        GameGUI.main(args);
    }
}