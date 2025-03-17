package it.polimi.ingsw.is25am09.Game;
import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Planet;
import it.polimi.ingsw.is25am09.Cards.Deck;
import it.polimi.ingsw.is25am09.Cards.PileDeck;
import it.polimi.ingsw.is25am09.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.ShipComponents.ShipComponent;

import java.util.List;

public class DrawingState implements State {
    private Game game;


    // CONSTRUCTOR
    public DrawingState(Game game) {
        this.game = game;
    }

    // IN EVERY STATE
    @Override
    public void quitGame(Player player) throws Exception{
        throw new Exception("Invalid action!");
    }

    @Override
    public void leaveGame(Player player) throws Exception {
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
    public void useBookedComponent(Player player, ShipComponent bookedComponent, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineToUseBookedComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void getFirstCard(Player player) throws Exception {
        if (player != this.game.getCurrentPlayer()){
            throw new Exception("Invalid action!");
        }

        Deck deck = this.game.getDeck();
        try {
            deck.getFirstCard();
        } catch (Exception e) {
            if (e.toString().contains("Deck is empty")){
                this.game.setState(this.game.getStatesMap().get("REWARD"));
            }
            else {
                throw new Exception(e);
            }
        }

        String thisCardName = this.game.getCurrentCard.getName();
        Card thisCard = this.game.getCurrentCard;

        switch (thisCardName) {

            case "AbandonedShip":
                game.setState(this.game.getStatesMap().get("TURN"));
                break;
            case "AbandonedStation":
                game.setState(this.game.getStatesMap().get("TURN"));
                thisCard.applyEffectCard(); // first automatic call
                break;
            case "Epidemy":
                game.setState(this.game.getStatesMap().get("TURN"));
                thisCard.applyEffectCard(); // first automatic call
                break;
            case "MeteorShower":
                game.setState(this.game.getStatesMap().get("TURN"));
                break;
            case "OpenSpace":
                game.setState(this.game.getStatesMap().get("ACTIVATE"));
                thisCard.enginePower(player);
                break;
            case "Pirates":
                game.setState(this.game.getStatesMap().get("ACTIVATE"));
                thisCard.firePower(player);
                break;
            case "Planets":
                game.setState(this.game.getStatesMap().get("TURN"));
                thisCard.applyEffectCard(); // first automatic call
                 break;
            case "Slavers":
                game.setState(this.game.getStatesMap().get("ACTIVATE"));
                thisCard.firePower(player);
                break;
            case "Smugglers":
                game.setState(this.game.getStatesMap().get("ACTIVATE"));
                thisCard.firePower(player);
                break;
            case "StarDust":
                game.setState(this.game.getStatesMap().get("TURN"));
                thisCard.applyEffectCard(); // first automatic call
                break;
            case "WarZone":
                player
                break;
            default:
                throw new Exception("The card does not exist!");
                break;
        }

        // remove the first player from the turn list
        List<Player> turnList = this.game.getPlayerRankingBeforeDrawing();
        turnList.removeFirst();
        this.game.setPlayerRankingBeforeDrawing(turnList);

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
    public void checkTurn() throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void applyEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }
}

