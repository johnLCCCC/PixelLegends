package ui.Border;

import java.awt.*;
import javax.swing.border.AbstractBorder;

// shared pixel frame: gold with one accent color per panel
public class PixelBorder extends AbstractBorder {
    private static final Color DARK = new Color(13, 10, 24);
    private static final Color GOLD = new Color(215, 175, 55);

    private final Color accent;

    public PixelBorder(Color accent) {
        this.accent = accent;
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(8, 8, 8, 8);
        return insets;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        ring(g, x, y, w, h, DARK);                        // 0 to 2
        ring(g, x + 2, y + 2, w - 4, h - 4, GOLD);        // 2 to 4
        ring(g, x + 4, y + 4, w - 8, h - 8, GOLD);        // 4 to 6
        ring(g, x + 6, y + 6, w - 12, h - 12, accent);    // 6 to 8

        gem(g, x, y);
        gem(g, x + w - 10, y);
        gem(g, x, y + h - 10);
        gem(g, x + w - 10, y + h - 10);
    }

    // a 2px thick rectangle outline
    private void ring(Graphics g, int x, int y, int w, int h, Color color) {
        g.setColor(color);
        g.fillRect(x, y, w, 2);
        g.fillRect(x, y + h - 2, w, 2);
        g.fillRect(x, y, 2, h);
        g.fillRect(x + w - 2, y, 2, h);
    }

    private void gem(Graphics g, int x, int y) {
        g.setColor(DARK);
        g.fillRect(x, y, 10, 10);
        g.setColor(accent);
        g.fillRect(x + 2, y + 2, 6, 6);
        g.setColor(Color.WHITE);
        g.fillRect(x + 3, y + 3, 2, 2);
    }
}