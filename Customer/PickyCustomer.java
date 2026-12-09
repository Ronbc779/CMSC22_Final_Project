package Customer;

// Karen archetype god save your soul na lng 
public class PickyCustomer extends Customer {

    public PickyCustomer(String flowerName, int patienceMs) {
        super("Picky", flowerName, 1, patienceMs, patienceMs);
    }


    // temp int values 
    @Override 
    public int getTypeBonus(int baseValue){
        return 5;
    }
    
    @Override 
    public int getReputationGain(){
        int value = 0;
        return value;
    }
    @Override 
    public int getReputationLoss(){
        int value = 0;
        return value;
    }
}
