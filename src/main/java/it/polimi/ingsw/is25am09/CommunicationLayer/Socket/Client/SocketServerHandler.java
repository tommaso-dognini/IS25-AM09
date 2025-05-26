package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Client;

import java.io.BufferedWriter;
import java.io.PrintWriter;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;


/**
 * Questa classe implementa la logica di interazione tra il client e il server.
 */
public class SocketServerHandler implements VirtualServerSocket {
    final PrintWriter output;
    final Serializer serializer;

    public SocketServerHandler(BufferedWriter output) {
        this.output = new PrintWriter(output);
        this.serializer = new Serializer();
    }

    @Override
    public void execute(GameMessage message) {
        String jsonMessage = null;
        try {
            jsonMessage = serializer.serializeMessage(message);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        jsonMessage = jsonMessage.replaceAll("\\n\\r|\\n|\\r|\\r\\n", "");
        System.out.println("Sending message to server: " + jsonMessage);
        output.println(jsonMessage);
        output.flush();
    }

}
