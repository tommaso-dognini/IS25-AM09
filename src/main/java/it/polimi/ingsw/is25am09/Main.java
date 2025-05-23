package it.polimi.ingsw.is25am09;

/**
 * Legacy main class - originally used for testing game initialization.
 * This code has been commented out as it's replaced by the newer AppLauncher architecture.
 * 
 * The commented code below shows the original game state setup pattern
 * which is now handled by the server-side controller logic.
 */
public class Main {
    
    // The following code is preserved for reference but is no longer used:
    
    // public static void main(String[] args) throws Exception {
    //     // Initialize game instance with default components
    //     Game game = new Game();
    //     
    //     // Set up game state machine
    //     Map<String, State> gameMap = game.getStatesMap();
    //     gameMap.put("WAITING", new WaitingState(game));
    //     gameMap.put("ASSEMBLING", new AssemblingState(game));
    //     gameMap.put("SHIP_CHECKING", new ShipCheckingState(game));
    //     gameMap.put("INHABITANTS_PLACING", new InhabitantsPlacingState(game));
    //     gameMap.put("DRAWING", new DrawingState(game));
    //     gameMap.put("ACTIVATE", new ActivateState(game));
    //     gameMap.put("TURN", new TurnState(game));
    //     gameMap.put("CHECK_TURN", new CheckTurnState(game));
    //     gameMap.put("REWARD", new RewardState(game));
    //
    //     game.setState(game.getStatesMap().get("WAITING"));
    //     
    //     // Add test players and start game
    //     game.addPlayer("MATTIA");
    //     game.addPlayer("TOMMI");
    //     game.startGame();
    // }
}
