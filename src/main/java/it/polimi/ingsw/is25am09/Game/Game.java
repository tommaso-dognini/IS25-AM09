package it.polimi.ingsw.is25am09.Game;

import it.polimi.ingsw.is25am09.Boards.BoardsLoader;
import it.polimi.ingsw.is25am09.Boards.FlightBoard;
import it.polimi.ingsw.is25am09.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Cards.CardLoader;
import it.polimi.ingsw.is25am09.Cards.Deck;
import it.polimi.ingsw.is25am09.PhysicalComponents.Rocket;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.ShipComponents.ShieldComponent;
import it.polimi.ingsw.is25am09.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.ShipComponents.ShipComponentLoader;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Game implements GameInterface{
    private final List<Player> players;
    private final Set<ShipComponent> flippedComponents;
    private final Set<ShipComponent> unFlippedComponents;
    private final Map<Player,ShipComponent> handledComponents;
    private final int gameLevel;
    private GameStatus status;
    private Player currentPlayer;
    private FlightBoard flightBoard;
    private Card currentCard;
    private final Deck deck;
    private Map<ResourceType, Integer> totalResourceMap;
    private Map<ResourceType, Integer> availableResourceMap;

    //Constructor
    public Game() {
        this.gameLevel = 2; // hard coded for now
        try {
            initGame();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Initializes the game loading FlightBoard, ShipComponents and Cards and resources
    private void initGame() throws Exception {
        // load json path
        String path = "src/src/data.json";
        try {
            // load cards
            CardLoader.loadCards(path, this);
            //load flight board
            BoardsLoader.loadFlightBoard(path, this);
            //load ShipComponents
            ShipComponentLoader.loadShipComponents(path,null);
            // load Physical components

        } catch (Exception e) {
            throw new Exception("Game loading failed! : "+ e);
        }
    }

    //---------------------------------
    // Methods exposed to the Controller


    // Adds a player to the game
    public void addPlayer(Player player) throws Exception {
        this.players.add(player);
    }

    
    public void startAssembling(){

    }
    // ---------------------------------
    // Game methods

    // Getter and Setter for currentPlayer
    public Player getCurrentPlayer() {
        return this.currentPlayer;
    }
    public void setCurrentPlayer(Player currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    // Getter and Setter for FlightBoard
    public FlightBoard getFlightBoard() {
        return this.flightBoard;
    }

    // Getter and setter for CurrentCard
    public Card getCurrentCard() {
        return this.currentCard;
    }
    public void setCurrentCard(Card currentCard) {
        this.currentCard = currentCard;
    }

    // Getter and Setter for GameStatus
    public GameStatus getStatus() {
        return this.status;
    }
    public void setStatus(GameStatus status) {
        this.status = status;
    }

    // Getter for gameLevel
    public int getGameLevel() {
        return this.gameLevel;
    }

    //Getter for players
    public List<Player> getPlayers() {
        return this.players;
    }

    // Getter for deck
    public Deck getDeck() {
        return this.deck;
    }

    // Getter for totalResourceMap
    public Map<ResourceType, Integer> getTotalResourceMap() {
        return this.totalResourceMap;
    }

    // Getter and Setter for availableResourceMap
    public Map<ResourceType, Integer> getAvailableResourceMap() {
        return this.availableResourceMap;
    }
    public int getAvailableResource(ResourceType resourceType) {
        return this.availableResourceMap.get(resourceType);
    }
    public int getTotalResource(ResourceType resourceType) {
        return this.totalResourceMap.get(resourceType);
    }
    public void addResources(ResourceType resourceType, int quantity) {
        this.availableResourceMap.put(resourceType, this.availableResourceMap.get(resourceType) + quantity);
    }
    public void removeResources(ResourceType resourceType, int quantity) {
        this.availableResourceMap.put(resourceType, this.availableResourceMap.get(resourceType) - quantity);

    }

    // Getter for flippedComponents
    public Set<ShipComponent> getFlippedComponents() {
        return this.flippedComponents;
    }

    // Getter for unFlippedComponents
    public Set<ShipComponent> getUnFlippedComponents() {
        return this.unFlippedComponents;
    }

    // Checks if there is a dubbed pleyer and if so, removes it from the game.
    public void checkOverlap(){
        for(Player player : players){
            if (player.getRocket().isDubbed(player.getRocket())){
                this.leaveGame(player);
            }
        }
    }

    public void setGameStatus(GameStatus gameStatus){
        this.status = gameStatus;
    }








}
