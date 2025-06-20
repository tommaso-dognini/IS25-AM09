package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;

import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

/**
 * Represents an Abandoned Ship card in the Galaxy Trucker game.
 * This card allows players to gain cosmic credits by paying with crew members.
 * 
 * When encountering an abandoned ship, players can choose to explore it
 * by removing crew members from their ship. In exchange, they receive
 * cosmic credits as a reward.
 * 
 * The card requires a certain number of crew members to be removed,
 * and provides a fixed number of cosmic credits as reward.
 * 
 * @author Galaxy Trucker Team
 * @version 1.0
 */
public class AbandonedShipCard extends Card {
    private int priceInCrew;
    private final int numCosmicCredits;
    private int removedCount;

    /**
     * Constructs a new Abandoned Ship card with specified parameters.
     * This card requires players to sacrifice crew members in exchange for cosmic credits.
     *
     * @param name             the name of the card
     * @param dayToUse         the day number when this card appears during flight
     * @param usableOnce       whether this card can only be used once
     * @param game             reference to the current game instance
     * @param level            the difficulty level of this card
     * @param path             the file path to the card's image
     * @param priceInCrew      the number of crew members required to explore the ship
     * @param numCosmicCredits the number of cosmic credits rewarded for exploration
     */
    public AbandonedShipCard(String name, int dayToUse, boolean usableOnce, Game game, int level, String path,
                             int priceInCrew, int numCosmicCredits) {
        super(name, dayToUse, usableOnce, game, level, path);
        this.priceInCrew = priceInCrew;
        this.numCosmicCredits = numCosmicCredits;
        this.removedCount = 0;
    }

    @Override
    public Map<String, Object> getCardSpecificParameters() {
        Map<String, Object> params = new HashMap<>();
        params.put("price_in_crew", getPriceInCrew());
        params.put("num_cosmic_credits", getNumCosmicCredits());
        return params;
    }

    @Override
    public String getCardType() {
        return "ABANDONED_SHIP";
    }

    @Override
    public String getTypeSpecificDetails() {
        StringBuilder details = new StringBuilder();
        details.append("Type: ").append(getCardType()).append("\n");
        details.append("Price in crew: ").append(getPriceInCrew()).append("\n");
        details.append("Cosmic credits: ").append(getNumCosmicCredits()).append("\n");
        return details.toString();
    }

    @Override
    public int getPriceInCrew() {
        return priceInCrew;
    }

    @Override
    public void decreasePriceInCrew() throws Exception {
        if (priceInCrew > 0) {
            priceInCrew--;
        } else {
            throw new Exception("Already removed the required number of crew members");
        }
    }

    @Override
    public int getNumCosmicCredits() {
        return numCosmicCredits;
    }

    @Override
    public void acceptPaymentAndReward(Player player) throws Exception {
        if (super.getGame().getInternalState() != 0 || !super.getGame().getCurrentCard().getName().equals("AbandonedShip")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }

        if (this.removedCount >= this.priceInCrew) {
            throw new Exception("You have already removed the required number of crew members");
        }

        ShipBoard board = player.getShipBoard();
        List<int[]> cabinCoords = board.getAllCoordinates(ShipComponentType.CABIN);
        int removedCount = 0;
        int penalty = priceInCrew;
        int totalCrew = 0;

        // While the number of removed crew members is less than the penalty
        System.out.println("Devi rimuovere " + (penalty - removedCount) + " membri dell'equipaggio.");
        super.game.sendConfirmMessage(player.getName(), " You have to remove " + (penalty - removedCount) + " crew members.");

        // Get the list of cabins with crew members
        List<ShipComponent> cabinsWithCrew = new ArrayList<>();
        for (int[] coord : cabinCoords) {
            ShipComponent cabin = board.getComponent(coord[0], coord[1]);
            if (!cabin.getInhabitants().isEmpty()) {
                cabinsWithCrew.add(cabin);
                totalCrew += cabin.getInhabitants().size();
            }
        }

        // If there are no cabins with crew members, break the loop
        if (cabinsWithCrew.isEmpty()) {
            throw new Exception("The player has no crew members to remove");
        }

        if (totalCrew < priceInCrew) {
            throw new Exception("The player does not have enough crew members to remove");
        }

        // Print the list of cabins with crew members
        System.out.println("Lista delle cabine con equipaggio:");
        super.game.sendConfirmMessage(player.getName(), "Cabins with crew members:");
        for (int i = 0; i < cabinsWithCrew.size(); i++) {
            int[] cCoord;
            try {
                cCoord = board.getComponentCoordinates(cabinsWithCrew.get(i));
            } catch (Exception e) {
                throw new Exception("Error in getting the coordinates of the cabin");
            }
            System.out.println("[" + i + "] Cabina in posizione (" + cCoord[0] + ", " + cCoord[1] + "): " + cabinsWithCrew.get(i).getInhabitants());
            super.game.sendConfirmMessage(player.getName(), "[" + i + "] Cabin in position (" + cCoord[0] + ", " + cCoord[1] + "): " + cabinsWithCrew.get(i).getInhabitants());
        }
        super.sendCrewUpdate(player);
        super.getGame().setInternalState(2);
    }

    @Override
    public void addCosmicCredits(Player player) throws Exception {
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }
        player.setNumCosmicCredits(player.getNumCosmicCredits() + this.numCosmicCredits);

        this.getGame().getFlightBoard().moveRocket(player.getRocket(), -super.dayToUse);

        GameUpdateMessage update = super.game.createUpdateWithBuilder(
                "ADDED_COSMIC_CREDITS",
                "New cosmic credits added",
                false, // broadcast a tutti
                player.getName(),
                message -> {
                    message.addModelUpdate("your_cosmic_credits", player.getNumCosmicCredits());
                }
        );

        super.game.sendModelUpdate(update);

        this.setUsed();
        super.getGame().setInternalState(-1);
        this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
        this.game.getState().checkTurn();
    }

    @Override
    public void removeAstro(int x, int y, Player player) throws Exception {
        if (super.getGame().getInternalState() != 2 || !super.getGame().getCurrentCard().getName().equals("AbandonedShip")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player is not the current player");
        }
        if (removedCount >= this.priceInCrew) {
            throw new Exception("You have already removed the required number of crew members");
        }
        ShipComponent selected;
        try {
            selected = super.getGame().getCurrentPlayer().getShipBoard().getComponent(x, y);
        } catch (Exception e) {
            throw new Exception("Errore in getComponent");
        }

        if (selected == null || selected.getType() != ShipComponentType.CABIN) {
            throw new Exception("The selected component is not a cabin");
        }

        if (selected.getInhabitants().isEmpty()) {
            throw new Exception("The selected cabin has no crew members");
        }

        selected.removeAnAstroDude();
        super.game.updateShipBoard(player);
        this.removedCount++;
        if (removedCount == this.priceInCrew) {
            super.getGame().setInternalState(3);
            this.addCosmicCredits(super.getGame().getCurrentPlayer());
        }
        else  {
            super.sendCrewUpdate(player);
        }
    }

    @Override
    public void decline(Player player) throws Exception {
        if (super.getGame().getInternalState() != 0 || !super.getGame().getCurrentCard().getName().equals("AbandonedShip")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }

        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }
        System.out.println("Hai rifiutato la carta");
        super.game.sendConfirmMessage(player.getName(), "You have declined the card");
        super.getGame().setInternalState(-1);
        this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
        this.game.getState().checkTurn();
    }
}