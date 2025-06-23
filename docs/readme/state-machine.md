# Automa a Stati del Gioco

## Diagramma degli Stati

```
                         [WAITING]
                             |
                      2+ players join
                             ↓
                       [ASSEMBLING]
                             |
                    all players ready
                             ↓
                     [SHIP_CHECKING]
                             |
                    validation complete
                             ↓
                 [INHABITANTS_PLACING]
                             |
              all inhabitants placed
                             ↓
                   ┌─────[DRAWING]─────┐
                   │         |         │
         card requires    card drawn   deck empty
         activation         ↓             ↓
                   │     [TURN]      [REWARD]
                   ↓        |           |
              [ACTIVATE]    |     final scoring
                   |        |           ↓
            activation   turn actions  [GAME END]
            complete       ↓
                   |   [CHECK_TURN]
                   |        |
                   └────────┼─────────┐
                           ↓         |
                   ┌──continue?──┐   |
            game level 2 │        │ game level 1
                    ↓    │        │    ↓
                [LEAVE]  │        │    │
                   |     │        │    │
             leave/continue       │    │
                   │     │        │    │
                   └─────┴────────┴────┘
                           |
                      ┌────┴────┐
               players remain? deck empty?
                      │         │
                      ↓         ↓
                 [DRAWING]  [REWARD]
```

## Panoramica del State Pattern

Il sistema Galaxy Trucker implementa il **State Pattern** attraverso un automa a stati finiti che gestisce le fasi del gioco con precisione e robustezza. L'architettura utilizza **10 stati concreti** che rappresentano ogni fase del gameplay, dalle operazioni di lobby fino al calcolo dei punteggi finali.

L'automa garantisce che le transizioni tra stati rispettino sempre le regole del gioco e che ogni azione sia valida nel contesto corrente. Ogni stato implementa l'interfaccia `State` che definisce tutti i metodi possibili, permettendo operazioni solo quando appropriate e generando eccezioni per azioni non consentite.

## Stati del Gioco

### 1. WaitingState - Lobby e Preparazione
**Funzione**: Gestisce la fase di attesa iniziale dove i giocatori si uniscono alla partita prima dell'inizio del gioco.

**Caratteristiche**: Permette l'aggiunta di giocatori (massimo 4), l'avvio manuale della partita, e la transizione automatica quando viene raggiunto il numero minimo di partecipanti (2 giocatori). Tutte le altre azioni di gioco sono bloccate per mantenere l'integrità dello stato di lobby.

**Transizione**: Avanza automaticamente verso `AssemblingState` quando sufficienti giocatori hanno confermato la partecipazione.

### 2. AssemblingState - Costruzione Astronavi
**Funzione**: Rappresenta la fase centrale di assemblaggio dove i giocatori costruiscono le loro astronavi selezionando e posizionando componenti dalla board comune.

**Caratteristiche**: Gestisce picking di componenti dall'`AssemblingBoard`, posizionamento sulla `ShipBoard` personale, rotazione dei componenti per ottimizzare l'incastro, e gestione della clessidra per il timing. I giocatori possono completare individualmente o essere soggetti a timeout automatico.

**Transizione**: Procede verso `ShipCheckingState` quando tutti i giocatori hanno terminato l'assemblaggio o quando scade il tempo limite.

### 3. ShipCheckingState - Validazione Strutturale
**Funzione**: Esegue la validazione automatica delle astronavi costruite per verificare la conformità alle regole strutturali del gioco.

**Caratteristiche**: Controllo dell'integrità strutturale (componenti connessi correttamente), presenza di componenti obbligatori (cabine, motori), rispetto delle regole di posizionamento, e rimozione di componenti non validi. Durante questa fase, i giocatori non possono modificare attivamente le loro navi.

**Transizione**: Avanza verso `InhabitantsPlacingState` quando tutte le navi sono state validate e i giocatori hanno confermato i risultati.

### 4. InhabitantsPlacingState - Equipaggio
**Funzione**: Permette ai giocatori di posizionare membri dell'equipaggio e alieni nelle cabine delle loro astronavi.

**Caratteristiche**: Posizionamento strategico di abitanti nelle cabine disponibili, rimozione e riposizionamento per ottimizzazione, validazione delle regole di posizionamento (abitanti devono essere in cabine), e gestione delle capacità speciali degli alieni.

**Transizione**: Si dirige verso `DrawingState` per iniziare la fase di volo, oppure verso `LeaveState` se il livello di gioco è impostato per test preliminari.

### 5. DrawingState - Gestione Carte Avventura
**Funzione**: Gestisce la pesca e l'inizializzazione delle carte avventura che determinano le sfide che i giocatori dovranno affrontare.

**Caratteristiche**: Solo il giocatore di turno può pescare carte, esame del mazzo per strategia, determinazione automatica del percorso di stato basato sul tipo di carta pescata, e gestione dell'ordine di turno tra i giocatori.

**Transizione**: Instrada verso `ActivateState` se la carta richiede attivazioni di motori/cannoni, verso `TurnState` per la risoluzione normale, o verso `RewardState` se il mazzo è esaurito.

### 6. ActivateState - Poteri Speciali
**Funzione**: Gestisce le fasi di attivazione dei poteri speciali dei componenti delle astronavi, principalmente motori e sistemi d'arma.

**Caratteristiche**: Decisioni di attivazione/rifiuto dei poteri motore per movimento extra, gestione dell'energia per poteri fuoco e sistemi difensivi, risoluzione delle scelte di tutti i giocatori prima di procedere, e bilanciamento risorse vs benefici tattici.

**Transizione**: Procede automaticamente verso `TurnState` quando tutti i giocatori hanno completato le loro decisioni di attivazione.

### 7. TurnState - Risoluzione Effetti
**Funzione**: Esegue gli effetti principali della carta avventura corrente, gestendo tutte le interazioni complesse del gameplay.

**Caratteristiche**: Lancio dadi per meteore e combattimenti, gestione scudi e sistemi difensivi, movimento lungo la board di volo, gestione risorse e componenti danneggiati, scelte strategiche su pianeti e ricompense. Questo stato implementa la maggior parte della logica di gioco complessa.

**Transizione**: Avanza verso `CheckTurnState` quando tutti gli effetti della carta sono stati risolti e le azioni dei giocatori completate.

### 8. CheckTurnState - Controllo Turno
**Funzione**: Valuta i risultati del turno, gestisce l'eliminazione dei giocatori sconfitti, e determina la direzione del flusso di gioco.

**Caratteristiche**: Controllo automatico delle condizioni di sconfitta (navi distrutte, risorse insufficienti), aggiornamento posizioni sulla board di volo, determinazione delle condizioni di vittoria o proseguimento, e routing intelligente verso il prossimo stato appropriato.

**Transizione**: Instrada verso `DrawingState` per continuare il gioco, verso `LeaveState` per decisioni di abbandono (livello 2), o verso `RewardState` se la partita è terminata.

### 9. LeaveState - Decisioni di Proseguimento
**Funzione**: Permette ai giocatori di decidere se continuare con la fase successiva del gioco o abbandonare (utilizzato solo nel livello di gioco 2).

**Caratteristiche**: Votazioni individuali per proseguire o abbandonare, gestione delle conseguenze delle decisioni (perdita ricompense per abbandono), transizioni condizionali basate sulle scelte collettive, e bilanciamento tra rischio e ricompensa per le fasi avanzate.

**Transizione**: Dirige verso `DrawingState` se i giocatori decidono di continuare, oppure verso `RewardState` per calcoli finali se abbandonano o non rimangono giocatori.

### 10. RewardState - Finale e Punteggi
**Funzione**: Gestisce la conclusione del gioco con calcolo dei punteggi finali, votazioni per la migliore astronave, e determinazione del vincitore.

**Caratteristiche**: Calcolo punteggi basato su posizione finale, valore componenti, risorse accumulate, e penalità subite. Sistema di votazione per l'astronave più bella con bonus di 3 punti. Determinazione del vincitore finale e cleanup delle risorse di gioco.

**Transizione**: Questo è lo stato terminale del gioco - non ha transizioni uscenti in quanto rappresenta la conclusione definitiva della partita.

## Gestione delle Transizioni

### Flusso di Gioco Strutturato

L'automa segue un flusso ben definito che rispecchia l'esperienza di gioco reale. La **fase di setup** (stati 1-4) è lineare e sequenziale, garantendo che ogni giocatore completi ogni fase prima di procedere. La **fase di volo** (stati 5-8) implementa un loop dinamico che si adatta al contenuto delle carte e alle decisioni dei giocatori. La **fase finale** (stati 9-10) gestisce la conclusione con possibilità di abbandono strategico.

### Transizioni Condizionali

Il sistema implementa transizioni intelligenti basate su multiple condizioni: il **livello di gioco** (1 vs 2) determina se includere lo stato `LeaveState`, il **tipo di carta** pescata influenza il percorso da `DrawingState`, lo **stato dei giocatori** (attivi vs eliminati) controlla i loop di gioco, e le **condizioni di vittoria** determinano quando terminare la partita.

### Thread Safety delle Transizioni

Ogni transizione è gestita attraverso il pattern delegation nel `Game` context, garantendo che solo un thread alla volta possa modificare lo stato. Le notifiche agli observer avvengono atomicamente dopo ogni cambio di stato, e tutte le validazioni pre-transizione sono thread-safe utilizzando synchronization appropriata.

## Interfaccia State Completa

L'interfaccia `State` definisce il contratto completo per tutti gli stati del gioco, implementando il principio che ogni stato deve gestire tutti i possibili metodi di azione. La maggior parte dei metodi lancerà `Exception` per azioni non permesse nel contesto corrente, garantendo type safety e prevenendo stati inconsistenti.

```java
public interface State {
    // Gestione Partita
    void quitGame(Player player) throws Exception;
    void leaveGame(Player player) throws Exception;
    void continueGame(Player player) throws Exception;
    void addPlayer(String name) throws Exception;
    void startGame() throws Exception;

    // Gestione Componenti - Picking e Placement
    void setBookedComponent(Player player) throws Exception;
    void pickComponent(Player player) throws Exception;
    void pickComponent(Player player, int gridX, int gridY) throws Exception;
    void pickComponentFromShipBoard(Player player, int x, int y) throws Exception;
    void pickComponentFromBookedComponents(Player player, int index) throws Exception;
    void placeComponent(Player player, int x, int y) throws Exception;
    void throwComponent(Player player) throws Exception;
    void throwComponent(Player player, int gridX, int gridY) throws Exception;

    // Gestione Componenti - Rotazione
    void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) throws Exception;
    void rotateComponent(Player player, int x, int y, boolean clockwise) throws Exception;
    void rotateComponent(Player player, boolean clockwise) throws Exception;
    void rotateComponent(Player player, int nTimes, boolean clockwise) throws Exception;

    // Fasi di Gioco
    void checkCardPile(Player player, int index) throws Exception;
    void moveHourglass(Player player) throws Exception;
    void finishAssembling(Player player, int position) throws Exception;
    void finishAssembling() throws Exception;
    void startChecking() throws Exception;
    void removeComponent(Player player, int x, int y) throws Exception;
    void endChecking() throws Exception;

    // Gestione Abitanti
    void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception;
    void finishPlacingInhabitants(Player player) throws Exception;
    void removeAnInhabitant(Player player, int x, int y) throws Exception;

    // Gestione Carte e Poteri
    void getFirstCard(Player player) throws Exception;
    void acceptEnginePower(int x, int y, Player player) throws Exception;
    void declineEnginePower(int x, int y, Player player) throws Exception;
    void declineFirePower(int x, int y, Player player) throws Exception;
    void acceptFirePower(int x, int y, Player player) throws Exception;
    void acceptPaymentAndReward(Player player) throws Exception;
    void decline(Player player) throws Exception;
    void accept(Player player) throws Exception;
    void stopEffect(Player player) throws Exception;

    // Gestione Risorse
    void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception;
    void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception;
    void choosePlanet(Player player, int planetIndex) throws Exception;
    void removeBatteryFromComponent(int x, int y, Player player) throws Exception;
    void removeRare(int x, int y, int quantity, Player player) throws Exception;
    void removeBattery(int x, int y, Player player) throws Exception;
    void removeAstro(int x, int y, Player player) throws Exception;

    // Combat e Difesa
    void rollShotDice(Player player, Dice dice) throws Exception;
    void declineShield(Player player) throws Exception;
    void activateShield(Player player, int x, int y) throws Exception;
    void rollMeteorDice(Player player, Dice dice) throws Exception;
    void activateDoubleCannon(Player player, int x, int y) throws Exception;
    void declineDoubleCannon(Player player) throws Exception;

    // Ricompense e Fine Gioco
    void acceptReward(Player player) throws Exception;
    void declineReward(Player player) throws Exception;
    void applyEffect(Player player) throws Exception;
    void checkTurn() throws Exception;
    void chooseBestShip(Player player, Player playerWithBestShip) throws Exception;
}
```

L'interfaccia comprende **72 metodi** organizzati in categorie logiche che coprono tutti gli aspetti del gameplay: gestione partita, manipolazione componenti, fasi di gioco, abitanti, carte e poteri, risorse, combattimento, e sistema di ricompense. Questa ampiezza garantisce che ogni stato possa rispondere appropriatamente a qualsiasi azione del giocatore, mantenendo l'integrità del flusso di gioco attraverso l'uso di eccezioni per azioni non valide nel contesto corrente.

---

*Automa a Stati del Gioco - Galaxy Trucker IS25-AM09*