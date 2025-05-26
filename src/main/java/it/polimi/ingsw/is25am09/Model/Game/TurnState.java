package it.polimi.ingsw.is25am09.Model.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

/**
 * The {@code TurnState} class represents the state where players take their turns in the game.
 * This state delegates most actions to the current card, allowing players to interact with card effects.
 * All actions not valid in this phase throw an exception.
 *
 * @see State
 * @see Game
 * @see it.polimi.ingsw.is25am09.Model.Player.Player
 */
public class TurnState implements State {
    private final Game game;

    /**
     * Constructs a new TurnState for the specified game.
     *
     * @param game The game associated with this state
     */
    public TurnState(Game game) {
        this.game = game;
    }

    /**
     * Allows a player to quit the game.
     *
     * @param player The player quitting the game
     * @throws Exception If the action is not allowed
     */
    @Override
    public void quitGame(Player player) throws Exception {
        this.game.gameQuitGame(player);
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void leaveGame(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void continueGame(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param name the name of the player to add
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void addPlayer(String name) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void startGame() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void setBookedComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void placeComponent(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void pickComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void throwComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @param gridX the x-coordinate in the grid
     * @param gridY the y-coordinate in the grid
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void throwComponent(Player player, int gridX, int gridY) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @param gridX the x-coordinate in the grid
     * @param gridY the y-coordinate in the grid
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void pickComponent(Player player, int gridX, int gridY) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void pickComponentFromShipBoard(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @param index the index in the booked components
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void pickComponentFromBookedComponents(Player player, int index) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param nTimes the number of rotations
     * @param clockwise true for clockwise, false for counter-clockwise
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param clockwise true for clockwise, false for counter-clockwise
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void rotateComponent(Player player, int x, int y, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @param clockwise true for clockwise, false for counter-clockwise
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void rotateComponent(Player player, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @param nTimes the number of rotations
     * @param clockwise true for clockwise, false for counter-clockwise
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void rotateComponent(Player player, int nTimes, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @param index the pile index
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void checkCardPile(Player player, int index) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void moveHourglass(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @param position the position to set
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void finishAssembling(Player player, int position) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void finishAssembling() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void startChecking() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void removeComponent(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void endChecking() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @param inhabitantType the type of inhabitant
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void finishPlacingInhabitants(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void getFirstCard(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void acceptEnginePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void declineEnginePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void declineFirePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void acceptFirePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Accepts payment and reward from the current card.
     * Delegates to the current card's acceptPaymentAndReward method.
     *
     * @param player The player accepting the payment and reward
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void acceptPaymentAndReward(Player player) throws Exception {
        try {
            this.game.getCurrentCard().acceptPaymentAndReward(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Removes an astronaut at the specified coordinates.
     * Delegates to the current card's removeAstro method.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param player The player removing the astronaut
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void removeAstro(int x, int y, Player player) throws Exception {
        try {
            this.game.getCurrentCard().removeAstro(x, y, player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Declines the current card's action.
     * Delegates to the current card's decline method.
     *
     * @param player The player declining the action
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void decline(Player player) throws Exception {
        try {
            this.game.getCurrentCard().decline(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Accepts the current card's action.
     * Delegates to the current card's accept method.
     *
     * @param player The player accepting the action
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void accept(Player player) throws Exception {
        try {
            this.game.getCurrentCard().accept(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Stops the current card's effect.
     * Delegates to the current card's stopEffect method.
     *
     * @param player The player stopping the effect
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void stopEffect(Player player) throws Exception {
        try {
            this.game.getCurrentCard().stopEffect(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Removes resources from a component at specified coordinates.
     * Delegates to the current card's removeResources method.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param resourceType The type of resource to remove
     * @param quantity The quantity to remove
     * @param player The player removing the resources
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        try {
            this.game.getCurrentCard().removeResources(x, y, resourceType, quantity, player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Adds resources to a component at specified coordinates.
     * Delegates to the current card's addResources method.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param resourceType The type of resource to add
     * @param quantity The quantity to add
     * @param player The player adding the resources
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        try {
            this.game.getCurrentCard().addResources(x, y, resourceType, quantity, player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Chooses a planet.
     * Delegates to the current card's choosePlanet method.
     *
     * @param player The player choosing the planet
     * @param planetIndex The index of the chosen planet
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void choosePlanet(Player player, int planetIndex) throws Exception {
        try{
            this.game.getCurrentCard().choosePlanet(player, planetIndex);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Removes a battery from a component at specified coordinates.
     * Delegates to the current card's removeBatteryFromComponent method.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param player The player removing the battery
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception {
        try {
            this.game.getCurrentCard().removeBatteryFromComponent(x, y, player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Removes rare resources from a component at specified coordinates.
     * Delegates to the current card's removeRare method.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param quantity The quantity to remove
     * @param player The player removing the rare resources
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void removeRare(int x, int y, int quantity, Player player) throws Exception {
        try {
            this.game.getCurrentCard().removeRare(x, y, quantity, player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Rolls a shot dice.
     * Delegates to the current card's rollShotDice method.
     *
     * @param player The player rolling the dice
     * @param dice The dice to roll
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void rollShotDice(Player player, Dice dice) throws Exception {
        try {
            this.game.getCurrentCard().rollShotDice(player, dice);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Declines to use a shield.
     * Delegates to the current card's declineShield method.
     *
     * @param player The player declining the shield
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void declineShield(Player player) throws Exception {
        try {
            this.game.getCurrentCard().declineShield(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Activates a shield at the specified coordinates.
     * Delegates to the current card's activateShield method.
     *
     * @param player The player activating the shield
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void activateShield(Player player, int x, int y) throws Exception {
        try {
            this.game.getCurrentCard().activateShield(player, x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Rolls a meteor dice.
     * Delegates to the current card's rollMeteorDice method.
     *
     * @param player The player rolling the dice
     * @param dice The dice to roll
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void rollMeteorDice(Player player, Dice dice) throws Exception {
        try {
            this.game.getCurrentCard().rollMeteorDice(player, dice);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Activates a double cannon at the specified coordinates.
     * Delegates to the current card's activateDoubleCannon method.
     *
     * @param player The player activating the double cannon
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void activateDoubleCannon(Player player, int x, int y) throws Exception {
        try {
            this.game.getCurrentCard().activateDoubleCannon(player, x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Declines to use a double cannon.
     * Delegates to the current card's declineDoubleCannon method.
     *
     * @param player The player declining the double cannon
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void declineDoubleCannon(Player player) throws Exception {
        try {
            this.game.getCurrentCard().declineDoubleCannon(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Accepts a reward.
     * Delegates to the current card's acceptReward method.
     *
     * @param player The player accepting the reward
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void acceptReward(Player player) throws Exception {
        try {
            this.game.getCurrentCard().acceptReward(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Declines a reward.
     * Delegates to the current card's declineReward method.
     *
     * @param player The player declining the reward
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void declineReward(Player player) throws Exception {
        try {
            this.game.getCurrentCard().declineReward(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Removes an inhabitant from a component at specified coordinates.
     * Delegates to the current card's removeAnInhabitant method.
     *
     * @param player The player removing the inhabitant
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
        try {
            this.game.getCurrentCard().removeAnInhabitant(player, x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    /**
     * Removes a battery from a component at specified coordinates.
     * Delegates to the current card's removeBattery method.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param player The player removing the battery
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void removeBattery(int x, int y, Player player) throws Exception {
        try {
            this.game.getCurrentCard().removeBattery(x, y, player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void checkTurn() throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void chooseBestShip(Player player, Player playerWithBestShip) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Applies the effect of the current card.
     * Delegates to the current card's applyEffect method.
     *
     * @param player The player applying the effect
     * @throws Exception If an error occurs in the current card's method
     */
    @Override
    public void applyEffect(Player player) throws Exception {
        try {
            this.game.getCurrentCard().applyEffect(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }
}