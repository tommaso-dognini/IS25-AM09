package it.polimi.ingsw.is25am09.Cards;

import it.polimi.ingsw.is25am09.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.RocketColor;
import it.polimi.ingsw.is25am09.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.ShipComponents.Side;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DeckTest {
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
    void shouldAll(){

        // Ne crea 28 ed è giusto, perché in totale sono 40 e 12 sono le carte che devono essere separate e usate.
        // Le restanti sono 28

        for (Card card : game.getDeck().cards) {
            System.out.println(card);
        }
        System.out.println("\n\n" + game.getDeck().cards.size() + "\n\n");

        game.getDeck().shuffle();
        for (Card card : game.getDeck().cards) {
            System.out.println(card);
        }

        Card first = game.getDeck().cards.getFirst();

        try {
            game.getDeck().getFirstCard();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        List<Player> orderedPlayers = new ArrayList<>();
        orderedPlayers.add(player4);
        orderedPlayers.add(player3);
        orderedPlayers.add(player2);
        orderedPlayers.add(player1);

        assertEquals(first, game.getCurrentCard());
        assertEquals(orderedPlayers, game.getPlayerRankingBeforeDrawing());

        orderedPlayers.clear();
        player1.getRocket().increaseLap(1);
        orderedPlayers.add(player1);
        orderedPlayers.add(player4);
        orderedPlayers.add(player3);
        orderedPlayers.add(player2);

        try {
            game.getDeck().getFirstCard();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        assertEquals(orderedPlayers, game.getPlayerRankingBeforeDrawing());
    }
}
