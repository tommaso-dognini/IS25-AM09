package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Cards.CardsObject.*;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import it.polimi.ingsw.is25am09.Boards.*;

import java.util.ArrayList;
import java.util.List;
import  java.util.Scanner;
import java.util.Map;


public class AbandonedStationCard extends Card {
    private final int crewNumberNeeded;
    private Map<ResourceType, Integer> resources;

    public AbandonedStationCard(String name, int dayToUse, boolean usableOnce, Game game,
                                int crewNumberNeeded, Map<ResourceType, Integer> resources) {
        super(name, dayToUse, usableOnce, game);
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
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }
        System.out.println("Hai accettato la carta");

        // Check the available resources
        super.checkAvailableResources(this.resources);
    }

    @Override
    public void stopEffect(Player player) throws Exception{
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }

        // Check if the card is usable once
        if(this.usableOnce) {
            this.setUsed();
        }

        // Move player's rocket
        try {
            System.out.println("Posizione attuale: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
        } catch (Exception e) {
            throw new Exception("posizione del razzo non trovata");
        }

        this.getGame().getFlightBoard().moveRocket(player.getRocket(), -this.dayToUse);

        try {
            System.out.println("Nuova posizione: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
        } catch (Exception e) {
            throw new Exception("posizione del razzo non trovata");
        }
    }

    @Override
    public void decline(Player player) throws Exception {
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }
        System.out.println("Hai rifiutato la carta o non hai i requisiti necessari");
    }

    @Override
    public boolean checkRequest(Player player) throws Exception{
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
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
        resources.put(resourceType, resources.get(resourceType) + quantity);
    }

    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity) throws Exception{
        ShipComponent selectedComponent;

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
        resources.put(resourceType, resources.get(resourceType) - quantity);
    }
}

