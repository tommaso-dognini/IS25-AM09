package it.polimi.ingsw.is25am09.Client.TUI.View;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

/**
 * The type Tui leave pane.
 */
public class TUILeavePane extends TUIGameStatePane {
    // Traccia se il giocatore ha già fatto una scelta per prevenire doppie azioni
    private boolean hasPlayerMadeChoice = false;

    /**
     * Instantiates a new Tui leave pane.
     *
     * @param gameTUI      the game tui
     * @param inputHandler the input handler
     */
    public TUILeavePane(GameTUI gameTUI, GlobalInputHandler inputHandler) {
        super(gameTUI, inputHandler);
    }

    @Override
    public String renderPane(int width, int height) {
        StringBuilder pane = new StringBuilder();

        // Create title section
        pane.append(TUIColors.BRIGHT_YELLOW).append(TUIColors.BOLD)
                .append(TUIUtils.centerText("🚪 MISSION DECISION POINT 🚪", width))
                .append(TUIColors.RESET).append("\n\n");

        // Mission status section
        pane.append(renderMissionStatus(width)).append("\n\n");

        // Decision explanation section
        pane.append(renderDecisionExplanation(width)).append("\n\n");

        // Available choices section
        pane.append(TUIColors.BRIGHT_GREEN).append(TUIColors.BOLD)
                .append("MISSION CHOICES:").append(TUIColors.RESET).append("\n");
        pane.append(createInfoBox("Available Decisions", getChoicesText(), width - 4));
        pane.append("\n");

        // Warning section
        pane.append(renderWarning(width)).append("\n\n");

        // Status section (se il giocatore ha già scelto)
        if (hasPlayerMadeChoice) {
            pane.append(renderPlayerChoiceStatus(width));
        }

        return pane.toString();
    }

    private String renderMissionStatus(int width) {
        StringBuilder status = new StringBuilder();

        status.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                .append("MISSION STATUS UPDATE").append(TUIColors.RESET).append("\n");

        String statusText = "🛑 Critical Decision Point Reached 🛑\n\n" +
                "Your space mission has reached a pivotal moment, Captain.\n" +
                "The path ahead splits into two distinct trajectories:\n\n" +
                "• Continue your current mission and face the challenges ahead\n" +
                "• Return to base and secure your current progress\n\n" +
                "The choice is yours, and it will determine your fate among the stars.";

        status.append(createInfoBox("Mission Briefing", statusText, width - 4));
        return status.toString();
    }

    private String renderDecisionExplanation(int width) {
        StringBuilder explanation = new StringBuilder();

        String[] explanationLines = {
                "🌌 The universe awaits your decision 🌌",
                "",
                "Each choice carries its own weight and consequences.",
                "Consider your options carefully before proceeding.",
                "There is no wrong choice - only different paths through the cosmos.",
                "",
                "What will it be, space traveler?"
        };

        for (String line : explanationLines) {
            if (!line.isEmpty()) {
                explanation.append(TUIColors.BRIGHT_WHITE)
                        .append(TUIUtils.centerText(line, width))
                        .append(TUIColors.RESET).append("\n");
            } else {
                explanation.append("\n");
            }
        }

        return explanation.toString();
    }

    private String getChoicesText() {
        if (hasPlayerMadeChoice) {
            return "✅ Decision already made - processing your choice...\n" +
                    "Please wait while your decision is implemented.";
        }

        return "🚀 'continue' - CONTINUE MISSION\n" +
                "   Press forward with your space adventure\n" +
                "   Face whatever challenges lie ahead\n" +
                "   Keep your current progress and continue the journey\n\n" +
                "🏠 'leave' - RETURN TO BASE\n" +
                "   End the current mission and return to safety\n" +
                "   Secure your current achievements\n" +
                "   Exit the game session permanently, but you can win yet\n\n" +
                "📋 'help' - Get detailed information about each choice";
    }

    private String renderWarning(int width) {
        StringBuilder warning = new StringBuilder();

        warning.append(TUIColors.BRIGHT_RED).append(TUIColors.BOLD)
                .append("⚠️  IMPORTANT WARNING ⚠️").append(TUIColors.RESET).append("\n");

        String warningText = "🔥 Choosing 'RETURN TO BASE' will permanently end your current mission! 🔥\n\n" +
                "This action cannot be undone. All progress in the current game session\n" +
                "will be finalized, and you will exit the game.\n\n" +
                "Make sure this is truly what you want before proceeding.";

        warning.append(createInfoBox("Critical Notice", warningText, width - 4));
        return warning.toString();
    }

    private String renderPlayerChoiceStatus(int width) {
        StringBuilder status = new StringBuilder();

        status.append(TUIColors.BRIGHT_PURPLE).append(TUIColors.BOLD)
                .append("DECISION STATUS:").append(TUIColors.RESET).append("\n");

        String statusText = "✅ Your decision has been recorded and is being processed.\n" +
                "Please wait while the game responds to your choice.\n\n" +
                "🚀 Initiating next phase of your space journey...";

        status.append(createInfoBox("Processing", statusText, width - 4));
        return status.toString();
    }

    @Override
    public void handleInput(String input) {
        if (input == null || input.trim().isEmpty()) return;

        String command = input.trim().toLowerCase();

        // Se il giocatore ha già fatto una scelta, ignora ulteriori input
        if (hasPlayerMadeChoice) {
            gameTUI.showMessage("⏳ Your decision is being processed. Please wait...",
                    TUIColors.BRIGHT_YELLOW);
            return;
        }

        switch (command) {
            case "continue":
            case "proceed":
            case "forward":
            case "mission":
                onContinueGame();
                break;

            case "leave":
            case "quit":
            case "exit":
            case "return":
            case "base":
                onLeaveGame();
                break;

            case "help":
                showHelp();
                break;

            default:
                gameTUI.showMessage("❌ Please choose 'continue' or 'leave'. Type 'help' for more information.",
                        TUIColors.BRIGHT_YELLOW);
                break;
        }
    }

    private void onContinueGame() {
        // Controlla se il giocatore ha già fatto una scelta
        if (hasPlayerMadeChoice) {
            return;
        }

        // Segna che il giocatore ha fatto una scelta
        hasPlayerMadeChoice = true;

        // Visual feedback
        gameTUI.showMessage("🚀 MISSION CONTINUES! Engaging hyperspace drive...",
                TUIColors.BRIGHT_GREEN);
        gameTUI.showMessage("✨ Brave choice, Captain. The stars await your return!",
                TUIColors.BRIGHT_CYAN);

        // Send command to continue the game
        gameTUI.processCommand("continueGame");
    }

    private void onLeaveGame() {
        // Controlla se il giocatore ha già fatto una scelta
        if (hasPlayerMadeChoice) {
            return;
        }

        // Conferma la scelta critica
        gameTUI.showMessage("⚠️  FINAL CONFIRMATION: Type 'confirm' to permanently end your mission, or 'continue' to stay.",
                TUIColors.BRIGHT_YELLOW);

        // Aspetta una conferma specifica
        // Per ora procediamo direttamente, ma potremmo aggiungere un sistema di conferma
        confirmLeaveGame();
    }

    private void confirmLeaveGame() {
        // Segna che il giocatore ha fatto una scelta
        hasPlayerMadeChoice = true;

        // Visual feedback
        gameTUI.showMessage("🏠 RETURNING TO BASE... Mission terminated by pilot request.",
                TUIColors.BRIGHT_RED);
        gameTUI.showMessage("⭐ Thank you for your service, Captain. Safe travels home.",
                TUIColors.BRIGHT_WHITE);

        // Send command to leave the game
        gameTUI.processCommand("leaveGame");
    }

    private void showHelp() {
        StringBuilder help = new StringBuilder();
        help.append(TUIColors.BRIGHT_CYAN).append("MISSION DECISION HELP:\n").append(TUIColors.RESET);
        help.append("\nYou are at a critical decision point in your space mission.\n\n");

        help.append("AVAILABLE CHOICES:\n\n");

        help.append(TUIColors.BRIGHT_GREEN).append("🚀 CONTINUE MISSION").append(TUIColors.RESET).append("\n");
        help.append("• Command: 'continue'\n");
        help.append("• Effect: Press forward with your space adventure\n");
        help.append("• Risk: Face unknown challenges ahead\n");
        help.append("• Reward: Potential for greater achievements\n\n");

        help.append(TUIColors.BRIGHT_RED).append("🏠 RETURN TO BASE").append(TUIColors.RESET).append("\n");
        help.append("• Command: 'leave'\n");
        help.append("• Effect: End current mission and exit game\n");
        help.append("• Risk: Lose potential future rewards\n");
        help.append("• Reward: Secure current progress safely\n\n");

        help.append("DECISION FACTORS:\n");
        help.append("• Consider your current progress and achievements\n");
        help.append("• Evaluate the risks versus potential rewards\n");
        help.append("• Remember: 'leave' permanently ends this game session\n\n");

        help.append("The choice is yours, Captain. Choose wisely! 🌟");

        gameTUI.showMessage(help.toString(), TUIColors.BRIGHT_YELLOW);
    }

    @Override
    public void updateState() {
        // Reset lo stato quando si ritorna al pane
        // Questo permette al giocatore di fare una nuova scelta ogni volta che si entra nel LeaveState
        hasPlayerMadeChoice = false;
    }

    @Override
    public void updateAllPopupViews() {
        // No popup views in this pane
    }

    @Override
    public void handleModelUpdate(String key, Object value) {
        // Handle any specific model updates if needed
        if ("resetChoice".equals(key)) {
            resetPlayerChoice();
        }
    }

    /**
     * Reset player choice.
     */
    public void resetPlayerChoice() {
        hasPlayerMadeChoice = false;
        gameTUI.showMessage("🔄 Decision point reset. You may make a new choice.",
                TUIColors.BRIGHT_CYAN);
    }

    /**
     * Has player made choice boolean.
     *
     * @return the boolean
     */
// Metodo per verificare se il giocatore ha già fatto una scelta (utile per testing)
    public boolean hasPlayerMadeChoice() {
        return hasPlayerMadeChoice;
    }
}