package it.polimi.ingsw.is25am09.Game;

import it.polimi.ingsw.is25am09.Boards.AssemblingBoard;
import it.polimi.ingsw.is25am09.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.ShipComponents.Side;
import it.polimi.ingsw.is25am09.Player.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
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
        assertTrue(player1.getHandledComponent().isFlipped());
        assertNull(player2.getHandledComponent());
        // check central cabin
        assertTrue(player1.getShipBoard().getComponent(7, 7).isWelded());
        assertFalse(player2.getShipBoard().getComponent(7, 7).isWelded());
        game.pickComponent(player2);
        ShipComponent shipComponent = player2.getHandledComponent();
        assertTrue(player2.getShipBoard().getComponent(7, 7).isWelded());
        assertEquals(shipComponent, player2.getHandledComponent());
        game.pickComponent(player2);
        assertNotEquals(shipComponent, player2.getHandledComponent());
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
        game.pickComponent(player1);
        ShipComponent shipComponent = player1.getHandledComponent();
        try {
            game.placeComponent(player1, 0, 0);
        } catch (Exception e) {
            assertEquals("Invalid coordinates!", e.getMessage());
        }
        assertNotNull(player1.getHandledComponent());
        try{
            game.placeComponent(player1, 6, 5);
        } catch (Exception e){
            assertEquals(1, 0); // should not throw exception
        }
        assertNull(player1.getHandledComponent());
        game.pickComponent(player1);
        assertTrue(shipComponent.isWelded());
        shipComponent = player1.getHandledComponent();
        try{
            game.placeComponent(player1, 7, 9);
        } catch (Exception e){
            assertEquals("Invalid coordinates!", e.getMessage());
        }
        assertNotNull(player1.getHandledComponent());
        try{
            game.placeComponent(player1, 7, 7);
        } catch (Exception e){
            assertEquals("Invalid coordinates!", e.getMessage());
        }
        assertNotNull(player1.getHandledComponent());
        assertFalse(shipComponent.isWelded());
    }

    @Test
    void shouldThrowComponent(){
        try{
            game.throwComponent(player1);
        } catch (Exception e){
            assertEquals("No handled component that are not the central cabin to throw", e.getMessage());
        }
        game.pickComponentFromShipBoard(player1, 7, 7);
        try{
            game.throwComponent(player1);
        } catch (Exception e){
            assertEquals("No handled component that are not the central cabin to throw", e.getMessage());
        }
        game.placeComponent(player1, 7, 7);
        game.pickComponent(player1);
        ShipComponent shipComponent = player1.getHandledComponent();
        game.throwComponent(player1);
        assertTrue(Arrays.stream(assemblingBoard.getFlippedGrid())
                .anyMatch(row -> Arrays.stream(row)
                        .anyMatch(x-> x.equals(shipComponent))));
        game.pickComponent(player2);
        ShipComponent component=player2.getHandledComponent();
        game.throwComponent(player2, 6, 9);
        assertEquals(assemblingBoard.getFlippedGrid()[6][9], component);
        game.pickComponent(player2);
        try {
            game.throwComponent(player2, 20, 20);
        } catch (Exception e){
            assertEquals(e.getMessage(), "Bad position, placed in another one");
        }
        game.pickComponent(player2);
        try {
            game.throwComponent(player2, 13, 1);
        } catch (Exception e){
            assertEquals(e.getMessage(), "Bad position, placed in another one");
        }
    }

    @Test
    void shouldPickComponentFromGrid(){
        game.pickComponent(player1);
        ShipComponent shipComponent = player1.getHandledComponent();
        game.throwComponent(player1, 0, 0);
        game.pickComponent(player2, 0, 0);
        assertEquals(shipComponent, player2.getHandledComponent());
        try {
            game.pickComponent(player2, 1, 1);
        } catch (Exception e) {
            assertEquals("You should throw your component first!", e.getMessage());
        }
        game.throwComponent(player2, 1, 1);
        assertEquals(shipComponent, assemblingBoard.getFlippedGrid()[1][1]);
        try{
            game.pickComponent(player1, 20, 12);
        } catch (Exception e) {
            assertEquals("Invalid coordinates", e.getMessage());
        }
        game.pickComponent(player1);
        shipComponent = player1.getHandledComponent();
        game.placeComponent(player1, 6, 6);
        assertFalse(shipComponent.isWelded());
        game.pickComponent(player1, 1, 1);
        assertTrue(shipComponent.isWelded());
    }
}