package it.polimi.ingsw.is25am09.Game;

import it.polimi.ingsw.is25am09.Boards.*;
import it.polimi.ingsw.is25am09.Cards.CardsObject.*;
import it.polimi.ingsw.is25am09.Cards.Deck;
import it.polimi.ingsw.is25am09.Cards.PileDeck;
import it.polimi.ingsw.is25am09.PhysicalComponents.*;
import it.polimi.ingsw.is25am09.PhysicalComponents.Exceptions.HourGlassExpiredException;
import it.polimi.ingsw.is25am09.Player.*;
import it.polimi.ingsw.is25am09.ShipComponents.*;

public class AssemblingState implements State {
    private final Game game;
    // CONSTRUCTOR
    public AssemblingState(Game game) {
        this.game = game;
    }

    // IN EVERY STATE
    @Override
    public void quitGame(Player player) throws Exception{
        if(player != this.game.getCurrentPlayer()){
            throw new Exception("Invalid action!");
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
        ShipComponent handledComponent= player.getHandledComponent();
        if(handledComponent != null && !(player.getHandledComponent() instanceof CentralCabinComponent)){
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
        if(player.getHandledComponent() != null && !(player.getHandledComponent() instanceof CentralCabinComponent)){
            assemblingBoard.placeComponent(player.getHandledComponent());
            player.setHandledComponent(null);
        }else throw new Exception("No handled component that are not the central cabin to throw");
    }

    @Override
    public void throwComponent(Player player, int gridX, int gridY) throws Exception {
        AssemblingBoard assemblingBoard= game.getAssemblingBoard();
        if(player.getHandledComponent() != null  && !(player.getHandledComponent() instanceof CentralCabinComponent)){
            try{
                assemblingBoard.placeComponent(player.getHandledComponent(), gridX, gridY);
            } catch (Exception e) {
                throw new Exception("There is already a component in this position");
            }
            player.setHandledComponent(null);
        }else throw new Exception("Select a component different from the central cabin from the grid first!");
    }

    @Override
    public void pickComponent(Player player, int gridX, int gridY) throws Exception {
        AssemblingBoard assemblingBoard= game.getAssemblingBoard();
        ShipBoard shipBoard= player.getShipBoard();
        if(gridX<0 || gridY<0 || gridX > 12 || gridY > 11){
            throw new Exception("Invalid coordinates");
        }
        try{
            player.setHandledComponent(assemblingBoard.pickComponent(gridX, gridY));
        } catch (Exception e) {
            throw new Exception("No more components to flip");
        }
        if(shipBoard.getComponentCoordinates(player.getLastHandledComponent())!=null){
            player.getLastHandledComponent().weld();
        }
    }

    @Override
    public void pickComponentFromShipBoard(Player player, int x, int y) throws Exception {
        ShipBoard shipBoard= player.getShipBoard();
        if(player.getHandledComponent()!=null){
            throw new Exception("You already have a handled component");
        }
        if(!shipBoard.isUsableCoordinates(x,y)){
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
            throw new Exception("You already have a handled component");
        }
        if(index!= 1 && index!= 2){
            throw new Exception("Invalid index");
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
        if(!shipBoard.isUsableCoordinates(x,y)){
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
        if(!shipBoard.isUsableCoordinates(x,y)){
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
    public void checkCardPile(Player player, PileDeck pileDeck) throws Exception {
        ShipComponent handledComponent= player.getHandledComponent();
        ShipBoard shipBoard= player.getShipBoard();
        if(handledComponent!=null){
            throw new Exception("You can't check the card pile while handling a component");
        }
        if(shipBoard.getComponentCoordinates(player.getLastHandledComponent())!=null){
            player.getLastHandledComponent().weld();
        }
        pileDeck.showAllCards(player);
    }

    @Override
    public void moveHourglass(Player player) throws Exception {
        HourGlass timer = game.getFlightBoard().getHourGlass();
        FlightBoard flightBoard = game.getFlightBoard();
        Boolean canMove = flightBoard.getFlightBoardPositions().containsValue(player.getRocket());
        try{
            timer.remainingTime();
        } catch (HourGlassExpiredException e){
            try {
                if(flightBoard.getHourGlassPosition()==flightBoard.getNumHourGlassPositions()-1 && !canMove){
                    throw new Exception("You can't move the hourglass");
                }
                flightBoard.moveHourGlass();
            } catch (Exception ex) {
                game.getPlayers().stream()
                        .map(Player::getRocket)
                        .filter(r -> !flightBoard.getFlightBoardPositions().containsValue(r))
                        .forEach(flightBoard::initRocketPositions);
                this.game.setCurrentPlayer(flightBoard.getFirstRocket().getPlayer());
                this.game.setState(this.game.getStatesMap().get("SHIP_CHECKING"));
                this.game.setDeck(new Deck(game.getPileCards(), game));
                this.game.getDeck().shuffle();
            }
            // se ultima posizione
            // SCATTA TIMER
            // DA MODIFICARE QUESTIONE TIMER SCADUTO
            if(flightBoard.getHourGlassPosition()==flightBoard.getNumHourGlassPositions()){
//                wait(timer.remainingTime()* 1000L);
                game.getPlayers().stream()
                        .map(Player::getRocket)
                        .filter(r -> !flightBoard.getFlightBoardPositions().containsValue(r))
                        .forEach(flightBoard::initRocketPositions);
                this.game.setCurrentPlayer(flightBoard.getFirstRocket().getPlayer());
                this.game.setState(this.game.getStatesMap().get("SHIP_CHECKING"));
                this.game.setDeck(new Deck(game.getPileCards(), game));
                this.game.getDeck().shuffle();
            }
        }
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
    }

    @Override
    public void startChecking(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeComponent(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void endChecking(Player player) throws Exception {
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
    public void acceptEnginePower(int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineEnginePower(int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineFirePower(int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptFirePower(int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptPaymentAndReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeAstro(int x, int y) throws Exception {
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
    public void removeResources(int x, int y, ResourceType resourceType, int quantity) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void choosePlanet(Player player, Planet planet) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeRare(int x, int y, int quantity) throws Exception {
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
