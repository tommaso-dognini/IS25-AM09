package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.Boards.*;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import it.polimi.ingsw.is25am09.PhisicalComponents.*;
import it.polimi.ingsw.is25am09.Boards.*;
import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;

public class EpidemyCard extends Card {
    public EpidemyCard(String name, int dayToUse, boolean usableOnce, Game game) {
        super(name, dayToUse, usableOnce, game);
    }

    public void applyPenalty(Player player) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Applicazione dell'Epidemia per il giocatore: " + player.getName());

        // Get the player's ship board
        ShipBoard board = player.getShipBoard();

        // Get all the coordinates of the cabins
        List<int[]> cabinCoordinates = board.getAllCoordinates(ShipComponentType.CABIN);
        List<ShipComponent> interconnectedCabins = new ArrayList<>();

        // For each cabin occupied, check if it is interconnected with another cabin occupied
        for (int[] coord : cabinCoordinates) {
            // Get the cabin at the coordinate
            ShipComponent cabin = board.getComponent(coord[0], coord[1]);

            // Check if the cabin is occupied
            List<InhabitantsType> inhabitants = cabin.getInhabitants();
            if (inhabitants.isEmpty()) {
                continue; // If the cabin is not occupied, skip to the next one
            }

            // Check if the cabin is interconnected with another occupied cabin
            List<ShipComponent> connected = cabin.getConnectedComponents();
            boolean isInterconnected = false;

            // For each connected component, check if those are cabins and if they are occupied
            for (ShipComponent connectedComponent : connected) {
                if (connectedComponent.getType() == ShipComponentType.CABIN) {
                    if (!connectedComponent.getInhabitants().isEmpty()) {
                        isInterconnected = true;
                        break;
                    }
                }
            }

            // If the cabin is interconnected, add it to the list
            if (isInterconnected) {
                interconnectedCabins.add(cabin);
            }
        }

        // For each interconnected cabin, ask the player to remove an inhabitant
        for (ShipComponent cabin : interconnectedCabins) {
            // Get the coordinates of the cabin and print the inhabitants
            int[] cabinCoord = null;
            try {
                cabinCoord = board.getComponentCoordinates(cabin);
            } catch (Exception e) {
                throw new RuntimeException("Errore nel reperire le coordinate della cabina. Cabina non trovata");
            }
            System.out.println("Cabina in posizione (" + cabinCoord[0] + ", " + cabinCoord[1] + ") occupata da:");
            List<InhabitantsType> inhabitants = cabin.getInhabitants();
            for (int i = 0; i < inhabitants.size(); i++) {
                System.out.println("[" + i + "] " + inhabitants.get(i));
            }

            // Remove automatically one inhabitant
            cabin.removeAnAstroDude();
            System.out.println("Rimosso automaticamente un membro dell'equipaggio dalla cabina in posizione ("
                    + cabinCoord[0] + ", " + cabinCoord[1] + ").");
        }

    this.setUsed(true);
    }
}

