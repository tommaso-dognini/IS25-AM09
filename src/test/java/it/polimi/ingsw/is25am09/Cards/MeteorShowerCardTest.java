package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.Meteor;
import it.polimi.ingsw.is25am09.Model.Cards.MeteorShowerCard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;

import static org.junit.jupiter.api.Assertions.*;

import it.polimi.ingsw.is25am09.Model.ShipComponents.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class MeteorShowerCardTest {

     Game game;
     Player player;
     Player player2;
     ShipBoard board; // board di player1
     Dice dice;
     MeteorShowerCard meteorShower;
     Meteor met1;
     Meteor met2;
     Meteor met3;
     List<Meteor> meteors;
     Map<Side, Integer> connectorsMap;
     CabinComponent cabin;
     EnergyHolderComponent energyHolder;
     ShieldComponent shield;
     CannonComponent singleCannon;
     DoubleCannonComponent doubleCannon;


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

        meteors = new ArrayList<>();

        connectorsMap = new HashMap<>();
        connectorsMap.put(Side.NORTH, 1);
        connectorsMap.put(Side.SOUTH, 1);
        connectorsMap.put(Side.EAST, 1);
        connectorsMap.put(Side.WEST, 1);
    }

    @Test
    void testRollMeteorDice() throws Exception {
        this.dice = new Dice("nome", "descrizione", 6);
        this.met1 = new Meteor(0, Side.NORTH);
        meteors.add(met1);
        this.meteorShower = new MeteorShowerCard("MeteorShower", 3, false, game, 2,"", meteors);
        game.setCurrentCard(meteorShower);
        game.setInternalState(0);

        // Azione
        meteorShower.rollMeteorDice(player, dice);

        // Asserzioni
        assertEquals(1, meteorShower.getNumDicesRolled(), "Il numero di lanci dei dadi non è corretto");
        assertEquals(1, game.getInternalState());
    }

    @Test
    void testMissedMeteor() throws Exception {
        this.met1 = new Meteor(0, Side.NORTH);
        meteors.add(met1);
        this.meteorShower = new MeteorShowerCard("MeteorShower", 3, false, game, 2,"", meteors);
        game.setCurrentCard(meteorShower);
        meteorShower.setValidShots(false);
        meteorShower.setShotsDirections(5);

        CabinComponent cabin = new CabinComponent(connectorsMap, "", false, new ArrayList<>());
        if(board.isUsableCoordinates(8,8)){
            board.placeComponent(cabin, 8,8);
        }

        game.setInternalState(1);

        // Azione
        meteorShower.applyEffect(player);

        // Asserzioni
        assertNotNull(board.getComponent(8,8));
        assertEquals(0, game.getInternalState());
    }

    // changing the direction of the meteor to a direction without a component, the meteor won't hit anything
    @Test
    void testSmallMeteorNotBlocked() throws Exception {
        this.met1 = new Meteor(0, Side.NORTH);
        meteors.add(met1);
        this.meteorShower = new MeteorShowerCard("MeteorShower", 3, false, game, 2,"", meteors);
        game.setCurrentCard(meteorShower);
        meteorShower.setValidShots(true);
        meteorShower.setShotsDirections(8); // change this for a different test

        CabinComponent cabin = new CabinComponent(connectorsMap, "", false,new ArrayList<>());
        if(board.isUsableCoordinates(8,8))
            board.placeComponent(cabin, 8,8);

        game.setInternalState(1);

        // Azione
        meteorShower.applyEffect(player);

        // Asserzioni
        assertNull(board.getComponent(8,8));
        assertEquals(0, game.getInternalState());

    }

    @Test
    void testSmallMeteorBlockedByShield() throws Exception {
        this.met1 = new Meteor(0, Side.NORTH);
        meteors.add(met1);
        this.meteorShower = new MeteorShowerCard("MeteorShower", 3, false, game, 2, "",meteors);
        game.setCurrentCard(meteorShower);
        meteorShower.setValidShots(true);
        meteorShower.setShotsDirections(8); // change this for a different test

        ShieldComponent shield = new ShieldComponent(connectorsMap,"", false, Side.NORTH);
        if(board.isUsableCoordinates(8,8))
            board.placeComponent(shield, 8,8);

        EnergyHolderComponent energyHolder = new EnergyHolderComponent(connectorsMap, "", false,2, 2);
        // Testato anche se non ho batterie e funziona
        energyHolder.fillBattery();

        if(board.isUsableCoordinates(8,7))
            board.placeComponent(energyHolder, 8,7);

        game.setInternalState(1);


        meteorShower.applyEffect(player);
        assertEquals(2, game.getInternalState());

        meteorShower.activateShield(player, 8, 8);
        //meteorShower.declineShield(player);
        assertEquals(-5, game.getInternalState());

        meteorShower.removeBattery(8, 7, player);
        assertEquals(0, game.getInternalState());
    }

    // changing the direction of the meteor to a direction without a component, the meteor won't hit anything
    @Test
    void testBigMeteorNotBlocked() throws Exception {
        this.met1 = new Meteor(1, Side.NORTH);
        meteors.add(met1);
        this.meteorShower = new MeteorShowerCard("MeteorShower", 3, false, game, 2,"", meteors);
        game.setCurrentCard(meteorShower);
        meteorShower.setValidShots(true);
        meteorShower.setShotsDirections(8); // change this for a different test

        CabinComponent cabin = new CabinComponent(connectorsMap,"", false, new ArrayList<>());
        if(board.isUsableCoordinates(8,8))
            board.placeComponent(cabin, 8,8);

        game.setInternalState(1);

        // Azione
        meteorShower.applyEffect(player);

        // Asserzioni
        assertNull(board.getComponent(8,8));
        assertEquals(0, game.getInternalState());
    }

    @Test
    void testBigMeteorBlockedByDoubleCannon() throws Exception {
        this.met1 = new Meteor(1, Side.NORTH);
        meteors.add(met1);
        this.meteorShower = new MeteorShowerCard("MeteorShower", 3, false, game, 2,"", meteors);
        game.setCurrentCard(meteorShower);
        meteorShower.setValidShots(true);
        meteorShower.setShotsDirections(8); // change this for a different test

        DoubleCannonComponent doubleCannon = new DoubleCannonComponent(connectorsMap, "", false);
        if(board.isUsableCoordinates(8,8))
            board.placeComponent(doubleCannon, 8,8);

        EnergyHolderComponent energyHolder = new EnergyHolderComponent(connectorsMap, "", false,2, 2);
        // Testato anche se non ho batterie e funziona
        energyHolder.fillBattery();

        if(board.isUsableCoordinates(8,7))
            board.placeComponent(energyHolder, 8,7);

        game.setInternalState(1);

        meteorShower.applyEffect(player);
        assertEquals(3, game.getInternalState());

        meteorShower.activateDoubleCannon(player, 8, 8);
        //meteorShower.declineDoubleCannon(player);
        assertEquals(-5, game.getInternalState());

        meteorShower.removeBattery(8, 7, player);
        assertEquals(0, game.getInternalState());
    }

    @Test
    void testBigMeteorBlockedBySingleCannon() throws Exception {
        this.met1 = new Meteor(1, Side.NORTH);
        meteors.add(met1);
        this.meteorShower = new MeteorShowerCard("MeteorShower", 3, false, game, 2,"", meteors);
        game.setCurrentCard(meteorShower);
        meteorShower.setValidShots(true);
        meteorShower.setShotsDirections(8); // change this for a different test

        CannonComponent singleCannon = new CannonComponent(connectorsMap, "", false);
        if(board.isUsableCoordinates(8,8))
            board.placeComponent(singleCannon, 8,8);


        game.setInternalState(1);

        meteorShower.applyEffect(player);
        assertEquals(0, game.getInternalState());
    }

    // the test on a complete execution is not necessary given the card methods' structure

}