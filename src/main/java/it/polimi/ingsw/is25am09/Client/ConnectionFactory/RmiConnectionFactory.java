package it.polimi.ingsw.is25am09.Client.ConnectionFactory;

import it.polimi.ingsw.is25am09.Client.*;
import it.polimi.ingsw.is25am09.Client.GUI.GameGUI;
import it.polimi.ingsw.is25am09.Client.GUI.ServerUpdateQueue;
import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.ServerUpdateListener;
import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client.VirtualServerRmi;
import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server.VirtualViewRmi;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;
import javafx.application.Platform;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class RmiConnectionFactory implements ConnectionFactory {
    private static final String SERVER_NAME = "GalaxyTruckerRMI";

    // Heartbeat configuration
    private static final long HEARTBEAT_INTERVAL_MS = 15000; // Send heartbeat every 15 seconds

    private final String host;
    private final int port;
    private final Serializer serializer;

    // Connection components
    private VirtualServerRmi rmiServer;
    private ServerUpdateQueue updateQueue; // Only for GUI
    private ServerUpdateListener updateListener; // Only for CLI
    private VirtualViewRmi clientCallback;
    private String currentClientId;

    // Heartbeat system
    private ScheduledExecutorService heartbeatSender;
    private final AtomicBoolean isConnected = new AtomicBoolean(false);

    public RmiConnectionFactory(String host, int port) {
        this.host = host;
        this.port = port;
        this.serializer = new Serializer();
    }

    @Override
    public void createConnection(UI ui) {
        ui.createConnectionWith(this);
    }

    public void createGUIConnection(GameGUI gameGUI) {
        updateQueue = new ServerUpdateQueue(gameGUI);

        new Thread(() -> {
            try {
                // Configure client's own IP for RMI callbacks (NOT server IP!)
                String clientIP = getClientNetworkIP();
                if (clientIP != null && !clientIP.startsWith("127.")) {
                    System.setProperty("java.rmi.server.hostname", clientIP);
                    System.out.println("✅ Set client RMI hostname to: " + clientIP);
                } else if (!host.equals("localhost") && !host.equals("127.0.0.1")) {
                    // For remote connections, we need a valid client IP
                    String localIP = getLocalNetworkIP();
                    if (localIP != null) {
                        System.setProperty("java.rmi.server.hostname", localIP);
                        System.out.println("⚠️  Using local IP for RMI callbacks: " + localIP);
                    } else {
                        System.out.println("❌ Cannot determine client IP for remote RMI connection");
                        throw new Exception("Client IP required for remote RMI connection");
                    }
                }
                
                System.out.println("Attempting RMI connection to " + host + ":" + port);
                Registry registry = LocateRegistry.getRegistry(host, port);
                
                // Test registry connectivity first
                String[] boundNames = registry.list();
                System.out.println("Registry services available: " + String.join(", ", boundNames));
                
                rmiServer = (VirtualServerRmi) registry.lookup(SERVER_NAME);

                clientCallback = new GuiCallback(updateQueue);

                // ⭐ SEMPLIFICATO: usa timestamp per ID unico
                currentClientId = "gui_" + System.currentTimeMillis();
                rmiServer.registerClient(currentClientId, clientCallback);

                isConnected.set(true);
                startHeartbeatSender();

                System.out.println("RMI GUI connection established to " + host);
                System.out.println("Client registered with ID: " + currentClientId);
                gameGUI.setConnectionId(currentClientId);
                Platform.runLater(() -> gameGUI.initialize(this));

            } catch (Exception e) {
                isConnected.set(false);
                e.printStackTrace();
                Platform.runLater(() ->
                        gameGUI.reportError("RMI connection failed: " + e.getMessage()));
            }
        }).start();
    }

    public void createCLIConnection(GameTUI gameTUI) {
        updateListener = new ServerUpdateListener(gameTUI);

        new Thread(() -> {
            try {
                // Configure client's own IP for RMI callbacks (NOT server IP!)
                String clientIP = getClientNetworkIP();
                if (clientIP != null && !clientIP.startsWith("127.")) {
                    System.setProperty("java.rmi.server.hostname", clientIP);
                    System.out.println("✅ Set client RMI hostname to: " + clientIP);
                } else if (!host.equals("localhost") && !host.equals("127.0.0.1")) {
                    // For remote connections, we need a valid client IP
                    String localIP = getLocalNetworkIP();
                    if (localIP != null) {
                        System.setProperty("java.rmi.server.hostname", localIP);
                        System.out.println("⚠️  Using local IP for RMI callbacks: " + localIP);
                    } else {
                        System.out.println("❌ Cannot determine client IP for remote RMI connection");
                        throw new Exception("Client IP required for remote RMI connection");
                    }
                }
                
                System.out.println("Attempting RMI connection to " + host + ":" + port);
                Registry registry = LocateRegistry.getRegistry(host, port);
                
                // Test registry connectivity first
                String[] boundNames = registry.list();
                System.out.println("Registry services available: " + String.join(", ", boundNames));
                
                rmiServer = (VirtualServerRmi) registry.lookup(SERVER_NAME);

                clientCallback = new CliCallback(updateListener);

                // ⭐ SEMPLIFICATO: usa timestamp per ID unico
                currentClientId = "cli_" + System.currentTimeMillis();
                rmiServer.registerClient(currentClientId, clientCallback);

                isConnected.set(true);
                startHeartbeatSender();

                System.out.println("RMI CLI connection established to " + host);
                System.out.println("CLI client registered with ID: " + currentClientId);
                gameTUI.setConnectionId(currentClientId);
                gameTUI.setServer(new ServerWrapper());
                gameTUI.initialize(this);

            } catch (Exception e) {
                isConnected.set(false);
                e.printStackTrace();
                gameTUI.reportError("RMI connection failed: " + e.getMessage());
            }
        }).start();
    }

    private void startHeartbeatSender() {
        heartbeatSender = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "RMI-HeartbeatSender-" + currentClientId);
            t.setDaemon(true);
            return t;
        });

        heartbeatSender.scheduleAtFixedRate(() -> {
            if (!isConnected.get() || rmiServer == null || currentClientId == null) {
                return;
            }

            try {
                rmiServer.heartbeat(currentClientId);
            } catch (RemoteException e) {
                System.err.println("Failed to execute RMI heartbeat: " + e.getMessage());
                isConnected.set(false);
                handleConnectionLoss();
            }
        }, HEARTBEAT_INTERVAL_MS, HEARTBEAT_INTERVAL_MS, TimeUnit.MILLISECONDS);

        System.out.println("RMI Heartbeat sender started for client: " + currentClientId);
    }

    private void handleConnectionLoss() {
        isConnected.set(false);
        System.out.println("RMI connection lost, attempting cleanup");

        if (updateQueue != null) {
            updateQueue.enqueueError("Lost connection to RMI server");
        }
        else if (updateListener != null) {
            updateListener.enqueueError("Lost connection to RMI server");
        }
    }

    @Override
    public ServerUpdateQueue getUpdateQueue() {
        return updateQueue; // null for CLI
    }

    @Override
    public ServerUpdateListener getUpdateListener() {
        return updateListener; // Will be null for GUI
    }

    @Override
    public void closeConnection() {
        isConnected.set(false);

        if (heartbeatSender != null && !heartbeatSender.isShutdown()) {
            heartbeatSender.shutdown();
            try {
                if (!heartbeatSender.awaitTermination(1, TimeUnit.SECONDS)) {
                    heartbeatSender.shutdownNow();
                }
            } catch (InterruptedException e) {
                heartbeatSender.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        if (rmiServer != null && currentClientId != null) {
            try {
                rmiServer.unregisterClient(currentClientId);
            } catch (RemoteException e) {
                System.err.println("Error unregistering RMI client: " + e.getMessage());
            }
        }

        if (updateQueue != null) {
            updateQueue.shutdown();
        }
        else if (updateListener != null) {
            updateListener.shutdown();
        }

        if (clientCallback != null) {
            try {
                UnicastRemoteObject.unexportObject(clientCallback, true);
            } catch (Exception e) {
                System.err.println("Error closing RMI callback: " + e.getMessage());
            }
        }
    }

    @Override
    public VirtualServer createMessageSender() {
        return new ServerWrapper();
    }

    // ⭐ METODI RIMOSSI - Non servono più
    // public void setLobbyMode(boolean lobbyMode) { ... }
    // public void setGameId(String gameId) { ... }

    // ⭐ CALLBACKS SEMPLIFICATE - Solo forwarding dei messaggi
    private class GuiCallback extends UnicastRemoteObject implements VirtualViewRmi {
        private static final long serialVersionUID = 1L;
        private final ServerUpdateQueue queue;

        public GuiCallback(ServerUpdateQueue queue) throws RemoteException {
            super();
            this.queue = queue;
        }

        @Override
        public void showStateUpdate(StateUpdateMessage stateUpdate) throws RemoteException {
            if (!isConnected.get()) return;

            try {
                String json = serializer.serializeStateUpdateMessage(stateUpdate);
                queue.enqueueGameUpdate(json);
            } catch (Exception e) {
                System.err.println("Error processing state update: " + e.getMessage());
            }
        }

        @Override
        public void showGameUpdate(GameUpdateMessage update) throws RemoteException {
            if (!isConnected.get()) return;

            try {
                String json = serializer.serializeGameUpdateMessage(update);
                queue.enqueueGameUpdate(json);
            } catch (Exception e) {
                System.err.println("Error processing game update: " + e.getMessage());
            }
        }

        @Override
        public void reportError(String details) throws RemoteException {
            if (!isConnected.get()) return;
            queue.enqueueError(details);
        }

        @Override
        public void ping() throws RemoteException {
            // Just return normally - this is the ping response
        }
    }

    private class CliCallback extends UnicastRemoteObject implements VirtualViewRmi {
        private static final long serialVersionUID = 1L;
        private final ServerUpdateListener queue;

        public CliCallback(ServerUpdateListener updateListener) throws RemoteException {
            super();
            this.queue = updateListener;
        }

        @Override
        public void showStateUpdate(StateUpdateMessage stateUpdate) throws RemoteException {
            if (!isConnected.get()) return;

            try {
                String json = serializer.serializeStateUpdateMessage(stateUpdate);
                queue.enqueueGameUpdate(json);
            } catch (Exception e) {
                System.err.println("Error processing state update: " + e.getMessage());
            }
        }

        @Override
        public void showGameUpdate(GameUpdateMessage update) throws RemoteException {
            try {
                String json = serializer.serializeGameUpdateMessage(update);
                queue.enqueueGameUpdate(json);
            } catch (Exception e) {
                System.err.println("Error processing game update: " + e.getMessage());
            }
        }

        @Override
        public void reportError(String details) throws RemoteException {
            if (!isConnected.get()) return;

            queue.enqueueError(details);
        }

        @Override
        public void ping() throws RemoteException {
            // Just return normally - this is the ping response
        }
    }

    /**
     * Get client's network IP address for RMI callbacks
     * Prioritizes VPN interfaces (Tailscale, etc.) over local network
     * @return client IP address or null if not found
     */
    private String getClientNetworkIP() {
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
                
                java.util.Enumeration<java.net.InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    java.net.InetAddress address = addresses.nextElement();
                    
                    // Skip loopback, link-local, and IPv6 addresses
                    if (!address.isLoopbackAddress() && 
                        !address.isLinkLocalAddress() && 
                        address instanceof java.net.Inet4Address) {
                        
                        String ip = address.getHostAddress();
                        
                        // Priority 1: Tailscale VPN (100.x.x.x range)
                        if (ip.startsWith("100.") && 
                            (interfaceName.contains("tailscale") || interfaceName.contains("tail") || 
                             networkInterface.getDisplayName().toLowerCase().contains("tailscale"))) {
                            System.out.println("*** CLIENT TAILSCALE VPN INTERFACE FOUND: " + ip + " ***");
                            vpnIP = ip;
                        }
                        // Priority 2: Other VPN ranges
                        else if (isVPNIP(ip) || isVPNInterface(interfaceName)) {
                            System.out.println("*** CLIENT VPN INTERFACE FOUND: " + ip + " ***");
                            if (vpnIP == null) {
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
            
            // Return in priority order: VPN > Local network
            if (vpnIP != null) {
                System.out.println("Using client VPN IP: " + vpnIP);
                return vpnIP;
            } else if (localIP != null) {
                System.out.println("Using client local network IP: " + localIP);
                return localIP;
            }
            
        } catch (Exception e) {
            System.err.println("Error detecting client network IP: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get local network IP as fallback
     */
    private String getLocalNetworkIP() {
        try {
            java.util.Enumeration<java.net.NetworkInterface> interfaces = java.net.NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                java.net.NetworkInterface networkInterface = interfaces.nextElement();
                if (networkInterface.isLoopback() || !networkInterface.isUp()) {
                    continue;
                }
                
                java.util.Enumeration<java.net.InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    java.net.InetAddress address = addresses.nextElement();
                    if (!address.isLoopbackAddress() && 
                        !address.isLinkLocalAddress() && 
                        address instanceof java.net.Inet4Address) {
                        return address.getHostAddress();
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting local network IP: " + e.getMessage());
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

    // ⭐ SERVER WRAPPER - MANTIENE PROTOCOLLO RMI STANDARD
    private class ServerWrapper implements VirtualServer {
        @Override
        public void execute(GameMessage message) throws RemoteException {
            if (!isConnected.get() || rmiServer == null) {
                throw new RemoteException("Not connected to RMI server");
            }

            // ⭐ PROTOCOLLO RMI STANDARD - senza modifiche
            rmiServer.execute(message);
        }
    }
}