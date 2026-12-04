//director class to make specific plants
public class PlantCreator{
    void makeCactus(Plant.Builder b){
        b.PlantName("Cactus")
        .GrowthTime(0)
        .sellingPrice(0)
        .isRegrowing()
        .plantImageSet(CactusImageSet.getInstance())
        .build();}
    void makePoppy(Plant.Builder b){
        b.PlantName("Poppy")
        .GrowthTime(0)
        .sellingPrice(0)
        .plantImageSet(PoppyImageSet.getInstance())
        .build();}
    void makeRose(Plant.Builder b){
        b.PlantName("Rose")
        .GrowthTime(0)
        .sellingPrice(0)
        .plantImageSet(RoseImageSet.getInstance())
        .build();}
    void makeSunflower(Plant.Builder b){
        b.PlantName("Sunflower")
        .GrowthTime(0)
        .sellingPrice(0)
        .plantImageSet(SunflowerImageSet.getInstance())
        .build();}
    void makeTulip(Plant.Builder b){
        b.PlantName("Tulip")
        .GrowthTime(0)
        .sellingPrice(0)
        .plantImageSet(TulipImageSet.getInstance())
        .build();}
}