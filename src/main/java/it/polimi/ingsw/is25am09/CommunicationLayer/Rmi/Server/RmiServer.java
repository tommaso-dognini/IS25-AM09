package it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server;

import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client.VirtualServerRmi;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;
import it.polimi.ingsw.is25am09.Server.GameManager;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * The type Rmi server.
 */
public class RmiServer extends UnicastRemoteObject implements VirtualServerRmi {
    private static final long serialVersionUID = 1L;
    private static final int RMI_PORT = 1099;
    private static final String SERVER_NAME = "GalaxyTruckerRMI";

    private final GameManager gameManager;

    // ⭐ MAPPA DEI CLIENT HANDLER (come SocketServer con SocketClientHandler)
    private final Map<String, RmiClientHandler> clientHandlers = new ConcurrentHashMap<>();

    private final AtomicLong connectionCounter = new AtomicLong(0);

    // Heartbeat system semplificato - delegato ai singoli handler
    private final transient ScheduledExecutorService cleanupExecutor;
    private volatile boolean serverRunning = true;

    /**
     * Instantiates a new Rmi server.
     *
     * @param gameManager the game manager
     * @throws RemoteException the remote exception
     */
    public RmiServer(GameManager gameManager) throws RemoteException {
        super();
        this.gameManager = gameManager;

        // Executor per cleanup periodico
        this.cleanupExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "RMI-Cleanup");
            t.setDaemon(true);
            return t;
        });

        startPeriodicCleanup();
    }

    private void startPeriodicCleanup() {
        cleanupExecutor.scheduleAtFixedRate(() -> {
            if (!serverRunning) {
                return;
            }

            // Cleanup semplice - rimuovi handler non più running
            clientHandlers.entrySet().removeIf(entry -> {
                RmiClientHandler handler = entry.getValue();
                if (!handler.getIsRunning().get()) {
                    System.out.println("Cleaning up dead RMI handler: " + entry.getKey());
                    return true;
                }
                return false;
            });

        }, 60000, 60000, TimeUnit.MILLISECONDS); // Ogni minuto
    }

    /**
     * Start server.
     *
     * @throws RemoteException the remote exception
     */
    public void startServer() throws RemoteException {
        try {
            // Configure RMI server hostname for remote connections
            String hostname = System.getProperty("java.rmi.server.hostname");
            if (hostname == null || hostname.isEmpty()) {
                // Try to auto-detect real network IP (not localhost/127.x.x.x)
                try {
                    hostname = getRealNetworkIP();
                    if (hostname != null && !hostname.startsWith("127.")) {
                        System.setProperty("java.rmi.server.hostname", hostname);
                        System.out.println("✅ Auto-configured RMI hostname: " + hostname);
                    } else {
                        // Fallback to localhost if no network IP found
                        System.setProperty("java.rmi.server.hostname", "localhost");
                        System.out.println("⚠️  Could not auto-detect valid network IP. Using localhost. For remote connections, set -Djava.rmi.server.hostname=YOUR_PUBLIC_IP");
                    }
                } catch (Exception e) {
                    System.setProperty("java.rmi.server.hostname", "localhost");
                    System.out.println("⚠️  Could not auto-detect hostname, using localhost. For remote connections, set -Djava.rmi.server.hostname=YOUR_PUBLIC_IP");
                }
            } else {
                System.out.println("✅ Using configured RMI hostname: " + hostname);
            }
            
            // Additional RMI configuration for better remote connectivity
            System.setProperty("java.rmi.server.useCodebaseOnly", "false");
            System.setProperty("java.rmi.server.disableHttp", "false");
            
            Registry registry;
            try {
                // Try to create a new registry
                registry = LocateRegistry.createRegistry(RMI_PORT);
                System.out.println("✅ Created new RMI registry on port " + RMI_PORT);
            } catch (RemoteException e) {
                // Registry might already exist, try to get it
                System.out.println("⚠️  Registry already exists, attempting to use existing one...");
                registry = LocateRegistry.getRegistry(RMI_PORT);
            }
            
            registry.rebind(SERVER_NAME, this);
            System.out.println("✅ RMI Server bound to registry on port " + RMI_PORT);
            System.out.println("🔗 Service name: " + SERVER_NAME);
            
            // Print current hostname configuration
            String currentHostname = System.getProperty("java.rmi.server.hostname");
            System.out.println("🌐 RMI hostname: " + (currentHostname != null ? currentHostname : "default"));
            
            // Test the binding by listing registry contents
            try {
                String[] boundNames = registry.list();
                System.out.println("📋 Registry services: " + String.join(", ", boundNames));
            } catch (Exception e) {
                System.out.println("⚠️  Could not list registry services: " + e.getMessage());
            }
        } catch (RemoteException e) {
            System.err.println("RMI Server startup failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Stop server.
     */
    public void stopServer() {
        serverRunning = false;

        // Cleanup tutti i client handler
        for (RmiClientHandler handler : clientHandlers.values()) {
            handler.cleanup();
        }
        clientHandlers.clear();

        if (cleanupExecutor != null && !cleanupExecutor.isShutdown()) {
            cleanupExecutor.shutdown();
            try {
                if (!cleanupExecutor.awaitTermination(2, TimeUnit.SECONDS)) {
                    cleanupExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                cleanupExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        System.out.println("RMI Server stopped");
    }

    // ⭐ EQUIVALENTE A SocketServer.accept() - CREA UN NUOVO CLIENT HANDLER
    @Override
    public void registerClient(String clientId, VirtualViewRmi clientCallback) {
        System.out.println("Registering RMI client: " + clientId);

        // Genera un connectionId unico (come SocketServer)
        String connectionId = generateConnectionId(clientId);

        // ⭐ CREA UN NUOVO RmiClientHandler (come SocketServer crea SocketClientHandler)
        RmiClientHandler clientHandler = new RmiClientHandler(
                this,
                clientCallback,
                gameManager,
                connectionId
        );

        // Salva il handler
        clientHandlers.put(connectionId, clientHandler);

        // ⭐ AGGIUNGE ALLA LOBBY (come SocketClientHandler inizia inLobby=true)
        LobbyRmiConnection lobbyConnection = new LobbyRmiConnection(clientHandler, connectionId);
        gameManager.addToLobby(connectionId, lobbyConnection);

        System.out.println("RMI Client handler created and added to lobby: " + connectionId);
        // Notifica il client che è stato registrato con successo
        try {
            System.out.println("\nREGISTERED: " + connectionId);
            clientCallback.reportError("REGISTERED: " + connectionId);
        } catch (RemoteException e) {
            System.err.println("Failed to notify client of registration: " + e.getMessage());
        }
    }

    @Override
    public void unregisterClient(String clientId) {
        // Trova il client handler corrispondente
        RmiClientHandler handler = findHandlerByClientId(clientId);
        if (handler != null) {
            String connectionId = handler.getConnectionId();
            System.out.println("Unregistering RMI client: " + clientId + " (connection: " + connectionId + ")");

            // ⭐ CLEANUP DEL HANDLER (come SocketClientHandler.cleanup())
            handler.cleanup();
            clientHandlers.remove(connectionId);
        } else {
            System.out.println("No handler found for RMI client: " + clientId);
        }
    }

    /**
     * Force unregister client.
     *
     * @param connectionId the connection id
     */
// ⭐ METODO PER FORCE DISCONNECT (chiamato da RmiClientHandler)
    public void forceUnregisterClient(String connectionId) throws RemoteException{
        RmiClientHandler handler = clientHandlers.remove(connectionId);
        if (handler != null) {
            handler.cleanup();
            System.out.println("Force unregistered RMI client: " + connectionId);
        }
    }

    // ⭐ GESTIONE MESSAGGI - MANTIENE PROTOCOLLO RMI STANDARD
    @Override
    public void execute(GameMessage message) {
        // Trova il client handler che deve gestire questo messaggio
        RmiClientHandler handler = findHandlerForMessage(message);

        if (handler != null) {
            System.out.println("Routing RMI message " + message.getAction() +
                    " to handler: " + handler.getConnectionId());
            handler.handleMessage(message);
        } else {
            // Se non troviamo un handler specifico, invia a tutti i client registrati
            System.err.println("No handler found for RMI message: " + message.getAction() +
                    " from player: " + message.getPlayerName() +
                    " for game: " + message.getGameId() +
                    ". Sending to all handlers.");
            for(RmiClientHandler h : clientHandlers.values()) {
                h.handleMessage(message);
            }
//            System.err.println("No RMI handler found for message: " + message.getAction() +
//                    " from player: " + message.getPlayerName() +
//                    " for game: " + message.getGameId());
        }
    }

    @Override
    public void heartbeat(String clientId) throws RemoteException {
        // Trova il handler e aggiorna il suo heartbeat
        RmiClientHandler handler = findHandlerByClientId(clientId);
        if (handler != null) {
            handler.updateLastMessageTime();
            System.out.println("💓 RMI Heartbeat received from: " + clientId);
        }
    }

    // ⭐ HELPER METHODS

    private String generateConnectionId(String clientId) {
        return clientId;
    }

    private RmiClientHandler findHandlerByClientId(String clientId) {
        // ⭐ CERCA ESATTO MATCH PER CONNECTION ID
        for (Map.Entry<String, RmiClientHandler> entry : clientHandlers.entrySet()) {
            String connectionId = entry.getKey();
            RmiClientHandler handler = entry.getValue();

            // Il connectionId è "rmi_" + clientId + "_" + numero
            if (connectionId.contains(clientId)) {
                System.out.println("Found handler for clientId " + clientId + ": " + connectionId);
                return handler;
            }
        }

        System.err.println("No handler found for clientId: " + clientId);
        System.err.println("Available handlers: " + clientHandlers.keySet());
        return null;
    }

    private RmiClientHandler findHandlerForMessage(GameMessage message) {
        String playerName = message.getPlayerName();
        String gameId = message.getGameId();
        String action = message.getAction();
        String connectionId = message.getClientId();

        System.out.println("\n\n");
        for (RmiClientHandler handler : clientHandlers.values()) {
            System.out.println("Checking handler: " + handler.getConnectionId() + " for action: " + action);
        }
        System.out.println("\n\n");

        // ⭐ CASO SPECIALE: addPlayer - ora DEVE avere gameId per match preciso
        if ("addPlayer".equals(action)) {
            gameId = message.getStringParameter("gameId");
            if (gameId != null && !gameId.isEmpty()) {
                // Trova handler specifico per questo gameId
                for (RmiClientHandler handler : clientHandlers.values()) {
                    if (handler.isPendingGameJoin() && gameId.equals(handler.getCurrentGameId())) {
                        System.out.println("Found handler for addPlayer by gameId '" + gameId + "': " + handler.getConnectionId());
                        return handler;
                    }
                }
                System.err.println("No handler found for addPlayer with gameId: " + gameId);
            } else {
                System.err.println("addPlayer message missing gameId - required for RMI multipartita");
            }
            return null;
        }

        // Per messaggi post-login, usa playerName
        if (playerName != null && !playerName.isEmpty()) {
            for (RmiClientHandler handler : clientHandlers.values()) {
                if (playerName.equals(handler.getPlayerName())) {
                    return handler;
                }
            }
        }

        // Per messaggi lobby generici, prendi un handler in lobby
        if ("joinGame".equals(action) || "listGames".equals(action) || "createGame".equals(action)) {
            if(clientHandlers.get(connectionId) != null) {
                // Se connectionId è specificato, usa quello
                return clientHandlers.get(connectionId);
            }
            else
            {
                System.err.println("No handler found for lobby action: " + action + " with connectionId: " + connectionId);
            }
        }

        System.err.println("No handler found for action: " + action);
        return null;
    }

    /**
     * Get real network IP address (not localhost/127.x.x.x)
     * Prioritizes VPN interfaces (Tailscale, etc.) over local network
     * @return real IP address or null if not found
     */
    private String getRealNetworkIP() {
        try {
            java.util.Enumeration<java.net.NetworkInterface> interfaces = java.net.NetworkInterface.getNetworkInterfaces();
            String vpnIP = null;
            String localIP = null;
            
            while (interfaces.hasMoreElements()) {
                java.net.NetworkInterface networkInterface = interfaces.nextElement();
                
                // Skip loopback and non-active interfaces
                if (networkInterface.isLoopback() || !networkInterface.isUp()) {
                    continue;
                }
                
                String interfaceName = networkInterface.getName().toLowerCase();
                System.out.println("Checking interface: " + networkInterface.getName());
                
                java.util.Enumeration<java.net.InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    java.net.InetAddress address = addresses.nextElement();
                    
                    // Skip loopback, link-local, and IPv6 addresses
                    if (!address.isLoopbackAddress() && 
                        !address.isLinkLocalAddress() && 
                        address instanceof java.net.Inet4Address) {
                        
                        String ip = address.getHostAddress();
                        System.out.println("Found IP " + ip + " on interface " + networkInterface.getName());
                        
                        // Priority 1: Tailscale VPN (100.x.x.x range)
                        if (ip.startsWith("100.") && 
                            (interfaceName.contains("tailscale") || interfaceName.contains("tail") || 
                             networkInterface.getDisplayName().toLowerCase().contains("tailscale"))) {
                            System.out.println("*** TAILSCALE VPN INTERFACE FOUND: " + ip + " ***");
                            vpnIP = ip;
                            // Don't return immediately, check for more specific Tailscale interfaces
                        }
                        // Priority 2: Other VPN ranges
                        else if (isVPNIP(ip) || isVPNInterface(interfaceName)) {
                            System.out.println("*** VPN INTERFACE FOUND: " + ip + " ***");
                            if (vpnIP == null) { // Only if we haven't found Tailscale yet
                                vpnIP = ip;
                            }
                        }
                        // Priority 3: Local network IP (fallback)
                        else if (localIP == null) {
                            localIP = ip;
                        }
                    }
                }
            }
            
            // Return in priority order: Tailscale/VPN > Local network
            if (vpnIP != null) {
                System.out.println("Using VPN IP: " + vpnIP);
                return vpnIP;
            } else if (localIP != null) {
                System.out.println("Using local network IP: " + localIP);
                return localIP;
            }
            
        } catch (Exception e) {
            System.err.println("Error detecting network IP: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Check if IP address is in VPN ranges
     */
    private boolean isVPNIP(String ip) {
        // Tailscale: 100.64.0.0/10
        if (ip.startsWith("100.")) return true;
        // OpenVPN common ranges
        if (ip.startsWith("10.8.") || ip.startsWith("10.9.")) return true;
        // WireGuard common ranges  
        if (ip.startsWith("10.13.") || ip.startsWith("10.14.")) return true;
        return false;
    }
    
    /**
     * Check if interface name suggests VPN
     */
    private boolean isVPNInterface(String interfaceName) {
        String name = interfaceName.toLowerCase();
        return name.contains("tun") || name.contains("tap") || 
               name.contains("vpn") || name.contains("wg") || 
               name.contains("ovpn") || name.contains("tailscale") ||
               name.contains("tail") || name.contains("zerotier");
    }

    // ⭐ WRAPPER PER LOBBY CONNECTION (equivalente a SocketClientHandler in lobby)
    private class LobbyRmiConnection implements VirtualView {
        private final RmiClientHandler handler;
        private final String connectionId;

        /**
         * Instantiates a new Lobby rmi connection.
         *
         * @param handler      the handler
         * @param connectionId the connection id
         */
        public LobbyRmiConnection(RmiClientHandler handler, String connectionId) {
            this.handler = handler;
            this.connectionId = connectionId;
        }

        @Override
        public void reportError(String errorDetails) throws RemoteException {
            // ⭐ GESTIONE SPECIALE PER JOINED_GAME (come SocketClientHandler)
            if (errorDetails.startsWith("JOINED_GAME:")) {
                String gameId = errorDetails.substring("JOINED_GAME:".length());
                handler.setCurrentGame(gameId);
                System.out.println("RMI Client " + connectionId + " joined game: " + gameId);
            }
            handler.reportError(errorDetails);
        }

        @Override
        public void showStateUpdate(StateUpdateMessage message) throws RemoteException {
            handler.showStateUpdate(message);
        }

        @Override
        public void showGameUpdate(GameUpdateMessage message) throws RemoteException {
            handler.showGameUpdate(message);
        }

        @Override
        public void ping() throws RemoteException {
            handler.ping();
        }
    }
}