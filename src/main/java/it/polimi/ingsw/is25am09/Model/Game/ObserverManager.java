package it.polimi.ingsw.is25am09.Model.Game;

import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * The {@code ObserverManager} class manages the observer pattern for a single game instance.
 * <p>
 * Responsibilities:
 * <ul>
 *   <li>Maintains and manages socket connections (VirtualView) for all players in a game.</li>
 *   <li>Serializes and sends state and game updates to all or specific players.</li>
 *   <li>Tracks the current state, player, card, and internal state for the game.</li>
 *   <li>Handles cleanup and shutdown notifications for the game.</li>
 * </ul>
 *
 * @see it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView
 * @see it.polimi.ingsw.is25am09.Model.Game.Game
 */
public class ObserverManager {
    // Serializzatore per convertire gli stati in messaggi
    private final Serializer serializer;

    // Lista delle connessioni socket attive per questo specifico game
    private final List<VirtualView> connections;

    private final Map<String, VirtualView> playerConnections;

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
     * Creates a new ObserverManager for the specified game and gameId.
     *
     * @param game   the game instance this manager observes
     * @param gameId the unique identifier for the game
     */
    public ObserverManager(Game game, String gameId) {
        this.serializer = new Serializer();
        this.connections = new ArrayList<>();
        this.playerConnections = new HashMap<>();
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
     * Adds a new connection for a player to this game and sends the initial state update.
     *
     * @param connection the VirtualView representing the player's connection
     * @param playerName the name of the player
     */
    public void addConnection(VirtualView connection, String playerName) {
        synchronized (connections) {
            if (!connections.contains(connection)) {
                connections.add(connection);
                if (playerName != null) {
                    playerConnections.put(playerName, connection);
                }

                System.out.println("Player " + playerName + " added to ObserverManager for game: " + gameId);
                System.out.println("Total connections for game " + gameId + ": " + connections.size());

                // Invia immediatamente lo stato corrente al nuovo client
                try {
                    StateUpdateMessage initialState = createStateUpdateMessage();
                    connection.showStateUpdate(initialState);
                } catch (Exception e) {
                    System.err.println("Errore nell'inviare lo stato iniziale: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Returns a copy of the list of all active connections for this game.
     *
     * @return a list of VirtualView connections
     */
    public List<VirtualView> getConnections() {
        return new ArrayList<>(connections);
    }

    /**
     * Removes a connection from this game.
     *
     * @param connection the VirtualView to remove
     */
    public void removeConnection(VirtualView connection) {
        synchronized (connections) {
            connections.remove(connection);
            System.out.println("Connection removed from game " + gameId + ". Remaining: " + connections.size());
        }
    }

    /**
     * Updates and broadcasts the current state to all connections in this game.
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

    /**
     * Creates a StateUpdateMessage representing the current state of the game.
     *
     * @return the StateUpdateMessage for the current state
     */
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
     * Converts a State object to its string representation (e.g., "WAITING", "ASSEMBLING").
     *
     * @param state the State to convert
     * @return the string representation of the state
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
     * Sends a GameUpdateMessage to all or a specific player in this game.
     *
     * @param update the GameUpdateMessage to send
     */
    public void sendGameUpdate(GameUpdateMessage update) {
        if(!playerConnections.isEmpty()) {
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
     * Returns the current state name as a string.
     *
     * @return the current state name
     */
    public String getCurrentState() {
        return currentState;
    }

    /**
     * Returns the name of the current player.
     *
     * @return the current player's name
     */
    public String getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Returns the name of the current card.
     *
     * @return the current card's name
     */
    public String getCurrentCard() {
        return currentCard;
    }

    /**
     * Returns the current internal state value.
     *
     * @return the internal state integer
     */
    public int getInternalState() {
        return internalState;
    }

    /**
     * Removes a player's connection from this game by player name.
     *
     * @param playerName the name of the player to remove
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
     * Notifies all players that the game is shutting down.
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
    }

    /**
     * Cleanup dell'observer manager
     */
    public void cleanup() {
        System.out.println("Cleaning up ObserverManager for game: " + gameId);

        synchronized (connections) {
            connections.clear();
        }
        playerConnections.clear();

        // Reset dello stato
        currentState = "SHUTDOWN";
        currentPlayer = "";
        currentCard = "";
        currentCardImage = "";
        internalState = -1;

        System.out.println("ObserverManager cleanup complete for game: " + gameId);
    }
}