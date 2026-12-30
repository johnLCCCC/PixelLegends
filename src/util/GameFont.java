package util;

import java.awt.Font;
import java.io.File;
import java.util.Collections;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

// one place to choose the game's font
public class GameFont {
    private static final Font BASE = load();

    private static Font load() {
        try {
            Font base = Font.createFont(Font.TRUETYPE_FONT, new File("assets/fonts/game.ttf"));
            java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(base);
            return base;
        } catch (Exception e) {
            return new Font("Monospaced", Font.PLAIN, 12); // used if there's no font file
        }
    }

    public static Font of(int style, int size) {
        return BASE.deriveFont(style, (float) size);
    }

    // changes the default font of buttons, labels, etc.
    public static void install() {
        for (Object key : Collections.list(UIManager.getDefaults().keys())) {
            Object value = UIManager.get(key);
            if (value instanceof Font) {
                Font old = (Font) value;
                UIManager.put(key, new FontUIResource(of(old.getStyle(), old.getSize())));
            }
        }
    }
}