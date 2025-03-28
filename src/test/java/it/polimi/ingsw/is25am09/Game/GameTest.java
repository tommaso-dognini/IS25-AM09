package it.polimi.ingsw.is25am09.Game;

import it.polimi.ingsw.is25am09.Model.Game.*;
import org.junit.jupiter.api.*;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
class GameTest {

    Game game;

    @BeforeEach
    void setUp() {
        game = new Game();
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

    @Test
    void gameShouldNotBeNull() {
        Game game = new Game();
        assertNotNull(game);
    }

    @Test
    void shouldAddPlayer() throws Exception {
        game.addPlayer("MATTIA");
        game.addPlayer("TOMMI");
        assertEquals(2, game.getPlayers().size());
        assertEquals("MATTIA", game.getPlayers().getFirst().getName());
        assertEquals("TOMMI", game.getPlayers().get(1).getName());
        game.quitGame(game.getPlayers().get(0));
        assertEquals(1, game.getPlayers().size());
        assertEquals("TOMMI", game.getPlayers().getFirst().getName());
    }

    @Test
    void shouldStartGame() throws Exception {
        game.addPlayer("MATTIA");
        try {
            game.startGame();
        } catch (Exception e) {
            assertEquals("Not enough players to start the game",e.toString());
        }
        game.addPlayer("TOMMY");
        game.startGame();
        assertEquals(this.game.getStatesMap().get("ASSEMBLING"), game.getState());
    }
}