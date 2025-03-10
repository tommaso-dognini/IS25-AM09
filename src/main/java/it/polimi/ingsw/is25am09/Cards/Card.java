package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.Boards.*;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import java.util.ArrayList;
import java.util.List;

public abstract class Card {
    public final String name;
    public final int dayToUse;
    public final boolean usableOnce;
    public boolean used;
    public List<Player> usedBy;
    public final Game game;

    public Card(String name, int dayToUse, boolean usableOnce, Game game) {
        this.name = name;
        this.dayToUse = dayToUse;
        this.usableOnce = usableOnce;
        this.game = game;
        this.used = false;
        this.usedBy = new ArrayList<>();
    }

    public void applyPenalty(Player player) {

    }

    public int applyAlienBonus(Player player, InhabitantsType alien) {
        ShipBoard board = player.getShipBoard();

        // Get all the coordinates of the cabins
        List<int[]> cabinCoords = board.getAllCoordinates(ShipComponentType.CABIN);

        boolean bonusFire = false;
        boolean bonusEngine = false;

        // Check if there are any aliens in the cabins
        for (int[] coord : cabinCoords) {
            ShipComponent cabin = board.getComponent(coord[0], coord[1]);
            List<InhabitantsType> inhabitants = cabin.getInhabitants();
            if (!inhabitants.isEmpty()) {
                // Check if there are any purple or brown aliens
                for (InhabitantsType inhabitant : inhabitants) {
                    if (inhabitant == InhabitantsType.PURPLE_ALIEN) {
                        bonusFire = true;
                    }
                    if (inhabitant == InhabitantsType.BROWN_ALIEN) {
                        bonusEngine = true;
                    }
                }
            }
        }

        if (alien == InhabitantsType.PURPLE_ALIEN) {
            if (bonusFire) {
                return 2;
            }
        }

        if (alien == InhabitantsType.BROWN_ALIEN) {
            if (bonusEngine) {
                return 2;
            }
        }
        return 0;
    }
}