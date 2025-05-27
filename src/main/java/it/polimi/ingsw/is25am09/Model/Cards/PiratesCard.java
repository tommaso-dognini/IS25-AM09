package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.Side;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;

import java.util.*;

/**
 * Represents the Pirates enemy card in the game.
 * <p>
 * Manages the pirates attack sequence, dice rolling, shield and reward logic, and player interactions during a pirates event.
 * Handles state transitions, defeat logic, and effect application for each shot on the player's ship.
 */
public class PiratesCard extends AdvancedEnemiesCard {
    private final List<Shot> shotsList;
    private List<Integer> shotsDirections;
    private List<Boolean> validShots;
    private int numDicesRolled;
    private List<Player> gamePlayersCopy;
    private int shotIndex;
    private List<Player> defeatedForGame;

    /**
     * Constructor for PiratesCard.
     *
     * @param name the name of the card
     * @param dayToUse the day the card can be used
     * @param usableOnce whether the card is usable only once
     * @param game the current game instance
     * @param level the level of the card
     * @param path the image path
     * @param numCosmicCredits number of cosmic credits associated with the card
     * @param firePower the fire power of the card
     * @param shotsList list of shots associated with the card
     */
    public PiratesCard(String name, int dayToUse, boolean usableOnce, Game game, int level, String path,
                       int numCosmicCredits, int firePower, List<Shot> shotsList) {
        super(name, dayToUse, usableOnce, game, level, path, numCosmicCredits, firePower);
        this.shotsList = shotsList;
        this.shotsDirections = new ArrayList<>();
        this.validShots = new ArrayList<>();
        this.numDicesRolled = 0;
        this.gamePlayersCopy = game.getPlayers();
        this.shotIndex = 0;
        this.defeatedForGame = new ArrayList<>();
    }

    /**
     * Returns a map of card-specific parameters for serialization or UI.
     * @return a map with cosmic credits, fire power, and shots data
     */
    @Override
    public Map<String, Object> getCardSpecificParameters() {
        Map<String, Object> params = new HashMap<>();
        params.put("num_cosmic_credits", getNumCosmicCredits());
        params.put("fire_power", getFirePower());

        List<Shot> shotsList = getShotsList();
        List<Map<String, Object>> shotsData = new ArrayList<>();
        for (int i = 0; i < shotsList.size(); i++) {
            Shot shot = shotsList.get(i);
            Map<String, Object> shotInfo = new HashMap<>();
            shotInfo.put("index", i);
            shotInfo.put("size", shot.getSize());
            shotInfo.put("side", shot.getSide().toString());
            shotsData.add(shotInfo);
        }
        params.put("shots_list", shotsData);
        return params;
    }

    /**
     * Returns the type of this card.
     * @return the card type string
     */
    @Override
    public String getCardType() {
        return "PIRATES";
    }

    /**
     * Returns a string with details specific to this card type.
     * @return details string
     */
    @Override
    public String getTypeSpecificDetails() {
        StringBuilder details = new StringBuilder();
        details.append("Type: ").append(getCardType()).append("\n");
        details.append("Cosmic credits: ").append(getNumCosmicCredits()).append("\n");
        details.append("Fire power: ").append(getFirePower()).append("\n");
        details.append("Shots: ").append(getShotsList().size()).append("\n");
        return details.toString();
    }

    /**
     * Gets the list of defeated players.
     * @return list of defeated players
     */
    @Override
    public List<Player> getDefeatedPlayers() {
        return defeatedPlayers;
    }

    /**
     * Gets the list of defeated players for the game.
     * @return list of defeated players for the game
     */
    @Override
    public List<Player> getDefeatedPlayersForGame() {
        return this.defeatedForGame;
    }

    /**
     * Adds a defeated player to the defeated lists.
     * @param player the player to be added as defeated
     */
    @Override
    public void addDefeatedPlayer(Player player) {
        defeatedPlayers.add(player);
        defeatedForGame.add(player);
    }

    /**
     * Retrieves the list of shots.
     * @return list of shots
     */
    @Override
    public List<Shot> getShotsList() {
        return shotsList;
    }

    /**
     * Adds a shot direction value to the list.
     * @param value the direction value
     */
    @Override
    public void setShotsDirections(int value){
        this.shotsDirections.add(value);
    }

    /**
     * Retrieves the shot direction at a specified index.
     * @param index the index of the shot direction
     * @return the shot direction value
     */
    @Override
    public int getShotsDirections(int index){
        return shotsDirections.get(index);
    }

    /**
     * Adds a valid shot flag to the list.
     * @param value the boolean flag indicating if the shot is valid
     */
    @Override
    public void setValidShots(boolean value){
        this.validShots.add(value);
    }

    /**
     * Retrieves the valid shot flag at a specified index.
     * @param index the index of the shot validity list
     * @return true if the shot is valid, false otherwise
     */
    @Override
    public boolean getValidShots(int index){
        return validShots.get(index);
    }

    /**
     * Gets the number of dices rolled.
     * @return the number of dices rolled
     */
    public int getNumDicesRolled(){
        return numDicesRolled;
    }

    /**
     * Gets the current shot index.
     * @return the shot index
     */
    public int getShotIndex(){
        return shotIndex;
    }

    /**
     * Removes a component from the current player's ship board based on the shot.
     * @param player the current player
     * @throws Exception if the action is invalid
     */
    @Override
    public void removeComponent(Player player) throws Exception {
        if(player != this.game.getCurrentPlayer()) {
            throw new Exception("The selected player cannot execute the requested action");
        }
        if(!defeatedPlayers.contains(player)){
            throw new Exception("The player is not among the defeated");
        }
        if(shotIndex < 0 || shotIndex >= getShotsList().size()) {
            throw new Exception("Shot index not valid");
        }
        ShipBoard board = player.getShipBoard();
        Shot shot = getShotsList().get(shotIndex);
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
        super.game.sendConfirmMessage(player.getName(), "The component hit by the shoot has been removed!");
        System.out.println("Il componente colpito è stato rimosso!");
    }

    /**
     * Executes a light shot on the player's ship to attempt to activate a shield.
     * @param player the current player
     * @return the activated shield component if present; null otherwise
     * @throws Exception if the shot is heavy or the player is invalid
     */
    @Override
    public ShipComponent lightShot(Player player) throws Exception {
        if(player != this.game.getCurrentPlayer()) {
            throw new Exception("The selected player cannot execute the requested action");
        }

        if(!defeatedPlayers.contains(player)){
            throw new Exception("The player is not among the defeated");
        }
        if(shotIndex < 0 || shotIndex >= getShotsList().size()) {
            throw new Exception("Shot index not valid");
        }

        ShipBoard board = player.getShipBoard();
        Shot shot = getShotsList().get(shotIndex);
        Side shotSide = shot.getSide();

        if(shot.getSize() >= 1){
            throw new Exception("Heavy shot! Not light!");
        }

        List<int[]> playerShields = board.getAllCoordinates(ShipComponentType.SHIELD);

        for (int[] coord : playerShields) {
            ShipComponent shield = board.getComponent(coord[0], coord[1]);

            if (shield.isSideProtected(shotSide) && board.getTotalBattery() > 0) {
                super.game.sendConfirmMessage(player.getName(), "Shield foundend in position: " + coord[0] + ", " + coord[1]);
                return shield;
            }
        }

        System.out.println("Light shot! You don't have any shields to activate!");
        super.game.sendConfirmMessage(player.getName(), "Light shot! No shields to defend yourself!");
        removeComponent(player);
        return null;
    }

    /**
     * Activates the shield for the player if the component is valid.
     * @param player the current player
     * @param x the x coordinate of the shield
     * @param y the y coordinate of the shield
     * @throws Exception if the action or the selected component is invalid
     */
    @Override
    public void activateShield(Player player, int x, int y) throws Exception{
        if (this.game.getInternalState() != 3 || !this.game.getCurrentCard().getName().equals("Pirates")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception ("Invalid action");
        }
        if(shotIndex < 0 || shotIndex >= getShotsList().size()) {
            throw new Exception("Shot index not valid");
        }
        if(player != this.game.getCurrentPlayer()) {
            throw new Exception("The selected player cannot execute the requested action");
        }
        if(!defeatedPlayers.contains(player)){
            throw new Exception("The player is not among the defeated");
        }

        ShipComponent shield = player.getShipBoard().getComponent(x, y);

        if(player.getShipBoard().getAllComponents(ShipComponentType.SHIELD).contains(shield) == false) {
            throw new Exception("The selected component is not present in the player's ship");
        }

        if (shield.getType() != ShipComponentType.SHIELD) {
            throw new Exception("The selected component is not a shield");
        }

        Shot shot = getShotsList().get(shotIndex);
        Side shotSide = shot.getSide();

        // if the shot is heavy
        if (shot.getSize() >= 1){
            throw new Exception("Heavy shot! It cannot be blocked!");
        }

        ShipBoard board = player.getShipBoard();

        if (!shield.isSideProtected(shotSide) && board.getTotalBattery() > 0) {
            throw new Exception("The selected shield does not protect the shot direction");
        }

        try {
            // the shield is activated, nothing happens
            System.out.println("The shot is blocked by the shield!");
            super.game.sendConfirmMessage(player.getName(), "The shot has been blocked by the shield!");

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

    /**
     * Declines the activation of the shield for the current player.
     * @param player the current player
     * @throws Exception if the action is invalid
     */
    @Override
    public void declineShield(Player player) throws Exception {
        if (this.game.getInternalState() != 3 || !this.game.getCurrentCard().getName().equals("Pirates") || this.game.getStatesMap().get("TURN") != this.game.getState()){
            throw new Exception("Invalid action");
        }
        if (player != this.game.getCurrentPlayer())    {
            throw new Exception("The selected player cannot execute the requested action");
        }

        super.game.sendConfirmMessage(player.getName(), "You have refused to activate the shield");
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

    /**
     * Rolls the shot dice for the current player.
     * @param player the current player
     * @param dice the dice object used to roll
     * @throws Exception if the action is invalid or all dice have been rolled
     */
    @Override
    public void rollShotDice(Player player, Dice dice) throws Exception{
        if (this.game.getInternalState() != 1 || !this.game.getCurrentCard().getName().equals("Pirates")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception ("Invalid action");
        }
        if (player != this.game.getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }

        if(player != super.firstDefeated){
            throw new Exception("The selected player cannot perform the requested action");
        }
        if(numDicesRolled > getShotsList().size()) {
            throw new Exception("You have already rolled all the dices");
        }
        if(shotIndex < 0 || shotIndex >= getShotsList().size()) {
            throw new Exception("Shot index not valid");
        }

        ShipBoard board = player.getShipBoard();
        Shot shot = getShotsList().get(shotIndex);
        Side shotSide = shot.getSide();
        setShotsDirections(dice.rollTheDice() + dice.rollTheDice());

        GameUpdateMessage update = super.game.createUpdateWithBuilder(
                "SHOT_DIRECTION",
                "New shot direction. Dice rolled: " + numDicesRolled,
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

        if(numDicesRolled == getShotsList().size()){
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
            this.game.setInternalState(2);
        }
    }

    /**
     * Applies the effect of the Pirates card.
     * @param player the current player
     * @throws Exception if the action is invalid
     */
    @Override
    public void applyEffect(Player player) throws Exception{
        if (this.game.getInternalState() != 2 || !this.game.getCurrentCard().getName().equals("Pirates")
                || this.game.getStatesMap().get("TURN") != this.game.getState()){
            throw new Exception("Invalid action");
        }
        if (player != this.game.getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }
        if(!defeatedPlayers.contains(player)){
            throw new Exception("The player is not among the defeated");
        }

        ShipBoard board = player.getShipBoard();
        Shot shot = getShotsList().get(shotIndex);
        Side shotSide = shot.getSide();

        if (getValidShots(shotIndex)) {
            if (((shotSide == Side.NORTH || shotSide == Side.SOUTH) && !board.isUsableCoordinates(getShotsDirections(shotIndex), -1))
                    || ((shotSide == Side.EAST || shotSide == Side.WEST) && !board.isUsableCoordinates(-1, getShotsDirections(shotIndex)))) {
                super.game.sendConfirmMessage(player.getName(), "Shot will hit in " + getShotsDirections(shotIndex) + ", direction " + shotSide);
                System.out.println("La cannonata punterà in " + getShotsDirections(shotIndex) + ", direzione " + shotSide);

                if(shot.getSize() < 1){
                    ShipComponent shield = lightShot(player);
                    if(shield != null){
                        this.game.setInternalState(3);
                        return;
                    }
                }else{
                    System.out.println("Cannonata pesante! Non può essere difesa!");
                    super.game.sendConfirmMessage(player.getName(), "Heavy shot! Cannot be defended!");
                    removeComponent(player);
                }

            } else {
                System.out.println("La cannonata non ha fatto danni: non avevi nessun componente in quella direzione!");
                super.game.sendConfirmMessage(player.getName(), "No damage from the shot: no components in that direction");
            }
        }else{
            System.out.println("La cannonata ti ha mancato, che fortuna!");
            super.game.sendConfirmMessage(player.getName(), "Shot missed you, what a luck!");
        }

        shotIndex++;
        GameUpdateMessage update = super.game.createUpdateWithBuilder(
                "SHOT_COMPLETED",
                "Shot completed, now you can go on",
                false,
                player.getName(),
                message -> {
                    message.addModelUpdate("shot_index", this.shotIndex);
                }
        );
        super.game.sendModelUpdate(update);

        if(shotIndex == getShotsList().size()){
            shotIndex = 0;
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
    }

    /**
     * Processes the attack result for the current player.
     * @param player the current player
     * @throws Exception if the action is invalid
     */
    @Override
    public void attackResult(Player player) throws Exception{
        if (this.game.getInternalState() != 0 || !this.game.getCurrentCard().getName().equals("Pirates")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception ("Invalid action");
        }
        if (player != this.game.getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }

        if (this.gamePlayersCopy == null) {
            this.gamePlayersCopy = new ArrayList<>(this.game.getPlayers());
        }

        if(!gamePlayersCopy.contains(player)){
            throw new Exception("The selected player cannot perform the requested action");
        }
        gamePlayersCopy.remove(player);
        double totalFirePower = super.getFireOrCannonPower();

        super.game.sendConfirmMessage(player.getName(), " Total firepower: " + totalFirePower);
        System.out.println("Potenza di fuoco complessiva: " + totalFirePower);
        if (totalFirePower > getFirePower()) {
            super.game.sendConfirmMessage(player.getName(), "Enemy defeated! Choose if you want to accept the reward");
            System.out.println("Hai sconfitto l'avversario!");
            super.defeated = true;
            this.game.setInternalState(4);

        } else if (totalFirePower < getFirePower()) {
            super.game.sendConfirmMessage(player.getName(), "Enemy not defeated!");
            System.out.println("Non hai sconfitto l'avversario!");
            if(super.firstDefeated == null) {
                super.firstDefeated = player;
            }

            addDefeatedPlayer(player);
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();

        } else {
            super.game.sendConfirmMessage(player.getName(), "Draw!");
            System.out.println("Pareggio!");
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
    }

    /**
     * Accepts the reward for defeating the advanced enemy card.
     * @param player the current player
     * @throws Exception if the action is invalid or the player is defeated
     */
    @Override
    public void acceptReward(Player player) throws Exception {
        if (this.game.getInternalState() != 4 || !this.game.getCurrentCard().getName().equals("Pirates")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception ("Invalid action");
        }
        if (player != this.game.getCurrentPlayer())
        {
            throw new Exception("The selected player cannot perform the requested action");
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

    /**
     * Declines the reward for the current player.
     * @param player the current player
     * @throws Exception if the action is invalid or the player is defeated
     */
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
            throw new Exception("The selected player is among the defeated and cannot execute the requested action");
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

    /**
     * Applies the effect of the card by processing the attack result.
     * @throws Exception if the processing fails
     */
    @Override
    public void applyEffectCard() throws Exception{
        try {
            this.attackResult(this.game.getCurrentPlayer());
        } catch (Exception e) {
            throw new Exception(e);
        }
    }
}