package Seed;

// Here to represent seed type available in shop

public class Seed {

    public enum UnlockType{
        FREE,
        MONEY,
        HARVEST,
        REPUTATION
    }

    private final String name;
    private final int seedPrice;
    private final int flowerSellPrice;
    private final int growthSeconds;
    private final String careNeed;
    private final UnlockType unlockType;
    
    public Seed(String name, int seedPrice, int flowerSellPrice, int growthSeconds, String careNeed, UnlockType unlockType){
        this.name = name;
        this.seedPrice = seedPrice;
        this.flowerSellPrice = flowerSellPrice;
        this.growthSeconds = growthSeconds;
        this.careNeed = careNeed;
        this.unlockType = unlockType;
    }

    public boolean isUnlocked(){
        switch (unlockType) {
            case FREE:
                return true;
            case MONEY:
                return true;
            case HARVEST:
                return true;
            case REPUTATION:
                return true;  
            default:
                return false;
        }
    }

    public String getName(){
        return name;
    }
    public int getSeedPrice(){
        return seedPrice;
    }
    public int getFlowerSellPrice(){
        return flowerSellPrice;
    }

    public int getGrowthSeconds(){
        return growthSeconds;

    }
    public String getCareNeed(){
        return careNeed;
    }

}
