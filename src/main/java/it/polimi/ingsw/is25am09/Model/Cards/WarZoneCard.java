package it.polimi.ingsw.is25am09.Model.Cards;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.PenaltyLine;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.WarZoneLine;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Rocket;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.*;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

/* CONTROLLI SOLO SU FUNZIONI ESPOSTE NELL'INTERFACCIA, LE ALTRE NO.
OGNI VOLTA CHE PASSO AL GIOCATORE SUCCESSIVO DEVO RIMETTERE LO STATO A 0
state = 0 -> find player for first penalty (automatic)
state = 1 -> apply penalty (automatic), if crew no more action needed
state = 2 -> remove astro
state = 3 -> remove resources
state = 4 -> apply shots, rolls the dices (and other automatic actions)
state = 5 -> activate / decline shield
state = 6 -> remove component
state = -1 -> card used (for the current penalty)
 */


/**
 * Represents a War Zone card in the game.
 * <p>
 * Handles the logic for war zone events, including penalty lines, war zone lines, meteors, and player interactions.
 * Manages state transitions, penalty application, and effect execution for each war zone action.
 */
public class WarZoneCard extends Card {
    private final WarZoneLine[] warZoneLines;
    private final PenaltyLine[] penaltyLines;
    private final int[] penaltyValues;
    private final List<Shot> shotsList;
    private Map<Player, Integer> enginePowerMap;
    private Map<Player, Double> firePowerMap;
    private int priceInCrew;
    private int priceInResources;
    private int numDicesRolled;
    private List<Boolean> validShots;
    private List<Integer> shotsDirections;
    private int shotIndex;
    private int penaltyLine;

    /**
     * Constructs a WarZoneCard instance.
     *
     * @param name         the name of the card
     * @param dayToUse     the day to use the card
     * @param usableOnce   whether the card is usable once
     * @param game         the game instance
     * @param level        the level of the card
     * @param path         the path to the card's image
     * @param warZoneLines the war zone lines for the card
     * @param penaltyLines  the penalty lines for the card
     * @param penaltyValues the penalty values for the card
     * @param shotsList    the list of shots for the card
     */
    public WarZoneCard(String name, int dayToUse, boolean usableOnce, Game game, int level, String path,
                       WarZoneLine[] warZoneLines, PenaltyLine[] penaltyLines,
                       int[] penaltyValues, List<Shot> shotsList) {
        super(name, dayToUse, usableOnce, game, level, path);
        this.warZoneLines = warZoneLines;
        this.penaltyLines = penaltyLines;
        this.penaltyValues = penaltyValues;
        this.shotsList = shotsList;
        this.priceInCrew = 0;
        this.priceInResources = 0;
        this.numDicesRolled = 0;
        this.validShots = new ArrayList<>();
        this.shotsDirections = new ArrayList<>();
        this.shotIndex = 0;
        this.penaltyLine = 0;
    }

    /**
     * Gets the specific parameters of the card for serialization or display.
     *
     * @return a map containing the specific parameters of the card
     */
    @Override
    public Map<String, Object> getCardSpecificParameters() {
        Map<String, Object> params = new HashMap<>();

        WarZoneLine[] warZoneLines = getWarZoneLines();
        List<String> warZoneLinesData = new ArrayList<>();
        for (WarZoneLine line : warZoneLines) {
            warZoneLinesData.add(line.toString());
        }
        params.put("war_zone_lines", warZoneLinesData);

        PenaltyLine[] penaltyLines = getPenaltyLines();
        List<String> penaltyLinesData = new ArrayList<>();
        for (PenaltyLine line : penaltyLines) {
            penaltyLinesData.add(line.toString());
        }
        params.put("penalty_lines", penaltyLinesData);

        int[] penaltyValues = getPenaltyValues();
        List<Integer> penaltyValuesData = new ArrayList<>();
        for (int value : penaltyValues) {
            penaltyValuesData.add(value);
        }
        params.put("penalty_values", penaltyValuesData);

        List<Shot> shotsList = getShotsList();
        List<Map<String, Object>> shotsData = new ArrayList<>();
        for (int i = 0; i < shotsList.size(); i++) {
            Shot shot = shotsList.get(i);
            Map<String, Object> shotInfo = new HashMap<>();
            shotInfo.put("index", i);
            shotInfo.put("size", shot.getSize());
            shotInfo.put("side", shot.getSide().toString());
            shotsData.add(shotInfo);
        }
        params.put("shots_list", shotsData);

        params.put("price_in_resources", 0);
        params.put("penalty_line", 0);

        return params;
    }

    /**
     * Gets the type of the card.
     *
     * @return the card type as a string
     */
    @Override
    public String getCardType() {
        return "WAR_ZONE";
    }

    /**
     * Gets the details specific to the card type.
     *
     * @return a string containing the type-specific details
     */
    @Override
    public String getTypeSpecificDetails() {
        StringBuilder details = new StringBuilder();
        details.append("Type: ").append(getCardType()).append("\n");
        details.append("War zone lines: ").append(getWarZoneLines().length).append("\n");
        details.append("Penalty lines: ").append(getPenaltyLines().length).append("\n");
        details.append("Shots: ").append(getShotsList().size()).append("\n");
        return details.toString();
    }

    /**
     * Gets the war zone lines of the card.
     *
     * @return an array of WarZoneLine representing the war zone lines
     */
    @Override
    public WarZoneLine[] getWarZoneLines() {
        return warZoneLines;
    }

    /**
     * Gets the penalty lines of the card.
     *
     * @return an array of PenaltyLine representing the penalty lines
     */
    @Override
    public PenaltyLine[] getPenaltyLines() {
        return penaltyLines;
    }

    /**
     * Gets the penalty values of the card.
     *
     * @return an array of integers representing the penalty values
     */
    @Override
    public int[] getPenaltyValues() {
        return penaltyValues;
    }

    /**
     * Gets the list of shots for the card.
     *
     * @return a list of Shot representing the shots for the card
     */
    @Override
    public List<Shot> getShotsList() {
        return shotsList;
    }

    /**
     * Gets the current penalty line index.
     *
     * @return the current penalty line index
     */
    @Override
    public int getPenaltyLine() {
        return penaltyLine;
    }

    /**
     * Gets the price in crew for the card.
     *
     * @return the price in crew
     */
    @Override
    public int getPriceInCrew() {
        return priceInCrew;
    }

    /**
     * Sets the price in crew for the card.
     *
     * @param priceInCrew the new price in crew
     * @return the updated price in crew
     */
    @Override
    public int setPriceInCrew(int priceInCrew) {
        return this.priceInCrew = priceInCrew;
    }

    /**
     * Gets the price in resources for the card.
     *
     * @return the price in resources
     */
    @Override
    public int getPriceInResources(){
        return priceInResources;
    }

    /**
     * Sets the price in resources for the card.
     *
     * @param priceInResources the new price in resources
     */
    @Override
    public void setPriceInResources(int priceInResources){
        this.priceInResources = priceInResources;
    }

    /**
     * Adds an engine power value for a player.
     *
     * @param player the player to add the engine power value
     * @param value  the engine power value to add
     * @throws Exception if the player is not the current player or if the value is invalid
     */
    @Override
    public void addEnginePowerValue(Player player, int value) throws Exception{
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player cannot perform the requested action");
        }
        if (value < 0)
        {
            throw new Exception("Enginepower value cannot be less than 0");
        }
        if (enginePowerMap == null) {
            enginePowerMap = new HashMap<>();
        }
        enginePowerMap.put(player, value);
    }

    /**
     * Adds a fire power value for a player.
     *
     * @param player the player to add the fire power value
     * @param value  the fire power value to add
     * @throws Exception if the player is not the current player or if the value is invalid
     */
    @Override
    public void addFirePowerValue(Player player, double value) throws Exception {
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player cannot perform the requested action");
        }
        if (value < 0)
        {
            throw new Exception("Firepower value cannot be less than 0");
        }
        if (firePowerMap == null) {
            firePowerMap = new HashMap<>();
        }
        firePowerMap.put(player, value);
    }

    /**
     * Builds the ordered list of players based on the game state.
     *
     * @return the ordered list of players
     */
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

    /**
     * Finds the player with the minimum crew.
     *
     * @return the player with the minimum crew
     * @throws Exception if there is an error during the search
     */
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
            throw new Exception("Empty list of candidates");
        }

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

    /**
     * Finds the player with the minimum engine power.
     *
     * @return the player with the minimum engine power
     * @throws Exception if there is an error during the search
     */
    // return the player with the minimum engine power (similiar to findPlayerWithMinCrew)
    @Override
    protected Player findPlayerWithMinEnginePower() throws Exception{
        if (enginePowerMap == null || enginePowerMap.isEmpty()) {
            throw new Exception("Player's engine power map cannot be empty");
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
            throw new Exception("No player found with the minimum engine power");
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

    /**
     * Finds the player with the minimum firepower.
     *
     * @return the player with the minimum firepower
     * @throws Exception if there is an error during the search
     */
    // return the player with the minimum firepower (similiar to findPlayerWithMinCrew)
    @Override
    protected Player findPlayerWithMinFirepower() throws Exception{
        if (firePowerMap == null || firePowerMap.isEmpty()) {
            throw new Exception("Player's firepower map cannot be empty");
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
            throw new Exception("No player found with the minimum firepower");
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

    /**
     * Applies the penalty of the card to the current player.
     *
     * @param penaltyLine the penalty line index to apply
     * @throws Exception if the penalty line index is out of bounds or if an error occurs during penalty application
     */
    @Override
    public void applyCardPenalty(int penaltyLine) throws Exception{
        if (penaltyLine < 0 || penaltyLine >= 3)
        {
            throw new Exception("Penalty line index out of bounds");
        }
        // for each lines
        super.getGame().setInternalState(0);
        try {
            WarZoneLine criterion = warZoneLines[penaltyLine];
            PenaltyLine penaltyType = penaltyLines[penaltyLine];
            int penaltyValue = penaltyValues[penaltyLine];

            // Find the player with the minimum value of the criterion
            Player targetPlayer = null;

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
                    throw new Exception("Criterion not recognized");
            }

            if (targetPlayer == null) {
                throw new Exception("No player found with the minimum value of the criterion");
            } else {
                this.game.setCurrentPlayer(targetPlayer);
                super.getGame().setInternalState(1);

                // Check if player can pay the penalty
                if (penaltyType == PenaltyLine.CREWLOSS && targetPlayer.getShipBoard().getNumTotalInhabitants() < penaltyValue) {
                    // Not enough crew to pay penalty
                    System.out.println("Not enough crew to pay penalty, applying partial penalty");
                    applyPenalty(targetPlayer, targetPlayer.getShipBoard().getNumTotalInhabitants(), penaltyType);
                    return;
                }

                // Apply the penalty to the target player
                applyPenalty(targetPlayer, penaltyValue, penaltyType);
            }
        } catch (Exception e) {
            System.err.println("Error in penalty application: " + e.getMessage());
            // Handle the error gracefully by advancing to next state
            this.penaltyLine++;
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
            // Re-throw with more context
            throw new Exception("Error in applying the penalty: " + e.getMessage());
        }

    }

    /**
     * Removes an astro from a cabin component.
     *
     * @param x      the x coordinate of the cabin
     * @param y      the y coordinate of the cabin
     * @param player the player performing the action
     * @throws Exception if the action is invalid or an error occurs during astro removal
     */
    @Override
    public void removeAstro(int x, int y, Player player) throws Exception{
        if (super.getGame().getInternalState() != 2 || !super.getGame().getCurrentCard().getName().equals("WarZone")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player is not the current player");
        }

        ShipComponent selected;
        try {
            selected = super.getGame().getCurrentPlayer().getShipBoard().getComponent(x, y);
        } catch (Exception e) {
            throw new Exception("Error in getting the selected component");
        }

        if (selected == null || selected.getType() != ShipComponentType.CABIN) {
            throw new Exception("Selected component is not a cabin");
        }

        if (selected.getInhabitants().isEmpty()) {
            throw new Exception("Selected cabin is empty");
        }

        try {
            this.decreasePriceInCrew();
        }
        catch (Exception e) {
            throw new Exception("Error in decreasing the price in crew");
        }

        selected.removeAnAstroDude();
        this.priceInCrew--;
        super.game.updateShipBoard(player);
        if (this.priceInCrew == 0) {
            this.penaltyLine++;

            GameUpdateMessage update = super.game.createUpdateWithBuilder(
                    "PENALTY_COMPLETED",
                    "Penalty completed by " + player.getName() + ". New current penalty: "  + this.penaltyLine,
                    true,
                    null,
                    message -> {
                        message.addModelUpdate("penalty_line", this.penaltyLine);
                    }
            );

            super.game.sendModelUpdate(update);

            this.rebuildListOfPlayers();
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
        else
        {
            ShipBoard board = player.getShipBoard();
            List<int[]> cabinCoords = board.getAllCoordinates(ShipComponentType.CABIN);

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
                this.rebuildListOfPlayers();
                super.getGame().setInternalState(-1);
                this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
                this.game.getState().checkTurn();
                return;
            }

            // Print the list of cabins with crew members
            System.out.println("Lista delle cabine con equipaggio:");
            super.game.sendConfirmMessage(player.getName(), "List of cabins with crew members:");
            for (int i = 0; i < cabinsWithCrew.size(); i++) {
                int[] cCoord = null;
                try {
                    cCoord = board.getComponentCoordinates(cabinsWithCrew.get(i));
                } catch (Exception e) {
                    throw new Exception("Error in getting the coordinates of the component. Component not found");
                }
                System.out.println("[" + i + "] Cabina in posizione (" + cCoord[0] + ", " + cCoord[1] + "): " + cabinsWithCrew.get(i).getInhabitants());
                super.game.sendConfirmMessage(player.getName(), "[" + i + "] Cabin in posizione (" + cCoord[0] + ", " + cCoord[1] + "): " + cabinsWithCrew.get(i).getInhabitants());
            }
            super.sendCrewUpdate(player);
        }
    }

    /**
     * Removes resources from a hold component.
     *
     * @param x            the x coordinate of the hold
     * @param y            the y coordinate of the hold
     * @param resourceType the type of resource to remove
     * @param quantity      the quantity of resources to remove
     * @param player       the player performing the action
     * @throws Exception if the action is invalid or an error occurs during resource removal
     */
    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception{
        if (super.getGame().getInternalState() != 3 || !super.getGame().getCurrentCard().getName().equals("WarZone")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player is not the current player");
        }
        ShipComponent selectedComponent;

        try {
            selectedComponent = super.getGame().getCurrentPlayer().getShipBoard().getComponent(x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }

        if (selectedComponent == null || selectedComponent.getType() != ShipComponentType.HOLD) {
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
        this.priceInResources-=quantity;
        super.getGame().addResources(resourceType, quantity);
        super.game.updateShipBoard(player);
        if(this.priceInResources == 0) {
            this.penaltyLine++;

            GameUpdateMessage update = super.game.createUpdateWithBuilder(
                    "PENALTY_COMPLETED",
                    "Penalty completed by " + player.getName() + ". New current penalty: "  + this.penaltyLine,
                    true,
                    null,
                    message -> {
                        message.addModelUpdate("penalty_line", this.penaltyLine);
                    }
            );

            super.game.sendModelUpdate(update);
            this.rebuildListOfPlayers();
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
        else
        {
            ShipBoard board = player.getShipBoard();
            List<int[]> holdCoords = board.getAllCoordinates(ShipComponentType.HOLD);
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
                super.game.sendConfirmMessage(player.getName(), "No components with resources available.");

                this.penaltyLine++;

                GameUpdateMessage update = super.game.createUpdateWithBuilder(
                        "PENALTY_COMPLETED",
                        "Penalty completed by " + player.getName() + ". New current penalty: "  + this.penaltyLine,
                        true,
                        null,
                        message -> {
                            message.addModelUpdate("penalty_line", this.penaltyLine);
                        }
                );

                super.game.sendModelUpdate(update);
                this.rebuildListOfPlayers();
                super.getGame().setInternalState(-1);
                this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
                this.game.getState().checkTurn();
                return;
            }

            System.out.println("Lista delle componenti HOLD con risorse:");
            super.game.sendConfirmMessage(player.getName(), "List of HOLD components with resources:");
            for (int i = 0; i < holdsWithResources.size(); i++) {
                ShipComponent hold = holdsWithResources.get(i);
                int[] cCoord = null;
                try {
                    cCoord = board.getComponentCoordinates(hold);
                } catch (Exception e) {
                    throw new Exception("Error in getting the coordinates of the component. Component not found");
                }
                System.out.println("[" + i + "] Posizione (" + cCoord[0] + ", " + cCoord[1] + ") - Risorse: " + hold.getResourceMap());
                super.game.sendConfirmMessage(player.getName(), "[" + i + "] Position (" + cCoord[0] + ", " + cCoord[1] + ") - Resources: " + hold.getResourceMap());
            }
            super.sendResourcesUpdate(player);

        }
    }

    /**
     * Applies a penalty to a player.
     *
     * @param player     the player to apply the penalty to
     * @param penalty    the penalty value
     * @param penaltyType the type of penalty to apply
     * @throws Exception if there is an error during penalty application
     */
    @Override
    public void applyPenalty(Player player, int penalty, PenaltyLine penaltyType) throws Exception{

        ShipBoard board = player.getShipBoard();

        // Check the type of the penalty
        switch (penaltyType) {

            case DAYLOSS:
                // Remove 'penalty' days of flight
                try {
                    System.out.println(player.getName() + " posizione attuale: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
                } catch (Exception e) {
                    throw new Exception("Rocket position not found");
                }
                this.getGame().getFlightBoard().moveRocket(player.getRocket(), -penalty);
                System.out.println(player.getName() + " perde " + penalty + " giorni di volo.");
                super.game.sendConfirmMessage(player.getName(), "You lose " + penalty + " days of flight.");
                try {
                    System.out.println(player.getName() + " posizione aggiornata: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
                } catch (Exception e) {
                    throw new Exception("Rocket position not found");
                }
                this.penaltyLine++;

                GameUpdateMessage update = super.game.createUpdateWithBuilder(
                        "PENALTY_COMPLETED",
                        "Penalty completed by " + player.getName() + ". New current penalty: "  + this.penaltyLine,
                        true,
                        null,
                        message -> {
                            message.addModelUpdate("penalty_line", this.penaltyLine);
                        }
                );

                super.game.sendModelUpdate(update);
                this.rebuildListOfPlayers();
                super.getGame().setInternalState(-1);
                this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
                this.game.getState().checkTurn();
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
                    throw new Exception("Player has no crew members");
                }

                // Print the list of cabins with crew members
                System.out.println("Lista delle cabine con equipaggio:");
                super.game.sendConfirmMessage(player.getName(), "List of cabins with crew members:");
                for (int i = 0; i < cabinsWithCrew.size(); i++) {
                    int[] cCoord = null;
                    try {
                        cCoord = board.getComponentCoordinates(cabinsWithCrew.get(i));
                    } catch (Exception e) {
                        throw new Exception("Error in getting the coordinates of the component. Component not found");
                    }
                    System.out.println("[" + i + "] Cabina in posizione (" + cCoord[0] + ", " + cCoord[1] + "): " + cabinsWithCrew.get(i).getInhabitants());
                    super.game.sendConfirmMessage(player.getName(), "[" + i + "] Cabin in posizione (" + cCoord[0] + ", " + cCoord[1] + "): " + cabinsWithCrew.get(i).getInhabitants());
                }
                super.sendCrewUpdate(player);
                super.getGame().setInternalState(2);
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
                    super.game.sendConfirmMessage(player.getName(), "No components with resources available.");

                    this.penaltyLine++;

                    update = super.game.createUpdateWithBuilder(
                            "PENALTY_COMPLETED",
                            "Penalty completed by " + player.getName() + ". New current penalty: "  + this.penaltyLine,
                            true,
                            null,
                            message -> {
                                message.addModelUpdate("penalty_line", this.penaltyLine);
                            }
                    );

                    super.game.sendModelUpdate(update);
                    this.rebuildListOfPlayers();
                    super.getGame().setInternalState(-1);
                    this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
                    this.game.getState().checkTurn();

                    break;
                }

                // Print the list of holds with resources
                System.out.println("Lista delle componenti HOLD con risorse:");
                super.game.sendConfirmMessage(player.getName(), "List of HOLD components with resources:");
                for (int i = 0; i < holdsWithResources.size(); i++) {
                    ShipComponent hold = holdsWithResources.get(i);
                    int[] cCoord = null;
                    try {
                        cCoord = board.getComponentCoordinates(hold);
                    } catch (Exception e) {
                        throw new Exception("Error in getting the coordinates of the component. Component not found");
                    }
                    System.out.println("[" + i + "] Posizione (" + cCoord[0] + ", " + cCoord[1] + ") - Risorse: " + hold.getResourceMap());
                    super.game.sendConfirmMessage(player.getName(), "[" + i + "] Position (" + cCoord[0] + ", " + cCoord[1] + ") - Resources: " + hold.getResourceMap());
                }
                super.sendResourcesUpdate(player);
                super.getGame().setInternalState(3);
                break;

            case SHOT:

                System.out.println("L'utente subirà i seguenti colpi:");
                super.game.sendConfirmMessage(player.getName(), "Player will suffer the following shots:");
                for (int i = 0; i < this.shotsList.size(); i++) {
                    Shot shot = this.getShotsList().get(i);
                    System.out.println("Colpo " + (i + 1) + ". Size: " + shot.getSize() + ", side: " + shot.getSide());
                    super.game.sendConfirmMessage(player.getName(), "Shot " + (i + 1) + ". Size: " + shot.getSize() + ", side: " + shot.getSide());
                }
                super.getGame().setInternalState(4);
                break;
            default:
                throw new Exception("Penalty type not recognized");
        }
    }

    /**
     * Removes a component from the player's shipboard.
     *
     * @param player    the player performing the action
     * @param shotIndex the index of the shot representing the component to remove
     * @throws Exception if the player is not the current player or if the shot index is out of bounds
     */
    @Override
    public void removeComponent(Player player, int shotIndex) throws Exception {
        if(player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player cannot perform the requested action");
        }
        if(shotIndex < 0 || shotIndex >= getShotsList().size()) {
            throw new Exception("Shot index out of bounds");
        }
        ShipBoard board = player.getShipBoard();
        Shot shot = getShotsList().get(shotIndex);
        Side shotSide = shot.getSide();

        if ((shotSide == Side.NORTH || shotSide == Side.SOUTH)) {
            try {
                board.removeComponentAtColumn(getShotsDirections(shotIndex), shotSide);
            } catch (Exception e) {
                throw new Exception("Error in removing the component");
            }
        } else {
            try {
                board.removeComponentAtRow(getShotsDirections(shotIndex), shotSide);
            } catch (Exception e) {
                throw new Exception("Error in removing the component");
            }
        }
        super.game.updateShipBoard(player);
        super.game.sendConfirmMessage(player.getName(), "The component hit by the shoot has been removed!");
        System.out.println("Il componente colpito è stato rimosso!");
    }

    /**
     * Performs a light shot, attempting to hit a component and potentially activating a shield.
     *
     * @param player    the player performing the action
     * @param shotIndex the index of the shot to perform
     * @return the ShipComponent that was hit, or null if no component was hit
     * @throws Exception if the player is not the current player or if the shot index is out of bounds
     */
    @Override
    public ShipComponent lightShot(Player player, int shotIndex) throws Exception {
        if(player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player cannot perform the requested action");
        }
        if(shotIndex < 0 || shotIndex >= getShotsList().size())
        {
            throw new Exception("Shot index out of bounds");
        }
        ShipBoard board = player.getShipBoard();
        Shot shot = getShotsList().get(shotIndex);
        Side shotSide = shot.getSide();
        List<int[]> playerShields = board.getAllCoordinates(ShipComponentType.SHIELD);

        for (int[] coord : playerShields) {
            ShipComponent shield = board.getComponent(coord[0], coord[1]);

            if (shield.isSideProtected(shotSide) && board.getTotalBattery() > 0) {
                System.out.println("Scudo trovato in posizione (" + coord[0] + ", " + coord[1] + ")");
                super.game.sendConfirmMessage(player.getName(), "Shield foundend in position: " + coord[0] + ", " + coord[1]);
                super.getGame().setInternalState(5);
                return shield;
            }
        }
        removeComponent(player, shotIndex);
        return null;
    }

    /**
     * Activates a shield to block an incoming shot.
     *
     * @param player the player activating the shield
     * @param x      the x coordinate of the shield
     * @param y      the y coordinate of the shield
     * @throws Exception if the action is invalid or an error occurs during shield activation
     */
    @Override
    public void activateShield(Player player, int x, int y) throws Exception{
        if (super.getGame().getInternalState() != 5 || !super.getGame().getCurrentCard().getName().equals("WarZone")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        ShipBoard board = player.getShipBoard();
        Shot shot = getShotsList().get(shotIndex);
        Side shotSide = shot.getSide();
        ShipComponent shield;

        if(player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }
        try {
            shield = board.getComponent(x, y);
        } catch (Exception e) {
            throw new Exception("Error in getting the selected shield");
        }
        if(player.getShipBoard().getAllComponents(ShipComponentType.SHIELD).contains(shield) == false)
        {
            throw new Exception("The selected shield is not in the player's shipboard");
        }
        if (shield.getType() != ShipComponentType.SHIELD) {
            throw new Exception("The selected component is not a shield");
        }
        // if the shot is heavy
        if (shot.getSize()>=1){
            throw new Exception("Heavy shot, the shield cannot block it");
        }

        super.getGame().setInternalState(6);
        // if shot is in the right direction
        if (shield.isSideProtected(shotSide) && board.getTotalBattery() > 0) {
            try {
                // the shield is activated, nothing happens
                System.out.println("Il colpo è stato bloccato!");
                super.game.sendConfirmMessage(player.getName(), "The shot has been blocked by the shield!");
                shotIndex++;
                if (shotIndex == getShotsList().size()) {
                    this.penaltyLine++;

                    GameUpdateMessage update = super.game.createUpdateWithBuilder(
                            "PENALTY_COMPLETED",
                            "Penalty completed by " + player.getName() + ". New current penalty: "  + this.penaltyLine,
                            true,
                            null,
                            message -> {
                                message.addModelUpdate("penalty_line", this.penaltyLine);
                            }
                    );

                    super.game.sendModelUpdate(update);
                    super.getGame().setInternalState(-1);
                    // the state "CHECK_TURN" is set in the "removeBattery" method in the "Card" class
                }
                super.activate();

            } catch (Exception e) {
                // shield is not activated, the component is removed
                throw new Exception(e);
            }
        } else {
            System.out.println("Lo scudo selezionato non protegge la direzione del colpo");
            super.game.sendConfirmMessage(player.getName(), "The selected shield does not protect the shot direction");
            super.getGame().setInternalState(5);
        }
    }

    /**
     * Declines the activation of a shield.
     *
     * @param player the player declining the shield activation
     * @throws Exception if the action is invalid or an error occurs during shield declination
     */
    @Override
    public void declineShield(Player player) throws Exception {
        if (super.getGame().getInternalState() != 5 || !super.getGame().getCurrentCard().getName().equals("WarZone")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }

        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player cannot execute the requested action");
        }
        System.out.println("Hai rifiutato l'attivazione dello scudo'");
        super.game.sendConfirmMessage(player.getName(), "You have refused to activate the shield");

        removeComponent(player, shotIndex);

        shotIndex++;
        if(shotIndex == getShotsList().size()){
            shotIndex = 0;
            this.penaltyLine++;

            GameUpdateMessage update = super.game.createUpdateWithBuilder(
                    "PENALTY_COMPLETED",
                    "Penalty completed by " + player.getName() + ". New current penalty: "  + this.penaltyLine,
                    true,
                    null,
                    message -> {
                        message.addModelUpdate("penalty_line", this.penaltyLine);
                    }
            );

            super.game.sendModelUpdate(update);
            this.rebuildListOfPlayers();
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
        else {
            super.getGame().setInternalState(6);
        }
    }

    /**
     * Rolls the dice for a shot to determine its direction.
     *
     * @param player the player performing the action
     * @param dice   the dice to roll
     * @throws Exception if the action is invalid or an error occurs during dice rolling
     */
    @Override
    public void rollShotDice(Player player, Dice dice) throws Exception{
        if (super.getGame().getInternalState() != 4 || !super.getGame().getCurrentCard().getName().equals("WarZone")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        if(numDicesRolled > getShotsList().size()) {
            throw new Exception("You have already rolled the dice for all the shots");
        }
        if(shotIndex < 0 || shotIndex >= getShotsList().size()) {
            throw new Exception("Shot index out of bounds");
        }
        ShipBoard board = player.getShipBoard();
        Shot shot = getShotsList().get(shotIndex);
        Side shotSide = shot.getSide();
        setShotsDirections(dice.rollTheDice() + dice.rollTheDice());

        GameUpdateMessage update = super.game.createUpdateWithBuilder(
                "SHOT_DIRECTION",
                "New shot direction. Dice rolled: " + numDicesRolled,
                false,
                player.getName(),
                message -> {
                    message.addModelUpdate("shots_direction", this.shotsDirections);
                }
        );

        super.game.sendModelUpdate(update);
        this.numDicesRolled++;

        if (shotSide == Side.NORTH || shotSide == Side.SOUTH) {
            setValidShots(board.isValidCoordinates(getShotsDirections(shotIndex), -1));
        } else {
            setValidShots(board.isValidCoordinates(-1, getShotsDirections(shotIndex)));
        }
        if(numDicesRolled == getShotsList().size()) {
            super.getGame().setInternalState(6);
            shotIndex = 0;
            update = super.game.createUpdateWithBuilder(
                    "DICES_ROLLED",
                    "All dices rolled, now you can apply the effect",
                    false,
                    player.getName(),
                    message -> {
                        message.addModelUpdate("shot_index", this.shotIndex);
                    }
            );
        }
        else
        {
            shotIndex++;
        }
    }

    /**
     * Applies the effect of the War Zone card to the current player.
     *
     * @param player the current player
     * @throws Exception if the action is invalid or an error occurs during effect application
     */
    @Override
    public void applyEffect(Player player) throws Exception{
        if (super.getGame().getInternalState() != 6 || !super.getGame().getCurrentCard().getName().equals("WarZone")
                || this.game.getStatesMap().get("TURN") != this.game.getState()){
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }

        ShipBoard board = player.getShipBoard();
        Shot shot = getShotsList().get(shotIndex);
        Side shotSide = shot.getSide();

        if (getValidShots(shotIndex)) {
            if (((shotSide == Side.NORTH || shotSide == Side.SOUTH) && !board.isUsableCoordinates(getShotsDirections(shotIndex), -1))
                    || ((shotSide == Side.EAST || shotSide == Side.WEST) && !board.isUsableCoordinates(-1, getShotsDirections(shotIndex)))) {

                System.out.println("La cannonata punterà in " + getShotsDirections(shotIndex) + " direzione " + shotSide);
                super.game.sendConfirmMessage(player.getName(), "Shot will hit in " + getShotsDirections(shotIndex) + ", direction " + shotSide);

                if(shot.getSize() < 1){
                    ShipComponent shield = lightShot(player, shotIndex);
                    if(shield != null){
                        super.getGame().setInternalState(5);
                        return;
                    }
                }else{
                    System.out.println("Cannonata pesante! Non puo essere difesa!");
                    super.game.sendConfirmMessage(player.getName(), "Heavy shot! Cannot be defended!");
                    removeComponent(player, shotIndex);
                }

            } else {
                System.out.println("La cannonata non ha fatto danni: non avevi nessun componente in quella direzione!");
                super.game.sendConfirmMessage(player.getName(), "No damage from the shot: no components in that direction");
            }
        }else{
            System.out.println("La cannonata ti ha mancato, che fortuna!");
            super.game.sendConfirmMessage(player.getName(), "Shot missed you, what a luck!");
        }

        shotIndex++;
        if(shotIndex == getShotsList().size()){
            shotIndex = 0;
            this.penaltyLine++;

            GameUpdateMessage update = super.game.createUpdateWithBuilder(
                    "PENALTY_COMPLETED",
                    "Penalty completed by " + player.getName() + ". New current penalty: "  + this.penaltyLine,
                    true,
                    null,
                    message -> {
                        message.addModelUpdate("penalty_line", this.penaltyLine);
                    }
            );

            super.game.sendModelUpdate(update);
            this.rebuildListOfPlayers();
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }

        GameUpdateMessage update = super.game.createUpdateWithBuilder(
                "SHOT_COMPLETED",
                "Shot completed, now you can go on",
                false,
                player.getName(),
                message -> {
                    message.addModelUpdate("shot_index", this.shotIndex);
                }
        );

        super.game.sendModelUpdate(update);
    }

    /**
     * Sets the validity of a shot.
     *
     * @param value the validity value to set
     */
    @Override
    public void setValidShots(boolean value){
        this.validShots.add(value);
    }

    /**
     * Sets the direction of a shot.
     *
     * @param value the direction value to set
     */
    @Override
    public void setShotsDirections(int value){
        this.shotsDirections.add(value);
    }

    /**
     * Gets the validity of a shot.
     *
     * @param index the index of the shot
     * @return the validity of the shot
     */
    @Override
    public boolean getValidShots(int index){
        return validShots.get(index);
    }

    /**
     * Gets the direction of a shot.
     *
     * @param index the index of the shot
     * @return the direction of the shot
     */
    @Override
    public int getShotsDirections(int index){
        return shotsDirections.get(index);
    }

    /**
     * Applies the effect of the card.
     *
     * @throws Exception if an error occurs during effect application
     */
    @Override
    public void applyEffectCard() throws Exception{
        try {
            this.applyCardPenalty(this.penaltyLine);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Rebuilds the list of players based on the game state.
     */
    @Override
    protected void rebuildListOfPlayers() {

        // Create a list of rockets
        Map<Rocket, Integer> usersPositions = super.getGame().getFlightBoard().getRocketsPositions();
        List<Rocket> rockets = new ArrayList<>(usersPositions.keySet());

        // Order the rockets by lap, first, and position, secondly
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

        // Build a list of players ordered by the rockets' order
        List<Player> orderedPlayers = new ArrayList<>();
        for (Rocket rocket : rockets) {
            orderedPlayers.add(rocket.getPlayer());
        }

        super.getGame().setCurrentPlayer(orderedPlayers.getFirst());
        orderedPlayers.removeFirst();
        super.game.setPlayerRankingBeforeDrawing(orderedPlayers);
    }
}