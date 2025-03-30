package it.polimi.ingsw.is25am09.Model.Cards;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.Side;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.Model.Player.Player;

import java.util.*;

// COME GESTIRE L'ALTERNARSI DEI GIOCATORI?
// QUANDO CAMBIA PLAYER BISOGNA RIPARTIRE DALLO STATO 1, NON 0

/* CONTROLLI SOLO SU FUNZIONI ESPOSTE NELL'INTERFACCIA, LE ALTRE NO.
OGNI VOLTA CHE PASSO AL GIOCATORE SUCCESSIVO DEVO RIMETTERE LO STATO A 0
state = 0 -> Pirates attack players (computation of firepowers)
state = 1 -> Roll dices: meteorList.size() times
state = 2 -> apply effect: meteorList.size() times, per player
state = 3 -> activation of the shield
state = 4 -> accept or decline the reward
state = -1 -> effect terminated
 */

/*
if (super.getGame().getInternalState() != 0 || !super.getGame().getCurrentCard().getName().equals("Pirates")
                || this.game.getStatesMap().get("TURN") == this.game.getState())
 */

// super.getGame().setInternalState(NUMERO STATO);


public class PiratesCard extends AdvancedEnemiesCard {
    private final List<Shot> shotsList;
    private List<Integer> shotsDirections;
    private List<Boolean> validShots;
    private int numDicesRolled;
    private List<Player> gamePlayersCopy;
    private int shotIndex;
    private List<Player> defeatedForGame;

    public PiratesCard(String name, int dayToUse, boolean usableOnce, Game game, int level,
                       int numCosmicCredits, int firePower, List<Shot> shotsList) {
        super(name, dayToUse, usableOnce, game, level, numCosmicCredits, firePower);
        this.shotsList = shotsList;
        this.shotsDirections = new ArrayList<>();
        this.validShots = new ArrayList<>();
        this.numDicesRolled = 0;
        this.gamePlayersCopy = game.getPlayers();
        this.shotIndex = 0;
        this.defeatedForGame = new ArrayList<>();
    }

    @Override
    public List<Player> getDefeatedPlayers() {
        return defeatedPlayers;
    }

    @Override
    public List<Player> getDefeatedPlayersForGame() {
        return this.defeatedForGame;
    }

    @Override
    public void addDefeatedPlayer(Player player) {
        defeatedPlayers.add(player);
        defeatedForGame.add(player);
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

    public int getNumDicesRolled(){
        return numDicesRolled;
    }

    public int getShotIndex(){
        return shotIndex;
    }

    // se non viene attivato lo scudo oppure il colpo è un heavyShot (da gestire nel main guardando la dimensione del colpo, altrimenti si usa lightShot e poi in caso questo metodo)
    // nel main se il colpo è pesante bisogna aggiungere:         System.out.println("Cannonata pesante! Non puo essere difesa!");
    // heavyShot quando shotSize >= 1, altrimenti lightShot
    @Override
    public void removeComponent(Player player) throws Exception {
        if(player != this.game.getCurrentPlayer()) {
            throw new Exception("Il seguente giocatore non può eseguire l'azione richiesta");
        }
        if(!defeatedPlayers.contains(player)){
            throw new Exception("Il giocatore non è tra gli sconfitti");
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
        }
        System.out.println("Il componente colpito è stato rimosso!");
    }

    // se ritorna uno scudo allora va chiamato il metodo activateShield, altrimenti nulla
    @Override
    public ShipComponent lightShot(Player player) throws Exception {
        if(player != this.game.getCurrentPlayer()) {
            throw new Exception("Il seguente giocatore non può eseguire l'azione richiesta");
        }

        if(!defeatedPlayers.contains(player)){
            throw new Exception("Il giocatore non è tra gli sconfitti");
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

        System.out.println("Cannonata leggera! Non hai scudi per difenderti!");
        removeComponent(player);
        return null;
    }

    @Override
    public void activateShield(Player player, int x, int y) throws Exception{
        if (this.game.getInternalState() != 3 || !this.game.getCurrentCard().getName().equals("Pirates")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception ("Invalid action");
        }

        if(shotIndex < 0 || shotIndex >= getShotsList().size()) {
            throw new Exception("Indice del colpo non valido");
        }
        if(player != this.game.getCurrentPlayer()) {
            throw new Exception("Il seguente giocatore non può eseguire l'azione richiesta");
        }
        if(!defeatedPlayers.contains(player)){
            throw new Exception("Il giocatore non è tra gli sconfitti");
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
        if (shot.getSize() >= 1){
            throw new Exception("Cannonata pesante! Non può essere difesa!");
        }

        ShipBoard board = player.getShipBoard();

        if (!shield.isSideProtected(shotSide) && board.getTotalBattery() > 0) {
            throw new Exception("Lo scudo selezionato non protegge la direzione del colpo");
        }

        try {
            // the shield is activated, nothing happens
            System.out.println("Il colpo è stato bloccato dallo scudo!");

            shotIndex++;
            if(shotIndex == getShotsList().size()){
                shotIndex = 0;
                this.game.setInternalState(-1);
                // the state "CHECK_TURN" is set in the "removeBattery" method in the "Card" class
            }
            else{
                this.game.setInternalState(2);
            }
            super.activate();

        } catch (Exception e) {
            // shield is not activated, the component is removed
            throw new Exception(e);
        }

    }

    @Override
    public void declineShield(Player player) throws Exception {
        if (this.game.getInternalState() != 3 || !this.game.getCurrentCard().getName().equals("Pirates") || this.game.getStatesMap().get("TURN") != this.game.getState()){
            throw new Exception("Invalid action");
        }
        if (player != this.game.getCurrentPlayer())    {
            throw new Exception("The selected player cannot execute the requested action");
        }

        System.out.println("Hai rifiutato l'attivazione dello scudo'");
        removeComponent(player);
        shotIndex++;
        if(shotIndex == getShotsList().size()){
            shotIndex = 0;
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
        else{
            this.game.setInternalState(2);
        }
    }

    @Override
    public void rollShotDice(Player player, Dice dice) throws Exception{
        if (this.game.getInternalState() != 1 || !this.game.getCurrentCard().getName().equals("Pirates")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception ("Invalid action");
        }
        if (player != this.game.getCurrentPlayer()) {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }

        if(player != super.firstDefeated){
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }
        if(numDicesRolled > getShotsList().size()) {
            throw new Exception("Hai già lanciato tutti i dadi");
        }
        if(shotIndex < 0 || shotIndex >= getShotsList().size()) {
            throw new Exception("Indice del colpo non valido");
        }

        ShipBoard board = player.getShipBoard();
        Shot shot = getShotsList().get(shotIndex);
        Side shotSide = shot.getSide();
        setShotsDirections(dice.rollTheDice() + dice.rollTheDice());

        if (shotSide == Side.NORTH || shotSide == Side.SOUTH) {
            setValidShots(board.isValidCoordinates(getShotsDirections(shotIndex), -1));
        } else {
            setValidShots(board.isValidCoordinates(-1, getShotsDirections(shotIndex)));
        }

        this.numDicesRolled++;
        this.shotIndex++;

        if(numDicesRolled == getShotsList().size()){
            shotIndex = 0;
            this.game.setInternalState(2);
        }
    }

    @Override
    public void applyEffect(Player player) throws Exception{
        if (this.game.getInternalState() != 2 || !this.game.getCurrentCard().getName().equals("Pirates")
                || this.game.getStatesMap().get("TURN") != this.game.getState()){
            throw new Exception("Invalid action");
        }
        if (player != this.game.getCurrentPlayer()) {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }
        if(!defeatedPlayers.contains(player)){
            throw new Exception("Il giocatore non è tra gli sconfitti");
        }

        ShipBoard board = player.getShipBoard();
        Shot shot = getShotsList().get(shotIndex);
        Side shotSide = shot.getSide();

        if (getValidShots(shotIndex)) {
            if (((shotSide == Side.NORTH || shotSide == Side.SOUTH) && !board.isUsableCoordinates(getShotsDirections(shotIndex), -1))
                    || ((shotSide == Side.EAST || shotSide == Side.WEST) && !board.isUsableCoordinates(-1, getShotsDirections(shotIndex)))) {

                System.out.println("La cannonata punterà in " + getShotsDirections(shotIndex) + ", direzione " + shotSide);

                if(shot.getSize() < 1){
                    ShipComponent shield = lightShot(player);
                    if(shield != null){
                        this.game.setInternalState(3);
                        return;
                    }
                }else{
                    System.out.println("Cannonata pesante! Non può essere difesa!");
                    removeComponent(player);
                }

            } else {
                System.out.println("La cannonata non ha fatto danni: non avevi nessun componente in quella direzione!");
            }
        }else{
            System.out.println("La cannonata ti ha mancato, che fortuna!");
        }

        shotIndex++;
        if(shotIndex == getShotsList().size()){
            shotIndex = 0;
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
    }

    @Override
    public void attackResult(Player player) throws Exception{
        if (this.game.getInternalState() != 0 || !this.game.getCurrentCard().getName().equals("Pirates")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception ("Invalid action");
        }
        if (player != this.game.getCurrentPlayer()) {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }
        if(!gamePlayersCopy.contains(player)){
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }
        gamePlayersCopy.remove(player);
        double totalFirePower = super.getFireOrCannonPower();

        System.out.println("Potenza di fuoco complessiva: " + totalFirePower);
        if (totalFirePower > getFirePower()) {
            System.out.println("Hai sconfitto l'avversario!");
            super.defeated = true;
            this.game.setInternalState(4);

        } else if (totalFirePower < getFirePower()) {
            System.out.println("Non hai sconfitto l'avversario!");
            if(super.firstDefeated == null) {
                super.firstDefeated = player;
            }

            addDefeatedPlayer(player);
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();

        } else {
            System.out.println("Pareggio!");
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }

    }

    @Override
    public void acceptReward(Player player) throws Exception {
        if (this.game.getInternalState() != 4 || !this.game.getCurrentCard().getName().equals("Pirates")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception ("Invalid action");
        }
        if (player != this.game.getCurrentPlayer())
        {
            throw new Exception("The selected player cannot execute the requested action");
        }
        if (defeatedPlayers.contains(player)){
            throw new Exception("the selected player is among the defeated and cannot execute the requested action");
        }
        if (defeated) {
            player.setNumCosmicCredits(player.getNumCosmicCredits() + getNumCosmicCredits());
            this.game.getFlightBoard().moveRocket(player.getRocket(), -getDayToUse());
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
        if (this.game.getInternalState() != 4 || !this.game.getCurrentCard().getName().equals("Pirates")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception ("Invalid action");
        }
        if (player != this.game.getCurrentPlayer()) {
            throw new Exception("The selected player cannot execute the requested action");
        }
        if (defeatedPlayers.contains(player)){
            throw new Exception("the selected player is among the defeated and cannot execute the requested action");
        }
        if (defeated) {
            System.out.println("Reward declined");
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        } else {
            throw new Exception("Advanced Enemy Card not defeated!");
        }
    }

    @Override
    public void applyEffectCard() throws Exception{
        try {
            this.attackResult(this.game.getCurrentPlayer());
        } catch (Exception e) {
            throw new Exception(e);
        }
    }
}
