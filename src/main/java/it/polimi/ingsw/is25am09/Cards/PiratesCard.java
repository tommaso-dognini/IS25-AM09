package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import it.polimi.ingsw.is25am09.Game.Game;
import  it.polimi.ingsw.is25am09.Boards.*;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Player.Player;
import java.util.*;

public class PiratesCard extends AdvancedEnemiesCard {
    private final List<Shot> shotsList;

    public PiratesCard(String name, int dayToUse, boolean usableOnce, Game game,
                       int numCosmicCredits, int firePower, List<Shot> shotsList) {
        super(name, dayToUse, usableOnce, game, numCosmicCredits, firePower);
        this.shotsList = shotsList;
    }

    public List<Player> getDefeatedPlayers() {
        return defeatedPlayers;
    }

    public List<Shot> getShotsList() {
        return shotsList;
    }

    public void defeated(List<Player> players) {
        if (players.isEmpty()) return;

        List<Shot> shList = getShotsList();
        Player firstDefeated = players.getFirst();
        ShipBoard shipBoard = firstDefeated.getShipBoard();
        Dice dice = new Dice("Dado", "semplicementeUnDado", 6);
        Scanner scanner = new Scanner(System.in);
        // List of directions of shots and if it is valid
        int[] directions = new int[shList.size()];
        boolean[] valid = new boolean[shList.size()];

        int shotIndex = 0;
        Map<Player, List<int[]>> playerShields = new HashMap<>();

        for (Player player : players) {
            ShipBoard board = player.getShipBoard();

            List<int[]> shieldsCoords = board.getAllCoordinates(ShipComponentType.SHIELD);
            playerShields.put(player, shieldsCoords);

            for (Shot shot : shList) {
                Side shotSide = shot.getSide();
                int shotSize = shot.getSize();
                boolean isBlocked = false;
                String input;

                if (player == players.getFirst()) {
                    // Get the coordinates of the first defeated player, who will slice the dice
                    System.out.println(firstDefeated.getName()
                            + ", premi \"d\" per lanciare i dadi per il tiro "
                            + (shotIndex + 1) + "!");

                    do {
                        input = scanner.nextLine();
                    } while (!input.equals("d"));

                    // Save the dice roll in the directions array
                    directions[shotIndex] = dice.rollTheDice() + dice.rollTheDice();

                    if (shotSide == Side.NORTH || shotSide == Side.SOUTH) {
                        valid[shotIndex] = board.isValidCoordinates(directions[shotIndex], -1);
                    } else {
                        valid[shotIndex] = board.isValidCoordinates(-1, directions[shotIndex]);
                    }

                    if (valid[shotIndex]) {
                        System.out.println("Le cannonate non sono andate a buon fine, che fortuna! (per tutti i giocatori)");
                    } else {
                        System.out.println("Le cannonate punteranno in direzione " + directions[shotIndex] + " direzione " + shotSide + " (per tutti i giocatori)");
                    }
                }

                if (valid[shotIndex]) {
                    if (((shotSide == Side.NORTH || shotSide == Side.SOUTH) && !board.isUsableCoordinates(directions[shotIndex], -1))
                            || ((shotSide == Side.EAST || shotSide == Side.WEST) && !board.isUsableCoordinates(-1, directions[shotIndex]))) {
                        if (shotSize >= 1) { // Heavy shot, it can't be blocked
                            System.out.println("Cannonata pesante! Non puo essere difesa!");

                            if ((shotSide == Side.NORTH || shotSide == Side.SOUTH)) {
                                try {
                                    board.removeComponentAtColumn(directions[shotIndex], shotSide);
                                } catch (Exception e) {
                                    throw new RuntimeException("Errore nella rimozione del componente");
                                }
                            } else {
                                try {
                                    board.removeComponentAtRow(directions[shotIndex], shotSide);
                                } catch (Exception e) {
                                    throw new RuntimeException("Errore nella rimozione del componente");
                                }
                            }

                            continue;
                        }

                        // Light shot, it can be blocked
                        List<int[]> shieldCoords = playerShields.get(player);
                        for (int[] coord : shieldCoords) {
                            ShipComponent shield = board.getComponent(coord[0], coord[1]);

                            if (shield.isSideProtected(shotSide) && board.getTotalBattery() > 0) {
                                System.out.println(player.getName() + ", vuoi attivare lo scudo per bloccare il colpo? (y/n)");
                                input = scanner.nextLine();

                                if (input.equalsIgnoreCase("y")) {
                                    try {
                                        shield.activate();
                                        isBlocked = true;
                                        System.out.println("Il colpo è stato bloccato!");
                                    } catch (Exception e) {
                                        throw new RuntimeException("Attivazione annullata");
                                    }
                                }
                                break;
                            }
                        }

                        if (!isBlocked) {
                            if ((shotSide == Side.NORTH || shotSide == Side.SOUTH)) {
                                try {
                                    board.removeComponentAtColumn(directions[shotIndex], shotSide);
                                } catch (Exception e) {
                                    throw new RuntimeException("Errore nella rimozione del componente");
                                }
                            } else {
                                try {
                                    board.removeComponentAtRow(directions[shotIndex], shotSide);
                                } catch (Exception e) {
                                    throw new RuntimeException("Errore nella rimozione del componente");
                                }
                            }

                            System.out.println("Il colpo ha distrutto un componente");
                        }
                    } else {
                        System.out.println("Il colpo non è andato a buon fine, non avevi nessun componente in quella direzione!");
                    }
                    shotIndex++;
                }
                shotIndex = 0;
            }
        }
    }


    public void attackResult(Player player) {
        ShipBoard shipBoard = player.getShipBoard();
        double totalFirePower = 0;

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
                            } else {
                                totalFirePower += 1;
                            }
                        } catch (Exception e) {
                            System.err.println("Il giocatore ha rifiutato l'attivazione del cannone.");
                            if (side == Side.NORTH) {
                                totalFirePower += 1;
                            } else {
                                totalFirePower += 0.5;
                            }
                        }
                    } else {
                        System.out.println("Cannone non attivato.");
                        if (side == Side.NORTH) {
                            totalFirePower += 1;
                        } else {
                            totalFirePower += 0.5;
                        }
                    }
                } else {
                    if (side == Side.NORTH) {
                        totalFirePower += 1;
                    } else {
                        totalFirePower += 0.5;
                    }
                }
            } else {
                System.out.println("Non hai abbastanza batterie per attivare i cannoni doppi.");
            }
            System.out.println("Potenza di fuoco complessiva: " + totalFirePower);
            if (totalFirePower > getFirePower()) {
                System.out.println("Hai sconfitto l'avversario!");
                setDefeated(true);
                acceptOrDeclineReward(player);
            } else if (totalFirePower < getFirePower()) {
                System.out.println("Non hai sconfitto l'avversario!");
                addDefeatedPlayer(player);
            } else {
                System.out.println("Pareggio!");
            }
        }
    }
}