package it.polimi.ingsw.is25am09.Model;

import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

public interface GameInterface  {

    // IN THE BEGINNING: in waiting, assembling, ship_checking and inhabitants_placing it is possible to quit the game.
    void quitGame(Player player) ; // leaves the game without being in the final ranking

    //WAITING
    void addPlayer(String name) ;
    void startGame() ; // after checking goes to ASSEMBLING

    //ASSEMBLING
    // gridX and gridY are the coordinates of the grid of components
    // x, y are the coordinates of the grid of ShipBoard grid
    void setBookedComponent(Player player) ;// max 2
    void pickComponent(Player player) ; //Pick a random unflipped component from the grid
    void pickComponent(Player player, int gridX, int gridY) ; //Pick a specific component from the grid
    void pickComponentFromShipBoard(Player player, int x, int y) ;
    void pickComponentFromBookedComponents(Player player, int index) ;
    void placeComponent(Player player, int x, int y) ; //Place the handledComponent on the ShipBoard
    void throwComponent(Player player) ; //Put back the handledComponent on the grid
    void throwComponent(Player player, int gridX, int gridY) ; //Put back the handledComponent on the grid
    void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) ; //Will call: component.rotate()
    void rotateComponent(Player player, int x, int y, boolean clockwise) ; //Will call: component.rotate()
    void rotateComponent(Player player, boolean clockwise) ; //Will call: component.rotate()
    void rotateComponent(Player player, int nTimes, boolean clockwise) ; //Will call: component.rotate()
    void checkCardPile(Player player, int index) ; // check one of the piles in advance
    void moveHourglass(Player player) ; // check rules
    void finishAssembling(Player  player, int position) ; // sets terminated
    void finishAssembling() ; //terminate the state

    // will call for every player
    /*
    void checkShipStructure(Player player);
    void showSuggestions(Player player);
     */

    //SHIP_CHECKING
    void startChecking(Player player) ;
    void removeComponent(Player player, int x, int y) ; //removes and add to the slush pile
    void endChecking(Player player) ;

    // if every player has finished checking, does:
    /*
    void setBatteries(Player player);
    */
    // goes to INHABITANTS_PLACING

    // INHABITANTS_PLACING
    void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) ;
    void finishPlacingInhabitants(Player player) ;
    // if every player has finished placing, does:
    // go to DRAWING


    //DRAWING
    void getFirstCard(Player player) ; //Inside it does applyEffect()
    // then goes to ACTIVATE or TURN based on the card

    //ACTIVATE
    void acceptEnginePower(int x, int y, Player player) ;
    void declineEnginePower(int x, int y, Player player) ;
    void declineFirePower(int x, int y, Player player) ;
    void acceptFirePower(int x, int y, Player player) ;
    // goes to TURN after the needed number of activations (for all players)

    //TURN
    void acceptPaymentAndReward(Player player) ;
    void removeAstro(int x, int y, Player player) ;
    void decline(Player player) ;
    void accept(Player player) ;
    void stopEffect(Player player) ;
    void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) ;
    void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) ;
    void choosePlanet(Player player, int planetIndex) ;
    void removeBatteryFromComponent(int x, int y, Player player) ;
    void removeRare(int x, int y, int quantity, Player player) ;
    void rollShotDice(Player player, Dice dice) ;
    void declineShield(Player player) ;
    void activateShield(Player player, int x, int y) ;
    void rollMeteorDice(Player player, Dice dice) ;
    void activateDoubleCannon(Player player, int x, int y) ;
    void declineDoubleCannon(Player player) ;
    void acceptReward(Player player) ;
    void declineReward(Player player) ;
    void removeAnInhabitant(Player player, int x, int y) ;
    void applyEffect(Player player) ;

    // callable also from ACTIVATE //method of current card
    void removeBattery(int x, int y, Player player) ;

    // automatic function inside every method
    // checks the InternalState of the card, and if it is -1 goes to CHECK_TURN

    //CHECK_TURN it is not a state: it is a checker method in the game
    // automatic
    // check humans: if zero player leaves the game
    // check if dubbed , if yes player leaves the game
    // change current player
    // if last player, Stop effect and go to USE_BOOKED_COMPONENT
    // if cards are finished move to REWARD
    void checkTurn() ;

    //REWARD
    // every player has to declare the best.
    // calculate which has more votes
    // set it as best
    // automatically do the other reward actions
    // set total reword for each player
    void chooseBestShip(Player player, Player playerWithBestShip) ;

    //END

    //UTILITY METHODS
    int getNumberOfPlayers();

}
