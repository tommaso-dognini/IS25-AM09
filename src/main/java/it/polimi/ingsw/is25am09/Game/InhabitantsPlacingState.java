package it.polimi.ingsw.is25am09.Game;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Planet;
import it.polimi.ingsw.is25am09.Cards.PileDeck;
import it.polimi.ingsw.is25am09.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import it.polimi.ingsw.is25am09.ShipComponents.ShipComponent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InhabitantsPlacingState implements State {
    private Game game;
    private Map<Player, Integer> filledCells;
    private int finishedPlayers;


    // CONSTRUCTOR
    public InhabitantsPlacingState(Game game) {
        this.game = game;
        this.filledCells = new HashMap<>();
        this.finishedPlayers = 0;
    }

    // IN EVERY STATE
    @Override
    public void quitGame(Player player) {
        this.game.quitGame(player);
    }

    @Override
    public void leaveGame(Player player) {
        this.game.leaveGame(player);
    }

    // WAITING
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
    public void checkCardPile(Player player, PileDeck pileDeck) throws Exception {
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
    public void removeComponent(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void endChecking(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void finishChecking(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception {
        // Check if player is in game
        if (!this.game.getPlayers.contains(player))
        {
            throw new Exception("Player not in game!");
        }

        // Check if player has already placed all his inhabitants
        if (player.getShipBoard().getComponent(x, y).getType() != ShipComponentType.CABIN)
        {
            throw new Exception("Selected cell is not a cabin!");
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
    }

    @Override
    public void finishPlacingInhabitants(Player player) throws Exception {
        this.game.setState(this.game.getStatesMap().get("DRAWING"));
    }

    @Override
    public void useBookedComponent(Player player, ShipComponent bookedComponent, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineToUseBookedComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void getFirstCard() throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptEnginePower(int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineEnginePower(int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineFirePower(int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptFirePower(int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptPaymentAndReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeAstro(int x, int y) throws Exception {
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
    public void removeResources(int x, int y, ResourceType resourceType, int quantity) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void choosePlanet(Player player, Planet planet) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeRare(int x, int y, int quantity) throws Exception {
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
    public void applyEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }
}

