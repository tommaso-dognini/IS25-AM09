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

    public SmugglersCard(String name, int dayToUse, boolean usableOnce, Game game,
                         int penaltyPoints, int penaltyResources, int firePower, Map<ResourceType, Integer> reward) {
        super(name, dayToUse, usableOnce, game);
        this.penaltyPoints = penaltyPoints;
        this.penaltyResources = penaltyResources;
        this.firePower = firePower;
        this.reward = reward;
        this.defeated = false;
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
    public void acceptOrDeclineReward(Player player) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("Vuoi accettare la ricompensa? (y/n)");
        String input = scanner.nextLine();

        if (input.equals("y")) {
            acceptReward(player);
        } else {
            declineReward(player);
        }
    }

    @Override
    public void acceptReward(Player player) {

        this.getGame().getFlightBoard().moveRocket(player.getRocket(), -getDayToUse());

        Scanner scanner = new Scanner(System.in);

        // Get the hold components of the ship
        List<int[]> holdCoordinates = player.getShipBoard().getAllCoordinates(ShipComponentType.HOLD);

        // Create a list of the hold components by the coordinates
        List<ShipComponent> holdComponents = new ArrayList<>();
        for (int[] coord : holdCoordinates) {
            holdComponents.add(player.getShipBoard().getComponent(coord[0], coord[1]));
        }

        super.checkAvailableResources(this.reward);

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

            // Show available resources
            System.out.println("Risorse disponibili nella ricompensa: " + getReward());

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

                // Check if the resource type is valid for the hold component
                if (!selectedHold.isSpecial() && resourceType.equals(ResourceType.RED)) {
                    System.out.println("La Componente scelta non puo' contenere risorse Rosse.");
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
                    Map<ResourceType, Integer> newReward = getReward();
                    newReward.put(resourceType, newReward.get(resourceType) + units);
                    setReward(newReward);
                    System.out.println("Aggiunte " + units + " unità di " + resourceType + " al pianeta.");

                } else if (command.equals("c")) {
                    // Load: first check if the planet has enough resources.
                    if (units > getReward().get(resourceType)) {
                        System.out.println("Non ci sono tutte queste risorse, bensì: " + getReward().get(resourceType));
                        continue;
                    }

                    // Remove the resources from the planet.
                    Map<ResourceType, Integer> newReward = getReward();
                    newReward.put(resourceType, newReward.get(resourceType) - units);
                    setReward(newReward);

                    // Add the resources to the HoldComponent.
                    selectedHold.addResources(resourceType, units);         // DA GESTIRE ECCEZIONI !!!
                    super.getGame().removeResources(resourceType, units);
                    System.out.println("Caricate " + units + " unità di " + resourceType +
                            " nella componente " + compIndex);
                }
            } else {
                System.out.println("Comando non riconosciuto. Riprova.");
            }
        }
    }

    @Override
    public void attackResult(Player player) {
        double totalFirePower =super.firePower(player);

        System.out.println("Potenza di fuoco complessiva: " + totalFirePower);
        if (totalFirePower > getFirePower()) {
            System.out.println("Hai sconfitto l'avversario!");
            setDefeated(true);
            acceptOrDeclineReward(player);
        } else if (totalFirePower < getFirePower()) {
            System.out.println("Non hai sconfitto l'avversario!");
            loseResources(player);
        } else {
            System.out.println("Pareggio!");
        }
    }

    @Override
    public void loseResources(Player player) {
        ShipBoard shipBoard = player.getShipBoard();
        int remainingToRemove = getPenaltyResources();
        Scanner scanner = new Scanner(System.in);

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
            if (remainingToRemove <= 0) break; // if we have removed enough, we can stop the loop

            while (true) {
                List<ShipComponent> availableHolds = new ArrayList<>();
                holdResources.forEach((hold, resources) -> {
                    if (resources.getOrDefault(resource, 0) > 0) {
                        availableHolds.add(hold);
                    }
                });

                if (availableHolds.isEmpty()) break; // if there are no holds with the resource, we can jump to the next resource

                System.out.println("Scegli un HoldComponent da cui rimuovere " + resource);
                for (int i = 0; i < availableHolds.size(); i++) {
                    ShipComponent hold = availableHolds.get(i);
                    System.out.println(i + " | " + hold.getResourceMap());
                }

                int selectedIndex;
                try {
                    selectedIndex = scanner.nextInt();
                    scanner.nextLine();
                } catch (Exception e) {
                    scanner.nextLine(); // clear the buffer
                    System.out.println("Input non valido. Riprova");
                    continue;
                }

                if (selectedIndex < 0 || selectedIndex >= availableHolds.size()) {
                    System.out.println("Indice non valido. Riprova");
                    continue;
                }

                ShipComponent selectedHold = availableHolds.get(selectedIndex);
                int available = holdResources.get(selectedHold).get(resource);

                // determine how many units of the resource we can remove
                int toRemove = Math.min(available, remainingToRemove);
                selectedHold.removeNResources(resource, toRemove);
                super.getGame().addResources(resource, toRemove);
                holdResources.get(selectedHold).put(resource, available - toRemove);
                remainingToRemove -= toRemove;

                System.out.println("Rimosse " + toRemove + " unità di " + resource);

                if (remainingToRemove <= 0) return; // if we have removed enough, we can stop the loop
            }
        }

        // if we reach this point, we have not removed enough resources, hence we need to remove batteries
        if(remainingToRemove > 0){
            System.out.println("Non ci sono più risorse a disposizione. Vanno rimosse " + remainingToRemove + " unità di batteria.");
        }

        while (remainingToRemove > 0 && shipBoard.getTotalBattery() > 0) {
            shipBoard.setTotalBattery(shipBoard.getTotalBattery() - 1);
            remainingToRemove--;
        }

        System.out.println("Rimozione completata con successo.");
    }
}