# Gestione Thread e Concorrenza

## Architettura Multi-Thread

Il sistema Galaxy Trucker implementa un'architettura multi-thread sofisticata per gestire connessioni simultanee, partite multiple e aggiornamenti in tempo reale.

## Thread Management Overview

### Calcolo Thread Totali
```
Thread Totali = 1 (Main) + N (Socket Clients) + 1 (RMI Registry) + 
                1 (RMI Heartbeat) + M (Active Games) + K (RMI Auto-Threads)
```

**Dove:**
- **N** = Numero di client connessi via Socket TCP
- **M** = Numero di partite attive simultanee  
- **K** = Thread automatici JVM per RMI (variabile, gestiti dalla JVM)

### Esempio Pratico
Per un server con:
- 8 client Socket connessi
- 2 partite attive
- RMI attivo

**Thread count**: 1 + 8 + 1 + 1 + 2 + ~3-5 = **16-18 thread totali**

## Dettaglio Thread per Componente

### 1. **Main Server Thread**
```java
public class UnifiedGameServer {
    private static GameManager gameManager;
    private static SocketServer socketServer;
    private static RmiServer rmiServer;
    
    public static void main(String[] args) {
        gameManager = GameManager.getInstance();
        
        try {
            startServers();
            
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("Shutting down server gracefully...");
                shutdown();
            }));
            
            System.out.println("Galaxy Trucker Server started successfully");
            System.out.println("Press Ctrl+C to stop the server");
            
            Thread.currentThread().join();
            
        } catch (Exception e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void startServers() throws Exception {
        startSocketServer();
        startRmiServer();
    }
    
    private static void startSocketServer() throws IOException {
        ServerSocket listenSocket = new ServerSocket(5002);
        socketServer = new SocketServer(listenSocket, gameManager);
        
        Thread socketThread = new Thread(() -> {
            try {
                socketServer.runServer();
            } catch (IOException e) {
                System.err.println("Socket server error: " + e.getMessage());
            }
        }, "SocketServer-Main");
        socketThread.start();
    }
    
    private static void startRmiServer() throws RemoteException {
        rmiServer = new RmiServer(gameManager);
        rmiServer.startServer();
    }
    
    private static void shutdown() {
        try {
            if (rmiServer != null) {
                rmiServer.stopServer();
            }
            if (gameManager != null) {
                gameManager.shutdown();
            }
        } catch (Exception e) {
            System.err.println("Error during shutdown: " + e.getMessage());
        }
    }
}
```

**Responsabilità:**
- Inizializzazione GameManager (Singleton)
- Avvio server Socket e RMI
- Coordinamento shutdown graceful
- Gestione lifecycle del server

### 2. **Socket Connection Threads**

#### Thread per Client Handler
```java
// SocketServer.java - Client thread spawning
public void runServer() throws IOException {
    while ((clientSocket = this.listenSocket.accept()) != null) {
        String connectionId = generateConnectionId();
        
        SocketClientHandler handler = new SocketClientHandler(
            this.serializer, this, socketRx, socketTx, 
            this.gameManager, connectionId
        );
        
        gameManager.addToLobby(connectionId, handler);
        
        // CRITICAL: Each client gets dedicated thread
        new Thread(() -> {
            try {
                handler.runVirtualView(); // Blocking I/O loop
            } catch (IOException e) {
                // Cleanup on disconnection
                gameManager.removeFromLobby(connectionId);
                synchronized (clients) {
                    clients.remove(handler);
                }
                System.out.println("Client " + connectionId + " disconnected");
            }
        }, "SocketClient-" + connectionId).start();
    }
}
```

#### Client Handler Loop
```java
// SocketClientHandler.java - Main client loop
public class SocketClientHandler implements VirtualView {
    public void runVirtualView() throws IOException {
        String receivedMessage;
        
        // Blocking I/O loop - one per client
        while ((receivedMessage = this.socketRx.receive()) != null) {
            try {
                GameMessage message = serializer.deserialize(receivedMessage);
                
                // Thread-safe message routing
                synchronized (this) {
                    if (currentGameController != null) {
                        currentGameController.routeMessage(connectionId, message);
                    } else {
                        gameManager.routeLobbyMessage(connectionId, message);
                    }
                }
            } catch (Exception e) {
                sendError("Message processing failed: " + e.getMessage());
            }
        }
    }
}
```

**Caratteristiche:**
- **1 Thread dedicato** per ogni connessione Socket
- **Blocking I/O** per semplicità di gestione
- **JSON Serialization** thread-safe con Gson
- **Automatic cleanup** su disconnessione
- **Error isolation** per robustezza

### 3. **RMI Management Threads**

#### RMI Registry Thread
```java
// RmiServer.java - RMI setup
public void startServer() throws RemoteException {
    // Creates dedicated registry thread
    Registry registry = LocateRegistry.createRegistry(RMI_PORT);
    registry.rebind(SERVER_NAME, this);
    
    System.out.println("RMI Server started on port " + RMI_PORT);
}
```

#### Heartbeat Monitor Thread
```java
// RmiServer.java - Dedicated heartbeat monitoring
private final ScheduledExecutorService heartbeatExecutor = 
    Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "RMI-Heartbeat-Monitor");
        t.setDaemon(true);
        return t;
    });

public void startHeartbeatMonitoring() {
    heartbeatExecutor.scheduleAtFixedRate(
        this::checkAllClientConnections,
        HEARTBEAT_INTERVAL_MS,    // 20 seconds
        HEARTBEAT_INTERVAL_MS,    // 20 seconds  
        TimeUnit.MILLISECONDS
    );
}

private void checkAllClientConnections() {
    long currentTime = System.currentTimeMillis();
    List<String> deadClients = new ArrayList<>();
    
    // Check each client's last heartbeat
    for (String clientId : lobbyClients.keySet()) {
        VirtualViewRmi client = lobbyClients.get(clientId);
        long timeSinceLastSeen = currentTime - lastHeartbeat.get(clientId);
        
        if (timeSinceLastSeen > CLIENT_TIMEOUT_MS) { // 45 seconds
            if (!pingClient(client, clientId)) {
                deadClients.add(clientId);
            }
        }
    }
    
    // Cleanup dead connections
    deadClients.forEach(this::unregisterClient);
}
```

#### RMI Callback Threads
```java
// Automatic JVM-managed threads for RMI calls
// These are created automatically by the RMI runtime
// Typically 3-5 threads for:
// - UnicastRemoteObject threads  
// - RMI TCP Accept threads
// - RMI TCP Connection threads
// - GC Daemon threads for distributed GC
```

**Caratteristiche RMI:**
- **Registry Thread**: Gestione registro RMI porta 1099
- **Heartbeat Thread**: Monitoring connessioni ogni 20s
- **Auto Threads**: JVM gestisce automaticamente thread RMI
- **Timeout**: 45 secondi per detection disconnessioni
- **Daemon Threads**: Non bloccano shutdown JVM

### 4. **Game Logic Threads**

#### Game Controller Thread
```java
public class GameController {
    private final GameInterface game;
    private String gameId;
    private final GameManager gameManager;
    private final CommandHistory commandHistory;
    private Thread commandExecutor;
    private volatile boolean running;
    private final int gameLevel;
    
    public GameController(String gameId, GameManager gameManager, int gameLevel) {
        this.gameId = gameId;
        this.gameManager = gameManager;
        this.gameLevel = gameLevel;
        this.game = new Game(this.gameId, this.gameManager, gameLevel);
        this.commandHistory = new CommandHistory();
        this.commandExecutor = null;
        this.running = true;
    }
    
    public GameInterface getGame() {
        return game;
    }
    
    public Command createAndAddToPileCommand(GameMessage message) {
        return CommandFactory.createCommand(game, message);
    }
    
    public void shutdown() {
        running = false;
        if (commandExecutor != null) {
            commandExecutor.interrupt();
        }
    }
    
    public void handlePlayerDisconnection(String connectionId) {
        
    }
}
```

#### Command Processing
```java
// CommandHistory.java - Thread-safe command execution
public class CommandHistory {
    private final Queue<Command> commandQueue = new ConcurrentLinkedQueue<>();
    private final ReentrantLock executionLock = new ReentrantLock();
    
    public void executeCommand(Command command) {
        executionLock.lock();
        try {
            // Ensure sequential command execution
            command.execute(game);
            commandQueue.add(command);
            
            // Notify observers
            game.getObserverManager().notifyStateChange();
        } finally {
            executionLock.unlock();
        }
    }
}
```

#### Observer Notifications
```java
// ObserverManager.java - Thread-safe observer pattern
public class ObserverManager {
    private final List<VirtualView> observers = new CopyOnWriteArrayList<>();
    private final ExecutorService notificationExecutor = 
        Executors.newFixedThreadPool(2, r -> {
            Thread t = new Thread(r, "Observer-Notification");
            t.setDaemon(true);
            return t;
        });
    
    public void notifyStateChange() {
        StateUpdateMessage update = createStateUpdate();
        
        // Parallel notification to all observers
        notificationExecutor.submit(() -> {
            for (VirtualView observer : observers) {
                try {
                    observer.updateGameState(update);
                } catch (Exception e) {
                    handleObserverError(observer, e);
                }
            }
        });
    }
}
```

**Caratteristiche Game Threads:**
- **1 Thread per partita**: Ogni GameController ha thread dedicato
- **Message Queue**: Coda thread-safe per comandi
- **Sequential Processing**: Comandi eseguiti sequenzialmente per consistenza
- **Observer Pool**: Thread pool per notifiche parallele
- **State Synchronization**: Sincronizzazione stato gioco

## Sincronizzazione e Thread Safety

### Strutture Dati Thread-Safe

#### GameManager (Singleton)
```java
// GameManager.java - Thread-safe singleton
public class GameManager {
    private static volatile GameManager instance;
    private static final Object lock = new Object();
    
    // Thread-safe collections
    private final ConcurrentHashMap<String, VirtualView> lobbyConnections;
    private final ConcurrentHashMap<String, GameController> activeGames;
    private final ConcurrentHashMap<String, GameInfo> gameMetadata;
    
    public static GameManager getInstance() {
        if (instance == null) {
            synchronized (lock) {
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
}
```

#### Game State Protection
```java
// Game.java - State synchronization
public class Game {
    private final Object stateLock = new Object();
    private volatile State currentState;
    
    public void setState(State newState) {
        synchronized (stateLock) {
            State oldState = this.currentState;
            this.currentState = newState;
            
            // Atomic state transition
            if (oldState != null) {
                oldState.exitState(this);
            }
            newState.enterState(this);
            
            // Notify after state is fully changed
            observerManager.notifyStateChange();
        }
    }
    
    public State getCurrentState() {
        return currentState; // volatile read
    }
}
```

### Lock Hierarchy e Deadlock Prevention

#### Lock Ordering
```java
// Consistent lock ordering to prevent deadlocks
// 1. GameManager locks first
// 2. Then GameController locks  
// 3. Finally Game state locks

public void transferPlayerBetweenGames(String playerId, String fromGameId, String toGameId) {
    GameManager gameManager = GameManager.getInstance();
    
    synchronized (gameManager) {              // Level 1
        GameController fromGame = activeGames.get(fromGameId);
        GameController toGame = activeGames.get(toGameId);
        
        // Always acquire locks in consistent order (by gameId)
        GameController firstLock = fromGameId.compareTo(toGameId) < 0 ? fromGame : toGame;
        GameController secondLock = fromGameId.compareTo(toGameId) < 0 ? toGame : fromGame;
        
        synchronized (firstLock) {            // Level 2
            synchronized (secondLock) {        // Level 2
                // Safe to modify both games
                fromGame.removePlayer(playerId);
                toGame.addPlayer(playerId);
            }
        }
    }
}
```

### Performance Ottimizzazioni

#### Read-Write Locks
```java
// GameController.java - Read-heavy operations optimization
public class GameController {
    private final ReadWriteLock gameStateLock = new ReentrantReadWriteLock();
    private final Lock readLock = gameStateLock.readLock();
    private final Lock writeLock = gameStateLock.writeLock();
    
    public GameState getGameState() {
        readLock.lock();
        try {
            return game.getState().createSnapshot();
        } finally {
            readLock.unlock();
        }
    }
    
    public void executeCommand(Command command) {
        writeLock.lock();
        try {
            command.execute(game);
        } finally {
            writeLock.unlock();
        }
    }
}
```

#### Lock-Free Structures
```java
// ObserverManager.java - Lock-free observer list
public class ObserverManager {
    // CopyOnWriteArrayList for read-heavy operations
    private final CopyOnWriteArrayList<VirtualView> observers = new CopyOnWriteArrayList<>();
    
    public void addObserver(VirtualView observer) {
        observers.add(observer); // Lock-free write
    }
    
    public void notifyAllObservers(GameUpdateMessage message) {
        // Lock-free iteration, snapshot-based
        for (VirtualView observer : observers) {
            observer.receiveMessage(message);
        }
    }
}
```

## Gestione Errori Thread-Safe

### Exception Handling
```java
// Thread-safe error handling pattern
public class SafeThreadExecution {
    public static void executeWithErrorHandling(Runnable task, String threadName) {
        Thread thread = new Thread(() -> {
            try {
                task.run();
            } catch (Exception e) {
                // Log error without affecting other threads
                System.err.println("Error in thread " + threadName + ": " + e.getMessage());
                e.printStackTrace();
                
                // Notify monitoring system
                ErrorReportingSystem.reportThreadError(threadName, e);
            }
        }, threadName);
        
        thread.setUncaughtExceptionHandler((t, e) -> {
            System.err.println("Uncaught exception in thread " + t.getName());
            e.printStackTrace();
        });
        
        thread.start();
    }
}
```

### Resource Cleanup
```java
// Guaranteed resource cleanup
public class ResourceManager {
    private final Set<AutoCloseable> resources = ConcurrentHashMap.newKeySet();
    
    public void addResource(AutoCloseable resource) {
        resources.add(resource);
    }
    
    public void shutdown() {
        for (AutoCloseable resource : resources) {
            try {
                resource.close();
            } catch (Exception e) {
                System.err.println("Error closing resource: " + e.getMessage());
            }
        }
        resources.clear();
    }
}
```

## Monitoring e Debugging

### Thread Pool Monitoring
```java
// Thread pool health monitoring
public class ThreadPoolMonitor {
    public static void monitorThreadPool(ThreadPoolExecutor executor, String poolName) {
        ScheduledExecutorService monitor = Executors.newSingleThreadScheduledExecutor();
        
        monitor.scheduleAtFixedRate(() -> {
            System.out.printf("%s - Active: %d, Completed: %d, Queue: %d%n",
                poolName,
                executor.getActiveCount(),
                executor.getCompletedTaskCount(),
                executor.getQueue().size());
        }, 0, 30, TimeUnit.SECONDS);
    }
}
```

### Deadlock Detection
```java
// JMX-based deadlock detection
public class DeadlockDetector {
    private final ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
    
    public void detectDeadlocks() {
        long[] deadlockedThreads = threadBean.findDeadlockedThreads();
        
        if (deadlockedThreads != null) {
            ThreadInfo[] threadInfos = threadBean.getThreadInfo(deadlockedThreads);
            
            System.err.println("DEADLOCK DETECTED!");
            for (ThreadInfo threadInfo : threadInfos) {
                System.err.println("Thread: " + threadInfo.getThreadName());
                System.err.println("Blocked on: " + threadInfo.getLockName());
            }
        }
    }
}
```

---

*Gestione Thread e Concorrenza - Galaxy Trucker IS25-AM09*