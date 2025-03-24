package it.polimi.ingsw.is25am09.Boards;

import it.polimi.ingsw.is25am09.Game.*;
import org.junit.jupiter.api.*;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FlightBoardTest {

    Game game;
    FlightBoard flightBoard;

    @BeforeEach
    void setUp() throws Exception {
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
        // other stuff
        game.addPlayer("MATTIA");
        game.addPlayer("TOMMI");
        game.startGame();

        flightBoard = game.getFlightBoard();
    }

    @Test
    void shouldLoadFlightBoard() {
        assertNotNull(flightBoard);
    }
}