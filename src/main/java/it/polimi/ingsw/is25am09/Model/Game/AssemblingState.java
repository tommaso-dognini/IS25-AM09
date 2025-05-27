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
 * The {@code AssemblingState} class represents the state of the game in which players are assembling their ships.
 * <p>
 * This state allows players to perform actions related to ship assembly, such as picking, placing, rotating, booking, and discarding ship components.
 * Actions not related to assembling (e.g., resource management, effect application, or ship checking) are not permitted and will throw exceptions if attempted.
 * <p>
 * The class implements the {@link State} interface and delegates game logic to the {@link Game} instance provided at construction.
 *
 * <ul>
 *   <li>Allows players to manipulate ship components on their ship board and the assembling board.</li>
 *   <li>Handles booking, picking, placing, rotating, and discarding components.</li>
 *   <li>Transitions to the next game state when all players have finished assembling.</li>
 *   <li>Rejects actions not valid during the assembling phase by throwing exceptions.</li>
 * </ul>
 *
 * @see State
 * @see Game
 * @see it.polimi.ingsw.is25am09.Model.Boards.AssemblingBoard
 * @see it.polimi.ingsw.is25am09.Model.Boards.ShipBoard
 * @see it.polimi.ingsw.is25am09.Model.Player.Player
 */
public class AssemblingState implements State {
    private final Game game;

    /**
     * Constructor for the AssemblingState.
     *
     * @param game The game associated with this state
     */
    public AssemblingState(Game game) {
        this.game = game;
    }

    /**
     * Allows a player to quit the game.
     *
     * @param player The player trying to quit
     * @throws Exception If the player is not the current player
     */
    @Override
    public void quitGame(Player player) throws Exception{
        this.game.gameQuitGame(player);
    }

    /**
     * Leaves the game for a specific player.
     * Not valid in this state.
     *
     * @param player The player trying to leave
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void leaveGame(Player player) throws Exception{
        throw new Exception("Invalid action!");
    }

    /**
     * Continues the game for a specific player.
     * Not valid in this state.
     *
     * @param player The player trying to continue the game
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void continueGame(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Adds a player to the game.
     * Not valid in this state.
     *
     * @param name The name of the player to add
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void addPlayer(String name) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Starts the game.
     * Not valid in this state.
     *
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void startGame() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Books a component for later use.
     * The player can book up to 2 components.
     *
     * @param player The player booking the component
     * @throws Exception If no component is handled, if it's a central cabin, or if the booking pile is full
     */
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

    /**
     * Places the currently handled component on the player's ship at specified coordinates.
     *
     * @param player The player placing the component
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception If the coordinates are invalid or not usable
     */
    @Override
    public void placeComponent(Player player, int x, int y) throws Exception {
        ShipBoard shipBoard= player.getShipBoard();
        if(shipBoard.isUsableCoordinates(x,y) && x>0 && y>0){
            shipBoard.placeComponent(player.getHandledComponent(), x, y);
            player.setLastHandledComponent();
        }else throw new Exception("Invalid coordinates");
    }

    /**
     * Picks a random unflipped component from the assembling board.
     * If the player already has a component in hand, it is thrown away first.
     *
     * @param player The player picking the component
     * @throws Exception If there are no more components to flip
     */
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

    /**
     * Discards the currently handled component back to the assembling board.
     * The component cannot be the central cabin.
     *
     * @param player The player throwing the component
     * @throws Exception If there is no handled component or it's the central cabin
     */
    @Override
    public void throwComponent(Player player) throws Exception {
        AssemblingBoard assemblingBoard= game.getAssemblingBoard();
        if(player.getHandledComponent() != null && player.getHandledComponent().getColor()==null){
            assemblingBoard.placeComponent(player.getHandledComponent());
            player.setHandledComponent(null);
        }else throw new Exception("No handled component that are not the central cabin to throw");
    }

    /**
     * Discards the currently handled component to a specific position on the assembling board.
     * If the position is invalid, it falls back to throwing it to a random position.
     *
     * @param player The player throwing the component
     * @param gridX The x-coordinate on the grid
     * @param gridY The y-coordinate on the grid
     * @throws Exception If there is no handled component, it's the central cabin, or the position is invalid
     */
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

    /**
     * Picks a component from the assembling board at specific coordinates.
     *
     * @param player The player picking the component
     * @param gridX The x-coordinate on the grid
     * @param gridY The y-coordinate on the grid
     * @throws Exception If the player already has a component in hand or the coordinates are invalid
     */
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

    /**
     * Picks a component from the player's ship board at specific coordinates.
     * The component cannot be welded.
     *
     * @param player The player picking the component
     * @param x The x-coordinate on the ship board
     * @param y The y-coordinate on the ship board
     * @throws Exception If the player already has a component in hand, coordinates are invalid, or component is welded
     */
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

    /**
     * Picks a component from the player's booked components pile.
     *
     * @param player The player picking the component
     * @param index The index of the booked component (1 or 2)
     * @throws Exception If the player already has a component in hand, index is invalid, or no component at index
     */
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

    /**
     * Rotates a component on the ship board multiple times.
     * The component cannot be welded.
     *
     * @param player The player rotating the component
     * @param x The x-coordinate on the ship board
     * @param y The y-coordinate on the ship board
     * @param nTimes Number of rotations to perform
     * @param clockwise Whether to rotate clockwise (true) or counter-clockwise (false)
     * @throws Exception If player has a component in hand, coordinates are invalid, or component is welded
     */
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

    /**
     * Rotates a component on the ship board once.
     * The component cannot be welded.
     *
     * @param player The player rotating the component
     * @param x The x-coordinate on the ship board
     * @param y The y-coordinate on the ship board
     * @param clockwise Whether to rotate clockwise (true) or counter-clockwise (false)
     * @throws Exception If player has a component in hand, coordinates are invalid, or component is welded
     */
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

    /**
     * Rotates the currently handled component once.
     *
     * @param player The player rotating the component
     * @param clockwise Whether to rotate clockwise (true) or counter-clockwise (false)
     * @throws Exception If the player has no component in hand
     */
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

    /**
     * Rotates the currently handled component multiple times.
     *
     * @param player The player rotating the component
     * @param nTimes Number of rotations to perform
     * @param clockwise Whether to rotate clockwise (true) or counter-clockwise (false)
     * @throws Exception If the player has no component in hand
     */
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

    /**
     * Checks the card pile at the specified index.
     * The player cannot have a component in hand.
     *
     * @param player The player checking the card pile
     * @param index The index of the card pile to check
     * @throws Exception If the player has a component in hand
     */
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

    /**
     * Moves the hourglass forward.
     * Can only be done if the hourglass has expired and the player's rocket is on the flight board,
     * or if the hourglass is not at the final position.
     *
     * @param player The player moving the hourglass
     * @throws Exception If the hourglass cannot be moved
     */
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

    /**
     * Finishes the assembling phase for a player and places their rocket on the flight board.
     *
     * @param player The player finishing assembling
     * @param position The position on the flight board to place the rocket
     * @throws Exception If the rocket is already placed or the position is invalid
     */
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

    /**
     * Finishes the assembling phase for all players and transitions to the ship checking state.
     * This occurs when the hourglass reaches its final position.
     *
     * @throws Exception If the hourglass has not reached its final position
     */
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
        this.game.setDeck(new Deck(game.getPileCards(), game));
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