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

    public int getCrewNumberToRemove() {
        return crewNumberToRemove;
    }

    public void defeat(Player player){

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

    public void attackResult(Player player) {
        ShipBoard shipBoard = player.getShipBoard();
        int totalFirePower = 0;

        // Scanner for user input
        Scanner scanner = new Scanner(System.in);

        // Get all the coordinates of the cannons
        List<int[]> cannonCoordinates = shipBoard.getAllCoordinates(ShipComponentType.CANNON);

        // For each cannon, check if it is a double cannon and activate it
        for (int[] coord : cannonCoordinates) {
            // Get the cannon at the coordinate
            ShipComponent cannon = shipBoard.getComponent(coord[0], coord[1]);
            Side side = cannon.getPointing();

            // Check if the cannon is double
            if (shipBoard.getTotalBattery() > 0) {
                // Check if the cannon is double
                if (cannon.isDouble()) {
                    System.out.println("Trovato cannone doppio alla coordinata: x" + coord[0] + " y" + coord[1] + ". Direzione: " + side);
                    System.out.println("Digita 'a' per attivarlo, altrimenti premi un altro tasto.");

                    // Get the user's input
                    String input = scanner.nextLine();

                    // Activate the cannon if the user wants to
                    if (input.equals("a")) {
                        try {
                            cannon.activate();
                            System.out.println("Cannone attivato!");
                            if (side == Side.NORTH) {
                                totalFirePower += 2;
                            }
                            else{
                                totalFirePower += 1;
                            }
                        } catch (Exception e) {
                            System.err.println("Il giocatore ha rifiutato l'attivazione del cannone.");
                            if (side == Side.NORTH) {
                                totalFirePower += 1;
                            }
                            else{
                                totalFirePower += 0.5;
                            }
                        }
                    } else {
                        System.out.println("Cannone non attivato.");
                        if (side == Side.NORTH) {
                            totalFirePower += 1;
                        }
                        else{
                            totalFirePower += 0.5;
                        }
                    }
                } else {
                    if (side == Side.NORTH) {
                        totalFirePower += 1;
                    }
                    else{
                        totalFirePower += 0.5;
                    }
                }
            } else  {
                System.out.println("Non hai abbastanza batterie per attivare i cannoni doppi.");
            }
        }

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