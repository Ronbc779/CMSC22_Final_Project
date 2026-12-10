package ui;
import model.*;
import java.awt.Image;
import javax.swing.ImageIcon;

// A small helper for pictures that the windows share
public final class Pictures {

    private Pictures() { }

    // Resizes a picture to fit a size x size box and keeps its shape.
    // Returns null if the picture file was not found.
    public static ImageIcon fit(ImageIcon icon, int size) {
        if (icon == null || icon.getIconWidth() <= 0) {
            return null;
        }
        double scale = Math.min((double) size / icon.getIconWidth(), (double) size / icon.getIconHeight());
        int width = Math.max(1, (int) (icon.getIconWidth() * scale));
        int height = Math.max(1, (int) (icon.getIconHeight() * scale));
        return new ImageIcon(icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH));
    }
}