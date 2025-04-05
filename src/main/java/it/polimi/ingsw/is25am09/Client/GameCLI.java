package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.MessageType;

import java.util.ArrayList;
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

    private String currentPlayer;
    private int internalState;
    private GameState currentState;
    // in update viene passato ogni volta una mappa con gli elementi su cui devo effettuare i controlli
    // per le eccezioni
    private Map<String, Object> gameAttributes;



    public enum GameState {
        WAITING,
        ASSEMBLING,
        INHABITANTS_PLACING,
        DRAWING,
        TURN,
        ACTIVATE,
        CHECK_TURN,
        REWARD,
        END,
    }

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

        printHelp();
        printCurrentState();

        while (running) {
            System.out.print(playerName + "[" + currentState + "]> ");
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
                System.out.println("Current state: " + currentState);
                System.out.println("Current batch size: " + currentBatch.size());
                continue;
            }

            // solo per test
            if (input.equalsIgnoreCase("sendbatch")) {
                if (!currentBatch.isEmpty()) {
                    sendCurrentBatch();
                } else {
                    System.out.println("No batch commands to send");
                }
                continue;
            }

            // Processa il comando normale
            GameMessage message = commandProcessor.parseCommand(input);
            if (message != null) {
                processMessage(message);
            }
        }
    }

    public void processMessage(GameMessage message) {
        if (message == null) return;


        // QUI IMPLEMENTO IL CONTROLLO SULLE FUNZIONI (SE LANCIARE L'ECCEZIONE O NO)



        // Verifica se il comando è di cambio stato
        boolean isStateChangingCommand = isStateChangingCommand(message);

        // ALCUNI COMANDI NON LO SONO IN QUANTO DIPENDONO DA ALCUNI PARAMETRI
        // QUINDI DEVO FARE UN CONTROLLO PER OGNUNO DI ESSI QUI
        // NEL CASO SOVRASCRIVO isStateChangingCommand
        // UN ESEMPIO E' removeAstro, CHE CAMBIA STATO SOLO SE HO FINITO DI RIMUOVERE
        // IN QUEL CASO PASSO IL NUMERO DI PERSONE DA RIMUOVERE DAL GAME E DECREMENTO NEL CLIENT
        // QUANDO HO RIMOSSO L'ULTIMO SETTO A TRUE E MANDO IL BATCH

        // Se siamo in uno stato che accumula comandi in batch
        if (shouldUseBatch()) {
            // Aggiungi al batch corrente
            currentBatch.add(message);
            System.out.println("Command added to batch. Current batch size: " + currentBatch.size());

            // Se è un comando di cambio stato, inviamo il batch
            if (isStateChangingCommand) {
                sendCurrentBatch();
                // Aggiorna lo stato basato sul comando
                updateStateBasedOnCommand(message);
            }
        } else {
            // Invia il comando singolarmente
            messageHandler.handleMessage(message);

            // Se è un comando di cambio stato, aggiorniamo lo stato
            if (isStateChangingCommand) {
                updateStateBasedOnCommand(message);
            }
        }
    }

    private void sendCurrentBatch() {
        if (!currentBatch.isEmpty()) {
            System.out.println("Sending batch with " + currentBatch.size() + " commands...");
            messageHandler.handleBatchMessages(new ArrayList<>(currentBatch));
            currentBatch.clear();
        }
    }


    private boolean shouldUseBatch() {
        return switch (currentState) {
            case ASSEMBLING, INHABITANTS_PLACING, TURN, ACTIVATE -> true;
            case WAITING, DRAWING, CHECK_TURN, REWARD -> false;
        };
    }

    private boolean isStateChangingCommand(GameMessage message) {
        if (message == null || message.getMessageType() != MessageType.ACTION) {
            return false;
        }

        String action = message.getAction();
        if (action == null) return false;

        // tutti i comandi che mi fanno inviare il batch
        // a true solo quelli che lo fanno inviare sempre
        // se dipende da qualche condizione lo metto a false e lo controllo dopo (grazie all'oggetto mandato dal game)
        switch (action.toLowerCase()) {
            case "addplayer":
            case "startgame":
            case "pickcomponent":
            case "pickflippedcomponent":
            case "checkcardpile":
            case "movehourglass":
            case "finishassembling":
            case "startchecking":
            case "endchecking":
            case "finishplacinginhabitants":
            case "getfirstcard":
            case "decline":
            case "stopeffect":
            case "acceptreward":
            case "declinereward":
            case "choosebestship":
                return true;

            case "setbookedcomponent":
            case "pickcomponentfromshipboard":
            case "pickcomponentfrombookedcomponents":
            case "placecomponent":
            case "rotatehandlingcomponent":
            case "rotatehandlingcomponentntimes":
            case "rotateshipboardcomponent":
            case "rotateshipboardcomponentntimes":
            case "removecomponent":
            case "placeinhabitant":
            case "acceptenginepower":  // può aggiornare lo stato (usati tutti)
            case "declineenginepower":  // può aggiornare lo stato (usati tutti)
            case "declinefirepower":  // può aggiornare lo stato (usati tutti)
            case "acceptfirepower":  // può aggiornare lo stato (usati tutti)
            case "acceptpaymentandreward": // cambio internal state
            case "removeastro":  // può aggiornare lo stato (warzone e finito di rimuovere)
            case "accept": // può aggiornare lo stato (openspace), altrimenti cambio internal state (abandonedstation e smugglers)
            case "removeresources":
            case "addresources":
            case "chooseplanet":  // cambio internal state
            case "removerare": // può aggiornare lo stato (warzone e finito di rimuovere)
            case "removebatteryfromcomponent": // può aggiornare lo stato (smugglers e finito di rimuovere)
            case "declineshield": // può aggiornare lo stato (finito i colpi), altrimenti cambio internal state
            case "activateshield": // può aggiornare lo stato (finito i colpi), altrimenti cambio internal state
            case "rollshotdice": // possibile cambio internal state (finito di lanciare i dadi)
            case "rollmeteordice": // possibile cambio internal state (finito di lanciare i dadi)
            case "activatedoublecannon":  // possibile cambio stato (finiti i meteoriti), altrimenti cambio internal state
            case "declinedoublecannon": // possibile cambio stato (finiti i meteoriti), altrimenti cambio internal state
            case "removeaninhabitant": // può aggiornare lo stato (finito di rimuovere)
            case "applyeffect": // cambio internal state
            case "removebattery": // possibile cambio stato (finiti i meteoriti), altrimenti cambio internal state
                return false;

            default:
                // Handle unexpected values
                throw new IllegalArgumentException("Unknown action: " + action);
                // MANCANO I THROW DA IMPLEMENTARE
        }

    }

    // NONOSTANTE ARRIVI LA RISPOSTA DAL SERVER, AGGIORNO LO STATO PRIMA MANUALMENTE IN MODO DA LANCIARE ECCEZIONI
    // QUALORA L'UTENTE CONTINUASSE A MANDARE COMANDI PRIMA DELL'ARRIVO DELL'UPDATE

    // Aggiorna lo stato in base al comando inviato
    // se la funzione serviva solo a mandare i dati al server allora rimango nello stato attuale
    private void updateStateBasedOnCommand(GameMessage message) {
        if (message == null || message.getAction() == null) return;

        String action = message.getAction().toLowerCase();
        GameState oldState = currentState;

        switch (action) {
            case "addplayer":
                currentState = GameState.WAITING;
                break;

            case "startgame":
                currentState = GameState.ASSEMBLING;
                break;

            case "pickcomponent":
            case "pickflippedcomponent":
            case "checkcardpile":
            case "movehourglass":
            case "startchecking":
            case "endchecking":
                break;

            case "choosebestship":
                currentState = GameState.END;
                break;

            case "finishassembling":
                currentState = GameState.INHABITANTS_PLACING;
                break;

            case "finishplacinginhabitants":
                currentState = GameState.DRAWING;
                break;

            case "getfirstcard":
                currentState = GameState.TURN;
                break;

            case "decline":
            case "stopeffect":
            case "acceptreward":
            case "declinereward":
                currentState = GameState.CHECK_TURN;
        }

        if (oldState != currentState) {
            System.out.println("State changed: " + oldState + " -> " + currentState);
            printCurrentState();
        }
    }

    // Aggiorna lo stato in base alla risposta del server (update)
    public void updateStateFromServer(GameState newState) {
        if (newState != currentState) {
            // Invia eventuali comandi in batch prima di cambiare stato
            if (!currentBatch.isEmpty()) {
                sendCurrentBatch();
            }

            GameState oldState = currentState;
            currentState = newState;
            System.out.println("State changed from server: " + oldState + " -> " + currentState);
            printCurrentState();
        }
    }

    private void printCurrentState() {
        System.out.println("Current state: " + currentState);
        if (shouldUseBatch()) {
            System.out.println("This state uses batch commands. Commands will be accumulated and sent as a group.");
            System.out.println("Current batch size: " + currentBatch.size());
        } else {
            System.out.println("This state uses individual commands. Each command is sent immediately.");
        }
    }

    private void printHelp() {
        System.out.println("\n=== AVAILABLE COMMANDS ===");
        System.out.println("Game commands follow the exact format used in the game.");
        System.out.println("For example:");
        System.out.println("  startGame - Start the game");
        System.out.println("  pickComponent <gridX> <gridY> - Pick a component from grid");
        System.out.println("  placeComponent <x> <y> - Place component at coordinates");
        System.out.println("  finishAssembling <position> - Finish the assembling phase");
        System.out.println("  rotateHandlingComponent <clockwise> - Rotate current component");
        System.out.println("\nSpecial commands:");
        System.out.println("  debug - Show current state and batch information");
        System.out.println("  sendbatch - Force send current batch (for testing)");
        System.out.println("  help - Show this help");
        System.out.println("  exit - Quit the game");
        System.out.println();
    }

    public static void main(String[] args) {
        // Esempio di utilizzo con un handler che stampa a console
        // qui ci vanno socket o RMI
        GameCLI cli = new GameCLI(new ConsoleMessageHandler());
        cli.run();
    }
}