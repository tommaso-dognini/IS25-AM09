package it.polimi.ingsw.is25am09.Model.Cards;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;

import java.util.*;


// COME GESTIRE L'ALTERNARSI DEI GIOCATORI?
// QUANDO CAMBIA PLAYER BISOGNA RIPARTIRE DALLO STATO 1, NON 0

/* CONTROLLI SOLO SU FUNZIONI ESPOSTE NELL'INTERFACCIA, LE ALTRE NO.
OGNI VOLTA CHE PASSO AL GIOCATORE SUCCESSIVO DEVO RIMETTERE LO STATO A 0
state = 0 -> Pirates attack players (computation of firepowers)
state = 1 -> remove an inhabitant from a cabin, "remainingToRemove" times
state = 4 -> accept or decline the reward
state = -1 -> effect terminated
 */

/*
if (this.game.getInternalState() != 0 || !this.game.getCurrentCard().getName().equals("Slavers")
                || this.game.getStatesMap().get("TURN") == this.game.getState())
 */

// this.game.setInternalState(NUMERO STATO);

public class SlaversCard extends AdvancedEnemiesCard {
    private final int crewNumberToRemove;
    private int remainingToRemove;

    public SlaversCard(String name, int dayToUse, boolean usableOnce, Game game, int level,
                       int numCosmicCredits, int firePower, int crewNumberToRemove) {
        super(name, dayToUse, usableOnce, game, level, numCosmicCredits, firePower);
        this.crewNumberToRemove = crewNumberToRemove;
        this.remainingToRemove = crewNumberToRemove;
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
        if (this.game.getInternalState() != 1 || !this.game.getCurrentCard().getName().equals("Slavers")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception ("Invalid action");
        }
        if(player != this.game.getCurrentPlayer()) {
            throw new Exception("Il giocatore non può eseguire l'azione richiesta");
        }

        ShipComponent cabin = player.getShipBoard().getComponent(x, y);

        if(player.getShipBoard().getAllComponents(ShipComponentType.CABIN).contains(cabin) == false){
            throw new Exception("Il componente non è presente nella plancia della nave del giocatore corrente");
        }
        if(cabin.getType() != ShipComponentType.CABIN){
            throw new Exception("Il componente non è cabina");
        }
        if(getRemainingToRemove() <= 0 ){
            throw new Exception("Errore nel conteggio degli abitanti da rimuovere");
        }

        //try to remove an inhabitant from the cabin
        try{
            cabin.removeAnAstroDude();
        } catch (Exception e) {     // PROBABILMENTE NON SERVE LANCIARE L'ECCEZIONE, BENSI' SOLO STAMPARE IL MESSAGGIO NEL CATCH
            throw new Exception(e);
        }

        setRemainingToRemove(getRemainingToRemove() - 1);
        System.out.println("Inhabitant removed. Remaining to remove: " + getRemainingToRemove());

        if(getRemainingToRemove() == 0){
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
    }

    @Override
    public void setProperNumberToRemove(Player player) throws Exception {

        if (player != this.game.getCurrentPlayer()) {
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

        System.out.println("Inhabitants to remove: " + getRemainingToRemove());

        if(getRemainingToRemove() == 0){
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
        else {
            this.game.setInternalState(1);
        }
    }

/*  public void applyEffect(Player player) throws Exception {
        if (this.game.getInternalState() != 2 || !this.game.getCurrentCard().getName().equals("Slavers")
                || this.game.getStatesMap().get("TURN") == this.game.getState()) {
            new Exception ("Invalid action");
        }
        if (player != this.game.getCurrentPlayer()) {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }

        // Get all the coordinates of the cabins
        ShipBoard shipBoard = player.getShipBoard();
        List<int[]> cabinCoordinates = shipBoard.getAllCoordinates(ShipComponentType.CABIN);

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

    }
*/
    @Override
    // once defeated (getDefeated() == true), the player can get or refuse the reward (in the Game class)
    public void attackResult(Player player) throws Exception{
        if (this.game.getInternalState() != 0 || !this.game.getCurrentCard().getName().equals("Slavers")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception ("Invalid action");
        }
        if(player != this.game.getCurrentPlayer())
        {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }

        double totalFirePower = super.getFireOrCannonPower();

        System.out.println("Potenza di fuoco complessiva: " + totalFirePower);
        if(totalFirePower > getFirePower()){
            System.out.println("Hai sconfitto l'avversario!");
            super.defeated = true;
            this.game.setInternalState(4);
        }
        else if(totalFirePower < getFirePower()){
            System.out.println("Non hai sconfitto l'avversario!");
            setProperNumberToRemove(player);    // si parte da questo metodo, poi si gestisce la logica degli stati
        }
        else{
            System.out.println("Pareggio!");
            this.game.setInternalState(-1);   // next player will start from state 0
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
    }

    @Override
    public void acceptReward(Player player) throws Exception {
        if (this.game.getInternalState() != 4 || !this.game.getCurrentCard().getName().equals("Slavers")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception ("Invalid action");
        }
        if (player != this.game.getCurrentPlayer())
        {
            throw new Exception("The selected player cannot execute the requested action");
        }
        if (getDefeated()) {
            player.setNumCosmicCredits(player.getNumCosmicCredits() + getNumCosmicCredits());
            this.getGame().getFlightBoard().moveRocket(player.getRocket(), -getDayToUse());
            System.out.println("Reward accepted. Your total cosmic credits: " + player.getNumCosmicCredits());
            System.out.println("Your rocket position: lap: " + player.getRocket().getLap() + " position: " + game.getFlightBoard().getRocketPosition(player.getRocket()));
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        } else {
            throw new Exception("Advanced Enemy Card not defeated!");
        }
    }

    @Override
    public void declineReward(Player player) throws Exception {
        if (this.game.getInternalState() != 4 || !this.game.getCurrentCard().getName().equals("Slavers")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception ("Invalid action");
        }
        if (player != this.game.getCurrentPlayer()) {
            throw new Exception("The selected player cannot execute the requested action");
        }
        if (getDefeated()) {
            System.out.println("Reward declined");
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        } else {
            throw new Exception("Advanced Enemy Card not defeated!");
        }
    }

    @Override
    public void applyEffectCard() throws Exception {
        try {
            this.attackResult(this.game.getCurrentPlayer());
        } catch (Exception e) {
            throw new Exception(e);
        }
    }
}