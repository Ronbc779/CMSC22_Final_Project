public class Plant implements TickObserver{
    private float sellingPrice;
    private Problem problem;
    private String plantType;
    private PlantStage plantStage = new Seed();
    private int growthTime, needWaterTime, elapsedTime, fertilizerBoost = 100;
    private int waterLifeMs = 150000, waterLeftMs = 150000;
    private boolean isRegrowing, isWatered, isFertilized, hasWeedSpray, hasInsecticide, isDead;
    
    //plant type-specific variables 
    static class Builder{
        Plant plant = new Plant();
        Builder PlantName(String plantType){plant.plantType = plantType; return this;}
        Builder GrowthTime(int growthTime){plant.growthTime = growthTime; return this;}
        Builder sellingPrice(float sellingPrice){plant.sellingPrice = sellingPrice; return this;}
        Builder isRegrowing(){plant.isRegrowing = true; return this;}
        Builder WaterLife(int ms){plant.waterLifeMs = ms; plant.waterLeftMs = ms; return this;}
        Plant build(){return plant;}
    
    }
    //getters
    String getName(){return plantType;}
    PlantStage getStage(){return plantStage;}
    boolean isWatered(){return isWatered;} 
    boolean isFertilized(){return isFertilized;}
    boolean isDead(){return isDead;}
    float getSellPrice(){return sellingPrice;}
    int getGrowth(){return growthTime;}
    void getProblem(){}
    void getProblemTimeLeft(){}
    void getGrowthTimeMs(){}
    int getWater(){return waterLifeMs == 0 ? 0 : waterLeftMs * 100 / waterLifeMs;}
    int getStageProgress(){
        if (isReady()) return 100;
        return growthTime == 0 ? 0 : Math.min(100, elapsedTime * 100 / growthTime);
    }
    //setters
    void water(){isWatered = true;  waterLeftMs = waterLifeMs;} 
    void WaterDrainPerSecond(){}
    boolean isReady(){
        if (plantStage instanceof Adult){
            return true;
        }
        //add condition for cactus
        return false;
    }
    void setProblem(Problem p){}
    Problem cure(){
        Problem p = problem;
        problem = null;
        return p;
    }
    
    // method that proceeds to next stage and resets timer once reaching the required growth time 
    // todo: add more functionality besides variable update, like updating sprite of plant 
    void updateStage(){
        if (elapsedTime >= growthTime && problem == null){
           plantStage = plantStage.nextStage(isRegrowing);
            elapsedTime = 0;
        }
    }
    // listener method of TickObserver class that updates the elapsed time, taking into account fertilizerBoost percentage  
    public void update(long deltaMs){
        if (isDead || isReady()) return;
        waterLeftMs -= (int) deltaMs;
        //makes the plant dead if water reaches 0
        if (waterLeftMs <= 0){
            waterLeftMs = 0;
            isDead = true;
            return;
        }
        if (problem == null){
            elapsedTime += (int) (deltaMs * fertilizerBoost / 100);
            updateStage();
        }
    }

    // method that fertilizes plant once iff it is still a seed
    void boostGrowth(int percent){ 
        if ((plantStage instanceof Seed) && isFertilized != true ){
            fertilizerBoost = percent;
            isFertilized = true;
        }
        //TODO: pose "error" if attempting to boostGrowth while plant != seed
    }
}