package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Server;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;
import it.polimi.ingsw.is25am09.Controller.Commands.GameController;
import it.polimi.ingsw.is25am09.Model.Game.ObserverManager;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.SocketException;

/**
 * Questa classe implementa la logica di interazione tra il server e un singolo client.
 */
public class SocketClientHandler implements VirtualViewSocket {

    final Serializer serializer;
    final SocketServer server;
    final BufferedReader input;
    final PrintWriter output;
    final GameController controller;
    final ObserverManager observerManager;
    private String playerName = null;

    public SocketClientHandler(Serializer serializer, SocketServer server,
                               BufferedReader input, PrintWriter output,
                               GameController controller) {
        this.serializer = serializer;
        this.server = server;
        this.input = input;
        this.output = output;
        this.controller = controller;
        this.observerManager = ObserverManager.getInstance(null);
    }

    //comunicazione dal client al server
    public void runVirtualView() throws IOException {
        String line;
        try {
            while ((line = input.readLine()) != null) {
                System.out.println("Received message: " + line);

                GameMessage message = serializer.deserializeMessage(line);

                // Se è un messaggio addPlayer, associa la connessione al nome
                if ("addPlayer".equals(message.getAction())) {
                    this.playerName = message.getPlayerName();
                    controller.associateConnectionWithPlayer(this.playerName, this);
                }

                controller.createAndAddToPileCommand(message);
            }
        } catch (SocketException e) {
            System.out.println("Connection Problem : " + e.getMessage());
        }
    }

    // comunicazione dal server al client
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