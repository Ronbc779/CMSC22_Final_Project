package model;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

// The customers who are waiting right now (at most 3).
public class CustomerQueue implements TickObserver {
    public static final int MAX_CUSTOMERS = 3;

    private static final long FIRST_ARRIVAL_MS = 250_000;  // gives the player time to grow the first flowers
    private static final long MIN_GAP_MS = 60_000;         // time between arrivals
    private static final long MAX_GAP_MS = 150_000;

    private final CustomerFactory factory;
    private final Player player;
    private final Random rng;
    private final List<String> availableFlowers;
    private final List<Customer> customers = new ArrayList<>();
    private final List<ChangeObserver> observers = new ArrayList<>();
    private Consumer<Customer> angryListener = customer -> { };
    private long nextArrivalMs = FIRST_ARRIVAL_MS;
    private long gameTimeMs = 0;                           // how long the game has been running

    public CustomerQueue(CustomerFactory factory, Player player, Random rng, List<String> availableFlowers) {
        this.factory = factory;
        this.player = player;
        this.rng = rng;
        this.availableFlowers = availableFlowers;
    }

    // Called on every clock tick
    @Override
    public void update(long deltaMs) {
        gameTimeMs += deltaMs;

        // 1. Customers lose patience. Those who run out leave angry.
        for (Customer c : new ArrayList<>(customers)) {
            c.tick(deltaMs);
            if (c.isOutOfPatience()) {
                customers.remove(c);
                player.changeReputation(-c.getReputationPenalty());
                angryListener.accept(c);
            }
        }
        // 2. A new customer arrives when there is room. The longer the game runs, the harder the customers get.
        if (customers.size() < MAX_CUSTOMERS) {
            nextArrivalMs -= deltaMs;
            if (nextArrivalMs <= 0) {
                customers.add(factory.createRandom(rng, gameTimeMs, availableFlowers));
                nextArrivalMs = MIN_GAP_MS + (long) (rng.nextDouble() * (MAX_GAP_MS - MIN_GAP_MS));
            }
        }
        notifyObservers();
    }

    public List<Customer> getCustomers() {
        return new ArrayList<>(customers);   // a copy
    }

    public void remove(Customer customer) {
        customers.remove(customer);
        notifyObservers();
    }

    public void subscribe(ChangeObserver observer) {
        observers.add(observer);
    }

    // The window uses this to show "left angry" messages
    public void setAngryListener(Consumer<Customer> listener) {
        this.angryListener = listener;
    }

    private void notifyObservers() {
        for (ChangeObserver o : new ArrayList<>(observers)) {
            o.changed();
        }
    }
}