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

public class ShipCheckingState implements State {
    private final Game game;
    private boolean start_checking_pressed;
    private Map<Player, List<int[]>> wrongComponentsMap;
    private Map<Player, Boolean> finishedCheckingMap;

    // CONSTRUCTOR
    public ShipCheckingState(Game game) {
        this.game = game;
        this.start_checking_pressed = false;
        this.wrongComponentsMap = new HashMap<>();
        this.finishedCheckingMap = new HashMap<>();
    }

    // IN EVERY STATE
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

    @Override
    public void startChecking(Player player) throws Exception {
        Map<Integer, List<int[]>> errors;
        List<int[]> wrongComponents = new ArrayList<>();

        if (start_checking_pressed == false){
            start_checking_pressed = true;
            for(Player p : game.getPlayers()){
                errors = p.getShipBoard().checkShipStructure();
                wrongComponents.clear();
                for (int i = 0; i < errors.keySet().size(); i++) {
                    for(int[] component : errors.get(i)){
                        wrongComponents.add(component);
                    }
                }
                if (!errors.isEmpty()){
                    this.wrongComponentsMap.put(p, wrongComponents);
                }
            }
        }
    }
    @Override
    public void removeComponent(Player player, int x, int y) throws Exception {
        List<int[]> wrongComponents;
        ShipComponent componentToRemove = player.getShipBoard().getComponent(x, y);
        if(start_checking_pressed == false){
            throw new Exception("Invalid action!");
        }

        // check if the component is empty
        if(componentToRemove == null){
            throw new Exception("Invalid action! Cannot remove an empty cell");
        }
        // else
        // remove only if the component is wrong
        wrongComponents = this.wrongComponentsMap.get(player);
        if(wrongComponents.contains(componentToRemove)){
            player.getShipBoard().removeComponent(x, y);
            wrongComponents.remove(componentToRemove);
            wrongComponentsMap.put(player, wrongComponents);

            if (wrongComponents.size() == 0){
                this.wrongComponentsMap.remove(player);
            }
        }else{
            throw new Exception("Invalid action! Cannot remove a correct component");
        }
    }

    @Override
    public void endChecking(Player player) throws Exception {
        if (start_checking_pressed == false){
            throw new Exception("Invalid action!");
        }
        if(!wrongComponentsMap.isEmpty()){
            throw new Exception("Invalid action!");
        }

        // Fill every battery holder
        List<Player> players = this.game.getPlayers();

        for (Player p : players){
            ShipBoard shipBoard = player.getShipBoard();

            List<ShipComponent> cabins = shipBoard.getAllComponents(ShipComponentType.ENERGY_HOLDER);

            for (ShipComponent cabin : cabins) {
                cabin.fillBattery();
            }
        }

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

