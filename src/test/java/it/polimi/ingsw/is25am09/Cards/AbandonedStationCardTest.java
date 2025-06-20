package it.polimi.ingsw.is25am09.Cards;

import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Cards.AbandonedStationCard;
import it.polimi.ingsw.is25am09.Model.Cards.Card;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AbandonedStationCardTest {
    Game game;
    Player player1;
    ShipBoard shipBoard1;
    Player player2;
    ShipBoard shipBoard2;
    Player player3;
    ShipBoard shipBoard3;
    Player player4;
    ShipBoard shipBoard4;
    Card currentCard;
    Map<Side, Integer> connectorsMap;
    ShipComponent shipComponent;
    int width = 7;
    int height = 5;
    int xOffset = 4;
    int yOffset = 5;
    Map<ResourceType, Integer> map4 = new HashMap();


    @BeforeEach
    void setUp() {
        this.game = new Game("", null, 2);
        {
            try {
                this.player1 = new Player("Tommaso",game, RocketColor.BLUE,game.getFlightBoard());
                this.player2 = new Player("Riccardo",game, RocketColor.RED,game.getFlightBoard());
                this.player3 = new Player("Mattia",game, RocketColor.GREEN,game.getFlightBoard());
                this.player4 = new Player("Filippo",game, RocketColor.YELLOW,game.getFlightBoard());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        try {
            this.game.getFlightBoard().initRocketPositions(player1.getRocket());
            this.game.getFlightBoard().initRocketPositions(player2.getRocket());
            this.game.getFlightBoard().initRocketPositions(player3.getRocket());
            this.game.getFlightBoard().initRocketPositions(player4.getRocket());
        } catch (Exception e) {
            System.out.println(e);
        }

        map4.put(ResourceType.RED, 3);
        map4.put(ResourceType.BLUE, 3);
        map4.put(ResourceType.GREEN, 1);
        map4.put(ResourceType.YELLOW, 1);

        currentCard = new AbandonedStationCard("AbandonedStation", 2, true, this.game, 2, null, 3, map4);
        this.game.setCurrentCard(currentCard);
        this.game.setState(this.game.getStatesMap().get("TURN"));


        // create some components
        this.connectorsMap = new HashMap<>();
        this.connectorsMap.put(Side.NORTH, 1);
        this.connectorsMap.put(Side.WEST, 0);
        this.connectorsMap.put(Side.SOUTH, 3);
        this.connectorsMap.put(Side.EAST, 3);
        this.shipComponent = new ShipComponent(connectorsMap, null, false);


        this.shipBoard1 = player1.getShipBoard();

        // create the shipboard
        try {
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < height; j++) {
                    if (shipBoard1.isUsableCoordinates(xOffset + i, yOffset + j)) {
                        shipBoard1.placeComponent(shipComponent, xOffset + i, yOffset + j);
                        assertEquals(shipComponent, shipBoard1.getComponent(xOffset + i, yOffset + j));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        }


        this.shipBoard4 = player4.getShipBoard();

        // create the shipboard
        try {
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < height; j++) {
                    if (shipBoard4.isUsableCoordinates(xOffset + i, yOffset + j)) {
                        shipBoard4.placeComponent(shipComponent, xOffset + i, yOffset + j);
                        assertEquals(shipComponent, shipBoard4.getComponent(xOffset + i, yOffset + j));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        }


        this.shipBoard2 = player2.getShipBoard();

        // create the shipboard
        try {
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < height; j++) {
                    if (shipBoard2.isUsableCoordinates(xOffset + i, yOffset + j)) {
                        shipBoard2.placeComponent(shipComponent, xOffset + i, yOffset + j);
                        assertEquals(shipComponent, shipBoard2.getComponent(xOffset + i, yOffset + j));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        }


        this.shipBoard3 = player3.getShipBoard();

        // create the shipboard
        try {
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < height; j++) {
                    if (shipBoard3.isUsableCoordinates(xOffset + i, yOffset + j)) {
                        shipBoard3.placeComponent(shipComponent, xOffset + i, yOffset + j);
                        assertEquals(shipComponent, shipBoard3.getComponent(xOffset + i, yOffset + j));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    @Test
    void shouldAllExceptDecline() {
        this.game.setInternalState(0);
        this.game.setCurrentPlayer(player1);
        List<InhabitantsType> in2 = new ArrayList<>();
        List<InhabitantsType> in3 = new ArrayList<>();
        ShipComponent shipComponent2 = new CabinComponent(connectorsMap, null, false, in2);
        ShipComponent shipComponent3 = new CabinComponent(connectorsMap, null, false, in3);

        try {
            // testato anche con meno abitanti di quelli necessari e funziona
            shipBoard1.removeComponent(7,8);
            shipBoard1.removeComponent(8,9);
            shipBoard1.placeComponent(shipComponent2, 7,8);
            shipBoard1.placeComponent(shipComponent3, 8,9);
            shipComponent2.addAnAstroDude(InhabitantsType.NORMAL);
            shipComponent2.addAnAstroDude(InhabitantsType.NORMAL);
        } catch (Exception e) {
            System.out.println(e);
        }

        try {
            this.currentCard.accept(player2);
        } catch (Exception e) {
            assertEquals("The selected player cannot execute the requested action", e.getMessage());
            System.out.println(e);
        }

        try {
            this.currentCard.applyEffectCard();
        } catch (Exception e) {
            System.out.println(e);
        }

        assertEquals(0, this.game.getInternalState());
        this.game.setInternalState(0);

        Map<ResourceType, Integer> map1 = new HashMap();
        Map<ResourceType, Integer> map2 = new HashMap();
        ShipComponent shipComponent4 = new HoldComponent(connectorsMap, null, false,4, map1);
        ShipComponent shipComponent5 = new SpecialHoldComponent(connectorsMap,null, false,10, map2);

        try {
            shipBoard1.removeComponent(8,8);
            shipBoard1.removeComponent(8,7);
            shipBoard1.placeComponent(shipComponent4, 8,8);
            shipBoard1.placeComponent(shipComponent5, 8,7);
            shipComponent4.addResources(ResourceType.BLUE, 3);
            shipComponent4.addResources(ResourceType.GREEN, 1);
            shipComponent5.addResources(ResourceType.RED, 1);
            shipComponent5.addResources(ResourceType.BLUE, 1);
            shipComponent5.addResources(ResourceType.YELLOW, 1);
        } catch (Exception e) {
            System.out.println(e);
        }

        try{
            shipComponent3.addAnAstroDude(InhabitantsType.NORMAL);
        } catch (Exception e) {
            System.out.println(e);
        }

        try {
            this.currentCard.applyEffectCard();
        } catch (Exception e) {
            System.out.println(e);

        }

        assertEquals(0, this.game.getInternalState());
        this.game.setCurrentPlayer(player1);
        this.game.setState(this.game.getStatesMap().get("TURN"));

        try {
            this.currentCard.accept(player1);
        } catch (Exception e) {
            System.out.println("accept: " + e);
            System.out.println("Current card: " + this.game.getCurrentCard().getName() + " internal state: " + this.game.getInternalState()
            + " current player: " + this.game.getCurrentPlayer().getName() + " game state: " + this.game.getState().toString());
        }

        try {
            this.currentCard.addResources(8, 6, ResourceType.RED, 1, player1);
        } catch (Exception e) {
            assertEquals("Cannot add resources to a non-hold component", e.getMessage());
            System.out.println(e);
        }

        try {
            this.currentCard.addResources(8, 8, ResourceType.RED, 1, player1);
        } catch (Exception e) {
            assertEquals("Cannot add red resources to a non-special component", e.getMessage());
            System.out.println(e);
        }

        try {
            this.currentCard.addResources(8, 7, ResourceType.RED, 5, player1);
        } catch (Exception e) {
            assertEquals("Not enough resources to add", e.getMessage());
            System.out.println(e);
        }

        try {
            this.currentCard.addResources(8, 7, ResourceType.RED, 2, player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        try {
            this.currentCard.addResources(8, 7, ResourceType.RED, 1, player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        try {
            this.currentCard.addResources(8, 7, ResourceType.RED, 1, player1);
        } catch (Exception e) {
            assertEquals("Not enough resources to add", e.getMessage());
            System.out.println(e);
        }

        try {
            this.currentCard.removeResources(8, 5, ResourceType.RED, 1, player1);
        } catch (Exception e) {
            assertEquals("Cannot remove resources to a non-hold component", e.getMessage());
            System.out.println(e);
        }

        try {
            this.currentCard.removeResources(8, 8, ResourceType.RED, 1, player1);
        } catch (Exception e) {
            assertEquals("Cannot remove red resources to a non-special component", e.getMessage());
            System.out.println(e);
        }

        try {
            this.currentCard.removeResources(8, 7, ResourceType.RED, 6, player1);
        } catch (Exception e) {
            assertTrue(true);
            System.out.println(e);
        }

        try {
            this.currentCard.removeResources(8, 7, ResourceType.RED, 2, player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        try {
            this.currentCard.removeResources(8, 8, ResourceType.BLUE, 2, player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        try {
            this.currentCard.removeResources(8, 7, ResourceType.BLUE, 1, player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        try {
            this.currentCard.removeResources(8, 7, ResourceType.RED, 2, player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        Map<ResourceType, Integer> finalMapStation = new HashMap();
        finalMapStation.put(ResourceType.RED, 4);
        finalMapStation.put(ResourceType.BLUE, 6);
        finalMapStation.put(ResourceType.GREEN, 1);
        finalMapStation.put(ResourceType.YELLOW, 1);

        Map<ResourceType, Integer> finalMap4 = new HashMap();
        finalMap4.put(ResourceType.BLUE, 1);
        finalMap4.put(ResourceType.GREEN, 1);

        Map<ResourceType, Integer> finalMap5 = new HashMap();
        finalMap5.put(ResourceType.RED, 0);
        finalMap5.put(ResourceType.BLUE, 0);
        finalMap5.put(ResourceType.YELLOW, 1);

        for (ResourceType resourceType : ResourceType.values()) {
            assertEquals(finalMapStation.get(resourceType), currentCard.getResourceQuantity(resourceType));
        }

        assertEquals(finalMap4, shipComponent4.getResourceMap());

        assertEquals(finalMap5, shipComponent5.getResourceMap());
    }


    // DECLINE E STOPEFFECT SEMPRE UGUALI, COME ANCHE POSIZIONE RAZZO. TESTO TOLO SU UNA CARTA


}
