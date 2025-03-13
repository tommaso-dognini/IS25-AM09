package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.PhysicalComponents.*;
import it.polimi.ingsw.is25am09.Boards.*;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import java.util.List;
import java.util.Scanner;
import java.util.ArrayList;

public class SlaversCard extends AdvancedEnemiesCard {
    private final int crewNumberToRemove;

    public SlaversCard(String name, int dayToUse, boolean usableOnce, Game game,
                       int numCosmicCredits, int firePower, int crewNumberToRemove) {
        super(name, dayToUse, usableOnce, game, numCosmicCredits, firePower);
        this.crewNumberToRemove = crewNumberToRemove;
    }

    @Override
    public int getCrewNumberToRemove() {
        return crewNumberToRemove;
    }

    @Override
    public void defeat(Player player) throws Exception{
        if(player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }

        ShipBoard shipBoard = player.getShipBoard();
        int remainingToRemove = crewNumberToRemove;
        int totalAvailable = 0;

        // Scanner for user input
        Scanner scanner = new Scanner(System.in);

        // Get all the coordinates of the cabins
        List<int[]> cabinCoordinates = shipBoard.getAllCoordinates(ShipComponentType.CABIN);

        for (int[] coord : cabinCoordinates) {
            ShipComponent cabin = shipBoard.getComponent(coord[0], coord[1]);
            totalAvailable += cabin.getInhabitants().size();
        }

        if(totalAvailable < crewNumberToRemove){
            System.out.println("Not enough inhabitants available. Maximum removable inhabitants: " + totalAvailable);
            remainingToRemove = totalAvailable;
        }

        // Loop over all cabins repeatedly until enough inhabitants are removed or no removal is made in a full round
        while (remainingToRemove > 0) {
            for (int[] coord : cabinCoordinates) {
                if (remainingToRemove <= 0) {
                    break;
                }
                ShipComponent cabin = shipBoard.getComponent(coord[0], coord[1]);
                // Make a copy of the inhabitants list to avoid concurrent modification issues
                List<InhabitantsType> inhabitants = new ArrayList<>(cabin.getInhabitants());

                if (inhabitants.isEmpty()) {
                    continue;
                }

                for (InhabitantsType inhabitant : inhabitants) {
                    if (remainingToRemove <= 0) {
                        break;
                    }
                    System.out.println("Cabin at coordinate " + coord[0] + ", " + coord[1] + " contains inhabitant: " + inhabitant.toString());
                    System.out.println("Type 'r' to remove this inhabitant, or any other key to skip.");
                    String input = scanner.nextLine();

                    if (input.equals("r")) {
                        cabin.removeAnAstroDude();
                        remainingToRemove--;
                        System.out.println("Inhabitant removed. Remaining to remove: " + remainingToRemove);
                    }
                }
            }
        }
    }

    @Override
    public void attackResult(Player player) throws Exception{
        if(player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }

        double totalFirePower = super.getFireOrCannonPower();

        System.out.println("Potenza di fuoco complessiva: " + totalFirePower);
        if(totalFirePower > getFirePower()){
            System.out.println("Hai sconfitto l'avversario!");
            setDefeated(true);
            acceptOrDeclineReward(player);
        }
        else if(totalFirePower < getFirePower()){
            System.out.println("Non hai sconfitto l'avversario!");
            defeat(player);
        }
        else{
            System.out.println("Pareggio!");
        }
    }

}