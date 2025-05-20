package it.polimi.ingsw.is25am09.Boards;

import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
class ShipBoardTest {
    Game game;
    Player player;
    ShipComponent shipComponent;
    ShipBoard shipBoard;
    Map<Side, Integer> connectorsMap;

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
        this.connectorsMap.put(Side.SOUTH, 3);
        this.connectorsMap.put(Side.EAST, 3);
        this.shipComponent = new ShipComponent(connectorsMap);
    }

    @Test
    void placeComponentTest (){
        try {
            shipBoard.placeComponent(shipComponent, 7,7);
            assertEquals(shipComponent, shipBoard.getComponent(7,7));
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    @Test
    void getNumberOfSlushComponentsTest (){
        assertEquals(0, shipBoard.getNumberOfSlushComponents());
    }

}