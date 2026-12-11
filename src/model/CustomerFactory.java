package model;
import java.util.List;
import java.util.Random;

// Creates a random customer, so other classes never pick a customer type themselves.
// What can be created depends on how long the game has been running (see Difficulty).
// The Random is passed in, so tests can use a seeded one.
public class CustomerFactory {
    // The characters. Each one needs 3 pictures in the customerSprites folder
    private static final String[] CHARACTERS = {"Sunny", "Palmer", "HughFungus", "Hugh2", "Hugh3", "Belle", "Grassy", "Posy", "Nara"};

    private final Difficulty difficulty;

    public CustomerFactory() {
        this(new Difficulty());
    }

    public CustomerFactory(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public Customer createRandom(Random rng, long gameTimeMs, List<String> availableFlowers) {
        List<String> flowers = difficulty.getFlowers(gameTimeMs, availableFlowers);
        String flower = flowers.get(rng.nextInt(flowers.size()));
        String character = CHARACTERS[rng.nextInt(CHARACTERS.length)];

        int roll = rng.nextInt(100);
        if (difficulty.isBulkUnlocked(gameTimeMs) && roll < 15) {          // 15% once Bulk customers are unlocked
            int min = difficulty.getBulkMin();
            int max = difficulty.getBulkMax(gameTimeMs);
            return new BulkCustomer(flower, min + rng.nextInt(max - min + 1), character);
        }
        if (difficulty.isPickyUnlocked(gameTimeMs) && roll >= 15 && roll < 40) {   // 25% once Picky customers are unlocked
            return new PickyCustomer(flower, 1 + rng.nextInt(difficulty.getPickyMax(gameTimeMs)), character);
        }
        return new RegularCustomer(flower, 1 + rng.nextInt(difficulty.getRegularMax(gameTimeMs)), character);
    }
}