package it.polimi.ingsw.is25am09.Socket.Client;

import it.polimi.ingsw.is25am09.Client.GameCLI;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.Socket.Server.VirtualViewSocket;

import java.io.*;
import java.net.Socket;

/**
 * Questa classe rappresenta la logica del client implementata con tecnologia Socket.
 */
public class SocketClient implements VirtualViewSocket {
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
        cli.run(output);
    }

    // comunicazione dal server al client
    private void runVirtualServer() throws IOException {
        String line;
        while ((line = input.readLine()) != null) {
            // Da notare che i metodi sono chiamati nello stesso modo del server
            System.out.println("Received message: " + line);
            switch (line) {
                //TODO: Update della view (lascio così finchè non si implementano gli observer)
                case "update" -> this.showUpdate(input.readLine().replaceAll("\\n\\r|\\n|\\r|\\r\\n", ""));
                case "error" -> this.reportError(input.readLine());
                default -> System.err.println("[INVALID MESSAGE]");
            }
        }
    }

    public void showUpdate(String jsonMessage) {
        // TODO. Attenzione, questo può causare data race con il thread dell'interfaccia o un altro thread!
        System.out.print("\n= " + jsonMessage + "\n> ");
        try {
            GameMessage update = serializer.deserializeMessage(jsonMessage);
            System.out.println("Deserialized message: " + update);
            cli.setInternalState(update.getIntParameter("internalState"));
            cli.setCurrentPlayer(update.getStringParameter("currentPlayer"));
            cli.setCurrentCard(update.getStringParameter("currentCard"));
            cli.setCurrentState(update.getStringParameter("gameState"));
        } catch (IOException e) {
            throw new RuntimeException(e);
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
                new GameCLI(new GameCLI.ConsoleMessageHandler())).run();
    }
}

