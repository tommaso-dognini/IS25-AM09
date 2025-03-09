package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Cards.Card;

public class AbandonedShipCard extends Card {
    public int priceInCrew;
    public int numCosmicCredits;

    public AbandonedShipCard(String name, int dayToUse, boolean usableOnce, Game game,
                             int priceInCrew, int numCosmicCredits) {
        super(name, dayToUse, usableOnce, game);
        this.priceInCrew = priceInCrew;
        this.numCosmicCredits = numCosmicCredits;
    }

    public int getPriceInCrew() {
        return priceInCrew;
    }

    public int getNumCosmicCredits() {
        return numCosmicCredits;
    }

    public void acceptPaymentAndReward(Player player) {
        player.payCrew(priceInCrew);
        player.addCosmicCredits(numCosmicCredits);
    }

    public void decline(Player player) {
        player.addCosmicCredits(numCosmicCredits);
    }

}
