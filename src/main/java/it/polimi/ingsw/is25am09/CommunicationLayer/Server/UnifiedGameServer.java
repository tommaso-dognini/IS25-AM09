package it.polimi.ingsw.is25am09.CommunicationLayer.Server;

import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server.RmiServer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Server.SocketServer;
import it.polimi.ingsw.is25am09.Server.GameManager;

import java.io.IOException;
import java.net.ServerSocket;
import java.rmi.RemoteException;

public class UnifiedGameServer {
    private static final int SOCKET_PORT = 5002;
    private static final int RMI_PORT = 1099;

    private final GameManager gameManager;
    private SocketServer socketServer;
    private RmiServer rmiServer;
    private Thread socketServerThread;

    public UnifiedGameServer() {
        this.gameManager = GameManager.getInstance();
    }

    public void startServers() {
        System.out.println("Starting Unified Game Server with Multiple Games Support...");

        startRmiServer();
        startSocketServer();

        System.out.println("Both servers are running:");
        System.out.println("- RMI Server on port " + RMI_PORT);
        System.out.println("- Socket Server on port " + SOCKET_PORT);
        System.out.println("Press Ctrl+C to stop the servers.");
    }

    private void startRmiServer() {
        try {
            rmiServer = new RmiServer(gameManager);
            rmiServer.startServer();
            System.out.println("RMI Server started successfully");
        } catch (RemoteException e) {
            System.err.println("Failed to start RMI Server: " + e.getMessage());
            throw new RuntimeException("RMI Server startup failed", e);
        }
    }

    private void startSocketServer() {
        try {
            ServerSocket listenSocket = new ServerSocket(SOCKET_PORT);
            socketServer = new SocketServer(listenSocket, gameManager);

            socketServerThread = new Thread(() -> {
                try {
                    socketServer.runServer();
                } catch (IOException e) {
                    System.err.println("Socket Server error: " + e.getMessage());
                    throw new RuntimeException("Socket Server failed", e);
                }
            });

            socketServerThread.start();
            System.out.println("Socket Server started successfully");

        } catch (IOException e) {
            System.err.println("Failed to start Socket Server: " + e.getMessage());
            throw new RuntimeException("Socket Server startup failed", e);
        }
    }

    public void shutdown() {
        System.out.println("Shutting down servers...");

        // Shutdown GameManager
        if (gameManager != null) {
            gameManager.shutdown();
        }

        // Interrupt socket server thread
        if (socketServerThread != null && socketServerThread.isAlive()) {
            socketServerThread.interrupt();
            try {
                socketServerThread.join(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("Servers shutdown complete");
    }

    public static void main(String[] args) {
        UnifiedGameServer server = new UnifiedGameServer();

        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdown));

        try {
            server.startServers();
            Thread.currentThread().join();
        } catch (Exception e) {
            System.err.println("Server failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
