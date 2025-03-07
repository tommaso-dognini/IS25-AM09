package it.polimi.ingsw.is25am09;
import java.io.File;
import java.io.IOException;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;


// ------------------------- Game -------------------------



class Game {

}



// ------------------------- Player -------------------------



class Player {

}



// ------------------------- Utility for cards -------------------------



// Cards type for the factory
enum CardType {
    SLAVERS,
    WAR_ZONE,
    ABANDONED_SHIP,
    EPIDEMY,
    METEOR_SHOWER,
    PIRATES,
    STAR_DUST,
    PLANETS,
    SMUGGLERS,
    OPEN_SPACE,
    ABANDONED_STATION
}

// Enum for WarZone
enum WarZoneLine {
    LESSCREWMAN, LESSENGINEPOWER, LESSFIREPOWER
}

// Enum for WarZone
enum PenaltyLine {
    DAYLOSS, CREWLOSS, RESOURCESLOSS, METEOR
}

// Enum for Sides
enum Side {
    NORTH, SOUTH, EAST, WEST
}

// Enum for Resources
enum ResourceType {
    RED, YELLOW, GREEN, BLUE
}

// Meteor class, used in WarZone e MeteorShower
class Meteor {
    public int size;
    public Side side;
    public Meteor(int size, Side side) {
        this.size = size;
        this.side = side;
    }
}

// Shot class, used in PiratesCard
class Shot {
    public int size;
    public Side side;
    public Shot(int size, Side side) {
        this.size = size;
        this.side = side;
    }
}

// Planet class, used in PlanetsCard
class Planet {
    public Map<ResourceType, Integer> resources;
    public Planet(Map<ResourceType, Integer> resources) {
        this.resources = resources;
    }
}



// ------------------------- Cards -------------------------



// Base abstract class for cards
abstract class Card {
    protected String name;
    protected int dayToUse;
    protected boolean usableOnce;
    protected boolean used;
    protected List<Player> usedBy;
    protected Game game;

    public Card(String name, int dayToUse, boolean usableOnce, Game game) {
        this.name = name;
        this.dayToUse = dayToUse;
        this.usableOnce = usableOnce;
        this.game = game;
        this.used = false;
        this.usedBy = new ArrayList<>();
    }
}

// Abstract class AdvancedEnemiesCard (used by Slavers and Pirates)
abstract class AdvancedEnemiesCard extends Card {
    protected int numCosmicCredits;
    protected boolean defeatedOrAllAttacked;
    protected List<Player> defeatedPlayers;
    protected int firePower;

    public AdvancedEnemiesCard(String name, int dayToUse, boolean usableOnce, Game game,
                               int numCosmicCredits, int firePower) {
        super(name, dayToUse, usableOnce, game);
        this.numCosmicCredits = numCosmicCredits;
        this.firePower = firePower;
        this.defeatedOrAllAttacked = false;
        this.defeatedPlayers = new ArrayList<>();
    }
}

// SLAVERS
class SlaversCard extends AdvancedEnemiesCard {
    public int crewNumberToRemove;

    public SlaversCard(String name, int dayToUse, boolean usableOnce, Game game,
                       int numCosmicCredits, int firePower, int crewNumberToRemove) {
        super(name, dayToUse, usableOnce, game, numCosmicCredits, firePower);
        this.crewNumberToRemove = crewNumberToRemove;
    }
}

// WAR_ZONE
class WarZoneCard extends Card {
    public WarZoneLine[] warZoneLines;
    public PenaltyLine[] penaltyLines;
    public int[] penaltyValues;
    public List<Meteor> meteorsList;

    public WarZoneCard(String name, int dayToUse, boolean usableOnce, Game game,
                       WarZoneLine[] warZoneLines, PenaltyLine[] penaltyLines,
                       int[] penaltyValues, List<Meteor> meteorsList) {
        super(name, dayToUse, usableOnce, game);
        this.warZoneLines = warZoneLines;
        this.penaltyLines = penaltyLines;
        this.penaltyValues = penaltyValues;
        this.meteorsList = meteorsList;
    }
}

// ABANDONED_SHIP
class AbandonedShipCard extends Card {
    public int priceInCrew;
    public int numCosmicCredits;

    public AbandonedShipCard(String name, int dayToUse, boolean usableOnce, Game game,
                             int priceInCrew, int numCosmicCredits) {
        super(name, dayToUse, usableOnce, game);
        this.priceInCrew = priceInCrew;
        this.numCosmicCredits = numCosmicCredits;
    }
}

// EPIDEMY
class EpidemyCard extends Card {
    public EpidemyCard(String name, int dayToUse, boolean usableOnce, Game game) {
        super(name, dayToUse, usableOnce, game);
    }
}

// METEOR_SHOWER
class MeteorShowerCard extends Card {
    public List<Meteor> meteorsList;

    public MeteorShowerCard(String name, int dayToUse, boolean usableOnce, Game game,
                            List<Meteor> meteorsList) {
        super(name, dayToUse, usableOnce, game);
        this.meteorsList = meteorsList;
    }
}

// PIRATES
class PiratesCard extends AdvancedEnemiesCard {
    public List<Shot> shotsList;

    public PiratesCard(String name, int dayToUse, boolean usableOnce, Game game,
                       int numCosmicCredits, int firePower, List<Shot> shotsList) {
        super(name, dayToUse, usableOnce, game, numCosmicCredits, firePower);
        this.shotsList = shotsList;
    }
}

// STAR_DUST
class StarDustCard extends Card {
    public StarDustCard(String name, int dayToUse, boolean usableOnce, Game game) {
        super(name, dayToUse, usableOnce, game);
    }
}

// PLANETS
class PlanetsCard extends Card {
    public Map<Planet, Player> planetsMap;

    public PlanetsCard(String name, int dayToUse, boolean usableOnce, Game game) {
        super(name, dayToUse, usableOnce, game);
        this.planetsMap = new HashMap<>();
    }
    public void setPlanetsMap(Map<Planet, Player> map) {
        this.planetsMap = map;
    }
}

// SMUGGLERS
class SmugglersCard extends Card {
    public int penaltyPoints;
    public int firePower;
    public Map<ResourceType, Integer> reward;
    public boolean defeatedOrAllAttacked;

    public SmugglersCard(String name, int dayToUse, boolean usableOnce, Game game,
                         int penaltyPoints, int firePower, Map<ResourceType, Integer> reward) {
        super(name, dayToUse, usableOnce, game);
        this.penaltyPoints = penaltyPoints;
        this.firePower = firePower;
        this.reward = reward;
        this.defeatedOrAllAttacked = false;
    }
}

// OPEN_SPACE
class OpenSpaceCard extends Card {
    public OpenSpaceCard(String name, int dayToUse, boolean usableOnce, Game game) {
        super(name, dayToUse, usableOnce, game);
    }
}

// ABANDONED_STATION
class AbandonedStationCard extends Card {
    public int crewNumberNeeded;
    public Map<ResourceType, Integer> resources;

    public AbandonedStationCard(String name, int dayToUse, boolean usableOnce, Game game,
                                int crewNumberNeeded, Map<ResourceType, Integer> resources) {
        super(name, dayToUse, usableOnce, game);
        this.crewNumberNeeded = crewNumberNeeded;
        this.resources = resources;
    }
}

// Factory for cards' creation

class CardFactory {
    public static Card createCard(CardType type, String name, int dayToUse, boolean usableOnce, Game game, Object... params) {
        switch (type) {

            case SLAVERS:
                return new SlaversCard(name, dayToUse, usableOnce, game,
                        (int) params[0], (int) params[1], (int) params[2]);

            case WAR_ZONE:
                return new WarZoneCard(name, dayToUse, usableOnce, game,
                        (WarZoneLine[]) params[0], (PenaltyLine[]) params[1],
                        (int[]) params[2], (List<Meteor>) params[3]);

            case ABANDONED_SHIP:
                return new AbandonedShipCard(name, dayToUse, usableOnce, game,
                        (int) params[0], (int) params[1]);

            case EPIDEMY:
                return new EpidemyCard(name, dayToUse, usableOnce, game);

            case METEOR_SHOWER:
                return new MeteorShowerCard(name, dayToUse, usableOnce, game,
                        (List<Meteor>) params[0]);

            case PIRATES:
                return new PiratesCard(name, dayToUse, usableOnce, game,
                        (int) params[0], (int) params[1], (List<Shot>) params[2]);

            case STAR_DUST:
                return new StarDustCard(name, dayToUse, usableOnce, game);

            case PLANETS:
                PlanetsCard pc = new PlanetsCard(name, dayToUse, usableOnce, game);
                pc.setPlanetsMap((Map<Planet, Player>) params[0]);
                return pc;

            case SMUGGLERS:
                return new SmugglersCard(name, dayToUse, usableOnce, game,
                        (int) params[0], (int) params[1], (Map<ResourceType, Integer>) params[2]);

            case OPEN_SPACE:
                return new OpenSpaceCard(name, dayToUse, usableOnce, game);

            case ABANDONED_STATION:
                return new AbandonedStationCard(name, dayToUse, usableOnce, game,
                        (int) params[0], (Map<ResourceType, Integer>) params[1]);

            default:
                throw new IllegalArgumentException("Tipo di carta non supportato");
        }
    }
}

// CardLoader for cards creation

class CardLoader {
    public static List<Card> loadCards(String filePath, Game game) throws IOException {
        List<Card> cards = new ArrayList<>();

        ObjectMapper mapper = new ObjectMapper();
        System.out.println("qui");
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
                int numCosmicCredits = node.get("numCosmicCredits").asInt();
                int firePower = node.get("firePower").asInt();
                int crewNumberToRemove = node.get("crewNumberToRemove").asInt();
                Card card = CardFactory.createCard(
                        CardType.SLAVERS,
                        name,
                        dayToUse,
                        usableOnce,
                        game,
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
                int priceInCrew = node.get("priceInCrew").asInt();
                int numCosmicCredits = node.get("numCosmicCredits").asInt();
                Card card = CardFactory.createCard(
                        CardType.ABANDONED_SHIP,
                        name,
                        dayToUse,
                        usableOnce,
                        game,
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
                Card card = CardFactory.createCard(
                        CardType.EPIDEMY,
                        name,
                        dayToUse,
                        usableOnce,
                        game);
                cards.add(card);
            }
        }

        // METEOR_SHOWER
        if (cardsNode.has("meteorShower")) {
            for (JsonNode node : cardsNode.get("meteorShower")) {
                String name = node.get("name").asText();
                int dayToUse = node.get("dayToUse").asInt();
                boolean usableOnce = node.get("usableOnce").asBoolean();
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
                int numCosmicCredits = node.get("numCosmicCredits").asInt();
                int firePower = node.get("firePower").asInt();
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
                Card card = CardFactory.createCard(
                        CardType.STAR_DUST,
                        name,
                        dayToUse,
                        usableOnce,
                        game);
                cards.add(card);
            }
        }

        // PLANETS
        if (cardsNode.has("planets")) {
            for (JsonNode node : cardsNode.get("planets")) {
                String name = node.get("name").asText();
                int dayToUse = node.get("dayToUse").asInt();
                boolean usableOnce = node.get("usableOnce").asBoolean();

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
                int penaltyPoints = node.get("penaltyPoints").asInt();
                int firePower = node.get("firePower").asInt();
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
                Card card = CardFactory.createCard(
                        CardType.OPEN_SPACE,
                        name,
                        dayToUse,
                        usableOnce,
                        game);
                cards.add(card);
            }
        }

        // ABANDONED_STATION
        if (cardsNode.has("abandonedStation")) {
            for (JsonNode node : cardsNode.get("abandonedStation")) {
                String name = node.get("name").asText();
                int dayToUse = node.get("dayToUse").asInt();
                boolean usableOnce = node.get("usableOnce").asBoolean();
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
                        crewNumberNeeded, resources);
                cards.add(card);
            }
        }

        return cards;
    }
}

public class Starter {
    public static void main(String[] args) {
        Game game = new Game();

        // JSON file path
        String jsonFilePath = "C:/Users/amich/Desktop/IS25-AM09/src/data.json";

        try {
            // load cards from JSON
            List<Card> cards = CardLoader.loadCards(jsonFilePath, game);

            System.out.println("Carte totali caricate: " + cards.size());
            System.out.println("Carte caricate dal JSON:");
            for (Card card : cards) {
                printCardDetails(card);
                System.out.println("---------------------------");
            }
        } catch (IOException e) {
            System.err.println("Errore nel caricamento delle carte: " + e.getMessage());
        }
    }

    public static void printCardDetails(Card card) {
        System.out.println("Nome: " + card.name);
        System.out.println("Giorno di utilizzo: " + card.dayToUse);
        System.out.println("Usabile una volta sola: " + card.usableOnce);
        System.out.println("Tipo Carta: " + card.getClass().getSimpleName());

        if (card instanceof AdvancedEnemiesCard advancedCard) {
            System.out.println("Crediti Cosmici: " + advancedCard.numCosmicCredits);
            System.out.println("Potenza di fuoco: " + advancedCard.firePower);
        }

        if (card instanceof SlaversCard slavers) {
            System.out.println("Equipaggio da rimuovere: " + slavers.crewNumberToRemove);
        } else if (card instanceof WarZoneCard warZone) {
            System.out.println("Linee di WarZone: " + Arrays.toString(warZone.warZoneLines));
            System.out.println("Linee di Penalità: " + Arrays.toString(warZone.penaltyLines));
        } else if (card instanceof AbandonedShipCard abandonedShip) {
            System.out.println("Prezzo in equipaggio: " + abandonedShip.priceInCrew);
            System.out.println("Crediti Cosmici: " + abandonedShip.numCosmicCredits);
        } else if (card instanceof MeteorShowerCard meteorShower) {
            System.out.println("Numero di meteore: " + meteorShower.meteorsList.size());
        } else if (card instanceof PiratesCard pirates) {
            System.out.println("Numero di colpi: " + pirates.shotsList.size());
        } else if (card instanceof SmugglersCard smugglers) {
            System.out.println("Punti penalità: " + smugglers.penaltyPoints);
            System.out.println("Ricompense: ");
            printMap(smugglers.reward);
        } else if (card instanceof PlanetsCard planets) {
            System.out.println("Numero di pianeti: " + planets.planetsMap.size());
            System.out.println("Dettagli dei pianeti:");
            for (Map.Entry<Planet, Player> entry : planets.planetsMap.entrySet()) {
                Planet p = entry.getKey();
                System.out.print("Pianeta con risorse: ");
                printMap(p.resources);
                // Se necessario, stampa anche informazioni sul Player (qui è sempre null)
                System.out.println("Assegnato a: " + entry.getValue());
            }
        } else if (card instanceof AbandonedStationCard station) {
            System.out.println("Equipaggio richiesto: " + station.crewNumberNeeded);
            System.out.println("Risorse disponibili:");
            printMap(station.resources);
        }
    }

    private static <K, V> void printMap(Map<K, V> map) {
        for (Map.Entry<K, V> entry : map.entrySet()) {
            System.out.println("  " + entry.getKey() + " : " + entry.getValue());
        }
    }
}
