package model;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Gives growing plants random problems (insects or weeds). It listens to the clock.
// The garden tells it which plants to watch with track() and untrack().
public class ProblemSpawner implements TickObserver {
    private final Random rng;
    private final Difficulty difficulty;
    private final List<Plant> plants = new ArrayList<>();
    private long gameTimeMs = 0;   // how long the game has been running

    public ProblemSpawner(Random rng, Difficulty difficulty) {
        this.rng = rng;
        this.difficulty = difficulty;
    }

    public void track(Plant plant) {
        plants.add(plant);
    }

    public void untrack(Plant plant) {
        plants.remove(plant);
    }

    // Called on every clock tick
    @Override
    public void update(long deltaMs) {
        gameTimeMs += deltaMs;
        long interval = difficulty.getProblemIntervalMs(gameTimeMs);   // 0 means problems have not started yet
        if (interval <= 0) {
            return;
        }
        for (Plant plant : new ArrayList<>(plants)) {
            // On average, a plant gets one problem every "interval" of game time
            if (plant.canGetProblem() && rng.nextDouble() < (double) deltaMs / interval) {
                plant.setProblem(rng.nextBoolean() ? new Insects() : new Weeds());
            }
        }
    }
}