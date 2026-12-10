package model;

import javax.swing.ImageIcon;

public interface PlantStage {
    PlantStage nextStage(boolean isRegrowing);
    ImageIcon getPlantIcon(PlantImageSet plantImageSet);
}

class Seed implements PlantStage {
    public PlantStage nextStage(boolean isRegrowing) { return new Bud(); }
    public ImageIcon getPlantIcon(PlantImageSet plantImageSet) { return plantImageSet.getSeed(); }
}

class Bud implements PlantStage {
    public PlantStage nextStage(boolean isRegrowing) { return new Sprout(); }
    public ImageIcon getPlantIcon(PlantImageSet plantImageSet) { return plantImageSet.getBud(); }
}

class Sprout implements PlantStage {
    public PlantStage nextStage(boolean isRegrowing) { return new Adult(); }
    public ImageIcon getPlantIcon(PlantImageSet plantImageSet) { return plantImageSet.getSprout(); }
}

class Adult implements PlantStage {
    public PlantStage nextStage(boolean isRegrowing) { return new Flowering(); }
    public ImageIcon getPlantIcon(PlantImageSet plantImageSet) { return plantImageSet.getAdult(); }
}

class Flowering implements PlantStage {
    public PlantStage nextStage(boolean isRegrowing) { if (isRegrowing) { return new Adult(); } return this; }
    public ImageIcon getPlantIcon(PlantImageSet plantImageSet) { return plantImageSet.getFlowering(); }
}

class Dead implements PlantStage {
    public PlantStage nextStage(boolean isRegrowing) { return this; }
    public ImageIcon getPlantIcon(PlantImageSet plantImageSet) { return plantImageSet.getDead(); }
}