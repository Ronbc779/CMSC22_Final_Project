package ui;
import model.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.TransferHandler;

// Left half: up to 3 customers. Right half: the inventory (harvested flowers).
// Drag a flower from the inventory onto a customer to sell it.
public class CustomerWindow extends JFrame implements ChangeObserver {
    private static final int FACE_SIZE = 64;   // size of a customer's picture

    private final Player player;
    private final Inventory inventory;
    private final Shop shop;
    private final CustomerQueue queue;

    private final JLabel moneyLabel = new JLabel();
    private final JLabel reputationLabel = new JLabel();
    private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);
    private final DefaultListModel<String> flowerModel = new DefaultListModel<>();
    private final JList<String> flowerList = new JList<>(flowerModel);
    private final List<CustomerCard> cards = new ArrayList<>();

    public CustomerWindow(Player player, Inventory inventory, Shop shop, CustomerQueue queue) {
        super("Customers");
        this.player = player;
        this.inventory = inventory;
        this.shop = shop;
        this.queue = queue;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));
        setResizable(false);

        // Left half: the customer cards
        JPanel left = new JPanel(new GridLayout(CustomerQueue.MAX_CUSTOMERS, 1, 0, 8));
        left.setBorder(BorderFactory.createTitledBorder("Customers"));
        for (int i = 0; i < CustomerQueue.MAX_CUSTOMERS; i++) {
            CustomerCard card = new CustomerCard();
            cards.add(card);
            left.add(card);
        }

        // Right half: the inventory. Flowers can be dragged out of the list.
        setupFlowerList();
        JPanel stats = new JPanel(new GridLayout(2, 1));
        stats.add(moneyLabel);
        stats.add(reputationLabel);
        JLabel hint = new JLabel("Drag a flower onto a customer", SwingConstants.CENTER);
        hint.setForeground(Color.GRAY);
        JPanel right = new JPanel(new BorderLayout(5, 5));
        right.setBorder(BorderFactory.createTitledBorder("Inventory"));
        right.add(stats, BorderLayout.NORTH);
        right.add(new JScrollPane(flowerList), BorderLayout.CENTER);
        right.add(hint, BorderLayout.SOUTH);

        JPanel halves = new JPanel(new GridLayout(1, 2, 8, 0));
        halves.add(left);
        halves.add(right);

        messageLabel.setPreferredSize(new Dimension(0, 40));
        add(halves, BorderLayout.CENTER);
        add(messageLabel, BorderLayout.SOUTH);

        player.subscribe(this);                      // money or reputation changed
        inventory.subscribe(this);                   // flowers changed
        queue.subscribe(this::refreshCustomers);     // customers arrived, left, or lost patience
        queue.setAngryListener(c -> showMessage(c.getTypeName() + " customer left angry! -"
                + c.getReputationPenalty() + " reputation", Theme.BAD));

        changed();
        refreshCustomers();
        setSize(560, 460);
        setLocation(750, 450);
    }

    // Runs when the player's money or the inventory changes
    @Override
    public void changed() {
        moneyLabel.setText("Money: " + player.getMoney());
        reputationLabel.setText("Reputation: " + player.getReputation() + "/" + GameManager.WIN_REPUTATION);
        syncFlowerList();
    }

    private void refreshCustomers() {
        List<Customer> waiting = queue.getCustomers();
        for (int i = 0; i < cards.size(); i++) {
            cards.get(i).showCustomer(i < waiting.size() ? waiting.get(i) : null);
        }
    }

    private void showMessage(String text, Color color) {
        messageLabel.setForeground(color);
        messageLabel.setText("<html><center>" + text + "</center></html>");
    }

    // ---------- Inventory (right half) ----------

    private void setupFlowerList() {
        flowerList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        flowerList.setDragEnabled(true);
        flowerList.setTransferHandler(new TransferHandler() {
            @Override
            public int getSourceActions(JComponent c) {
                return COPY;
            }

            // What gets dragged: just the flower's name
            @Override
            protected Transferable createTransferable(JComponent c) {
                String flower = flowerList.getSelectedValue();
                return flower == null ? null : new StringSelection(flower);
            }
        });
        // Each row shows the flower and how many you have
        flowerList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setText(value + "  x" + inventory.getFlowerCount((String) value));
                return label;
            }
        });
    }

    // Only rebuilds the list when a flower type is added or runs out, so a drag in progress is not interrupted
    private void syncFlowerList() {
        List<String> names = new ArrayList<>();
        for (Map.Entry<String, Integer> flower : inventory.getFlowers().entrySet()) {
            if (flower.getValue() > 0) {
                names.add(flower.getKey());
            }
        }
        List<String> shown = new ArrayList<>();
        for (int i = 0; i < flowerModel.size(); i++) {
            shown.add(flowerModel.get(i));
        }
        if (!names.equals(shown)) {
            flowerModel.clear();
            for (String name : names) {
                flowerModel.addElement(name);
            }
        }
        flowerList.repaint();   // the counts may have changed
    }

    // ---------- Selling ----------

    // A flower was dropped on a customer
    private boolean handleDrop(Customer customer, String flowerName) {
        if (!customer.getFlowerName().equals(flowerName)) {
            showMessage("This customer wants " + customer.getFlowerName() + ", not " + flowerName + ".", Theme.BAD);
            return false;
        }
        int payment = shop.sellTo(customer);
        if (payment == 0) {
            showMessage("You need " + customer.getAmount() + " " + flowerName + " (you have " + inventory.getFlowerCount(flowerName) + ").", Theme.BAD);
            return false;
        }
        queue.remove(customer);
        showMessage("Sold " + customer.getAmount() + " " + flowerName + " for " + payment
                + "! +" + customer.getReputationReward() + " reputation", Theme.GOOD);
        return true;
    }

    // One of the 3 customer slots. It is either empty or shows a waiting customer.
    class CustomerCard extends JPanel {
        private Customer customer = null;
        private final JLabel titleLabel = new JLabel("", SwingConstants.CENTER);
        private final JLabel infoLabel = new JLabel("", SwingConstants.CENTER);
        private final JProgressBar patienceBar = new JProgressBar(0, 100);
        private String shownMood = null;   // the mood whose picture is showing now

        CustomerCard() {
            setLayout(new BorderLayout(3, 3));
            patienceBar.setStringPainted(true);
            add(titleLabel, BorderLayout.NORTH);
            add(infoLabel, BorderLayout.CENTER);
            add(patienceBar, BorderLayout.SOUTH);

            // Accept a dropped flower, but only when there is a customer in this slot
            setTransferHandler(new TransferHandler() {
                @Override
                public boolean canImport(TransferSupport support) {
                    return customer != null && support.isDataFlavorSupported(DataFlavor.stringFlavor);
                }

                @Override
                public boolean importData(TransferSupport support) {
                    if (!canImport(support)) {
                        return false;
                    }
                    try {
                        String flower = (String) support.getTransferable().getTransferData(DataFlavor.stringFlavor);
                        return handleDrop(customer, flower);
                    } catch (Exception e) {
                        return false;
                    }
                }
            });
            showEmpty();   // every slot starts out empty
        }

        // What an empty slot looks like
        private void showEmpty() {
            titleLabel.setText("Waiting for customers...");
            titleLabel.setForeground(Color.GRAY);
            infoLabel.setText(" ");
            infoLabel.setIcon(null);
            setBorder(BorderFactory.createDashedBorder(Color.LIGHT_GRAY));
        }

        // Called whenever the queue changes (every clock tick)
        void showCustomer(Customer c) {
            if (c != customer) {   // a different customer: set up the texts once
                customer = c;
                shownMood = null;
                if (c == null) {
                    showEmpty();
                } else {
                    int payment = c.computePayment(shop.getUnitPrice(c.getFlowerName()));
                    titleLabel.setText(c.getCharacterName() + " (" + c.getTypeName() + ")");
                    titleLabel.setForeground(Theme.TEXT);
                    infoLabel.setText("<html><center>Wants " + c.getAmount() + " " + c.getFlowerName()
                            + "<br>Pays " + payment + "</center></html>");
                    infoLabel.setIconTextGap(12);
                    setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
                }
            }
            patienceBar.setVisible(c != null);
            if (c != null) {
                // The face changes with the customer's mood: happy, then neutral, then angry
                String mood = c.getMood();
                if (!mood.equals(shownMood)) {
                    shownMood = mood;
                    infoLabel.setIcon(CustomerSprites.getInstance().get(c.getCharacterName(), mood, FACE_SIZE));
                }
                int percent = c.getPatiencePercent();
                patienceBar.setValue(percent);
                patienceBar.setString("Patience " + percent + "%");
                patienceBar.setForeground(percent > 50 ? Theme.GOOD : percent > 25 ? Theme.WARN : Theme.BAD);
            }
        }
    }
}