package it.polimi.ingsw.is25am09.Cards;

import it.polimi.ingsw.is25am09.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Meteor;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.Cards.MeteorShowerCard;
import it.polimi.ingsw.is25am09.Game.*;
import it.polimi.ingsw.is25am09.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.*;

import static org.junit.jupiter.api.Assertions.*;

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
     String path;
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

        meteors = new ArrayList<>();

        connectorsMap = new HashMap<>();
        connectorsMap.put(Side.NORTH, 1);
        connectorsMap.put(Side.SOUTH, 1);
        connectorsMap.put(Side.EAST, 1);
        connectorsMap.put(Side.WEST, 1);
    }

    @Test
    void testRollMeteorDice() throws Exception {
        this.met1 = new Meteor(0, Side.NORTH);
        meteors.add(met1);
        this.meteorShower = new MeteorShowerCard("MeteorShower", 3, false, game, 2, meteors);
        game.setCurrentCard(meteorShower);
        game.setInternalState(0);

        // Azione
        meteorShower.rollMeteorDice(player, dice);

        // Asserzioni
        assertEquals(1, meteorShower.getNumDicesRolled(), "Il numero di lanci dei dadi non è corretto");
        assertEquals(1, meteorShower.getShotIndex(), "L'indice del colpo non è stato aggiornato correttamente");
    }

    @Test
    void testMissedMeteor() throws Exception {
        this.met1 = new Meteor(0, Side.NORTH);
        meteors.add(met1);
        this.meteorShower = new MeteorShowerCard("MeteorShower", 3, false, game, 2, meteors);
        game.setCurrentCard(meteorShower);
        meteorShower.setValidShots(false);
        meteorShower.setShotsDirections(5);

        CabinComponent cabin = new CabinComponent(connectorsMap, new ArrayList<>());
        if(board.isUsableCoordinates(8,8)){
            board.placeComponent(cabin, 8,8);
        }

        game.setInternalState(1);

        // Azione
        meteorShower.applyEffect(player);

        // Asserzioni
        assertNotNull(board.getComponent(8,8));
        assertEquals(-1, game.getInternalState());
    }

    // changing the direction of the meteor to a direction without a component, the meteor won't hit anything
    @Test
    void testSmallMeteorNotBlocked() throws Exception {
        this.met1 = new Meteor(0, Side.NORTH);
        meteors.add(met1);
        this.meteorShower = new MeteorShowerCard("MeteorShower", 3, false, game, 2, meteors);
        game.setCurrentCard(meteorShower);
        meteorShower.setValidShots(true);
        meteorShower.setShotsDirections(8); // change this for a different test

        CabinComponent cabin = new CabinComponent(connectorsMap, new ArrayList<>());
        if(board.isUsableCoordinates(8,8))
            board.placeComponent(cabin, 8,8);

        game.setInternalState(1);

        // Azione
        meteorShower.applyEffect(player);

        // Asserzioni
        assertNotNull(board.getComponent(8,8));
        assertEquals(-1, game.getInternalState());

    }

    @Test
    void testSmallMeteorBlockedByShield() throws Exception {
        this.met1 = new Meteor(0, Side.NORTH);
        meteors.add(met1);
        this.meteorShower = new MeteorShowerCard("MeteorShower", 3, false, game, 2, meteors);
        game.setCurrentCard(meteorShower);
        meteorShower.setValidShots(true);
        meteorShower.setShotsDirections(8); // change this for a different test

        ShieldComponent shield = new ShieldComponent(connectorsMap, Side.NORTH);
        if(board.isUsableCoordinates(8,8))
            board.placeComponent(shield, 8,8);

        EnergyHolderComponent energyHolder = new EnergyHolderComponent(connectorsMap, 2, 2);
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

        meteorShower.removeBattery(8, 8, player);
        assertEquals(-1, game.getInternalState());
    }

    // changing the direction of the meteor to a direction without a component, the meteor won't hit anything
    @Test
    void testBigMeteorNotBlocked() throws Exception {
        this.met1 = new Meteor(1, Side.NORTH);
        meteors.add(met1);
        this.meteorShower = new MeteorShowerCard("MeteorShower", 3, false, game, 2, meteors);
        game.setCurrentCard(meteorShower);
        meteorShower.setValidShots(true);
        meteorShower.setShotsDirections(8); // change this for a different test

        CabinComponent cabin = new CabinComponent(connectorsMap, new ArrayList<>());
        if(board.isUsableCoordinates(8,8))
            board.placeComponent(cabin, 8,8);

        game.setInternalState(1);

        // Azione
        meteorShower.applyEffect(player);

        // Asserzioni
        assertNotNull(board.getComponent(8,8));
        assertEquals(-1, game.getInternalState());
    }


    @Test
    void testBigMeteorBlockedByDoubleCannon() throws Exception {
        this.met1 = new Meteor(1, Side.NORTH);
        meteors.add(met1);
        this.meteorShower = new MeteorShowerCard("MeteorShower", 3, false, game, 2, meteors);
        game.setCurrentCard(meteorShower);
        meteorShower.setValidShots(true);
        meteorShower.setShotsDirections(8); // change this for a different test

        DoubleCannonComponent doubleCannon = new DoubleCannonComponent(connectorsMap);
        if(board.isUsableCoordinates(8,8))
            board.placeComponent(doubleCannon, 8,8);

        EnergyHolderComponent energyHolder = new EnergyHolderComponent(connectorsMap, 2, 2);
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

        meteorShower.removeBattery(8, 8, player);
        assertEquals(-1, game.getInternalState());
    }

    @Test
    void testBigMeteorBlockedBySingleCannon() throws Exception {
        this.met1 = new Meteor(1, Side.NORTH);
        meteors.add(met1);
        this.meteorShower = new MeteorShowerCard("MeteorShower", 3, false, game, 2, meteors);
        game.setCurrentCard(meteorShower);
        meteorShower.setValidShots(true);
        meteorShower.setShotsDirections(8); // change this for a different test

        CannonComponent singleCannon = new CannonComponent(connectorsMap);
        if(board.isUsableCoordinates(8,8))
            board.placeComponent(singleCannon, 8,8);


        game.setInternalState(1);

        meteorShower.applyEffect(player);
        assertEquals(3, game.getInternalState());
    }

    // -------------------- Test per flusso completo ----------------------
    @Test
    void testCompleteExecution() throws Exception {

        game.getFlightBoard().moveRocket(player.getRocket(), 1);
        ShipComponent cabinP1 = new CabinComponent(connectorsMap, new ArrayList<>());
        if(board.isUsableCoordinates(8,8))
            board.placeComponent(cabinP1, 8,8);

        // Entrambi 0 crew, prendo quello pìù avanti (Tommaso)

        wzCard = new WarZoneCard("WarZone", 2, true, game, 1,
                warZoneLines, penaltyLines, penaltyValues, new ArrayList<>());

        game.setCurrentCard(wzCard);
        wzCard.applyEffectCard();

        int posAfter = game.getFlightBoard().getRocketPosition(player1.getRocket());
        assertEquals(21, posAfter);
        assertEquals(-1, game.getInternalState());

        // CREWLOSS: aggiungiamo una cabina con 2 astro a player1
        ShipComponent cabin = new CabinComponent(connectorsMap, new ArrayList<>());
        cabin.addAnAstroDude(InhabitantsType.NORMAL);
        cabin.addAnAstroDude(InhabitantsType.NORMAL);
        if(board1.isUsableCoordinates(8,7))
            board1.placeComponent(cabin, 8,7);

        game.setCurrentPlayer(player1);
        wzCard.addEnginePowerValue(player1, 3);

        game.setCurrentPlayer(player2);
        wzCard.addEnginePowerValue(player2, 5);

        // Dovrebbe aumentare l'indice della penalità automaticamente
        wzCard.applyEffectCard();
        assertEquals(2, game.getInternalState());
        wzCard.removeAstro(8,7);
        wzCard.removeAstro(8,7);
        assertEquals(-1, game.getInternalState());

        // RESOURCESLOSS: aggiungiamo un componente HOLD con 4 unità di BLUE
        Map<ResourceType, Integer> holdRes = new HashMap<>();
        holdRes.put(ResourceType.BLUE, 0);
        ShipComponent holdComp = new HoldComponent(connectorsMap, 4, holdRes);
        holdComp.addResources(ResourceType.BLUE, 4);
        if(board1.isUsableCoordinates(8,6))
            board1.placeComponent(holdComp, 8,6);

        game.setCurrentPlayer(player1);
        wzCard.addFirePowerValue(player1, 2.5);
        game.setCurrentPlayer(player2);
        wzCard.addFirePowerValue(player2, 3.5);

        wzCard.setPriceInResources(3);
        wzCard.applyEffectCard();

        assertEquals(3, game.getInternalState());

        while(game.getInternalState() == 3) {
            wzCard.removeResources(8,6, ResourceType.BLUE, 1);
        }

        assertEquals(0, wzCard.getPriceInResources());
        assertEquals(-1, game.getInternalState());
    }




}