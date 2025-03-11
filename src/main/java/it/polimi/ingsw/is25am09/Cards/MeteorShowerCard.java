package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.CardsObject.*;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.PhysicalComponents.*;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.Boards.*;
import it.polimi.ingsw.is25am09.ShipComponents.*;

import java.util.*;

public class MeteorShowerCard extends Card {
    private final List<Meteor> meteorsList;

    public MeteorShowerCard(String name, int dayToUse, boolean usableOnce, Game game,
                            List<Meteor> meteorsList) {
        super(name, dayToUse, usableOnce, game);
        this.meteorsList = meteorsList;
    }

    @Override
    public List<Meteor> getMeteorsList() {
        return meteorsList;
    }

    @Override
    public void attackResult(List<Player> players){

        if (players.isEmpty()) return;

        List<Meteor> metList = getMeteorsList();
        Player firstDefeated = players.getFirst();
        ShipBoard shipBoard = firstDefeated.getShipBoard();
        Dice dice = new Dice("Dado", "semplicementeUnDado", 6);
        Scanner scanner = new Scanner(System.in);
        // List of directions of shots and if it is valid
        int[] directions = new int[metList.size()];
        boolean[] valid = new boolean[metList.size()];

        int shotIndex = 0;
        Map<Player, List<int[]>> playerShields = new HashMap<>();

        for (Player player : players) {
            ShipBoard board = player.getShipBoard();

            List<int[]> shieldsCoords = board.getAllCoordinates(ShipComponentType.SHIELD);
            playerShields.put(player, shieldsCoords);

            for (Meteor shot : metList) {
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
                        System.out.println("I meteoriti vi hanno mancati, che fortuna! (per tutti i giocatori)");
                    } else {
                        System.out.println("I meteoriti punteranno in direzione " + directions[shotIndex] + " direzione " + shotSide + " (per tutti i giocatori)");
                    }
                }

                if (valid[shotIndex]) {
                    if (((shotSide == Side.NORTH || shotSide == Side.SOUTH) && !board.isUsableCoordinates(directions[shotIndex], -1))
                            || ((shotSide == Side.EAST || shotSide == Side.WEST) && !board.isUsableCoordinates(-1, directions[shotIndex]))) {

                        List<ShipComponent> attackedList;
                        if ((shotSide == Side.NORTH || shotSide == Side.SOUTH)) {
                            try {
                                attackedList = board.getAllComponentsAtColumn(directions[shotIndex], shotSide);
                            } catch (Exception e) {
                                throw new RuntimeException("Errore nella rimozione del componente");
                            }
                        } else {
                            try {
                                attackedList = board.getAllComponentsAtRow(directions[shotIndex], shotSide);
                            } catch (Exception e) {
                                throw new RuntimeException("Errore nella rimozione del componente");
                            }
                        }

                        if (shotSize >= 1) { // Heavy shot, it can be blocked just by cannons pointing in the same direction

                            for (ShipComponent component : attackedList) {
                                if (component.getType() == ShipComponentType.CANNON && component.getPointing() == shotSide) {

                                    if (component.isDouble() && board.getTotalBattery() > 0) {
                                        System.out.println(player.getName() + ", Meteorite gigante in arrivo, vuoi attivare il cannone doppio per bloccarlo? (y/n)");
                                        input = scanner.nextLine();

                                        if (input.equalsIgnoreCase("y")) {
                                            try {
                                                component.activate();
                                                isBlocked = true;
                                                System.out.println("Il colpo è stato bloccato!");
                                            } catch (Exception e) {
                                                throw new RuntimeException("Attivazione annullata");
                                            }
                                        }
                                    } else {   // single cannon
                                        System.out.println("Meteorite gigante! Ma il tuo cannone ti difenderà la nave!");
                                        isBlocked = true;
                                    }

                                    break;
                                }
                            }

                            if (!isBlocked) {
                                System.out.println("Meteorite gigante in arrivo! Non puoi evitarlo!");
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
                            }
                            continue;
                        }

                        // Light shot, it can be blocked:
                        // Check if the frontal component is a Pipe
                        if(attackedList.getFirst().getType().equals(ShipComponentType.PIPE)) {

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
                                System.out.println("Meteorite in arrivo! Non puoi evitarlo!");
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
                            }
                        }
                        else{
                            System.out.println("Il colpo è rimbalzato senza causare alcun danno alla nave!");
                        }
                    } else {
                        System.out.println("Il meteorite non ha fatto danni: non avevi nessun componente in quella direzione!");
                    }
                    shotIndex += 1;
                }
                shotIndex = 0;
            }
        }
    }

}


