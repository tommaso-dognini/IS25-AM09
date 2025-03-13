package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.CardsObject.*;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import it.polimi.ingsw.is25am09.Boards.*;
import java.util.List;
import java.util.ArrayList;
import  java.util.Scanner;

public class AbandonedShipCard extends Card {
    public final int priceInCrew;
    public final int numCosmicCredits;

    public AbandonedShipCard(String name, int dayToUse, boolean usableOnce, Game game,
                             int priceInCrew, int numCosmicCredits) {
        super(name, dayToUse, usableOnce, game);
        this.priceInCrew = priceInCrew;
        this.numCosmicCredits = numCosmicCredits;
    }

    @Override
    public int getPriceInCrew() {
        return priceInCrew;
    }

    @Override
    public int getNumCosmicCredits() {
        return numCosmicCredits;
    }

    @Override
    public void acceptPaymentAndReward(Player player) throws Exception{
        Scanner scanner = new Scanner(System.in);
        ShipBoard board = player.getShipBoard();
        List<int[]> cabinCoords = board.getAllCoordinates(ShipComponentType.CABIN);
        int removedCount = 0;
        int penalty = priceInCrew;

        // While the number of removed crew members is less than the penalty
        while (removedCount < penalty) {
            System.out.println("Devi rimuovere " + (penalty - removedCount) + " membri dell'equipaggio.");

            // Get the list of cabins with crew members
            List<ShipComponent> cabinsWithCrew = new ArrayList<>();
            for (int[] coord : cabinCoords) {
                ShipComponent cabin = board.getComponent(coord[0], coord[1]);
                if (!cabin.getInhabitants().isEmpty()) {
                    cabinsWithCrew.add(cabin);
                }
            }

            // If there are no cabins with crew members, break the loop
            if (cabinsWithCrew.isEmpty()) {
                System.out.println("Non ci sono cabine con equipaggio residuo.");
                break;
            }

            // Print the list of cabins with crew members
            System.out.println("Lista delle cabine con equipaggio:");
            for (int i = 0; i < cabinsWithCrew.size(); i++) {
                int[] cCoord = null;
                try {
                    cCoord = board.getComponentCoordinates(cabinsWithCrew.get(i));
                } catch (Exception e) {
                    throw new Exception("Errore nel recupero delle coordinate della cabina. Cabina non trovata");
                }
                System.out.println("[" + i + "] Cabina in posizione (" + cCoord[0] + ", " + cCoord[1] + "): " + cabinsWithCrew.get(i).getInhabitants());
            }

            // Ask the player to choose the cabin from which to remove a crew member
            System.out.println("Scegli l'indice della cabina da cui rimuovere un membro:");
            int idx = scanner.nextInt();
            scanner.nextLine();

            // Check if the index is valid
            if (idx < 0 || idx >= cabinsWithCrew.size()) {
                System.out.println("Indice non valido.");
                continue;
            }

            // Remove a crew member from the selected cabin
            System.out.println("Equipaggio precedente: " + cabinsWithCrew.get(idx).getInhabitants());
            cabinsWithCrew.get(idx).removeAnAstroDude();
            System.out.println("Rimosso un membro dall'equipaggio dalla cabina selezionata.");
            System.out.println("Equipaggio attuale: " + cabinsWithCrew.get(idx).getInhabitants());
            removedCount++;
        }

        // Add the cosmic credits to the player
        System.out.println("Numero precedente di crediti cosmici: " + player.getNumCosmicCredits());
        player.setNumCosmicCredits(player.getNumCosmicCredits() + this.getNumCosmicCredits());
        System.out.println("Numero attuale di crediti cosmici: " + player.getNumCosmicCredits());

        // Set the card as used
        this.setUsed();
    }

    @Override
    public void decline(Player player) {
        System.out.println("Hai rifiutato la carta");
    }
}
