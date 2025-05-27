package it.polimi.ingsw.is25am09.Model.Cards;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.*;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Abstract base class for all cards in the game.
 * <p>
 * Manages common properties, state, player interactions, and utility methods for card logic.
 * Subclasses must implement card-specific details via abstract methods.
 *
 * @see it.polimi.ingsw.is25am09.Model.Game.Game
 * @see it.polimi.ingsw.is25am09.Model.Player.Player
 */

/* CONTROLLI SOLO SU FUNZIONI ESPOSTE NELL'INTERFACCIA, LE ALTRE NO.
OGNI VOLTA CHE PASSO AL GIOCATORE SUCCESSIVO DEVO RIMETTERE LO STATO A 0
state = 0 -> accept or decline enginepower
state = 1 -> accept or decline firepower
state = 2 -> sum firepower or enginepower
state = -1 -> activated/deactivated all. (Finished)
 */

public abstract class Card {
    protected final String name;
    protected final int dayToUse;
    protected final boolean usableOnce;
    protected boolean used;
    protected List<Player> usedBy;
    protected Game game;
    protected List<ShipComponent> fireOrCannonList;
    protected double fireOrCannonPower;
    protected int precState;
    protected final int level;
    protected Runnable postBatteryRemovalAction = null;
    protected String imagePath;

    /**
     * Returns the list of coordinates for active cannons or engines.
     * @return list of coordinates
     */
    public List<int []> getFireOrCannonCoordinates() {
        List<int []> coordinates = new ArrayList<>();
        for (ShipComponent component : fireOrCannonList) {
            try {
                coordinates.add(this.game.getCurrentPlayer().getShipBoard().getComponentCoordinates(component));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return coordinates;
    }

    /**
     * Card constructor.
     * @param name card name
     * @param dayToUse day of use
     * @param usableOnce true if the card can be used only once
     * @param game game instance
     * @param level card level
     * @param path image path
     */
    public Card(String name, int dayToUse, boolean usableOnce, Game game, int level, String path) {
        this.name = name;
        this.dayToUse = dayToUse;
        this.usableOnce = usableOnce;
        this.game = game;
        this.used = false;
        this.usedBy = new ArrayList<>();
        this.fireOrCannonList = new ArrayList<>();
        this.fireOrCannonPower = 0;
        this.precState = 0;
        this.level = level;
        this.imagePath = path;
    }

    /**
     * Returns the card level.
     * @return level
     */
    public int getLevel() {
        return level;
    }

    /**
     * Stops the effect of the card. Override if needed.
     * @param player player
     * @throws Exception if the action is invalid
     */
    public void stopEffect(Player player) throws Exception {

    }

    /**
     * Returns the image path of the card.
     * @return image path
     */
    public String getImageUrl(){
        return this.imagePath;
    }

    /**
     * Returns the game instance.
     * @return game
     */
    public Game getGame() {
        return game;
    }

    /**
     * Returns the card name.
     * @return name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the day of use for the card.
     * @return day
     */
    public int getDayToUse() {
        return dayToUse;
    }

    /**
     * Returns true if the card can be used only once.
     * @return true if usable once
     */
    public boolean getUsableOnce() {
        return usableOnce;
    }

    /**
     * Returns true if the card has already been used.
     * @return true if used
     */
    public boolean getUsed() {
        return used;
    }

    /**
     * Returns the list of players who have used the card.
     * @return list of players
     */
    public List<Player> getUsedBy() {
        return usedBy;
    }

    /**
     * Sets the card as used.
     */
    public void setUsed() {
        this.used = true;
    }

    /**
     * Sets the list of players who have used the card.
     * @param usedBy list of players
     */
    public void setUsedBy(List<Player> usedBy) {
        this.usedBy = usedBy;
    }

    /**
     * Applies the alien bonus to the player.
     * @param player player
     * @param alien alien type
     * @return bonus value
     * @throws Exception if error
     */
    public int applyAlienBonus(Player player, InhabitantsType alien) throws Exception {
        ShipBoard board = player.getShipBoard();

        // Get all the coordinates of the cabins
        List<int[]> cabinCoords = board.getAllCoordinates(ShipComponentType.CABIN);

        boolean bonusFire = false;
        boolean bonusEngine = false;

        // Check if there are any aliens in the cabins
        for (int[] coord : cabinCoords) {
            ShipComponent cabin = board.getComponent(coord[0], coord[1]);
            List<InhabitantsType> inhabitants = cabin.getInhabitants();
            if (!inhabitants.isEmpty()) {
                // Check if there are any purple or brown aliens
                for (InhabitantsType inhabitant : inhabitants) {
                    if (inhabitant == InhabitantsType.PURPLE_ALIEN) {
                        bonusFire = true;
                    }
                    if (inhabitant == InhabitantsType.BROWN_ALIEN) {
                        bonusEngine = true;
                    }
                }
            }
        }

        if (alien == InhabitantsType.PURPLE_ALIEN) {
            if (bonusFire) {
                return 2;
            }
        }

        if (alien == InhabitantsType.BROWN_ALIEN) {
            if (bonusEngine) {
                return 2;
            }
        }
        return 0;
    }


    /**
     * Accepts the card (default: no action).
     * @param player player
     * @throws Exception if error
     */
    public void accept(Player player) throws Exception {
        return;
    }

    /**
     * Declines the card (default: no action).
     * @param player player
     * @throws Exception if error
     */
    public void decline(Player player) throws Exception {
        return;
    }

    /**
     * Returns the map of planets associated with players.
     * @return planet-player map
     */
    public Map<Planet, Player> getPlanetsMap() {
        return null;
    }

    /**
     * Returns the player occupying the planet.
     * @param planet planet
     * @return player
     */
    public Player isBusy(Planet planet) {
        return null;
    }

    /**
     * Finds the player (default: no action).
     */
    public void findPlayer() {
        return;
    }

    /**
     * Applies a penalty to the player.
     * @param player player
     * @throws Exception if error
     */
    public void applyPenalty(Player player) throws Exception {
        return;
    }

    /**
     * Applies a line penalty.
     * @param penaltyLine penalty line
     * @throws Exception if error
     */
    public void applyCardPenalty(int penaltyLine) throws Exception {

    }

    /**
     * Returns the war zone lines associated with the card.
     * @return array of war zone lines
     */
    public WarZoneLine[] getWarZoneLines() {
        return null;
    }

    /**
     * Adds fire power value to the player.
     * @param player player
     * @param value value
     * @throws Exception if error
     */
    public void addFirePowerValue(Player player, double value) throws Exception {

    }

    /**
     * Adds engine power value to the player.
     * @param player player
     * @param value value
     * @throws Exception if error
     */
    public void addEnginePowerValue(Player player, int value) throws Exception {

    }

    /**
     * Adds cosmic credits to the player.
     * @param player player
     * @throws Exception if error
     */
    public void addCosmicCredits(Player player) throws Exception {

    }

    /**
     * Returns the penalty lines associated with the card.
     * @return array of penalty lines
     */
    public PenaltyLine[] getPenaltyLines(){
        return null;
    }

    /**
     * Returns the penalty line.
     * @return penalty line
     */
    public int getPenaltyLine() {
        return 0;
    }

    /**
     * Returns the penalty values.
     * @return array of penalty values
     */
    public int[] getPenaltyValues() {
        return null;
    }

    /**
     * Returns the fire power of the card.
     * @return fire power
     */
    public int getFirePower() {
        return 0;
    }

    /**
     * Finds the player with the minimum fire power.
     * @return player
     * @throws Exception if error
     */
    protected Player findPlayerWithMinFirepower() throws Exception {
        return null;
    }

    /**
     * Finds the player with the minimum engine power.
     * @return player
     * @throws Exception if error
     */
    protected Player findPlayerWithMinEnginePower() throws Exception {
        return null;
    }

    /**
     * Sets the list of active cannons or engines.
     * @param fireOrCannonList list of components
     */
    public void setFireOrCannonList(List<ShipComponent> fireOrCannonList) {
        this.fireOrCannonList = fireOrCannonList;
    }

    /**
     * Resets the fire/engine power and list.
     */
    public void resetFireOrEngine() {
        this.fireOrCannonPower = 0;
        this.fireOrCannonList = null;
    }

    /**
     * Increases the fire/engine power.
     * @param value value to add
     */
    public void increaseFireOrEngine(double value) {
        this.fireOrCannonPower += value;
    }

    /**
     * Returns the list of coordinates for active cannons/engines (private).
     * @return list of coordinates
     */
    private List<int[]> fireOrCannonListCoordinates(){
        List<int[]> coordinates = new ArrayList<>();
        for (ShipComponent component : fireOrCannonList) {
            try {
                coordinates.add(this.game.getCurrentPlayer().getShipBoard().getComponentCoordinates(component));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return coordinates;
    }

    /**
     * Accepts the fire power for the selected component.
     * @param x x coordinate
     * @param y y coordinate
     * @param player player
     * @throws Exception if error or invalid action
     */
    public void acceptFirePower(int x, int y, Player player) throws Exception {
        if (this.getGame().getInternalState() != 1 || this.game.getStatesMap().get("ACTIVATE") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != this.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player is not the current player");
        }
        ShipComponent selected;
        try {
            selected = this.getGame().getCurrentPlayer().getShipBoard().getComponent(x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }

        if (selected == null || !fireOrCannonList.contains(selected)) {
            throw new Exception("The cannon has already been used or the component is not a cannon.");
        }

        if (this.getGame().getCurrentPlayer().getShipBoard().getTotalBattery() <= 0) {
            throw new Exception("You don't have enough batteries to activate the cannon.");
        }

        Side side = selected.getPointing();
        double totalFirePower = 0;
        System.out.println("Cannone attivato!");
        this.game.sendConfirmMessage(player.getName(), "Cannon activated! Actual cannon power: " + this.fireOrCannonPower);
        if (side == Side.NORTH) {
            totalFirePower += 2;
        } else {
            totalFirePower += 1;
        }

        fireOrCannonList.remove(selected);
        this.sendCoordinatesUpdate(player, "double_cannons", fireOrCannonListCoordinates());
        this.increaseFireOrEngine(totalFirePower);
        this.postBatteryRemovalAction = () -> {
            try {
                if (this.fireOrCannonList.isEmpty()) {
                    if (Objects.equals(this.getName(), "WarZone")) {
                        this.game.getCurrentCard().addFirePowerValue(
                                this.game.getCurrentPlayer(), this.getFireOrCannonPower());
                        List<Player> turnList = this.game.getPlayerRankingBeforeDrawing();
                        if (turnList.isEmpty()) {
                            this.getGame().setInternalState(-1);
                            this.game.setState(this.game.getStatesMap().get("TURN"));
                            this.game.getCurrentCard().applyEffectCard();
                        } else {
                            this.game.setCurrentPlayer(turnList.getFirst());
                            turnList.removeFirst();
                            this.game.setPlayerRankingBeforeDrawing(turnList);
                            this.game.setInternalState(0);
                            this.resetFireOrEngine();
                            this.firePower(this.game.getCurrentPlayer());
                        }
                    } else {
                        this.getGame().setInternalState(-1);
                        this.game.setState(this.game.getStatesMap().get("TURN"));
                        this.game.getCurrentCard().applyEffectCard();
                    }
                }
            } catch(Exception e) {
                try {
                    throw new Exception(e);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }
        };
        this.activate();
    }

    /**
     * Rejects fire power for the selected component.
     * @param x x coordinate
     * @param y y coordinate
     * @param player player
     * @throws Exception if error or invalid action
     */
    public void declineFirePower(int x, int y, Player player) throws Exception {
        if (this.getGame().getInternalState() != 1 || this.game.getStatesMap().get("ACTIVATE") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        if (player != this.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player is not the current player");
        }
        ShipComponent selected;
        double totalFirePower = 0;
        try {
            selected = this.getGame().getCurrentPlayer().getShipBoard().getComponent(x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }

        if (selected == null || !fireOrCannonList.contains(selected)) {
            throw new Exception("The cannon has already been used or the component is not a cannon.");
        }

        if (this.getGame().getCurrentPlayer().getShipBoard().getTotalBattery() <= 0) {
            throw new Exception("You don't have enough batteries to activate the cannon.");
        }

        Side side = selected.getPointing();

        if (side == Side.NORTH) {
            totalFirePower += 1;
        } else {
            totalFirePower += 0.5;
        }

        fireOrCannonList.remove(selected);
        this.sendCoordinatesUpdate(player, "double_cannons", fireOrCannonListCoordinates());
        this.increaseFireOrEngine(totalFirePower);
        this.game.sendConfirmMessage(player.getName(), "Cannon not activated. Actual cannon power: " + this.fireOrCannonPower);
        if (this.fireOrCannonList.isEmpty())
        {
            if(Objects.equals(this.getName(), "WarZone")) {
                this.game.getCurrentCard().addFirePowerValue(this.game.getCurrentPlayer(), this.getFireOrCannonPower());
                List<Player> turnList = this.game.getPlayerRankingBeforeDrawing();
                if (turnList.isEmpty()) {
                    this.getGame().setInternalState(-1);
                    this.game.setState(this.game.getStatesMap().get("TURN"));
                    this.game.getCurrentCard().applyEffectCard();
                } else {
                    this.game.setCurrentPlayer(turnList.getFirst());
                    turnList.removeFirst();
                    this.game.setPlayerRankingBeforeDrawing(turnList);
                    this.game.setInternalState(0);
                    this.resetFireOrEngine();
                    this.firePower(this.game.getCurrentPlayer());
                }
            }
            else {
                this.getGame().setInternalState(-1);
                this.game.setState(this.game.getStatesMap().get("TURN"));
                this.game.getCurrentCard().applyEffectCard();
            }
        }
    }

    /**
     * Accepts engine power for the selected component.
     * @param x x coordinate
     * @param y y coordinate
     * @param player player
     * @throws Exception if error or invalid action
     */
    public void acceptEnginePower(int x, int y, Player player) throws Exception {
        if (this.getGame().getInternalState() != 0 || this.game.getStatesMap().get("ACTIVATE") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        if (player != this.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player is not the current player");
        }
        ShipComponent selected;
        try {
            selected = this.getGame().getCurrentPlayer().getShipBoard().getComponent(x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }

        if (selected == null || !fireOrCannonList.contains(selected)) {
            throw new Exception("The engine has already been used or the component is not an engine.");
        }

        if (this.getGame().getCurrentPlayer().getShipBoard().getTotalBattery() <= 0) {
            throw new Exception("You don't have enough batteries to activate the engine.");
        }

        fireOrCannonList.remove(selected);
        this.sendCoordinatesUpdate(player, "double_engines", fireOrCannonListCoordinates());
        System.out.println("Motore attivato!");
        this.game.sendConfirmMessage(player.getName(), "Engine activated! Actual engine power: " + this.fireOrCannonPower);
        this.increaseFireOrEngine(1);
        this.postBatteryRemovalAction = () -> {
            try {
                if (this.fireOrCannonList.isEmpty()) {
                    if (Objects.equals(this.getName(), "WarZone")) {
                        this.game.getCurrentCard().addEnginePowerValue(
                                this.game.getCurrentPlayer(), (int) this.getFireOrCannonPower());
                        List<Player> turnList = this.game.getPlayerRankingBeforeDrawing();
                        if (turnList.isEmpty()) {
                            this.getGame().setInternalState(-1);
                            this.game.setState(this.game.getStatesMap().get("TURN"));
                            this.game.getCurrentCard().applyEffectCard();
                        } else {
                            this.game.setCurrentPlayer(turnList.getFirst());
                            turnList.removeFirst();
                            this.game.setPlayerRankingBeforeDrawing(turnList);
                            this.game.setInternalState(0);
                            this.resetFireOrEngine();
                            this.enginePower(this.game.getCurrentPlayer());
                        }
                    } else {
                        this.getGame().setInternalState(-1);
                        this.game.setState(this.game.getStatesMap().get("TURN"));
                        this.game.getCurrentCard().applyEffectCard();
                    }
                }
            } catch (Exception e) {
                try {
                    throw new Exception(e);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }
        };
        this.activate();
    }

    /**
     * Rejects engine power for the selected component.
     * @param x x coordinate
     * @param y y coordinate
     * @param player player
     * @throws Exception if error or invalid action
     */
    public void declineEnginePower(int x, int y, Player player) throws Exception {
        if (this.getGame().getInternalState() != 0 || this.game.getStatesMap().get("ACTIVATE") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        if (player != this.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player is not the current player");
        }
        ShipComponent selected;
        try {
            selected = this.getGame().getCurrentPlayer().getShipBoard().getComponent(x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }

        if (selected == null || !fireOrCannonList.contains(selected)) {
            throw new Exception("The engine has already been used or the component is not an engine.");
        }

        if (this.getGame().getCurrentPlayer().getShipBoard().getTotalBattery() <= 0) {
            throw new Exception("You don't have enough batteries to activate the engine.");
        }

        fireOrCannonList.remove(selected);
        this.sendCoordinatesUpdate(player, "double_engines", fireOrCannonListCoordinates());
        this.game.sendConfirmMessage(player.getName(), "Engine not activated. Actual engine power: " + this.fireOrCannonPower);
        if (this.fireOrCannonList.isEmpty())
        {
            if(Objects.equals(this.getName(), "WarZone")) {
                this.game.getCurrentCard().addEnginePowerValue(this.game.getCurrentPlayer(), (int) this.getFireOrCannonPower());
                List<Player> turnList = this.game.getPlayerRankingBeforeDrawing();
                if (turnList.isEmpty()) {
                    this.getGame().setInternalState(-1);
                    this.game.setState(this.game.getStatesMap().get("TURN"));
                    this.game.getCurrentCard().applyEffectCard();
                } else {
                    this.game.setCurrentPlayer(turnList.getFirst());
                    turnList.removeFirst();
                    this.game.setPlayerRankingBeforeDrawing(turnList);
                    this.game.setInternalState(0);
                    this.resetFireOrEngine();
                    this.enginePower(this.game.getCurrentPlayer());
                }
            }
            else
            {
                this.getGame().setInternalState(-1);
                this.game.setState(this.game.getStatesMap().get("TURN"));
                this.game.getCurrentCard().applyEffectCard();
            }
        }
    }

    /**
     * Returns the current fire/engine power value.
     * @return power value
     */
    public double getFireOrCannonPower() {
        return fireOrCannonPower;
    }

    /**
     * Calculates the total fire power for the player.
     * @param player player
     * @throws Exception if error or invalid action
     */
    public void firePower(Player player) throws Exception {
        if (this.getGame().getInternalState() != 0 || this.game.getStatesMap().get("ACTIVATE") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }

        ShipBoard shipBoard = player.getShipBoard();
        double totalFirePower = 0;

        // Get all the coordinates of the engines
        List<int[]> cannonCoordinates = shipBoard.getAllCoordinates(ShipComponentType.CANNON);
        List<ShipComponent> doublecannon = new ArrayList<>();

        // For each cannon, check if it is a double engine and activate it
        for (int[] coord : cannonCoordinates) {
            // Get the cannon at the coordinate
            ShipComponent cannon = shipBoard.getComponent(coord[0], coord[1]);
            Side side = cannon.getPointing();

            // Check if the cannon is double
            if (cannon.isDouble()) {

                System.out.println("Trovato cannone doppio alla coordinata: " + coord[0] + ", " + coord[1] + ". Direzione: " + side);
                this.game.sendConfirmMessage(player.getName(), "Founded double cannon at coordinates: " + coord[0] + ", " + coord[1] + ". Direzione: " + side);

                doublecannon.add(shipBoard.getComponent(coord[0], coord[1]));
            } else {
                if (side == Side.NORTH) {
                    totalFirePower += 1;
                } else {
                    totalFirePower += 0.5;
                }
            }
        }

        try {
            totalFirePower += applyAlienBonus(player, InhabitantsType.PURPLE_ALIEN);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        this.setFireOrCannonList(doublecannon);
        this.increaseFireOrEngine(totalFirePower);

        this.sendCoordinatesUpdate(player, "double_cannons", fireOrCannonListCoordinates());

        // If there are no double cannons, set the internal state to -1
        if (this.fireOrCannonList.isEmpty()) {
            if(Objects.equals(this.getName(), "WarZone")) {
                this.game.getCurrentCard().addFirePowerValue(this.game.getCurrentPlayer(), this.getFireOrCannonPower());
                List<Player> turnList = this.game.getPlayerRankingBeforeDrawing();
                if (turnList.isEmpty()) {
                    this.getGame().setInternalState(-1);
                    this.game.setState(this.game.getStatesMap().get("TURN"));
                    this.game.getCurrentCard().applyEffectCard();
                } else {
                    this.game.setCurrentPlayer(turnList.getFirst());
                    turnList.removeFirst();
                    this.game.setPlayerRankingBeforeDrawing(turnList);
                    this.game.setInternalState(0);
                    this.resetFireOrEngine();
                    this.firePower(this.game.getCurrentPlayer());
                }
            }
            else
            {
                this.game.sendConfirmMessage(player.getName(), "No double cannon to activate");
                this.getGame().setInternalState(-1);
                this.game.setState(this.game.getStatesMap().get("TURN"));
                this.game.getCurrentCard().applyEffectCard();
            }
        }
        else {
            this.game.sendConfirmMessage(player.getName(), "Actual fire power: " + this.fireOrCannonPower + ". Go on with the activations");
            this.getGame().setInternalState(1);
        }
    }

    /**
     * Calculates the total engine power for the player.
     * @param player player
     * @throws Exception if error or invalid action
     */
    public void enginePower(Player player) throws Exception {
        if (this.getGame().getInternalState() != 0 || this.game.getStatesMap().get("ACTIVATE") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        ShipBoard shipBoard = player.getShipBoard();
        int totalEnginePower = 0;

        // Get all the coordinates of the engines
        List<int[]> engineCoordinates = shipBoard.getAllCoordinates(ShipComponentType.ENGINE);
        List<ShipComponent> doubleengine = new ArrayList<>();
        totalEnginePower += engineCoordinates.size();

        // For each engine, check if it is a double engine and activate it
        for (int[] coord : engineCoordinates) {
            // Get the engine at the coordinate
            ShipComponent engine = shipBoard.getComponent(coord[0], coord[1]);


            if (engine.isDouble()) {
                System.out.println("Trovato motore doppio alla coordinata: " + coord[0] + ", " + coord[1]);
                this.game.sendConfirmMessage(player.getName(),"Founded double engine at coordinates: " + coord[0] + ", " + coord[1]);
                doubleengine.add(shipBoard.getComponent(coord[0], coord[1]));
            }
        }

        try {
            totalEnginePower += applyAlienBonus(player, InhabitantsType.BROWN_ALIEN);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        this.setFireOrCannonList(doubleengine);
        this.increaseFireOrEngine(totalEnginePower);

        this.sendCoordinatesUpdate(player, "double_engines", fireOrCannonListCoordinates());

        // If there are no double engines, set the internal state to -1
        if (this.fireOrCannonList.isEmpty())
        {
            if(Objects.equals(this.getName(), "WarZone")) {
                this.game.getCurrentCard().addEnginePowerValue(this.game.getCurrentPlayer(), (int) this.getFireOrCannonPower());
                List<Player> turnList = this.game.getPlayerRankingBeforeDrawing();
                if (turnList.isEmpty()) {
                    this.getGame().setInternalState(-1);
                    this.game.setState(this.game.getStatesMap().get("TURN"));
                    this.game.getCurrentCard().applyEffectCard();
                } else {
                    this.game.setCurrentPlayer(turnList.getFirst());
                    turnList.removeFirst();
                    this.game.setPlayerRankingBeforeDrawing(turnList);
                    this.game.setInternalState(0);
                    this.resetFireOrEngine();
                    this.firePower(this.game.getCurrentPlayer());
                }
            }
            else
            {
                this.game.sendConfirmMessage(player.getName(), "No double engine to activate");
                this.getGame().setInternalState(-1);
                this.game.setState(this.game.getStatesMap().get("TURN"));
                this.game.getCurrentCard().applyEffectCard();
            }
        }
        else
        {
            this.game.sendConfirmMessage(player.getName(), "Actual engine power: " + this.fireOrCannonPower + ". Go on with the activations");
            this.getGame().setInternalState(0);
        }
    }

    /**
     * Finds the player with the least crew members.
     * @return player
     * @throws Exception if error
     */
    protected Player findPlayerWithMinCrew() throws Exception {
        return null;
    }

    /**
     * Returns the list of meteors associated with the card.
     * @return list of meteors
     */
    public List<Meteor> getMeteorsList() {
        return null;
    }

    /**
     * Adds a player to the defeated list.
     * @param player player
     */
    public void addDefeatedPlayer(Player player) {
        return;
    }

    /**
     * Returns the number of cosmic credits for the card.
     * @return number of cosmic credits
     */
    public int getNumCosmicCredits() {
        return 0;
    }

    /**
     * Indicates if the card is defeated.
     * @return true if defeated
     */
    public boolean getDefeated() {
        return false;
    }

    /**
     * Accepts the reward for the player.
     * @param player player
     * @throws Exception if error
     */
    public void acceptReward(Player player) throws Exception {
        return;
    }

    /**
     * Declines the reward for the player.
     * @param player player
     * @throws Exception if error
     */
    public void declineReward(Player player) throws Exception {
        return;
    }

    /**
     * Applies the result of an attack.
     * @param player player
     * @throws Exception if error
     */
    public void attackResult(Player player) throws Exception {
        return;
    }

    /**
     * Returns the number of crew members to remove.
     * @return number of members
     */
    public int getCrewNumberToRemove() {
        return 0;
    }

    /**
     * Returns the list of defeated players.
     * @return list of players
     */
    public List<Player> getDefeatedPlayers() {
        return null;
    }

    /**
     * Returns the number of crew members required.
     * @return number of members
     */
    public int getCrewNumberNeeded() {
        return 0;
    }

    /**
     * Returns the quantity of a resource.
     * @param resourceType resource type
     * @return quantity
     */
    public int getResourceQuantity(ResourceType resourceType) {
        return 0;
    }

    /**
     * Checks if the player meets the card requirements.
     * @param player player
     * @return true if requirements are met, false otherwise
     * @throws Exception if error
     */
    public boolean checkRequest(Player player) throws Exception {
        return false;
    }

    /**
     * Builds the ordered list of players.
     * @return list of players
     */
    protected List<Player> buildOrderedPlayers() {
        return null;
    }

    /**
     * Returns the price in crew members.
     * @return price
     */
    public int getPriceInCrew() {
        return 0;
    }

    /**
     * Accepts payment and reward for the player.
     * @param player player
     * @throws Exception if error
     */
    public void acceptPaymentAndReward(Player player) throws Exception {
        return;
    }

    /**
     * Returns the penalty points.
     * @return penalty points
     */
    public int getPenaltyPoints() {
        return 0;
    }

    /**
     * Returns the reward map.
     * @return reward map
     */
    public Map<ResourceType, Integer> getReward() {
        return null;
    }

    /**
     * Sets the card as defeated.
     * @param value true if defeated
     */
    public void setDefeated(boolean value) {
        return;
    }

    /**
     * Defeats the player.
     * @param player player
     * @throws Exception if error
     */
    public void defeat(Player player) throws Exception {

    }

    /**
     * Removes resources from the player.
     * @param player player
     * @throws Exception if error
     */
    public void loseResources(Player player) throws Exception {

    }

    /**
     * Removes rare resources from the component.
     * @param x x coordinate
     * @param y y coordinate
     * @param quantity quantity
     * @param player player
     * @throws Exception if error
     */
    public void removeRare(int x, int y, int quantity, Player player) throws Exception {

    }

    /**
     * Removes a crew member from the component.
     * @param x x coordinate
     * @param y y coordinate
     * @param player player
     * @throws Exception if error
     */
    public void removeAstro(int x, int y, Player player) throws Exception {

    }

    /**
     * Decreases the price in crew members.
     * @throws Exception if error
     */
    public void decreasePriceInCrew() throws Exception {

    }

    /**
     * Returns the list of shots associated with the card.
     * @return list of shots
     */
    public List<Shot> getShotsList() {
        return null;
    }

    /**
     * Removes batteries from the component.
     * @param remainingToRemove number of batteries
     * @param player player
     * @throws Exception if error
     */
    public void removeBattery(int remainingToRemove, Player player) throws Exception {

    }

    /**
     * Allows the player to choose a planet.
     * @param player player
     * @param planetIndex planet index
     * @throws Exception if error
     */
    public void choosePlanet(Player player, int planetIndex) throws Exception {

    }

    /**
     * Shows the selected planet.
     */
    public void showPlanet() {

    }

    /**
     * Sets the map of planets.
     * @param planetsMap planet-player map
     */
    public void setPlanetsMap(Map<Planet, Player> planetsMap) {

    }

    /**
     * Returns the number of penalty resources.
     * @return number of resources
     */
    public int getPenaltyResources() {
        return 0;
    }

    /**
     * Sets the card as defeated.
     */
    public void setDefeated() {

    }

    /**
     * Sets the reward map.
     * @param reward reward map
     */
    public void setReward(Map<ResourceType, Integer> reward) {

    }

    /**
     * Applies a penalty to the player.
     * @param player player
     * @param penalty penalty value
     * @param penaltyType penalty type
     * @throws Exception if error
     */
    public void applyPenalty(Player player, int penalty, PenaltyLine penaltyType) throws Exception {

    }

    /**
     * Defeats the player and updates the position.
     * @param player player
     * @param pos position
     * @throws Exception if error
     */
    public void defeated(Player player, int pos) throws Exception {

    }

    /**
     * Sets the direction of the shots.
     * @param value value
     */
    public void setShotsDirections(int value) {
        return;
    }

    /**
     * Returns the direction of the shots.
     * @param index index
     * @return direction value
     */
    public int getShotsDirections(int index) {
        return 0;
    }

    /**
     * Sets the validity of the shots.
     * @param value true if valid
     */
    public void setValidShots(boolean value) {
        return;
    }

    /**
     * Returns the validity of the shots.
     * @param index indice
     * @return true se valido
     */
    public boolean getValidShots(int index) {
        return false;
    }

    /**
     * Controlla le risorse disponibili nel gioco rispetto a quelle richieste.
     * @param resources mappa risorse
     */
    public void checkAvailableResources(Map<ResourceType, Integer> resources) {
        // Get the available resources in the game
        Map<ResourceType, Integer> available = this.getGame().getAvailableResources();

        // For each type of resource in the planet
        for (ResourceType type : resources.keySet()) {
            int currentQuantity = resources.get(type);

            // Get the maximum available quantity of the resource (default 0)
            int maxAvailable = available.getOrDefault(type, 0);

            // If the planet has more resources than the maximum available, set the quantity to the maximum available
            if (currentQuantity > maxAvailable) {
                resources.put(type, maxAvailable);
            }
        }
    }

    /**
     * Aggiunge risorse al componente.
     * @param x coordinata x
     * @param y coordinata y
     * @param resourceType tipo risorsa
     * @param quantity quantità
     * @param player giocatore
     * @throws Exception se errore
     */
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {

    }

    /**
     * Rimuove risorse dal componente.
     * @param x coordinata x
     * @param y coordinata y
     * @param resourceType tipo risorsa
     * @param quantity quantità
     * @param player giocatore
     * @throws Exception se errore
     */
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {

    }

    /**
     * Attiva lo scudo per il componente selezionato.
     * @param player giocatore
     * @param x coordinata x
     * @param y coordinata y
     * @throws Exception se errore
     */
    public void activateShield(Player player, int x, int y) throws Exception {
    }

    /**
     * Gestisce l'impatto di un piccolo meteorite.
     * @param player giocatore
     * @param attackedList lista componenti attaccati
     * @return componente colpito
     * @throws Exception se errore
     */
    public ShipComponent smallMeteor(Player player, List<ShipComponent> attackedList) throws Exception {
        return null;
    }

    /**
     * Gestisce l'impatto di un grande meteorite.
     * @param player giocatore
     * @param attackedList lista componenti attaccati
     * @return componente colpito
     * @throws Exception se errore
     */
    public ShipComponent bigMeteor(Player player, List<ShipComponent> attackedList) throws Exception {
        return null;
    }

    /**
     * Rimuove un componente dal giocatore.
     * @param player giocatore
     * @throws Exception se errore
     */
    public void removeComponent(Player player) throws Exception {
    }

    /**
     * Rimuove un componente dal giocatore in base all'indice del colpo.
     * @param player giocatore
     * @param shotIndex indice colpo
     * @throws Exception se errore
     */
    public void removeComponent(Player player, int shotIndex) throws Exception {

    }

    /**
     * Lancia il dado meteorite.
     * @param player giocatore
     * @param dice dado
     * @throws Exception se errore
     */
    public void rollMeteorDice(Player player, Dice dice) throws Exception {
    }

    /**
     * Attiva il doppio cannone per il componente selezionato.
     * @param player giocatore
     * @param x coordinata x
     * @param y coordinata y
     * @throws Exception se errore
     */
    public void activateDoubleCannon(Player player, int x, int y) throws Exception {
    }

    /**
     * Gestisce il colpo leggero.
     * @param player giocatore
     * @return componente colpito
     * @throws Exception se errore
     */
    public ShipComponent lightShot(Player player) throws Exception {
        return null;
    }

    /**
     * Gestisce il colpo leggero con indice.
     * @param player giocatore
     * @param shotIndex indice colpo
     * @return componente colpito
     * @throws Exception se errore
     */
    public ShipComponent lightShot(Player player, int shotIndex) throws Exception {
        return null;
    }

    /**
     * Lancia il dado colpo.
     * @param player giocatore
     * @param dice dado
     * @throws Exception se errore
     */
    public void rollShotDice(Player player, Dice dice) throws Exception {
    }

    /**
     * Lancia il dado colpo con indice.
     * @param player giocatore
     * @param shotIndex indice colpo
     * @param dice dado
     * @throws Exception se errore
     */
    public void rollShotDice(Player player, int shotIndex, Dice dice) throws Exception {

    }

    /**
     * Imposta il numero corretto di membri da rimuovere.
     * @param player giocatore
     * @throws Exception se errore
     */
    public void setProperNumberToRemove(Player player) throws Exception {
    }

    /**
     * Rimuove un abitante dal componente.
     * @param player giocatore
     * @param x coordinata x
     * @param y coordinata y
     * @throws Exception se errore
     */
    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
    }

    /**
     * Imposta il numero di membri da rimuovere.
     * @param remainingToRemove numero membri
     */
    public void setRemainingToRemove(int remainingToRemove) {
    }


    /**
     * Applica l'effetto della carta al giocatore.
     * @param player giocatore
     * @throws Exception se errore
     */
    public void applyEffect(Player player) throws Exception {

    }

    /**
     * Applica l'effetto della carta.
     * @throws Exception se errore
     */
    public void applyEffect() throws Exception {

    }

    /**
     * Rifiuta l'attivazione del doppio cannone.
     * @param player giocatore
     * @throws Exception se errore
     */
    public void declineDoubleCannon(Player player) throws Exception {
    }



    /**
     * Rimuove una batteria dal componente.
     * @param x coordinata x
     * @param y coordinata y
     * @param player giocatore
     * @throws Exception se errore
     */
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception{

    }

    /**
     * Rifiuta l'attivazione dello scudo.
     * @param player giocatore
     * @throws Exception se errore
     */
    public void declineShield(Player player) throws Exception {

    }

    /**
     * Attiva la rimozione di una batteria.
     * @throws Exception se errore
     */
    public void activate() throws Exception{
        List<ShipComponent> energysources;
        ShipBoard ownerShip = this.game.getCurrentPlayer().getShipBoard();
        energysources=ownerShip.getAllCoordinates(ShipComponentType.ENERGY_HOLDER).stream()
                .filter(x -> !ownerShip.isUsableCoordinates(x[0], x[1]))
                .map(x -> ownerShip.getComponent(x[0], x[1]))
                .filter(comp -> comp.getNumOfBatteries() > 0)
                .toList();

        List<int[]> coordinates = new ArrayList<>();
        if(energysources.isEmpty()){
            throw new Exception("No more batteries to remove");
        }
        else {
            for(ShipComponent comp : energysources){
                int[] coord;
                try {
                    coord = this.game.getCurrentPlayer().getShipBoard().getComponentCoordinates(comp);
                    coordinates.add(coord);
                } catch (Exception e) {
                    throw new Exception(e);
                }
                System.out.println("Magazzino batteria: " + coord[0] + ", " + coord[1]);
                this.game.sendConfirmMessage(this.game.getCurrentPlayer().getName(), " Battery holder: " + coord[0] + ", " + coord[1]);
            }
        }
        this.sendCoordinatesUpdate(this.game.getCurrentPlayer(), "battery_holder", coordinates);
        this.precState = game.getInternalState();
        this.game.setInternalState(-5);
        this.game.sendConfirmMessage(this.game.getCurrentPlayer().getName(), " Select a component to remove a battery from");
    }

    /**
     * Rimuove una batteria dal componente selezionato.
     * @param x coordinata x
     * @param y coordinata y
     * @param player giocatore
     * @throws Exception se errore
     */
    public void removeBattery(int x, int y, Player player) throws Exception {
        if (this.game.getInternalState() != -5)
        {
            throw new Exception("The game is not in the right state to remove a battery");
        }
        ShipComponent selected;
        if (player != this.game.getCurrentPlayer())
        {
            throw new Exception("The selected player is not the current player");
        }

        try {
            selected = this.game.getCurrentPlayer().getShipBoard().getComponent(x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }

        if (selected == null || selected.getType() != ShipComponentType.ENERGY_HOLDER) {
            throw new Exception("Cannot remove battery from a non-energy holder component");
        }

        try {
            selected.useBattery();
            this.game.updateShipBoard(player);
        } catch (Exception e) {
            throw new Exception(e);
        }
        player.getShipBoard().removeBattery();
        this.game.updateShipBoard(player);
        this.game.setInternalState(this.precState);

        // vengo dalle carte (non ho runnable e non ho -1)
        if(this.game.getInternalState() == -1){
            if (Objects.equals(this.name, "WarZone"))
            {
                WarZoneCard wz = (WarZoneCard) this;
                wz.rebuildListOfPlayers();
            }
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
        else if(this.game.getStatesMap().get("ACTIVATE") == this.game.getState()){
            // Esegue il callback per proseguire l'esecuzione del blocco if originario
            this.postBatteryRemovalAction.run();
            // Resetta il callback per evitare che venga eseguito nuovamente
            this.postBatteryRemovalAction = null;
        }
    }

    /**
     * Applica l'effetto della carta (default: nessuna azione).
     * @throws Exception se errore
     */
    public void applyEffectCard() throws Exception {
        return;
    }

    /**
     * Restituisce il primo giocatore sconfitto.
     * @return giocatore sconfitto
     */
    public Player getFirstDefeated(){
        return null;
    }

    /**
     * Ricostruisce la lista dei giocatori.
     */
    protected void rebuildListOfPlayers() {

    }

    /**
     * Restituisce il pianeta dato l'indice.
     * @param index indice
     * @return pianeta
     * @throws Exception se errore
     */
    public Planet getPlanetByIndex(int index) throws Exception {
        return null;
    }

    /**
     * Restituisce la risorsa più rara.
     * @return tipo risorsa
     */
    public ResourceType getRarest(){
        return null;
    }

    /**
     * Restituisce il numero di membri da rimuovere.
     * @return numero membri
     */
    public int getRemainingToRemove() {
        return 0;
    }

    /**
     * Imposta la risorsa più rara.
     * @param rarest tipo risorsa
     */
    public void setRarest(ResourceType rarest) {
        return;
    }

    /**
     * Imposta il prezzo in risorse.
     * @param priceInResources prezzo
     */
    public void setPriceInResources(int priceInResources){
        return;
    }

    /**
     * Restituisce il prezzo in risorse.
     * @return prezzo
     */
    public int getPriceInResources(){
        return 0;
    }

    /**
     * Imposta il prezzo in membri equipaggio.
     * @param priceInCrew prezzo
     * @return valore impostato
     */
    public int setPriceInCrew(int priceInCrew) {
        return 0;
    }

    /**
     * Restituisce la lista dei giocatori sconfitti per la partita.
     * @return lista giocatori
     */
    public List<Player> getDefeatedPlayersForGame() {
        return null;
    }

    /**
     * Restituisce il percorso dell'immagine della carta.
     * @return percorso immagine
     */
    public String getImagePath() {
        return imagePath;
    }

    /**
     * Returns the specific details of the card type for display purposes.
     * @return a string with type-specific details
     */
    public abstract String getTypeSpecificDetails();

    /**
     * Returns the card type as a string.
     * @return the card type
     */
    public abstract String getCardType();

    /**
     * Returns the card-specific parameters for model updates.
     * @return a map of card-specific parameters
     */
    public abstract Map<String, Object> getCardSpecificParameters();

    /**
     * Returns the common parameters of all cards.
     * @return a map of common parameters
     */
    public Map<String, Object> getCommonParameters() {
        Map<String, Object> common = new HashMap<>();
        common.put("day_to_use", getDayToUse());
        common.put("imageUrl", getImageUrl());
        // Parametri di stato iniziali comuni
        common.put("shots_direction", new ArrayList<>());
        common.put("shot_index", 0);
        return common;
    }

    /**
     * Returns all parameters of the card (common + specific).
     * @return a map of all parameters
     */
    public final Map<String, Object> getAllParameters() {
        Map<String, Object> allParams = getCommonParameters();
        allParams.putAll(getCardSpecificParameters());
        return allParams;
    }

    /**
     * Returns a map of all holds with their resources for the given player.
     * @param player the player
     * @return a map of coordinates to resource maps
     */
    public Map<String, Map<String, Integer>> ResourceMap(Player player)
    {
        Map<String, Map<String, Integer>> holdResourcesCount = new HashMap<>();
        ShipBoard board = player.getShipBoard();
        List<int[]> coordinates = board.getAllCoordinates(ShipComponentType.HOLD);

        for (int[] coord : coordinates) {
            ShipComponent hold = board.getComponent(coord[0], coord[1]);

            // Check if the hold has resources
            boolean hasResource = hold.getResourceMap().values().stream().anyMatch(v -> v > 0);

            // Add the hold to the list if it has resources
            if (hasResource) {
                // Usa stringa come chiave invece di int[]
                String coordKey = coord[0] + "," + coord[1];

                // Convert enum keys to string using toString()
                Map<String, Integer> resourceMapAsString = hold.getResourceMap().entrySet().stream()
                        .collect(Collectors.toMap(
                                entry -> entry.getKey().toString(),  // enum -> string
                                entry -> entry.getValue()            // mantieni il valore Integer
                        ));

                holdResourcesCount.put(coordKey, resourceMapAsString);
            }
        }

        return holdResourcesCount;
    }

    /**
     * Returns a map of all cabins with their crew for the given player.
     * @param player the player
     * @return a map of coordinates to crew lists
     */
    public Map<String, List<String>> CrewMap(Player player) {
        ShipBoard board = player.getShipBoard();
        List<int[]> cabinCoords = board.getAllCoordinates(ShipComponentType.CABIN);

        // Get the list of cabins with crew members
        Map<String, List<String>> cabinInhabitantsCount = new HashMap<>();
        for (int[] coord : cabinCoords) {
            ShipComponent cabin = board.getComponent(coord[0], coord[1]);
            if (!cabin.getInhabitants().isEmpty()) {
                // Usa stringa come chiave invece di int[]
                String coordKey = coord[0] + "," + coord[1];
                cabinInhabitantsCount.put(coordKey, cabin.getInhabitants().stream()
                        .map(c -> c.toString())
                        .collect(Collectors.toList()));
            }
        }
        return cabinInhabitantsCount;
    }

    /**
     * Returns the resource map for the current card.
     * @return a map of resource type to quantity
     */
    public Map<ResourceType, Integer> getResourceMap() {
        return null;
    }

    /**
     * Returns the resource map for the current card as a string-keyed map.
     * @return a map of resource type (as string) to quantity
     */
    public Map<String, Integer> CurrentCardResouceMap()
    {
        Map<String, Integer> resourceMapAsString = this.game.getCurrentCard().getResourceMap().entrySet().stream()
            .collect(Collectors.toMap(
                    entry -> entry.getKey().toString(),  // enum -> string
                    entry -> entry.getValue()            // mantieni il valore Integer
            ));

        return resourceMapAsString;
    }

    /**
     * Sends an update about the resources in the holds to the player.
     * @param player the player
     */
    public void sendResourcesUpdate(Player player) {
        GameUpdateMessage update = this.game.createUpdateWithBuilder(
                "HOLD_WITH_RESOURCES",
                "List of hold with resources updated",
                false,
                player.getName(),
                message -> {
                    message.addModelUpdate("hold_resources", this.ResourceMap(player));
                    message.addModelUpdate("card_resources", this.CurrentCardResouceMap());
                }
        );

        this.game.sendModelUpdate(update);
    }

    /**
     * Sends an update about the crew in the cabins to the player.
     * @param player the player
     */
    public void sendCrewUpdate(Player player) {
        GameUpdateMessage update = this.game.createUpdateWithBuilder(
                "CABIN_WITH_CREW",
                "List of cabin with crew members updated",
                false,
                player.getName(),
                message -> {
                    message.addModelUpdate("cabin_inhabitants", this.CrewMap(player));
                }
        );

        this.game.sendModelUpdate(update);
    }

    /**
     * Sends an update about the coordinates of components to the player.
     * @param player the player
     * @param variable the variable name for the update
     * @param coordinates the list of coordinates
     */
    public void sendCoordinatesUpdate(Player player, String variable, List<int[]> coordinates) {
        // Converti le coordinate in stringhe per la serializzazione
        List<String> coordinatesAsStrings = coordinates.stream()
                .map(coord -> coord[0] + "," + coord[1])
                .collect(Collectors.toList());

        GameUpdateMessage update = this.game.createUpdateWithBuilder(
                "LIST_OF_COMPONENTS",
                "List of all available components",
                false,
                player.getName(),
                message -> {
                    message.addModelUpdate(variable, coordinatesAsStrings);
                }
        );

        this.game.sendModelUpdate(update);
    }
}
