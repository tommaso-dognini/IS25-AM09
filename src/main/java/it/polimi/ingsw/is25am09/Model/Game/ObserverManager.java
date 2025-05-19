package it.polimi.ingsw.is25am09.Model.Game;

import it.polimi.ingsw.is25am09.Socket.Server.VirtualViewSocket;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.Socket.SocketConnection; // Interfaccia per le connessioni socket

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class ObserverManager {
    // Singleton instance
    private static ObserverManager instance;

    // Serializzatore per convertire gli stati in messaggi
    private final Serializer serializer;

    // Lista delle connessioni socket attive
    private final List<VirtualViewSocket> connections;

    private final Map<String, VirtualViewSocket> playerConnections;

    private final Game game;

    // Stato corrente
    private String currentState;
    private String currentPlayer;
    private String currentCard;
    private int internalState;
    private String currentCardImage;

    // Costruttore privato per singleton
    private ObserverManager(Game game) {
        this.serializer = new Serializer();
        this.connections = new ArrayList<>();
        this.playerConnections = new HashMap<>();

        this.game = game;

        // Stato iniziale
        this.currentState = "WAITING";
        this.currentPlayer = "";
        this.currentCard = "";
        this.currentCardImage = "";
        this.internalState = 0;
    }

    // Metodo singleton
    public static synchronized ObserverManager getInstance(Game game) {
        if (instance == null) {
            instance = new ObserverManager(game);
        }
        return instance;
    }

    public void addConnection(VirtualViewSocket connection, String playerName) {
        synchronized (connections) {
            if (!connections.contains(connection)) {
                connections.add(connection);
                if (playerName != null) {
                    playerConnections.put(playerName, connection);
                }

                // Invia immediatamente lo stato corrente al nuovo client
                try {
                    StateUpdateMessage initialState = createStateUpdateMessage();
                    String jsonMessage = serializer.serializeStateUpdateMessage(initialState);
                    connection.showUpdate(jsonMessage);
                } catch (Exception e) {
                    System.err.println("Errore nell'inviare lo stato iniziale: " + e.getMessage());
                }
            }
        }
    }

    public List<VirtualViewSocket> getConnections() {
        return new ArrayList<>(connections);
    }

    public void removeConnection(VirtualViewSocket connection) {
        synchronized (connections) {
            connections.remove(connection);
        }
    }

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

            // Serializza il messaggio
            String jsonMessage = serializer.serializeStateUpdateMessage(message);

            // Invia a tutte le connessioni
            synchronized (connections) {
                for (VirtualViewSocket connection : connections) {
                    try {
                        connection.showUpdate(jsonMessage);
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

    public void sendGameUpdate(GameUpdateMessage update) {
        if(!playerConnections.isEmpty()) {
            try {
                String jsonMessage = serializer.serializeGameUpdateMessage(update);

                if (update.isBroadcastToAll()) {
                    // Invia a tutti
                    synchronized (connections) {
                        for (VirtualViewSocket connection : connections) {
                            try {
                                connection.showUpdate(jsonMessage);
                            } catch (Exception e) {
                                System.err.println("Errore nell'inviare messaggio a una connessione: " + e.getMessage());
                            }
                        }
                    }
                } else {
                    // Invia solo al giocatore specifico
                    VirtualViewSocket targetConnection = playerConnections.get(update.getTargetPlayer());
                    if (targetConnection != null) {
                        try {
                            targetConnection.showUpdate(jsonMessage);
                        } catch (Exception e) {
                            System.err.println("Errore nell'inviare messaggio al giocatore " + update.getTargetPlayer() + ": " + e.getMessage());
                        }
                    } else {
                        System.err.println("Connessione non trovata per il giocatore: " + update.getTargetPlayer());
                    }
                }
            } catch (Exception e) {
                System.err.println("Errore nella serializzazione del game update: " + e.getMessage());
            }
        }
        else {
            System.err.println("Nessuna connessione disponibile per inviare l'aggiornamento del gioco.");
        }
    }

    public String getCurrentState() {
        return currentState;
    }

    public String getCurrentPlayer() {
        return currentPlayer;
    }

    public String getCurrentCard() {
        return currentCard;
    }

    public int getInternalState() {
        return internalState;
    }

    public void removePlayerConnection(String playerName) {
        VirtualViewSocket connection = playerConnections.get(playerName);
        if (connection != null) {
            removeConnection(connection);
            playerConnections.remove(playerName);
        }
    }
}