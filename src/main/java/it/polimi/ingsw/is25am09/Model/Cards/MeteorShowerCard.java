package it.polimi.ingsw.is25am09.Model.Cards;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.Meteor;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.Side;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;

import java.util.*;

/**
 * Represents a Meteor Shower card in the Galaxy Trucker game.
 * This card simulates a dangerous meteor shower that can damage ship components.
 * 
 * When encountering a meteor shower, players face multiple meteors of different sizes
 * that impact their ship from various directions. Each meteor requires dice rolls
 * to determine its impact location, and players can potentially defend against
 * smaller meteors using shields.
 * 
 * The card manages meteor sequences, dice rolling for impact directions,
 * and the resolution of meteor damage to ship components.
 * 
 * @author Galaxy Trucker Team
 * @version 1.0
 */
public class MeteorShowerCard extends Card {
    private final List<Meteor> meteorsList;
    private List<Integer> shotsDirections;
    private List<Boolean> validShots;
    private int numDicesRolled;
    private int shotIndex;


    /**
     * Instantiates a new Meteor shower card.
     *
     * @param name        the name
     * @param dayToUse    the day to use
     * @param usableOnce  the usable once
     * @param game        the game
     * @param level       the level
     * @param path        the path
     * @param meteorsList the meteors list
     */
    public MeteorShowerCard(String name, int dayToUse, boolean usableOnce, Game game, int level, String path,
                            List<Meteor> meteorsList) {
        super(name, dayToUse, usableOnce, game, level, path);
        this.meteorsList = meteorsList;
        this.shotIndex = 0;
        this.numDicesRolled = 0;
        this.shotsDirections = new ArrayList<>();
        this.validShots = new ArrayList<>();
    }

    @Override
    public Map<String, Object> getCardSpecificParameters() {
        Map<String, Object> params = new HashMap<>();

        List<Meteor> meteorList = getMeteorsList();
        List<Map<String, Object>> meteorData = new ArrayList<>();
        for (int i = 0; i < meteorList.size(); i++) {
            Meteor meteor = meteorList.get(i);
            Map<String, Object> meteorInfo = new HashMap<>();
            meteorInfo.put("index", i);
            meteorInfo.put("size", meteor.getSize());
            meteorInfo.put("side", meteor.getSide().toString());
            meteorData.add(meteorInfo);
        }
        params.put("meteor_list", meteorData);
        return params;
    }

    @Override
    public String getCardType() {
        return "METEOR_SHOWER";
    }

    @Override
    public String getTypeSpecificDetails() {
        StringBuilder details = new StringBuilder();
        details.append("Type: ").append(getCardType()).append("\n");
        details.append("Meteors: ").append(getMeteorsList().size()).append("\n");
        return details.toString();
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


    /**
     * Get num dices rolled int.
     *
     * @return the int
     */
    public int getNumDicesRolled(){
        return numDicesRolled;
    }

    /**
     * Get shot index int.
     *
     * @return the int
     */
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

        GameUpdateMessage update = super.game.createUpdateWithBuilder(
                "SHOT_DIRECTION",
                "New shot direction: " + getShotsDirections(numDicesRolled) + ". Dice rolled: " + (numDicesRolled + 1),
                false,
                player.getName(),
                message -> {
                    message.addModelUpdate("shots_direction", this.shotsDirections);
                }
        );

        super.game.sendModelUpdate(update);

        if (shotSide == Side.NORTH || shotSide == Side.SOUTH) {
            setValidShots(board.isValidCoordinates(getShotsDirections(shotIndex), -1));
        } else {
            setValidShots(board.isValidCoordinates(-1, getShotsDirections(shotIndex)));
        }

        this.numDicesRolled++;
        this.shotIndex++;

        if(numDicesRolled == getMeteorsList().size()) {
            shotIndex = 0;
            update = super.game.createUpdateWithBuilder(
                    "DICES_ROLLED",
                    "All dices rolled, now you can apply the effect",
                    false,
                    player.getName(),
                    message -> {
                        message.addModelUpdate("shot_index", this.shotIndex);
                    }
            );

            super.game.sendModelUpdate(update);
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
                super.game.sendConfirmMessage(player.getName(), " The current meteorite will hit in " + getShotsDirections(shotIndex) + ", direction " + shotSide);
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
                super.game.sendConfirmMessage(player.getName(), "Meteorite will hit in " + getShotsDirections(shotIndex) + ", direction " + shotSide);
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
                super.game.sendConfirmMessage(player.getName(), "No damage from the meteorite: no components in that direction");
            }
        }else{
            System.out.println("I meteoriti ti hanno mancato, che fortuna!");
            super.game.sendConfirmMessage(player.getName(), "Meteorites missed you, what a luck!");
        }

        shotIndex++;
        GameUpdateMessage update = super.game.createUpdateWithBuilder(
                "SHOT_COMPLETED",
                "Meteor impact completed, now you can go on",
                false,
                player.getName(),
                message -> {
                    message.addModelUpdate("shot_index", this.shotIndex);
                }
        );
        super.game.sendModelUpdate(update);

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

        super.game.updateShipBoard(player);
        System.out.println("Il componente colpito è stato rimosso!");
        super.game.sendConfirmMessage(player.getName(), "The hit component has been removed!");
    }

    @Override
    public ShipComponent bigMeteor(Player player, List<ShipComponent> attackedList) throws Exception {

        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }
        if (shotIndex < 0 || shotIndex >= getMeteorsList().size()) {
            throw new Exception("Shot index not valid");
        }
        if(attackedList.isEmpty() ) {
            super.game.sendConfirmMessage(player.getName(), "Meteorite has not caused any damage: you had no components in that direction!");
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
                    int[] coord = player.getShipBoard().getComponentCoordinates(component);
                    super.game.sendConfirmMessage(player.getName(), "Giant meteorite! You can activate the double cannon! Coordinates: " + coord[0] + ", " + coord[1]);
                    return component;
                }
                else if(!component.isDouble()){   // single cannon
                    super.game.sendConfirmMessage(player.getName(), "Giant meteorite! But the single cannon will defend your ship!");
                    System.out.println("Meteorite gigante! Ma il cannone singolo difenderà la tua nave!");
                    return null;
                }
            }
        }
        super.game.sendConfirmMessage(player.getName(), "Giant meteorite in arrival! You can't avoid it!");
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
            throw new Exception("The selected cannon is not pointing in the direction of the shot");
        }

        try {
            // the double cannon is activated, nothing happens
            System.out.println("Il colpo è stato bloccato dal cannone doppio!");
//            super.game.sendConfirmMessage(player.getName(), "The meteorite has been blocked by the double cannon!");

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

//        super.game.sendConfirmMessage(player.getName(), "You have refused to activate the double cannon");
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

    @Override
    public ShipComponent smallMeteor(Player player, List<ShipComponent> attackedList) throws Exception {
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }
        if (shotIndex < 0 || shotIndex >= getMeteorsList().size()) {
            throw new Exception("Shot index not valid");
        }
        if(attackedList.isEmpty() ) {
            super.game.sendConfirmMessage(player.getName(), "Meteorite has not caused any damage: you had no components in that direction!");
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
//                    super.game.sendConfirmMessage(player.getName(), " Shield founded in coordinate " + coord[0] + " " + coord[1] + ", you can activate it");
                    return shield;
                }
            }
            super.game.sendConfirmMessage(player.getName(), "You don't have shield in this direction, meteorite has hit a component, pay attention to the exposed connectors!");
            System.out.println("La cannonata ha colpito e distrutto un componente, fai attenzione ai connettori esposti!");
            removeComponent(player);
            return null;
        } else {
            super.game.sendConfirmMessage(player.getName(), "Meteorite has bounced without causing any damage to the ship!");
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
//            super.game.sendConfirmMessage(player.getName(), "The meteorite has been blocked by the shield!");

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
//        super.game.sendConfirmMessage(player.getName(), "You have refused to activate the shield");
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


