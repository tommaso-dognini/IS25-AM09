package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Planet;
import it.polimi.ingsw.is25am09.Player.Player;
import java.util.HashMap;
import java.util.Map;

public class PlanetsCard extends Card {
    public Map<Planet, Player> planetsMap;

    public PlanetsCard(String name, int dayToUse, boolean usableOnce, Game game) {
        super(name, dayToUse, usableOnce, game);
        this.planetsMap = new HashMap<>();
    }
    public void setPlanetsMap(Map<Planet, Player> map) {
        this.planetsMap = map;
    }
}