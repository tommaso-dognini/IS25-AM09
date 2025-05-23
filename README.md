# Galaxy Trucker - Documentazione del Progetto
## IS25-AM09

**Membri del Team:**
- Mattia D'Onghia
- Tommaso Dognini
- Riccardo De Angelis  
- Filippo Di Fiore

---

## Indice
1. [Introduzione](#introduzione)
2. [Architettura del Sistema](#architettura-del-sistema)
3. [Gestione Thread e Comunicazione](#gestione-thread-e-comunicazione)
4. [Pattern Utilizzati](#pattern-utilizzati)
5. [Struttura del Progetto](#struttura-del-progetto)
6. [Modalità di Connessione](#modalità-di-connessione)
7. [Protocollo di Comunicazione](#protocollo-di-comunicazione)
8. [Automa a Stati Finiti](#automa-a-stati-finiti)
9. [Installazione e Avvio](#installazione-e-avvio)

---

## Introduzione

Galaxy Trucker è un'implementazione Java completa del gioco da tavolo omonimo, sviluppata presso il Politecnico di Milano come parte del corso di Ingegneria del Software. Il progetto implementa tutte le meccaniche core del gioco, supportando partite multiplayer attraverso due tecnologie di rete: **Socket TCP** e **RMI (Remote Method Invocation)**.

### Caratteristiche Principali
- **Architettura MVC completa**: Separazione netta tra Model, View e Controller
- **Dual Network Support**: Socket TCP con serializzazione JSON e RMI
- **State Machine Game Engine**: Gestione delle fasi di gioco tramite automa a stati finiti
- **Command Pattern**: Sistema robusto di gestione comandi con factory
- **Observer Pattern**: Aggiornamenti real-time ai client
- **Heartbeat System**: Monitoraggio automatico delle connessioni (specialmente RMI)
- **Game Persistence**: Sistema di salvataggio e recovery delle partite

---

## Architettura del Sistema

### Panoramica ad Alto Livello

Il sistema è organizzato secondo il pattern MVC con le seguenti componenti principali:

```
┌─────────────────────────────────────────────────────────────┐
│                     GALAXY TRUCKER                         │
├─────────────────────────────────────────────────────────────┤
│  CLIENT LAYER                                               │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐         │
│  │   GUI       │  │    CLI      │  │   JavaFX    │         │
│  │  (JavaFX)   │  │             │  │ Components  │         │
│  └─────────────┘  └─────────────┘  └─────────────┘         │
├─────────────────────────────────────────────────────────────┤
│  COMMUNICATION LAYER                                        │
│  ┌─────────────────────┐    ┌─────────────────────┐         │
│  │    SOCKET TCP       │    │       RMI           │         │
│  │  + JSON Messages    │    │  + Java Serializ.  │         │
│  │  + VirtualView      │    │  + Heartbeat        │         │
│  └─────────────────────┘    └─────────────────────┘         │
├─────────────────────────────────────────────────────────────┤
│  SERVER LAYER                                               │
│  ┌─────────────────────────────────────────────────────────┐ │
│  │              GAME MANAGER (Singleton)                  │ │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐     │ │
│  │  │   Game 1    │  │   Game 2    │  │   Game N    │     │ │
│  │  │ Controller  │  │ Controller  │  │ Controller  │     │ │
│  │  └─────────────┘  └─────────────┘  └─────────────┘     │ │
│  └─────────────────────────────────────────────────────────┘ │
├─────────────────────────────────────────────────────────────┤
│  CONTROLLER LAYER                                           │
│  ┌─────────────────────────────────────────────────────────┐ │
│  │  CommandFactory → Command Objects → Game States        │ │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐     │ │
│  │  │  GameCtrl   │  │   Command   │  │ ObserverMgr │     │ │
│  │  │             │  │   History   │  │             │     │ │
│  │  └─────────────┘  └─────────────┘  └─────────────┘     │ │
│  └─────────────────────────────────────────────────────────┘ │
├─────────────────────────────────────────────────────────────┤
│  MODEL LAYER                                                │
│  ┌─────────────────────────────────────────────────────────┐ │
│  │                   GAME CORE                             │ │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐     │ │
│  │  │   States    │  │   Players   │  │   Cards     │     │ │
│  │  │ WaitingState│  │   Ships     │  │ Components  │     │ │
│  │  │Assembling...│  │   Boards    │  │   Resources │     │ │
│  │  └─────────────┘  └─────────────┘  └─────────────┘     │ │
│  └─────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

### Gestione Thread e Comunicazione

#### Architettura Multi-Thread Dettagliata

**Server Side Thread Management:**

1. **Main Server Thread**: 
   - Gestione del `GameManager` (Singleton)
   - Coordinamento delle partite attive
   - Lifecycle management del server

2. **Socket Connection Threads**: 
   - **1 Thread per client Socket**: Ogni connessione Socket TCP ha un thread dedicato (`SocketClientHandler`)
   - **Thread Pool per SocketServer**: Accettazione asincrona delle connessioni
   - **JSON Serialization**: Thread-safe mediante `Serializer`

3. **RMI Management Threads**:
   - **1 Thread RMI Registry**: Gestione del registro RMI sulla porta 1099
   - **RMI Heartbeat Monitor Thread**: Thread dedicato per il monitoraggio delle connessioni RMI ogni 20 secondi
   - **RMI Callback Threads**: Thread automatici gestiti dalla JVM per le invocazioni remote

4. **Game Logic Threads**:
   - **1 Thread per GameController**: Ogni partita attiva ha un proprio thread per la gestione della logica
   - **Command Processing**: Thread-safe mediante `CommandHistory` e pattern Command
   - **Observer Notifications**: Thread sincronizzati per gli aggiornamenti ai client

**Numero Totale di Thread:**
```
Thread Totali = 1 (Main) + N (Socket Clients) + 1 (RMI Registry) + 
                1 (RMI Heartbeat) + M (Active Games) + RMI_AUTO_THREADS
```

Dove:
- **N** = Numero di client connessi via Socket
- **M** = Numero di partite attive
- **RMI_AUTO_THREADS** = Thread automatici JVM per RMI (variabile)

#### Modalità di Comunicazione Dettagliata

**Socket TCP Implementation:**
```java
// SocketServer.java - Thread management
new Thread(() -> {
    try {
        handler.runVirtualView();
    } catch (IOException e) {
        gameManager.removeFromLobby(connectionId);
        synchronized (clients) {
            clients.remove(handler);
        }
    }
}).start();
```

**RMI Implementation con Heartbeat:**
```java
// RmiServer.java - Heartbeat monitoring
private void checkAllClientConnections() {
    long currentTime = System.currentTimeMillis();
    for (String clientId : lobbyClients.keySet()) {
        if (timeSinceLastSeen > CLIENT_TIMEOUT_MS) {
            if (!pingClient(client, clientId)) {
                deadClients.add(clientId);
            }
        }
    }
}
```

#### Strategia di Messaging: Broadcast vs Point-to-Point

**Broadcast Messages (via ObserverManager):**
- **Aggiornamenti di stato globale**: Cambio di fase del gioco
- **Eventi condivisi**: Carte pescate, turni completati
- **Notifiche di sistema**: Giocatori che si disconnettono/riconnettono
- **Aggiornamenti della clessifica**: Punteggi intermedi e finali

```java
// ObserverManager.java - Broadcast implementation
public void updateAllStates() {
    StateUpdateMessage message = createStateUpdateMessage();
    synchronized (connections) {
        for (VirtualView connection : connections) {
            connection.showStateUpdate(message);
        }
    }
}
```

**Point-to-Point Messages:**
- **Azioni specifiche del giocatore**: Conferme di piazzamento componenti
- **Dati privati**: Risorse personali, componenti in mano
- **Messaggi di errore personalizzati**: Validazione azioni non valide
- **Notifiche di turno**: Quando è il turno di un giocatore specifico

```java
// ObserverManager.java - Point-to-point implementation
if (update.isBroadcastToAll()) {
    // Broadcast to all
    for (VirtualView connection : connections) {
        connection.showGameUpdate(update);
    }
} else {
    // Send to specific player
    VirtualView targetConnection = playerConnections.get(update.getTargetPlayer());
    targetConnection.showGameUpdate(update);
}
```

---

## Pattern Utilizzati

### 1. **Model-View-Controller (MVC)**
**Implementazione:**
- **Model**: `Game.java`, stati del gioco, entità di dominio (Player, Cards, Components)
- **View**: Interface `VirtualView`, implementazioni GUI (JavaFX) e CLI
- **Controller**: `GameController`, `CommandFactory`, gestione del flusso di gioco

**Vantaggi:**
- Separazione netta delle responsabilità
- Testabilità migliorata per ogni layer
- Supporto per multiple view (GUI/CLI) senza modifiche al Model
- Facilità di manutenzione e estensibilità

### 2. **State Pattern (Automa a Stati Finiti)**
**Implementazione:**
- Classe astratta `State` con metodi per ogni azione possibile
- 9 stati concreti: `WaitingState`, `AssemblingState`, `ShipCheckingState`, etc.
- Transizioni automatiche gestite dal context (`Game`)

**Vantaggi:**
- Gestione chiara e sicura delle fasi di gioco
- Eliminazione di condizionali complessi
- Facilità di aggiunta di nuovi stati
- Debugging semplificato delle transizioni

### 3. **Command Pattern**
**Implementazione:**
- Classe astratta `Command` con metodo `execute()`
- `CommandFactory` per la creazione dinamica basata su JSON
- `CommandHistory` per la gestione della coda comandi
- 50+ comandi specifici (es. `PlaceComponentCommand`, `ActivateShieldCommand`)

**Vantaggi:**
- Disaccoppiamento tra richiesta e esecuzione
- Facilità di logging e debugging
- Supporto per undo/redo (potenziale)
- Sistema di comandi estensibile

### 4. **Observer Pattern**
**Implementazione:**
- `ObserverManager` per ogni game instance
- `VirtualView` come observer interface
- Notifiche automatiche per cambio di stato

**Vantaggi:**
- Aggiornamenti real-time sincronizzati
- Disaccoppiamento tra Model e View
- Supporto per multiple view simultanee

### 5. **Factory Pattern**
**Implementazione:**
- `CommandFactory`: Creazione comandi da messaggi JSON
- `CardLoader` e `ShipComponentLoader`: Creazione oggetti da configurazione

**Vantaggi:**
- Centralizzazione della logica di creazione
- Facilità di estensione con nuovi tipi
- Configurabilità via file esterni (JSON)

### 6. **Singleton Pattern**
**Implementazione:**
- `GameManager`: Gestione centralizzata delle partite attive
- Thread-safe con sincronizzazione

**Vantaggi:**
- Controllo centralizzato delle risorse server
- Punto di accesso globale per la gestione giochi
- Gestione efficiente della memoria

### 7. **Virtual Proxy Pattern**
**Implementazione:**
- `VirtualView`: Astrazione della comunicazione di rete
- `VirtualViewSocket` e `VirtualViewRmi`: Implementazioni specifiche
- `VirtualServer`: Interfaccia server-side

**Vantaggi:**
- Trasparenza della tecnologia di rete utilizzata
- Facilità di switching tra Socket e RMI
- Gestione uniforme degli errori di rete

### 8. **Template Method Pattern**
**Implementazione:**
- Metodi astratti negli stati per azioni comuni
- Workflow standardizzato per le transizioni di stato

**Vantaggi:**
- Riutilizzo del codice comune
- Consistenza nel comportamento degli stati
- Facilità di manutenzione

---

## Struttura del Progetto

```
src/main/java/it/polimi/ingsw/is25am09/
├── Client/                          # Client-side components
├── CommunicationLayer/              # Network abstraction layer
│   ├── Socket/                      # TCP Socket implementation
│   │   ├── Server/                  # SocketServer, SocketClientHandler
│   │   ├── Client/                  # Socket client-side classes
│   │   └── JsonLayer/               # JSON serialization (Gson)
│   ├── Rmi/                         # RMI implementation
│   │   ├── Server/                  # RmiServer, VirtualViewRmi
│   │   └── Client/                  # RMI client interfaces
│   ├── VirtualView.java             # View abstraction interface
│   └── VirtualServer.java           # Server abstraction interface
├── Controller/                      # MVC Controller layer
│   ├── Commands/                    # Command pattern implementation
│   │   ├── GameController.java      # Main game controller
│   │   └── [50+ Command classes]    # Specific game commands
│   ├── CommandFactory.java          # Command creation factory
│   └── CommandHistory.java          # Command queue management
├── Model/                           # MVC Model layer - Game logic
│   ├── Game/                        # Core game engine
│   │   ├── Game.java                # Main game class
│   │   ├── State.java               # Abstract state class
│   │   ├── [9 State classes]        # Game states (WaitingState, etc.)
│   │   └── ObserverManager.java     # Observer pattern implementation
│   ├── Player/                      # Player entities and logic
│   ├── Cards/                       # Game cards implementation
│   ├── ShipComponents/              # Ship component system
│   ├── Boards/                      # Game boards (Ship, Component)
│   └── PhysicalComponents/          # Physical game elements
├── Server/                          # Server management
│   ├── GameManager.java             # Central game coordinator (Singleton)
│   └── GameInfo.java                # Game metadata
├── View/                            # MVC View layer
└── Starter.java                     # Application entry point
```

---

## Modalità di Connessione

### Socket TCP Implementation

**Server Architecture:**
```java
// SocketServer.java
public void runServer() throws IOException {
    while ((clientSocket = this.listenSocket.accept()) != null) {
        String connectionId = generateConnectionId();
        
        SocketClientHandler handler = new SocketClientHandler(
            this.serializer, this, socketRx, socketTx, 
            this.gameManager, connectionId
        );
        
        gameManager.addToLobby(connectionId, handler);
        new Thread(handler::runVirtualView).start();
    }
}
```

**Caratteristiche Socket:**
- **Connessione persistente** con gestione automatica delle disconnessioni
- **Serializzazione JSON** utilizzando Gson per compatibilità cross-platform
- **Thread dedicato** per ogni client connesso per gestione asincrona
- **Connection pooling** con ID univoci per tracking delle sessioni
- **Error handling robusto** con cleanup automatico delle risorse

### RMI (Remote Method Invocation) Implementation

**Server Setup:**
```java
// RmiServer.java
public void startServer() throws RemoteException {
    Registry registry = LocateRegistry.createRegistry(RMI_PORT);
    registry.rebind(SERVER_NAME, this);
    
    // Start heartbeat monitoring
    heartbeatExecutor.scheduleAtFixedRate(
        this::checkAllClientConnections,
        HEARTBEAT_INTERVAL_MS, HEARTBEAT_INTERVAL_MS, 
        TimeUnit.MILLISECONDS
    );
}
```

**Caratteristiche RMI:**
- **Invocazione trasparente** di metodi remoti
- **Heartbeat monitoring** ogni 20 secondi con timeout di 45 secondi
- **Automatic marshalling** per oggetti Java serializzabili
- **Registry centralizzato** sulla porta 1099
- **Connection resilience** con ping automatico e recovery

**Heartbeat System:**
```java
// RmiServer.java - Advanced heartbeat management
private void checkAllClientConnections() {
    for (String clientId : lobbyClients.keySet()) {
        if (timeSinceLastSeen > CLIENT_TIMEOUT_MS) {
            if (!pingClient(client, clientId)) {
                deadClients.add(clientId);
                unregisterClient(clientId);
            }
        }
    }
}
```

---

## Protocollo di Comunicazione

### Formato dei Messaggi

**JSON Message Structure (Socket):**
```json
{
  "action": "placeComponent",
  "playerName": "player1",
  "gameId": "game123",
  "data": {
    "componentId": "comp_001",
    "position": {"x": 2, "y": 3},
    "rotation": 90
  }
}
```

**Game Update Messages:**
```java
// GameUpdateMessage.java
public class GameUpdateMessage {
    private String messageType;
    private String targetPlayer;  // null for broadcast
    private boolean broadcastToAll;
    private Map<String, Object> data;
    private long timestamp;
}

// StateUpdateMessage.java  
public class StateUpdateMessage {
    private String currentState;      // "ASSEMBLING", "DRAWING", etc.
    private String currentPlayer;     // Nome del giocatore di turno
    private String currentCard;       // Nome della carta attuale
    private String currentCardImage;  // Path immagine carta
    private int internalState;        // Stato interno per logica specifica
}
```

**RMI Interface:**
```java
// VirtualServerRmi.java
public interface VirtualServerRmi extends Remote {
    void registerClient(String clientId, VirtualViewRmi clientCallback) throws RemoteException;
    void unregisterClient(String clientId) throws RemoteException;
    void send(GameMessage message) throws RemoteException;
    void heartbeat(String clientId) throws RemoteException;
}
```

### Gestione degli Stati di Rete

**Connection State Management:**
```java
// GameManager.java - Connection tracking
private final Map<String, VirtualView> lobbyConnections = new ConcurrentHashMap<>();
private final Map<String, GameController> activeGames = new ConcurrentHashMap<>();

public void routeLobbyMessage(String connectionId, GameMessage message) {
    switch (message.getAction()) {
        case "listGames" -> handleListGames(connection);
        case "createGame" -> handleCreateGame(connection, message.getGameId());
        case "joinGame" -> handleJoinGame(connectionId, connection, message.getGameId());
    }
}
```

---

## Automa a Stati Finiti

### Stati del Gioco

Il sistema implementa un automa a stati finiti robusto per gestire tutte le fasi del gioco:

```
[WAITING] → [ASSEMBLING] → [SHIPCHECKING] → [INHABITANTSPLACING] → [DRAWING] 
     ↑                                                                    ↓
     └── [REWARD] ←── [CHECKTURN] ←── [TURN] ←── [ACTIVATE] ←─────────────┘
```

**Dettaglio Stati:**

1. **WaitingState**
   - Attesa giocatori (2-4 player)
   - Gestione lobby e connessioni
   - Transizione: `startGame()` → `AssemblingState`

2. **AssemblingState** 
   - Costruzione astronavi con timer (hourglass)
   - Azioni: `pickComponent()`, `placeComponent()`, `rotateComponent()`
   - Transizione: Timer scaduto o tutti finiti → `ShipCheckingState`

3. **ShipCheckingState**
   - Validazione strutturale delle astronavi
   - Rimozione componenti non validi
   - Transizione: Tutte navi validate → `InhabitantsPlacingState`

4. **InhabitantsPlacingState**
   - Piazzamento equipaggio (umani e alieni)
   - Validazione supporto vitale per alieni
   - Transizione: Tutti equipaggi piazzati → `DrawingState`

5. **DrawingState**
   - Pesca carte avventura
   - Determinazione eventi per il round
   - Transizione: Carta pescata → `ActivateState`

6. **ActivateState**
   - Attivazione motori e cannoni
   - Preparazione per eventi della carta
   - Transizione: Attivazioni completate → `TurnState`

7. **TurnState**
   - Gestione turni individuali
   - Risoluzione eventi carta (meteore, pirati, etc.)
   - Transizione: Turno completato → `CheckTurnState`

8. **CheckTurnState**
   - Determinazione prossimo giocatore
   - Controllo condizioni fine carta
   - Transizione: Più turni → `TurnState` | Fine carta → `DrawingState` | Fine gioco → `RewardState`

9. **RewardState**
   - Calcolo punteggi finali
   - Votazione "Best Ship"
   - Dichiarazione vincitore
   - Transizione: Game over → `WaitingState` (per nuova partita)

### State Transition Management

```java
// State.java - Abstract state with default implementations
public abstract class State {
    public void pickComponent(Game game, Player player, int componentId) {
        // Default: invalid action
        game.getObserverManager().sendGameUpdate(
            new GameUpdateMessage("error", player.getName(), 
            "Invalid action for current state", false)
        );
    }
    
    protected void changeState(Game game, State newState) {
        game.setState(newState);
        game.getObserverManager().updateAllStates();
    }
}
```

---

## Installazione e Avvio

### Prerequisiti
- **Java JDK 23** (specificato in pom.xml)
- **Maven 3.6+** per build management
- **JavaFX 24-ea+19** (gestito automaticamente da Maven)

### Dipendenze Principali
```xml
<!-- pom.xml - Key dependencies -->
<dependencies>
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
        <version>2.9.10</version>
    </dependency>
    <dependency>
        <groupId>com.google.code.gson</groupId>
        <artifactId>gson</artifactId>
        <version>2.10.1</version>
    </dependency>
    <dependency>
        <groupId>org.openjfx</groupId>
        <artifactId>javafx-controls</artifactId>
        <version>24-ea+19</version>
    </dependency>
    <dependency>
        <groupId>org.openjfx</groupId>
        <artifactId>javafx-fxml</artifactId>
        <version>24-ea+19</version>
    </dependency>
</dependencies>
```

### Build e Packaging
```bash
# Compilazione del progetto
mvn clean compile

# Packaging con dipendenze
mvn package

# Run con JavaFX (se configurato)
mvn clean javafx:run
```

### Avvio del Server

**Opzione 1: Server Socket**
```bash
java -cp target/IS25AM09-1.0-SNAPSHOT.jar \
     it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Server.SocketServer
```

**Opzione 2: Server RMI**
```bash
java -cp target/IS25AM09-1.0-SNAPSHOT.jar \
     it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server.RmiServer
```

**Opzione 3: Server Misto (raccomandato)**
```bash
java -cp target/IS25AM09-1.0-SNAPSHOT.jar \
     it.polimi.ingsw.is25am09.Starter
```

### Avvio del Client

**Client GUI (JavaFX)**
```bash
java -cp target/IS25AM09-1.0-SNAPSHOT.jar \
     it.polimi.ingsw.is25am09.Client.GUIClient
```

**Client CLI**
```bash
java -cp target/IS25AM09-1.0-SNAPSHOT.jar \
     it.polimi.ingsw.is25am09.Client.CLIClient
```

### Configurazione di Rete

**Socket Configuration:**
- **Porta default**: 12345 (configurabile)
- **Protocollo**: TCP con keep-alive
- **Serializzazione**: JSON via Gson

**RMI Configuration:**
- **Porta registry**: 1099 (standard RMI)
- **Server name**: "GalaxyTruckerRMI"
- **Heartbeat**: 20s interval, 45s timeout

---

## Testing e Qualità del Codice

### Test Coverage
```bash
# Esecuzione test unitari
mvn test

# Test di integrazione
mvn verify

# Coverage report (se configurato)
mvn jacoco:report
```

### Tipologie di Test Implementate
- **Unit Test**: Logica di business individuale
- **Integration Test**: Comunicazione tra layer
- **Network Test**: Connessioni Socket e RMI 
- **Game Logic Test**: Automa a stati e regole di gioco
- **Concurrency Test**: Thread safety e sincronizzazione

---

## Performance e Scalabilità

### Ottimizzazioni Implementate

**Memory Management:**
- **Connection pooling** per riutilizzo risorse
- **Weak references** per observer disconnessi
- **Automatic cleanup** di game instance terminate

**Concurrency Optimizations:**
- **ConcurrentHashMap** per collezioni thread-safe
- **Synchronized blocks** minimali per ridurre contention
- **Lock-free** observer notifications quando possibile

**Network Optimizations:**
- **JSON compression** per messaggi grandi
- **Batched updates** per ridurre overhead di rete
- **Connection heartbeat** ottimizzato (RMI)

### Monitoring e Logging

```java
// Logging dettagliato per debugging
System.out.println("Player " + playerName + " added to game " + gameId);
System.out.println("Total connections for game " + gameId + ": " + connections.size());
System.out.println("💓 RMI Heartbeat received from: " + clientId);
```

### Limiti di Scalabilità
- **Giocatori per partita**: 2-4 (limitazione del gioco da tavolo)
- **Partite simultanee**: Limitato solo da memoria/CPU server
- **Connessioni concorrenti**: Testato fino a 100+ client
- **Dimensione messaggi**: Ottimizzato per < 1KB per messaggio standard

---

## Sicurezza e Robustezza

### Gestione Errori
- **Validation** completa degli input utente
- **Timeout management** per prevenire hang
- **Graceful disconnection** handling
- **State consistency** checks ad ogni transizione

### Resilienza di Rete
- **Automatic reconnection** (parzialmente implementato)
- **Connection health monitoring** (completo per RMI)
- **Error recovery** e rollback per azioni non valide
- **Data integrity** checks per messaggi corrotti

---

## Estensibilità e Manutenibilità

### Punti di Estensione
1. **Nuovi tipi di carta**: Aggiunta via JSON + factory pattern
2. **Nuove modalità di rete**: Implementazione VirtualView interface
3. **Nuovi stati di gioco**: Estensione della State machine
4. **Nuovi comandi**: Aggiunta via CommandFactory
5. **Nuove view**: Implementazione VirtualView (es. web client)

### Design per il Futuro
- **Microservices ready**: Separazione netta dei concern
- **Database integration**: Preparato per persistenza esterna
- **Clustering support**: Architecture pronta per deployment distribuito
- **API REST**: Estensibile per client web/mobile

---

## Conclusioni

Il progetto Galaxy Trucker implementa un'architettura software robusta e scalabile, dimostrando padronanza dei pattern di design e delle tecnologie Java enterprise. L'implementazione dual-network (Socket + RMI) con heartbeat monitoring, la gestione thread-safe di partite multiple simultanee, e l'automa a stati finiti per la logica di gioco rappresentano soluzioni eleganti a problemi complessi di ingegneria del software.

La separazione MVC ben definita, l'uso estensivo del pattern Command e Observer, e la gestione avanzata della comunicazione di rete rendono il sistema facilmente manutenibile e estendibile per future implementazioni.

---

*Documentazione del progetto IS25-AM09 - Galaxy Trucker*  
*Politecnico di Milano - Ingegneria del Software 2024/2025*
