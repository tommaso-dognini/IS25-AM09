/**
 * CardLoader is a utility class for loading cards from a JSON file.
 * It parses the JSON file to create the corresponding card objects for the game.
 *
 * Supported card types include SLAVERS, WAR_ZONE, ABANDONED_SHIP, EPIDEMY, METEOR_SHOWER,
 * PIRATES, STAR_DUST, PLANETS, SMUGGLERS, OPEN_SPACE and ABANDONED_STATION.
 */
package it.polimi.ingsw.is25am09.Model.Cards;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.*;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.Side;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * Utility class for loading card definitions from a JSON file.
 * <p>
 * Parses the JSON file and creates the corresponding card objects for the game.
 * Supports all card types used in the game.
 */
public class CardLoader {
    /**
     * Loads cards from the specified JSON file.
     *
     * @param filePath the path to the JSON file containing card definitions
     * @param game the current Game instance
     * @return a List of Card objects created from the JSON file
     * @throws IOException if an error occurs while reading the file
     * @throws IllegalArgumentException if the JSON file does not contain the 'cards' section
     */
    public static List<Card> loadCards(String filePath, Game game) throws IOException {
        List<Card> cards = new ArrayList<>();

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(new File(filePath));
        JsonNode cardsNode = root.get("cards");

        // In the JSON file, the "cards" field is an array of objects.
        if (cardsNode.isArray()) {
            cardsNode = cardsNode.get(0);
        }

        if (cardsNode == null) {
            throw new IllegalArgumentException("Il file JSON non contiene la sezione 'cards'");
        }

        // SLAVERS
        if (cardsNode.has("slavers")) {
            for (JsonNode node : cardsNode.get("slavers")) {
                String name = node.get("name").asText();
                int dayToUse = node.get("dayToUse").asInt();
                boolean usableOnce = node.get("usableOnce").asBoolean();
                int level = node.get("level").asInt();
                int numCosmicCredits = node.get("numCosmicCredits").asInt();
                int firePower = node.get("firePower").asInt();
                String path = node.get("img").asText();
                int crewNumberToRemove = node.get("crewNumberToRemove").asInt();
                Card card = CardFactory.createCard(
                        CardType.SLAVERS,
                        name,
                        dayToUse,
                        usableOnce,
                        game,
                        level,
                        path,
                        numCosmicCredits, firePower, crewNumberToRemove);
                cards.add(card);
            }
        }

        // WAR_ZONE
        if (cardsNode.has("warZone")) {
            for (JsonNode node : cardsNode.get("warZone")) {
                String name = node.get("name").asText();
                int dayToUse = node.get("dayToUse").asInt();
                boolean usableOnce = node.get("usableOnce").asBoolean();
                int level = node.get("level").asInt();
                String path = node.get("img").asText();
                List<WarZoneLine> warZoneLineList = new ArrayList<>();
                for (JsonNode el : node.get("warZoneLines")) {
                    warZoneLineList.add(WarZoneLine.valueOf(el.asText()));
                }
                WarZoneLine[] warZoneLines = warZoneLineList.toArray(new WarZoneLine[0]);

                List<PenaltyLine> penaltyLineList = new ArrayList<>();
                for (JsonNode el : node.get("penaltyLines")) {
                    penaltyLineList.add(PenaltyLine.valueOf(el.asText()));
                }
                PenaltyLine[] penaltyLines = penaltyLineList.toArray(new PenaltyLine[0]);

                List<Integer> penaltyValueList = new ArrayList<>();
                for (JsonNode el : node.get("penaltyValues")) {
                    penaltyValueList.add(el.asInt());
                }
                int[] penaltyValues = penaltyValueList.stream().mapToInt(i -> i).toArray();

                List<Meteor> meteorsList = new ArrayList<>();
                for (JsonNode mNode : node.get("meteorsList")) {
                    int size = mNode.get("size").asInt();
                    Side side = Side.valueOf(mNode.get("side").asText());
                    meteorsList.add(new Meteor(size, side));
                }

                Card card = CardFactory.createCard(
                        CardType.WAR_ZONE,
                        name,
                        dayToUse,
                        usableOnce,
                        game,
                        level,
                        path,
                        warZoneLines, penaltyLines, penaltyValues, meteorsList);
                cards.add(card);
            }
        }

        // ABANDONED_SHIP
        if (cardsNode.has("abandonedShip")) {
            for (JsonNode node : cardsNode.get("abandonedShip")) {
                String name = node.get("name").asText();
                int dayToUse = node.get("dayToUse").asInt();
                boolean usableOnce = node.get("usableOnce").asBoolean();
                int level = node.get("level").asInt();
                int priceInCrew = node.get("priceInCrew").asInt();
                String path = node.get("img").asText();
                int numCosmicCredits = node.get("numCosmicCredits").asInt();
                Card card = CardFactory.createCard(
                        CardType.ABANDONED_SHIP,
                        name,
                        dayToUse,
                        usableOnce,
                        game,
                        level,
                        path,
                        priceInCrew, numCosmicCredits);
                cards.add(card);
            }
        }

        // EPIDEMY
        if (cardsNode.has("epidemy")) {
            for (JsonNode node : cardsNode.get("epidemy")) {
                String name = node.get("name").asText();
                int dayToUse = node.get("dayToUse").asInt();
                boolean usableOnce = node.get("usableOnce").asBoolean();
                int level = node.get("level").asInt();
                String path = node.get("img").asText();
                Card card = CardFactory.createCard(
                        CardType.EPIDEMY,
                        name,
                        dayToUse,
                        usableOnce,
                        game,
                        level,
                        path);
                cards.add(card);
            }
        }

        // METEOR_SHOWER
        if (cardsNode.has("meteorShower")) {
            for (JsonNode node : cardsNode.get("meteorShower")) {
                String name = node.get("name").asText();
                int dayToUse = node.get("dayToUse").asInt();
                boolean usableOnce = node.get("usableOnce").asBoolean();
                int level = node.get("level").asInt();
                String path = node.get("img").asText();
                List<Meteor> meteorsList = new ArrayList<>();
                for (JsonNode mNode : node.get("meteorsList")) {
                    int size = mNode.get("size").asInt();
                    Side side = Side.valueOf(mNode.get("side").asText());
                    meteorsList.add(new Meteor(size, side));
                }
                Card card = CardFactory.createCard(
                        CardType.METEOR_SHOWER,
                        name,
                        dayToUse,
                        usableOnce,
                        game,
                        level,
                        path,
                        meteorsList);
                cards.add(card);
            }
        }

        // PIRATES
        if (cardsNode.has("pirates")) {
            for (JsonNode node : cardsNode.get("pirates")) {
                String name = node.get("name").asText();
                int dayToUse = node.get("dayToUse").asInt();
                boolean usableOnce = node.get("usableOnce").asBoolean();
                int level = node.get("level").asInt();
                int numCosmicCredits = node.get("numCosmicCredits").asInt();
                int firePower = node.get("firePower").asInt();
                String path = node.get("img").asText();
                List<Shot> shotsList = new ArrayList<>();
                for (JsonNode sNode : node.get("shotsList")) {
                    int size = sNode.get("size").asInt();
                    Side side = Side.valueOf(sNode.get("side").asText());
                    shotsList.add(new Shot(size, side));
                }
                Card card = CardFactory.createCard(
                        CardType.PIRATES,
                        name,
                        dayToUse,
                        usableOnce,
                        game,
                        level,
                        path,
                        numCosmicCredits, firePower, shotsList);
                cards.add(card);
            }
        }

        // STAR_DUST
        if (cardsNode.has("starDust")) {
            for (JsonNode node : cardsNode.get("starDust")) {
                String name = node.get("name").asText();
                int dayToUse = node.get("dayToUse").asInt();
                boolean usableOnce = node.get("usableOnce").asBoolean();
                int level = node.get("level").asInt();
                String path = node.get("img").asText();
                Card card = CardFactory.createCard(
                        CardType.STAR_DUST,
                        name,
                        dayToUse,
                        usableOnce,
                        game,
                        level,
                        path);
                cards.add(card);
            }
        }

        // PLANETS
        if (cardsNode.has("planets")) {
            for (JsonNode node : cardsNode.get("planets")) {
                String name = node.get("name").asText();
                int dayToUse = node.get("dayToUse").asInt();
                boolean usableOnce = node.get("usableOnce").asBoolean();
                int level = node.get("level").asInt();
                String path = node.get("img").asText();
                Map<Planet, Player> planetsMap = new HashMap<>();
                for (JsonNode mappingNode : node.get("planetsMap")) {
                    JsonNode planetNode = mappingNode.get("planet");
                    JsonNode resourcesNode = planetNode.get("resources");
                    Map<ResourceType, Integer> resources = new HashMap<>();
                    Iterator<String> fieldNames = resourcesNode.fieldNames();
                    while (fieldNames.hasNext()) {
                        String field = fieldNames.next();
                        int value = resourcesNode.get(field).asInt();
                        resources.put(ResourceType.valueOf(field), value);
                    }
                    Planet planet = new Planet(resources);
                    // Initially, player is null
                    planetsMap.put(planet, null);
                }
                Card card = CardFactory.createCard(
                        CardType.PLANETS,
                        name,
                        dayToUse,
                        usableOnce,
                        game,
                        level,
                        path,
                        planetsMap);
                cards.add(card);
            }
        }

        // SMUGGLERS
        if (cardsNode.has("smugglers")) {
            for (JsonNode node : cardsNode.get("smugglers")) {
                String name = node.get("name").asText();
                int dayToUse = node.get("dayToUse").asInt();
                boolean usableOnce = node.get("usableOnce").asBoolean();
                int level = node.get("level").asInt();
                int penaltyPoints = node.get("penaltyPoints").asInt();
                int firePower = node.get("firePower").asInt();
                String path = node.get("img").asText();
                JsonNode rewardNode = node.get("reward");
                Map<ResourceType, Integer> reward = new HashMap<>();
                Iterator<String> fields = rewardNode.fieldNames();
                while (fields.hasNext()) {
                    String field = fields.next();
                    int val = rewardNode.get(field).asInt();
                    reward.put(ResourceType.valueOf(field), val);
                }

                Card card = CardFactory.createCard(
                        CardType.SMUGGLERS,
                        name,
                        dayToUse,
                        usableOnce,
                        game,
                        level,
                        path,
                        penaltyPoints, firePower, reward);
                cards.add(card);
            }
        }

        // OPEN_SPACE
        if (cardsNode.has("openSpace")) {
            for (JsonNode node : cardsNode.get("openSpace")) {
                String name = node.get("name").asText();
                int dayToUse = node.get("dayToUse").asInt();
                boolean usableOnce = node.get("usableOnce").asBoolean();
                int level = node.get("level").asInt();
                String path = node.get("img").asText();
                Card card = CardFactory.createCard(
                        CardType.OPEN_SPACE,
                        name,
                        dayToUse,
                        usableOnce,
                        game,
                        level,
                        path);
                cards.add(card);
            }
        }
        // ABANDONED_STATION
        if (cardsNode.has("abandonedStation")) {
            for (JsonNode node : cardsNode.get("abandonedStation")) {
                String name = node.get("name").asText();
                int dayToUse = node.get("dayToUse").asInt();
                boolean usableOnce = node.get("usableOnce").asBoolean();
                int level = node.get("level").asInt();
                String path = node.get("img").asText();
                int crewNumberNeeded = node.get("crewNumberNeeded").asInt();
                JsonNode resourcesNode = node.get("resources");
                Map<ResourceType, Integer> resources = new HashMap<>();
                Iterator<String> fields = resourcesNode.fieldNames();
                while (fields.hasNext()) {
                    String field = fields.next();
                    int val = resourcesNode.get(field).asInt();
                    resources.put(ResourceType.valueOf(field), val);
                }
                Card card = CardFactory.createCard(
                        CardType.ABANDONED_STATION,
                        name,
                        dayToUse,
                        usableOnce,
                        game,
                        level,
                        path,
                        crewNumberNeeded, resources);
                cards.add(card);
            }
        }

        return cards;
    }
}