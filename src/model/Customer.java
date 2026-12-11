package model;
// Base class for all customers. Each type sets its own patience and payment rules.
// All times are in game milliseconds (the clock runs 10x faster than real time).
public abstract class Customer {
    public static final String HAPPY = "Happy", NEUTRAL = "Neutral", ANGRY = "Angry";   // match the sprite file names

    private final String flowerName;
    private final String characterName;   // which character this is, for example Sunny
    private final int amount;
    private final long patienceMs;
    private long patienceLeftMs;

    protected Customer(String flowerName, int amount, long patienceMs, String characterName) {
        this.flowerName = flowerName;
        this.characterName = characterName;
        this.amount = amount;
        this.patienceMs = patienceMs;
        this.patienceLeftMs = patienceMs;
    }

    public abstract String getTypeName();
    public abstract int computePayment(int unitPrice);   // money for the whole order
    public abstract int getReputationReward();           // gained when the customer is served
    public abstract int getReputationPenalty();          // lost when the customer leaves angry (a positive number)

    public String getFlowerName() { return flowerName; }
    public String getCharacterName() { return characterName; }
    public int getAmount() { return amount; }

    public void tick(long deltaMs) {
        patienceLeftMs = Math.max(0, patienceLeftMs - deltaMs);
    }

    public int getPatiencePercent() {
        return (int) (patienceLeftMs * 100 / patienceMs);
    }

    // How the customer feels: happy while they have lots of patience, then neutral, then angry
    public String getMood() {
        int percent = getPatiencePercent();
        if (percent > 60) {
            return HAPPY;
        }
        if (percent > 30) {
            return NEUTRAL;
        }
        return ANGRY;
    }

    public boolean isOutOfPatience() {
        return patienceLeftMs <= 0;
    }
}

// Normal patience, normal price
class RegularCustomer extends Customer {
    RegularCustomer(String flowerName, int amount, String characterName) {
        super(flowerName, amount, 300_000, characterName);
    }

    @Override public String getTypeName() { return "Regular"; }
    @Override public int computePayment(int unitPrice) { return unitPrice * getAmount(); }
    @Override public int getReputationReward() { return 3; }
    @Override public int getReputationPenalty() { return 4; }
}

// Karen archetype god save your soul na lng 
// Short patience, but pays 50% extra. Bigger reputation gain and loss.
class PickyCustomer extends Customer {
    PickyCustomer(String flowerName, int amount, String characterName) {
        super(flowerName, amount, 120_000, characterName);
    }

    @Override public String getTypeName() { return "Picky"; }
    @Override public int computePayment(int unitPrice) { return Math.round(unitPrice * getAmount() * 1.5f); }
    @Override public int getReputationReward() { return 5; }
    @Override public int getReputationPenalty() { return 10; }
}

// Wants several flowers and waits longer, but pays 10% less per flower
class BulkCustomer extends Customer {
    BulkCustomer(String flowerName, int amount, String characterName) {
        super(flowerName, amount, 450_000, characterName);
    }

    @Override public String getTypeName() { return "Bulk"; }
    @Override public int computePayment(int unitPrice) { return Math.round(unitPrice * getAmount() * 0.9f); }
    @Override public int getReputationReward() { return 8; }
    @Override public int getReputationPenalty() { return 6; }
}