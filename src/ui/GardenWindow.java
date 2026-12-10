package ui;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import model.*;

public class GardenWindow extends JFrame implements ChangeObserver, TickObserver {
    private static final int WATER_COST = 5;
    private static final int PLOT_HEIGHT = 200;   // each plot is 175 wide and 200 tall
    private static final int SPRITE_SIZE = 72;   // pictures are fitted into a box this big (in pixels)
    private static final ImageIcon EMPTY_POT = new ImageIcon("sprites/empty_pot.png");

    private final Player player;
    private final GameClock clock;
    private final Inventory inventory;
    private final PlantFactory plantFactory = new PlantFactory();
    private final ProblemSpawner spawner;
    // The items the player can use on plants. To add an item, add one line here (and sell it in the Shop).
    private final List<CareItem> careItems = CareItem.allItems();
    private final JLabel moneyLabel = new JLabel();
    private final JLabel reputationLabel = new JLabel();
    private final JLabel messageLabel = new JLabel();
    private final JLabel flowersLabel = new JLabel();
    private final List<Plot> plots = new ArrayList<>();

    public GardenWindow(Player player, GameClock clock, Inventory inventory, ProblemSpawner spawner) {
        super("Garden");
        this.player = player;
        this.clock = clock;
        this.inventory = inventory;
        this.spawner = spawner;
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
            plot.setBounds((i % 3) * 175, (i / 3) * PLOT_HEIGHT, 175, PLOT_HEIGHT);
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
        reputationLabel.setText("Reputation: " + player.getReputation() + "/" + GameManager.WIN_REPUTATION);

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
        private final JButton itemsButton = new JButton("Items");

        private Plant plant = null;  // null means no plant in plot
        private ImageIcon spriteSource = null;   // the picture we last resized, so we only resize it when it changes
        private ImageIcon spriteScaled = null;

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
            emptyLabel.setIcon(Pictures.fit(EMPTY_POT, SPRITE_SIZE));
            emptyLabel.setHorizontalTextPosition(SwingConstants.CENTER);   // text under the picture
            emptyLabel.setVerticalTextPosition(SwingConstants.BOTTOM);
            statusLabel.setHorizontalTextPosition(SwingConstants.CENTER);
            statusLabel.setVerticalTextPosition(SwingConstants.BOTTOM);
            emptyCard.add(emptyLabel, BorderLayout.CENTER);
            JButton plantButton = new JButton("Plant");
            emptyCard.add(plantButton, BorderLayout.SOUTH);

            // Card 3: planted
            JPanel plantedCard = new JPanel(new BorderLayout());
            removeButton.setMargin(new Insets(0, 0, 0, 0));
            removeButton.setPreferredSize(new Dimension(22, 22));
            removeButton.setFocusable(false);
            removeButton.setToolTipText("Remove plant");
            itemsButton.setMargin(new Insets(0, 4, 0, 4));
            itemsButton.setPreferredSize(new Dimension(52, 22));
            itemsButton.setFocusable(false);
            JPanel topButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
            topButtons.add(itemsButton);
            topButtons.add(removeButton);
            JPanel top = new JPanel(new BorderLayout());
            top.add(nameLabel, BorderLayout.CENTER);
            top.add(topButtons, BorderLayout.EAST);

            //bars and buttons
            growthBar.setStringPainted(true);
            growthBar.setForeground(new Color(0, 160, 60));
            waterBar.setStringPainted(true);
            waterButton.setMargin(new Insets(2, 2, 2, 2));
            harvestButton.setMargin(new Insets(2, 2, 2, 2));
            JPanel buttons = new JPanel(new GridLayout(1, 2, 3, 0));
            buttons.add(waterButton);
            buttons.add(harvestButton);
            JPanel bars = new JPanel(new GridLayout(2, 1, 0, 2));
            bars.add(growthBar);
            bars.add(waterBar);
            JPanel bottom = new JPanel(new BorderLayout(0, 3));
            bottom.add(bars, BorderLayout.CENTER);
            bottom.add(buttons, BorderLayout.SOUTH);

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
            itemsButton.addActionListener(e -> showItemMenu(itemsButton));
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
            spawner.track(plant);   // the plant can now get problems
            cards.show(this, "planted");
            refresh();
        }

        // Called on every clock tick
        void onTick() {
            if (plant == null) {
                return;
            }
            if (plant.isDead()) {
                Problem problem = plant.getProblem();   // still set if the problem is what killed the plant
                String text = problem == null
                        ? "Your " + plant.getName() + " wilted!"
                        : "Your " + plant.getName() + " was ruined by " + problem.getName().toLowerCase() + "!";
                showMessage(text, Theme.BAD);
                clear(text, Theme.BAD);
            } else {
                refresh();
            }
        }

        // Shows the items. Only the ones the player owns AND can use on this plant right now are clickable.
        private void showItemMenu(JButton from) {
            JPopupMenu menu = new JPopupMenu();
            for (CareItem item : careItems) {
                int owned = inventory.getItemCount(item.getName());
                JMenuItem entry = new JMenuItem(item.getName() + " x" + owned);
                entry.setToolTipText(item.getDescription());
                entry.setEnabled(owned > 0 && item.canUse(plant));
                entry.addActionListener(e -> useItem(item));
                menu.add(entry);
            }
            menu.show(from, 0, from.getHeight());
        }

        // Uses one item on this plant
        private void useItem(CareItem item) {
            if (plant == null || !item.canUse(plant) || !inventory.useItem(item.getName())) {
                showMessage("You can't use " + item.getName() + " on this plant.", Theme.BAD);
                return;
            }
            showMessage(item.use(plant), Theme.GOOD);
            refresh();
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

        // The harvested flower goes into the inventory.
        // A plant that regrows (the cactus) stays in the plot until the player removes it.
        private void harvest() {
            if (plant != null && plant.isReady()) {
                int yield = plant.getHarvestYield();
                String name = plant.getName();
                inventory.addFlower(name, yield);
                String qtyText = yield > 1 ? yield + " " + name : name;
                if (plant.harvest()) {
                    showMessage("Harvested " + qtyText + "! It will grow back.", Theme.GOOD);
                    refresh();
                } else {
                    showMessage("Harvested " + qtyText + "!", Theme.GOOD);
                    clear(emptyText(), Theme.TEXT);
                }
            }
        }

        // Empties the plot and stops the plant from listening to the clock
        private void clear(String message, Color color) {
            if (plant != null) {
                clock.unsubscribe(plant);
                spawner.untrack(plant);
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
            Problem problem = plant.getProblem();
            nameLabel.setText(plant.getName());
            String stage = plant.getStage().getClass().getSimpleName();
            if (problem != null) {
                statusLabel.setText(stage + " - " + problem.getName() + "!");
                statusLabel.setForeground(Theme.BAD);
            } else if (ready) {
                statusLabel.setText(stage + " - ready!");
                statusLabel.setForeground(Theme.GOOD);
            } else if (plant.getWater() < 30) {
                statusLabel.setText(stage + " - thirsty!");
                statusLabel.setForeground(Theme.BAD);
            } else {
                statusLabel.setText(stage);
                statusLabel.setForeground(Theme.TEXT);
            }
            ImageIcon picture = plant.getImageIcon();   // the picture for the plant's current stage
            if (picture != spriteSource) {
                spriteSource = picture;
                spriteScaled = Pictures.fit(picture, SPRITE_SIZE);
            }
            statusLabel.setIcon(spriteScaled);
            if (problem != null) {
                // growth is paused: the bar counts down the time left to cure the problem
                growthBar.setValue(plant.getProblemTimeLeft());
                growthBar.setForeground(Theme.BAD);
                growthBar.setString(problem.getName() + "! " + plant.getProblemTimeLeft() + "% left");
            } else {
                growthBar.setValue(plant.getStageProgress());
                growthBar.setForeground(new Color(0, 160, 60));
                growthBar.setString("Stage " + plant.getStageProgress() + "%");
            }
            itemsButton.setForeground(problem != null ? Theme.BAD : Theme.TEXT);
            waterBar.setValue(plant.getWater());
            waterBar.setString("Water " + plant.getWater());
            waterBar.setForeground(plant.getWater() < 30 ? Color.RED : new Color(70, 130, 230));
            waterButton.setEnabled(!ready);
            harvestButton.setEnabled(ready);
        }
    }
}