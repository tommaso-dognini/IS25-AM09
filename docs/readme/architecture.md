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
- **Model**: `Game.java`, stati del gioco, entità di dominio (Player, Cards, Components)
- **View**: Interface `VirtualView`, implementazioni GUI (JavaFX) e TUI
- **Controller**: `GameController`, `CommandFactory`, gestione del flusso di gioco

**Vantaggi:**
- Separazione netta delle responsabilità
- Testabilità migliorata per ogni layer
- Supporto per multiple view (GUI/TUI) senza modifiche al Model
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
│   ├── TUI/                         # Terminal interface
│   ├── ConnectionFactory/           # Connection abstraction
│   └── AppLauncher.java             # Main client entry point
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
└── View/                            # MVC View layer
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
- **Timeout management** per prevenire hang
- **Graceful disconnection** handling
- **State consistency** checks ad ogni transizione

### Thread Safety
- **Synchronized access** a strutture dati condivise
- **Command queuing** per azioni sequenziali
- **Observer notifications** thread-safe
- **Connection pooling** con cleanup automatico

### Resilienza
- **Automatic reconnection** (RMI heartbeat)
- **Error recovery** e rollback per azioni non valide
- **Data integrity** checks per messaggi corrotti
- **Graceful degradation** in caso di errori di rete

---

*Architettura del Sistema - Galaxy Trucker IS25-AM09*