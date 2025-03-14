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
    private int remainingToRemove;

    public SlaversCard(String name, int dayToUse, boolean usableOnce, Game game,
                       int numCosmicCredits, int firePower, int crewNumberToRemove) {
        super(name, dayToUse, usableOnce, game, numCosmicCredits, firePower);
        this.crewNumberToRemove = crewNumberToRemove;
    }

    @Override
    public int getCrewNumberToRemove() {
        return crewNumberToRemove;
    }

    public int getRemainingToRemove() {
        return remainingToRemove;
    }

    @Override
    public void setRemainingToRemove(int remainingToRemove) {
        this.remainingToRemove = remainingToRemove;
    }

    @Override
    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
        if(player != super.getGame().getCurrentPlayer()) {
            throw new Exception("Il seguente giocatore non può eseguire l'azione richiesta");
        }
        ShipComponent cabin = player.getShipBoard().getComponent(x, y);

        if(player.getShipBoard().getAllComponents(ShipComponentType.CABIN).contains(cabin) == false){
            throw new Exception("Il componente non è presente nella plancia della nave del giocatore corrente");
        }
        if(cabin.getType() != ShipComponentType.CABIN){
            throw new Exception("Il componente non è cabina");
        }
        if(getRemainingToRemove() <= 0 ){
            throw new Exception("metodo chiamato inutilmente: non c'è il bisogno di rimuovere altri abitanti");
        }

        //try to remove an inhabitant from the cabin
        try{
            cabin.removeAnAstroDude();
        } catch (Exception e) {
            throw new Exception(e);
        }

        setRemainingToRemove(getRemainingToRemove() - 1);
        System.out.println("Inhabitant removed. Remaining to remove: " + getRemainingToRemove());
    }

    @Override
    public void setProperNumberToRemove(Player player) throws Exception {
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }
        ShipBoard shipBoard = player.getShipBoard();
        setRemainingToRemove(crewNumberToRemove);
        int totalAvailable = 0;

        // Get all the coordinates of the cabins
        List<int[]> cabinCoordinates = shipBoard.getAllCoordinates(ShipComponentType.CABIN);

        for (int[] coord : cabinCoordinates) {
            ShipComponent cabin = shipBoard.getComponent(coord[0], coord[1]);
            totalAvailable += cabin.getInhabitants().size();
        }

        if (totalAvailable < crewNumberToRemove) {
            System.out.println("Not enough inhabitants available. Maximum removable inhabitants: " + totalAvailable);
            setRemainingToRemove(totalAvailable);
        }
    }

    // DA INSERIRE NEL GAME:
        /* Loop over all cabins repeatedly until enough inhabitants are removed or no removal is made in a full round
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
                    // FARE SCEGLIERE SE RIMUOVERE L'ABITANTE E IN CASO POSITIVO CHIAMARE removeAnInhabitant
                }
            }
        }
        */

    @Override
    // once defeated (getDefeated() == true), the player can get or refuse the reward (in the Game class)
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
        }
        else if(totalFirePower < getFirePower()){
            System.out.println("Non hai sconfitto l'avversario!");
            setProperNumberToRemove(player);    // si parte da questo metodo, poi si gestisce la logica nel Game
        }
        else{
            System.out.println("Pareggio!");
        }
    }

}