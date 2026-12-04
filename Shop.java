import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

// Prices and buying. It has no GUI code, so it can be tested on its own.
public class Shop {
    private final Player player;
    private final Inventory inventory;
    private final Map<String, Integer> seedPrices = new LinkedHashMap<>();
    private final Map<String, Integer> itemPrices = new LinkedHashMap<>();

    public Shop(Player player, Inventory inventory) {
        this.player = player;
        this.inventory = inventory;

        // To sell something new, add one line here. The Shop window builds its rows from these lists.
        // Seed names must match the names in PlantFactory.
        seedPrices.put("Rose", 20);
        seedPrices.put("Sunflower", 30);
        seedPrices.put("Tulip", 10);

        itemPrices.put("Fertilizer", 30);
        itemPrices.put("Insecticide", 25);
        itemPrices.put("Weed Spray", 25);
    }

    public Map<String, Integer> getSeedPrices() {
        return Collections.unmodifiableMap(seedPrices);
    }

    public Map<String, Integer> getItemPrices() {
        return Collections.unmodifiableMap(itemPrices);
    }

    // Returns true if the player paid and got the seed
    public boolean buySeed(String plantName) {
        Integer price = seedPrices.get(plantName);
        if (price == null || !player.spend(price)) {
            return false;
        }
        inventory.addSeed(plantName, 1);
        return true;
    }

    // Returns true if the player paid and got the item
    public boolean buyItem(String itemName) {
        Integer price = itemPrices.get(itemName);
        if (price == null || !player.spend(price)) {
            return false;
        }
        inventory.addItem(itemName, 1);
        return true;
    }
}