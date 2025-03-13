package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Planet;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;


public abstract class AdvancedEnemiesCard extends Card {
    protected final int numCosmicCredits;
    protected boolean defeated;
    protected List<Player> defeatedPlayers;
    protected final int firePower;

    public AdvancedEnemiesCard(String name, int dayToUse, boolean usableOnce, Game game,
                               int numCosmicCredits, int firePower) {
        super(name, dayToUse, usableOnce, game);
        this.numCosmicCredits = numCosmicCredits;
        this.firePower = firePower;
        this.defeated = false;
        this.defeatedPlayers = new ArrayList<>();
    }

    @Override
    public int getFirePower() {
        return firePower;
    }

    @Override
    public void addDefeatedPlayer(Player player) {
        defeatedPlayers.add(player);
    }

    @Override
    public boolean getDefeated() {
        return defeated;
    }

    @Override
    public void setDefeated(boolean value) {
        defeated = value;
    }

    @Override
    public int getNumCosmicCredits() {
        return numCosmicCredits;
    }

    @Override
    public void acceptOrDeclineReward(Player player){

        Scanner scanner = new Scanner(System.in);

        System.out.println("Vuoi accettare la ricompensa? (y/n)");
        String input = scanner.nextLine();

        if (input.equals("y")) {
            acceptReward(player);
        }

        else {
            declineReward(player);
        }

    }

    @Override
    public void acceptReward(Player player) {
        player.setNumCosmicCredits(player.getNumCosmicCredits() + getNumCosmicCredits());
        this.getGame().getFlightBoard().moveRocket(player.getRocket(), -getDayToUse());
    }

    @Override
    public void attackResult(Player player){

    }

    @Override
    public List<Shot> getShotsList() {
        return null;
    }


    @Override
    public void defeated(Player player, int pos) throws Exception {

    }

    @Override
    public void setShotsDirections(int value){

    }

    @Override
    public int getShotsDirections(int index){
        return 0;
    }

    @Override
    public void setValidShots(boolean value){

    }

    @Override
    public boolean getValidShots(int index){
        return false;
    }


}
