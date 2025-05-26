package it.polimi.ingsw.is25am09.Model.Game;
import it.polimi.ingsw.is25am09.Model.Cards.Card;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.WarZoneLine;
import it.polimi.ingsw.is25am09.Model.Cards.Deck;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

import java.util.List;

/**
 * Represents the Leave state in the game finite state machine.
 * <p>
 * Handles player actions when leaving the game, including quitting, leaving, and continuing. All other actions are invalid in this state.
 */
public class LeaveState implements State {
    /**
     * Reference to the game instance.
     */
    private Game game;
    /**
     * Counter for tracking player actions in this state.
     */
    private int counter = 0;
    /**
     * Number of players at the start of the leave phase.
     */
    private int numPlayers = 0;
    /**
     * Lock variable for synchronization (unused).
     */
    private int lock;


    /**
     * Constructs a LeaveState for the specified game.
     *
     * @param game The game associated with this state
     */
    public LeaveState(Game game) {
        this.game = game;
    }

    /**
     * Allows a player to quit the game.
     *
     * @param player The player trying to quit
     * @throws Exception If the player is not the current player
     */
    @Override
    public void quitGame(Player player) throws Exception{
        if(counter==0){
            this.numPlayers = this.game.getPlayers().size();
        }
        this.game.gameQuitGame(player);
        numPlayers--;
    }

    /**
     * Allows a player to leave the game and transitions state if all have left.
     *
     * @param player The player leaving the game
     * @throws Exception If the player is not the current player
     */
    @Override
    public void leaveGame(Player player) throws Exception{
        if(counter==0){
            this.numPlayers = this.game.getPlayers().size();
        }
        this.game.gameLeaveGame(player);
        this.counter++;
        if (counter==numPlayers){
            counter = 0;
            numPlayers = 0;
            this.game.setState(this.game.getStatesMap().get("DRAWING"));
        }
    }

    /**
     * Allows a player to continue the game and transitions state if all have continued.
     *
     * @param player The player continuing the game
     * @throws Exception If the player is not the current player
     */
    @Override
    public void continueGame(Player player) throws Exception {
        if(counter==0){
            this.numPlayers = this.game.getPlayers().size();
        }

        this.counter++;
        if (counter==numPlayers){
            counter = 0;
            numPlayers = 0;
            this.game.setState(this.game.getStatesMap().get("DRAWING"));
        }
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void addPlayer(String name) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void startGame() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void setBookedComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void placeComponent(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void pickComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void throwComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void throwComponent(Player player, int gridX, int gridY) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void pickComponent(Player player, int gridX, int gridY) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void pickComponentFromShipBoard(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void pickComponentFromBookedComponents(Player player, int index) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void rotateComponent(Player player, int x, int y, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void rotateComponent(Player player, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void rotateComponent(Player player, int nTimes, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void checkCardPile(Player player, int index) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void moveHourglass(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void finishAssembling(Player player, int position) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void finishAssembling() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void startChecking() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void removeComponent(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void endChecking() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void finishPlacingInhabitants(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void getFirstCard(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void acceptEnginePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void declineEnginePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void declineFirePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void acceptFirePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void acceptPaymentAndReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void removeAstro(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void decline(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void accept(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void stopEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void choosePlanet(Player player, int planetIndex) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void removeRare(int x, int y, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void rollShotDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void declineShield(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void activateShield(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void rollMeteorDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void activateDoubleCannon(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void declineDoubleCannon(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void acceptReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void declineReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void removeBattery(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void checkTurn() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void chooseBestShip(Player player, Player playerWithBestShip) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws an exception because this action is invalid in the Leave state.
     * @throws Exception always
     */
    @Override
    public void applyEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }
}