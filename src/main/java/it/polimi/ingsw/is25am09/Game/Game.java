package it.polimi.ingsw.is25am09.Game;

import it.polimi.ingsw.is25am09.Boards.AssemblingBoard;
import it.polimi.ingsw.is25am09.Boards.BoardsLoader;
import it.polimi.ingsw.is25am09.Boards.FlightBoard;
import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Cards.CardLoader;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Planet;
import it.polimi.ingsw.is25am09.Cards.Deck;
import it.polimi.ingsw.is25am09.Cards.PileDeck;
import it.polimi.ingsw.is25am09.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.*;

import java.util.*;

public class Game {
    private List<Player> players; //active players
    private List<Player> allPlayers; //all the players that took part
    private List<ShipComponent> flippedComponents;
    private List<ShipComponent> unFlippedComponents;
    private Map<Player,ShipComponent> handledComponents;
    private int internalState;
    private final int gameLevel;
    private State currentState;
    private Map<String, State> statesMap;
    private Player currentPlayer;
    private FlightBoard flightBoard;
    private AssemblingBoard assemblingBoard;
    private Card currentCard;
    private Deck deck;
    private PileDeck[] pileDecks;
    private Map<ResourceType, Integer> totalResourceMap;
    private Map<ResourceType, Integer> availableResourceMap;
    private List<Player> playerRankingBeforeDrawing;

    //--------------------------------------------------------
    // Constructors
    //--------------------------------------------------------

    public Game() {
        this.gameLevel = 2; // hard coded for now
        try {
            initGame();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        this.internalState = 0;
        this.currentState = null;
        this.statesMap = new HashMap<>();
        this.players = new ArrayList<>();
    }

    // Initializes the game loading FlightBoard, ShipComponents and Cards and resources
    private void initGame() throws Exception {
        // load json path
        String path = "src/data.json";
        try {
            // load cards
            this.deck = new Deck(CardLoader.loadCards(path, this), this);
            // load pile decks
            Map<Integer, Integer> cardsToLoad = new HashMap<>();
            if(gameLevel==2){
                cardsToLoad.put(1, 1);
                cardsToLoad.put(2, 2);
            }
            this.pileDecks = new PileDeck[3];
            this.pileDecks[0] = new PileDeck(new ArrayList<Card>(), this);
            this.pileDecks[1] = new PileDeck(new ArrayList<Card>(), this);
            this.pileDecks[2] = new PileDeck(new ArrayList<Card>(), this);
            this.pileDecks[0].loadPileDeck(this.deck, cardsToLoad);
            this.pileDecks[1].loadPileDeck(this.deck, cardsToLoad);
            this.pileDecks[2].loadPileDeck(this.deck, cardsToLoad);
            //load flight board
            this.flightBoard= BoardsLoader.loadFlightBoard(path, this);
            //load ShipComponents into the assemblingBoard
            this.assemblingBoard = new AssemblingBoard(flightBoard, ShipComponentLoader.loadShipComponents(path,null));
            // load Physical components and total resources (then available resources = total)


        } catch (Exception e) {
            throw new Exception("Game loading failed! : "+ e);
        }
    }

    //--------------------------------------------------------
    // FSM
    //--------------------------------------------------------

    // IN EVERY STATE
    // leaves the game without being in the final ranking
    void quitGame(Player player){
        try{
            this.currentState.quitGame(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    // FROM DRAWING TO THE END
    // leaves the game and is in the final ranking
    void leaveGame(Player player){
        try{
            this.currentState.quitGame(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    //WAITING
    void gameAddPlayer(String name) throws Exception{
        try{
            this.currentState.addPlayer(name);
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // after checking goes to ASSEMBLING
    void startGame() throws Exception{
        try{
            this.currentState.startGame();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    //ASSEMBLING
    //will call: checkCardPile()
    void checkCardPile(Player player, int i) throws Exception {
        if(i<1 || i>3){
            throw new Exception("Invalid pile index");
        }
        try {
            this.currentState.checkCardPile(player, this.pileDecks[i-1]);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    // gridX and gridY are the coordinates of the grid of components
    // x, y are the coordinates of the grid of ShipBoard grid
    // max 2
    void setBookedComponent(Player player) throws Exception{
        try{
            this.currentState.setBookedComponent(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Pick a random unflipped component from the grid
    void pickComponent(Player player) throws Exception{
        try{
            this.currentState.pickComponent(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Pick a specific component from the grid
    void pickComponent(Player player, int gridX, int gridY) throws Exception{
        try{
            this.currentState.pickComponent(player, gridX, gridY);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void pickComponentFromShipBoard(Player player, int x, int y) throws Exception{
        try{
            this.currentState.pickComponentFromShipBoard(player, x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void pickComponentFromBookedComponents(Player player, int index) throws Exception {
        try {
            this.currentState.pickComponentFromBookedComponents(player, index);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Place the handledComponent on the ShipBoard
    void placeComponent(Player player, int x, int y) throws Exception{
        try{
            this.currentState.placeComponent(player, x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Put back the handledComponent on the grid
    void throwComponent(Player player) throws Exception{
        try{
            this.currentState.throwComponent(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Put back the handledComponent on the grid
    void throwComponent(Player player, int gridX, int gridY) throws Exception{
        try{
            this.currentState.throwComponent(player, gridX, gridY);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Will call: component.rotate()
    void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) throws Exception{
        try{
            this.currentState.rotateComponent(player, x, y, nTimes, clockwise);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Will call: component.rotate()
    void rotateComponent(Player player, int x, int y, boolean clockwise) throws Exception{
        try{
            this.currentState.rotateComponent(player, x, y, clockwise);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Will call: component.rotate()
    void rotateComponent(Player player, boolean clockwise) throws Exception{
        try{
            this.currentState.rotateComponent(player, clockwise);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Will call: component.rotate()
    void rotateComponent(Player player, int nTimes, boolean clockwise) throws Exception{
        try {
            this.currentState.rotateComponent(player, nTimes, clockwise);
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // manca fase di controllo carte avventura in advance
    //.......

    // check rules
    void moveHourglass(Player player) throws Exception{
        try {
            this.currentState.moveHourglass(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    // sets terminated
    void finishAssembling(Player  player, int position) throws Exception{
        try {
            this.currentState.finishAssembling(player, position);
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // will call for every player
    /*
    void checkShipStructure(Player player);
    void showSuggestions(Player player);
     */

    //SHIP_CHECKING
    //removes and add to the slush pile
    void removeComponent(Player player, int x, int y) throws Exception{
        try {
            this.currentState.removeComponent(player, x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void endChecking(Player player) throws Exception{
        try {
            this.currentState.endChecking(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void finishChecking(Player player) throws Exception{
        try {
            this.currentState.finishChecking(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    // if every player has finished checking, does:
    /*
    void setBatteries(Player player);
    */
    // goes to INHABITANTS_PLACING

    // INHABITANTS_PLACING
    void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception{
        try {
            this.currentState.placeInhabitant(player, inhabitantType, x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void finishPlacingInhabitants(Player player) throws Exception{
        try {
            this.currentState.finishPlacingInhabitants(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    // if every player has finished placing, does:
    // go to DRAWING

    //USE_BOOKED_COMPONENT
    void useBookedComponent(Player player, ShipComponent bookedComponent, int x, int y) throws Exception{
        try {
            this.currentState.useBookedComponent(player, bookedComponent, x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void declineToUseBookedComponent(Player player) throws Exception{
        try {
            this.currentState.declineToUseBookedComponent(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    // when every player has decided, goes to DRAWING

    //DRAWING
    //Inside it does applyEffect()
    void getFirstCard() throws Exception{
        try {
            this.currentState.getFirstCard();
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    // then goes to ACTIVATE or TURN based on the card

    //ACTIVATE
    void acceptEnginePower(int x, int y) throws Exception{
        try{
            this.currentState.acceptEnginePower(x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void declineEnginePower(int x, int y) throws Exception{
        try{
            this.currentState.declineEnginePower(x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void declineFirePower(int x, int y) throws Exception{
        try{
            this.currentState.declineFirePower(x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void acceptFirePower(int x, int y) throws Exception{
        try{
            this.currentState.acceptFirePower(x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    // goes to TURN after the needed number of activations (for all players)

    //TURN
    void acceptPaymentAnReward(Player player) throws Exception{
        try{
            this.currentState.acceptPaymentAnReward(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void removeAstro(int x, int y) throws Exception{
        try{
            this.currentState.removeAstro(x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void decline(Player player) throws Exception{
        try{
            this.currentState.decline(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void accept(Player player) throws Exception{
        try{
            this.currentState.accept(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void stopEffect(Player player) throws Exception{
        try{
            this.currentState.stopEffect(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void removeResources(int x, int y, ResourceType resourceType, int quantity) throws Exception{
        try {
            this.currentState.removeResources(x, y, resourceType, quantity);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void addResources(int x, int y, ResourceType resourceType, int quantity) throws Exception{
        try {
            this.currentState.addResources(x, y, resourceType, quantity);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void choosePlanet(Player player, Planet planet) throws Exception{
        try {
            this.currentState.choosePlanet(player, planet);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void removeBatteryFromComponent(int x, int y, Player player) throws Exception{
        try {
            this.currentState.removeBatteryFromComponent(x, y, player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void removeRare(int x, int y, Player player) throws Exception{
        try {
            this.currentState.removeRare(x, y, player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void rollShotDice(Player player, Dice dice) throws Exception{
        try {
            this.currentState.rollShotDice(player, dice);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void declineShield(Player player) throws Exception{
        try {
            this.currentState.declineShield(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void activateShield(Player player, int x, int y) throws Exception{
        try {
            this.currentState.activateShield(player, x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void rollMeteorDice(Player player, Dice dice) throws Exception{
        try {
            this.currentState.rollMeteorDice(player, dice);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void activateDoubleCannon(Player player, int x, int y) throws Exception{
        try {
            this.currentState.activateDoubleCannon(player, x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void declineDoubleCannon(Player player) throws Exception{
        try {
            this.currentState.declineDoubleCannon(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void acceptReward(Player player) throws Exception{
        try {
            this.currentState.acceptReward(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void declineReward(Player player) throws Exception{
        try {
            this.currentState.declineReward(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void removeAnInhabitant(Player player, int x, int y) throws Exception{
        try {
            this.currentState.removeAnInhabitant(player, x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    void applyEffect(Player player) throws Exception{
        try {
            this.currentState.applyEffect(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // callable also from ACTIVATE //method of current card
    void removeBattery(int x, int y, Player player) throws Exception{
        try {
            this.currentState.removeBattery(x, y, player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // automatic function inside every method
    // checks the InternalState of the card, and if it is -1 goes to CHECK_TURN

    //CHECK_TURN it is not a state: it is a checker method in the game
    // automatic
    // change current player
    // if last player, Stop effect and go to USE_BOOKED_COMPONENT
    // if cards are finished move to REWARD

    public void checkTurn() throws Exception{
        try {
            this.currentState.checkTurn();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    //REWARD


    //END



    // ----------------------------------------------------
    // Game methods
    // ----------------------------------------------------
    public void setPlayerRankingBeforeDrawing(List<Player> list){
        this.playerRankingBeforeDrawing = list;
    }

    public List<Player> getPlayerRankingBeforeDrawing(){
        return this.playerRankingBeforeDrawing;
    }

    public void setState(State state) {
        this.currentState = state;
        this.internalState = 0;
    }
    public State getState() {
        return this.currentState;
    }
    public Map<String, State> getStatesMap() {
        return this.statesMap;
    }

    public void gameLeaveGame(Player player) {
        this.players.remove(player);
        this.flightBoard.removeRocket(player.getRocket());
    }
    public void gameQuitGame(Player player) {
        this.players.remove(player);
        this.allPlayers.remove(player);
    }
    public void gameAddPlayer(Player player) {
        this.players.add(player);
        this.allPlayers.add(player);
    }

    public void gamePlaceInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception{
        ShipComponent selected;
        try {
            selected = player.getShipBoard().getComponent(x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }
        try {
            selected.addAnAstroDude(inhabitantType);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }
}
