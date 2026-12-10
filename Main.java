import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class Main extends JFrame {
    // The colors of the menu. Change these to restyle everything.
    private static final Color PINK = new Color(214, 90, 135);
    private static final Color GREEN = new Color(76, 160, 96);
    private static final Color GRAY = new Color(150, 128, 140);
    private static final Color BACKGROUND = new Color(255, 242, 247);

    public Main() {
        super("Dah-li-a Na");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);


        //JLabel logo = new JLabel(ImageLoader.getInstance().getIcon("logo.png"), SwingConstants.CENTER);

        JLabel title = new JLabel("Dah-li-a Na", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 46));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("A flower shop simulator", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.ITALIC, 16));
        subtitle.setForeground(new Color(255, 225, 235));

        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(PINK);
        banner.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));  // space on top and bottom
        banner.add(title, BorderLayout.CENTER);
        banner.add(subtitle, BorderLayout.SOUTH);
        //banner.add(logo, BorderLayout.NORTH);

        // The three buttons, stacked in a column
        JButton play = makeButton("Play", GREEN);
        JButton howTo = makeButton("How to Play", PINK);
        JButton exit = makeButton("Exit", GRAY);

        play.addActionListener(e -> startGame());
        howTo.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Buy seeds in the Shop.\nPlant and water them in the Garden.\nHarvest the flowers and drag them onto Customers to sell them.", "How to Play",JOptionPane.INFORMATION_MESSAGE));
        exit.addActionListener(e -> System.exit(0));

        JPanel buttons = new JPanel(new GridLayout(3, 1, 0, 18));
        buttons.setBackground(BACKGROUND);
        buttons.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));
        buttons.add(play);
        buttons.add(howTo);
        buttons.add(exit);

        JLabel footer = new JLabel("CMSC 22 Final Project", SwingConstants.CENTER);
        footer.setForeground(Color.GRAY);
        footer.setOpaque(true);
        footer.setBackground(BACKGROUND);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        add(banner, BorderLayout.NORTH);
        add(buttons, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        setSize(460, 540);
        setLocationRelativeTo(null);   // center the window on the screen
    }

    // Makes one big colored button, so the three buttons look the same
    private JButton makeButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 20));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);   // no dotted line around the text
        button.setBorder(BorderFactory.createLineBorder(color.darker(), 3));
        return button;
    }

    private void startGame() {
        Player player = new Player();   // shared by all three windows
        Inventory inventory = new Inventory();
        inventory.addSeed("Tulip", 3);
        GameClock clock = new GameClock();
        Shop shop = new Shop(player, inventory);
        CustomerQueue queue = new CustomerQueue(new CustomerFactory(), player, new Random(),
                new ArrayList<>(shop.getSeedPrices().keySet()));
        clock.subscribe(queue);
        ProblemSpawner spawner = new ProblemSpawner(new Random(), new Difficulty());   // random insects and weeds
        clock.subscribe(spawner);
        new GardenWindow(player, clock, inventory, spawner).setVisible(true);
        new ShopWindow(shop, player, inventory).setVisible(true);
        new CustomerWindow(player, inventory, shop, queue).setVisible(true);
        clock.start();
        dispose();                              // close the menu
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}