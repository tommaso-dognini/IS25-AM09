package it.polimi.ingsw.is25am09.Cards;

import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Meteor;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.Cards.MeteorShowerCard;
import it.polimi.ingsw.is25am09.Game.*;
import it.polimi.ingsw.is25am09.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.RocketColor;
import static org.junit.jupiter.api.Assertions.*;

import it.polimi.ingsw.is25am09.ShipComponents.Side;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

class MeteorShowerCardTest {

     Game game;
     Player player;
     Dice dice;
     MeteorShowerCard meteorShower;
     String path;
     Meteor met1;
     Meteor met2;
     Meteor met3;
     List<Meteor> meteors;



    @BeforeEach
    void setUp() {
        this.path = "src/data.json";
        this.game = new Game();
        {
            try {
                this.player = new Player(0, "Filippo", game, RocketColor.BLUE, game.getFlightBoard());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        this.dice = new Dice("nome", "descrizione", 6);
        this.met1 = new Meteor(0, Side.NORTH);
        this.met2 = new Meteor(1, Side.SOUTH);
        this.met3 = new Meteor(0, Side.EAST);
        this.meteors = List.of(met1, met2, met3);
        this.meteorShower = new MeteorShowerCard("MeteorShower", 3, false, game, 2, meteors);
        game.setCurrentPlayer(player);
        Map<String, State> gameMap = game.getStatesMap();
        gameMap.put("WAITING", new WaitingState(game));
        gameMap.put("ASSEMBLING", new AssemblingState(game));
        gameMap.put("SHIP_CHECKING", new ShipCheckingState(game));
        gameMap.put("INHABITANTS_PLACING", new InhabitantsPlacingState(game));
        gameMap.put("DRAWING", new DrawingState(game));
        gameMap.put("ACTIVATE", new ActivateState(game));
        gameMap.put("TURN", new TurnState(game));
        gameMap.put("CHECK_TURN", new CheckTurnState(game));
        gameMap.put("REWARD", new RewardState(game));

        game.setState(game.getStatesMap().get("TURN"));
        game.setInternalState(0);
        game.setCurrentCard(meteorShower);

    }

    @Test
    void testRollMeteorDice_Success() throws Exception {

        // Azione
        meteorShower.rollMeteorDice(player, dice);

        // Asserzioni
        assertEquals(1, meteorShower.getNumDicesRolled(), "Il numero di lanci dei dadi non è corretto");
        assertEquals(1, meteorShower.getShotIndex(), "L'indice del colpo non è stato aggiornato correttamente");
    }

    /*
    @Test
    void testRollMeteorDice_InvalidPlayer() {
        Player anotherPlayer = new Player("AnotherPlayer");
        Exception exception = assertThrows(Exception.class, () -> {
            meteorShower.rollMeteorDice(anotherPlayer, dice);
        });
        assertEquals("Il giocatore selezionato non può eseguire l'azione richiesta", exception.getMessage());
    }

    @Test
    void testRollMeteorDice_InvalidGameState() {
        game.setInternalState(1);
        Exception exception = assertThrows(Exception.class, () -> {
            meteorShower.rollMeteorDice(player, dice);
        });
        assertEquals("Invalid action", exception.getMessage());
    }

    @Test
    void testRollMeteorDice_ExceedDiceRolls() {
        meteorShower.setShotsList(List.of(new Shot(Side.NORTH, 1)));
        meteorShower.setNumDicesRolled(2);
        Exception exception = assertThrows(Exception.class, () -> {
            meteorShower.rollMeteorDice(player, dice);
        });
        assertEquals("Hai già lanciato tutti i dadi", exception.getMessage());
    }

    @Test
    void testRollMeteorDice_InvalidShotIndex() {
        meteorShower.setShotsList(List.of(new Shot(Side.NORTH, 1)));
        meteorShower.setShotIndex(-1);
        Exception exception = assertThrows(Exception.class, () -> {
            meteorShower.rollMeteorDice(player, dice);
        });
        assertEquals("Indice del colpo non valido", exception.getMessage());
    }

     */
}