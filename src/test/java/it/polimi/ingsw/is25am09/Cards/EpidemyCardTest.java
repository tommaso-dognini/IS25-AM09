package it.polimi.ingsw.is25am09.Cards;

import it.polimi.ingsw.is25am09.Model.Cards.Card;
import it.polimi.ingsw.is25am09.Model.Cards.EpidemyCard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.ShipComponents.CabinComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.Side;
import it.polimi.ingsw.is25am09.Model.ShipComponents.RocketColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class EpidemyCardTest {
    Game game;
    Player player;
    ShipBoard shipBoard;
    Card epidemyCard;
    Map<Side, Integer> connectorsMap;
    ShipComponent cabin1;
    ShipComponent cabin2;
    ShipComponent cabin3;

    @BeforeEach
    void setUp() {
        game = new Game("", null, 2);
        try {
            player = new Player("TestPlayer", game, RocketColor.BLUE, game.getFlightBoard());
        } catch(Exception e) {
            System.out.println(e);
        }
        try {
            game.getFlightBoard().initRocketPositions(player.getRocket());
        } catch(Exception e) {
            System.out.println(e);
        }
        shipBoard = player.getShipBoard();

        connectorsMap = new HashMap<>();
        connectorsMap.put(Side.NORTH, 1);
        connectorsMap.put(Side.SOUTH, 1);
        connectorsMap.put(Side.EAST, 1);
        connectorsMap.put(Side.WEST, 1);

        cabin1 = new CabinComponent(connectorsMap, "", false, new ArrayList<>());
        cabin2 = new CabinComponent(connectorsMap, "", false,new ArrayList<>());
        cabin3 = new CabinComponent(connectorsMap, "", false,new ArrayList<>());

        try {
            if(shipBoard.isUsableCoordinates(6, 5)) {
                shipBoard.placeComponent(cabin1, 6, 5);
                assertEquals(cabin1, shipBoard.getComponent(6, 5));
            }
            if(shipBoard.isUsableCoordinates(6, 6)) {
                shipBoard.placeComponent(cabin2, 6, 6);
                assertEquals(cabin2, shipBoard.getComponent(6, 6));
            }
            if(shipBoard.isUsableCoordinates(10, 10)) {
                shipBoard.placeComponent(cabin3, 10, 10);
                assertEquals(cabin3, shipBoard.getComponent(10, 10));
            }
        } catch(Exception e) {
            System.out.println(e);
        }

        try {
            cabin1.addAnAstroDude(InhabitantsType.NORMAL);
            cabin2.addAnAstroDude(InhabitantsType.NORMAL);
            cabin3.addAnAstroDude(InhabitantsType.NORMAL);
        } catch(Exception e) {
            System.out.println(e);
        }

        epidemyCard = new EpidemyCard("Epidemy", 2, true,  game, 1, "");
        game.setCurrentCard(epidemyCard);
        game.setCurrentPlayer(player);
    }

    @Test
    void shouldAll() {
        try {
            epidemyCard.applyEffectCard();
        } catch(Exception e) {
            System.out.println(e);
        }
        assertTrue(cabin1.getInhabitants().isEmpty());
        assertTrue(cabin2.getInhabitants().isEmpty());
        assertEquals(1, cabin3.getInhabitants().size());
        assertEquals(0, game.getInternalState());
    }
}
