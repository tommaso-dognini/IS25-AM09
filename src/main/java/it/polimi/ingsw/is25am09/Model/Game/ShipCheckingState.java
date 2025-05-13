package it.polimi.ingsw.is25am09.Model.Game;

import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.GameUpdateMessage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Arrays;
import java.util.Iterator;

/**
 * Represents the ship checking state in the game where players verify the correctness
 * of their ship construction before proceeding.
 * This state handles the validation of ship components and their removal if needed.
 */
public class ShipCheckingState implements State {
    private final Game game;
    private Map<Player, List<int[]>> wrongComponentsMap;
    private Map<Player, Boolean> finishedCheckingMap;

    /**
     * Constructs a new ShipCheckingState with the specified game.
     * Initializes the wrong components map and finished checking map.
     *
     * @param game The game instance this state belongs to
     */
    public ShipCheckingState(Game game) {
        this.game = game;
        this.wrongComponentsMap = new HashMap<>();
        this.finishedCheckingMap = new HashMap<>();
    }

    /**
     * Handles a player quitting the game during the ship checking phase.
     * Removes the player from the wrong components map and processes the quit action.
     *
     * @param player The player who wants to quit the game
     * @throws Exception If the player is not the current player or the action is invalid
     */
    @Override
    public void quitGame(Player player) throws Exception{
        if(player != this.game.getCurrentPlayer()){
            throw new Exception("Invalid action!");
        }
        // remove player from the wrongComponentsMap
        if (wrongComponentsMap.containsKey(player)) {
            wrongComponentsMap.remove(player);
        }
        this.game.gameQuitGame(player);
    }

    // WAITING
    @Override
    public void addPlayer(String name) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void startGame() throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void setBookedComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void placeComponent(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void pickComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void throwComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void throwComponent(Player player, int gridX, int gridY) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void pickComponent(Player player, int gridX, int gridY) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void pickComponentFromShipBoard(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void pickComponentFromBookedComponents(Player player, int index) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rotateComponent(Player player, int x, int y, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rotateComponent(Player player, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rotateComponent(Player player, int nTimes, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void checkCardPile(Player player, int index) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void moveHourglass(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void finishAssembling(Player player, int position) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void finishAssembling() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Initiates the ship checking process for all players.
     * Identifies incorrect components in each player's ship and stores them in the wrong components map.
     *
     * @throws Exception If the action is invalid
     */
    @Override
    public void startChecking() throws Exception {
        Map<Integer, List<int[]>> errors;
        List<int[]> wrongComponents = new ArrayList<>();

        for(Player p : game.getPlayers()){
            errors = p.getShipBoard().checkShipStructure();
            System.out.println("Errors: " + errors);
            wrongComponents.clear();
            for (int i : errors.keySet()) {
                System.out.println(i);
                if (errors.get(i) != null) {
                    for (int[] component : errors.get(i)) {
                        System.out.println("Component: " + component[0] + " " + component[1]);
                        wrongComponents.add(component);
                    }
                }
            }
            if (!wrongComponents.isEmpty()){
                this.wrongComponentsMap.put(p, wrongComponents);

                // Crea un messaggio più dettagliato che includa informazioni sui componenti errati
                StringBuilder errorMsg = new StringBuilder("Ship of player " + p.getName() + " has wrong components:");
                for (int[] component : wrongComponents) {
                    errorMsg.append("\nComponent at position (").append(component[0]).append(",").append(component[1]).append(")");
                }

                this.game.sendConfirmMessage(p.getName(), errorMsg.toString());
            }
        }
        System.out.println("wrongComponentsMap: " + wrongComponentsMap);
        if (wrongComponentsMap.isEmpty())
        {
            this.endChecking();
        }
        System.out.println("checking ok");
    }


    public void removeComponent(Player player, int x, int y) throws Exception {
        List<int[]> wrongComponents;
        ShipComponent componentToRemove = player.getShipBoard().getComponent(x, y);

        // check if the component is empty
        if (componentToRemove == null) {
            throw new Exception("Invalid action! Cannot remove an empty cell");
        }

        // remove only if the component is wrong
        wrongComponents = this.wrongComponentsMap.get(player);
        if (wrongComponents == null) {
            throw new Exception("Invalid action! Cannot remove a correct component");
        }

        // Salva le coordinate del componente che l'utente vuole rimuovere
        int[] userSelectedCoords = new int[]{x, y};

        // Flag per tenere traccia se ci sono parti isolate
        boolean hasIsolatedParts = false;
        boolean componentWasRemoved = false;

        // Verifica se ci sono parti isolate (indicato dal marker speciale)
        for (int[] component : new ArrayList<>(wrongComponents)) {
            if (component[0] == -player.getShipBoard().getWidth() && component[1] == -player.getShipBoard().getHeight()) {
                hasIsolatedParts = true;

                // Avvisa l'utente che verranno rimosse le parti isolate
                this.game.sendConfirmMessage(player.getName(), "Your ship has isolated parts, blocks other than the central cabin one will be removed...");

                // Trova la cabina centrale
                List<ShipComponent> cabins = player.getShipBoard().getAllComponents(ShipComponentType.CABIN);
                ShipComponent centralCabin = null;
                for (ShipComponent c : cabins) {
                    if (c.getColor() != null) {
                        centralCabin = c;
                        break;
                    }
                }

                // Se abbiamo trovato la cabina centrale, rimuovi le parti isolate
                if (centralCabin != null) {
                    int[] cabinCoords = player.getShipBoard().getComponentCoordinates(centralCabin);

                    // Rimuovi le parti isolate
                    player.getShipBoard().chooseIsolatedPart(cabinCoords[0], cabinCoords[1]);

                    // Controlla se il componente selezionato dall'utente è stato rimosso durante la rimozione delle parti isolate
                    if (player.getShipBoard().getComponent(x, y) == null) {
                        componentWasRemoved = true;
                    }
                }

                break;
            }
        }

        // Se abbiamo gestito parti isolate, aggiorna la lista dei componenti errati
        if (hasIsolatedParts) {
            // Rimuovi il marker delle parti isolate e i componenti che non esistono più
            Iterator<int[]> iterator = wrongComponents.iterator();
            while (iterator.hasNext()) {
                int[] c = iterator.next();

                // Rimuovi il marker speciale
                if (c[0] == -player.getShipBoard().getWidth() && c[1] == -player.getShipBoard().getHeight()) {
                    iterator.remove();
                    continue;
                }

                // Rimuovi coordinate di componenti che non esistono più nella board
                if (c[0] >= 0 && c[1] >= 0 && player.getShipBoard().getComponent(c[0], c[1]) == null) {
                    iterator.remove();
                }
            }
        }

        // Se il componente è stato rimosso automaticamente durante la gestione delle parti isolate
// Se il componente è stato rimosso automaticamente durante la gestione delle parti isolate
        if (componentWasRemoved) {
            this.game.sendConfirmMessage(player.getName(), "Component already removed automatically");

            // Controlla se abbiamo finito anche in questo caso
            if (wrongComponents.isEmpty()) {
                this.wrongComponentsMap.remove(player);
                if (wrongComponentsMap.isEmpty()) {
                    this.endChecking();
                }
            }

            return;
        }

        // A questo punto, verifica se il componente è nella lista dei componenti errati
        boolean isComponentInWrongList = false;
        for (int[] wrongComp : wrongComponents) {
            if (wrongComp[0] == x && wrongComp[1] == y) {
                isComponentInWrongList = true;
                break;
            }
        }

        if (isComponentInWrongList) {
            // Rimuovi il componente dalla nave
            player.getShipBoard().removeComponent(x, y);

            // Rimuovi tutte le occorrenze delle coordinate dalla lista dei componenti errati
            Iterator<int[]> it = wrongComponents.iterator();
            while (it.hasNext()) {
                int[] coords = it.next();
                if (coords[0] == x && coords[1] == y) {
                    it.remove();
                }
            }

            // Aggiorna la mappa
            wrongComponentsMap.put(player, wrongComponents);

            // Controlla se abbiamo finito
            if (wrongComponents.isEmpty()) {
                this.wrongComponentsMap.remove(player);
                System.out.println(wrongComponentsMap);
                if (wrongComponentsMap.isEmpty()) {
                    this.endChecking();
                }
            }
        } else {
            throw new Exception("Invalid action! Cannot remove a correct component");
        }
    }

    /**
     * Completes the ship checking phase and transitions to the inhabitants placing state.
     * Fills every battery holder in all players' ships before state transition.
     *
     * @throws Exception If the checking hasn't started or there are still incorrect components
     */
    @Override
    public void endChecking() throws Exception {
        if(!wrongComponentsMap.isEmpty()){
            throw new Exception("Invalid action!");
        }

        System.out.println("endchecking");

        // Fill every battery holder
        List<Player> players = this.game.getPlayers();

        for (Player p : players){
            ShipBoard shipBoard = p.getShipBoard();

            List<ShipComponent> cabins = shipBoard.getAllComponents(ShipComponentType.ENERGY_HOLDER);

            for (ShipComponent cabin : cabins) {
                cabin.fillBattery();
            }
        }

        this.game.sendConfirmBroadcast("All ships are correct, going to inhabitants placing phase");

        // I can change state to DRAWING
        this.game.setState(this.game.getStatesMap().get("INHABITANTS_PLACING"));

        this.game.getObserverManager().updateAllStates();
    }

    @Override
    public void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void finishPlacingInhabitants(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void getFirstCard(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptEnginePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineEnginePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineFirePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptFirePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptPaymentAndReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeAstro(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void decline(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void accept(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void stopEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void choosePlanet(Player player, int planetIndex) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeRare(int x, int y, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rollShotDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineShield(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void activateShield(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rollMeteorDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void activateDoubleCannon(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineDoubleCannon(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeBattery(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void checkTurn() throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void chooseBestShip(Player player, Player playerWithBestShip) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void applyEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }
}