package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.CardsObject.*;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import it.polimi.ingsw.is25am09.Boards.*;
import java.util.*;

public abstract class Card {
    protected final String name;
    protected final int dayToUse;
    protected final boolean usableOnce;
    protected boolean used;
    protected  List<Player> usedBy;
    protected Game game;

    public Card(String name, int dayToUse, boolean usableOnce, Game game) {
        this.name = name;
        this.dayToUse = dayToUse;
        this.usableOnce = usableOnce;
        this.game = game;
        this.used = false;
        this.usedBy = new ArrayList<>();
    }

    public void applyEffect(Player player){

    }

    public void stopEffect(Player player){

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

    public int applyAlienBonus(Player player, InhabitantsType alien) {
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

    public Map<Planet, Player> getPlanetsMap(){
        return null;
    }

    public Player isBusy(Planet planet){
        return null;
    }

    public Map<Player, Integer> findPlayer(){
        return null;
    }

    public void applyEffect(Map<Player, Integer> penaltyMap){
        return;
    }

    public void applyPenalty(Player player) throws Exception {
        return;
    }

    public WarZoneLine[] getWarZoneLines(){
        return null;
    }

    public PenaltyLine[] getPenaltyLines(){
        return null;
    }

    public int[] getPenaltyValues() {
        return null;
    }

   public int getFirePower() {
       return 0;
   }

    protected Player findPlayerWithMinFirepower() {
        return null;
    }

    protected Player findPlayerWithMinEnginePower() {
        return null;
    }

    protected double firePower(Player player) {
        ShipBoard shipBoard = player.getShipBoard();
        double totalFirePower = 0;

        // Scanner for user input
        Scanner scanner = new Scanner(System.in);

        // Get all the coordinates of the engines
        List<int[]> cannonCoordinates = shipBoard.getAllCoordinates(ShipComponentType.CANNON);

        // For each cannon, check if it is a double engine and activate it
        for (int[] coord : cannonCoordinates) {
            // Get the cannon at the coordinate
            ShipComponent cannon = shipBoard.getComponent(coord[0], coord[1]);
            Side side = cannon.getPointing();

            if (shipBoard.getTotalBattery() > 0) {
                // Check if the cannon is double
                if (cannon.isDouble()) {
                    System.out.println("Trovato cannone doppio alla coordinata: x" + coord[0] + " y" + coord[1] + ". Direzione: " + side);
                    System.out.println("Digita 'a' per attivarlo, altrimenti premi un altro tasto.");

                    // Get the user's input
                    String input = scanner.nextLine();

                    // Activate the cannon if the user wants to
                    if (input.equals("a")) {
                        try {
                            cannon.activate();
                            System.out.println("Cannone attivato!");
                            if (side == Side.NORTH) {
                                totalFirePower += 2;
                            }
                            else{
                                totalFirePower += 1;
                            }
                        } catch (Exception e) {
                            System.err.println("Il giocatore ha rifiutato l'attivazione del cannone.");
                            if (side == Side.NORTH) {
                                totalFirePower += 1;
                            }
                            else{
                                totalFirePower += 0.5;
                            }
                        }
                    } else {
                        System.out.println("Cannone non attivato.");
                        if (side == Side.NORTH) {
                            totalFirePower += 1;
                        }
                        else{
                            totalFirePower += 0.5;
                        }
                    }
                } else {
                    if (side == Side.NORTH) {
                        totalFirePower += 1;
                    }
                    else{
                        totalFirePower += 0.5;
                    }
                }
            } else  {
                System.out.println("Non hai abbastanza batterie per attivare i cannoni doppi.");
            }
        }

        totalFirePower += applyAlienBonus(player, InhabitantsType.PURPLE_ALIEN);

        return totalFirePower;
    }

    protected int enginePower(Player player) {
        ShipBoard shipBoard = player.getShipBoard();
        int totalEnginePower = 0;

        // Scanner for user input
        Scanner scanner = new Scanner(System.in);

        // Get all the coordinates of the engines
        List<int[]> engineCoordinates = shipBoard.getAllCoordinates(ShipComponentType.ENGINE);
        totalEnginePower += engineCoordinates.size();

        // For each engine, check if it is a double engine and activate it
        for (int[] coord : engineCoordinates) {
            // Get the engine at the coordinate
            ShipComponent engine = shipBoard.getComponent(coord[0], coord[1]);

            if (shipBoard.getTotalBattery() > 0) {
                // Check if the engine is double
                if (engine.isDouble()) {
                    System.out.println("Trovato motore doppio alla coordinata: x" + coord[0] + " y" + coord[1]);
                    System.out.println("Digita 'a' per attivarlo, altrimenti premi un altro tasto.");

                    // Get the user's input
                    String input = scanner.nextLine();

                    // Activate the engine if the user wants to
                    if (input.equals("a")) {
                        try {
                            engine.activate();
                            System.out.println("Motore attivato!, Potenza motrice + 2");
                            totalEnginePower += 1;
                        } catch (Exception e) {
                            System.err.println("Il giocatore ha rifiutato l'attivazione del motore.");
                        }
                    } else {
                        System.out.println("Motore non attivato. Potenza motrice + 1");
                    }
                }
            } else  {
                System.out.println("Non hai abbastanza batterie per attivare i motori doppi.");
            }
        }

        totalEnginePower += applyAlienBonus(player, InhabitantsType.BROWN_ALIEN);

        return totalEnginePower;
    }

    protected Player findPlayerWithMinCrew() {
        return null;
    }

    public List<Meteor> getMeteorsList() {
        return null;
    }

    public void attackResult(List<Player> players){

    }

    public void showEnginePower(List<Player> players){

    }

   public void addDefeatedPlayer(Player player){
       return;
   }

    public int getNumCosmicCredits(){
        return 0;
    }

    public boolean getDefeated(){
        return false;
    }

    public void acceptReward(Player player) throws Exception{
        return;
    }

    // usato direttamente questo metodo senza override, da modificare direttamente qui
    public void declineReward(Player player){
        return;
    }

    public void attackResult(Player player){
        return;
    }

    public int getCrewNumberToRemove(){
        return 0;
    }

    public List<Player> getDefeatedPlayers(){
        return null;
    }

    public int getCrewNumberNeeded(){
        return 0;
    }

    public int getResourceQuantity(ResourceType resourceType){
        return 0;
    }

    public void checkRequest(Player player) throws Exception {
        return;
    }

    protected List<Player> buildOrderedPlayers() {
        return null;
    }

    public int getPriceInCrew(){
        return 0;
    }

    public void acceptPaymentAndReward(Player player) throws Exception {
        return;
    }

    public int getPenaltyPoints(){
        return 0;
    }

    public Map<ResourceType, Integer> getReward(){
        return null;
    }

    public void setDefeated(boolean value){
        return;
    }

    public void acceptOrDeclineReward(Player player) {
        return;

    }

    public void defeat(Player player){

    }

    public void loseResources(Player player) {

    }

    protected void removeResources(ResourceType resourceType, int quantity) {

    }

    protected void addResources(ResourceType resourceType, int quantity) {

    }

    public List<Shot> getShotsList() {
        return null;
    }

    public void defeated(List<Player> players) {

    }

    protected void manageResources(Player player, Planet planet) {

    }

    public void choosePlanet(Player player) throws Exception {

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

    public void findPlayerPenalty(int penalty) throws Exception{

    }

    public void defeated(Player player, int pos) throws Exception {

    }

    public void setShotsDirections(int value){
        return;
    }

    public int getShotsDirections(int index){
        return 0;
    }

    public void setValidShots(boolean value){
        return;
    }

    public boolean getValidShots(int index){
        return false;
    }

    public void attackResult(Player player, int pos) throws Exception {
        return;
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

}