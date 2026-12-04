import javax.swing.ImageIcon;

//common abstract class interface for imageset types
public abstract class PlantImageSets{    
    static final ImageIcon emptypot = new ImageIcon("sprites/empty_pot.png"), 
    dead = new ImageIcon("sprites/empty_pot.png"); //empty pot and dead imagesets 
    
    //getters for the specific ImageIcons of each stage
    ImageIcon getDead(){return dead;}
    ImageIcon getEmptyPot(){return emptypot;}  
    abstract ImageIcon getSeed();
    abstract ImageIcon getBud();
    abstract ImageIcon getSprout();
    abstract ImageIcon getAdult();
    abstract ImageIcon getFlowering();
}

class CactusImageSet extends PlantImageSets{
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
}

class TulipImageSet extends PlantImageSets{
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
}

class PoppyImageSet extends PlantImageSets{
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
}

