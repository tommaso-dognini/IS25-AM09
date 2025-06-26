package it.polimi.ingsw.is25am09.Client.TUI;

import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * The type Tui dialog helper.
 */
public class TUIDialogHelper {
    private static GlobalInputHandler inputHandler = GlobalInputHandler.getInstance();

    /**
     * Show error dialog.
     *
     * @param title   the title
     * @param message the message
     */
    public static void showErrorDialog(String title, String message) {
        TUIUtils.clearScreen();

        int width = 60;
        int height = 10;

        // Create space background
        System.out.println(TUIColors.SPACE_BLUE + "▒".repeat(80) + TUIColors.RESET);
        System.out.println();

        // Create dialog box
        System.out.println(TUIColors.BRIGHT_RED + TUIColors.BOLD +
                TUIUtils.centerText("ERROR", 80) + TUIColors.RESET);
        System.out.println();

        System.out.println(TUIColors.DOUBLE_TOP_LEFT +
                TUIColors.DOUBLE_HORIZONTAL.repeat(width - 2) +
                TUIColors.DOUBLE_TOP_RIGHT);

        System.out.println(TUIColors.DOUBLE_VERTICAL +
                TUIUtils.centerText(title, width - 2) +
                TUIColors.DOUBLE_VERTICAL);

        System.out.println(TUIColors.BOX_T_RIGHT +
                TUIColors.BOX_HORIZONTAL.repeat(width - 2) +
                TUIColors.BOX_T_LEFT);

        // Split message into lines
        String[] lines = message.split("\n");
        for (String line : lines) {
            if (line.length() > width - 4) {
                // Word wrap
                while (line.length() > width - 4) {
                    String part = line.substring(0, width - 4);
                    System.out.println(TUIColors.DOUBLE_VERTICAL + " " +
                            TUIUtils.padRight(part, width - 4) + " " +
                            TUIColors.DOUBLE_VERTICAL);
                    line = line.substring(width - 4);
                }
                if (!line.isEmpty()) {
                    System.out.println(TUIColors.DOUBLE_VERTICAL + " " +
                            TUIUtils.padRight(line, width - 4) + " " +
                            TUIColors.DOUBLE_VERTICAL);
                }
            } else {
                System.out.println(TUIColors.DOUBLE_VERTICAL + " " +
                        TUIUtils.centerText(line, width - 4) + " " +
                        TUIColors.DOUBLE_VERTICAL);
            }
        }

        System.out.println(TUIColors.BOX_T_RIGHT +
                TUIColors.BOX_HORIZONTAL.repeat(width - 2) +
                TUIColors.BOX_T_LEFT);

        System.out.println(TUIColors.DOUBLE_BOTTOM_LEFT +
                TUIColors.DOUBLE_HORIZONTAL.repeat(width - 2) +
                TUIColors.DOUBLE_BOTTOM_RIGHT);

        // Wait for input
        while (true) {
            String input = inputHandler.getInput();
            if (input != null) {
                break;
            }
            TUIUtils.sleep(50);
        }
    }

    /**
     * Show waiting dialog consumer.
     *
     * @param title          the title
     * @param message        the message
     * @param cancelCallback the cancel callback
     * @return the consumer
     */
    public static Consumer<Boolean> showWaitingDialog(String title, String message, Runnable cancelCallback) {
        AtomicBoolean dialogOpen = new AtomicBoolean(true);
        AtomicBoolean result = new AtomicBoolean(false);

        // Start animation thread
        Thread animationThread = new Thread(() -> {
            String[] spinnerChars = {"⠋", "⠙", "⠹", "⠸", "⠼", "⠴", "⠦", "⠧", "⠇", "⠏"};
            int spinnerIndex = 0;

            while (dialogOpen.get()) {
                TUIUtils.clearScreen();

                // Create waiting dialog
                System.out.println(TUIColors.COSMIC_CYAN + TUIColors.BOLD +
                        TUIUtils.centerText("MISSION CONTROL", 80) + TUIColors.RESET);
                System.out.println();

                int width = 50;

                System.out.println(TUIColors.DOUBLE_TOP_LEFT +
                        TUIColors.DOUBLE_HORIZONTAL.repeat(width - 2) +
                        TUIColors.DOUBLE_TOP_RIGHT);

                System.out.println(TUIColors.DOUBLE_VERTICAL +
                        TUIUtils.centerText(title, width - 2) +
                        TUIColors.DOUBLE_VERTICAL);

                System.out.println(TUIColors.BOX_T_RIGHT +
                        TUIColors.BOX_HORIZONTAL.repeat(width - 2) +
                        TUIColors.BOX_T_LEFT);

                System.out.println(TUIColors.DOUBLE_VERTICAL + " " +
                        TUIUtils.centerText(message, width - 4) + " " +
                        TUIColors.DOUBLE_VERTICAL);

                System.out.println(TUIColors.DOUBLE_VERTICAL + " " +
                        TUIUtils.centerText(TUIColors.BRIGHT_CYAN + spinnerChars[spinnerIndex] +
                                TUIColors.RESET + " Processing...", width - 4) + " " +
                        TUIColors.DOUBLE_VERTICAL);

                System.out.println(TUIColors.BOX_T_RIGHT +
                        TUIColors.BOX_HORIZONTAL.repeat(width - 2) +
                        TUIColors.BOX_T_LEFT);

                System.out.println(TUIColors.DOUBLE_VERTICAL +
                        TUIUtils.centerText("[Type 'cancel' to abort]", width - 2) +
                        TUIColors.DOUBLE_VERTICAL);

                System.out.println(TUIColors.DOUBLE_BOTTOM_LEFT +
                        TUIColors.DOUBLE_HORIZONTAL.repeat(width - 2) +
                        TUIColors.DOUBLE_BOTTOM_RIGHT);

                spinnerIndex = (spinnerIndex + 1) % spinnerChars.length;

                // Check for cancel input
                String input = inputHandler.getInput();
                if (input != null && input.equalsIgnoreCase("cancel")) {
                    result.set(false);
                    dialogOpen.set(false);
                    if (cancelCallback != null) {
                        cancelCallback.run();
                    }
                    break;
                }

                TUIUtils.sleep(150);
            }
        });

        animationThread.setDaemon(true);
        animationThread.start();

        return (success) -> {
            result.set(success);
            dialogOpen.set(false);
            try {
                animationThread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
    }

    /**
     * Show styled dialog boolean.
     *
     * @param title           the title
     * @param message         the message
     * @param primaryButton   the primary button
     * @param secondaryButton the secondary button
     * @return the boolean
     */
    public static boolean showStyledDialog(String title, String message, String primaryButton, String secondaryButton) {
        TUIUtils.clearScreen();

        int width = 60;

        // Create dialog
        System.out.println(TUIColors.GALAXY_PURPLE + TUIColors.BOLD +
                TUIUtils.centerText("GALAXY TRUCKER", 80) + TUIColors.RESET);
        System.out.println();

        System.out.println(TUIColors.DOUBLE_TOP_LEFT +
                TUIColors.DOUBLE_HORIZONTAL.repeat(width - 2) +
                TUIColors.DOUBLE_TOP_RIGHT);

        System.out.println(TUIColors.DOUBLE_VERTICAL +
                TUIUtils.centerText(title, width - 2) +
                TUIColors.DOUBLE_VERTICAL);

        System.out.println(TUIColors.BOX_T_RIGHT +
                TUIColors.BOX_HORIZONTAL.repeat(width - 2) +
                TUIColors.BOX_T_LEFT);

        // Message
        String[] lines = message.split("\n");
        for (String line : lines) {
            System.out.println(TUIColors.DOUBLE_VERTICAL + " " +
                    TUIUtils.centerText(line, width - 4) + " " +
                    TUIColors.DOUBLE_VERTICAL);
        }

        System.out.println(TUIColors.BOX_T_RIGHT +
                TUIColors.BOX_HORIZONTAL.repeat(width - 2) +
                TUIColors.BOX_T_LEFT);

        // Buttons
        String buttonText = "[1] " + primaryButton;
        if (secondaryButton != null) {
            buttonText += "    [2] " + secondaryButton;
        }

        System.out.println(TUIColors.DOUBLE_VERTICAL +
                TUIUtils.centerText(buttonText, width - 2) +
                TUIColors.DOUBLE_VERTICAL);

        System.out.println(TUIColors.DOUBLE_BOTTOM_LEFT +
                TUIColors.DOUBLE_HORIZONTAL.repeat(width - 2) +
                TUIColors.DOUBLE_BOTTOM_RIGHT);

        // Wait for input
        while (true) {
            String input = inputHandler.getInput();
            if (input != null) {
                if (input.equals("1")) {
                    return true;
                } else if (input.equals("2") && secondaryButton != null) {
                    return false;
                }
            }
            TUIUtils.sleep(50);
        }
    }
}