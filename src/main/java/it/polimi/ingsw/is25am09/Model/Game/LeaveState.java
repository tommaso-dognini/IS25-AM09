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
 * The {@code LeaveState} class represents the state of the game in which players can leave the game or confirm their status before proceeding to the next phase.
 * <p>
 * Responsibilities:
 * <ul>
 *   <li>Allows players to quit or leave the game, updating the player count and transitioning to the next state when all have finished.</li>
 *   <li>Handles the transition to the DRAWING state when all players have left or confirmed.</li>
 *   <li>Rejects all actions not valid during this phase by throwing exceptions.</li>
 * </ul>
 *
 * @see State
 * @see Game
 * @see Player
 */
public class LeaveState implements State {
    private Game game;
    private int counter = 0;
    private int numPlayers = 0;
    private int lock;

    /**
     * Constructs a new LeaveState for the specified game.
     *
     * @param game The game associated with this state
     */
    public LeaveState(Game game) {
        this.game = game;
    }

    /**
     * Allows a player to quit the game. If this is the first quit/leave/continue, initializes the player count.
     *
     * @param player The player trying to quit
     * @throws Exception If the player is not the current player
     */
    @Override
    public void quitGame(Player player) throws Exception {
        if (counter == 0) {
            this.numPlayers = this.game.getPlayers().size();
        }
        this.game.gameQuitGame(player);
        numPlayers--;
        if (counter==numPlayers){
            counter = 0;
            numPlayers = 0;
            if(this.game.getPlayers().isEmpty()){
                this.game.setState(this.game.getStatesMap().get("DRAWING"));
            }
        }
    }

    /**
     * Allows a player to leave the game and be included in the final ranking. If all players have left, transitions to DRAWING.
     *
     * @param player The player leaving the game
     * @throws Exception If the action is not allowed
     */
    @Override
    public void leaveGame(Player player) throws Exception {
        if (counter == 0) {
            this.numPlayers = this.game.getPlayers().size();
        }
        this.game.gameLeaveGame(player);
        this.counter++;
        if (counter==numPlayers){
            counter = 0;
            numPlayers = 0;
            if(this.game.getPlayers().isEmpty()){
                this.game.setState(this.game.getStatesMap().get("DRAWING"));
            }
        }
    }

    /**
     * Allows a player to confirm and continue the game. If all players have confirmed, transitions to DRAWING.
     *
     * @param player The player continuing the game
     * @throws Exception If the action is not allowed
     */
    @Override
    public void continueGame(Player player) throws Exception {
        if (counter == 0) {
            this.numPlayers = this.game.getPlayers().size();
        }
        this.counter++;
        if (counter==numPlayers){
            counter = 0;
            numPlayers = 0;
            if(this.game.getPlayers().isEmpty()){
                this.game.setState(this.game.getStatesMap().get("DRAWING"));
            }
        }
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
     * Rotates a component on the ship board multiple times.
     *
     * @param player    the player rotating the component
     * @param x         the x-coordinate
     * @param y         the y-coordinate
     * @param nTimes    the number of rotations
     * @param clockwise true for clockwise, false for counter-clockwise
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Rotates a component on the ship board once.
     *
     * @param player    the player rotating the component
     * @param x         the x-coordinate
     * @param y         the y-coordinate
     * @param clockwise true for clockwise, false for counter-clockwise
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void rotateComponent(Player player, int x, int y, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Rotates the handled component once.
     *
     * @param player    the player rotating the component
     * @param clockwise true for clockwise, false for counter-clockwise
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void rotateComponent(Player player, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Rotates the handled component multiple times.
     *
     * @param player    the player rotating the component
     * @param nTimes    the number of rotations
     * @param clockwise true for clockwise, false for counter-clockwise
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void rotateComponent(Player player, int nTimes, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Checks a pile of cards in advance.
     *
     * @param player the player checking the pile
     * @param index  the pile index
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void checkCardPile(Player player, int index) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Moves the hourglass for the player.
     *
     * @param player the player moving the hourglass
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void moveHourglass(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Finishes assembling for a player and sets their position.
     *
     * @param player   the player finishing assembling
     * @param position the position to set
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void finishAssembling(Player player, int position) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Finishes assembling for all players.
     *
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void finishAssembling() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Starts the ship checking phase for all players.
     *
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void startChecking() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes a component from the ship board and adds it to the slush pile.
     *
     * @param player the player removing the component
     * @param x      the x-coordinate
     * @param y      the y-coordinate
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void removeComponent(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Ends the ship checking phase.
     *
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void endChecking() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Places an inhabitant on the ship board.
     *
     * @param player         the player placing the inhabitant
     * @param inhabitantType the type of inhabitant
     * @param x              the x-coordinate
     * @param y              the y-coordinate
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Finishes the inhabitants placing phase for a player.
     *
     * @param player the player finishing the phase
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void finishPlacingInhabitants(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Draws the first card for the player.
     *
     * @param player the player drawing the card
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void getFirstCard(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Accepts engine power for a component.
     *
     * @param x      the x-coordinate
     * @param y      the y-coordinate
     * @param player the player accepting engine power
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void acceptEnginePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines engine power for a component.
     *
     * @param x      the x-coordinate
     * @param y      the y-coordinate
     * @param player the player declining engine power
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void declineEnginePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines fire power for a component.
     *
     * @param x      the x-coordinate
     * @param y      the y-coordinate
     * @param player the player declining fire power
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void declineFirePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Accepts fire power for a component.
     *
     * @param x      the x-coordinate
     * @param y      the y-coordinate
     * @param player the player accepting fire power
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void acceptFirePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Accepts payment and reward for the player.
     *
     * @param player the player accepting payment and reward
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void acceptPaymentAndReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes an astronaut from the ship board.
     *
     * @param x      the x-coordinate
     * @param y      the y-coordinate
     * @param player the player removing the astronaut
     * @throws Exception if the action is not allowed in the current state
     */
    @Override
    public void removeAstro(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @param dice the dice to roll
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void rollShotDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Not valid in this state.
     * @param player the player
     * @param dice the dice to roll
     * @throws Exception always thrown as this action is invalid in this state
     */
    @Override
    public void rollMeteorDice(Player player, Dice dice) throws Exception {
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
        throw new Exception("Invalid action!");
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