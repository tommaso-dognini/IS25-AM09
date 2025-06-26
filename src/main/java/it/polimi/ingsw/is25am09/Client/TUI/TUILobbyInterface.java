package it.polimi.ingsw.is25am09.Client.TUI;

import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * The type Tui lobby interface.
 */
public class TUILobbyInterface {
    private final VirtualServer server;
    private final GlobalInputHandler inputHandler; // CAMBIA tipo da TUIInputHandler a GlobalInputHandler
    private final AtomicBoolean running;
    private final AtomicReference<String> gamesListText;
    private final AtomicReference<String> selectedGameId;
    private final CompletableFuture<String> resultFuture;
    private Thread inputThread;
    private GameTUI gameTUI;

    private boolean hasRefreshedOnce = false;
    private boolean needsRedraw = true;

    /**
     * Instantiates a new Tui lobby interface.
     *
     * @param server             the server
     * @param globalInputHandler the global input handler
     * @param gameTUI            the game tui
     */
    public TUILobbyInterface(VirtualServer server, GlobalInputHandler globalInputHandler, GameTUI gameTUI) {
        this.server = server;
        this.inputHandler = globalInputHandler; // USA quello condiviso
        this.running = new AtomicBoolean(true);
        this.gamesListText = new AtomicReference<>("🔍 Scanning space for active missions...");
        this.selectedGameId = new AtomicReference<>(null);
        this.resultFuture = new CompletableFuture<>();
        this.gameTUI = gameTUI;
    }

    /**
     * Show lobby completable future.
     *
     * @return the completable future
     */
    public CompletableFuture<String> showLobby() {
        // Prima disegna la schermata
        displayLobbyScreen();

        startInputHandling();

        // Refresh solo una volta
        if (!hasRefreshedOnce) {
            refreshGamesList();
            hasRefreshedOnce = true;
        }

        return resultFuture;
    }

    private void startInputHandling() {
        inputThread = new Thread(() -> {

            while (running.get()) {
                try {
                    String input = inputHandler.getInput();
                    if (input != null && !input.trim().isEmpty()) {

                        // MODIFICA: Gestisci il ridisegno in base al tipo di comando
                        boolean shouldRedraw = handleInputWithRedrawControl(input.trim());

                        if (shouldRedraw) {
                            needsRedraw = true;
                            displayLobbyScreen();
                        }
                    }
                } catch (Exception e) {
                    System.err.println("[ERROR] Lobby input handling error: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });

        inputThread.setDaemon(true);
        inputThread.start();
    }

    private boolean handleInputWithRedrawControl(String input) {
        if (input == null || input.trim().isEmpty()) return false;

        String[] parts = input.trim().split("\\s+");
        String command = parts[0].toLowerCase();

        switch (command) {
            case "refresh":
            case "scan":
                refreshGamesList();
                return false; // Ridisegna per mostrare "Scanning..."

            case "create":
            case "launch":
                if (parts.length < 2) {
                    showMessage("Usage: create <mission_name> [level]", TUIColors.BRIGHT_RED);
                    return true; // Ridisegna per mostrare errore
                } else {
                    String gameName = parts[1];
                    int gameLevel = 1;
                    if (parts.length > 2) {
                        try {
                            gameLevel = Integer.parseInt(parts[2]);
                            if (gameLevel < 1 || gameLevel > 2) {
                                gameLevel = 1;
                            }
                        } catch (NumberFormatException e) {
                            gameLevel = 1;
                        }
                    }
                    createGame(gameName, gameLevel);
                    refreshGamesList();
                    return false; // Ridisegna per mostrare "Launching..."
                }

            case "join":
                if (parts.length < 2) {
                    showMessage("Usage: join <mission_name>", TUIColors.BRIGHT_RED);
                    return true; // Ridisegna per mostrare errore
                } else {
                    String gameName = parts[1];
                    joinGame(gameName);
                    // IMPORTANTE: NON ridisegnare qui!
                    // Lascia che il server response gestisca eventuali prompt
                    return false;
                }

            case "exit":
            case "quit":
                running.set(false);
                resultFuture.complete(null);
                return false; // Non ridisegnare, stiamo uscendo

            default:
                showMessage("Unknown command: '" + command + "'. Available: refresh, create, join, exit", TUIColors.BRIGHT_RED);
                refreshGamesList();
                return false; // Ridisegna per mostrare errore
        }
    }

    // MODIFICATO: Display solo quando necessario, senza loop continuo
    private void displayLobbyScreen() {
        if (!needsRedraw) return;

        TUIUtils.clearScreen();
        TUIUtils.hideCursor();

        // Title without animation
        System.out.println();
        System.out.println(TUIColors.STELLAR_YELLOW + TUIColors.BOLD +
                TUIUtils.centerText("MISSION CONTROL CENTER", 80) + TUIColors.RESET);
        System.out.println(TUIColors.COSMIC_CYAN +
                TUIUtils.centerText("Select or Create Your Space Mission", 80) + TUIColors.RESET);
        System.out.println();

        // Static scanner
        System.out.println(TUIColors.BRIGHT_GREEN +
                TUIUtils.centerText("DEEP SPACE SCANNER", 80) + TUIColors.RESET);
        System.out.println();

        // Main content area
        int width = 75;
        int startCol = (80 - width) / 2;

        // Active missions box
        System.out.print(" ".repeat(startCol));
        System.out.println(TUIColors.BRIGHT_CYAN + TUIColors.DOUBLE_TOP_LEFT +
                TUIColors.DOUBLE_HORIZONTAL.repeat(width - 2) +
                TUIColors.DOUBLE_TOP_RIGHT + TUIColors.RESET);

        System.out.print(" ".repeat(startCol));
        System.out.println(TUIColors.DOUBLE_VERTICAL + " " +
                TUIColors.BRIGHT_GREEN + TUIColors.BOLD +
                TUIUtils.centerText("ACTIVE MISSIONS", width - 4) +
                TUIColors.RESET + " " + TUIColors.DOUBLE_VERTICAL);

        System.out.print(" ".repeat(startCol));
        System.out.println(TUIColors.BOX_T_RIGHT +
                TUIColors.BOX_HORIZONTAL.repeat(width - 2) +
                TUIColors.BOX_T_LEFT);

        // Games list
        String gamesList = gamesListText.get();
        String[] lines = gamesList.split("\n");
        int maxLines = 12; // Aumentato da 8 a 12

        for (int i = 0; i < maxLines; i++) {
            System.out.print(" ".repeat(startCol));
            String line = (i < lines.length) ? lines[i] : "";
            if (line.length() > width - 4) {
                line = line.substring(0, width - 4);
            }
            System.out.println(TUIColors.DOUBLE_VERTICAL + " " +
                    TUIUtils.padRight(line, width - 4) + " " +
                    TUIColors.DOUBLE_VERTICAL);
        }

        System.out.print(" ".repeat(startCol));
        System.out.println(TUIColors.BOX_T_RIGHT +
                TUIColors.BOX_HORIZONTAL.repeat(width - 2) +
                TUIColors.BOX_T_LEFT);

        // Commands section
        System.out.print(" ".repeat(startCol));
        System.out.println(TUIColors.DOUBLE_VERTICAL + " " +
                TUIColors.BRIGHT_YELLOW + TUIColors.BOLD +
                TUIUtils.centerText("COMMANDS", width - 4) +
                TUIColors.RESET + " " + TUIColors.DOUBLE_VERTICAL);

        System.out.print(" ".repeat(startCol));
        System.out.println(TUIColors.DOUBLE_VERTICAL + " " +
                TUIUtils.centerText("refresh - Scan for missions", width - 4) + " " +
                TUIColors.DOUBLE_VERTICAL);

        System.out.print(" ".repeat(startCol));
        System.out.println(TUIColors.DOUBLE_VERTICAL + " " +
                TUIUtils.centerText("create <n> [level] - Launch new mission", width - 4) + " " +
                TUIColors.DOUBLE_VERTICAL);

        System.out.print(" ".repeat(startCol));
        System.out.println(TUIColors.DOUBLE_VERTICAL + " " +
                TUIUtils.centerText("join <n> - Join existing mission", width - 4) + " " +
                TUIColors.DOUBLE_VERTICAL);

        System.out.print(" ".repeat(startCol));
        System.out.println(TUIColors.BRIGHT_CYAN + TUIColors.DOUBLE_BOTTOM_LEFT +
                TUIColors.DOUBLE_HORIZONTAL.repeat(width - 2) +
                TUIColors.DOUBLE_BOTTOM_RIGHT + TUIColors.RESET);

        System.out.println();
        System.out.print(TUIColors.COSMIC_CYAN + "Mission Control> " + TUIColors.RESET);
        System.out.flush();
        TUIUtils.showCursor();

        needsRedraw = false; // Reset flag dopo il disegno
    }


    private void refreshGamesList() {
        try {
            GameMessage message = new GameMessage("listGames", null, gameTUI.getConnectionId());
            server.execute(message);
            gamesListText.set("🔍 Scanning space for active missions...");
        } catch (Exception e) {
            gamesListText.set("❌ Error scanning for missions: " + e.getMessage());
        }
    }

    private void createGame(String gameName, int gameLevel) {
        try {
            GameMessage message = new GameMessage("createGame", gameName, gameTUI.getConnectionId());
            message.getParameters().put("gameLevel", gameLevel);
            server.execute(message);
            showMessage("🚀 Launching mission '" + gameName + "' (Level " + gameLevel + ")...", TUIColors.BRIGHT_GREEN);
        } catch (Exception e) {
            showMessage("❌ Error creating mission: " + e.getMessage(), TUIColors.BRIGHT_RED);
        }
    }

    private void joinGame(String gameName) {
        try {
            GameMessage message = new GameMessage("joinGame", gameName, gameTUI.getConnectionId());
            server.execute(message);
            selectedGameId.set(gameName);
            showMessage("⚡ Joining mission '" + gameName + "'...", TUIColors.BRIGHT_GREEN);
        } catch (Exception e) {
            showMessage("❌ Error joining mission: " + e.getMessage(), TUIColors.BRIGHT_RED);
        }
    }

    private void showMessage(String message, String color) {
        String currentText = gamesListText.get();
        if (!currentText.contains(message)) {
            gamesListText.set(currentText + "\n" + color + message + TUIColors.RESET);
            needsRedraw = true; // Forza ridisegno quando c'è un nuovo messaggio
        }
    }

    /**
     * Handle lobby response.
     *
     * @param message the message
     */
    public void handleLobbyResponse(String message) {

        if (message.startsWith("GAMES_LIST:")) {
            String gamesList = message.substring("GAMES_LIST:".length());
            if (gamesList.trim().isEmpty()) {
                gamesListText.set("📡 No active missions detected.\n\nThe space is quiet... Why not start a new mission?");
            } else {
                gamesListText.set("🌌 ACTIVE MISSIONS DETECTED:\n\n" + formatGamesList(gamesList));
            }
            needsRedraw = true;
            displayLobbyScreen(); // Ridisegna quando arriva lista giochi

        } else if (message.startsWith("GAME_CREATED:")) {
            String gameId = message.substring("GAME_CREATED:".length());
            showMessage("🚀 Mission '" + gameId + "' successfully launched!", TUIColors.BRIGHT_GREEN);
            needsRedraw = true;
            displayLobbyScreen(); // Ridisegna per mostrare conferma creazione

        } else if (message.startsWith("JOINED_GAME:")) {
            String gameId = message.substring("JOINED_GAME:".length());
            selectedGameId.set(gameId);
            running.set(false);
            resultFuture.complete(gameId);
            // NON ridisegnare qui, stiamo uscendo dalla lobby

        } else if (message.toLowerCase().contains("shutting down")) {
            showMessage("⚠ " + message, TUIColors.BRIGHT_RED);
            running.set(false);
            resultFuture.complete(null);
            // NON ridisegnare, stiamo uscendo

        } else {
            // PER ALTRI MESSAGGI (inclusi prompt per nome):
            // Mostra il messaggio senza ridisegnare la schermata completa
            System.out.println();
            System.out.println(TUIColors.BRIGHT_CYAN + "📡 " + message + TUIColors.RESET);
            System.out.print(TUIColors.COSMIC_CYAN + "Mission Control> " + TUIColors.RESET);
            System.out.flush();
            // NON chiamare displayLobbyScreen() qui!
        }
    }

    // Resto dei metodi rimane uguale...
    private String formatGamesList(String gamesList) {
        StringBuilder formatted = new StringBuilder();

        String cleanList = gamesList.trim();
        if (cleanList.startsWith("Available Games:")) {
            cleanList = cleanList.substring("Available Games:".length()).trim();
        }

        if (cleanList.contains("No active games")) {
            return "📡 No active missions detected.\n\nThe space is quiet... Why not start a new mission?";
        }

        String[] games = cleanList.split("- ");

        for (String game : games) {
            game = game.trim();
            if (game.isEmpty()) continue;

            int bracketStart = game.indexOf(" [");
            if (bracketStart > 0) {
                String gameName = game.substring(0, bracketStart).trim();
                String details = game.substring(bracketStart + 2);

                String playersInfo = "?/?";
                String status = "UNKNOWN";
                String joinable = "Unknown";
                String level = "1"; // Default

                if (details.contains("Players: ")) {
                    int start = details.indexOf("Players: ") + 9;
                    int end = details.indexOf(",", start);
                    if (end > start) {
                        playersInfo = details.substring(start, end).trim();
                    }
                }

                if (details.contains("Status: ")) {
                    int start = details.indexOf("Status: ") + 8;
                    int end = details.indexOf(",", start);
                    if (end > start) {
                        status = details.substring(start, end).trim();
                    }
                }

                if (details.contains("Joinable: ")) {
                    int start = details.indexOf("Joinable: ") + 10;
                    int end = details.indexOf("]", start);
                    if (end > start) {
                        joinable = details.substring(start, end).trim();
                    }
                }

                if (details.contains("Level: ")) {
                    int start = details.indexOf("Level: ") + 7;
                    int end = details.indexOf(",", start);
                    if (end == -1) end = details.indexOf("]", start);
                    if (end > start) {
                        level = details.substring(start, end).trim();
                    }
                }

                String statusIcon = getStatusIcon(status);
                String joinableIcon = "Yes".equals(joinable) ? "✅" : "🚫";
                String joinableText = "Yes".equals(joinable) ? "JOIN" : "ACTIVE";

                // FORMATTAZIONE COMPATTA per evitare overflow
                formatted.append("🚀 ").append(gameName);
                if (gameName.length() < 15) {
                    formatted.append(" ".repeat(15 - gameName.length()));
                }
                formatted.append(" | ").append(statusIcon).append(" ").append(status);
                formatted.append(" | 👥").append(playersInfo);
                formatted.append(" | LV").append(level);
                formatted.append(" | ").append(joinableIcon).append(joinableText);
                formatted.append("\n");
            }
        }

        return formatted.length() > 0 ? formatted.toString() :
                "📡 No missions detected in this sector of space...";
    }

    private String getStatusIcon(String status) {
        switch (status.toUpperCase()) {
            case "WAITING": return "⏳";
            case "ASSEMBLING": return "🔧";
            case "PLAYING":
            case "TURN":
            case "ACTIVATE": return "🎮";
            case "FINISHED":
            case "COMPLETED": return "🏁";
            default: return "❓";
        }
    }

    /**
     * Cleanup.
     */
    public void cleanup() {
        running.set(false);
        if (inputThread != null) {
            inputThread.interrupt();
        }
    }

    /**
     * Gets selected game id.
     *
     * @return the selected game id
     */
    public String getSelectedGameId() {
        return selectedGameId.get();
    }
}