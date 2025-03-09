package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public abstract class AdvancedEnemiesCard extends Card {
    protected final int numCosmicCredits;
    protected boolean defeatedOrAllAttacked;
    protected List<Player> defeatedPlayers;
    protected final int firePower;

    public AdvancedEnemiesCard(String name, int dayToUse, boolean usableOnce, Game game,
                               int numCosmicCredits, int firePower) {
        super(name, dayToUse, usableOnce, game);
        this.numCosmicCredits = numCosmicCredits;
        this.firePower = firePower;
        this.defeatedOrAllAttacked = false;
        this.defeatedPlayers = new ArrayList<>();
    }

    public int getFirePower() {
        return firePower;
    }

    public void addDefeatedPlayer(Player player) {
        defeatedPlayers.add(player);
    }

    public boolean getDefeatedOrAllAttacked() {
        return defeatedOrAllAttacked;
    }

    public void setDefeatedOrAllAttacked(boolean value) {
        defeatedOrAllAttacked = value;
    }

    public int getNumCosmicCredits() {
        return numCosmicCredits;
    }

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

    public void acceptReward(Player player) {
        player.setNumCosmicCredits(player.getNumCosmicCredits() + numCosmicCredits);
        this.getGame().getFlightBoard().moveRocket(player.getRocket(), -getDayToUse());
        return;
    }

    public abstract void attackResult(Player player);

}
