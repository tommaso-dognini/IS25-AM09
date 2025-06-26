package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;
import java.util.*;

/**
 * Represents a Slavers card in the Galaxy Trucker game.
 * This is a type of Advanced Enemy card that specifically targets crew members.
 * 
 * Slavers are enemies that attempt to capture crew members from player ships.
 * Players must use their fire power to defeat the slavers, or they will lose
 * crew members from their cabins. This card is particularly dangerous for
 * players who rely heavily on crew for their ship operations.
 * 
 * The card manages crew removal mechanics and combat resolution against slavers.
 * 
 * @author Galaxy Trucker Team
 * @version 1.0
 */
public class SlaversCard extends AdvancedEnemiesCard {
    private final int crewNumberToRemove;
    private int remainingToRemove;

    /**
     * Instantiates a new Slavers card.
     *
     * @param name               the name
     * @param dayToUse           the day to use
     * @param usableOnce         the usable once
     * @param game               the game
     * @param level              the level
     * @param path               the path
     * @param numCosmicCredits   the num cosmic credits
     * @param firePower          the fire power
     * @param crewNumberToRemove the crew number to remove
     */
    public SlaversCard(String name, int dayToUse, boolean usableOnce, Game game, int level, String path,
                       int numCosmicCredits, int firePower, int crewNumberToRemove) {
        super(name, dayToUse, usableOnce, game, level, path, numCosmicCredits, firePower);
        this.crewNumberToRemove = crewNumberToRemove;
        this.remainingToRemove = crewNumberToRemove;
    }

    @Override
    public String getCardType() {
        return "SLAVERS";
    }

    @Override
    public String getTypeSpecificDetails() {
        StringBuilder details = new StringBuilder();
        details.append("Type: ").append(getCardType()).append("\n");
        details.append("Cosmic credits: ").append(getNumCosmicCredits()).append("\n");
        details.append("Fire power: ").append(getFirePower()).append("\n");
        details.append("Crew to remove: ").append(getCrewNumberToRemove()).append("\n");
        return details.toString();
    }

    @Override
    public Map<String, Object> getCardSpecificParameters() {
        Map<String, Object> params = new HashMap<>();
        params.put("num_cosmic_credits", getNumCosmicCredits());
        params.put("fire_power", getFirePower());
        params.put("crew_number_to_remove", getCrewNumberToRemove());
        return params;
    }

    @Override
    public int getCrewNumberToRemove() {
        return crewNumberToRemove;
    }

    public int getRemainingToRemove() {
        return remainingToRemove;
    }

    @Override
    public void setRemainingToRemove(int remainingToRemove) {
        this.remainingToRemove = remainingToRemove;
    }

    @Override
    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
        if (this.game.getInternalState() != 1 || !this.game.getCurrentCard().getName().equals("Slavers")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != this.game.getCurrentPlayer()) {
            throw new Exception("The player cannot perform the requested action");
        }
        ShipComponent cabin = player.getShipBoard().getComponent(x, y);
        if (player.getShipBoard().getAllComponents(ShipComponentType.CABIN).contains(cabin) == false) {
            throw new Exception("The component is not present in the current player's ship board");
        }
        if (cabin.getType() != ShipComponentType.CABIN) {
            throw new Exception("The component is not a cabin");
        }
        if (getRemainingToRemove() <= 0) {
            throw new Exception("Error in counting inhabitants to remove");
        }
        try {
            cabin.removeAnAstroDude();
        } catch (Exception e) {
            throw new Exception(e);
        }
        setRemainingToRemove(getRemainingToRemove() - 1);
        super.sendCrewUpdate(player);
        System.out.println("Inhabitant removed. Remaining to remove: " + getRemainingToRemove());
        super.game.sendConfirmMessage(player.getName(), "Inhabitant removed. Remaining to remove: " + getRemainingToRemove());
        super.game.updateShipBoard(player);
        if (getRemainingToRemove() == 0) {
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
    }

    @Override
    public void setProperNumberToRemove(Player player) throws Exception {
        if (player != this.game.getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }
        ShipBoard shipBoard = player.getShipBoard();
        setRemainingToRemove(crewNumberToRemove);
        int totalAvailable = 0;
        // Get all the coordinates of the cabins
        List<int[]> cabinCoordinates = shipBoard.getAllCoordinates(ShipComponentType.CABIN);
        for (int[] coord : cabinCoordinates) {
            ShipComponent cabin = shipBoard.getComponent(coord[0], coord[1]);
            totalAvailable += cabin.getInhabitants().size();
        }
        if (totalAvailable < crewNumberToRemove) {
            System.out.println("Not enough inhabitants available. Maximum removable inhabitants: " + totalAvailable);
            super.game.sendConfirmMessage(player.getName(), "Not enough inhabitants available. Maximum removable inhabitants: " + totalAvailable);
            setRemainingToRemove(totalAvailable);
        }
        System.out.println("Inhabitants to remove: " + getRemainingToRemove());
        super.game.sendConfirmMessage(player.getName(), "Inhabitants to remove: " + getRemainingToRemove());
        super.sendCrewUpdate(player);
        if (getRemainingToRemove() == 0) {
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        } else {
            this.game.setInternalState(1);
        }
    }

    @Override
    public void attackResult(Player player) throws Exception {
        if (this.game.getInternalState() != 0 || !this.game.getCurrentCard().getName().equals("Slavers")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != this.game.getCurrentPlayer()) {
            throw new Exception("The selected player cannot perform the requested action");
        }
        double totalFirePower = super.getFireOrCannonPower();
        super.game.sendConfirmMessage(player.getName(), "Total fire power: " + totalFirePower);
        System.out.println("Potenza di fuoco complessiva: " + totalFirePower);
        if (totalFirePower > getFirePower()) {
            super.game.sendConfirmMessage(player.getName(), "You defeated the opponent!");
            System.out.println("Hai sconfitto l'avversario!");
            super.defeated = true;
            this.game.setInternalState(4);
        } else if (totalFirePower < getFirePower()) {
            super.game.sendConfirmMessage(player.getName(), "You did not defeat the opponent!");
            System.out.println("Non hai sconfitto l'avversario!");
            setProperNumberToRemove(player);
        } else {
            super.game.sendConfirmMessage(player.getName(), "It's a tie!");
            System.out.println("Pareggio!");
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
    }

    @Override
    public void acceptReward(Player player) throws Exception {
        if (this.game.getInternalState() != 4 || !this.game.getCurrentCard().getName().equals("Slavers")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != this.game.getCurrentPlayer()) {
            throw new Exception("The selected player cannot execute the requested action");
        }
        if (getDefeated()) {
            player.setNumCosmicCredits(player.getNumCosmicCredits() + getNumCosmicCredits());
            this.getGame().getFlightBoard().moveRocket(player.getRocket(), -getDayToUse());
            super.game.updateShipBoard(player);
            System.out.println("Reward accepted. Your total cosmic credits: " + player.getNumCosmicCredits());
            System.out.println("Your rocket position: lap: " + player.getRocket().getLap() + " position: " + game.getFlightBoard().getRocketPosition(player.getRocket()));
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        } else {
            throw new Exception("Advanced Enemy Card not defeated!");
        }
    }

    @Override
    public void declineReward(Player player) throws Exception {
        if (this.game.getInternalState() != 4 || !this.game.getCurrentCard().getName().equals("Slavers")
                || this.game.getStatesMap().get("TURN") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (player != this.game.getCurrentPlayer()) {
            throw new Exception("The selected player cannot execute the requested action");
        }
        if (getDefeated()) {
            System.out.println("Reward declined");
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        } else {
            throw new Exception("Advanced Enemy Card not defeated!");
        }
    }

    @Override
    public void applyEffectCard() throws Exception {
        try {
            this.attackResult(this.game.getCurrentPlayer());
        } catch (Exception e) {
            throw new Exception(e);
        }
    }
}