package ui;

import java.awt.*;
import java.util.Random;
import javax.swing.*;

public class Theme {
    public static final Color STARS = new Color(255, 255, 255, 110);

    // gradient with small dots; rise moves the dots upward
    public static void paint(Graphics g, int w, int h, Color top, Color bottom,
                             Color dots, int rise) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(new GradientPaint(0, 0, top, 0, h, bottom));
        g2.fillRect(0, 0, w, h);

        if (dots != null) {
            Random random = new Random(7); // same spots every time
            g2.setColor(dots);
            for (int i = 0; i < 60; i++) {
                int size = 1 + random.nextInt(3);
                int x = random.nextInt(Math.max(1, w));
                int y = random.nextInt(Math.max(1, h));
                g2.fillRect(x, Math.floorMod(y - rise, Math.max(1, h)), size, size);
            }
        }
        g2.dispose();
    }

    // particle position, based on the clock
    public static int rise() {
        return (int) ((System.currentTimeMillis() / 50) % 100000);
    }

    // repaints a panel while it's on screen
    public static void animate(JComponent panel) {
        new Timer(50, e -> {
            if (panel.isShowing()) panel.repaint();
        }).start();
    }

    // makes the plain purple sections inside a panel transparent
    public static void seeThrough(Container root) {
        Color plain = new Color(40, 32, 80);
        for (Component c : root.getComponents()) {
            if (c instanceof JScrollPane || c instanceof JViewport) {
                ((JComponent) c).setOpaque(false);
            } else if (c instanceof JPanel && plain.equals(c.getBackground())) {
                ((JPanel) c).setOpaque(false);
            }
            if (c instanceof JViewport) {
                ((JViewport) c).setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
            }
            if (c instanceof Container) seeThrough((Container) c);
        }
    }
}