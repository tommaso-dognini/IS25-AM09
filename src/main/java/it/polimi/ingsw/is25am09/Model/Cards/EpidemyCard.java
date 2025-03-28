package it.polimi.ingsw.is25am09.Model.Cards;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;

import java.util.List;
import java.util.ArrayList;

public class EpidemyCard extends Card {

    public EpidemyCard(String name, int dayToUse, boolean usableOnce, Game game, int level) {
        super(name, dayToUse, usableOnce, game, level);
    }

    @Override
    public void applyPenalty(Player player) throws Exception{
        if(player != super.getGame().getCurrentPlayer()){
            throw new Exception("The selected player is not the current player");
        }

        System.out.println("Applicazione dell'Epidemia per il giocatore: " + player.getName());

        // Get the player's ship board
        ShipBoard board = player.getShipBoard();

        // Get all the coordinates of the cabins
        List<int[]> cabinCoordinates = board.getAllCoordinates(ShipComponentType.CABIN);
        List<ShipComponent> interconnectedCabins = new ArrayList<>();

        // For each cabin occupied, check if it is interconnected with another cabin occupied
        for (int[] coord : cabinCoordinates) {
            // Get the cabin at the coordinate
            ShipComponent cabin = board.getComponent(coord[0], coord[1]);

            // Check if the cabin is occupied
            List<InhabitantsType> inhabitants = cabin.getInhabitants();
            if (inhabitants.isEmpty()) {
                continue; // If the cabin is not occupied, skip to the next one
            }

            // Check if the cabin is interconnected with another occupied cabin
            List<ShipComponent> connected = board.getConnectedComponents(coord[0], coord[1]);
            boolean isInterconnected = false;

            // For each connected component, check if those are cabins and if they are occupied
            for (ShipComponent connectedComponent : connected) {
                if (connectedComponent.getType() == ShipComponentType.CABIN) {
                    if (!connectedComponent.getInhabitants().isEmpty()) {
                        isInterconnected = true;
                        break;
                    }
                }
            }

            // If the cabin is interconnected, add it to the list
            if (isInterconnected) {
                interconnectedCabins.add(cabin);
            }
        }

        // For each interconnected cabin, ask the player to remove an inhabitant
        for (ShipComponent cabin : interconnectedCabins) {
            // Get the coordinates of the cabin and print the inhabitants
            int[] cabinCoord = null;
            try {
                cabinCoord = board.getComponentCoordinates(cabin);
            } catch (Exception e) {
                throw new Exception("Error in getting the coordinates of the cabin");
            }
            System.out.println("Cabina in posizione (" + cabinCoord[0] + ", " + cabinCoord[1] + ") occupata da:");
            List<InhabitantsType> inhabitants = cabin.getInhabitants();
            for (int i = 0; i < inhabitants.size(); i++) {
                System.out.println("[" + i + "] " + inhabitants.get(i));
            }

            // Remove automatically one inhabitant
            cabin.removeAnAstroDude();
            System.out.println("Rimosso automaticamente un membro dell'equipaggio dalla cabina in posizione ("
                    + cabinCoord[0] + ", " + cabinCoord[1] + ").");
        }
        super.getGame().setInternalState(-1);
        this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
        this.game.getState().checkTurn();
    }

    @Override
    public void applyEffectCard() throws Exception{
        try {
            this.applyPenalty(super.getGame().getCurrentPlayer());
        } catch (Exception e) {
            throw new Exception(e);
        }
    }
}

