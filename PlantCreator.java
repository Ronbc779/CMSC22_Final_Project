//director class to make specific plants
public class PlantCreator{
    void makeCactus(Plant.Builder b){b.PlantName("Cactus").GrowthTime(0).sellingPrice(0).isRegrowing().build();}
    void makePoppy(Plant.Builder b){b.PlantName("Poppy").GrowthTime(0).sellingPrice(0).build();}
    void makeRose(Plant.Builder b){b.PlantName("Rose").GrowthTime(0).sellingPrice(0).build();}
    void makeSunflower(Plant.Builder b){b.PlantName("Sunflower").GrowthTime(0).sellingPrice(0).build();}
    void makeTulip(Plant.Builder b){b.PlantName("Tulip").GrowthTime(0).sellingPrice(0).build();}
}