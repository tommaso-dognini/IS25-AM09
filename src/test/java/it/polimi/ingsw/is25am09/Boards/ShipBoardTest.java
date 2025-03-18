package it.polimi.ingsw.is25am09.Boards;

import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.RocketColor;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
class ShipBoardTest {
    Game game = new Game();
    Player player;
    {
        try {
            player = new Player(1,"Tommaso",game, RocketColor.BLUE,game.getFlightBoard());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    ShipBoard shipBoard;
    {
        try {
            shipBoard = BoardsLoader.loadShipBoard("src/data.json",player);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void getNumberOfSlushComponents (){
        assertEquals(0, shipBoard.getNumberOfSlushComponents());
    }

}