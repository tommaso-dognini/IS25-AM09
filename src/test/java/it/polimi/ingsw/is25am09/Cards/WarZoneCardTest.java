package it.polimi.ingsw.is25am09.Cards;

import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.PenaltyLine;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.WarZoneLine;
import it.polimi.ingsw.is25am09.Model.Cards.WarZoneCard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

public class WarZoneCardTest {

    Game game;
    Player player1;
    Player player2;
    ShipBoard board1; // board di player1
    WarZoneCard wzCard;
    Map<Side, Integer> connectorsMap;

    WarZoneLine[] warZoneLines = new WarZoneLine[] {
            WarZoneLine.LESSCREWMAN,
            WarZoneLine.LESSENGINEPOWER,
            WarZoneLine.LESSFIREPOWER,
            WarZoneLine.LESSFIREPOWER
    };
    PenaltyLine[] penaltyLines = new PenaltyLine[] {
            PenaltyLine.DAYLOSS,
            PenaltyLine.CREWLOSS,
            PenaltyLine.RESOURCESLOSS,
            PenaltyLine.SHOT
    };
    int[] penaltyValues = new int[] {5, 2, 3, 0};
    List<Shot> shotsList = new ArrayList<>();

    @BeforeEach
    void setUp(){
        game = new Game("", null, 2);
        try {
            player1 = new Player("Tommaso", game, RocketColor.BLUE, game.getFlightBoard());
            player2 = new Player("Riccardo", game, RocketColor.RED, game.getFlightBoard());
        } catch(Exception e){
            System.out.println(e);
        }
        try {
            game.getFlightBoard().initRocketPositions(player1.getRocket());
            game.getFlightBoard().initRocketPositions(player2.getRocket());
        } catch(Exception e){
            System.out.println(e);
        }
        this.board1 = player1.getShipBoard();

        List<Player> players = game.getPlayers();
        if(!players.contains(player1)) players.add(player1);
        if(!players.contains(player2)) players.add(player2);
        game.setState(game.getStatesMap().get("TURN"));
        game.setInternalState(0);

        connectorsMap = new HashMap<>();
        connectorsMap.put(Side.NORTH, 1);
        connectorsMap.put(Side.SOUTH, 1);
        connectorsMap.put(Side.EAST, 1);
        connectorsMap.put(Side.WEST, 1);
    }

    // ---------- Test per DAYLOSS (LESSCREWMAN) ----------
    @Test
    void testDayLossPenalty() throws Exception {
        // Player1: una cabina con 1 astro; Player2: una cabina con 3 astro.
        ShipComponent cabinP1 = new CabinComponent(connectorsMap, "", false, new ArrayList<>());
        cabinP1.addAnAstroDude(InhabitantsType.NORMAL);
        if(board1.isUsableCoordinates(5,5))
            board1.placeComponent(cabinP1, 5,5);

        ShipBoard board2 = player2.getShipBoard();
        ShipComponent cabinP2 = new CabinComponent(connectorsMap, "", false,new ArrayList<>());
        cabinP2.addAnAstroDude(InhabitantsType.NORMAL);
        cabinP2.addAnAstroDude(InhabitantsType.NORMAL);

        if(board2.isUsableCoordinates(6,6))
            board2.placeComponent(cabinP2, 6,6);

        wzCard = new WarZoneCard("WarZone", 2, true, game, 1, "",
                warZoneLines, penaltyLines, penaltyValues, new ArrayList<>());
        game.setCurrentCard(wzCard);

        wzCard.applyCardPenalty(0);
//        int posAfter = game.getFlightBoard().getRocketPosition(player1.getRocket());
//        assertEquals(20, posAfter);
        assertEquals(2, game.getInternalState());
    }

    // ---------- Test per CREWLOSS (LESSENGINEPOWER) ----------
    @Test
    void testEnginePowerPenalty() throws Exception {

        wzCard = new WarZoneCard("WarZone", 2, true, game, 1, "",
                warZoneLines, penaltyLines, penaltyValues, new ArrayList<>());
        game.setCurrentCard(wzCard);

        game.setCurrentPlayer(player1);
        wzCard.addEnginePowerValue(player1, 3);

        game.setCurrentPlayer(player2);
        wzCard.addEnginePowerValue(player2, 5);

        ShipComponent cabin = new CabinComponent(connectorsMap, "", false,new ArrayList<>());

        cabin.addAnAstroDude(InhabitantsType.NORMAL);
        cabin.addAnAstroDude(InhabitantsType.NORMAL);
        if(board1.isUsableCoordinates(8,8))
            board1.placeComponent(cabin, 8,8);

        wzCard.applyCardPenalty(1);

        assertEquals(2, game.getInternalState());

        wzCard.removeAstro(8,8, player1);
        wzCard.removeAstro(8,8,player1);
        assertEquals(0, game.getInternalState());
    }

    // ---------- Test per RESOURCESLOSS (LESSFIREPOWER) ----------
    @Test
    void testFirePowerPenalty() throws Exception {
        wzCard = new WarZoneCard("WarZone", 2, true, game, 1,"",
                warZoneLines, penaltyLines, penaltyValues, new ArrayList<>());
        game.setCurrentCard(wzCard);

        game.setCurrentPlayer(player1);
        wzCard.addFirePowerValue(player1, 2.5);
        game.setCurrentPlayer(player2);
        wzCard.addFirePowerValue(player2, 3.5);

        Map<ResourceType, Integer> holdRes = new HashMap<>();
        holdRes.put(ResourceType.BLUE, 0);
        ShipComponent holdComp = new HoldComponent(connectorsMap, "", false,4, holdRes);
        holdComp.addResources(ResourceType.BLUE, 4);

        if(board1.isUsableCoordinates(8,8))
            board1.placeComponent(holdComp, 8,8);

        wzCard.setPriceInResources(3);
        wzCard.applyCardPenalty(2);
        assertEquals(3, game.getInternalState());

        while(game.getInternalState() == 3) {
            wzCard.removeResources(8,8, ResourceType.BLUE, 1, player1);
        }
        assertEquals(0, wzCard.getPriceInResources());
        assertEquals(0, game.getInternalState());
    }

    // ---------- Test per il ramo SHOT ----------
    // Caso A: Shot piccolo (size 0) con scudo attivo
    // Testato anche se non ho componenti e funziona (non chiede di attivare lo scudo)
    @Test
    void testShotSmallBlockedByShield() throws Exception {
        Shot shot = new Shot(0, Side.NORTH);
        shotsList.clear();
        shotsList.add(shot);
        wzCard = new WarZoneCard("WarZone", 2, true, game, 1, "",
                warZoneLines, penaltyLines, penaltyValues, shotsList);
        game.setCurrentCard(wzCard);
        wzCard.setValidShots(true);
        wzCard.setShotsDirections(8);

        ShieldComponent shield = new ShieldComponent(connectorsMap, "", false,Side.NORTH);
        if(board1.isUsableCoordinates(8,8))
            board1.placeComponent(shield, 8,8);

        EnergyHolderComponent energyHolder = new EnergyHolderComponent(connectorsMap, "", false,2, 2);

        // Testato anche se non ho batterie e funziona
        energyHolder.fillBattery();

        if(board1.isUsableCoordinates(8,7))
            board1.placeComponent(energyHolder, 8,7);

        this.game.setCurrentPlayer(player1);
        this.game.setInternalState(6);
        wzCard.applyEffect(player1);

        assertEquals(5, game.getInternalState());

        //wzCard.declineShield(player1);
        wzCard.activateShield(player1, 8, 8);

        wzCard.removeBattery(8,7, player1);

        assertEquals(0, game.getInternalState());

    }

    // Caso B: Shot piccolo (size 0) senza scudo/batterie – rimozione componente
    @Test
    void testShotSmallNotBlocked() throws Exception {
        Shot shot = new Shot(0, Side.NORTH);
        shotsList.clear();
        shotsList.add(shot);
        wzCard = new WarZoneCard("WarZone", 2, true, game, 1, "",
                warZoneLines, penaltyLines, penaltyValues, shotsList);
        game.setCurrentCard(wzCard);
        wzCard.setValidShots(true);
        wzCard.setShotsDirections(8);

        ShieldComponent shield = new ShieldComponent(connectorsMap,"", false, Side.NORTH);
        if(board1.isUsableCoordinates(8,8))
            board1.placeComponent(shield, 8,8);

        this.game.setCurrentPlayer(player1);
        this.game.setInternalState(6);

        wzCard.applyEffect(player1);
        assertNull(board1.getComponent(8,8));
        assertEquals(0, game.getInternalState());
    }

    // Caso C: Shot pesante (size >= 1)
    @Test
    void testShotHeavy() throws Exception {
        Shot shot = new Shot(1, Side.NORTH); // size = 1
        shotsList.clear();
        shotsList.add(shot);
        wzCard = new WarZoneCard("WarZone", 2, true, game, 1, "",
                warZoneLines, penaltyLines, penaltyValues, shotsList);
        game.setCurrentCard(wzCard);
        wzCard.setValidShots(true);
        wzCard.setShotsDirections(8);
        CabinComponent cabin = new CabinComponent(connectorsMap, "", false,new ArrayList<>());
        if(board1.isUsableCoordinates(8,6))
            board1.placeComponent(cabin, 8,6);

        ShieldComponent shield = new ShieldComponent(connectorsMap,"", false, Side.NORTH);
        if(board1.isUsableCoordinates(8,8))
            board1.placeComponent(shield, 8,8);

        EnergyHolderComponent energyHolder = new EnergyHolderComponent(connectorsMap, "", false,2, 2);

        // Testato anche se non ho batterie e funziona
        energyHolder.fillBattery();

        if(board1.isUsableCoordinates(8,7))
            board1.placeComponent(energyHolder, 8,7);

        this.game.setCurrentPlayer(player1);
        this.game.setInternalState(6);

        wzCard.applyEffect(player1);
        assertNotNull(board1.getComponent(8,8));
        assertNotNull(board1.getComponent(8,7));
        assertNull(board1.getComponent(8,6));
        assertEquals(0, game.getInternalState());
    }

    // Caso D: Shot mancato (validShots false)
    @Test
    void testShotMiss() throws Exception {
        Shot shot = new Shot(0, Side.NORTH);
        shotsList.clear();
        shotsList.add(shot);
        wzCard = new WarZoneCard("WarZone", 2, true, game, 1,"",
                warZoneLines, penaltyLines, penaltyValues, shotsList);
        game.setCurrentCard(wzCard);
        wzCard.setValidShots(false);
        wzCard.setShotsDirections(5);
        CabinComponent cabin = new CabinComponent(connectorsMap,"", false, new ArrayList<>());
        if(board1.isUsableCoordinates(8,8))
            board1.placeComponent(cabin, 8,8);

        this.game.setCurrentPlayer(player1);
        this.game.setInternalState(6);

        wzCard.applyEffect(player1);
        assertNotNull(board1.getComponent(8,8));
        assertEquals(0, game.getInternalState());
    }

    // ---------- Test per rollShotDice (simulazione completa del lancio dei dadi) ----------
    class DummyDice extends Dice {
        public DummyDice(String name, String description, int numberOfFaces) {
            super(name, description, numberOfFaces);
        }

        @Override
        public int rollTheDice() {
            return 3;
        }
    }

    @Test
    void testRollShotDice() throws Exception {
        Shot shot = new Shot(0, Side.NORTH);
        shotsList.clear();
        shotsList.add(shot);
        wzCard = new WarZoneCard("WarZone", 2, true, game, 1,"",
                warZoneLines, penaltyLines, penaltyValues, shotsList);
        game.setCurrentCard(wzCard);
        DummyDice dice = new DummyDice("dice", "dice", 6);

        game.setInternalState(4);
        wzCard.rollShotDice(player1, dice);

        assertEquals(6, wzCard.getShotsDirections(0));
        assertTrue(wzCard.getValidShots(0));
    }

    // ---------- Test per flusso completo che combina tutte le penalità ----------
//    @Test
//    void testCompleteExecutionPenaltyChain() throws Exception {
//
//        game.getFlightBoard().moveRocket(player1.getRocket(), 1);
//        ShipComponent cabinP1 = new CabinComponent(connectorsMap, "", false,new ArrayList<>());
//        if(board1.isUsableCoordinates(8,8))
//            board1.placeComponent(cabinP1, 8,8);
//
//        // Entrambi 0 crew, prendo quello pìù avanti (Tommaso)
//
//        wzCard = new WarZoneCard("WarZone", 2, true, game, 1,"",
//                warZoneLines, penaltyLines, penaltyValues, new ArrayList<>());
//
//        game.setCurrentCard(wzCard);
//        wzCard.applyEffectCard();
//
//        int posAfter = game.getFlightBoard().getRocketPosition(player1.getRocket());
//        assertEquals(21, posAfter);
//        assertEquals(-1, game.getInternalState());
//
//        // CREWLOSS: aggiungiamo una cabina con 2 astro a player1
//        ShipComponent cabin = new CabinComponent(connectorsMap, "", false,new ArrayList<>());
//        cabin.addAnAstroDude(InhabitantsType.NORMAL);
//        cabin.addAnAstroDude(InhabitantsType.NORMAL);
//        if(board1.isUsableCoordinates(8,7))
//            board1.placeComponent(cabin, 8,7);
//
//        game.setCurrentPlayer(player1);
//        wzCard.addEnginePowerValue(player1, 3);
//
//        game.setCurrentPlayer(player2);
//        wzCard.addEnginePowerValue(player2, 5);
//
//        // Dovrebbe aumentare l'indice della penalità automaticamente
//        wzCard.applyEffectCard();
//        assertEquals(2, game.getInternalState());
//        wzCard.removeAstro(8,7,player1);
//        wzCard.removeAstro(8,7, player2);
//        assertEquals(-1, game.getInternalState());
//
//        // RESOURCESLOSS: aggiungiamo un componente HOLD con 4 unità di BLUE
//        Map<ResourceType, Integer> holdRes = new HashMap<>();
//        holdRes.put(ResourceType.BLUE, 0);
//        ShipComponent holdComp = new HoldComponent(connectorsMap,"", false, 4, holdRes);
//        holdComp.addResources(ResourceType.BLUE, 4);
//        if(board1.isUsableCoordinates(8,6))
//            board1.placeComponent(holdComp, 8,6);
//
//        game.setCurrentPlayer(player1);
//        wzCard.addFirePowerValue(player1, 2.5);
//        game.setCurrentPlayer(player2);
//        wzCard.addFirePowerValue(player2, 3.5);
//
//        wzCard.setPriceInResources(3);
//        wzCard.applyEffectCard();
//
//        assertEquals(3, game.getInternalState());
//
//        while(game.getInternalState() == 3) {
//            wzCard.removeResources(8,6, ResourceType.BLUE, 1,player1);
//        }
//
//        assertEquals(0, wzCard.getPriceInResources());
//        assertEquals(-1, game.getInternalState());
//    }
}
