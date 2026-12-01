interface PlantStage{
    PlantStage nextStage(boolean isRegrowing);
}
class Seed implements  PlantStage{
    public PlantStage nextStage(boolean isRegrowing){return new Bud();}
}
class Bud implements  PlantStage{
    public PlantStage nextStage(boolean isRegrowing){return new Sprout();}
}
class Sprout implements PlantStage{
    public PlantStage nextStage(boolean isRegrowing){return new Adult();}
}
class Adult implements  PlantStage{
    public PlantStage nextStage(boolean isRegrowing){return new Flowering();}
}
class Flowering implements PlantStage{
    public PlantStage nextStage(boolean isRegrowing){if(isRegrowing == true){return new Adult();}return null;}
}
