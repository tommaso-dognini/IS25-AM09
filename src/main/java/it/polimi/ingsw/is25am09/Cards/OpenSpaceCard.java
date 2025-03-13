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
            if (player.getShipBoard().getAllComponents(ShipComponentType.ENGINE).size() == 0) {
                System.out.println("You have no engine components, you lose the game!");
                super.getGame().leaveGame(player);
            }
        }
    }

    @Override
    public void accept(Player player) throws Exception {
        int totalEnginePower = (int)super.getFireOrCannonPower();

        // Move player's rocket
        try {
            System.out.println("Avanzamento di" + totalEnginePower + " caselle in corso... Posizione attuale: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
        } catch (Exception e) {
            throw new Exception("posizione del razzo non trovata");
        }
        this.getGame().getFlightBoard().moveRocket(player.getRocket(), totalEnginePower);
        try {
            System.out.println("Avanzamento completato! Nuova posizione: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
        } catch (Exception e) {
            throw new Exception("posizione del razzo non trovata");
        }
    }

    @Override
    public void decline(Player player) throws Exception {

        try {
            System.out.println(player.getName() + " ha rifiutato la carta. Nessun avanzamento effettuato. Posizione attuale: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
        } catch (Exception e) {
            throw new Exception("posizione del razzo non trovata");
        }

    }
}