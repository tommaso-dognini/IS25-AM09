//package it.polimi.ingsw.is25am09;
//
//import it.polimi.ingsw.is25am09.Model.Game.*;
//
//import java.util.Map;
//
//public class Main {
//    public static void main(String[] args) throws Exception {
//        // create game
//        // it will also create:
//        // cards - components - resources - flight board
//        Game game = new Game();
//        // create game states
//        Map<String, State> gameMap = game.getStatesMap();
//        gameMap.put("WAITING", new WaitingState(game));
//        gameMap.put("ASSEMBLING", new AssemblingState(game));
//        gameMap.put("SHIP_CHECKING", new ShipCheckingState(game));
//        gameMap.put("INHABITANTS_PLACING", new InhabitantsPlacingState(game));
//        gameMap.put("DRAWING", new DrawingState(game));
//        gameMap.put("ACTIVATE", new ActivateState(game));
//        gameMap.put("TURN", new TurnState(game));
//        gameMap.put("CHECK_TURN", new CheckTurnState(game));
//        gameMap.put("REWARD", new RewardState(game));
//
//        game.setState(game.getStatesMap().get("WAITING"));
//        // other stuff
//        game.addPlayer("MATTIA");
//        game.addPlayer("TOMMI");
//        game.startGame();
//
//    }
//}
