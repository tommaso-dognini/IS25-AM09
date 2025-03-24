package it.polimi.ingsw.is25am09.Game;

import it.polimi.ingsw.is25am09.Boards.AssemblingBoard;
import it.polimi.ingsw.is25am09.Boards.BoardsLoader;
import it.polimi.ingsw.is25am09.Boards.FlightBoard;
import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Cards.CardLoader;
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
    private State waitingState;
    private State assemblingState;
    private State shipCheckingState;
    private State inhabitantsPlacingState;
    private State drawingState;
    private State activateState;
    private State turnState;
    private State checkTurnState;
    private State rewardState;



    //--------------------------------------------------------
    // Constructors
    //--------------------------------------------------------

    public Game() {
        this.allPlayers = new ArrayList<>();
        this.totalResourceMap = new HashMap<>();
        this.availableResourceMap = new HashMap<>();
        this.playerRankingBeforeDrawing = new ArrayList<>();
        this.gameLevel = 2; // hard coded for now
        this.currentState = null;
        this.statesMap = new HashMap<>();
        try {
            initGame();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        this.internalState = 0;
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
            this.pileDecks = new PileDeck[4];
            this.pileDecks[0] = new PileDeck(new ArrayList<Card>(), this, false);
            this.pileDecks[1] = new PileDeck(new ArrayList<Card>(), this, true);
            this.pileDecks[2] = new PileDeck(new ArrayList<Card>(), this, true);
            this.pileDecks[3] = new PileDeck(new ArrayList<Card>(), this, true);
            this.pileDecks[0].loadPileDeck(this.deck, cardsToLoad);
            this.pileDecks[1].loadPileDeck(this.deck, cardsToLoad);
            this.pileDecks[2].loadPileDeck(this.deck, cardsToLoad);
            this.pileDecks[3].loadPileDeck(this.deck, cardsToLoad);
            //load flight board
            this.flightBoard= BoardsLoader.loadFlightBoard(path, this);
            //load ShipComponents into the assemblingBoard

            this.assemblingBoard = new AssemblingBoard(flightBoard, ShipComponentLoader.loadShipComponents(path));
            // load Physical components and total resources (then available resources = total)

            //load states
            this.waitingState = new WaitingState(this);
            this.assemblingState = new AssemblingState(this);
            this.shipCheckingState = new ShipCheckingState(this);
            this.inhabitantsPlacingState = new InhabitantsPlacingState(this);
            this.drawingState = new DrawingState(this);
            this.activateState = new ActivateState(this);
            this.turnState = new TurnState(this);
            this.checkTurnState = new CheckTurnState(this);
            this.rewardState = new RewardState(this);

            // load states map
            this.statesMap.put("WAITING", this.waitingState);
            this.statesMap.put("ASSEMBLING", this.assemblingState);
            this.statesMap.put("SHIP_CHECKING", this.shipCheckingState);
            this.statesMap.put("INHABITANTS_PLACING", this.inhabitantsPlacingState);
            this.statesMap.put("DRAWING", this.drawingState);
            this.statesMap.put("ACTIVATE", this.activateState);
            this.statesMap.put("TURN", this.turnState);
            this.statesMap.put("CHECK_TURN", this.checkTurnState);
            this.statesMap.put("REWARD", this.rewardState);

            // set state in waiting
            this.currentState = this.waitingState;

        } catch (Exception e) {
            throw new Exception("Game loading failed! : "+ e);
        }
    }

    //--------------------------------------------------------
    // FSM
    //--------------------------------------------------------

    // IN EVERY STATE
    // leaves the game without being in the final ranking
    public void quitGame(Player player) throws Exception {
        try{
            this.currentState.quitGame(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    // FROM DRAWING TO THE END
    // leaves the game and is in the final ranking
    public void leaveGame(Player player) throws Exception {
        try{
            this.currentState.quitGame(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    //WAITING
    public void addPlayer(String name) throws Exception{
        try{
            this.currentState.addPlayer(name);
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // after checking goes to ASSEMBLING
    public void startGame() throws Exception{
        try{
            this.currentState.startGame();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    //ASSEMBLING
    //will call: checkCardPile()
    public void checkCardPile(Player player, int i) throws Exception {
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
    public void setBookedComponent(Player player) throws Exception{
        try{
            this.currentState.setBookedComponent(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Pick a random unflipped component from the grid
    public void pickComponent(Player player) throws Exception{
        try{
            this.currentState.pickComponent(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Pick a specific component from the grid
    public void pickComponent(Player player, int gridX, int gridY) throws Exception{
        try{
            this.currentState.pickComponent(player, gridX, gridY);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void pickComponentFromShipBoard(Player player, int x, int y) throws Exception{
        try{
            this.currentState.pickComponentFromShipBoard(player, x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void pickComponentFromBookedComponents(Player player, int index) throws Exception {
        try {
            this.currentState.pickComponentFromBookedComponents(player, index);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Place the handledComponent on the ShipBoard
    public void placeComponent(Player player, int x, int y) throws Exception{
        try{
            this.currentState.placeComponent(player, x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Put back the handledComponent on the grid
    public void throwComponent(Player player) throws Exception{
        try{
            this.currentState.throwComponent(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Put back the handledComponent on the grid
    public void throwComponent(Player player, int gridX, int gridY) throws Exception{
        try{
            this.currentState.throwComponent(player, gridX, gridY);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Will call: component.rotate()
    public void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) throws Exception{
        try{
            this.currentState.rotateComponent(player, x, y, nTimes, clockwise);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Will call: component.rotate()
    public void rotateComponent(Player player, int x, int y, boolean clockwise) throws Exception{
        try{
            this.currentState.rotateComponent(player, x, y, clockwise);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Will call: component.rotate()
    public void rotateComponent(Player player, boolean clockwise) throws Exception{
        try{
            this.currentState.rotateComponent(player, clockwise);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    //Will call: component.rotate()
    public void rotateComponent(Player player, int nTimes, boolean clockwise) throws Exception{
        try {
            this.currentState.rotateComponent(player, nTimes, clockwise);
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // manca fase di controllo carte avventura in advance
    //.......

    // check rules
    public void moveHourglass(Player player) throws Exception{
        try {
            this.currentState.moveHourglass(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    // sets terminated
    public void finishAssembling(Player  player, int position) throws Exception{
        try {
            this.currentState.finishAssembling(player, position);
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // ends assembling state
    public void finishAssembling() throws Exception{
        try {
            this.currentState.finishAssembling();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // will call for every player
    /*
    public void checkShipStructure(Player player);
    public void showSuggestions(Player player);
     */

    //SHIP_CHECKING
    //removes and add to the slush pile
    public void removeComponent(Player player, int x, int y) throws Exception{
        try {
            this.currentState.removeComponent(player, x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void endChecking(Player player) throws Exception{
        try {
            this.currentState.endChecking(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void startChecking(Player player) throws Exception{
        try {
            this.currentState.startChecking(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    // if every player has finished checking, does:
    /*
    public void setBatteries(Player player);
    */
    // goes to INHABITANTS_PLACING

    // INHABITANTS_PLACING
    public void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception{
        try {
            this.currentState.placeInhabitant(player, inhabitantType, x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void finishPlacingInhabitants(Player player) throws Exception{
        try {
            this.currentState.finishPlacingInhabitants(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    // if every player has finished placing, does:
    // go to DRAWING
    

    //DRAWING
    //Inside it does applyEffect()
    public void getFirstCard(Player player) throws Exception{
        try {
            this.currentState.getFirstCard(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    // then goes to ACTIVATE or TURN based on the card

    //ACTIVATE
    public void acceptEnginePower(int x, int y) throws Exception{
        try{
            this.currentState.acceptEnginePower(x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void declineEnginePower(int x, int y) throws Exception{
        try{
            this.currentState.declineEnginePower(x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void declineFirePower(int x, int y) throws Exception{
        try{
            this.currentState.declineFirePower(x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void acceptFirePower(int x, int y) throws Exception{
        try{
            this.currentState.acceptFirePower(x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    // goes to TURN after the needed number of activations (for all players)

    //TURN
    public void acceptPaymentAndReward(Player player) throws Exception{
        try{
            this.currentState.acceptPaymentAndReward(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void removeAstro(int x, int y) throws Exception{
        try{
            this.currentState.removeAstro(x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void decline(Player player) throws Exception{
        try{
            this.currentState.decline(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void accept(Player player) throws Exception{
        try{
            this.currentState.accept(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void stopEffect(Player player) throws Exception{
        try{
            this.currentState.stopEffect(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void removeResources(int x, int y, ResourceType resourceType, int quantity) throws Exception{
        try {
            this.currentState.removeResources(x, y, resourceType, quantity);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void addResources(int x, int y, ResourceType resourceType, int quantity) throws Exception{
        try {
            this.currentState.addResources(x, y, resourceType, quantity);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void choosePlanet(Player player, int planetIndex) throws Exception{
        try {
            this.currentState.choosePlanet(player, planetIndex);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception{
        try {
            this.currentState.removeBatteryFromComponent(x, y, player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void removeRare(int x, int y, int quantity) throws Exception{
        try {
            this.currentState.removeRare(x, y, quantity);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void rollShotDice(Player player, Dice dice) throws Exception{
        try {
            this.currentState.rollShotDice(player, dice);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void declineShield(Player player) throws Exception{
        try {
            this.currentState.declineShield(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void activateShield(Player player, int x, int y) throws Exception{
        try {
            this.currentState.activateShield(player, x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void rollMeteorDice(Player player, Dice dice) throws Exception{
        try {
            this.currentState.rollMeteorDice(player, dice);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void activateDoubleCannon(Player player, int x, int y) throws Exception{
        try {
            this.currentState.activateDoubleCannon(player, x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void declineDoubleCannon(Player player) throws Exception{
        try {
            this.currentState.declineDoubleCannon(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void acceptReward(Player player) throws Exception{
        try {
            this.currentState.acceptReward(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void declineReward(Player player) throws Exception{
        try {
            this.currentState.declineReward(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void removeAnInhabitant(Player player, int x, int y) throws Exception{
        try {
            this.currentState.removeAnInhabitant(player, x, y);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    public void applyEffect(Player player) throws Exception{
        try {
            this.currentState.applyEffect(player);
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // callable also from ACTIVATE //method of current card
    public void removeBattery(int x, int y, Player player) throws Exception{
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
        if(this.currentCard!=null) {
            this.currentCard.resetFireOrEngine();
        }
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
            try {
                selected.addAnAstroDude(inhabitantType);
                if (inhabitantType == InhabitantsType.NORMAL) {
                    selected.addAnAstroDude(inhabitantType);
                }
            } catch (Exception e) {
                System.out.println(e);
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    public Player getCurrentPlayer() {
        return this.currentPlayer;
    }

    public AssemblingBoard getAssemblingBoard() {
        return this.assemblingBoard;
    }

    public FlightBoard getFlightBoard() {
        return this.flightBoard;
    }

    public List<Player> getPlayers() {
        return this.players;
    }

    public void setCurrentPlayer(Player player) {
        this.currentPlayer = player;
    }

    public Deck getDeck() {
        return this.deck;
    }

    public void setDeck(Deck deck) {
        this.deck = deck;
    }

    public Card getCurrentCard() {
        return this.currentCard;
    }

    public int getInternalState() {
        return this.internalState;
    }

    public void setInternalState(int i) {
        this.internalState = i;
    }

    public void addResources(ResourceType resourceType, int quantity) {
        this.availableResourceMap.put(resourceType, this.availableResourceMap.get(resourceType) - quantity);
    }

    public void removeResources(ResourceType resourceType, int quantity) throws Exception {
        if(this.availableResourceMap.get(resourceType)>=quantity){
            this.availableResourceMap.put(resourceType, this.availableResourceMap.get(resourceType) + quantity);
        } else {
            throw new Exception("Resource not available");
        }
    }

    public List<Player> getAllPlayers(){
        return this.allPlayers;
    }

    public Map<ResourceType, Integer> getAvailableResources() {
        return this.availableResourceMap;
    }

    public int getGameLevel() {
        return this.gameLevel;
    }

    public void setCurrentCard(Card card) {
        this.currentCard = card;
    }

    public List<Card> getPileCards(){
        List<Card> cards = new ArrayList<>();
        for(PileDeck pileDeck : this.pileDecks){
            cards.addAll(pileDeck.getCards());
        }
        return cards;
    }
}
