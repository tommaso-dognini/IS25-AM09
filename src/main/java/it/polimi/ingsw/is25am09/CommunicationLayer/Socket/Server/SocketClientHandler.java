package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Server;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.Controller.Commands.GameController;
import it.polimi.ingsw.is25am09.Server.GameManager;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.SocketException;

public class SocketClientHandler implements VirtualViewSocket {
    final Serializer serializer;
    final SocketServer server;
    final BufferedReader input;
    final PrintWriter output;
    final GameManager gameManager;
    final String connectionId;

    private String playerName = null;
    private String currentGameId = null;
    private boolean inLobby = true;
    private boolean pendingGameJoin = false; // ✅ Track if we're transitioning

    public SocketClientHandler(Serializer serializer, SocketServer server,
                               BufferedReader input, PrintWriter output,
                               GameManager gameManager, String connectionId) {
        this.serializer = serializer;
        this.server = server;
        this.input = input;
        this.output = output;
        this.gameManager = gameManager;
        this.connectionId = connectionId;
    }

    public void runVirtualView() throws IOException {
        String line;
        try {
            while ((line = input.readLine()) != null) {
                System.out.println("Received message from " + connectionId + ": " + line);
                GameMessage message = serializer.deserializeMessage(line);

                if (inLobby) {
                    handleLobbyMessage(message);
                } else {
                    handleGameMessage(message);
                }
            }
        } catch (SocketException e) {
            System.out.println("Connection Problem for " + connectionId + ": " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    private void handleLobbyMessage(GameMessage message) {
        switch (message.getAction()) {
            case "listGames":
            case "createGame":
                gameManager.routeLobbyMessage(connectionId, message);
                break;
            case "joinGame":
                String gameId = message.getGameId();
                if (gameId != null && !gameId.isEmpty()) {
                    this.currentGameId = gameId;
                    this.pendingGameJoin = true; // ✅ Mark as pending
                    System.out.println("SocketClientHandler " + connectionId + " joined game: " + gameId);
                }

                // POI inoltra al GameManager
                gameManager.routeLobbyMessage(connectionId, message);
                break;
            case "addPlayer":
                if (currentGameId != null) {
                    // ✅ Handle addPlayer immediately after joinGame
                    joinSpecificGame(message);
                } else {
                    reportError("No game selected. Use joinGame first.");
                }
                break;
            default:
                reportError("Invalid lobby command: " + message.getAction());
        }
    }

    private void handleGameMessage(GameMessage message) {
        if (currentGameId == null) {
            reportError("Not in a game");
            return;
        }

        GameController gameController = gameManager.getGame(currentGameId);
        if (gameController == null) {
            reportError("Game no longer exists: " + currentGameId);
            return;
        }

        if ("addPlayer".equals(message.getAction())) {
            this.playerName = message.getPlayerName();
            gameController.associateConnectionWithPlayer(this.playerName, this);
        }

        gameController.createAndAddToPileCommand(message);
    }

    private void joinSpecificGame(GameMessage message) {
        if (currentGameId == null) {
            reportError("No game selected");
            return;
        }

        GameController gameController = gameManager.getGame(currentGameId);
        if (gameController == null) {
            reportError("Game does not exist: " + currentGameId);
            return;
        }

        // ✅ IMPORTANT: Keep inLobby=true until after we send the registration confirmation
        this.playerName = message.getPlayerName();

        // ✅ Remove from lobby but keep inLobby=true temporarily
        gameManager.removeFromLobby(connectionId);

        // ✅ Associate with game controller
        gameController.associateConnectionWithPlayer(this.playerName, this);
        gameController.createAndAddToPileCommand(message);

        // ✅ Now transition to game mode
        inLobby = false;
        pendingGameJoin = false;

        System.out.println("SocketClientHandler " + connectionId + " successfully joined game " + currentGameId + " as " + playerName);
    }

    public void setCurrentGame(String gameId) {
        this.currentGameId = gameId;
        this.inLobby = false;
    }

    private void cleanup() {
        if (inLobby) {
            gameManager.removeFromLobby(connectionId);
        } else if (currentGameId != null && playerName != null) {
            GameController game = gameManager.getGame(currentGameId);
            if (game != null) {
                try {
                    game.getGame().getObserverManager().removePlayerConnection(playerName);
                } catch (Exception e) {
                    System.err.println("Error removing player from game: " + e.getMessage());
                }
            }
        }
    }

    @Override
    public void showGameUpdate(GameUpdateMessage state) {
        String jsonMessage = null;
        try {
            jsonMessage = serializer.serializeGameUpdateMessage(state);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        jsonMessage = jsonMessage.replaceAll("\\n\\r|\\n|\\r|\\r\\n", "");
        this.output.println("update");
        this.output.println(jsonMessage);
        this.output.flush();
    }

    @Override
    public void showStateUpdate(StateUpdateMessage state) {
        String jsonMessage = null;
        try {
            jsonMessage = serializer.serializeStateUpdateMessage(state);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        jsonMessage = jsonMessage.replaceAll("\\n\\r|\\n|\\r|\\r\\n", "");
        this.output.println("update");
        this.output.println(jsonMessage);
        this.output.flush();
    }

    @Override
    public void reportError(String details) {
        details = details.replaceAll("\\n\\r|\\n|\\r|\\r\\n", "");
        this.output.println("error");
        this.output.println(details);
        this.output.flush();
    }
}