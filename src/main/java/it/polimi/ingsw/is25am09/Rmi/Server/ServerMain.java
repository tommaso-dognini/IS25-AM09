package it.polimi.ingsw.is25am09.Rmi.Server;

import it.polimi.ingsw.is25am09.Controller.GameController;
import it.polimi.ingsw.is25am09.Rmi.Server.RmiServer;

import java.rmi.RemoteException;

///**
// * Main class to start the RMI server
// */
//public class ServerMain {
//
//    public static void main(String[] args) {
//        System.out.println("Starting RMI Server...");
//
//        try {
//            // Create a controller instance (implement this according to your MVC pattern)
//            GameController controller = new GameController();
//
//            // Create and start the RMI server
//            RmiServer rmiServer = new RmiServer(controller);
//            rmiServer.startServer();
//
//            System.out.println("Server started successfully. Press Ctrl+C to exit.");
//        } catch (RemoteException e) {
//            System.err.println("Failed to start the server: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
//}
//
///**
// * Example implementation of a GameController
// * Implement this class according to your MVC pattern
// */
//class GameControllerRMI implements it.polimi.ingsw.is25am09.Controller.ControllerInterface {
//
//    @Override
//    public void performGameAction(String clientId, String gameAction) {
//        System.out.println("Controller: Client " + clientId + " performed action: " + gameAction);
//        // Implement game logic here
//    }
//
//    @Override
//    public boolean registerPlayer(String playerId, String playerName) {
//        System.out.println("Controller: Registering player " + playerId + " with name " + playerName);
//        // Implement player registration logic here
//        return true;
//    }
//
//    @Override
//    public boolean startGame() {
//        System.out.println("Controller: Starting game");
//        // Implement game start logic here
//        return true;
//    }
//
//    @Override
//    public void endGame() {
//        System.out.println("Controller: Ending game");
//        // Implement game end logic here
//    }
//}