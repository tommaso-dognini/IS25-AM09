package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.CardsObject.WarZoneLine;
import it.polimi.ingsw.is25am09.Cards.CardsObject.PenaltyLine;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Meteor;
import it.polimi.ingsw.is25am09.Game.Game;
import java.util.List;

public class WarZoneCard extends Card {
    public WarZoneLine[] warZoneLines;
    public PenaltyLine[] penaltyLines;
    public int[] penaltyValues;
    public List<Meteor> meteorsList;

    public WarZoneCard(String name, int dayToUse, boolean usableOnce, Game game,
                       WarZoneLine[] warZoneLines, PenaltyLine[] penaltyLines,
                       int[] penaltyValues, List<Meteor> meteorsList) {
        super(name, dayToUse, usableOnce, game);
        this.warZoneLines = warZoneLines;
        this.penaltyLines = penaltyLines;
        this.penaltyValues = penaltyValues;
        this.meteorsList = meteorsList;
    }
}
