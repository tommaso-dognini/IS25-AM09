# Sistema di Persistenza di Galaxy Trucker

Questa documentazione descrive il sistema di persistenza implementato nel gioco Galaxy Trucker, spiegando come funziona, cosa viene salvato e cosa non viene salvato.

## Panoramica

Il sistema di persistenza è progettato per salvare lo stato completo del gioco in vari momenti critici, in particolare durante i cambi di stato. Questo permette di recuperare il gioco in caso di crash o errori imprevisti.

Il sistema è composto da tre componenti principali:

1. **GamePersistenceManager**: Gestisce la serializzazione e deserializzazione del gioco
2. **GameStateTransitionHandler**: Si occupa di salvare il gioco durante le transizioni di stato
3. **Metodi di persistenza in Game**: Forniscono un'interfaccia semplice per salvare e caricare il gioco

## Componenti del Sistema

### GamePersistenceManager

Questa classe è responsabile della serializzazione di tutto lo stato del gioco in JSON e della sua deserializzazione quando necessario.

**Caratteristiche principali**:
- Utilizza GSON per la serializzazione/deserializzazione
- Gestisce le referenze circolari tramite un sistema di ID oggetto
- Include type adapter personalizzati per tutte le classi del gioco
- Salva ogni oggetto con il suo tipo esatto per una corretta ricostruzione

### GameStateTransitionHandler

Classe semplificata che si occupa di:
- Eseguire salvataggi automatici periodici
- Gestire la pulizia dei vecchi file di salvataggio

### Metodi di persistenza in Game

La classe `Game` include diversi metodi per interagire con il sistema di persistenza:
- `saveGameState()`: Salva lo stato del gioco
- `loadGameState()`: Carica uno stato salvato
- `recoverFromError()`: Tenta di recuperare da un errore caricando l'ultimo salvataggio
- `performAutomaticActions()`: Esegue azioni automatiche come l'autosalvataggio

## Cosa viene salvato

Il sistema salva **tutti** gli attributi non-static e non-final di tutte le classi del gioco, inclusi:

1. **Stato del gioco**:
   - Stato corrente (WaitingState, AssemblingState, ecc.)
   - Stato interno e contatori
   - Carta corrente e relativi attributi

2. **Giocatori**:
   - Lista dei giocatori attivi e tutti i giocatori
   - Attributi di ogni giocatore (nome, crediti cosmici, ecc.)

3. **Plance di gioco**:
   - FlightBoard con tutti i razzi e la loro posizione
   - AssemblingBoard con componenti flippate e non
   - Tutte le ShipBoard dei giocatori

4. **Componenti delle navi**:
   - Tutti i componenti di ogni nave
   - Lo stato di ogni componente (ruotato, flippato, saldato)
   - Attributi speciali (batterie, risorse, abitanti, ecc.)

5. **Carte e mazzi**:
   - Mazzo principale
   - Mazzi visibili
   - Tutti gli effetti delle carte

6. **Risorse**:
   - Mappe delle risorse disponibili e totali
   - Risorse possedute dai giocatori

7. **Altri oggetti**:
   - Dadi
   - Clessidra
   - Elementi fisici del gioco

## Cosa NON viene salvato

Il sistema non salva:

1. **Attributi static**: Costanti di classe e altri attributi statici
2. **Attributi final**: Campi immutabili (sebbene il valore iniziale venga mantenuto)
3. **Thread in esecuzione**: Ad esempio, il thread della clessidra non viene salvato, ma verrà ricreato quando necessario
4. **Riferimenti esterni**: Collegamenti a sistemi esterni come database o connessioni di rete

## Come funziona il salvataggio

Il processo di salvataggio funziona così:

1. Il gioco chiama `performAutomaticActions()` quando appropriato, in particolare:
   - Durante i cambi di stato (nel metodo `setState()`)
   - Dopo azioni critiche dei giocatori

2. Se è tempo di autosalvataggio (in base al contatore `actionCounter`), viene chiamato `stateTransitionHandler.performAutoSave()`

3. `GamePersistenceManager` serializza l'intero oggetto gioco:
   - Crea un `GameStateWrapper` che incapsula il gioco e i metadati (nome stato, timestamp)
   - Serializza ricorsivamente tutti gli oggetti
   - Traccia le referenze circolari con `objectIdMap`
   - Scrive il JSON nel file nella directory dei salvataggi

## Come funziona il caricamento

Il caricamento di uno stato salvato avviene così:

1. `GamePersistenceManager.loadGameState()` legge il file JSON
2. Deserializza il `GameStateWrapper` e il suo contenuto
3. Traccia gli oggetti già deserializzati con `restoredObjects` per gestire referenze circolari
4. Copia tutti i campi dall'oggetto caricato all'istanza corrente del gioco
5. Notifica gli observer del cambio di stato

## Gestione dello Storage

Il sistema include gestione dei file di salvataggio:

1. `PersistenceUtils.manageSaveFiles()` limita il numero di file di autosalvataggio
2. I file più vecchi vengono eliminati quando viene superato il limite
3. I salvataggi sono organizzati in modo che i più importanti vengano conservati

## Naming dei file di salvataggio

I file vengono salvati con un nome che include:
- Prefisso "gamestate_"
- Nome descrittivo dello stato
- Timestamp in formato "yyyyMMdd_HHmmss"
- Estensione ".json"

Esempio: `gamestate_auto_TurnState_player_Alice_20240408_123000.json`

## Best Practices e Raccomandazioni

1. **Frequenza di salvataggio**: Il sistema è configurato per salvare ogni 10 azioni (`autosaveFrequency = 10`). Questo può essere regolato in base alle necessità.

2. **Gestione degli errori**: Il sistema è progettato per essere robusto, ma è consigliabile testare il recupero dagli errori in vari scenari.

3. **Dimensione dei file**: I file di salvataggio potrebbero diventare grandi con molti giocatori. Monitorare lo spazio su disco durante sessioni lunghe.

4. **Gestione dei campi `final`**: Se hai campi `final` critici che devono essere ripristinati, considera di rimuovere il modificatore `final` o implementa una logica speciale nel metodo `copyFields`.

5. **Testing**: Prima di rilasciare il gioco, testa il sistema di persistenza in vari punti del gioco per assicurarti che il recupero funzioni correttamente.

## Esempio di utilizzo

```java
// Per salvare manualmente lo stato del gioco
game.saveGameState("dopo_turno_giocatore_1");

// Per caricare uno stato specifico
game.loadGameState("percorso/al/file/di/salvataggio.json");

// Per recuperare dall'ultimo salvataggio
game.recoverFromError();

// Per elencare tutti i salvataggi disponibili
String[] saveFiles = game.listSaveFiles();
```

Il sistema è progettato per funzionare automaticamente nella maggior parte dei casi, quindi raramente avrai bisogno di chiamare queste funzioni direttamente.