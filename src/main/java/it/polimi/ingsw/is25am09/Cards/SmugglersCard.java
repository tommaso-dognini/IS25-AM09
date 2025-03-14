package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.Boards.*;
import java.util.*;
import java.util.List;
import java.util.ArrayList;


public class SmugglersCard extends Card {
    private final int penaltyPoints;
    private final int firePower;
    private final int penaltyResources;
    private Map<ResourceType, Integer> reward;
    private boolean defeated;
    private ResourceType rarest;
    private int remainingToRemove;
    int internalState = 0;

    public SmugglersCard(String name, int dayToUse, boolean usableOnce, Game game,
                         int penaltyPoints, int penaltyResources, int firePower, Map<ResourceType, Integer> reward) {
        super(name, dayToUse, usableOnce, game);
        this.penaltyPoints = penaltyPoints;
        this.penaltyResources = penaltyResources;
        this.firePower = firePower;
        this.reward = reward;
        this.defeated = false;
        this.remainingToRemove = penaltyResources;
    }

    @Override
    public int getPenaltyPoints() {
        return penaltyPoints;
    }

    @Override
    public int getPenaltyResources() {
        return penaltyResources;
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
    public void acceptReward(Player player) {

        this.getGame().getFlightBoard().moveRocket(player.getRocket(), -getDayToUse());

        super.checkAvailableResources(this.reward);
    }

    @Override
    public void attackResult(Player player) {
        double totalFirePower = super.getFireOrCannonPower();

        System.out.println("Potenza di fuoco complessiva: " + totalFirePower);
        if (totalFirePower > getFirePower()) {
            System.out.println("Hai sconfitto l'avversario!");
            setDefeated(true);
        } else if (totalFirePower < getFirePower()) {
            System.out.println("Non hai sconfitto l'avversario!");
            try {
                loseResources(player);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else {
            System.out.println("Pareggio!");
        }
    }

    @Override
    public void loseResources(Player player) throws Exception{
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }
        if (this.remainingToRemove == 0) {
            throw new Exception("Non ci sono più risorse da rimuovere");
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

            ; // if there are no holds with the resource, we can jump to the next resource, if it is blu it means that the player has finished the resources
            if (availableHolds.isEmpty()) {
                if(resource == ResourceType.BLUE) {
                    removeBattery(this.remainingToRemove, player);
                    break;
                }
            }
            else {
                System.out.println(availableHolds);
                rarest = resource;
            }
        }
    }

    @Override
    public void removeBattery(int remainingToRemove, Player player) throws Exception{
        if(player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }

        ShipBoard shipBoard = player.getShipBoard();
        // if we reach this point, we have not removed enough resources, hence we need to remove batteries
        if(remainingToRemove > 0){
            System.out.println("Non ci sono più risorse a disposizione. Vanno rimosse " + remainingToRemove + " unità di batteria.");
        }
        else
        {
            throw new Exception("Non ci sono batterie da rimuovere");
        }

        List<ShipComponent> energysources;
        ShipBoard ownerShip = this.getGame().getCurrentPlayer().getShipBoard();
        energysources = ownerShip.getAllCoordinates(ShipComponentType.ENERGY_HOLDER).stream()
                .filter(x -> ownerShip.isUsableCoordinates(x[0], x[1]))
                .map(x -> ownerShip.getComponent(x[0], x[1]))
                .filter(comp -> comp.getNumOfBatteries()>0)
                .toList();

        if(energysources.isEmpty()){
            System.out.println("Non hai più batterie da rimuovere");
        } else {
            for(ShipComponent comp : energysources){
                System.out.println("Componente: " + comp.getCoordinates()[0] + " " + comp.getCoordinates()[1]);
            }
        }

        // A QUESTO PUNTO L'UTENTE DOVRA' CHIAMARE IL METODO removeBattery(int x, int y, Player player)
        // QUESTA FUNZIONE DEVE ESSERE CHIAMATA FINCHE' remainingToRemove > 0
    }

    @Override
    public void removeRare(int x, int y, int quantity) throws Exception{
        if (quantity > remainingToRemove) {
            throw new Exception("Non puoi rimuovere più risorse di quelle richieste");
        }
        if (this.defeated) {
            throw new Exception("I banditi sono stati sconfitti, non devi pagare nulla!");
        }
        try {
            if( super.getGame().getCurrentPlayer().getShipBoard().getComponent(x, y).getType() != ShipComponentType.HOLD)
            {
                throw new Exception("Il componente selezionato non è un deposito di merci");
            }
            this.removeResources(x, y, rarest, quantity);
            this.remainingToRemove -= quantity;
        } catch (Exception e) {
            throw new Exception(e);
        }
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

        super.getGame().addResources(resourceType, quantity);
        Map<ResourceType, Integer> newReward = getReward();
        newReward.put(resourceType, newReward.get(resourceType) + quantity);
        setReward(newReward);
    }

    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity) throws Exception{
        ShipComponent selectedComponent;
        if(!this.defeated){
            throw new Exception("I banditi non sono stati sconfitti, non puoi eseguire questa operazione");
        }
        try {
            selectedComponent = super.getGame().getCurrentPlayer().getShipBoard().getComponent(x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }

        if (selectedComponent.getType() != ShipComponentType.HOLD) {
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

        super.getGame().removeResources(resourceType, quantity);
        Map<ResourceType, Integer> newReward = getReward();
        newReward.put(resourceType, newReward.get(resourceType) - quantity);
        setReward(newReward);
    }
}



