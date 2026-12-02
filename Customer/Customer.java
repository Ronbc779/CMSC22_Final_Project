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

    // Define later date; functions about formula and repuation impact
    public abstract int calculatedTotalPayment();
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
