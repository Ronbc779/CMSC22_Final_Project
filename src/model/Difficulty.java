package model;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Decides what customers can ask for at each point in the game. All the tuning numbers are in this file.
// Times are game milliseconds. The clock runs 10x faster than real time,
// so one real minute of play is 600,000 game milliseconds.
public class Difficulty {
    private static final long REAL_MINUTE = 600_000;

    private static final long PICKY_FROM = 2 * REAL_MINUTE;     // Picky customers start to appear
    private static final long BULK_FROM = 4 * REAL_MINUTE;      // Bulk customers start to appear
    private static final long LEVEL_LENGTH = 2 * REAL_MINUTE;   // every 2 real minutes the orders get bigger
    private static final long PROBLEMS_FROM = 1 * REAL_MINUTE;  // plants start getting insects and weeds

    private final Map<String, Long> flowerUnlocks = new LinkedHashMap<>();

    public Difficulty() {
        // A flower can be ordered once the game reaches its time. To make a new flower orderable,
        // add a line here (a flower that is missing from this list is never ordered).
        flowerUnlocks.put("Tulip", 0L);
        flowerUnlocks.put("Rose", 1 * REAL_MINUTE);
        flowerUnlocks.put("Sunflower", 2 * REAL_MINUTE);
        flowerUnlocks.put("Cactus", 3 * REAL_MINUTE);
        flowerUnlocks.put("Poppy", 4 * REAL_MINUTE);
    }

    // 0 at the start, then 1, 2, 3... as time passes
    public int getLevel(long gameTimeMs) {
        return (int) (gameTimeMs / LEVEL_LENGTH);
    }

    public boolean isPickyUnlocked(long gameTimeMs) {
        return gameTimeMs >= PICKY_FROM;
    }

    public boolean isBulkUnlocked(long gameTimeMs) {
        return gameTimeMs >= BULK_FROM;
    }

    // The flowers customers can ask for right now: the unlocked ones that the shop really sells
    public List<String> getFlowers(long gameTimeMs, List<String> soldInShop) {
        List<String> result = new ArrayList<>();
        for (Map.Entry<String, Long> flower : flowerUnlocks.entrySet()) {
            if (gameTimeMs >= flower.getValue() && soldInShop.contains(flower.getKey())) {
                result.add(flower.getKey());
            }
        }
        if (result.isEmpty()) {
            result.addAll(soldInShop);   // safety: customers always have something to ask for
        }
        return result;
    }

    // On average, how long a plant goes before it gets a problem. It shrinks as the game goes on.
    // Returns 0 while problems have not started yet.
    public long getProblemIntervalMs(long gameTimeMs) {
        if (gameTimeMs < PROBLEMS_FROM) {
            return 0;
        }
        return Math.max(120_000, 300_000 - 30_000L * getLevel(gameTimeMs));
    }

    // The biggest order each customer type can make at this time
    public int getRegularMax(long gameTimeMs) {
        return Math.min(4, 1 + getLevel(gameTimeMs));
    }

    public int getPickyMax(long gameTimeMs) {
        return Math.min(3, 1 + getLevel(gameTimeMs) / 2);
    }

    public int getBulkMin() {
        return 3;
    }

    public int getBulkMax(long gameTimeMs) {
        return Math.min(8, 3 + getLevel(gameTimeMs));
    }
}