package it.polimi.ingsw.is25am09.Game;

import it.polimi.ingsw.is25am09.Boards.AssemblingBoard;
import it.polimi.ingsw.is25am09.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.ShipComponents.Side;
import it.polimi.ingsw.is25am09.Player.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AssemblingStateTest {

    private Game game;
    Player player1, player2;
    AssemblingBoard assemblingBoard;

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
        player1 = game.getPlayers().get(0);
        player2 = game.getPlayers().get(1);
        assemblingBoard = game.getAssemblingBoard();
    }

    @Test
    void shouldWork(){
        assertNotNull(game);
    }

    @Test
    void shouldPickComponent(){
        game.pickComponent(player1);
        assertNotNull(player1.getHandledComponent());
        assertNull(player2.getHandledComponent());
        // check central cabin
        assertTrue(player1.getShipBoard().getComponent(7, 7).isWelded());
        assertFalse(player2.getShipBoard().getComponent(7, 7).isWelded());
        game.pickComponent(player2);
        assertTrue(player2.getShipBoard().getComponent(7, 7).isWelded());
    }

    @Test
    void shouldSetBookedComponent(){
        game.pickComponentFromShipBoard(player2, 7, 7); // picks the central cabin
        try{
            game.setBookedComponent(player2);
        } catch (Exception e){
            assertEquals("Select a component different from the central cabin from the grid first!", e.getMessage());
            assertNotNull(player2.getHandledComponent());
        }
        game.pickComponent(player1);
        ShipComponent shipComponent = player1.getHandledComponent();
        game.setBookedComponent(player1);
        assertTrue(player1.getShipBoard().getBookedComponents().contains(shipComponent));
        try{
            game.setBookedComponent(player1);
        } catch (Exception e){
            assertEquals("Select a component different from the central cabin from the grid first!", e.getMessage());
            assertNotNull(player1.getHandledComponent());
        }
        game.pickComponent(player1);
        shipComponent = player1.getHandledComponent();
        game.setBookedComponent(player1);
        assertTrue(player1.getShipBoard().getBookedComponents().contains(shipComponent));
        game.pickComponent(player1);
        try{
            game.setBookedComponent(player1);
        } catch (Exception e){
            assertEquals("BookedComponents pile is full!", e.getMessage());
            assertNotNull(player1.getHandledComponent());
        }
    }

    @Test
    void shouldPlaceComponent(){
        
    }
}