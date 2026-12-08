package Customer;

// Just a regular old customer a.k.a normal not special
public class BulkyCustomer extends Customer {

    public BulkyCustomer(String flowerName, int amount, int patienceMs) {
        super("Bulky", flowerName, amount, patienceMs, patienceMs);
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
