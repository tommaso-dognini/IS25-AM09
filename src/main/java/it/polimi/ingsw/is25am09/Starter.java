package it.polimi.ingsw.is25am09;

/**
 * Development starter class - used for testing card and component loading functionality.
 * This entire class is commented out as it was mainly used during development phase.
 * The code below demonstrates the original testing patterns for JSON data loading.
 */
public class Starter {
    
    // Original test code for development - kept for reference but disabled
    
//    public static void main(String[] args) {
//        Game game = new Game();
//        ShipBoard board = null;
//
//        // Path to the JSON data file
//        String jsonFilePath = "D:/Utente/Documents/Java/IS25-AM09/src/data.json";
//
//        try {
//            // Load cards from JSON file
//            List<Card> cards = CardLoader.loadCards(jsonFilePath, game);
//
//            System.out.println("Total cards loaded: " + cards.size());
//            System.out.println("Cards loaded from JSON:");
//            for (Card card : cards) {
//                printCardDetails(card);
//                System.out.println("---------------------------");
//            }
//        } catch (IOException e) {
//            System.err.println("Error loading cards: " + e.getMessage());
//        }
//
//        try {
//            // Load ship components from JSON file
//            List<ShipComponent> sComponents = ShipComponentLoader.loadShipComponents(jsonFilePath, board);
//
//            System.out.println("Total components loaded: " + sComponents.size());
//            System.out.println("Components loaded from JSON:");
//            for (ShipComponent sComp : sComponents) {
//                printSCompDetails(sComp);
//                System.out.println("---------------------------");
//            }
//        } catch (IOException e) {
//            System.err.println("Error loading components: " + e.getMessage());
//        }
//    }
//
//    /**
//     * Debug method to print card details during testing.
//     */
//    public static void printCardDetails(Card card) {
//        System.out.println("Name: " + card.getName());
//        System.out.println("Day to use: " + card.getDayToUse());
//        System.out.println("Single use only: " + card.getUsableOnce());
//        System.out.println("Card type: " + card.getClass().getSimpleName());
//
//        if (card instanceof AdvancedEnemiesCard advancedCard) {
//            System.out.println("Cosmic credits: " + advancedCard.getNumCosmicCredits());
//            System.out.println("Fire power: " + advancedCard.getFirePower());
//        }
//
//        if (card instanceof SlaversCard slavers) {
//            System.out.println("Crew to remove: " + slavers.getCrewNumberToRemove());
//        } else if (card instanceof WarZoneCard warZone) {
//            System.out.println("War zone lines: " + Arrays.toString(warZone.warZoneLines));
//            System.out.println("Penalty lines: " + Arrays.toString(warZone.penaltyLines));
//        } else if (card instanceof AbandonedShipCard abandonedShip) {
//            System.out.println("Crew price: " + abandonedShip.priceInCrew);
//            System.out.println("Cosmic credits: " + abandonedShip.numCosmicCredits);
//        } else if (card instanceof MeteorShowerCard meteorShower) {
//            System.out.println("Number of meteors: " + meteorShower.getMeteorsList().size());
//        } else if (card instanceof PiratesCard pirates) {
//            System.out.println("Number of shots: " + pirates.getShotsList().size());
//        } else if (card instanceof SmugglersCard smugglers) {
//            System.out.println("Penalty points: " + smugglers.getPenaltyPoints());
//            System.out.println("Rewards: ");
//            printMap(smugglers.getReward());
//        } else if (card instanceof PlanetsCard planets) {
//            System.out.println("Number of planets: " + planets.planetsMap.size());
//            System.out.println("Planet details:");
//            for (Map.Entry<Planet, Player> entry : planets.planetsMap.entrySet()) {
//                Planet p = entry.getKey();
//                System.out.print("Planet with resources: ");
//                printMap(p.resources);
//                // Print player info if available
//                System.out.println("Assigned to: " + entry.getValue());
//            }
//        } else if (card instanceof AbandonedStationCard station) {
//            System.out.println("Required crew: " + station.crewNumberNeeded);
//            System.out.println("Available resources:");
//            printMap(station.resources);
//        }
//    }
//
//    /**
//     * Helper method to print map contents for debugging.
//     */
//    private static <K, V> void printMap(Map<K, V> map) {
//        for (Map.Entry<K, V> entry : map.entrySet()) {
//            System.out.println("  " + entry.getKey() + " : " + entry.getValue());
//        }
//    }
//
//    /**
//     * Debug method to print ship component details.
//     */
//    public static void printSCompDetails(ShipComponent sComp) {
//        System.out.print(sComp.getConnectors(Side.NORTH));
//        System.out.print(sComp.getConnectors(Side.SOUTH));
//        System.out.print(sComp.getConnectors(Side.WEST));
//        System.out.println(sComp.getConnectors(Side.EAST));
//    }
}
