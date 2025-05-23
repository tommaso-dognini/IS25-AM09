package it.polimi.ingsw.is25am09.Model.Game;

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

import java.util.*;
import java.util.stream.Collectors;

public class Game implements GameInterface {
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

    public GameManager getGameManager() {
        return this.gameManager;
    }

    public String getGameId(){
        return this.gameId;
    }

    // Initializes the game loading FlightBoard, ShipComponents and Cards and resources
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

    // NEW: Send complete game state to reconnected player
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
    @Override
    public List<Player> getDisconnectedPlayers() {
        return new ArrayList<>(disconnectedPlayers);
    }

    // NEW: Check if a player is disconnected
    public boolean isPlayerDisconnected(String playerName) {
        return disconnectedPlayers.stream().anyMatch(p -> p.getName().equals(playerName));
    }

    // Nuovo metodo da aggiungere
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
                            false,  // Non broadcast, solo al giocatore che sta provando ad aggiungersi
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

    public void checkCardPile(Player player, int index)  {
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

                // Aggiungi dettagli specifici per tipo di carta
                if (card instanceof AbandonedShipCard) {
                    cardDetails.append("Type: ABANDONED_SHIP\n");
                    cardDetails.append("Price in crew: ").append(card.getPriceInCrew()).append("\n");
                    cardDetails.append("Cosmic credits: ").append(card.getNumCosmicCredits()).append("\n");
                }
                else if (card instanceof AbandonedStationCard) {
                    cardDetails.append("Type: ABANDONED_STATION\n");
                    cardDetails.append("Crew needed: ").append(card.getCrewNumberNeeded()).append("\n");
                    // Aggiungi le risorse
                    for (ResourceType type : ResourceType.values()) {
                        int quantity = card.getResourceQuantity(type);
                        if (quantity > 0) {
                            cardDetails.append(type).append(": ").append(quantity).append("\n");
                        }
                    }
                }
                else if (card instanceof EpidemyCard) {
                    cardDetails.append("Type: EPIDEMY\n");
                }
                else if (card instanceof MeteorShowerCard) {
                    cardDetails.append("Type: METEOR_SHOWER\n");
                    cardDetails.append("Meteors: ").append(card.getMeteorsList().size()).append("\n");
                }
                else if (card instanceof OpenSpaceCard) {
                    cardDetails.append("Type: OPEN_SPACE\n");
                }
                else if (card instanceof PiratesCard) {
                    cardDetails.append("Type: PIRATES\n");
                    cardDetails.append("Cosmic credits: ").append(card.getNumCosmicCredits()).append("\n");
                    cardDetails.append("Fire power: ").append(card.getFirePower()).append("\n");
                    cardDetails.append("Shots: ").append(card.getShotsList().size()).append("\n");
                }
                else if (card instanceof PlanetsCard) {
                    cardDetails.append("Type: PLANETS\n");
                }
                else if (card instanceof SlaversCard) {
                    cardDetails.append("Type: SLAVERS\n");
                    cardDetails.append("Cosmic credits: ").append(card.getNumCosmicCredits()).append("\n");
                    cardDetails.append("Fire power: ").append(card.getFirePower()).append("\n");
                    cardDetails.append("Crew to remove: ").append(card.getCrewNumberToRemove()).append("\n");
                }
                else if (card instanceof SmugglersCard) {
                    cardDetails.append("Type: SMUGGLERS\n");
                    cardDetails.append("Penalty points: ").append(card.getPenaltyPoints()).append("\n");
                    cardDetails.append("Fire power: ").append(card.getFirePower()).append("\n");
                    cardDetails.append("Reward: ").append(card.getReward()).append("\n");
                }
                else if (card instanceof StarDustCard) {
                    cardDetails.append("Type: STAR_DUST\n");
                }
                else if (card instanceof WarZoneCard) {
                    cardDetails.append("Type: WAR_ZONE\n");
                    cardDetails.append("War zone lines: ").append(card.getWarZoneLines().length).append("\n");
                    cardDetails.append("Penalty lines: ").append(card.getPenaltyLines().length).append("\n");
                    cardDetails.append("Shots: ").append(card.getShotsList().size()).append("\n");
                }

                cardDetails.append("\n-------------------\n");
            }

            // Invia il messaggio di conferma con i dettagli delle carte
            sendConfirmMessage(player.getName(), cardDetails.toString());

        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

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

            players.stream()
                    .filter(p->p!=player)
                    .forEach(p-> {
                        Map<String, Map<String, Object>> otherShipBoards = new HashMap<>();
                        players.stream()
                                .filter(p -> p!=player)
                                .forEach(p -> otherShipBoards.put(p.getName(), shipBoardToMap(p.getShipBoard())));

                    });


        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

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
    public void removeComponent(Player player, int x, int y) {
        try {
            this.currentState.removeComponent(player, x, y);
            updateShipBoard(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }
    public void endChecking(Player player) {
        try {
            this.currentState.endChecking();
            updateShipBoard(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         

    }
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
    public void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) {
        try {
            this.currentState.placeInhabitant(player, inhabitantType, x, y);
            updateShipBoard(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }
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
    public void acceptEnginePower(int x, int y, Player player) {
        try{
            this.currentState.acceptEnginePower(x, y, player);
            sendConfirmMessage(player.getName(), "You have accepted the engine power. Batteries remaining: " + player.getShipBoard().getTotalBattery() + "Remaining components: " + currentCard.getFireOrCannonCoordinates());
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void declineEnginePower(int x, int y, Player player) {
        try{
            this.currentState.declineEnginePower(x, y, player);
            sendConfirmMessage(player.getName(), "You have declined the engine power. Remaining components: " + currentCard.getFireOrCannonCoordinates());
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void declineFirePower(int x, int y, Player player) {
        try{
            this.currentState.declineFirePower(x, y, player);
            sendConfirmMessage(player.getName(), "You have declined the fire power. Remaining components: " + currentCard.getFireOrCannonCoordinates());
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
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
    public void acceptPaymentAndReward(Player player) {
        try{
            this.currentState.acceptPaymentAndReward(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void removeAstro(int x, int y, Player player) {
        try{
            this.currentState.removeAstro(x, y, player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void decline(Player player) {
        try{
            this.currentState.decline(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void accept(Player player) {
        try{
            this.currentState.accept(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void stopEffect(Player player) {
        try{
            this.currentState.stopEffect(player);
            updateShipBoard(player);

        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) {
        try {
            this.currentState.removeResources(x, y, resourceType, quantity, player);
            updateShipBoard(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) {
        try {
            this.currentState.addResources(x, y, resourceType, quantity, player);
            updateShipBoard(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }
    public void choosePlanet(Player player, int planetIndex) {
        try {
            this.currentState.choosePlanet(player, planetIndex);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void removeBatteryFromComponent(int x, int y, Player player) {
        try {
            this.currentState.removeBatteryFromComponent(x, y, player);
            updateShipBoard(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void removeRare(int x, int y, int quantity, Player player) {
        try {
            this.currentState.removeRare(x, y, quantity, player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void rollShotDice(Player player, Dice dice) {
        try {
            this.currentState.rollShotDice(player, dice);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void declineShield(Player player) {
        try {
            this.currentState.declineShield(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void activateShield(Player player, int x, int y) {
        try {
            this.currentState.activateShield(player, x, y);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void rollMeteorDice(Player player, Dice dice) {
        try {
            this.currentState.rollMeteorDice(player, dice);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void activateDoubleCannon(Player player, int x, int y) {
        try {
            this.currentState.activateDoubleCannon(player, x, y);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void declineDoubleCannon(Player player) {
        try {
            this.currentState.declineDoubleCannon(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void acceptReward(Player player) {
        try {
            this.currentState.acceptReward(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void declineReward(Player player) {
        try {
            this.currentState.declineReward(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void removeAnInhabitant(Player player, int x, int y) {
        try {
            this.currentState.removeAnInhabitant(player, x, y);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }
    public void applyEffect(Player player) {
        try {
            this.currentState.applyEffect(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
         
    }

    // callable also from ACTIVATE //method of current card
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

    public void checkTurn() {
        try {
            this.currentState.checkTurn();
        } catch (Exception e) {
            sendErrorBroadcast(e.getMessage());
            System.out.println(e);
        }
    }

    //REWARD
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
    public int getHourGlassPosition(){
        return this.flightBoard.getHourGlassPosition();
    }

    public int getNumHourGlassPositions(){
        return this.flightBoard.getNumHourGlassPositions();
    }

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
        this.observerManager.updateAllStates();
    }
    public State getState() {
        return this.currentState;
    }
    public Map<String, State> getStatesMap() {
        return this.statesMap;
    }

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

    public void continueGame(Player player) {
        try{
            this.currentState.continueGame(player);
        } catch (Exception e) {
            sendErrorMessage(player.getName(), e.getMessage());
            System.out.println(e);
        }
    }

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
        }

        if(this.players.size() == 0 && this.disconnectedPlayers.size() > 0) {
            this.sendConfirmBroadcast("All players disconnected, waiting for reconnections...");
        } else if(this.players.size() + this.disconnectedPlayers.size() == 0) {
            this.getGameManager().removeGame(this.getGameId());
            System.out.println("Game " + this.getGameId() + " removed from game manager");
        }

        checkLastPlayerTimer();
        System.out.println("Player " + player.getName() + " disconnected from game " + gameId);
    }

    public void gameAddPlayer(Player player) {
        this.players.add(player);
        this.allPlayers.add(player);
    }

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

    public int getNumberOfPlayers() {
        return this.players.size();
    }

    public void setCurrentPlayer(Player player) {
        this.currentPlayer = player;
        if (this.currentCard != null) {
            this.currentCard.resetFireOrEngine();
        }
        this.observerManager.updateAllStates();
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
         this.observerManager.updateAllStates();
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
        this.observerManager.updateAllStates();
    }

    public PileDeck getPileDeck(int i) throws Exception {
        if(i<1 || i>4) throw new Exception("Invalid visible pile deck index (2, 3 or 4)");
        return this.pileDecks[i-1];
    }

    public List<Card> getPileCards(){
        List<Card> cards = new ArrayList<>();
        for(PileDeck pileDeck : this.pileDecks){
            cards.addAll(pileDeck.getCards());
        }
        return cards;
    }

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

    public Player getPlayerByName(String playerName) {
        // Cerca il giocatore nella lista dei giocatori
        for (Player player : players) {
            if (player.getName().equals(playerName)) {
                return player;
            }
        }
        return null; // o lanciare un'eccezione
    }

    public ObserverManager getObserverManager() {
        return this.observerManager;
    }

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
    public void sendModelUpdate(GameUpdateMessage update) {
        this.observerManager.sendGameUpdate(update);
    }

    private Map<String, Object> shipBoardToMap(ShipBoard shipBoard) {
        Map<String, Object> data = new HashMap<>();

        data.put("width", shipBoard.getWidth());
        data.put("height", shipBoard.getHeight());
        data.put("x_offset", shipBoard.getXCellsOfSet());
        data.put("y_offset", shipBoard.getYCellsOfSet());
        data.put("total_battery", shipBoard.getTotalBattery());
        data.put("assembling_terminated", shipBoard.getAssemblingTerminated());
        data.put("no_construction_errors", shipBoard.getNoConstructionErrors());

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
                if (component instanceof CentralCabinComponent) {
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

    public void updateShipBoard(Player player) {
        Map<String, Object> shipBoardData = shipBoardToMap(player.getShipBoard());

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
    }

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

    public void updateCardParameters(Card card) {
        // Converte la carta in Map per aggiungere al GameUpdateMessage
        Map<String, Object> updates = new HashMap<>();

        // Parametri comuni a tutte le carte
        updates.put("day_to_use", card.getDayToUse());
        updates.put("imageUrl", card.getImageUrl());

        // Parametri specifici per tipo di carta
        if (card instanceof AbandonedShipCard) {
            updates.put("price_in_crew", card.getPriceInCrew());
            updates.put("num_cosmic_credits", card.getNumCosmicCredits());
        }
        else if (card instanceof AbandonedStationCard) {
            updates.put("crew_number_needed", card.getCrewNumberNeeded());
            // Converti le risorse in map serializabile
            Map<String, Integer> resourcesMap = new HashMap<>();
            for (ResourceType type : ResourceType.values()) {
                int quantity = card.getResourceQuantity(type);
                if (quantity > 0) {
                    resourcesMap.put(type.toString(), quantity);
                }
            }
            updates.put("resources", resourcesMap);
        }
        else if (card instanceof MeteorShowerCard) {
            List<Meteor> meteorList = card.getMeteorsList();
            List<Map<String, Object>> meteorData = new ArrayList<>();
            for (int i = 0; i < meteorList.size(); i++) {
                Meteor meteor = meteorList.get(i);
                Map<String, Object> meteorInfo = new HashMap<>();
                meteorInfo.put("index", i);
                meteorInfo.put("size", meteor.getSize());
                meteorInfo.put("side", meteor.getSide().toString());
                meteorData.add(meteorInfo);
            }
            updates.put("meteor_list", meteorData);
        }
        else if (card instanceof PlanetsCard) {
            // Nota: la planets_map viene aggiornata durante il gioco, non all'inizio
            updates.put("planets_map", new HashMap<>());
        }
        else if (card instanceof PiratesCard) {
            updates.put("num_cosmic_credits", card.getNumCosmicCredits());
            updates.put("fire_power", card.getFirePower());

            List<Shot> shotsList = card.getShotsList();
            List<Map<String, Object>> shotsData = new ArrayList<>();
            for (int i = 0; i < shotsList.size(); i++) {
                Shot shot = shotsList.get(i);
                Map<String, Object> shotInfo = new HashMap<>();
                shotInfo.put("index", i);
                shotInfo.put("size", shot.getSize());
                shotInfo.put("side", shot.getSide().toString());
                shotsData.add(shotInfo);
            }
            updates.put("shots_list", shotsData);
        }
        else if (card instanceof SlaversCard) {
            updates.put("num_cosmic_credits", card.getNumCosmicCredits());
            updates.put("fire_power", card.getFirePower());
            updates.put("crew_number_to_remove", card.getCrewNumberToRemove());
        }
        else if (card instanceof SmugglersCard) {
            updates.put("penalty_points", card.getPenaltyPoints());
            updates.put("fire_power", card.getFirePower());
            updates.put("reward", card.getReward());
            // rarest viene aggiornato durante il gioco, non all'inizio
        }
        else if (card instanceof EpidemyCard) {
            // Solo dayToUse, già aggiunto
        }
        else if (card instanceof OpenSpaceCard) {
            // Solo dayToUse, già aggiunto
        }
        else if (card instanceof StarDustCard) {
            // Solo dayToUse, già aggiunto
        }
        else if (card instanceof WarZoneCard) {
            WarZoneLine[] warZoneLines = card.getWarZoneLines();
            List<String> warZoneLinesData = new ArrayList<>();
            for (WarZoneLine line : warZoneLines) {
                warZoneLinesData.add(line.toString());
            }
            updates.put("war_zone_lines", warZoneLinesData);

            PenaltyLine[] penaltyLines = card.getPenaltyLines();
            List<String> penaltyLinesData = new ArrayList<>();
            for (PenaltyLine line : penaltyLines) {
                penaltyLinesData.add(line.toString());
            }
            updates.put("penalty_lines", penaltyLinesData);

            int[] penaltyValues = card.getPenaltyValues();
            List<Integer> penaltyValuesData = new ArrayList<>();
            for (int value : penaltyValues) {
                penaltyValuesData.add(value);
            }
            updates.put("penalty_values", penaltyValuesData);

            List<Shot> shotsList = card.getShotsList();
            List<Map<String, Object>> shotsData = new ArrayList<>();
            for (int i = 0; i < shotsList.size(); i++) {
                Shot shot = shotsList.get(i);
                Map<String, Object> shotInfo = new HashMap<>();
                shotInfo.put("index", i);
                shotInfo.put("size", shot.getSize());
                shotInfo.put("side", shot.getSide().toString());
                shotsData.add(shotInfo);
            }
            updates.put("shots_list", shotsData);

            updates.put("price_in_resources", 0);
            updates.put("penalty_line", 0);
        }

        // Parametri di stato iniziali comuni (vengono aggiornati durante il gioco)
        updates.put("shots_direction", new ArrayList<>());
        updates.put("shot_index", 0);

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

    // In ShipBoard o dove gestisci il modello
    public List<Map<String, Object>> serializeBookedComponents(List<ShipComponent> bookedComponents) {
        List<Map<String, Object>> serializedComponents = new ArrayList<>();

        for (ShipComponent component : bookedComponents) {
            Map<String, Object> componentMap = serializeComponent(component);
            serializedComponents.add(componentMap);
        }

        return serializedComponents;
    }

    // Se hai un component corrente che l'utente sta manipolando
    public Map<String, Object> serializeHandledComponent(ShipComponent component) {
        if (component == null) {
            return new HashMap<>();
        }
        return serializeComponent(component);
    }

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
     * Metodo per shutdown completo del gioco
     */
    public void shutdownGame() {
        System.out.println("Shutting down Game: " + gameId);

        // Ferma tutti i timer attivi
        stopLastPlayerTimer();


        // Cleanup degli observer
        if (observerManager != null) {
            observerManager.cleanup();
        }

        System.out.println("Game shutdown complete: " + gameId);
    }

}
