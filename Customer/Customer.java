package Customer;

// Based template for diff. types of customers
public abstract class Customer {

    private final String typeName;
    private final int quantity;
    private final int flowerSellPrice;
    private final int maxPatience;
    private int currentPatience;

    public Customer(String typeName, int flowerSellPrice, int quantity, int maxPatience){
        this.typeName = typeName;
        this.flowerSellPrice = flowerSellPrice;
        this.quantity = quantity;
        this.maxPatience = maxPatience;
    }



    public boolean isOutOfPatience(){
        return currentPatience <= 0;
    }

    protected int getBaseFlowerValue(){
        return flowerSellPrice * quantity;
    }

    protected int getPatienceBonus(){
        if (maxPatience <= 0){
            return  0;
        }
        // Avoid decimals 
        if (currentPatience * 2 > maxPatience){
            return 3;
        }
        return 0;
    } 

    protected abstract int getTypeBonus();

    // Define later date; functions about formula and repuation impact
    public int calculatedTotalPayment() {
        int total = getBaseFlowerValue() + getTypeBonus() + getPatienceBonus();
        return Math.max(1, total);
    };
    public abstract int getReputationGain();
    public abstract int getReputationLoss();

    public String getTypeName(){
        return typeName;
    }

    public int getQuantity(){
        return  quantity;
    }

    public int getFlowerSellPrice(){
        return flowerSellPrice;
    }
    public int getMaxPatience(){
        return maxPatience;
    }

    public int getCurrentPatience(){
        return currentPatience;
    }



    
    
}
