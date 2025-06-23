# Diagrammi UML e Architettura

## Panoramica Generale

Il progetto Galaxy Trucker include una serie completa di diagrammi UML che documentano l'architettura del sistema a diversi livelli di dettaglio, dalle interazioni ad alto livello fino ai dettagli implementativi specifici.

## Diagrammi Strutturali

### 1. **Architettura High-Level Model-Controller**
- **File**: [UML_HighLevel_ModelController.puml](../UML_HighLevel_ModelController.puml)
- **Descrizione**: Visione ad alto livello dell'architettura MVC
- **Contiene**: 
  - Relazioni tra Model, View e Controller
  - GameManager singleton pattern
  - Flusso di dati e controllo
  - Separazione delle responsabilità tra layer

### 2. **Architettura del Server**
- **File**: [UML_Server_GalaxyTrucker.puml](../UML_Server_GalaxyTrucker.puml)
- **Descrizione**: Dettaglio completo dell'architettura server-side
- **Contiene**:
  - UnifiedGameServer con dual-stack networking
  - GameManager singleton con ConcurrentHashMap collections
  - GameController con game level support (1 or 2)
  - Model layer con sealed classes (Game, States, ShipComponents)
  - Command pattern con 52+ command implementations

### 3. **Architettura del Client**
- **File**: [UML_Client_GalaxyTrucker.puml](../UML_Client_GalaxyTrucker.puml)
- **Descrizione**: Struttura del client multi-interfaccia
- **Contiene**:
  - GameGUI e GameTUI controllers
  - ServerUpdateQueue per GUI updates
  - ConnectionFactory pattern (Socket/RMI implementations)
  - VirtualServer abstraction per client connections

### 4. **Protocolli di Comunicazione**
- **File**: [UML_CommunicationProtocol_GalaxyTrucker.puml](../UML_CommunicationProtocol_GalaxyTrucker.puml)
- **Descrizione**: Layer di comunicazione e networking
- **Contiene**:
  - VirtualView con showStateUpdate, showGameUpdate, reportError
  - SocketServer con connection ID generation
  - RmiServer con heartbeat monitoring e network IP detection
  - GameMessage e StateUpdateMessage per serialization

## Diagrammi di Sequenza

### 1. **Connessione Client e Gestione Lobby**
- **File**: [sequence_connection_lobby.puml](../sequence_connection_lobby.puml)
- **Descrizione**: Flusso di connessione e lobby management
- **Scenario**: 
  1. Client si connette al server
  2. Registrazione in lobby
  3. Creazione/Join di partite
  4. Gestione heartbeat (RMI)

```plantuml
Client -> Server: connect()
Server -> GameManager: addToLobby()
Client -> Server: listGames()
Server -> Client: gamesList
Client -> Server: joinGame(gameId)
Server -> GameController: addPlayer()
GameController -> Game: addPlayer()
```

### 2. **Piazzamento Componenti**
- **File**: [sequence_card_placement.puml](../sequence_card_placement.puml)
- **Descrizione**: Meccanica di assemblaggio astronavi
- **Scenario**:
  1. Player pick component from board
  2. Validation placement rules
  3. Component placement on ship
  4. Broadcast update to all players

```plantuml
Player -> GUI: selectComponent()
GUI -> GameController: pickComponentCommand()
GameController -> Game: executeCommand()
Game -> AssemblingState: pickComponent()
AssemblingState -> ShipBoard: placeComponent()
ShipBoard -> ObserverManager: notifyChange()
ObserverManager -> AllClients: updateView()
```

### 3. **Transizioni di Stato del Gioco**
- **File**: [sequence_game_state_transitions.puml](../sequence_game_state_transitions.puml)
- **Descrizione**: Automa a stati finiti del gioco
- **Scenario**:
  1. State transition triggers
  2. Validation of transition conditions
  3. State change execution
  4. Notification to all observers

```plantuml
GameController -> Game: checkTransitionConditions()
Game -> CurrentState: canTransition()
CurrentState -> Game: changeState(NewState)
Game -> NewState: enterState()
NewState -> ObserverManager: stateChanged()
ObserverManager -> AllClients: updateGameState()
```

### 4. **Calcolo Punteggi Finali**
- **File**: [sequence_endgame_scoring.puml](../sequence_endgame_scoring.puml)
- **Descrizione**: Sistema di scoring e determinazione vincitore
- **Scenario**:
  1. End game conditions met
  2. Calculate individual scores
  3. Best ship voting
  4. Final ranking and winner declaration

```plantuml
Game -> RewardState: calculateFinalScores()
RewardState -> Player: calculateShipValue()
RewardState -> Player: calculateCargoValue()
RewardState -> AllPlayers: voteForBestShip()
RewardState -> Game: declareWinner()
Game -> ObserverManager: gameEnded()
```

## Diagrammi di Deployment

### Architettura di Deployment
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Client 1      │    │   Client 2      │    │   Client N      │
│                 │    │                 │    │                 │
│ ┌─────────────┐ │    │ ┌─────────────┐ │    │ ┌─────────────┐ │
│ │  GUI/TUI    │ │    │ │  GUI/TUI    │ │    │ │  GUI/TUI    │ │
│ └─────────────┘ │    │ └─────────────┘ │    │ └─────────────┘ │
│ ┌─────────────┐ │    │ ┌─────────────┐ │    │ ┌─────────────┐ │
│ │Socket/RMI   │ │    │ │Socket/RMI   │ │    │ │Socket/RMI   │ │
│ └─────────────┘ │    │ └─────────────┘ │    │ └─────────────┘ │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
                                 ▼
                    ┌─────────────────────────┐
                    │       SERVER            │
                    │                         │
                    │ ┌─────────────────────┐ │
                    │ │   GameManager       │ │
                    │ │   (Singleton)       │ │
                    │ └─────────────────────┘ │
                    │ ┌─────────────────────┐ │
                    │ │  Socket Server      │ │
                    │ │  Port 5002          │ │
                    │ └─────────────────────┘ │
                    │ ┌─────────────────────┐ │
                    │ │  RMI Registry       │ │
                    │ │  Port 1099          │ │
                    │ └─────────────────────┘ │
                    │ ┌─────────────────────┐ │
                    │ │  Game Controllers   │ │
                    │ │  (Multiple Games)   │ │
                    │ └─────────────────────┘ │
                    └─────────────────────────┘
```

## Analisi delle Relazioni

### 1. **Dependency Injection**
- `GameController` riceve `Game` instance
- `VirtualView` implementations inject connection specifics
- `CommandFactory` creates commands based on message type

### 2. **Composition vs Aggregation**
- `Game` **composes** `State` (lifecycle tied)
- `GameManager` **aggregates** `GameController` instances
- `Player` **composes** `ShipBoard` and components

### 3. **Interface Segregation**
- `VirtualView` interface for client communication
- `VirtualServer` interface for server communication
- `Command` interface for action execution
- `State` abstract class for game phases

### 4. **Observer Relationships**
- `ObserverManager` maintains list of `VirtualView` observers
- `Game` notifies `ObserverManager` of state changes
- Broadcast vs Point-to-point messaging patterns

## Metriche UML

### Complessità Strutturale
- **Classi totali**: ~120+
- **Interfacce**: 8 principali (VirtualView, VirtualServer, GameInterface, State)
- **Sealed Classes**: ShipComponent, Card hierarchy per type safety
- **Pattern implementati**: 8 principali (MVC, State, Command, Observer, Factory, Singleton, Proxy, Template Method)
- **Livelli di astrazione**: 4 (Model, View, Controller, Communication)

### Accoppiamento
- **Alto accoppiamento**: Model interno con Game-State-Player relationships
- **Basso accoppiamento**: Communication layer con VirtualView/VirtualServer abstractions  
- **Zero coupling**: Client implementations completamente intercambiabili (Socket vs RMI)
- **Dependency Injection**: GameController riceve Game instance

### Coesione
- **Alta coesione**: Package-based organization con responsabilità distinte
- **Single Responsibility**: GameManager per server management, GameController per game logic
- **Separazione concerns**: Networking, Game Logic, UI sono completamente separati
- **Command isolation**: Ogni command ha una singola responsabilità specifica

---

*Diagrammi UML e Architettura - Galaxy Trucker IS25-AM09*