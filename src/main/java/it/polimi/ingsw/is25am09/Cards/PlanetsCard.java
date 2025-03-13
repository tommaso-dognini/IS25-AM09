package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Planet;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;

public class PlanetsCard extends Card {
    public Map<Planet, Player> planetsMap;

    public PlanetsCard(String name, int dayToUse, boolean usableOnce, Game game) {
        super(name, dayToUse, usableOnce, game);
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
    public void choosePlanet(Player player) throws Exception{
        Scanner scanner = new Scanner(System.in);

        // Create a list of planets, util for the player to choose the planet by his index
        List<Planet> planetList = new ArrayList<>(planetsMap.keySet());

        while (true) {
            System.out.println("Lista dei pianeti:");

            // Get the list of planets (free or not)
            for (int i = 0; i < planetList.size(); i++) {
                // Get the planet
                Planet p = planetList.get(i);

                // Show the status of the planet (occupied by a player or free)
                String status = (this.isBusy(p) != null)  ? " (occupato da " + planetsMap.get(p).getName() + ")" : " (libero)";
                System.out.println(i + " - " + p + status);
            }

            System.out.println("Inserisci l'indice del pianeta su cui atterrare oppure -1 per non atterrare:");
            int planetIndex = scanner.nextInt();
            scanner.nextLine();

            // The player has decided to not land on any planet
            if (planetIndex == -1) {
                this.decline(player);
                return;
            }

            // Check if the index is valid
            if (planetIndex < 0 || planetIndex >= planetList.size()) {
                System.out.println("Scelta non valida. Riprova.");
                continue;
            }

            // If the planet is valid, get the planet
            Planet selectedPlanet = planetList.get(planetIndex);

            // If the planet is already occupied, ask the player if he wants to retry
            if (this.isBusy(selectedPlanet) != null) {
                System.out.println("Il pianeta selezionato è già occupato.");
                System.out.println("Vuoi riprovare? (S/N)");
                String retry = scanner.next();
                if (retry.equals("S")) {
                    continue;
                } else {
                    decline(player);
                    return;
                }
            }

            // If the selected planet is free, the player land on it
            planetsMap.put(selectedPlanet, player);
            try {
                System.out.println(player.getName() + "sta per atterra sul pianeta " + selectedPlanet
                        + "posizione attuale: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
            } catch (Exception e) {
                throw new Exception("posizione del razzo non trovata");
            }

            // Update the player's days
            this.getGame().getFlightBoard().moveRocket(player.getRocket(), -this.getDayToUse());
            try {
                System.out.println("Atterraggio completato! Nuova posizione: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
            } catch (Exception e) {
                throw new Exception("posizione del razzo non trovata");
            }

            // Now he can unload and load the cargo
            System.out.println("Procedi con lo scarico e il carico delle merci.");

            // Check the available resources on the planet/bank
            super.checkAvailableResources(selectedPlanet.getResourceMap());

            return;
        }
    }

    @Override
    public void decline(Player player) {
        System.out.println(player.getName() + " ha deciso di non atterrare su nessun pianeta.");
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
}