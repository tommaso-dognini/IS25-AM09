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

    public void showEnginePower(List<Player> players){
        for (Player player : players) {
            System.out.println(player.getName() + " has a engine power of " + player.getShipBoard().getAllComponents(ShipComponentType.ENGINE).size());
        }
    }


    public void accept(Player player) {
        // Get the player's ship board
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

        totalEnginePower += super.applyAlienBonus(player, InhabitantsType.BROWN_ALIEN);

        // Move player's rocket
        System.out.println("Avanzamento di" + totalEnginePower + " caselle in corso... Posizione attuale: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
        this.getGame().getFlightBoard().moveRocket(player.getRocket(), totalEnginePower);
        System.out.println("Avanzamento completato! Nuova posizione: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
    }

    public void decline(Player player) {

        System.out.println(player.getName() + " ha rifiutato la carta. Nessun avanzamento effettuato. Posizione attuale: " + this.getGame().getFlightBoard().getRocketPosition(player.getRocket()));

    }
}