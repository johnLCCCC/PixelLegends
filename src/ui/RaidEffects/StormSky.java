package ui.RaidEffects;

import java.awt.Color;
import java.awt.Graphics;
import java.util.Random;

// phase 2 battlefield: red sky, drifting clouds, random lightning
public class StormSky {
    public static void draw(Graphics g) {
        long now = System.currentTimeMillis();

        g.setColor(new Color(70, 0, 15, 110)); // red tint
        g.fillRect(-20, 0, 740, 450);

        g.setColor(new Color(25, 5, 20, 150)); // chunky clouds
        for (int i = 0; i < 9; i++) {
            int x = (int) ((now / (40 + i % 3 * 20) + i * 170) % 960) - 200;
            int y = i % 3 * 22;
            g.fillRect(x, y, 180, 24);
            g.fillRect(x + 30, y + 24, 110, 12);
        }

        long strike = now / 1600; // a new bolt every 1.6 seconds
        long age = now % 1600;
        if (age > 200) return;

        Random random = new Random(strike * 9973); // same shape while it lasts
        if (age < 70) {
            g.setColor(new Color(190, 210, 255, 60)); // sky flash
            g.fillRect(-20, 0, 740, 450);
        }
        int x = 40 + random.nextInt(620);
        for (int y = 30; y < 240; y += 30) {
            int next = x + random.nextInt(61) - 30;
            step(g, x, y, next, new Color(150, 80, 255), 10);
            step(g, x, y, next, Color.WHITE, 4);
            x = next;
        }
    }

    // one part of the bolt, drawn as hard-edged squares
    private static void step(Graphics g, int x, int y, int next, Color color, int size) {
        g.setColor(color);
        for (int i = 0; i < 30; i += 3) {
            g.fillRect(x + (next - x) * i / 30 - size / 2, y + i, size, 4);
        }
    }
}