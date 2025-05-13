package it.polimi.ingsw.is25am09.Client;

import java.io.IOException;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class TerminalTitleScreen {
    // ANSI color codes (mantenuti come nell'originale)
    public static final String RESET = "\u001B[0m";
    public static final String BLACK = "\u001B[30m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";

    // Bright colors (mantenuti come nell'originale)
    public static final String BRIGHT_RED = "\u001B[91m";
    public static final String BRIGHT_GREEN = "\u001B[92m";
    public static final String BRIGHT_YELLOW = "\u001B[93m";
    public static final String BRIGHT_BLUE = "\u001B[94m";
    public static final String BRIGHT_PURPLE = "\u001B[95m";
    public static final String BRIGHT_CYAN = "\u001B[96m";
    public static final String BRIGHT_WHITE = "\u001B[97m";

    // Background colors (mantenuti come nell'originale)
    public static final String BG_BLACK = "\u001B[40m";
    public static final String BG_RED = "\u001B[41m";
    public static final String BG_GREEN = "\u001B[42m";
    public static final String BG_YELLOW = "\u001B[43m";
    public static final String BG_BLUE = "\u001B[44m";
    public static final String BG_PURPLE = "\u001B[45m";
    public static final String BG_CYAN = "\u001B[46m";
    public static final String BG_WHITE = "\u001B[47m";

    // Text styles (mantenuti come nell'originale)
    public static final String BOLD = "\u001B[1m";
    public static final String ITALIC = "\u001B[3m";
    public static final String UNDERLINE = "\u001B[4m";
    public static final String BLINK = "\u001B[5m";

    // Clear screen and cursor position (mantenuti come nell'originale)
    public static final String CLEAR = "\033[H\033[2J";
    public static final String CURSOR_HOME = "\033[H";

    private static final Random RANDOM = new Random();

    // CORRETTO: Titolo cambiato da "GalaxyTreasure" a "Galaxy Trucker"
    private static final String[] TITLE = {
            "   ________       .__                       __________                __                 ",
            "  /  _____/_____  |  | _____  ___  ___.__. \\__    ___/_______ __ ___/  |_  ___________ ",
            " /   \\  ___\\__  \\ |  | \\__  \\ \\  \\/  /|__| /    |   \\_  __ \\|  |  \\   __\\/  __  \\____ \\",
            " \\    \\_\\  \\/ __ \\|  |__/ __ \\_>    < |  | |    |    |  | \\/|  |  /|  | |  /_/  /  |_> >",
            "  \\______  (____  /____/____  /__/\\_ \\|__| |____|    |__|   |____/ |__| |______/|   __/",
            "         \\/     \\/          \\/      \\/                                          |__|   "
    };

    // MIGLIORATO: Nave spaziale più dettagliata e adatta al tema "Galaxy Trucker"
    private static final String[] SPACESHIP = {
            "           .---.           ",
            "          /     \\          ",
            "         /  __   \\         ",
            "         | |__|  |         ",
            "  .------'._____.'------.  ",
            " /      /|\\     /|\\      \\ ",
            "/      / | \\   / | \\      \\",
            "|______\\__|/___\\__|/______|",
            "|  ____  |  _  |  ____  |  ",
            "| |    | | | | | |    | |  ",
            "| |____| |_| |_| |____| |  ",
            "|________|   |__________|  ",
            "         /   \\             ",
            "        /     \\            ",
            "       /       \\           ",
            "      '._____..'           "
    };

    // MANTENUTI: Stelline (come nell'originale)
    private static final String[] SMALL_STARS = {
            "✦", "✧", "✬", "✭", "✮", "⋆", "★", "*", "."
    };

    // MIGLIORATO: Razzo con design più pulito
    private static final String[] ROCKET = {
            "    /\\    ",
            "   /  \\   ",
            "  |====|  ",
            "  |    |  ",
            "  |    |  ",
            " /|    |\\ ",
            "/_|____|_\\",
            "   ||||   "
    };

    // MIGLIORATO: Fiamme più dinamiche e dettagliate
    private static final String[] FLAMES = {
            "   ^  ^   ",
            " ^^    ^^ ",
            "  ^^^^^^  ",
            " ^      ^ "
    };

    // RISOLTO: Problema di stabilità nell'animazione
    private static final int SCREEN_WIDTH = 80;
    private static final int SCREEN_HEIGHT = 24;
    private static final int ANIMATION_DELAY = 80; // velocità animazione

    public static void displayTitleScreen() {
        try {
            // Clear the screen and prepare for animation
            System.out.print(CLEAR);
            System.out.flush();

            // Create a starry background
            char[][] screen = new char[SCREEN_HEIGHT][SCREEN_WIDTH];
            fillWithStars(screen);

            // Display the initial stars
            renderScreen(screen);
            TimeUnit.MILLISECONDS.sleep(500);

            // Animate the rocket flying up
            animateRocket();

            // Clear the screen again for the main title
            System.out.print(CLEAR);
            System.out.flush();
            TimeUnit.MILLISECONDS.sleep(300);

            // Display the title with glowing effect
            animateTitle();

            // After title animation, show the spaceship
            animateSpaceship();

            // Show the final screen with "Press ENTER to continue"
            System.out.print(CLEAR);
            System.out.flush();

            // Show stars
            fillWithStars(screen);
            renderScreen(screen);

            // Show the title
            displayColorfulTitle();

            // Show the spaceship
            displaySpaceship(40, 12);

            // Show the prompt
            System.out.println("\n\n\n");
            System.out.println(BRIGHT_CYAN + BOLD + "                      Press ENTER to start your adventure!" + RESET);
            System.out.flush();

            // Wait for user input to continue
            System.in.read();

        } catch (InterruptedException | IOException e) {
            e.printStackTrace();
        } finally {
            // Reset console
            System.out.print(RESET);
            System.out.flush();
        }
    }

    private static void fillWithStars(char[][] screen) {
        // CORRETTO: Problema di pulizia dello schermo iniziale
        for (int i = 0; i < screen.length; i++) {
            for (int j = 0; j < screen[0].length; j++) {
                screen[i][j] = ' ';
            }
        }

        // Add random stars (migliorato: distribuzione più controllata)
        for (int i = 0; i < 100; i++) {
            int x = RANDOM.nextInt(screen[0].length);
            int y = RANDOM.nextInt(screen.length);
            screen[y][x] = SMALL_STARS[RANDOM.nextInt(SMALL_STARS.length)].charAt(0);
        }
    }

    private static void renderScreen(char[][] screen) {
        StringBuilder sb = new StringBuilder();
        sb.append(CURSOR_HOME); // CORRETTO: Posizionamento iniziale del cursore

        for (int i = 0; i < screen.length; i++) {
            for (int j = 0; j < screen[0].length; j++) {
                // Random color for stars
                if (screen[i][j] != ' ') {
                    switch (RANDOM.nextInt(5)) { // CORRETTO: meno colori random per maggiore coerenza
                        case 0: sb.append(BRIGHT_CYAN); break;
                        case 1: sb.append(BRIGHT_WHITE); break;
                        case 2: sb.append(BRIGHT_YELLOW); break;
                        case 3: sb.append(WHITE); break;
                        case 4: sb.append(BRIGHT_BLUE); break;
                    }
                    sb.append(screen[i][j]).append(RESET);
                } else {
                    sb.append(' ');
                }
            }
            sb.append("\n");
        }

        System.out.print(sb.toString());
        System.out.flush();
    }

    private static void animateRocket() throws InterruptedException {
        int startY = 22;

        // MIGLIORATO: Renderizzazione e sincronizzazione migliorata
        for (int y = startY; y > -ROCKET.length; y--) {
            System.out.print(CLEAR);

            // Print stars
            char[][] screen = new char[SCREEN_HEIGHT][SCREEN_WIDTH];
            fillWithStars(screen);

            // Aggiungi il razzo e le fiamme direttamente nella griglia
            int rocketX = 35;
            int rocketY = y;

            // Disegna il razzo sulla griglia
            for (int i = 0; i < ROCKET.length; i++) {
                if (rocketY + i >= 0 && rocketY + i < SCREEN_HEIGHT) {
                    for (int j = 0; j < ROCKET[i].length(); j++) {
                        int screenX = rocketX + j;
                        if (screenX >= 0 && screenX < SCREEN_WIDTH && ROCKET[i].charAt(j) != ' ') {
                            screen[rocketY + i][screenX] = ROCKET[i].charAt(j);
                        }
                    }
                }
            }

            // Disegna le fiamme sulla griglia
            for (int i = 0; i < FLAMES.length; i++) {
                int flameY = rocketY + ROCKET.length + i;
                if (flameY >= 0 && flameY < SCREEN_HEIGHT) {
                    for (int j = 0; j < FLAMES[i].length(); j++) {
                        int screenX = rocketX + j;
                        if (screenX >= 0 && screenX < SCREEN_WIDTH && FLAMES[i].charAt(j) != ' ') {
                            screen[flameY][screenX] = FLAMES[i].charAt(j);
                        }
                    }
                }
            }

            // Renderizza lo schermo
            renderScreen(screen);

            // Aggiungi colori diretti per il razzo
            for (int i = 0; i < ROCKET.length; i++) {
                if (rocketY + i >= 0 && rocketY + i < SCREEN_HEIGHT) {
                    System.out.print("\033[" + (rocketY + i + 1) + ";" + (rocketX + 1) + "H");
                    System.out.print(BRIGHT_WHITE + ROCKET[i] + RESET);
                }
            }

            // Aggiungi colori diretti per le fiamme
            for (int i = 0; i < FLAMES.length; i++) {
                int flameY = rocketY + ROCKET.length + i;
                if (flameY >= 0 && flameY < SCREEN_HEIGHT) {
                    System.out.print("\033[" + (flameY + 1) + ";" + (rocketX + 1) + "H");
                    // Alternate colors for flames
                    String flameColor = (i % 2 == 0) ? BRIGHT_RED : BRIGHT_YELLOW;
                    System.out.print(flameColor + FLAMES[i] + RESET);
                }
            }

            System.out.flush();
            TimeUnit.MILLISECONDS.sleep(ANIMATION_DELAY);
        }
    }

    private static void animateTitle() throws InterruptedException {
        // MIGLIORATO: Effetto "fade in" del titolo
        String[] colors = {BLUE, PURPLE, BRIGHT_BLUE, BRIGHT_PURPLE, BRIGHT_CYAN};

        for (int brightness = 0; brightness < colors.length; brightness++) {
            System.out.print(CLEAR);

            // Print stars
            char[][] screen = new char[SCREEN_HEIGHT][SCREEN_WIDTH];
            fillWithStars(screen);
            renderScreen(screen);

            String titleColor = colors[brightness];

            // Posiziona il titolo centralmente (corretto: era sbilanciato)
            int startY = (SCREEN_HEIGHT - TITLE.length) / 2;
            for (int i = 0; i < TITLE.length; i++) {
                System.out.print("\033[" + (startY + i + 1) + ";1H");
                System.out.println(titleColor + BOLD + TITLE[i] + RESET);
            }

            System.out.flush();
            TimeUnit.MILLISECONDS.sleep(300);
        }

        // MIGLIORATO: Effetto shimmering più coerente e dinamico
        for (int i = 0; i < 8; i++) {
            String titleColor;
            if (i % 2 == 0) {
                titleColor = BRIGHT_CYAN;
            } else {
                titleColor = BRIGHT_BLUE;
            }

            // Posiziona il titolo centralmente
            int startY = (SCREEN_HEIGHT - TITLE.length) / 2;
            for (int j = 0; j < TITLE.length; j++) {
                System.out.print("\033[" + (startY + j + 1) + ";1H");
                System.out.println(titleColor + BOLD + TITLE[j] + RESET);
            }

            System.out.flush();
            TimeUnit.MILLISECONDS.sleep(200);
        }
    }

    private static void animateSpaceship() throws InterruptedException {
        // MIGLIORATO: Animazione della nave che entra in scena
        int targetX = 40; // Centro

        for (int x = SCREEN_WIDTH; x > targetX; x -= 2) { // Muovi 2 posizioni alla volta (più fluido)
            System.out.print(CLEAR);

            // Print stars
            char[][] screen = new char[SCREEN_HEIGHT][SCREEN_WIDTH];
            fillWithStars(screen);
            renderScreen(screen);

            // Print title
            displayColorfulTitle();

            // Print spaceship
            displaySpaceship(x, 12);

            System.out.flush();
            TimeUnit.MILLISECONDS.sleep(ANIMATION_DELAY);
        }

        // Aggiungi un piccolo movimento oscillante per dare più vita alla nave
        for (int i = 0; i < 6; i++) {
            int offsetY = (i % 2 == 0) ? 1 : -1;

            System.out.print(CLEAR);

            // Print stars
            char[][] screen = new char[SCREEN_HEIGHT][SCREEN_WIDTH];
            fillWithStars(screen);
            renderScreen(screen);

            // Print title
            displayColorfulTitle();

            // Print spaceship with slight vertical movement
            displaySpaceship(targetX, 12 + offsetY);

            System.out.flush();
            TimeUnit.MILLISECONDS.sleep(150);
        }

        // Hold position for a moment
        TimeUnit.MILLISECONDS.sleep(500);
    }

    private static void displayColorfulTitle() {
        // MIGLIORATO: Posizionamento corretto del titolo
        int startY = (SCREEN_HEIGHT - TITLE.length) / 2;
        for (int i = 0; i < TITLE.length; i++) {
            System.out.print("\033[" + (startY + i + 1) + ";1H");

            String color;
            switch (i % 3) {
                case 0: color = BRIGHT_CYAN; break;
                case 1: color = BRIGHT_BLUE; break;
                default: color = BRIGHT_PURPLE; break;
            }
            System.out.println(color + BOLD + TITLE[i] + RESET);
        }
    }

    private static void displaySpaceship(int x, int y) {
        // MIGLIORATO: Rendering nave con colori più coerenti
        for (int i = 0; i < SPACESHIP.length; i++) {
            // Calcola la posizione corretta per centrare la nave orizzontalmente
            int adjustedX = x - SPACESHIP[i].length() / 2;

            // Assicurati che la nave sia dentro i limiti dello schermo
            if (y + i < 0 || y + i >= SCREEN_HEIGHT || adjustedX < 0) {
                continue;
            }

            System.out.print("\033[" + (y + i + 1) + ";" + (adjustedX + 1) + "H");

            // Colori migliorati per la nave
            StringBuilder coloredShip = new StringBuilder();
            for (int j = 0; j < SPACESHIP[i].length(); j++) {
                char c = SPACESHIP[i].charAt(j);
                if (c != ' ') {
                    // Usa uno schema di colori più consistente
                    if (c == '/' || c == '\\' || c == '.' || c == '\'') {
                        coloredShip.append(BRIGHT_CYAN); // Contorni
                    } else if (c == '|' || c == '_') {
                        coloredShip.append(BRIGHT_BLUE); // Struttura
                    } else {
                        coloredShip.append(BRIGHT_WHITE); // Dettagli
                    }
                    coloredShip.append(c).append(RESET);
                } else {
                    coloredShip.append(c);
                }
            }
            System.out.print(coloredShip.toString());
        }
    }

    // Call this method to display the title screen
    public static void main(String[] args) {
        displayTitleScreen();
        System.out.println("\nGalaxy Trucker starting..."); // CORRETTO: nome del gioco
    }
}