package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents an Open Space card in the game.
 * <p>
 * This card allows the player to advance their rocket based on engine power. If the player has no engine power, they leave the game.
 * Handles state transitions and effect application for the open space event.
 * </p>
 */
public class OpenSpaceCard extends Card {
    /**
     * Constructs an OpenSpaceCard.
     *
     * @param name         the name of the card
     * @param dayToUse     the day when the card can be used
     * @param usableOnce   true if the card can only be used once
     * @param game         the current game instance
     * @param level        the level of the card
     * @param path         the image path for the card
     */
    public OpenSpaceCard(String name, int dayToUse, boolean usableOnce, Game game, int level, String path) {
        super(name, dayToUse, usableOnce, game, level, path);
    }

    /**
     * Returns a map of card-specific parameters for serialization or UI.
     *
     * @return an empty map (no specific parameters for this card)
     */
    @Override
    public Map<String, Object> getCardSpecificParameters() {
        // Solo dayToUse, già aggiunto nei parametri comuni
        return new HashMap<>();
    }

    /**
     * Returns the type of this card.
     *
     * @return the card type string
     */
    @Override
    public String getCardType() {
        return "OPEN_SPACE";
    }

    /**
     * Returns a string with details specific to this card type.
     *
     * @return details string
     */
    @Override
    public String getTypeSpecificDetails() {
        return "Type: " + getCardType() + "\n";
    }

    /**
     * Applies the effect of the card to the given player. If the player has no engine power, they leave the game. Otherwise, advances the rocket.
     * Handles state transitions after the effect.
     *
     * @param player the current player
     * @throws Exception if the action is invalid or the rocket position is not found
     */
    @Override
    public void accept(Player player) throws Exception {
        if (super.getGame().getInternalState() != 0 || !super.getGame().getCurrentCard().getName().equals("OpenSpace")
                || this.game.getStatesMap().get("TURN") != this.game.getState())
        {
            throw new Exception("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player is not the current player");
        }

        int totalEnginePower = (int) super.getFireOrCannonPower();

        if (totalEnginePower == 0)
        {
            super.game.gameLeaveGame(player);
            if(!super.game.getState().equals(super.game.getStatesMap().get("REWARD")))
            {
                super.getGame().setInternalState(-1);
                this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
                this.game.getState().checkTurn();
            }
        }
        else {
            try {
                super.game.sendConfirmMessage(player.getName(), " Advancement of your rocket by " + totalEnginePower + " spaces");
                System.out.println("Avanzamento di " + totalEnginePower + " caselle in corso... Posizione attuale: "
                        + super.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
            } catch (Exception e) {
                throw new Exception("Rocket position not found");
            }
            super.getGame().getFlightBoard().moveRocket(player.getRocket(), totalEnginePower);
            try {
                System.out.println(player.getName() + ": Avanzamento completato! Nuova posizione: "
                        + super.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
            } catch (Exception e) {
                throw new Exception("Rocket position not found");
            }
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
    }

    /**
     * Executes the effect of the card by applying the accept effect to the current player.
     *
     * @throws Exception if an error occurs during the effect application
     */
    @Override
    public void applyEffectCard() throws Exception {
        try {
            this.accept(super.getGame().getCurrentPlayer());
        } catch (Exception e) {
            throw new Exception(e);
        }
    }
}