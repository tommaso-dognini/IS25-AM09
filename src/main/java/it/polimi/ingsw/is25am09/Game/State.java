package it.polimi.ingsw.is25am09.Game;

import it.polimi.ingsw.is25am09.Cards.CardsObject.Planet;
import it.polimi.ingsw.is25am09.Cards.PileDeck;
import it.polimi.ingsw.is25am09.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.ShipComponents.ShipComponent;

public interface State {

    // IN THE BEGINNING: in waiting, assembling, ship_checking and inhabitants_placing it is possible to quit the game.
    void quitGame(Player player) throws Exception; // leaves the game without being in the final ranking

    //WAITING
    void addPlayer(String name) throws Exception;
    void startGame() throws Exception; // after checking goes to ASSEMBLING

    //ASSEMBLING
    // gridX and gridY are the coordinates of the grid of components
    // x, y are the coordinates of the grid of ShipBoard grid
    void setBookedComponent(Player player) throws Exception;// max 2
    void pickComponent(Player player) throws Exception; //Pick a random unflipped component from the grid
    void pickComponent(Player player, int gridX, int gridY) throws Exception; //Pick a specific component from the grid
    void pickComponentFromShipBoard(Player player, int x, int y) throws Exception;
    void pickComponentFromBookedComponents(Player player, int index) throws Exception;
    void placeComponent(Player player, int x, int y) throws Exception; //Place the handledComponent on the ShipBoard
    void throwComponent(Player player) throws Exception; //Put back the handledComponent on the grid
    void throwComponent(Player player, int gridX, int gridY) throws Exception; //Put back the handledComponent on the grid
    void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) throws Exception; //Will call: component.rotate()
    void rotateComponent(Player player, int x, int y, boolean clockwise) throws Exception; //Will call: component.rotate()
    void rotateComponent(Player player, boolean clockwise) throws Exception; //Will call: component.rotate()
    void rotateComponent(Player player, int nTimes, boolean clockwise) throws Exception; //Will call: component.rotate()
    void checkCardPile(Player player, PileDeck pileDeck) throws Exception; // check one of the piles in advance
    void moveHourglass(Player player) throws Exception; // check rules
    void finishAssembling(Player  player, int position) throws Exception; // sets terminated
    // will call for every player
    /*
    void checkShipStructure(Player player);
    void showSuggestions(Player player);
     */

    //SHIP_CHECKING
    void removeComponent(Player player, int x, int y) throws Exception; //removes and add to the slush pile
    void endChecking(Player player) throws Exception;
    void finishChecking(Player player) throws Exception;
    // if every player has finished checking, does:
    /*
    void setBatteries(Player player);
    */
    // goes to INHABITANTS_PLACING

    // INHABITANTS_PLACING
    void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception;
    void finishPlacingInhabitants(Player player) throws Exception;
    // if every player has finished placing, does:
    // go to DRAWING

    //USE_BOOKED_COMPONENT
    void useBookedComponent(Player player, ShipComponent bookedComponent, int x, int y) throws Exception;
    void declineToUseBookedComponent(Player player) throws Exception;
    void leaveGame(Player player) throws Exception; // the player can leave the game while being counted in the final ranking
    // when every player has decided, goes to DRAWING

    //DRAWING
    void getFirstCard(Player player) throws Exception; //Inside it does applyEffect()
    // then goes to ACTIVATE or TURN based on the card

    //ACTIVATE
    void acceptEnginePower(int x, int y) throws Exception;
    void declineEnginePower(int x, int y) throws Exception;
    void declineFirePower(int x, int y) throws Exception;
    void acceptFirePower(int x, int y) throws Exception;
    // goes to TURN after the needed number of activations (for all players)

    //TURN
    void acceptPaymentAndReward(Player player) throws Exception;
    void removeAstro(int x, int y) throws Exception;
    void decline(Player player) throws Exception;
    void accept(Player player) throws Exception;
    void stopEffect(Player player) throws Exception;
    void removeResources(int x, int y, ResourceType resourceType, int quantity) throws Exception;
    void addResources(int x, int y, ResourceType resourceType, int quantity) throws Exception;
    void choosePlanet(Player player, Planet planet) throws Exception;
    void removeBatteryFromComponent(int x, int y, Player player) throws Exception;
    void removeRare(int x, int y, int quantity) throws Exception;
    void rollShotDice(Player player, Dice dice) throws Exception;
    void declineShield(Player player) throws Exception;
    void activateShield(Player player, int x, int y) throws Exception;
    void rollMeteorDice(Player player, Dice dice) throws Exception;
    void activateDoubleCannon(Player player, int x, int y) throws Exception;
    void declineDoubleCannon(Player player) throws Exception;
    void acceptReward(Player player) throws Exception;
    void declineReward(Player player) throws Exception;
    void removeAnInhabitant(Player player, int x, int y) throws Exception;
    void applyEffect(Player player) throws Exception;

    // callable also from ACTIVATE //method of current card
    void removeBattery(int x, int y, Player player) throws Exception;

    // automatic function inside every method
    // checks the InternalState of the card, and if it is -1 goes to CHECK_TURN

    //CHECK_TURN it is not a state: it is a checker method in the game
    // automatic
    // check humans: if zero player leaves the game
    // check if dubbed , if yes player leaves the game
    // change current player
    // if last player, Stop effect and go to USE_BOOKED_COMPONENT
    // if cards are finished move to REWARD
    void checkTurn() throws Exception;

    //REWARD
    // every player has to declare the best.
    // calculate wich has more votes
    // set it as best
    // automatically do the other reward actions
    // set total reword for each player
    void chooseBestShip(Player player, Player playerWithBestShip) throws Exception;

    //END

}
