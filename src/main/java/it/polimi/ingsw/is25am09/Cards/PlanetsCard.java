package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Planet;
import it.polimi.ingsw.is25am09.Game.GameStatus;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/* CONTROLLI SOLO SU FUNZIONI ESPOSTE NELL'INTERFACCIA, LE ALTRE NO.
OGNI VOLTA CHE PASSO AL GIOCATORE SUCCESSIVO DEVO RIMETTERE LO STATO A 0
state = 0 -> show planets, then choose planet or decline
state = -1 -> declined (card used)
state = 2 -> load / unload resources (or stop effect)
state = -1 -> card used
 */

public class PlanetsCard extends Card {
    private Map<Planet, Player> planetsMap;

    public PlanetsCard(String name, int dayToUse, boolean usableOnce, Game game, int level) {
        super(name, dayToUse, usableOnce, game, level);
        this.planetsMap = new HashMap<>();
    }

    @Override
    public void setPlanetsMap(Map<Planet, Player> planetsMap) {
        this.planetsMap = planetsMap;
    }

    @Override
    public Map<Planet, Player> getPlanetsMap() {
        return planetsMap;
    }

    // return null if the planet is free, otherwise return the player that is on the planet
    @Override
    public Player isBusy(Planet planet) {
        return planetsMap.get(planet);
    }

    @Override
    public void showPlanet() {
        List<Planet> planetList = new ArrayList<>(planetsMap.keySet());
        // Get the list of planets (free or not)
        for (int i = 0; i < planetList.size(); i++) {
            // Get the planet
            Planet p = planetList.get(i);

            // Show the status of the planet (occupied by a player or free)
            String status = (this.isBusy(p) != null) ? " (occupato da " + planetsMap.get(p).getName() + ")" : " (libero)";
            System.out.println(i + " - " + p + status);
        }
    }

    @Override
    public void choosePlanet(Player player, Planet selectedPlanet) throws Exception{
        if (super.getGame().getInternalState() != 0 || !super.getGame().getCurrentCard().getName().equals("Planets")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }

        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player is not the current player");
        }

        if (!planetsMap.containsKey(selectedPlanet))
        {
            throw new Exception("The selected planet is not in the list of planets");
        }

        if (this.isBusy(selectedPlanet) != null)
        {
            throw new Exception("The selected planet is already occupied by another player");
        }

        // If the selected planet is free, the player land on it
        planetsMap.put(selectedPlanet, player);
        try {
            System.out.println(player.getName() + "sta per atterra sul pianeta " + selectedPlanet
                    + "posizione attuale: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
        } catch (Exception e) {
            throw new Exception("Rocket position not found");
        }

        // Update the player's days
        this.getGame().getFlightBoard().moveRocket(player.getRocket(), -this.getDayToUse());
        try {
            System.out.println("Atterraggio completato! Nuova posizione: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
        } catch (Exception e) {
            throw new Exception("Rocket position not found");
        }

        // Now he can unload and load the cargo
        System.out.println("Procedi con lo scarico e il carico delle merci.");

        // Check the available resources on the planet/bank
        super.checkAvailableResources(selectedPlanet.getResourceMap());
        super.getGame().setInternalState(2);
    }

    @Override
    public void decline(Player player) throws Exception{
        if (super.getGame().getInternalState() != 0 || !super.getGame().getCurrentCard().getName().equals("Planets")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player is not the current player");
        }
        System.out.println(player.getName() + " ha deciso di non atterrare su nessun pianeta.");
        super.getGame().setInternalState(-1);
        this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
        this.game.getState().checkTurn();
    }

    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity) throws Exception{
        if (super.getGame().getInternalState() != 2 || !super.getGame().getCurrentCard().getName().equals("Planets")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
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
        Planet selected = planetsMap.entrySet()
                    .stream()
                    .filter(entry -> entry.getValue().equals(super.getGame().getCurrentPlayer()))
                    .map(Map.Entry::getKey)
                    .findFirst()
                    .orElse(null);
        if (selected != null) {
            selected.addResources(resourceType, quantity);
        }
        else {
            throw new Exception("Player not found on any planet");
        }
    }

    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity) throws Exception{
        if (super.getGame().getInternalState() != 2 || !super.getGame().getCurrentCard().getName().equals("Planets")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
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
        Planet selected = planetsMap.entrySet()
                .stream()
                .filter(entry -> entry.getValue().equals(super.getGame().getCurrentPlayer()))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
        if (selected != null) {
            selected.removeResources(resourceType, quantity);
        }
        else {
            throw new Exception("Player not found on any planet");
        }
    }

    @Override
    public void stopEffect(Player player) throws Exception{
        if (super.getGame().getInternalState() != 2 || !super.getGame().getCurrentCard().getName().equals("Planets")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player is not the current player");
        }
        super.getGame().setInternalState(-1);
        this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
        this.game.getState().checkTurn();
        System.out.println(player.getName() + " ha deciso di interrompere l'effetto del pianeta.");
    }

    @Override
    public void applyEffectCard(){
        try {
            this.showPlanet();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}