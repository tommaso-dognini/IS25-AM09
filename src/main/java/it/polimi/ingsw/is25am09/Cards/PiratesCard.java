package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import it.polimi.ingsw.is25am09.Game.Game;
import  it.polimi.ingsw.is25am09.Boards.*;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.Player.Player;
import java.util.*;

// COME GESTIRE L'ALTERNARSI DEI GIOCATORI?
// QUANDO CAMBIA PLAYER BISOGNA RIPARTIRE DALLO STATO 1, NON 0

/* CONTROLLI SOLO SU FUNZIONI ESPOSTE NELL'INTERFACCIA, LE ALTRE NO.
OGNI VOLTA CHE PASSO AL GIOCATORE SUCCESSIVO DEVO RIMETTERE LO STATO A 0
state = 0 -> Roll dices: meteorList.size() times
state = 1 -> apply effect: meteorList.size() times, per player
state = 2 -> activation of the shield
state = 3 -> activation of the double cannon
state = 4 -> effect terminated
 */

/*
if (super.getGame().getInternalState() != 0 || !super.getGame().getCurrentCard().getName().equals("MeteorShower")
                || super.getGame().getStatus() != GameStatus.TURN)
 */

// super.getGame().setInternalState(NUMERO STATO);


public class PiratesCard extends AdvancedEnemiesCard {
    private final List<Shot> shotsList;
    private List<Integer> shotsDirections;
    private List<Boolean> validShots;
    private int numDicesRolled;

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

    // se non viene attivato lo scudo oppure il colpo è un heavyShot (da gestire nel main guardando la dimensione del colpo, altrimenti si usa lightShot e poi in caso questo metodo)
    // nel main se il colpo è pesante bisogna aggiungere:         System.out.println("Cannonata pesante! Non puo essere difesa!");
    // heavyShot quando shotSize >= 1, altrimenti lightShot
    @Override
    public void removeComponent(Player player, int shotIndex) throws Exception {
        if(player != super.getGame().getCurrentPlayer()) {
            throw new Exception("Il seguente giocatore non può eseguire l'azione richiesta");
        }
        if(shotIndex < 0 || shotIndex >= getShotsList().size()) {
            throw new Exception("Indice del colpo non valido");
        }
        ShipBoard board = player.getShipBoard();
        Shot shot = getShotsList().get(shotIndex);
        Side shotSide = shot.getSide();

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
        };
    }

    // se ritorna uno scudo allora va chiamato il metodo activateShield, altrimenti nulla
    @Override
    public ShipComponent lightShot(Player player, int shotIndex) throws Exception {
        if(player != super.getGame().getCurrentPlayer()) {
            throw new Exception("Il seguente giocatore non può eseguire l'azione richiesta");
        }
        if(shotIndex < 0 || shotIndex >= getShotsList().size()) {
            throw new Exception("Indice del colpo non valido");
        }

        ShipBoard board = player.getShipBoard();
        Shot shot = getShotsList().get(shotIndex);
        Side shotSide = shot.getSide();

        if(shot.getSize() >= 1){
            throw new Exception("Cannonata pesante, non leggera!");
        }

        List<int[]> playerShields = board.getAllCoordinates(ShipComponentType.SHIELD);

        for (int[] coord : playerShields) {
            ShipComponent shield = board.getComponent(coord[0], coord[1]);

            if (shield.isSideProtected(shotSide) && board.getTotalBattery() > 0) {
                return shield;
            }
        }
        removeComponent(player, shotIndex);
        return null;
    }

    @Override
    public void activateShield(Player player, int x, int y, int shotIndex) throws Exception{

        if(shotIndex < 0 || shotIndex >= getShotsList().size()) {
            throw new Exception("Indice del colpo non valido");
        }
        if(player != super.getGame().getCurrentPlayer()) {
            throw new Exception("Il seguente giocatore non può eseguire l'azione richiesta");
        }

        ShipComponent shield = player.getShipBoard().getComponent(x, y);

        if(player.getShipBoard().getAllComponents(ShipComponentType.SHIELD).contains(shield) == false) {
            throw new Exception("Il componente selezionato non è presente nella plancia della nave del giocatore corrente");
        }

        if (shield.getType() != ShipComponentType.SHIELD) {
            throw new Exception("il componente non è uno scudo");
        }

        Shot shot = getShotsList().get(shotIndex);
        Side shotSide = shot.getSide();

        // if the shot is heavy
        if (shot.getSize()>=1){
            throw new Exception("Cannonata pesante! Non può essere difesa!");
        }

        ShipBoard board = player.getShipBoard();

        if (!shield.isSideProtected(shotSide) && board.getTotalBattery() > 0) {
            throw new Exception("Lo scudo selezionato non protegge la direzione del colpo");
        }

        try {
            shield.activate();
        } catch (Exception e) {
            // shield is not activated, the component is removed
            removeComponent(player, shotIndex);
            throw new Exception(e);
        }
        // the shield is activated, nothing happens
        System.out.println("Il colpo è stato bloccato!");
    }

    // prima di valutare se un colpo è pesante o meno, bisogna fare il controllo che sia valido e colpisca effettivamente la nave:
    // if (getValidShots(shotIndex)) {
    //        if (((shotSide == Side.NORTH || shotSide == Side.SOUTH) && !board.isUsableCoordinates(getShotsDirections(shotIndex), -1))
    //                || ((shotSide == Side.EAST || shotSide == Side.WEST) && !board.isUsableCoordinates(-1, getShotsDirections(shotIndex)))) {
    //
    //            System.out.println("Le cannonate punteranno in direzione " + getShotsDirections(shotIndex) + " direzione " + shotSide + " (per tutti i giocatori)");
    //            // QUI INIZIA TUTTA LA LOGICA DELLE CHIAMATE AI METODI
    //        } else {
    //            System.out.println("Il colpo non è andato a buon fine, non avevi nessun componente in quella direzione!");
    //        }
    //  }else{
    //        System.out.println("Le cannonate non sono andate a buon fine, che fortuna!");
    //  }

    @Override
    public void rollShotDice(Player player, int shotIndex, Dice dice) throws Exception{
        if(numDicesRolled > getShotsList().size()) {
            throw new Exception("Hai già lanciato tutti i dadi");
        }
        if(!player.equals(getDefeatedPlayers().getFirst())){
            throw new Exception("Solo il primo giocatore sconfitto può eseguire l'azione richiesta");
        }
        if(shotIndex < 0 || shotIndex >= getShotsList().size()) {
            throw new Exception("Indice del colpo non valido");
        }
        ShipBoard board = player.getShipBoard();
        Shot shot = getShotsList().get(shotIndex);
        Side shotSide = shot.getSide();
        setShotsDirections(dice.rollTheDice() + dice.rollTheDice());
        this.numDicesRolled++;

        if (shotSide == Side.NORTH || shotSide == Side.SOUTH) {
            setValidShots(board.isValidCoordinates(getShotsDirections(shotIndex), -1));
        } else {
            setValidShots(board.isValidCoordinates(-1, getShotsDirections(shotIndex)));
        }
    }

    @Override
    public void attackResult(Player player) throws Exception{
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("Il seguente giocatore non può eseguire l'azione richiesta");
        }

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
