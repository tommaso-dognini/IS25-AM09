# Diagrammi UML e Architettura

## Panoramica Generale

Il progetto Galaxy Trucker include una serie completa di diagrammi UML che documentano l'architettura del sistema a diversi livelli di dettaglio, dalle interazioni ad alto livello fino ai dettagli implementativi specifici.

## Diagrammi Strutturali

### 1. **Architettura High-Level Model-Controller**
- **File**: [UML_HighLevel_ModelController.puml](../UML_HighLevel_ModelController.puml)
- **Descrizione**: Visione ad alto livello dell'architettura MVC
- **Contiene**: 
  - Relazioni tra Model, View e Controller
  - Flusso di dati principale
  - Separazione delle responsabilità

### 2. **Modello del Dominio**
- **File**: [UML_Model_GalaxyTrucker.puml](../UML_Model_GalaxyTrucker.puml)
- **Descrizione**: Dettaglio completo del layer Model
- **Contiene**:
  - Entità di gioco (Player, Game, Cards, Components)
  - Relazioni tra oggetti del dominio
  - Stati del gioco e transizioni
  - Algoritmi di scoring e validazione

### 3. **Architettura del Client**
- **File**: [UML_Client_GalaxyTrucker.puml](../UML_Client_GalaxyTrucker.puml)
- **Descrizione**: Struttura del client multi-interfaccia
- **Contiene**:
  - GUI JavaFX components
  - TUI command line interface
  - Connection factories (Socket/RMI)
  - Input handlers e event management

### 4. **Protocolli di Comunicazione**
- **File**: [UML_CommunicationProtocol_GalaxyTrucker.puml](../UML_CommunicationProtocol_GalaxyTrucker.puml)
- **Descrizione**: Layer di comunicazione e networking
- **Contiene**:
  - VirtualView abstraction
  - Socket TCP implementation
  - RMI remote interfaces
  - Message serialization (JSON)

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
- **Classi totali**: ~150+
- **Interfacce**: 12
- **Pattern implementati**: 8 principali
- **Livelli di astrazione**: 4 (Model, View, Controller, Communication)

### Accoppiamento
- **Alto accoppiamento**: Model interno (giustificato per performance)
- **Basso accoppiamento**: Communication layer (design goal)
- **Zero coupling**: Client implementations (Socket vs RMI)

### Coesione
- **Alta coesione**: All'interno di ogni package
- **Responsabilità singola**: Ogni classe ha un ruolo specifico
- **Separazione concerns**: Network, Game Logic, UI distinctly separated

---

*Diagrammi UML e Architettura - Galaxy Trucker IS25-AM09*