package it.polimi.ingsw.is25am09.Game;


import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Planet;
import it.polimi.ingsw.is25am09.Cards.PileDeck;
import it.polimi.ingsw.is25am09.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.ShipComponents.ShipComponent;

public class CheckTurnState implements State {
    private Game game;

    // CONSTRUCTOR
    public CheckTurnState(Game game) {
        this.game = game;
    }

    // IN EVERY STATE
    @Override
    public void quitGame(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    // WAITING
    @Override
    public void addPlayer(String name) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void startGame() throws Exception {
        throw new Exception("Invalide action!");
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

    //CHECK_TURN it is not a state: it is a checker method in the game
    // automatic
    // check humans: if zero player leaves the game
    // check if dubbed , if yes player leaves the game
    // change current player
    // if last player, Stop effect and go to DRAWING
    @Override
    public void checkTurn() throws Exception {
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer.getShipBoard().getNumTotalInhabitants() == 0)
        {
            this.game.gameLeaveGame(currentPlayer);
        }
        if (currentPlayer.getRocket().isDubbed())
        {
            this.game.gameLeaveGame(currentPlayer);
        }
        Card currentCard = game.getCurrentCard();

        switch (currentCard.getName())
        {
            case "AbandonedShip":
                if(currentCard.getUsed())
                {
                    this.game.setCurrentPlayer(this.game.getFlightBoard().getFirstRocket().getPlayer());
                    this.game.setState(this.game.getStatesMap().get("DRAWING"));
                }
                else
                {
                    this.game.setCurrentPlayer(this.game.getPlayerRankingBeforeDrawing().getFirst());
                    this.game.getPlayerRankingBeforeDrawing().removeFirst();
                    this.game.setState(this.game.getStatesMap().get("TURN"));
                }
                break;

            case "AbandonedStation":
                game.setState(game.getStatesMap().get("DRAWING"));
                break;

            case "Epidemy":
                game.setState(game.getStatesMap().get("DRAWING"));
                break;

            case "MeteorShower":
                game.setState(game.getStatesMap().get("DRAWING"));
                break;

            case "OpenSpace":
                game.setState(game.getStatesMap().get("DRAWING"));
                break;

            case "Pirates":
                game.setState(game.getStatesMap().get("DRAWING"));
                break;

            case "Planets":
                game.setState(game.getStatesMap().get("DRAWING"));
                break;

            case "Slavers":
                game.setState(game.getStatesMap().get("DRAWING"));
                break;

            case "Smugglers":
                game.setState(game.getStatesMap().get("DRAWING"));
                break;

            case "StarDust":
                game.setState(game.getStatesMap().get("DRAWING"));
                break;

            case "WarZone":
                game.setState(game.getStatesMap().get("DRAWING"));
                break;

            default:
                game.setState(game.getStatesMap().get("DRAWING"));
                break;
        }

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
