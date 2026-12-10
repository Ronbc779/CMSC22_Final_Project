package model;

import javax.swing.ImageIcon;

public class Plant implements TickObserver {
    private float sellingPrice;
    private Problem problem;
    private String plantType;
    private PlantStage plantStage = new Seed();
    private PlantImageSet plantImageSet;
    private int growthTime, elapsedTime, fertilizerBoost = 100, harvestYield = 1;
    private int waterLifeMs = 150000, waterLeftMs = 150000;
    private int problemTimeLeftMs;
    private boolean isRegrowing, isWatered, isFertilized;

    public static class Builder {
        Plant plant = new Plant();
        public Builder PlantName(String plantType) { plant.plantType = plantType; return this; }
        public Builder GrowthTime(int growthTime) { plant.growthTime = growthTime; return this; }
        public Builder sellingPrice(float sellingPrice) { plant.sellingPrice = sellingPrice; return this; }
        public Builder isRegrowing() { plant.isRegrowing = true; return this; }
        public Builder WaterLife(int ms) { plant.waterLifeMs = ms; plant.waterLeftMs = ms; return this; }
        public Builder plantImageSet(PlantImageSet imageSet) { plant.plantImageSet = imageSet; return this; }
        public Builder harvestYield(int yield) { plant.harvestYield = yield; return this; }
        public Plant build() { return plant; }
    }

    public String getName() { return plantType; }
    public PlantStage getStage() { return plantStage; }
    public ImageIcon getImageIcon() { return plantStage.getPlantIcon(plantImageSet); }
    public ImageIcon getFlowerIcon() { return plantImageSet.getFlowering(); }

    public boolean isWatered() { return isWatered; }
    public boolean isFertilized() { return isFertilized; }
    public boolean isDead() { return plantStage instanceof Dead; }

    public float getSellPrice() { return sellingPrice; }

    public Problem getProblem() { return problem; }

    public int getProblemTimeLeft() {
        if (problem == null) return 0;
        return Math.max(0, problemTimeLeftMs * 100 / problem.getTimeLimitMs());
    }

    public int getGrowth() { return growthTime; }
    public int getWater() { return waterLifeMs == 0 ? 0 : waterLeftMs * 100 / waterLifeMs; }

    public int getStageProgress() {
        if (isReady()) return 100;
        return growthTime == 0 ? 0 : Math.min(100, elapsedTime * 100 / growthTime);
    }

    public int getHarvestYield() { return harvestYield; }

    public void water() {
        isWatered = true;
        waterLeftMs = waterLifeMs;
    }

    public boolean isReady() {
        return plantStage instanceof Flowering;
    }

    public boolean harvest() {
        if (!isReady() || !isRegrowing) {
            return false;
        }
        plantStage = plantStage.nextStage(isRegrowing);
        elapsedTime = 0;
        return true;
    }

    public boolean canGetProblem() {
        return !isDead() && !isReady() && problem == null;
    }

    public void setProblem(Problem p) {
        if (canGetProblem()) {
            problem = p;
            problemTimeLeftMs = p.getTimeLimitMs();
        }
    }

    public Problem cure() {
        Problem p = problem;
        problem = null;
        problemTimeLeftMs = 0;
        return p;
    }

    public void updateStage() {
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

    public boolean canFertilize() {
        return !isDead() && !isReady() && !isFertilized;
    }

    public void boostGrowth(int percent) {
        if (canFertilize()) {
            fertilizerBoost = percent;
            isFertilized = true;
        }
    }
}