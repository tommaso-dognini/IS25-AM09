package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Cards.CardsObject.*;
import it.polimi.ingsw.is25am09.Game.Game;
import java.util.List;

public class MeteorShowerCard extends Card {
    public List<Meteor> meteorsList;

    public MeteorShowerCard(String name, int dayToUse, boolean usableOnce, Game game,
                            List<Meteor> meteorsList) {
        super(name, dayToUse, usableOnce, game);
        this.meteorsList = meteorsList;
    }
}
