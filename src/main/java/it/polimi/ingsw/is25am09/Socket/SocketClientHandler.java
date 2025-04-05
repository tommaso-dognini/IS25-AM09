package it.polimi.ingsw.is25am09.Socket;

import it.polimi.ingsw.is25am09.Controller.ControllerInterface;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Questa classe implementa la logica di interazione tra il server e un singolo client.
 */
public class SocketClientHandler implements VirtualViewSocket {

    final ServerSerializerInterface controller;
    final SocketServer server;
    final BufferedReader input;
    final PrintWriter output;

    public SocketClientHandler(ServerSerializerInterface controller, SocketServer server, BufferedReader input, PrintWriter output) {
        this.controller = controller;
        this.server = server;
        this.input = input;
        this.output = output;
    }

    //comunicazione dal client al server
    public void runVirtualView() throws IOException {
        String line;

        //TODO. Attenzione, qui non sto sfruttando il paradigma object oriented!
        while ((line = input.readLine()) != null) {
            // Reflection
            // Protocollo di serializzazione
            switch (line) {
                case "add" -> {
                    System.err.println("add request received");

                    this.controller.add(Integer.parseInt(input.readLine()));
                    this.server.broadcastUpdate(this.controller.getCurrent());
                }
                case "reset" -> {
                    System.err.println("reset request received");

                    boolean result = this.controller.reset();
                    if (result) {
                        this.server.broadcastUpdate(this.controller.getCurrent());
                    } else {
                        this.server.broadcastError();
                    }
                }
                default -> System.err.println("[INVALID MESSAGE]");
            }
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