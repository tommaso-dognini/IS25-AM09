package it.polimi.ingsw.is25am09.Cards;

import it.polimi.ingsw.is25am09.Model.Cards.StarDustCard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.ShipComponents.RocketColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

public class StarDustCardTest {
    Game game;
    Player player1;
    Player player2;
    ShipBoard board;
    StarDustCard sdCard;

    @BeforeEach
    void setUp() {
        game = new Game("", null, 2);
        try {
            player1 = new Player("Tommaso", game, RocketColor.BLUE, game.getFlightBoard());
            player2 = new Player("Riccardo", game, RocketColor.RED, game.getFlightBoard());
        } catch(Exception e) {
            System.out.println(e);
        }
        try {
            game.getFlightBoard().initRocketPositions(player1.getRocket());
            game.getFlightBoard().initRocketPositions(player2.getRocket());
        } catch(Exception e) {
            System.out.println(e);
        }
        board = player1.getShipBoard();
        // Assicura che i giocatori siano nella lista del gioco
        List<Player> players = game.getPlayers();
        if (!players.contains(player1)) players.add(player1);
        if (!players.contains(player2)) players.add(player2);
        game.setState(game.getStatesMap().get("TURN"));
        game.setInternalState(0);
    }

    // TESTATO ANCHE CON LAP IN PIù E L'ORDINE DEI GIOCATORI E' CORRETTO
    @Test
    void shouldApplyEffectCardWithNormalPenalties() throws Exception {
        // Impostiamo la carta; findPlayer() imposta di default la penalità a 5 per ogni giocatore
        sdCard = new StarDustCard("StarDust", 2, true, game, 1, "");
        game.setCurrentCard(sdCard);

        // imposto le posizioni iniziali
        //8
        game.getFlightBoard().moveRocket(player1.getRocket(), 6);

        //6
        game.getFlightBoard().moveRocket(player2.getRocket(), 4);

        sdCard.applyEffectCard();

//        int posP2 = game.getFlightBoard().getRocketPosition(player2.getRocket());
//        int posP1 = game.getFlightBoard().getRocketPosition(player1.getRocket());
//
//        assertEquals(1, posP2);
//        assertEquals(3, posP1);
        assertEquals(0, game.getInternalState());
    }
}
