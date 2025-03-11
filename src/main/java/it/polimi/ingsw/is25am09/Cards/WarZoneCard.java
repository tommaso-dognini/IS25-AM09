package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.CardsObject.*;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import it.polimi.ingsw.is25am09.Boards.*;
import java.util.List;
import java.util.ArrayList;
import  java.util.Scanner;
import java.util.Map;
import it.polimi.ingsw.is25am09.PhysicalComponents.*;

public class WarZoneCard extends Card {
    public final WarZoneLine[] warZoneLines;
    public final PenaltyLine[] penaltyLines;
    public final int[] penaltyValues;
    public final List<Shot> shotsList;

    public WarZoneCard(String name, int dayToUse, boolean usableOnce, Game game,
                       WarZoneLine[] warZoneLines, PenaltyLine[] penaltyLines,
                       int[] penaltyValues, List<Shot> shotsList) {
        super(name, dayToUse, usableOnce, game);
        this.warZoneLines = warZoneLines;
        this.penaltyLines = penaltyLines;
        this.penaltyValues = penaltyValues;
        this.shotsList = shotsList;
    }

    public WarZoneLine[] getWarZoneLines() {
        return warZoneLines;
    }

    public PenaltyLine[] getPenaltyLines() {
        return penaltyLines;
    }

    public int[] getPenaltyValues() {
        return penaltyValues;
    }

    public List<Shot> getShotsList() {
        return shotsList;
    }

    // return the ordered list of players based on the rockets' order
    private List<Player> buildOrderedPlayers() {
        // Get the map of rockets and their positions
        Map<Rocket, Integer> usersPositions = this.getGame().getFlightBoard().getRocketsPositions();
        List<Rocket> rockets = new ArrayList<>(usersPositions.keySet());

        // Order the rockets by lap, first, and position, secondly (already saw in StarDustCard)
        rockets.sort((r1, r2) -> {
            int lapCompare = Integer.compare(r1.getLap(), r2.getLap());
            if (lapCompare != 0) {
                // If lap1 > lap2, return -1
                return -lapCompare;
            }

            // If lap1 = lap2, compare the positions
            int posCompare = Integer.compare(usersPositions.get(r1), usersPositions.get(r2));
            return -posCompare;
        });

        // Build the list of players ordered by the rockets' order
        List<Player> orderedPlayers = new ArrayList<>();
        for (Rocket rocket : rockets) {
            orderedPlayers.add(rocket.getPlayer());
        }
        return orderedPlayers;
    }

    // return the player with the minimum crew
    private Player findPlayerWithMinCrew() {
        // Get the list of players in the game
        List<Player> players = this.getGame().getPlayers();
        // Initialize the minimum crew with the maximum value
        int minCrew = Integer.MAX_VALUE;

        // Initialize the list of candidates (List because there could be more than one player with the minimum crew)
        List<Player> candidates = new ArrayList<>();

        // For each player, calculate the total crew
        for (Player p : players) {
            int crew = p.getShipBoard().getNumTotalInhabitants();

            // If the crew is less than the minimum crew, update the minimum crew and the candidates list
            if (crew < minCrew) {
                minCrew = crew;

                // Clear the candidates list and add the player
                candidates.clear();
                candidates.add(p);
            } else if (crew == minCrew) {
                // If the crew is equal to the minimum crew, add the player to the candidates list
                candidates.add(p);
            }
        }

        if (candidates.isEmpty()) return null;

        if (candidates.size() == 1) return candidates.getFirst();

        // In case of a tie, choose the player with the most advanced position on the route
        // Get the ordered list of players based on the rockets' order
        List<Player> ordered = buildOrderedPlayers();
        for (Player p : ordered) {
            // If the player is in the candidates list, return the player
            if (candidates.contains(p)) {
                return p;
            }
        }
        return candidates.getFirst();
    }

    private int enginePower(Player player) {
        ShipBoard shipBoard = player.getShipBoard();
        int totalEnginePower = 0;

        // Scanner for user input
        Scanner scanner = new Scanner(System.in);

        // Get all the coordinates of the engines
        List<int[]> engineCoordinates = shipBoard.getAllCoordinates(ShipComponentType.ENGINE);
        totalEnginePower += engineCoordinates.size();

        // For each engine, check if it is a double engine and activate it
        for (int[] coord : engineCoordinates) {
            // Get the engine at the coordinate
            ShipComponent engine = shipBoard.getComponent(coord[0], coord[1]);

            if (shipBoard.getTotalBattery() > 0) {
                // Check if the engine is double
                if (engine.isDouble()) {
                    System.out.println("Trovato motore doppio alla coordinata: x" + coord[0] + " y" + coord[1]);
                    System.out.println("Digita 'a' per attivarlo, altrimenti premi un altro tasto.");

                    // Get the user's input
                    String input = scanner.nextLine();

                    // Activate the engine if the user wants to
                    if (input.equals("a")) {
                        try {
                            engine.activate();
                            System.out.println("Motore attivato!, Potenza motrice + 2");
                            totalEnginePower += 1;
                        } catch (Exception e) {
                            System.err.println("Il giocatore ha rifiutato l'attivazione del motore.");
                        }
                    } else {
                        System.out.println("Motore non attivato. Potenza motrice + 1");
                    }
                }
            } else  {
                System.out.println("Non hai abbastanza batterie per attivare i motori doppi.");
            }
        }
        return totalEnginePower;
    }


    private double firePower(Player player) {
        ShipBoard shipBoard = player.getShipBoard();
        double totalFirePower = 0;

        // Scanner for user input
        Scanner scanner = new Scanner(System.in);

        // Get all the coordinates of the engines
        List<int[]> cannonCoordinates = shipBoard.getAllCoordinates(ShipComponentType.CANNON);

        // For each cannon, check if it is a double engine and activate it
        for (int[] coord : cannonCoordinates) {
            // Get the cannon at the coordinate
            ShipComponent cannon = shipBoard.getComponent(coord[0], coord[1]);
            Side side = cannon.getPointing();

            if (shipBoard.getTotalBattery() > 0) {
                // Check if the cannon is double
                if (cannon.isDouble()) {
                    System.out.println("Trovato cannone doppio alla coordinata: x" + coord[0] + " y" + coord[1] + ". Direzione: " + side);
                    System.out.println("Digita 'a' per attivarlo, altrimenti premi un altro tasto.");

                    // Get the user's input
                    String input = scanner.nextLine();

                    // Activate the cannon if the user wants to
                    if (input.equals("a")) {
                        try {
                            cannon.activate();
                            System.out.println("Cannone attivato!");
                            if (side == Side.NORTH) {
                                totalFirePower += 2;
                            }
                            else{
                                totalFirePower += 1;
                            }
                        } catch (Exception e) {
                            System.err.println("Il giocatore ha rifiutato l'attivazione del cannone.");
                            if (side == Side.NORTH) {
                                totalFirePower += 1;
                            }
                            else{
                                totalFirePower += 0.5;
                            }
                        }
                    } else {
                        System.out.println("Cannone non attivato.");
                        if (side == Side.NORTH) {
                            totalFirePower += 1;
                        }
                        else{
                            totalFirePower += 0.5;
                        }
                    }
                } else {
                    if (side == Side.NORTH) {
                        totalFirePower += 1;
                    }
                    else{
                        totalFirePower += 0.5;
                    }
                }
            } else  {
                System.out.println("Non hai abbastanza batterie per attivare i cannoni doppi.");
            }
        }
        return totalFirePower;
    }

    // return the player with the minimum engine power (similiar to findPlayerWithMinCrew)
    private Player findPlayerWithMinEnginePower() {
        List<Player> players = this.getGame().getPlayers();
        int minEngine = Integer.MAX_VALUE;
        List<Player> candidates = new ArrayList<>();

        for (Player p : players) {
            int enginePower = (this.enginePower(p) + this.applyAlienBonus(p, InhabitantsType.BROWN_ALIEN));
            if (enginePower < minEngine) {
                minEngine = enginePower;
                candidates.clear();
                candidates.add(p);
            } else if (enginePower == minEngine) {
                candidates.add(p);
            }
        }

        if (candidates.isEmpty()) return null;

        if (candidates.size() == 1) return candidates.getFirst();

        List<Player> ordered = buildOrderedPlayers();
        for (Player p : ordered) {
            if (candidates.contains(p)) {
                return p;
            }
        }
        return candidates.getFirst();
    }

    // return the player with the minimum firepower (similiar to findPlayerWithMinCrew)
    private Player findPlayerWithMinFirepower() {
        List<Player> players = this.getGame().getPlayers();
        double minFirepower = Double.MAX_VALUE;
        List<Player> candidates = new ArrayList<>();

        for (Player p : players) {
            double firepower = (firePower(p) + this.applyAlienBonus(p, InhabitantsType.PURPLE_ALIEN)); // Supponiamo esista questo metodo che restituisce un double
            if (firepower < minFirepower) {
                minFirepower = firepower;
                candidates.clear();
                candidates.add(p);
            } else if (firepower == minFirepower) {
                candidates.add(p);
            }
        }

        if (candidates.isEmpty()) return null;

        if (candidates.size() == 1) return candidates.getFirst();

        List<Player> ordered = buildOrderedPlayers();
        for (Player p : ordered) {
            if (candidates.contains(p)) {
                return p;
            }
        }
        return candidates.getFirst();
    }

    public void findPlayerPenalty(int penalty) {
        // for each lines
        for (int i = 0; i < warZoneLines.length; i++) {
            WarZoneLine criterion = warZoneLines[i];
            PenaltyLine penaltyType = penaltyLines[i];
            int penaltyValue = penaltyValues[i];
            Player targetPlayer = null;

            // find the player with the minimum value of the criterion
            switch (criterion) {
                case LESSCREWMAN:
                    targetPlayer = findPlayerWithMinCrew();
                    break;
                case LESSENGINEPOWER:
                    targetPlayer = findPlayerWithMinEnginePower();
                    break;
                case LESSFIREPOWER:
                    targetPlayer = findPlayerWithMinFirepower();
                    break;
                default:
                    System.out.println("Criterio non riconosciuto per la linea " + i);
                    break;
            }

            // Apply the penalty to the target player
            if (targetPlayer != null) {
                applyPenalty(targetPlayer, penaltyValue, penaltyType);
            } else {
                System.out.println("Nessun giocatore trovato per il criterio " + criterion);
            }
        }
    }

    public void applyPenalty(Player player, int penalty, PenaltyLine penaltyType) {
        Scanner scanner = new Scanner(System.in);
        ShipBoard board = player.getShipBoard();
        // Check the type of the penalty
        switch (penaltyType) {

            case DAYLOSS:
                // Remove 'penalty' days of flight
                System.out.println(player.getName() + " posizione attuale: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
                this.getGame().getFlightBoard().moveRocket(player.getRocket(), -penalty);
                System.out.println(player.getName() + " perde " + penalty + " giorni di volo.");
                System.out.println(player.getName() + " posizione aggiornata: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
                break;

            case CREWLOSS:
                // Remove 'penalty' crew members
                List<int[]> cabinCoords = board.getAllCoordinates(ShipComponentType.CABIN);
                int removedCount = 0;

                // While the number of removed crew members is less than the penalty
                while (removedCount < penalty) {
                    System.out.println("Devi rimuovere " + (penalty - removedCount) + " membri dell'equipaggio.");

                    // Get the list of cabins with crew members
                    List<ShipComponent> cabinsWithCrew = new ArrayList<>();
                    for (int[] coord : cabinCoords) {
                        ShipComponent cabin = board.getComponent(coord[0], coord[1]);
                        if (!cabin.getInhabitants().isEmpty()) {
                            cabinsWithCrew.add(cabin);
                        }
                    }

                    // If there are no cabins with crew members, break the loop
                    if (cabinsWithCrew.isEmpty()) {
                        System.out.println("Non ci sono cabine con equipaggio residuo.");
                        break;
                    }

                    // Print the list of cabins with crew members
                    System.out.println("Lista delle cabine con equipaggio:");
                    for (int i = 0; i < cabinsWithCrew.size(); i++) {
                        int[] cCoord = null;
                        try {
                            cCoord = board.getComponentCoordinates(cabinsWithCrew.get(i));
                        } catch (Exception e) {
                            throw new RuntimeException("Errore durante il recupero delle coordinate della cabina. Componente non trovata");
                        }
                        System.out.println("[" + i + "] Cabina in posizione (" + cCoord[0] + ", " + cCoord[1] + "): " + cabinsWithCrew.get(i).getInhabitants());
                    }

                    // Ask the player to choose the cabin from which to remove a crew member
                    System.out.println("Scegli l'indice della cabina da cui rimuovere un membro:");
                    int idx = scanner.nextInt();
                    scanner.nextLine();

                    // Check if the index is valid
                    if (idx < 0 || idx >= cabinsWithCrew.size()) {
                        System.out.println("Indice non valido.");
                        continue;
                    }

                    // Remove a crew member from the selected cabin
                    System.out.println("Equipaggio precedente: " + cabinsWithCrew.get(idx).getInhabitants());
                    cabinsWithCrew.get(idx).removeAnAstroDude();
                    System.out.println("Rimosso un membro dall'equipaggio dalla cabina selezionata.");
                    System.out.println("Equipaggio attuale: " + cabinsWithCrew.get(idx).getInhabitants());
                    removedCount++;
                }
                break;

            case RESOURCESLOSS:
                List<int[]> holdCoords = board.getAllCoordinates(ShipComponentType.HOLD);
                int removedUnits = 0;

                // While the number of removed units is less than the penalty
                while (removedUnits < penalty) {
                    System.out.println("Devi rimuovere " + (penalty - removedUnits) + " unità di risorsa.");

                    // Get the list of holds with resources
                    List<ShipComponent> holdsWithResources = new ArrayList<>();
                    for (int[] coord : holdCoords) {
                        ShipComponent hold = board.getComponent(coord[0], coord[1]);

                        // Check if the hold has resources
                        boolean hasResource = hold.getResourceMap().values().stream().anyMatch(v -> v > 0);

                        // Add the hold to the list if it has resources
                        if (hasResource) {
                            holdsWithResources.add(hold);
                        }
                    }

                    // If there are no holds with resources, break the loop
                    if (holdsWithResources.isEmpty()) {
                        System.out.println("Non ci sono componenti con risorse disponibili.");
                        break;
                    }

                    // Print the list of holds with resources
                    System.out.println("Lista delle componenti HOLD con risorse:");
                    for (int i = 0; i < holdsWithResources.size(); i++) {
                        ShipComponent hold = holdsWithResources.get(i);
                        int[] cCoord = null;
                        try {
                            cCoord = board.getComponentCoordinates(hold);
                        } catch (Exception e) {
                            throw new RuntimeException("Errore durante il recupero delle coordinate della componente. Componente non trovata");
                        }
                        System.out.println("[" + i + "] Posizione (" + cCoord[0] + ", " + cCoord[1] + ") - Risorse: " + hold.getResourceMap());
                    }

                    // Ask the player to choose the hold from which to remove resources
                    System.out.println("Scegli l'indice della componente da cui rimuovere risorse:");
                    int idx = scanner.nextInt();
                    scanner.nextLine();

                    // Check if the index is valid
                    if (idx < 0 || idx >= holdsWithResources.size()) {
                        System.out.println("Indice non valido.");
                        continue;
                    }

                    // Ask the player to choose the type of resource to remove
                    ShipComponent selectedHold = holdsWithResources.get(idx);
                    System.out.println("Inserisci il tipo di risorsa da rimuovere (RED, YELLOW, GREEN, BLUE): (no case sensitive)");
                    String resTypeStr = scanner.nextLine().trim();

                    // Check if the resource type is valid
                    ResourceType resType;
                    try {
                        resType = ResourceType.valueOf(resTypeStr.toUpperCase());
                    } catch (Exception e) {
                        System.out.println("Tipo di risorsa non valido.");
                        continue;
                    }

                    // Check if the selected hold has the resource type
                    if (selectedHold.getResourceMap().getOrDefault(resType, 0) <= 0) {
                        System.out.println("Nessuna unità di " + resType + " in quella componente.");
                        continue;
                    }

                    // Ask the player how many units to remove
                    int maxRemovable = Math.min(selectedHold.getResourceMap().get(resType), penalty - removedUnits);
                    System.out.println("Quante unità vuoi rimuovere? (max " + maxRemovable + "):");
                    int units = scanner.nextInt();
                    scanner.nextLine();

                    // Check if the number of units is valid
                    if (units <= 0 || units > maxRemovable) {
                        System.out.println("Numero non valido.");
                        continue;
                    }

                    // Remove the units from the selected hold
                    System.out.println("Risore precedenti: " + selectedHold.getResourceMap());
                    selectedHold.removeNResources(resType, units);
                    int[] coord = null;
                    try {
                        coord = board.getComponentCoordinates(selectedHold);
                    } catch (Exception e) {
                        throw new RuntimeException("Errore durante il recupero delle coordinate della componente. Componente non trovata");
                    }
                    System.out.println("Rimosse " + units + " unità di " + resType + " dalla componente in posizione " +
                            "(" + coord[0] + ", " + coord[1] + ").");
                    System.out.println("Risore attuali: " + selectedHold.getResourceMap());
                    removedUnits += units;
                }
                break;

            case SHOT:
                Dice dice = new Dice("Dado", "semplicementeUnDado", 6);
                int direction = 0;
                boolean valid = true;
                boolean isBlocked = false;
                Side shotSide = null;
                int shotSize = 0;

                // Get the shields coordinates of the player
                List<int[]> shieldsCoords = board.getAllCoordinates(ShipComponentType.SHIELD);

                for (Shot shot : shotsList) {
                    shotSize = shot.getSize();
                    shotSide = shot.getSide();
                    isBlocked = false;

                    // Roll the dice
                    System.out.println(player.getName()
                            + ", premi \"d\" per lanciare i dadi per il tiro");
                    String input;
                    do {
                        input = scanner.nextLine();
                    } while (!input.equals("d"));

                    // Save the dice roll
                    direction = dice.rollTheDice();
                    direction += dice.rollTheDice();
                    System.out.println("Il tiro è " + direction);

                    // Check if the shot is valid
                    if (shotSide == Side.NORTH || shotSide == Side.SOUTH) {
                        valid = board.isValidCoordinates(direction, -1);
                    } else {
                        valid = board.isValidCoordinates(-1, direction);
                    }

                    // Check if the shot is valid
                    if (!valid) {
                        System.out.println("La cannonata non è andata a buon fine, che fortuna!");
                    } else {
                        System.out.println("La cannonata punterà in direzione " + direction + " direzione " + shotSide);

                        // Check if there is a component in the row/column
                        if (((shotSide == Side.NORTH || shotSide == Side.SOUTH) && !board.isUsableCoordinates(direction, -1))
                                || ((shotSide == Side.EAST || shotSide == Side.WEST) && !board.isUsableCoordinates(-1, direction))) {

                            if (shotSize >= 1) { // Heavy shot, it can't be blocked
                                System.out.println("Cannonata pesante! Non puo essere difesa!");

                                // Remove the component
                                if ((shotSide == Side.NORTH || shotSide == Side.SOUTH)) {
                                    try {
                                        board.removeComponentAtColumn(direction, shotSide);
                                    } catch (Exception e) {
                                        throw new RuntimeException("Errore durante la rimozione del componente. Componente non trovato");
                                    }
                                } else {
                                    try {
                                        board.removeComponentAtRow(direction, shotSide);
                                    } catch (Exception e) {
                                        throw new RuntimeException("Errore durante la rimozione del componente. Componente non trovato");
                                    }
                                }
                                continue;
                            }

                            // Light shot, it can be blocked
                            for (int[] coord : shieldsCoords) {
                                ShipComponent shield = board.getComponent(coord[0], coord[1]);
                                if (shield.isSideProtected(shotSide) && board.getTotalBattery() > 0) {
                                    System.out.println(player.getName() + ", vuoi attivare lo scudo per bloccare il colpo? (y/n)");
                                    input = scanner.nextLine();
                                    if (input.equalsIgnoreCase("y")) {
                                        try {
                                            shield.activate();
                                            isBlocked = true;
                                            System.out.println("Il colpo è stato bloccato!");
                                            break;
                                        } catch (Exception e) {
                                            System.err.println("Il giocatore ha rifiutato l'attivazione dello scudo.");
                                        }
                                    }
                                }
                            }

                            // Remove the component if the shot is not blocked
                            if (!isBlocked) {
                                if ((shotSide == Side.NORTH || shotSide == Side.SOUTH)) {
                                    try {
                                        board.removeComponentAtColumn(direction, shotSide);
                                    } catch (Exception e) {
                                        throw new RuntimeException("Errore durante la rimozione del componente. Componente non trovato");
                                    }
                                } else {
                                    try {
                                        board.removeComponentAtRow(direction, shotSide);
                                    } catch (Exception e) {
                                        throw new RuntimeException("Errore durante la rimozione del componente. Componente non trovato");
                                    }
                                }
                                System.out.println("Il colpo ha distrutto un componente");
                            }
                        } else {
                            System.out.println("Il colpo non è andato a buon fine, non avevi nessun componente in quella direzione!");
                        }
                    }
                }

                break;

            default:
                System.out.println("Tipo di penalità non riconosciuto.");
                break;
        }
    }
}