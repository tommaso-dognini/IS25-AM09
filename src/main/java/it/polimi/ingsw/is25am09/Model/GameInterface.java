package it.polimi.ingsw.is25am09.Model;

import it.polimi.ingsw.is25am09.Model.Game.ObserverManager;
import it.polimi.ingsw.is25am09.Model.Game.State;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

import java.util.List;
import java.util.Map;

public interface GameInterface  {

    // IN THE BEGINNING: in waiting, assembling, ship_checking and inhabitants_placing it is possible to quit the game.
    void quitGame(Player player) ; // leaves the game without being in the final ranking
    void leaveGame(Player player) ; // leaves the game and is considered in the final ranking

    //WAITING
    void addPlayer(String name);
    void startGame(); // after checking goes to ASSEMBLING

    //ASSEMBLING
    // gridX and gridY are the coordinates of the grid of components
    // x, y are the coordinates of the grid of ShipBoard grid

    /**
     * <p>Put player's handled tile in the Booked Pile in the <b>assembling</b> phase</p>
     * @param player The player calling the method
     *               <br>
     * <p>Update the view with the error occurred if something goes wrong</p>
     */
    void setBookedComponent(Player player) ;// max 2
    /**
     * <p>Pick a random unflipped component and put it into player's hand in the <b>assembling</b> phase</p>
     * @param player The player calling the method
     *               <br>
     * <p>Update the view with the error occurred if something goes wrong</p>
     */
    void pickComponent(Player player) ; //Pick a random unflipped component from the grid
    /**
     * <p>Pick a component from the flipped Grid and put it into player's hand in the <b>assembling</b> phase</p>
     * @param player The player calling the method
     * @param gridX The x coordinate on the grid
     * @param gridY The y coordinate on the grid
     *              <br>
     * <p>Update the view with the error occurred if something goes wrong</p>
     */
    void pickComponent(Player player, int gridX, int gridY) ; //Pick a specific component from the grid
    /**
     * <p>Pick a component from player's ShipBoard and put it into his hand in the <b>assembling</b> phase</p>
     * @param player The player calling the method
     * @param x The x coordinate on the ShipBoard
     * @param y The y coordinate on the ShipBoard
     *          <br>
     * <p>Update the view with the error occurred if something goes wrong</p>
     */
    void pickComponentFromShipBoard(Player player, int x, int y) ;
    /**
     * <p>Pick a component from player's Booked Pile and put it into his hand in the <b>assembling</b> phase</p>
     * @param player The player calling the method
     * @param index The index of the component in the Booked Pile
     *              <br>
     * <p>Update the view with the error occurred if something goes wrong</p>
     */
    void pickComponentFromBookedComponents(Player player, int index) ;
    /**
     * <p>Place player's handled tile on his ShipBoard in the <b>assembling</b> phase</p>
     * @param player The player calling the method
     * @param x The x coordinate on the ShipBoard
     * @param y The y coordinate on the ShipBoard
     *          <br>
     * <p>Update the view with the error occurred if something goes wrong</p>
     */
    void placeComponent(Player player, int x, int y) ; //Place the handledComponent on the ShipBoard
    /**
     * <p>Put player's handled tile on the flipped grid in the <b>assembling</b> phase</p>
     * @param player The player calling the method
     *              <br>
     * <p>Update the view with the error occurred if something goes wrong</p>
     */
    void throwComponent(Player player) ; //Put back the handledComponent on the grid
    /**
     * <p>Put player's handled tile on the flipped grid in the <b>assembling</b> phase</p>
     * @param player The player calling the method
     * @param gridX The x coordinate on the grid
     * @param gridY The y coordinate on the grid
     *              <br>
     * <p>Update the view with the error occurred if something goes wrong</p>
     */
    void throwComponent(Player player, int gridX, int gridY) ; //Put back the handledComponent on the grid
    /**
     * <p>Rotate n times the selected component on player's ShipBoard in the <b>assembling</b> phase</p>
     * @param player The player calling the method
     * @param x The x coordinate on the ShipBoard
     * @param y The y coordinate on the ShipBoard
     * @param nTimes The number of times to rotate the component
     * @param clockwise true->clockwise, false->counterclockwise
     *          <br>
     * <p>Update the view with the error occurred if something goes wrong</p>
     */
    void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) ; //Will call: component.rotate()
    /**
     * <p>Rotate the selected component on player's ShipBoard in the <b>assembling</b> phase</p>
     * @param player The player calling the method
     * @param x The x coordinate on the ShipBoard
     * @param y The y coordinate on the ShipBoard
     * @param clockwise true->clockwise, false->counterclockwise
     *          <br>
     * <p>Update the view with the error occurred if something goes wrong</p>
     */
    void rotateComponent(Player player, int x, int y, boolean clockwise) ; //Will call: component.rotate()
    /**
     * <p>Rotate player's handled tile in the <b>assembling</b> phase</p>
     * @param player The player calling the method
     * @param clockwise true->clockwise, false->counterclockwise
     *          <br>
     * <p>Update the view with the error occurred if something goes wrong</p>
     */
    void rotateComponent(Player player, boolean clockwise) ; //Will call: component.rotate()
    /**
     * <p>Rotate n times player's handled tile in the <b>assembling</b> phase</p>
     * @param player The player calling the method
     * @param nTimes The number of times to rotate the component
     * @param clockwise true->clockwise, false->counterclockwise
     *          <br>
     * <p>Update the view with the error occurred if something goes wrong</p>
     */
    void rotateComponent(Player player, int nTimes, boolean clockwise) ; //Will call: component.rotate()
    /**
     * <p>Check one of the piles in the <b>assembling</b> phase</p>
     * @param player The player calling the method
     * @param index The index of the card pile to check (2, 3 or 4 are visible)
     *              <br>
     * <p>Update the view with the error occurred if something goes wrong</p>
     */
    void checkCardPile(Player player, int index) ; // check one of the piles in advance
    /**
     * <p>Move the hourglass in the <b>assembling</b> phase</p>
     * @param player The player calling the method
     *          <br>
     * <p>Update the view with the error occurred if something goes wrong</p>
     */
    void moveHourglass(Player player) ; // check rules
    /**
     * <p>Ends player's assembling phase in the <b>assembling</b> phase</p>
     * @param player The player calling the method
     * @param position Player's starting position
     *          <br>
     * <p>Update the view with the error occurred if something goes wrong</p>
     */
    void finishAssembling(Player  player, int position) ; // sets terminated
    /**
     * <p>Ends the assembling phase in the <b>assembling</b> phase</p>
     *          <br>
     * <p>Update the view with the error occurred if something goes wrong</p>
     */
    void finishAssembling() ; //terminate the state

    // will call for every player
    /*
    void checkShipStructure(Player player);
    void showSuggestions(Player player);
     */

    //SHIP_CHECKING
    //void startChecking(Player player) ;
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
    int getNumHourGlassPositions();
    int getHourGlassPosition();
    void startWaitingTimer();

    Player getPlayerByName(String name) ;

    // solo per controller e gestione multipartita, non esposti al client

    ObserverManager getObserverManager();

    State getState() ;

    List<Player> getPlayers();

    List<Player> getDisconnectedPlayers();

    void gameQuitGame(Player disconnectedPlayer);

    void continueGame(Player player);
}

