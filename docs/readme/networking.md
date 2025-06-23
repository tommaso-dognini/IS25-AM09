# Comunicazione di Rete

## Panoramica Architettura di Rete

Il sistema Galaxy Trucker implementa un'architettura di comunicazione **dual-stack** che supporta sia **Socket TCP** che **RMI (Remote Method Invocation)**, permettendo ai client di scegliere il protocollo più adatto alle loro esigenze.

## Modalità di Connessione

### Socket TCP Implementation

#### Architettura Server
```java
public class SocketServer {
    private ServerSocket listenSocket;
    private GameManager gameManager;
    private List<SocketClientHandler> clients;
    
    public SocketServer(ServerSocket listenSocket, GameManager gameManager) {
        this.listenSocket = listenSocket;
        this.gameManager = gameManager;
        this.clients = new ArrayList<>();
    }
    
    public void runServer() throws IOException {
        Socket clientSocket;
        while ((clientSocket = this.listenSocket.accept()) != null) {
            String connectionId = generateConnectionId();
            
            SocketClientHandler handler = new SocketClientHandler(
                this.serializer, this, socketRx, socketTx, 
                this.gameManager, connectionId
            );
            
            this.clients.add(handler);
            gameManager.addToLobby(connectionId, handler);
            new Thread(handler::runVirtualView, "SocketClient-" + connectionId).start();
        }
    }
    
    private String generateConnectionId() {
        return "socket_" + System.currentTimeMillis() + "_" + counter++;
    }
}
```

#### Caratteristiche Socket TCP
- **Porta Default**: 5002 (configurabile)
- **Protocollo**: TCP con keep-alive automatico
- **Serializzazione**: JSON utilizzando Gson per compatibilità cross-platform
- **Thread Management**: 1 thread dedicato per ogni client connesso
- **Connection Pooling**: ID univoci per tracking delle sessioni
- **Error Handling**: Cleanup automatico delle risorse su disconnessione

#### Gestione Messaggi JSON
```java
// Struttura messaggio standard
{
  "action": "placeComponent",
  "playerName": "player1", 
  "gameId": "game123",
  "timestamp": 1640995200000,
  "data": {
    "componentId": "comp_001",
    "position": {"x": 2, "y": 3},
    "rotation": 90
  }
}
```

### RMI Implementation

#### Server Setup
```java
public class RmiServer extends UnicastRemoteObject implements VirtualServerRmi {
    private static final int RMI_PORT = 1099;
    private static final String SERVER_NAME = "GalaxyTruckerRMI";
    private final GameManager gameManager;
    private Registry registry;
    private ScheduledExecutorService heartbeatExecutor;
    
    public RmiServer(GameManager gameManager) throws RemoteException {
        super();
        this.gameManager = gameManager;
        this.heartbeatExecutor = Executors.newSingleThreadScheduledExecutor();
    }
    
    public void startServer() throws RemoteException {
        this.registry = LocateRegistry.createRegistry(RMI_PORT);
        this.registry.rebind(SERVER_NAME, this);
        
        heartbeatExecutor.scheduleAtFixedRate(
            this::checkAllClientConnections,
            HEARTBEAT_INTERVAL_MS, HEARTBEAT_INTERVAL_MS, 
            TimeUnit.MILLISECONDS
        );
        
        System.out.println("RMI Server started on " + getRealNetworkIP() + ":" + RMI_PORT);
    }
    
    public void stopServer() throws RemoteException {
        if (registry != null) {
            registry.unbind(SERVER_NAME);
        }
        heartbeatExecutor.shutdown();
    }
}
```

#### Caratteristiche RMI
- **Porta Registry**: 1099 (standard RMI)
- **Server Name**: "GalaxyTruckerRMI"
- **Invocazione**: Trasparente di metodi remoti
- **Marshalling**: Automatico per oggetti Java serializzabili
- **Registry**: Centralizzato per service discovery
- **Heartbeat**: Monitoring ogni 20 secondi con timeout 45 secondi

#### Sistema Heartbeat Avanzato
```java
// RmiServer.java - Advanced heartbeat management
private void checkAllClientConnections() {
    long currentTime = System.currentTimeMillis();
    List<String> deadClients = new ArrayList<>();
    
    for (String clientId : lobbyClients.keySet()) {
        VirtualViewRmi client = lobbyClients.get(clientId);
        long timeSinceLastSeen = currentTime - lastHeartbeat.get(clientId);
        
        if (timeSinceLastSeen > CLIENT_TIMEOUT_MS) {
            if (!pingClient(client, clientId)) {
                deadClients.add(clientId);
                System.out.println("Client " + clientId + " detected as disconnected");
            }
        }
    }
    
    // Cleanup dead connections
    for (String deadClient : deadClients) {
        unregisterClient(deadClient);
    }
}

private boolean pingClient(VirtualViewRmi client, String clientId) {
    try {
        client.ping(); // Remote method call
        updateLastHeartbeat(clientId);
        return true;
    } catch (RemoteException e) {
        return false; // Client unreachable
    }
}
```

## Protocollo di Comunicazione

### Formato dei Messaggi

#### JSON Message Structure (Socket)
```json
{
  "messageType": "GAME_ACTION",
  "action": "placeComponent",
  "playerName": "player1",
  "gameId": "game123", 
  "data": {
    "componentId": "comp_001",
    "position": {"x": 2, "y": 3},
    "rotation": 90,
    "validated": true
  },
  "timestamp": 1640995200000,
  "sequenceNumber": 42
}
```

#### Game Update Messages
```java
// GameUpdateMessage.java - Broadcast/Point-to-point messages
public class GameUpdateMessage {
    private String messageType;        // "STATE_UPDATE", "PLAYER_ACTION", etc.
    private String targetPlayer;       // null for broadcast
    private boolean broadcastToAll;    // true for all players
    private Map<String, Object> data;  // Message payload
    private long timestamp;            // Message timestamp
    private String gameId;             // Target game
}

// StateUpdateMessage.java - Game state synchronization  
public class StateUpdateMessage {
    private String currentState;       // "ASSEMBLING", "DRAWING", etc.
    private String currentPlayer;      // Nome del giocatore di turno
    private String currentCard;        // Nome della carta attuale
    private String currentCardImage;   // Path immagine carta
    private int internalState;         // Stato interno per logica specifica
    private Map<String, Object> gameData; // Dati aggiuntivi stato
}
```

#### RMI Remote Interfaces
```java
public interface VirtualServerRmi extends Remote {
    void registerClient(String clientId, VirtualViewRmi clientCallback) 
        throws RemoteException;
    void unregisterClient(String clientId) throws RemoteException;
    void execute(GameMessage message) throws RemoteException;
    void heartbeat(String clientId) throws RemoteException;
}

public interface VirtualViewRmi extends Remote {
    void showGameUpdate(GameUpdateMessage message) throws RemoteException;
    void showStateUpdate(StateUpdateMessage state) throws RemoteException;
    void reportError(String errorDetails) throws RemoteException;
    void ping() throws RemoteException;
}
```

### Gestione degli Stati di Rete

#### Connection State Management
```java
public class GameManager {
    private final Map<String, VirtualView> lobbyConnections = new ConcurrentHashMap<>();
    private final Map<String, GameController> activeGames = new ConcurrentHashMap<>();
    private final Map<String, GameInfo> gameMetadata = new ConcurrentHashMap<>();
    
    private static volatile GameManager instance;
    
    public static GameManager getInstance() {
        if (instance == null) {
            synchronized (GameManager.class) {
                if (instance == null) {
                    instance = new GameManager();
                }
            }
        }
        return instance;
    }
    
    public synchronized void addToLobby(String connectionId, VirtualView connection) {
        lobbyConnections.put(connectionId, connection);
        notifyLobbyUpdate();
    }
    
    public synchronized void removeFromLobby(String connectionId) {
        VirtualView connection = lobbyConnections.remove(connectionId);
        if (connection != null) {
            for (GameController game : activeGames.values()) {
                game.handlePlayerDisconnection(connectionId);
            }
        }
    }
    
    public GameController getGame(String gameId) {
        return activeGames.get(gameId);
    }
    
    public void shutdown() {
        activeGames.values().forEach(GameController::shutdown);
        activeGames.clear();
        lobbyConnections.clear();
    }
}
```

#### Resilienza alle Disconnessioni
```java
// GameController.java - Disconnection handling
public class GameController {
    private final Map<String, Player> players = new ConcurrentHashMap<>();
    private final Map<String, VirtualView> connections = new ConcurrentHashMap<>();
    
    public void handlePlayerDisconnection(String playerId) {
        Player player = players.get(playerId);
        if (player != null) {
            player.setConnected(false);
            
            // Notify other players
            broadcastMessage(new GameUpdateMessage(
                "PLAYER_DISCONNECTED", 
                null, true, 
                Map.of("playerId", playerId, "playerName", player.getName())
            ));
            
            // Check if game should pause
            long connectedPlayers = players.values().stream()
                .filter(Player::isConnected)
                .count();
                
            if (connectedPlayers <= 1) {
                pauseGame("Waiting for players to reconnect...");
                startReconnectionTimer();
            }
        }
    }
    
    public boolean handleReconnection(String playerId, VirtualView newConnection) {
        Player player = players.get(playerId);
        if (player != null) {
            player.setConnected(true);
            connections.put(playerId, newConnection);
            
            // Send current game state to reconnected player
            newConnection.updateGameState(game.getCurrentState());
            
            // Resume game if enough players
            if (isPaused() && getConnectedPlayerCount() >= 2) {
                resumeGame();
            }
            
            return true;
        }
        return false;
    }
}
```

## Strategia di Messaging

### Broadcast vs Point-to-Point

#### Broadcast Messages (via ObserverManager)
```java
// ObserverManager.java - Broadcast implementation
public class ObserverManager {
    private final List<VirtualView> connections = new ArrayList<>();
    
    public void broadcastStateUpdate() {
        StateUpdateMessage message = createStateUpdateMessage();
        synchronized (connections) {
            for (VirtualView connection : connections) {
                try {
                    connection.updateGameState(message);
                } catch (Exception e) {
                    handleConnectionError(connection, e);
                }
            }
        }
    }
    
    public void broadcastGameUpdate(GameUpdateMessage update) {
        synchronized (connections) {
            for (VirtualView connection : connections) {
                try {
                    connection.receiveMessage(update);
                } catch (Exception e) {
                    handleConnectionError(connection, e);
                }
            }
        }
    }
}
```

**Casi d'uso Broadcast:**
- Aggiornamenti di stato globale (cambio fase del gioco)
- Eventi condivisi (carte pescate, turni completati)
- Notifiche di sistema (disconnessioni/riconnessioni)
- Aggiornamenti classifica (punteggi intermedi e finali)

#### Point-to-Point Messages
```java
// ObserverManager.java - Point-to-point implementation
public void sendToPlayer(String playerId, GameUpdateMessage message) {
    VirtualView targetConnection = playerConnections.get(playerId);
    if (targetConnection != null) {
        try {
            targetConnection.receiveMessage(message);
        } catch (Exception e) {
            handleConnectionError(targetConnection, e);
        }
    }
}

public void sendPrivateUpdate(String playerId, Map<String, Object> privateData) {
    GameUpdateMessage message = new GameUpdateMessage(
        "PRIVATE_UPDATE", playerId, false, privateData
    );
    sendToPlayer(playerId, message);
}
```

**Casi d'uso Point-to-Point:**
- Azioni specifiche del giocatore (conferme piazzamento)
- Dati privati (risorse personali, componenti in mano)
- Messaggi di errore personalizzati (validazione azioni)
- Notifiche di turno (quando è il turno del giocatore)

## Performance e Ottimizzazione

### Connection Pooling
- **Riutilizzo connessioni** per ridurre overhead
- **Connection ID univoci** per tracking sessioni
- **Timeout configurabili** per cleanup automatico
- **Thread pool bounded** per evitare resource exhaustion

### Message Optimization
- **JSON compression** per messaggi grandi
- **Message batching** per aggiornamenti frequenti
- **Delta updates** invece di full state sync
- **Priority queuing** per messaggi critici

### Error Recovery
- **Automatic retry** con exponential backoff
- **Circuit breaker pattern** per servizi degraded
- **Graceful degradation** in caso di network issues
- **State reconciliation** dopo reconnection

---

*Comunicazione di Rete - Galaxy Trucker IS25-AM09*