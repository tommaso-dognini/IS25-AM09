package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import java.util.List;
import java.util.Scanner;
import it.polimi.ingsw.is25am09.Boards.*;
import it.polimi.ingsw.is25am09.ShipComponents.*;

public class OpenSpaceCard extends Card {
    public OpenSpaceCard(String name, int dayToUse, boolean usableOnce, Game game) {
        super(name, dayToUse, usableOnce, game);
    }

    @Override
    public void showEnginePower(List<Player> players){
        for (Player player : players) {
            System.out.println(player.getName() + " has a engine power of " + player.getShipBoard().getAllComponents(ShipComponentType.ENGINE).size());
        }
    }

    @Override
    public void accept(Player player) {
        int totalEnginePower = super.enginePower(player);

        // Move player's rocket
        System.out.println("Avanzamento di" + totalEnginePower + " caselle in corso... Posizione attuale: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
        this.getGame().getFlightBoard().moveRocket(player.getRocket(), totalEnginePower);
        System.out.println("Avanzamento completato! Nuova posizione: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
    }

    @Override
    public void decline(Player player) {

        System.out.println(player.getName() + " ha rifiutato la carta. Nessun avanzamento effettuato. Posizione attuale: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));

    }
}