package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

public class RemoveResourcesCommand extends Command {

    private final int x;
    private final int y;
    private final ResourceType resourceType;
    private final int quantity;

    public RemoveResourcesCommand(GameInterface game, Player player, String id, int x, int y, ResourceType resourceType, int quantity) {
        super(game, player, id);
        this.x = x;
        this.y = y;
        this.resourceType = resourceType;
        this.quantity = quantity;
    }

    @Override
    public void execute() {
        game.removeResources(x, y, resourceType, quantity, player);
    }
}
