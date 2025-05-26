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

    public int getLevel() {
        return level;
    }

    public void stopEffect(Player player) throws Exception {

    }

    public String getImageUrl(){
        return this.imagePath;
    }

    public Game getGame() {
        return game;
    }

    public String getName() {
        return name;
    }

    public int getDayToUse() {
        return dayToUse;
    }

    public boolean getUsableOnce() {
        return usableOnce;
    }

    public boolean getUsed() {
        return used;
    }

    public List<Player> getUsedBy() {
        return usedBy;
    }

    public void setUsed() {
        this.used = true;
    }

    public void setUsedBy(List<Player> usedBy) {
        this.usedBy = usedBy;
    }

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


    public void accept(Player player) throws Exception {
        return;
    }

    public void decline(Player player) throws Exception {
        return;
    }

    public Map<Planet, Player> getPlanetsMap() {
        return null;
    }

    public Player isBusy(Planet planet) {
        return null;
    }

    public void findPlayer() {
        return;
    }

    public void applyPenalty(Player player) throws Exception {
        return;
    }

    public void applyCardPenalty(int penaltyLine) throws Exception {

    }

    public WarZoneLine[] getWarZoneLines() {
        return null;
    }

    public void addFirePowerValue(Player player, double value) throws Exception {

    }

    public void addEnginePowerValue(Player player, int value) throws Exception {

    }

    public void addCosmicCredits(Player player) throws Exception {

    }

    public PenaltyLine[] getPenaltyLines(){
        return null;
    }

    public int getPenaltyLine() {
        return 0;
    }

    public int[] getPenaltyValues() {
        return null;
    }

    public int getFirePower() {
        return 0;
    }

    protected Player findPlayerWithMinFirepower() throws Exception {
        return null;
    }

    protected Player findPlayerWithMinEnginePower() throws Exception {
        return null;
    }

    public void setFireOrCannonList(List<ShipComponent> fireOrCannonList) {
        this.fireOrCannonList = fireOrCannonList;
    }

    public void resetFireOrEngine() {
        this.fireOrCannonPower = 0;
        this.fireOrCannonList = null;
    }

    public void increaseFireOrEngine(double value) {
        this.fireOrCannonPower += value;
    }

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

    public double getFireOrCannonPower() {
        return fireOrCannonPower;
    }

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

    protected Player findPlayerWithMinCrew() throws Exception {
        return null;
    }

    public List<Meteor> getMeteorsList() {
        return null;
    }

    public void addDefeatedPlayer(Player player) {
        return;
    }

    public int getNumCosmicCredits() {
        return 0;
    }

    public boolean getDefeated() {
        return false;
    }

    public void acceptReward(Player player) throws Exception {
        return;
    }

    public void declineReward(Player player) throws Exception {
        return;
    }

    public void attackResult(Player player) throws Exception {
        return;
    }

    public int getCrewNumberToRemove() {
        return 0;
    }

    public List<Player> getDefeatedPlayers() {
        return null;
    }

    public int getCrewNumberNeeded() {
        return 0;
    }

    public int getResourceQuantity(ResourceType resourceType) {
        return 0;
    }

    public boolean checkRequest(Player player) throws Exception {
        return false;
    }

    protected List<Player> buildOrderedPlayers() {
        return null;
    }

    public int getPriceInCrew() {
        return 0;
    }

    public void acceptPaymentAndReward(Player player) throws Exception {
        return;
    }

    public int getPenaltyPoints() {
        return 0;
    }

    public Map<ResourceType, Integer> getReward() {
        return null;
    }

    public void setDefeated(boolean value) {
        return;
    }

    public void defeat(Player player) throws Exception {

    }

    public void loseResources(Player player) throws Exception {

    }

    public void removeRare(int x, int y, int quantity, Player player) throws Exception {

    }

    public void removeAstro(int x, int y, Player player) throws Exception {

    }

    public void decreasePriceInCrew() throws Exception {

    }

    public List<Shot> getShotsList() {
        return null;
    }

    public void removeBattery(int remainingToRemove, Player player) throws Exception {

    }

    public void choosePlanet(Player player, int planetIndex) throws Exception {

    }

    public void showPlanet() {

    }

    public void setPlanetsMap(Map<Planet, Player> planetsMap) {

    }

    public int getPenaltyResources() {
        return 0;
    }

    public void setDefeated() {

    }

    public void setReward(Map<ResourceType, Integer> reward) {

    }

    public void applyPenalty(Player player, int penalty, PenaltyLine penaltyType) throws Exception {

    }

    public void defeated(Player player, int pos) throws Exception {

    }

    public void setShotsDirections(int value) {
        return;
    }

    public int getShotsDirections(int index) {
        return 0;
    }

    public void setValidShots(boolean value) {
        return;
    }

    public boolean getValidShots(int index) {
        return false;
    }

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

    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {

    }

    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {

    }

    public void activateShield(Player player, int x, int y) throws Exception {
    }

    public ShipComponent smallMeteor(Player player, List<ShipComponent> attackedList) throws Exception {
        return null;
    }

    public ShipComponent bigMeteor(Player player, List<ShipComponent> attackedList) throws Exception {
        return null;
    }

    public void removeComponent(Player player) throws Exception {
    }

    public void removeComponent(Player player, int shotIndex) throws Exception {

    }

    public void rollMeteorDice(Player player, Dice dice) throws Exception {
    }

    public void activateDoubleCannon(Player player, int x, int y) throws Exception {
    }

    public ShipComponent lightShot(Player player) throws Exception {
        return null;
    }

    public ShipComponent lightShot(Player player, int shotIndex) throws Exception {
        return null;
    }

    public void rollShotDice(Player player, Dice dice) throws Exception {
    }

    public void rollShotDice(Player player, int shotIndex, Dice dice) throws Exception {

    }

    public void setProperNumberToRemove(Player player) throws Exception {
    }

    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
    }

    public void setRemainingToRemove(int remainingToRemove) {
    }


    public void applyEffect(Player player) throws Exception {

    }

    public void applyEffect() throws Exception {

    }

    public void declineDoubleCannon(Player player) throws Exception {
    }



    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception{

    }

    public void declineShield(Player player) throws Exception {

    }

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

    public void applyEffectCard() throws Exception {
        return;
    }

    public Player getFirstDefeated(){
        return null;
    }

    protected void rebuildListOfPlayers() {

    }

    public Planet getPlanetByIndex(int index) throws Exception {
        return null;
    }

    public ResourceType getRarest(){
        return null;
    }

    public int getRemainingToRemove() {
        return 0;
    }

    public void setRarest(ResourceType rarest) {
        return;
    }

    public void setPriceInResources(int priceInResources){
        return;
    }

    public int getPriceInResources(){
        return 0;
    }

    public int setPriceInCrew(int priceInCrew) {
        return 0;
    }

    public List<Player> getDefeatedPlayersForGame() {
        return null;
    }

    public String getImagePath() {
        return imagePath;
    }

    /**
     * Restituisce i dettagli specifici del tipo di carta per la visualizzazione
     */
    public abstract String getTypeSpecificDetails();

    /**
     * Restituisce il tipo di carta come stringa
     */
    public abstract String getCardType();

    /**
     * Restituisce i parametri specifici della carta per l'aggiornamento del modello
     */
    public abstract Map<String, Object> getCardSpecificParameters();

    /**
     * Restituisce i parametri comuni di tutte le carte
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
     * Restituisce tutti i parametri della carta (comuni + specifici)
     */
    public final Map<String, Object> getAllParameters() {
        Map<String, Object> allParams = getCommonParameters();
        allParams.putAll(getCardSpecificParameters());
        return allParams;
    }

    public Map<int[], Map<String, Integer>> ResourceMap(Player player)
    {
        Map<int[], Map<String, Integer>> holdResourcesCount = new HashMap<>();
        ShipBoard board = player.getShipBoard();
        List<int[]> coordinates = board.getAllCoordinates(ShipComponentType.HOLD);

        for (int[] coord : coordinates) {
            ShipComponent hold = board.getComponent(coord[0], coord[1]);

            // Check if the hold has resources
            boolean hasResource = hold.getResourceMap().values().stream().anyMatch(v -> v > 0);

            // Add the hold to the list if it has resources
            if (hasResource) {

                // Convert enum keys to string using toString()
                Map<String, Integer> resourceMapAsString = hold.getResourceMap().entrySet().stream()
                        .collect(Collectors.toMap(
                                entry -> entry.getKey().toString(),  // enum -> string
                                entry -> entry.getValue()            // mantieni il valore Integer
                        ));

                holdResourcesCount.put(coord, resourceMapAsString);
            }
        }

        return holdResourcesCount;
    }

    public Map<int[], List<String>> CrewMap(Player player) {
        ShipBoard board = player.getShipBoard();
        List<int[]> cabinCoords = board.getAllCoordinates(ShipComponentType.CABIN);

        // Get the list of cabins with crew members
        Map<int[], List<String>> cabinInhabitantsCount = new HashMap<>();
        for (int[] coord : cabinCoords) {
            ShipComponent cabin = board.getComponent(coord[0], coord[1]);
            if (!cabin.getInhabitants().isEmpty()) {
                cabinInhabitantsCount.put(coord, cabin.getInhabitants().stream()
                        .map(c -> c.toString())
                        .collect(Collectors.toList()));
            }
        }
        return cabinInhabitantsCount;
    }

    public Map<ResourceType, Integer> getResourceMap() {
        return null;
    }

    public Map<String, Integer> CurrentCardResouceMap()
    {
        Map<String, Integer> resourceMapAsString = this.game.getCurrentCard().getResourceMap().entrySet().stream()
            .collect(Collectors.toMap(
                    entry -> entry.getKey().toString(),  // enum -> string
                    entry -> entry.getValue()            // mantieni il valore Integer
            ));

        return resourceMapAsString;
    }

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

    public void sendCoordinatesUpdate(Player player, String variable, List<int[]> coordinates) {
        GameUpdateMessage update = this.game.createUpdateWithBuilder(
                "LIST_OF_COMPONENTS",
                "List of all available components",
                false,
                player.getName(),
                message -> {
                    message.addModelUpdate(variable, coordinates);
                }
        );

        this.game.sendModelUpdate(update);
    }
}
