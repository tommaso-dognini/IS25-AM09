package it.polimi.ingsw.is25am09.Model.Game;

import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Iterator;

/**
 * Represents the ship checking state in the game where players verify the correctness
 * of their ship construction before proceeding.
 * This state handles the validation of ship components and their removal if needed.
 */
public class ShipCheckingState implements State {
    private final Game game;
    private Map<Player, List<int[]>> wrongComponentsMap;
    private List<String> rules;
    /* Rules:
     * 1) Single connectors can go with single or triple connectors
     * 2) Double connectors can go with double or triple connectors
     * 3) Connectors near to a plain side
     * 4) Engine should point south
     * 5) Engine should not have a south component
     * 6) Cannons should not have a close component in the fire direction
     * 7) Isolated parts of the ship should not exist
     * */

    /**
     * Constructs a new ShipCheckingState with the specified game.
     * Initializes the wrong components map and finished checking map.
     *
     * @param game The game instance this state belongs to
     */
    public ShipCheckingState(Game game) {
        this.game = game;
        this.wrongComponentsMap = new HashMap<>();
        this.rules = new ArrayList<>();
        this.rules.add("Single connectors can go with single or triple connectors");
        this.rules.add("Double connectors can go with double or triple connectors");
        this.rules.add("Connectors near to a plain side");
        this.rules.add("Engine should point south");
        this.rules.add("Engine should not have a south component");
        this.rules.add("Cannons should not have a close component in the fire direction");
        this.rules.add("Isolated parts of the ship should not exist");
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
        // remove player from the wrongComponentsMap
        if (wrongComponentsMap.containsKey(player)) {
            wrongComponentsMap.remove(player);
        }
        this.game.gameQuitGame(player);
    }

    @Override
    public void leaveGame(Player player) throws Exception{
        this.game.gameLeaveGame(player);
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

        //check every player's shipboard
        for(Player p : game.getPlayers()){
            checkPlayer(p);
        }

        // if all the shipboards are correct go to next state.
        if (wrongComponentsMap.isEmpty()){
            this.endChecking();
        }
    }

    // CHECK PLAYER
    private void checkPlayer (Player player) throws Exception {
        Map<Integer, List<int[]>> errors;
        List<int[]> wrongComponents = new ArrayList<>();

        // get all the wrong components
        System.out.println("Checking ship of player " + player.getName());

        errors = player.getShipBoard().checkShipStructure();
        for (int i : errors.keySet()) {
            if (errors.get(i) != null) {
                for (int[] component : errors.get(i)) {
                    System.out.println("Component at position (" + component[0] + "," + component[1] + ") is wrong : " + this.rules.get(i-1));
                    wrongComponents.add(component);
                }
            }
        }

        if (!wrongComponents.isEmpty()){
            // check if player's shipboard has isolated parts
            checkIsolatedForPlayer(player, wrongComponents);

            // Crea un messaggio più dettagliato che includa informazioni sui componenti errati
            StringBuilder errorMsg = new StringBuilder("Ship of player " + player.getName() + " has wrong components:");
            for (int[] component : wrongComponents) {
                errorMsg.append("\nComponent at position (").append(component[0]).append(",").append(component[1]).append(")");
            }
            this.game.sendConfirmMessage(player.getName(), errorMsg.toString());
        }else{
            this.game.sendConfirmMessage(player.getName(), "Your ship is now correct - waiting for other players to finish checking");
        }

        // save all the remaining wrong components in the wrongComponentsMap
        // do it if there are some and also if not
        this.wrongComponentsMap.put(player, wrongComponents);
    }


    // CHECK ISOLATED PARTS
    private void checkIsolatedForPlayer (Player player, List<int[]> wrongComponents) throws Exception {
        // Flag per tenere traccia se ci sono parti isolate
        boolean hasIsolatedParts = false;
        boolean componentWasRemoved = false;
        ShipComponent centralCabin = null;

        // Verifica se ci sono parti isolate (indicato dal marker speciale [-width,-height])
        for (int[] component : wrongComponents) {
            if (component[0] == -player.getShipBoard().getWidth() && component[1] == -player.getShipBoard().getHeight()) {
                hasIsolatedParts = true;

                // Avvisa l'utente che verranno rimosse le parti isolate
                this.game.sendConfirmMessage(player.getName(), "Your ship has isolated parts, blocks other than the central cabin one will be removed...");

                // Trova la cabina centrale
                List<ShipComponent> cabins = player.getShipBoard().getAllComponents(ShipComponentType.CABIN);
                for (ShipComponent c : cabins) {
                    if (c!=null && c.getColor() != null) {
                        centralCabin = c;
                        break;
                    }
                }
                break;
            }
        }
        // Se abbiamo trovato la cabina centrale, rimuovo le parti isolate
        if (centralCabin != null) {
            int[] cabinCoords = player.getShipBoard().getComponentCoordinates(centralCabin);

            // Rimuovi le parti isolate
            player.getShipBoard().chooseIsolatedPart(cabinCoords[0], cabinCoords[1]);

            // Rimuovo il marker delle parti isolate e i componenti che non esistono più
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
            System.out.println("wrongComponents before removing: ");
            while (it.hasNext()) {
                int[] coords = it.next();
                System.out.println(coords[0] + " " + coords[1]);
                if (coords[0] == x && coords[1] == y) {
                    System.out.println("Removing " + coords[0] + " " + coords[1]);
                    it.remove();
                }
            }

            // Controlla se abbiamo finito
            if (wrongComponents.isEmpty()) {
                this.wrongComponentsMap.remove(player);
                System.out.println(wrongComponentsMap);
                if (wrongComponentsMap.isEmpty()) {
                    this.endChecking();
                }
            }else{
                // Aggiorna la mappa
                wrongComponentsMap.put(player, wrongComponents);

                // check again if after the changes the ship is correct
                checkPlayer(player);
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