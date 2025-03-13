package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.PhysicalComponents.*;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;


public class StarDustCard extends Card {
    public StarDustCard(String name, int dayToUse, boolean usableOnce, Game game) {
        super(name, dayToUse, usableOnce, game);
    }

    @Override
    public Map<Player, Integer> findPlayer(){
        Map<Player, Integer> penaltyMap = new HashMap<>();

        // Get the list of players in the game
        List<Player> players = this.getGame().getPlayers();

        // For each player, calculate the penalty
        for (Player p : players) {
            int penalty = p.getShipBoard().getExposedConnectors();
            penaltyMap.put(p, penalty);
        }
        return penaltyMap;
    }


}