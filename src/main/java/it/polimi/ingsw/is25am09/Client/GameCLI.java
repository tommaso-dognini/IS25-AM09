package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.Socket.JsonLayer.GameMessage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;


public class GameCLI {
    private final CommandProcessor commandProcessor;
    private String playerName;
    private boolean running;
    private final MessageHandler messageHandler;
    private List<GameMessage> currentBatch;

    // variabili di stato (mandate dal game per aggiornamento)
    private String currentCard;
    private String currentPlayer;
    private int internalState;
    private GameState currentState;
    public enum GameState {
        WAITING,
        ASSEMBLING,
        SHIP_CHECKING,
        INHABITANTS_PLACING,
        DRAWING,
        TURN,
        ACTIVATE,
        CHECK_TURN,
        REWARD
    }

    // Map of valid actions for each game state
    private final Map<GameState, List<String>> validActionsPerState;

    // gestisce i messaggi, sarà passato nel costruttore (RMI o socket, ognuno lo implementa in modo diverso)
    public interface MessageHandler {
        void handleMessage(GameMessage message);
        void handleBatchMessages(List<GameMessage> messages);
    }

    public GameCLI(MessageHandler messageHandler) {
        this.commandProcessor = new CommandProcessor();
        this.messageHandler = messageHandler;
        this.running = false;
        this.currentState = GameState.WAITING;
        this.currentBatch = new ArrayList<>();
        this.validActionsPerState = initValidActionsPerState();
    }

    /**
     * Initialize valid actions for each game state
     */
    private Map<GameState, List<String>> initValidActionsPerState() {
        Map<GameState, List<String>> validActions = new HashMap<>();

        // WAITING state actions
        List<String> waitingActions = new ArrayList<>();
        waitingActions.add("addPlayer");
        waitingActions.add("startGame");
        validActions.put(GameState.WAITING, waitingActions);

        // ASSEMBLING state actions
        List<String> assemblingActions = new ArrayList<>();
        assemblingActions.add("setBookedComponent");
        assemblingActions.add("placeComponent");
        assemblingActions.add("pickComponent");
        assemblingActions.add("throwComponent");
        assemblingActions.add("throwComponentInCoordinates");
        assemblingActions.add("pickComponentFromShipBoard");
        assemblingActions.add("pickComponentFromBookedComponents");
        assemblingActions.add("rotateHandlingComponent");
        assemblingActions.add("rotateHandlingComponentNTimes");
        assemblingActions.add("rotateShipBoardComponent");
        assemblingActions.add("rotateShipBoardComponentNTimes");
        assemblingActions.add("checkCardPile");
        assemblingActions.add("moveHourGlass");
        assemblingActions.add("finishAssembling");
        validActions.put(GameState.ASSEMBLING, assemblingActions);

        // SHIP_CHECKING state actions
        List<String> shipCheckingActions = new ArrayList<>();
        shipCheckingActions.add("startChecking");
        shipCheckingActions.add("removeComponent");
        shipCheckingActions.add("endChecking");
        validActions.put(GameState.SHIP_CHECKING, shipCheckingActions);

        // INHABITANTS_PLACING state actions
        List<String> inhabitantsPlacingActions = new ArrayList<>();
        inhabitantsPlacingActions.add("placeInhabitant");
        inhabitantsPlacingActions.add("finishPlacingInhabitants");
        validActions.put(GameState.INHABITANTS_PLACING, inhabitantsPlacingActions);

        // DRAWING state actions
        List<String> drawingActions = new ArrayList<>();
        drawingActions.add("getFirstCard");
        validActions.put(GameState.DRAWING, drawingActions);

        // TURN state actions
        List<String> turnActions = new ArrayList<>();
        turnActions.add("acceptPaymentAndReward");
        turnActions.add("removeAstro");
        turnActions.add("decline");
        turnActions.add("accept");
        turnActions.add("stopEffect");
        turnActions.add("removeResources");
        turnActions.add("addResources");
        turnActions.add("choosePlanet");
        turnActions.add("removeBatteryFromComponent");
        turnActions.add("removeRare");
        turnActions.add("rollShotDice");
        turnActions.add("declineShield");
        turnActions.add("activateShield");
        turnActions.add("rollMeteorDice");
        turnActions.add("activateDoubleCannon");
        turnActions.add("declineDoubleCannon");
        turnActions.add("acceptReward");
        turnActions.add("declineReward");
        turnActions.add("removeAnInhabitant");
        turnActions.add("removeBattery");
        turnActions.add("applyEffect");
        validActions.put(GameState.TURN, turnActions);

        // ACTIVATE state actions
        List<String> activateActions = new ArrayList<>();
        activateActions.add("acceptEnginePower");
        activateActions.add("declineEnginePower");
        activateActions.add("acceptFirePower");
        activateActions.add("declineFirePower");
        validActions.put(GameState.ACTIVATE, activateActions);

        // CHECK_TURN state actions
        List<String> checkTurnActions = new ArrayList<>();
        checkTurnActions.add("checkTurn");
        validActions.put(GameState.CHECK_TURN, checkTurnActions);

        // REWARD state actions
        List<String> rewardActions = new ArrayList<>();
        rewardActions.add("chooseBestShip");
        validActions.put(GameState.REWARD, rewardActions);

        return validActions;
    }

    // stampa i messaggi a console (per debug)
    public static class ConsoleMessageHandler implements MessageHandler {
        @Override
        public void handleMessage(GameMessage message) {
            System.out.println("[DEBUG] Message created: " + message);
        }

        @Override
        public void handleBatchMessages(List<GameMessage> messages) {
            System.out.println("[DEBUG] Batch with " + messages.size() + " messages created");
            for (GameMessage message : messages) {
                System.out.println("[DEBUG]   - " + message);
            }
        }
    }

    public void initialize() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== GALAXY TRUCKER GAME CLI ===");
        System.out.print("Enter your player name: ");
        playerName = scanner.nextLine().trim();

        if (playerName.isEmpty()) {
            System.err.println("Player name cannot be empty");
            return;
        }

        // Imposta il playerName nel command processor
        commandProcessor.setPlayerName(playerName);

        // Invia il messaggio di aggiunta del giocatore
        GameMessage addPlayerMessage = commandProcessor.createAddPlayerMessage(playerName);
        messageHandler.handleMessage(addPlayerMessage);

        System.out.println("Player name set to: " + playerName);
        running = true;
    }

    public void run() {
        if (!running) {
            initialize();
            if (!running) return;
        }

        Scanner scanner = new Scanner(System.in);

        while (running) {
            printHelp();
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("exit")) {
                running = false;
                if (!currentBatch.isEmpty()) {
                    sendCurrentBatch();
                }
                GameMessage quitMessage = commandProcessor.createQuitGameMessage(playerName);
                messageHandler.handleMessage(quitMessage);
                System.out.println("Goodbye!");
                continue;
            }

            if (input.equalsIgnoreCase("help")) {
                printHelp();
                continue;
            }

            if (input.equalsIgnoreCase("debug")) {
                printDebugInfo();
                continue;
            }

            if (input.equalsIgnoreCase("sendbatch")) {
                sendCurrentBatch();
                continue;
            }

            // Processa il comando normale
            GameMessage message = commandProcessor.parseCommand(input);
            if (message != null) {
                processMessage(message);
            }
        }
    }

    /**
     * Processes a message, checking if it's valid for the current game state, player,
     * and internal state before sending it to the server.
     *
     * @param message The GameMessage to process
     */
    public void processMessage(GameMessage message) {
        if (message == null) return;

        String action = message.getAction();

        // Check if action is valid for current state
        if (!isActionValidForCurrentState(action)) {
            System.err.println("Action '" + action + "' is not valid in the " + currentState + " state!");
            return;
        }

        // Check if current player for states that require it
        if (currentState != GameState.WAITING &&
                currentState != GameState.ASSEMBLING &&
                currentState != GameState.SHIP_CHECKING &&
                currentState != GameState.INHABITANTS_PLACING) {

            if (!message.getPlayerName().equals(currentPlayer)) {
                System.err.println("It's not your turn! Current player is: " + currentPlayer);
                return;
            }
        }

        // Additional validation for TURN state based on internalState
        if (currentState == GameState.TURN) {
            boolean isValid = validateTurnStateAction(action);
            if (!isValid) {
                System.err.println("Action '" + action + "' is not valid with the current internal state: " + internalState);
                return;
            }
        }

        // Additional validation for ACTIVATE state
        if (currentState == GameState.ACTIVATE) {
            boolean isValid = validateActivateStateAction(action);
            if (!isValid) {
                System.err.println("Action '" + action + "' is not valid with the current internal state: " + internalState);
                return;
            }
        }

        // Special case for batch handling of rotations
        if (action.contains("rotate")) {
            // Rotation commands can be batched
            currentBatch.add(message);
        } else {
            // If non-rotation command, send any batched rotation commands first
            if (!currentBatch.isEmpty()) {
                sendCurrentBatch();
            }

            // Send the current message
            messageHandler.handleMessage(message);
        }
    }

    /**
     * Validates if an action is valid for the current internal state in TURN state
     *
     * @param action The action to validate
     * @return true if the action is valid for the current internal state
     */
    private boolean validateTurnStateAction(String action) {
        switch (internalState) {
            case 0:
                // Card's initial state, most card functions are valid here
                return true;
            case 1:
                // For many cards this is accepting/declining
                return action.equals("accept") || action.equals("decline") ||
                        action.equals("acceptPaymentAndReward") || action.equals("stopEffect");
            case 2:
                // For cards like AbandonedShip this is for removing crew
                return action.equals("removeAstro") || action.equals("accept") || action.equals("decline");
            case 3:
                // For cards like Smugglers this is for resources or battery removal
                return action.equals("removeResources") || action.equals("removeBatteryFromComponent") ||
                        action.equals("removeRare") || action.equals("removeBattery");
            case 4:
                // For cards like MeteorShower/Pirates this is rolling dice
                return action.equals("rollShotDice") || action.equals("rollMeteorDice") ||
                        action.equals("acceptReward") || action.equals("declineReward") ||
                        action.equals("addResources") || action.equals("removeResources");
            case 5:
                // For MeteorShower/Pirates this is shield activation
                return action.equals("activateShield") || action.equals("declineShield");
            case 6:
                // For MeteorShower this is component removal or effect application
                return action.equals("applyEffect") || action.equals("activateDoubleCannon") ||
                        action.equals("declineDoubleCannon");
            case -5:
                // Battery removal state
                return action.equals("removeBattery");
            default:
                // For any other internal state, allow general actions
                return true;
        }
    }

    /**
     * Validates if an action is valid for the current internal state in ACTIVATE state
     *
     * @param action The action to validate
     * @return true if the action is valid for the current internal state
     */
    private boolean validateActivateStateAction(String action) {
        switch (internalState) {
            case 0:
                // For engine power activation/decline
                return action.equals("acceptEnginePower") || action.equals("declineEnginePower");
            case 1:
                // For fire power activation/decline
                return action.equals("acceptFirePower") || action.equals("declineFirePower");
            case -5:
                // Battery removal state
                return action.equals("removeBattery");
            default:
                // For any other internal state, allow general activate actions
                return true;
        }
    }

    /**
     * Checks if an action is valid for the current game state
     *
     * @param action The action to check
     * @return true if the action is valid for the current state
     */
    private boolean isActionValidForCurrentState(String action) {
        List<String> validActions = validActionsPerState.get(currentState);
        if (validActions == null) {
            return false;
        }

        return validActions.contains(action);
    }

    private void sendCurrentBatch() {
        if (!currentBatch.isEmpty()) {
            System.out.println("Sending batch with " + currentBatch.size() + " commands...");
            messageHandler.handleBatchMessages(new ArrayList<>(currentBatch));
            currentBatch.clear();
        }
    }

    /**
     * Prints help information based on the current game state and internal state
     */
    private void printHelp() {
        System.out.println("\n=== GALAXY TRUCKER ===");
        System.out.println("Current state: " + currentState);
        System.out.println("Internal state: " + internalState);

        if (currentPlayer != null && !currentPlayer.isEmpty()) {
            System.out.println("Current player: " + currentPlayer);
            if (currentPlayer.equals(playerName)) {
                System.out.println("IT'S YOUR TURN!");
            } else {
                System.out.println("Waiting for " + currentPlayer + " to make a move...");
            }
        }

        if (currentCard != null && !currentCard.isEmpty()) {
            System.out.println("Current card: " + currentCard);
        }

        System.out.println("\n=== AVAILABLE COMMANDS ===");
        System.out.println("Commands available in the current state:");

        List<String> validActions = validActionsPerState.get(currentState);
        if (validActions != null) {
            // Filter actions based on internal state for TURN and ACTIVATE states
            List<String> filteredActions = validActions;

            if (currentState == GameState.TURN) {
                filteredActions = filterTurnStateActions(validActions);
            } else if (currentState == GameState.ACTIVATE) {
                filteredActions = filterActivateStateActions(validActions);
            }

            for (String action : filteredActions) {
                String syntax = commandProcessor.getCommandSyntax().get(action.toLowerCase());
                if (syntax != null) {
                    System.out.println("  " + syntax);
                }
            }
        }

        // Special case for battery removal state
        if (internalState == -5) {
            System.out.println("  removeBattery <x> <y> - Remove a battery from a component at the specified coordinates");
        }

        // Display context-specific help based on current state and card
        printContextHelp();

        System.out.println("\nSpecial commands:");
        System.out.println("  debug - Show current state and batch information");
        System.out.println("  sendbatch - Force send current batch (for testing)");
        System.out.println("  help - Show this help");
        System.out.println("  exit - Quit the game");
        System.out.println();
    }

    /**
     * Filters actions available in the TURN state based on the current internal state
     *
     * @param actions The list of actions available in the TURN state
     * @return The filtered list of actions
     */
    private List<String> filterTurnStateActions(List<String> actions) {
        List<String> filtered = new ArrayList<>();

        switch (internalState) {
            case 0:
                // Initial state, most actions may be valid depending on card
                return actions;
            case 1:
                // Accept/decline state
                for (String action : actions) {
                    if (action.equals("accept") || action.equals("decline") ||
                            action.equals("acceptPaymentAndReward") || action.equals("stopEffect")) {
                        filtered.add(action);
                    }
                }
                break;
            case 2:
                // Remove crew state (e.g., AbandonedShip)
                for (String action : actions) {
                    if (action.equals("removeAstro") || action.equals("accept") || action.equals("decline")) {
                        filtered.add(action);
                    }
                }
                break;
            case 3:
                // Resource removal state (e.g., Smugglers)
                for (String action : actions) {
                    if (action.equals("removeResources") || action.equals("removeBatteryFromComponent") ||
                            action.equals("removeRare") || action.equals("removeBattery")) {
                        filtered.add(action);
                    }
                }
                break;
            case 4:
                // Dice rolling state (e.g., MeteorShower/Pirates)
                for (String action : actions) {
                    if (action.equals("rollShotDice") || action.equals("rollMeteorDice") ||
                            action.equals("acceptReward") || action.equals("declineReward") ||
                            action.equals("addResources") || action.equals("removeResources")) {
                        filtered.add(action);
                    }
                }
                break;
            case 5:
                // Shield activation state
                for (String action : actions) {
                    if (action.equals("activateShield") || action.equals("declineShield")) {
                        filtered.add(action);
                    }
                }
                break;
            case 6:
                // Double cannon activation or effect application state
                for (String action : actions) {
                    if (action.equals("applyEffect") || action.equals("activateDoubleCannon") ||
                            action.equals("declineDoubleCannon")) {
                        filtered.add(action);
                    }
                }
                break;
            case -5:
                // Battery removal state
                for (String action : actions) {
                    if (action.equals("removeBattery")) {
                        filtered.add(action);
                    }
                }
                break;
            default:
                // Default behavior for any other internal state
                return actions;
        }

        return filtered;
    }

    /**
     * Filters actions available in the ACTIVATE state based on the current internal state
     *
     * @param actions The list of actions available in the ACTIVATE state
     * @return The filtered list of actions
     */
    private List<String> filterActivateStateActions(List<String> actions) {
        List<String> filtered = new ArrayList<>();

        switch (internalState) {
            case 0:
                // Engine power activation state
                for (String action : actions) {
                    if (action.equals("acceptEnginePower") || action.equals("declineEnginePower")) {
                        filtered.add(action);
                    }
                }
                break;
            case 1:
                // Fire power activation state
                for (String action : actions) {
                    if (action.equals("acceptFirePower") || action.equals("declineFirePower")) {
                        filtered.add(action);
                    }
                }
                break;
            case -5:
                // Battery removal state
                for (String action : actions) {
                    if (action.equals("removeBattery")) {
                        filtered.add(action);
                    }
                }
                break;
            default:
                // Default behavior for any other internal state
                return actions;
        }

        return filtered;
    }

    /**
     * Prints context-specific help based on current state and card
     */
    private void printContextHelp() {
        if (currentCard != null && !currentCard.isEmpty()) {
            if (currentState == GameState.TURN) {
                switch (currentCard) {
                    case "AbandonedShip":
                        if (internalState == 0) {
                            System.out.println("\nAbandonedShip Card: You can accept payment and reward or decline.");
                        } else if (internalState == 2) {
                            System.out.println("\nAbandonedShip Card: You need to remove crew members. Use 'removeAstro' command.");
                        }
                        break;
                    case "AbandonedStation":
                        if (internalState == 0) {
                            System.out.println("\nAbandonedStation Card: You can accept or decline the card.");
                        } else if (internalState == 1) {
                            System.out.println("\nAbandonedStation Card: You can add/remove resources and stop the effect.");
                        }
                        break;
                    case "MeteorShower":
                        if (internalState == 0) {
                            System.out.println("\nMeteorShower Card: Roll dice for each meteor.");
                        } else if (internalState == 1) {
                            System.out.println("\nMeteorShower Card: Apply effect for each meteor.");
                        } else if (internalState == 2) {
                            System.out.println("\nMeteorShower Card: You can activate or decline shield.");
                        } else if (internalState == 3) {
                            System.out.println("\nMeteorShower Card: You can activate or decline double cannon.");
                        }
                        break;
                    case "Pirates":
                    case "Slavers":
                    case "Smugglers":
                        if (internalState == 0) {
                            System.out.println("\n" + currentCard + " Card: Attack result will be calculated.");
                        } else if (internalState == 4) {
                            System.out.println("\n" + currentCard + " Card: You can accept or decline reward.");
                        }
                        break;
                    case "Planets":
                        if (internalState == 0) {
                            System.out.println("\nPlanets Card: Choose a planet or decline.");
                        } else if (internalState == 2) {
                            System.out.println("\nPlanets Card: You can add/remove resources and stop the effect.");
                        }
                        break;
                    case "WarZone":
                        System.out.println("\nWarZone Card: Follow instructions for the current penalty line.");
                        break;
                }
            } else if (currentState == GameState.ACTIVATE) {
                if (internalState == 0) {
                    System.out.println("\nYou need to accept or decline engine power for each engine.");
                } else if (internalState == 1) {
                    System.out.println("\nYou need to accept or decline fire power for each cannon.");
                }
            }
        }

        if (internalState == -5) {
            System.out.println("\nYou need to remove a battery to activate a component. Choose an energy holder.");
        }
    }

    /**
     * Prints debug information about the current game state
     */
    private void printDebugInfo() {
        System.out.println("\n=== DEBUG INFO ===");
        System.out.println("Player name: " + playerName);
        System.out.println("Current state: " + currentState);
        System.out.println("Current player: " + currentPlayer);
        System.out.println("Current card: " + currentCard);
        System.out.println("Internal state: " + internalState);
        System.out.println("Batch commands: " + currentBatch.size());

        if (!currentBatch.isEmpty()) {
            System.out.println("Batch contents:");
            for (GameMessage message : currentBatch) {
                System.out.println("  - " + message);
            }
        }
        System.out.println();
    }

    // Setter methods for game state updates
    public void setCurrentCard(String currentCard) {
        this.currentCard = currentCard;
    }

    public void setCurrentPlayer(String currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    public void setInternalState(int internalState) {
        this.internalState = internalState;
    }

    public void setCurrentState(GameState currentState) {
        this.currentState = currentState;
    }

    public static void main(String[] args) {
        // Esempio di utilizzo con un handler che stampa a console
        // qui ci vanno socket o RMI
        GameCLI cli = new GameCLI(new ConsoleMessageHandler());
        cli.run();
    }
}