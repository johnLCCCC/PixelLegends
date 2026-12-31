package ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;

/** The look of every damage number. */
public class DamageText {
    public static final int LIFE = 20; // ticks on screen

    // age goes 0 to LIFE, big = a heavy hit
    public static void draw(Graphics g, int amount, int x, int y, int age, boolean big) {
        if (age < 0 || age >= LIFE) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = (big ? 28 : 21) + Math.max(0, 4 - age) * 4; // pops in, then settles
        int rise = 26 - (LIFE - age) * (LIFE - age) * 26 / (LIFE * LIFE); // fast, then slow
        float alpha = Math.min(1f, (LIFE - age) / 6f); // fades at the end
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        g2.setFont(util.GameFont.of(Font.BOLD, size));
        Shape text = g2.getFont().createGlyphVector(g2.getFontRenderContext(), "-" + amount)
                .getOutline(x, y - rise);

        g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(30, 0, 10)); // dark outline
        g2.draw(text);
        g2.setColor(age < 3 ? Color.WHITE // white flash first
                : big ? new Color(255, 130, 30) : new Color(255, 65, 65));
        g2.fill(text);
        g2.dispose();
    }
}