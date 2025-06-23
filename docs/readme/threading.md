# Gestione Thread e Concorrenza

## Architettura Multi-Thread

Il sistema Galaxy Trucker implementa un'architettura multi-thread sofisticata progettata per gestire connessioni simultanee, partite multiple e aggiornamenti in tempo reale. La strategia di threading è ottimizzata per bilanciare performance, semplicità di implementazione e robustezza nella gestione degli errori.

## Conteggio Thread Totali

### Formula di Calcolo
```
Thread Totali = 1 (Main) + N (Socket Clients) + 5 (RMI System) + 
                M (Game Controllers) + 2N (Heartbeat Monitors) + P (Observer Pools)
```

**Dove:**
- **N** = Numero di client connessi via Socket TCP
- **M** = Numero di partite attive simultanee  
- **P** = Thread pool per notifiche Observer (tipicamente 2-4 thread)

### Esempio Pratico di Deployment
Per un server con 8 client Socket, 2 client RMI e 3 partite attive:
- **Main Thread**: 1
- **Socket Clients**: 8 
- **RMI System**: 5 (Registry + Cleanup + JVM auto-threads)
- **Game Controllers**: 3
- **Heartbeat Monitors**: 20 (2 per client)
- **Observer Pools**: 6 (2 per partita)

**Totale**: **43 thread attivi**

## Strategia Command Stack

### Design Pattern Innovativo

Il cuore dell'innovazione threading del sistema risiede nell'implementazione del **Command Stack Pattern** che elimina drasticamente la necessità di blocchi synchronized complessi. Questa scelta progettuale trasforma la gestione concorrente da un problema di sincronizzazione multi-thread a un modello producer-consumer elegante e performante.

### Vantaggi del Command Stack

**Eliminazione della Sincronizzazione Complessa**: Invece di proteggere ogni modifica dello stato di gioco con synchronized blocks annidati, il sistema utilizza una singola coda thread-safe dove i comandi vengono inseriti da thread multipli ma eseguiti sequenzialmente da un thread dedicato per partita. Questo approccio elimina completamente il rischio di deadlock e race condition nella logica di gioco.

**Atomicità Naturale**: Ogni comando rappresenta un'operazione atomica che modifica lo stato del gioco in modo consistente. La natura sequenziale dell'esecuzione garantisce che le transizioni di stato siano sempre valide e che non ci siano stati intermedi inconsistenti visibili ad altri componenti del sistema.

**Semplicità di Testing e Debugging**: Ogni comando è un oggetto indipendente e testabile separatamente. Il flusso di esecuzione lineare semplifica enormemente il debugging e il tracing delle modifiche di stato, rendendo il sistema più manutenibile e affidabile.

### Implementazione della Coda Comandi

Il sistema implementa 53 comandi specifici che gestiscono tutte le azioni possibili nel gioco. La `CommandHistory` utilizza una `LinkedList<Command>` protetta da sincronizzazione minima: solo l'inserimento nella coda richiede synchronization, mentre l'esecuzione avviene in un thread dedicato che elimina completamente la contesa per le risorse di gioco.

## Pattern Threading per Componente

### UnifiedGameServer - Coordinatore Centrale

Il server principale gestisce l'inizializzazione e coordinamento di tutti i sottosistemi attraverso un **Main Thread** che avvia i server Socket e RMI, configura il GameManager singleton, e gestisce il graceful shutdown. Questo approccio centralizzato semplifica la gestione del lifecycle del server e garantisce un teardown pulito delle risorse.

### Socket Server - Thread-per-Connection

L'implementazione Socket utilizza il pattern **thread-per-connection** dove ogni client TCP riceve un thread dedicato (`SocketClientHandler`) che gestisce il loop di I/O bloccante. Questo approccio, pur non essendo il più scalabile, offre isolamento completo degli errori, semplicità di implementazione, e cleanup automatico delle risorse su disconnessione.

Ogni thread Socket gestisce la deserializzazione JSON dei messaggi in arrivo e il routing verso il GameController appropriato. La serializzazione utilizza Jackson per garantire performance e compatibilità cross-platform, mentre il thread dedicato assicura che la latenza di rete di un client non influenzi gli altri.

### RMI System - Hybrid Threading

Il sistema RMI combina thread gestiti automaticamente dalla JVM con thread personalizzati per funzionalità specifiche. Il **Registry Thread** gestisce il servizio RMI sulla porta 1099, mentre un **Cleanup Executor** dedicato monitora le connessioni client ogni 10 secondi con timeout di 30 secondi.

La JVM crea automaticamente 3-5 thread aggiuntivi per gestire le comunicazioni RMI (TCP Accept, Connection handlers, Distributed GC), rendendo RMI più efficiente in termini di thread rispetto ai Socket per scenario ad alta concorrenza.

### Game Controllers - Isolamento per Partita

Ogni partita attiva ha un **GameController** dedicato con il proprio thread di esecuzione comandi. Questo isolamento garantisce che le performance di una partita non influenzino le altre, e permette gestione indipendente degli stati di gioco, dei giocatori, e delle transizioni dell'automa a stati finiti.

Il thread del GameController rimane dormiente quando non ci sono comandi da processare, svegliandosi automaticamente tramite notifiche della coda. Questo approccio event-driven minimizza l'utilizzo di CPU mantenendo responsiveness ottimale.

## Sincronizzazione e Thread Safety

### GameManager Singleton Thread-Safe

Il GameManager implementa thread safety attraverso `ConcurrentHashMap` per tutte le collezioni condivise (lobby connections, active games, game metadata). Il pattern double-checked locking garantisce inizializzazione thread-safe del singleton senza performance penalty dopo la prima creazione.

L'accesso alle collezioni è progettato per essere read-heavy con scritture relativamente rare, rendendo l'uso di ConcurrentHashMap ottimale per le performance. Le operazioni di modifica utilizzano synchronization aggiuntiva solo quando necessario per operazioni atomiche complesse.

### Observer Pattern Thread-Safe

L'`ObserverManager` implementa notifiche thread-safe utilizzando liste non-blocking e thread pool dedicati per le comunicazioni. Ogni partita ha il proprio pool di notifiche (tipicamente 2 thread) che gestiscono l'invio parallelo degli aggiornamenti a tutti i client connessi.

Il sistema gestisce automaticamente l'isolamento degli errori: se un client non risponde o genera eccezioni, viene rimosso dalla lista degli observer senza influenzare le notifiche agli altri client. Questo approccio fault-tolerant garantisce che problemi di rete di singoli client non impattino l'esperienza degli altri giocatori.

### Heartbeat Monitoring

Il sistema implementa un monitoring delle connessioni a due livelli: **client-side heartbeat** dove ogni client invia periodicamente segnali di vita, e **server-side timeout detection** con thread dedicati che verificano l'ultima attività di ogni connessione.

Per Socket TCP, ogni `SocketClientHandler` ha un thread di monitoring che verifica la connessione ogni 15 secondi con timeout di 45 secondi. Per RMI, un `ScheduledExecutorService` centralizzato gestisce il ping di tutti i client callback con la stessa frequenza, utilizzando le capacità remote call native di RMI.

## Graceful Shutdown

Il sistema implementa shutdown coordinato con terminazione ordinata di tutti i thread. Il processo include: stop dell'accettazione di nuove connessioni, completamento dei comandi in coda, notifica ai client connessi, e cleanup finale delle risorse.

Il shutdown utilizza timeout configurabili per garantire che thread che non rispondono non blocchino indefinitamente il processo di terminazione, bilanciando robustezza e tempi di shutdown accettabili.

---

*Gestione Thread e Concorrenza - Galaxy Trucker IS25-AM09*