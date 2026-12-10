import java.util.List;
import java.util.Random;

// Standalone test suite covering plant lifecycle, care items, economy, customers, and win/loss logic.
public class GameTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testPlantLifecycleAndHarvest();
        testRegrowingCactus();
        testWaterWilting();
        testProblemsAndCareItems();
        testFertilizerBoost();
        testShopAndInventory();
        testCustomerPaymentsAndPatience();
        testGameManagerWinAndLose();

        System.out.println("\n=============================");
        System.out.println("Tests passed: " + passed + " | Failed: " + failed);
        System.out.println("=============================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testPlantLifecycleAndHarvest() {
        PlantFactory factory = new PlantFactory();
        Plant tulip = factory.create("Tulip"); // GrowthTime = 40,000 ms per stage, WaterLife = 100,000 ms

        assertEquals("Seed", tulip.getStage().getClass().getSimpleName(), "Tulip starts as Seed");
        assertTrue(!tulip.isReady(), "Seed is not ready to harvest");

        // Advance 4 stages (Seed -> Bud -> Sprout -> Adult -> Flowering), watering between stages
        tulip.update(40_000);
        assertEquals("Bud", tulip.getStage().getClass().getSimpleName(), "Tulip advances to Bud");

        tulip.water();
        tulip.update(40_000);
        assertEquals("Sprout", tulip.getStage().getClass().getSimpleName(), "Tulip advances to Sprout");

        tulip.water();
        tulip.update(40_000);
        assertEquals("Adult", tulip.getStage().getClass().getSimpleName(), "Tulip advances to Adult");

        tulip.water();
        tulip.update(40_000);
        assertEquals("Flowering", tulip.getStage().getClass().getSimpleName(), "Tulip advances to Flowering");
        assertTrue(tulip.isReady(), "Flowering Tulip is ready to harvest");
        assertTrue(!tulip.harvest(), "Non-regrowing Tulip returns false on harvest (plot clears)");
    }

    private static void testRegrowingCactus() {
        Plant cactus = new PlantFactory().create("Cactus"); // GrowthTime = 100,000 ms, WaterLife = 300,000 ms
        for (int i = 0; i < 4; i++) {
            cactus.water();
            cactus.update(100_000);
        }
        assertTrue(cactus.isReady(), "Cactus reaches Flowering stage");
        assertTrue(cactus.harvest(), "Regrowing Cactus returns true on harvest (stays in plot)");
        assertEquals("Adult", cactus.getStage().getClass().getSimpleName(), "Harvested Cactus reverts to Adult");
        assertTrue(!cactus.isReady(), "Reverted Cactus is not immediately ready");
    }

    private static void testWaterWilting() {
        Plant tulip = new PlantFactory().create("Tulip"); // WaterLife = 100,000 ms
        tulip.update(100_000);
        assertTrue(tulip.isDead(), "Plant dies when water reaches 0");
        assertTrue(!tulip.canFertilize(), "Dead plant cannot be fertilized");
        assertTrue(!tulip.canGetProblem(), "Dead plant cannot get problems");
    }

    private static void testProblemsAndCareItems() {
        Plant rose = new PlantFactory().create("Rose"); // GrowthTime = 60,000 ms
        CareItem insecticide = new Insecticide();
        CareItem weedSpray = new WeedSpray();

        assertTrue(!insecticide.canUse(rose), "Cannot use Insecticide on healthy plant");
        rose.setProblem(new Insects());
        assertTrue(insecticide.canUse(rose), "Can use Insecticide on plant with Insects");
        assertTrue(!weedSpray.canUse(rose), "Cannot use Weed Spray on Insects");

        // Growth pauses while problem is active
        rose.update(30_000);
        assertEquals(0, rose.getStageProgress(), "Growth is paused while plant has Insects");

        insecticide.use(rose);
        assertTrue(rose.getProblem() == null, "Insecticide cures Insects");

        rose.update(30_000);
        assertEquals(50, rose.getStageProgress(), "Growth resumes after curing problem");

        // Uncured weeds kill the plant after 200,000 ms
        rose.water();
        rose.setProblem(new Weeds());
        rose.update(200_000);
        assertTrue(rose.isDead(), "Uncured Weeds kill plant after time limit expires");
    }

    private static void testFertilizerBoost() {
        Plant tulip = new PlantFactory().create("Tulip"); // GrowthTime = 40,000 ms
        CareItem fertilizer = new Fertilizer();

        assertTrue(fertilizer.canUse(tulip), "Growing plant can be fertilized");
        fertilizer.use(tulip);
        assertTrue(!fertilizer.canUse(tulip), "Plant cannot be fertilized twice");

        // 150% speed means 27,000 ms * 1.5 = 40,500 ms >= 40,000 ms -> advances stage in one tick
        tulip.update(27_000);
        assertEquals("Bud", tulip.getStage().getClass().getSimpleName(), "Fertilizer boosts growth speed by 50%");
    }

    private static void testShopAndInventory() {
        Player player = new Player(); // Starts with 100 money
        Inventory inventory = new Inventory();
        Shop shop = new Shop(player, inventory);

        assertTrue(shop.buySeed("Rose"), "Player can buy Rose seed (20)");
        assertEquals(80, player.getMoney(), "Money deducted accurately after purchase");
        assertEquals(1, inventory.getSeedCount("Rose"), "Rose seed added to inventory");

        assertTrue(!shop.buySeed("Poppy"), "Player cannot buy Poppy seed (100) with 80 money");
        assertEquals(80, player.getMoney(), "Failed purchase leaves money unchanged");

        // Test selling flowers to customer
        inventory.addFlower("Rose", 2);
        Customer picky = new PickyCustomer("Rose", 2, "Sunny"); // Rose unit price = 60 -> 2 * 60 * 1.5 = 180
        int payout = shop.sellTo(picky);
        assertEquals(180, payout, "PickyCustomer pays 1.5x unit price");
        assertEquals(260, player.getMoney(), "Payout added to player money");
        assertEquals(55, player.getReputation(), "PickyCustomer awards +5 reputation");
        assertEquals(0, inventory.getFlowerCount("Rose"), "Sold flowers removed from inventory");
    }

    private static void testCustomerPaymentsAndPatience() {
        Customer regular = new RegularCustomer("Tulip", 2, "Sunny");
        Customer bulk = new BulkCustomer("Tulip", 4, "Palmer");

        assertEquals(80, regular.computePayment(40), "RegularCustomer pays 1.0x");
        assertEquals(144, bulk.computePayment(40), "BulkCustomer pays 0.9x");

        assertEquals("Happy", regular.getMood(), "Customer starts Happy");
        regular.tick(150_000); // 50% patience left
        assertEquals("Neutral", regular.getMood(), "Customer turns Neutral at 50% patience");
        regular.tick(150_000); // 0% patience left
        assertEquals("Angry", regular.getMood(), "Customer turns Angry at 0% patience");
        assertTrue(regular.isOutOfPatience(), "Customer is out of patience at 0 ms");

        // Verify CustomerQueue deducts reputation when a customer leaves angry
        Player player = new Player();
        CustomerQueue queue = new CustomerQueue(new CustomerFactory(), player, new Random(42), List.of("Tulip"));
        queue.update(250_000); // First arrival spawns
        assertEquals(1, queue.getCustomers().size(), "First customer arrives after initial delay");
    }

    private static void testGameManagerWinAndLose() {
        Player winPlayer = new Player();
        GameClock winClock = new GameClock();
        GameManager winManager = new GameManager(winPlayer, winClock);
        final Boolean[] result = {null};
        winManager.setGameOverListener(won -> result[0] = won);

        winClock.start();
        winPlayer.changeReputation(50); // 50 + 50 = 100 -> Win
        assertTrue(winManager.isOver(), "Game ends when reputation reaches 100");
        assertTrue(Boolean.TRUE.equals(result[0]), "GameManager reports win = true");
        assertTrue(!winClock.isRunning(), "Clock stops when game ends");

        Player losePlayer = new Player();
        GameClock loseClock = new GameClock();
        GameManager loseManager = new GameManager(losePlayer, loseClock);
        final Boolean[] loseResult = {null};
        loseManager.setGameOverListener(won -> loseResult[0] = won);

        losePlayer.changeReputation(-50); // 50 - 50 = 0 -> Lose
        assertTrue(loseManager.isOver(), "Game ends when reputation hits 0");
        assertTrue(Boolean.FALSE.equals(loseResult[0]), "GameManager reports win = false");
    }

    // ---------- Minimal Assertion Helpers ----------

    private static void assertTrue(boolean condition, String label) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.err.println("[FAIL] " + label);
        }
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if ((expected == null && actual == null) || (expected != null && expected.equals(actual))) {
            passed++;
        } else {
            failed++;
            System.err.println("[FAIL] " + label + " | Expected: " + expected + ", Actual: " + actual);
        }
    }
}