package it.polimi.ingsw.is25am09.Model.Game;
import it.polimi.ingsw.is25am09.Model.Cards.Card;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

/**
 * Represents the state in which players can activate specific powers in the game.
 * This implementation of the State interface handles the activation of engine powers and fire powers,
 * while rejecting other actions that aren't valid in this state.
 */
public class ActivateState implements State{
    private final Game game;


    /**
     * Constructor for the ActivateState.
     *
     * @param game The game associated with this state
     */
    public ActivateState(Game game) {
        this.game = game;
    }

    /**
     * Quits the game for a specific player.
     * Not valid in this state.
     *
     * @param player The player trying to quit
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void quitGame(Player player) throws Exception{
        this.game.gameQuitGame(player);
    }

    /**
     * Leaves the game for a specific player.
     * Not valid in this state.
     *
     * @param player The player trying to leave
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void leaveGame(Player player) throws Exception{
        throw new Exception("Invalid action!");
    }

    /**
     * Continues the game for a specific player.
     * Not valid in this state.
     *
     * @param player The player trying to continue the game
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void continueGame(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Adds a player to the game.
     * Not valid in this state.
     *
     * @param name The name of the player to add
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void addPlayer(String name) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Starts the game.
     * Not valid in this state.
     *
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void startGame() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Sets a component as booked by a player.
     * Not valid in this state.
     *
     * @param player The player booking the component
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void setBookedComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Places a component on the board at specified coordinates.
     * Not valid in this state.
     *
     * @param player The player placing the component
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void placeComponent(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Picks a component from the board.
     * Not valid in this state.
     *
     * @param player The player picking the component
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void pickComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws a component away.
     * Not valid in this state.
     *
     * @param player The player throwing the component
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void throwComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Throws a component away at specific grid coordinates.
     * Not valid in this state.
     *
     * @param player The player throwing the component
     * @param gridX The x-coordinate on the grid
     * @param gridY The y-coordinate on the grid
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void throwComponent(Player player, int gridX, int gridY) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Picks a component from the grid at specific coordinates.
     * Not valid in this state.
     *
     * @param player The player picking the component
     * @param gridX The x-coordinate on the grid
     * @param gridY The y-coordinate on the grid
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void pickComponent(Player player, int gridX, int gridY) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Picks a component from the ship board at specific coordinates.
     * Not valid in this state.
     *
     * @param player The player picking the component
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void pickComponentFromShipBoard(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Picks a component from the player's booked components.
     * Not valid in this state.
     *
     * @param player The player picking the component
     * @param index The index of the booked component
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void pickComponentFromBookedComponents(Player player, int index) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Rotates a component at specified coordinates a number of times.
     * Not valid in this state.
     *
     * @param player The player rotating the component
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param nTimes The number of rotations
     * @param clockwise Whether to rotate clockwise
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Rotates a component at specified coordinates once.
     * Not valid in this state.
     *
     * @param player The player rotating the component
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param clockwise Whether to rotate clockwise
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void rotateComponent(Player player, int x, int y, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Rotates the player's currently held component once.
     * Not valid in this state.
     *
     * @param player The player rotating the component
     * @param clockwise Whether to rotate clockwise
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void rotateComponent(Player player, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Rotates the player's currently held component a number of times.
     * Not valid in this state.
     *
     * @param player The player rotating the component
     * @param nTimes The number of rotations
     * @param clockwise Whether to rotate clockwise
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void rotateComponent(Player player, int nTimes, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Checks a card from the card pile.
     * Not valid in this state.
     *
     * @param player The player checking the card
     * @param index The index of the card in the pile
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void checkCardPile(Player player, int index) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Moves the hourglass.
     * Not valid in this state.
     *
     * @param player The player moving the hourglass
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void moveHourglass(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Finishes the assembling phase for a player at a specific position.
     * Not valid in this state.
     *
     * @param player The player finishing assembling
     * @param position The position on the board
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void finishAssembling(Player player, int position) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Finishes the assembling phase for all players.
     * Not valid in this state.
     *
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void finishAssembling() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Starts the checking phase for a player.
     * Not valid in this state.
     *
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void startChecking() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes a component from the board at specified coordinates.
     * Not valid in this state.
     *
     * @param player The player removing the component
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeComponent(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Ends the checking phase for a player.
     * Not valid in this state.
     *
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void endChecking() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Places an inhabitant on the board at specified coordinates.
     * Not valid in this state.
     *
     * @param player The player placing the inhabitant
     * @param inhabitantType The type of inhabitant to place
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Finishes the placing inhabitants phase for a player.
     * Not valid in this state.
     *
     * @param player The player finishing the placing inhabitants phase
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void finishPlacingInhabitants(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Gets the first card for a player.
     * Not valid in this state.
     *
     * @param player The player getting the first card
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void getFirstCard(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Accepts an engine power for a specific component.
     *
     * @param x The x-coordinate of the component
     * @param y The y-coordinate of the component
     * @param player The player accepting the engine power
     * @throws Exception If the engine power cannot be accepted
     */
    @Override
    public void acceptEnginePower(int x, int y, Player player) throws Exception {
        Card currentCard = this.game.getCurrentCard();
        try {
            currentCard.acceptEnginePower(x, y, player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Declines an engine power for a specific component.
     *
     * @param x The x-coordinate of the component
     * @param y The y-coordinate of the component
     * @param player The player declining the engine power
     * @throws Exception If the engine power cannot be declined
     */
    @Override
    public void declineEnginePower(int x, int y, Player player) throws Exception {
        Card currentCard = this.game.getCurrentCard();
        try {
            currentCard.declineEnginePower(x, y, player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Declines a fire power for a specific component.
     *
     * @param x The x-coordinate of the component
     * @param y The y-coordinate of the component
     * @param player The player declining the fire power
     * @throws Exception If the fire power cannot be declined
     */
    @Override
    public void declineFirePower(int x, int y, Player player) throws Exception {
        Card currentCard = this.game.getCurrentCard();
        try {
            currentCard.declineFirePower(x, y, player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Accepts a fire power for a specific component.
     *
     * @param x The x-coordinate of the component
     * @param y The y-coordinate of the component
     * @param player The player accepting the fire power
     * @throws Exception If the fire power cannot be accepted
     */
    @Override
    public void acceptFirePower(int x, int y, Player player) throws Exception {
        Card currentCard = this.game.getCurrentCard();
        try {
            currentCard.acceptFirePower(x, y, player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Accepts payment and reward for a player.
     * Not valid in this state.
     *
     * @param player The player accepting payment and reward
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void acceptPaymentAndReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes an astronaut from the board at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param player The player removing the astronaut
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeAstro(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines an action.
     * Not valid in this state.
     *
     * @param player The player declining the action
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void decline(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Accepts an action.
     * Not valid in this state.
     *
     * @param player The player accepting the action
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void accept(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Stops an effect for a player.
     * Not valid in this state.
     *
     * @param player The player stopping the effect
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void stopEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes resources from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param resourceType The type of resource to remove
     * @param quantity The quantity of resources to remove
     * @param player The player removing the resources
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Adds resources to a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param resourceType The type of resource to add
     * @param quantity The quantity of resources to add
     * @param player The player adding the resources
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Chooses a planet for a player.
     * Not valid in this state.
     *
     * @param player The player choosing the planet
     * @param planetIndex The index of the chosen planet
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void choosePlanet(Player player, int planetIndex) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes a battery from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param player The player removing the battery
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes rare resources from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param quantity The quantity of rare resources to remove
     * @param player The player removing the rare resources
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeRare(int x, int y, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Rolls a shot dice for a player.
     * Not valid in this state.
     *
     * @param player The player rolling the dice
     * @param dice The dice to roll
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void rollShotDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines to use a shield.
     * Not valid in this state.
     *
     * @param player The player declining the shield
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void declineShield(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Activates a shield for a component at specified coordinates.
     * Not valid in this state.
     *
     * @param player The player activating the shield
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void activateShield(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Rolls a meteor dice for a player.
     * Not valid in this state.
     *
     * @param player The player rolling the dice
     * @param dice The dice to roll
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void rollMeteorDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Activates a double cannon for a component at specified coordinates.
     * Not valid in this state.
     *
     * @param player The player activating the double cannon
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void activateDoubleCannon(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines to use a double cannon.
     * Not valid in this state.
     *
     * @param player The player declining the double cannon
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void declineDoubleCannon(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Accepts a reward for a player.
     * Not valid in this state.
     *
     * @param player The player accepting the reward
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void acceptReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines a reward for a player.
     * Not valid in this state.
     *
     * @param player The player declining the reward
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void declineReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes an inhabitant from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param player The player removing the inhabitant
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes a battery from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param player The player removing the battery
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeBattery(int x, int y, Player player) throws Exception {
        this.game.getCurrentCard().removeBattery(x, y, player);
    }

    /**
     * Checks if it's the player's turn.
     * Not valid in this state.
     *
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void checkTurn() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Chooses the player with the best ship.
     * Not valid in this state.
     *
     * @param player The player making the choice
     * @param playerWithBestShip The player considered to have the best ship
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void chooseBestShip(Player player, Player playerWithBestShip) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Applies an effect for a player.
     * Not valid in this state.
     *
     * @param player The player applying the effect
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void applyEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

}