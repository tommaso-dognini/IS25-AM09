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
    public final int crewNumberNeeded;
    public Map<ResourceType, Integer> resources;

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
        System.out.println("Hai accettato la carta");
        Scanner scanner = new Scanner(System.in);

        List<int[]> holdCoordinates = player.getShipBoard().getAllCoordinates(ShipComponentType.HOLD);

        // Create a list of the hold components by the coordinates
        List<ShipComponent> holdComponents = new ArrayList<>();
        for (int[] coord : holdCoordinates) {
            holdComponents.add(player.getShipBoard().getComponent(coord[0], coord[1]));
        }

        // Check the available resources
        super.checkAvailableResources(this.resources);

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

            // Show the resources on the station
            System.out.println("Risorse disponibili nella stazione: " + this.resources);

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

                    // Add the resources to the station.
                    this.addResources(resourceType, units);
                    System.out.println("Aggiunte " + units + " unità di " + resourceType + " alla stazione.");

                } else if (command.equals("c")) {
                    // Load: first check if the station has enough resources.
                    if (units > this.getResourceQuantity(resourceType)) {
                        System.out.println("Non ci sono abbastanza risorse su questa stazione. Disponibili: " + this.getResourceQuantity(resourceType));
                        continue;
                    }

                    try {
                        // Add the resources to the HoldComponent
                        selectedHold.addResources(resourceType, units);
                        super.getGame().removeResources(resourceType, units);
                        System.out.println("Caricate " + units + " unità di " + resourceType +
                                " nella componente " + compIndex);

                        // Remove the resources from the station.
                        this.removeResources(resourceType, units);
                    } catch (IllegalStateException e) {
                        System.err.println("Errore durante il caricamento: " + e.getMessage());
                    }
                }
            } else {
                System.out.println("Comando non riconosciuto. Riprova.");
            }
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

        // Set the card as used
        this.setUsed();
    }

    @Override
    public void decline(Player player) {
        System.out.println("Hai rifiutato la carta o non hai i requisiti necessari");
    }

    @Override
    public void checkRequest(Player player) throws Exception{
        // Check if the player has enough crew members to accept the card
       if(player.getShipBoard().getNumTotalInhabitants() >= crewNumberNeeded) {
           System.out.println("Hai abbastanza equipaggio per accettare la carta");
           System.out.println("Vuoi accettare la carta (prezzo in termini di equipaggio: " + this.crewNumberNeeded + ")? (si/no)");
           Scanner scanner = new Scanner(System.in);
           String answer = scanner.nextLine();
           // Check if the player wants to accept the card
           if(answer.equals("si")) {
               try {
                   accept(player);
               } catch (Exception e) {
                   throw new Exception("Errore nel metodo Accept");
               }
           } else {
               decline(player);
           }
       } else {
           System.out.println("You don't have enough crew members to accept the card");
           this.decline(player);
       }
    }

    @Override
    protected void removeResources(ResourceType resourceType, int quantity) {
        resources.put(resourceType, resources.get(resourceType) - quantity);
    }

    @Override
    protected void addResources(ResourceType resourceType, int quantity) {
        resources.put(resourceType, resources.get(resourceType) + quantity);
    }
}