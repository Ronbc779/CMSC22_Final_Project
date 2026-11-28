package Customer;

// Just a regular old customer a.k.a normal not special
public class RegularCustomer extends Customer {

    public RegularCustomer(){
        super("Regular", 1, 20);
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
