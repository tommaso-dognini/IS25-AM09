package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class ChoosePlanetCommand extends Command {

    private final int planetIndex;

    public ChoosePlanetCommand(GameInterface game, Player player, String id, int planetIndex) {
        super(game, player, id);
        this.planetIndex = planetIndex;
    }

    @Override
    public void execute() {
        game.choosePlanet(player, planetIndex);
    }
}
