package it.polimi.ingsw.is25am09.ShipComponents.Boards;

import it.polimi.ingsw.is25am09.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

class ShipBoardTest {
    private ShipBoard shipBoard;
    private Player player;
    private ShipComponent[][] grid;
    private Boolean[][] usableGrid;

    @BeforeEach
    void setUp() {
        int width = 7;
        int height = 5;
        int xCellsOfSet = 0;
        int yCellsOfSet = 0;

        grid = new ShipComponent[width][height];
        usableGrid = new Boolean[width][height];

        // Inizializza la griglia come completamente utilizzabile
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                usableGrid[i][j] = true;
            }
        }

        player = new Player("TestPlayer");
        shipBoard = new ShipBoard(player, width, height, xCellsOfSet, yCellsOfSet, grid, usableGrid);
    }

    @Test
    void testConstructor() {
        assertNotNull(shipBoard);
        assertEquals(player, shipBoard.getOwner());
        assertEquals(0, shipBoard.getTotalBattery());
    }

    @Test
    void testAddComponentToSlushPile() {
        ShipComponent component = new CabinComponent();
        shipBoard.addComponentToSlushPile(component);
        assertEquals(1, shipBoard.getNumberOfSlushComponents());
    }

    @Test
    void testSetAndGetTotalBattery() {
        shipBoard.setTotalBattery(5);
        assertEquals(5, shipBoard.getTotalBattery());
    }

    @Test
    void testSetAndGetComponent() throws Exception {
        ShipComponent engine = new EngineComponent();
        shipBoard.setComponent(2, 2, engine);
        assertEquals(engine, shipBoard.getComponent(2, 2));
    }

    @Test
    void testRemoveComponent() throws Exception {
        ShipComponent engine = new EngineComponent();
        shipBoard.setComponent(3, 3, engine);
        assertEquals(engine, shipBoard.getComponent(3, 3));

        shipBoard.removeComponent(3, 3);
        assertNull(shipBoard.getComponent(3, 3));
    }

    @Test
    void testGetTotalInhabitants() throws Exception {
        CabinComponent cabin = new CabinComponent();
        cabin.addInhabitant(InhabitantsType.NORMAL);
        cabin.addInhabitant(InhabitantsType.PURPLE_ALIEN);

        shipBoard.setComponent(1, 1, cabin);
        Map<InhabitantsType, Integer> inhabitantsMap = shipBoard.getTotalInhabitants();

        assertEquals(1, (int) inhabitantsMap.get(InhabitantsType.NORMAL));
        assertEquals(1, (int) inhabitantsMap.get(InhabitantsType.PURPLE_ALIEN));
    }

    @Test
    void testIsLinked() throws Exception {
        ShipComponent cabin1 = new CabinComponent();
        ShipComponent cabin2 = new CabinComponent();

        shipBoard.setComponent(2, 2, cabin1);
        shipBoard.setComponent(2, 3, cabin2);

        assertTrue(shipBoard.isLinked(2, 2));
        assertTrue(shipBoard.isLinked(2, 3));
    }

    @Test
    void testIsValidCoordinates() {
        assertTrue(shipBoard.isValidCoordinates(2, 2));
        assertFalse(shipBoard.isValidCoordinates(-1, -1));
    }

    @Test
    void testIsUsableCoordinates() throws Exception {
        ShipComponent engine = new EngineComponent();
        shipBoard.setComponent(3, 3, engine);
        assertFalse(shipBoard.isUsableCoordinates(3, 3));
        assertTrue(shipBoard.isUsableCoordinates(4, 4));
    }
}