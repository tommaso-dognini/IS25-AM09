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
            shipBoard.removeComponent(7,9);
            shipBoard.removeComponent(8,9);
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

    @Test
    void shouldGetConnectedComponents(){
        try {
            shipBoard.removeComponent(8, 6);
            shipBoard.placeComponent(shipComponent, 8,6);
            shipBoard.removeComponent(8, 9);
            shipBoard.placeComponent(shipComponent2, 8,9);
        } catch (Exception e) {
            System.out.println(e);
        }

        //isolo i due componenti da testare
        try{
            shipBoard.removeComponent(8,5);
            shipBoard.removeComponent(8,7);
            shipBoard.removeComponent(7,6);
            shipBoard.removeComponent(9,6);
            shipBoard.removeComponent(8,8);
            shipBoard.removeComponent(9,9);
        } catch (Exception e) {
            System.out.println(e);
        }

        // connettori sud e est 3, nord 1

        //8,6 link con 8,5 e 8,7 (3 e 5)
        //8,9 link con 8,8 e 8,10 (4)

        ShipComponent shipComponent3 = new VitalSupportComponent(connectorsMap, AlienType.BROWN);
        ShipComponent shipComponent4 = new VitalSupportComponent(connectorsMap, AlienType.PURPLE);
        ShipComponent shipComponent5 = new VitalSupportComponent(connectorsMap, AlienType.BROWN);

        try {
            shipBoard.placeComponent(shipComponent3, 8,5);
            shipBoard.placeComponent(shipComponent5, 8,7);
            shipBoard.placeComponent(shipComponent4, 8,8);
        } catch (Exception e) {
            System.out.println(e);
        }

        List<ShipComponent> ottosei = new ArrayList<>();
        ottosei.add(shipComponent3);
        ottosei.add(shipComponent5);

        List<ShipComponent> ottonove = new ArrayList<>();
        ottonove.add(shipComponent4);

        try {
            for (ShipComponent shipcomponent :  ottosei) {
                assertTrue(shipBoard.getConnectedComponents(8,6).contains(shipcomponent));
            }
        } catch (Exception e) {
            System.out.println(e);
        }

        try {
            for (ShipComponent shipcomponent :  ottonove) {
                assertTrue(shipBoard.getConnectedComponents(8,9).contains(shipcomponent));
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // Test solo con una delle due coordinate negative, il resto già provato
    // contiene anche implicitamente il test di isValidCoordinates
    @Test
    void shouldIsUsableCoordinates(){
        // testo prima con un solo componente nella riga, poi con 0 (per colonna non testo, è uguale)

        // x va da 4 a 10 (inclusi), y va da 5 a 9 (inclusi)
        // prendo come test la y = 5
        // celle vuote: 4, 5, 7, 9, 10

        // tutte le celle disponibili sono piene
        assertFalse(shipBoard.isUsableCoordinates(-1, 5));

        // lascio solo 8,5; elimino 6,5
        try {
            shipBoard.removeComponent(6, 5);
        }
        catch (Exception e) {
            System.out.println(e);
        }

        // una è occupata, quindi false
        assertFalse(shipBoard.isUsableCoordinates(-1, 5));

        try {
            shipBoard.removeComponent(8, 5);
        }
        catch (Exception e) {
            System.out.println(e);
        }

        // tutta la riga vuota, quindi true
        assertTrue(shipBoard.isUsableCoordinates(-1, 5));
    }

    @Test
    void shouldRemoveComponentAtRow()
    {
        // rimuove il primo componente che incontra

        // x va da 4 a 10 (inclusi), y va da 5 a 9 (inclusi)
        // prendo come test la y = 5
        // celle vuote: 4, 5, 7, 9, 10

        // prima rimuovo 8,5; poi 6,5 (da est)
        try {
            shipBoard.removeComponentAtRow(5, Side.EAST);
        } catch (Exception e) {
            System.out.println(e);
        }

        assertNull(shipBoard.getComponent(8, 5));


        try {
            shipBoard.removeComponentAtRow(5, Side.EAST);
        } catch (Exception e) {
            System.out.println(e);
        }

        assertNull(shipBoard.getComponent(6, 5));

        try {
            shipBoard.placeComponent(shipComponent, 8, 5);
            shipBoard.placeComponent(shipComponent, 6, 5);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // provo lo stesso da ovest

        // prima rimuovo 6,5; poi 8,5 (da est)
        try {
            shipBoard.removeComponentAtRow(5, Side.WEST);
        } catch (Exception e) {
            System.out.println(e);
        }

        assertNull(shipBoard.getComponent(6, 5));


        try {
            shipBoard.removeComponentAtRow(5, Side.WEST);
        } catch (Exception e) {
            System.out.println(e);
        }

        assertNull(shipBoard.getComponent(8, 5));

    }

    @Test
    void shouldRemoveComponentAtColumn()
    {
        // rimuove il primo componente che incontra

        // x va da 4 a 10 (inclusi), y va da 5 a 9 (inclusi)
        // prendo come test la x = 4
        // celle vuote: 5, 6

        // prima rimuovo 4,7; poi 4,8, poi 4,9 (da sud)
        try {
            shipBoard.removeComponentAtColumn(4, Side.SOUTH);
        } catch (Exception e) {
            System.out.println(e);
        }

        assertNull(shipBoard.getComponent(4, 7));


        try {
            shipBoard.removeComponentAtColumn(4, Side.SOUTH);
        } catch (Exception e) {
            System.out.println(e);
        }

        assertNull(shipBoard.getComponent(4, 8));

        try {
            shipBoard.removeComponentAtColumn(4, Side.SOUTH);
        } catch (Exception e) {
            System.out.println(e);
        }

        assertNull(shipBoard.getComponent(4, 9));

        try {
            shipBoard.placeComponent(shipComponent, 4, 9);
            shipBoard.placeComponent(shipComponent, 4, 8);
            shipBoard.placeComponent(shipComponent, 4, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // provo lo stesso da ovest

        // prima rimuovo 4,9; poi 4,8, poi 4,7 (da nord)
        try {
            shipBoard.removeComponentAtColumn(4, Side.NORTH);
        } catch (Exception e) {
            System.out.println(e);
        }

        assertNull(shipBoard.getComponent(4, 9));


        try {
            shipBoard.removeComponentAtColumn(4, Side.NORTH);
        } catch (Exception e) {
            System.out.println(e);
        }

        assertNull(shipBoard.getComponent(4, 8));

        try {
            shipBoard.removeComponentAtColumn(4, Side.NORTH);
        } catch (Exception e) {
            System.out.println(e);
        }

        assertNull(shipBoard.getComponent(4, 7));
    }

    @Test
    void shouldGetAllComponentsAtRow()
    {
        // x va da 4 a 10 (inclusi), y va da 5 a 9 (inclusi)
        // prendo come test la y = 5
        // celle vuote: 4, 5, 7, 9, 10
        // celle piene = 2

        List<ShipComponent> shipComponents = new ArrayList<>();
        shipComponents.add(shipComponent);
        shipComponents.add(shipComponent);

        try {
            assertEquals(shipBoard.getAllComponentsAtRow(5, Side.WEST), shipComponents);
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    @Test
    void shouldGetAllComponentsAtColumn()
    {
        // x va da 4 a 10 (inclusi), y va da 5 a 9 (inclusi)
        // prendo come test la x = 4
        // celle vuote: 5, 6
        // celle piene = 3

        List<ShipComponent> shipComponents = new ArrayList<>();
        shipComponents.add(shipComponent);
        shipComponents.add(shipComponent);
        shipComponents.add(shipComponent);

        try {
            assertEquals(shipBoard.getAllComponentsAtColumn(4, Side.NORTH), shipComponents);
        } catch (Exception e) {
            System.out.println(e);
        }

    }

    @Test
    void shouldGetExposedConnectors(){
        // TO DO (tommy)
    }

    // Testo anche tutte le sottofunzioni interne insieme
    @Test
    void shouldCheckShipStructure(){
        // TO DO (tommy)
    }

    @Test
    void shouldGetTotalResourcesMap(){
        try {
            shipBoard.removeComponent(4,7);
            shipBoard.removeComponent(4,8);
            shipBoard.removeComponent(4,9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Map<ResourceType, Integer> map1 = new HashMap();
        ShipComponent res1 = new HoldComponent(connectorsMap, 3, map1);
        Map<ResourceType, Integer> map2 = new HashMap();
        ShipComponent res2 = new SpecialHoldComponent(connectorsMap, 5, map2);
        Map<ResourceType, Integer> map3 = new HashMap();
        ShipComponent res3 = new HoldComponent(connectorsMap, 0, map3);

        try {
            shipBoard.placeComponent(res1, 4, 7);
            shipBoard.placeComponent(res2, 4, 8);
            shipBoard.placeComponent(res3, 4, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        assertEquals(map1, shipBoard.getTotalResourcesMap());

        try {
            res1.addResources(ResourceType.RED, 2);
        } catch (Exception e) {
            // non posso aggiungere rossa
            System.out.println(e);
        }

        try {
            res1.addResources(ResourceType.BLUE, 2);
            res3.addResources(ResourceType.BLUE, 2);
        } catch (Exception e) {
            // superato massima capacità
            System.out.println(e);
        }

        try {
            res1.addResources(ResourceType.GREEN, 1);
            res2.addResources(ResourceType.RED, 6);
        } catch (Exception e) {
            // superato massima capacità
            System.out.println(e);
        }

        try {
            res2.addResources(ResourceType.RED, 3);
            res2.addResources(ResourceType.YELLOW, 3);
        } catch (Exception e) {
            // superato massima capacità
            System.out.println(e);
        }

        try {
            res2.addResources(ResourceType.YELLOW, 1);
        } catch (Exception e) {
            System.out.println(e);
        }

        try {
            res2.addResources(ResourceType.BLUE, 1);
        } catch (Exception e) {
            System.out.println(e);
        }

        Map<ResourceType, Integer> map4 = new HashMap();
        map4.put(ResourceType.RED, 3);
        map4.put(ResourceType.BLUE, 3);
        map4.put(ResourceType.GREEN, 1);
        map4.put(ResourceType.YELLOW, 1);

        assertEquals(map4,  shipBoard.getTotalResourcesMap());
    }

}