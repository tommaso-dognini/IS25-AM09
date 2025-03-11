package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.PhysicalComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Player.Player;

import java.util.List;
import java.util.Scanner;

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

        // Scanner for user input
        Scanner scanner = new Scanner(System.in);

        // Get all the coordinates of the cabins
        List<ComponentCoordinates> cabinCoordinates = shipBoard.getAllCoordinates(ShipComponentType.CABIN);

        for (ComponentCoordinates coord : cabinCoordinates) {
            ShipComponent cabin = shipBoard.getComponent(coord);
            totalAvailable += cabin.getInhabitants().size();
        }

        if(totalAvailable < crewNumberToRemove){
            System.out.println("Not enough inhabitants available. Maximum removable inhabitants: " + totalAvailable);
            remainingToRemove = totalAvailable;
        }

        // Loop over all cabins repeatedly until enough inhabitants are removed or no removal is made in a full round
        while (remainingToRemove > 0) {
            for (ComponentCoordinates coord : cabinCoordinates) {
                if (remainingToRemove <= 0) {
                    break;
                }
                ShipComponent cabin = shipBoard.getComponent(coord);
                // Make a copy of the inhabitants list to avoid concurrent modification issues
                List<InhabitantsType> inhabitants = new ArrayList<>(cabin.getInhabitants());

                if (inhabitants.isEmpty()) {
                    continue;
                }

                for (Inhabitant inhabitant : inhabitants) {
                    if (remainingToRemove <= 0) {
                        break;
                    }
                    System.out.println("Cabin at coordinate " + coord.toString() + " contains inhabitant: " + inhabitant.toString());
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
        int playerFirePower = 0;

        // Scanner for user input
        Scanner scanner = new Scanner(System.in);

        // Get all the coordinates of the cannons
        List<ComponentCoordinates> cannonCoordinates = shipBoard.getAllCoordinates(ShipComponentType.CANNON);

        // For each cannon, check if it is a double cannon and activate it
        for (ComponentCoordinates coord : cannonCoordinates) {
            // Get the cannon at the coordinate
            ShipComponent cannon = shipBoard.getComponent(coord);

            // Check if the cannon is double
            if (cannon.isDouble()) {
                System.out.println("Trovato cannone doppio alla coordinata: " + coord.toString());
                System.out.println("Digita 'a' per attivarlo, altrimenti premi un altro tasto.");

                // Get the user's input
                String input = scanner.nextLine();

                // Activate the cannon if the user wants to
                if (input.equals("a")) {
                    cannon.activate();
                    playerFirePower += 2;
                    System.out.println("Cannone doppio attivato!, Potenza di fuoco + 2");

                } else {
                    System.out.println("Cannone doppio non attivato");
                }
            }
            else{
                playerFirePower += 1;
            }
        }

        System.out.println("Potenza di fuoco complessiva: " + playerFirePower);
        if(playerFirePower > getFirePower()){
            System.out.println("Hai sconfitto l'avversario!");
            setDefeated(true);
            acceptOrDeclineReward(player);
        }
        else if(playerFirePower < getFirePower()){
            System.out.println("Non hai sconfitto l'avversario!");
            defeat(player);
        }
        else{
            System.out.println("Pareggio!");
        }
    }

}