package it.polimi.ingsw.is25am09.Model.Cards;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import java.util.*;
import java.util.List;
import java.util.ArrayList;

/* CONTROLLI SOLO SU FUNZIONI ESPOSTE NELL'INTERFACCIA, LE ALTRE NO.
OGNI VOLTA CHE PASSO AL GIOCATORE SUCCESSIVO DEVO RIMETTERE LO STATO A 0
state = 0 -> attack result
state = 1 -> defeated enemy, so accept or decline.
state = 2 -> remove rare (after the call of loseResources)
state = 3 -> remove battery
state = 4 -> load / unload resources or stop effect
state = -1 -> card used / draw
 */

public class SmugglersCard extends Card {
    private final int penaltyPoints;
    private final int firePower;
    private Map<ResourceType, Integer> reward;
    private boolean defeated;
    private ResourceType rarest;
    private int remainingToRemove;

    public SmugglersCard(String name, int dayToUse, boolean usableOnce, Game game, int level,
                         int penaltyPoints, int firePower, Map<ResourceType, Integer> reward) {
        super(name, dayToUse, usableOnce, game, level);
        this.penaltyPoints = penaltyPoints;
        this.firePower = firePower;
        this.reward = reward;
        this.defeated = false;
        this.remainingToRemove = penaltyPoints;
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
    public ResourceType getRarest(){
        return rarest;
    }

    @Override
    public void setRarest(ResourceType rarest) {
        this.rarest = rarest;
    }

    @Override
    public void accept(Player player) throws Exception {
        if (super.getGame().getInternalState() != 1 || !super.getGame().getCurrentCard().getName().equals("Smugglers")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }

        if(!this.defeated)
        {
            throw new Exception("Not defeated yet");
        }

        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The player selected cannot execute the requested action");
        }

        this.getGame().getFlightBoard().moveRocket(player.getRocket(), -getDayToUse());

        super.checkAvailableResources(this.reward);

        super.getGame().setInternalState(4);
    }

    @Override
    public void decline(Player player) throws Exception {
        if (super.getGame().getInternalState() != 1 || !super.getGame().getCurrentCard().getName().equals("Smugglers")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }

        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player cannot execute the requested action");
        }
        System.out.println("Hai rifiutato la carta");
        super.getGame().setInternalState(-1);
        this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
        this.game.getState().checkTurn();
    }

    @Override
    public void attackResult(Player player) throws Exception{
        if (super.getGame().getInternalState() != 0 || !super.getGame().getCurrentCard().getName().equals("Smugglers")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        double totalFirePower = super.getFireOrCannonPower();

        System.out.println("Potenza di fuoco complessiva: " + totalFirePower);
        if (totalFirePower > getFirePower()) {
            System.out.println("Hai sconfitto l'avversario!");
            super.getGame().setInternalState(1);
            this.defeated = true;
        } else if (totalFirePower < getFirePower()) {
            System.out.println("Non hai sconfitto l'avversario!");
            try {
                loseResources(player);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else {
            System.out.println("Pareggio!");
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
    }

    @Override
    public void loseResources(Player player) throws Exception{

        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The player selected cannot execute the requested action");
        }
        if (this.remainingToRemove == 0) {
            throw new Exception("There are no resources to remove");
        }

        ShipBoard shipBoard = player.getShipBoard();

        // Obtain all the coordinates of the hold components
        List<int[]> holdCoordinates = shipBoard.getAllCoordinates(ShipComponentType.HOLD);

        // Create a map of ShipComponent to a map of ResourceType to Integer
        HashMap<ShipComponent, Map<ResourceType, Integer>> holdResources = new HashMap<>();
        for (int[] coord : holdCoordinates) {
            ShipComponent hold = shipBoard.getComponent(coord[0], coord[1]);
            holdResources.put(hold, hold.getResourceMap());
        }

        // sort the resources from most expensive to least expensive
        ResourceType[] sortedResources = {ResourceType.RED, ResourceType.YELLOW, ResourceType.GREEN, ResourceType.BLUE};

        // Remove resources from the hold components until we have removed enough
        for (ResourceType resource : sortedResources) {

            List<ShipComponent> availableHolds = new ArrayList<>();
            holdResources.forEach((hold, resources) -> {
                if (resources.getOrDefault(resource, 0) > 0) {
                    availableHolds.add(hold);
                }
            });

            // if there are no holds with the resource, we can jump to the next resource, if it is blu it means that the player has finished the resources
            if (availableHolds.isEmpty()) {
                if(resource == ResourceType.BLUE) {
                    removeBattery(this.remainingToRemove, player);
                    break;
                }
            }
            else {
                System.out.println(availableHolds);
                rarest = resource;
                super.getGame().setInternalState(2);
                break;
            }
        }
    }

    @Override
    public void removeBattery(int remainingToRemove, Player player) throws Exception{
        if(player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The player selected cannot execute the requested action");
        }

        // if we reach this point, we have not removed enough resources, hence we need to remove batteries
        if(remainingToRemove > 0){
            System.out.println("Non ci sono più risorse a disposizione. Vanno rimosse " + remainingToRemove + " unità di batteria.");
        }
        else
        {
            throw new Exception("No batteries to remove");
        }

        List<ShipComponent> energysources;
        ShipBoard ownerShip = this.getGame().getCurrentPlayer().getShipBoard();
        energysources = ownerShip.getAllCoordinates(ShipComponentType.ENERGY_HOLDER).stream()
                .filter(x -> !ownerShip.isUsableCoordinates(x[0], x[1]))
                .map(x -> ownerShip.getComponent(x[0], x[1]))
                .filter(comp -> comp.getNumOfBatteries()>0)
                .toList();

        if(energysources.isEmpty()){
            System.out.println("No batteries to remove, empty list");
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        } else {
            for(ShipComponent comp : energysources){
                int[] coord;
                try {
                    coord = player.getShipBoard().getComponentCoordinates(comp);
                } catch (Exception e) {
                    throw new Exception(e);
                }
                System.out.println("Componente: " + coord[0] + ", " + coord[1]);
                super.getGame().setInternalState(3);
            }
        }
    }

    @Override
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception{
        if (super.getGame().getInternalState() != 3 || !super.getGame().getCurrentCard().getName().equals("Smugglers")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        if (player != this.getGame().getCurrentPlayer())
        {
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

        this.remainingToRemove--;
        System.out.println("Remaining resources to remove: " + this.remainingToRemove);
        if (this.remainingToRemove == 0) {
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
        else {
            this.removeBattery(this.remainingToRemove, player);
        }
    }


    @Override
    public void removeRare(int x, int y, int quantity, Player player) throws Exception{
        if (super.getGame().getInternalState() != 2 || !super.getGame().getCurrentCard().getName().equals("Smugglers")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        if (player != super.game.getCurrentPlayer())
        {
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
            if (selected == null || selected.getType() != ShipComponentType.HOLD)
            {
                throw new Exception("The selected component is not a hold");
            }

            // analogo a removeResources ma con tipo fisso, non posso chiamare la funzione perché diverso internalstate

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

            super.getGame().addResources(this.rarest, quantity);

            // fine analogo

            this.remainingToRemove -= quantity;
            System.out.println("Remaining resources to remove: " + this.remainingToRemove);
            if (this.remainingToRemove == 0) {
                super.getGame().setInternalState(-1);
                this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
                this.game.getState().checkTurn();
            }
            else {
                this.loseResources(super.getGame().getCurrentPlayer());
            }
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception{
        if (super.getGame().getInternalState() != 4 || !super.getGame().getCurrentCard().getName().equals("Smugglers")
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

        super.getGame().addResources(resourceType, quantity);

        if (!reward.containsKey(resourceType))
        {
            reward.put(resourceType, quantity);
        }
        else {
            reward.put(resourceType, reward.get(resourceType) + quantity);
        }
    }

    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception{
        if (super.getGame().getInternalState() != 4 || !super.getGame().getCurrentCard().getName().equals("Smugglers")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player is not the current player");
        }
        ShipComponent selectedComponent;
        if(!this.defeated){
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
    }

    @Override
    public void stopEffect(Player player) throws Exception{
        if (super.getGame().getInternalState() != 4 || !super.getGame().getCurrentCard().getName().equals("Smugglers")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer())
        {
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
    public void applyEffectCard(){
        try {
            this.attackResult(super.getGame().getCurrentPlayer());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}



