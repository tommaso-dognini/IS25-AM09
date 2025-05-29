package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * The type Open space card.
 */
public class OpenSpaceCard extends Card {
    /**
     * Instantiates a new Open space card.
     *
     * @param name       the name
     * @param dayToUse   the day to use
     * @param usableOnce the usable once
     * @param game       the game
     * @param level      the level
     * @param path       the path
     */
    public OpenSpaceCard(String name, int dayToUse, boolean usableOnce, Game game, int level, String path) {
        super(name, dayToUse, usableOnce, game, level, path);
    }

    @Override
    public Map<String, Object> getCardSpecificParameters() {
        // Solo dayToUse, già aggiunto nei parametri comuni
        return new HashMap<>();
    }

    @Override
    public String getCardType() {
        return "OPEN_SPACE";
    }

    @Override
    public String getTypeSpecificDetails() {
        return "Type: " + getCardType() + "\n";
    }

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

    @Override
    public void applyEffectCard() throws Exception {
        try {
            this.accept(super.getGame().getCurrentPlayer());
        } catch (Exception e) {
            throw new Exception(e);
        }
    }
}