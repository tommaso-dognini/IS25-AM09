package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;

import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

/**
 * The type Epidemy card.
 */
public class EpidemyCard extends Card {

    /**
     * Instantiates a new Epidemy card.
     *
     * @param name       the name
     * @param dayToUse   the day to use
     * @param usableOnce the usable once
     * @param game       the game
     * @param level      the level
     * @param path       the path
     */
    public EpidemyCard(String name, int dayToUse, boolean usableOnce, Game game, int level, String path) {
        super(name, dayToUse, usableOnce, game, level, path);
    }

    @Override
    public Map<String, Object> getCardSpecificParameters() {
        // Solo dayToUse, già aggiunto nei parametri comuni
        return new HashMap<>();
    }

    @Override
    public String getCardType() {
        return "EPIDEMY";
    }

    @Override
    public String getTypeSpecificDetails() {
        return "Type: " + getCardType() + "\n";
    }

    @Override
    public void applyPenalty(Player player) throws Exception {
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player is not the current player");
        }

        System.out.println("Applicazione dell'Epidemia per il giocatore: " + player.getName());
        super.game.sendConfirmMessage(player.getName(), " Applying epidemy for player:" + player.getName());

        // Get the player's ship board
        ShipBoard board = player.getShipBoard();

        // Get all the coordinates of the cabins
        List<int[]> cabinCoordinates = board.getAllCoordinates(ShipComponentType.CABIN);
        List<ShipComponent> interconnectedCabins = new ArrayList<>();

        // Check each cabin and its interconnections
        for (int[] coord : cabinCoordinates) {
            // Get the cabin at the coordinate
            ShipComponent cabin = board.getComponent(coord[0], coord[1]);

            // Check if the cabin is occupied
            List<InhabitantsType> inhabitants = cabin.getInhabitants();
            if (inhabitants.isEmpty()) {
                continue;
            }

            // Retrieve connected components and verify if another occupied cabin is linked
            List<ShipComponent> connected = board.getConnectedComponents(coord[0], coord[1]);
            boolean isInterconnected = false;
            for (ShipComponent connectedComponent : connected) {
                if (connectedComponent.getType() == ShipComponentType.CABIN) {
                    if (!connectedComponent.getInhabitants().isEmpty()) {
                        isInterconnected = true;
                        break;
                    }
                }
            }

            if (isInterconnected) {
                interconnectedCabins.add(cabin);
            }
        }

        // For each interconnected cabin, remove an inhabitant automatically
        for (ShipComponent cabin : interconnectedCabins) {
            int[] cabinCoord = null;
            try {
                cabinCoord = board.getComponentCoordinates(cabin);
            } catch (Exception e) {
                throw new Exception("Error in getting the coordinates of the cabin");
            }
            System.out.println("Cabina in posizione (" + cabinCoord[0] + ", " + cabinCoord[1] + ") occupata da:");
            super.game.sendConfirmMessage(player.getName(), "Cabin in position (" + cabinCoord[0] + ", " + cabinCoord[1] + ") occupied by: ");
            List<InhabitantsType> inhabitants = cabin.getInhabitants();
            for (int i = 0; i < inhabitants.size(); i++) {
                System.out.println("[" + i + "] " + inhabitants.get(i));
            }
            cabin.removeAnAstroDude();
            System.out.println("Rimosso automaticamente un membro dell'equipaggio dalla cabina in posizione ("
                    + cabinCoord[0] + ", " + cabinCoord[1] + ").");
            super.game.sendConfirmMessage(player.getName(), "Removed automatically a crew member from the cabin in position ("
                    + cabinCoord[0] + ", " + cabinCoord[1] + ").");
        }
        super.game.updateShipBoard(player);
        super.getGame().setInternalState(-1);
        this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
        this.game.getState().checkTurn();
    }

    @Override
    public void applyEffectCard() throws Exception {
        try {
            this.applyPenalty(super.getGame().getCurrentPlayer());
        } catch (Exception e) {
            throw new Exception(e);
        }
    }
}