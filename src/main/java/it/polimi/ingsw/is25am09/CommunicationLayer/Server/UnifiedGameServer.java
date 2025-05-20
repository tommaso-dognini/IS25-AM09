package it.polimi.ingsw.is25am09.CommunicationLayer.Server;

import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server.RmiServer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Server.SocketServer;
import it.polimi.ingsw.is25am09.Controller.Commands.GameController;

import java.io.IOException;
import java.net.ServerSocket;
import java.rmi.RemoteException;

/**
 * Unified server that handles both RMI and Socket connections
 * using the same GameController instance.
 */
public class UnifiedGameServer {
    private static final int SOCKET_PORT = 5002;
    private static final int RMI_PORT = 1099;

    private final GameController gameController;
    private SocketServer socketServer;
    private RmiServer rmiServer;
    private Thread socketServerThread;

    public UnifiedGameServer() {
        // Single GameController instance shared by both protocols
        this.gameController = GameController.getInstance();
    }

    public void startServers() {
        System.out.println("Starting Unified Game Server...");

        // Start RMI Server
        startRmiServer();

        // Start Socket Server
        startSocketServer();

        System.out.println("Both servers are running:");
        System.out.println("- RMI Server on port " + RMI_PORT);
        System.out.println("- Socket Server on port " + SOCKET_PORT);
        System.out.println("Press Ctrl+C to stop the servers.");
    }

    private void startRmiServer() {
        try {
            rmiServer = new RmiServer(gameController); // Passa il GameController condiviso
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
            socketServer = new SocketServer(listenSocket, gameController); // Passa il GameController condiviso

            // Run Socket server in separate thread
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

        // Shutdown GameController
        if (gameController != null) {
            gameController.shutdown();
        }

        // Interrupt socket server thread
        if (socketServerThread != null && socketServerThread.isAlive()) {
            socketServerThread.interrupt();
            try {
                socketServerThread.join(5000); // Wait up to 5 seconds
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("Servers shutdown complete");
    }

    public static void main(String[] args) {
        UnifiedGameServer server = new UnifiedGameServer();

        // Add shutdown hook for graceful cleanup
        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdown));

        try {
            server.startServers();

            // Keep main thread alive
            Thread.currentThread().join();

        } catch (Exception e) {
            System.err.println("Server failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}