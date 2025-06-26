package it.polimi.ingsw.is25am09.Client.TUI;

import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

/**
 * The type Tui login dialog.
 */
public class TUILoginDialog {

    private final GlobalInputHandler globalInputHandler;

    /**
     * Instantiates a new Tui login dialog.
     *
     * @param globalInputHandler the global input handler
     */
// NUOVO COSTRUTTORE: Accetta GlobalInputHandler
    public TUILoginDialog(GlobalInputHandler globalInputHandler) {
        this.globalInputHandler = globalInputHandler;
    }

    /**
     * Show and wait string.
     *
     * @return the string
     */
    public String showAndWait() {
        displayLoginScreen();

        // RIMUOVI: Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print(TUIColors.COSMIC_CYAN + "Enter astronaut name: " + TUIColors.RESET);
            System.out.flush();
            TUIUtils.showCursor();

            // MODIFICA: Usa GlobalInputHandler invece di scanner.nextLine()
            String input = waitForInput();

            if (input.isEmpty()) {
                showError("Astronaut name cannot be empty!");
                continue;
            }

            if (input.equalsIgnoreCase("abort") || input.equalsIgnoreCase("exit")) {
                return null;
            }

            return input;
        }
    }

    // NUOVO METODO: Aspetta input dal GlobalInputHandler
    private String waitForInput() {
        String input = null;
        while (input == null) {
            try {
                input = globalInputHandler.getInput();
                if (input != null) {
                    return input.trim();
                }
                Thread.sleep(100); // Polling
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return "";
            }
        }
        return "";
    }

    private void displayLoginScreen() {
        TUIUtils.clearScreen();
        TUIUtils.hideCursor();

        // Title senza animazioni
        System.out.println();
        System.out.println(TUIColors.STELLAR_YELLOW + TUIColors.BOLD +
                TUIUtils.centerText("GALAXY TRUCKER", 80) + TUIColors.RESET);
        System.out.println(TUIColors.COSMIC_CYAN +
                TUIUtils.centerText("═══════════════", 80) + TUIColors.RESET);
        System.out.println();

        // Space-themed border statico
        int width = 50;
        int startCol = (80 - width) / 2;

        // Top border with stars
        System.out.print(" ".repeat(startCol));
        System.out.println(TUIColors.BRIGHT_CYAN + "★" +
                TUIColors.DOUBLE_HORIZONTAL.repeat(width - 2) +
                "★" + TUIColors.RESET);

        // Login box
        System.out.print(" ".repeat(startCol));
        System.out.println(TUIColors.DOUBLE_VERTICAL +
                TUIUtils.centerText("ASTRONAUT REGISTRATION", width - 2) +
                TUIColors.DOUBLE_VERTICAL);

        System.out.print(" ".repeat(startCol));
        System.out.println(TUIColors.BOX_T_RIGHT +
                TUIColors.BOX_HORIZONTAL.repeat(width - 2) +
                TUIColors.BOX_T_LEFT);

        System.out.print(" ".repeat(startCol));
        System.out.println(TUIColors.DOUBLE_VERTICAL + " " +
                TUIUtils.centerText("Enter your name to begin your", width - 4) + " " +
                TUIColors.DOUBLE_VERTICAL);

        System.out.print(" ".repeat(startCol));
        System.out.println(TUIColors.DOUBLE_VERTICAL + " " +
                TUIUtils.centerText("cosmic adventure!", width - 4) + " " +
                TUIColors.DOUBLE_VERTICAL);

        System.out.print(" ".repeat(startCol));
        System.out.println(TUIColors.BOX_T_RIGHT +
                TUIColors.BOX_HORIZONTAL.repeat(width - 2) +
                TUIColors.BOX_T_LEFT);

        // Commands
        System.out.print(" ".repeat(startCol));
        System.out.println(TUIColors.DOUBLE_VERTICAL + " " +
                TUIUtils.centerText(TUIColors.BRIGHT_GREEN + "Commands: 'abort' to exit" + TUIColors.RESET, width - 4) + " " +
                TUIColors.DOUBLE_VERTICAL);

        // Bottom border
        System.out.print(" ".repeat(startCol));
        System.out.println(TUIColors.BRIGHT_CYAN + "★" +
                TUIColors.DOUBLE_HORIZONTAL.repeat(width - 2) +
                "★" + TUIColors.RESET);

        System.out.println();
    }

    private void showError(String message) {
        System.out.println();
        System.out.println(TUIColors.BRIGHT_RED + TUIColors.BOLD +
                "⚠ " + message + TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_YELLOW + "Please try again..." + TUIColors.RESET);
    }
}