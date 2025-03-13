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
import java.util.HashMap;

public class WarZoneCard extends Card {
    private final WarZoneLine[] warZoneLines;
    private final PenaltyLine[] penaltyLines;
    private final int[] penaltyValues;
    private final List<Shot> shotsList;
    private Map<Player, Integer> enginePowerMap;
    private Map<Player, Double> firePowerMap;
    private int priceInCrew;
    private int priceInResources;

    public WarZoneCard(String name, int dayToUse, boolean usableOnce, Game game,
                       WarZoneLine[] warZoneLines, PenaltyLine[] penaltyLines,
                       int[] penaltyValues, List<Shot> shotsList) {
        super(name, dayToUse, usableOnce, game);
        this.warZoneLines = warZoneLines;
        this.penaltyLines = penaltyLines;
        this.penaltyValues = penaltyValues;
        this.shotsList = shotsList;
        this.priceInCrew = 0;
        this.priceInResources = 0;
    }

    @Override
    public WarZoneLine[] getWarZoneLines() {
        return warZoneLines;
    }

    @Override
    public PenaltyLine[] getPenaltyLines() {
        return penaltyLines;
    }

    @Override
    public int[] getPenaltyValues() {
        return penaltyValues;
    }

    @Override
    public List<Shot> getShotsList() {
        return shotsList;
    }

    @Override
    public void addEnginePowerValue(Player player, int value) throws Exception{
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }
        if (value < 0)
        {
            throw new Exception("Il valore della potenza motrice non può essere minore di 0");
        }
        if (enginePowerMap == null) {
            enginePowerMap = new HashMap<>();
        }
        enginePowerMap.put(player, value);
    }

    @Override
    public void addFirePowerValue(Player player, double value) throws Exception {
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }
        if (value < 0)
        {
            throw new Exception("Il valore della potenza di fuoco non può essere minore di 0");
        }
        if (firePowerMap == null) {
            firePowerMap = new HashMap<>();
        }
        firePowerMap.put(player, value);
    }

    @Override
    protected List<Player> buildOrderedPlayers() {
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
    @Override
    protected Player findPlayerWithMinCrew() throws Exception{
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

        if (candidates.isEmpty()) {
            throw new Exception("La lista dei giocatori è vuota");
        };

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

    // return the player with the minimum engine power (similiar to findPlayerWithMinCrew)
    @Override
    protected Player findPlayerWithMinEnginePower() throws Exception{
        if (enginePowerMap == null || enginePowerMap.isEmpty()) {
            throw new Exception("La mappa di giocatori e la potenza motrice non può essere vuota");
        }
        int minEngine = Integer.MAX_VALUE;
        List<Player> candidates = new ArrayList<>();

        // Itera sulla mappa per trovare il valore minimo
        for (Map.Entry<Player, Integer> entry : enginePowerMap.entrySet()) {
            int power = entry.getValue();
            if (power < minEngine) {
                minEngine = power;
                candidates.clear();
                candidates.add(entry.getKey());
            } else if (power == minEngine) {
                candidates.add(entry.getKey());
            }
        }

        if (candidates.isEmpty()) {
            throw new Exception("Nessun giocatore trovato con la minor potenza motrice");
        }

        if (candidates.size() == 1) {
            return candidates.getFirst();
        }

        // In caso di parità, utilizza l'ordine definito da buildOrderedPlayers()
        List<Player> ordered = buildOrderedPlayers();
        for (Player p : ordered) {
            if (candidates.contains(p)) {
                return p;
            }
        }
        return candidates.getFirst();
    }

    // return the player with the minimum firepower (similiar to findPlayerWithMinCrew)
    @Override
    protected Player findPlayerWithMinFirepower() throws Exception{
        if (firePowerMap == null || firePowerMap.isEmpty()) {
            throw new Exception("La mappa di giocatori e la potenza di fuoco non può essere vuota");
        }

        double minFirepower = Double.MAX_VALUE;
        List<Player> candidates = new ArrayList<>();

        // Itera sulla mappa per trovare il valore minimo
        for (Map.Entry<Player, Double> entry : firePowerMap.entrySet()) {
            double power = entry.getValue();
            if (power < minFirepower) {
                minFirepower = power;
                candidates.clear();
                candidates.add(entry.getKey());

            } else if (power == minFirepower) {
                candidates.add(entry.getKey());
            }
        }

        if (candidates.isEmpty()) {
            throw new Exception("Nessun giocatore trovato con la minor potenza di fuoco");
        }

        if (candidates.size() == 1) {
            return candidates.getFirst();
        }

        // In caso di parità, utilizza l'ordine definito da buildOrderedPlayers()
        List<Player> ordered = buildOrderedPlayers();
        for (Player p : ordered) {
            if (candidates.contains(p)) {
                return p;
            }
        }
        return candidates.getFirst();
    }

    @Override
    public void applyCardPenalty(int penaltyLine) throws Exception{
        if (penaltyLine < 0 || penaltyLine >= 3)
        {
            throw new Exception("Indice di penalità fuori range");
        }
        // for each lines
        WarZoneLine criterion = warZoneLines[penaltyLine];
        PenaltyLine penaltyType = penaltyLines[penaltyLine];
        int penaltyValue = penaltyValues[penaltyLine];

        // find the player with the minimum value of the criterion
        Player targetPlayer = switch (criterion) {
            case LESSCREWMAN -> findPlayerWithMinCrew();
            case LESSENGINEPOWER -> findPlayerWithMinEnginePower();
            case LESSFIREPOWER -> findPlayerWithMinFirepower();
            default -> throw new Exception("Criterio non riconosciuto per la linea " + penaltyLine);
        };

        if  (targetPlayer == null) {
            throw new Exception("Nessun giocatore trovato");
        }
        // Apply the penalty to the target player
        else {
            try {
                applyPenalty(targetPlayer, penaltyValue, penaltyType);
            } catch (Exception e) {
                throw new Exception("Errore durante l'applicazione della penalità al giocatore " + targetPlayer.getName());
            }
        }
    }

    @Override
    public void removeAstro(int x, int y) throws Exception{
        ShipComponent selected;
        try {
            selected = super.getGame().getCurrentPlayer().getShipBoard().getComponent(x, y);
        } catch (Exception e) {
            throw new Exception("Errore nel recupero della componente della nave");
        }

        if (selected.getType() != ShipComponentType.CABIN) {
            throw new Exception("La componente selezionata non è una cabina");
        }

        if (selected.getInhabitants().isEmpty()) {
            throw new Exception("La cabina selezionata non ha equipaggio");
        }

        try {
            this.decreasePriceInCrew();
        }
        catch (Exception e) {
            throw new Exception("Errore nel decremento del prezzo in equipaggio");
        }

        selected.removeAnAstroDude();
        this.priceInCrew--;
    }

    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity) throws Exception{
        ShipComponent selectedComponent;

        try {
            selectedComponent = super.getGame().getCurrentPlayer().getShipBoard().getComponent(x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }

        if (selectedComponent.getType() != ShipComponentType.HOLD) {
            throw new Exception("Cannot remove resources to a non-hold component");
        }

        if (!selectedComponent.isSpecial() && resourceType == ResourceType.RED) {
            throw new Exception("Cannot remove red resources to a non-special component");
        }

        try {
            selectedComponent.removeNResources(resourceType, quantity);
        } catch (Exception e) {
            throw new Exception(e);
        }
        this.priceInResources--;
        super.getGame().addResources(resourceType, quantity);
    }

    @Override
    public void applyPenalty(Player player, int penalty, PenaltyLine penaltyType) throws Exception{

        Scanner scanner = new Scanner(System.in);
        ShipBoard board = player.getShipBoard();

        // Check the type of the penalty
        switch (penaltyType) {

            case DAYLOSS:
                // Remove 'penalty' days of flight
                try {
                    System.out.println(player.getName() + " posizione attuale: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
                } catch (Exception e) {
                    throw new Exception("posizione del razzo non trovata");
                }
                this.getGame().getFlightBoard().moveRocket(player.getRocket(), -penalty);
                System.out.println(player.getName() + " perde " + penalty + " giorni di volo.");
                try {
                    System.out.println(player.getName() + " posizione aggiornata: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
                } catch (Exception e) {
                    throw new Exception("posizione del razzo non trovata");
                }
                break;

            case CREWLOSS:
                // Remove 'penalty' crew members
                List<int[]> cabinCoords = board.getAllCoordinates(ShipComponentType.CABIN);

                this.priceInCrew = penalty;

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
                    throw new Exception("L'utente non ha cabine con i giocatori, dovrebbe aver perso");
                }

                // Print the list of cabins with crew members
                System.out.println("Lista delle cabine con equipaggio:");
                for (int i = 0; i < cabinsWithCrew.size(); i++) {
                    int[] cCoord = null;
                    try {
                        cCoord = board.getComponentCoordinates(cabinsWithCrew.get(i));
                    } catch (Exception e) {
                        throw new Exception("Errore nel recupero delle coordinate della cabina. Cabina non trovata");
                    }
                    System.out.println("[" + i + "] Cabina in posizione (" + cCoord[0] + ", " + cCoord[1] + "): " + cabinsWithCrew.get(i).getInhabitants());
                }
                break;

            case RESOURCESLOSS:
                List<int[]> holdCoords = board.getAllCoordinates(ShipComponentType.HOLD);
                this.priceInResources = penalty;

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
                        throw new Exception("Errore durante il recupero delle coordinate della componente. Componente non trovata");
                    }
                    System.out.println("[" + i + "] Posizione (" + cCoord[0] + ", " + cCoord[1] + ") - Risorse: " + hold.getResourceMap());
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
                                        throw new Exception("Errore durante la rimozione del componente. Componente non trovato");
                                    }
                                } else {
                                    try {
                                        board.removeComponentAtRow(direction, shotSide);
                                    } catch (Exception e) {
                                        throw new Exception("Errore durante la rimozione del componente. Componente non trovato");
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
                                        throw new Exception("Errore durante la rimozione del componente. Componente non trovato");
                                    }
                                } else {
                                    try {
                                        board.removeComponentAtRow(direction, shotSide);
                                    } catch (Exception e) {
                                        throw new Exception("Errore durante la rimozione del componente. Componente non trovato");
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