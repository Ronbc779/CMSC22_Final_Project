// Decides when the game is won or lost. It only looks at the player's reputation.
public class GameManager implements ChangeObserver, TickObserver {
    public static final int WIN_REPUTATION = 100;   // reach this reputation to win
    public static final int LOSE_REPUTATION = 0;    // fall to this reputation and the game is lost

    private final Player player;
    private final GameClock clock;
    private GameOverListener listener = won -> { };
    private long playedMs = 0;                       // real time played, in milliseconds
    private boolean over = false;

    public GameManager(Player player, GameClock clock) {
        this.player = player;
        this.clock = clock;
        player.subscribe(this);   // changed() runs whenever the player's money or reputation changes
        clock.subscribe(this);    // update() runs on every clock tick
    }

    // Whoever starts the game says what happens when it ends (for example, show the end screen)
    public void setGameOverListener(GameOverListener listener) {
        this.listener = listener;
    }

    @Override
    public void changed() {
        if (over) {
            return;
        }
        if (player.getReputation() >= WIN_REPUTATION) {
            finish(true);
        } else if (player.getReputation() <= LOSE_REPUTATION) {
            finish(false);
        }
    }

    // Counts how long the player has played (the clock runs faster than real time, so divide by its speed)
    @Override
    public void update(long deltaMs) {
        playedMs += deltaMs / clock.getSpeed();
    }

    public boolean isOver() {
        return over;
    }

    public int getPlayedSeconds() {
        return (int) (playedMs / 1000);
    }

    private void finish(boolean won) {
        over = true;
        clock.stop();              // plants stop growing and customers stop arriving
        listener.gameOver(won);
    }
}

interface GameOverListener {
    void gameOver(boolean won);
}