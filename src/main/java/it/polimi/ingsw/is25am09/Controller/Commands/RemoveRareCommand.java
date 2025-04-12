package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class RemoveRareCommand extends Command {

    private final int x;
    private final int y;
    private final int quantity;

    public RemoveRareCommand(GameInterface game, Player player, String id, int x, int y, int quantity){
        super(game, player, id);
        this.x=x;
        this.y=y;
        this.quantity=quantity;
    }

    @Override
    public void execute() {
        game.removeRare(x, y, quantity, player);
    }
}
