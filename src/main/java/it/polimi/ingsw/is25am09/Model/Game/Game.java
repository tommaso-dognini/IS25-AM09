package it.polimi.ingsw.is25am09.Model.Game;

/**
 * The {@code Game} class represents the main controller for the game logic and state management.
 * <p>
 * This class is responsible for:
 * <ul>
 *   <li>Managing the overall game state and transitions between different phases.</li>
 *   <li>Coordinating player actions and enforcing game rules.</li>
 *   <li>Handling the deck, boards, players, and all core game components.</li>
 *   <li>Providing methods for state transitions, player management, and game progression.</li>
 * </ul>
 * <p>
 * The class interacts with various model components and delegates specific responsibilities to state classes.
 *
 * @see it.polimi.ingsw.is25am09.Model.Player.Player
 * @see it.polimi.ingsw.is25am09.Model.Cards.Deck
 * @see it.polimi.ingsw.is25am09.Model.Boards.ShipBoard
 * @see it.polimi.ingsw.is25am09.Model.Game.State
 */
import com.fasterxml.jackson.annotation.JsonManagedReference;
import it.polimi.ingsw.is25am09.Model.Boards.AssemblingBoard;
import it.polimi.ingsw.is25am09.Model.Boards.BoardsLoader;
import it.polimi.ingsw.is25am09.Model.Boards.FlightBoard;
import it.polimi.ingsw.is25am09.Model.Cards.*;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.*;
import it.polimi.ingsw.is25am09.Model.Cards.CardLoader;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.Model.Cards.Deck;
import it.polimi.ingsw.is25am09.Model.Cards.PileDeck;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.HourGlass;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.*;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Server.GameManager;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

public class Game implements GameInterface, Serializable {
    // ----------------------------------------------------
    // Constants
    private static final int HOURGLASS_TIME = 6;
    private static final int LOBBY_TIME = 3; // 20 seconds
    private static final int LAST_PLAYER_TIMEOUT = 30;

    // ----------------------------------------------------
    // Attributes
    @JsonManagedReference("game-players")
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
    private State leaveState;
    private State drawingState;
    private State activateState;
    private State turnState;
    private State checkTurnState;
    private State rewardState;
    private final ObserverManager observerManager;
    private final String gameId;
    private final GameManager gameManager;

    private List<Player> disconnectedPlayers;
    private Map<String, Integer> disconnectedPlayersPositions;
    private Map<String, Integer> disconnectedPlayersLaps;
    private Thread lastPlayerTimer;
    private volatile boolean lastPlayerTimerActive = false;



    //--------------------------------------------------------
    // Constructors
    //--------------------------------------------------------

    /**
     * Constructs a new Game instance with the specified game ID and game manager.
     * Initializes all game resources, boards, decks, and states.
     *
     * @param gameId the unique identifier for this game
     * @param gameManager the manager responsible for this game instance
     */
    public Game(String gameId, GameManager gameManager) {
        this.allPlayers = new ArrayList<>();
        this.disconnectedPlayers = new ArrayList<>();
        this.disconnectedPlayersPositions = new HashMap<>();
        this.disconnectedPlayersLaps = new HashMap<>();
        this.totalResourceMap = new HashMap<>();
        this.totalResourceMap.put(ResourceType.RED, 12);
        this.totalResourceMap.put(ResourceType.BLUE, 14);
        this.totalResourceMap.put(ResourceType.GREEN, 13);
        this.totalResourceMap.put(ResourceType.YELLOW, 17);

        this.availableResourceMap = new HashMap<>();
        this.availableResourceMap.put(ResourceType.RED, 12);
        this.availableResourceMap.put(ResourceType.BLUE, 14);
        this.availableResourceMap.put(ResourceType.GREEN, 13);
        this.availableResourceMap.put(ResourceType.YELLOW, 17);

        this.playerRankingBeforeDrawing = new ArrayList<>();
        this.gameLevel = 2; // hard coded for now
        this.currentState = null;
        this.statesMap = new HashMap<>();
        this.gameId = gameId;
        try {
            initGame();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        this.internalState = 0;
        this.players = new ArrayList<>();

        this.gameManager = gameManager;

        this.observerManager = new ObserverManager(this, this.gameId);
    }

    /**
     * Returns the GameManager associated with this game.
     * @return the GameManager instance
     */
    public GameManager getGameManager() {
        return this.gameManager;
    }

    /**
     * Returns the unique game ID.
     * @return the game ID string
     */
    public String getGameId(){
        return this.gameId;
    }

    /**
     * Initializes the game by loading boards, cards, decks, resources, and states.
     * Sets up the initial state and all state transitions.
     *
     * @throws Exception if any resource or component fails to load
     */
    private void initGame() throws Exception {
        // load json path
        String path = "src/data.json";
        try {
            // load cards

            // -------------------------------------------TESTING-------------------------------------------------------

            // ---variables---
//            Map<ResourceType, Integer> map4 = new HashMap();
//            map4.put(ResourceType.RED, 3);
//            map4.put(ResourceType.BLUE, 3);
//            map4.put(ResourceType.GREEN, 1);
//            map4.put(ResourceType.YELLOW, 1);
//
//            List<Meteor> meteors = new ArrayList<>();
//            Meteor met1;
//            Meteor met2;
//            Meteor met3;
//            met1 = new Meteor(0, Side.NORTH);
//            // ...new meteors...
//            meteors.add(met1);
//
//            List<Shot> shots = new ArrayList<>();
//            Shot shot1;
//            Shot shot2;
//            Shot shot3;
//            shot1 = new Shot(0, Side.NORTH);
//            // ...new shots...
//            shots.add(shot1);
//
//            Map<ResourceType, Integer> rewardMap = new HashMap<>();
//            rewardMap.put(ResourceType.BLUE, 0);
//            rewardMap.put(ResourceType.RED, 0);
//            rewardMap.put(ResourceType.GREEN, 0);
//            rewardMap.put(ResourceType.YELLOW, 0);
//
//            WarZoneLine[] warZoneLines = new WarZoneLine[] {
//                    WarZoneLine.LESSCREWMAN,
//                    WarZoneLine.LESSENGINEPOWER,
//                    WarZoneLine.LESSFIREPOWER,
//                    WarZoneLine.LESSFIREPOWER
//            };
//            PenaltyLine[] penaltyLines = new PenaltyLine[] {
//                    PenaltyLine.DAYLOSS,
//                    PenaltyLine.CREWLOSS,
//                    PenaltyLine.RESOURCESLOSS,
//                    PenaltyLine.SHOT
//            };
//            int[] penaltyValues = new int[] {5, 2, 3, 0};
//            // ---End variables---
//
//            Card abandonedShipCard = new AbandonedShipCard("AbandonedShip", 2, true, this, 2, 3, 3);
//            Card abandonedStationCard = new AbandonedStationCard("AbandonedStation", 2, true, this, 2, 3, map4);
//            Card epidemyCard = new EpidemyCard("Epidemy", 2, true, this, 1);
//            Card meteorShowerCard = new MeteorShowerCard("MeteorShower", 3, false, this, 2, meteors);
//            Card openSpaceCard = new OpenSpaceCard("OpenSpace", 2, true, this, 1);
//            Card piratesCard = new PiratesCard("Pirates", 3, false, this, 2, 5, 6, shots);
//            Card planetsCard = new PlanetsCard("Planets", 2, true, this, 1);
//            Card slaversCard = new SlaversCard("Slavers", 3, false, this, 2, 5, 6, 1);
//            Card smugglersCard = new SmugglersCard("Smugglers", 2, true, this, 1, 5, 4, rewardMap);
//            Card starDustCard = new StarDustCard("StarDust", 2, true, this, 1);
//            Card warZoneCard = new WarZoneCard("WarZone", 2, true, this, 1,
//                    warZoneLines, penaltyLines, penaltyValues, shots);
//
//            List<Card> carte = new ArrayList<>();
//            carte.add(abandonedShipCard);
//            carte.add(abandonedStationCard);
//            carte.add(epidemyCard);
//            carte.add(meteorShowerCard);
//            carte.add(openSpaceCard);
//            carte.add(piratesCard);
//            carte.add(planetsCard);
//            carte.add(slaversCard);
//            carte.add(smugglersCard);
//            carte.add(starDustCard);
//            carte.add(warZoneCard);
//            this.deck = new Deck(carte, this);
            // -------------------------------------------END TESTING-------------------------------------------------------



            //* ---------------------------------SHADOWED ONLY FOR TESTING'S PURPOSE-----------------------------------------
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
            //------------------------------------------------------------------------------------------------*/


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
            this.leaveState = new LeaveState(this);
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
            this.statesMap.put("LEAVE", this.leaveState);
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
    public void quitGame(Player player)  {
        try{
            this.currentState.quitGame(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    public void leaveGame(Player player)  {
        try{
            this.currentState.leaveGame(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    // NEW: Find a disconnected player by name
    private Player findDisconnectedPlayer(String name) {
        return disconnectedPlayers.stream()
                .filter(player -> player.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    // NEW: Handle player reconnection
    public void reconnectPlayer(Player player) {
        // Remove from disconnected and add back to active and all players
        disconnectedPlayers.remove(player);
        players.add(player);
        allPlayers.add(player);

// NEW: Restore rocket position and lap
        String playerName = player.getName();
        if (disconnectedPlayersPositions.containsKey(playerName) && disconnectedPlayersLaps.containsKey(playerName)) {
            try {
                int savedPosition = disconnectedPlayersPositions.get(playerName);
                int savedLap = disconnectedPlayersLaps.get(playerName);

                // Reset rocket lap to saved value
                player.getRocket().increaseLap(savedLap - player.getRocket().getLap());

                // Try to put rocket back at saved position
                this.flightBoard.placeRocketAtPosition(player.getRocket(), savedPosition);

                // Clean up saved data
                disconnectedPlayersPositions.remove(playerName);
                disconnectedPlayersLaps.remove(playerName);

            } catch (Exception e) {
                System.err.println("Could not restore exact position for " + playerName + ": " + e.getMessage());

                // Fallback 1: Try to find nearest free position
                try {
                    int savedPosition = disconnectedPlayersPositions.get(playerName);
                    List<Integer> freePositions = this.flightBoard.getFreePositions();

                    if (!freePositions.isEmpty()) {
                        // Find closest free position to saved position
                        int closestPosition = freePositions.stream()
                                .min((p1, p2) -> Integer.compare(
                                        Math.abs(p1 - savedPosition),
                                        Math.abs(p2 - savedPosition)))
                                .orElse(freePositions.get(0));

                        this.flightBoard.placeRocketAtPosition(player.getRocket(), closestPosition);
                        System.out.println("Placed " + playerName + " at position " + closestPosition + " (closest to original " + savedPosition + ")");
                    }

                    // Clean up saved data
                    disconnectedPlayersPositions.remove(playerName);
                    disconnectedPlayersLaps.remove(playerName);

                } catch (Exception fallbackException) {
                    System.err.println("Complete failure restoring " + playerName + ": " + fallbackException.getMessage());
                }
            }
        } else {
            // No saved position, put in first available starting position
            this.flightBoard.initRocketPositions(player.getRocket());
        }

        List<String> playersName = players.stream().map(Player::getName).collect(Collectors.toList());
        List<String> allPlayersName = allPlayers.stream().map(Player::getName).collect(Collectors.toList());

        GameUpdateMessage update = createUpdateWithBuilder(
                "PLAYER_RECONNECTED",
                player.getName() + " has reconnected to the game",
                true,
                null,
                message -> {
                    message.addModelUpdate("players", playersName);
                    message.addModelUpdate("all_players", allPlayersName);
                    message.addModelUpdate("flightboard_positions", this.flightBoard.getRocketsPositionsView());
                }
        );
        sendModelUpdate(update);

        sendGameStateToPlayer(player);

        checkLastPlayerTimer();
        System.out.println("Player " + player.getName() + " has reconnected to game " + gameId);
    }

    /**
     * Sends the complete game state to a reconnected player, including their ship board and other players' boards.
     *
     * @param player the player to execute the state to
     */
    private void sendGameStateToPlayer(Player player) {
        Map<String, Object> shipBoardData = shipBoardToMap(player.getShipBoard());
        Map<String, Map<String, Object>> otherShipBoards = new HashMap<>();
        players.stream()
                .filter(p -> p!=player)
                .forEach(p -> otherShipBoards.put(p.getName(), shipBoardToMap(p.getShipBoard())));
        GameUpdateMessage shipBoardUpdate = createUpdateWithBuilder(
                "SHIP_BOARD_RECONNECT",
                "Your ship board after reconnection",
                false,
                player.getName(),
                message -> {
                    message.addModelUpdate("your_ship_board", shipBoardData);
                    message.addModelUpdate("your_booked_components", serializeBookedComponents(player.getShipBoard().getBookedComponents()));
                    message.addModelUpdate("your_handled_component", serializeHandledComponent(player.getHandledComponent()));
                    message.addModelUpdate("other_ship_boards", otherShipBoards);
                }
        );
        sendModelUpdate(shipBoardUpdate);

        if ("ASSEMBLING".equals(observerManager.stateToString(this.getState()))) {
            updateAssemblingBoard();
        }
        if (currentCard != null) {
            updateCardParameters(currentCard);
        }
    }

    /**
     * Returns a list of currently disconnected players.
     *
     * @return a list of disconnected Player objects
     */
    @Override
    public List<Player> getDisconnectedPlayers() {
        return new ArrayList<>(disconnectedPlayers);
    }

    /**
     * Checks if a player with the given name is currently disconnected.
     *
     * @param playerName the name of the player
     * @return true if the player is disconnected, false otherwise
     */
    public boolean isPlayerDisconnected(String playerName) {
        return disconnectedPlayers.stream().anyMatch(p -> p.getName().equals(playerName));
    }

    /**
     * Starts the timer for the last player in the game, handling automatic shutdown if no one reconnects.
     */
    private void startLastPlayerTimer() {
        // Ferma eventuali timer precedenti
        stopLastPlayerTimer();

        lastPlayerTimerActive = true;

        lastPlayerTimer = new Thread(() -> {
            try {
                for (int i = LAST_PLAYER_TIMEOUT; i > 0 && lastPlayerTimerActive; i--) {
                    final int secondsLeft = i;

                    // Invia aggiornamento ogni 10 secondi o negli ultimi 5
                    if (i % 10 == 0 || i <= 5) {
                        // RIMUOVI Platform.runLater() - siamo già in un thread separato
                        int disconnectedCount = disconnectedPlayers.size();
                        int totalPlayersInGame = allPlayers.size();
                        sendConfirmBroadcast("⏰ Only " + totalPlayersInGame + " player(s) left in game! " +
                                disconnectedCount + " player(s) disconnected. " +
                                "Game will end in " + secondsLeft + " seconds if no one reconnects...");
                    }

                    Thread.sleep(1000);

                    // Controlla se cambiano le condizioni
                    if (allPlayers.size() > 1 || disconnectedPlayers.size() == 0) {
                        lastPlayerTimerActive = false;
                        // RIMUOVI Platform.runLater()
                        if (allPlayers.size() > 1) {
                            sendConfirmBroadcast("✅ Multiple players in game! Game continues...");
                        } else {
                            sendConfirmBroadcast("✅ No more disconnected players. Game continues...");
                        }
                        return;
                    }
                }

                // Timer scaduto
                if (lastPlayerTimerActive) {
                    // RIMUOVI Platform.runLater()
                    if(!currentState.equals(getStatesMap().get("WAITING")) && !currentState.equals(getStatesMap().get("ASSEMBLING")) &&
                            !currentState.equals(getStatesMap().get("SHIP_CHECKING")) && !currentState.equals(getStatesMap().get("INHABITANTS_PLACING")))
                    {
                        sendConfirmBroadcast("⏰ Timer expired! Quitting game...");
                        this.shutdownGame();
                    }
                    else {
                        sendConfirmBroadcast("⏰ Timer expired! Moving to final ranking...");
                        setState(getStatesMap().get("REWARD"));
                        observerManager.updateAllStates();
                    }
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Last player timer interrupted");
            } finally {
                lastPlayerTimerActive = false;
            }
        });

        lastPlayerTimer.setDaemon(true);
        lastPlayerTimer.setName("LastPlayerTimer");
        lastPlayerTimer.start();

        System.out.println("Last player timer started: " + LAST_PLAYER_TIMEOUT + " seconds");
    }

    // Metodo per fermare il timer
    private void stopLastPlayerTimer() {
        lastPlayerTimerActive = false;

        if (lastPlayerTimer != null && lastPlayerTimer.isAlive()) {
            lastPlayerTimer.interrupt();
            try {
                lastPlayerTimer.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // Metodo per controllare se è necessario avviare/fermare il timer
    private void checkLastPlayerTimer() {
        // Il timer si avvia SOLO quando:
        // 1. Solo 1 player può vincere (allPlayers.size() == 1)
        // 2. Ci sono player disconnessi che potrebbero riconnettersi (disconnectedPlayers.size() > 0)

        if (allPlayers.size() == 1 && disconnectedPlayers.size() > 0 && !lastPlayerTimerActive) {
            String lastPlayerName = allPlayers.get(0).getName();
            sendConfirmBroadcast("⚠️ Only " + lastPlayerName + " remains in the game! " +
                    disconnectedPlayers.size() + " player(s) disconnected. " +
                    "Starting " + LAST_PLAYER_TIMEOUT + " second timer...");
            startLastPlayerTimer();
        }
        // Il timer si ferma quando:
        // 1. Più di un player può vincere (allPlayers.size() > 1)
        // 2. Nessun player disconnesso può riconnettersi (disconnectedPlayers.size() == 0)
        else if ((allPlayers.size() > 1 || disconnectedPlayers.size() == 0) && lastPlayerTimerActive) {
            stopLastPlayerTimer();
            if (allPlayers.size() > 1) {
                sendConfirmBroadcast("✅ Multiple players in game! Timer cancelled.");
            } else {
                sendConfirmBroadcast("✅ No more disconnected players. Timer cancelled.");
            }
        }
        // Caso speciale: nessun player può vincere
        else if (allPlayers.size() == 0) {
            if (lastPlayerTimerActive) {
                stopLastPlayerTimer();
            }
            this.shutdownGame();
        }
    }

    //WAITING
    /**
     * Adds a player to the game or reconnects a disconnected player if the name matches.
     * Sends appropriate updates to all clients.
     * @param name the name of the player to add or reconnect
     */
    public void addPlayer(String name) {
        try{
            Player disconnectedPlayer = findDisconnectedPlayer(name);
            if (disconnectedPlayer != null) {
                reconnectPlayer(disconnectedPlayer);
                return;
            }
            String state = observerManager.stateToString(this.getState());
            if (!state.equals("WAITING"))
            {
                GameUpdateMessage errorUpdate = createUpdateWithBuilder(
                        "REGISTRATION_ERROR",
                        "The game has already started, you can't join now! Retry later",
                        false,
                        name,
                        message -> {}
                );
                sendModelUpdate(errorUpdate);

                return;
            }
            for (Player player : players) {
                if (player.getName().equals(name)) {
                    // Invia un GameUpdateMessage di errore al client che sta cercando di aggiungersi
                    GameUpdateMessage errorUpdate = createUpdateWithBuilder(
                            "REGISTRATION_ERROR",
                            "Player name already exists. Please choose a different name.",
                            false,  // Non broadcast, solo al giocatore che sta cercando di aggiungersi
                            name,   // Target player (il nome che sta cercando di registrarsi)
                            message -> {}
                    );

                    sendModelUpdate(errorUpdate);
                    return;
                }
            }
            this.currentState.addPlayer(name);
            List<String> playersName = players.stream().map(Player::getName).collect(Collectors.toList());
            GameUpdateMessage update = createUpdateWithBuilder(
                    "PLAYER_JOIN",
                    name + " has join the game",
                    true,
                    null,
                    message -> {
                        message.addModelUpdate("players", playersName);
                        message.addModelUpdate("all_players", allPlayers.stream().map(Player::getName).collect(Collectors.toList()));
                    }
            );

            sendModelUpdate(update);
        } catch (Exception e) {
            GameUpdateMessage errorUpdate = createUpdateWithBuilder(
                    "REGISTRATION_ERROR",
                    e.getMessage(),
                    false,
                    name,
                    message -> {}
            );

            sendModelUpdate(errorUpdate);
            System.out.println(e);
        }

    }

    /**
     * Starts the game, initializes player boards, and sends updates to all players.
     */
    public void startGame() {
        try{
            this.currentState.startGame();

            // Per ogni giocatore, crea e invia una ShipBoard vuota
            for (Player player : this.players) {
                // Ottieni la ShipBoard del giocatore dal modello
                ShipBoard shipBoard = player.getShipBoard();
                Map<String, Object> shipBoardData = shipBoardToMap(shipBoard);
                Map<String, Map<String, Object>> otherShipBoards = new HashMap<>();
                players.stream()
                        .filter(p -> p!=player)
                        .forEach(p -> otherShipBoards.put(p.getName(), shipBoardToMap(p.getShipBoard())));

                // Crea un aggiornamento con la ShipBoard iniziale
                GameUpdateMessage shipBoardInitMessage = createUpdateWithBuilder(
                        "SHIP_BOARD_INIT",
                        "Your shipboard is ready",
                        false,
                        player.getName(),
                        message -> {
                            message.addModelUpdate("your_ship_board", shipBoardData);
                            message.addModelUpdate("other_ship_boards", otherShipBoards);
                        }
                );

                sendModelUpdate(shipBoardInitMessage);
            }

            updateAssemblingBoard();
        } catch (Exception e) {
            sendErrorBroadcast(e.getMessage());
            System.out.println(e);
        }
         

    }


    //ASSEMBLING

    /**
     * Allows a player to check the contents of a pile deck by index.
     * Sends a confirmation message with card details or an error message if invalid.
     * @param player the player requesting the check
     * @param index the pile deck index (1-4)
     */
    public void checkCardPile(Player player, int index) {
        try {
            this.currentState.checkCardPile(player, index);

            // Ottieni il pile deck
            PileDeck pileDeck = getPileDeck(index);

            // Ottieni tutte le carte del pile
            List<Card> cards = pileDeck.getCards();

            // Crea una stringa con i dettagli di tutte le carte
            StringBuilder cardDetails = new StringBuilder();
            cardDetails.append("Pile ").append(index).append(" contains:\n\n");

            for (int i = 0; i < cards.size(); i++) {
                Card card = cards.get(i);
                cardDetails.append("Card ").append(i + 1).append(":\n");
                cardDetails.append("Name: ").append(card.getName()).append("\n");
                cardDetails.append("Day to use: ").append(card.getDayToUse()).append("\n");
                cardDetails.append("imageUrl: ").append(card.getImageUrl()).append("\n");

                // Usa il polimorfismo invece degli instanceof
                cardDetails.append(card.getTypeSpecificDetails());

                cardDetails.append("\n-------------------\n");
            }

            // Invia il messaggio di conferma con i dettagli delle carte
            sendConfirmMessage(player.getName(), cardDetails.toString());

        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Books the currently handled component for the specified player.
     * Updates the player's booked components and sends a model update.
     * @param player the player booking the component
     */
    public void setBookedComponent(Player player) {
        try{
            this.currentState.setBookedComponent(player);
            GameUpdateMessage update = createUpdateWithBuilder(
                    "BOOKED_COMPONENT",
                    "Booked component setted successfully",
                    false,
                    player.getName(),
                    message -> {
                        message.addModelUpdate("your_booked_components", serializeBookedComponents(player.getShipBoard().getBookedComponents()));
                        message.addModelUpdate("your_handled_component", serializeHandledComponent(player.getHandledComponent()));
                    }
            );

            sendModelUpdate(update);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Picks a random component from the assembling board for the specified player.
     * Updates the player's handled component and sends a model update.
     * @param player the player picking the component
     */
    public void pickComponent(Player player) {
        try{
            this.currentState.pickComponent(player);
            GameUpdateMessage update = createUpdateWithBuilder(
                    "PICKED_COMPONENT",
                    "Component picked successfully",
                    false,
                    player.getName(),
                    message -> {
                        message.addModelUpdate("your_handled_component", serializeHandledComponent(player.getHandledComponent()));
                    }
            );

            sendModelUpdate(update);

            updateAssemblingBoard();
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Picks a component from the assembling board at the specified coordinates for the player.
     * @param player the player picking the component
     * @param gridX the x-coordinate on the assembling board
     * @param gridY the y-coordinate on the assembling board
     */
    public void pickComponent(Player player, int gridX, int gridY) {
        try{
            this.currentState.pickComponent(player, gridX, gridY);
            GameUpdateMessage update = createUpdateWithBuilder(
                    "PICKED_COMPONENT",
                    "Component picked successfully",
                    false,
                    player.getName(),
                    message -> {
                        message.addModelUpdate("your_handled_component", serializeHandledComponent(player.getHandledComponent()));
                    }
            );

            sendModelUpdate(update);

            updateAssemblingBoard();
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Picks a component from the player's ship board at the specified coordinates.
     * @param player the player picking the component
     * @param x the x-coordinate on the ship board
     * @param y the y-coordinate on the ship board
     */
    public void pickComponentFromShipBoard(Player player, int x, int y) {
        try{
            this.currentState.pickComponentFromShipBoard(player, x, y);
            GameUpdateMessage update = createUpdateWithBuilder(
                    "PICKED_COMPONENT",
                    "Component picked successfully",
                    false,
                    player.getName(),
                    message -> {
                        message.addModelUpdate("your_handled_component", serializeHandledComponent(player.getHandledComponent()));
                        message.addModelUpdate("your_ship_board", shipBoardToMap(player.getShipBoard()));
                    }
            );

            sendModelUpdate(update);

            /*
            players.stream()
                    .filter(p->p!=player)
                    .forEach(p-> {
                        Map<String, Map<String, Object>> otherShipBoards = new HashMap<>();
                        players.stream()
                                .filter(p -> p!=player)
                                .forEach(p -> otherShipBoards.put(p.getName(), shipBoardToMap(p.getShipBoard())));

                    });
             */


        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Picks a component from the player's booked components pile at the specified index.
     * @param player the player picking the component
     * @param index the index in the booked components pile (1 or 2)
     */
    public void pickComponentFromBookedComponents(Player player, int index)  {
        try {
            this.currentState.pickComponentFromBookedComponents(player, index);
            GameUpdateMessage update = createUpdateWithBuilder(
                    "PICKED_COMPONENT",
                    "Component picked successfully",
                    false,
                    player.getName(),
                    message -> {
                        message.addModelUpdate("your_booked_components", serializeBookedComponents(player.getShipBoard().getBookedComponents()));
                        message.addModelUpdate("your_handled_component", serializeHandledComponent(player.getHandledComponent()));
                    }
            );

            sendModelUpdate(update);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Places the currently handled component on the player's ship board at the specified coordinates.
     * @param player the player placing the component
     * @param x the x-coordinate on the ship board
     * @param y the y-coordinate on the ship board
     */
    public void placeComponent(Player player, int x, int y) {
        try{
            this.currentState.placeComponent(player, x, y);
            GameUpdateMessage update = createUpdateWithBuilder(
                    "PLACED_COMPONENT",
                    "Component placed successfully",
                    false,
                    player.getName(),
                    message -> {
                        message.addModelUpdate("your_handled_component", serializeHandledComponent(player.getHandledComponent()));
                        message.addModelUpdate("your_ship_board", shipBoardToMap(player.getShipBoard()));
                    }
            );

            sendModelUpdate(update);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Throws the currently handled component back to the assembling board for the specified player.
     * @param player the player throwing the component
     */
    public void throwComponent(Player player) {
        try{
            this.currentState.throwComponent(player);
            GameUpdateMessage update = createUpdateWithBuilder(
                    "THROWED_COMPONENT",
                    "Component throwed successfully",
                    false,
                    player.getName(),
                    message -> {
                        message.addModelUpdate("your_handled_component", serializeHandledComponent(player.getHandledComponent()));
                    }
            );

            sendModelUpdate(update);

            updateAssemblingBoard();
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Throws the currently handled component to a specific position on the assembling board.
     * @param player the player throwing the component
     * @param gridX the x-coordinate on the assembling board
     * @param gridY the y-coordinate on the assembling board
     */
    public void throwComponent(Player player, int gridX, int gridY) {
        try{
            this.currentState.throwComponent(player, gridX, gridY);
            GameUpdateMessage update = createUpdateWithBuilder(
                    "THROWED_COMPONENT",
                    "Component throwed successfully",
                    false,
                    player.getName(),
                    message -> {
                        message.addModelUpdate("your_handled_component", serializeHandledComponent(player.getHandledComponent()));
                    }
            );

            sendModelUpdate(update);

            updateAssemblingBoard();
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Rotates a component on the ship board multiple times in the specified direction.
     * @param player the player rotating the component
     * @param x the x-coordinate on the ship board
     * @param y the y-coordinate on the ship board
     * @param nTimes the number of rotations
     * @param clockwise true for clockwise, false for counter-clockwise
     */
    public void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) {
        try{
            this.currentState.rotateComponent(player, x, y, nTimes, clockwise);
            GameUpdateMessage update = createUpdateWithBuilder(
                    "ROTATED_COMPONENT",
                    "Component rotated successfully",
                    false,
                    player.getName(),
                    message -> {
                        message.addModelUpdate("your_ship_board", shipBoardToMap(player.getShipBoard()));
                    }
            );

            sendModelUpdate(update);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Rotates a component on the ship board once in the specified direction.
     * @param player the player rotating the component
     * @param x the x-coordinate on the ship board
     * @param y the y-coordinate on the ship board
     * @param clockwise true for clockwise, false for counter-clockwise
     */
    public void rotateComponent(Player player, int x, int y, boolean clockwise) {
        try{
            this.currentState.rotateComponent(player, x, y, clockwise);
            GameUpdateMessage update = createUpdateWithBuilder(
                    "ROTATED_COMPONENT",
                    "Component rotated successfully",
                    false,
                    player.getName(),
                    message -> {
                        message.addModelUpdate("your_ship_board", shipBoardToMap(player.getShipBoard()));
                    }
            );

            sendModelUpdate(update);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Rotates the currently handled component once in the specified direction.
     * @param player the player rotating the component
     * @param clockwise true for clockwise, false for counter-clockwise
     */
    public void rotateComponent(Player player, boolean clockwise) {
        try{
            this.currentState.rotateComponent(player, clockwise);
            GameUpdateMessage update = createUpdateWithBuilder(
                    "ROTATED_COMPONENT",
                    "Component rotated successfully",
                    false,
                    player.getName(),
                    message -> {
                        message.addModelUpdate("your_handled_component", serializeHandledComponent(player.getHandledComponent()));
                    }
            );

            sendModelUpdate(update);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Rotates the currently handled component multiple times in the specified direction.
     * @param player the player rotating the component
     * @param nTimes the number of rotations
     * @param clockwise true for clockwise, false for counter-clockwise
     */
    public void rotateComponent(Player player, int nTimes, boolean clockwise) {
        try {
            this.currentState.rotateComponent(player, nTimes, clockwise);
            GameUpdateMessage update = createUpdateWithBuilder(
                    "ROTATED_COMPONENT",
                    "Component rotated successfully",
                    false,
                    player.getName(),
                    message -> {
                        message.addModelUpdate("your_handled_component", serializeHandledComponent(player.getHandledComponent()));
                    }
            );

            sendModelUpdate(update);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Moves the hourglass forward for the specified player, if allowed by the game state.
     * @param player the player moving the hourglass
     */
    public void moveHourglass(Player player) {
        try {
            this.currentState.moveHourglass(player);
            if (player != null) {
                GameUpdateMessage update = createUpdateWithBuilder(
                        "HOURGLASS_MOVED",
                        "Hourglass moved successfully by " + player.getName(),
                        true,
                        null,
                        message -> {
                            message.addModelUpdate("hourglass_position", this.flightBoard.getHourGlassPosition());
                        }
                );
                sendModelUpdate(update);
            }
//            else {
//                GameUpdateMessage update = createUpdateWithBuilder(
//                        "HOURGLASS_MOVED",
//                        "Hourglass moved successfully automatically ",
//                        true,
//                        null,
//                        message -> {
//                            message.addModelUpdate("hourglass_position", this.flightBoard.getHourGlassPosition());
//                        }
//                );
//                sendModelUpdate(update);
//            }
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Finishes the assembling phase for a player and places their rocket on the flight board.
     * @param player the player finishing assembling
     * @param position the position on the flight board
     */
    public void finishAssembling(Player  player, int position) {
        try {
            this.currentState.finishAssembling(player, position);
            updateAssemblingBoard();
            for (Player p: players)
            {
                GameUpdateMessage update = createUpdateWithBuilder(
                        "ASSEMBLING_FASE_TERMINATED",
                        "Assembling fase terminated successfully by " +  player.getName(),
                        false,
                        p.getName(),
                        message -> {
                            message.addModelUpdate("your_handled_component", serializeHandledComponent(p.getHandledComponent()));
                            message.addModelUpdate("your_ship_board", shipBoardToMap(p.getShipBoard()));
                            message.addModelUpdate("your_booked_components", serializeBookedComponents(p.getShipBoard().getBookedComponents()));
                            message.addModelUpdate("flightboard_positions", this.flightBoard.getRocketsPositionsView());
                        }
                );

                sendModelUpdate(update);
            }


        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         

    }

    /**
     * Finishes the assembling phase for all players and transitions to the next phase.
     */
    public void finishAssembling() {
        try {
            this.currentState.finishAssembling();
            updateAssemblingBoard();
            for (Player p: players)
            {
                GameUpdateMessage update = createUpdateWithBuilder(
                        "ASSEMBLING_FASE_TERMINATED",
                        "Assembling fase terminated successfully",
                        false,
                        p.getName(),
                        message -> {
                            message.addModelUpdate("your_handled_component", serializeHandledComponent(p.getHandledComponent()));
                            message.addModelUpdate("your_ship_board", shipBoardToMap(p.getShipBoard()));
                            message.addModelUpdate("your_booked_components", serializeBookedComponents(p.getShipBoard().getBookedComponents()));
                            message.addModelUpdate("flightboard_positions", this.flightBoard.getRocketsPositionsView());
                        }
                );

                sendModelUpdate(update);
            }
        } catch (Exception e) {
            sendErrorBroadcast(e.getMessage());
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
    /**
     * Removes a component from the player's ship board at the specified coordinates during ship checking.
     * @param player the player removing the component
     * @param x the x-coordinate
     * @param y the y-coordinate
     */
    public void removeComponent(Player player, int x, int y) {
        try {
            this.currentState.removeComponent(player, x, y);
            updateShipBoard(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }
    /**
     * Ends the ship checking phase for the specified player.
     * @param player the player ending the checking phase
     */
    public void endChecking(Player player) {
        try {
            this.currentState.endChecking();
            updateShipBoard(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         

    }
    /**
     * Starts the ship checking phase for all players.
     */
    public void startChecking() {
        try {
            this.currentState.startChecking();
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
    /**
     * Places an inhabitant of the specified type on the player's ship board at the given coordinates.
     * @param player the player placing the inhabitant
     * @param inhabitantType the type of inhabitant
     * @param x the x-coordinate
     * @param y the y-coordinate
     */
    public void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) {
        try {
            this.currentState.placeInhabitant(player, inhabitantType, x, y);
            updateShipBoard(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }
    /**
     * Finishes the inhabitants placing phase for the specified player.
     * @param player the player finishing the phase
     */
    public void finishPlacingInhabitants(Player player) {
        try {
            this.currentState.finishPlacingInhabitants(player);
            sendConfirmBroadcast("  All players has finished placing inhabitants, now we are going to DRAWING phase");
            for (Player p: players)
            {
                updateShipBoard(p);
            }
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         

    }
    // if every player has finished placing, does:
    // go to DRAWING
    

    //DRAWING
    //Inside it does applyEffect()
    /**
     * Draws the first card from the deck for the specified player and updates the game state accordingly.
     * @param player the player drawing the card
     */
    public void getFirstCard(Player player) {
        try {
            this.currentState.getFirstCard(player);
            Card drawnCard = getCurrentCard();
            if (drawnCard != null) {
                updateCardParameters(drawnCard);
            }
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }

    // then goes to ACTIVATE or TURN based on the card

    //ACTIVATE
    /**
     * Accepts engine power for a component at the specified coordinates for the player.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player accepting engine power
     */
    public void acceptEnginePower(int x, int y, Player player) {
        try{
            this.currentState.acceptEnginePower(x, y, player);
            sendConfirmMessage(player.getName(), "You have accepted the engine power. Batteries remaining: " + player.getShipBoard().getTotalBattery() + "Remaining components: " + currentCard.getFireOrCannonCoordinates());
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Declines engine power for a component at the specified coordinates for the player.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player declining engine power
     */
    public void declineEnginePower(int x, int y, Player player) {
        try{
            this.currentState.declineEnginePower(x, y, player);
            sendConfirmMessage(player.getName(), "You have declined the engine power. Remaining components: " + currentCard.getFireOrCannonCoordinates());
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Declines fire power for a component at the specified coordinates for the player.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player declining fire power
     */
    public void declineFirePower(int x, int y, Player player) {
        try{
            this.currentState.declineFirePower(x, y, player);
            sendConfirmMessage(player.getName(), "You have declined the fire power. Remaining components: " + currentCard.getFireOrCannonCoordinates());
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Accepts fire power for a component at the specified coordinates for the player.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player accepting fire power
     */
    public void acceptFirePower(int x, int y, Player player) {
        try{
            this.currentState.acceptFirePower(x, y, player);
            sendConfirmMessage(player.getName(), "You have accepted the fire power. Batteries remaining: " + player.getShipBoard().getTotalBattery() + "Remaining components: " + currentCard.getFireOrCannonCoordinates());
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Accepts payment and reward for the specified player.
     * @param player the player accepting payment and reward
     */
    public void acceptPaymentAndReward(Player player) {
        try{
            this.currentState.acceptPaymentAndReward(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Removes an astronaut from the ship board at the specified coordinates for the player.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player removing the astronaut
     */
    public void removeAstro(int x, int y, Player player) {
        try{
            this.currentState.removeAstro(x, y, player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Declines an action for the specified player.
     * @param player the player declining the action
     */
    public void decline(Player player) {
        try{
            this.currentState.decline(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Accepts an action for the specified player.
     * @param player the player accepting the action
     */
    public void accept(Player player) {
        try{
            this.currentState.accept(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Stops an effect for the specified player and updates their ship board.
     * @param player the player stopping the effect
     */
    public void stopEffect(Player player) {
        try{
            this.currentState.stopEffect(player);
            updateShipBoard(player);

        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Removes resources from a component at the specified coordinates for the player.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param resourceType the type of resource to remove
     * @param quantity the quantity to remove
     * @param player the player removing the resources
     */
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) {
        try {
            this.currentState.removeResources(x, y, resourceType, quantity, player);
            updateShipBoard(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }
    /**
     * Adds resources to a component at the specified coordinates for the player.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param resourceType the type of resource to add
     * @param quantity the quantity to add
     * @param player the player adding the resources
     */
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) {
        try {
            this.currentState.addResources(x, y, resourceType, quantity, player);
            updateShipBoard(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }
    /**
     * Allows the player to choose a planet by index.
     * @param player the player choosing the planet
     * @param planetIndex the index of the chosen planet
     */
    public void choosePlanet(Player player, int planetIndex) {
        try {
            this.currentState.choosePlanet(player, planetIndex);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Removes a battery from a component at the specified coordinates for the player.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player removing the battery
     */
    public void removeBatteryFromComponent(int x, int y, Player player) {
        try {
            this.currentState.removeBatteryFromComponent(x, y, player);
            updateShipBoard(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Removes rare resources from a component at the specified coordinates for the player.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param quantity the quantity to remove
     * @param player the player removing the rare resources
     */
    public void removeRare(int x, int y, int quantity, Player player) {
        try {
            this.currentState.removeRare(x, y, quantity, player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Rolls a shot dice for the specified player.
     * @param player the player rolling the dice
     * @param dice the dice to roll
     */
    public void rollShotDice(Player player, Dice dice) {
        try {
            this.currentState.rollShotDice(player, dice);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Declines to use a shield for the specified player.
     * @param player the player declining the shield
     */
    public void declineShield(Player player) {
        try {
            this.currentState.declineShield(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Activates a shield for a component at the specified coordinates for the player.
     * @param player the player activating the shield
     * @param x the x-coordinate
     * @param y the y-coordinate
     */
    public void activateShield(Player player, int x, int y) {
        try {
            this.currentState.activateShield(player, x, y);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Rolls a meteor dice for the specified player.
     * @param player the player rolling the dice
     * @param dice the dice to roll
     */
    public void rollMeteorDice(Player player, Dice dice) {
        try {
            this.currentState.rollMeteorDice(player, dice);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Activates a double cannon for a component at the specified coordinates for the player.
     * @param player the player activating the double cannon
     * @param x the x-coordinate
     * @param y the y-coordinate
     */
    public void activateDoubleCannon(Player player, int x, int y) {
        try {
            this.currentState.activateDoubleCannon(player, x, y);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Declines to use a double cannon for the specified player.
     * @param player the player declining the double cannon
     */
    public void declineDoubleCannon(Player player) {
        try {
            this.currentState.declineDoubleCannon(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Accepts a reward for the specified player.
     * @param player the player accepting the reward
     */
    public void acceptReward(Player player) {
        try {
            this.currentState.acceptReward(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Declines a reward for the specified player.
     * @param player the player declining the reward
     */
    public void declineReward(Player player) {
        try {
            this.currentState.declineReward(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Removes an inhabitant from a component at the specified coordinates for the player.
     * @param player the player removing the inhabitant
     * @param x the x-coordinate
     * @param y the y-coordinate
     */
    public void removeAnInhabitant(Player player, int x, int y) {
        try {
            this.currentState.removeAnInhabitant(player, x, y);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    /**
     * Applies an effect for the specified player.
     * @param player the player applying the effect
     */
    public void applyEffect(Player player) {
        try {
            this.currentState.applyEffect(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }

    // callable also from ACTIVATE //method of current card
    /**
     * Removes a battery from a component at the specified coordinates for the player.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player removing the battery
     */
    public void removeBattery(int x, int y, Player player) {
        try {
            this.currentState.removeBattery(x, y, player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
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

    /**
     * Checks the current game state and determines which player's turn is next.
     * Handles automatic transitions and updates as needed.
     */
    public void checkTurn() {
        try {
            this.currentState.checkTurn();
        } catch (Exception e) {
            sendErrorBroadcast(e.getMessage());
            System.out.println(e);
        }
    }

    //REWARD
    /**
     * Allows a player to vote for the player with the best ship during the reward phase.
     * @param player the player voting
     * @param playerWithBestShip the player considered to have the best ship
     */
    public void chooseBestShip(Player player, Player playerWithBestShip) {
        try {
            this.currentState.chooseBestShip(player, playerWithBestShip);
            sendConfirmMessage(player.getName(), "Successfully voted for  " + playerWithBestShip.getName() + "!");
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }

    /**
     * Shuts down the game, cleans up resources, and notifies all players.
     */
    public void shutdownGame() {
        System.out.println("Shutting down Game: " + gameId);

        this.sendConfirmBroadcast("Game is shutting down...");

        this.gameManager.removeGame(this.gameId);

        // Ferma tutti i timer attivi
        stopLastPlayerTimer();


        // Cleanup degli observer
        if (observerManager != null) {
            observerManager.cleanup();
        }

        System.out.println("Game shutdown complete: " + gameId);
    }

}
