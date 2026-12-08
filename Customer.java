// Base class for all customers. Each type sets its own patience and payment rules.
public abstract class Customer {
    private final String flowerName;
    private final int amount;
    private final long patienceMs;
    private long patienceLeftMs;

    protected Customer(String flowerName, int amount, long patienceMs) {
        this.flowerName = flowerName;
        this.amount = amount;
        this.patienceMs = patienceMs;
        this.patienceLeftMs = patienceMs;
    }

    public abstract String getTypeName();
    public abstract int computePayment(int unitPrice);   // money for the whole order
    public abstract int getReputationReward();           // gained when the customer is served
    public abstract int getReputationPenalty();          // lost when the customer leaves angry (a positive number)

    public String getFlowerName() { return flowerName; }
    public int getAmount() { return amount; }

    public void tick(long deltaMs) {
        patienceLeftMs = Math.max(0, patienceLeftMs - deltaMs);
    }

    public int getPatiencePercent() {
        return (int) (patienceLeftMs * 100 / patienceMs);
    }

    public boolean isOutOfPatience() {
        return patienceLeftMs <= 0;
    }
}

// Normal patience, normal price
class RegularCustomer extends Customer {
    RegularCustomer(String flowerName, int amount) {
        super(flowerName, amount, 300_000);
    }

    @Override public String getTypeName() { return "Regular"; }
    @Override public int computePayment(int unitPrice) { return unitPrice * getAmount(); }
    @Override public int getReputationReward() { return 3; }
    @Override public int getReputationPenalty() { return 2; }
}

// Short patience, but pays 50% extra. Bigger reputation gain and loss.
class PickyCustomer extends Customer {
    PickyCustomer(String flowerName, int amount) {
        super(flowerName, amount, 180_000);
    }

    @Override public String getTypeName() { return "Picky"; }
    @Override public int computePayment(int unitPrice) { return Math.round(unitPrice * getAmount() * 1.5f); }
    @Override public int getReputationReward() { return 5; }
    @Override public int getReputationPenalty() { return 5; }
}

// Wants several flowers and waits longer, but pays 10% less per flower
class BulkCustomer extends Customer {
    BulkCustomer(String flowerName, int amount) {
        super(flowerName, amount, 450_000);
    }

    @Override public String getTypeName() { return "Bulk"; }
    @Override public int computePayment(int unitPrice) { return Math.round(unitPrice * getAmount() * 0.9f); }
    @Override public int getReputationReward() { return 8; }
    @Override public int getReputationPenalty() { return 4; }
}