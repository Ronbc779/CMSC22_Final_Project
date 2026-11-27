import java.awt.Color;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;

public class ShopWindow extends JFrame implements ChangeObserver {
    private final Player player;
    private final JLabel moneyLabel = new JLabel();
    private final JLabel statusLabel = new JLabel(" ");

    public ShopWindow(Player player) {
        super("Shop");
        this.player = player;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new FlowLayout());
        setResizable(false);


        JButton buy = new JButton("Press");
        buy.addActionListener(e -> {
            buy.setBackground(Color.green);
        });
        add(moneyLabel);
        add(buy);
        add(statusLabel);

        changed();
        setSize(300, 150);
        setLocation(1000, 200);
    }

    @Override
    public void changed() {
        moneyLabel.setText("Money: ");
    }
}