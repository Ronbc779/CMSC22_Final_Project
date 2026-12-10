package model;
public class PlantFactory {

    // Creates a plant from its type name, so other classes never call the Builder directly.
    // GrowthTime is per stage and WaterLife is how long a full water bar lasts, both in game milliseconds.
    public Plant create(String type) {
        Plant.Builder builder = new Plant.Builder().PlantName(type);
        switch (type) {
            case "Rose":
                builder
                .GrowthTime(60000)
                .WaterLife(150000)
                .sellingPrice(60)
                .plantImageSet(RoseImageSet.getInstance());
                break;
            case "Sunflower":
                builder
                .GrowthTime(90000)
                .WaterLife(200000)
                .sellingPrice(75)
                .plantImageSet(SunflowerImageSet.getInstance());
                break;
            case "Tulip":
                builder
                .GrowthTime(40000)
                .WaterLife(100000)
                .sellingPrice(40)
                .plantImageSet(TulipImageSet.getInstance());
                break;
            case "Cactus":
                builder
                .GrowthTime(100000)
                .WaterLife(300000)
                .sellingPrice(40)
                .isRegrowing()
                .plantImageSet(CactusImageSet.getInstance());
                break;
            case "Poppy":
                builder
                .GrowthTime(125000)
                .WaterLife(450000)
                .sellingPrice(100)
                .harvestYield(2)
                .isRegrowing()
                .plantImageSet(PoppyImageSet.getInstance());
                break;
            default:
                throw new IllegalArgumentException("Unknown plant type: " + type);
        }
        return builder.build();
    }
}

