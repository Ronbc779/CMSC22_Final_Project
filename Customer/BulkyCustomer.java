package Customer;

// Just a regular old customer a.k.a normal not special
public class BulkyCustomer extends Customer {

    public BulkyCustomer(){
        super("Bulky", 1, 40);
    }


    // temp int values 
    @Override 
    public int calculatedPayment(){
        int value = 0;
        return value;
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
