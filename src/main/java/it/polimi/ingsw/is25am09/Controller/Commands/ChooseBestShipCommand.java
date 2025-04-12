package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class ChooseBestShipCommand extends Command {

    private final Player playerWithBestShip;

    public ChooseBestShipCommand(GameInterface game, Player player, String id, Player playerWithBestShip) {
        super(game, player, id);
        this.playerWithBestShip = playerWithBestShip;
    }

    @Override
    public void execute() {
        game.chooseBestShip(player, playerWithBestShip);
    }
}
