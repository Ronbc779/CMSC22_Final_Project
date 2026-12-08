import javax.swing.ImageIcon;

public class Plant implements TickObserver{
    private float sellingPrice;
    private Problem problem;
    private String plantType;
    private PlantStage plantStage = new Seed();
    private PlantImageSet plantImageSet;
    private int growthTime, needWaterTime, elapsedTime, fertilizerBoost = 100;
    private int waterLifeMs = 150000, waterLeftMs = 150000;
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

    boolean isWatered(){return isWatered;} 
    boolean isFertilized(){return isFertilized;}
    boolean isDead(){return plantStage instanceof Dead;}   // a dead plant is in the Dead stage
    
    float getSellPrice(){return sellingPrice;}

    void getProblem(){}
    void getProblemTimeLeft(){}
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
    void setProblem(Problem p){}
    Problem cure(){
        Problem p = problem;
        problem = null;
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
        }
    }

    // method that fertilizes plant once iff it is still a seed
    void boostGrowth(int percent){ 
        if ((plantStage instanceof Seed) && isFertilized != true ){
            fertilizerBoost = percent;
            isFertilized = true;
        }
    }
}