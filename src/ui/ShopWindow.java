package ui;
import model.*;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class ShopWindow extends JFrame implements ChangeObserver {
    private final Shop shop;
    private final Player player;
    private final Inventory inventory;
    private final JLabel moneyLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel statusLabel = new JLabel(" ", SwingConstants.CENTER);
    private final List<Runnable> refreshers = new ArrayList<>();  // each one updates an "Owned" label

    public ShopWindow(Shop shop, Player player, Inventory inventory) {
        super("Shop");
        this.shop = shop;
        this.player = player;
        this.inventory = inventory;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));
        setResizable(false);

        // One row for everything the shop sells. The rows come from the Shop's price lists.
        JPanel seedPanel = new JPanel(new GridLayout(0, 1, 0, 4));
        seedPanel.setBorder(BorderFactory.createTitledBorder("Seeds"));
        for (Map.Entry<String, Integer> seed : shop.getSeedPrices().entrySet()) {
            String name = seed.getKey();
            addRow(seedPanel, name, seed.getValue(),
                    () -> inventory.getSeedCount(name), () -> shop.buySeed(name));
        }

        JPanel itemPanel = new JPanel(new GridLayout(0, 1, 0, 4));
        itemPanel.setBorder(BorderFactory.createTitledBorder("Supplies"));
        for (Map.Entry<String, Integer> item : shop.getItemPrices().entrySet()) {
            String name = item.getKey();
            addRow(itemPanel, name, item.getValue(),
                    () -> inventory.getItemCount(name), () -> shop.buyItem(name));
        }

        JPanel center = new JPanel(new GridLayout(2, 1, 0, 5));
        center.add(seedPanel);
        center.add(itemPanel);

        add(moneyLabel, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        player.subscribe(this);     // money changed
        inventory.subscribe(this);  // owned counts changed
        changed();

        setSize(340, 340);
        setLocation(800, 100);
    }

    // One row: name and price, how many you own, and a Buy button
    private void addRow(JPanel panel, String name, int price, IntSupplier owned, BooleanSupplier buy) {
        JLabel nameLabel = new JLabel(name + " (" + price + ")");
        JLabel ownedLabel = new JLabel();
        JButton buyButton = new JButton("Buy");
        buyButton.addActionListener(e -> {
            if (buy.getAsBoolean()) {
                statusLabel.setForeground(Theme.GOOD);
                statusLabel.setText("Bought 1 " + name + ".");
            } else {
                statusLabel.setForeground(Theme.BAD);
                statusLabel.setText("Not enough money for " + name + " (" + price + ").");
            }
        });
        refreshers.add(() -> ownedLabel.setText("Owned: " + owned.getAsInt()));

        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.add(nameLabel, BorderLayout.WEST);
        row.add(ownedLabel, BorderLayout.CENTER);
        row.add(buyButton, BorderLayout.EAST);
        panel.add(row);
    }

    // Runs when the player's money or the inventory changes
    @Override
    public void changed() {
        moneyLabel.setText("Money: " + player.getMoney());
        for (Runnable refresh : refreshers) {
            refresh.run();
        }
    }
}