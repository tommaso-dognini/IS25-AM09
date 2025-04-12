package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;

public class PlaceInhabitantCommand extends Command {

    private final InhabitantsType inhabitantType;
    private final int x;
    private final int y;

    public PlaceInhabitantCommand(GameInterface game, Player player, String id, InhabitantsType inhabitantType, int x, int y) {
        super(game, player, id);
        this.inhabitantType = inhabitantType;
        this.x = x;
        this.y = y;
    }

    @Override
    public void execute() {
        game.placeInhabitant(player, inhabitantType, x, y);
    }
}
