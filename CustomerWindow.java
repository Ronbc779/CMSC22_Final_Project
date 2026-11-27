import java.awt.Color;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;

public class CustomerWindow extends JFrame implements ChangeObserver {
    private final Player player;
    private final JLabel moneyLabel = new JLabel();

    public CustomerWindow(Player player) {
        super("Customers");
        this.player = player;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new FlowLayout());
        setResizable(false);


        JButton sell = new JButton("Sell flower (+10)");
        sell.addActionListener(e -> sell.setBackground(Color.orange));

        add(new JLabel("Customer wants: 1 Rose"));
        add(sell);
        add(moneyLabel);

        changed();
        setSize(300, 150);
        setLocation(1000, 400);
    }

    @Override
    public void changed() {
        moneyLabel.setText("Money: ");
    }
}