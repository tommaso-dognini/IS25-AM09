package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.Model.Cards.PiratesCard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class PiratesCardTest {

    Game game;
    Player player;
    Player player2;
    ShipBoard board; // board di player1
    Dice dice;
    PiratesCard piratesCard;
    Shot shot1;
    List<Shot> shots;
    Map<Side, Integer> connectorsMap;
    CabinComponent cabin;
    EnergyHolderComponent energyHolder;
    ShieldComponent shield;

    @BeforeEach
    void setUp() {
        this.game = new Game("", null, 2);

        try {
            player = new Player("Filippo", game, RocketColor.BLUE, game.getFlightBoard());
            player2 = new Player("Riccardo", game, RocketColor.RED, game.getFlightBoard());
        } catch(Exception e){
            System.out.println(e);
        }
        try {
            game.getFlightBoard().initRocketPositions(player.getRocket());
            game.getFlightBoard().initRocketPositions(player2.getRocket());
        } catch(Exception e){
            System.out.println(e);
        }

        this.board = player.getShipBoard();

        List<Player> players = game.getPlayers();
        if(!players.contains(player)) players.add(player);
        if(!players.contains(player2)) players.add(player2);

        game.setCurrentPlayer(player);

        game.setState(game.getStatesMap().get("TURN"));
        game.setInternalState(0);

        shots = new ArrayList<>();

        connectorsMap = new HashMap<>();
        connectorsMap.put(Side.NORTH, 1);
        connectorsMap.put(Side.SOUTH, 1);
        connectorsMap.put(Side.EAST, 1);
        connectorsMap.put(Side.WEST, 1);
    }

    @Test
    void testPiratesNotDefeated() throws Exception {
        this.shot1 = new Shot(0, Side.NORTH);
        this.shots.add(shot1);
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, "", 5, 6, shots);

        game.setCurrentCard(piratesCard);
        game.setInternalState(0);
        piratesCard.increaseFireOrEngine(5);

        try {
            piratesCard.attackResult(player);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        assertEquals(false, piratesCard.getDefeated(), "PiratesCard should be defeated");
        assertEquals(player, piratesCard.getFirstDefeated(), "First defeated should be player");
        assertEquals(1, piratesCard.getDefeatedPlayers().size(), "Defeated players should be 1");
        assertEquals(0, game.getInternalState(), "Internal state should be 0");
    }

    @Test
    void testPiratesDefeated() throws Exception {
        this.shot1 = new Shot(0, Side.NORTH);
        this.shots.add(shot1);
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, "",5, 6, shots);

        game.setCurrentCard(piratesCard);
        game.setInternalState(0);
        piratesCard.increaseFireOrEngine(7);

        try {
            piratesCard.attackResult(player);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        assertEquals(true, piratesCard.getDefeated(), "PiratesCard should be defeated");
        assertEquals(4, game.getInternalState(), "Internal state should be 4");
    }

    @Test
    void testRollMeteorDice() throws Exception {
        this.dice = new Dice("nome", "descrizione", 6);
        this.shot1 = new Shot(0, Side.NORTH);
        this.shots.add(shot1);
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, "",5, 6, shots);

        game.setCurrentCard(piratesCard);
        game.setInternalState(1);
        this.game.setCurrentPlayer(player);
        this.game.getCurrentCard().setFirstDefeated(player);

        // Azione
        piratesCard.rollShotDice(player, dice);

        // Asserzioni
        assertEquals(1, piratesCard.getNumDicesRolled(), "Il numero di lanci dei dadi non è corretto");
        assertEquals(2, this.game.getInternalState(), "Internal state should be 2");
    }

    // test player defeated + missed shot
    @Test
    void testMissedShot() throws Exception {
        this.shot1 = new Shot(0, Side.NORTH);
        shots.add(shot1);
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, "", 5, 6, shots);
        game.setCurrentCard(piratesCard);
        piratesCard.setValidShots(false);
        piratesCard.setShotsDirections(5);

        CabinComponent cabin = new CabinComponent(connectorsMap,"", false, new ArrayList<>());
        if(board.isUsableCoordinates(8,8)){
            board.placeComponent(cabin, 8,8);
        }

        game.setInternalState(0);
        piratesCard.increaseFireOrEngine(5);

        try {
            piratesCard.attackResult(player);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


        this.game.setCurrentPlayer(player);
        this.game.setState(this.game.getStatesMap().get("TURN"));
        game.setInternalState(2);
        // Azione
        try {
            piratesCard.applyEffect(player);
        } catch (Exception e) {
            System.out.println("State: " + game.getInternalState() + " States: " + game.getState());
            throw new RuntimeException(e);
        }

        // Asserzioni
        assertNotNull(board.getComponent(8,8));
        assertEquals(0, game.getInternalState());
    }

    // the player has no shields available and hence the shot hits the player
    @Test
    void testSmallShotNotBlocked() throws Exception {
        this.shot1 = new Shot(0, Side.NORTH);
        shots.add(shot1);
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, "",5, 6, shots);
        game.setCurrentCard(piratesCard);
        piratesCard.setValidShots(true);
        piratesCard.setShotsDirections(8); // change this for a different test

        CabinComponent cabin = new CabinComponent(connectorsMap, "", false, new ArrayList<>());
        if(board.isUsableCoordinates(8,8))
            board.placeComponent(cabin, 8,8);

        piratesCard.addDefeatedPlayer(player);
        game.setInternalState(2);

        // Azione
        piratesCard.applyEffect(player);

        // Asserzioni
        assertNull(board.getComponent(8,8));
        assertEquals(0, game.getInternalState());

    }

    @Test
    void testSmallShotBlockedByShield() throws Exception {
        this.shot1 = new Shot(0, Side.NORTH);
        shots.add(shot1);
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, "",5, 6, shots);
        game.setCurrentCard(piratesCard);
        piratesCard.setValidShots(true);
        piratesCard.setShotsDirections(8); // change this for a different test

        ShieldComponent shield = new ShieldComponent(connectorsMap, "", false,Side.NORTH);
        if(board.isUsableCoordinates(8,8))
            board.placeComponent(shield, 8,8);

        EnergyHolderComponent energyHolder = new EnergyHolderComponent(connectorsMap, "", false, 2, 2);
        // Testato anche se non ho batterie e funziona
        energyHolder.fillBattery();

        if(board.isUsableCoordinates(8,7))
            board.placeComponent(energyHolder, 8,7);

        piratesCard.addDefeatedPlayer(player);
        game.setInternalState(2);

        piratesCard.applyEffect(player);
        assertEquals(3, game.getInternalState());

        piratesCard.activateShield(player, 8, 8);
        //piratesCard.declineShield(player);
        assertEquals(-5, game.getInternalState());

        piratesCard.removeBattery(8, 7, player);
        assertEquals(0, game.getInternalState());
    }

    // changing the direction of the meteor to a direction without a component, the meteor won't hit anything
    @Test
    void testBigMeteorNotBlocked() throws Exception {
        this.shot1 = new Shot(1, Side.NORTH);
        shots.add(shot1);
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, "",5, 6, shots);
        game.setCurrentCard(piratesCard);
        piratesCard.setValidShots(true);
        piratesCard.setShotsDirections(8); // change this for a different test

        CabinComponent cabin = new CabinComponent(connectorsMap, "", false,new ArrayList<>());
        if(board.isUsableCoordinates(8,8))
            board.placeComponent(cabin, 8,8);

        piratesCard.addDefeatedPlayer(player);
        game.setInternalState(2);

        piratesCard.applyEffect(player);

        // Asserzioni
        assertNull(board.getComponent(8,8));
        assertEquals(0, game.getInternalState());
    }

    @Test
    void testAcceptReward() throws Exception {
        this.shot1 = new Shot(0, Side.NORTH);
        this.shots.add(shot1);
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, "",5, 6, shots);

        game.setCurrentCard(piratesCard);
        game.setInternalState(0);
        piratesCard.increaseFireOrEngine(7);

        try {
            piratesCard.attackResult(player);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        assertEquals(true, piratesCard.getDefeated(), "PiratesCard should be defeated");
        assertEquals(4, game.getInternalState(), "Internal state should be 4");

        piratesCard.acceptReward(player);
        assertEquals(0, game.getInternalState(), "Internal state should be -1");
    }

    @Test
    void testDeclineReward() throws Exception {
        this.shot1 = new Shot(0, Side.NORTH);
        this.shots.add(shot1);
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, "",5, 6, shots);

        game.setCurrentCard(piratesCard);
        game.setInternalState(0);
        piratesCard.increaseFireOrEngine(7);

        try {
            piratesCard.attackResult(player);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        assertEquals(true, piratesCard.getDefeated(), "PiratesCard should be defeated");
        assertEquals(4, game.getInternalState(), "Internal state should be 4");

        piratesCard.declineReward(player);
        assertEquals(0, game.getInternalState(), "Internal state should be -1");
    }

}