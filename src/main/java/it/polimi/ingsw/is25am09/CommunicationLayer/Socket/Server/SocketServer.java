package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Server;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.Server.GameManager;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * The type Socket server.
 */
public class SocketServer {
    /**
     * The Listen socket.
     */
    final ServerSocket listenSocket;
    /**
     * The Serializer.
     */
    final Serializer serializer;
    /**
     * The Clients.
     */
    final List<SocketClientHandler> clients = new ArrayList<>();
    /**
     * The Game manager.
     */
    final GameManager gameManager;
    private final AtomicLong connectionCounter = new AtomicLong(0);

    /**
     * Instantiates a new Socket server.
     *
     * @param listenSocket the listen socket
     * @param gameManager  the game manager
     */
    public SocketServer(ServerSocket listenSocket, GameManager gameManager) {
        this.listenSocket = listenSocket;
        this.serializer = new Serializer();
        this.gameManager = gameManager;
    }

    /**
     * Run server.
     *
     * @throws IOException the io exception
     */
    public void runServer() throws IOException {
        Socket clientSocket = null;
        while ((clientSocket = this.listenSocket.accept()) != null) {
            String connectionId = generateConnectionId();

            InputStreamReader socketRx = new InputStreamReader(clientSocket.getInputStream());
            OutputStreamWriter socketTx = new OutputStreamWriter(clientSocket.getOutputStream());
            System.out.println("Client connected: " + clientSocket.getInetAddress() + ":" + clientSocket.getPort() + " (ID: " + connectionId + ")");

            SocketClientHandler handler = new SocketClientHandler(
                    this.serializer,
                    this,
                    new BufferedReader(socketRx),
                    new PrintWriter(socketTx),
                    this.gameManager,
                    connectionId
            );

            gameManager.addToLobby(connectionId, handler);

            synchronized (this.clients) {
                clients.add(handler);
            }

            new Thread(() -> {
                try {
                    handler.runVirtualView();
                } catch (IOException e) {
                    gameManager.removeFromLobby(connectionId);
                    synchronized (clients) {
                        clients.remove(handler);
                    }
                    System.out.println("Client disconnected: " + connectionId);
                }
            }).start();
        }
    }

    private String generateConnectionId() {
        return "socket_" + System.currentTimeMillis() + "_" + connectionCounter.incrementAndGet();
    }

}
