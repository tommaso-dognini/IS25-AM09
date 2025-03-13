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

            // Manage the resources on the planet and ship
            this.manageResources(player, selectedPlanet);

            return;
        }
    }

    @Override
    public void decline(Player player) {
        System.out.println(player.getName() + " ha deciso di non atterrare su nessun pianeta.");
    }

    @Override
    protected void manageResources(Player player, Planet planet) {
        Scanner scanner = new Scanner(System.in);

        // Get the hold components of the ship
        List<int[]> holdCoordinates = player.getShipBoard().getAllCoordinates(ShipComponentType.HOLD);

        // Create a list of the hold components by the coordinates
        List<ShipComponent> holdComponents = new ArrayList<>();
        for (int[] coord : holdCoordinates) {
            holdComponents.add(player.getShipBoard().getComponent(coord[0], coord[1]));
        }

        // Manage the resources
        while (true) {



            // Show the hold components info
            System.out.println("Lista delle HoldComponent a bordo:");
            for (int i = 0; i < holdComponents.size(); i++) {
                ShipComponent hold = holdComponents.get(i);
                System.out.println(i +
                        " | Capacità massima: " + hold.getSize() +
                        " | Risorse presenti: " + hold.getResourceMap() +
                        " | Speciale: " + hold.isSpecial());
            }

            // Show the resources on the planet
            System.out.println("Risorse disponibili sul pianeta: " + planet.getResourceMap());

            // Ask the player to unload or load the resources
            System.out.println("Digita 's' per scaricare, 'c' per caricare, oppure 'f' per terminare la fase:");
            String command = scanner.nextLine().trim();

            // Check the command
            if (command.equals("f")) {
                System.out.println("Fase di scarico/carico merci terminata.");
                break;
            } else if (command.equals("s") || command.equals("c")) {
                System.out.println("Inserisci l'indice della HoldComponent su cui operare:");

                // Get the index of the hold component
                int compIndex = scanner.nextInt();
                scanner.nextLine();

                // Check if the index is valid
                if (compIndex < 0 || compIndex >= holdComponents.size()) {
                    System.out.println("Indice non valido. Riprova.");
                    continue;
                }

                // Get the selected hold component
                ShipComponent selectedHold = holdComponents.get(compIndex);

                System.out.println("Inserisci il tipo di risorsa (RED, YELLOW, GREEN, BLUE): (no case sensitive)");
                String resourceTypeInput = scanner.nextLine().trim();

                // Check if the resource type is valid
                ResourceType resourceType;
                try {
                    resourceType = ResourceType.valueOf(resourceTypeInput.toUpperCase());
                } catch (IllegalArgumentException e) {
                    System.out.println("Tipo di risorsa non valido. Riprova.");
                    continue;
                }

                // Check if the selected hold component can contain the resource
                if (!selectedHold.isSpecial() && resourceType == ResourceType.RED) {
                    System.out.println("La componente selezionata non può contenere risorse rosse. Riprova.");
                    continue;
                }

                // Get the number of units to load/unload
                System.out.println("Inserisci il numero di unità:");
                int units = scanner.nextInt();
                scanner.nextLine();

                // Check if the number of units is valid
                if (units <= 0) {
                    System.out.println("Numero non valido. Riprova.");
                    continue;
                }

                if (command.equals("s")) {
                    // Unload: first check if the component has enough resources.
                    if (units > selectedHold.getResourceMap().getOrDefault(resourceType, 0)) { // If the resource is not present return 0
                        System.out.println("Non hai abbastanza risorse nella componente. Disponibili: " + selectedHold.getResourceMap().getOrDefault(resourceType, 0));
                        continue;
                    }

                    // Remove the resources from the HoldComponent.
                    selectedHold.removeNResources(resourceType, units);
                    super.getGame().addResources(resourceType, units);
                    System.out.println("Scaricate " + units + " unità di " + resourceType +
                            " dalla componente " + compIndex);

                    // Add the resources to the planet.
                    planet.addResources(resourceType, units);
                    System.out.println("Aggiunte " + units + " unità di " + resourceType + " al pianeta.");

                } else if (command.equals("c")) {
                    // Load: first check if the planet has enough resources.
                    if (units > planet.getResourceQuantity(resourceType)) {
                        System.out.println("Non ci sono abbastanza risorse su questo pianeta. Disponibili: " + planet.getResourceQuantity(resourceType));
                        continue;
                    }

                    try {
                        // Add the resources to the HoldComponent
                        selectedHold.addResources(resourceType, units);
                        super.getGame().removeResources(resourceType, units);
                        System.out.println("Caricate " + units + " unità di " + resourceType +
                                " nella componente " + compIndex);

                        // Remove the resources from the planet.
                        planet.removeResources(resourceType, units);
                    } catch (IllegalStateException e) {
                        System.err.println("Errore durante il caricamento: " + e.getMessage());
                    }
                }
            } else {
                System.out.println("Comando non riconosciuto. Riprova.");
            }
        }
    }
}