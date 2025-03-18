package it.polimi.ingsw.is25am09.Game;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Planet;
import it.polimi.ingsw.is25am09.Cards.PileDeck;
import it.polimi.ingsw.is25am09.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.ShipComponents.ShipComponent;

import java.util.List;
import java.util.Objects;

public class ActivateState implements State {
    private Game game;


    // CONSTRUCTOR
    public ActivateState(Game game) {
        this.game = game;
    }

    // IN EVERY STATE
    @Override
    public void quitGame(Player player) throws Exception{
        throw new Exception("Invalid action!");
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
    public void acceptEnginePower(int x, int y) throws Exception {
        try {
            this.game.getCurrentCard().acceptEnginePower(x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }

        if(Objects.equals(this.game.getCurrentCard().getName(), "WarZone")){
           //if(this.game.getInternalState() == -1) {
            //    this.game.setInternalState(0);
            //    this.game.getCurrentCard().addEnginePowerValue(this.game.getCurrentPlayer(), this.game.getCurrentPlayer.getEnginePower());

            //    List<Player> turnList = this.game.getPlayerRankingBeforeDrawing();

           //    if(!turnList.isEmpty()){
           //        this.game.setState(this.game.getStatesMap().get("TURN"));
           //        this.game.getCurrentCard().applyCardPenalty(this.game.getCurrentCard().getPenaltyLine());
           //    }
           //    else{
           //        Player currentPlayer = turnList.getFirst();
           //        turnList.removeFirst();
           //        this.game.setPlayerRankingBeforeDrawing(turnList);
           //        this.game.setInternalState(0);
           //        this.game.getCurrentCard().enginePower(currentPlayer);

           //    }

           //}
        }

        else if(this.game.getInternalState() == -1) {
            this.game.setInternalState(0);
            game.setState(this.game.getStatesMap().get("TURN"));
            this.game.getCurrentCard().applyEffectCard(); // first automatic call
        }
    }

    @Override
    public void declineEnginePower(int x, int y) throws Exception {
        try {
            this.game.getCurrentCard().declineEnginePower(x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }

        if(this.game.getInternalState() == -1) {
            this.game.setInternalState(0);
            game.setState(this.game.getStatesMap().get("TURN"));
            this.game.getCurrentCard().applyEffectCard(); // first automatic call
        }
    }

    @Override
    public void declineFirePower(int x, int y) throws Exception {
        try {
            this.game.getCurrentCard().declineFirePower(x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }

        if(this.game.getInternalState() == -1) {
            this.game.setInternalState(0);
            game.setState(this.game.getStatesMap().get("TURN"));
            this.game.getCurrentCard().applyEffectCard(); // first automatic call
        }
    }

    @Override
    public void acceptFirePower(int x, int y) throws Exception {
        try {
            this.game.getCurrentCard().acceptFirePower(x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }

        if(this.game.getInternalState() == -1) {
            this.game.setInternalState(0);
            game.setState(this.game.getStatesMap().get("TURN"));
            this.game.getCurrentCard().applyEffectCard(); // first automatic call
        }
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

