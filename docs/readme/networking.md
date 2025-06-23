# Comunicazione di Rete

## Panoramica Architettura di Rete

Il sistema Galaxy Trucker implementa un'architettura di comunicazione **dual-stack** che supporta simultaneamente **Socket TCP** e **RMI (Remote Method Invocation)**. 

L'astrazione è gestita attraverso il **Virtual Proxy Pattern** che rende il protocollo di rete completamente trasparente al layer di business logic. Il server `UnifiedGameServer` coordina entrambi i protocolli attraverso un'unica istanza di `GameManager`, garantendo che tutti i client, indipendentemente dal protocollo utilizzato, partecipino alle stesse partite con la stessa esperienza di gioco.

## Implementazione Socket TCP

### Architettura e Caratteristiche

Il protocollo Socket TCP utilizza **Jackson** come libreria di serializzazione JSON per garantire compatibilità cross-platform e facilità di debugging. Il server ascolta sulla **porta 5002** (configurabile) e gestisce ogni client attraverso un thread dedicato (`SocketClientHandler`) che mantiene una connessione persistente TCP.

La comunicazione avviene attraverso messaggi JSON strutturati che implementano una gerarchia di classi: `GameMessage` come classe base, `StateUpdateMessage` per la sincronizzazione dello stato di gioco, e `GameUpdateMessage` per notifiche ed eventi. Ogni messaggio include un ID univoco UUID, timestamp, identificatori di gioco e giocatore, e un payload di dati specifico per l'azione richiesta.

### Gestione delle Connessioni

Il sistema genera automaticamente ID univoci per ogni connessione Socket con formato `socket_{timestamp}_{counter}`, permettendo il tracking preciso delle sessioni. Ogni connessione inizia nella lobby gestita dal `GameManager` e viene successivamente assegnata a specifiche partite. Il threading model prevede un thread per connessione che gestisce sia la ricezione dei messaggi che l'invio degli aggiornamenti di stato.

Il sistema di heartbeat monitora le connessioni ogni 10 secondi con timeout di 30 secondi, garantendo la rimozione automatica delle connessioni morte e il cleanup delle risorse. La gestione degli errori include retry automatici e riconnessione trasparente per i client disconnessi accidentalmente.

## Implementazione RMI

### Architettura e Servizi

L'implementazione RMI utilizza la **porta 1099** (standard RMI registry) e registra il servizio con nome **"GalaxyTruckerRMI"**. Il server implementa l'interfaccia `VirtualServerRmi` che estende `Remote`, permettendo invocazioni di metodi trasparenti attraverso la rete. Il sistema supporta la registrazione dinamica dei client attraverso callback RMI, eliminando la necessità di polling.

La comunicazione RMI beneficia del marshalling automatico degli oggetti Java e della type safety nativa, riducendo gli errori di serializzazione e semplificando lo sviluppo. Il server mantiene un registry centralizzato per service discovery e gestisce automaticamente la detection degli indirizzi IP, con priorità per le interfacce VPN (supporto nativo per Tailscale).

### Sistema di Monitoraggio

Il sistema RMI implementa un heartbeat avanzato con scheduling dedicato che verifica ogni 10 secondi la connettività dei client registrati. Il meccanismo include ping attivi verso i client callback con timeout di 30 secondi e cleanup automatico delle connessioni non responsive. La gestione delle `RemoteException` garantisce la rimozione tempestiva dei client disconnessi e il mantenimento della consistenza dello stato del server.

## Interfacce di Rete

### Interfacce Core del Virtual Proxy Pattern

L'astrazione di rete è implementata attraverso quattro interfacce principali che definiscono il contratto di comunicazione indipendentemente dal protocollo utilizzato.

#### VirtualView Interface
```java
public interface VirtualView {
    void showStateUpdate(StateUpdateMessage message) throws RemoteException;
    void showGameUpdate(GameUpdateMessage message) throws RemoteException;
    void reportError(String errorDetails) throws RemoteException;
    void ping() throws RemoteException;
}
```

L'interfaccia `VirtualView` definisce il contratto per tutte le comunicazioni server→client. Ogni metodo gestisce un tipo specifico di notifica: `showStateUpdate()` per la sincronizzazione dello stato dell'automa a stati finiti, `showGameUpdate()` per eventi e aggiornamenti del model, `reportError()` per la gestione degli errori, e `ping()` per il monitoraggio della connessione.

#### VirtualServer Interface
```java
public interface VirtualServer {
    void execute(GameMessage message) throws RemoteException;
}
```

L'interfaccia `VirtualServer` fornisce il punto di ingresso unificato per tutte le comunicazioni client→server. Il metodo `execute()` riceve oggetti `GameMessage` che vengono processati dal `CommandFactory` per creare i Command objects appropriati.

#### VirtualServerRmi Interface (RMI Extension)
```java
public interface VirtualServerRmi extends Remote, VirtualServer {
    void registerClient(String playerName, VirtualViewRmi clientCallback) throws RemoteException;
    void unregisterClient(String playerName) throws RemoteException;
    void execute(GameMessage message) throws RemoteException;
    void heartbeat(String clientId) throws RemoteException;
}
```

L'interfaccia `VirtualServerRmi` estende `VirtualServer` aggiungendo le funzionalità specifiche RMI: registrazione e deregistrazione dei client con callback, e gestione esplicita dell'heartbeat per il monitoraggio delle connessioni remote.

#### VirtualViewRmi Interface (RMI Extension)
```java
public interface VirtualViewRmi extends Remote, VirtualView {
    void showStateUpdate(StateUpdateMessage message) throws RemoteException;
    void showGameUpdate(GameUpdateMessage message) throws RemoteException;
    void reportError(String errorDetails) throws RemoteException;
    void ping() throws RemoteException;
}
```

L'interfaccia `VirtualViewRmi` estende `VirtualView` implementando l'interfaccia `Remote` necessaria per le comunicazioni RMI, mantenendo la stessa signature dei metodi per garantire trasparenza del protocollo.

### Struttura dei Messaggi

#### GameMessage (Classe Base)
```java
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GameMessage implements Serializable {
    protected String messageId;                 // ID univoco del messaggio
    protected String action;                    // Nome dell'azione
    protected String playerName;                // Giocatore che esegue l'azione
    protected Map<String, Object> parameters;   // Parametri dell'azione
    private String gameId;
}
```

La classe `GameMessage` rappresenta la struttura base per tutte le comunicazioni di rete. Ogni messaggio include un ID univoco per il tracking, l'azione da eseguire, l'identificativo del giocatore e della partita, e una mappa di parametri tipizzati per i dati specifici dell'azione.

#### StateUpdateMessage (Sincronizzazione Stati)
```java
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StateUpdateMessage extends GameMessage {
    private String gameState;
    private String currentPlayer;
    private String currentCard;
    private String currentCardImage;
    private int internalState;
}
```

La classe `StateUpdateMessage` gestisce la sincronizzazione dello stato dell'automa a stati finiti. Contiene lo stato corrente del gioco, il giocatore di turno, le informazioni sulla carta attiva, e lo stato interno per gestione di sotto-fasi specifiche.

#### GameUpdateMessage (Eventi e Notifiche)
```java
public class GameUpdateMessage extends GameMessage {
    private String messageType;
    private String description;
    private Map<String, Object> modelUpdates;
    private boolean broadcastToAll;
    private String targetPlayer;
}
```

La classe `GameUpdateMessage` gestisce eventi, notifiche e aggiornamenti del model. Include il tipo di messaggio, una descrizione testuale, gli aggiornamenti specifici del model, e flags per determinare se il messaggio deve essere inviato in broadcast o a un giocatore specifico.

## Protocollo di Comunicazione

### Tipologie di Messaggi

Il sistema gestisce tre categorie principali di messaggi: **comandi di gioco** (azioni dei giocatori trasformate in Command objects), **aggiornamenti di stato** (sincronizzazione dell'automa a stati finiti), e **notifiche di eventi** (risultati di azioni, errori, cambio turni). La serializzazione Jackson garantisce compatibilità e facilità di debugging mantenendo type safety attraverso metodi di estrazione tipizzati.

Le comunicazioni seguono pattern sia **broadcast** che **point-to-point**: i broadcast vengono utilizzati per aggiornamenti di stato globale, cambio fasi, e notifiche di sistema, mentre le comunicazioni point-to-point gestiscono dati privati del giocatore, conferme di azioni specifiche, e messaggi di errore personalizzati.

### Flusso di Dati

Il flusso client-server trasforma l'input utente attraverso GUI/TUI in `GameMessage` che vengono trasmessi via protocollo di rete al server. Il `GameManager` instrada i messaggi al `GameController` appropriato che utilizza la `CommandFactory` per creare Command objects eseguibili. L'esecuzione dei comandi modifica lo stato del Model attraverso transizioni sicure dell'automa a stati.

Il flusso server-client propaga automaticamente ogni cambiamento del Model attraverso l'`ObserverManager` che notifica tutte le `VirtualView` connesse. Gli aggiornamenti vengono serializzati e trasmessi attraverso il protocollo di rete appropriato, garantendo sincronizzazione in tempo reale di tutti i client connessi alla stessa partita.

## Testing con Tailscale

### Configurazione dell'Ambiente di Test

Per validare la robustezza dell'architettura di rete in scenari reali distribuiti, il sistema è stato testato utilizzando **Tailscale** come VPN mesh. Questa configurazione ha permesso di simulare un ambiente di rete reale con client geograficamente distribuiti mantenendo la semplicità di configurazione di una rete privata.

L'ambiente di test consisteva in un **server dedicato remoto** che eseguiva il jar del server Galaxy Trucker, e **multiple istanze client** distribuite su dispositivi differenti (laptop, desktop) tutti connessi alla stessa **Tailnet**. Ogni dispositivo aveva un indirizzo IP privato Tailscale stabile, eliminando le complessità di NAT traversal e port forwarding tipiche dei test di rete distribuiti.

### Architettura del Test

Il server remoto eseguiva `UnifiedGameServer` configurato per ascoltare su entrambi i protocolli (Socket porta 5002, RMI porta 1099) con binding su tutte le interfacce di rete. L'auto-detection degli IP del server prioritizzava automaticamente gli indirizzi Tailscale, garantendo che i client si connettessero attraverso la VPN mesh piuttosto che attraverso indirizzi IP pubblici o locali.

I client utilizzavano jar separati con configurazioni differenti per testare sia il protocollo Socket che RMI. Alcuni client utilizzavano GUI JavaFX per simulare utenti desktop, mentre altri utilizzavano TUI per testare scenari di utilizzo su server remoti o dispositivi con risorse limitate. La configurazione permetteva di testare partite con fino a 4 giocatori distribuiti geograficamente.

### Risultati e Validazione

I test con Tailscale hanno validato la robustezza dell'architettura di rete in scenari reali: la latenza VPN (20-50ms) non ha impattato significativamente l'esperienza di gioco grazie all'architettura asincrona e al sistema di buffering degli aggiornamenti. Il sistema di heartbeat si è dimostrato efficace nell'identificare disconnessioni temporanee dovute a instabilità di rete, permettendo riconnessioni automatiche senza perdita di stato.

La capacità del server di gestire simultaneamente connessioni Socket e RMI da client Tailscale ha confermato l'efficacia del Virtual Proxy Pattern. I client potevano switchare tra protocolli durante il testing senza impatti sulle partite in corso, dimostrando la trasparenza dell'astrazione di rete. Il sistema ha gestito correttamente scenari complessi come client che perdevano connettività temporanea o cambiavano indirizzo IP Tailscale durante le partite.

## Resilienza e Performance

### Gestione delle Disconnessioni

Il sistema implementa una strategia di resilienza a tre livelli: **detection** attraverso heartbeat periodici e timeout configurabili, **notification** per informare altri giocatori della disconnessione, e **recovery** con possibilità di riconnessione e ripristino dello stato. I giocatori disconnessi rimangono nel gioco per un timeout configurabile, permettendo riconnessioni senza perdita di progressi.

La gestione delle partite multi-giocatore include logiche di pausa automatica quando il numero di giocatori connessi scende sotto la soglia minima, e ripresa automatica quando si riconnettono sufficienti giocatori. Il sistema mantiene lo stato completo della partita durante le disconnessioni, garantendo continuità dell'esperienza di gioco.

### Ottimizzazioni delle Performance

L'architettura implementa diverse ottimizzazioni per le performance: **connection pooling** con riutilizzo delle connessioni e ID univoci per tracking, **message batching** per ridurre il traffico di rete durante aggiornamenti frequenti, e **delta updates** che trasmettono solo i cambiamenti di stato piuttosto che l'intero stato del gioco.

Il sistema di **priority queuing** garantisce che messaggi critici (comandi di gioco) abbiano precedenza su aggiornamenti informativi, mentre il **thread pool bounded** previene resource exhaustion durante picchi di connessioni. La serializzazione JSON include compression opzionale per messaggi di grandi dimensioni e caching intelligente per ridurre l'overhead di parsing.

---

*Comunicazione di Rete - Galaxy Trucker IS25-AM09*