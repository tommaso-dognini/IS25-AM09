//package it.polimi.ingsw.is25am09;
//import java.io.IOException;
//import java.util.*;
//import it.polimi.ingsw.is25am09.Cards.*;
//import it.polimi.ingsw.is25am09.Cards.CardsObject.*;
//import it.polimi.ingsw.is25am09.Player.Player;
//import it.polimi.ingsw.is25am09.Game.Game;
//
//import it.polimi.ingsw.is25am09.ShipComponents.*;
//import it.polimi.ingsw.is25am09.Boards.*;
//
//public class Starter {
//    public static void main(String[] args) {
//        Game game = new Game();
//        ShipBoard board = null;
//
//        // JSON file path
//        String jsonFilePath = "D:/Utente/Documents/Java/IS25-AM09/src/data.json";
//
//        try {
//            // load cards from JSON
//            List<Card> cards = CardLoader.loadCards(jsonFilePath, game);
//
//            System.out.println("Carte totali caricate: " + cards.size());
//            System.out.println("Carte caricate dal JSON:");
//            for (Card card : cards) {
//                printCardDetails(card);
//                System.out.println("---------------------------");
//            }
//        } catch (IOException e) {
//            System.err.println("Errore nel caricamento delle carte: " + e.getMessage());
//        }
//
//        try {
//            // load shipComponents from JSON
//            List<ShipComponent> sComponents = ShipComponentLoader.loadShipComponents(jsonFilePath, board);
//
//            System.out.println("Componenti totali caricati: " + sComponents.size());
//            System.out.println("Componenti caricati dal JSON:");
//            for (ShipComponent sComp : sComponents) {
//                printSCompDetails(sComp);
//                System.out.println("---------------------------");
//            }
//        } catch (IOException e) {
//            System.err.println("Errore nel caricamento dei componenti: " + e.getMessage());
//        }
//    }
//
//    public static void printCardDetails(Card card) {
//        System.out.println("Nome: " + card.getName());
//        System.out.println("Giorno di utilizzo: " + card.getDayToUse());
//        System.out.println("Usabile una volta sola: " + card.getUsableOnce());
//        System.out.println("Tipo Carta: " + card.getClass().getSimpleName());
//
//        if (card instanceof AdvancedEnemiesCard advancedCard) {
//            System.out.println("Crediti Cosmici: " + advancedCard.getNumCosmicCredits());
//            System.out.println("Potenza di fuoco: " + advancedCard.getFirePower());
//        }
//
//        if (card instanceof SlaversCard slavers) {
//            System.out.println("Equipaggio da rimuovere: " + slavers.getCrewNumberToRemove());
//        } else if (card instanceof WarZoneCard warZone) {
//            System.out.println("Linee di WarZone: " + Arrays.toString(warZone.warZoneLines));
//            System.out.println("Linee di Penalità: " + Arrays.toString(warZone.penaltyLines));
//        } else if (card instanceof AbandonedShipCard abandonedShip) {
//            System.out.println("Prezzo in equipaggio: " + abandonedShip.priceInCrew);
//            System.out.println("Crediti Cosmici: " + abandonedShip.numCosmicCredits);
//        } else if (card instanceof MeteorShowerCard meteorShower) {
//            System.out.println("Numero di meteore: " + meteorShower.getMeteorsList().size());
//        } else if (card instanceof PiratesCard pirates) {
//            System.out.println("Numero di colpi: " + pirates.getShotsList().size());
//        } else if (card instanceof SmugglersCard smugglers) {
//            System.out.println("Punti penalità: " + smugglers.getPenaltyPoints());
//            System.out.println("Ricompense: ");
//            printMap(smugglers.getReward());
//        } else if (card instanceof PlanetsCard planets) {
//            System.out.println("Numero di pianeti: " + planets.planetsMap.size());
//            System.out.println("Dettagli dei pianeti:");
//            for (Map.Entry<Planet, Player> entry : planets.planetsMap.entrySet()) {
//                Planet p = entry.getKey();
//                System.out.print("Pianeta con risorse: ");
//                printMap(p.resources);
//                // Se necessario, stampa anche informazioni sul Player (qui è sempre null)
//                System.out.println("Assegnato a: " + entry.getValue());
//            }
//        } else if (card instanceof AbandonedStationCard station) {
//            System.out.println("Equipaggio richiesto: " + station.crewNumberNeeded);
//            System.out.println("Risorse disponibili:");
//            printMap(station.resources);
//        }
//    }
//
//    private static <K, V> void printMap(Map<K, V> map) {
//        for (Map.Entry<K, V> entry : map.entrySet()) {
//            System.out.println("  " + entry.getKey() + " : " + entry.getValue());
//        }
//    }
//
//    public static void printSCompDetails(ShipComponent sComp) {
//        System.out.print(sComp.getConnectors(Side.NORTH));
//        System.out.print(sComp.getConnectors(Side.SOUTH));
//        System.out.print(sComp.getConnectors(Side.WEST));
//        System.out.println(sComp.getConnectors(Side.EAST));
//    }
//}
