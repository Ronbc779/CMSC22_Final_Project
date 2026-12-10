import javax.swing.ImageIcon;

public class Plant implements TickObserver{
    private float sellingPrice;
    private Problem problem;
    private String plantType;
    private PlantStage plantStage = new Seed();
    private PlantImageSet plantImageSet;
    private int growthTime, needWaterTime, elapsedTime, fertilizerBoost = 100;
    private int waterLifeMs = 150000, waterLeftMs = 150000;
    private int problemTimeLeftMs;
    private boolean isRegrowing, isWatered, isFertilized, hasWeedSpray, hasInsecticide;
    
    //plant type-specific variables 
    static class Builder{
        Plant plant = new Plant();
        Builder PlantName(String plantType){plant.plantType = plantType; return this;}
        Builder GrowthTime(int growthTime){plant.growthTime = growthTime; return this;}
        Builder sellingPrice(float sellingPrice){plant.sellingPrice = sellingPrice; return this;}
        Builder isRegrowing(){plant.isRegrowing = true; return this;}
        Builder WaterLife(int ms){plant.waterLifeMs = ms; plant.waterLeftMs = ms; return this;}
        Builder plantImageSet(PlantImageSet imageSet){plant.plantImageSet = imageSet; return this;}
        Plant build(){return plant;}
    }
    //getters
    String getName(){return plantType;}
    PlantStage getStage(){return plantStage;}
    ImageIcon getImageIcon(){return plantStage.getPlantIcon(plantImageSet);}
    // the picture of the finished flower, used for harvested flowers in the inventory and in customer orders
    ImageIcon getFlowerIcon(){return plantImageSet.getFlowering();}

    boolean isWatered(){return isWatered;} 
    boolean isFertilized(){return isFertilized;}
    boolean isDead(){return plantStage instanceof Dead;}   // a dead plant is in the Dead stage
    
    float getSellPrice(){return sellingPrice;}

    Problem getProblem(){return problem;}
    // how much of the time to cure the problem is left, from 100 down to 0 (0 when there is no problem)
    int getProblemTimeLeft(){
        if (problem == null) return 0;
        return Math.max(0, problemTimeLeftMs * 100 / problem.getTimeLimitMs());
    }
    void getGrowthTimeMs(){}

    int getGrowth(){return growthTime;}
    int getWater(){return waterLifeMs == 0 ? 0 : waterLeftMs * 100 / waterLifeMs;}
    int getStageProgress(){
        if (isReady()) return 100;
        return growthTime == 0 ? 0 : Math.min(100, elapsedTime * 100 / growthTime);
    }
    //setters
    void water(){isWatered = true;  waterLeftMs = waterLifeMs;} 
    void WaterDrainPerSecond(){}
    // a plant is ready to harvest once it is flowering
    boolean isReady(){
        return plantStage instanceof Flowering;
    }

    // Takes the flower from a ready plant.
    // Returns true if the plant stays in its plot and grows back (like the cactus), false if it is used up.
    boolean harvest(){
        if (!isReady() || !isRegrowing){
            return false;
        }
        plantStage = plantStage.nextStage(isRegrowing);   // Flowering goes back to Adult for a regrowing plant
        elapsedTime = 0;
        return true;
    }
    // a plant can only get a problem while it is growing and does not have one already
    boolean canGetProblem(){
        return !isDead() && !isReady() && problem == null;
    }

    void setProblem(Problem p){
        if (canGetProblem()){
            problem = p;
            problemTimeLeftMs = p.getTimeLimitMs();
        }
    }

    Problem cure(){
        Problem p = problem;
        problem = null;
        problemTimeLeftMs = 0;
        return p;
    }
     
    void updateStage(){
        if (elapsedTime >= growthTime && problem == null){
            plantStage = plantStage.nextStage(isRegrowing);
            elapsedTime = 0;
        }
    }

    // listener method of TickObserver class that updates the elapsed time, taking into account fertilizerBoost percentage  
    public void update(long deltaMs){
        if (isDead() || isReady()) return;
        waterLeftMs -= (int) deltaMs;
        //makes the plant dead if water reaches 0
        if (waterLeftMs <= 0){
            waterLeftMs = 0;
            plantStage = new Dead();
            return;
        }
        if (problem == null){
            elapsedTime += (int) (deltaMs * fertilizerBoost / 100);
            updateStage();
        } else {
            // growth is paused, and a plant that is not cured in time dies
            problemTimeLeftMs -= (int) deltaMs;
            if (problemTimeLeftMs <= 0){
                plantStage = new Dead();
            }
        }
    }

    // a plant can be fertilized once, any time before it is ready
    boolean canFertilize(){
        return !isDead() && !isReady() && !isFertilized;
    }

    // method that fertilizes the plant (once). percent 150 means it grows 1.5 times faster
    void boostGrowth(int percent){ 
        if (canFertilize()){
            fertilizerBoost = percent;
            isFertilized = true;
        }
    }
}