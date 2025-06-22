#!/bin/bash

# Galaxy Trucker RMI Server Startup Script
# Configures hostname for remote RMI connections

echo "=== Galaxy Trucker RMI Server Startup ==="

# Check if PUBLIC_IP is provided as argument
if [ -n "$1" ]; then
    PUBLIC_IP="$1"
    echo "Using provided public IP: $PUBLIC_IP"
else
    # Try to auto-detect public IP
    echo "Attempting to detect public IP..."
    
    # Try multiple methods to get public IP
    PUBLIC_IP=$(curl -s ifconfig.me 2>/dev/null || curl -s ipinfo.io/ip 2>/dev/null || curl -s ipecho.net/plain 2>/dev/null)
    
    if [ -n "$PUBLIC_IP" ]; then
        echo "Auto-detected public IP: $PUBLIC_IP"
    else
        # Fallback to local IP
        PUBLIC_IP=$(hostname -I | awk '{print $1}' 2>/dev/null || echo "127.0.0.1")
        echo "Fallback to local IP: $PUBLIC_IP"
        echo "WARNING: This may not work for remote clients!"
    fi
fi

# Compile the project if needed
if [ ! -f "target/server.jar" ]; then
    echo "Compiling project..."
    mvn clean package -q
fi

echo "Starting RMI server with hostname: $PUBLIC_IP"
echo "RMI will be available on port 1099"
echo "Socket will be available on port 5002"
echo ""

# Start the server with RMI configuration
java -Djava.rmi.server.hostname="$PUBLIC_IP" \
     -Djava.rmi.server.useCodebaseOnly=false \
     -Djava.rmi.server.useLocalHostname=false \
     -jar target/server.jar

echo "Server shutdown complete."