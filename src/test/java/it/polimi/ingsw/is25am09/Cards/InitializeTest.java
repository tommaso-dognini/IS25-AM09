package it.polimi.ingsw.is25am09.Cards;

import it.polimi.ingsw.is25am09.Model.Cards.Card;
import it.polimi.ingsw.is25am09.Model.Cards.CardLoader;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class InitializeTest {

    @Test
    public void shouldInitializeCards() {
        Game game = new Game(null, null, 2);
        String path = "src/data.json";
        List<Card> allCards;

        try {
            allCards = CardLoader.loadCards(path, game);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        assertEquals(40, allCards.size());

        Map<String, Object> parameters;

        String type;

        String details;

        for (Card card : allCards) {
            parameters = card.getCardSpecificParameters();
            type = card.getCardType();
            details = card.getTypeSpecificDetails();

            assertNotNull(parameters);
            assertNotNull(type);
            assertNotNull(details);
        }
    }
}
