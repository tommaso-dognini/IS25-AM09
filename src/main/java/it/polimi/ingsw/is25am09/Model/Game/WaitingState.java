package it.polimi.ingsw.is25am09.Model.Game;


import it.polimi.ingsw.is25am09.Model.Boards.BoardsLoader;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.*;
import it.polimi.ingsw.is25am09.Client.View.Color;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The {@code WaitingState} class represents the initial state of the game where players are added and the game is prepared.
 * Handles player registration, game initialization, and rejects all other actions not valid in this state.
 *
 * @see State
 * @see Game
 * @see it.polimi.ingsw.is25am09.Model.Player.Player
 */
public class WaitingState implements State {
    private final Game game;
    private List<RocketColor> color = new ArrayList<>();

    /**
     * Constructs a new WaitingState for the specified game and initializes available rocket colors.
     *
     * @param game The game associated with this state
     */
    public WaitingState(Game game) {
        this.game = game;
        color.add(RocketColor.BLUE);
        color.add(RocketColor.GREEN);
        color.add(RocketColor.RED);
        color.add(RocketColor.YELLOW);
    }

    /**
     * Allows a player to quit the game and returns their rocket color to the available colors list.
     *
     * @param player The player trying to quit
     * @throws Exception If an error occurs during the quit process
     */
    @Override
    public void quitGame(Player player) throws Exception {
        color.add(player.getRocket().getColor());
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
     * Adds a new player to the game with a unique name and assigns them a rocket color. Also creates a ship board for the player.
     *
     * @param name The name of the player to add
     * @throws Exception If the game is full, the name is already used, or an error occurs during player creation
     */
    @Override
    public void addPlayer(String name) throws Exception {
        if(this.game.getPlayers().size() >= 4) {
            throw new Exception("Game is full, can't add more players");
        }
        for(Player p : this.game.getPlayers()) {
            if(p.getName().equals(name)) {
                throw new Exception("Name already used, try another one");
            }
        }
        // can create player
        Player player = null;
        RocketColor tempColor = this.color.getFirst();
        try {
            player = new Player(name, this.game, this.color.removeFirst(), this.game.getFlightBoard());
        } catch (Exception e) {
            this.color.add(tempColor);
            throw new Exception(e);
        }

        // create shipboard
        ShipBoard  shipBoard = BoardsLoader.loadShipBoard("src/data.json", player);
        player.setShipBoard(shipBoard);
        this.game.gameAddPlayer(player);
    }

    /**
     * Starts the game if there are enough players (at least 2). Transitions to the ASSEMBLING state and places central cabin components on each player's ship board.
     *
     * @throws Exception If there are not enough players to start the game
     */
    @Override
    public void startGame() throws Exception {
        //check if possible
        if(this.game.getPlayers().size() >= 2) {
            this.game.getFlightBoard().getHourGlass().turnUpsideDown();
            this.game.setState(this.game.getStatesMap().get("ASSEMBLING"));
            Map<Side, Integer> cmap = new HashMap<>();
            cmap.put(Side.EAST,3);
            cmap.put(Side.NORTH,3);
            cmap.put(Side.SOUTH,3);
            cmap.put(Side.WEST,3);

            Map<RocketColor, String> srcmap = new HashMap<>();
            srcmap.put(RocketColor.BLUE, "/images/tiles/GT-new_tiles_16_for web33.jpg");
            srcmap.put(RocketColor.GREEN, "/images/tiles/GT-new_tiles_16_for web34.jpg");
            srcmap.put(RocketColor.RED, "/images/tiles/GT-new_tiles_16_for web52.jpg");
            srcmap.put(RocketColor.YELLOW, "/images/tiles/GT-new_tiles_16_for web61.jpg");

            this.game.getPlayers().stream()
                    .map(Player::getShipBoard)
                    .forEach(shipBoard -> {
                        try {
                            shipBoard.placeComponent(new CentralCabinComponent(cmap, srcmap.get(shipBoard.getOwner().getRocket().getColor()),
                                    new ArrayList<>(), shipBoard.getOwner().getRocket().getColor()), 7, 7);
                        } catch (Exception ex) {
                            throw new RuntimeException(ex);
                        }
                    });
            this.game.getPlayers().stream()
                    .forEach(player -> {
                        player.setLastHandledComponent(player.getShipBoard().getComponent(7, 7));
                    });
        }else{
            throw new Exception("Not enough players to start the game");
        }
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