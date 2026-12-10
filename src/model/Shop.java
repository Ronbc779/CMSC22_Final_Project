package model;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

// Prices and buying. It has no GUI code, so it can be tested on its own.
public class Shop {
    private final Player player;
    private final Inventory inventory;
    private final PlantFactory plantFactory = new PlantFactory();
    private final Map<String, Integer> seedPrices = new LinkedHashMap<>();
    private final Map<String, Integer> itemPrices = new LinkedHashMap<>();

    public Shop(Player player, Inventory inventory) {
        this.player = player;
        this.inventory = inventory;

        // To sell something new, add one line here. The Shop window builds its rows from these lists.
        // Seed names must match the names in PlantFactory.
        seedPrices.put("Tulip", 10);
        seedPrices.put("Rose", 20);
        seedPrices.put("Sunflower", 30);
        seedPrices.put("Cactus", 50);
        seedPrices.put("Poppy", 100);
        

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

    // What one flower is worth. The plant itself knows its selling price.
    public int getUnitPrice(String flowerName) {
        return Math.round(plantFactory.create(flowerName).getSellPrice());
    }

    // Gives the customer the flowers they asked for. Returns the money paid, or 0 if the player does not have enough flowers (nothing changes in that case).
    public int sellTo(Customer customer) {
        if (!inventory.useFlowers(customer.getFlowerName(), customer.getAmount())) {
            return 0;
        }
        int payment = customer.computePayment(getUnitPrice(customer.getFlowerName()));
        player.addMoney(payment);
        player.changeReputation(customer.getReputationReward());
        return payment;
    }
}