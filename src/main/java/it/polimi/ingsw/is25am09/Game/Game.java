package it.polimi.ingsw.is25am09.Game;

import it.polimi.ingsw.is25am09.Boards.BoardsLoader;
import it.polimi.ingsw.is25am09.Boards.FlightBoard;
import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Cards.CardLoader;
import it.polimi.ingsw.is25am09.Cards.Deck;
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
    private Card currentCard;
    private Deck deck;
    private Map<ResourceType, Integer> totalResourceMap;
    private Map<ResourceType, Integer> availableResourceMap;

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
        this.handledComponents = new HashMap<Player,ShipComponent>();
        this.internalState = 0;
        this.currentState = null;
        this.statesMap = new HashMap<>();
        this.players = new ArrayList<>();
        this.flippedComponents = new ArrayList<>();
    }

    // Initializes the game loading FlightBoard, ShipComponents and Cards and resources
    private void initGame() throws Exception {
        // load json path
        String path = "src/data.json";
        try {
            // load cards
            this.deck = new Deck(CardLoader.loadCards(path, this), this);
            //load flight board
            this.flightBoard= BoardsLoader.loadFlightBoard(path, this);
            //load ShipComponents
            this.unFlippedComponents = ShipComponentLoader.loadShipComponents(path,null);
            // load Physical components and total resources (then available resources = total)


        } catch (Exception e) {
            throw new Exception("Game loading failed! : "+ e);
        }
    }

    //--------------------------------------------------------
    // FSM
    //--------------------------------------------------------











    // ----------------------------------------------------
    // Game methods
    // ----------------------------------------------------
    public void setState(State state) {
        this.currentState = state;
    }
    public State getState() {
        return this.currentState;
    }
    public Map<String, State> getStatesMap() {
        return this.statesMap;
    }

    public void leaveGame (Player player) {
        this.players.remove(player);
    }
    public void quitGame (Player player) {
        this.players.remove(player);
        this.allPlayers.remove(player);
    }



    public void addPlayer (Player player) {
        this.players.add(player);
        this.allPlayers.add(player);
    }

    // Getter and Setter for currentPlayer
    public Player getCurrentPlayer () {
        return this.currentPlayer;
    }
    public void setCurrentPlayer (Player currentPlayer){
        this.currentPlayer = currentPlayer;
    }

    // Getter and Setter for FlightBoard
    public FlightBoard getFlightBoard () {
        return this.flightBoard;
    }

    // Getter and setter for CurrentCard
    public Card getCurrentCard () {
        return this.currentCard;
    }
    public void setCurrentCard (Card currentCard){
        this.currentCard = currentCard;
    }

    // Getter and Setter for GameStatus
    public GameStatus getStatus () {
        return this.status;
    }
    public void setStatus (GameStatus status){
        this.status = status;
    }

    // Getter for gameLevel
    public int getGameLevel () {
        return this.gameLevel;
    }

    //Getter for players
    public List<Player> getPlayers () {
        return this.players;
    }

    // Getter for deck
    public Deck getDeck () {
        return this.deck;
    }
    public Map<ResourceType, Integer> getAvailableResourceMap () {
            return this.availableResourceMap;
    }
    public int getAvailableResource (ResourceType resourceType){
        return this.availableResourceMap.get(resourceType);
    }
    public int getTotalResource (ResourceType resourceType){
        return this.totalResourceMap.get(resourceType);
    }

    public void addResources (ResourceType resourceType,int quantity){
        this.availableResourceMap.put(resourceType, this.availableResourceMap.get(resourceType) + quantity);
    }
    public void removeResources (ResourceType resourceType,int quantity){
        this.availableResourceMap.put(resourceType, this.availableResourceMap.get(resourceType) - quantity);
    }

    // Getter for flippedComponents
    public List<ShipComponent> getFlippedComponents () {
        return this.flippedComponents;
    }

    // Getter for unFlippedComponents
    public List<ShipComponent> getUnFlippedComponents () {
        return this.unFlippedComponents;
    }

    // Checks if there is a dubbed pleyer and if so, removes it from the game.
    public void checkOverlap () {
        for (Player player : players) {
            try {
                if (player.getRocket().isDubbed(player.getRocket())) {
                    this.leaveGame(player);
                }
            } catch (Exception e) {
                throw new RuntimeException("error checking for overlap");
            }
        }
    }

    public void setGameStatus (GameStatus gameStatus){
        this.internalState = 0;
        this.status = gameStatus;
    }

    public void setInternalState (int internalState){
        this.internalState = internalState;
    }

    public int getInternalState () {
        return this.internalState;
    }


}
