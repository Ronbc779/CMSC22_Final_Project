package model;

import java.util.List;

public interface CareItem {
    String getName();
    String getDescription();
    boolean canUse(Plant plant);
    String use(Plant plant);

    static List<CareItem> allItems() {
        return List.of(new Fertilizer(), new Insecticide(), new WeedSpray());
    }
}

class Fertilizer implements CareItem {
    private static final int BOOST_PERCENT = 150;

    public String getName() { return "Fertilizer"; }
    public String getDescription() { return "A growing plant grows 50% faster (once per plant)"; }
    public boolean canUse(Plant plant) { return plant.canFertilize(); }
    public String use(Plant plant) {
        plant.boostGrowth(BOOST_PERCENT);
        return "Fertilized your " + plant.getName() + ": it grows faster!";
    }
}

class Insecticide implements CareItem {
    public String getName() { return "Insecticide"; }
    public String getDescription() { return "Cures a plant that has insects"; }
    public boolean canUse(Plant plant) { return plant.getProblem() instanceof Insects; }
    public String use(Plant plant) {
        plant.cure();
        return "The insects on your " + plant.getName() + " are gone!";
    }
}

class WeedSpray implements CareItem {
    public String getName() { return "Weed Spray"; }
    public String getDescription() { return "Cures a plant that has weeds"; }
    public boolean canUse(Plant plant) { return plant.getProblem() instanceof Weeds; }
    public String use(Plant plant) {
        plant.cure();
        return "The weeds on your " + plant.getName() + " are gone!";
    }
}