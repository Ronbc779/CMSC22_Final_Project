package Customer;

// Based template for diff. types of customers
public abstract class Customer {

    private final String typeName;
    private final String flowerName;
    private final int amount;
    private final long patienceMs;
    private long patienceLeftMs;

    public Customer(String typeName, String flowerName, int amount, int patienceMs, int patienceLeftMs){
        this.typeName = typeName;
        this.flowerName = flowerName;
        this.amount = amount;
        this.patienceMs = patienceMs;
        this.patienceLeftMs = this.patienceMs;
    }



    public void tick(long deltaMs) {
        if (deltaMs > 0) {
            patienceLeftMs = Math.max(0L, patienceLeftMs - deltaMs);
        }
    }


    public int getPatiencePercent(){
        if (patienceMs <= 0L){
            return  0;

        }

        long percent  = (patienceMs * 100L) / patienceMs;
        return (int) Math.max(0L, Math.min(100L, percent));
    } 

    public boolean isOutOfPatience(){
        return patienceLeftMs <= 0L;
    }


    protected abstract int getTypeBonus(int baseValue);

    protected int getPatienceBonus(){
        // temp values
        if (getPatiencePercent() > 50) {
            return 3;
        }
        return 0;
    }

    public int computePayment(int unitPrice) {
        // safe gaurd againts negative units
        int safeUnitPrice = Math.max(0, unitPrice);

        int baseValue = safeUnitPrice * amount;
        int total = baseValue + getTypeBonus(baseValue) + getPatienceBonus();
        return total;

    };
    public abstract int getReputationGain();
    public abstract int getReputationLoss();

    public String getTypeName(){
        return typeName;
    }

    public int getAmount(){
        return  amount;
    }

    public String getFlowerName(){
        return flowerName;
    }



    
    
}
