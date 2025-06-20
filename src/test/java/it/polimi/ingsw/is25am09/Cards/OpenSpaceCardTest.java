package it.polimi.ingsw.is25am09.Cards;

import it.polimi.ingsw.is25am09.Model.Cards.Card;
import it.polimi.ingsw.is25am09.Model.Cards.OpenSpaceCard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.ShipComponents.RocketColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class OpenSpaceCardTest {
    Game game;
    Player player;
    ShipBoard shipBoard;
    Card openSpaceCard;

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
        game.setState(game.getStatesMap().get("TURN"));
        game.setInternalState(0);

        // Override per simulare potenza motrice pari a 3
        openSpaceCard = new OpenSpaceCard("OpenSpace", 2, true, game, 1, "");
        game.setCurrentCard(openSpaceCard);
        game.setCurrentPlayer(player);
    }

    @Test
    void shouldApplyEffectCard() {
        int posBefore = 0;
        try {
            posBefore = game.getFlightBoard().getRocketPosition(player.getRocket());
        } catch(Exception e) {
            System.out.println(e);
        }

        openSpaceCard.increaseFireOrEngine(3);

        try {
            openSpaceCard.applyEffectCard();
        } catch(Exception e) {
            System.out.println(e);
        }
        int posAfter = 0;
        try {
            posAfter = game.getFlightBoard().getRocketPosition(player.getRocket());
        } catch(Exception e) {
            System.out.println(e);
        }
        System.out.println("Posizione iniziale: " + posBefore + ", posizione finale: " + posAfter);
        assertEquals(posBefore + 3, posAfter);
        assertEquals(0, game.getInternalState());
    }
}
