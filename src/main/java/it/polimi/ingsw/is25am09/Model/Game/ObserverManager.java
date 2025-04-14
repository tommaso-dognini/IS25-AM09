package it.polimi.ingsw.is25am09.Model.Game;

import it.polimi.ingsw.is25am09.Socket.Server.VirtualViewSocket;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.Socket.SocketConnection; // Interfaccia per le connessioni socket

import java.util.ArrayList;
import java.util.List;

public class ObserverManager {
    // Singleton instance
    private static ObserverManager instance;

    // Serializzatore per convertire gli stati in messaggi
    private final Serializer serializer;

    // Lista delle connessioni socket attive
    private final List<VirtualViewSocket> connections;

    private final Game game;

    // Stato corrente
    private String currentState;
    private String currentPlayer;
    private String currentCard;
    private int internalState;

    // Costruttore privato per singleton
    private ObserverManager(Game game) {
        this.serializer = new Serializer();
        this.connections = new ArrayList<>();

        this.game = game;

        // Stato iniziale
        this.currentState = "WAITING";
        this.currentPlayer = "";
        this.currentCard = "";
        this.internalState = 0;
    }

    // Metodo singleton
    public static synchronized ObserverManager getInstance(Game game) {
        if (instance == null) {
            instance = new ObserverManager(game);
        }
        return instance;
    }

    public void addConnection(VirtualViewSocket connection) {
        synchronized (connections) {
            if (!connections.contains(connection)) {
                connections.add(connection);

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
        }
        else{
            this.currentCard = "";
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
                internalState
        );
    }

    private String stateToString(State state) {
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
}