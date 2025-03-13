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
    public void accept(Player player) throws Exception {
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }

        int totalEnginePower = (int) super.getFireOrCannonPower();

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
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("Il giocatore selezionato non può eseguire l'azione richiesta");
        }

        try {
            System.out.println(player.getName() + " ha rifiutato la carta. Nessun avanzamento effettuato. Posizione attuale: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
        } catch (Exception e) {
            throw new Exception("posizione del razzo non trovata");
        }

    }
}