import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main extends JFrame {

    public Main() {
        super("Dah-li-a Na");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(3, 1, 10, 10));

        JButton play = new JButton("Play");
        JButton howTo = new JButton("How to Play");
        JButton exit = new JButton("Exit");

        play.addActionListener(e -> startGame());
        howTo.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Buy seeds in the Shop.\nPlant and water them in the Garden.\nHarvest the flowers and sell them to Customers."));
        exit.addActionListener(e -> System.exit(0));

        add(play);
        add(howTo);
        add(exit);

        setSize(250, 220);
        setLocationRelativeTo(null);
    }

    private void startGame() {
        Player player = new Player();   // shared by all three windows
        Inventory inventory = new Inventory();
        inventory.addSeed("Tulip", 3);
        GameClock clock = new GameClock();
        Shop shop = new Shop(player, inventory);
        new GardenWindow(player, clock, inventory).setVisible(true);
        new ShopWindow(shop, player, inventory).setVisible(true);
        new CustomerWindow(player).setVisible(true);
        clock.start();
        dispose();                              // close the menu
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}