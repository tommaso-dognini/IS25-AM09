# Automa a Stati del Gioco

## Panoramica del State Pattern

Il sistema Galaxy Trucker implementa il **State Pattern** per gestire le fasi del gioco attraverso un automa a stati finiti. Ogni stato rappresenta una fase specifica del gioco con comportamenti e transizioni ben definite.

## Architettura degli Stati

### Interfaccia State
```java
public interface State {
    void quitGame(Player player) throws Exception;
    void leaveGame(Player player) throws Exception;
    void continueGame(Player player) throws Exception;
    void addPlayer(String name) throws Exception;
    void startGame() throws Exception;
    
    void setBookedComponent(Player player) throws Exception;
    void pickComponent(Player player) throws Exception;
    void pickComponent(Player player, int gridX, int gridY) throws Exception;
    void pickComponentFromShipBoard(Player player, int x, int y) throws Exception;
    void pickComponentFromBookedComponents(Player player, int index) throws Exception;
    void placeComponent(Player player, int x, int y) throws Exception;
    void throwComponent(Player player) throws Exception;
    void throwComponent(Player player, int gridX, int gridY) throws Exception;
    void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) throws Exception;
    void rotateComponent(Player player, int x, int y, boolean clockwise) throws Exception;
    void rotateComponent(Player player, boolean clockwise) throws Exception;
    void rotateComponent(Player player, int nTimes, boolean clockwise) throws Exception;
    
    void checkCardPile(Player player, int index) throws Exception;
    void moveHourglass(Player player) throws Exception;
    void finishAssembling(Player player, int position) throws Exception;
    void finishAssembling() throws Exception;
    void startChecking() throws Exception;
    void removeComponent(Player player, int x, int y) throws Exception;
    void endChecking() throws Exception;
    
    void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception;
    void finishPlacingInhabitants(Player player) throws Exception;
    
    void getFirstCard(Player player) throws Exception;
    void acceptEnginePower(int x, int y, Player player) throws Exception;
    void declineEnginePower(int x, int y, Player player) throws Exception;
    void declineFirePower(int x, int y, Player player) throws Exception;
    void acceptFirePower(int x, int y, Player player) throws Exception;
    void acceptPaymentAndReward(Player player) throws Exception;
    void removeAstro(int x, int y, Player player) throws Exception;
    void decline(Player player) throws Exception;
    void accept(Player player) throws Exception;
    void stopEffect(Player player) throws Exception;
    
    void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception;
    void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception;
    void choosePlanet(Player player, int planetIndex) throws Exception;
    void removeBatteryFromComponent(int x, int y, Player player) throws Exception;
    void removeRare(int x, int y, int quantity, Player player) throws Exception;
    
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
    void removeBattery(int x, int y, Player player) throws Exception;
    void checkTurn() throws Exception;
    void chooseBestShip(Player player, Player playerWithBestShip) throws Exception;
}
```

### Stati del Gioco

Il sistema implementa **10 stati concreti** che gestiscono le diverse fasi del gioco:

#### 1. **WaitingState** - Attesa Giocatori
```java
public class WaitingState implements State {
    private Game game;
    
    public WaitingState(Game game) {
        this.game = game;
    }
    
    @Override
    public String addPlayer(String name) {
        if (game.getPlayers().size() < 4) {
            Player newPlayer = new Player(name);
            game.addPlayer(newPlayer);
            
            // Auto-start when minimum players reached
            if (game.getPlayers().size() >= 2) {
                game.setState(game.getAssemblingState());
            }
            
            game.getObserverManager().updateAllStates();
            return "Player added successfully";
        }
        return "Game is full";
    }
    
    @Override
    public void startGame() {
        if (game.getPlayers().size() >= 2) {
            game.setState(game.getAssemblingState());
            game.getObserverManager().updateAllStates();
        }
    }
    
    // Other actions not allowed during waiting
    @Override
    public void pickComponent(Player player, String componentId) {
        throw new UnsupportedOperationException("Cannot pick components during waiting phase");
    }
}
```

**Caratteristiche:**
- **Entry condition**: Creazione nuova partita
- **Actions allowed**: Solo aggiunta giocatori e avvio partita
- **Exit condition**: Raggiunto numero minimo giocatori (2-4)
- **Next state**: AssemblingState

#### 2. **AssemblingState** - Fase di Assemblaggio
```java
public class AssemblingState implements State {
    private Game game;
    
    public AssemblingState(Game game) {
        this.game = game;
    }
    
    @Override
    public void pickComponent(Player player, String componentId) {
        // Validate component availability
        if (game.getAssemblingBoard().isComponentAvailable(componentId)) {
            ShipComponent component = game.getAssemblingBoard().getComponent(componentId);
            player.setHandledComponent(component);
            game.getAssemblingBoard().removeComponent(componentId);
            game.getObserverManager().updateAllStates();
        }
    }
    
    @Override
    public void placeComponent(Player player, String componentId, int x, int y) {
        ShipComponent component = player.getHandledComponent();
        if (component != null && component.getId().equals(componentId)) {
            boolean placed = player.getShipBoard().placeComponent(component, x, y);
            if (placed) {
                player.setHandledComponent(null);
                game.getObserverManager().updateAllStates();
            }
        }
    }
    
    @Override
    public void finishAssembling(Player player) {
        player.setAssemblingFinished(true);
        
        // Check if all players finished
        boolean allFinished = game.getPlayers().stream()
            .allMatch(Player::isAssemblingFinished);
            
        if (allFinished) {
            game.setState(game.getShipCheckingState());
        }
        
        game.getObserverManager().updateAllStates();
    }
    
    @Override
    public void rotateHandlingComponent(Player player, String componentId) {
        ShipComponent component = player.getHandledComponent();
        if (component != null && component.getId().equals(componentId)) {
            component.rotate();
            game.getObserverManager().updateAllStates();
        }
    }
    
    // Other methods throw UnsupportedOperationException
    @Override
    public void getFirstCard(Player player) {
        throw new UnsupportedOperationException("Cannot draw cards during assembling phase");
    }
}
```

**Caratteristiche:**
- **Entry condition**: Da WaitingState quando sufficienti giocatori
- **Actions allowed**: Pick component, place component, rotate component, finish assembling
- **Time management**: Players can finish individually or be timed out
- **Exit condition**: Tutti i giocatori hanno finito l'assemblaggio
- **Next state**: ShipCheckingState

#### 3. **ShipCheckingState** - Verifica Astronavi
```java
public class ShipCheckingState implements State {
    private Game game;
    
    public ShipCheckingState(Game game) {
        this.game = game;
    }
    
    // This state typically handles automatic ship validation
    // Players cannot perform actions during this phase
    // The game automatically validates each player's ship for:
    // - Structural integrity (components connected properly)
    // - Required components (cabins, engines, etc.)
    // - Component placement rules
    
    @Override
    public void continueGame(Player player) {
        // Allow player to acknowledge ship check results
        player.setShipCheckAcknowledged(true);
        
        // Check if all players acknowledged
        boolean allAcknowledged = game.getPlayers().stream()
            .allMatch(Player::isShipCheckAcknowledged);
            
        if (allAcknowledged) {
            // Transition to next phase based on game configuration
            game.setState(game.getInhabitantsPlacingState());
        }
        
        game.getObserverManager().updateAllStates();
    }
    
    // Most actions are not allowed during ship checking
    @Override
    public void pickComponent(Player player, String componentId) {
        throw new UnsupportedOperationException("Cannot pick components during ship checking");
    }
    
    @Override
    public void placeComponent(Player player, String componentId, int x, int y) {
        throw new UnsupportedOperationException("Cannot place components during ship checking");
    }
}
```

**Caratteristiche:**
- **Entry condition**: Da AssemblingState quando tutti hanno finito
- **Actions allowed**: Solo acknowledgment dei risultati di controllo
- **Validation rules**: Connessioni, componenti obbligatori, integrità strutturale
- **Exit condition**: Tutti i giocatori hanno confermato i risultati
- **Next state**: InhabitantsPlacingState

#### 4. **InhabitantsPlacingState** - Piazzamento Abitanti
```java
public class InhabitantsPlacingState implements State {
    private Game game;
    
    public InhabitantsPlacingState(Game game) {
        this.game = game;
    }
    
    @Override
    public void placeInhabitant(Player player, String inhabitantType, int x, int y) {
        // Validate placement position on ship board
        if (player.getShipBoard().canPlaceInhabitant(inhabitantType, x, y)) {
            player.getShipBoard().placeInhabitant(inhabitantType, x, y);
            game.getObserverManager().updateAllStates();
        }
    }
    
    @Override
    public void removeAnInhabitant(Player player, int x, int y) {
        if (player.getShipBoard().hasInhabitantAt(x, y)) {
            player.getShipBoard().removeInhabitantAt(x, y);
            game.getObserverManager().updateAllStates();
        }
    }
    
    @Override
    public void finishPlacingInhabitants(Player player) {
        player.setInhabitantsPlacementFinished(true);
        
        // Check if all players finished placing inhabitants
        boolean allFinished = game.getPlayers().stream()
            .allMatch(Player::isInhabitantsPlacementFinished);
            
        if (allFinished) {
            game.setState(game.getDrawingState());
        }
        
        game.getObserverManager().updateAllStates();
    }
    
    // Other actions not allowed during inhabitants placement
    @Override
    public void pickComponent(Player player, String componentId) {
        throw new UnsupportedOperationException("Cannot pick components during inhabitants placement");
    }
}
```

**Caratteristiche:**
- **Entry condition**: Da ShipCheckingState dopo validazione astronavi
- **Actions allowed**: Place/remove inhabitants, finish placement
- **Placement rules**: Inhabitants must be placed in cabins
- **Exit condition**: Tutti i giocatori hanno finito il piazzamento
- **Next state**: DrawingState

#### 5. **DrawingState** - Pesca Carte
```java
public class DrawingState implements State {
    private Game game;
    
    public DrawingState(Game game) {
        this.game = game;
    }
    
    @Override
    public void getFirstCard(Player player) {
        if (game.isCurrentPlayer(player)) {
            Card drawnCard = game.getMainDeck().drawCard();
            game.setCurrentCard(drawnCard);
            
            // Transition to appropriate state based on card type
            if (drawnCard.requiresActivation()) {
                game.setState(game.getActivateState());
            } else {
                game.setState(game.getTurnState());
            }
            
            game.getObserverManager().updateAllStates();
        }
    }
    
    @Override
    public void checkCardPile(Player player) {
        // Allow player to examine the card pile
        if (game.isCurrentPlayer(player)) {
            game.showCardPile(player);
        }
    }
    
    // Other actions not allowed during drawing phase
    @Override
    public void placeComponent(Player player, String componentId, int x, int y) {
        throw new UnsupportedOperationException("Cannot place components during drawing phase");
    }
}
```

**Caratteristiche:**
- **Entry condition**: Da InhabitantsPlacingState dopo piazzamento
- **Actions allowed**: getFirstCard, checkCardPile per giocatore di turno
- **Turn management**: Solo il giocatore corrente può pescare
- **Exit condition**: Carta pescata dal giocatore corrente
- **Next states**: ActivateState (se carta richiede attivazione) o TurnState

#### 6. **ActivateState** - Attivazione Effetti Carta
```java
public class ActivateState implements State {
    private Game game;
    
    public ActivateState(Game game) {
        this.game = game;
    }
    
    @Override
    public void activateShield(Player player) {
        if (player.getShipBoard().hasActiveShield()) {
            player.getShipBoard().activateShield();
            game.getObserverManager().updateAllStates();
        }
    }
    
    @Override
    public void declineShield(Player player) {
        // Player chooses not to activate shield
        player.setShieldActivationDeclined(true);
        checkAllPlayersResponded();
    }
    
    @Override
    public void activateDoubleCannonCommand(Player player) {
        if (player.getShipBoard().hasDoubleCannon()) {
            player.getShipBoard().activateDoubleCannon();
            game.getObserverManager().updateAllStates();
        }
    }
    
    @Override
    public void acceptReward(Player player, String rewardType) {
        game.getCurrentCard().applyReward(player, rewardType);
        player.markRewardHandled();
        checkAllPlayersResponded();
    }
    
    @Override
    public void declineReward(Player player, String rewardType) {
        player.markRewardHandled();
        checkAllPlayersResponded();
    }
    
    private void checkAllPlayersResponded() {
        boolean allResponded = game.getPlayers().stream()
            .allMatch(Player::hasRespondedToActivation);
            
        if (allResponded) {
            game.setState(game.getTurnState());
        }
    }
}
```

**Caratteristiche:**
- **Entry condition**: Da DrawingState quando carta richiede attivazione
- **Actions allowed**: Attivazione scudi, cannoni, accettazione/rifiuto ricompense
- **Player interaction**: Tutti i giocatori possono rispondere agli effetti carta
- **Exit condition**: Tutti i giocatori hanno risposto agli effetti
- **Next state**: TurnState

#### 7. **TurnState** - Gestione Turno
```java
public class TurnState implements State {
    private Game game;
    
    public TurnState(Game game) {
        this.game = game;
    }
    
    @Override
    public void rollMeteorDice(Player player) {
        if (game.getCurrentCard().requiresMeteorRoll()) {
            int diceResult = game.getDice().roll();
            game.getCurrentCard().applyMeteorEffect(player, diceResult);
            game.getObserverManager().updateAllStates();
        }
    }
    
    @Override
    public void rollShotDice(Player player) {
        if (game.getCurrentCard().requiresShotRoll()) {
            int diceResult = game.getDice().roll();
            game.getCurrentCard().applyShotEffect(player, diceResult);
            game.getObserverManager().updateAllStates();
        }
    }
    
    @Override
    public void moveHourGlass(Player player) {
        if (game.isCurrentPlayer(player)) {
            game.getHourGlass().advance();
            
            // Check if turn/round is complete
            if (game.getHourGlass().isComplete()) {
                game.setState(game.getCheckTurnState());
            }
            
            game.getObserverManager().updateAllStates();
        }
    }
    
    @Override
    public void choosePlanet(Player player, String planetName) {
        if (game.getCurrentCard().hasPlanetChoice()) {
            game.getCurrentCard().selectPlanet(player, planetName);
            game.getObserverManager().updateAllStates();
        }
    }
}
```

**Caratteristiche:**
- **Entry condition**: Da ActivateState dopo attivazioni o da DrawingState direttamente
- **Actions allowed**: Lancio dadi, movimento clessidra, scelta pianeti
- **Card effects**: Risoluzione degli effetti della carta corrente
- **Exit condition**: Clessidra completata o turno finito
- **Next state**: CheckTurnState

#### 8. **CheckTurnState** - Controllo Fine Turno
```java
public class CheckTurnState implements State {
    private Game game;
    
    public CheckTurnState(Game game) {
        this.game = game;
    }
    
    @Override
    public void continueGame(Player player) {
        // Check if game should continue or end
        if (game.isGameComplete()) {
            game.setState(game.getRewardState());
        } else {
            // Continue to next round
            game.advanceToNextRound();
            game.setState(game.getDrawingState());
        }
        
        game.getObserverManager().updateAllStates();
    }
    
    // Validate current game state and prepare for next phase
    private void validateGameState() {
        // Perform end-of-turn validations
        // Update player positions on flight board
        // Check win conditions
        // Prepare for next round
    }
}
```

**Caratteristiche:**
- **Entry condition**: Da TurnState quando turno completato
- **Actions allowed**: continueGame per procedere
- **Validation**: Controllo condizioni di fine partita
- **Exit condition**: Decisione di continuare o terminare
- **Next states**: RewardState (se partita finita) o DrawingState (continua)

#### 9. **RewardState** - Selezione Ricompense
```java
public class RewardState implements State {
    private Game game;
    
    public RewardState(Game game) {
        this.game = game;
    }
    
    @Override
    public void chooseBestShip(Player player, String targetPlayerName) {
        // Players vote for the best ship (excluding their own)
        Player targetPlayer = game.getPlayerByName(targetPlayerName);
        if (targetPlayer != null && !targetPlayer.equals(player)) {
            game.recordBestShipVote(player, targetPlayer);
            player.setBestShipVoteCompleted(true);
            
            // Check if all players have voted
            boolean allVoted = game.getPlayers().stream()
                .allMatch(Player::isBestShipVoteCompleted);
                
            if (allVoted) {
                calculateFinalScores();
                game.setState(game.getLeaveState());
            }
            
            game.getObserverManager().updateAllStates();
        }
    }
    
    @Override
    public void acceptReward(Player player, String rewardType) {
        // Handle end-game reward selection
        game.getCurrentCard().applyFinalReward(player, rewardType);
        player.setFinalRewardSelected(true);
        
        checkAllRewardsSelected();
    }
    
    @Override
    public void declineReward(Player player, String rewardType) {
        player.setFinalRewardSelected(true);
        checkAllRewardsSelected();
    }
    
    private void checkAllRewardsSelected() {
        boolean allSelected = game.getPlayers().stream()
            .allMatch(Player::isFinalRewardSelected);
            
        if (allSelected) {
            // Proceed to best ship voting
            game.startBestShipVoting();
        }
    }
    
    private void calculateFinalScores() {
        for (Player player : game.getPlayers()) {
            int score = calculatePlayerScore(player);
            player.setFinalScore(score);
        }
        
        // Award bonus points for best ship
        Player bestShipWinner = game.getBestShipWinner();
        if (bestShipWinner != null) {
            bestShipWinner.addBonusPoints(3);
        }
        
        game.determineWinner();
    }
    
    private int calculatePlayerScore(Player player) {
        int score = 0;
        score += player.getFlightBoard().getPosition() * 2;
        score += player.getShipBoard().getComponentValue();
        score += player.getTotalResourceValue();
        score -= player.getPenaltyPoints();
        return score;
    }
}
```

**Caratteristiche:**
- **Entry condition**: Da CheckTurnState quando partita terminata
- **Actions allowed**: chooseBestShip, accept/decline rewards
- **Scoring system**: Posizione + componenti + risorse - penalità
- **Best ship voting**: Bonus 3 punti per astronave più votata
- **Exit condition**: Votazioni completate e punteggi calcolati
- **Next state**: LeaveState

#### 10. **LeaveState** - Fine Partita
```java
public class LeaveState implements State {
    private Game game;
    
    public LeaveState(Game game) {
        this.game = game;
    }
    
    @Override
    public void leaveGame(Player player) {
        // Player leaves the completed game
        game.removePlayer(player);
        game.getObserverManager().updateAllStates();
        
        // Check if all players have left
        if (game.getPlayers().isEmpty()) {
            game.setStatus(GameStatus.FINISHED);
        }
    }
    
    @Override
    public void continueGame(Player player) {
        // Game is over, cannot continue
        throw new UnsupportedOperationException("Game has ended, cannot continue");
    }
    
    // All other actions are not allowed in leave state
    @Override
    public void pickComponent(Player player, String componentId) {
        throw new UnsupportedOperationException("Game has ended");
    }
    
    @Override
    public void startGame() {
        throw new UnsupportedOperationException("Game has already ended");
    }
}
```

**Caratteristiche:**
- **Entry condition**: Da RewardState dopo calcolo punteggi finali
- **Actions allowed**: Solo leaveGame
- **Game cleanup**: Rimozione giocatori e pulizia risorse
- **Exit condition**: Tutti i giocatori hanno lasciato la partita
- **Next state**: Stato finale (partita terminata)

## Gestione delle Transizioni

### State Management nel Game
```java
public class Game implements GameInterface, Serializable {
    private static final int HOURGLASS_TIME = 6;
    private static final int LOBBY_TIME = 3;
    private static final int LAST_PLAYER_TIMEOUT = 30;
    
    private List<Player> players;
    private List<Player> allPlayers;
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
    
    public Game(String gameId, GameManager gameManager, int gameLevel) {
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
        this.gameId = gameId;
        this.gameManager = gameManager;
        this.gameLevel = gameLevel;
        this.observerManager = new ObserverManager(this, gameId);
        
        initializeStates();
        initializeGame();
    }
    
    public void setState(State state) {
        this.currentState = state;
        this.observerManager.updateAllStates();
    }
    
    public State getStateByName(String stateName) {
        return statesMap.get(stateName);
    }
}
```

### GameStatus Enum
```java
// GameStatus.java - Official state names (CORRECTED from actual implementation)
public enum GameStatus {
    WAITING,
    ASSEMBLING,
    SHIP_CHECKING,        // Added missing state
    INHABITANTS_PLACING,
    DRAWING,
    ACTIVATE,
    TURN,
    CHECK_TURN,
    REWARD,
    LEAVE                 // Leave is last, not in middle
}
```

### State Transition Logic
```java
// Each state handles its own transitions through specific methods
// States are reused instances, not recreated for each transition
// Transitions are triggered by:
// 1. Player actions (finishAssembling, etc.)
// 2. Game conditions (all players ready, etc.)
// 3. Card effects (activation required, etc.)
// 4. Turn completion (hourglass moved, etc.)

// Example transition logic:
public void finishAssembling(Player player) {
    player.setAssemblingFinished(true);
    
    if (allPlayersFinishedAssembling()) {
        game.setState(game.getShipCheckingState());
    }
}
```

## Diagramma degli Stati

```
     [WAITING]
         |
    2+ players
         ↓
   [ASSEMBLING]
         |
  all players ready
         ↓
  [SHIP_CHECKING]
         |
   validation done
         ↓
[INHABITANTS_PLACING]
         |
  all inhabitants placed
         ↓
     [DRAWING]
         |
    card drawn
         ↓
    [ACTIVATE] ← (if card requires activation)
         |
  activation complete
         ↓
      [TURN]
         |
   turn actions
         ↓
   [CHECK_TURN]
         |
    ┌────┴────┐
game end?   continue
    ↓         ↓
  [REWARD]  [DRAWING]
    |
 final scoring
    ↓
   [LEAVE]
```

## Thread Safety e Performance

### Sincronizzazione
- **State transitions**: Gestite tramite delegation pattern nel Game
- **Action execution**: Interface methods implementate da ogni stato
- **Observer notifications**: Thread-safe tramite ObserverManager

### Performance Optimizations
- **State reuse**: Istanze di stato create una volta e riutilizzate
- **Lazy evaluation**: Controlli di transizione solo quando necessario
- **Efficient delegation**: Chiamate dirette ai metodi degli stati

---

*Automa a Stati del Gioco - Galaxy Trucker IS25-AM09*