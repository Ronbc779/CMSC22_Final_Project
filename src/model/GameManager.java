package model;

public class GameManager implements ChangeObserver, TickObserver {
    public static final int WIN_REPUTATION = 100;
    public static final int LOSE_REPUTATION = 0;

    private final Player player;
    private final GameClock clock;
    private GameOverListener listener = won -> { };
    private long playedMs = 0;
    private boolean over = false;

    public GameManager(Player player, GameClock clock) {
        this.player = player;
        this.clock = clock;
        player.subscribe(this);
        clock.subscribe(this);
    }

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
        clock.stop();
        listener.gameOver(won);
    }
}