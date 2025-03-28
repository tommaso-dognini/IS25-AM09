package it.polimi.ingsw.is25am09.Model.Cards;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;

import java.util.Map;

/* CONTROLLI SOLO SU FUNZIONI ESPOSTE NELL'INTERFACCIA, LE ALTRE NO.
OGNI VOLTA CHE PASSO AL GIOCATORE SUCCESSIVO DEVO RIMETTERE LO STATO A 0
state = 0 -> accept or decline reward
state = -1 -> declined (card used)
state = 1 -> load / unload resources (or stop effect and move rocket)
state = -1 -> card used
 */

public class AbandonedStationCard extends Card {
    private final int crewNumberNeeded;
    private Map<ResourceType, Integer> resources;

    public AbandonedStationCard(String name, int dayToUse, boolean usableOnce, Game game, int level,
                                int crewNumberNeeded, Map<ResourceType, Integer> resources) {
        super(name, dayToUse, usableOnce, game, level);
        this.crewNumberNeeded = crewNumberNeeded;
        this.resources = resources;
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
    public void accept(Player player) throws Exception{
        if (super.getGame().getInternalState() != 0 || !super.getGame().getCurrentCard().getName().equals("AbandonedStation")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player cannot execute the requested action");
        }
        System.out.println("Hai accettato la carta");

        // Check the available resources
        super.checkAvailableResources(this.resources);
        super.getGame().setInternalState(1);
    }

    @Override
    public void stopEffect(Player player) throws Exception{
        if (super.getGame().getInternalState() != 1 || !super.getGame().getCurrentCard().getName().equals("AbandonedStation")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player cannot execute the requested action");
        }

        // Check if the card is usable once
        if(this.usableOnce) {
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
    public boolean checkRequest(Player player) throws Exception{
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player cannot execute the requested action");
        }
        // Check if the player has enough crew members to accept the card
       if(player.getShipBoard().getNumTotalInhabitants() >= crewNumberNeeded) {
            return true;
       } else {
           System.out.println("You don't have enough crew members to accept the card");
           this.decline(player);
           return false;
       }
    }

    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception{
        if (super.getGame().getInternalState() != 1 || !super.getGame().getCurrentCard().getName().equals("AbandonedStation")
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
        if (!resources.containsKey(resourceType))
        {
            resources.put(resourceType, quantity);
        }
        else {
            resources.put(resourceType, resources.get(resourceType) + quantity);
        }
    }

    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception{
        ShipComponent selectedComponent;
        if (super.getGame().getInternalState() != 1 || !super.getGame().getCurrentCard().getName().equals("AbandonedStation")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer())
        {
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

        try{
            super.getGame().removeResources(resourceType, quantity);
            resources.put(resourceType, resources.get(resourceType) - quantity);
        }catch (Exception e){
            throw new Exception("Not enough resources to add");
        }
        try {
            selectedComponent.addResources(resourceType, quantity);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void applyEffectCard() throws Exception {
        boolean check;
        try {
            check = this.checkRequest(super.getGame().getCurrentPlayer());
        } catch (Exception e) {
            throw new Exception(e);
        }
        if(check){
            super.getGame().setInternalState(0);
        }
    }
}

