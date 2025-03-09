package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.AdvancedEnemiesCard;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Side;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Player.Player;

import java.util.List;
import java.util.Scanner;

public class PiratesCard extends AdvancedEnemiesCard {
    public List<Shot> shotsList;

    public PiratesCard(String name, int dayToUse, boolean usableOnce, Game game,
                       int numCosmicCredits, int firePower, List<Shot> shotsList) {
        super(name, dayToUse, usableOnce, game, numCosmicCredits, firePower);
        this.shotsList = shotsList;
    }

    public List<Player> getDefeatedPlayers() {
        return defeatedPlayers;
    }

    public void shotResult(){

    }

    public void defeated(List<Player> players) {
        if (players.isEmpty()) return;

        Player firstDefeated = players.getFirst();
        ShipBoard shipBoard = firstDefeated.getShipBoard();
        Dice dice = new Dice(Dado, semplicementeUnDado, 6);

        Scanner scanner = new Scanner(System.in);
        System.out.println(firstDefeated.getName() + ", premi \"d\" per lanciare i dadi!");

        String input;
        do {
            input = scanner.nextLine();
        } while (!input.equals("d"));

        int row = dice.rollTheDice();
        int col = dice.rollTheDice();

        boolean validRow = shipBoard.isACoordinateInsideBoard(row);
        boolean validCol = shipBoard.isACoordinateInsideBoard(col);

        if (!validRow && !validCol) {
            System.out.println("Le cannonate non sono andate a buon fine, che fortuna!");
            return;
        }

        System.out.println("Le cannonate punteranno alla riga " + row + " o alla colonna " + col);

        // map: player -> his shields' coordinates
        Map<Player, List<ComponentCoordinates>> playerShields = new HashMap<>();

        // get all the shields' coordinates for each player (once instead of multiple times)
        for (Player player : players) {
            ShipBoard board = player.getShipBoard();
            List<ComponentCoordinates> shieldsCoords = board.getAllCoordinates(ShipComponentType.SHIELD);
            playerShields.put(player, shieldsCoords);
        }

        for (Shot shot : shotsList) {
            Side shotSide = shot.getSide();
            int shotSize = shot.getSize();

            for (Player player : players) {
                ShipBoard board = player.getShipBoard();
                boolean isBlocked = false;

                if (shotSize >= 1) { // Heavy shot, it can't be blocked
                    System.out.println("Cannonata pesante! Un componente della navicella è stato distrutto.");

                    if ((shotSide == Side.NORTH || shotSide == Side.SOUTH) && validCol) {
                        board.removeComponentAtColumn(col, shotSide);
                    } else if ((shotSide == Side.EAST || shotSide == Side.WEST) && validRow) {
                        board.removeComponentAtRow(row, shotSide);
                    }

                    continue;
                }

                // Light shot, it can be blocked
                List<ComponentCoordinates> shieldCoords = playerShields.get(player);

                for (ComponentCoordinates coord : shieldCoords) {
                    ShieldComponent shield = (ShieldComponent) board.getComponent(coord);

                    if (shield.isSideProtected(shotSide) && board.getTotalBattery() > 0) {
                        System.out.println(player.getName() + ", vuoi attivare lo scudo per bloccare il colpo? (y/n)");
                        input = scanner.nextLine();

                        if (input.equalsIgnoreCase("y")) {
                            shield.activate();
                            isBlocked = true;
                            System.out.println("Il colpo è stato bloccato!");
                        }
                        break;
                    }
                }

                if (!isBlocked) {
                    if ((shotSide == Side.NORTH || shotSide == Side.SOUTH) && validCol) {
                        board.removeComponentAtColumn(col, shotSide);
                    } else if ((shotSide == Side.EAST || shotSide == Side.WEST) && validRow) {
                        board.removeComponentAtRow(row, shotSide);
                    }

                    System.out.println("Il colpo ha distrutto un componente");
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
            setDefeatedOrAllAttacked(true);
            acceptOrDeclineReward(player);
        }
        else if(playerFirePower < getFirePower()){
            System.out.println("Non hai sconfitto l'avversario!");
            addDefeatedPlayer(player);
        }
    }

}