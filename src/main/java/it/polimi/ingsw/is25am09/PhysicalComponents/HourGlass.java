package it.polimi.ingsw.is25am09.PhysicalComponents;
import it.polimi.ingsw.is25am09.PhysicalComponents.Exceptions.HourGlassExpiredException;
import java.util.Timer;
import java.util.TimerTask;

public class HourGlass extends PhysicalComponent {
    private boolean expired;

    public HourGlass(String name, String description) {
        super(name, description);
        this.expired = true;
    }

    public void turnUpsideDown() throws Exception{
        if (expired) {
            expired = false;
            //startTimer();
            //TODO: implement startTimer in controller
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
