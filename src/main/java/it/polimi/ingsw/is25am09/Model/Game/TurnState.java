package it.polimi.ingsw.is25am09.Model.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

/**
 * The type Turn state.
 */
public class TurnState implements State {
    private final Game game;

    /**
     * Instantiates a new Turn state.
     *
     * @param game the game
     */
    public TurnState(Game game) {
        this.game = game;
    }

    @Override
    public void quitGame(Player player) throws Exception {
        this.game.gameQuitGame(player);
    }

    @Override
    public void leaveGame(Player player) throws Exception {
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
        try {
            this.game.getCurrentCard().acceptPaymentAndReward(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void removeAstro(int x, int y, Player player) throws Exception {
        try {
            this.game.getCurrentCard().removeAstro(x, y, player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void decline(Player player) throws Exception {
        try {
            this.game.getCurrentCard().decline(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void accept(Player player) throws Exception {
        try {
            this.game.getCurrentCard().accept(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void stopEffect(Player player) throws Exception {
        try {
            this.game.getCurrentCard().stopEffect(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        try {
            this.game.getCurrentCard().removeResources(x, y, resourceType, quantity, player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        try {
            this.game.getCurrentCard().addResources(x, y, resourceType, quantity, player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void choosePlanet(Player player, int planetIndex) throws Exception {
        try{
            this.game.getCurrentCard().choosePlanet(player, planetIndex);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception {
        try {
            this.game.getCurrentCard().removeBatteryFromComponent(x, y, player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void removeRare(int x, int y, int quantity, Player player) throws Exception {
        try {
            this.game.getCurrentCard().removeRare(x, y, quantity, player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void rollShotDice(Player player, Dice dice) throws Exception {
        try {
            this.game.getCurrentCard().rollShotDice(player, dice);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void declineShield(Player player) throws Exception {
        try {
            this.game.getCurrentCard().declineShield(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void activateShield(Player player, int x, int y) throws Exception {
        try {
            this.game.getCurrentCard().activateShield(player, x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void rollMeteorDice(Player player, Dice dice) throws Exception {
        try {
            this.game.getCurrentCard().rollMeteorDice(player, dice);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void activateDoubleCannon(Player player, int x, int y) throws Exception {
        try {
            this.game.getCurrentCard().activateDoubleCannon(player, x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void declineDoubleCannon(Player player) throws Exception {
        try {
            this.game.getCurrentCard().declineDoubleCannon(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void acceptReward(Player player) throws Exception {
        try {
            this.game.getCurrentCard().acceptReward(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void declineReward(Player player) throws Exception {
        try {
            this.game.getCurrentCard().declineReward(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    @Override
    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
        try {
            this.game.getCurrentCard().removeAnInhabitant(player, x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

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

    @Override
    public void applyEffect(Player player) throws Exception {
        try {
            this.game.getCurrentCard().applyEffect(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }
}