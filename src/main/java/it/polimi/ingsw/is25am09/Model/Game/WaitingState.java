package it.polimi.ingsw.is25am09.Model.Game;


import it.polimi.ingsw.is25am09.Model.Boards.BoardsLoader;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents the initial state of the game where players are added and the game is prepared.
 * This implementation of the State interface handles player registration and game initialization
 * while rejecting other actions not valid in this state.
 */
public class WaitingState implements State {
    private final Game game;
    private List<RocketColor> color = new ArrayList<>();

    /**
     * Constructor for the WaitingState.
     * Initializes available rocket colors for players.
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
     * Allows a player to quit the game.
     * Returns the player's rocket color to the available colors list.
     *
     * @param player The player trying to quit
     * @throws Exception If an error occurs during the quit process
     */
    @Override
    public void quitGame(Player player) throws Exception{
        color.add(player.getRocket().getColor());
        this.game.gameQuitGame(player);
    }

    /**
     * Adds a new player to the game with a unique name and assigns them a rocket color.
     * Also creates a ship board for the player.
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
     * Starts the game if there are enough players (at least 2).
     * Transitions to the ASSEMBLING state and places central cabin components
     * on each player's ship board.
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
            this.game.getPlayers().stream()
                    .map(Player::getShipBoard)
                    .forEach(shipBoard -> {
                        try {
                            switch (shipBoard.getOwner().getRocket().getColor()) {
                                case BLUE -> shipBoard.placeComponent(new CentralCabinComponent(cmap,
                                        "/main/resources/images/tiles/GT-new_tiles_16_for web33.jpg",
                                        new ArrayList<>(), shipBoard.getOwner().getRocket().getColor()), 7, 7);
                                case GREEN -> shipBoard.placeComponent(new CentralCabinComponent(cmap,
                                        "/main/resources/images/tiles/GT-new_tiles_16_for web34.jpg",
                                        new ArrayList<>(), shipBoard.getOwner().getRocket().getColor()), 7, 7);
                                case RED -> shipBoard.placeComponent(new CentralCabinComponent(cmap,
                                        "/main/resources/images/tiles/GT-new_tiles_16_for web52.jpg",
                                        new ArrayList<>(), shipBoard.getOwner().getRocket().getColor()), 7, 7);
                                case YELLOW -> shipBoard.placeComponent(new CentralCabinComponent(cmap,
                                        "/main/resources/images/tiles/GT-new_tiles_16_for web61.jpg",
                                        new ArrayList<>(), shipBoard.getOwner().getRocket().getColor()), 7, 7);
                            }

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

    // ----------------------------------------------------
    // NOT IMPLEMENTED
    @Override
    public void setBookedComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void placeComponent(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void pickComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void throwComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void throwComponent(Player player, int gridX, int gridY) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void pickComponent(Player player, int gridX, int gridY) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void pickComponentFromShipBoard(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void pickComponentFromBookedComponents(Player player, int index) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rotateComponent(Player player, int x, int y, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rotateComponent(Player player, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rotateComponent(Player player, int nTimes, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void checkCardPile(Player player, int index) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void moveHourglass(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void finishAssembling(Player player, int position) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void finishAssembling() throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void startChecking() throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeComponent(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void endChecking() throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void finishPlacingInhabitants(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void getFirstCard(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptEnginePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineEnginePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineFirePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptFirePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptPaymentAndReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeAstro(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void decline(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void accept(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void stopEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void choosePlanet(Player player, int planetIndex) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeRare(int x, int y, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rollShotDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineShield(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void activateShield(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rollMeteorDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void activateDoubleCannon(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineDoubleCannon(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeBattery(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void checkTurn() throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void chooseBestShip(Player player, Player playerWithBestShip) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void applyEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }
}