package it.polimi.ingsw.is25am09.Model.PhysicalComponents;

import it.polimi.ingsw.is25am09.Controller.*;
import it.polimi.ingsw.is25am09.Model.Game.Game;

public class HourGlass extends PhysicalComponent {
    private boolean expired;
    private Game game;

    public HourGlass(String name, String description, Game game) {
        super(name, description);
        this.expired = true;
        this.game = game;
    }

    public void turnUpsideDown() throws Exception{
        if (expired) {
            expired = false;
            game.startHourGlassTimer(this);
        }
        else{
            throw new Exception("Hourglass is running, can't turn it upside down");
        }
    }

    public boolean isExpired() {
        return expired;
    }

    public void setExpired(boolean expired) {
        this.expired = expired;
    }
}
