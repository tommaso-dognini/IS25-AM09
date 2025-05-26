package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;
import java.util.*;

/**
 * Represents a Slavers card in the game.
 * <p>
 * Handles the logic for removing crew members, reward management, and player interactions during a slavers event.
 * Manages state transitions, removal of inhabitants, and effect application for each slavers action.
 */
public class SlaversCard extends AdvancedEnemiesCard {
    private final int crewNumberToRemove;
    private int remainingToRemove;

    /**
     * Constructs a SlaversCard with the specified parameters.
     *
     * @param name the name of the card
     * @param dayToUse the day when the card can be used
     * @param usableOnce if the card can be used only once
     * @param game the current game instance
     * @param level the level of the card
     * @param path the image path for the card
     * @param numCosmicCredits number of cosmic credits associated with the card
     * @param firePower the fire power of the card
     * @param crewNumberToRemove the number of crew members to remove as part of the card's effect
     */
    public SlaversCard(String name, int dayToUse, boolean usableOnce, Game game, int level, String path,
                       int numCosmicCredits, int firePower, int crewNumberToRemove) {
        super(name, dayToUse, usableOnce, game, level, path, numCosmicCredits, firePower);
        this.crewNumberToRemove = crewNumberToRemove;
        this.remainingToRemove = crewNumberToRemove;
    }

    /**
     * Returns the type of this card.
     * @return the card type string
     */
    @Override
    public String getCardType() {
        return "SLAVERS";
    }

    /**
     * Returns a string with details specific to this card type.
     * @return details string
     */
    @Override
    public String getTypeSpecificDetails() {
        StringBuilder details = new StringBuilder();
        details.append("Type: ").append(getCardType()).append("\n");
        details.append("Cosmic credits: ").append(getNumCosmicCredits()).append("\n");
        details.append("Fire power: ").append(getFirePower()).append("\n");
        details.append("Crew to remove: ").append(getCrewNumberToRemove()).append("\n");
        return details.toString();
    }

    /**
     * Returns a map of card-specific parameters for serialization or UI.
     * @return a map with cosmic credits, fire power, and crew number to remove
     */
    @Override
    public Map<String, Object> getCardSpecificParameters() {
        Map<String, Object> params = new HashMap<>();
        params.put("num_cosmic_credits", getNumCosmicCredits());
        params.put("fire_power", getFirePower());
        params.put("crew_number_to_remove", getCrewNumberToRemove());
        return params;
    }

    /**
     * Returns the number of crew members to remove.
     * @return the crew number to remove
     */
    @Override
    public int getCrewNumberToRemove() {
        return crewNumberToRemove;
    }

    /**
     * Returns the remaining number of crew members to remove.
     * @return the remaining crew members to remove
     */
    public int getRemainingToRemove() {
        return remainingToRemove;
    }

    /**
     * Sets the remaining number of crew members to remove.
     * @param remainingToRemove the new remaining crew removal count
     */
    @Override
    public void setRemainingToRemove(int remainingToRemove) {
        this.remainingToRemove = remainingToRemove;
    }

    /**
     * Removes an inhabitant from a player's cabin at the specified coordinates. Validates the game state before attempting removal.
     * @param player the current player
     * @param x the x coordinate on the ship board
     * @param y the y coordinate on the ship board
     * @throws Exception if the action is invalid or an error occurs during removal
     */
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

    /**
     * Sets the proper number of inhabitants to remove based on the player's ship board. Calculates the total available inhabitants and adjusts the removal count accordingly.
     * @param player the current player
     * @throws Exception if the player is not authorized to perform this action
     */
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

    /**
     * Processes the attack result for the Slavers card. Compares the total fire power with the required fire power, determines victory or defeat, and updates the game state accordingly.
     * @param player the current player
     * @throws Exception if the action is invalid
     */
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

    /**
     * Accepts the reward for the player if the card has been defeated. Updates the player's cosmic credits and adjusts the rocket's position.
     * @param player the player accepting the reward
     * @throws Exception if the reward cannot be accepted due to invalid action or card state
     */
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
            System.out.println("Reward accepted. Your total cosmic credits: " + player.getNumCosmicCredits());
            System.out.println("Your rocket position: lap: " + player.getRocket().getLap() + " position: " + game.getFlightBoard().getRocketPosition(player.getRocket()));
            this.game.setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        } else {
            throw new Exception("Advanced Enemy Card not defeated!");
        }
    }

    /**
     * Declines the reward for the player if the card has been defeated. Updates the game state to reflect the declined reward.
     * @param player the player declining the reward
     * @throws Exception if the reward cannot be declined because the card is not defeated or other invalid action
     */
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

    /**
     * Applies the effect of the Slavers card. Delegates the processing to the attackResult method for the current player.
     * @throws Exception if an error occurs during the effect application
     */
    @Override
    public void applyEffectCard() throws Exception {
        try {
            this.attackResult(this.game.getCurrentPlayer());
        } catch (Exception e) {
            throw new Exception(e);
        }
    }
}