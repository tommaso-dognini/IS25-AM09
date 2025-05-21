package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;

import java.util.Scanner;

public class LobbyInterface {
    private final VirtualServer server;
    private final Scanner scanner;
    private String selectedGameId;
    private boolean waitingForResponse = false;

    public LobbyInterface(VirtualServer server) {
        this.server = server;
        this.scanner = new Scanner(System.in);
        this.selectedGameId = null;
    }

    public String runLobby() {
        System.out.println("\n=== GALAXY TRUCKER LOBBY ===");

        while (selectedGameId == null) {
            if (!waitingForResponse) {
                showLobbyMenu();
                String choice = scanner.nextLine().trim();
                processChoice(choice);
            } else {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        return selectedGameId;
    }

    private void showLobbyMenu() {
        System.out.println("\nChoose an option:");
        System.out.println("1. List Games");
        System.out.println("2. Create Game");
        System.out.println("3. Join Game");
        System.out.println("4. Quit");
        System.out.print("> ");
    }

    private void processChoice(String choice) {
        switch (choice.toLowerCase()) {
            case "1":
            case "list":
                listGames();
                break;
            case "2":
            case "create":
                createGame();
                break;
            case "3":
            case "join":
                joinGame();
                break;
            case "4":
            case "quit":
                System.out.println("Goodbye!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    private void listGames() {
        try {
            GameMessage message = new GameMessage("listGames", null);
            server.send(message);
            waitingForResponse = true;
            System.out.println("Requesting games list...");
        } catch (Exception e) {
            System.err.println("Error listing games: " + e.getMessage());
        }
    }

    private void createGame() {
        System.out.print("Enter game name: ");
        String gameName = scanner.nextLine().trim();

        if (gameName.isEmpty()) {
            System.out.println("Game name cannot be empty.");
            return;
        }

        try {
            GameMessage message = new GameMessage("createGame", gameName);
            server.send(message);
            waitingForResponse = true;
            System.out.println("Creating game '" + gameName + "'...");
        } catch (Exception e) {
            System.err.println("Error creating game: " + e.getMessage());
        }
    }

    private void joinGame() {
        System.out.print("Enter game name to join: ");
        String gameName = scanner.nextLine().trim();

        if (gameName.isEmpty()) {
            System.out.println("Game name cannot be empty.");
            return;
        }

        try {
            GameMessage message = new GameMessage("joinGame", gameName);
            server.send(message);
            waitingForResponse = true;
            System.out.println("Joining game '" + gameName + "'...");
        } catch (Exception e) {
            System.err.println("Error joining game: " + e.getMessage());
        }
    }

    public void setSelectedGameId(String gameId) {
        this.selectedGameId = gameId;
    }

    public void handleLobbyResponse(String message) {
        waitingForResponse = false;

        if (message.startsWith("GAMES_LIST:")) {
            String gamesList = message.substring("GAMES_LIST:".length());
            System.out.println("\n" + gamesList);
        } else if (message.startsWith("GAME_CREATED:")) {
            String gameId = message.substring("GAME_CREATED:".length());
            System.out.println("Game '" + gameId + "' created successfully!");
            System.out.println("You can now join it or others can join.");
        } else if (message.startsWith("JOINED_GAME:")) {
            String gameId = message.substring("JOINED_GAME:".length());
            System.out.println("Successfully joined game '" + gameId + "'!");
            this.selectedGameId = gameId;
        } else {
            System.out.println("Server: " + message);
        }
    }
}