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
            for (int i = 0; i < height; i++) {
                for (int j = 0; j < width; j++) {
                    if (shipBoard.isUsableCoordinates(xOffset + j, yOffset + i)) {
                        shipBoard.placeComponent(shipComponent, xOffset + j, yOffset + i);
                        assertEquals(shipComponent, shipBoard.getComponent(xOffset + j, yOffset + i));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    @Test
    void shouldPlaceAllComponents () {
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if(shipBoard.isValidCoordinates(xOffset + j, yOffset + i)) {
                    assertEquals(shipComponent, shipBoard.getComponent(xOffset + j, yOffset + i));
                }
                else
                {
                    assertEquals(null, shipBoard.getComponent(xOffset + j, yOffset + i));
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
            assertTrue(true);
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
        //TODO tommi
        try {
            shipBoard.removeComponent(shipComponent);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        try {
            shipBoard.removeComponent(shipComponent2);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // COSTRUISCO NAVE DI DEFAULT
        Map<Side,Integer> map49 = new HashMap<>();
        map49.put(Side.NORTH, 3);
        map49.put(Side.EAST, 1);
        ShipComponent c49 = new DoubleCannonComponent(map49);
        try {
            shipBoard.placeComponent(c49, 4, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Map<Side,Integer> map59 = new HashMap<>();
        map59.put(Side.WEST, 1);
        map59.put(Side.EAST, 1);
        ShipComponent c59 = new HoldComponent(map59,3,null);
        try {
            shipBoard.placeComponent(c59, 5, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Map<Side,Integer> map69 = new HashMap<>();
        map69.put(Side.NORTH, 1);
        map69.put(Side.WEST, 3);
        map69.put(Side.EAST, 2);
        map69.put(Side.SOUTH, 1);
        ShipComponent c69 = new HoldComponent(map69,2,null);
        try {
            shipBoard.placeComponent(c69, 6, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Map<Side,Integer> map89 = new HashMap<>();
        map89.put(Side.NORTH, 3);
        map89.put(Side.WEST, 1);
        ShipComponent c89 = new EnergyHolderComponent(map89,2,0);
        try {
            shipBoard.placeComponent(c89, 8, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Map<Side,Integer> map99 = new HashMap<>();
        map99.put(Side.NORTH, 2);

        ShipComponent c99 = new DoubleCannonComponent(map99);
        try {
            shipBoard.placeComponent(c99, 9, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Map<Side,Integer> map109 = new HashMap<>();
        map109.put(Side.NORTH, 3);
        map109.put(Side.WEST, 2);
        ShipComponent c109 = new CannonComponent(map109);
        try {
            shipBoard.placeComponent(c109, 10, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Map<Side,Integer> map48 = new HashMap<>();
        map48.put(Side.SOUTH, 3);
        ShipComponent c48 = new EnergyHolderComponent(map48,2,0);
        try {
            shipBoard.placeComponent(c48, 4, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Map<Side,Integer> map58 = new HashMap<>();
        map58.put(Side.NORTH, 1);
        map58.put(Side.EAST, 3);
        ShipComponent c58 = new ShieldComponent(map58,Side.SOUTH);
        try {
            shipBoard.placeComponent(c58, 5, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Map<Side,Integer> map68 = new HashMap<>();
        map68.put(Side.WEST, 2);
        ShipComponent c68 = new SpecialHoldComponent(map68,2,null);
        try {
            shipBoard.placeComponent(c68, 6, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Map<Side,Integer> map78 = new HashMap<>();
        map78.put(Side.NORTH, 3);
        ShipComponent c78 = new CabinComponent(map78,null);
        try {
            shipBoard.placeComponent(c78, 7, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Map<Side,Integer> map88 = new HashMap<>();
        map88.put(Side.NORTH, 3);
        map88.put(Side.SOUTH, 3);
        map88.put(Side.EAST, 1);
        ShipComponent c88 = new ShipComponent(map88);
        try {
            shipBoard.placeComponent(c88, 8, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Map<Side,Integer> map98 = new HashMap<>();
        map98.put(Side.NORTH, 3);
        map98.put(Side.SOUTH, 3);
        map98.put(Side.EAST, 1);
        ShipComponent c98 = new SpecialHoldComponent(map98,1,null);
        try {
            shipBoard.placeComponent(c98, 9, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Map<Side,Integer> map108 = new HashMap<>();
        map108.put(Side.NORTH, 2);
        map108.put(Side.SOUTH, 1);
        ShipComponent c108 = new EnergyHolderComponent(map98,3,0);
        try {
            shipBoard.placeComponent(c108, 10, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Map<Side,Integer> map47 = new HashMap<>();
        map47.put(Side.EAST, 2);
        ShipComponent c47 = new CannonComponent(map47);
        c47.leftRotate();
        try {
            shipBoard.placeComponent(c47, 4, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Map<Side,Integer> map57 = new HashMap<>();
        map57.put(Side.WEST, 3);
        map57.put(Side.EAST, 1);
        map57.put(Side.SOUTH, 3);
        ShipComponent c57 = new ShipComponent(map57);
        try {
            shipBoard.placeComponent(c57, 5, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Map<Side,Integer> map67 = new HashMap<>();
        map67.put(Side.WEST, 1);
        map67.put(Side.EAST, 2);
        map67.put(Side.NORTH, 2);
        ShipComponent c67 = new HoldComponent(map67,2,null);
        try {
            shipBoard.placeComponent(c67, 6, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Map<Side,Integer> map77 = new HashMap<>();
        map77.put(Side.WEST, 3);
        map77.put(Side.EAST, 3);
        map77.put(Side.NORTH, 3);
        map77.put(Side.SOUTH, 3);
        ShipComponent c77 = new CentralCabinComponent(map77,null,null);
        try {
            shipBoard.placeComponent(c77, 7, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Map<Side,Integer> map87 = new HashMap<>();
        map87.put(Side.WEST, 3);
        map87.put(Side.NORTH, 1);
        map87.put(Side.SOUTH, 2);
        ShipComponent c87 = new CabinComponent(map87,null);
        try {
            shipBoard.placeComponent(c87, 8, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Map<Side,Integer> map97 = new HashMap<>();
        map97.put(Side.WEST, 2);
        map97.put(Side.EAST, 3);
        map97.put(Side.NORTH, 2);
        map97.put(Side.SOUTH, 3);
        ShipComponent c97 = new ShipComponent(map97);
        try {
            shipBoard.placeComponent(c97, 9, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Map<Side,Integer> map107 = new HashMap<>();
        map107.put(Side.WEST, 2);
        map107.put(Side.SOUTH, 3);
        ShipComponent c107 = new ShieldComponent(map107,Side.NORTH);
        try {
            shipBoard.placeComponent(c107, 10, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Map<Side,Integer> map56 = new HashMap<>();
        map56.put(Side.EAST, 3);
        ShipComponent c56 = new DoubleCannonComponent(map56);
        try {
            shipBoard.placeComponent(c56, 5, 6);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Map<Side,Integer> map66 = new HashMap<>();
        map66.put(Side.WEST, 2);
        map66.put(Side.SOUTH, 2);
        ShipComponent c66 = new EnergyHolderComponent(map66,3,0);
        try {
            shipBoard.placeComponent(c66, 6, 6);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Map<Side,Integer> map76 = new HashMap<>();
        map76.put(Side.SOUTH, 1);
        ShipComponent c76 = new EnergyHolderComponent(map76,3,0);
        try {
            shipBoard.placeComponent(c76, 7, 6);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Map<Side,Integer> map86 = new HashMap<>();
        map86.put(Side.SOUTH, 1);
        map86.put(Side.NORTH, 2);
        ShipComponent c86 = new SpecialHoldComponent(map86,2,null);
        try {
            shipBoard.placeComponent(c86, 8, 6);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Map<Side,Integer> map96 = new HashMap<>();
        map96.put(Side.SOUTH, 2);
        ShipComponent c96 = new CannonComponent(map96);
        c96.rightRotate();
        try {
            shipBoard.placeComponent(c96, 9, 6);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Map<Side,Integer> map65 = new HashMap<>();
        map65.put(Side.SOUTH, 1);
        ShipComponent c65 = new CannonComponent(map65);
        try {
            shipBoard.placeComponent(c65, 6, 5);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Map<Side,Integer> map85 = new HashMap<>();
        map85.put(Side.SOUTH, 2);
        ShipComponent c85 = new CannonComponent(map85);
        try {
            shipBoard.placeComponent(c85, 8, 5);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // test
        assertEquals(4, shipBoard.getExposedConnectors());
    }


    // Testo anche tutte le sottofunzioni interne insieme
    @Test
    void shouldCheckShipStructure(){
        //TODO tommi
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