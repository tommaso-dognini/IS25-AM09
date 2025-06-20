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

/* CONTROLLI SOLO SU FUNZIONI ESPOSTE NELL'INTERFACCIA, LE ALTRE NO.
OGNI VOLTA CHE PASSO AL GIOCATORE SUCCESSIVO DEVO RIMETTERE LO STATO A 0
state = 0 -> accept or decline enginepower
state = 1 -> accept or decline firepower
state = 2 -> sum firepower or enginepower
state = -1 -> activated/deactivated all. (Finished)
 */

/**
 * Abstract class representing a card in the Galaxy Trucker game.
 * Cards are used during the space flight phase and have various effects
 * that can be applied to players.
 * 
 * Each card has a name, a day of use, and can be usable only once.
 * Cards may require the activation of engines or cannons for their resolution.
 * 
 * @author Galaxy Trucker Team
 * @version 1.0
 */
public abstract class Card {
    /**
     * The Name.
     */
    protected final String name;
    /**
     * The Day to use.
     */
    protected final int dayToUse;
    /**
     * The Usable once.
     */
    protected final boolean usableOnce;
    /**
     * The Used.
     */
    protected boolean used;
    /**
     * The Used by.
     */
    protected List<Player> usedBy;
    /**
     * The Game.
     */
    protected Game game;
    /**
     * The Fire or cannon list.
     */
    protected List<ShipComponent> fireOrCannonList;
    /**
     * The Fire or cannon power.
     */
    protected double fireOrCannonPower;
    /**
     * The Prec state.
     */
    protected int precState;
    /**
     * The Level.
     */
    protected final int level;
    /**
     * The Post battery removal action.
     */
    protected Runnable postBatteryRemovalAction = null;
    /**
     * The Image path.
     */
    protected String imagePath;

    /**
     * Retrieves the coordinates of all fire or cannon components currently stored in the fireOrCannonList.
     * This method is used to get the positions of ship components that can be activated for fire power.
     *
     * @return a list of integer arrays representing the [x, y] coordinates of fire or cannon components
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
     * Constructs a new Card with the specified parameters.
     * Initializes all internal state variables and sets up the card for use in the game.
     *
     * @param name       the name of the card
     * @param dayToUse   the day number when this card should be used during flight
     * @param usableOnce whether this card can only be used once per game
     * @param game       reference to the current game instance
     * @param level      the difficulty level of this card (1, 2, or 3)
     * @param path       the file path to the card's image resource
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
     * Returns the difficulty level of this card.
     * Cards are categorized into levels 1, 2, and 3, with higher levels being more challenging.
     *
     * @return the difficulty level (1, 2, or 3)
     */
    public int getLevel() {
        return level;
    }

    /**
     * Stops the current effect of this card for the specified player.
     * This method is called when a player chooses to discontinue the card's ongoing effects.
     *
     * @param player the player stopping the card effect
     * @throws Exception if the player is not allowed to stop the effect or if an error occurs
     */
    public void stopEffect(Player player) throws Exception {

    }

    /**
     * Returns the URL path to this card's image resource.
     * This is used by the UI to display the correct card image to players.
     *
     * @return the file path string to the card's image
     */
    public String getImageUrl(){
        return this.imagePath;
    }

    /**
     * Gets game.
     *
     * @return the game
     */
    public Game getGame() {
        return game;
    }

    /**
     * Gets name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets day to use.
     *
     * @return the day to use
     */
    public int getDayToUse() {
        return dayToUse;
    }

    /**
     * Gets usable once.
     *
     * @return the usable once
     */
    public boolean getUsableOnce() {
        return usableOnce;
    }

    /**
     * Gets used.
     *
     * @return the used
     */
    public boolean getUsed() {
        return used;
    }

    /**
     * Sets used.
     */
    public void setUsed() {
        this.used = true;
    }

    private int applyAlienBonus(Player player, InhabitantsType alien) throws Exception {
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
     * Handles the player's acceptance of this card's effect or offer.
     * This method is called when a player chooses to accept what the card offers,
     * such as rewards, trades, or other beneficial effects.
     *
     * @param player the player accepting the card's effect
     * @throws Exception if the player cannot accept or if the action is invalid
     */
    public void accept(Player player) throws Exception {
        return;
    }

    /**
     * Handles the player's refusal of this card's effect or offer.
     * This method is called when a player chooses to decline what the card offers,
     * avoiding both potential benefits and costs.
     *
     * @param player the player declining the card's effect
     * @throws Exception if the player cannot decline or if the action is invalid
     */
    public void decline(Player player) throws Exception {
        return;
    }

    /**
     * Gets planets map.
     *
     * @return the planets map
     */
    public Map<Planet, Player> getPlanetsMap() {
        return null;
    }

    /**
     * Is busy player.
     *
     * @param planet the planet
     * @return the player
     */
    public Player isBusy(Planet planet) {
        return null;
    }

    /**
     * Find player.
     */
    public void findPlayer() {
        return;
    }

    /**
     * Apply penalty.
     *
     * @param player the player
     * @throws Exception the exception
     */
    public void applyPenalty(Player player) throws Exception {
        return;
    }

    /**
     * Apply card penalty.
     *
     * @param penaltyLine the penalty line
     * @throws Exception the exception
     */
    public void applyCardPenalty(int penaltyLine) throws Exception {

    }

    /**
     * Get war zone lines war zone line [ ].
     *
     * @return the war zone line [ ]
     */
    public WarZoneLine[] getWarZoneLines() {
        return null;
    }

    /**
     * Add fire power value.
     *
     * @param player the player
     * @param value  the value
     * @throws Exception the exception
     */
    public void addFirePowerValue(Player player, double value) throws Exception {

    }

    /**
     * Add engine power value.
     *
     * @param player the player
     * @param value  the value
     * @throws Exception the exception
     */
    public void addEnginePowerValue(Player player, int value) throws Exception {

    }

    /**
     * Add cosmic credits.
     *
     * @param player the player
     * @throws Exception the exception
     */
    public void addCosmicCredits(Player player) throws Exception {

    }

    /**
     * Get penalty lines penalty line [ ].
     *
     * @return the penalty line [ ]
     */
    public PenaltyLine[] getPenaltyLines(){
        return null;
    }

    /**
     * Gets penalty line.
     *
     * @return the penalty line
     */
    public int getPenaltyLine() {
        return 0;
    }

    /**
     * Get penalty values int [ ].
     *
     * @return the int [ ]
     */
    public int[] getPenaltyValues() {
        return null;
    }

    /**
     * Gets fire power.
     *
     * @return the fire power
     */
    public int getFirePower() {
        return 0;
    }

    /**
     * Find player with min firepower player.
     *
     * @return the player
     * @throws Exception the exception
     */
    protected Player findPlayerWithMinFirepower() throws Exception {
        return null;
    }

    /**
     * Find player with min engine power player.
     *
     * @return the player
     * @throws Exception the exception
     */
    protected Player findPlayerWithMinEnginePower() throws Exception {
        return null;
    }

    private void setFireOrCannonList(List<ShipComponent> fireOrCannonList) {
        this.fireOrCannonList = fireOrCannonList;
    }

    /**
     * Reset fire or engine.
     */
    public void resetFireOrEngine() {
        this.fireOrCannonPower = 0;
        this.fireOrCannonList.clear();
    }

    public void increaseFireOrEngine(double value) {

        this.fireOrCannonPower += value;
    }

    private List<int[]> fireOrCannonListCoordinates(){
        List<int[]> coordinates = new ArrayList<>();
        if (fireOrCannonList == null) {
            return new ArrayList<>();
        }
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
     * Accept fire power.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     * @throws Exception the exception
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
        if (!fireOrCannonList.isEmpty()) {
            this.sendCoordinatesUpdate(player, "double_cannons", fireOrCannonListCoordinates());
        }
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
     * Decline fire power.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     * @throws Exception the exception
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
        if (!fireOrCannonList.isEmpty()) {
            this.sendCoordinatesUpdate(player, "double_cannons", fireOrCannonListCoordinates());
        }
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
     * Accept engine power.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     * @throws Exception the exception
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
        if (!fireOrCannonList.isEmpty()) {
            this.sendCoordinatesUpdate(player, "double_engines", fireOrCannonListCoordinates());
        }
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
     * Decline engine power.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     * @throws Exception the exception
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
        if (!fireOrCannonList.isEmpty()) {
            this.sendCoordinatesUpdate(player, "double_engines", fireOrCannonListCoordinates());
        }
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
     * Gets fire or cannon power.
     *
     * @return the fire or cannon power
     */
    public double getFireOrCannonPower() {

        return fireOrCannonPower;
    }

    /**
     * Fire power.
     *
     * @param player the player
     * @throws Exception the exception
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

        if (!fireOrCannonList.isEmpty()) {
            this.sendCoordinatesUpdate(player, "double_cannons", fireOrCannonListCoordinates());
        }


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
     * Engine power.
     *
     * @param player the player
     * @throws Exception the exception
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

        if (!fireOrCannonList.isEmpty()) {
            this.sendCoordinatesUpdate(player, "double_engines", fireOrCannonListCoordinates());
        }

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
     * Find player with min crew player.
     *
     * @return the player
     * @throws Exception the exception
     */
    protected Player findPlayerWithMinCrew() throws Exception {
        return null;
    }

    /**
     * Gets meteors list.
     *
     * @return the meteors list
     */
    public List<Meteor> getMeteorsList() {
        return null;
    }

    /**
     * Add defeated player.
     *
     * @param player the player
     */
    public void addDefeatedPlayer(Player player) {
        return;
    }

    /**
     * Gets num cosmic credits.
     *
     * @return the num cosmic credits
     */
    public int getNumCosmicCredits() {
        return 0;
    }

    /**
     * Gets defeated.
     *
     * @return the defeated
     */
    public boolean getDefeated() {
        return false;
    }

    /**
     * Accept reward.
     *
     * @param player the player
     * @throws Exception the exception
     */
    public void acceptReward(Player player) throws Exception {
        return;
    }

    /**
     * Decline reward.
     *
     * @param player the player
     * @throws Exception the exception
     */
    public void declineReward(Player player) throws Exception {
        return;
    }

    /**
     * Attack result.
     *
     * @param player the player
     * @throws Exception the exception
     */
    public void attackResult(Player player) throws Exception {
        return;
    }

    /**
     * Gets crew number to remove.
     *
     * @return the crew number to remove
     */
    public int getCrewNumberToRemove() {
        return 0;
    }

    /**
     * Gets defeated players.
     *
     * @return the defeated players
     */
    public List<Player> getDefeatedPlayers() {
        return null;
    }

    /**
     * Gets crew number needed.
     *
     * @return the crew number needed
     */
    public int getCrewNumberNeeded() {
        return 0;
    }

    /**
     * Gets resource quantity.
     *
     * @param resourceType the resource type
     * @return the resource quantity
     */
    public int getResourceQuantity(ResourceType resourceType) {
        return 0;
    }

    /**
     * Check request boolean.
     *
     * @param player the player
     * @return the boolean
     * @throws Exception the exception
     */
    public boolean checkRequest(Player player) throws Exception {
        return false;
    }

    /**
     * Build ordered players list.
     *
     * @return the list
     */
    protected List<Player> buildOrderedPlayers() {
        return null;
    }

    /**
     * Gets price in crew.
     *
     * @return the price in crew
     */
    public int getPriceInCrew() {
        return 0;
    }

    /**
     * Accept payment and reward.
     *
     * @param player the player
     * @throws Exception the exception
     */
    public void acceptPaymentAndReward(Player player) throws Exception {
        return;
    }

    /**
     * Gets penalty points.
     *
     * @return the penalty points
     */
    public int getPenaltyPoints() {
        return 0;
    }

    /**
     * Gets reward.
     *
     * @return the reward
     */
    public Map<ResourceType, Integer> getReward() {
        return null;
    }

    /**
     * Sets defeated.
     *
     * @param value the value
     */
    public void setDefeated(boolean value) {
        return;
    }


    /**
     * Lose resources.
     *
     * @param player the player
     * @throws Exception the exception
     */
    public void loseResources(Player player) throws Exception {

    }

    /**
     * Remove rare.
     *
     * @param x        the x
     * @param y        the y
     * @param quantity the quantity
     * @param player   the player
     * @throws Exception the exception
     */
    public void removeRare(int x, int y, int quantity, Player player) throws Exception {

    }

    /**
     * Remove astro.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     * @throws Exception the exception
     */
    public void removeAstro(int x, int y, Player player) throws Exception {

    }

    /**
     * Decrease price in crew.
     *
     * @throws Exception the exception
     */
    public void decreasePriceInCrew() throws Exception {

    }

    /**
     * Gets shots list.
     *
     * @return the shots list
     */
    public List<Shot> getShotsList() {
        return null;
    }

    /**
     * Remove battery.
     *
     * @param remainingToRemove the remaining to remove
     * @param player            the player
     * @throws Exception the exception
     */
    public void removeBattery(int remainingToRemove, Player player) throws Exception {

    }

    /**
     * Choose planet.
     *
     * @param player      the player
     * @param planetIndex the planet index
     * @throws Exception the exception
     */
    public void choosePlanet(Player player, int planetIndex) throws Exception {

    }

    /**
     * Show planet.
     */
    public void showPlanet() {

    }

    /**
     * Sets planets map.
     *
     * @param planetsMap the planets map
     */
    public void setPlanetsMap(Map<Planet, Player> planetsMap) {

    }

    /**
     * Sets defeated.
     */
    public void setDefeated() {

    }

    /**
     * Sets reward.
     *
     * @param reward the reward
     */
    public void setReward(Map<ResourceType, Integer> reward) {

    }

    /**
     * Apply penalty.
     *
     * @param player      the player
     * @param penalty     the penalty
     * @param penaltyType the penalty type
     * @throws Exception the exception
     */
    public void applyPenalty(Player player, int penalty, PenaltyLine penaltyType) throws Exception {

    }

    /**
     * Defeated.
     *
     * @param player the player
     * @param pos    the pos
     * @throws Exception the exception
     */
    public void defeated(Player player, int pos) throws Exception {

    }

    /**
     * Sets shots directions.
     *
     * @param value the value
     */
    public void setShotsDirections(int value) {
        return;
    }

    /**
     * Gets shots directions.
     *
     * @param index the index
     * @return the shots directions
     */
    public int getShotsDirections(int index) {
        return 0;
    }

    /**
     * Sets valid shots.
     *
     * @param value the value
     */
    public void setValidShots(boolean value) {
        return;
    }

    /**
     * Gets valid shots.
     *
     * @param index the index
     * @return the valid shots
     */
    public boolean getValidShots(int index) {
        return false;
    }

    /**
     * Check available resources.
     *
     * @param resources the resources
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
     * Add resources.
     *
     * @param x            the x
     * @param y            the y
     * @param resourceType the resource type
     * @param quantity     the quantity
     * @param player       the player
     * @throws Exception the exception
     */
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {

    }

    /**
     * Remove resources.
     *
     * @param x            the x
     * @param y            the y
     * @param resourceType the resource type
     * @param quantity     the quantity
     * @param player       the player
     * @throws Exception the exception
     */
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {

    }

    /**
     * Activate shield.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @throws Exception the exception
     */
    public void activateShield(Player player, int x, int y) throws Exception {
    }

    /**
     * Small meteor ship component.
     *
     * @param player       the player
     * @param attackedList the attacked list
     * @return the ship component
     * @throws Exception the exception
     */
    public ShipComponent smallMeteor(Player player, List<ShipComponent> attackedList) throws Exception {
        return null;
    }

    /**
     * Big meteor ship component.
     *
     * @param player       the player
     * @param attackedList the attacked list
     * @return the ship component
     * @throws Exception the exception
     */
    public ShipComponent bigMeteor(Player player, List<ShipComponent> attackedList) throws Exception {
        return null;
    }

    /**
     * Remove component.
     *
     * @param player the player
     * @throws Exception the exception
     */
    public void removeComponent(Player player) throws Exception {
    }

    /**
     * Remove component.
     *
     * @param player    the player
     * @param shotIndex the shot index
     * @throws Exception the exception
     */
    public void removeComponent(Player player, int shotIndex) throws Exception {

    }

    /**
     * Roll meteor dice.
     *
     * @param player the player
     * @param dice   the dice
     * @throws Exception the exception
     */
    public void rollMeteorDice(Player player, Dice dice) throws Exception {
    }

    /**
     * Activate double cannon.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @throws Exception the exception
     */
    public void activateDoubleCannon(Player player, int x, int y) throws Exception {
    }

    /**
     * Light shot ship component.
     *
     * @param player the player
     * @return the ship component
     * @throws Exception the exception
     */
    public ShipComponent lightShot(Player player) throws Exception {
        return null;
    }

    /**
     * Light shot ship component.
     *
     * @param player    the player
     * @param shotIndex the shot index
     * @return the ship component
     * @throws Exception the exception
     */
    public ShipComponent lightShot(Player player, int shotIndex) throws Exception {
        return null;
    }

    /**
     * Roll shot dice.
     *
     * @param player the player
     * @param dice   the dice
     * @throws Exception the exception
     */
    public void rollShotDice(Player player, Dice dice) throws Exception {
    }

    /**
     * Roll shot dice.
     *
     * @param player    the player
     * @param shotIndex the shot index
     * @param dice      the dice
     * @throws Exception the exception
     */
    public void rollShotDice(Player player, int shotIndex, Dice dice) throws Exception {

    }

    /**
     * Sets proper number to remove.
     *
     * @param player the player
     * @throws Exception the exception
     */
    public void setProperNumberToRemove(Player player) throws Exception {
    }

    /**
     * Remove an inhabitant.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @throws Exception the exception
     */
    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
    }

    /**
     * Sets remaining to remove.
     *
     * @param remainingToRemove the remaining to remove
     */
    public void setRemainingToRemove(int remainingToRemove) {
    }


    /**
     * Apply effect.
     *
     * @param player the player
     * @throws Exception the exception
     */
    public void applyEffect(Player player) throws Exception {

    }

    /**
     * Apply effect.
     *
     * @throws Exception the exception
     */
    public void applyEffect() throws Exception {

    }

    /**
     * Decline double cannon.
     *
     * @param player the player
     * @throws Exception the exception
     */
    public void declineDoubleCannon(Player player) throws Exception {
    }


    /**
     * Remove battery from component.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     * @throws Exception the exception
     */
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception{

    }

    /**
     * Decline shield.
     *
     * @param player the player
     * @throws Exception the exception
     */
    public void declineShield(Player player) throws Exception {

    }

    /**
     * Activate.
     *
     * @throws Exception the exception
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
        this.precState = game.getInternalState();
        this.game.setInternalState(-5);
        this.game.sendConfirmMessage(this.game.getCurrentPlayer().getName(), " Select a component to remove a battery from");
    }

    /**
     * Remove battery.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     * @throws Exception the exception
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
     * Apply effect card.
     *
     * @throws Exception the exception
     */
    public void applyEffectCard() throws Exception {
        return;
    }

    /**
     * Get first defeated player.
     *
     * @return the player
     */
    public Player getFirstDefeated(){
        return null;
    }

    /**
     * Rebuild list of players.
     */
    protected void rebuildListOfPlayers() {

    }

    /**
     * Gets planet by index.
     *
     * @param index the index
     * @return the planet by index
     * @throws Exception the exception
     */
    public Planet getPlanetByIndex(int index) throws Exception {
        return null;
    }

    /**
     * Get rarest resource type.
     *
     * @return the resource type
     */
    public ResourceType getRarest(){
        return null;
    }

    /**
     * Gets remaining to remove.
     *
     * @return the remaining to remove
     */
    public int getRemainingToRemove() {
        return 0;
    }

    /**
     * Sets rarest.
     *
     * @param rarest the rarest
     */
    public void setRarest(ResourceType rarest) {
        return;
    }

    /**
     * Set price in resources.
     *
     * @param priceInResources the price in resources
     */
    public void setPriceInResources(int priceInResources){
        return;
    }

    /**
     * Get price in resources int.
     *
     * @return the int
     */
    public int getPriceInResources(){
        return 0;
    }

    /**
     * Sets price in crew.
     *
     * @param priceInCrew the price in crew
     * @return the price in crew
     */
    public int setPriceInCrew(int priceInCrew) {
        return 0;
    }

    /**
     * Gets defeated players for game.
     *
     * @return the defeated players for game
     */
    public List<Player> getDefeatedPlayersForGame() {
        return null;
    }

    /**
     * Gets image path.
     *
     * @return the image path
     */
    public String getImagePath() {
        return imagePath;
    }

    /**
     * Gets type specific details.
     *
     * @return the type specific details
     */
    public abstract String getTypeSpecificDetails();

    /**
     * Gets card type.
     *
     * @return the card type
     */
    public abstract String getCardType();

    /**
     * Gets card specific parameters.
     *
     * @return the card specific parameters
     */
    public abstract Map<String, Object> getCardSpecificParameters();

    /**
     * Gets common parameters.
     *
     * @return the common parameters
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
     * Gets all parameters.
     *
     * @return the all parameters
     */
    public final Map<String, Object> getAllParameters() {
        Map<String, Object> allParams = getCommonParameters();
        allParams.putAll(getCardSpecificParameters());
        return allParams;
    }

    /**
     * Gets resource map.
     *
     * @return the resource map
     */
    public Map<ResourceType, Integer> getResourceMap() {
        return null;
    }

    /**
     * Current card resouce map map.
     *
     * @return the map
     */
    public Map<String, Integer> CurrentCardResouceMap()
    {
        if (this.game.getCurrentCard() == null || this.game.getCurrentCard().getResourceMap() == null) {
            return Collections.emptyMap(); // Return an empty map if there are no resources
        }
        Map<String, Integer> resourceMapAsString = this.game.getCurrentCard().getResourceMap().entrySet().stream()
            .collect(Collectors.toMap(
                    entry -> entry.getKey().toString(),  // enum -> string
                    entry -> entry.getValue()            // mantieni il valore Integer
            ));

        return resourceMapAsString;
    }

    /**
     * Send resources update.
     *
     * @param player the player
     */
    public void sendResourcesUpdate(Player player) {
        GameUpdateMessage update = this.game.createUpdateWithBuilder(
                "HOLD_WITH_RESOURCES",
                "List of hold with resources updated",
                false,
                player.getName(),
                message -> {
                    message.addModelUpdate("card_resources", this.CurrentCardResouceMap());
                }
        );

        this.game.sendModelUpdate(update);
        this.game.updateShipBoard(player);
    }

    /**
     * Send crew update.
     *
     * @param player the player
     */
    public void sendCrewUpdate(Player player) {
        this.game.updateShipBoard(player);
    }

    /**
     * Send coordinates update.
     *
     * @param player      the player
     * @param variable    the variable
     * @param coordinates the coordinates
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

    public void setFirstDefeated(Player player)
    {

    };
}
