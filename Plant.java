import javax.swing.ImageIcon;

public class Plant implements TickObserver {
    private float sellingPrice;
    private Problem problem;
    private String plantType;
    private PlantStage plantStage = new Seed();
    private PlantImageSet plantImageSet;
    private int growthTime, elapsedTime, fertilizerBoost = 100;
    private int waterLifeMs = 150000, waterLeftMs = 150000;
    private int problemTimeLeftMs;
    private boolean isRegrowing, isWatered, isFertilized;

    // Plant type-specific builder
    static class Builder {
        Plant plant = new Plant();
        Builder PlantName(String plantType) { plant.plantType = plantType; return this; }
        Builder GrowthTime(int growthTime) { plant.growthTime = growthTime; return this; }
        Builder sellingPrice(float sellingPrice) { plant.sellingPrice = sellingPrice; return this; }
        Builder isRegrowing() { plant.isRegrowing = true; return this; }
        Builder WaterLife(int ms) { plant.waterLifeMs = ms; plant.waterLeftMs = ms; return this; }
        Builder plantImageSet(PlantImageSet imageSet) { plant.plantImageSet = imageSet; return this; }
        Plant build() { return plant; }
    }

    // Getters
    String getName() { return plantType; }
    PlantStage getStage() { return plantStage; }
    ImageIcon getImageIcon() { return plantStage.getPlantIcon(plantImageSet); }
    ImageIcon getFlowerIcon() { return plantImageSet.getFlowering(); }

    boolean isWatered() { return isWatered; }
    boolean isFertilized() { return isFertilized; }
    boolean isDead() { return plantStage instanceof Dead; }

    float getSellPrice() { return sellingPrice; }

    Problem getProblem() { return problem; }

    // Percentage of cure time remaining (100 down to 0; 0 when healthy)
    int getProblemTimeLeft() {
        if (problem == null) return 0;
        return Math.max(0, problemTimeLeftMs * 100 / problem.getTimeLimitMs());
    }

    int getGrowth() { return growthTime; }
    int getWater() { return waterLifeMs == 0 ? 0 : waterLeftMs * 100 / waterLifeMs; }

    int getStageProgress() {
        if (isReady()) return 100;
        return growthTime == 0 ? 0 : Math.min(100, elapsedTime * 100 / growthTime);
    }

    // Setters & Actions
    void water() {
        isWatered = true;
        waterLeftMs = waterLifeMs;
    }

    boolean isReady() {
        return plantStage instanceof Flowering;
    }

    // Harvests a ready plant. Returns true if it stays in the plot to regrow (e.g., Cactus).
    boolean harvest() {
        if (!isReady() || !isRegrowing) {
            return false;
        }
        plantStage = plantStage.nextStage(isRegrowing);
        elapsedTime = 0;
        return true;
    }

    boolean canGetProblem() {
        return !isDead() && !isReady() && problem == null;
    }

    void setProblem(Problem p) {
        if (canGetProblem()) {
            problem = p;
            problemTimeLeftMs = p.getTimeLimitMs();
        }
    }

    Problem cure() {
        Problem p = problem;
        problem = null;
        problemTimeLeftMs = 0;
        return p;
    }

    void updateStage() {
        if (elapsedTime >= growthTime && problem == null) {
            plantStage = plantStage.nextStage(isRegrowing);
            elapsedTime = 0;
        }
    }

    @Override
    public void update(long deltaMs) {
        if (isDead() || isReady()) return;
        waterLeftMs -= (int) deltaMs;
        if (waterLeftMs <= 0) {
            waterLeftMs = 0;
            plantStage = new Dead();
            return;
        }
        if (problem == null) {
            elapsedTime += (int) (deltaMs * fertilizerBoost / 100);
            updateStage();
        } else {
            problemTimeLeftMs -= (int) deltaMs;
            if (problemTimeLeftMs <= 0) {
                plantStage = new Dead();
            }
        }
    }

    boolean canFertilize() {
        return !isDead() && !isReady() && !isFertilized;
    }

    void boostGrowth(int percent) {
        if (canFertilize()) {
            fertilizerBoost = percent;
            isFertilized = true;
        }
    }
}