package Seed;

// Here to represent seed type available in shop

public class Seed {

    private final String name;
    private final int seedPrice;
    private final int flowerSellPrice;
    private final String careNeed;
    
    public Seed(String name, int seedPrice, int flowerSellPrice, String careNeed){
        this.name = name;
        this.seedPrice = seedPrice;
        this.flowerSellPrice = flowerSellPrice;
        this.careNeed = careNeed;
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
    public String getCareNeed(){
        return careNeed;
    }
}
