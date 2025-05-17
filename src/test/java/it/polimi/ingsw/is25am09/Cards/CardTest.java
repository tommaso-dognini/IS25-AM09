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

public class CardTest {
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
        this.game = new Game();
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

        currentCard = new AbandonedStationCard("Card", 2, true, this.game, 2, 3, map4);
        this.game.setCurrentCard(currentCard);
        this.game.setState(this.game.getStatesMap().get("ACTIVATE"));


        // create some components
        this.connectorsMap = new HashMap<>();
        this.connectorsMap.put(Side.NORTH, 1);
        this.connectorsMap.put(Side.WEST, 0);
        this.connectorsMap.put(Side.SOUTH, 3);
        this.connectorsMap.put(Side.EAST, 3);
        this.shipComponent = new ShipComponent(connectorsMap, );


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
    void shouldEnginePower(){
        this.game.setInternalState(0);
        this.game.setCurrentPlayer(player1);
        List<InhabitantsType> in2 = new ArrayList<>();
        List<InhabitantsType> in3 = new ArrayList<>();
        ShipComponent shipComponent2 = new EngineComponent(connectorsMap);
        ShipComponent shipComponent3 = new DoubleEngineComponent(connectorsMap);
        ShipComponent shipComponent6 = new DoubleEngineComponent(connectorsMap);
        ShipComponent shipComponent7 = new DoubleEngineComponent(connectorsMap);
        ShipComponent shipComponent4 = new EnergyHolderComponent(connectorsMap, 10, 10);
        ShipComponent shipComponent5 = new EnergyHolderComponent(connectorsMap, 1, 1);
        shipComponent4.fillBattery();
        shipComponent5.fillBattery();

        try {
            shipBoard1.removeComponent(4,7);
            shipBoard1.removeComponent(4,8);
            shipBoard1.removeComponent(4,9);
            shipBoard1.removeComponent(7,8);
            shipBoard1.removeComponent(8,9);
            shipBoard1.placeComponent(shipComponent2, 4, 7);
            shipBoard1.placeComponent(shipComponent2, 4, 8);
            shipBoard1.placeComponent(shipComponent3, 4, 9);
            shipBoard1.placeComponent(shipComponent6, 8, 9);
            shipBoard1.placeComponent(shipComponent7, 7, 8);

            shipBoard1.removeComponent(8,8);
            shipBoard1.removeComponent(8,7);
            shipBoard1.placeComponent(shipComponent4, 8, 7);
            shipBoard1.placeComponent(shipComponent5, 8, 8);

        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        try {
            currentCard.enginePower(player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        try {
            currentCard.acceptEnginePower(4, 7, player1);
        } catch (Exception e) {
            assertTrue(true);
            System.out.println(e);
        }

        try {
            currentCard.acceptEnginePower(4, 9, player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        assertEquals(-5, this.game.getInternalState());

        try {
            currentCard.removeBattery(4, 9, player1);
        } catch (Exception e) {
            assertTrue(true);
            System.out.println(e);
        }

        try {
            currentCard.removeBattery(8, 8, player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        try {
            currentCard.acceptEnginePower(4, 9, player1);
        } catch (Exception e) {
            assertTrue(true);
            System.out.println(e);
        }

        try {
            currentCard.acceptEnginePower(8, 9,player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        try {
            currentCard.removeBattery(8, 8, player1);
        } catch (Exception e) {
            assertTrue(true);
            System.out.println(e);
        }
        try {
            currentCard.removeBattery(8, 7, player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        try {
            currentCard.declineEnginePower(7, 8, player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        assertEquals(-1, this.game.getInternalState());

        assertEquals(7, currentCard.getFireOrCannonPower());
    }

    @Test
    void shouldCannonPower(){
        this.game.setInternalState(0);
        this.game.setCurrentPlayer(player1);
        List<InhabitantsType> in2 = new ArrayList<>();
        List<InhabitantsType> in3 = new ArrayList<>();
        ShipComponent shipComponent2 = new CannonComponent(connectorsMap);
        ShipComponent shipComponent8 = new CannonComponent(connectorsMap);
        shipComponent8.setPointing(Side.WEST);
        ShipComponent shipComponent3 = new DoubleCannonComponent(connectorsMap);
        ShipComponent shipComponent6 = new DoubleCannonComponent(connectorsMap);
        shipComponent6.setPointing(Side.WEST);
        ShipComponent shipComponent7 = new DoubleCannonComponent(connectorsMap);
        ShipComponent shipComponent9 = new DoubleCannonComponent(connectorsMap);
        shipComponent9.setPointing(Side.EAST);
        ShipComponent shipComponent4 = new EnergyHolderComponent(connectorsMap, 10, 10);
        ShipComponent shipComponent5 = new EnergyHolderComponent(connectorsMap, 1, 1);
        shipComponent4.fillBattery();
        shipComponent5.fillBattery();

        try {
            shipBoard1.removeComponent(4,7);
            shipBoard1.removeComponent(4,8);
            shipBoard1.removeComponent(4,9);
            shipBoard1.removeComponent(7,8);
            shipBoard1.removeComponent(8,9);
            shipBoard1.removeComponent(8,5);
            shipBoard1.placeComponent(shipComponent2, 4, 7);
            shipBoard1.placeComponent(shipComponent8, 4, 8);
            shipBoard1.placeComponent(shipComponent3, 4, 9);
            shipBoard1.placeComponent(shipComponent6, 8, 9);
            shipBoard1.placeComponent(shipComponent7, 7, 8);
            shipBoard1.placeComponent(shipComponent9, 8, 5);

            shipBoard1.removeComponent(8,8);
            shipBoard1.removeComponent(8,7);
            shipBoard1.placeComponent(shipComponent4, 8, 7);
            shipBoard1.placeComponent(shipComponent5, 8, 8);

        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        try {
            currentCard.firePower(player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        try {
            currentCard.acceptFirePower(4, 7, player1);
        } catch (Exception e) {
            assertTrue(true);
            System.out.println(e);
        }

        try {
            currentCard.acceptFirePower(4, 9, player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        assertEquals(-5, this.game.getInternalState());

        try {
            currentCard.removeBattery(4, 9, player1);
        } catch (Exception e) {
            assertTrue(true);
            System.out.println(e);
        }

        try {
            currentCard.removeBattery(8, 8, player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        try {
            currentCard.acceptFirePower(4, 9, player1);
        } catch (Exception e) {
            assertTrue(true);
            System.out.println(e);
        }

        try {
            currentCard.acceptFirePower(8, 9,player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        try {
            currentCard.removeBattery(8, 7, player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        try {
            currentCard.declineFirePower(7, 8,player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        try {
            currentCard.declineFirePower(8, 5,player1);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        assertEquals(-1, this.game.getInternalState());

        assertEquals(6, currentCard.getFireOrCannonPower());
    }

    // ApplyAlienBonus già testato. Da testare solo calcolo fire ed engine power
}
