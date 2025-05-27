package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a Smugglers card in the game.
 * <p>
 * Handles the logic for attacking, resource removal and addition, penalty management, and player interactions during a smugglers event.
 * Manages state transitions, resource and battery removal, and effect application for each smugglers action.
 */
public class SmugglersCard extends Card {
    private final int penaltyPoints;
    private final int firePower;
    private Map<ResourceType, Integer> reward;
    private boolean defeated;
    private ResourceType rarest;
    private int remainingToRemove;

    /**
     * Constructs a new SmugglersCard.
     *
     * @param name Name of the card
     * @param dayToUse Days to use the card
     * @param usableOnce Whether the card is usable only once
     * @param game Associated game instance
     * @param level Level of the card
     * @param path the image path for the card
     * @param penaltyPoints Penalty points associated with the card
     * @param firePower Fire power required to defeat the opponent
     * @param reward Map of reward resources
     */
    public SmugglersCard(String name, int dayToUse, boolean usableOnce, Game game, int level, String path,
                         int penaltyPoints, int firePower, Map<ResourceType, Integer> reward) {
        super(name, dayToUse, usableOnce, game, level, path);
        this.penaltyPoints = penaltyPoints;
        this.firePower = firePower;
        this.reward = reward;
        this.defeated = false;
        this.remainingToRemove = penaltyPoints;
    }

    /**
     * Returns a map of card-specific parameters for serialization or UI.
     * @return a map with penalty points, fire power, and reward data
     */
    @Override
    public Map<String, Object> getCardSpecificParameters() {
        Map<String, Object> params = new HashMap<>();
        params.put("penalty_points", getPenaltyPoints());
        params.put("fire_power", getFirePower());
        params.put("reward", getReward());
        // rarest viene aggiornato durante il gioco, non all'inizio
        return params;
    }

    /**
     * Returns the type of this card.
     * @return the card type string
     */
    @Override
    public String getCardType() {
        return "SMUGGLERS";
    }

    /**
     * Returns a string with details specific to this card type.
     * @return details string
     */
    @Override
    public String getTypeSpecificDetails() {
        StringBuilder details = new StringBuilder();
        details.append("Type: ").append(getCardType()).append("\n");
        details.append("Penalty points: ").append(getPenaltyPoints()).append("\n");
        details.append("Fire power: ").append(getFirePower()).append("\n");
        details.append("Reward: ").append(getReward()).append("\n");
        return details.toString();
    }

    /**
     * Returns the penalty points of the card.
     * @return penalty points
     */
    @Override
    public int getPenaltyPoints() {
        return penaltyPoints;
    }

    /**
     * Returns the fire power of the card.
     * @return fire power
     */
    @Override
    public int getFirePower() {
        return firePower;
    }

    /**
     * Returns the reward map.
     * @return map of reward resources
     */
    @Override
    public Map<ResourceType, Integer> getReward() {
        return reward;
    }

    /**
     * Sets the reward map.
     * @param reward map of reward resources
     */
    @Override
    public void setReward(Map<ResourceType, Integer> reward) {
        this.reward = reward;
    }

    /**
     * Indicates whether the smugglers have been defeated.
     * @return true if defeated, false otherwise
     */
    @Override
    public boolean getDefeated() {
        return defeated;
    }

    /**
     * Marks the smugglers as defeated.
     */
    @Override
    public void setDefeated() {
        this.defeated = true;
    }

    /**
     * Returns the remaining number of resources to remove.
     * @return remaining amount to remove
     */
    @Override
    public int getRemainingToRemove() {
        return remainingToRemove;
    }

    /**
     * Sets the remaining number of resources to remove.
     * @param remainingToRemove the remaining amount to remove
     */
    @Override
    public void setRemainingToRemove(int remainingToRemove) {
        this.remainingToRemove = remainingToRemove;
    }

    /**
     * Returns the rarest resource type.
     * @return the rarest resource type
     */
    @Override
    public ResourceType getRarest() {
        return rarest;
    }

    /**
     * Sets the rarest resource type.
     * @param rarest the rarest resource type
     */
    @Override
    public void setRarest(ResourceType rarest) {
        this.rarest = rarest;
    }

    /**
     * Accepts the card effect for the current player. Moves the rocket backward and checks available resources.
     * @param player the player accepting the effect
     * @throws Exception if the action is invalid
     */
    @Override
    public void accept(Player player) throws Exception {
        if (super.getGame().getInternalState() != 1 || !super.getGame().getCurrentCard().getName().equals("Smugglers")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }

        if (!this.defeated) {
            throw new Exception("Not defeated yet");
        }

        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The player selected cannot execute the requested action");
        }

        this.getGame().getFlightBoard().moveRocket(player.getRocket(), -getDayToUse());
        super.checkAvailableResources(this.reward);
        super.sendResourcesUpdate(player);
        super.getGame().setInternalState(4);
    }

    /**
     * Declines the card effect for the current player. Updates the internal state and game turn accordingly.
     * @param player the player declining the effect
     * @throws Exception if the action is invalid
     */
    @Override
    public void decline(Player player) throws Exception {
        if (super.getGame().getInternalState() != 1 || !super.getGame().getCurrentCard().getName().equals("Smugglers")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }

        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot execute the requested action");
        }
        System.out.println("Hai rifiutato la carta");
        super.getGame().setInternalState(-1);
        this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
        this.game.getState().checkTurn();
    }

    /**
     * Processes the attack result. If fire power is greater, marks as defeated and updates state; if less, calls loseResources; if equal, ends the turn.
     * @param player the current player attacking
     * @throws Exception if the action is invalid
     */
    @Override
    public void attackResult(Player player) throws Exception {
        if (super.getGame().getInternalState() != 0 || !super.getGame().getCurrentCard().getName().equals("Smugglers")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        double totalFirePower = super.getFireOrCannonPower();
        System.out.println("Potenza di fuoco complessiva: " + totalFirePower);
        super.game.sendConfirmMessage(player.getName(), "Total fire power: " + totalFirePower);
        if (totalFirePower > getFirePower()) {
            super.game.sendConfirmMessage(player.getName(), "You defeated the opponent!");
            System.out.println("Hai sconfitto l'avversario!");
            super.getGame().setInternalState(1);
            this.defeated = true;
        } else if (totalFirePower < getFirePower()) {
            super.game.sendConfirmMessage(player.getName(), "You did not defeat the opponent!");
            System.out.println("Non hai sconfitto l'avversario!");
            try {
                loseResources(player);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else {
            System.out.println("Pareggio!");
            super.game.sendConfirmMessage(player.getName(), "Draw!");
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
    }

    /**
     * Initiates the lose resources process. Determines which resources or batteries to remove based on available holds.
     * @param player the current player
     * @throws Exception if the action is invalid or resources cannot be removed
     */
    @Override
    public void loseResources(Player player) throws Exception {
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The player selected cannot execute the requested action");
        }
        if (this.remainingToRemove == 0) {
            throw new Exception("There are no resources to remove");
        }
        ShipBoard shipBoard = player.getShipBoard();
        List<int[]> holdCoordinates = shipBoard.getAllCoordinates(ShipComponentType.HOLD);
        HashMap<ShipComponent, Map<ResourceType, Integer>> holdResources = new HashMap<>();
        for (int[] coord : holdCoordinates) {
            ShipComponent hold = shipBoard.getComponent(coord[0], coord[1]);
            holdResources.put(hold, hold.getResourceMap());
        }
        ResourceType[] sortedResources = {ResourceType.RED, ResourceType.YELLOW, ResourceType.GREEN, ResourceType.BLUE};
        for (ResourceType resource : sortedResources) {
            List<ShipComponent> availableHolds = new ArrayList<>();
            holdResources.forEach((hold, resources) -> {
                if (resources.getOrDefault(resource, 0) > 0) {
                    availableHolds.add(hold);
                }
            });
            if (availableHolds.isEmpty()) {
                if (resource == ResourceType.BLUE) {
                    removeBattery(this.remainingToRemove, player);
                    break;
                }
            } else {
                GameUpdateMessage update = super.game.createUpdateWithBuilder(
                        "RARE_RESOURCE",
                        "New rare resources to remove",
                        false,
                        player.getName(),
                        message -> {
                            message.addModelUpdate("rarest", rarest);
                        }
                );

                super.game.sendModelUpdate(update);

                List<int[]> availableHoldsCoordinates = availableHolds.stream()
                        .map(hold -> {
                            try {
                                return shipBoard.getComponentCoordinates(hold);
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        })
                        .toList();

                super.game.sendModelUpdate(update);
                super.game.sendConfirmMessage(player.getName(), "Available holds for resource " + resource + ":" + availableHoldsCoordinates);
                System.out.println(availableHoldsCoordinates);
                rarest = resource;
                super.sendCoordinatesUpdate(player, "rarest_holder", availableHoldsCoordinates);
                super.getGame().setInternalState(2);
                break;
            }
        }
    }

    /**
     * Removes batteries when resources are insufficient.
     * @param remainingToRemove remaining resources to remove
     * @param player the current player
     * @throws Exception if the action is invalid or batteries cannot be removed
     */
    @Override
    public void removeBattery(int remainingToRemove, Player player) throws Exception {
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The player selected cannot execute the requested action");
        }
        if (remainingToRemove > 0) {
            System.out.println("Non ci sono più risorse a disposizione. Vanno rimosse " + remainingToRemove + " unità di batteria.");
        } else {
            throw new Exception("No batteries to remove");
        }
        List<ShipComponent> energysources;
        ShipBoard ownerShip = this.getGame().getCurrentPlayer().getShipBoard();
        energysources = ownerShip.getAllCoordinates(ShipComponentType.ENERGY_HOLDER).stream()
                .filter(x -> !ownerShip.isUsableCoordinates(x[0], x[1]))
                .map(x -> ownerShip.getComponent(x[0], x[1]))
                .filter(comp -> comp.getNumOfBatteries() > 0)
                .toList();
        if (energysources.isEmpty()) {
            super.game.sendConfirmMessage(player.getName(), "There are no batteries to remove!");
            System.out.println("No batteries to remove, empty list");
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        } else {
            List<int[]> availableHolder = new ArrayList<>();
            for (ShipComponent comp : energysources) {
                int[] coord;
                try {
                    coord = player.getShipBoard().getComponentCoordinates(comp);
                    availableHolder.add(coord);
                } catch (Exception e) {
                    throw new Exception(e);
                }
                super.game.sendConfirmMessage(player.getName(), "Component: " + coord[0] + ", " + coord[1]);
                System.out.println("Componente: " + coord[0] + ", " + coord[1]);
                super.sendCoordinatesUpdate(player, "battery_holder", availableHolder);
                super.getGame().setInternalState(3);
            }
        }
    }

    /**
     * Removes a battery from the specified component.
     * @param x the x coordinate of the component
     * @param y the y coordinate of the component
     * @param player the current player
     * @throws Exception if the action is invalid or battery removal fails
     */
    @Override
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception {
        if (super.getGame().getInternalState() != 3 || !super.getGame().getCurrentCard().getName().equals("Smugglers")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != this.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player is not the current player");
        }
        ShipComponent selected;
        ShipBoard shipBoard = player.getShipBoard();
        try {
            selected = shipBoard.getComponent(x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }
        if (selected == null || selected.getType() != ShipComponentType.ENERGY_HOLDER) {
            throw new Exception("Cannot remove battery from a non-energy holder component");
        }
        try {
            selected.useBattery();
        } catch (Exception e) {
            throw new Exception(e);
        }
        super.game.updateShipBoard(player);
        this.remainingToRemove--;
        super.game.sendConfirmMessage(player.getName(), "Batteries removed!. Remaining: " + this.remainingToRemove);
        System.out.println("Remaining resources to remove: " + this.remainingToRemove);
        if (this.remainingToRemove == 0) {
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        } else {
            this.removeBattery(this.remainingToRemove, player);
        }
    }

    /**
     * Removes the specified quantity of the rare resource from a hold component.
     * @param x the x coordinate of the component
     * @param y the y coordinate of the component
     * @param quantity the quantity to remove
     * @param player the current player
     * @throws Exception if the action is invalid or removal fails
     */
    @Override
    public void removeRare(int x, int y, int quantity, Player player) throws Exception {
        if (super.getGame().getInternalState() != 2 || !super.getGame().getCurrentCard().getName().equals("Smugglers")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != super.game.getCurrentPlayer()) {
            throw new Exception("The selected player is not the current player");
        }
        if (quantity > remainingToRemove) {
            throw new Exception("You cannot remove more resources than the remaining amount");
        }
        if (this.defeated) {
            throw new Exception("The smugglers have already been defeated, you cannot remove resources anymore");
        }
        try {
            ShipComponent selected = super.getGame().getCurrentPlayer().getShipBoard().getComponent(x, y);
            if (selected == null || selected.getType() != ShipComponentType.HOLD) {
                throw new Exception("The selected component is not a hold");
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
            if (!selectedComponent.isSpecial() && this.rarest == ResourceType.RED) {
                throw new Exception("Cannot remove red resources to a non-special component");
            }
            try {
                selectedComponent.removeNResources(this.rarest, quantity);
            } catch (Exception e) {
                throw new Exception(e);
            }
            super.game.updateShipBoard(player);
            super.getGame().addResources(this.rarest, quantity);
            this.remainingToRemove -= quantity;
            super.game.sendConfirmMessage(player.getName(), "Resources removed!. Remaining: " + this.remainingToRemove);
            System.out.println("Remaining resources to remove: " + this.remainingToRemove);
            if (this.remainingToRemove == 0) {
                super.getGame().setInternalState(-1);
                this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
                this.game.getState().checkTurn();
            } else {
                this.loseResources(super.getGame().getCurrentPlayer());
            }
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Returns the reward resource map.
     * @return the reward resource map
     */
    public Map<ResourceType, Integer> getResourceMap() {
        return this.reward;
    }

    /**
     * Removes a specified quantity of resources from a hold component and adds them to the game.
     * @param x the x coordinate of the component
     * @param y the y coordinate of the component
     * @param resourceType the type of resource to remove
     * @param quantity the quantity to remove
     * @param player the current player
     * @throws Exception if the action is invalid or removal fails
     */
    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        if (super.getGame().getInternalState() != 4 || !super.getGame().getCurrentCard().getName().equals("Smugglers")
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
        if (!reward.containsKey(resourceType)) {
            reward.put(resourceType, quantity);
        } else {
            reward.put(resourceType, reward.get(resourceType) + quantity);
        }
        super.game.updateShipBoard(player);
        super.sendResourcesUpdate(player);
    }

    /**
     * Adds a specified quantity of resources to a hold component.
     * @param x the x coordinate of the component
     * @param y the y coordinate of the component
     * @param resourceType the type of resource to add
     * @param quantity the quantity to add
     * @param player the current player
     * @throws Exception if the action is invalid or addition fails
     */
    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        if (super.getGame().getInternalState() != 4 || !super.getGame().getCurrentCard().getName().equals("Smugglers")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player is not the current player");
        }
        ShipComponent selectedComponent;
        if (!this.defeated) {
            throw new Exception("Smugglers have not been defeated yet");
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
        if (!reward.containsKey(resourceType) || reward.get(resourceType) < quantity) {
            throw new Exception("Not enough resources to add");
        }
        try {
            selectedComponent.addResources(resourceType, quantity);
        } catch (Exception e) {
            throw new Exception(e);
        }
        super.getGame().removeResources(resourceType, quantity);
        Map<ResourceType, Integer> newReward = getReward();
        newReward.put(resourceType, newReward.get(resourceType) - quantity);
        setReward(newReward);
        super.game.updateShipBoard(player);
        super.sendResourcesUpdate(player);
    }

    /**
     * Stops the effect of the Smugglers card.
     * @param player the current player
     * @throws Exception if the action is invalid
     */
    @Override
    public void stopEffect(Player player) throws Exception {
        if (super.getGame().getInternalState() != 4 || !super.getGame().getCurrentCard().getName().equals("Smugglers")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer()) {
            throw new RuntimeException("The player selected cannot execute the requested action");
        }
        if (this.defeated) {
            throw new RuntimeException("The smugglers have already been defeated, you cannot remove resources anymore");
        }
        System.out.println("Stopped the effect of the smugglers card");
        super.getGame().setInternalState(-1);
        this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
        this.game.getState().checkTurn();
    }

    /**
     * Applies the effect of the Smugglers card by initiating the attack process.
     */
    @Override
    public void applyEffectCard() {
        try {
            this.attackResult(super.getGame().getCurrentPlayer());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}