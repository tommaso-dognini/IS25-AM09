# Automa a Stati del Gioco

## Panoramica del State Pattern

Il sistema Galaxy Trucker implementa il **State Pattern** per gestire le fasi del gioco attraverso un automa a stati finiti. Ogni stato rappresenta una fase specifica del gioco con comportamenti e transizioni ben definite.

## Architettura degli Stati

### Classe Astratta Base
```java
// State.java - Abstract state implementation
public abstract class State {
    protected Game game;
    
    public State(Game game) {
        this.game = game;
    }
    
    // Template methods for common operations
    public abstract void enterState();
    public abstract void exitState();
    public abstract boolean canTransition(State newState);
    
    // Game action methods (implemented by specific states)
    public abstract void pickComponent(Player player, String componentId);
    public abstract void placeComponent(Player player, String componentId, Position position);
    public abstract void activateShield(Player player);
    public abstract void drawCard(Player player);
    // ... additional action methods
    
    // State transition triggers
    protected void notifyStateChange() {
        game.getObserverManager().notifyStateChange();
    }
}
```

### Stati del Gioco

#### 1. **WaitingState** - Attesa Giocatori
```java
public class WaitingState extends State {
    private static final int MIN_PLAYERS = 2;
    private static final int MAX_PLAYERS = 4;
    
    @Override
    public void enterState() {
        game.setCurrentState("WAITING");
        game.setStateMessage("Aspettando giocatori...");
        checkIfCanStart();
    }
    
    @Override
    public void addPlayer(Player player) {
        game.getPlayers().add(player);
        
        if (game.getPlayers().size() >= MIN_PLAYERS) {
            // Auto-transition when enough players
            game.setState(new AssemblingState(game));
        }
        
        notifyStateChange();
    }
    
    private void checkIfCanStart() {
        int playerCount = game.getPlayers().size();
        if (playerCount >= MIN_PLAYERS && playerCount <= MAX_PLAYERS) {
            // Can start game
            game.setState(new AssemblingState(game));
        }
    }
}
```

**Caratteristiche:**
- **Entry condition**: Creazione nuova partita
- **Actions allowed**: Solo aggiunta giocatori
- **Exit condition**: Raggiunto numero minimo giocatori (2-4)
- **Next state**: AssemblingState

#### 2. **AssemblingState** - Fase di Assemblaggio
```java
public class AssemblingState extends State {
    private Timer assemblingTimer;
    private static final int ASSEMBLING_TIME_SECONDS = 180; // 3 minuti
    
    @Override
    public void enterState() {
        game.setCurrentState("ASSEMBLING");
        game.setStateMessage("Fase di assemblaggio in corso...");
        
        // Initialize ship boards for all players
        for (Player player : game.getPlayers()) {
            player.getShipBoard().initialize();
        }
        
        startAssemblingTimer();
        notifyStateChange();
    }
    
    @Override
    public void pickComponent(Player player, String componentId) {
        ComponentBoard board = game.getComponentBoard();
        ShipComponent component = board.getComponent(componentId);
        
        if (component != null && component.isAvailable()) {
            // Remove from board, add to player hand
            board.removeComponent(componentId);
            player.addToHand(component);
            
            notifyStateChange();
        } else {
            throw new IllegalActionException("Component not available");
        }
    }
    
    @Override
    public void placeComponent(Player player, String componentId, Position position) {
        ShipComponent component = player.getFromHand(componentId);
        
        if (component != null) {
            boolean placed = player.getShipBoard().placeComponent(component, position);
            
            if (placed) {
                player.removeFromHand(componentId);
                notifyStateChange();
            } else {
                throw new IllegalActionException("Invalid placement position");
            }
        }
    }
    
    private void startAssemblingTimer() {
        assemblingTimer = new Timer();
        assemblingTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                // Time's up - force transition
                game.setState(new ShipCheckingState(game));
            }
        }, ASSEMBLING_TIME_SECONDS * 1000);
    }
    
    @Override
    public void exitState() {
        if (assemblingTimer != null) {
            assemblingTimer.cancel();
        }
    }
}
```

**Caratteristiche:**
- **Entry condition**: Da WaitingState quando sufficienti giocatori
- **Actions allowed**: Pick component, place component, organize ship
- **Time limit**: 3 minuti con timer automatico
- **Exit condition**: Timer scaduto o tutti giocatori pronti
- **Next state**: ShipCheckingState

#### 3. **ShipCheckingState** - Verifica Astronavi
```java
public class ShipCheckingState extends State {
    
    @Override
    public void enterState() {
        game.setCurrentState("SHIP_CHECKING");
        game.setStateMessage("Controllo integrità astronavi...");
        
        // Validate all player ships
        for (Player player : game.getPlayers()) {
            validatePlayerShip(player);
        }
        
        // Auto-transition after validation
        game.setState(new DrawingState(game));
    }
    
    private void validatePlayerShip(Player player) {
        ShipBoard ship = player.getShipBoard();
        List<String> errors = new ArrayList<>();
        
        // Check ship integrity rules
        if (!ship.hasValidConnections()) {
            errors.add("Componenti non connessi correttamente");
        }
        
        if (!ship.hasRequiredComponents()) {
            errors.add("Componenti obbligatori mancanti");
        }
        
        if (ship.hasStructuralIssues()) {
            errors.add("Problemi strutturali rilevati");
        }
        
        // Apply penalties for errors
        int penaltyPoints = errors.size() * 2;
        player.addPenaltyPoints(penaltyPoints);
        
        // Log validation results
        System.out.println("Player " + player.getName() + 
                          " - Errors: " + errors.size() + 
                          " - Penalty: " + penaltyPoints);
    }
}
```

**Caratteristiche:**
- **Entry condition**: Da AssemblingState quando tempo scaduto
- **Actions allowed**: Solo controlli automatici
- **Validation rules**: Connessioni, componenti obbligatori, integrità
- **Exit condition**: Controlli completati automaticamente
- **Next state**: DrawingState

#### 4. **DrawingState** - Pesca Carte
```java
public class DrawingState extends State {
    private int currentPlayerIndex = 0;
    
    @Override
    public void enterState() {
        game.setCurrentState("DRAWING");
        game.setCurrentPlayer(game.getPlayers().get(currentPlayerIndex));
        updateStateMessage();
        notifyStateChange();
    }
    
    @Override
    public void drawCard(Player player) {
        if (!isCurrentPlayer(player)) {
            throw new IllegalActionException("Non è il tuo turno");
        }
        
        Card drawnCard = game.getCardDeck().drawCard();
        game.setCurrentCard(drawnCard);
        
        // Transition to resolving state
        game.setState(new ResolvingState(game));
    }
    
    private boolean isCurrentPlayer(Player player) {
        return player.equals(game.getCurrentPlayer());
    }
    
    private void updateStateMessage() {
        String currentPlayerName = game.getCurrentPlayer().getName();
        game.setStateMessage(currentPlayerName + " deve pescare una carta");
    }
}
```

**Caratteristiche:**
- **Entry condition**: Da ShipCheckingState dopo validazione
- **Actions allowed**: Solo drawCard per giocatore di turno
- **Turn management**: Rotazione automatica tra giocatori
- **Exit condition**: Carta pescata dal giocatore corrente
- **Next state**: ResolvingState

#### 5. **ResolvingState** - Risoluzione Carta
```java
public class ResolvingState extends State {
    private Card currentCard;
    
    @Override
    public void enterState() {
        game.setCurrentState("RESOLVING");
        currentCard = game.getCurrentCard();
        
        game.setStateMessage("Risoluzione: " + currentCard.getName());
        game.setCurrentCardImage(currentCard.getImagePath());
        
        // Apply card effects
        applyCardEffects();
        notifyStateChange();
    }
    
    private void applyCardEffects() {
        switch (currentCard.getType()) {
            case COMBAT -> resolveCombatCard();
            case VOYAGE -> resolveVoyageCard();
            case ENCOUNTER -> resolveEncounterCard();
            case REWARD -> resolveRewardCard();
        }
    }
    
    private void resolveCombatCard() {
        CombatCard combatCard = (CombatCard) currentCard;
        
        for (Player player : game.getPlayers()) {
            int shipCombat = player.getShipBoard().getCombatValue();
            int requiredCombat = combatCard.getCombatRequirement();
            
            if (shipCombat >= requiredCombat) {
                // Success - player advances
                player.advancePosition(combatCard.getAdvanceValue());
            } else {
                // Failure - apply damage
                int damage = requiredCombat - shipCombat;
                applyDamageToShip(player, damage);
            }
        }
        
        // Auto-transition after resolution
        checkForGameEnd();
    }
    
    private void applyDamageToShip(Player player, int damage) {
        ShipBoard ship = player.getShipBoard();
        
        for (int i = 0; i < damage; i++) {
            ShipComponent component = ship.getRandomExposedComponent();
            if (component != null) {
                ship.removeComponent(component);
                player.addToLostComponents(component);
            }
        }
    }
    
    private void checkForGameEnd() {
        // Check if any player reached the end
        boolean gameEnded = game.getPlayers().stream()
            .anyMatch(p -> p.getPosition() >= game.getFinishLine());
            
        if (gameEnded) {
            game.setState(new RewardState(game));
        } else {
            // Continue with next turn
            game.setState(new DrawingState(game));
        }
    }
}
```

**Caratteristiche:**
- **Entry condition**: Da DrawingState quando carta pescata
- **Actions allowed**: Risoluzione automatica effetti carta
- **Card types**: Combat, Voyage, Encounter, Reward
- **Damage system**: Rimozione componenti esposti
- **Exit condition**: Effetti risolti, check fine partita
- **Next states**: RewardState (se fine partita) o DrawingState (continua)

#### 6. **RewardState** - Calcolo Punteggi
```java
public class RewardState extends State {
    private Map<Player, Integer> finalScores = new HashMap<>();
    
    @Override
    public void enterState() {
        game.setCurrentState("REWARD");
        game.setStateMessage("Calcolo punteggi finali...");
        
        calculateFinalScores();
        conductBestShipVoting();
        declareWinner();
        
        notifyStateChange();
    }
    
    private void calculateFinalScores() {
        for (Player player : game.getPlayers()) {
            int score = 0;
            
            // Points from position
            score += player.getPosition() * 2;
            
            // Points from ship components
            score += player.getShipBoard().getComponentValue();
            
            // Points from cargo
            score += player.getCargo().getTotalValue();
            
            // Subtract penalty points
            score -= player.getPenaltyPoints();
            
            finalScores.put(player, score);
        }
    }
    
    private void conductBestShipVoting() {
        // Each player votes for best ship (excluding their own)
        Map<Player, Integer> votes = new HashMap<>();
        
        for (Player voter : game.getPlayers()) {
            Player votedPlayer = requestBestShipVote(voter);
            if (votedPlayer != null && !votedPlayer.equals(voter)) {
                votes.merge(votedPlayer, 1, Integer::sum);
            }
        }
        
        // Award bonus points to most voted ship
        Player bestShipPlayer = votes.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse(null);
            
        if (bestShipPlayer != null) {
            finalScores.merge(bestShipPlayer, 3, Integer::sum);
        }
    }
    
    private void declareWinner() {
        Player winner = finalScores.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse(null);
            
        game.setWinner(winner);
        game.setFinalScores(finalScores);
    }
    
    @Override
    public void voteForBestShip(Player voter, Player target) {
        // Handle voting action
        if (!voter.equals(target)) {
            // Record vote
            game.recordBestShipVote(voter, target);
        }
    }
}
```

**Caratteristiche:**
- **Entry condition**: Da ResolvingState quando partita terminata
- **Actions allowed**: voteForBestShip per ogni giocatore
- **Scoring system**: Posizione + componenti + cargo - penalità
- **Best ship voting**: Bonus 3 punti per astronave più votata
- **Exit condition**: Punteggi calcolati e vincitore dichiarato
- **Next state**: Stato finale (partita terminata)

## Gestione delle Transizioni

### State Transition Controller
```java
// Game.java - State management
public class Game {
    private State currentState;
    private final Object stateLock = new Object();
    
    public void setState(State newState) {
        synchronized (stateLock) {
            if (currentState != null) {
                // Validate transition
                if (!currentState.canTransition(newState)) {
                    throw new IllegalStateException(
                        "Invalid transition from " + currentState.getClass().getSimpleName() + 
                        " to " + newState.getClass().getSimpleName()
                    );
                }
                
                // Exit current state
                currentState.exitState();
            }
            
            // Change state
            State oldState = currentState;
            currentState = newState;
            
            // Enter new state
            newState.enterState();
            
            // Log transition
            System.out.println("State transition: " + 
                (oldState != null ? oldState.getClass().getSimpleName() : "null") + 
                " -> " + newState.getClass().getSimpleName());
        }
    }
    
    public State getCurrentState() {
        return currentState;
    }
}
```

### Validation Rules
```java
// State.java - Transition validation
public boolean canTransition(State newState) {
    // Default implementation - subclasses can override
    return true;
}

// Example in specific state
public class AssemblingState extends State {
    @Override
    public boolean canTransition(State newState) {
        // Can only transition to ShipCheckingState
        return newState instanceof ShipCheckingState;
    }
}
```

## Diagramma degli Stati

```
     [WAITING]
         |
    2+ players
         ↓
   [ASSEMBLING] ← Timer/Manual
         |
    timer expired
         ↓
  [SHIP_CHECKING]
         |
    validation done
         ↓
     [DRAWING]
         |
    card drawn
         ↓
    [RESOLVING]
         |
    ┌────┴────┐
game end?   continue
    ↓         ↓
  [REWARD]  [DRAWING]
    |
 game over
```

## Thread Safety e Performance

### Sincronizzazione
- **State transitions**: Sincronizzate con lock esclusivo
- **Action execution**: Command pattern per serializzazione
- **Observer notifications**: Thread-safe per broadcast

### Performance Optimizations
- **State caching**: Evita ricreazione oggetti stato
- **Lazy validation**: Controlli solo quando necessario
- **Batch updates**: Raggruppamento notifiche multiple

---

*Automa a Stati del Gioco - Galaxy Trucker IS25-AM09*