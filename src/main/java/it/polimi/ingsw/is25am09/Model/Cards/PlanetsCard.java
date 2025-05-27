package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.Planet;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;
import java.util.*;

/**
 * Represents a Planets card in the game.
 * <p>
 * Manages the logic for landing on planets, resource transfer, and player interactions during a planet event.
 * Handles state transitions, planet selection, and effect application for each planet action.
 */
public class PlanetsCard extends Card {
    private Map<Planet, Player> planetsMap;
    private Planet selectedPlanet;

    /**
     * Constructs a PlanetsCard instance.
     *
     * @param name the name of the card
     * @param dayToUse the day value used for actions
     * @param usableOnce indicates if the card can be used only once
     * @param game the current game instance
     * @param level the card level
     * @param path the image path for the card
     */
    public PlanetsCard(String name, int dayToUse, boolean usableOnce, Game game, int level, String path) {
        super(name, dayToUse, usableOnce, game, level, path);
        this.planetsMap = new LinkedHashMap<>();
        this.selectedPlanet = null;
    }

    /**
     * Returns a map of card-specific parameters for serialization or UI.
     * @return a map with planets map data
     */
    @Override
    public Map<String, Object> getCardSpecificParameters() {
        Map<String, Object> params = new HashMap<>();
        // Nota: la planetsMap viene aggiornata durante il gioco, non all'inizio
        params.put("planetsMap", new HashMap<>());
        return params;
    }

    /**
     * Returns the type of this card.
     * @return the card type string
     */
    @Override
    public String getCardType() {
        return "PLANETS";
    }

    /**
     * Returns a string with details specific to this card type.
     * @return details string
     */
    @Override
    public String getTypeSpecificDetails() {
        return "Type: " + getCardType() + "\n";
    }

    /**
     * Retrieves a planet by its index.
     * @param index the index of the planet
     * @return the Planet at the given index
     * @throws Exception if the provided index is invalid
     */
    @Override
    public Planet getPlanetByIndex(int index) throws Exception {
        List<Planet> planetList = new ArrayList<>(planetsMap.keySet());
        if (index < 0 || index >= planetList.size()) {
            throw new Exception("Invalid planet index");
        }
        return planetList.get(index);
    }

    /**
     * Sets the map of planets and their associated players.
     * @param planetsMap the map of Planet to Player
     */
    @Override
    public void setPlanetsMap(Map<Planet, Player> planetsMap) {
        this.planetsMap = planetsMap;
    }

    /**
     * Retrieves the current map of planets and players.
     * @return the map of Planet to Player
     */
    @Override
    public Map<Planet, Player> getPlanetsMap() {
        return planetsMap;
    }

    /**
     * Checks if the specified planet is occupied.
     * @param planet the planet to check
     * @return the Player occupying the planet, or null if the planet is free
     */
    @Override
    public Player isBusy(Planet planet) {
        return planetsMap.get(planet);
    }

    /**
     * Creates a map with planet indices as keys and player names (or "free") as values.
     * @return Map<String, String> where key is planet index and value is player name or "free"
     */
    private Map<String, String> planetsMapUpdate() {
        Map<String, String> planetsUpdate = new HashMap<>();
        List<Planet> planetList = new ArrayList<>(planetsMap.keySet());

        for (int i = 0; i < planetList.size(); i++) {
            Planet planet = planetList.get(i);
            Player occupyingPlayer = this.isBusy(planet);

            String status = (occupyingPlayer != null) ? occupyingPlayer.getName() : "free";
            planetsUpdate.put(String.valueOf(i), status);
        }

        return planetsUpdate;
    }

    /**
     * Displays the list of planets along with their status (occupied or free) and instructions for selection.
     */
    @Override
    public void showPlanet() {
        List<Planet> planetList = new ArrayList<>(planetsMap.keySet());
        for (int i = 0; i < planetList.size(); i++) {
            Planet p = planetList.get(i);
            String status = (this.isBusy(p) != null) ? " (occupato da " + planetsMap.get(p).getName() + ")" : " (libero)";
            System.out.println(i + " - " + status);
            super.game.sendConfirmMessage(super.game.getCurrentPlayer().getName(), "Planet: " + i + " - " + status);
        }
        super.game.sendConfirmMessage(super.game.getCurrentPlayer().getName(), "To land on a planet, enter the corresponding index");
        System.out.println("\nPer atterrare su un pianeta inserire l\\'indice corrispettivo");



        GameUpdateMessage update = this.game.createUpdateWithBuilder(
                "PLANETS_LIST",
                "List of available planets",
                true,
                null,
                message -> {
                    message.addModelUpdate("planets_list", this.planetsMapUpdate());
                }
        );

        this.game.sendModelUpdate(update);
    }

    /**
     * Allows the current player to choose a planet to land on. Validates selection, assigns the player, updates rocket position, and prepares for resource transfer.
     * @param player the current player
     * @param planetIndex the index of the chosen planet
     * @throws Exception if action conditions are not met or if the planet is occupied
     */
    @Override
    public void choosePlanet(Player player, int planetIndex) throws Exception {
        if (super.getGame().getInternalState() != 0 || !super.getGame().getCurrentCard().getName().equals("Planets")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }

        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player is not the current player");
        }

        Planet selectedPlanet = getPlanetByIndex(planetIndex);

        if (this.isBusy(selectedPlanet) != null) {
            throw new Exception("The selected planet is already occupied by another player");
        }

        planetsMap.put(selectedPlanet, player);
        this.selectedPlanet = selectedPlanet;

        try {
            System.out.println(player.getName() + " sta per atterrare sul pianeta " + planetIndex
                    + ", posizione attuale: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
            super.game.sendConfirmBroadcast(player.getName() + " is about to land on planet " + planetIndex);
        } catch (Exception e) {
            throw new Exception("Rocket position not found");
        }

        this.getGame().getFlightBoard().moveRocket(player.getRocket(), -this.getDayToUse());
        try {
            System.out.println("Atterraggio completato! Nuova posizione: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
        } catch (Exception e) {
            throw new Exception("Rocket position not found");
        }

        System.out.println("Procedi con lo scarico e il carico delle merci.");
        super.game.sendConfirmMessage(player.getName(), " Go on with unloading and loading resources.");
        super.checkAvailableResources(selectedPlanet.getResourceMap());
        super.sendResourcesUpdate(player);
        super.getGame().setInternalState(2);
    }

    /**
     * Allows the player to decline landing on any planet. Resets selection, updates game state, and notifies the decline action.
     * @param player the current player
     * @throws Exception if action conditions are not met
     */
    @Override
    public void decline(Player player) throws Exception {
        if (super.getGame().getInternalState() != 0 || !super.getGame().getCurrentCard().getName().equals("Planets")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player is not the current player");
        }
        super.game.sendConfirmBroadcast(player.getName() + " has decided to decline landing on any planet.");
        System.out.println(player.getName() + " ha deciso di non atterrare su nessun pianeta.");
        super.getGame().setInternalState(-1);
        this.selectedPlanet = null;
        this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
        this.game.getState().checkTurn();
    }

    /**
     * Returns the resource map for the selected planet.
     * @return the resource map
     */
    public Map<ResourceType, Integer> getResourceMap() {
        return this.selectedPlanet.getResourceMap();
    }

    /**
     * Removes resources from the player's component and adds them to the planet.
     * @param x the x-coordinate of the ship component
     * @param y the y-coordinate of the ship component
     * @param resourceType the type of resource
     * @param quantity the number of resources to remove
     * @param player the current player
     * @throws Exception if action conditions are not met or resource removal fails
     */
    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        if (super.getGame().getInternalState() != 2 || !super.getGame().getCurrentCard().getName().equals("Planets")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer()) {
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

        if (this.selectedPlanet == null) {
            throw new Exception("Player not found on any planet");
        }

        super.getGame().addResources(resourceType, quantity);
        Planet selected = this.selectedPlanet;
        selected.addResources(resourceType, quantity);
        super.game.updateShipBoard(player);
        super.sendResourcesUpdate(player);
    }

    /**
     * Adds resources from the planet to the player's component.
     * @param x the x-coordinate of the ship component
     * @param y the y-coordinate of the ship component
     * @param resourceType the type of resource
     * @param quantity the number of resources to add
     * @param player the current player
     * @throws Exception if action conditions are not met or resource addition fails
     */
    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        if (super.getGame().getInternalState() != 2 || !super.getGame().getCurrentCard().getName().equals("Planets")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player is not the current player");
        }
        ShipComponent selectedComponent;

        try {
            selectedComponent = super.getGame().getCurrentPlayer().getShipBoard().getComponent(x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }

        if (selectedComponent == null || selectedComponent.getType() != ShipComponentType.HOLD) {
            throw new Exception("Cannot add resources to a non-hold component");
        }

        if (!selectedComponent.isSpecial() && resourceType == ResourceType.RED) {
            throw new Exception("Cannot add red resources to a non-special component");
        }

        try {
            selectedComponent.addResources(resourceType, quantity);
        } catch (Exception e) {
            throw new Exception(e);
        }

        if (this.selectedPlanet == null) {
            throw new Exception("Player not found on any planet");
        }
        super.getGame().removeResources(resourceType, quantity);
        Planet selected = this.selectedPlanet;
        selected.removeResources(resourceType, quantity);
        super.game.updateShipBoard(player);
        super.sendResourcesUpdate(player);
    }

    /**
     * Stops the effect of the Planets card, resetting planet selection and updating the game state.
     * @param player the current player
     * @throws Exception if action conditions are not met
     */
    @Override
    public void stopEffect(Player player) throws Exception {
        if (super.getGame().getInternalState() != 2 || !super.getGame().getCurrentCard().getName().equals("Planets")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player is not the current player");
        }
        super.getGame().setInternalState(-1);
        this.selectedPlanet = null;
        System.out.println(player.getName() + " ha deciso di interrompere l'effetto del pianeta.");
        this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
        this.game.getState().checkTurn();
    }

    /**
     * Applies the effect of the Planets card by showing available planets. Wraps the showPlanet call in a try/catch block to handle exceptions.
     */
    @Override
    public void applyEffectCard() {
        try {
            this.showPlanet();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}