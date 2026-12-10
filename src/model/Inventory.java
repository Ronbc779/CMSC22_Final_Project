package model;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Everything the player owns: seeds, care items, and harvested flowers.
// It only stores and counts
public class Inventory {
    private final Map<String, Integer> seeds = new LinkedHashMap<>();
    private final Map<String, Integer> items = new LinkedHashMap<>();    // Fertilizer, Insecticide, Weed Spray
    private final Map<String, Integer> flowers = new LinkedHashMap<>();  // harvested flowers
    private final List<ChangeObserver> observers = new ArrayList<>();

    // Seeds
    public int getSeedCount(String plantName) {
        return seeds.getOrDefault(plantName, 0);
    }

    public void addSeed(String plantName, int amount) {
        add(seeds, plantName, amount);
    }

    public boolean useSeed(String plantName) {
        return take(seeds, plantName, 1);
    }

    public Map<String, Integer> getSeeds() {
        return new LinkedHashMap<>(seeds);   // a copy, so nobody can change the inventory from outside
    }

    // Care items
    public int getItemCount(String itemName) {
        return items.getOrDefault(itemName, 0);
    }

    public void addItem(String itemName, int amount) {
        add(items, itemName, amount);
    }

    public boolean useItem(String itemName) {
        return take(items, itemName, 1);
    }

    public Map<String, Integer> getItems() {
        return new LinkedHashMap<>(items);
    }

    // Harvested flowers
    public int getFlowerCount(String flowerName) {
        return flowers.getOrDefault(flowerName, 0);
    }

    public void addFlower(String flowerName, int amount) {
        add(flowers, flowerName, amount);
    }

    public boolean useFlowers(String flowerName, int amount) {
        return take(flowers, flowerName, amount);
    }

    public Map<String, Integer> getFlowers() {
        return new LinkedHashMap<>(flowers);
    }

    // Observer: windows subscribe so they can redraw when anything changes
    public void subscribe(ChangeObserver observer) {
        observers.add(observer);
    }

    // The three categories share these two helpers
    private void add(Map<String, Integer> map, String name, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        map.merge(name, amount, Integer::sum);
        notifyObservers();
    }

    // Returns false and changes nothing if there is not enough
    private boolean take(Map<String, Integer> map, String name, int amount) {
        int have = map.getOrDefault(name, 0);
        if (amount <= 0 || have < amount) {
            return false;
        }
        map.put(name, have - amount);
        notifyObservers();
        return true;
    }

    private void notifyObservers() {
        for (ChangeObserver o : new ArrayList<>(observers)) {
            o.changed();
        }
    }
}
