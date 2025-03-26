package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Game.GameStatus;
import it.polimi.ingsw.is25am09.Player.Player;

/* CONTROLLI SOLO SU FUNZIONI ESPOSTE NELL'INTERFACCIA, LE ALTRE NO.
OGNI VOLTA CHE PASSO AL GIOCATORE SUCCESSIVO DEVO RIMETTERE LO STATO A 0
state = 0 -> use the card
state = -1 -> effect finished
 */

public class OpenSpaceCard extends Card {
    public OpenSpaceCard(String name, int dayToUse, boolean usableOnce, Game game, int level) {
        super(name, dayToUse, usableOnce, game, level);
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
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
        else {
            try {
                System.out.println("Avanzamento di " + totalEnginePower + " caselle in corso... Posizione attuale: " + super.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
            } catch (Exception e) {
                throw new Exception("Rocket position not found");
            }
            super.getGame().getFlightBoard().moveRocket(player.getRocket(), totalEnginePower);
            try {
                System.out.println(player.getName() + ": Avanzamento completato! Nuova posizione: " + super.getGame().getFlightBoard().getRocketPosition(player.getRocket()));
            } catch (Exception e) {
                throw new Exception("Rocket position not found");
            }
            super.getGame().setInternalState(-1);
            this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
            this.game.getState().checkTurn();
        }
    }

    @Override
    public void applyEffectCard() throws Exception{
        try {
            this.accept(super.getGame().getCurrentPlayer());
        } catch (Exception e) {
            throw new Exception(e);
        }
    }
}