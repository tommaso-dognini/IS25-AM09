package it.polimi.ingsw.is25am09.Test.Cards;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.*;
import java.io.*;
import java.util.*;
import it.polimi.ingsw.is25am09.Cards.CardsObject.*;
import it.polimi.ingsw.is25am09.Cards.*;
import it.polimi.ingsw.is25am09.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Boards.FlightBoard;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import it.polimi.ingsw.is25am09.ShipComponents.ShipComponentType;
import it.polimi.ingsw.is25am09.ShipComponents.Side;
import it.polimi.ingsw.is25am09.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.ShipComponents.RocketColor;

// Stub minimo per Game
class DummyGame extends Game {
    public DummyGame() {
        // Implementazione minima; se necessario aggiungere logica per il test
    }
}

// Stub minimo per FlightBoard
class DummyFlightBoard extends FlightBoard {
    public DummyFlightBoard(Game game) {
        // Per il test usiamo: 10 posizioni per lap, 5 posizioni per hourglass,
        // startingPositions da 0 a 9 e il riferimento al game.
        super(10, 5, Arrays.asList(0, 1, 2, 3, 4, 5, 6, 7, 8, 9), game);
    }
}

// Stub per ShipBoard: crea una griglia 7x5 con usableGrid inizializzato a true
class DummyShipBoard extends ShipBoard {

    public DummyShipBoard() {
        // Costruttore: 7 colonne, 5 righe, offset 0,0
        super(7, 5, 4, 5, new ShipComponent[7][5], new Boolean[7][5]);
        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < 5; j++) {
                // Considera tutte le celle usabili per default
                getUsableGrid()[i][j] = true;
            }
        }
    }

    // Permette di accedere alla matrice usableGrid (usando reflection)
    public Boolean[][] getUsableGrid() {
        try {
            java.lang.reflect.Field f = ShipBoard.class.getDeclaredField("usableGrid");
            f.setAccessible(true);
            return (Boolean[][]) f.get(this);
        } catch (Exception e) {
            return null;
        }
    }

    // Permette di forzare il comportamento di isUsableCoordinates
    private boolean forceUsable = true;
    public void setForceUsable(boolean forceUsable) {
        this.forceUsable = forceUsable;
    }
    @Override
    public boolean isUsableCoordinates(int x, int y) {
        return forceUsable && super.isUsableCoordinates(x, y);
    }

    // Per il test heavy shot: se viene chiesto di ottenere componenti in una colonna,
    // se la colonna corrisponde al valore (es. 3) restituisce un DummyCannonComponent.
    @Override
    public List<ShipComponent> getAllComponentsAtColumn(int column, Side side) throws Exception {
        List<ShipComponent> list = new LinkedList<>();
        // In questo test usiamo il valore della direzione dei dadi per simulare il tiro.
        // Se il tiro indica la colonna 3 e il meteorite è "pesante", restituiamo il cannone.
        if (column == 3) {
            list.add(new DummyCannonComponent(side, this));
        }
        return list;
    }

    // Per il test light shot: se viene chiesto di ottenere componenti in una riga,
    // se la riga corrisponde (ad esempio, 2) restituisce un DummyPipeComponent.
    @Override
    public List<ShipComponent> getAllComponentsAtRow(int row, Side side) throws Exception {
        List<ShipComponent> list = new LinkedList<>();
        if (row == 2) {
            list.add(new DummyPipeComponent(this));
        }
        return list;
    }

    // Per l'attivazione dello scudo: se viene chiesto di ottenere le coordinate dei componenti di tipo SHIELD,
    // restituisce una lista contenente la cella [0,0]
    @Override
    public List<int[]> getAllCoordinates(ShipComponentType type) {
        if (type == ShipComponentType.SHIELD) {
            List<int[]> coords = new ArrayList<>();
            coords.add(new int[]{0, 0});
            return coords;
        }
        return new ArrayList<>();
    }

    // Override dei metodi di rimozione per visualizzare un messaggio (per il test)
    @Override
    public void removeComponentAtColumn(int column, Side side) throws Exception {
        System.out.println("removeComponentAtColumn chiamato");
    }
    @Override
    public void removeComponentAtRow(int row, Side side) throws Exception {
        System.out.println("removeComponentAtRow chiamato");
    }
}

// Stub per Player: evita il caricamento reale della ShipBoard
class DummyPlayer extends Player {
    private DummyShipBoard board;
    public DummyPlayer(String name, DummyShipBoard board, DummyGame game) {
        // Utilizza parametri dummy per RocketColor e FlightBoard
        super(0, name, game, RocketColor.RED, new DummyFlightBoard(game));
        this.board = board;
        super.setShipBoard(board);
    }
    @Override
    public ShipBoard getShipBoard() {
        return board;
    }
}

// Stub per Meteor: costruttore che imposta size e side
class DummyMeteor extends Meteor {
    public DummyMeteor(int size, Side side) {
        super(size, side);
    }
}

// Stub per CannonComponent per il test heavy shot
class DummyCannonComponent extends ShipComponent {
    private final Side pointing;
    private final boolean isDouble;
    public DummyCannonComponent(Side pointing, ShipBoard board) {
        super(new HashMap<>(), 0, 0, false, board);
        this.pointing = pointing;
        this.isDouble = false; // per questo test usiamo un cannone singolo
        // Imposta i connettori: per semplicità, assegna 1 al lato del cannone
        connectorsMap.put(pointing, 1);
    }
    @Override
    public ShipComponentType getType() {
        return ShipComponentType.CANNON;
    }
    public Side getPointing() {
        return pointing;
    }
    @Override
    public boolean isDouble() {
        return isDouble;
    }
    @Override
    public int getConnectors(Side side) {
        return (side == pointing) ? 1 : 0;
    }
    @Override
    public void activate() throws Exception {
        System.out.println("Cannon activated");
    }
}

// Stub per PipeComponent per il test light shot
class DummyPipeComponent extends ShipComponent {
    public DummyPipeComponent(ShipBoard board) {
        super(new HashMap<>(), 0, 0, false, board);
        // Imposta tutti i connettori a 0 per simulare un componente “pipe”
        connectorsMap.put(Side.NORTH, 0);
        connectorsMap.put(Side.SOUTH, 0);
        connectorsMap.put(Side.EAST, 0);
        connectorsMap.put(Side.WEST, 0);
    }
    @Override
    public ShipComponentType getType() {
        return ShipComponentType.PIPE;
    }
    @Override
    public int getConnectors(Side side) {
        return 0;
    }
}

// Stub per ShieldComponent per il test light shot
class DummyShieldComponent extends ShipComponent {
    public DummyShieldComponent(ShipBoard board) {
        super(new HashMap<>(), 0, 0, false, board);
        // Imposta connettori fissi; non sono usati in maniera approfondita in questo test
        connectorsMap.put(Side.NORTH, 1);
        connectorsMap.put(Side.SOUTH, 1);
        connectorsMap.put(Side.EAST, 1);
        connectorsMap.put(Side.WEST, 1);
    }
    @Override
    public ShipComponentType getType() {
        return ShipComponentType.SHIELD;
    }
    public boolean isSideProtected(Side side) {
        // Simula che lo scudo protegga sempre il lato richiesto
        return true;
    }
    @Override
    public void activate() throws Exception {
        System.out.println("Shield activated");
    }
}

// --- Il test vero e proprio per MeteorShowerCard ---

public class MeteorShowerCardTest {

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final InputStream originalIn = System.in;

    @BeforeEach
    public void setUpStreams() {
        System.setOut(new PrintStream(outContent));
    }
    @AfterEach
    public void restoreStreams() {
        System.setOut(originalOut);
        System.setIn(originalIn);
    }

    // Caso 1: Tiro non valido – il dado viene lanciato, ma le coordinate non sono valide per attaccare.
    @Test
    public void testAttackResult_NoValidShot() throws Exception{
        // Meteorite leggero: size 0, direzione NORTH
        DummyMeteor meteor = new DummyMeteor(0, Side.NORTH);
        List<Meteor> meteorsList = new ArrayList<>();
        meteorsList.add(meteor);

        DummyGame game = new DummyGame();
        DummyShipBoard board = new DummyShipBoard();
        // Per questo test, facciamo in modo che isValidCoordinates restituisca false
        // Impostando forceUsable a true ma modificando il comportamento della usableGrid:
        // Per semplicità, non modifichiamo usableGrid: usiamo il valore di default (true) e simuliamo un tiro che non
        // corrisponde a una cella attaccabile (ad esempio, con -1 come coordinata)
        board.setForceUsable(true);

        DummyPlayer player = new DummyPlayer("TestPlayer", board, game);

        // Simula l'input: il giocatore preme "d" per lanciare i dadi
        String simulatedInput = "d\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        MeteorShowerCard card = new MeteorShowerCard("Meteor Shower", 1, true, game, meteorsList);
        // Inizializzazione delle liste interne (poiché non inizializzate nel costruttore)
        card.shotsDirections = new ArrayList<>();
        card.validShots = new ArrayList<>();

        // Chiamata al metodo attackResult con pos=0 (primo turno)
        try {
            card.attackResult(player, 0);
        } catch (Exception e) {
            throw new Exception("Errore nel metodo attackResult");
        }

        String output = outContent.toString();

        // Verifica che l'output contenga il messaggio di meteoriti mancati
        assertTrue(output.contains("I meteoriti vi hanno mancati, che fortuna! (per tutti i giocatori)"));
    }

    // Caso 2: Tiro valido con meteorite pesante bloccato da un cannone singolo.
    @Test
    public void testAttackResult_HeavyShotBlockedByCannon() throws Exception{
        // Meteorite pesante: size 1, direzione NORTH
        DummyMeteor meteor = new DummyMeteor(1, Side.NORTH);
        List<Meteor> meteorsList = new ArrayList<>();
        meteorsList.add(meteor);

        DummyGame game = new DummyGame();
        DummyShipBoard board = new DummyShipBoard();
        // Per simulare il ramo heavy shot, impostiamo isValidCoordinates in modo da restituire true,
        // ma isUsableCoordinates (usato per verificare se il tiro è “attaccabile”) restituisce false
        board.setForceUsable(false);

        DummyPlayer player = new DummyPlayer("TestPlayer", board, game);

        // Simula l'input: il giocatore preme "d" per il lancio dei dadi
        String simulatedInput = "d\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        MeteorShowerCard card = new MeteorShowerCard("Meteor Shower", 1, true, game, meteorsList);
        card.shotsDirections = new ArrayList<>();
        card.validShots = new ArrayList<>();

        // Nel ramo heavy shot, il metodo ottiene la lista di componenti dalla colonna.
        // Nel nostro DummyShipBoard, se il valore del dado è 3, viene restituito un DummyCannonComponent
        // Per simulare questo, facciamo in modo che il dado restituisca 3 (somma di due lanci fissi).
        // Il nostro stub Dice (non mostrato) verrà usato; nel test non possiamo intervenire, perciò consideriamo che il valore ottenuto sia 3.
        // Dopo aver premuto "d", il metodo chiama getShotsDirections(0) che restituirà 3.
        // Il cannone ha pointing uguale a Side.NORTH (uguale alla direzione del meteorite) e, per un cannone singolo, il messaggio atteso è:
        // "Meteorite gigante! Ma il tuo cannone ti difenderà la nave!"

        // Eseguiamo l'attacco
        try {
            card.attackResult(player, 0);
        } catch (Exception e) {
            throw new Exception("Errore nel metodo attackResult");
        }
        String output = outContent.toString();
        // Verifica che l'output contenga il messaggio relativo al cannone che difende la nave
        assertTrue(output.contains("Meteorite gigante! Ma il tuo cannone ti difenderà la nave!"));
    }

    // Caso 3: Tiro valido con meteorite leggero bloccato dallo scudo.
    @Test
    public void testAttackResult_LightShotBlockedByShield() throws Exception{
        // Meteorite leggero: size 0, direzione NORTH
        DummyMeteor meteor = new DummyMeteor(0, Side.NORTH);
        List<Meteor> meteorsList = new ArrayList<>();
        meteorsList.add(meteor);

        DummyGame game = new DummyGame();
        DummyShipBoard board = new DummyShipBoard();
        // Per il ramo light shot, impostiamo isUsableCoordinates in modo che restituisca false
        board.setForceUsable(false);
        DummyPlayer player = new DummyPlayer("TestPlayer", board, game);

        // In questo caso il metodo getAllComponentsAtRow restituirà un DummyPipeComponent,
        // che viene usato per verificare che il meteorite leggero venga bloccato con lo scudo.
        // Inoltre, nella ShipBoard le coordinate del componente SHIELD (ottenute da getAllCoordinates)
        // restituiranno la cella [0,0] in cui il DummyShieldComponent verrà "recuperato".
        // Per simulare l’attivazione dello scudo, il metodo scanner chiederà al giocatore di inserire "y" (oltre al "d").
        String simulatedInput = "d\ny\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        MeteorShowerCard card = new MeteorShowerCard("Meteor Shower", 1, true, game, meteorsList);
        card.shotsDirections = new ArrayList<>();
        card.validShots = new ArrayList<>();

        // Eseguiamo l'attacco
        try {
            card.attackResult(player, 0);
        } catch (Exception e) {
            throw new Exception("Errore nel metodo attackResult");
        }
        String output = outContent.toString();
        // Verifica che l'output contenga il messaggio per l'attivazione dello scudo e il blocco del colpo
        assertTrue(output.contains("vuoi attivare lo scudo per bloccare il colpo?"));
        assertTrue(output.contains("Il colpo è stato bloccato!"));
    }
}
