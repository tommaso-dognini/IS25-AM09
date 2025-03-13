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
    public int priceInCrew;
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
    public void decreasePriceInCrew() throws Exception {
        if (priceInCrew > 0) {
            priceInCrew--;
        }
        else {
            throw new Exception("Già rimosso tutto");
        }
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
        // Set the card as used
        this.setUsed();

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
        }

    }

    @Override
    public void removeAstro(int x, int y) throws Exception{
        ShipComponent selected;
        try {
            selected = super.getGame().getCurrentPlayer().getShipBoard().getComponent(x, y);
        } catch (Exception e) {
            throw new Exception("Errore nel recupero della componente della nave");
        }

        if (selected.getType() != ShipComponentType.CABIN) {
            throw new Exception("La componente selezionata non è una cabina");
        }

        if (selected.getInhabitants().isEmpty()) {
            throw new Exception("La cabina selezionata non ha equipaggio");
        }

        try {
            this.decreasePriceInCrew();
        }
        catch (Exception e) {
            throw new Exception("Errore nel decremento del prezzo in equipaggio");
        }

        selected.removeAnAstroDude();
    }

    @Override
    public void decline(Player player) {
        System.out.println("Hai rifiutato la carta");
    }
}
