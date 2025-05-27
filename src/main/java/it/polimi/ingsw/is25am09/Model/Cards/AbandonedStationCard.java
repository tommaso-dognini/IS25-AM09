package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;

import java.util.HashMap;
import java.util.Map;

/**
 * The {@code AbandonedStationCard} class models a card for the abandoned station event in the game.
 * <p>
 * Handles crew requirements, resource management, and player actions for accepting or declining the card.
 * Provides logic for resource transfer, effect application, and state transitions.
 *
 * @see Card
 * @see Game
 * @see Player
 */
public class AbandonedStationCard extends Card {
    private final int crewNumberNeeded;
    private Map<ResourceType, Integer> resources;

    /**
     * Constructs an AbandonedStationCard with the specified parameters.
     *
     * @param name             the name of the card
     * @param dayToUse         the day when the card is to be used
     * @param usableOnce       whether the card can be used only once
     * @param game             the game instance
     * @param level            the level of the card
     * @param path             the image path for the card
     * @param crewNumberNeeded the number of crew members required to accept the card
     * @param resources        the map of resources available on the card
     */
    public AbandonedStationCard(String name, int dayToUse, boolean usableOnce, Game game, int level, String path,
                                int crewNumberNeeded, Map<ResourceType, Integer> resources) {
        super(name, dayToUse, usableOnce, game, level, path);
        this.crewNumberNeeded = crewNumberNeeded;
        this.resources = resources;
    }

    /**
     * Returns a map of card-specific parameters for serialization or UI.
     * @return a map with crew number needed and resources
     */
    @Override
    public Map<String, Object> getCardSpecificParameters() {
        Map<String, Object> params = new HashMap<>();
        params.put("crew_number_needed", getCrewNumberNeeded());

        // Converti le risorse in map serializabile
        Map<String, Integer> resourcesMap = new HashMap<>();
        for (ResourceType type : ResourceType.values()) {
            int quantity = getResourceQuantity(type);
            if (quantity > 0) {
                resourcesMap.put(type.toString(), quantity);
            }
        }
        params.put("resources", resourcesMap);
        return params;
    }

    /**
     * Returns the type of this card.
     * @return the card type string
     */
    @Override
    public String getCardType() {
        return "ABANDONED_STATION";
    }

    /**
     * Returns a string with details specific to this card type.
     * @return details string
     */
    @Override
    public String getTypeSpecificDetails() {
        StringBuilder details = new StringBuilder();
        details.append("Type: ").append(getCardType()).append("\n");
        details.append("Crew needed: ").append(getCrewNumberNeeded()).append("\n");

        // Aggiungi le risorse
        for (ResourceType type : ResourceType.values()) {
            int quantity = getResourceQuantity(type);
            if (quantity > 0) {
                details.append(type).append(": ").append(quantity).append("\n");
            }
        }
        return details.toString();
    }

    /**
     * Retrieves the number of crew members needed to accept the card.
     * @return the required crew number
     */
    @Override
    public int getCrewNumberNeeded() {
        return crewNumberNeeded;
    }

    /**
     * Retrieves the quantity of a specified resource.
     * @param resourceType the type of resource
     * @return the quantity of the resource
     */
    @Override
    public int getResourceQuantity(ResourceType resourceType) {
        return resources.get(resourceType);
    }

    /**
     * Processes the acceptance of the card by the current player. Verifies state, checks resources, and sets internal state.
     * @param player the player accepting the card
     * @throws Exception if the action is invalid or the player is not the current player
     */
    @Override
    public void accept(Player player) throws Exception {
        if (super.getGame().getInternalState() != 0 || !super.getGame().getCurrentCard().getName().equals("AbandonedStation")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot execute the requested action");
        }
        System.out.println("Hai accettato la carta");
        super.game.sendConfirmMessage(player.getName(), "You have accepted the card");

        // Check the available resources
        super.checkAvailableResources(this.resources);
        super.getGame().setInternalState(1);
    }

    /**
     * Stops the effect of the card, moves the player's rocket, and resets the internal game state.
     * @param player the player stopping the effect of the card
     * @throws Exception if the action is invalid or if rocket position retrieval fails
     */
    @Override
    public void stopEffect(Player player) throws Exception {
        if (super.getGame().getInternalState() != 1 || !super.getGame().getCurrentCard().getName().equals("AbandonedStation")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot execute the requested action");
        }

        // Check if the card is usable once
        if (this.usableOnce) {
            this.setUsed();
        }

        // Move player's rocket
        try {
            System.out.println("Posizione attuale: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
        } catch (Exception e) {
            throw new Exception("Rocket position not found");
        }

        this.getGame().getFlightBoard().moveRocket(player.getRocket(), -this.dayToUse);

        try {
            System.out.println("Nuova posizione: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
        } catch (Exception e) {
            throw new Exception("Rocket position not found");
        }
        super.getGame().setInternalState(-1);
        this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
        this.game.getState().checkTurn();
    }

    /**
     * Processes the decline of the card by the current player.
     * @param player the player declining the card
     * @throws Exception if the action is invalid or the player is not the current player
     */
    @Override
    public void decline(Player player) throws Exception {
        if (super.getGame().getInternalState() != 0 || !super.getGame().getCurrentCard().getName().equals("AbandonedStation")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }

        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot execute the requested action");
        }
        System.out.println("Hai rifiutato la carta");
        super.game.sendConfirmMessage(player.getName(), "You have declined the card");
        super.getGame().setInternalState(-1);
        this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
        this.game.getState().checkTurn();
    }

    /**
     * Checks if the current player has enough crew members to accept the card.
     * @param player the player to be checked
     * @return true if the player meets the required crew number, false otherwise
     * @throws Exception if the player is not the current player
     */
    @Override
    public boolean checkRequest(Player player) throws Exception {
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot execute the requested action");
        }
        // Check if the player has enough crew members to accept the card
        if (player.getShipBoard().getNumTotalInhabitants() >= crewNumberNeeded) {
            sendResourcesUpdate(player);
            return true;
        } else {
            System.out.println("You don't have enough crew members to accept the card");
            super.game.sendConfirmMessage(player.getName(), "You don't have enough crew members to accept the card");
            this.decline(player);
            return false;
        }
    }

    /**
     * Returns the map of resources for this card.
     * @return the resource map
     */
    public Map<ResourceType, Integer> getResourceMap() {
        return resources;
    }

    /**
     * Removes resources from a specified hold component and updates the card's resource map.
     * @param x             the x coordinate of the component
     * @param y             the y coordinate of the component
     * @param resourceType  the type of resource to be removed
     * @param quantity      the quantity of the resource to remove
     * @param player        the player performing the action
     * @throws Exception if the action is invalid or removal fails
     */
    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        if (super.getGame().getInternalState() != 1 || !super.getGame().getCurrentCard().getName().equals("AbandonedStation")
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

        super.getGame().addResources(resourceType, quantity);
        if (!resources.containsKey(resourceType)) {
            resources.put(resourceType, quantity);
        } else {
            resources.put(resourceType, resources.get(resourceType) + quantity);
        }
        super.game.updateShipBoard(player);
        super.sendResourcesUpdate(player);
    }

    /**
     * Adds resources to a specified hold component by removing them from the card.
     * @param x             the x coordinate of the component
     * @param y             the y coordinate of the component
     * @param resourceType  the type of resource to be added
     * @param quantity      the quantity of the resource to add
     * @param player        the player performing the action
     * @throws Exception if the action is invalid or addition fails
     */
    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        ShipComponent selectedComponent;
        if (super.getGame().getInternalState() != 1 || !super.getGame().getCurrentCard().getName().equals("AbandonedStation")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player is not the current player");
        }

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

        if (!resources.containsKey(resourceType) || resources.get(resourceType) < quantity) {
            throw new Exception("Not enough resources to add");
        }

        try {
            super.getGame().removeResources(resourceType, quantity);
            resources.put(resourceType, resources.get(resourceType) - quantity);
        } catch (Exception e) {
            throw new Exception("Not enough resources to add");
        }
        try {
            selectedComponent.addResources(resourceType, quantity);
        } catch (Exception e) {
            throw new Exception(e);
        }
        super.game.updateShipBoard(player);
        super.sendResourcesUpdate(player);
    }

    /**
     * Applies the effect of the card by verifying the player's request.
     * @throws Exception if the verification fails
     */
    @Override
    public void applyEffectCard() throws Exception {
        boolean check;
        try {
            check = this.checkRequest(super.getGame().getCurrentPlayer());
        } catch (Exception e) {
            throw new Exception(e);
        }
        if (check) {
            super.getGame().setInternalState(0);
        }
    }
}