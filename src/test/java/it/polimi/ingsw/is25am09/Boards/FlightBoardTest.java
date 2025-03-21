package it.polimi.ingsw.is25am09.Boards;

import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.PhysicalComponents.Rocket;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.RocketColor;
import it.polimi.ingsw.is25am09.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.ShipComponents.Side;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class FlightBoardTest {
    Game game;
    Player player1;
    Player player2;
    Player player3;
    Player player4;

    @BeforeEach
    void setUp() {
        this.game = new Game();
        {
            try {
                this.player1 = new Player(1,"Tommaso",game, RocketColor.BLUE,game.getFlightBoard());
                this.player2 = new Player(2,"Riccardo",game, RocketColor.RED,game.getFlightBoard());
                this.player3 = new Player(3,"Mattia",game, RocketColor.GREEN,game.getFlightBoard());
                this.player4 = new Player(4,"Filippo",game, RocketColor.YELLOW,game.getFlightBoard());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        try {

            // TESTATI ENTRAMBI E FUNZIONANO ENTRAMBI

//            this.game.getFlightBoard().initRocketPositions(player1.getRocket(), 1);
//            this.game.getFlightBoard().initRocketPositions(player2.getRocket(), 2);
//            this.game.getFlightBoard().initRocketPositions(player3.getRocket(), 3);
//            this.game.getFlightBoard().initRocketPositions(player4.getRocket(), 4);

            this.game.getFlightBoard().initRocketPositions(player1.getRocket());
            this.game.getFlightBoard().initRocketPositions(player2.getRocket());
            this.game.getFlightBoard().initRocketPositions(player3.getRocket());
            this.game.getFlightBoard().initRocketPositions(player4.getRocket());
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    @Test
    void shouldGetRocketPosition(){
        try {
            assertEquals(1, this.game.getFlightBoard().getRocketPosition(player1.getRocket()));
            assertEquals(2, this.game.getFlightBoard().getRocketPosition(player2.getRocket()));
            assertEquals(4, this.game.getFlightBoard().getRocketPosition(player3.getRocket()));
            assertEquals(7, this.game.getFlightBoard().getRocketPosition(player4.getRocket()));
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    @Test
    void shouldGetRocketsPositions(){
        Map<Rocket, Integer> map = new HashMap<>();
        map.put(this.player1.getRocket(), 1);
        map.put(this.player2.getRocket(), 2);
        map.put(this.player3.getRocket(), 4);
        map.put(this.player4.getRocket(), 7);

        assertEquals(map, this.game.getFlightBoard().getRocketsPositions());
    }

    @Test
    void shouldRemoveRocket(){
        Map<Rocket, Integer> map = new HashMap<>();
        map.put(this.player2.getRocket(), 2);
        map.put(this.player3.getRocket(), 4);
        map.put(this.player4.getRocket(), 7);

        this.game.getFlightBoard().removeRocket(player1.getRocket());
        assertEquals(map, this.game.getFlightBoard().getRocketsPositions());
    }

    @Test
    void shouldGetFirstRocket(){
        try {
            assertEquals(player4.getRocket(), this.game.getFlightBoard().getFirstRocket());
        } catch (Exception e) {
            System.out.println(e);
        }

        player1.getRocket().increaseLap(1);

        try {
            assertEquals(player1.getRocket(), this.game.getFlightBoard().getFirstRocket());
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    @Test
    void shouldMoveRocket(){
        this.game.getFlightBoard().moveRocket(player1.getRocket(), 7);
        try {
            assertEquals(11, this.game.getFlightBoard().getRocketPosition(player1.getRocket()));
        } catch (Exception e) {
            System.out.println(e);
        }

        this.game.getFlightBoard().moveRocket(player1.getRocket(), -7);
        try {
            assertEquals(1, this.game.getFlightBoard().getRocketPosition(player1.getRocket()));
        } catch (Exception e) {
            System.out.println(e);
        }

        this.game.getFlightBoard().moveRocket(player1.getRocket(), 23);
        try {
            assertEquals(5, this.game.getFlightBoard().getRocketPosition(player1.getRocket()));
        } catch (Exception e) {
            System.out.println(e);
        }

        this.game.getFlightBoard().moveRocket(player1.getRocket(), -23);
        try {
            assertEquals(1, this.game.getFlightBoard().getRocketPosition(player1.getRocket()));
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    @Test
    void shouldIsDubbed(){
        player2.getRocket().increaseLap(1);

        try {
            assertTrue(this.game.getFlightBoard().isDubbed(player1.getRocket()));
            assertFalse(this.game.getFlightBoard().isDubbed(player2.getRocket()));
            assertFalse(this.game.getFlightBoard().isDubbed(player3.getRocket()));
            assertFalse(this.game.getFlightBoard().isDubbed(player4.getRocket()));
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
