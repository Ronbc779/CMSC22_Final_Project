import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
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
import javax.swing.Timer;

public class GardenWindow extends JFrame implements ChangeObserver {
    //every timer tick = 200 ms
    private static final int GROWTH_PER_TICK = 1;  // 100 ticks = 20 seconds to bloom
    private static final int DRAIN_PER_TICK = 2;   // 50 ticks = 10 seconds until the water runs out

    private final Player player;
    private final JLabel moneyLabel = new JLabel();
    private final List<Plot> plots = new ArrayList<>();

    // Temporary seed inventory. Replace later.
    private final Map<String, Integer> seeds = new LinkedHashMap<>();

    public GardenWindow(Player player) {
        super("Garden");
        this.player = player;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        setResizable(false);
        setForeground(new Color(72, 111, 56));

        seeds.put("Rose", 3);
        seeds.put("Sunflower", 3);
        seeds.put("Tulip", 3);

        // Right side: money
        moneyLabel.setBounds(540, 10, 130, 25);
        add(moneyLabel);
        changed();

        // 6 plots in 3 columns x 2 rows. The first 2 are open, the other 4 are locked.
        // prices
        int[] unlockCosts = {0, 0, 50, 100, 150, 200};
        for (int i = 0; i < 6; i++) {
            boolean unlocked = i < 2;
            Plot plot = new Plot(i + 1, unlockCosts[i], unlocked);
            plot.setBounds((i % 3) * 175, (i / 3) * 175, 175, 175);
            add(plot);
            plots.add(plot);
        }

        // Temporary timer
        // replace with the GameClock (subscribe to it as a TickObserver).
        new Timer(200, e -> {
            for (Plot p : plots) {
                p.tick();
            }
        }).start();

        setSize(689, 460);
        setLocation(100, 200);
        setVisible(true);
    }

    @Override
    public void changed() {
        moneyLabel.setText("Money: ");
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
        private final JButton waterButton = new JButton("Water");
        private final JButton harvestButton = new JButton("Harvest");
        private final JButton removeButton = new JButton("x");

        private String plantName = null;  // null means no plant in plot
        private int growth = 0;           // 0 to 100
        private int water = 0;            // 100 = full, 0 = the plant dies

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
                // TODO: charge the player here once Player has a method for it:
                // ex: if (!player.spend(unlockCost)) return;
                cards.show(this, "empty");
            });
            plantButton.addActionListener(e -> showSeedMenu(plantButton));
            waterButton.addActionListener(e -> water());
            harvestButton.addActionListener(e -> harvest());
            removeButton.addActionListener(e -> clear(emptyText()));
        }

        private String emptyText() {
            return "Plot " + number + " - empty";
        }

        // Shows the seeds the player has, and plants the one that is clicked.
        private void showSeedMenu(JButton from) {
            JPopupMenu menu = new JPopupMenu();
            boolean anySeeds = false;
            for (Map.Entry<String, Integer> seed : seeds.entrySet()) {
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

        private void plantSeed(String name) {
            seeds.put(name, seeds.get(name) - 1);
            plantName = name;
            growth = 0;
            water = 100;
            cards.show(this, "planted");
            refresh();
        }

        // Called by the timer
        void tick() {
            if (plantName == null || growth >= 100) {
                return; // nothing planted, or already fully grown
            }
            growth = Math.min(100, growth + GROWTH_PER_TICK);
            water -= DRAIN_PER_TICK;
            if (water <= 0) {
                clear("Your " + plantName + " wilted!"); // the plant is destroyed
                return;
            }
            refresh();
        }

        private void water() {
            water = 100;
            refresh();
        }

        private void harvest() {
            if (growth >= 100) {
                // TODO: add the harvested flower to the inventory / player here
                clear(emptyText());
            }
        }

        // Empties the plot
        private void clear(String message) {
            plantName = null;
            growth = 0;
            water = 0;
            emptyLabel.setText(message);
            cards.show(this, "empty");
        }

        private String stageName() {
            if (growth < 25) return "Seed";
            if (growth < 60) return "Sprout";
            if (growth < 100) return "Bud";
            return "Bloom";
        }

        private void refresh() {
            if (plantName == null) {
                return;
            }
            boolean ready = growth >= 100;
            nameLabel.setText(plantName);
            statusLabel.setText(stageName() + (ready ? " - ready!" : ""));
            growthBar.setValue(growth);
            growthBar.setString("Growth " + growth + "%");
            waterBar.setValue(water);
            waterBar.setString("Water " + water);
            waterBar.setForeground(water < 30 ? Color.RED : new Color(70, 130, 230));
            waterButton.setEnabled(!ready);
            harvestButton.setEnabled(ready);
        }
    }
}