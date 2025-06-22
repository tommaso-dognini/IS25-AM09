package it.polimi.ingsw.is25am09.Cards;

import it.polimi.ingsw.is25am09.Model.Cards.Card;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.RocketColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DeckTest {
    Game game;
    Player player1;
    Player player2;
    Player player3;
    Player player4;

    @BeforeEach
    void setUp() {
        this.game = new Game("", null, 2);
        {
            try {
                this.player1 = new Player("Tommaso",game, RocketColor.BLUE,game.getFlightBoard());
                this.player2 = new Player("Riccardo",game, RocketColor.RED,game.getFlightBoard());
                this.player3 = new Player("Mattia",game, RocketColor.GREEN,game.getFlightBoard());
                this.player4 = new Player("Filippo",game, RocketColor.YELLOW,game.getFlightBoard());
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
}
