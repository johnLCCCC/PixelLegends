package ui.RaidEffects;

import entity.Unit;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.util.List;
import util.SpriteLoader;

// Boro Breath: charge orb -> layered flowing beam -> breaking apart -> smoke
public class BeamEffect {
    public static final int TICKS = 48;
    public static final int HIT = 22;

    private static final Image SHEET = SpriteLoader.load("assets/effects/WarlordBeam.png");

    // frames in sheet pixels: {left, top, right, bottom}
    private static final int[][] F = {
        {682, 32, 851, 154},  // 0: small orb
        {527, 199, 853, 356}, // 1: big orb
        {0, 379, 853, 570},   // 2: burst beam
        {0, 584, 853, 758},   // 3: full beam
        {0, 789, 853, 930},   // 4: breaking beam
        {43, 973, 853, 1101}  // 5: smoke
    };

    public static void draw(Graphics g, Unit dragon, List<? extends Unit> targets, int age) {
        if (SHEET == null || targets.isEmpty() || age < 0 || age >= TICKS) return;

        // mouth position inside the dragon sprite
        int h = dragon.getSpriteHeight();
        int w = h * 83 / 76;
        int mx = dragon.getX() + 30 - w / 2 + w * 14 / 100;
        int my = dragon.getY() + 60 - h + h * 43 / 100;

        // middle of the target team
        int tx = 0, ty = 0;
        for (Unit u : targets) {
            tx += u.getX() + 30;
            ty += u.getY() + 60 - u.getSpriteHeight() / 2;
        }
        tx /= targets.size();
        ty /= targets.size();

        // darken the arena
        int dim = age < 16 ? age * 9 : age < 35 ? 145 : Math.max(0, 145 - (age - 35) * 11);
        g.setColor(new Color(25, 0, 10, dim));
        g.fillRect(-20, 0, 740, 450);

        if (age < 16) {
            drawCharge(g, mx, my, age);
            return;
        }

        // everything along the beam is drawn pointing right, then rotated toward the team
        Graphics2D b = (Graphics2D) g.create();
        b.translate(mx, my);
        b.rotate(Math.atan2(ty - my, tx - mx));

        int full = (int) Math.hypot(tx - mx, ty - my) + 700;
        int len = age < HIT ? full * (age - 15) / (HIT - 15) : full;

        if (age < 35) {
            int thick = age < HIT ? 26 + (age - 16) * 4 : 52 + (age % 2 == 0 ? 5 : -3);
            drawBeam(b, len, thick, age);
        } else if (age < 42) {
            // the beam thins out while the broken sprite takes over
            int thick = Math.max(4, 48 - (age - 35) * 7);
            fade(b, 1f - (age - 35) / 8f);
            drawBeam(b, len, thick, age);
            fade(b, 1f);
            frame(b, 4, -10, full, 46);
        } else {
            fade(b, Math.max(0f, 1f - (age - 42) / 6f));
            frame(b, 5, (age - 42) * 14, full, 40);
        }
        b.dispose();

        if (age < 39) drawMouth(g, mx, my, age);
        if (age >= HIT && age < 42) drawHits(g, targets, age);

        if (age >= HIT && age < HIT + 4) { // impact flash
            g.setColor(new Color(255, 215, 150, 170 - (age - HIT) * 40));
            g.fillRect(-20, 0, 740, 450);
        }
    }

    // glow, flowing sprite, white core, twisting flames, rings and speed lines
    private static void drawBeam(Graphics2D g, int len, int thick, int age) {
        // 1. soft outer glow, three layers
        for (int i = 3; i >= 1; i--) {
            int r = thick * (4 + i * 2) / 6 + (age % 2) * 3;
            g.setColor(new Color(255, 60 + (3 - i) * 40, 10, 35));
            g.fillRoundRect(-10, -r, len + 10, r * 2, r, r);
        }

        // 2. the body of your sprite, repeated and scrolling forward
        Graphics2D c = (Graphics2D) g.create();
        c.clipRect(0, -thick * 2, len, thick * 4);
        int tile = thick * 7;
        int scroll = (age * 38) % tile;
        for (int x = scroll - tile; x < len; x += tile) {
            c.drawImage(SHEET, x, -thick, x + tile + 6, thick, 200, 584, 640, 758, null);
        }
        c.dispose();

        // 3. white-hot core that pulses
        int core = thick / 3 + (age % 3) * 2;
        g.setColor(new Color(255, 210, 80, 170));
        g.fillRoundRect(0, -core, len, core * 2, core, core);
        g.setColor(new Color(255, 255, 235, 235));
        g.fillRoundRect(0, -core / 2, len, core, core / 2, core / 2);

        // 4. two flame strands twisting around the beam
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int s = 0; s < 2; s++) {
            g.setColor(s == 0 ? new Color(255, 235, 140, 210) : new Color(255, 80, 20, 210));
            int lastX = 0, lastY = 0;
            for (int x = 0; x <= len; x += 6) {
                double a = x * 0.035 - age * 1.1 + s * Math.PI;
                int y = (int) (Math.sin(a) * thick * 0.95 * Math.min(1.0, x / 90.0));
                if (x > 0) g.drawLine(lastX, lastY, x, y);
                lastX = x;
                lastY = y;
            }
        }

        // 5. energy rings racing outward
        for (int i = 0; i < 4; i++) {
            int x = (age * 34 + i * 150) % 600;
            if (x > len) continue;
            int r = thick + 8 + x / 30;
            g.setStroke(new BasicStroke(4));
            g.setColor(new Color(255, 190, 70, Math.max(0, 230 - x / 3)));
            g.drawOval(x - 8, -r, 16, r * 2);
        }

        // 6. speed lines and embers
        for (int i = 0; i < 28; i++) {
            int x = (age * (45 + i % 4 * 12) + i * 97) % Math.max(1, len);
            int y = (i * 37) % (thick * 3) - thick * 3 / 2;
            g.setColor(i % 3 == 0 ? Color.WHITE : new Color(255, 160, 40));
            g.fillRect(x, y, 14 + i % 3 * 10, 2 + i % 2);
        }
    }

    // growing orb with energy pulled into the mouth
    private static void drawCharge(Graphics g, int mx, int my, int age) {
        for (int i = 0; i < 24; i++) { // streaks pulled inward
            double a = i * Math.PI / 12 + i % 3;
            int far = 100 - (age * 9 + i * 13) % 90;
            g.setColor(i % 3 == 0 ? Color.WHITE : new Color(255, 140, 30));
            g.drawLine(mx + (int) (Math.cos(a) * far), my + (int) (Math.sin(a) * far),
                    mx + (int) (Math.cos(a) * (far + 14)), my + (int) (Math.sin(a) * (far + 14)));
        }
        int r = 8 + age * 2 + (age % 2) * 3;
        glow(g, mx, my, r + 14);
        orb(g, mx, my, age < 8 ? 0 : 1, r);
    }

    // fireball and shockwave that cover where the beam starts
    private static void drawMouth(Graphics g, int mx, int my, int age) {
        int r = 30 + (age % 2) * 5;
        glow(g, mx, my, r + 16);
        orb(g, mx, my, 1, r);
        if (age < 26) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setStroke(new BasicStroke(4));
            int m = age - 16;
            g2.setColor(new Color(255, 220, 130, 230 - m * 22));
            g2.drawOval(mx - 12 - m * 6, my - 24 - m * 11, 24 + m * 12, 48 + m * 22);
            g2.dispose();
        }
    }

    // fire splashing off each hero
    private static void drawHits(Graphics g, List<? extends Unit> targets, int age) {
        for (Unit u : targets) {
            int cx = u.getX() + 30;
            int cy = u.getY() + 60 - u.getSpriteHeight() / 2;
            glow(g, cx, cy, 20 + (age % 2) * 6);
            for (int i = 0; i < 16; i++) { // sparks spraying back
                int life = (age * 3 + i * 5) % 20;
                int px = cx - life * (2 + i % 3);
                int py = cy + (i % 7 - 3) * life / 2;
                int size = 8 - life / 3;
                g.setColor(i % 3 == 0 ? Color.WHITE
                        : i % 3 == 1 ? new Color(255, 220, 80) : new Color(255, 90, 20));
                g.fillRect(px, py, size, size);
            }
        }
    }

    private static void glow(Graphics g, int x, int y, int r) {
        for (int i = 3; i >= 1; i--) {
            int k = r * (i + 1) / 4;
            g.setColor(new Color(255, 150 + (3 - i) * 40, 40, 50));
            g.fillOval(x - k, y - k, k * 2, k * 2);
        }
    }

    // one orb frame, mirrored so its point faces left, ball centered on (x, y)
    private static void orb(Graphics g, int x, int y, int i, int r) {
        int[] f = F[i];
        int w = (f[2] - f[0]) * r * 2 / (f[3] - f[1]);
        int front = x - w * (i == 0 ? 45 : 35) / 100;
        g.drawImage(SHEET, front + w, y - r, front, y + r, f[0], f[1], f[2], f[3], null);
    }

    private static void frame(Graphics g, int i, int from, int to, int half) {
        int[] f = F[i];
        g.drawImage(SHEET, from, -half, to, half, f[0], f[1], f[2], f[3], null);
    }

    private static void fade(Graphics2D g, float alpha) {
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, alpha)));
    }

    public static int shake(int age) {
        int power = age >= HIT && age < HIT + 14 ? 4 + (HIT + 14 - age)
                : age >= 16 && age < 39 ? 4 : age >= 8 && age < 16 ? 2 : 0;
        return age % 2 == 0 ? power : -power;
    }
}