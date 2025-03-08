package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Game.Game;

public class SlaversCard extends AdvancedEnemiesCard {
    public int crewNumberToRemove;

    public SlaversCard(String name, int dayToUse, boolean usableOnce, Game game,
                       int numCosmicCredits, int firePower, int crewNumberToRemove) {
        super(name, dayToUse, usableOnce, game, numCosmicCredits, firePower);
        this.crewNumberToRemove = crewNumberToRemove;
    }
}