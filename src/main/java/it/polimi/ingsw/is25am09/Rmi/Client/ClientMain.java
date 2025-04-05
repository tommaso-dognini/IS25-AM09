package it.polimi.ingsw.is25am09;

import it.polimi.ingsw.is25am09.Rmi.Client.RmiClient;
import it.polimi.ingsw.is25am09.Rmi.Client.VirtualServerRmi;
import it.polimi.ingsw.is25am09.View.ViewInterface;

import java.rmi.RemoteException;
import java.util.Scanner;

/**
 * Main class to start the RMI client
 */
public class ClientMain {

    public static void main(String[] args) {
        System.out.println("Starting RMI Client...");
        Scanner scanner = new Scanner(System.in);

        // Get server address from user
        System.out.print("Enter server address (default: localhost): ");
        String serverAddress = scanner.nextLine().trim();
        if (serverAddress.isEmpty()) {
            serverAddress = "localhost";
        }

        try {
            // Create a view instance (implement this according to your MVC pattern)
            GameView view = new GameView();

            // Create the RMI client
            RmiClient rmiClient = new RmiClient(view);

            // Connect to the server
            boolean connected = rmiClient.connectToServer(serverAddress);

            if (connected) {
                System.out.println("Connected to server at " + serverAddress);

                // Get player information
                System.out.print("Enter your player ID: ");
                String playerId = scanner.nextLine().trim();

                System.out.print("Enter your name: ");
                String playerName = scanner.nextLine().trim();

                // Register with the server
                VirtualServerRmi server = rmiClient.getServerStub();
                boolean registered = server.registerPlayer(playerId, playerName);

                if (registered) {
                    System.out.println("Registration successful!");

                    // Simple command loop
                    boolean running = true;
                    while (running) {
                        System.out.println("\nCommands: action, start, end, quit");
                        System.out.print("> ");
                        String command = scanner.nextLine().trim().toLowerCase();

                        switch (command) {
                            case "action":
                                System.out.print("Enter action: ");
                                String action = scanner.nextLine().trim();
                                server.performGameAction(playerId, action);
                                break;
                            case "start":
                                server.startGame();
                                break;
                            case "end":
                                server.endGame();
                                break;
                            case "quit":
                                running = false;
                                break;
                            default:
                                System.out.println("Unknown command: " + command);
                        }
                    }

                    System.out.println("Disconnecting from server...");
                    server.disconnect(rmiClient);
                } else {
                    System.out.println("Registration failed!");
                }
            } else {
                System.out.println("Failed to connect to server at " + serverAddress);
            }
        } catch (RemoteException e) {
            System.err.println("Error in RMI client: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}

/**
 * Example implementation of a GameView
 * Implement this class according to your MVC pattern
 */
class GameView implements ViewInterface {

    @Override
    public void updateGameState(String gameState) {
        System.out.println("\n----- GAME STATE UPDATED -----");
        System.out.println(gameState);
        System.out.println("-----------------------------");
    }

    @Override
    public void notifyPlayerAction(String playerId, String action) {
        System.out.println("\nPlayer " + playerId + " performed: " + action);
    }

    @Override
    public void notifyGameStart() {
        System.out.println("\n===== GAME STARTED =====");
    }

    @Override
    public void notifyGameEnd(String winner) {
        System.out.println("\n===== GAME ENDED =====");
        if (winner != null) {
            System.out.println("Winner: " + winner);
        } else {
            System.out.println("No winner declared");
        }
    }
}