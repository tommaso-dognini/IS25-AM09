package it.polimi.ingsw.is25am09.Boards;

import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
class ShipBoardTest {
    Game game;
    Player player;
    ShipComponent shipComponent;
    ShipComponent shipComponent2;
    ShipComponent shipComponent3;
    ShipComponent shipComponent4;
    ShipComponent shipComponent5;
    ShipComponent shipComponent6;
    ShipComponent shipComponent7;
    ShipComponent shipComponent8;
    ShipComponent shipComponent9;
    ShipComponent shipComponent10;
    ShipComponent shipComponent11;
    ShipComponent shipComponent12;
    ShipComponent shipComponent13;
    ShipComponent shipComponent14;
    ShipComponent shipComponent15;
    ShipBoard shipBoard;
    Map<Side, Integer> connectorsMap;
    int width = 7;
    int height = 5;
    int xOffset = 4;
    int yOffset = 5;

    @BeforeEach
    void setUp() {
        this.game = new Game();
        {
            try {
                this.player = new Player(1,"Tommaso",game, RocketColor.BLUE,game.getFlightBoard());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        this.shipBoard = player.getShipBoard();

        // create some components
        this.connectorsMap = new HashMap<>();
        this.connectorsMap.put(Side.NORTH, 1);
        this.connectorsMap.put(Side.WEST, 0);
        this.connectorsMap.put(Side.SOUTH, 3);
        this.connectorsMap.put(Side.EAST, 3);
        this.shipComponent = new ShipComponent(connectorsMap);
        this.shipComponent2 = new ShipComponent(connectorsMap);

        // create the shipboard
        try {
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < height; j++) {
                    if (shipBoard.isUsableCoordinates(xOffset + i, yOffset + j)) {
                        shipBoard.placeComponent(shipComponent, xOffset + i, yOffset + j);
                        assertEquals(shipComponent, shipBoard.getComponent(xOffset + i, yOffset + j));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    @Test
    void shouldPlaceAllComponents () {
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if(shipBoard.isValidCoordinates(xOffset + i, yOffset + j)) {
                    assertEquals(shipComponent, shipBoard.getComponent(xOffset + i, yOffset + j));
                }
                else
                {
                    assertEquals(null, shipBoard.getComponent(xOffset + i, yOffset + j));
                }
            }
        }

        assertTrue(true);
    }

    @Test
    void shouldPlaceComponents (){
        try {
            shipBoard.placeComponent(shipComponent, 7,9);
            shipBoard.placeComponent(shipComponent, 8,9);
            shipBoard.placeComponent(shipComponent, 4,6);
            shipBoard.placeComponent(shipComponent, 7,9);
            assertEquals(shipComponent, shipBoard.getComponent(7,9));
            assertEquals(shipComponent, shipBoard.getComponent(8,9));
        } catch (Exception e) {
            assertEquals("Coordinates are not usable", e.getMessage());
            System.out.println(e);
        }
    }

    @Test
    void shouldGetNumberOfSlushComponent (){
        try {
            shipBoard.addComponentToSlushPile(shipComponent);
            shipBoard.addComponentToSlushPile(shipComponent);
            shipBoard.addComponentToSlushPile(shipComponent);
            shipBoard.addComponentToSlushPile(shipComponent);
        } catch (Exception e) {
            System.out.println(e);
        }
        assertEquals(4, shipBoard.getNumberOfSlushComponents());
    }

    @Test
    void shouldGetTotalInhabitants(){
        List<InhabitantsType> inhabitants1 = new ArrayList<>();
        List<InhabitantsType> inhabitants2 = new ArrayList<>();
        this.shipComponent = new CabinComponent(connectorsMap, inhabitants1);
        this.shipComponent2 = new CabinComponent(connectorsMap, inhabitants2);
        try {
            shipBoard.removeComponent(8, 5);
            shipBoard.placeComponent(shipComponent, 8,5);
            shipBoard.removeComponent(8, 9);
            shipBoard.placeComponent(shipComponent2, 8,9);
            shipComponent.addAnAstroDude(InhabitantsType.NORMAL);
            shipComponent.addAnAstroDude(InhabitantsType.BROWN_ALIEN);
        } catch (Exception e) {
            assertEquals("You can't add this inhabitant to the cabin", e.getMessage());
            System.out.println(e);
        }

        try{
            shipComponent.addAnAstroDude(InhabitantsType.NORMAL);
            shipComponent.addAnAstroDude(InhabitantsType.NORMAL);
        } catch (Exception e) {
            assertEquals("The cabin is full", e.getMessage());
            //System.out.println(e);
        }

        try {
            shipComponent2.addAnAstroDude(InhabitantsType.PURPLE_ALIEN);
        } catch (Exception e) {
            System.out.println(e);
        }

        assertEquals(3, shipBoard.getNumTotalInhabitants());
        assertEquals(2, shipBoard.getTotalInhabitants().get(InhabitantsType.NORMAL));
        assertEquals(0, shipBoard.getTotalInhabitants().get(InhabitantsType.BROWN_ALIEN));
        assertEquals(1, shipBoard.getTotalInhabitants().get(InhabitantsType.PURPLE_ALIEN));
    }

    @Test
    void shouldChecKAlien(){
        List<InhabitantsType> inhabitants1 = new ArrayList<>();
        List<InhabitantsType> inhabitants2 = new ArrayList<>();
        this.shipComponent = new CabinComponent(connectorsMap, inhabitants1);
        this.shipComponent2 = new CabinComponent(connectorsMap, inhabitants2);
        try {
            shipBoard.removeComponent(8, 6);
            shipBoard.placeComponent(shipComponent, 8,6);
            shipBoard.removeComponent(8, 9);
            shipBoard.placeComponent(shipComponent2, 8,9);
            shipComponent.addAnAstroDude(InhabitantsType.BROWN_ALIEN);
        } catch (Exception e) {
            System.out.println(e);
        }

        try {
            shipComponent2.addAnAstroDude(InhabitantsType.PURPLE_ALIEN);
        } catch (Exception e) {
            System.out.println(e);
        }

        // connettori sud e est 3, nord 1

        ShipComponent shipComponent3 = new VitalSupportComponent(connectorsMap, AlienType.BROWN);
        ShipComponent shipComponent4 = new VitalSupportComponent(connectorsMap, AlienType.PURPLE);
        ShipComponent shipComponent5 = new VitalSupportComponent(connectorsMap, AlienType.BROWN);

        try {
            shipBoard.removeComponent(8, 5);
            shipBoard.placeComponent(shipComponent3, 8,5);
            shipBoard.removeComponent(8, 7);
            shipBoard.placeComponent(shipComponent5, 8,7);
            shipBoard.removeComponent(8, 8);
            shipBoard.placeComponent(shipComponent4, 8,8);
        } catch (Exception e) {
            System.out.println(e);
        }

        assertEquals(ShipComponentType.VITAL_SUPPORT, this.shipBoard.getComponent(8, 5).getType());
        assertEquals(ShipComponentType.VITAL_SUPPORT, this.shipBoard.getComponent(8, 8).getType());
        assertEquals(ShipComponentType.VITAL_SUPPORT, this.shipBoard.getComponent(8, 7).getType());
        assertEquals(2, shipBoard.getNumTotalInhabitants());

        try {
            this.shipBoard.removeComponent(shipComponent3);

            this.shipBoard.removeComponent(shipComponent4);
        } catch (Exception e) {
            System.out.println(e);
        }

        assertEquals(1, shipBoard.getNumTotalInhabitants());
    }

    void shouldGetConnectedComponents(){
        // TO DO
    }
}