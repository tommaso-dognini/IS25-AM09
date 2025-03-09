package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.AdvancedEnemiesCard;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.Player.Player;

import java.util.List;

public class PiratesCard extends AdvancedEnemiesCard {
    public List<Shot> shotsList;

    public PiratesCard(String name, int dayToUse, boolean usableOnce, Game game,
                       int numCosmicCredits, int firePower, List<Shot> shotsList) {
        super(name, dayToUse, usableOnce, game, numCosmicCredits, firePower);
        this.shotsList = shotsList;
    }

    public void defeat(List<Player> players){

        return;
    }


}