package it.polimi.ingsw.is25am09;

import it.polimi.ingsw.is25am09.Model.Game.ObserverManager;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Test per verificare il corretto funzionamento del sistema di verifica dei nomi.
 */
public class NameVerificationTest {

    public static void main(String[] args) {
        try {
            testMultipleClientsWithSameName();
            testDisconnectionDuringVerification();
            testSuccessfulNameConfirmation();
            System.out.println("🎉 Tutti i test sono passati!");
        } catch (Exception e) {
            System.err.println("❌ Test fallito: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Test: Più client tentano lo stesso nome contemporaneamente
     */
    public static void testMultipleClientsWithSameName() throws Exception {
        System.out.println("🧪 Test: Più client con stesso nome");

        // Setup
        Game game = new Game("test-game", null);
        ObserverManager observerManager = game.getObserverManager();

        // Mock connections
        List<MockVirtualView> mockConnections = new ArrayList<>();
        CountDownLatch errorReceived = new CountDownLatch(2); // Expecting 2 errors

        for (int i = 0; i < 3; i++) {
            MockVirtualView mock = new MockVirtualView("client" + i, errorReceived);
            mockConnections.add(mock);
            observerManager.addPendingConnection("Mario", mock);
        }

        // Prima verifica: Mario non esiste ancora - dovrebbe confermare il primo
        boolean confirmed = observerManager.confirmPlayerName("Mario");
        assert confirmed : "Primo client dovrebbe essere confermato";

        // Simula che Mario ora esiste nel gioco
        // Le altre due connessioni dovrebbero ricevere errore
        observerManager.rejectPlayerName("Mario", "Player name already exists");

        // Aspetta che gli errori vengano ricevuti
        boolean errorsReceived = errorReceived.await(1, TimeUnit.SECONDS);
        assert errorsReceived : "I client dovrebbero aver ricevuto errori";

        // Verifica risultati
        assert mockConnections.get(0).isConfirmed() : "Primo client dovrebbe essere confermato";
        assert mockConnections.get(1).hasReceivedError() : "Secondo client dovrebbe aver ricevuto errore";
        assert mockConnections.get(2).hasReceivedError() : "Terzo client dovrebbe aver ricevuto errore";

        System.out.println("✅ Test passato: Gestione multipli client con stesso nome");
    }

    /**
     * Test: Client si disconnette durante la verifica
     */
    public static void testDisconnectionDuringVerification() throws Exception {
        System.out.println("🧪 Test: Disconnessione durante verifica");

        // Setup
        Game game = new Game("test-game-2", null);
        ObserverManager observerManager = game.getObserverManager();

        MockVirtualView connection = new MockVirtualView("disconnecting-client", null);
        observerManager.addPendingConnection("Luigi", connection);

        // Simula disconnessione
        observerManager.removePendingConnection(connection);

        // Prova a confermare - non dovrebbe trovare nessuna connessione
        boolean confirmed = observerManager.confirmPlayerName("Luigi");
        assert !confirmed : "Non dovrebbe confermare se non ci sono connessioni in attesa";

        System.out.println("✅ Test passato: Gestione disconnessione durante verifica");
    }

    /**
     * Test: Conferma nome di successo
     */
    public static void testSuccessfulNameConfirmation() throws Exception {
        System.out.println("🧪 Test: Conferma nome di successo");

        // Setup
        Game game = new Game("test-game-3", null);
        ObserverManager observerManager = game.getObserverManager();

        CountDownLatch stateReceived = new CountDownLatch(1);
        MockVirtualView connection = new MockVirtualView("success-client", null);
        connection.setStateUpdateLatch(stateReceived);

        observerManager.addPendingConnection("Peach", connection);

        // Conferma il nome
        boolean confirmed = observerManager.confirmPlayerName("Peach");
        assert confirmed : "Nome dovrebbe essere confermato";

        // Aspetta che il client riceva l'aggiornamento di stato
        boolean stateUpdated = stateReceived.await(1, TimeUnit.SECONDS);
        assert stateUpdated : "Client dovrebbe aver ricevuto aggiornamento di stato";

        assert connection.isConfirmed() : "Client dovrebbe essere confermato";

        System.out.println("✅ Test passato: Conferma nome di successo");
    }

    /**
     * Mock implementation di VirtualView per i test
     */
    private static class MockVirtualView implements VirtualView {
        private final String clientId;
        private boolean confirmed = false;
        private boolean hasError = false;
        private String errorMessage = null;
        private CountDownLatch errorLatch;
        private CountDownLatch stateLatch;

        public MockVirtualView(String clientId, CountDownLatch errorLatch) {
            this.clientId = clientId;
            this.errorLatch = errorLatch;
        }

        public void setStateUpdateLatch(CountDownLatch latch) {
            this.stateLatch = latch;
        }

        @Override
        public void reportError(String errorDetails) throws RemoteException {
            this.hasError = true;
            this.errorMessage = errorDetails;
            System.out.println("🔴 " + clientId + " ricevuto errore: " + errorDetails);
            if (errorLatch != null) {
                errorLatch.countDown();
            }
        }

        @Override
        public void showStateUpdate(StateUpdateMessage message) throws RemoteException {
            this.confirmed = true;
            System.out.println("🟢 " + clientId + " ricevuto state update - CONFERMATO!");
            if (stateLatch != null) {
                stateLatch.countDown();
            }
        }

        @Override
        public void showGameUpdate(GameUpdateMessage message) throws RemoteException {
            System.out.println("📢 " + clientId + " ricevuto game update: " + message.getMessageType());
        }

        @Override
        public void ping() throws RemoteException {
            // Mock ping
        }

        public boolean isConfirmed() {
            return confirmed;
        }

        public boolean hasReceivedError() {
            return hasError;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        @Override
        public String toString() {
            return "MockVirtualView{" + clientId + ", confirmed=" + confirmed + ", hasError=" + hasError + "}";
        }
    }
}