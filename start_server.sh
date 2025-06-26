#!/bin/bash

# Galaxy Trucker Server Launcher
# Script per avviare il server in background

# Configurazione
SERVER_JAR="server_linux_x86.jar"
SERVER_IP="100.107.237.99"
LOG_FILE="server.log"
PID_FILE="server.pid"

# Colori per output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

# Funzioni
print_status() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

check_java() {
    if ! command -v java &> /dev/null; then
        print_error "Java non trovato. Installa Java JDK 23 o superiore."
        exit 1
    fi
    
    JAVA_VERSION=$(java -version 2>&1 | head -n1 | cut -d'"' -f2 | cut -d'.' -f1)
    if [ "$JAVA_VERSION" -lt 17 ]; then
        print_warning "Java version $JAVA_VERSION potrebbe non essere supportata. Raccomandato JDK 23+."
    fi
}

check_jar() {
    if [ ! -f "$SERVER_JAR" ]; then
        print_error "File $SERVER_JAR non trovato nella directory corrente."
        print_error "Scarica il server JAR dalla sezione Releases del repository."
        exit 1
    fi
}

is_server_running() {
    if [ -f "$PID_FILE" ]; then
        PID=$(cat "$PID_FILE")
        if ps -p "$PID" > /dev/null 2>&1; then
            return 0
        else
            rm -f "$PID_FILE"
            return 1
        fi
    fi
    return 1
}

start_server() {
    if is_server_running; then
        print_warning "Il server è già in esecuzione (PID: $(cat $PID_FILE))"
        return 1
    fi
    
    print_status "Avvio del Galaxy Trucker Server..."
    print_status "IP Server: $SERVER_IP"
    print_status "Log file: $LOG_FILE"
    
    # Avvia il server in background
    nohup java -Djava.rmi.server.hostname="$SERVER_IP" \
               -Djava.net.preferIPv4Stack=true \
               -jar "$SERVER_JAR" > "$LOG_FILE" 2>&1 &
    
    # Salva il PID
    echo $! > "$PID_FILE"
    
    # Attendi qualche secondo per verificare l'avvio
    sleep 3
    
    if is_server_running; then
        print_status "Server avviato con successo!"
        print_status "PID: $(cat $PID_FILE)"
        print_status "Per monitorare i log: tail -f $LOG_FILE"
        print_status "Per fermare il server: $0 stop"
    else
        print_error "Errore nell'avvio del server. Controlla il log: $LOG_FILE"
        return 1
    fi
}

stop_server() {
    if ! is_server_running; then
        print_warning "Il server non è in esecuzione."
        return 1
    fi
    
    PID=$(cat "$PID_FILE")
    print_status "Arresto del server (PID: $PID)..."
    
    kill "$PID"
    
    # Attendi che il processo termini
    for i in {1..10}; do
        if ! ps -p "$PID" > /dev/null 2>&1; then
            break
        fi
        sleep 1
    done
    
    # Forza la terminazione se necessario
    if ps -p "$PID" > /dev/null 2>&1; then
        print_warning "Terminazione forzata del server..."
        kill -9 "$PID"
    fi
    
    rm -f "$PID_FILE"
    print_status "Server arrestato con successo."
}

restart_server() {
    print_status "Riavvio del server..."
    stop_server
    sleep 2
    start_server
}

status_server() {
    if is_server_running; then
        PID=$(cat "$PID_FILE")
        print_status "Server in esecuzione (PID: $PID)"
        print_status "Log file: $LOG_FILE"
        
        # Mostra le ultime righe del log
        if [ -f "$LOG_FILE" ]; then
            echo ""
            echo "Ultime righe del log:"
            tail -n 5 "$LOG_FILE"
        fi
    else
        print_warning "Server non in esecuzione."
    fi
}

show_logs() {
    if [ -f "$LOG_FILE" ]; then
        tail -f "$LOG_FILE"
    else
        print_error "File di log $LOG_FILE non trovato."
    fi
}

show_help() {
    echo "Galaxy Trucker Server Manager"
    echo ""
    echo "Utilizzo: $0 [comando]"
    echo ""
    echo "Comandi disponibili:"
    echo "  start     Avvia il server in background"
    echo "  stop      Ferma il server"
    echo "  restart   Riavvia il server"
    echo "  status    Mostra lo stato del server"
    echo "  logs      Mostra i log in tempo reale"
    echo "  help      Mostra questo messaggio"
    echo ""
    echo "Configurazione:"
    echo "  Server JAR: $SERVER_JAR"
    echo "  Server IP:  $SERVER_IP"
    echo "  Log file:   $LOG_FILE"
}

# Script principale
case "$1" in
    start)
        check_java
        check_jar
        start_server
        ;;
    stop)
        stop_server
        ;;
    restart)
        check_java
        check_jar
        restart_server
        ;;
    status)
        status_server
        ;;
    logs)
        show_logs
        ;;
    help|--help|-h)
        show_help
        ;;
    *)
        print_error "Comando non riconosciuto: $1"
        echo ""
        show_help
        exit 1
        ;;
esac