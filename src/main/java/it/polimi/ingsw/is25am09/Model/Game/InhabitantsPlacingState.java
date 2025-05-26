package it.polimi.ingsw.is25am09.Model.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The {@code InhabitantsPlacingState} class represents the state of the game in which players place inhabitants on their ships.
 * <p>
 * This state is responsible for:
 * <ul>
 *   <li>Allowing players to place normal and alien inhabitants on cabin components according to game rules.</li>
 *   <li>Enforcing placement rules for aliens and normal inhabitants.</li>
 *   <li>Tracking which players have finished placing inhabitants and transitioning to the next state when all are done.</li>
 *   <li>Rejecting all actions not valid during this phase by throwing exceptions.</li>
 * </ul>
 * <p>
 * The class implements the {@link State} interface and delegates game logic to the {@link Game} instance provided at construction.
 *
 * @see State
 * @see Game
 * @see it.polimi.ingsw.is25am09.Model.Player.Player
 */
public class InhabitantsPlacingState implements State {
    private final Game game;
    private List<Player> finishedPlayers;

    /**
     * Returns the list of players who have finished placing inhabitants.
     *
     * @return the list of finished players
     */
    private List<Player> getFinishedPlayers() {
        return finishedPlayers;
    }

    /**
     * Sets the list of players who have finished placing inhabitants.
     *
     * @param finishedPlayers the list to set
     */
    private void setFinishedPlayers(List<Player> finishedPlayers) {
        this.finishedPlayers = finishedPlayers;
    }

    /**
     * Constructor for the InhabitantsPlacingState.
     * Initializes the list of players who have finished placing inhabitants.
     *
     * @param game The game associated with this state
     */
    public InhabitantsPlacingState(Game game) {
        this.game = game;
        this.finishedPlayers = new ArrayList<>();
    }

    /**
     * Allows a player to quit the game.
     *
     * @param player The player trying to quit
     * @throws Exception If the player is not the current player
     */
    @Override
    public void quitGame(Player player) throws Exception{
        this.game.gameQuitGame(player);
    }

    @Override
    public void leaveGame(Player player) throws Exception{
        throw new Exception("Invalid action!");
    }

    @Override
    public void continueGame(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void addPlayer(String name) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void startGame() throws Exception {
        throw new Exception("Invalid action!");
    }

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

    /**
     * Places an inhabitant of a specific type on a cabin at the specified coordinates.
     * Various rules are enforced:
     * - The cell must be a cabin component
     * - The cell must be empty
     * - Cannot place aliens in the central cabin
     * - Aliens require a matching vital support component connected to the cabin
     * - Only one alien of each type is allowed per ship
     *
     * After successful placement, checks if the player has completed placing all inhabitants.
     *
     * @param player The player placing the inhabitant
     * @param inhabitantType The type of inhabitant to place (NORMAL, PURPLE_ALIEN, BROWN_ALIEN)
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception If any placement rule is violated
     */
    @Override
    public void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception {
        // Check if player is in game
        if (!this.game.getPlayers().contains(player))
        {
            throw new Exception("Player not in game!");
        }

        if (this.finishedPlayers.contains(player))
        {
            throw new Exception("Player has already finished placing inhabitants!");
        }

        // Check if player has already placed all his inhabitants
        ShipComponent selected;
        try {
            selected = player.getShipBoard().getComponent(x, y);
            if (!selected.getInhabitants().isEmpty())
            {
                throw new Exception("Cell already occupied!");
            }
        }
        catch (Exception e)
        {
            throw new Exception("Invalid cell!");
        }

        // Check if player has already placed all his inhabitants
        if (player.getShipBoard().getComponent(x, y).getType() != ShipComponentType.CABIN)
        {
            throw new Exception("Selected cell is not a cabin!");
        }

        if (selected.getColor() != null && !inhabitantType.equals(InhabitantsType.NORMAL)){
            throw new Exception("You can't place alien in central cabin");
        }

        boolean found = false;
        int [] coord = player.getShipBoard().getComponentCoordinates(selected);
        List<ShipComponent> cabins = player.getShipBoard().getConnectedComponents(coord[0], coord[1]);

        // Check if player has a vital support of the same color
        if (inhabitantType == InhabitantsType.PURPLE_ALIEN)
        {
            for (ShipComponent cabin : cabins)
            {
                if (cabin.getType() == ShipComponentType.VITAL_SUPPORT && cabin.getVitalColor() == AlienType.PURPLE)
                {
                    found = true;
                }
            }
        }
        else if (inhabitantType == InhabitantsType.BROWN_ALIEN)
        {
            for (ShipComponent cabin : cabins)
            {
                if (cabin.getType() == ShipComponentType.VITAL_SUPPORT && cabin.getVitalColor() == AlienType.BROWN)
                {
                    found = true;
                }
            }
        }
        else if (inhabitantType == InhabitantsType.NORMAL){
            found = true;
        }
        else {
            throw new Exception("Invalid inhabitant type!");
        }

        // Check if player has a vital support of the same color
        if (!found)
        {
            throw new Exception("You can't place this inhabitant here! You need a vital support of the same color!");
        }

        // Check if there is another alien of the same type
        Map<InhabitantsType, Integer> map = player.getShipBoard().getTotalInhabitants();
        if (inhabitantType != InhabitantsType.NORMAL && map.get(inhabitantType) > 0)
        {
            throw new Exception("You can't place another alien of the same type!");
        }

        // Apply the function
        this.game.gamePlaceInhabitant(player, inhabitantType, x, y);

        // Check if player has finished placing all his inhabitants
        try {
            cabins = player.getShipBoard().getAllComponents(ShipComponentType.CABIN);
        } catch (Exception e)
        {
            throw new Exception(e);
        }

        found = true;

        for (ShipComponent cabin : cabins)
        {
            if (cabin.getInhabitants().isEmpty())
            {
                found = false;
            }
        }

        if (found)
        {
            this.finishedPlayers.add(player);
            this.game.sendConfirmMessage(player.getName(), "Placed all inhabitans, wait for other players...");
        }
    }

    /**
     * Finishes the inhabitants placing phase for all players.
     * Transitions to the DRAWING state if all players have finished placing inhabitants.
     *
     * @param player The player finishing the placing phase
     * @throws Exception If not all players have finished placing inhabitants
     */
    @Override
    public void finishPlacingInhabitants(Player player) throws Exception {
        if (!this.game.getPlayers().contains(player))
        {
            throw new Exception("Player not in game!");
        }
        if (this.finishedPlayers.size() == this.game.getPlayers().size())
        {
            this.game.setState(this.game.getStatesMap().get("LEAVE"));
        }
        else
        {
            throw new Exception("Not all players have finished placing inhabitants!");
        }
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