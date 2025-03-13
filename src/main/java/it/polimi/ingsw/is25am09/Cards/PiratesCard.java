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
    private List<Integer> shotsDirections;
    private List<Boolean> validShots;

    public PiratesCard(String name, int dayToUse, boolean usableOnce, Game game,
                       int numCosmicCredits, int firePower, List<Shot> shotsList) {
        super(name, dayToUse, usableOnce, game, numCosmicCredits, firePower);
        this.shotsList = shotsList;
    }

    @Override
    public List<Player> getDefeatedPlayers() {
        return defeatedPlayers;
    }

    @Override
    public List<Shot> getShotsList() {
        return shotsList;
    }

    @Override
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
    public void defeated(Player player, int pos) throws Exception{
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("Il seguente giocatore non può eseguire l'azione richiesta");
        }
        if(pos <= 0 || pos > 4){
            throw new Exception("L'indice di posizione del giocatore è fuori dal range");
        }

        List<Shot> shList = getShotsList();

        // List of directions of shots and if it is valid
        int shotIndex = 0;
        Map<Player, List<int[]>> playerShields = new HashMap<>();

        ShipBoard board = player.getShipBoard();

        List<int[]> shieldsCoords = board.getAllCoordinates(ShipComponentType.SHIELD);
        playerShields.put(player, shieldsCoords);

        for (Shot shot : shList) {
            Side shotSide = shot.getSide();
            int shotSize = shot.getSize();
            boolean isBlocked = false;
            String input;

            /* da mettere nel game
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
                    System.out.println("Le cannonate non sono andate a buon fine, che fortuna! (per tutti i giocatori)");
                } else {
                    System.out.println("Le cannonate punteranno in direzione " + getShotsDirections(shotIndex) + " direzione " + shotSide + " (per tutti i giocatori)");
                }
            }
            */

            if (getValidShots(shotIndex)) {
                if (((shotSide == Side.NORTH || shotSide == Side.SOUTH) && !board.isUsableCoordinates(getShotsDirections(shotIndex), -1))
                        || ((shotSide == Side.EAST || shotSide == Side.WEST) && !board.isUsableCoordinates(-1, getShotsDirections(shotIndex)))) {
                    if (shotSize >= 1) { // Heavy shot, it can't be blocked
                        System.out.println("Cannonata pesante! Non puo essere difesa!");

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

                        System.out.println("Il colpo ha distrutto un componente");
                    }
                } else {
                    System.out.println("Il colpo non è andato a buon fine, non avevi nessun componente in quella direzione!");
                }
            }
            shotIndex++;
        }
    }

    @Override
    public void attackResult(Player player) throws Exception{
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("Il seguente giocatore non può eseguire l'azione richiesta");
        }
        ShipBoard shipBoard = player.getShipBoard();

        double totalFirePower = super.getFireOrCannonPower();

        System.out.println("Potenza di fuoco complessiva: " + totalFirePower);
        if (totalFirePower > getFirePower()) {
            System.out.println("Hai sconfitto l'avversario!");
            setDefeated(true);
        } else if (totalFirePower < getFirePower()) {
            System.out.println("Non hai sconfitto l'avversario!");
            addDefeatedPlayer(player);
        } else {
            System.out.println("Pareggio!");
        }
    }
}
