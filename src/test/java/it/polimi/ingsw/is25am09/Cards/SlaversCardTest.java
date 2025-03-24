package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Boards.ShipBoard;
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


class SlaversCardTest {

    Game game;
    Player player;
    Player player2;
    ShipBoard board; // board di player1
    SlaversCard slaversCard;
    Map<Side, Integer> connectorsMap;
    CabinComponent cabin;

    @BeforeEach
    void setUp() {
        this.game = new Game();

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

        connectorsMap = new HashMap<>();
        connectorsMap.put(Side.NORTH, 1);
        connectorsMap.put(Side.SOUTH, 1);
        connectorsMap.put(Side.EAST, 1);
        connectorsMap.put(Side.WEST, 1);

        cabin = new CabinComponent(connectorsMap, new ArrayList<>());
    }

    // case: the player is defeated but has not enough inhabitants to remove
    @Test
    void testSlaversNotDefeated() throws Exception {
        this.slaversCard = new SlaversCard("Slavers", 3, false, game, 2, 5, 6, 1);

        game.setCurrentCard(slaversCard);
        game.setInternalState(0);
        slaversCard.increaseFireOrEngine(5);

        try {
            slaversCard.attackResult(player);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        assertEquals(false, slaversCard.getDefeated(), "PiratesCard should be defeated");
        assertEquals(1, game.getInternalState(), "Internal state should be 1");
    }

    // case: the player is defeated and has enough inhabitants to remove
    @Test
    void testInhabitantRemoval() throws Exception {
        this.slaversCard = new SlaversCard("Slavers", 3, false, game, 2, 5, 6, 1);

        game.setCurrentCard(slaversCard);
        game.setInternalState(0);
        slaversCard.increaseFireOrEngine(5);
        cabin.addAnAstroDude(InhabitantsType.NORMAL);
        cabin.addAnAstroDude(InhabitantsType.NORMAL);

        if(board.isUsableCoordinates(6, 5)) {
            board.placeComponent(cabin, 6, 5);
            assertEquals(cabin, board.getComponent(6, 5));
        }

        try {
            slaversCard.attackResult(player);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        assertEquals(false, slaversCard.getDefeated(), "PiratesCard should be defeated");
        assertEquals(1, game.getInternalState(), "Internal state should be 1");

        slaversCard.removeAnInhabitant(player, 6, 5);
        assertEquals(-1, game.getInternalState(), "Internal state should be -1"); // it is not correct because the check turn method changes it
    }

    // the player defeats the enemies
    @Test
    void testSlaversDefeated() throws Exception {
        this.slaversCard = new SlaversCard("Slavers", 3, false, game, 2, 5, 6, 1);

        game.setCurrentCard(slaversCard);
        game.setInternalState(0);
        slaversCard.increaseFireOrEngine(7);

        try {
            slaversCard.attackResult(player);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        assertEquals(true, slaversCard.getDefeated(), "PiratesCard should be defeated");
        assertEquals(4, game.getInternalState(), "Internal state should be 4");
    }

    @Test
    void testAcceptReward() throws Exception {
        this.slaversCard = new SlaversCard("Slavers", 3, false, game, 2, 5, 6, 1);

        game.setCurrentCard(slaversCard);
        game.setInternalState(0);
        slaversCard.increaseFireOrEngine(7);

        try {
            slaversCard.attackResult(player);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        assertEquals(true, slaversCard.getDefeated(), "PiratesCard should be defeated");
        assertEquals(4, game.getInternalState(), "Internal state should be 4");

        slaversCard.acceptReward(player);
        assertEquals(-1, game.getInternalState(), "Internal state should be -1");
    }

    @Test
    void testDeclineReward() throws Exception {
        this.slaversCard = new SlaversCard("Slavers", 3, false, game, 2, 5, 6, 1);

        game.setCurrentCard(slaversCard);
        game.setInternalState(0);
        slaversCard.increaseFireOrEngine(7);

        try {
            slaversCard.attackResult(player);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        assertEquals(true, slaversCard.getDefeated(), "PiratesCard should be defeated");
        assertEquals(4, game.getInternalState(), "Internal state should be 4");

        slaversCard.declineReward(player);
        assertEquals(-1, game.getInternalState(), "Internal state should be -1");
    }

}