package it.polimi.ingsw.is25am09.Game;

import it.polimi.ingsw.is25am09.Model.Boards.AssemblingBoard;
import it.polimi.ingsw.is25am09.Model.Game.*;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.Side;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class AssemblingStateTest {

    private Game game;
    Player player1, player2;
    AssemblingBoard assemblingBoard;
    State currentState;

    @BeforeEach
    void setUp() throws Exception {
        game = new Game("", null, 2);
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
        currentState = game.getState();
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
        game.setBookedComponent(player2);
        assertNotNull(player2.getHandledComponent());
        game.pickComponent(player1);
        ShipComponent shipComponent = player1.getHandledComponent();
        game.setBookedComponent(player1);
        assertTrue(player1.getShipBoard().getBookedComponents().contains(shipComponent));
        game.setBookedComponent(player1);
        assertNull(player1.getHandledComponent());
        game.pickComponent(player1);
        shipComponent = player1.getHandledComponent();
        game.setBookedComponent(player1);
        assertTrue(player1.getShipBoard().getBookedComponents().contains(shipComponent));
        game.pickComponent(player1);
        game.setBookedComponent(player1);
        assertNotNull(player1.getHandledComponent());
    }

    @Test
    void shouldPlaceComponent(){
        game.pickComponent(player1);
        ShipComponent shipComponent = player1.getHandledComponent();
        game.placeComponent(player1, 0, 0);
        assertNotNull(player1.getHandledComponent());
        game.placeComponent(player1, 6, 5);
        assertNull(player1.getHandledComponent());
        game.pickComponent(player1);
        assertTrue(shipComponent.isWelded());
        shipComponent = player1.getHandledComponent();
        game.placeComponent(player1, 7, 9);
        assertNotNull(player1.getHandledComponent());
        game.placeComponent(player1, 7, 7);
        assertNotNull(player1.getHandledComponent());
        assertFalse(shipComponent.isWelded());
    }

    @Test
    void shouldThrowComponent(){
        game.throwComponent(player1);
        game.pickComponentFromShipBoard(player1, 7, 7);
        game.throwComponent(player1);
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
        game.throwComponent(player2, 20, 20);
        game.pickComponent(player2);
        game.throwComponent(player2, 13, 1);
    }

    @Test
    void shouldPickComponentFromGrid(){
        game.pickComponent(player1);
        ShipComponent shipComponent = player1.getHandledComponent();
        game.throwComponent(player1, 0, 0);
        game.pickComponent(player2, 0, 0);
        assertEquals(shipComponent, player2.getHandledComponent());
        game.pickComponent(player2, 1, 1);
        game.throwComponent(player2, 1, 1);
        assertEquals(shipComponent, assemblingBoard.getFlippedGrid()[1][1]);
        game.pickComponent(player1, 20, 12);
        game.pickComponent(player1);
        shipComponent = player1.getHandledComponent();
        game.placeComponent(player1, 6, 6);
        assertFalse(shipComponent.isWelded());
        game.pickComponent(player1, 1, 1);
        assertTrue(shipComponent.isWelded());
    }

    @Test
    void shouldPickComponentFromShipBoard(){
        ShipComponent component = player1.getShipBoard().getComponent(7, 7);
        game.pickComponentFromShipBoard(player1, 7, 7);
        assertEquals(component, player1.getHandledComponent());
        game.pickComponentFromShipBoard(player1, 6, 6);
        assertEquals(component, player1.getHandledComponent());
        game.placeComponent(player1, 7, 7);
        game.pickComponent(player1);
        assertTrue(component.isWelded());
        component = player1.getHandledComponent();
        game.placeComponent(player1, 5, 6);
        game.pickComponentFromShipBoard(player1, 7, 7);
        assertNotEquals(component, player1.getShipBoard().getComponent(7, 7));
        game.pickComponentFromShipBoard(player1, 15, -4);
        game.pickComponentFromShipBoard(player1, 5, 6);
        assertEquals(component, player1.getHandledComponent());
        assertNull(player1.getShipBoard().getComponent(5, 6));
    }

    @Test
    void shouldPickComponentFromBookedComponents(){
        game.pickComponentFromBookedComponents(player1, 1);
        assertNull(player1.getHandledComponent());
        game.pickComponent(player1);
        ShipComponent component = player1.getHandledComponent();
        game.setBookedComponent(player1);
        game.pickComponentFromBookedComponents(player1, 2);
        assertNull(player1.getHandledComponent());
        game.pickComponentFromBookedComponents(player1, 0);
        assertNull(player1.getHandledComponent());
        game.pickComponentFromBookedComponents(player1, 1);
        assertEquals(component, player1.getHandledComponent());
        game.setBookedComponent(player1);
        game.pickComponent(player1);
        component = player1.getHandledComponent();
        game.pickComponentFromBookedComponents(player1, 1);
        assertEquals(component, player1.getHandledComponent());
        game.setBookedComponent(player1);
        game.pickComponentFromBookedComponents(player1, 2);
        assertEquals(component, player1.getHandledComponent());
    }

    @Test
    void shouldRotateComponent(){
        game.pickComponent(player1);
        do {
            if(player1.getHandledComponent().getPointing() == null)
                game.throwComponent(player1);
            game.pickComponent(player1);
        }while (player1.getHandledComponent().getPointing() == null);
        do {
            game.rotateComponent(player1, true);
        }while(!player1.getHandledComponent().getPointing().equals(Side.NORTH));
        try {
            game.placeComponent(player1, 6, 6);
        } catch (Exception e) {
            fail();
        }
        assertNotNull(player1.getShipBoard().getComponent(6, 6));
        game.rotateComponent(player1, 6, 6 , true);
        assertNotNull(player1.getShipBoard().getComponent(6, 6));
        assertEquals(Side.EAST, player1.getShipBoard().getComponent(6, 6).getPointing());
        game.rotateComponent(player1, 6, 6 , 2, false);
        assertEquals(Side.WEST, player1.getShipBoard().getComponent(6, 6).getPointing());
        game.rotateComponent(player1, 6, 6 , 3, true);
        assertEquals(Side.SOUTH, player1.getShipBoard().getComponent(6, 6).getPointing());
        game.rotateComponent(player1, 6, 6 , 7, true);
        assertEquals(Side.EAST, player1.getShipBoard().getComponent(6, 6).getPointing());
        System.out.print("SHOULD THROW EXCEPTION: ");
        game.rotateComponent(player1, 8, 5 , true);
        game.pickComponent(player1);
        System.out.print("SHOULD THROW EXCEPTION: ");
        game.rotateComponent(player1, 7, 7 , true);
        game.throwComponent(player1);
        System.out.print("SHOULD THROW EXCEPTION: ");
        game.rotateComponent(player1, -2, 15 , true);
    }

    @Test
    void shouldCheckCardPile(){
        try {
            game.checkCardPile(player1, 3);
        } catch (Exception e) {
            fail();
        }
        assertTrue(player1.getShipBoard().getComponent(7, 7).isWelded());
        game.pickComponent(player1);
        System.out.print("SHOULD THROW HANDLINGCOMPONENT EXCEPTION: ");
        game.checkCardPile(player1, 3);
        game.throwComponent(player1);
        System.out.print("SHOULD THROW INDEX EXCEPTION: ");
        game.checkCardPile(player1, 0);
    }

    @Test
    void startGame() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.startGame());
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void addPlayer(){
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.addPlayer("maradona"));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void leaveGame() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.leaveGame(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void continueGame() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.continueGame(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void startChecking() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.startChecking());
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void removeComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.removeComponent(player1, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void endChecking() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.endChecking());
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void placeInhabitant() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.placeInhabitant(player1, null, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void finishPlacingInhabitants() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.finishPlacingInhabitants(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void getFirstCard() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.getFirstCard(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    public void acceptEnginePower() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.acceptEnginePower(0, 0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    public void declineEnginePower() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.declineEnginePower(0, 0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    public void declineFirePower() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.declineFirePower(0,0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    public void acceptFirePower() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.acceptFirePower(0,0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void acceptPaymentAndReward() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.acceptPaymentAndReward(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void removeAstro() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.removeAstro(0, 0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void decline() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.decline(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void accept() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.accept(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void stopEffect() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.stopEffect(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void removeResources() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.removeResources(0, 0, null, 0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void addResources() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.addResources(0, 0, null, 0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void choosePlanet() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.choosePlanet(player1, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void removeBatteryFromComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.removeBatteryFromComponent(0, 0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void removeRare() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.removeRare(0, 0, 0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void rollShotDice() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.rollShotDice(player1, null));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void declineShield() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.declineShield(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void activateShield() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.activateShield(player1, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void rollMeteorDice() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.rollMeteorDice(player1, null));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void activateDoubleCannon() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.activateDoubleCannon(player1, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void declineDoubleCannon() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.declineDoubleCannon(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void acceptReward() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.acceptReward(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void declineReward() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.declineReward(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void removeAnInhabitant() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.removeAnInhabitant(player1, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void removeBattery() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.removeBattery(0, 0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void checkTurn() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.checkTurn());
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void chooseBestShip() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.chooseBestShip(player1, player2));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void applyEffect() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.applyEffect(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }
}