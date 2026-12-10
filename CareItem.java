// Something the player can use on a plant. The window never checks which item it is:
// it only asks canUse() and calls use(), so a new item is a new class and no change to the window.
public interface CareItem {
    String getName();              // the name used in the Shop and the Inventory
    String getDescription();       // a short hint for the player
    boolean canUse(Plant plant);   // the conditions: when can this item be used?
    String use(Plant plant);       // does the effect and returns a message for the player
}

// Makes a growing plant grow faster. It works once per plant, any time before the plant is ready.
class Fertilizer implements CareItem {
    private static final int BOOST_PERCENT = 150;   // 150 means the plant grows 1.5 times faster

    public String getName() { return "Fertilizer"; }
    public String getDescription() { return "A growing plant grows 50% faster (once per plant)"; }
    public boolean canUse(Plant plant) { return plant.canFertilize(); }
    public String use(Plant plant) {
        plant.boostGrowth(BOOST_PERCENT);
        return "Fertilized your " + plant.getName() + ": it grows faster!";
    }
}

// Cures insects. It can only be used on a plant that has insects.
class Insecticide implements CareItem {
    public String getName() { return "Insecticide"; }
    public String getDescription() { return "Cures a plant that has insects"; }
    public boolean canUse(Plant plant) { return plant.getProblem() instanceof Insects; }
    public String use(Plant plant) {
        plant.cure();
        return "The insects on your " + plant.getName() + " are gone!";
    }
}

// Cures weeds. It can only be used on a plant that has weeds.
class WeedSpray implements CareItem {
    public String getName() { return "Weed Spray"; }
    public String getDescription() { return "Cures a plant that has weeds"; }
    public boolean canUse(Plant plant) { return plant.getProblem() instanceof Weeds; }
    public String use(Plant plant) {
        plant.cure();
        return "The weeds on your " + plant.getName() + " are gone!";
    }
}