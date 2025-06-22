package it.polimi.ingsw.is25am09.Game;

import it.polimi.ingsw.is25am09.Model.Game.*;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import org.junit.jupiter.api.*;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Game class.
 * Tests basic game functionality including player management and game state transitions.
 */
class GameTest {

    Game game;

    /**
     * Sets up a fresh game instance with all required states before each test.
     */

    void setUp(int level){
        game = new Game("", null, level);
        Map<String, State> gameMap = game.getStatesMap();
        gameMap.put("WAITING", new WaitingState(game));
        gameMap.put("ASSEMBLING", new AssemblingState(game));
        gameMap.put("SHIP_CHECKING", new ShipCheckingState(game));
        gameMap.put("INHABITANTS_PLACING", new InhabitantsPlacingState(game));
        gameMap.put("DRAWING", new DrawingState(game));
        gameMap.put("ACTIVATE", new ActivateState(game));
        gameMap.put("TURN", new TurnState(game));
        gameMap.put("CHECK_TURN", new CheckTurnState(game));
        gameMap.put("REWARD", new RewardState(game));

        game.setState(game.getStatesMap().get("WAITING"));
    }

    /**
     * Tests that game creation returns a non-null instance.
     */
    @Test
    void gameShouldNotBeNull() {
        setUp(2);
        Game game = new Game("", null, 2);
        assertNotNull(game);
    }

    /**
     * Tests player addition and removal functionality.
     * Verifies that players are correctly added to the game and can be removed.
     */
    @Test
    void shouldAddPlayer() throws Exception {
        setUp(2);
        game.addPlayer("MATTIA");
        game.addPlayer("TOMMI");
        assertEquals(2, game.getPlayers().size());
        assertEquals("MATTIA", game.getPlayers().getFirst().getName());
        assertEquals("TOMMI", game.getPlayers().get(1).getName());
        game.quitGame(game.getPlayers().get(0));
        assertEquals(1, game.getPlayers().size());
        assertEquals("TOMMI", game.getPlayers().getFirst().getName());
    }

    /**
     * Tests game start functionality.
     * Verifies that the game requires a minimum number of players and transitions to the correct state.
     */
    @Test
    void shouldStartGame() throws Exception {
        setUp(2);
        game.addPlayer("MATTIA");
        try {
            game.startGame();
        } catch (Exception e) {
            assertEquals("Not enough players to start the game",e.toString());
        }
        game.addPlayer("TOMMY");
        game.startGame();
        assertEquals(this.game.getStatesMap().get("ASSEMBLING"), game.getState());

        List<Player> pl = game.getPlayers();
        assertEquals(2, pl.size());

        game.skipAssembling(pl.get(0));
    }

    @Test
    void shouldSkipAssembling2() throws Exception {
        setUp(2);
        game.addPlayer("MATTIA");
        game.addPlayer("TOMMY");
        game.startGame();
        assertEquals(this.game.getStatesMap().get("ASSEMBLING"), game.getState());

        List<Player> pl = game.getPlayers();
        assertEquals(2, pl.size());

        game.skipAssembling(pl.getFirst());
        assertEquals(this.game.getStatesMap().get("ASSEMBLING"), game.getState());
    }

    @Test
    void shouldSkipAssembling0() throws Exception {
        setUp(1);
        game.addPlayer("MATTIA");
        game.addPlayer("TOMMY");
        game.startGame();
        assertEquals(this.game.getStatesMap().get("ASSEMBLING"), game.getState());

        List<Player> pl = game.getPlayers();
        assertEquals(2, pl.size());

        game.skipAssembling(pl.get(1));
        assertEquals(this.game.getStatesMap().get("ASSEMBLING"), game.getState());

    }

}
