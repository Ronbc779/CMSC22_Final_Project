package Customer;

// Karen archetype god save your soul na lng 
public class PickyCustomer extends Customer {

    public PickyCustomer(){
        super("Picky", 1, 5, 6);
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
