package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.Planet;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Planets card.
 */
public class PlanetsCard extends Card {
    private Map<Planet, Player> planetsMap;
    private Planet selectedPlanet;

    /**
     * Instantiates a new Planets card.
     *
     * @param name       the name
     * @param dayToUse   the day to use
     * @param usableOnce the usable once
     * @param game       the game
     * @param level      the level
     * @param path       the path
     */
    public PlanetsCard(String name, int dayToUse, boolean usableOnce, Game game, int level, String path) {
        super(name, dayToUse, usableOnce, game, level, path);
        this.planetsMap = new LinkedHashMap<>();
        this.selectedPlanet = null;
    }

    @Override
    public Map<String, Object> getCardSpecificParameters() {
        Map<String, Object> params = new HashMap<>();

        // Crea la mappa dei pianeti con indici numerici
        Map<String, Map<String, Integer>> planetsWithResources = new HashMap<>();
        List<Planet> planetList = new ArrayList<>(planetsMap.keySet());

        for (int i = 0; i < planetList.size(); i++) {
            Planet planet = planetList.get(i);

            // Converte la mappa delle risorse del pianeta da enum a stringhe
            Map<String, Integer> planetResourcesAsString = planet.getResourceMap().entrySet().stream()
                    .collect(Collectors.toMap(
                            entry -> entry.getKey().toString(),  // ResourceType enum -> string
                            entry -> entry.getValue()            // mantieni il valore Integer
                    ));

            planetsWithResources.put("planet " + i, planetResourcesAsString);
        }

        params.put("planets_map", planetsWithResources);
        return params;
    }
    @Override
    public String getCardType() {
        return "PLANETS";
    }

    @Override
    public String getTypeSpecificDetails() {
        return "Type: " + getCardType() + "\n";
    }

    @Override
    public Planet getPlanetByIndex(int index) throws Exception {
        List<Planet> planetList = new ArrayList<>(planetsMap.keySet());
        if (index < 0 || index >= planetList.size()) {
            throw new Exception("Invalid planet index");
        }
        return planetList.get(index);
    }

    @Override
    public void setPlanetsMap(Map<Planet, Player> planetsMap) {
        this.planetsMap = planetsMap;
    }

    @Override
    public Map<Planet, Player> getPlanetsMap() {
        return planetsMap;
    }

    @Override
    public Player isBusy(Planet planet) {
        return planetsMap.get(planet);
    }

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

    @Override
    public void showPlanet() {
//        List<Planet> planetList = new ArrayList<>(planetsMap.keySet());
//        for (int i = 0; i < planetList.size(); i++) {
//            Planet p = planetList.get(i);
//            String status = (this.isBusy(p) != null) ? " (occupato da " + planetsMap.get(p).getName() + ")" : " (libero)";
//            System.out.println(i + " - " + status);
//            super.game.sendConfirmMessage(super.game.getCurrentPlayer().getName(), "Planet: " + i + " - " + status);
//        }
//        super.game.sendConfirmMessage(super.game.getCurrentPlayer().getName(), "To land on a planet, enter the corresponding index");
//        System.out.println("\nPer atterrare su un pianeta inserire l\\'indice corrispettivo");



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
//            super.game.sendConfirmBroadcast(player.getName() + " is about to land on planet " + planetIndex);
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

    public Map<ResourceType, Integer> getResourceMap() {
        return this.selectedPlanet.getResourceMap();
    }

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

    @Override
    public void applyEffectCard() {
        try {
            this.showPlanet();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}