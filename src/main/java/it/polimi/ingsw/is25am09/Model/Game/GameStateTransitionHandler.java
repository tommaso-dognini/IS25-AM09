package it.polimi.ingsw.is25am09.Model.Game;

import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * Handles state transitions in the game with automatic persistence.
 * This class intercepts state changes and creates persistence checkpoints
 * before and after critical transitions.
 */
public class GameStateTransitionHandler {
    private final Game game;

    /**
     * Constructor for GameStateTransitionHandler.
     *
     * @param game The game instance to handle state transitions for
     */
    public GameStateTransitionHandler(Game game) {
        this.game = game;
    }

    /**
     * Perform a periodic auto-save of the game state.
     * This should be called regularly during gameplay.
     */
    public void performAutoSave() {
        // Clean up old saves to prevent filling up storage
        PersistenceUtils.manageSaveFiles(PersistenceUtils.getDefaultSaveDirectory());

        // Create a new auto-save
        String currentState = game.getState() != null ? game.getState().getClass().getSimpleName() : "unknown";
        String currentPlayer = game.getCurrentPlayer() != null ? game.getCurrentPlayer().getName() : "unknown";

        game.saveGameState("auto_" + currentState + "_player_" + currentPlayer);
    }
}