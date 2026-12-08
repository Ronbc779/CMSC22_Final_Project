import java.util.List;
import java.util.Random;

// Creates a random customer, so other classes never pick a customer type themselves.
// The Random is passed in, so tests can use a seeded one.
public class CustomerFactory {

    public Customer createRandom(Random rng, List<String> availableFlowers) {
        String flower = availableFlowers.get(rng.nextInt(availableFlowers.size()));
        int roll = rng.nextInt(100);
        if (roll < 60) {
            return new RegularCustomer(flower, 1 + rng.nextInt(2));   // wants 1 to 2
        }
        if (roll < 85) {
            return new PickyCustomer(flower, 1);                       // wants 1
        }
        return new BulkCustomer(flower, 3 + rng.nextInt(2));           // wants 3 to 4
    }
}
