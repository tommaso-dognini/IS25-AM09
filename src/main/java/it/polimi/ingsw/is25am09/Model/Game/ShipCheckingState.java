package it.polimi.ingsw.is25am09.Model.Game;

import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;

import java.util.*;

/**
 * The type Ship checking state.
 */
public class ShipCheckingState implements State {
    private final Game game;
    private Map<Player, List<int[]>> wrongComponentsMap;
    private List<String> rules;

    /**
     * Instantiates a new Ship checking state.
     *
     * @param game the game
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

    @Override
    public void startChecking() throws Exception {

        this.wrongComponentsMap.clear();

        // Initialize the map with all players
        for (Player player : game.getPlayers()) {
            this.wrongComponentsMap.put(player, new ArrayList<>());
        }


        //check every player's shipboard
        for(Player p : game.getPlayers()){
            System.out.println("\n\nChecking shipboard of player: " + p.getName());
            checkPlayer(p);
        }

        //NON SERVE POICHE IN CHECKPLAYER EFFETTUO GIà IL CONTROLLO (SE VUOTA PER TUTTI ALL'ULTIMO VADO IN END)
//        // if all the shipboards are correct go to next state.
//        if (wrongComponentsMap.isEmpty()){
//            this.endChecking();
//        }
    }

    private List<int[]> updateWrongComponentsForPlayer(Player player) {
        Map<Integer, List<int[]>> errors;
        List<int[]> wrongComponents = new ArrayList<>();

        // get all the wrong components
        errors = player.getShipBoard().checkShipStructure();
        for (int i : errors.keySet()) {
            if (errors.get(i) != null) {
                System.out.println("\nErrore di tipo " + i + " per il giocatore " + player.getName() + ": " + rules.get(i-1));
                for (int[] component : errors.get(i)) {
                    System.out.println("\n Componente errato: " + component[0] + "," + component[1]);
                    wrongComponents.add(component);
                }
            }
        }
        if (!wrongComponents.isEmpty())
        {
            this.wrongComponentsMap.put(player, wrongComponents);
            System.out.println("\nAggiorno i componenti errati per il giocatore " + player.getName() + ": " + wrongComponents + "\nMappa aggiornata: " + this.wrongComponentsMap);
        }
        return wrongComponents;
    }

    private void checkPlayer(Player player) throws Exception {
        // update wrong components
        List<int[]> wrongComponents = updateWrongComponentsForPlayer(player);

        // check player's shipboard
        if (!wrongComponents.isEmpty()){
            // check if player's shipboard has isolated parts
            System.out.println("\nControllando parti isolate:");
            checkIsolatedForPlayer(player, wrongComponents);
            System.out.println("\nAggiornamento componenti errate dopo check parti isolate:");
            wrongComponents = updateWrongComponentsForPlayer(player);
            if(wrongComponents.isEmpty()){

                System.out.println("\nGli errori erano solo parti isolate o dovuti a quelle, ora è tutto ok");

                this.game.sendConfirmMessage(player.getName(), "Your ship is now correct - waiting for other players to finish checking");
                this.wrongComponentsMap.remove(player);
                if (wrongComponentsMap.isEmpty()) {
                    System.out.println("\nTutte le shipboard sono corrette, finisco il controllo");
                    this.endChecking();
                }
                return;
            }
            else
            {
                System.out.println("\nContinuo con componenti errate");
            }

            // Crea un messaggio più dettagliato che includa informazioni sui componenti errati
            StringBuilder errorMsg = new StringBuilder("Ship of player " + player.getName() + " has wrong components:");
            for (int[] component : wrongComponents) {
                errorMsg.append("\nComponent at position (").append(component[0]).append(",").append(component[1]).append(")");
            }
            this.game.sendConfirmMessage(player.getName(), errorMsg.toString());

            System.out.println("\nComponenti errati trovati (messaggio mandato al player): " + errorMsg);

            //update wrong components map
            this.wrongComponentsMap.put(player, wrongComponents);

            System.out.println("\nAggiornato mappa player-componenti errati: " + this.wrongComponentsMap);
        }else{
            this.game.sendConfirmMessage(player.getName(), "Your ship is now correct - waiting for other players to finish checking");
            System.out.println("La shipboard di " + player.getName() + " è corretta, non ci sono componenti errati");
            this.wrongComponentsMap.remove(player);
            if (wrongComponentsMap.isEmpty()) {
                System.out.println("\nTutte le shipboard sono corrette, finisco il controllo");
                this.endChecking();
            }
        }
    }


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
                System.out.println("\nParti isolate trovate, procedo alla rimozione");
                break;
            }
        }
        // Se abbiamo trovato la cabina centrale, rimuovo le parti isolate (la trovo solo se ci sono parti isolate)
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
        else
        {
            System.out.println("\nParti isolate non trovate, non rimuovo nulla");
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
            throw new Exception("Invalid action! No wrong components for this player");
        }
        boolean found = false;
        for (int[] wrongComp : wrongComponents) {
            if (wrongComp[0] == x && wrongComp[1] == y) {
                found = true;
                break;
            }
        }
        if(!found) {
            throw new Exception("Invalid action! Cannot remove a correct component");
        } else {

            System.out.println("\nRimuovendo componente errato: " + componentToRemove.getType() + " at position (" + x + "," + y + ") from player " + player.getName());
            // Rimuovi il componente dalla nave
            player.getShipBoard().removeComponent(x, y);

            // check again if after the changes the ship is correct
            // this will update wrongComponentsMap
            // if all players are correct, it will call endChecking()
            checkPlayer(player);
        }
    }

    @Override
    public void endChecking() throws Exception {
        if(!wrongComponentsMap.isEmpty()){
            throw new Exception("Invalid action!");
        }

        System.out.println("\nEnd checking");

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