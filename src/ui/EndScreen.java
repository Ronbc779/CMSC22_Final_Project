package ui;
import model.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// Shown when the game is won or lost
public class EndScreen extends JFrame {

    // details: a few lines of text about the game, playAgain: what the Play Again button does
    public EndScreen(boolean won, String details, Runnable playAgain) {
        super(won ? "You Win!" : "Game Over");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);

        // Top banner: green when you win, red when you lose
        JLabel title = new JLabel(won ? "You Win!" : "Game Over", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 46));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(won ? "Your flower shop is the talk of the town!"
                                         : "Your shop's reputation hit rock bottom.", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.ITALIC, 15));
        subtitle.setForeground(new Color(255, 235, 240));

        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(won ? Theme.GREEN : Theme.BAD);
        banner.setBorder(BorderFactory.createEmptyBorder(30, 10, 30, 10));
        banner.add(title, BorderLayout.CENTER);
        banner.add(subtitle, BorderLayout.SOUTH);

        // The numbers from the game
        JLabel stats = new JLabel("<html><center>" + details.replace("\n", "<br>") + "</center></html>",
                SwingConstants.CENTER);
        stats.setFont(new Font("SansSerif", Font.PLAIN, 18));
        stats.setOpaque(true);
        stats.setBackground(Theme.BACKGROUND);

        // Buttons
        JButton again = Theme.makeButton("Play Again", Theme.GREEN);
        JButton exit = Theme.makeButton("Exit", Theme.GRAY);
        again.addActionListener(e -> {
            dispose();
            playAgain.run();
        });
        exit.addActionListener(e -> System.exit(0));

        JPanel buttons = new JPanel(new GridLayout(2, 1, 0, 14));
        buttons.setBackground(Theme.BACKGROUND);
        buttons.setBorder(BorderFactory.createEmptyBorder(10, 80, 30, 80));
        buttons.add(again);
        buttons.add(exit);

        add(banner, BorderLayout.NORTH);
        add(stats, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        setSize(460, 520);
        setLocationRelativeTo(null);
    }
}