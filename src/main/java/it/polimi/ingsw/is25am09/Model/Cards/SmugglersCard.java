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
 * Represents a Smugglers card in the Galaxy Trucker game.
 * This card involves trading with smugglers who deal in the rarest resources.
 * 
 * When encountering smugglers, players can choose to trade with them using
 * fire power. The smugglers are interested in the rarest resource type
 * currently available in the game. Players who defeat the smugglers receive
 * resources as rewards, while those who fail face penalties.
 * 
 * The card manages resource rarity calculation, trading mechanics, and
 * the determination of which resources are considered "rare" at any given time.
 * 
 * @author Galaxy Trucker Team
 * @version 1.0
 */
public class SmugglersCard extends Card {
    private final int penaltyPoints;
    private final int firePower;
    private Map<ResourceType, Integer> reward;
    private boolean defeated;
    private ResourceType rarest;
    private int remainingToRemove;

    /**
     * Instantiates a new Smugglers card.
     *
     * @param name          the name
     * @param dayToUse      the day to use
     * @param usableOnce    the usable once
     * @param game          the game
     * @param level         the level
     * @param path          the path
     * @param penaltyPoints the penalty points
     * @param firePower     the fire power
     * @param reward        the reward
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

    @Override
    public Map<String, Object> getCardSpecificParameters() {
        Map<String, Object> params = new HashMap<>();
        params.put("penalty_points", getPenaltyPoints());
        params.put("fire_power", getFirePower());
        params.put("reward", getReward());
        // rarest viene aggiornato durante il gioco, non all'inizio
        return params;
    }

    @Override
    public String getCardType() {
        return "SMUGGLERS";
    }

    @Override
    public String getTypeSpecificDetails() {
        StringBuilder details = new StringBuilder();
        details.append("Type: ").append(getCardType()).append("\n");
        details.append("Penalty points: ").append(getPenaltyPoints()).append("\n");
        details.append("Fire power: ").append(getFirePower()).append("\n");
        details.append("Reward: ").append(getReward()).append("\n");
        return details.toString();
    }

    @Override
    public int getPenaltyPoints() {
        return penaltyPoints;
    }

    @Override
    public int getFirePower() {
        return firePower;
    }

    @Override
    public Map<ResourceType, Integer> getReward() {
        return reward;
    }

    @Override
    public void setReward(Map<ResourceType, Integer> reward) {
        this.reward = reward;
    }

    @Override
    public boolean getDefeated() {
        return defeated;
    }

    @Override
    public void setDefeated() {
        this.defeated = true;
    }

    @Override
    public int getRemainingToRemove() {
        return remainingToRemove;
    }

    @Override
    public void setRemainingToRemove(int remainingToRemove) {
        this.remainingToRemove = remainingToRemove;
    }

    @Override
    public ResourceType getRarest() {
        return rarest;
    }

    @Override
    public void setRarest(ResourceType rarest) {
        this.rarest = rarest;
    }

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
                super.getGame().setInternalState(3);
            }
        }
    }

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
            this.remainingToRemove = this.penaltyPoints;
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        } else {
            this.removeBattery(this.remainingToRemove, player);
        }
    }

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
                this.remainingToRemove = this.penaltyPoints;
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

    public Map<ResourceType, Integer> getResourceMap() {
        return this.reward;
    }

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

    @Override
    public void applyEffectCard() {
        try {
            this.attackResult(super.getGame().getCurrentPlayer());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}