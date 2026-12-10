package model;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Timer;

public class GameClock {
    private static final int TICK_MS = 100;   // how often the timer fires (real time)

    private final List<TickObserver> observers = new ArrayList<>();
    private final Timer timer;
    private int speed = 10;                   // 1 real second : 10 game seconds

    public GameClock() {
        timer = new Timer(TICK_MS, e -> publish((long) TICK_MS * speed));
    }

    //add to list of  observers
    public void subscribe(TickObserver o) {
        observers.add(o);
    }
    //remove from list
    public void unsubscribe(TickObserver o) {
        observers.remove(o);
    }

    // public so tests can step the clock manually
    public void publish(long deltaMs) {
        for (TickObserver o : new ArrayList<>(observers)) {
            o.update(deltaMs);
        }
    }

    public void start() { timer.start(); }
    public void stop()  { timer.stop(); }
    public boolean isRunning() { return timer.isRunning(); }

    public int getSpeed() { return speed; }

    //set the speed of the game
    public void setSpeed(int speed) {
        if (speed < 1) throw new IllegalArgumentException("Speed must be at least 1");
        this.speed = speed;
    }
}