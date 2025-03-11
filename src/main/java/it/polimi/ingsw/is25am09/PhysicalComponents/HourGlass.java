package it.polimi.ingsw.is25am09.PhysicalComponents;
import it.polimi.ingsw.is25am09.PhysicalComponents.Exceptions.HourGlassExpiredException;
import java.util.Timer;
import java.util.TimerTask;

public class HourGlass extends PhysicalComponent {
    private final int timeLimit;
    private int timePassed;
    private Timer timer;
    private boolean expired;

    public HourGlass(String name, String description, int timeLimit) {
        super(name, description);
        this.timeLimit = timeLimit;
        this.timePassed = 0;
        this.expired = false;
        this.timer = new Timer();
    }

    private void startTimer() {
        timer = new Timer();
        expired = false;

        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                if (timePassed < timeLimit) {
                    timePassed++;
                } else {
                    expired = true;
                    timer.cancel();
                }
            }
        };

        timer.scheduleAtFixedRate(task, 0, 1000);
    }

    public void turnUpsideDown() {
        if (timer != null) {
            timer.cancel();
        }
        timePassed = 0;
        expired = false;
        startTimer();
    }

    public int remainingTime() throws HourGlassExpiredException {
        if (expired) {
            throw new HourGlassExpiredException("Time Expired! The hourglass ran out of sand.");
        }
        return timeLimit - timePassed;
    }
}
