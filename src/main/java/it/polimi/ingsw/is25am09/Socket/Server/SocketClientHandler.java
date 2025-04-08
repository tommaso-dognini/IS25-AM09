package it.polimi.ingsw.is25am09.Socket.Server;

import it.polimi.ingsw.is25am09.Controller.GameController;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Questa classe implementa la logica di interazione tra il server e un singolo client.
 */
public class SocketClientHandler implements VirtualViewSocket {

    final ServerSerializerInterface serializer;
    final SocketServer server;
    final BufferedReader input;
    final PrintWriter output;
    final GameController controller;

    public SocketClientHandler(ServerSerializerInterface serializer, SocketServer server,
                               BufferedReader input, PrintWriter output,
                               GameController controller) {
        this.serializer = serializer;
        this.server = server;
        this.input = input;
        this.output = output;
        this.controller = controller;
    }

    //comunicazione dal client al server
    public void runVirtualView() throws IOException {
        String line;
        while ((line = input.readLine()) != null) {
            System.out.println("Received message: " + line);
             serializer.deserializeMessage(line);
             //TODO: Implement the logic to handle the message
        }
    }

    // comunicazione dal server al client
    @Override
    public void showUpdate(Integer number)  {
        this.output.println("update");
        this.output.println(number);
        this.output.flush();
    }

    @Override
    public void reportError(String details) {
        this.output.println("error");
        this.output.println(details);
        this.output.flush();
    }
}