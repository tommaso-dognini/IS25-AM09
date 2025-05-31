package it.polimi.ingsw.is25am09.Model.Game;

import it.polimi.ingsw.is25am09.Model.Boards.AssemblingBoard;
import it.polimi.ingsw.is25am09.Model.Boards.FlightBoard;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Cards.Deck;
import it.polimi.ingsw.is25am09.Model.Cards.PileDeck;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.HourGlass;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Rocket;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;

/**
 * The type Assembling state.
 */
public class AssemblingState implements State {
    private final Game game;

    /**
     * Instantiates a new Assembling state.
     *
     * @param game the game
     */
    public AssemblingState(Game game) {
        this.game = game;
    }

    @Override
    public void quitGame(Player player) throws Exception{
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
        ShipComponent handledComponent= player.getHandledComponent();
        if(handledComponent != null && player.getHandledComponent().getColor()==null){
            if(player.getShipBoard().getBookedComponents().size()<2){
                player.getShipBoard().getBookedComponents().add(handledComponent);
                player.setHandledComponent(null);
            }else throw new Exception("BookedComponents pile is full!");
        }else throw new Exception("Select a component different from the central cabin from the grid first!");
    }

    @Override
    public void placeComponent(Player player, int x, int y) throws Exception {
        ShipBoard shipBoard= player.getShipBoard();
        if(shipBoard.isUsableCoordinates(x,y) && x>0 && y>0){
            shipBoard.placeComponent(player.getHandledComponent(), x, y);
            player.setLastHandledComponent();
        }else throw new Exception("Invalid coordinates");
    }

    @Override
    public void pickComponent(Player player) throws Exception { //pick a random unflipped component
        AssemblingBoard assemblingBoard= game.getAssemblingBoard();
        ShipBoard shipBoard= player.getShipBoard();
        if(player.getHandledComponent() != null){
            throwComponent(player);
        }
        try{
            player.setHandledComponent(assemblingBoard.removeComponent());
        } catch (Exception e) {
            throw new Exception("No more components to flip");
        }
        if(shipBoard.getComponentCoordinates(player.getLastHandledComponent())!=null){
            player.getLastHandledComponent().weld();
        }
    }

    @Override
    public void throwComponent(Player player) throws Exception {
        AssemblingBoard assemblingBoard= game.getAssemblingBoard();
        if(player.getHandledComponent() != null && player.getHandledComponent().getColor()==null){
            assemblingBoard.placeComponent(player.getHandledComponent());
            player.setHandledComponent(null);
        }else throw new Exception("No handled component that are not the central cabin to throw");
    }

    @Override
    public void throwComponent(Player player, int gridX, int gridY) throws Exception {
        AssemblingBoard assemblingBoard= game.getAssemblingBoard();
        if(player.getHandledComponent() != null  && player.getHandledComponent().getColor()==null){
            try{
                assemblingBoard.placeComponent(player.getHandledComponent(), gridX, gridY);
            } catch (Exception e) {
                throwComponent(player);
                throw new Exception("Bad position, placed in another one");
            }
            player.setHandledComponent(null);
        }else throw new Exception("Select a component different from the central cabin from the grid first!");
    }

    @Override
    public void pickComponent(Player player, int gridX, int gridY) throws Exception {
        AssemblingBoard assemblingBoard= game.getAssemblingBoard();
        ShipBoard shipBoard= player.getShipBoard();
        if(player.getHandledComponent()!=null){
            throw new Exception("You should throw your component first!");
        }
        try{
            player.setHandledComponent(assemblingBoard.pickComponent(gridX, gridY));
        } catch (Exception e) {
            throw new Exception("Invalid coordinates");
        }
        if(shipBoard.getComponentCoordinates(player.getLastHandledComponent())!=null){
            player.getLastHandledComponent().weld();
        }
    }

    @Override
    public void pickComponentFromShipBoard(Player player, int x, int y) throws Exception {
        ShipBoard shipBoard= player.getShipBoard();
        if(player.getHandledComponent()!=null){
            throw new Exception("You should throw your component first!");
        }
        if(!shipBoard.isValidCoordinates(x,y)){
            throw new Exception("Invalid coordinates");
        }
        if(shipBoard.getComponent(x,y).isWelded()){
            throw new Exception("You can't pick a welded component");
        }
        player.setHandledComponent(shipBoard.getComponent(x, y));
        shipBoard.removeComponent(x,y);
        if(shipBoard.getComponentCoordinates(player.getLastHandledComponent())!=null){
            player.getLastHandledComponent().weld();
        }
    }

    @Override
    public void pickComponentFromBookedComponents(Player player, int index) throws Exception {
        ShipBoard shipBoard= player.getShipBoard();
        if(player.getHandledComponent()!=null){
            throw new Exception("You should throw your component first!");
        }
        if(index!= 1 && index!= 2){
            throw new Exception("Invalid index (1 or 2)");
        }
        if(shipBoard.getBookedComponents().get(index-1)==null){
            throw new Exception("No booked component at this index");
        }
        player.setHandledComponent(shipBoard.getBookedComponents().remove(index-1));
        if(shipBoard.getComponentCoordinates(player.getLastHandledComponent())!=null){
            player.getLastHandledComponent().weld();
        }
    }

    @Override
    public void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) throws Exception {
        ShipBoard shipBoard= player.getShipBoard();
        if(player.getHandledComponent()!=null){
            throw new Exception("You can't rotate a component while handling another one");
        }
        if(!shipBoard.isValidCoordinates(x,y)){
            throw new Exception("Invalid coordinates");
        }
        if(shipBoard.getComponent(x,y).isWelded()){
            throw new Exception("You can't rotate a welded component");
        }
        if(clockwise) {
            for(int i=0; i<nTimes%4; i++){
                shipBoard.getComponent(x, y).rightRotate();
            }
        }
        else {
            for(int i=0; i<nTimes%4; i++){
                shipBoard.getComponent(x, y).leftRotate();
            }
        }
    }

    @Override
    public void rotateComponent(Player player, int x, int y, boolean clockwise) throws Exception {
        ShipBoard shipBoard= player.getShipBoard();
        if(player.getHandledComponent()!=null){
            throw new Exception("You can't rotate a component while handling another one");
        }
        if(!shipBoard.isValidCoordinates(x,y)){
            throw new Exception("Invalid coordinates");
        }
        if(shipBoard.getComponent(x,y).isWelded()){
            throw new Exception("You can't rotate a welded component");
        }
        if(clockwise) {
            shipBoard.getComponent(x, y).rightRotate();
        }
        else {
            shipBoard.getComponent(x, y).leftRotate();
        }
    }

    @Override
    public void rotateComponent(Player player, boolean clockwise) throws Exception {
        ShipComponent handledComponent= player.getHandledComponent();
        if(handledComponent==null){
            throw new Exception("Select a component from the grid first!");
        }
        if(clockwise) {
            handledComponent.rightRotate();
        }
        else {
            handledComponent.leftRotate();
        }
    }

    @Override
    public void rotateComponent(Player player, int nTimes, boolean clockwise) throws Exception {
        ShipComponent handledComponent= player.getHandledComponent();
        if(handledComponent==null){
            throw new Exception("Select a component from the grid first!");
        }
        if(clockwise) {
            for(int i=0; i<nTimes%4; i++){
                handledComponent.rightRotate();
            }
        }
        else {
            for(int i=0; i<nTimes%4; i++){
                handledComponent.leftRotate();
            }
        }
    }

    @Override
    public void checkCardPile(Player player, int index) throws Exception {
        ShipComponent handledComponent= player.getHandledComponent();
        ShipBoard shipBoard= player.getShipBoard();
        if(handledComponent!=null){
            throw new Exception("You can't check the card pile while handling a component");
        }
        PileDeck pileDeck = player.getGame().getPileDeck(index);
        if(shipBoard.getComponentCoordinates(player.getLastHandledComponent())!=null){
            player.getLastHandledComponent().weld();
        }
        pileDeck.showAllCards(player);
    }

    @Override
    public void moveHourglass(Player player) throws Exception {
        HourGlass timer = game.getFlightBoard().getHourGlass();
        FlightBoard flightBoard = game.getFlightBoard();
        if(player == null){
            if(flightBoard.getHourGlassPosition() == flightBoard.getNumHourGlassPositions()-1){
                throw new Exception("HourGlass at the end, starting the ship checking phase");
            }
            else{
                return;
            }
        }
        boolean canMove = flightBoard.getFlightBoardPositions().containsValue(player.getRocket());
        if((flightBoard.getHourGlassPosition()==flightBoard.getNumHourGlassPositions()-2 && !canMove) ||
                !timer.isExpired()){
            throw new Exception("You can't move the hourglass");
        }
        flightBoard.moveHourGlass();
    }

    @Override
    public void finishAssembling(Player player, int position) throws Exception {
        Rocket rocket = player.getRocket();
        FlightBoard flightBoard = game.getFlightBoard();

        if(flightBoard.getFlightBoardPositions().containsValue(rocket)){
            throw new Exception("Rocket already placed");
        }
        try {
            flightBoard.initRocketPositions(rocket, position);
        } catch (Exception e) {
            throw new Exception("Invalid position");
        }
        System.out.println(flightBoard.getRockets() + "\nsono "+ flightBoard.getRockets().size()+ " players:"+ this.game.getPlayers().size());
        if(flightBoard.getRockets().size()==this.game.getPlayers().size()){
            this.game.finishAssembling();
        }
//        if(flightBoard.getFlightBoardPositions().keySet().size() == this.game.getPlayers().size()){
//            this.finishAssembling();
//        }
    }

    @Override
    public void finishAssembling() throws Exception {
        FlightBoard flightBoard = game.getFlightBoard();
        game.getPlayers().stream()
                .map(Player::getRocket)
                .filter(r -> !flightBoard.getFlightBoardPositions().containsValue(r))
                .forEach(flightBoard::initRocketPositions);
        this.game.setCurrentPlayer(flightBoard.getFirstRocket().getPlayer());
        System.out.println("Assembling finished, going to ship checking");
        this.game.setState(this.game.getStatesMap().get("SHIP_CHECKING"));
        if (game.getGameLevel() == 1) {
            // Volo di prova: usa il deck originale (già mischiato)
            // Non fare nulla, il deck è già pronto
        } else {
            // Volo normale: combina le pile
            this.game.setDeck(new Deck(game.getPileCards(), game));
        }
        this.game.getDeck().shuffle();

        game.startChecking();
    }


    @Override
    public void startChecking() throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeComponent(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void endChecking() throws Exception {
        throw new Exception("Invalid action!");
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