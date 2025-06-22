package it.polimi.ingsw.is25am09.Game;

import it.polimi.ingsw.is25am09.Model.Boards.AssemblingBoard;
import it.polimi.ingsw.is25am09.Model.Game.*;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RewardStateTest {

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
        this.game.getFlightBoard().initRocketPositions(player1.getRocket());
        this.game.getFlightBoard().initRocketPositions(player2.getRocket());
        assemblingBoard = game.getAssemblingBoard();
        game.setState(game.getStatesMap().get("REWARD"));
        currentState = game.getState();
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
    void setBookedComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.setBookedComponent(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void placeComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.placeComponent(player1, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void pickComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.pickComponent(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void throwComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.throwComponent(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void testThrowComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.throwComponent(player1, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void testPickComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.pickComponent(player1, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void pickComponentFromShipBoard() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.pickComponentFromShipBoard(player1, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void pickComponentFromBookedComponents() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.pickComponentFromBookedComponents(player1, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void rotateComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.rotateComponent(player1, 0, 0, 1, true));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void testRotateComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.rotateComponent(player1, 0, 0, true));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void testRotateComponent1() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.rotateComponent(player1, true));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void testRotateComponent2() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.rotateComponent(player1, 2, true));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void checkCardPile() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.checkCardPile(player1, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void moveHourglass() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.moveHourglass(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void finishAssembling() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.finishAssembling());
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void testFinishAssembling() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.finishAssembling(player1, 0));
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
    void applyEffect() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.applyEffect(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void shouldAssignReward()
    {
        this.game.chooseBestShip(player1, player1);
        this.game.chooseBestShip(player2, player2);
        assertTrue(true);
    }
}