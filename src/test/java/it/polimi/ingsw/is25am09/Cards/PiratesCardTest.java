package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Meteor;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.Game.*;
import it.polimi.ingsw.is25am09.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.*;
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
    String path;
    Shot shot1;
    List<Shot> shots;
    Map<Side, Integer> connectorsMap;
    CabinComponent cabin;
    EnergyHolderComponent energyHolder;
    ShieldComponent shield;

    @BeforeEach
    void setUp() {
        this.path = "src/data.json";
        this.game = new Game();

        this.dice = new Dice("nome", "descrizione", 6);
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

        try {
            player = new Player(1, "Filippo", game, RocketColor.BLUE, game.getFlightBoard());
            player2 = new Player(2, "Riccardo", game, RocketColor.RED, game.getFlightBoard());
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
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, 5, 6, shots);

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
        assertEquals(0, game.getInternalState(), "Internal state should be 4");
    }

    @Test
    void testPiratesDefeated() throws Exception {
        this.shot1 = new Shot(0, Side.NORTH);
        this.shots.add(shot1);
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, 5, 6, shots);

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
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, 5, 6, shots);

        game.setCurrentCard(piratesCard);
        game.setInternalState(1);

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
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, 5, 6, shots);
        game.setCurrentCard(piratesCard);
        piratesCard.setValidShots(false);
        piratesCard.setShotsDirections(5);

        CabinComponent cabin = new CabinComponent(connectorsMap, new ArrayList<>());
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

        game.setInternalState(2);

        // Azione
        piratesCard.applyEffect(player);

        // Asserzioni
        assertNotNull(board.getComponent(8,8));
        assertEquals(-1, game.getInternalState());
    }

    // the player has no shields available and hence the shot hits the player
    @Test
    void testSmallShotNotBlocked() throws Exception {
        this.shot1 = new Shot(0, Side.NORTH);
        shots.add(shot1);
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, 5, 6, shots);
        game.setCurrentCard(piratesCard);
        piratesCard.setValidShots(true);
        piratesCard.setShotsDirections(8); // change this for a different test

        CabinComponent cabin = new CabinComponent(connectorsMap, new ArrayList<>());
        if(board.isUsableCoordinates(8,8))
            board.placeComponent(cabin, 8,8);

        piratesCard.addDefeatedPlayer(player);
        game.setInternalState(2);

        // Azione
        piratesCard.applyEffect(player);

        // Asserzioni
        assertNotNull(board.getComponent(8,8));
        assertEquals(-1, game.getInternalState());

    }

    @Test
    void testSmallShotBlockedByShield() throws Exception {
        this.shot1 = new Shot(0, Side.NORTH);
        shots.add(shot1);
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, 5, 6, shots);
        game.setCurrentCard(piratesCard);
        piratesCard.setValidShots(true);
        piratesCard.setShotsDirections(8); // change this for a different test

        ShieldComponent shield = new ShieldComponent(connectorsMap, Side.NORTH);
        if(board.isUsableCoordinates(8,8))
            board.placeComponent(shield, 8,8);

        EnergyHolderComponent energyHolder = new EnergyHolderComponent(connectorsMap, 2, 2);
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

        piratesCard.removeBattery(8, 8, player);
        assertEquals(-1, game.getInternalState());
    }

    // changing the direction of the meteor to a direction without a component, the meteor won't hit anything
    @Test
    void testBigMeteorNotBlocked() throws Exception {
        this.shot1 = new Shot(1, Side.NORTH);
        shots.add(shot1);
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, 5, 6, shots);
        game.setCurrentCard(piratesCard);
        piratesCard.setValidShots(true);
        piratesCard.setShotsDirections(8); // change this for a different test

        CabinComponent cabin = new CabinComponent(connectorsMap, new ArrayList<>());
        if(board.isUsableCoordinates(8,8))
            board.placeComponent(cabin, 8,8);

        piratesCard.addDefeatedPlayer(player);
        game.setInternalState(2);

        piratesCard.applyEffect(player);

        // Asserzioni
        assertNotNull(board.getComponent(8,8));
        assertEquals(-1, game.getInternalState());
    }

    @Test
    void testAcceptReward() throws Exception {
        this.shot1 = new Shot(0, Side.NORTH);
        this.shots.add(shot1);
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, 5, 6, shots);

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
        assertEquals(-1, game.getInternalState(), "Internal state should be -1");
    }

    @Test
    void testDeclineReward() throws Exception {
        this.shot1 = new Shot(0, Side.NORTH);
        this.shots.add(shot1);
        this.piratesCard = new PiratesCard("Pirates", 3, false, game, 2, 5, 6, shots);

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
        assertEquals(-1, game.getInternalState(), "Internal state should be -1");
    }

}