package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Client;

import it.polimi.ingsw.is25am09.Client.GameCLI;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Server.SocketClientHandler;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Server.VirtualViewSocket;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;

import java.io.*;
import java.net.Socket;

/**
 * Questa classe rappresenta la logica del client implementata con tecnologia Socket.
 */
public class SocketClient{
    final BufferedReader input;
    final SocketServerHandler output;
    final GameCLI cli;
    final Serializer serializer;

    protected SocketClient(BufferedReader input, BufferedWriter output, GameCLI cli) {
        this.input = input;
        this.output = new SocketServerHandler(output);
        this.cli = cli;
        this.serializer = new Serializer();
    }

    private void run() {
        new Thread(() -> {
            try {
                runVirtualServer();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).start();
        cli.setServer(output);
        cli.run();
    }

    // comunicazione dal server al client
    private void runVirtualServer() throws IOException {
        String line;
        while ((line = input.readLine()) != null) {
            // Da notare che i metodi sono chiamati nello stesso modo del server

            switch (line) {
                //TODO: Update della view (lascio così finchè non si implementano gli observer)
                case "update" -> this.showUpdate(input.readLine().replaceAll("\\n\\r|\\n|\\r|\\r\\n", ""));
                case "error" -> this.reportError(input.readLine());
                default -> System.err.println("[INVALID MESSAGE]");
            }
        }
    }

    public void showUpdate(String jsonMessage) {

        try {
            // Prima, deserializza come GameMessage base per ottenere l'azione e identificare il tipo
            GameMessage baseMessage = serializer.deserializeMessage(jsonMessage);

            if ("stateUpdate".equals(baseMessage.getAction())) {
                StateUpdateMessage stateUpdate = serializer.deserializeStateUpdateMessage(jsonMessage);
                handleStateUpdate(stateUpdate);
            } else {
                GameUpdateMessage gameUpdate = serializer.deserializeGameUpdateMessage(jsonMessage);
                handleGameUpdate(gameUpdate);

            }
        } catch (IOException e) {
            System.err.println("Errore nella gestione dell'aggiornamento: " + e.getMessage());
            e.printStackTrace(); // Per debugging
        }
    }

    public void reportError(String details) {
        // TODO. Attenzione, questo può causare data race con il thread dell'interfaccia o un altro thread!
        System.err.print("\n[ERROR] " + details + "\n> ");
    }

    public static void main(String[] args) throws IOException {
        String host = "localhost";
        int port = 5002;

        Socket serverSocket = new Socket(host, port);

        InputStreamReader socketRx = new InputStreamReader(serverSocket.getInputStream());
        OutputStreamWriter socketTx = new OutputStreamWriter(serverSocket.getOutputStream());

        new SocketClient(new BufferedReader(socketRx), new BufferedWriter(socketTx),
                new GameCLI()).run();
    }

    private boolean isStateUpdateMessage(String jsonMessage) {
        // Controllo se contiene i campi specifici di StateUpdateMessage
        return jsonMessage.contains("\"currentState\"") &&
                jsonMessage.contains("\"currentPlayer\"") &&
                jsonMessage.contains("\"currentCard\"") &&
                jsonMessage.contains("\"internalState\"");
    }

    private void handleStateUpdate(StateUpdateMessage update) {
        // Aggiorna lo stato del gioco
        cli.onGameStateChanged(update.getGameState());
        cli.onCurrentPlayerChanged(update.getCurrentPlayer());
        cli.onCurrentCardChanged(update.getCurrentCard());
        cli.onInternalStateChanged(update.getInternalState());
    }

    private void handleGameUpdate(GameUpdateMessage update) {
        // Passa l'aggiornamento al CLI
        cli.handleGameUpdate(update);
    }

}

