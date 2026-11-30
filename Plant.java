//allows plants to receive constant tick updates upon creation 
interface PlantObserver{
    void updateGrowth();
}

/*States of plant:
    has */ 
interface PlantStage{
    boolean fertilize(); 
    boolean readyToHarvest();
    
}
class Seed implements  PlantStage{
    public boolean fertilize(){return true;}
    public boolean readyToHarvest(){return false;}
}
class Bud implements  PlantStage{
    public boolean fertilize(){return false;}
    public boolean readyToHarvest(){return false;}
}
class Sprout implements PlantStage{
    public boolean fertilize(){return false;}
    public boolean readyToHarvest(){return false;}
}
class Adult implements  PlantStage{
    public boolean fertilize(){return false;}
    public boolean readyToHarvest(){return false;}
}
class Flowering implements PlantStage{
    public boolean fertilize(){return false;}
    public boolean readyToHarvest(){return true;}
}

//director class to make specific plants
class PlantCreator{
    void makeCactus(Plant.Builder b){b.PlantName("Cactus").GrowthTime(0).sellingPrice(0).build();}
    void makePoppy(Plant.Builder b){b.PlantName("Poppy").GrowthTime(0).sellingPrice(0).build();}
    void makeRose(Plant.Builder b){b.PlantName("Rose").GrowthTime(0).sellingPrice(0).build();}
    void makeSunflower(Plant.Builder b){b.PlantName("Sunflower").GrowthTime(0).sellingPrice(0).build();}
    void makeTulip(Plant.Builder b){b.PlantName("Tulip").GrowthTime(0).sellingPrice(0).build();}
}

public class Plant {
    private float sellingPrice;
    private String plantType;
    private PlantStage plantStage = new Seed();
    private int growthTime, elapsedTime, fertilizerBoost;
    private boolean isWatered, isFertilized, hasWeedSpray, hasInsecticide, isDead;
    
    //plant type-specific variables 
    static class Builder{
        Plant plant = new Plant();
        Builder PlantName(String plantType){
            plant.plantType = plantType; return this;
        }
        Builder GrowthTime(int growthTime){
            plant.growthTime = growthTime; return this;
        }
        Builder sellingPrice(float sellingPrice){
            plant.sellingPrice = sellingPrice; return this;
        }
        Plant build(){return plant;}
    }
    String getName(){return plantType;}
    PlantStage getStage(){return plantStage;}
    boolean isWatered(){return isWatered;} 
    boolean isFertilized(){return isFertilized;}
    boolean isDead(){return isDead;}
    void getGrowth(){}
    void getProblem(){}
    void getProblemTimeLeft(){} 
    boolean isReady(){
        if (plantStage.readyToHarvest() == true){
            return true;
        }
        return false;
    }
    float getSellPrice(){return sellingPrice;}
    void tick(long deltaMs){}
    void water(){isWatered = true;}
    void setProblem(Problem p){}
    void cure(){}
    void boostGrowth(int percent){
        // ensures such that client can only fertilize while plant is still a seed 
        if (plantStage.fertilize() == true){
            fertilizerBoost = percent;
            isFertilized = true;
        }
        //TODO: pose "error" if attempting to boostGrowth while plant != seed
    }
    void getGrowthTimeMs(){}
    void WaterDrainPerSecond(){}
}