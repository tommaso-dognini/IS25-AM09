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
 * Represents the state where players can draw cards from the deck.
 * This implementation of the State interface handles card drawing and the
 * transition to appropriate states based on the drawn card.
 */
public class DrawingState implements State {
    private Game game;


    /**
     * Constructor for the DrawingState.
     *
     * @param game The game associated with this state
     */
    public DrawingState(Game game) {
        this.game = game;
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

    @Override
    public void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void finishPlacingInhabitants(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Draws the first card from the deck and transitions the game to an appropriate state
     * based on the drawn card.
     *
     * If the deck is empty, transitions to the REWARD state.
     * Each card type causes a different game state transition and may trigger automatic effects:
     * - AbandonedShip: Transitions to TURN state
     * - AbandonedStation: Transitions to TURN state and applies card effect automatically
     * - Epidemy: Transitions to TURN state and applies card effect automatically
     * - MeteorShower: Transitions to TURN state
     * - OpenSpace: Transitions to ACTIVATE state and triggers engine power
     * - Pirates: Transitions to ACTIVATE state and triggers fire power
     * - Planets: Transitions to TURN state and applies card effect automatically
     * - Slavers/Smugglers: Transitions to ACTIVATE state and triggers fire power
     * - StarDust: Transitions to TURN state and applies card effect automatically
     * - WarZone: Complex behavior based on the penalty line type
     *
     * @param player The player drawing the card
     * @throws Exception If the player is not the current player, the card doesn't exist,
     *                   or there's only one player left during a WarZone card
     */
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
                return;
            }
            else {
                throw new Exception(e);
            }
        }

        String thisCardName = this.game.getCurrentCard().getName();
        Card thisCard = this.game.getCurrentCard();

        // remove the first player from the turn list
        List<Player> turnList = this.game.getPlayerRankingBeforeDrawing();
        turnList.removeFirst();
        this.game.setPlayerRankingBeforeDrawing(turnList);

        this.game.setInternalState(0);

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
                if (this.game.getPlayers().size() == 1)
                {
                    throw new Exception("Only one player in the game, skipping the card");
                }
                // get the current penalty
                Card current = this.game.getCurrentCard();
                int penaltyLine = current.getPenaltyLine();
                WarZoneLine type = current.getWarZoneLines()[penaltyLine];

                if(type == WarZoneLine.LESSCREWMAN)
                {
                    this.game.setState(this.game.getStatesMap().get("TURN"));
                    current.applyEffectCard();

                }
                else if (type == WarZoneLine.LESSENGINEPOWER)
                {
                    this.game.setState(this.game.getStatesMap().get("ACTIVATE"));
                    this.game.getCurrentCard().enginePower(this.game.getCurrentPlayer());
                }
                else if (type == WarZoneLine.LESSFIREPOWER)
                {
                    this.game.setState(this.game.getStatesMap().get("ACTIVATE"));
                    this.game.getCurrentCard().firePower(this.game.getCurrentPlayer());
                }
                else
                {
                    throw new Exception("Invalid type of penalty");
                }
                break;
            default:
                throw new Exception("The card does not exist!");
        }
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