package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;
import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Controller.CommandFactory;
import it.polimi.ingsw.is25am09.Controller.CommandHistory;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Game.ObserverManager;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;

public class GameController {
    private final GameInterface game;
    private final CommandHistory commandHistory;
    private Thread commandExecutor;
    private volatile boolean running;
    private int playersFinishedAssembling;
    private static GameController instance;

    public GameController() {
        this.game = new Game();
        this.commandHistory = new CommandHistory();
        this.commandExecutor = null;
        this.running = true;
        this.playersFinishedAssembling = 0;
    }

    public static synchronized GameController getInstance() {
        if (instance == null) {
            instance = new GameController();
        }
        return instance;
    }

    // ESEMPIO DI COME GESTIRE NELLE SOCKET.
    // per inviare la risposta ho gli id dentro a ogni comando (oppure dentro al batch)

//    public class SocketHandler {
//        private GameController gameController;
//        private Serializer serializer;
//        private BatchSupport batchSupport;
//
//        public SocketHandler(GameController gameController) {
//            this.gameController = gameController;
//            this.serializer = new Serializer();
//            this.batchSupport = new BatchSupport();
//        }
//
//        /**
//         * Gestisce un messaggio ricevuto dal client
//         */
//        public void handleMessage(String jsonString) {
//            try {
//                if (batchSupport.isBatchMessage(jsonString)) {
//                    // È un array di messaggi
//                    List<GameMessage> messages = batchSupport.deserializeBatch(jsonString);
//
//                    // Processa ogni messaggio nella lista
//                    for (GameMessage message : messages) {
//                        gameController.createAndAddToPileCommand(message);
//                    }
//                } else {
//                    // È un singolo messaggio
//                    GameMessage message = serializer.deserializeMessage(jsonString);
//                    gameController.createAndAddToPileCommand(message);
//                }
//            } catch (IOException e) {
//                System.err.println("Errore nella deserializzazione del messaggio: " + e.getMessage());
//            }
//        }
//
//        /**
//         * Esempio di creazione di un batch dal lato client
//         */
//        public String createBatchMessage(List<GameMessage> messages) throws JsonProcessingException {
//            return batchSupport.serializeBatch(messages);
//        }
//    }

    // se ho un batch e voglio mandare aggiornamento all'ultimo, mi salvo un flag nelle socket quando aggiungo
    // in pila l'ultimo comando del batch (cioè lo salvo in una lista con tutti gli ultimi message dei batch).
    // quando finisce l'esecuzione controllo se è in quella lista: se non c'è non era l'ultimo, se c'è allora
    // lo rimuovo e mando gli aggiornamenti


    public void createAndAddToPileCommand(GameMessage message) {
        Command command = CommandFactory.createCommand(message, this.game, this);
        synchronized (this.commandHistory) {
            if (command != null) {
                this.commandHistory.push(command);
                if (commandExecutor == null || !commandExecutor.isAlive()) {
                    commandExecutor = new Thread(() -> {
                        while(running){
                            this.executeCommand();
                        }
                    });
                    commandExecutor.start();
                }
                this.commandHistory.notify();
            } else {
                System.out.println("Command is not valid");
            }
        }
    }

    private void executeCommand() {
        synchronized (this.commandHistory) {
            while (this.commandHistory.size() == 0) {
                try {
                    this.commandHistory.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            if (this.commandHistory.size() > 0) {
                this.commandHistory.pop(); // This executes the command internally
            }
        }
    }

    // Method to stop the command executor thread gracefully
    public void shutdown() {
        running = false;
        if (commandExecutor != null && commandExecutor.isAlive()) {
            synchronized (this.commandHistory) {
                this.commandHistory.notify(); // Wake up the thread if it's waiting
            }
            try {
                commandExecutor.join(1000); // Wait for the thread to finish, with timeout
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

//    public void finishAssembling(Player player) {
//        playersFinishedAssembling++;
//        if (playersFinishedAssembling == game.getNumberOfPlayers()) {
//            game.finishAssembling();
//            playersFinishedAssembling = 0; // Reset for the next round
//        }
//    }

    public void associateConnectionWithPlayer(String playerName, VirtualView connection) {
        game.getObserverManager().addConnection(connection, playerName);
    }
}