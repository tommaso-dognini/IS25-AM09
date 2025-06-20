package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents an Abandoned Station card in the Galaxy Trucker game.
 * This card allows players to gain resources by providing crew members.
 * 
 * When encountering an abandoned station, players can choose to explore it
 * if they have enough crew members. The station requires a minimum number
 * of crew members to operate, and in return provides various resources
 * that players can add to their ship.
 * 
 * Unlike the Abandoned Ship card, this card requires crew presence rather
 * than crew sacrifice, and provides resources instead of cosmic credits.
 * 
 * @author Galaxy Trucker Team
 * @version 1.0
 */
public class AbandonedStationCard extends Card {
    private final int crewNumberNeeded;
    private Map<ResourceType, Integer> resources;

    /**
     * Instantiates a new Abandoned station card.
     *
     * @param name             the name
     * @param dayToUse         the day to use
     * @param usableOnce       the usable once
     * @param game             the game
     * @param level            the level
     * @param path             the path
     * @param crewNumberNeeded the crew number needed
     * @param resources        the resources
     */
    public AbandonedStationCard(String name, int dayToUse, boolean usableOnce, Game game, int level, String path,
                                int crewNumberNeeded, Map<ResourceType, Integer> resources) {
        super(name, dayToUse, usableOnce, game, level, path);
        this.crewNumberNeeded = crewNumberNeeded;
        this.resources = resources;
    }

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

    @Override
    public String getCardType() {
        return "ABANDONED_STATION";
    }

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

    @Override
    public int getCrewNumberNeeded() {
        return crewNumberNeeded;
    }

    @Override
    public int getResourceQuantity(ResourceType resourceType) {
        return resources.get(resourceType);
    }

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

    public Map<ResourceType, Integer> getResourceMap() {
        return resources;
    }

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