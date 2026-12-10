package ui;
import model.*;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;

// Colors and the button style shared by all windows, so the game looks consistent
public final class Theme {
    // message colors
    public static final Color GOOD = new Color(30, 140, 60);   // green: success
    public static final Color BAD = new Color(200, 40, 40);    // red: failure
    public static final Color WARN = new Color(210, 120, 0);   // orange: warning
    public static final Color TEXT = new Color(40, 40, 40);    // normal text

    // menu and end screen colors
    public static final Color PINK = new Color(214, 90, 135);
    public static final Color GREEN = new Color(76, 160, 96);
    public static final Color GRAY = new Color(150, 128, 140);
    public static final Color BACKGROUND = new Color(255, 242, 247);

    private Theme() { }

    // Makes one big colored button, so the menu and the end screen look the same
    public static JButton makeButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 20));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);   // no dotted line around the text
        button.setBorder(BorderFactory.createLineBorder(color.darker(), 3));
        return button;
    }
}