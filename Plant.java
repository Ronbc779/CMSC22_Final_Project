public class Plant implements TickObserver{
    private float sellingPrice;
    private Problem problem;
    private String plantType;
    private PlantStage plantStage = new Seed();
    private int growthTime, needWaterTime, elapsedTime, fertilizerBoost = 100;
    private boolean isRegrowing, isWatered, isFertilized, hasWeedSpray, hasInsecticide, isDead;
    
    //plant type-specific variables 
    static class Builder{
        Plant plant = new Plant();
        Builder PlantName(String plantType){plant.plantType = plantType; return this;}
        Builder GrowthTime(int growthTime){plant.growthTime = growthTime; return this;}
        Builder sellingPrice(float sellingPrice){plant.sellingPrice = sellingPrice; return this;}
        Builder isRegrowing(){plant.isRegrowing = true; return this;}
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
    //setters
    void water(){isWatered = true;} 
    void WaterDrainPerSecond(){}
    boolean isReady(){
        if (plantStage instanceof Adult){
            return true;
        }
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
        if ((elapsedTime == growthTime) || problem == null){
            plantStage.nextStage(isRegrowing);
            elapsedTime = 0;
        }
    }
    // listener method of TickObserver class that updates the elapsed time, taking into account fertilizerBoost percentage  
    public void update(long deltaMs){
        elapsedTime += (int) deltaMs * (fertilizerBoost/100);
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