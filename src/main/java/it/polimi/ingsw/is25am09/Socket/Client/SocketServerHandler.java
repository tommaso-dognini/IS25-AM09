package it.polimi.ingsw.is25am09.Socket.Client;

import it.polimi.ingsw.is25am09.Socket.JsonLayer.GameMessage;

import java.io.BufferedWriter;
import java.io.PrintWriter;


/**
 * Questa classe implementa la logica di interazione tra il client e il server.
 */
public class SocketServerHandler implements VirtualServerSocket {
    final PrintWriter output;

    public SocketServerHandler(BufferedWriter output) {
        this.output = new PrintWriter(output);
    }

    @Override
    public void send(String message) {
        message = message.replaceAll("\\n\\r|\\n|\\r|\\r\\n", "");
        System.out.println("Sending message to server: " + message);
        output.println(message);
        output.flush();
    }

}
