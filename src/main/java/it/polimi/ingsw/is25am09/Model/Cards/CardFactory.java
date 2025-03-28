package it.polimi.ingsw.is25am09.Model.Cards;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.*;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import java.util.List;
import java.util.Map;

public class CardFactory {
    public static Card createCard(CardType type, String name, int dayToUse, boolean usableOnce, Game game, int level, Object... params) throws IllegalStateException{
        switch (type) {

            case SLAVERS:
                return new SlaversCard(name, dayToUse, usableOnce, game, level,
                        (int) params[0], (int) params[1], (int) params[2]);

            case WAR_ZONE:
                return new WarZoneCard(name, dayToUse, usableOnce, game, level,
                        (WarZoneLine[]) params[0], (PenaltyLine[]) params[1],
                        (int[]) params[2], (List<Shot>) params[3]);

            case ABANDONED_SHIP:
                return new AbandonedShipCard(name, dayToUse, usableOnce, game, level,
                        (int) params[0], (int) params[1]);

            case EPIDEMY:
                return new EpidemyCard(name, dayToUse, usableOnce, game, level);

            case METEOR_SHOWER:
                return new MeteorShowerCard(name, dayToUse, usableOnce, game, level,
                        (List<Meteor>) params[0]);

            case PIRATES:
                return new PiratesCard(name, dayToUse, usableOnce, game, level,
                        (int) params[0], (int) params[1], (List<Shot>) params[2]);

            case STAR_DUST:
                return new StarDustCard(name, dayToUse, usableOnce, game, level);

            case PLANETS:
                PlanetsCard pc = new PlanetsCard(name, dayToUse, usableOnce, game, level);
                pc.setPlanetsMap((Map<Planet, Player>) params[0]);
                return pc;

            case SMUGGLERS:
                return new SmugglersCard(name, dayToUse, usableOnce, game, level,
                        (int) params[0], (int) params[1], (Map<ResourceType, Integer>) params[2]);

            case OPEN_SPACE:
                return new OpenSpaceCard(name, dayToUse, usableOnce, game, level);

            case ABANDONED_STATION:
                return new AbandonedStationCard(name, dayToUse, usableOnce, game, level,
                        (int) params[0], (Map<ResourceType, Integer>) params[1]);

            default:
                throw new IllegalArgumentException("Tipo di carta non supportato");
        }
    }
}
