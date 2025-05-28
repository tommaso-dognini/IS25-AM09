package it.polimi.ingsw.is25am09.Model.Game;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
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

/**
 * Represents a game session, managing all game logic, state transitions, player actions, and communication with the UI.
 * <p>
 * Handles player management, game phases, card and board management, resource tracking, and event notifications.
 * Provides methods for all game actions, including player moves, state changes, and error handling.
 */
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

    private Set<Integer> usedLayouts = new HashSet<>();
    private final Random random = new Random();



    //--------------------------------------------------------
    // Constructors
    //--------------------------------------------------------

    /**
     * Creates a new game instance, initializing player lists, resource maps, and game state.
     *
     * @param gameId     the unique identifier for the game
     * @param gameManager the manager responsible for handling game operations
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
     * Gets the GameManager associated with this game.
     *
     * @return the GameManager instance
     */
    public GameManager getGameManager() {
        return this.gameManager;
    }

    /**
     * Gets the unique identifier for the game.
     *
     * @return the game ID
     */
    public String getGameId(){
        return this.gameId;
    }

    /**
     * Initializes the game by loading the flight board, ship components, cards, and resources from the specified JSON file.
     *
     * @throws Exception if an error occurs during game initialization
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

    /**
     * Allows a player to quit the game, triggering the quitGame method of the current state.
     *
     * @param player the player who wants to quit
     */
    // IN EVERY STATE
    public void quitGame(Player player)  {
        try{
            this.currentState.quitGame(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Allows a player to leave the game, triggering the leaveGame method of the current state.
     *
     * @param player the player who wants to leave
     */
    public void leaveGame(Player player)  {
        try{
            this.currentState.leaveGame(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    // NEW: Find a disconnected player by name
    /**
     * Finds a disconnected player by their name.
     *
     * @param name the name of the player to find
     * @return the Player object if found, null otherwise
     */
    private Player findDisconnectedPlayer(String name) {
        return disconnectedPlayers.stream()
                .filter(player -> player.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    // NEW: Handle player reconnection
    /**
     * Handles the reconnection of a player, restoring their previous game state and updating all players about the reconnection.
     *
     * @param player the player who is reconnecting
     */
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

    // NEW: Send complete game state to reconnected player
    /**
     * Sends the complete game state to a reconnected player, including their ship board, booked components, and handled component.
     *
     * @param player the reconnected player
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

    // NEW: Get disconnected players
    /**
     * Gets a list of currently disconnected players.
     *
     * @return a list of disconnected players
     */
    @Override
    public List<Player> getDisconnectedPlayers() {
        return new ArrayList<>(disconnectedPlayers);
    }

    // NEW: Check if a player is disconnected
    /**
     * Checks if a player is currently disconnected.
     *
     * @param playerName the name of the player to check
     * @return true if the player is disconnected, false otherwise
     */
    public boolean isPlayerDisconnected(String playerName) {
        return disconnectedPlayers.stream().anyMatch(p -> p.getName().equals(playerName));
    }

    // Nuovo metodo da aggiungere
    /**
     * Starts the last player timer, which counts down and triggers game ending or final ranking if the last player is not reconnected in time.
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
    /**
     * Stops the last player timer if it is active.
     */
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
    /**
     * Checks if the last player timer should be started or stopped based on the current game state and player connections.
     */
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
     * Adds a new player to the game, handling reconnection if the player was previously disconnected.
     * AGGIORNATO: Ora utilizza il sistema di verifica dei nomi tramite ObserverManager.
     *
     * @param name the name of the player to add
     */
    public void addPlayer(String name) {
        try{
            // Controlla se è una riconnessione
            Player disconnectedPlayer = findDisconnectedPlayer(name);
            if (disconnectedPlayer != null) {
                reconnectPlayer(disconnectedPlayer);
                return;
            }

            // Verifica che il gioco sia in stato WAITING
            String state = observerManager.stateToString(this.getState());
            if (!state.equals("WAITING"))
            {
                // Rifiuta tutte le connessioni in attesa per questo nome
                observerManager.rejectPlayerName(name,
                        "The game has already started, you can't join now! Retry later");
                return;
            }

            // Verifica che il nome non sia già in uso
            for (Player player : players) {
                if (player.getName().equals(name)) {
                    // NUOVO: Rifiuta tutte le connessioni in attesa per questo nome
                    observerManager.rejectPlayerName(name,
                            "Player name already exists. Please choose a different name.");
                    return;
                }
            }

            // Il nome è valido - procedi con l'aggiunta del giocatore
            this.currentState.addPlayer(name);

            // NUOVO: Conferma il nome e attiva la connessione
            boolean connectionConfirmed = observerManager.confirmPlayerName(name);

            if (!connectionConfirmed) {
                System.err.println("WARNING: No pending connection found for confirmed player: " + name);
                // Il player è stato aggiunto al gioco ma non ha connessione attiva
                // Questo potrebbe accadere in caso di disconnessione durante la verifica
            }

            // Invia l'aggiornamento a tutti i giocatori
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
            // NUOVO: In caso di errore, rifiuta tutte le connessioni in attesa
            observerManager.rejectPlayerName(name, e.getMessage());
            System.out.println("Error in addPlayer for name '" + name + "': " + e.getMessage());
        }
    }

    /**
     * Starts the game, transitioning the state from WAITING to ASSEMBLING and initializing player ship boards.
     */
    // after checking goes to ASSEMBLING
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
     * Checks the specified card pile for a player, triggering the checkCardPile method of the current state.
     *
     * @param player the player who is checking the card pile
     * @param index  the index of the card pile to check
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
     * Sets the booked component for a player, triggering the setBookedComponent method of the current state.
     *
     * @param player the player who is setting the booked component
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
     * Picks a component for a player, triggering the pickComponent method of the current state.
     *
     * @param player the player who is picking the component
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
     * Picks a component for a player from the specified grid coordinates, triggering the pickComponent method of the current state.
     *
     * @param player the player who is picking the component
     * @param gridX  the x-coordinate of the component in the grid
     * @param gridY  the y-coordinate of the component in the grid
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
     * Picks a component from the player's ship board, triggering the pickComponentFromShipBoard method of the current state.
     *
     * @param player the player who is picking the component
     * @param x      the x-coordinate of the component on the ship board
     * @param y      the y-coordinate of the component on the ship board
     */
    public void pickComponentFromShipBoard(Player player, int x, int y) {
        try{
            this.currentState.pickComponentFromShipBoard(player, x, y);
            updateShipBoard(player);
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
     * Picks a component from the player's booked components, triggering the pickComponentFromBookedComponents method of the current state.
     *
     * @param player the player who is picking the component
     * @param index  the index of the component in the booked components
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
     * Places a component on the player's ship board at the specified coordinates, triggering the placeComponent method of the current state.
     *
     * @param player the player who is placing the component
     * @param x      the x-coordinate on the ship board where the component will be placed
     * @param y      the y-coordinate on the ship board where the component will be placed
     */
    public void placeComponent(Player player, int x, int y) {
        try{
            this.currentState.placeComponent(player, x, y);
            updateShipBoard(player);
            GameUpdateMessage update = createUpdateWithBuilder(
                    "PLACED_COMPONENT",
                    "Component placed successfully",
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
     * Throws away the currently handled component for a player, triggering the throwComponent method of the current state.
     *
     * @param player the player who is throwing the component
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
     * Throws away a component from the specified grid coordinates for a player, triggering the throwComponent method of the current state.
     *
     * @param player the player who is throwing the component
     * @param gridX  the x-coordinate of the component in the grid
     * @param gridY  the y-coordinate of the component in the grid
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
     * Rotates a component on the ship board at the specified coordinates for a player, triggering the rotateComponent method of the current state.
     *
     * @param player   the player who is rotating the component
     * @param x        the x-coordinate of the component on the ship board
     * @param y        the y-coordinate of the component on the ship board
     * @param nTimes   the number of times to rotate the component
     * @param clockwise true if the rotation is clockwise, false otherwise
     */
    public void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) {
        try{
            this.currentState.rotateComponent(player, x, y, nTimes, clockwise);
            this.updateShipBoard(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Rotates a component on the ship board at the specified coordinates for a player, triggering the rotateComponent method of the current state.
     *
     * @param player   the player who is rotating the component
     * @param x        the x-coordinate of the component on the ship board
     * @param y        the y-coordinate of the component on the ship board
     * @param clockwise true if the rotation is clockwise, false otherwise
     */
    public void rotateComponent(Player player, int x, int y, boolean clockwise) {
        try{
            this.currentState.rotateComponent(player, x, y, clockwise);
            updateShipBoard(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Rotates the currently handled component for a player, triggering the rotateComponent method of the current state.
     *
     * @param player   the player who is rotating the component
     * @param clockwise true if the rotation is clockwise, false otherwise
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
     * Rotates the currently handled component for a player a specified number of times, triggering the rotateComponent method of the current state.
     *
     * @param player   the player who is rotating the component
     * @param nTimes   the number of times to rotate the component
     * @param clockwise true if the rotation is clockwise, false otherwise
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
     * Moves the hourglass for a player, triggering the moveHourglass method of the current state.
     *
     * @param player the player who is moving the hourglass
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
     * Finishes the assembling phase for a player, updating the game state and notifying all players.
     *
     * @param player   the player who is finishing the assembling phase
     * @param position the position to which the player is moving their rocket
     */
    public void finishAssembling(Player  player, int position) {
        try {
            this.currentState.finishAssembling(player, position);
            updateAssemblingBoard();
            for (Player p: players)
            {
                updateShipBoard(p);
                GameUpdateMessage update = createUpdateWithBuilder(
                        "ASSEMBLING_FASE_TERMINATED",
                        "Assembling fase terminated successfully by " +  player.getName(),
                        false,
                        p.getName(),
                        message -> {
                            message.addModelUpdate("your_handled_component", serializeHandledComponent(p.getHandledComponent()));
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
     * Finishes the assembling phase for all players, updating the game state and notifying all players.
     */
    public void finishAssembling() {
        try {
            this.currentState.finishAssembling();
            updateAssemblingBoard();
            for (Player p: players)
            {
                updateShipBoard(p);
                GameUpdateMessage update = createUpdateWithBuilder(
                        "ASSEMBLING_FASE_TERMINATED",
                        "Assembling fase terminated successfully",
                        false,
                        p.getName(),
                        message -> {
                            message.addModelUpdate("your_handled_component", serializeHandledComponent(p.getHandledComponent()));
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
     * Removes a component from the ship board for a player, triggering the removeComponent method of the current state.
     *
     * @param player the player from whose ship board the component will be removed
     * @param x      the x-coordinate of the component on the ship board
     * @param y      the y-coordinate of the component on the ship board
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
     * Ends the checking phase for a player, triggering the endChecking method of the current state.
     *
     * @param player the player who is ending the checking phase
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
     * Starts the checking phase, transitioning the game state to allow ship checking.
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
     * Places an inhabitant on the ship board for a player, triggering the placeInhabitant method of the current state.
     *
     * @param player        the player who is placing the inhabitant
     * @param inhabitantType the type of the inhabitant to place
     * @param x             the x-coordinate on the ship board where the inhabitant will be placed
     * @param y             the y-coordinate on the ship board where the inhabitant will be placed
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
     * Finishes the placing of inhabitants for a player, transitioning to the next game phase if all players have finished.
     *
     * @param player the player who is finishing the placing of inhabitants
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
     * Allows a player to draw the first card of the round, transitioning the game state and updating the player with the drawn card details.
     *
     * @param player the player who is drawing the card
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
     * Accepts engine power for a component at the specified coordinates for the given player.
     * @param x the x coordinate
     * @param y the y coordinate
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
     * Declines engine power for a component at the specified coordinates for the given player.
     * @param x the x coordinate
     * @param y the y coordinate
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
     * Declines fire power for a component at the specified coordinates for the given player.
     * @param x the x coordinate
     * @param y the y coordinate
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
     * Accepts fire power for a component at the specified coordinates for the given player.
     * @param x the x coordinate
     * @param y the y coordinate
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
    // goes to TURN after the needed number of activations (for all players)

    //TURN
    /**
     * Accepts payment and rewards for the given player at the end of the turn.
     * @param player the player receiving payment and rewards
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
     * Removes an asteroid at the specified coordinates for the given player.
     * @param x the x coordinate of the asteroid
     * @param y the y coordinate of the asteroid
     * @param player the player removing the asteroid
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
     * Declines the current turn for the given player.
     * @param player the player declining the turn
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
     * Accepts the current turn for the given player.
     * @param player the player accepting the turn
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
     * Stops the effect for the given player and updates their shipboard state.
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
     * Removes resources of a specific type and quantity from the specified coordinates for the given player.
     * @param x the x coordinate
     * @param y the y coordinate
     * @param resourceType the type of resource to remove
     * @param quantity the quantity of resources to remove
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
     * Adds resources of a specific type and quantity to the specified coordinates for the given player.
     * @param x the x coordinate
     * @param y the y coordinate
     * @param resourceType the type of resource to add
     * @param quantity the quantity of resources to add
     * @param player the player receiving the resources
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
     * Chooses a planet for the given player based on the planet index.
     * @param player the player choosing the planet
     * @param planetIndex the index of the planet to choose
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
     * Removes a battery from a component at the specified coordinates for the given player.
     * @param x the x coordinate
     * @param y the y coordinate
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
     * Removes a specific quantity of rare resources from the specified coordinates for the given player.
     * @param x the x coordinate
     * @param y the y coordinate
     * @param quantity the quantity of rare resources to remove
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
     * Rolls the shot dice for the given player.
     * @param player the player rolling the shot dice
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
     * Declines the shield activation for the given player.
     * @param player the player declining the shield activation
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
     * Activates the shield for the given player at the specified coordinates.
     * @param player the player activating the shield
     * @param x the x coordinate
     * @param y the y coordinate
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
     * Rolls the meteor dice for the given player.
     * @param player the player rolling the meteor dice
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
     * Activates the double cannon for the given player at the specified coordinates.
     * @param player the player activating the double cannon
     * @param x the x coordinate
     * @param y the y coordinate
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
     * Declines the double cannon activation for the given player.
     * @param player the player declining the double cannon activation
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
     * Accepts the reward for the given player.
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
     * Declines the reward for the given player.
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
     * Removes an inhabitant from the specified coordinates for the given player.
     * @param player the player removing the inhabitant
     * @param x the x coordinate
     * @param y the y coordinate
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
     * Applies the effect of the current card for the given player.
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
     * Removes a battery from a component at the specified coordinates for the given player.
     * @param x the x coordinate
     * @param y the y coordinate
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
     * Checks and manages the turn transition for the current game state.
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
     * Chooses the best ship among players based on votes.
     * @param player the player casting the vote
     * @param playerWithBestShip the player with the best ship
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

    //END



    // ----------------------------------------------------
    // Game methods
    // ----------------------------------------------------
    /**
     * Gets the current position of the hourglass in the game.
     * @return the hourglass position
     */
    public int getHourGlassPosition(){
        return this.flightBoard.getHourGlassPosition();
    }

    /**
     * Gets the total number of positions the hourglass can occupy.
     * @return the number of hourglass positions
     */
    public int getNumHourGlassPositions(){
        return this.flightBoard.getNumHourGlassPositions();
    }

    /**
     * Sets the player ranking before drawing cards.
     * @param list the list of players in ranking order
     */
    public void setPlayerRankingBeforeDrawing(List<Player> list){
        this.playerRankingBeforeDrawing = list;
    }

    /**
     * Gets the player ranking before drawing cards.
     * @return the list of players in ranking order
     */
    public List<Player> getPlayerRankingBeforeDrawing(){
        return this.playerRankingBeforeDrawing;
    }

    /**
     * Sets the current state of the game.
     * @param state the new state to set
     */
    public void setState(State state) {
        this.currentState = state;
        this.internalState = 0;
        this.observerManager.updateAllStates();
    }
    /**
     * Gets the current state of the game.
     * @return the current state
     */
    public State getState() {
        return this.currentState;
    }
    /**
     * Gets the map of all states in the game.
     * @return the states map
     */
    public Map<String, State> getStatesMap() {
        return this.statesMap;
    }

    /**
     * Handles a player leaving the game, updating all necessary states and notifying other players.
     * @param player the player leaving the game
     * @throws Exception if an error occurs during the process
     */
    public void gameLeaveGame(Player player) throws Exception{
        this.players.remove(player);
        this.playerRankingBeforeDrawing.remove(player);
        this.flightBoard.removeRocket(player.getRocket());
        List<String> playersName = players.stream().map(Player::getName).collect(Collectors.toList());
        GameUpdateMessage update = createUpdateWithBuilder(
                "PLAYER_ABANDONED",
                player.getName() + " abandoned the game",
                true,
                null,
                message -> {
                    message.addModelUpdate("players", playersName);
                    message.addModelUpdate("flightboard_positions", this.flightBoard.getRocketsPositionsView());
                    message.addModelUpdate("all_players", this.allPlayers.stream().map(Player::getName).collect(Collectors.toList()));
                }
        );

        sendModelUpdate(update);

        // non controllo = 1 poiché significa che c'è almeno un altro player
        if (this.players.isEmpty())
        {
            this.sendConfirmBroadcast("No players left, game is over");
            this.setState(this.getStatesMap().get("REWARD"));
            this.observerManager.updateAllStates();
        }
    }

    /**
     * Continues the game for the given player, allowing them to make their move or action.
     * @param player the player continuing the game
     */
    public void continueGame(Player player) {
        try{
            this.currentState.continueGame(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Handles a player quitting the game, saving their position and updating all necessary states.
     * @param player the player quitting the game
     */
    public void gameQuitGame(Player player) {
        try {
            int rocketPosition = this.flightBoard.getRocketPosition(player.getRocket());
            int rocketLap = player.getRocket().getLap();
            this.disconnectedPlayersPositions.put(player.getName(), rocketPosition);
            this.disconnectedPlayersLaps.put(player.getName(), rocketLap);

            // NEW: Remove rocket from flight board
            this.flightBoard.removeRocket(player.getRocket());

        } catch (Exception e) {
            System.err.println("Could not save position for disconnected player: " + e.getMessage());
        }

        this.players.remove(player);
        this.disconnectedPlayers.add(player);
        this.playerRankingBeforeDrawing.remove(player);
        this.allPlayers.remove(player);

        if(this.currentPlayer != null && this.currentPlayer.equals(player)) {
            this.currentPlayer = null;
            checkTurn();
        }

        this.observerManager.removePlayerConnection(player.getName());

        List<String> playersName = players.stream().map(Player::getName).collect(Collectors.toList());
        List<String> allPlayersName = allPlayers.stream().map(Player::getName).collect(Collectors.toList());

        GameUpdateMessage update = createUpdateWithBuilder(
                "PLAYER_DISCONNECTED",
                player.getName() + " has disconnected from the game",
                true,
                null,
                message -> {
                    message.addModelUpdate("players", playersName);
                    message.addModelUpdate("all_players", allPlayersName);
                    message.addModelUpdate("flightboard_positions", this.flightBoard.getRocketsPositionsView());
                }
        );
        sendModelUpdate(update);

        if (this.allPlayers.isEmpty())
        {
            this.getGameManager().removeGame(this.getGameId());
            System.out.println("Game " + this.getGameId() + " removed from game manager");
            return;
        }

        if(this.players.size() == 0 && this.disconnectedPlayers.size() > 0) {
            this.sendConfirmBroadcast("All players disconnected, waiting for reconnections...");
        } else if(this.players.size() + this.disconnectedPlayers.size() == 0) {
            this.getGameManager().removeGame(this.getGameId());
            System.out.println("Game " + this.getGameId() + " removed from game manager");
            return;
        }

        if (!this.currentState.equals(this.getStatesMap().get("WAITING"))) {
            checkLastPlayerTimer();

        }

        System.out.println("Player " + player.getName() + " disconnected from game " + gameId);
    }

    /**
     * Adds a player to the game, updating all necessary states and notifying other players.
     * @param player the player to add
     */
    public void gameAddPlayer(Player player) {
        this.players.add(player);
        this.allPlayers.add(player);
    }

    /**
     * Places an inhabitant of a specific type at the specified coordinates for the given player.
     * @param player the player placing the inhabitant
     * @param inhabitantType the type of inhabitant to place
     * @param x the x coordinate
     * @param y the y coordinate
     */
    public void gamePlaceInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) {
        ShipComponent selected;
        try {
            selected = player.getShipBoard().getComponent(x, y);
            try {
                selected.addAnAstroDude(inhabitantType);
                if (inhabitantType == InhabitantsType.NORMAL) {
                    selected.addAnAstroDude(inhabitantType);
                }
            } catch (Exception e) {
                sendErrorMessage(player.getName(), e.getMessage());
                System.out.println(e);
            }
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

    /**
     * Gets the current player in the game.
     * @return the current player
     */
    public Player getCurrentPlayer() {
        return this.currentPlayer;
    }

    /**
     * Gets the assembling board of the game.
     * @return the assembling board
     */
    public AssemblingBoard getAssemblingBoard() {
        return this.assemblingBoard;
    }

    /**
     * Gets the flight board of the game.
     * @return the flight board
     */
    public FlightBoard getFlightBoard() {
        return this.flightBoard;
    }

    /**
     * Gets the list of players in the game.
     * @return the list of players
     */
    public List<Player> getPlayers() {
        return this.players;
    }

    /**
     * Gets the number of players in the game.
     * @return the number of players
     */
    public int getNumberOfPlayers() {
        return this.players.size();
    }

    /**
     * Sets the current player for the game.
     * @param player the player to set as current
     */
    public void setCurrentPlayer(Player player) {
        this.currentPlayer = player;
        if (this.currentCard != null) {
            this.currentCard.resetFireOrEngine();
        }
        this.observerManager.updateAllStates();
    }

    /**
     * Gets the deck used in the game.
     * @return the deck
     */
    public Deck getDeck() {
        return this.deck;
    }

    /**
     * Sets the deck to be used in the game.
     * @param deck the deck to set
     */
    public void setDeck(Deck deck) {
        this.deck = deck;
    }

    /**
     * Gets the current card being used in the game.
     * @return the current card
     */
    public Card getCurrentCard() {
        return this.currentCard;
    }

    /**
     * Gets the internal state of the game.
     * @return the internal state
     */
    public int getInternalState() {
        return this.internalState;
    }

    /**
     * Sets the internal state of the game.
     * @param i the new internal state
     */
    public void setInternalState(int i) {
        this.internalState = i;
         this.observerManager.updateAllStates();
         GameUpdateMessage updateMessage = createUpdateWithBuilder(
                 "POSITIONS_UPDATED",
                 "Positions updated",
                 true,
                    null,
                 message -> {
                     message.addModelUpdate("flightboard_positions", this.flightBoard.getRocketsPositionsView());
                 }
         );
        sendModelUpdate(updateMessage);
    }

    /**
     * Adds a quantity of resources of a specific type to the available resources in the game.
     * @param resourceType the type of resource to add
     * @param quantity the quantity of resource to add
     */
    public void addResources(ResourceType resourceType, int quantity) {
        this.availableResourceMap.put(resourceType, this.availableResourceMap.get(resourceType) - quantity);
    }

    /**
     * Removes a quantity of resources of a specific type from the available resources in the game.
     * @param resourceType the type of resource to remove
     * @param quantity the quantity of resource to remove
     * @throws Exception if the resource quantity is not available
     */
    public void removeResources(ResourceType resourceType, int quantity) throws Exception {
        if(this.availableResourceMap.get(resourceType)>=quantity){
            this.availableResourceMap.put(resourceType, this.availableResourceMap.get(resourceType) + quantity);
        } else {
            throw new Exception("Resource not available");
        }
    }

    /**
     * Gets the list of all players, including those not currently in the game.
     * @return the list of all players
     */
    public List<Player> getAllPlayers(){
        return this.allPlayers;
    }

    /**
     * Gets the map of available resources and their quantities.
     * @return the available resources map
     */
    public Map<ResourceType, Integer> getAvailableResources() {
        return this.availableResourceMap;
    }

    /**
     * Gets the current game level.
     * @return the game level
     */
    public int getGameLevel() {
        return this.gameLevel;
    }

    /**
     * Sets the current card for the game and updates the game state.
     * @param card the card to set as current
     */
    public void setCurrentCard(Card card) {
        this.currentCard = card;
        this.observerManager.updateAllStates();
    }

    /**
     * Gets a specific pile deck by index.
     * @param i the index of the pile deck (2, 3, or 4)
     * @return the pile deck
     * @throws Exception if the index is invalid
     */
    public PileDeck getPileDeck(int i) throws Exception {
        if(i<1 || i>4) throw new Exception("Invalid visible pile deck index (2, 3 or 4)");
        return this.pileDecks[i-1];
    }

    /**
     * Gets all cards from the visible pile decks.
     * @return the list of cards in the visible piles
     */
    public List<Card> getPileCards(){
        List<Card> cards = new ArrayList<>();
        for(PileDeck pileDeck : this.pileDecks){
            cards.addAll(pileDeck.getCards());
        }
        return cards;
    }

    /**
     * Starts the hourglass timer, triggering the moveHourglass method when time is up.
     * @param timer the hourglass timer to start
     */
    public void startHourGlassTimer(HourGlass timer) {
        Thread timerThread = new Thread(() -> {
            try {
                Thread.sleep(HOURGLASS_TIME * 1000); // 60 seconds
                timer.setExpired(true);
                try {
                    this.moveHourglass(null);
                } catch (Exception e) {
                    System.out.println(e);
                    this.finishAssembling();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                sendConfirmBroadcast("Stopped timer");
                System.out.println("Stopped timer");
            }
        });
        timerThread.setDaemon(true); // Set as daemon thread
        timerThread.start();
    }

    /**
     * Starts the waiting timer in the lobby, counting down until the game starts or players are insufficient.
     */
    public void startWaitingTimer() {
        if (this.players.size() < 2) {
            sendErrorBroadcast("Not enough players to start the game.");
            return;
        }
        Thread waitingThread = new Thread(() -> {
            try {
                for(int i=0; i < LOBBY_TIME; i++){
                    Thread.sleep(1000); // 1 second
                    System.out.println("Waiting for players to join... " + (LOBBY_TIME - i) + " seconds left to start the game.");
                    sendConfirmBroadcast("Waiting for players to join..." +  (LOBBY_TIME - i) + " seconds left to start the game.");
                }
                try {
                    startGame();
                } catch (Exception e) {
                    sendErrorBroadcast("Error starting game: " +  e.getMessage());
                    System.out.println("Error starting game: " + e.getMessage());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                sendConfirmBroadcast(e.getMessage());
                System.out.println("Stopped timer");
            }
        });
        waitingThread.setDaemon(true); // Set as daemon thread
        waitingThread.start();
    }

    /**
     * Finds a player by their name in the list of all players.
     * @param playerName the name of the player to find
     * @return the player object if found, null otherwise
     */
    public Player getPlayerByName(String playerName) {
        // Cerca il giocatore nella lista dei giocatori
        for (Player player : allPlayers) { // invece di players
            if (player.getName().equals(playerName)) {
                return player;
            }
        }
        return null; // o lanciare un'eccezione
    }

    /**
     * Gets the observer manager for handling player connections and disconnections.
     * @return the observer manager
     */
    public ObserverManager getObserverManager() {
        return this.observerManager;
    }

    /**
     * Creates a game update message with the specified parameters, allowing for custom model updates.
     * @param messageType the type of message
     * @param description the description of the message
     * @param broadcastToAll whether the message should be broadcast to all players
     * @param targetPlayer the specific player to target (if any)
     * @param builder a consumer to build the model updates for the message
     * @return the created game update message
     */
    public GameUpdateMessage createUpdateWithBuilder(String messageType, String description,
                                                     boolean broadcastToAll, String targetPlayer,
                                                     java.util.function.Consumer<GameUpdateMessage> builder) {
        GameUpdateMessage update;
        if (broadcastToAll) {
            update = new GameUpdateMessage(messageType, description);
        } else {
            update = new GameUpdateMessage(messageType, description, targetPlayer);
        }

        // Permetti al builder di popolare l'update
        builder.accept(update);

        return update;
    }

    // Metodo helper per inviare l'aggiornamento
    /**
     * Sends a model update message to the observer manager.
     * @param update the game update message to send
     */
    public void sendModelUpdate(GameUpdateMessage update) {
        this.observerManager.sendGameUpdate(update);
    }

    /**
     * Converts the shipboard state to a serializable map structure for updates.
     * @param shipBoard the shipboard to convert
     * @return the map representing the shipboard state
     */
    private Map<String, Object> shipBoardToMap(ShipBoard shipBoard) {
        Map<String, Object> data = new HashMap<>();

        data.put("width", shipBoard.getWidth());
        data.put("height", shipBoard.getHeight());
        data.put("x_offset", shipBoard.getXCellsOfSet());
        data.put("y_offset", shipBoard.getYCellsOfSet());
        data.put("total_battery", shipBoard.getTotalBattery());
        data.put("assembling_terminated", shipBoard.getAssemblingTerminated());
        data.put("no_construction_errors", shipBoard.getNoConstructionErrors());
        data.put("resource_map", this.ResourceMap(shipBoard));
        data.put("battery_map", BatteryMap(shipBoard));
        data.put("crew_map", CrewMap(shipBoard));
        data.put("num_cosmic_credits", shipBoard.getPlayer().getNumCosmicCredits());

        // Converti la griglia in una struttura serializzabile con dettagli dei componenti
        List<List<Map<String, Object>>> gridData = new ArrayList<>();
        List<List<String>> cellType = new ArrayList<>();

        for (int i = 0; i < shipBoard.getHeight(); i++) {
            List<Map<String, Object>> rowComponents = new ArrayList<>();
            List<String> rowCellTypes = new ArrayList<>();

            for (int j = 0; j < shipBoard.getWidth(); j++) {
                int realX = j + shipBoard.getXCellsOfSet();
                int realY = i + shipBoard.getYCellsOfSet();

                if (!shipBoard.isValidCoordinates(realX, realY)) {
                    // Cella non utilizzabile
                    rowComponents.add(null);
                    rowCellTypes.add("UNUSABLE");
                } else {
                    ShipComponent component = shipBoard.getComponent(realX, realY);
                    if (component != null) {
                        // Cella con componente - aggiungi dettagli
                        Map<String, Object> componentData = getComponentDetails(component);
                        rowComponents.add(componentData);
                        rowCellTypes.add("OCCUPIED");
                    } else {
                        // Cella vuota utilizzabile
                        rowComponents.add(null);
                        rowCellTypes.add("EMPTY");
                    }
                }
            }
            gridData.add(rowComponents);
            cellType.add(rowCellTypes);
        }

        data.put("grid", gridData);
        data.put("cell_types", cellType);

        return data;
    }

    // Nuovo metodo per ottenere i dettagli del componente
    /**
     * Gets the details of a ship component as a map structure.
     * @param component the component to get details from
     * @return the map representing the component details
     */
    private Map<String, Object> getComponentDetails(ShipComponent component) {
        Map<String, Object> details = new HashMap<>();

        details.put("type", component.getType().toString());
        details.put("flipped", component.isFlipped());
        details.put("welded", component.isWelded());
        details.put("rotated", component.getRotated());

        Map<String, Integer> connectors = new HashMap<>();
        connectors.put("NORTH", component.getConnectors(Side.NORTH));
        connectors.put("SOUTH", component.getConnectors(Side.SOUTH));
        connectors.put("EAST", component.getConnectors(Side.EAST));
        connectors.put("WEST", component.getConnectors(Side.WEST));
        details.put("connectors", connectors);
        details.put("imageUrl", component.getImageUrl());

        // Aggiungi dettagli specifici per tipo
        switch (component.getType()) {
            case CABIN:
                List<InhabitantsType> inhabitants = component.getInhabitants();
                details.put("inhabitants", inhabitants);
                details.put("inhabitants_count", inhabitants.size());
                if (component.getColor()!=null) { //centralcabincomponent
                    details.put("color", ((CentralCabinComponent) component).getColor().toString());
                }
                break;

            case CANNON:
                details.put("pointing", component.getPointing().toString());
                details.put("is_double", component.isDouble());
                break;

            case ENERGY_HOLDER:
                details.put("current_batteries", component.getNumOfBatteries());
                details.put("max_batteries", component.getSize());
                break;

            case ENGINE:
                details.put("pointing", component.getPointing().toString());
                details.put("is_double", component.isDouble());
                break;

            case HOLD:
                Map<ResourceType, Integer> resources = component.getResourceMap();
                details.put("size", component.getSize());
                details.put("resources", resources);
                details.put("is_special", component.isSpecial());
                break;

            case SHIELD:
                if (component.getPointingArray() != null) {
                    List<String> protectedSides = new ArrayList<>();
                    for (Side side : component.getPointingArray()) {
                        if (side != null) {
                            protectedSides.add(side.toString());
                        }
                    }
                    details.put("protected_sides", protectedSides);
                }
                break;

            case VITAL_SUPPORT:
                details.put("color", component.getVitalColor().toString());
                break;
        }

        return details;
    }

    /**
     * Converts the assembling board state to a serializable map structure for updates.
     * @param board the assembling board to convert
     * @return the map representing the assembling board state
     */
    private Map<String, Object> assemblingBoardToMap(AssemblingBoard board) {
        Map<String, Object> data = new HashMap<>();

        // Converti la flipped grid in una struttura dettagliata
        List<Map<String, Object>> flippedComponents = new ArrayList<>();
        ShipComponent[][] grid = board.getFlippedGrid();

        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                if (grid[i][j] != null) {
                    Map<String, Object> componentData = getComponentDetails(grid[i][j]);
                    componentData.put("x", i);
                    componentData.put("y", j);
                    flippedComponents.add(componentData);
                }
            }
        }

        data.put("flipped_components", flippedComponents);
        data.put("unflipped_count", board.getUnflippedComponents().size());
        data.put("grid_size", board.getFlippedGridSize());

        return data;
    }

    // Metodi per mandare i messaggi più frequenti

    /**
     * Sends an error message to a specific player.
     * @param name the name of the player
     * @param error the error message to send
     */
    public void sendErrorMessage(String name, String error) {
        GameUpdateMessage update = createUpdateWithBuilder(
                "ERROR",
                error,
                false,  // non broadcast, solo al giocatore specifico
                name,
                message -> {} // Consumer vuoto - nessun aggiornamento del model
        );

        sendModelUpdate(update);
    }

    /**
     * Broadcasts an error message to all players.
     * @param error the error message to broadcast
     */
    public void sendErrorBroadcast(String error) {
        GameUpdateMessage update = createUpdateWithBuilder(
                "ERROR",
                error,
                true,  // broadcast a tutti
                null,
                message -> {} // Consumer vuoto - nessun aggiornamento del model
        );

        sendModelUpdate(update);
    }

    /**
     * Sends a confirmation message to a specific player.
     * @param name the name of the player
     * @param confirm the confirmation message to send
     */
    public void sendConfirmMessage(String name, String confirm) {
        GameUpdateMessage update = createUpdateWithBuilder(
                "CONFIRM",
                confirm,
                false,  // non broadcast, solo al giocatore specifico
                name,
                message -> {} // Consumer vuoto - nessun aggiornamento del model
        );

        sendModelUpdate(update);
    }

    /**
     * Broadcasts a confirmation message to all players.
     * @param confirm the confirmation message to broadcast
     */
    public void sendConfirmBroadcast(String confirm) {
        GameUpdateMessage update = createUpdateWithBuilder(
                "CONFIRM",
                confirm,
                true,  // broadcast a tutti
                null,
                message -> {} // Consumer vuoto - nessun aggiornamento del model
        );

        sendModelUpdate(update);
    }

    /**
     * Updates the shipboard state for a specific player, sending the updated data to the client.
     * @param player the player whose shipboard is updated
     */
    public void updateShipBoard(Player player) {
        Map<String, Object> shipBoardData = shipBoardToMap(player.getShipBoard());
        Map<String, Map<String, Object>> otherShipBoards = new HashMap<>();
        otherShipBoards.put(player.getName(), shipBoardData);

        GameUpdateMessage update = createUpdateWithBuilder(
                "SHIP_BOARD_UPDATE",
                "Ship board di " + player.getName() + " aggiornata",
                false,  // non broadcast, solo al giocatore specifico
                player.getName(),
                message -> {
                    message.addModelUpdate("your_ship_board", shipBoardData);
                }
        );

        sendModelUpdate(update);

        players.stream()
                .filter(p->p!=player)
                .forEach(p-> {
                    sendModelUpdate(createUpdateWithBuilder(
                            "OTHER_PLAYER_UPDATED_SHIPBOARD",
                            player.getName() + " updated their ship board",
                            false,
                            p.getName(),
                            message -> {
                                message.addModelUpdate("other_ship_boards", otherShipBoards);
                            }
                    ));
         });
}

    /**
     * Updates the assembling board state for all players, sending the updated data to the clients.
     */
    public void updateAssemblingBoard() {
        Map<String, Object> assemblingBoardData = assemblingBoardToMap(this.assemblingBoard);

        GameUpdateMessage update = createUpdateWithBuilder(
                "ASSEMBLING_BOARD_UPDATE",
                "Assembling board aggiornata",
                true, // broadcast a tutti
                null,
                message -> {
                    message.addModelUpdate("assembling_board", assemblingBoardData);
                }
        );

        sendModelUpdate(update);
    }

    /**
     * Updates the parameters of the current card and notifies all players.
     * @param card the card whose parameters are updated
     */
    public void updateCardParameters(Card card) {
        // Ottieni tutti i parametri dalla carta (nessun instanceof!)
        Map<String, Object> updates = card.getAllParameters();

        // Invia l'aggiornamento
        GameUpdateMessage update = createUpdateWithBuilder(
                "CARD_DRAWN",
                "Carta pescata: " + card.getName(),
                true,
                null,
                message -> {
                    for (Map.Entry<String, Object> entry : updates.entrySet()) {
                        message.addModelUpdate(entry.getKey(), entry.getValue());
                    }
                }
        );

        sendModelUpdate(update);
    }

    /**
     * Serializes a list of booked components to a format suitable for network transmission.
     * @param bookedComponents the list of booked components to serialize
     * @return the serialized list of booked components
     */
    public List<Map<String, Object>> serializeBookedComponents(List<ShipComponent> bookedComponents) {
        List<Map<String, Object>> serializedComponents = new ArrayList<>();

        for (ShipComponent component : bookedComponents) {
            Map<String, Object> componentMap = serializeComponent(component);
            serializedComponents.add(componentMap);
        }

        return serializedComponents;
    }

    /**
     * Serializes the component that is currently being handled by the user.
     * @param component the component to serialize
     * @return the serialized component data
     */
    public Map<String, Object> serializeHandledComponent(ShipComponent component) {
        if (component == null) {
            return new HashMap<>();
        }
        return serializeComponent(component);
    }

    /**
     * Serializes a ship component to a map structure for network transmission.
     * @param component the component to serialize
     * @return the serialized component data
     */
    private Map<String, Object> serializeComponent(ShipComponent component) {
        Map<String, Object> componentMap = new HashMap<>();

        // Proprietà base
        componentMap.put("type", component.getType().toString());
        componentMap.put("flipped", component.isFlipped());
        componentMap.put("welded", component.isWelded());
        componentMap.put("imageUrl", component.getImageUrl());
        componentMap.put("rotated", component.getRotated());

        // Connettori
        Map<String, Integer> connectors = new HashMap<>();
        for (Side side : Side.values()) {
            connectors.put(side.toString(), component.getConnectors(side));
        }
        componentMap.put("connectors", connectors);

        // Proprietà specifiche per tipo
        switch (component.getType()) {
            case CABIN:
                CabinComponent cabin = (CabinComponent) component;
                componentMap.put("inhabitants", cabin.getInhabitants().stream()
                        .map(Enum::toString)
                        .collect(Collectors.toList()));
                componentMap.put("inhabitants_count", cabin.getInhabitants().size());
                componentMap.put("color", cabin.getColor());
                break;

            case CANNON:
                CannonComponent cannon = (CannonComponent) component;
                componentMap.put("pointing", cannon.getPointing().toString());
                componentMap.put("is_double", cannon.isDouble());
                break;

            case ENERGY_HOLDER:
                EnergyHolderComponent energyHolder = (EnergyHolderComponent) component;
                componentMap.put("current_batteries", energyHolder.getNumOfBatteries());
                componentMap.put("max_batteries", energyHolder.getSize());
                break;

            case ENGINE:
                EngineComponent engine = (EngineComponent) component;
                componentMap.put("pointing", engine.getPointing().toString());
                componentMap.put("is_double", engine.isDouble());
                break;

            case HOLD:
                HoldComponent hold = (HoldComponent) component;
                componentMap.put("resources", hold.getResourceMap().entrySet().stream()
                        .collect(Collectors.toMap(
                                e -> e.getKey().toString(),
                                Map.Entry::getValue
                        )));
                componentMap.put("size", hold.getSize());
                componentMap.put("is_special", hold.isSpecial());
                break;

            case SHIELD:
                ShieldComponent shield = (ShieldComponent) component;
                componentMap.put("protected_sides", Arrays.stream(shield.getPointingArray())
                        .map(Enum::toString)
                        .collect(Collectors.toList()));
                break;

            case VITAL_SUPPORT:
                VitalSupportComponent vital = (VitalSupportComponent) component;
                componentMap.put("color", vital.getVitalColor().toString());
                break;
        }

        return componentMap;
    }

    /**
     * Cleans up the game state and resources when the game is shutting down.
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

        public void skipAssembling(Player player) {
            try {

                // Create default shipboard with the selected layout
                createDefaultShipboard(player);

                this.flightBoard.initRocketPositions(player.getRocket());

                GameUpdateMessage update = createUpdateWithBuilder(
                        "UPDATE_POSITIONS",
                        "Positions updated",
                        true,
                        null,
                        message -> {
                            message.addModelUpdate("flightboard_positions", this.flightBoard.getRocketsPositionsView());
                        }
                );
                sendModelUpdate(update);

                if(flightBoard.getRockets().size() == this.getPlayers().size()) {
                    this.setCurrentPlayer(flightBoard.getFirstRocket().getPlayer());
                    this.setState(this.getStatesMap().get("DRAWING"));
                }
            } catch (Exception e) {
                sendErrorMessage(player.getName(), e.getMessage());
                System.out.println(e);
            }
        }

    private void createDefaultShipboard(Player player) {
        createShipboard0(player);
        // Update player's shipboard and notify clients
        updateShipBoard(player);
    }

    private void createShipboard0(Player player) {

        ShipBoard shipBoard = player.getShipBoard();

        Map<Side,Integer> map49;
        Map<Side,Integer> map59;
        Map<Side,Integer> map69;
        Map<Side,Integer> map89;
        Map<Side,Integer> map99;
        Map<Side,Integer> map109;
        Map<Side,Integer> map48;
        Map<Side,Integer> map58;
        Map<Side,Integer> map68;
        Map<Side,Integer> map78;
        Map<Side,Integer> map88;
        Map<Side,Integer> map98;
        Map<Side,Integer> map47;
        Map<Side,Integer> map57;
        Map<Side,Integer> map67;
        Map<Side,Integer> map77;
        Map<Side,Integer> map87;
        Map<Side,Integer> map56;
        Map<Side,Integer> map66;
        Map<Side,Integer> map76;
        Map<Side,Integer> map86;
        Map<Side,Integer> map65;
        Map<Side,Integer> map85;

        ShipComponent c89;
        ShipComponent c99;
        ShipComponent c58;
        ShipComponent c68;
        ShipComponent c78;
        ShipComponent c88;
        ShipComponent c98;
        ShipComponent c47;
        ShipComponent c57;
        ShipComponent c67;
        ShipComponent c77;
        ShipComponent c87;
        ShipComponent c56;
        ShipComponent c66;
        ShipComponent c76;
        ShipComponent c86;
        ShipComponent c65;
        ShipComponent c85;

        map89 = new HashMap<>();
        map89.put(Side.NORTH, 3);
        map89.put(Side.EAST, 0);
        map89.put(Side.WEST, 1);
        map89.put(Side.SOUTH, 0);
        c89 = new EnergyHolderComponent(map89,"/images/tiles/GT-new_tiles_16_for web5.jpg",2,2);
        try {
            c89.fillBattery();
            shipBoard.placeComponent(c89, 8, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } // OK

        map58 = new HashMap<>();
        map58.put(Side.NORTH, 0);
        map58.put(Side.WEST, 3);
        map58.put(Side.SOUTH, 1);
        map58.put(Side.EAST, 0);
        c58 = new ShieldComponent(map58,"/images/tiles/GT-new_tiles_16_for web155.jpg", Side.SOUTH);
        try {
            c58.leftRotate();
            c58.leftRotate();
            shipBoard.placeComponent(c58, 5, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } // ok

        map68 = new HashMap<>();
        map68.put(Side.WEST, 2);
        map68.put(Side.EAST, 0);
        map68.put(Side.NORTH, 0);
        map68.put(Side.SOUTH, 0);
        c68 = new SpecialHoldComponent(map68,"/images/tiles/GT-new_tiles_16_for web70.jpg",2,null);
        try {
            shipBoard.placeComponent(c68, 6, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } // ok

        map78 = new HashMap<>();
        map78.put(Side.NORTH, 0);
        map78.put(Side.SOUTH, 0);
        map78.put(Side.EAST, 0);
        map78.put(Side.WEST, 3);
        c78 = new VitalSupportComponent(map78,"/images/tiles/GT-new_tiles_16_for web139.jpg", AlienType.BROWN);
        try {
            c78.rightRotate();
            shipBoard.placeComponent(c78, 7, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } // ok

        map88 = new HashMap<>();
        map88.put(Side.NORTH, 1);
        map88.put(Side.SOUTH, 0);
        map88.put(Side.EAST, 3);
        map88.put(Side.WEST, 3);
        c88 = new ShipComponent(map88,"/images/tiles/GT-new_tiles_16_for web54.jpg");
        try {
            c88.rightRotate();
            shipBoard.placeComponent(c88, 8, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } // ok

        map98 = new HashMap<>();
        map98.put(Side.NORTH, 0);
        map98.put(Side.SOUTH, 1);
        map98.put(Side.EAST, 2);
        map98.put(Side.WEST, 3);
        c98 = new SpecialHoldComponent(map98,"/images/tiles/GT-new_tiles_16_for web62.jpg", 1,null);
        try {
            c98.rightRotate();
            shipBoard.placeComponent(c98, 9, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } // ok

        map99 = new HashMap<>();
        map99.put(Side.EAST, 1);
        map99.put(Side.NORTH, 3);
        map99.put(Side.SOUTH, 0);
        map99.put(Side.WEST, 0);
        c99 = new DoubleEngineComponent(map99, "/images/tiles/GT-new_tiles_16_for web95.jpg");
        try {
            shipBoard.placeComponent(c99, 9, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } // ok

        map47 = new HashMap<>();
        map47.put(Side.EAST, 0);
        map47.put(Side.NORTH, 0);
        map47.put(Side.SOUTH, 2);
        map47.put(Side.WEST, 0);
        c47 = new CannonComponent(map47, "/images/tiles/GT-new_tiles_16_for web103.jpg");
        try {
            c47.leftRotate();
            shipBoard.placeComponent(c47, 4, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } // ok

        map57 = new HashMap<>();
        map57.put(Side.WEST, 1);
        map57.put(Side.EAST, 3);
        map57.put(Side.SOUTH, 0);
        map57.put(Side.NORTH, 3);
        c57 = new ShipComponent(map57, "/images/tiles/GT-new_tiles_16_for web53.jpg");
        try {
            c57.rightRotate();
            c57.rightRotate();
            shipBoard.placeComponent(c57, 5, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } // ok

        map67 = new HashMap<>();
        map67.put(Side.WEST, 2);
        map67.put(Side.EAST, 0);
        map67.put(Side.NORTH, 2);
        map67.put(Side.SOUTH, 1);
        c67 = new HoldComponent(map67,"/images/tiles/GT-new_tiles_16_for web32.jpg", 2,null);
        try {
            c67.rightRotate();
            shipBoard.placeComponent(c67, 6, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } // ok

        try {
            shipBoard.removeComponent(7, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map77 = new HashMap<>();
        map77.put(Side.WEST, 3);
        map77.put(Side.NORTH, 3);
        map77.put(Side.SOUTH, 3);
        map77.put(Side.EAST, 3);
        List<InhabitantsType> list77 = new ArrayList<>();
        list77.add(InhabitantsType.NORMAL);
        list77.add(InhabitantsType.NORMAL);
        c77 = new CabinComponent(map77,"/images/tiles/GT-new_tiles_16_for web52.jpg", list77);
        try {
            shipBoard.placeComponent(c77, 7, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } // ok

        map87 = new HashMap<>();
        map87.put(Side.WEST, 3);
        map87.put(Side.NORTH, 1);
        map87.put(Side.SOUTH, 2);
        map87.put(Side.EAST, 0);
        List<InhabitantsType> list87 = new ArrayList<>();
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        c87 = new CabinComponent(map87,"/images/tiles/GT-new_tiles_16_for web49.jpg", list87);
        try {
            shipBoard.placeComponent(c87, 8, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } // ok

        map56 = new HashMap<>();
        map56.put(Side.EAST, 3);
        map56.put(Side.NORTH, 0);
        map56.put(Side.SOUTH, 0);
        map56.put(Side.WEST, 0);
        c56 = new DoubleCannonComponent(map56, "/images/tiles/GT-new_tiles_16_for web129.jpg");
        try {
            shipBoard.placeComponent(c56, 5, 6);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } // ok

        map66 = new HashMap<>();
        map66.put(Side.WEST, 0);
        map66.put(Side.SOUTH, 1);
        map66.put(Side.NORTH, 2);
        map66.put(Side.EAST, 2);
        c66 = new EnergyHolderComponent(map66,"/images/tiles/GT-new_tiles_16_for web16.jpg", 3,3);
        try {
            c66.fillBattery();
            c66.leftRotate();
            c66.leftRotate();
            shipBoard.placeComponent(c66, 6, 6);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } // ok

        map76 = new HashMap<>();
        map76.put(Side.SOUTH, 0);
        map76.put(Side.NORTH, 0);
        map76.put(Side.WEST, 1);
        map76.put(Side.EAST, 0);
        c76 = new EnergyHolderComponent(map76,"/images/tiles/GT-new_tiles_16_for web17.jpg", 3,3);
        try {
            c76.fillBattery();
            c76.leftRotate();
            shipBoard.placeComponent(c76, 7, 6);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } // ok

        map86 = new HashMap<>();
        map86.put(Side.SOUTH, 0);
        map86.put(Side.NORTH, 0);
        map86.put(Side.WEST, 1);
        map86.put(Side.EAST, 2);
        c86 = new SpecialHoldComponent(map86,"/images/tiles/GT-new_tiles_16_for web69.jpg",2,null);
        try {
            c86.leftRotate();
            shipBoard.placeComponent(c86, 8, 6);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } // ok


        map65 = new HashMap<>();
        map65.put(Side.SOUTH, 1);
        map65.put(Side.NORTH, 0);
        map65.put(Side.WEST, 0);
        map65.put(Side.EAST, 0);
        c65 = new CannonComponent(map65, "/images/tiles/GT-new_tiles_16_for web102.jpg");
        try {
            shipBoard.placeComponent(c65, 6, 5);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map85 = new HashMap<>();
        map85.put(Side.SOUTH, 2);
        map85.put(Side.NORTH, 0);
        map85.put(Side.WEST, 0);
        map85.put(Side.EAST, 0);
        c85 = new CannonComponent(map85, "/images/tiles/GT-new_tiles_16_for web103.jpg");
        try {
            shipBoard.placeComponent(c85, 8, 5);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } // ok
    }

    private Map<String, Map<String, Integer>> ResourceMap(ShipBoard board)
    {
        Map<String, Map<String, Integer>> holdResourcesCount = new HashMap<>();
        List<int[]> coordinates = board.getAllCoordinates(ShipComponentType.HOLD);

        for (int[] coord : coordinates) {
            ShipComponent hold = board.getComponent(coord[0], coord[1]);

            // Check if the hold has resources
            boolean hasResource = hold.getResourceMap().values().stream().anyMatch(v -> v > 0);

            // Add the hold to the list if it has resources
            if (hasResource) {
                // Usa stringa come chiave invece di int[]
                String coordKey = coord[0] + "," + coord[1];

                // Convert enum keys to string using toString()
                Map<String, Integer> resourceMapAsString = hold.getResourceMap().entrySet().stream()
                        .collect(Collectors.toMap(
                                entry -> entry.getKey().toString(),  // enum -> string
                                entry -> entry.getValue()            // mantieni il valore Integer
                        ));

                holdResourcesCount.put(coordKey, resourceMapAsString);
            }
        }

        return holdResourcesCount;
    }

    private Map<String, List<String>> CrewMap(ShipBoard board) {
        List<int[]> cabinCoords = board.getAllCoordinates(ShipComponentType.CABIN);

        // Get the list of cabins with crew members
        Map<String, List<String>> cabinInhabitantsCount = new HashMap<>();
        for (int[] coord : cabinCoords) {
            ShipComponent cabin = board.getComponent(coord[0], coord[1]);
            if (!cabin.getInhabitants().isEmpty()) {
                // Usa stringa come chiave invece di int[]
                String coordKey = coord[0] + "," + coord[1];
                cabinInhabitantsCount.put(coordKey, cabin.getInhabitants().stream()
                        .map(c -> c.toString())
                        .collect(Collectors.toList()));
            }
        }
        return cabinInhabitantsCount;
    }

    private Map<String, Integer> BatteryMap(ShipBoard board) {
        List<int[]> cabinCoords = board.getAllCoordinates(ShipComponentType.ENERGY_HOLDER);

        // Get the list of cabins with crew members
        Map<String, Integer> batteryCount = new HashMap<>();
        for (int[] coord : cabinCoords) {
            ShipComponent cabin = board.getComponent(coord[0], coord[1]);
            if (cabin.getNumOfBatteries() > 0) {
                // Usa stringa come chiave invece di int[]
                String coordKey = coord[0] + "," + coord[1];
                batteryCount.put(coordKey, cabin.getNumOfBatteries());
            }
        }
        return batteryCount;
    }

}