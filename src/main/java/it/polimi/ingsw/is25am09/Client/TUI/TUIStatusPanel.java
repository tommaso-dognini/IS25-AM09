package it.polimi.ingsw.is25am09.Client.TUI;

import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * The type Tui status panel.
 */
public class TUIStatusPanel {
    private final AtomicReference<String> currentState;
    private final AtomicReference<String> currentPlayer;
    private final AtomicReference<String> currentCard;
    private final AtomicReference<Integer> internalState;
    private final AtomicReference<String> playerName;
    private final AtomicReference<Map<String, Object>> localModel;
    private final AtomicReference<String> notificationMessage;
    private final AtomicReference<String> notificationColor;
    private final GameTUI gameTUI;

    /**
     * Instantiates a new Tui status panel.
     *
     * @param gameTUI the game tui
     */
    public TUIStatusPanel(GameTUI gameTUI) {
        this.currentState = new AtomicReference<>("WAITING");
        this.currentPlayer = new AtomicReference<>("");
        this.currentCard = new AtomicReference<>("");
        this.internalState = new AtomicReference<>(0);
        this.playerName = new AtomicReference<>("");
        this.localModel = new AtomicReference<>(Map.of());
        this.notificationMessage = new AtomicReference<>("");
        this.notificationColor = new AtomicReference<>(TUIColors.BRIGHT_WHITE);
        this.gameTUI = gameTUI;
    }

    /**
     * Update status.
     *
     * @param state    the state
     * @param player   the player
     * @param card     the card
     * @param internal the internal
     * @param name     the name
     * @param model    the model
     */
    public void updateStatus(String state, String player, String card, int internal, String name, Map<String, Object> model) {
        currentState.set(state);
        currentPlayer.set(player);
        currentCard.set(card);
        internalState.set(internal);
        playerName.set(name);
        localModel.set(model);
    }

    /**
     * Show notification.
     *
     * @param message the message
     * @param color   the color
     */
    public void showNotification(String message, String color) {

        // Pulisci il messaggio di errore se contiene dettagli tecnici Java
        int attempts = 0;
        while (message.toLowerCase().contains("java") && message.toLowerCase().contains("exception") && attempts < 3) {
            System.out.println("Cleaning error message, attempt " + (attempts + 1) + ": " + message);
            String previousMessage = message;
            message = gameTUI.cleanErrorMessage(message);
            attempts++;
            
            // Interrompi se non si fanno progressi per evitare loop infiniti
            if (message.equals(previousMessage)) {
                System.out.println("No progress made in cleaning message, using fallback");
                message = "Connection error occurred";
                break;
            }
        }

        notificationMessage.set(message);
        notificationColor.set(color);
    }

    /**
     * Render status panel string.
     *
     * @param width the width
     * @return the string
     */
    public String renderStatusPanel(int width) {
        StringBuilder panel = new StringBuilder();

        // Title
        panel.append(TUIColors.STELLAR_YELLOW).append(TUIColors.BOLD)
                .append(TUIUtils.centerText("MISSION CONTROL", width))
                .append(TUIColors.RESET).append("\n");

        // Top border
        panel.append(TUIColors.BRIGHT_CYAN)
                .append(TUIColors.DOUBLE_TOP_LEFT)
                .append(TUIColors.DOUBLE_HORIZONTAL.repeat(width - 2))
                .append(TUIColors.DOUBLE_TOP_RIGHT)
                .append(TUIColors.RESET).append("\n");

        // Status information
        String state = currentState.get();
        String player = currentPlayer.get();
        String card = currentCard.get();
        int internal = internalState.get();
        String name = playerName.get();
        Map<String, Object> model = localModel.get();

        int gameLevel = (Integer) model.getOrDefault("game_level", 0);

        // State and level line
        panel.append(TUIColors.DOUBLE_VERTICAL).append(" ")
                .append(TUIColors.BRIGHT_GREEN).append("State: ").append(TUIColors.RESET)
                .append(state).append(" | ")
                .append(TUIColors.BRIGHT_BLUE).append("Level: ").append(TUIColors.RESET)
                .append(gameLevel);

        int remaining = width - 4 - ("State: " + state + " | Level: " + gameLevel).length();
        panel.append(" ".repeat(Math.max(0, remaining)))
                .append(" ").append(TUIColors.DOUBLE_VERTICAL).append("\n");

        // Player and turn information
        boolean showExtendedInfo = !state.equals("WAITING") &&
                !state.equals("ASSEMBLING") &&
                !state.equals("INHABITANTPLACING") &&
                !state.equals("SHIPCHECKING");

        if (showExtendedInfo) {
            // Current player line
            panel.append(TUIColors.DOUBLE_VERTICAL).append(" ")
                    .append(TUIColors.BRIGHT_CYAN).append("Player: ").append(TUIColors.RESET)
                    .append(player);

            remaining = width - 4 - ("Player: " + player).length();
            panel.append(" ".repeat(Math.max(0, remaining)))
                    .append(" ").append(TUIColors.DOUBLE_VERTICAL).append("\n");

            // Card line
            panel.append(TUIColors.DOUBLE_VERTICAL).append(" ")
                    .append(TUIColors.BRIGHT_YELLOW).append("Card: ").append(TUIColors.RESET)
                    .append(card);

            remaining = width - 4 - ("Card: " + card).length();
            panel.append(" ".repeat(Math.max(0, remaining)))
                    .append(" ").append(TUIColors.DOUBLE_VERTICAL).append("\n");

            // Turn status
            boolean isYourTurn = name.equals(player);
            String turnStatus = isYourTurn ? "YES" : "NO";
            String turnColor = isYourTurn ? TUIColors.BRIGHT_GREEN : TUIColors.BRIGHT_RED;

            panel.append(TUIColors.DOUBLE_VERTICAL).append(" ")
                    .append(TUIColors.BRIGHT_PURPLE).append("Your Turn: ").append(TUIColors.RESET)
                    .append(turnColor).append(turnStatus).append(TUIColors.RESET);

            remaining = width - 4 - ("Your Turn: " + turnStatus).length();
            panel.append(" ".repeat(Math.max(0, remaining)))
                    .append(" ").append(TUIColors.DOUBLE_VERTICAL).append("\n");
        }

        // Separator
        panel.append(TUIColors.BOX_T_RIGHT)
                .append(TUIColors.BOX_HORIZONTAL.repeat(width - 2))
                .append(TUIColors.BOX_T_LEFT).append("\n");

        // Flight positions
        panel.append(TUIColors.DOUBLE_VERTICAL).append(" ")
                .append(TUIColors.STELLAR_YELLOW).append(TUIColors.BOLD)
                .append("FLIGHT POSITIONS")
                .append(TUIColors.RESET);

        remaining = width - 4 - "FLIGHT POSITIONS".length();
        panel.append(" ".repeat(Math.max(0, remaining)))
                .append(" ").append(TUIColors.DOUBLE_VERTICAL).append("\n");

        // Positions data
        Object positionsObj = model.get("flightboard_positions");
        String positionsText = "No positions available yet";

        if (positionsObj instanceof Map) {
            Map<String, Integer> positions = (Map<String, Integer>) positionsObj;
            if (!positions.isEmpty()) {
                StringBuilder posBuilder = new StringBuilder();
                boolean first = true;
                for (Map.Entry<String, Integer> entry : positions.entrySet()) {
                    if (!first) posBuilder.append(" | ");
                    posBuilder.append(entry.getKey()).append(": ").append(entry.getValue()).append(" ");
                    first = false;
                }
                positionsText = posBuilder.toString();
            }
        }

        // Word wrap positions text
        int maxLineLength = width - 4;
        if (positionsText.length() <= maxLineLength) {
            panel.append(TUIColors.DOUBLE_VERTICAL).append(" ")
                    .append(positionsText);
            remaining = maxLineLength - positionsText.length();
            panel.append(" ".repeat(Math.max(0, remaining)))
                    .append(" ").append(TUIColors.DOUBLE_VERTICAL).append("\n");
        } else {
            // Split into multiple lines
            String[] words = positionsText.split(" ");
            StringBuilder currentLine = new StringBuilder();

            for (String word : words) {
                if (currentLine.length() + word.length() + 1 <= maxLineLength) {
                    if (currentLine.length() > 0) currentLine.append(" ");
                    currentLine.append(word);
                } else {
                    // Output current line
                    panel.append(TUIColors.DOUBLE_VERTICAL).append(" ")
                            .append(currentLine.toString());
                    remaining = maxLineLength - currentLine.length();
                    panel.append(" ".repeat(Math.max(0, remaining)))
                            .append(" ").append(TUIColors.DOUBLE_VERTICAL).append("\n");

                    // Start new line
                    currentLine = new StringBuilder(word);
                }
            }

            // Output last line
            if (currentLine.length() > 0) {
                panel.append(TUIColors.DOUBLE_VERTICAL).append(" ")
                        .append(currentLine.toString());
                remaining = maxLineLength - currentLine.length();
                panel.append(" ".repeat(Math.max(0, remaining)))
                        .append(" ").append(TUIColors.DOUBLE_VERTICAL).append("\n");
            }
        }

        // Notification area
        String notification = notificationMessage.get();
        if (!notification.isEmpty()) {
            panel.append(TUIColors.BOX_T_RIGHT)
                    .append(TUIColors.BOX_HORIZONTAL.repeat(width - 2))
                    .append(TUIColors.BOX_T_LEFT).append("\n");

            String notifColor = notificationColor.get();
            panel.append(TUIColors.DOUBLE_VERTICAL).append(" ")
                    .append(notifColor).append("⚡ ").append(notification).append(TUIColors.RESET);

            remaining = width - 4 - ("⚡ " + notification).length();
            panel.append(" ".repeat(Math.max(0, remaining)))
                    .append(" ").append(TUIColors.DOUBLE_VERTICAL).append("\n");
        }

        // Bottom border
        panel.append(TUIColors.BRIGHT_CYAN)
                .append(TUIColors.DOUBLE_BOTTOM_LEFT)
                .append(TUIColors.DOUBLE_HORIZONTAL.repeat(width - 2))
                .append(TUIColors.DOUBLE_BOTTOM_RIGHT)
                .append(TUIColors.RESET);

        return panel.toString();
    }
}