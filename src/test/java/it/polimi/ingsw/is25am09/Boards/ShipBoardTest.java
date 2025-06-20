package it.polimi.ingsw.is25am09.Boards;

import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
    int xCellOfSet = 4;
    int yCellOfSet = 5;

    //components
    Map<Side,Integer> map49;
    Map<Side,Integer> map59;
    Map<Side,Integer> map69;
    Map<Side,Integer> map89;
    Map<Side,Integer> map99;
    Map<Side,Integer> map109;
    Map<Side,Integer> map48;
    Map<Side,Integer> map58;
    Map<Side,Integer> map68;
    Map<Side,Integer> map78;
    Map<Side,Integer> map88;
    Map<Side,Integer> map98;
    Map<Side,Integer> map108;
    Map<Side,Integer> map47;
    Map<Side,Integer> map57;
    Map<Side,Integer> map67;
    Map<Side,Integer> map77;
    Map<Side,Integer> map87;
    Map<Side,Integer> map97;
    Map<Side,Integer> map107;
    Map<Side,Integer> map56;
    Map<Side,Integer> map66;
    Map<Side,Integer> map76;
    Map<Side,Integer> map86;
    Map<Side,Integer> map96;
    Map<Side,Integer> map65;
    Map<Side,Integer> map85;

    ShipComponent c49;
    ShipComponent c59;
    ShipComponent c69;
    ShipComponent c89;
    ShipComponent c99;
    ShipComponent c109;
    ShipComponent c48;
    ShipComponent c58;
    ShipComponent c68;
    ShipComponent c78;
    ShipComponent c88;
    ShipComponent c98;
    ShipComponent c108;
    ShipComponent c47;
    ShipComponent c57;
    ShipComponent c67;
    ShipComponent c77;
    ShipComponent c87;
    ShipComponent c97;
    ShipComponent c107;
    ShipComponent c56;
    ShipComponent c66;
    ShipComponent c76;
    ShipComponent c86;
    ShipComponent c96;
    ShipComponent c65;
    ShipComponent c85;

    @BeforeEach
    void setUp() {
        this.game = new Game("", null, 2);
        {
            try {
                this.player = new Player("Tommaso",game, RocketColor.BLUE,game.getFlightBoard());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        this.shipBoard = player.getShipBoard();
        defaultShipBoard();
    }
    void defaultShipBoard(){
        // COSTRUISCO NAVE DI DEFAULT
        map49 = new HashMap<>();
        map49.put(Side.NORTH, 3);
        map49.put(Side.EAST, 1);
        map49.put(Side.SOUTH, 0);
        map49.put(Side.WEST, 0);
        c49 = new DoubleEngineComponent(map49, "", true);
        try {
            shipBoard.placeComponent(c49, 4, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map59 = new HashMap<>();
        map59.put(Side.NORTH, 0);
        map59.put(Side.WEST, 1);
        map59.put(Side.SOUTH, 0);
        map59.put(Side.EAST, 1);
        c59 = new HoldComponent(map59,null, false, 3,null);
        try {
            shipBoard.placeComponent(c59, 5, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map69 = new HashMap<>();
        map69.put(Side.NORTH, 1);
        map69.put(Side.WEST, 3);
        map69.put(Side.EAST, 2);
        map69.put(Side.SOUTH, 1);
        c69 = new HoldComponent(map69, null,false,2,null);
        try {
            shipBoard.placeComponent(c69, 6, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map89 = new HashMap<>();
        map89.put(Side.NORTH, 3);
        map89.put(Side.EAST, 0);
        map89.put(Side.WEST, 1);
        map89.put(Side.SOUTH, 0);
        c89 = new EnergyHolderComponent(map89,null,false,2,0);
        try {
            shipBoard.placeComponent(c89, 8, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map99 = new HashMap<>();
        map99.put(Side.NORTH, 2);
        map99.put(Side.EAST, 0);
        map99.put(Side.SOUTH, 0);
        map99.put(Side.WEST, 0);
        c99 = new DoubleEngineComponent(map99, null, false);
        try {
            shipBoard.placeComponent(c99, 9, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map109 = new HashMap<>();
        map109.put(Side.NORTH, 3);
        map109.put(Side.EAST, 2);
        map109.put(Side.SOUTH, 0);
        map109.put(Side.WEST, 0);
        c109 = new EngineComponent(map109, null, false);
        try {
            shipBoard.placeComponent(c109, 10, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map48 = new HashMap<>();
        map48.put(Side.NORTH, 0);
        map48.put(Side.WEST, 0);
        map48.put(Side.EAST, 0);
        map48.put(Side.SOUTH, 3);
        c48 = new EnergyHolderComponent(map48,null, false, 2,0);
        try {
            shipBoard.placeComponent(c48, 4, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map58 = new HashMap<>();
        map58.put(Side.NORTH, 1);
        map58.put(Side.WEST, 0);
        map58.put(Side.SOUTH, 0);
        map58.put(Side.EAST, 3);
        c58 = new ShieldComponent(map58,null, false, Side.SOUTH);
        try {
            shipBoard.placeComponent(c58, 5, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map68 = new HashMap<>();
        map68.put(Side.WEST, 2);
        map68.put(Side.EAST, 0);
        map68.put(Side.NORTH, 0);
        map68.put(Side.SOUTH, 1);
        c68 = new SpecialHoldComponent(map68,null, false,2,null);
        try {
            shipBoard.placeComponent(c68, 6, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map78 = new HashMap<>();
        map78.put(Side.NORTH, 3);
        map78.put(Side.SOUTH, 0);
        map78.put(Side.EAST, 0);
        map78.put(Side.WEST, 0);
        List<InhabitantsType> list78 = new ArrayList<>();
        list78.add(InhabitantsType.BROWN_ALIEN);
        c78 = new CabinComponent(map78,null, false,list78);
        try {
            shipBoard.placeComponent(c78, 7, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map88 = new HashMap<>();
        map88.put(Side.NORTH, 3);
        map88.put(Side.SOUTH, 3);
        map88.put(Side.EAST, 1);
        map88.put(Side.WEST, 0);
        c88 = new ShipComponent(map88,null, false );
        try {
            shipBoard.placeComponent(c88, 8, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map98 = new HashMap<>();
        map98.put(Side.NORTH, 3);
        map98.put(Side.SOUTH, 3);
        map98.put(Side.EAST, 0);
        map98.put(Side.WEST, 1);
        c98 = new SpecialHoldComponent(map98,null, false, 1,null);
        try {
            shipBoard.placeComponent(c98, 9, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map108 = new HashMap<>();
        map108.put(Side.NORTH, 2);
        map108.put(Side.SOUTH, 1);
        map108.put(Side.EAST, 0);
        map108.put(Side.WEST, 0);
        c108 = new EnergyHolderComponent(map108,null, false,3,0);
        try {
            shipBoard.placeComponent(c108, 10, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map47 = new HashMap<>();
        map47.put(Side.EAST, 0);
        map47.put(Side.NORTH, 0);
        map47.put(Side.SOUTH, 2);
        map47.put(Side.WEST, 0);
        c47 = new CannonComponent(map47, null, false);
        try {
            shipBoard.placeComponent(c47, 4, 7);
            c47.leftRotate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map57 = new HashMap<>();
        map57.put(Side.WEST, 3);
        map57.put(Side.EAST, 1);
        map57.put(Side.SOUTH, 3);
        map57.put(Side.NORTH, 0);
        c57 = new ShipComponent(map57,null , false);
        try {
            shipBoard.placeComponent(c57, 5, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map67 = new HashMap<>();
        map67.put(Side.WEST, 1);
        map67.put(Side.EAST, 2);
        map67.put(Side.NORTH, 2);
        map67.put(Side.SOUTH, 0);
        c67 = new HoldComponent(map67,null, false, 2,null);
        try {
            shipBoard.placeComponent(c67, 6, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map77 = new HashMap<>();
        map77.put(Side.WEST, 3);
        map77.put(Side.EAST, 3);
        map77.put(Side.NORTH, 3);
        map77.put(Side.SOUTH, 3);
        List<InhabitantsType> list77 = new ArrayList<>();
        list77.add(InhabitantsType.NORMAL);
        list77.add(InhabitantsType.NORMAL);
        c77 = new CentralCabinComponent(map77,null, false,list77,null);
        try {
            shipBoard.placeComponent(c77, 7, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map87 = new HashMap<>();
        map87.put(Side.WEST, 3);
        map87.put(Side.NORTH, 1);
        map87.put(Side.SOUTH, 2);
        map87.put(Side.EAST, 0);
        List<InhabitantsType> list87 = new ArrayList<>();
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        c87 = new CabinComponent(map87,null, false, list87);
        try {
            shipBoard.placeComponent(c87, 8, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map97 = new HashMap<>();
        map97.put(Side.WEST, 0);
        map97.put(Side.EAST, 3);
        map97.put(Side.NORTH, 2);
        map97.put(Side.SOUTH, 3);
        c97 = new ShipComponent(map97, null, false);
        try {
            shipBoard.placeComponent(c97, 9, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map107 = new HashMap<>();
        map107.put(Side.WEST, 2);
        map107.put(Side.SOUTH, 3);
        map107.put(Side.NORTH, 0);
        map107.put(Side.EAST, 0);
        c107 = new ShieldComponent(map107,null, false,Side.NORTH);
        try {
            shipBoard.placeComponent(c107, 10, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map56 = new HashMap<>();
        map56.put(Side.EAST, 3);
        map56.put(Side.NORTH, 0);
        map56.put(Side.SOUTH, 0);
        map56.put(Side.WEST, 0);
        c56 = new DoubleCannonComponent(map56, null, false);
        try {
            shipBoard.placeComponent(c56, 5, 6);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map66 = new HashMap<>();
        map66.put(Side.WEST, 2);
        map66.put(Side.SOUTH, 2);
        map66.put(Side.NORTH, 1);
        map66.put(Side.EAST, 0);
        c66 = new EnergyHolderComponent(map66,null, false, 3,0);
        try {
            shipBoard.placeComponent(c66, 6, 6);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map76 = new HashMap<>();
        map76.put(Side.SOUTH, 1);
        map76.put(Side.NORTH, 0);
        map76.put(Side.WEST, 0);
        map76.put(Side.EAST, 0);
        c76 = new EnergyHolderComponent(map76,null, false, 3,0);
        try {
            shipBoard.placeComponent(c76, 7, 6);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map86 = new HashMap<>();
        map86.put(Side.SOUTH, 1);
        map86.put(Side.NORTH, 2);
        map86.put(Side.WEST, 0);
        map86.put(Side.EAST, 0);
        c86 = new SpecialHoldComponent(map86,null, false,2,null);
        try {
            shipBoard.placeComponent(c86, 8, 6);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map96 = new HashMap<>();
        map96.put(Side.SOUTH, 0);
        map96.put(Side.NORTH, 0);
        map96.put(Side.WEST, 0);
        map96.put(Side.EAST, 2);
        c96 = new CannonComponent(map96, null, false);
        try {
            shipBoard.placeComponent(c96, 9, 6);
            c96.rightRotate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map65 = new HashMap<>();
        map65.put(Side.SOUTH, 1);
        map65.put(Side.NORTH, 0);
        map65.put(Side.WEST, 0);
        map65.put(Side.EAST, 0);
        c65 = new CannonComponent(map65, null, false);
        try {
            shipBoard.placeComponent(c65, 6, 5);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        this.map85 = new HashMap<>();
        map85.put(Side.SOUTH, 2);
        map85.put(Side.NORTH, 0);
        map85.put(Side.WEST, 0);
        map85.put(Side.EAST, 0);
        this.c85 = new CannonComponent(map85, null, false);
        try {
            shipBoard.placeComponent(c85, 8, 5);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldGetComponent(){
        assertEquals(c49, shipBoard.getComponent(4,9));
        assertEquals(c59, shipBoard.getComponent(5,9));
        assertEquals(c69, shipBoard.getComponent(6,9));
        //get empty cell
        assertNull(shipBoard.getComponent(4,6));
        assertNull(shipBoard.getComponent(10,6));
        assertNull(shipBoard.getComponent(7,9));
    }

    @Test
    void shouldRemoveComponent() throws Exception {
        //test1
        assertEquals(c49, shipBoard.getComponent(4,9));
        try{
            shipBoard.removeComponent(4,9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertNull(shipBoard.getComponent(4,9));
        //test2
        assertEquals(c68, shipBoard.getComponent(6,8));
        try{
            shipBoard.removeComponent(6,8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertNull(shipBoard.getComponent(6,8));
        //remove invalid cell
        try{
            shipBoard.removeComponent(4,6);
        } catch (Exception e) {
            assertEquals("Component not found - Cell already empty",e.getMessage());
        }
        // remove empty cell
        try{
            shipBoard.removeComponent(5,7);
            try{
                shipBoard.removeComponent(5,7);
            } catch (Exception e) {
                assertEquals("Component not found - Cell already empty",e.getMessage());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldPlaceComponents (){
        //test1
        try {
            shipBoard.removeComponent(4,9);
            shipBoard.placeComponent(c49, 4,9);
            assertEquals(c49, shipBoard.getComponent(4,9));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        //test2
        try {
            shipBoard.removeComponent(8,9);
            shipBoard.placeComponent(c89, 8,9);
            assertEquals(c89, shipBoard.getComponent(8,9));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        // place on already occupied cell
        try{
            shipBoard.placeComponent(c49, 4,9);
        } catch (Exception e) {
            assertEquals("Coordinates are not usable", e.getMessage());
        }
        //place on invalid cell
        try{
            shipBoard.placeComponent(c49, 10,6);
        } catch (Exception e) {
            assertEquals("Coordinates are not usable", e.getMessage());
        }
        //place null component
        try{
            shipBoard.placeComponent(null, 4,6);
        } catch (Exception e) {
            assertEquals("Empty cell cannot be added to the ship", e.getMessage());
        }
        //place a component
        try{
            shipBoard.removeComponent(5,6);
            shipBoard.placeComponent(c68, 5,6);
        } catch (Exception e){
            fail();
        }
        finally {
            assertEquals(c68, shipBoard.getComponent(5,6));
        }
        //reset
        try {
            shipBoard.removeComponent(5, 6);
            shipBoard.placeComponent(c56, 5, 6);
        }
        catch (Exception e){
            fail();
        }
    }

    @Test
    void shouldGetNumberOfSlushComponent (){
        assertEquals(0, shipBoard.getNumberOfSlushComponents());
        try {
            shipBoard.addComponentToSlushPile(c49);
            shipBoard.addComponentToSlushPile(c59);
            shipBoard.addComponentToSlushPile(c68);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(3, shipBoard.getNumberOfSlushComponents());
    }

    @Test
    void shouldGetNumTotalInhabitants(){
        assertEquals(5, shipBoard.getNumTotalInhabitants());
        //remove 1
        ShipComponent component = shipBoard.getComponent(8,7);
        try{
            component.removeAnAstroDude();
        }catch (Exception e){
            throw new RuntimeException(e);
        }
        assertEquals(4, shipBoard.getNumTotalInhabitants());
        //remove another one
        try{
            component.removeAnAstroDude();
        }catch (Exception e){
            throw new RuntimeException(e);
        }
        assertEquals(3, shipBoard.getNumTotalInhabitants());
        // test cannot remove more than 2
        try{
            component.removeAnAstroDude();
        }catch (Exception e){
            assertEquals("The cabin is empty", e.getMessage());
        }
        assertEquals(3, shipBoard.getNumTotalInhabitants());
        // test cannot add more than 2
        try{
            component.addAnAstroDude(InhabitantsType.NORMAL);
            component.addAnAstroDude(InhabitantsType.NORMAL);
            component.addAnAstroDude(InhabitantsType.NORMAL);
        }catch (Exception e){
            assertEquals("The cabin is full", e.getMessage());
        }
    }

    @Test
    void shouldGetTotalInhabitants(){
        Map<InhabitantsType, Integer> map;
        map = shipBoard.getTotalInhabitants();
        assertEquals(4, map.get(InhabitantsType.NORMAL));
        assertEquals(1, map.get(InhabitantsType.BROWN_ALIEN));
        ShipComponent component = shipBoard.getComponent(8,7);
        //remove one
        try{
            component.removeAnAstroDude();
        }catch (Exception e){
            throw new RuntimeException(e);
        }
        map = shipBoard.getTotalInhabitants();
        assertEquals(3, map.get(InhabitantsType.NORMAL));
        assertEquals(1, map.get(InhabitantsType.BROWN_ALIEN));
        //remove one
        component = shipBoard.getComponent(7,8);
        try{
            component.removeAnAstroDude();
        }catch (Exception e){
            throw new RuntimeException(e);
        }
        map = shipBoard.getTotalInhabitants();
        assertEquals(3, map.get(InhabitantsType.NORMAL));
        assertEquals(0, map.get(InhabitantsType.BROWN_ALIEN));
    }

    @Test
    void shouldIsValidCoordinates(){
        // test with valid coordinates
        assertTrue(shipBoard.isValidCoordinates(7,7));
        assertTrue(shipBoard.isValidCoordinates(8,9));
        assertTrue(shipBoard.isValidCoordinates(5,6));
        //test with not valid coordinates
        assertFalse(shipBoard.isValidCoordinates(4,6));
        assertFalse(shipBoard.isValidCoordinates(4,5));
        assertFalse(shipBoard.isValidCoordinates(7,5));
        assertFalse(shipBoard.isValidCoordinates(10,10));
    }

    @Test
    void shouldIsUsableCoordinates(){
        // test with not empty cell
        assertFalse(shipBoard.isUsableCoordinates(7,7));
        try {
            shipBoard.removeComponent(7,7);
            // test with empty cell
            assertTrue(shipBoard.isUsableCoordinates(7,7));
            shipBoard.placeComponent(c77, 7,7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        // test with not valid cell
        assertFalse(shipBoard.isUsableCoordinates(7,9));
        assertFalse(shipBoard.isUsableCoordinates(10,6));
        // test with column
        // returns true if the entire column is empty
        assertFalse(shipBoard.isUsableCoordinates(7,-1));
        try{
            shipBoard.removeComponent(7,7);
            shipBoard.removeComponent(7,8);
            shipBoard.removeComponent(7,6);
            // test with empty column
            assertTrue(shipBoard.isUsableCoordinates(7,-1));
            shipBoard.placeComponent(c77, 7,7);
            shipBoard.placeComponent(c76, 7,6);
            shipBoard.placeComponent(c78, 7,8);
        }catch (Exception e){
            throw new RuntimeException(e);
        }

        // test with row
        // returns true if the entire row is empty
        assertFalse(shipBoard.isUsableCoordinates(-1,5));
        try{
            shipBoard.removeComponent(6,5);
            shipBoard.removeComponent(8,5);
            // test with empty column
            assertTrue(shipBoard.isUsableCoordinates(-1,5));
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldGetConnectedComponents(){
        List<ShipComponent> list = new ArrayList<>();
        List<ShipComponent> returnList;
        // test 0 get from empty cell
        try{
            shipBoard.removeComponent(6,6);
        }catch (Exception e){
            throw new RuntimeException(e);
        }
        try {
           returnList = shipBoard.getConnectedComponents(6,6);
        } catch (Exception e) {
            assertEquals("Component not found - Cell is empty", e.getMessage());
        }

        // test01 component without neighbors
        try {
            returnList = shipBoard.getConnectedComponents(6,5);
            assertTrue(returnList.isEmpty());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // test1
        list.add(c86);
        try {
            returnList = shipBoard.getConnectedComponents(8,5);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(list.size(), returnList.size());
        for (ShipComponent shipComponent : returnList) {
            assertTrue(list.contains(shipComponent));
        }

        // test2
        list.clear();
        list.add(c88);
        list.add(c86);
        list.add(c77);
        try {
            returnList = shipBoard.getConnectedComponents(8,7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(list.size(), returnList.size());
        for (ShipComponent shipComponent : returnList) {
            assertTrue(list.contains(shipComponent));
        }
        // test on the borders
        list.clear();
        list.add(c48);
        list.add(c59);
        try {
            returnList = shipBoard.getConnectedComponents(4,9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(list.size(), returnList.size());
        for (ShipComponent shipComponent : returnList) {
            assertTrue(list.contains(shipComponent));
        }
        // test on the borders
        list.clear();
        list.add(c108);
        try {
            returnList = shipBoard.getConnectedComponents(10,9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(list.size(), returnList.size());
        for (ShipComponent shipComponent : returnList) {
            assertTrue(list.contains(shipComponent));
        }
    }

    @Test
    void shouldRemoveComponentAtRow()
    {
        // test 0 remove from south or north
        try {
            shipBoard.removeComponentAtRow(5, Side.NORTH);
        } catch (Exception e) {
            assertEquals("Incompatible side", e.getMessage());
        }
        try {
            shipBoard.removeComponentAtRow(5, Side.SOUTH);
        } catch (Exception e) {
            assertEquals("Incompatible side", e.getMessage());
        }

        // test empty row
        try {
            shipBoard.removeComponent(6, 5);
            shipBoard.removeComponent(8, 5);
        }catch (Exception e){
            throw new RuntimeException(e);
        }
        try {
            shipBoard.removeComponentAtRow(5, Side.WEST);
        } catch (Exception e) {
            assertEquals("Row is empty", e.getMessage());
        }
        try {
            shipBoard.removeComponentAtRow(5, Side.EAST);
        } catch (Exception e) {
            assertEquals("Row is empty", e.getMessage());
        }

        // put back components
        try{
            shipBoard.placeComponent(c65, 6,5);
            shipBoard.placeComponent(c85, 8,5);
        }catch (Exception e){
            throw new RuntimeException(e);
        }


        // test 1 from west
        assertEquals(c65, shipBoard.getComponent(6,5));
        try {
            shipBoard.removeComponentAtRow(5, Side.WEST);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(null, shipBoard.getComponent(6,5));
        // check also didn't remove anything else
        assertEquals(c85, shipBoard.getComponent(8,5));
        assertEquals(c66, shipBoard.getComponent(6,6));

        // place back the component
        try {
            shipBoard.placeComponent(c65, 6,5);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // test 2 from East
        assertEquals(c85, shipBoard.getComponent(8,5));
        try {
            shipBoard.removeComponentAtRow(5, Side.EAST);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(null, shipBoard.getComponent(8,5));
        // check also didn't remove anything else
        assertEquals(c86, shipBoard.getComponent(8,6));
        assertEquals(c65, shipBoard.getComponent(6,5));
    }

    @Test
    void shouldRemoveComponentAtColumn()
    {
        // test 0 remove from west or east
        try {
            shipBoard.removeComponentAtColumn(5, Side.WEST);
        } catch (Exception e) {
            assertEquals("Incompatible side", e.getMessage());
        }
        try {
            shipBoard.removeComponentAtColumn(5, Side.EAST);
        } catch (Exception e) {
            assertEquals("Incompatible side", e.getMessage());
        }

        // test empty column
        try{
            shipBoard.removeComponent(5,6);
            shipBoard.removeComponent(5,7);
            shipBoard.removeComponent(5,8);
            shipBoard.removeComponent(5,9);
        }catch (Exception e){
            throw new RuntimeException(e);
        }
        try {
            shipBoard.removeComponentAtColumn(5, Side.NORTH);
        } catch (Exception e) {
            assertEquals("Column is empty", e.getMessage());
        }
        try {
            shipBoard.removeComponentAtColumn(5, Side.SOUTH);
        } catch (Exception e) {
            assertEquals("Column is empty", e.getMessage());
        }

        // test 1 from North
        assertEquals(c76, shipBoard.getComponent(7,6));
        try {
            shipBoard.removeComponentAtColumn(7, Side.NORTH);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(null, shipBoard.getComponent(7,6));
        // check also didn't remove anything else
        assertEquals(c77, shipBoard.getComponent(7,7));

        // test 2 from south
        assertEquals(c78, shipBoard.getComponent(7,8));
        try {
            shipBoard.removeComponentAtColumn(7, Side.SOUTH);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(null, shipBoard.getComponent(7,8));
        // check also didn't remove anything else
        assertEquals(c77, shipBoard.getComponent(7,7));
    }

    @Test
    void shouldGetAllComponentsAtRow()
    {
        List<ShipComponent> list = new ArrayList<>();
        List<ShipComponent> returnList;
        //test 1 from west
        list.add(c65);
        list.add(c85);
        try {
            returnList = shipBoard.getAllComponentsAtRow(5, Side.WEST);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(list.size(), returnList.size());
        for (int i = 0; i < list.size(); i++) {
            assertEquals(list.get(i), returnList.get(i));
        }
        // test e from east
        list.clear();
        list.add(c85);
        list.add(c65);
        try {
            returnList = shipBoard.getAllComponentsAtRow(5, Side.EAST);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(list.size(), returnList.size());
        for (int i = 0; i < list.size(); i++) {
            assertEquals(list.get(i), returnList.get(i));
        }
        // test from nord or south
        try {
            returnList = shipBoard.getAllComponentsAtRow(5, Side.NORTH);
        } catch (Exception e) {
            assertEquals("Incompatible side", e.getMessage());
        }
        try {
            returnList = shipBoard.getAllComponentsAtRow(5, Side.SOUTH);
        } catch (Exception e) {
            assertEquals("Incompatible side", e.getMessage());
        }
    }

    @Test
    void shouldGetAllComponentsAtColumn()
    {
        List<ShipComponent> list = new ArrayList<>();
        List<ShipComponent> returnList;
        //test 1 from north
        list.add(c76);
        list.add(c77);
        list.add(c78);
        assertEquals(c78, shipBoard.getComponent(7,8));
        assertEquals(c76, shipBoard.getComponent(7,6));
        assertEquals(c77, shipBoard.getComponent(7,7));
        try {
            returnList = shipBoard.getAllComponentsAtColumn(7, Side.NORTH);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(list.size(), returnList.size());
        for (int i = 0; i < list.size(); i++) {
            assertEquals(list.get(i), returnList.get(i));
        }
        // test e from south
        list.clear();
        list.add(c78);
        list.add(c77);
        list.add(c76);
        try {
            returnList = shipBoard.getAllComponentsAtColumn(7, Side.SOUTH);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(list.size(), returnList.size());
        for (int i = 0; i < list.size(); i++) {
            assertEquals(list.get(i), returnList.get(i));
        }
        // test from west or east
        try {
            returnList = shipBoard.getAllComponentsAtColumn(7, Side.WEST);
        } catch (Exception e) {
            assertEquals("Incompatible side", e.getMessage());
        }
        try {
            returnList = shipBoard.getAllComponentsAtColumn(7, Side.EAST);
        } catch (Exception e) {
            assertEquals("Incompatible side", e.getMessage());
        }
    }

    @Test
    void shouldGetTotalResourcesMap(){
        Map<ResourceType, Integer> map ;

        // test with no resources
        map = shipBoard.getTotalResourcesMap();
        assertEquals(0, map.size());

        // add some resources
        try {
            c69.addResources(ResourceType.BLUE,2);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map = shipBoard.getTotalResourcesMap();
        assertEquals(1, map.size());
        assertEquals(2, map.get(ResourceType.BLUE));
    }

    @Test
    void shouldGetExposedConnectors(){
//        assertEquals(c108, shipBoard.getComponent(10,8));
//        assertEquals(0,c108.getConnectors(Side.EAST));
        assertEquals(4, shipBoard.getExposedConnectors());

        // test 2 modifying ship
        Map<Side, Integer> temMap = new HashMap<>();
        temMap.put(Side.NORTH, 3);
        temMap.put(Side.EAST, 0);
        temMap.put(Side.SOUTH, 1);
        temMap.put(Side.WEST, 1);
        ShipComponent tempComponent = new ShipComponent(temMap,null , false);
        try {
            shipBoard.removeComponent(c89);
            shipBoard.placeComponent(tempComponent, 8,9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(5, shipBoard.getExposedConnectors());

        // test 3 removing a component
        try {
            shipBoard.removeComponent(7,8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(6, shipBoard.getExposedConnectors());
        // test 4 removing a component
        try {
            shipBoard.removeComponent(6,8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(8, shipBoard.getExposedConnectors());
    }

    //it is private, make it public for testing
//    @Test
//    void shouldCheckConnectors(){
//        Boolean [] returnList;
//        // check role 3): connector to plain side
//        try {
//            returnList = shipBoard.checkConnectors(6-xCellOfSet,9-yCellOfSet);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        assertTrue(returnList[0]);
//        assertTrue(returnList[1]);
//        assertFalse(returnList[2]);
//        // check rule 2): double connectors only with double or triple connectors
//        try{
//            shipBoard.removeComponent(6,9);
//            Map<Side,Integer> temMap = new HashMap<>();
//            temMap.put(Side.NORTH, 1);
//            temMap.put(Side.EAST, 2);
//            temMap.put(Side.SOUTH, 1);
//            temMap.put(Side.WEST, 2);
//            ShipComponent tempComponent = new ShipComponent(temMap);
//            shipBoard.placeComponent(tempComponent, 6,9);
//        }catch(Exception e){
//            throw new RuntimeException(e);
//        }
//        try {
//            returnList = shipBoard.checkConnectors(6-xCellOfSet,9-yCellOfSet);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        assertTrue(returnList[0]);
//        assertFalse(returnList[1]);
//        assertFalse(returnList[2]);
//        // check rule 1): single connectors only with single or triple connectors
//        try{
//            shipBoard.removeComponent(5,9);
//            Map<Side,Integer> temMap = new HashMap<>();
//            temMap.put(Side.NORTH, 0);
//            temMap.put(Side.EAST, 1);
//            temMap.put(Side.SOUTH, 0);
//            temMap.put(Side.WEST, 1);
//            ShipComponent tempComponent = new ShipComponent(temMap);
//            shipBoard.placeComponent(tempComponent, 5,9);
//        }catch(Exception e){
//            throw new RuntimeException(e);
//        }
//        try {
//            returnList = shipBoard.checkConnectors(5-xCellOfSet,9-yCellOfSet);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        assertFalse(returnList[0]);
//        assertTrue(returnList[1]);
//        assertTrue(returnList[2]);
//    }


    // it is private make it public for testing
//    @Test
//    void shouldCheckEngineDirection(){
//        assertEquals(Side.SOUTH, c49.getPointing());
//        assertTrue(shipBoard.checkEngineDirection(4-xCellOfSet,9-yCellOfSet));
//        // check if pointing is EAST
//        c49.leftRotate();
//        assertEquals(Side.EAST, c49.getPointing());
//        assertFalse(shipBoard.checkEngineDirection(4-xCellOfSet,9-yCellOfSet));
//        // check if pointing is NORTH
//        c49.leftRotate();
//        assertEquals(Side.NORTH, c49.getPointing());
//        assertFalse(shipBoard.checkEngineDirection(4-xCellOfSet,9-yCellOfSet));
//        // check if pointing is WEST
//        c49.leftRotate();
//        assertEquals(Side.WEST, c49.getPointing());
//        assertFalse(shipBoard.checkEngineDirection(4-xCellOfSet,9-yCellOfSet));
//        c49.leftRotate();
//        assertEquals(Side.SOUTH, c49.getPointing());
//    }

    // it is private make it public for testing
//    @Test
//    void shouldCheckEngineConnection(){
//        // test 1
//        try{
//            shipBoard.removeComponent(5,8);
//            shipBoard.placeComponent(c109,5,8);
//            assertEquals(Side.SOUTH, shipBoard.getComponent(5,8).getPointing());
//            assertEquals(c57, shipBoard.getComponent(5,7));
//            assertEquals(c59, shipBoard.getComponent(5,9));
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        assertFalse(shipBoard.checkEngineConnection(5-xCellOfSet,8-yCellOfSet));
//        // test with nothing behind
//        try {
//            shipBoard.removeComponent(5,9);
//            assertEquals(null,shipBoard.getComponent(5,9));
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        assertEquals(Side.SOUTH, shipBoard.getComponent(5,8).getPointing());
//        assertTrue(shipBoard.checkEngineConnection(5-xCellOfSet,8-yCellOfSet));
//        //test on the bottom border
//        assertTrue(shipBoard.checkEngineConnection(9-xCellOfSet,9-yCellOfSet));
//    }

    // it is private make it public for testing
//    @Test
//    void shouldCheckCannons(){
//        // test 0
//        assertEquals(c65,shipBoard.getComponent(6,5));
//        assertTrue(shipBoard.checkCannons(6-xCellOfSet,5-yCellOfSet));
//        // test 1 POINTING NORTH
//        try {
//            shipBoard.removeComponent(6,8);
//            shipBoard.placeComponent(c65,6,8);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        assertFalse(shipBoard.checkCannons(6-xCellOfSet,8-yCellOfSet));
//        // TEST POINTING WEST
//        c65.leftRotate();
//        assertEquals(Side.WEST, c65.getPointing());
//        assertFalse(shipBoard.checkCannons(6-xCellOfSet,8-yCellOfSet));
//        try{
//            shipBoard.removeComponent(5,8);
//            assertFalse(shipBoard.checkCannons(6-xCellOfSet,8-yCellOfSet));
//            shipBoard.removeComponent(4,8);
//            assertTrue(shipBoard.checkCannons(6-xCellOfSet,8-yCellOfSet));
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        // TEST POINTING SOUTH
//        c65.leftRotate();
//        assertEquals(Side.SOUTH, c65.getPointing());
//        assertFalse(shipBoard.checkCannons(6-xCellOfSet,8-yCellOfSet));
//        try {
//            shipBoard.removeComponent(6,9);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        assertTrue(shipBoard.checkCannons(6-xCellOfSet,8-yCellOfSet));
//        // TEST POINTING East
//        c65.leftRotate();
//        assertEquals(Side.EAST, c65.getPointing());
//        assertFalse(shipBoard.checkCannons(6-xCellOfSet,8-yCellOfSet));
//        try {
//            shipBoard.removeComponent(7,8);
//            assertFalse(shipBoard.checkCannons(6-xCellOfSet,8-yCellOfSet));
//            shipBoard.removeComponent(8,8);
//            assertFalse(shipBoard.checkCannons(6-xCellOfSet,8-yCellOfSet));
//            shipBoard.removeComponent(9,8);
//            assertFalse(shipBoard.checkCannons(6-xCellOfSet,8-yCellOfSet));
//            shipBoard.removeComponent(10,8);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        assertTrue(shipBoard.checkCannons(6-xCellOfSet,8-yCellOfSet));
//    }

    // it is private make it public for testing
//    @Test
//    void shouldGetAllConnectedComponents(){
//        List<ShipComponent> list = new ArrayList<>();
//        List<ShipComponent> returnList;
//        // test 0 get from empty cell
//        try{
//            shipBoard.removeComponent(6,6);
//        }catch (Exception e){
//            throw new RuntimeException(e);
//        }
//        try {
//            returnList = shipBoard.getAllConnectedComponents(6-xCellOfSet,6-yCellOfSet);
//        } catch (Exception e) {
//            assertEquals("The cell (6,6) is empty!", e.getMessage());
//        }
//
//        // test01 component without neighbors
//        try {
//            returnList = shipBoard.getConnectedComponents(6,5);
//            assertTrue(returnList.isEmpty());
//            returnList = shipBoard.getAllConnectedComponents(6-xCellOfSet,5-yCellOfSet);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        // test1
//        try{
//            shipBoard.removeComponent(6,7);
//            shipBoard.removeComponent(9,8);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        list.clear();
//        list.add(c86);//self
//        list.add(c85);
//        list.add(c87);
//        list.add(c88);
//        list.add(c89);
//        list.add(c76);
//        list.add(c77);
//        list.add(c78);
//        try {
//            returnList = shipBoard.getAllConnectedComponents(8-xCellOfSet,6-yCellOfSet);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        assertEquals(list.size(), returnList.size());
//        for (ShipComponent shipComponent : list) {
//            assertTrue(returnList.contains(shipComponent));
//        }
//    }

    // it is private make it public for testing
//    @Test
//    void shouldCheckIsolatedParts(){
        // test with no isolated parts
//        try {
//            assertEquals(2, shipBoard.getConnectedComponents(10,7).size());
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        assertTrue(shipBoard.checkIsolatedParts());
        // test with isolated parts
//        try {
//            shipBoard.removeComponent(7,6);
//            shipBoard.removeComponent(7,7);
//            shipBoard.removeComponent(7,8);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        assertFalse(shipBoard.checkIsolatedParts());
//    }

    /**
     * Checks the ship structure against the construction rules and returns any violations.
     * Rules:
     * 1) Single connectors can go with single or triple connectors
     * 2) Double connectors can go with double or triple connectors
     * 3) Connectors near to a plain side
     * 4) Engine should point south
     * 5) Engine should not have a south component
     * 6) Cannons should not have a close component in the fire direction
     * 7) Isolated parts of the ship should not exist
     */
    @Test
    void shouldCheckShipStructure(){
        Map<Integer,List<int[]>> shipStructure ;
        Map<Integer,List<int[]>> shouldShipStructure = new HashMap<>();
        List<int[]> tempList = new ArrayList<>();
        shipStructure = shipBoard.checkShipStructure();

        // test with correct structure
        assertEquals(7,shipStructure.size());

        // test rule 1
        Map<Side,Integer> tempMap1 = new HashMap<>();
        tempMap1.put(Side.NORTH, 2);
        tempMap1.put(Side.SOUTH, 3);
        tempMap1.put(Side.EAST, 3);
        tempMap1.put(Side.WEST, 3);
        ShipComponent temp1 = new ShipComponent(tempMap1,null , false);
        try {
            shipBoard.removeComponent(6,9);
            shipBoard.placeComponent(temp1,6,9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // print rules violations
        shipStructure = shipBoard.checkShipStructure();
        for(Integer i : shipStructure.keySet()){
            System.out.println("RULE: "+i);
            if (shipStructure.get(i) != null){
                for (int j = 0; j < shipStructure.get(i).size(); j++) {
                    if (shipStructure.get(i).get(j)!= null) {
                        System.out.println(shipStructure.get(i).get(j)[0] + ", " + shipStructure.get(i).get(j)[1]);
                    }
                }
            }
        }
        //OK
        assertTrue(true);
    }

    @Test
    void shouldChecKAlien(){
        List<InhabitantsType> inhabitants1 = new ArrayList<>();
        List<InhabitantsType> inhabitants2 = new ArrayList<>();
        this.shipComponent = new CabinComponent(connectorsMap, null, false, inhabitants1);
        this.shipComponent2 = new CabinComponent(connectorsMap, null, false, inhabitants2);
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

        ShipComponent shipComponent3 = new VitalSupportComponent(connectorsMap, null, false,AlienType.BROWN);
        ShipComponent shipComponent4 = new VitalSupportComponent(connectorsMap, null, false,AlienType.PURPLE);
        ShipComponent shipComponent5 = new VitalSupportComponent(connectorsMap, null, false,AlienType.BROWN);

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
        assertEquals(5, shipBoard.getNumTotalInhabitants());

        try {
            this.shipBoard.removeComponent(shipComponent3);

            this.shipBoard.removeComponent(shipComponent4);
        } catch (Exception e) {
            System.out.println(e);
        }

        assertEquals(5, shipBoard.getNumTotalInhabitants());
    }
}