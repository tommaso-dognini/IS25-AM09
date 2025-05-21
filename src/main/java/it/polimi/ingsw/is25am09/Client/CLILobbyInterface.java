package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;

import java.util.Scanner;
import java.util.concurrent.CompletableFuture;

/**
 * CLI Lobby Interface helper class (like GUILobbyInterface)
 * This is NOT a UI implementation, just a helper for GameCLI
 */
public class CLILobbyInterface {
    private final VirtualServer server;
    private final Scanner scanner;
    private String selectedGameId;
    private boolean waitingForResponse = false;
    private long responseTimeout = 5000; // 5 seconds timeout
    private String pendingAction = null;

    private CompletableFuture<String> resultFuture;

    public CLILobbyInterface(VirtualServer server) {
        this.server = server;
        this.scanner = new Scanner(System.in);
        this.selectedGameId = null;
        this.resultFuture = new CompletableFuture<>();

    }

    public CompletableFuture<String> showLobby() {
        startLobby();
        return resultFuture;
    }

    private void startLobby() {
        System.out.println("\n=== GALAXY TRUCKER LOBBY ===");
        System.out.println("🚀 Welcome to the Mission Control Center!");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        // Start the input handling in a separate thread
        Thread inputThread = new Thread(this::handleInput);
        inputThread.setDaemon(true);
        inputThread.start();
    }

    private void handleInput() {
        while (!resultFuture.isDone()) {
            if (!waitingForResponse) {
                showLobbyMenu();

                try {
                    if (!scanner.hasNextLine()) {
                        System.out.println("❌ Input stream not available. Exiting...");
                        resultFuture.complete(null);
                        return;
                    }

                    String choice = scanner.nextLine().trim();
                    System.out.println("📝 Input received: '" + choice + "'");

                    if (!choice.isEmpty()) {
                        processChoice(choice);
                    }
                } catch (Exception e) {
                    System.err.println("❌ Error reading input: " + e.getMessage());
                    resultFuture.complete(null);
                    return;
                }
            } else {
                if (!waitForResponse()) {
                    System.out.println("⚠️ Response timeout. Returning to menu...");
                    waitingForResponse = false;
                    pendingAction = null;
                }
            }
        }
    }

    private void showLobbyMenu() {
        System.out.println("\n📋 Choose an option:");
        System.out.println("   1. List Games");
        System.out.println("   2. Create Game");
        System.out.println("   3. Join Game");
        System.out.println("   4. Quit");
        System.out.print("🚀 > ");
    }

    private void processChoice(String choice) {
        pendingAction = null;

        switch (choice.toLowerCase()) {
            case "1":
            case "list":
                pendingAction = "list";
                listGames();
                break;
            case "2":
            case "create":
                pendingAction = "create";
                createGame();
                break;
            case "3":
            case "join":
                pendingAction = "join";
                joinGame();
                break;
            case "4":
            case "quit":
                System.out.println("🌌 Goodbye, space traveler!");
                System.exit(0);
                break;
            default:
                System.out.println("❌ Invalid choice '" + choice + "'. Please enter 1, 2, 3, or 4.");
        }
    }

    private void listGames() {
        try {
            GameMessage message = new GameMessage("listGames", null);
            server.send(message);
            waitingForResponse = true;
            System.out.print("🔍 Scanning for active missions");
        } catch (Exception e) {
            System.err.println("❌ Error listing games: " + e.getMessage());
            waitingForResponse = false;
            pendingAction = null;
        }
    }

    private void createGame() {
        System.out.print("📝 Enter game name: ");
        String gameName = scanner.nextLine().trim();

        if (gameName.isEmpty()) {
            System.out.println("❌ Game name cannot be empty.");
            pendingAction = null;
            return;
        }

        try {
            GameMessage message = new GameMessage("createGame", gameName);
            server.send(message);
            waitingForResponse = true;
            System.out.print("🚀 Creating mission '" + gameName + "'");
        } catch (Exception e) {
            System.err.println("❌ Error creating game: " + e.getMessage());
            waitingForResponse = false;
            pendingAction = null;
        }
    }

    private void joinGame() {
        System.out.print("📝 Enter game name to join: ");
        String gameName = scanner.nextLine().trim();

        if (gameName.isEmpty()) {
            System.out.println("❌ Game name cannot be empty.");
            pendingAction = null;
            return;
        }

        try {
            GameMessage message = new GameMessage("joinGame", gameName);
            server.send(message);
            waitingForResponse = true;
            System.out.print("⚡ Joining mission '" + gameName + "'");
        } catch (Exception e) {
            System.err.println("❌ Error joining game: " + e.getMessage());
            waitingForResponse = false;
            pendingAction = null;
        }
    }

    private boolean waitForResponse() {
        long startTime = System.currentTimeMillis();
        long waitTime = 0;
        int dotCount = 0;

        while (waitingForResponse && waitTime < responseTimeout) {
            try {
                Thread.sleep(500);
                waitTime = System.currentTimeMillis() - startTime;

                System.out.print(".");
                dotCount++;

                if (dotCount % 10 == 0) {
                    System.out.println();
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }

        if (waitTime >= responseTimeout) {
            waitingForResponse = false;
            System.out.println();
            return false;
        }

        return true;
    }

    public void handleLobbyResponse(String message) {
        waitingForResponse = false;
        System.out.println();
        if (message.toLowerCase().contains("shutting down")) {
            System.out.println("❌ Server is shutting down. Exiting...");
            System.exit(0);
        }
        System.out.println("🔔 Response received for action: " + pendingAction);

        if (message.startsWith("GAMES_LIST:")) {
            String gamesList = message.substring("GAMES_LIST:".length());
            System.out.println("\n📡 MISSION CONTROL - ACTIVE GAMES:");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println(formatGamesListCLI(gamesList));
        } else if (message.startsWith("GAME_CREATED:")) {
            String gameId = message.substring("GAME_CREATED:".length());
            System.out.println("✅ Mission '" + gameId + "' successfully launched!");
            System.out.println("📢 Broadcasting to all space stations...");
        } else if (message.startsWith("JOINED_GAME:")) {
            String gameId = message.substring("JOINED_GAME:".length());
            System.out.println("🎉 Successfully boarded mission '" + gameId + "'!");
            System.out.println("🚀 Preparing for departure...");

            // Complete the future to exit the lobby
            resultFuture.complete(gameId);
            return;

        }else {
            System.out.println("📻 Mission Control: " + message);
        }

        pendingAction = null;
    }

    private String formatGamesListCLI(String gamesList) {
        StringBuilder formatted = new StringBuilder();

        String cleanList = gamesList.trim();
        if (cleanList.startsWith("Available Games:")) {
            cleanList = cleanList.substring("Available Games:".length()).trim();
        }

        if (cleanList.contains("No active games") || cleanList.trim().isEmpty()) {
            return "🌌 No active games found.\n💡 Create a new game to start your space adventure!";
        }

        String[] games = cleanList.split("- ");

        boolean hasGames = false;
        for (String game : games) {
            game = game.trim();
            if (game.isEmpty()) continue;

            int bracketStart = game.indexOf(" [");
            if (bracketStart > 0) {
                hasGames = true;
                String gameName = game.substring(0, bracketStart).trim();
                String details = game.substring(bracketStart + 2);

                String playersInfo = extractDetail(details, "Players:");
                String status = extractDetail(details, "Status:");
                String joinable = extractDetail(details, "Joinable:");

                String statusIcon = getStatusIconCLI(status);
                String joinableIcon = "Yes".equals(joinable) ? "[✓ JOIN]" : "[✗ BUSY]";

                formatted.append("─────────────────────────────────────\n");
                formatted.append(String.format("🚀 %-15s %s %s\n",
                        gameName.toUpperCase(), statusIcon, status.toUpperCase()));
                formatted.append(String.format("👥 Crew: %-8s %s\n",
                        playersInfo, joinableIcon));
                formatted.append("─────────────────────────────────────\n");
            }
        }

        if (!hasGames) {
            return "🌌 No parseable games found.\n💡 Create a new game to start your space adventure!";
        }

        return formatted.toString();
    }

    private String extractDetail(String details, String field) {
        int start = details.indexOf(field);
        if (start == -1) return "Unknown";

        start += field.length();
        int end = details.indexOf(",", start);
        if (end == -1) {
            end = details.indexOf("]", start);
        }
        if (end == -1) return "Unknown";

        return details.substring(start, end).trim();
    }

    private String getStatusIconCLI(String status) {
        switch (status.toUpperCase()) {
            case "WAITING":
                return "⏳";
            case "ASSEMBLING":
                return "🔧";
            case "PLAYING":
            case "TURN":
            case "ACTIVATE":
                return "🎮";
            case "FINISHED":
            case "COMPLETED":
                return "🏁";
            default:
                return "❓";
        }
    }
}