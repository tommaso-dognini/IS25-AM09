package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import java.util.ArrayList;
import java.util.List;

public abstract class AdvancedEnemiesCard extends Card {
    public int numCosmicCredits;
    public boolean defeatedOrAllAttacked;
    public List<Player> defeatedPlayers;
    public int firePower;

    public AdvancedEnemiesCard(String name, int dayToUse, boolean usableOnce, Game game,
                               int numCosmicCredits, int firePower) {
        super(name, dayToUse, usableOnce, game);
        this.numCosmicCredits = numCosmicCredits;
        this.firePower = firePower;
        this.defeatedOrAllAttacked = false;
        this.defeatedPlayers = new ArrayList<>();
    }
}
