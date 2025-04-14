package it.polimi.ingsw.is25am09.Socket.Server;

import it.polimi.ingsw.is25am09.Controller.Commands.GameController;
import it.polimi.ingsw.is25am09.Model.Game.ObserverManager;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.Serializer;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class SocketServer {

    final ServerSocket listenSocket;
    final ServerSerializerInterface serializer;
    final List<SocketClientHandler> clients = new ArrayList<>();
    final GameController controller;

    public SocketServer(ServerSocket listenSocket) {
        this.listenSocket = listenSocket;
        this.serializer = new Serializer();
        this.controller = new GameController();
    }

    private void runServer() throws IOException {
        Socket clientSocket = null;
        while ((clientSocket = this.listenSocket.accept()) != null) {
            InputStreamReader socketRx = new InputStreamReader(clientSocket.getInputStream());
            OutputStreamWriter socketTx = new OutputStreamWriter(clientSocket.getOutputStream());
            System.out.println("Client connected: " + clientSocket.getInetAddress() + ":" + clientSocket.getPort());

            SocketClientHandler handler = new SocketClientHandler(
                    this.serializer,
                    this,
                    new BufferedReader(socketRx),
                    new PrintWriter(socketTx),
                    this.controller
            );

            synchronized (this.clients){
                clients.add(handler);
            }

            new Thread(() -> {
                try {
                    handler.runVirtualView();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }).start();
        }
    }

    public void broadcastUpdate(String jsonMessage) {
        synchronized (this.clients) {
            for (var client : this.clients) {
                client.showUpdate(jsonMessage);
            }
        }
    }

    public void broadcastError() {
        synchronized (this.clients) {
            for (var client : clients) {
                client.reportError("already reset");
            }
        }
    }


    public static void main(String[] args) throws IOException {
        int port = 5002; //Port number of the server

        ServerSocket listenSocket = new ServerSocket(port);

        new SocketServer(listenSocket).runServer();

    }
}
