public class PlantFactory {

    // Creates a plant from its type name, so other classes never call the Builder directly.
    // GrowthTime is per stage and WaterLife is how long a full water bar lasts, both in game milliseconds.
    public Plant create(String type) {
        Plant.Builder builder = new Plant.Builder().PlantName(type);
        switch (type) {
            case "Rose":
                builder.GrowthTime(60000).WaterLife(150000).sellingPrice(40);
                break;
            case "Sunflower":
                builder.GrowthTime(90000).WaterLife(200000).sellingPrice(60);
                break;
            case "Tulip":
                builder.GrowthTime(40000).WaterLife(100000).sellingPrice(20);
                break;
            default:
                throw new IllegalArgumentException("Unknown plant type: " + type);
        }
        return builder.build();
    }
}