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
    private List<Integer> shotsDirections;
    private List<Boolean> validShots;

    public MeteorShowerCard(String name, int dayToUse, boolean usableOnce, Game game,
                            List<Meteor> meteorsList) {
        super(name, dayToUse, usableOnce, game);
        this.meteorsList = meteorsList;
    }

    @Override
    public List<Meteor> getMeteorsList() {
        return meteorsList;
    }

    public void setShotsDirections(int value){
        this.shotsDirections.add(value);
    }

    @Override
    public int getShotsDirections(int index){
        return shotsDirections.get(index);
    }

    @Override
    public void setValidShots(boolean value){
        this.validShots.add(value);
    }

    @Override
    public boolean getValidShots(int index){
        return validShots.get(index);
    }

    @Override
    public void attackResult(Player player, int pos) throws Exception{
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("Il seguente giocatore non può eseguire l'azione richiesta");
        }
        if(pos < 0 || pos >= 4){
            throw new Exception("L'indice di posizione del giocatore è fuori dal range");
        }

        List<Meteor> metList = getMeteorsList();
        Dice dice = new Dice("Dado", "semplicementeUnDado", 6);
        Scanner scanner = new Scanner(System.in);
        // List of directions of shots and if it is valid

        int shotIndex = 0;
        Map<Player, List<int[]>> playerShields = new HashMap<>();

        ShipBoard board = player.getShipBoard();

        List<int[]> shieldsCoords = board.getAllCoordinates(ShipComponentType.SHIELD);
        playerShields.put(player, shieldsCoords);

        for (Meteor shot : metList) {
            Side shotSide = shot.getSide();
            int shotSize = shot.getSize();
            boolean isBlocked = false;
            String input;

            if (pos == 0) {
                // Get the coordinates of the first defeated player, who will slice the dice
                System.out.println(player.getName()
                        + ", premi \"d\" per lanciare i dadi per il tiro "
                        + (shotIndex + 1) + "!");
                do {
                    input = scanner.nextLine();
                } while (!input.equals("d"));

                // Save the dice roll in the directions array
                setShotsDirections(dice.rollTheDice() + dice.rollTheDice());

                if (shotSide == Side.NORTH || shotSide == Side.SOUTH) {
                   setValidShots(board.isValidCoordinates(getShotsDirections(shotIndex), -1));
                } else {
                    setValidShots(board.isValidCoordinates(-1, getShotsDirections(shotIndex)));
                }

                if (!getValidShots(shotIndex)) {
                    System.out.println("I meteoriti vi hanno mancati, che fortuna! (per tutti i giocatori)");
                } else {
                    System.out.println("I meteoriti punteranno in direzione " + getShotsDirections(shotIndex) + " direzione " + shotSide + " (per tutti i giocatori)");
                }
            }

            if (getValidShots(shotIndex)) {
                if (((shotSide == Side.NORTH || shotSide == Side.SOUTH) && !board.isUsableCoordinates(getShotsDirections(shotIndex), -1))
                        || ((shotSide == Side.EAST || shotSide == Side.WEST) && !board.isUsableCoordinates(-1, getShotsDirections(shotIndex)))) {

                    List<ShipComponent> attackedList;
                    if ((shotSide == Side.NORTH || shotSide == Side.SOUTH)) {
                        try {
                            attackedList = board.getAllComponentsAtColumn(getShotsDirections(shotIndex), shotSide);
                        } catch (Exception e) {
                            throw new Exception("Errore nella rimozione del componente");
                        }
                    } else {
                        try {
                            attackedList = board.getAllComponentsAtRow(getShotsDirections(shotIndex), shotSide);
                        } catch (Exception e) {
                            throw new Exception("Errore nella rimozione del componente");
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
                                    board.removeComponentAtColumn(getShotsDirections(shotIndex), shotSide);
                                } catch (Exception e) {
                                    throw new Exception("Errore nella rimozione del componente");
                                }
                            } else {
                                try {
                                    board.removeComponentAtRow(getShotsDirections(shotIndex), shotSide);
                                } catch (Exception e) {
                                    throw new Exception("Errore nella rimozione del componente");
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
                                    board.removeComponentAtColumn(getShotsDirections(shotIndex), shotSide);
                                } catch (Exception e) {
                                    throw new Exception("Errore nella rimozione del componente");
                                }
                            } else {
                                try {
                                    board.removeComponentAtRow(getShotsDirections(shotIndex), shotSide);
                                } catch (Exception e) {
                                    throw new Exception("Errore nella rimozione del componente");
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
            }
            shotIndex += 1;

        }
    }

}


