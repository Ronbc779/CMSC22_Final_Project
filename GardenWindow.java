import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.Border;

public class GardenWindow extends JFrame implements ChangeObserver {
    private final Player player;
    private final JLabel moneyLabel = new JLabel();

    public GardenWindow(Player player) {
        super("Garden");
        this.player = player;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        setResizable(false);
        setUndecorated(true);

        JButton harvest = new JButton("Button");
        add(moneyLabel);
        add(harvest);
        changed();
        setSize(689, 460);
        setLocation(100, 200);

        Border border = BorderFactory.createLineBorder(Color.black, 2);
        JLabel label1 = new JLabel();
        JPanel panel1 = new JPanel();
        // panel1.setBackground(Color.red);
        panel1.setLayout(new BorderLayout());
        panel1.setBounds(0, 0, 175, 175);
        panel1.setBorder(border);
        JPanel panel2 = new JPanel();
        // panel2.setBackground(Color.yellow);
        panel2.setLayout(new BorderLayout());
        panel2.setBounds(175, 0, 175, 175);
        panel2.setBorder(border);
        JPanel panel3 = new JPanel();
        // panel3.setBackground(Color.blue);
        panel3.setLayout(new BorderLayout());
        panel3.setBounds(500, 0, 175, 175);
        panel3.setBorder(border);
        JPanel panel4 = new JPanel();
        // panel4.setBackground(Color.green);
        panel4.setLayout(new BorderLayout());
        panel4.setBounds(0, 175, 175, 175);
        panel4.setBorder(border);
        JPanel panel5 = new JPanel();
        // panel5.setBackground(Color.green);
        panel5.setLayout(new BorderLayout());
        panel5.setBounds(0, 175, 175, 175);
        panel5.setBorder(border);
        JPanel panel6 = new JPanel();
        // panel6.setBackground(Color.green);
        panel6.setLayout(new BorderLayout());
        panel6.setBounds(0, 175, 175, 175);
        panel6.setBorder(border);

        panel1.add(label1);
        panel2.add(label1);
        panel3.add(label1);
        panel4.add(label1);
        panel5.add(label1);
        panel6.add(label1);


        
        add(panel1);
        add(panel2);
        add(panel3);
        add(panel4);
        add(panel5);
        add(panel6);
        setVisible(true);
    }

    @Override
    public void changed() {
        moneyLabel.setText("Money: ");
    }
}