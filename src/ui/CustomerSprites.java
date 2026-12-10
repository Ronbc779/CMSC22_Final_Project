package ui;
import model.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;

// Loads the customers' pictures from the customerSprites folder, for example customerSprites/Sunny_Happy.png.
// There is only one of these (Singleton), so each picture is loaded and resized only once.
public class CustomerSprites {
    private static final String FOLDER = "customerSprites/";
    private static CustomerSprites instance;

    private final Map<String, ImageIcon> cache = new HashMap<>();

    private CustomerSprites() { }

    public static CustomerSprites getInstance() {
        if (instance == null) {
            instance = new CustomerSprites();
        }
        return instance;
    }

    // The picture of a character for a mood ("Happy", "Neutral" or "Angry"), fitted into a size x size box.
    // Returns null if the picture file was not found.
    public ImageIcon get(String character, String mood, int size) {
        String key = character + "_" + mood + "@" + size;
        if (!cache.containsKey(key)) {
            ImageIcon original = new ImageIcon(FOLDER + character + "_" + mood + ".png");
            cache.put(key, Pictures.fit(original, size));
        }
        return cache.get(key);
    }
}