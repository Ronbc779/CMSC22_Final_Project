import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;

public class GardenWindow extends JFrame implements ChangeObserver, TickObserver {
    private static final int WATER_COST = 10;

    private final Player player;
    private final GameClock clock;
    private final Inventory inventory;
    private final PlantFactory plantFactory = new PlantFactory();
    private final JLabel moneyLabel = new JLabel();
    private final JLabel reputationLabel = new JLabel();
    private final JLabel messageLabel = new JLabel();
    private final JLabel flowersLabel = new JLabel();
    private final List<Plot> plots = new ArrayList<>();

    public GardenWindow(Player player, GameClock clock, Inventory inventory) {
        super("Garden");
        this.player = player;
        this.clock = clock;
        this.inventory = inventory;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        setResizable(false);
        setForeground(new Color(72, 111, 56));

        // Right side: money, reputation, messages, and harvested flowers
        moneyLabel.setBounds(540, 10, 130, 25);
        reputationLabel.setBounds(540, 35, 130, 25);
        messageLabel.setBounds(540, 70, 130, 80);
        messageLabel.setVerticalAlignment(SwingConstants.TOP);
        flowersLabel.setBounds(540, 160, 130, 120);
        flowersLabel.setVerticalAlignment(SwingConstants.TOP);
        add(moneyLabel);
        add(reputationLabel);
        add(messageLabel);
        add(flowersLabel);

        player.subscribe(this);     // changed() runs when money or reputation changes
        inventory.subscribe(this);  // changed() also runs when the inventory changes
        clock.subscribe(this);      // update() runs on every clock tick
        changed();

        // 6 plots in 3 columns x 2 rows. The first 2 are open, the other 4 are locked.
        int[] unlockCosts = {0, 0, 50, 100, 150, 200};
        for (int i = 0; i < 6; i++) {
            boolean unlocked = i < 2;
            Plot plot = new Plot(i + 1, unlockCosts[i], unlocked);
            plot.setBounds((i % 3) * 175, (i / 3) * 175, 175, 175);
            add(plot);
            plots.add(plot);
        }

        setSize(689, 460);
        setLocation(50, 300);
        setVisible(true);
    }

    @Override
    public void changed() {
        moneyLabel.setText("Money: " + player.getMoney());
        reputationLabel.setText("Reputation: " + player.getReputation());

        StringBuilder text = new StringBuilder("<html>Flowers:");
        for (Map.Entry<String, Integer> flower : inventory.getFlowers().entrySet()) {
            if (flower.getValue() > 0) {
                text.append("<br>").append(flower.getKey()).append(": ").append(flower.getValue());
            }
        }
        flowersLabel.setText(text.append("</html>").toString());
    }

    // From TickObserver: the clock ticked, so redraw the plots
    @Override
    public void update(long deltaMs) {
        for (Plot p : plots) {
            p.onTick();
        }
    }

    // Green for good news, red for bad news
    private void showMessage(String text, Color color) {
        messageLabel.setForeground(color);
        messageLabel.setText("<html>" + text + "</html>");
    }

    // A plot is always in one of three states: locked, empty, or planted.
    class Plot extends JPanel {
        private final int number;
        private final CardLayout cards = new CardLayout();

        // empty state
        private final JLabel emptyLabel = new JLabel("", SwingConstants.CENTER);

        // planted state
        private final JLabel nameLabel = new JLabel("", SwingConstants.CENTER);
        private final JLabel statusLabel = new JLabel("", SwingConstants.CENTER);
        private final JProgressBar growthBar = new JProgressBar(0, 100);
        private final JProgressBar waterBar = new JProgressBar(0, 100);
        private final JButton waterButton = new JButton("Water (" + WATER_COST + ")");
        private final JButton harvestButton = new JButton("Harvest");
        private final JButton removeButton = new JButton("x");

        private Plant plant = null;  // null means no plant in plot

        Plot(int number, int unlockCost, boolean unlocked) {
            this.number = number;
            setLayout(cards);
            setBorder(BorderFactory.createLineBorder(Color.black, 2));

            // Card 1: locked
            JPanel lockedCard = new JPanel(new BorderLayout());
            lockedCard.add(new JLabel("Plot " + number + " (locked)", SwingConstants.CENTER),
                    BorderLayout.CENTER);
            JButton unlockButton = new JButton("Unlock (" + unlockCost + ")");
            lockedCard.add(unlockButton, BorderLayout.SOUTH);

            // Card 2: empty
            JPanel emptyCard = new JPanel(new BorderLayout());
            emptyLabel.setText(emptyText());
            emptyCard.add(emptyLabel, BorderLayout.CENTER);
            JButton plantButton = new JButton("Plant");
            emptyCard.add(plantButton, BorderLayout.SOUTH);

            // Card 3: planted
            JPanel plantedCard = new JPanel(new BorderLayout());
            removeButton.setMargin(new Insets(0, 0, 0, 0));
            removeButton.setPreferredSize(new Dimension(22, 22));
            removeButton.setFocusable(false);
            removeButton.setToolTipText("Remove plant");
            JPanel top = new JPanel(new BorderLayout());
            top.add(nameLabel, BorderLayout.CENTER);
            top.add(removeButton, BorderLayout.EAST);

            //bars and buttons
            growthBar.setStringPainted(true);
            growthBar.setForeground(new Color(0, 160, 60));
            waterBar.setStringPainted(true);
            waterButton.setMargin(new Insets(2, 2, 2, 2));
            harvestButton.setMargin(new Insets(2, 2, 2, 2));
            JPanel buttons = new JPanel(new GridLayout(1, 2, 3, 0));
            buttons.add(waterButton);
            buttons.add(harvestButton);
            JPanel bottom = new JPanel(new GridLayout(3, 1, 0, 3));
            bottom.add(growthBar);
            bottom.add(waterBar);
            bottom.add(buttons);

            plantedCard.add(top, BorderLayout.NORTH);
            plantedCard.add(statusLabel, BorderLayout.CENTER);
            plantedCard.add(bottom, BorderLayout.SOUTH);

            add(lockedCard, "locked");
            add(emptyCard, "empty");
            add(plantedCard, "planted");
            cards.show(this, unlocked ? "empty" : "locked");

            // Button actions
            unlockButton.addActionListener(e -> {
                if (!player.spend(unlockCost)) {
                    showMessage("Not enough money to unlock plot " + number + " (" + unlockCost + ").", Theme.BAD);
                    return;
                }
                showMessage("Plot " + number + " unlocked!", Theme.GOOD);
                cards.show(this, "empty");
            });
            plantButton.addActionListener(e -> showSeedMenu(plantButton));
            waterButton.addActionListener(e -> water());
            harvestButton.addActionListener(e -> harvest());
            removeButton.addActionListener(e -> clear(emptyText(), Theme.TEXT));
        }

        private String emptyText() {
            return "Plot " + number + " - empty";
        }

        // Shows the seeds in the inventory, and plants the one that is clicked.
        private void showSeedMenu(JButton from) {
            JPopupMenu menu = new JPopupMenu();
            boolean anySeeds = false;
            for (Map.Entry<String, Integer> seed : inventory.getSeeds().entrySet()) {
                if (seed.getValue() > 0) {
                    String name = seed.getKey();
                    JMenuItem item = new JMenuItem(name + " (" + seed.getValue() + ")");
                    item.addActionListener(e -> plantSeed(name));
                    menu.add(item);
                    anySeeds = true;
                }
            }
            if (!anySeeds) {
                JMenuItem none = new JMenuItem("No seeds - buy some in the Shop");
                none.setEnabled(false);
                menu.add(none);
            }
            menu.show(from, 0, from.getHeight());
        }

        // Takes a seed from the inventory, then the factory builds the plant and the clock makes it grow
        private void plantSeed(String name) {
            if (!inventory.useSeed(name)) {
                return;
            }
            plant = plantFactory.create(name);
            clock.subscribe(plant);
            cards.show(this, "planted");
            refresh();
        }

        // Called on every clock tick
        void onTick() {
            if (plant == null) {
                return;
            }
            if (plant.isDead()) {
                String text = "Your " + plant.getName() + " wilted!";
                showMessage(text, Theme.BAD);
                clear(text, Theme.BAD);
            } else {
                refresh();
            }
        }

        // Watering costs money
        private void water() {
            if (plant == null || plant.isReady()) {
                return;
            }
            if (!player.spend(WATER_COST)) {
                showMessage("Not enough money to water (" + WATER_COST + ").", Theme.BAD);
                return;
            }
            plant.water();
            refresh();
        }

        // The harvested flower goes into the inventory
        private void harvest() {
            if (plant != null && plant.isReady()) {
                inventory.addFlower(plant.getName(), 1);
                showMessage("Harvested " + plant.getName() + "!", Theme.GOOD);
                clear(emptyText(), Theme.TEXT);
            }
        }

        // Empties the plot and stops the plant from listening to the clock
        private void clear(String message, Color color) {
            if (plant != null) {
                clock.unsubscribe(plant);
                plant = null;
            }
            emptyLabel.setForeground(color);
            emptyLabel.setText(message);
            cards.show(this, "empty");
        }

        // Shows what the plant reports. The window does not decide anything itself.
        private void refresh() {
            if (plant == null) {
                return;
            }
            boolean ready = plant.isReady();
            nameLabel.setText(plant.getName());
            String stage = plant.getStage().getClass().getSimpleName();
            if (ready) {
                statusLabel.setText(stage + " - ready!");
                statusLabel.setForeground(Theme.GOOD);
            } else if (plant.getWater() < 30) {
                statusLabel.setText(stage + " - thirsty!");
                statusLabel.setForeground(Theme.BAD);
            } else {
                statusLabel.setText(stage);
                statusLabel.setForeground(Theme.TEXT);
            }
            growthBar.setValue(plant.getStageProgress());
            growthBar.setString("Stage " + plant.getStageProgress() + "%");
            waterBar.setValue(plant.getWater());
            waterBar.setString("Water " + plant.getWater());
            waterBar.setForeground(plant.getWater() < 30 ? Color.RED : new Color(70, 130, 230));
            waterButton.setEnabled(!ready);
            harvestButton.setEnabled(ready);
        }
    }
}