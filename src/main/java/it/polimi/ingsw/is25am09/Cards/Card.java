package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.CardsObject.*;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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


    public void accept(Player player){
        return;
    }

    public void decline(Player player){
        return;
    }

    public Map<Planet, Player> getPlanetsMap(){
        return null;
    }

    public Player isBusy(Planet planet){
        return null;
    }

    public void choosePlanet(Planet planet, Player player){
        return;
    }

    public Map<Player, Integer> findPlayer(){
        return null;
    }

    public void applyEffect(Map<Player, Integer> penaltyMap){
        return;
    }

    public int findPlayerPenalty(Player player){
        return 0;
    }

    public void applyPenalty(Player player){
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

    public List<Meteor> getMeteorList(){
        return null;
    }

    public Player findPlayerPenalty(int penalty){
        return null;
    }

   public int getFirePower() {
       return 0;
   }

   public void addDefeatedPlayer(Player player){
       return;
   }

    public int getNumCosmicCredits(){
        return 0;
    }

    public boolean getDefeatedOrAllAttacked(){
        return false;
    }

    public void acceptReward(Player player){
        return;
    }

    public void declineReward(Player player){
        return;
    }

    public void attackResult(Player player){
        return;
    }

    public void attackResult(int diceSum, Player player){
        return;
    }

    public int getCrewNumberToRemove(){
        return 0;
    }

    public void shotResult(){
        return;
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

    public void checkRequest(Player player){
        return;
    }

    public int getPriceInCrew(){
        return 0;
    }

    public void acceptPaymentAndReward(Player player){
        return;
    }

    public int getPenaltyPoints(){
        return 0;
    }

    public int getFirepower(){
        return 0;
    }

    public Map<ResourceType, Integer> getReward(){
        return null;
    }

    public Meteor getFirstMeteor(){
        return null;
    }

    public void setDefeatedOrAllAttacked(boolean value){
        return;
    }

    public void acceptOrDeclineReward(Player player) {
        return;

    }

    public void defeat(Player player){

    }

    public void defeat(List<Player> players){

    }

}