package it.polimi.ingsw.is25am09.Model.Cards;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.Meteor;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.Side;

import java.util.*;

// COME GESTIRE L'ALTERNARSI DEI GIOCATORI?
// QUANDO CAMBIA PLAYER BISOGNA RIPARTIRE DALLO STATO 1, NON 0

/* CONTROLLI SOLO SU FUNZIONI ESPOSTE NELL'INTERFACCIA, LE ALTRE NO.
OGNI VOLTA CHE PASSO AL GIOCATORE SUCCESSIVO DEVO RIMETTERE LO STATO A 0
state = 0 -> Roll dices: meteorList.size() times
state = 1 -> apply effect: meteorList.size() times, per player
state = 2 -> activation of the shield
state = 3 -> activation or decline of the double cannon
state = -1 -> effect terminated
 */

/*
if (super.getGame().getInternalState() != 0 || !super.getGame().getCurrentCard().getName().equals("MeteorShower")
                || this.game.getStatesMap().get("TURN") == this.game.getState())
 */

// super.getGame().setInternalState(NUMERO STATO);

public class MeteorShowerCard extends Card {
    private final List<Meteor> meteorsList;
    private List<Integer> shotsDirections;
    private List<Boolean> validShots;
    private int numDicesRolled;
    private int shotIndex;


    public MeteorShowerCard(String name, int dayToUse, boolean usableOnce, Game game, int level,
                            List<Meteor> meteorsList) {
        super(name, dayToUse, usableOnce, game, level);
        this.meteorsList = meteorsList;
        this.shotIndex = 0;
        this.numDicesRolled = 0;
        this.shotsDirections = new ArrayList<>();
        this.validShots = new ArrayList<>();
    }

    @Override
    public List<Meteor> getMeteorsList(){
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


    public int getNumDicesRolled(){
        return numDicesRolled;
    }

    public int getShotIndex(){
        return shotIndex;
    }
    
    @Override
    public void rollMeteorDice(Player player, Dice dice) throws Exception{
        if (super.getGame().getInternalState() != 0 || !super.getGame().getCurrentCard().getName().equals("MeteorShower")
                || this.game.getStatesMap().get("TURN") != this.game.getState()){
            throw new Exception("Invalid action");
        }

        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }
        if(numDicesRolled > getMeteorsList().size()) {
            throw new Exception("You have already rolled the dices");
        }
        if(shotIndex < 0 || shotIndex >= getMeteorsList().size()) {
            throw new Exception("Shot index not valid");
        }
        ShipBoard board = player.getShipBoard();
        Meteor shot = getMeteorsList().get(shotIndex);
        Side shotSide = shot.getSide();
        setShotsDirections(dice.rollTheDice() + dice.rollTheDice());

        if (shotSide == Side.NORTH || shotSide == Side.SOUTH) {
            setValidShots(board.isValidCoordinates(getShotsDirections(shotIndex), -1));
        } else {
            setValidShots(board.isValidCoordinates(-1, getShotsDirections(shotIndex)));
        }

        this.numDicesRolled++;
        this.shotIndex++;

        if(numDicesRolled == getMeteorsList().size()) {
            shotIndex = 0;
            super.getGame().setInternalState(1);
            //this.applyEffect(player);
        }
    }

    @Override
    public void applyEffect(Player player) throws Exception{
        if (super.getGame().getInternalState() != 1 || !super.getGame().getCurrentCard().getName().equals("MeteorShower")
                || this.game.getStatesMap().get("TURN") != this.game.getState()){
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }

        ShipBoard board = player.getShipBoard();
        Meteor shot = getMeteorsList().get(shotIndex);
        Side shotSide = shot.getSide();

        if (getValidShots(shotIndex)) {
            if (((shotSide == Side.NORTH || shotSide == Side.SOUTH) && !board.isUsableCoordinates(getShotsDirections(shotIndex), -1))
                    || ((shotSide == Side.EAST || shotSide == Side.WEST) && !board.isUsableCoordinates(-1, getShotsDirections(shotIndex)))) {

                List<ShipComponent> attackedList;
                if ((shotSide == Side.NORTH || shotSide == Side.SOUTH)) {
                    try {
                        attackedList = board.getAllComponentsAtColumn(getShotsDirections(shotIndex), shotSide);
                    } catch (Exception e) {
                        throw new Exception(e);
                    }
                } else {
                    try {
                        attackedList = board.getAllComponentsAtRow(getShotsDirections(shotIndex), shotSide);
                    } catch (Exception e) {
                        throw new Exception(e);
                    }
                }
                System.out.println("Il meteorite punterà in " + getShotsDirections(shotIndex) + ", direzione " + shotSide);

                if(shot.getSize() < 1){
                    ShipComponent shield = smallMeteor(player, attackedList);
                    if(shield != null){
                        super.getGame().setInternalState(2);
                        return;
                    }
                }else{
                    ShipComponent dCannon = bigMeteor(player, attackedList);
                    if(dCannon != null){
                        super.getGame().setInternalState(3);
                        return;
                    }
                }

            } else {
                System.out.println("Il meteorite non ha fatto danni: non avevi nessun componente in quella direzione!");
            }
        }else{
            System.out.println("I meteoriti ti hanno mancato, che fortuna!");
        }

        shotIndex++;
        if(shotIndex == getMeteorsList().size()){
            shotIndex = 0;
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
    }

    @Override
    public void removeComponent(Player player) throws Exception {
        if(player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }
        if(shotIndex < 0 || shotIndex >= getMeteorsList().size()) {
            throw new Exception("Shot index not valid");
        }
        ShipBoard board = player.getShipBoard();
        Meteor shot = getMeteorsList().get(shotIndex);
        Side shotSide = shot.getSide();

        if ((shotSide == Side.NORTH || shotSide == Side.SOUTH)) {
            try {
                board.removeComponentAtColumn(getShotsDirections(shotIndex), shotSide);
            } catch (Exception e) {
                throw new Exception("Error in removing the component");
            }
        } else {
            try {
                board.removeComponentAtRow(getShotsDirections(shotIndex), shotSide);
            } catch (Exception e) {
                throw new Exception("Error in removing the component");
            }
        }
        System.out.println("Il componente colpito è stato rimosso!");
    }

    // se ritorna un cannone doppio va chiamato il metodo activateDoubleCannon, altrimenti nulla (o non ci sono cannoni che possono difendere oppure un cannone singolo ha già difeso)
    @Override
    public ShipComponent bigMeteor(Player player, List<ShipComponent> attackedList) throws Exception {

        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }
        if (shotIndex < 0 || shotIndex >= getMeteorsList().size()) {
            throw new Exception("Shot index not valid");
        }
        if(attackedList.isEmpty() ) {
            System.out.println("Il meteorite non ha fatto danni: non avevi nessun componente in quella direzione!");
            return null;
        }

        ShipBoard board = player.getShipBoard();
        Meteor shot = getMeteorsList().get(shotIndex);
        Side shotSide = shot.getSide();

        if(shot.getSize() < 1){
            throw new Exception("Small meteor, not big! (Call error)");
        }

        for (ShipComponent component : attackedList) {
            if (component.getType() == ShipComponentType.CANNON && component.getPointing() == shotSide) {

                if (component.isDouble() && board.getTotalBattery() > 0) {
                    return component;
                }
                else if(!component.isDouble()){   // single cannon
                    System.out.println("Meteorite gigante! Ma il cannone singolo difenderà la tua nave!");
                    return null;
                }
            }
        }
        System.out.println("Meteorite gigante in arrivo! Non puoi evitarlo!");
        removeComponent(player);
        return null;
    }

    @Override
    public void activateDoubleCannon(Player player, int x, int y) throws Exception {
        if (super.getGame().getInternalState() != 3 || !super.getGame().getCurrentCard().getName().equals("MeteorShower")
                || this.game.getStatesMap().get("TURN") != this.game.getState()){
            throw new Exception("Invalid action");
        }

        if(shotIndex < 0 || shotIndex >= getMeteorsList().size()) {
            throw new Exception("Shot index not valid");
        }
        if(player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }

        ShipComponent dCannon = player.getShipBoard().getComponent(x, y);

        if(player.getShipBoard().getAllComponents(ShipComponentType.CANNON).contains(dCannon) == false) {
            throw new Exception("The selected component is not present in the current player's shipboard");
        }
        if(dCannon.isDouble() == false){
            throw new Exception("The selected component is not a double cannon");
        }

        Meteor shot = getMeteorsList().get(shotIndex);
        Side shotSide = shot.getSide();

        // if the shot is heavy
        if (shot.getSize() < 1){
            throw new Exception("Small meteor, the double cannon cannot be activated in this context! (call error)");
        }
        if (dCannon.getPointing() != shotSide) {
            throw new Exception("The selected cannon is not pointing in the direction of the shot");2
        }

        try {
            // the double cannon is activated, nothing happens
            System.out.println("Il colpo è stato bloccato dal cannone doppio!");

            shotIndex++;
            if(shotIndex == getMeteorsList().size()){
                shotIndex = 0;
                super.getGame().setInternalState(-1);
                // the state "CHECK_TURN" is set in the "removeBattery" method in the "Card" class
            }
            else{
                super.getGame().setInternalState(1);
            }
            super.activate();

        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void declineDoubleCannon(Player player) throws Exception {
        if (super.getGame().getInternalState() != 3 || !super.getGame().getCurrentCard().getName().equals("MeteorShower") || this.game.getStatesMap().get("TURN") != this.game.getState()){
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer()){
            throw new Exception("The selected player cannot perform the requested action");
        }

        System.out.println("Hai rifiutato l'attivazione del cannone doppio");
        removeComponent(player);
        shotIndex++;
        if(shotIndex == getMeteorsList().size()){
            shotIndex = 0;
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
        else{
            super.getGame().setInternalState(1);
        }
    }

    // se ritorna uno scudo allora va chiamato il metodo activateShield, altrimenti nulla
    @Override
    public ShipComponent smallMeteor(Player player, List<ShipComponent> attackedList) throws Exception {
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }
        if (shotIndex < 0 || shotIndex >= getMeteorsList().size()) {
            throw new Exception("Shot index not valid");
        }
        if(attackedList.isEmpty() ) {
            System.out.println("Il meteorite non ha fatto danni: non avevi nessun componente in quella direzione!");
            return null;
        }

        Meteor shot = getMeteorsList().get(shotIndex);
        Side shotSide = shot.getSide();

        if(shot.getSize() >= 1){
            throw new Exception("Big meteor, not small! (Call error)");
        }

        if (attackedList.getFirst().getConnectors(shotSide) != 0) {
            ShipBoard board = player.getShipBoard();
            List<int[]> playerShields = board.getAllCoordinates(ShipComponentType.SHIELD);


            for (int[] coord : playerShields) {
                ShipComponent shield = board.getComponent(coord[0], coord[1]);

                if (shield.isSideProtected(shotSide) && board.getTotalBattery() > 0) {
                    return shield;
                }
            }
            System.out.println("La cannonata ha colpito e distrutto un componente, fai attenzione ai connettori esposti!");
            removeComponent(player);
            return null;
        } else {
            System.out.println("Il colpo è rimbalzato senza causare alcun danno alla nave!");
            return null;
        }
    }

    @Override
    public void activateShield(Player player, int x, int y) throws Exception{
        if (super.getGame().getInternalState() != 2 || !super.getGame().getCurrentCard().getName().equals("MeteorShower")
                || this.game.getStatesMap().get("TURN") != this.game.getState()){
            throw new Exception("Invalid action");
        }

        if(shotIndex < 0 || shotIndex >= getMeteorsList().size()) {
            throw new Exception("Shot index not valid");
        }
        if(player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }

        ShipComponent shield = player.getShipBoard().getComponent(x, y);

        if(player.getShipBoard().getAllComponents(ShipComponentType.SHIELD).contains(shield) == false) {
            throw new Exception("The selected component is not present in the current player's shipboard");
        }

        if (shield.getType() != ShipComponentType.SHIELD) {
            throw new Exception("The selected component is not a shield");
        }

        Meteor shot = getMeteorsList().get(shotIndex);
        Side shotSide = shot.getSide();

        // if the shot is heavy
        if (shot.getSize()>=1){
            throw new Exception("Heavy meteor, it cannot be blocked!");
        }
        if (!shield.isSideProtected(shotSide) && player.getShipBoard().getTotalBattery() > 0) {
            throw new Exception("The selected shield does not protect the shot direction");
        }

        try {
            // the shield is activated, nothing happens

            System.out.println("Il colpo è stato bloccato dallo scudo!");

            shotIndex++;
            if(shotIndex == getMeteorsList().size()){
                shotIndex = 0;
                super.getGame().setInternalState(-1);
                // the state "CHECK_TURN" is set in the "removeBattery" method in the "Card" class
            }
            else{
                super.getGame().setInternalState(1);
            }
            super.activate();

        } catch (Exception e) {
            // shield is not activated, the component is removed
            throw new Exception(e);
        }
    }

    @Override
    public void declineShield(Player player) throws Exception {
        if (super.getGame().getInternalState() != 2 || !super.getGame().getCurrentCard().getName().equals("MeteorShower") || this.game.getStatesMap().get("TURN") != this.game.getState()){
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer()){
            throw new Exception("The selected player cannot execute the requested action");
        }

        System.out.println("Hai rifiutato l'attivazione dello scudo'");
        removeComponent(player);
        shotIndex++;
        if(shotIndex == getMeteorsList().size()){
            shotIndex = 0;
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
        else{
            super.getGame().setInternalState(1);
        }
    }
}


