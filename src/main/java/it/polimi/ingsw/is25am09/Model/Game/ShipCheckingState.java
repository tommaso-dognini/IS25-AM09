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
 * The {@code ShipCheckingState} class manages the phase in which players verify and correct their ship construction.
 * <p>
 * Responsibilities:
 * <ul>
 *   <li>Validates ship structure for all players according to game rules.</li>
 *   <li>Tracks and manages wrong components for each player.</li>
 *   <li>Handles removal of wrong or isolated components and transitions to the next phase when all ships are valid.</li>
 *   <li>Rejects all actions not valid during this phase by throwing exceptions.</li>
 * </ul>
 *
 * @see State
 * @see Game
 * @see it.polimi.ingsw.is25am09.Model.Player.Player
 */
public class ShipCheckingState implements State {
    private final Game game;
    private Map<Player, List<int[]>> wrongComponentsMap;
    private List<String> rules;

    /**
     * Returns the map of wrong components for each player.
     *
     * @return the map of wrong components
     */
    private Map<Player, List<int[]>> getWrongComponentsMap() {
        return wrongComponentsMap;
    }

    /**
     * Sets the map of wrong components for each player.
     *
     * @param wrongComponentsMap the map to set
     */
    private void setWrongComponentsMap(Map<Player, List<int[]>> wrongComponentsMap) {
        this.wrongComponentsMap = wrongComponentsMap;
    }

    /**
     * Returns the list of validation rules for ship checking.
     *
     * @return the list of rules
     */
    private List<String> getRules() {
        return rules;
    }

    /**
     * Sets the list of validation rules for ship checking.
     *
     * @param rules the list of rules to set
     */
    private void setRules(List<String> rules) {
        this.rules = rules;
    }

    /**
     * Constructs a new ShipCheckingState with the specified game.
     * Initializes the wrong components map and the list of rules.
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
    public void quitGame(Player player) throws Exception {
        if (wrongComponentsMap.containsKey(player)) {
            wrongComponentsMap.remove(player);
        }
        this.game.gameQuitGame(player);
    }

    @Override
    public void leaveGame(Player player) throws Exception{
        throw new Exception("Invalid action!");
    }

    @Override
    public void continueGame(Player player) throws Exception {
        throw new Exception("Invalid action!");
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

    /**
     * Updates the list of wrong components for a player by checking their ship structure.
     *
     * @param player The player whose ship is being checked
     * @return a list of coordinates of wrong components
     */
    private List<int[]> updateWrongComponentsForPlayer(Player player) {
        Map<Integer, List<int[]>> errors;
        List<int[]> wrongComponents = new ArrayList<>();

        // get all the wrong components
        errors = player.getShipBoard().checkShipStructure();
        for (int i : errors.keySet()) {
            if (errors.get(i) != null) {
                for (int[] component : errors.get(i)) {
                    wrongComponents.add(component);
                }
            }
        }
        return wrongComponents;
    }

    /**
     * Checks a player's ship for errors, updates the wrong components map, and notifies the player.
     *
     * @param player The player to check
     * @throws Exception If an error occurs during checking
     */
    private void checkPlayer(Player player) throws Exception {
        // update wrong components
        List<int[]> wrongComponents = updateWrongComponentsForPlayer(player);

        // check player's shipboard
        if (!wrongComponents.isEmpty()){
            // check if player's shipboard has isolated parts
            checkIsolatedForPlayer(player, wrongComponents);
            wrongComponents = updateWrongComponentsForPlayer(player);

            // Crea un messaggio più dettagliato che includa informazioni sui componenti errati
            StringBuilder errorMsg = new StringBuilder("Ship of player " + player.getName() + " has wrong components:");
            for (int[] component : wrongComponents) {
                errorMsg.append("\nComponent at position (").append(component[0]).append(",").append(component[1]).append(")");
            }
            this.game.sendConfirmMessage(player.getName(), errorMsg.toString());

            //update wrong components map
            this.wrongComponentsMap.put(player, wrongComponents);
        }else{
            this.game.sendConfirmMessage(player.getName(), "Your ship is now correct - waiting for other players to finish checking");
            this.wrongComponentsMap.remove(player);
            if (wrongComponentsMap.isEmpty()) {
                this.endChecking();
            }
        }
    }


    /**
     * Checks and removes isolated parts from a player's ship, updating the wrong components list.
     *
     * @param player The player whose ship is being checked
     * @param wrongComponents The list of wrong components
     * @throws Exception If an error occurs during isolation check
     */
    private void checkIsolatedForPlayer (Player player, List<int[]> wrongComponents) throws Exception {
        ShipComponent centralCabin = null;

        // Verifica se ci sono parti isolate (indicato dal marker speciale [-width,-height])
        for (int[] component : wrongComponents) {
            if (component[0] == -player.getShipBoard().getWidth() && component[1] == -player.getShipBoard().getHeight()) {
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

            // check again if after the changes the ship is correct
            // this will update wrongComponentsMap
            checkPlayer(player);
            wrongComponents = this.wrongComponentsMap.get(player);

            // Controlla se abbiamo finito
            if (wrongComponents == null || wrongComponents.isEmpty()) {
                this.wrongComponentsMap.remove(player);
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

    /**
     * Accepts payment and reward for a player.
     * Not valid in this state.
     *
     * @param player The player accepting payment and reward
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void acceptPaymentAndReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes an astronaut from the board at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param player The player removing the astronaut
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeAstro(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines an action.
     * Not valid in this state.
     *
     * @param player The player declining the action
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void decline(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Accepts an action.
     * Not valid in this state.
     *
     * @param player The player accepting the action
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void accept(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Stops an effect for a player.
     * Not valid in this state.
     *
     * @param player The player stopping the effect
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void stopEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes resources from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param resourceType The type of resource to remove
     * @param quantity The quantity of resources to remove
     * @param player The player removing the resources
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Adds resources to a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param resourceType The type of resource to add
     * @param quantity The quantity of resources to add
     * @param player The player adding the resources
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Chooses a planet for a player.
     * Not valid in this state.
     *
     * @param player The player choosing the planet
     * @param planetIndex The index of the chosen planet
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void choosePlanet(Player player, int planetIndex) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes a battery from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param player The player removing the battery
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes rare resources from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param quantity The quantity of rare resources to remove
     * @param player The player removing the rare resources
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeRare(int x, int y, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Rolls a shot dice for a player.
     * Not valid in this state.
     *
     * @param player The player rolling the dice
     * @param dice The dice to roll
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void rollShotDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines to use a shield.
     * Not valid in this state.
     *
     * @param player The player declining the shield
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void declineShield(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Activates a shield for a component at specified coordinates.
     * Not valid in this state.
     *
     * @param player The player activating the shield
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void activateShield(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Rolls a meteor dice for a player.
     * Not valid in this state.
     *
     * @param player The player rolling the dice
     * @param dice The dice to roll
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void rollMeteorDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Activates a double cannon for a component at specified coordinates.
     * Not valid in this state.
     *
     * @param player The player activating the double cannon
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void activateDoubleCannon(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines to use a double cannon.
     * Not valid in this state.
     *
     * @param player The player declining the double cannon
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void declineDoubleCannon(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Accepts a reward for a player.
     * Not valid in this state.
     *
     * @param player The player accepting the reward
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void acceptReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines a reward for a player.
     * Not valid in this state.
     *
     * @param player The player declining the reward
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void declineReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes an inhabitant from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param player The player removing the inhabitant
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes a battery from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param player The player removing the battery
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeBattery(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Checks if it's the player's turn.
     * Not valid in this state.
     *
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void checkTurn() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Chooses the player with the best ship.
     * Not valid in this state.
     *
     * @param player The player making the choice
     * @param playerWithBestShip The player considered to have the best ship
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void chooseBestShip(Player player, Player playerWithBestShip) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Applies an effect for a player.
     * Not valid in this state.
     *
     * @param player The player applying the effect
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void applyEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }
}