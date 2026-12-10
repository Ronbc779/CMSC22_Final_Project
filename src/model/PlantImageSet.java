package model;
import javax.swing.ImageIcon;

public interface PlantImageSet {
    static final ImageIcon dead = new ImageIcon("sprites/empty_pot.png");
    ImageIcon getDead();  
    ImageIcon getSeed();
    ImageIcon getBud();
    ImageIcon getSprout();
    ImageIcon getAdult();
    ImageIcon getFlowering();
}
class CactusImageSet implements PlantImageSet{
    private static CactusImageSet instance;
    private static final ImageIcon 
        seed = new ImageIcon("sprites/cactus_seed.png"), 
        bud = new ImageIcon("sprites/cactus_bud.png"), 
        sprout = new ImageIcon("sprites/cactus_sprout.png"), 
        adult = new ImageIcon("sprites/cactus_adult.png"), 
        flowering =   new ImageIcon("sprites/cactus_flowering.png");

    public static CactusImageSet getInstance(){
        if (instance == null){instance = new CactusImageSet();}
        return instance;
    }

    public ImageIcon getSeed(){return seed;}
    public ImageIcon getBud(){return bud;}
    public ImageIcon getSprout(){return sprout;}
    public ImageIcon getAdult(){return adult;}
    public ImageIcon getFlowering(){return flowering;}
    public ImageIcon getDead(){return dead;}
}

class TulipImageSet implements PlantImageSet{
    private static TulipImageSet instance;
    private static final ImageIcon 
        seed = new ImageIcon("sprites/tulip_seed.png"), 
        bud = new ImageIcon("sprites/tulip_bud.png"), 
        sprout = new ImageIcon("sprites/tulip_sprout.png"), 
        adult = new ImageIcon("sprites/tulip_adult.png"), 
        flowering =   new ImageIcon("sprites/tulip_flowering.png");

    public static TulipImageSet getInstance(){
        if (instance == null){instance = new TulipImageSet();}
        return instance;
    }

    public ImageIcon getSeed(){return seed;}
    public ImageIcon getBud(){return bud;}
    public ImageIcon getSprout(){return sprout;}
    public ImageIcon getAdult(){return adult;}
    public ImageIcon getFlowering(){return flowering;}
    public ImageIcon getDead(){return dead;}
}

class SunflowerImageSet implements PlantImageSet{
    private static SunflowerImageSet instance;
    private static final ImageIcon 
        seed = new ImageIcon("sprites/sunflower_seed.png"), 
        bud = new ImageIcon("sprites/sunflower_bud.png"), 
        sprout = new ImageIcon("sprites/sunflower_sprout.png"), 
        adult = new ImageIcon("sprites/sunflower_adult.png"), 
        flowering =   new ImageIcon("sprites/sunflower_flowering.png");

    public static SunflowerImageSet getInstance(){
        if (instance == null){instance = new SunflowerImageSet();}
        return instance;
    }

    public ImageIcon getSeed(){return seed;}
    public ImageIcon getBud(){return bud;}
    public ImageIcon getSprout(){return sprout;}
    public ImageIcon getAdult(){return adult;}
    public ImageIcon getFlowering(){return flowering;}
    public ImageIcon getDead(){return dead;}
}

class PoppyImageSet implements PlantImageSet{
    private static PoppyImageSet instance;
    private static final ImageIcon 
        seed = new ImageIcon("sprites/poppy_seed.png"), 
        bud = new ImageIcon("sprites/poppy_bud.png"), 
        sprout = new ImageIcon("sprites/poppy_sprout.png"), 
        adult = new ImageIcon("sprites/poppy_adult.png"), 
        flowering =   new ImageIcon("sprites/poppy_flowering.png");

    public static PoppyImageSet getInstance(){
        if (instance == null){instance = new PoppyImageSet();}
        return instance;
    }

    public ImageIcon getSeed(){return seed;}
    public ImageIcon getBud(){return bud;}
    public ImageIcon getSprout(){return sprout;}
    public ImageIcon getAdult(){return adult;}
    public ImageIcon getFlowering(){return flowering;}
    public ImageIcon getDead(){return dead;}
}

class RoseImageSet implements PlantImageSet{
    private static RoseImageSet instance;
    private static final ImageIcon 
        seed = new ImageIcon("sprites/rose_seed.png"), 
        bud = new ImageIcon("sprites/rose_bud.png"), 
        sprout = new ImageIcon("sprites/rose_sprout.png"), 
        adult = new ImageIcon("sprites/rose_adult.png"), 
        flowering =   new ImageIcon("sprites/rose_flowering.png");

    public static RoseImageSet getInstance(){
        if (instance == null){instance = new RoseImageSet();}
        return instance;
    }

    public ImageIcon getSeed(){return seed;}
    public ImageIcon getBud(){return bud;}
    public ImageIcon getSprout(){return sprout;}
    public ImageIcon getAdult(){return adult;}
    public ImageIcon getFlowering(){return flowering;}
    public ImageIcon getDead(){return dead;}
}