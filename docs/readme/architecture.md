# Architettura del Sistema

## Panoramica ad Alto Livello

Il sistema Galaxy Trucker è organizzato secondo il pattern **Model-View-Controller (MVC)** con le seguenti componenti principali:

```
┌─────────────────────────────────────────────────────────────┐
│                     GALAXY TRUCKER                          │
├─────────────────────────────────────────────────────────────┤
│  CLIENT LAYER                                               │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐          │
│  │   GUI       │  │    TUI      │  │   JavaFX    │          │
│  │  (JavaFX)   │  │             │  │ Components  │          │
│  └─────────────┘  └─────────────┘  └─────────────┘          │
├─────────────────────────────────────────────────────────────┤
│  COMMUNICATION LAYER                                        │
│  ┌─────────────────────┐    ┌─────────────────────┐         │
│  │    SOCKET TCP       │    │         RMI         │         │
│  │   JSON Messages     │    │   Remote Objects    │         │
│  │   Port 5002         │    │    Port 1099        │         │
│  └─────────────────────┘    └─────────────────────┘         │
├─────────────────────────────────────────────────────────────┤
│  SERVER LAYER                                               │
│  ┌────────────────────────────────────────────────────────┐ │
│  │              GAME MANAGER (Singleton)                  │ │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐     │ │
│  │  │   Game 1    │  │   Game 2    │  │   Game N    │     │ │
│  │  │ Controller  │  │ Controller  │  │ Controller  │     │ │
│  │  └─────────────┘  └─────────────┘  └─────────────┘     │ │
│  └────────────────────────────────────────────────────────┘ │
├─────────────────────────────────────────────────────────────┤
│  CONTROLLER LAYER                                           │
│  ┌────────────────────────────────────────────────────────┐ │
│  │  CommandFactory → Command Objects → Game States        │ │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐     │ │
│  │  │  GameCtrl   │  │   Command   │  │ ObserverMgr │     │ │
│  │  │             │  │   History   │  │             │     │ │
│  │  └─────────────┘  └─────────────┘  └─────────────┘     │ │
│  └────────────────────────────────────────────────────────┘ │
├─────────────────────────────────────────────────────────────┤
│  MODEL LAYER                                                │
│  ┌────────────────────────────────────────────────────────┐ │
│  │                   GAME CORE                            │ │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐     │ │
│  │  │   States    │  │   Players   │  │   Cards     │     │ │
│  │  │ WaitingState│  │   Ships     │  │ Components  │     │ │
│  │  │Assembling...│  │   Boards    │  │   Resources │     │ │
│  │  └─────────────┘  └─────────────┘  └─────────────┘     │ │
│  └────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

## Design Patterns Implementati

### 1. **Model-View-Controller (MVC)**
**Implementazione:**
- **Model**: `Game` con `State` interface, `Player`, `Cards`, `ShipComponents`
- **View**: `VirtualView` interface con `showStateUpdate`, `showGameUpdate`, `reportError`
- **Controller**: `GameController` con `CommandFactory` e `CommandHistory`

**Vantaggi:**
- Separazione netta delle responsabilità
- Testabilità migliorata per ogni layer
- Supporto per multiple view senza modifiche al Model
- Facilità di manutenzione e estensibilità

### 2. **State Pattern (Automa a Stati Finiti)**
**Implementazione:**
- `State` interface con metodi per ogni azione possibile
- 10 stati concreti: `WaitingState`, `AssemblingState`, `ShipCheckingState`, `InhabitantsPlacingState`, `DrawingState`, `ActivateState`, `TurnState`, `CheckTurnState`, `RewardState`, `LeaveState`
- Transizioni gestite dal context `Game`

**Vantaggi:**
- Gestione chiara e sicura delle fasi di gioco
- Eliminazione di condizionali complessi
- Facilità di aggiunta di nuovi stati
- Debugging semplificato delle transizioni

### 3. **Command Pattern**
**Implementazione:**
- Classe astratta `Command` con metodo `execute()`
- `CommandFactory` per la creazione dinamica basata su `GameMessage`
- `CommandHistory` per la gestione dei comandi
- 52+ comandi specifici

**Vantaggi:**
- Disaccoppiamento tra richiesta e esecuzione
- Facilità di logging e debugging
- Sistema di comandi estensibile
- Esecuzione centralizzata tramite `GameController`

### 4. **Observer Pattern**
**Implementazione:**
- `ObserverManager` con costruttore `(Game game, String gameId)`
- Lista di `VirtualView` connections per ogni game
- Metodi `updateAllStates()` e `sendGameUpdate()`
- Gestione `pendingConnections` e `playerConnections`

**Vantaggi:**
- Aggiornamenti real-time sincronizzati
- Disaccoppiamento tra Model e View
- Supporto per multiple view simultanee
- Gestione separata per ogni game instance

### 5. **Factory Pattern**
**Implementazione:**
- `CommandFactory`: Creazione comandi da `GameMessage`
- `CardLoader` e `ShipComponentLoader`: Creazione oggetti da configurazione
- `ShipComponentFactory`: Creazione componenti nave

**Vantaggi:**
- Centralizzazione della logica di creazione
- Facilità di estensione con nuovi tipi
- Configurabilità via file esterni

### 6. **Singleton Pattern**
**Implementazione:**
- `GameManager`: Gestione centralizzata delle partite attive con metodo `getInstance()`
- Thread-safe utilizzando `ConcurrentHashMap` per strutture dati condivise
- Gestisce lobby connections, active games e game metadata separatamente

**Vantaggi:**
- Controllo centralizzato delle risorse server
- Punto di accesso globale per la gestione giochi
- Gestione efficiente della memoria con cleanup automatico

### 7. **Virtual Proxy Pattern**
**Implementazione:**
- `VirtualView`: Astrazione del client a livello di comunicazione di rete
- `VirtualViewSocket` e `VirtualViewRmi`: Implementazioni specifiche
- `VirtualServer`: Astrazione del server a livello di comunicazione di rete
- `VirtualServerSocket` e `VirtualServerRmi`: Implementazioni specifiche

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

## Struttura del Progetto

```
src/main/java/it/polimi/ingsw/is25am09/
├── Client/                          # Client-side components
│   ├── GUI/                         # JavaFX interface  
│   │   ├── GameGUI.java             # Main GUI controller
│   │   ├── ServerUpdateQueue.java   # GUI update queue management
│   │   └── View/                    # GUI view components
│   ├── TUI/                         # Terminal interface
│   │   ├── GameTUI.java             # Main TUI controller
│   │   └── View/                    # TUI view components
│   ├── ConnectionFactory/           # Connection abstraction
│   │   ├── ConnectionFactory.java   # Abstract connection factory
│   │   ├── RmiConnectionFactory.java # RMI connection implementation
│   │   └── SocketConnectionFactory.java # Socket connection implementation
│   └── AppLauncher.java             # Main client entry point
├── CommunicationLayer/              # Network abstraction layer
│   ├── Socket/                      # TCP Socket implementation
│   │   ├── Server/                  # SocketServer, SocketClientHandler, VirtualViewSocket
│   │   ├── Client/                  # VirtualServerSocket, SocketServerHandler
│   │   └── JsonLayer/               # JSON serialization (Gson) - GameMessage, Serializer
│   ├── Rmi/                         # RMI implementation
│   │   ├── Server/                  # RmiServer, RmiClientHandler, VirtualViewRmi
│   │   └── Client/                  # VirtualServerRmi
│   ├── Server/                      # UnifiedGameServer - main server entry point
│   ├── VirtualView.java             # View abstraction interface
│   └── VirtualServer.java           # Server abstraction interface  
├── Controller/                      # MVC Controller layer
│   ├── Commands/                    # Command pattern implementation (52+ commands)
│   │   ├── GameController.java      # Main game controller with connection management
│   │   ├── AcceptCommand.java       # Generic accept command
│   │   ├── PlaceComponentCommand.java # Component placement
│   │   └── [+ 50 other commands]    # All specific game commands
│   ├── CommandFactory.java          # Command creation factory
│   ├── CommandHistory.java          # Command queue management
│   └── Command.java                 # Abstract command base class
├── Model/                           # MVC Model layer - Game logic
│   ├── Game/                        # Core game engine
│   │   ├── Game.java                # Main game class with constructor(gameId, gameManager, gameLevel)
│   │   ├── State.java               # Abstract state class with Exception throwing methods
│   │   ├── [10 State classes]       # WaitingState, AssemblingState, DrawingState, etc.
│   │   └── ObserverManager.java     # Observer pattern implementation
│   ├── Player/                      # Player entities
│   │   └── Player.java              # Player with ship boards and resources
│   ├── Cards/                       # Game cards implementation (sealed class hierarchy)
│   │   ├── Card.java                # Abstract card base class
│   │   ├── CardFactory.java         # Card creation
│   │   └── [+ Specific card types]  # WarZoneCard, PlanetsCard, etc.
│   ├── ShipComponents/              # Ship component system (sealed classes)
│   │   ├── ShipComponent.java       # Sealed base class with rotation, welding
│   │   ├── ShipComponentFactory.java # Component creation
│   │   └── [+ Component types]      # CabinComponent, EngineComponent, etc.
│   ├── Boards/                      # Game boards
│   │   ├── ShipBoard.java           # Player ship with component placement
│   │   ├── AssemblingBoard.java     # Component selection board
│   │   └── FlightBoard.java         # Flight progress tracking
│   └── PhysicalComponents/          # Physical game elements
│       ├── Dice.java                # Dice mechanics
│       ├── HourGlass.java           # Turn timing
│       └── Rocket.java              # Movement tracking
└── Server/                          # Server management
    ├── GameManager.java             # Singleton with ConcurrentHashMap collections
    └── GameInfo.java                # Game metadata record class

```

## Flusso di Dati e Controllo

### 1. **Client → Server**
```
User Input → GUI/TUI → ConnectionFactory → Socket/RMI → Server
```

### 2. **Server Processing**
```
Message → GameManager → GameController → Command → Model → State Change
```

### 3. **Server → Client**
```
State Change → ObserverManager → VirtualView → Socket/RMI → Client Update
```

### 4. **Multi-Game Management**
```
GameManager (Singleton) → Multiple GameController instances → Independent Game states
```

## Sicurezza e Robustezza

### Gestione Errori
- **Validation** completa degli input utente
- **Graceful disconnection** handling
- **State consistency** checks ad ogni transizione

### Thread Safety
- **Synchronized access** a strutture dati condivise
- **Command queuing** per azioni sequenziali
- **Observer notifications** thread-safe
- **Connection pooling** con cleanup automatico

### Resilienza
- **Reconnection logic** per client disconnessi
- **Error recovery** e rollback per azioni non valide
- **Data integrity** checks per messaggi corrotti
- **Graceful degradation** in caso di errori di rete

---

*Architettura del Sistema - Galaxy Trucker IS25-AM09*