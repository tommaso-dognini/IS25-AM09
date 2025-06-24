package it.polimi.ingsw.is25am09.Model.Game;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;

import java.io.Serializable;
import java.util.*;

/**
 * The type Observer manager.
 */
public class ObserverManager implements Serializable {

    // Lista delle connessioni attive per questo specifico game
    private final List<VirtualView> connections;

    // Mappa delle connessioni confermate (nome verificato)
    private final Map<String, VirtualView> playerConnections;

    // Mappa delle connessioni in attesa di verifica del nome
    private final Map<String, Queue<VirtualView>> pendingConnections;

    private final Game game;

    // Identificatore del game per debug
    private final String gameId;

    // Stato corrente
    private String currentState;
    private String currentPlayer;
    private String currentCard;
    private int internalState;
    private String currentCardImage;

    /**
     * Instantiates a new Observer manager.
     *
     * @param game   the game
     * @param gameId the game id
     */
    public ObserverManager(Game game, String gameId) {
        this.connections = new ArrayList<>();
        this.playerConnections = new HashMap<>();
        this.pendingConnections = new HashMap<>();
        this.game = game;
        this.gameId = gameId;
        this.currentState = "WAITING";
        this.currentPlayer = "";
        this.currentCard = "";
        this.currentCardImage = "";
        this.internalState = 0;
        System.out.println("ObserverManager created for game: " + gameId);
    }

    /**
     * Add pending connection.
     *
     * @param playerName the player name
     * @param connection the connection
     */
    public void addPendingConnection(String playerName, VirtualView connection) {
        synchronized (pendingConnections) {
            pendingConnections.computeIfAbsent(playerName, k -> new LinkedList<>()).offer(connection);
            System.out.println("Added pending connection for name '" + playerName + "' in game " + gameId +
                    ". Queue size: " + pendingConnections.get(playerName).size());
        }
    }

    /**
     * Confirm player name boolean.
     *
     * @param playerName the player name
     * @return the boolean
     */
    public boolean confirmPlayerName(String playerName) {
        synchronized (pendingConnections) {
            Queue<VirtualView> queue = pendingConnections.get(playerName);
            if (queue == null || queue.isEmpty()) {
                System.err.println("No pending connections found for name '" + playerName + "' in game " + gameId);
                return false;
            }

            // Prendi la prima connessione dalla coda
            VirtualView connection = queue.poll();

            // Se la coda è vuota, rimuovila dalla mappa
            if (queue.isEmpty()) {
                pendingConnections.remove(playerName);
            }

            // ⭐ SEMPLIFICATO: Tutte le connessioni (Socket e RMI) sono gestite ugualmente
            // Aggiungi alla mappa delle connessioni attive
            synchronized (connections) {
                if (!connections.contains(connection)) {
                    connections.add(connection);
                }
                playerConnections.put(playerName, connection);

                System.out.println("Confirmed player '" + playerName + "' in game " + gameId);
                System.out.println("Total connections for game " + gameId + ": " + connections.size());

                // Invia immediatamente lo stato corrente al nuovo client
                try {
                    StateUpdateMessage initialState = createStateUpdateMessage();
                    connection.showStateUpdate(initialState);
                } catch (Exception e) {
                    System.err.println("Errore nell'inviare lo stato iniziale: " + e.getMessage());
                }
            }

            return true;
        }
    }

    /**
     * Reject player name.
     *
     * @param playerName   the player name
     * @param errorMessage the error message
     */
    public void rejectPlayerName(String playerName, String errorMessage) {
        synchronized (pendingConnections) {
            Queue<VirtualView> queue = pendingConnections.remove(playerName);
            if (queue == null || queue.isEmpty()) {
                System.out.println("No pending connections to reject for name '" + playerName + "' in game " + gameId);
                return;
            }

            System.out.println("Rejecting " + queue.size() + " pending connections for name '" +
                    playerName + "' in game " + gameId);

            // Invia l'errore a tutte le connessioni in attesa
            while (!queue.isEmpty()) {
                VirtualView connection = queue.poll();
                try {
                    // ⭐ SEMPLIFICATO: Tutte le connessioni gestiscono reportError() ugualmente
                    connection.reportError(errorMessage);
                    System.out.println("Sent rejection message to pending connection for name '" + playerName + "'");
                } catch (Exception e) {
                    System.err.println("Error sending rejection message to pending connection: " + e.getMessage());
                }
            }
        }
    }

    private void removeConnection(VirtualView connection) {
        synchronized (connections) {
            connections.remove(connection);
            System.out.println("Connection removed from game " + gameId + ". Remaining: " + connections.size());
        }
    }

    /**
     * Remove pending connection.
     *
     * @param connection the connection
     */
    public void removePendingConnection(VirtualView connection) {
        synchronized (pendingConnections) {
            boolean removed = false;
            for (Map.Entry<String, Queue<VirtualView>> entry : pendingConnections.entrySet()) {
                if (entry.getValue().remove(connection)) {
                    removed = true;
                    System.out.println("Removed pending connection for name '" + entry.getKey() + "' in game " + gameId);

                    // Se la coda è vuota, rimuovila dalla mappa
                    if (entry.getValue().isEmpty()) {
                        pendingConnections.remove(entry.getKey());
                    }
                    break;
                }
            }

            if (!removed) {
                System.out.println("No pending connection found to remove in game " + gameId);
            }
        }
    }

    /**
     * Update all states.
     */
    public void updateAllStates() {
        if(this.game.getCurrentPlayer()!=null) {
            this.currentPlayer = this.game.getCurrentPlayer().getName();
        }
        else{
            this.currentPlayer = "";
        }

        if(this.game.getCurrentCard()!=null) {
            this.currentCard = this.game.getCurrentCard().getName();
            this.currentCardImage = this.game.getCurrentCard().getImagePath();
        }
        else{
            this.currentCard = "";
            this.currentCardImage = "";
        }

        this.internalState = this.game.getInternalState();

        this.currentState = stateToString(this.game.getState());

        try {
            // Crea il messaggio di stato
            StateUpdateMessage message = createStateUpdateMessage();

            System.out.println("Sending state update for game " + gameId + " to " + connections.size() + " connections");

            // Invia SOLO alle connessioni di QUESTO game
            synchronized (connections) {
                for (VirtualView connection : connections) {
                    try {
                        connection.showStateUpdate(message);
                    } catch (Exception e) {
                        System.err.println("Errore nell'inviare messaggio a una connessione: " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Errore nell'aggiornare gli stati: " + e.getMessage());
        }
    }

    private StateUpdateMessage createStateUpdateMessage() {
        return new StateUpdateMessage(
                currentState,
                currentPlayer,
                currentCard,
                currentCardImage,
                internalState
        );
    }

    /**
     * State to string string.
     *
     * @param state the state
     * @return the string
     */
    public String stateToString(State state) {
        if (state == null) return "UNKNOWN";

        // Ottieni il nome della classe senza il package
        String className = state.getClass().getSimpleName();

        // Rimuovi "State" dal nome della classe
        if (className.endsWith("State")) {
            className = className.substring(0, className.length() - "State".length());
        }

        // Converti in maiuscolo per convenzione degli enum/costanti
        return className.toUpperCase();
    }

    /**
     * Send game update.
     *
     * @param update the update
     */
    public void sendGameUpdate(GameUpdateMessage update) {
        if(!playerConnections.isEmpty() || !pendingConnections.isEmpty()) {
            try {
                System.out.println("Sending game update for game " + gameId + ": " + update.getMessageType());

                if (update.isBroadcastToAll()) {
                    // Invia SOLO ai giocatori di QUESTO game
                    synchronized (connections) {
                        System.out.println("Broadcasting to " + connections.size() + " connections in game " + gameId);
                        for (VirtualView connection : connections) {
                            try {
                                connection.showGameUpdate(update);
                            } catch (Exception e) {
                                System.err.println("Errore nell'inviare messaggio a una connessione: " + e.getMessage());
                            }
                        }
                    }
                } else {
                    // Invia solo al giocatore specifico DI QUESTO game
                    VirtualView targetConnection = playerConnections.get(update.getTargetPlayer());
                    if (targetConnection != null) {
                        System.out.println("Sending to specific player " + update.getTargetPlayer() + " in game " + gameId);
                        try {
                            targetConnection.showGameUpdate(update);
                        } catch (Exception e) {
                            System.err.println("Errore nell'inviare messaggio al giocatore " + update.getTargetPlayer() + ": " + e.getMessage());
                        }
                    } else {
                        System.err.println("Connessione non trovata per il giocatore: " + update.getTargetPlayer() + " in game " + gameId);
                    }
                }
            } catch (Exception e) {
                System.err.println("Errore nella serializzazione del game update: " + e.getMessage());
            }
        }
        else {
            System.err.println("Nessuna connessione disponibile per inviare l'aggiornamento del gioco " + gameId);
        }
    }

    /**
     * Remove player connection.
     *
     * @param playerName the player name
     */
    public void removePlayerConnection(String playerName) {
        VirtualView connection = playerConnections.get(playerName);
        if (connection != null) {
            removeConnection(connection);
            playerConnections.remove(playerName);
            System.out.println("Player " + playerName + " removed from game " + gameId);
        }
    }

    /**
     * Notify game shutdown.
     */
    public void notifyGameShutdown() {
        String shutdownMessage = "Game is shutting down. Thank you for playing!";

        System.out.println("Notifying game shutdown to " + connections.size() + " connections in game " + gameId);

        // Invia messaggio a tutti i player connessi di questo gioco
        synchronized (connections) {
            for (VirtualView connection : connections) {
                try {
                    connection.reportError("GAME_SHUTDOWN: " + shutdownMessage);
                } catch (Exception e) {
                    System.err.println("Error notifying connection during shutdown: " + e.getMessage());
                }
            }
        }

        // Notifica anche le connessioni in attesa
        synchronized (pendingConnections) {
            for (Queue<VirtualView> queue : pendingConnections.values()) {
                for (VirtualView connection : queue) {
                    try {
                        connection.reportError("GAME_SHUTDOWN: " + shutdownMessage);
                    } catch (Exception e) {
                        System.err.println("Error notifying pending connection during shutdown: " + e.getMessage());
                    }
                }
            }
        }
    }

    /**
     * Cleanup.
     */
    public void cleanup() {
        System.out.println("Cleaning up ObserverManager for game: " + gameId);

        synchronized (connections) {
            connections.clear();
        }
        playerConnections.clear();

        // Cleanup delle connessioni in attesa
        synchronized (pendingConnections) {
            pendingConnections.clear();
        }

        // Reset dello stato
        currentState = "SHUTDOWN";
        currentPlayer = "";
        currentCard = "";
        currentCardImage = "";
        internalState = -1;

        System.out.println("ObserverManager cleanup complete for game: " + gameId);
    }

    public List<VirtualView> getConnections() {
        return connections;
    }
}