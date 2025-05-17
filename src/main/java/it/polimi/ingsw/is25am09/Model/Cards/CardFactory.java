package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.*;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import java.util.List;
import java.util.Map;

/**
 * A factory class for creating different types of game cards.
 *
 * <p>This class provides a static method to generate card instances based on the provided
 * {@code CardType} and associated parameters. The {@code params} array must contain the necessary
 * data for each specific card type in the defined order.
 * </p>
 */
public class CardFactory {
    /**
     * Creates a card instance based on the specified type and parameters.
     *
     * <p>Parameter expectations per card type:</p>
     * <ul>
     *   <li><code>SLAVERS</code>: <code>(int) params[0]</code>, <code>(int) params[1]</code>, <code>(int) params[2]</code></li>
     *   <li><code>WAR_ZONE</code>: <code>(WarZoneLine[]) params[0]</code>, <code>(PenaltyLine[]) params[1]</code>,
     *       <code>(int[]) params[2]</code>, <code>(List&lt;Shot&gt;) params[3]</code></li>
     *   <li><code>ABANDONED_SHIP</code>: <code>(int) params[0]</code>, <code>(int) params[1]</code></li>
     *   <li><code>EPIDEMY</code>: No additional parameters</li>
     *   <li><code>METEOR_SHOWER</code>: <code>(List&lt;Meteor&gt;) params[0]</code></li>
     *   <li><code>PIRATES</code>: <code>(int) params[0]</code>, <code>(int) params[1]</code>, <code>(List&lt;Shot&gt;) params[2]</code></li>
     *   <li><code>STAR_DUST</code>: No additional parameters</li>
     *   <li><code>PLANETS</code>: <code>(Map&lt;Planet, Player&gt;) params[0]</code></li>
     *   <li><code>SMUGGLERS</code>: <code>(int) params[0]</code>, <code>(int) params[1]</code>, <code>(Map&lt;ResourceType, Integer&gt;) params[2]</code></li>
     *   <li><code>OPEN_SPACE</code>: No additional parameters</li>
     *   <li><code>ABANDONED_STATION</code>: <code>(int) params[0]</code>, <code>(Map&lt;ResourceType, Integer&gt;) params[1]</code></li>
     * </ul>
     *
     * @param type the type of the card to create
     * @param name the name of the card
     * @param dayToUse the day on which the card can be used
     * @param usableOnce {@code true} if the card is usable only once; {@code false} otherwise
     * @param game the game instance associated with the card
     * @param level the level of the card
     * @param params additional parameters required by specific card types
     * @return the created card instance
     * @throws IllegalStateException if the card type is not supported
     */
    public static Card createCard(CardType type, String name, int dayToUse, boolean usableOnce, Game game, int level, String path, Object... params) throws IllegalStateException {
        switch (type) {
            case SLAVERS:
                return new SlaversCard(name, dayToUse, usableOnce, game, level, path,
                        (int) params[0], (int) params[1], (int) params[2]);
            case WAR_ZONE:
                return new WarZoneCard(name, dayToUse, usableOnce, game, level, path,
                        (WarZoneLine[]) params[0], (PenaltyLine[]) params[1],
                        (int[]) params[2], (List<Shot>) params[3]);
            case ABANDONED_SHIP:
                return new AbandonedShipCard(name, dayToUse, usableOnce, game, level, path,
                        (int) params[0], (int) params[1]);
            case EPIDEMY:
                return new EpidemyCard(name, dayToUse, usableOnce, game, level, path);
            case METEOR_SHOWER:
                return new MeteorShowerCard(name, dayToUse, usableOnce, game, level, path,
                        (List<Meteor>) params[0]);
            case PIRATES:
                return new PiratesCard(name, dayToUse, usableOnce, game, level, path,
                        (int) params[0], (int) params[1], (List<Shot>) params[2]);
            case STAR_DUST:
                return new StarDustCard(name, dayToUse, usableOnce, game, level, path);
            case PLANETS:
                PlanetsCard pc = new PlanetsCard(name, dayToUse, usableOnce, game, level, path);
                pc.setPlanetsMap((Map<Planet, Player>) params[0]);
                return pc;
            case SMUGGLERS:
                return new SmugglersCard(name, dayToUse, usableOnce, game, level, path,
                        (int) params[0], (int) params[1], (Map<ResourceType, Integer>) params[2]);
            case OPEN_SPACE:
                return new OpenSpaceCard(name, dayToUse, usableOnce, game, level, path);
            case ABANDONED_STATION:
                return new AbandonedStationCard(name, dayToUse, usableOnce, game, level, path,
                        (int) params[0], (Map<ResourceType, Integer>) params[1]);
            default:
                throw new IllegalArgumentException("Tipo di carta non supportato");
        }
    }
}