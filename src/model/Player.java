package model;
import java.util.ArrayList;
import java.util.List;

public class Player {
    private static final int START_MONEY = 100;
    private static final int START_REPUTATION = 50;
    private static final int MAX_REPUTATION = 200;

    private int money = START_MONEY;
    private int reputation = START_REPUTATION;
    private final List<ChangeObserver> observers = new ArrayList<>();

    public int getMoney() {
        return money;
    }

    public int getReputation() {
        return reputation;
    }

    public void addMoney(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Use spend() to take money away");
        }
        money += amount;
        notifyObservers();
    }

    // Returns true if the player could pay. If not, the money stays the same.
    public boolean spend(int amount) {
        if (amount < 0 || amount > money) {
            return false;
        }
        money -= amount;
        notifyObservers();
        return true;
    }

    // Use a positive number to gain reputation and a negative number to lose it (stays between 0 and 200)
    public void changeReputation(int amount) {
        reputation = Math.max(0, Math.min(MAX_REPUTATION, reputation + amount));
        notifyObservers();
    }

    public void subscribe(ChangeObserver observer) {
        observers.add(observer);
    }

    private void notifyObservers() {
        for (ChangeObserver o : new ArrayList<>(observers)) {
            o.changed();
        }
    }
}
