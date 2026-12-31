package ui.HeroSpecials;

import entity.Unit;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.List;
import util.SpriteLoader;

// Yuji: MEGA CLEAVE cutscene, he dashes in with three Black Flashes, leaps back, then cleaves
public class YujiEffect {
    public static final int TICKS = 102;
    private static final int HIT = 86; // the cleave lands (damage is 16 ticks before the end)

    private static final Image SHEET = SpriteLoader.load("assets/effects/yuji.png");
    private static final Color RED = new Color(230, 20, 40);
    private static final Color BLOOD = new Color(120, 0, 15);

    // frames in the sheet: spark, slashes, cross, crescent, crescent burst, pieces
    private static final int[][] F = {
        {0, 7, 25, 45}, {33, 4, 65, 51}, {70, 2, 102, 50},
        {104, 0, 139, 53}, {141, 1, 178, 53}, {181, 5, 207, 50}
    };

    public static void draw(Graphics g, Unit yuji, List<? extends Unit> enemies, int age) {
        if (SHEET == null || enemies.isEmpty()) return;
        Image img = SpriteLoader.load(yuji.getSpriteFolder() + yuji.getName() + ".png");
        if (img == null) return;

        if (age < 20) {
            drawScene(g, img, age);
            return;
        }

        int ex = 0, ey = 0; // middle of the enemies
        for (Unit e : enemies) {
            ex += e.getX() + 30;
            ey += e.getY() + 60 - e.getSpriteHeight() / 2;
        }
        ex /= enemies.size();
        ey /= enemies.size();
        int homeX = yuji.getX() + 30, homeY = yuji.getY() + 60;
        int tall = yuji.getSpriteHeight() * 3 / 2; // he grows a bit while attacking

        int dim = age < HIT ? 215 : Math.max(0, 215 - (age - HIT) * 16);
        g.setColor(new Color(8, 0, 4, dim));
        g.fillRect(-20, -20, 740, 490);

        if (age < 30) { // charge: aura, cracks, sparks pulled in
            int t = age - 20;
            cracks(g, homeX, homeY, 20 + t * 9);
            aura(g, homeX, homeY, age);
            stand(g, img, homeX + (age % 2 == 0 ? 2 : -2), homeY, tall, 1f);
            bolts(g, homeX, homeY - tall / 2, 40 + t * 7, age);
        } else if (age < 66) { // three Black Flashes, 12 ticks each
            int n = (age - 30) / 12, t = (age - 30) % 12;
            Unit e = enemies.get(n % enemies.size());
            int hitX = e.getX() - 10, hitY = e.getY() + 60;
            int fromX = homeX, fromY = homeY;
            if (n > 0) {
                Unit last = enemies.get((n - 1) % enemies.size());
                fromX = last.getX() - 10;
                fromY = last.getY() + 60;
            }
            if (t < 3) { // dash with afterimages
                for (int k = 4; k >= 0; k--) {
                    double at = Math.max(0, (t + 1) / 3.0 - k * 0.15);
                    stand(g, img, fromX + (int) ((hitX - fromX) * at),
                            fromY + (int) ((hitY - fromY) * at), tall, 1f - k * 0.2f);
                }
                for (int i = 0; i < 16; i++) { // speed lines
                    g.setColor(i % 2 == 0 ? RED : Color.WHITE);
                    g.fillRect((i * 97 + age * 90) % 700, (i * 53) % 420, 90, 2);
                }
            } else {
                int k = t - 3; // ticks since the punch landed
                int cx = e.getX() + 30, cy = e.getY() + 60 - e.getSpriteHeight() / 2;
                if (k < 4) { // impact frames: white, inverted, then crimson
                    g.setColor(k == 0 ? Color.WHITE : k == 1 ? Color.BLACK : RED);
                    g.fillRect(-20, -20, 740, 490);
                    for (int i = 0; i < 24; i++) { // lines pointing at the fist
                        double a = i * Math.PI / 12 + n;
                        cut(g, cx + (int) (Math.cos(a) * 320), cy + (int) (Math.sin(a) * 320),
                                190, a, 8 + i % 3 * 5, k == 1 ? Color.WHITE : Color.BLACK);
                    }
                }
                stand(g, k == 1 ? invert(img) : img, hitX, hitY, tall, 1f);
                blackFlash(g, cx, cy, 90 + Math.min(k, 3) * 15 + n * 30, n * 10 + k / 2);
                if (k < 4) starburst(g, cx, cy, 110 + n * 30 - k * 20);

                Graphics2D g2 = (Graphics2D) g.create(); // shock rings
                g2.setStroke(new BasicStroke(5));
                for (int i = 0; i < 2; i++) {
                    int r = k * 22 - i * 35;
                    if (r <= 0) continue;
                    g2.setColor(new Color(i == 0 ? 255 : 230, i == 0 ? 255 : 20,
                            i == 0 ? 255 : 40, Math.max(0, 230 - r)));
                    g2.drawOval(cx - r, cy - r, r * 2, r * 2);
                }
                g2.dispose();

                int size = (26 + n * 8) + Math.max(0, 3 - k) * 10; // the word slams in
                g.setFont(util.GameFont.of(Font.BOLD, size));
                String word = n == 2 ? "BLACK FLASH!" : (n + 1) + " HIT";
                int wide = g.getFontMetrics().stringWidth(word); // keep it on screen
                text(g, word, Math.max(10, Math.min(690 - wide, cx - wide / 2)), cy - 85);
            }
        } else if (age < HIT) { // back home, leaps, marks every enemy, throws the cleave
            int up = age < 74 ? (age - 66) * 9 : 72;
            aura(g, homeX, homeY - up, age);
            stand(g, img, homeX, homeY - up, tall, 1f);
            for (int i = 0; i < enemies.size(); i++) { // cut lines appear one after another
                if (age < 68 + i * 2) continue;
                Unit e = enemies.get(i);
                int cx = e.getX() + 30, cy = e.getY() + 60 - e.getSpriteHeight() / 2;
                cut(g, cx, cy, 55, -0.5, age % 2 == 0 ? 5 : 3, Color.WHITE);
                cut(g, cx, cy, 45, 0.7, age % 2 == 0 ? 3 : 5, RED);
            }
            if (age >= 74 && age < 79) { // arm swing
                frame(g, 3, homeX + 45, homeY - up - tall / 2, 2.5 + (age - 74) * 0.6, true, 1f);
            }
            if (age >= 79) { // the giant crescent flies and carves the ground
                double done = (age - 78) / 8.0;
                int px = homeX + 45 + (int) ((ex - homeX - 45) * done);
                int py = homeY - up - tall / 2 + (int) ((ey - homeY + up + tall / 2) * done);
                line(g, homeX + 60, homeY, px, homeY + (int) ((ey + 40 - homeY) * done), 9, RED);
                for (int k = 3; k >= 0; k--) {
                    frame(g, 3, px - k * 45, py, 4 + done * 3, true, 1f - k * 0.27f);
                }
            }
        } else {
            drawCleave(g, img, yuji, enemies, ex, ey, age - HIT);
        }
        hitParticles(g, enemies, age);
    }

    // sparks and blood-red chunks that keep flying after each Black Flash
    private static void hitParticles(Graphics g, List<? extends Unit> enemies, int age) {
        for (int n = 0; n < 3; n++) {
            int t = age - (33 + n * 12); // ticks since this hit landed
            if (t < 0 || t >= 22) continue;
            Unit e = enemies.get(n % enemies.size());
            int cx = e.getX() + 30, cy = e.getY() + 60 - e.getSpriteHeight() / 2;

            if (t >= 3) { // dark smoke and flecks left behind, slowly fading
                int fade = Math.max(0, 190 - t * 9);
                for (int i = 0; i < 9; i++) {
                    int r = 9 + i % 3 * 4 + t / 2;
                    int px = cx + (i * 37) % 80 - 40;
                    int py = cy + (i * 23) % 50 - 20 - t * (1 + i % 2);
                    g.setColor(new Color(12, 4, 8, fade));
                    g.fillOval(px - r, py - r, r * 2, r * 2);
                    g.setColor(new Color(i % 2 == 0 ? 230 : 40, 10, 30, fade));
                    g.fillRect(px + (i % 2 == 0 ? r : -r), py - t, 5, 5);
                }
            }
            if (t >= 16) continue; // the flying sparks end before the smoke
            int count = 24 + n * 10; // each hit throws more
            for (int i = 0; i < count; i++) {
                double a = i * Math.PI * 2 / count + n;
                int far = 15 + t * (7 + i % 4 * 3);
                int size = Math.max(2, 10 - t / 2 - i % 3);
                g.setColor(i % 4 == 0 ? Color.WHITE : i % 4 == 1 ? Color.BLACK
                        : i % 4 == 2 ? RED : BLOOD);
                g.fillRect(cx + (int) (Math.cos(a) * far),
                        cy + (int) (Math.sin(a) * far * 0.7) + t * t / 3, size, size);
            }
        }
    }

    // t goes 0 to 15
    private static void drawCleave(Graphics g, Image img, Unit yuji,
                                   List<? extends Unit> enemies, int ex, int ey, int t) {
        if (t < 5) { // freeze frame: red screen, black shapes, slash grid
            g.setColor(t < 1 ? Color.WHITE : RED);
            g.fillRect(-20, -20, 740, 490);
            shadow(g, img, yuji);
            for (Unit e : enemies) {
                shadow(g, SpriteLoader.load(e.getSpriteFolder() + e.getName() + ".png"), e);
            }
            for (int i = 0; i < t * 3; i++) {
                cut(g, ex + (i * 67) % 200 - 100, ey + (i * 43) % 160 - 80, 600,
                        i % 2 == 0 ? -0.55 - i * 0.04 : 0.55 + i * 0.04,
                        i % 3 == 0 ? 14 : 6, i % 4 == 3 ? Color.WHITE : Color.BLACK);
            }
            return;
        }

        int width = Math.max(0, 46 - (t - 5) * 5); // the world is split
        cut(g, ex, ey, 800, -0.5, width, RED);
        cut(g, ex, ey, 800, 0.5, width, RED);
        cut(g, ex, ey, 800, -0.5, width / 3, Color.WHITE);
        cut(g, ex, ey, 800, 0.5, width / 3, Color.WHITE);

        frame(g, t < 10 ? 4 : 5, ex, ey, 6 + t * 0.35, false, Math.max(0f, Math.min(1f, (15 - t) / 5f)));
        for (Unit e : enemies) {
            blackFlash(g, e.getX() + 30, e.getY() + 60 - e.getSpriteHeight() / 2,
                    Math.max(0, 130 - (t - 5) * 12), t + e.getX());
        }

        Graphics2D g2 = (Graphics2D) g.create(); // shockwaves
        g2.setStroke(new BasicStroke(6));
        for (int i = 0; i < 3; i++) {
            int r = (t - 5) * 45 - i * 60;
            if (r <= 0 || r > 450) continue;
            g2.setColor(i == 1 ? Color.BLACK : RED);
            g2.drawOval(ex - r, ey + 40 - r / 3, r * 2, r * 2 / 3);
        }
        g2.dispose();

        for (int i = 0; i < 46; i++) { // debris flies up, then falls
            int u = t - 5;
            int px = ex + ((i * 47) % 44 - 22) * u;
            int py = ey + 45 - u * (10 + i % 5 * 4) + u * u;
            int size = 4 + i % 3 * 4;
            g.setColor(i % 3 == 0 ? Color.BLACK : i % 3 == 1 ? RED : new Color(130, 115, 120));
            g.fillRect(px, py, size, size);
        }
    }

    // close-up of Yuji, then the name slams in, t goes 0 to 19
    private static void drawScene(Graphics g, Image img, int t) {
        g.setColor(new Color(18, 0, 4));
        g.fillRect(-20, -20, 740, 490);
        for (int i = 0; i < 30; i++) {
            int lx = 700 - (t * 70 + i * 131) % 900;
            g.setColor(new Color(230, 20, 40, 70 + i % 4 * 45));
            g.fillRect(lx, 50 + (i * 47) % 350, 90 + i % 5 * 30, 2 + i % 3);
        }
        stand(g, img, 190, 390 + t * 2, 300 + t * 4, 1f);
        if (t >= 4) bolts(g, 265, 225, Math.min(130, (t - 3) * 30), t);

        if (t >= 8) {
            int size = Math.max(64, 100 - (t - 8) * 18);
            int jolt = t < 15 ? (t % 2 == 0 ? 6 : -6) : 0;
            g.setFont(util.GameFont.of(Font.BOLD, size));
            text(g, "MEGA", 510 - g.getFontMetrics().stringWidth("MEGA") / 2 + jolt, 205);
            text(g, "CLEAVE", 510 - g.getFontMetrics().stringWidth("CLEAVE") / 2 + jolt, 285);
        }

        int bar = Math.min(55, (t + 1) * 18);
        g.setColor(Color.BLACK);
        g.fillRect(-20, -20, 740, bar + 20);
        g.fillRect(-20, 450 - bar, 740, bar + 20);
        if (t == 8 || t >= 18) {
            g.setColor(new Color(255, 200, 200, 150));
            g.fillRect(-20, -20, 740, 490);
        }
    }

    public static int shake(int age) {
        int power = 0;
        if (age >= 24 && age < 30) power = 3;
        int k = (age - 30) % 12 - 3; // ticks since the punch landed
        if (age >= 33 && age < 66 && k >= 3) { // hold still first, then shake hard
            power = Math.max(0, 14 + (age - 30) / 12 * 3 - (k - 3) * 3);
        }
        if (age >= HIT && age < HIT + 16) power = HIT + 20 - age;
        return age % 2 == 0 ? power : -power;
    }

    // a color-inverted copy of a picture, see-through parts stay see-through
    private static Image invert(Image img) {
        BufferedImage out = new BufferedImage(img.getWidth(null), img.getHeight(null),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = out.createGraphics();
        p.drawImage(img, 0, 0, null);
        p.dispose();
        for (int x = 0; x < out.getWidth(); x++) {
            for (int y = 0; y < out.getHeight(); y++) {
                out.setRGB(x, y, out.getRGB(x, y) ^ 0x00FFFFFF);
            }
        }
        return out;
    }

    private static void stand(Graphics g, Image img, int x, int floor, int h, float alpha) {
        int w = img.getWidth(null) * h / img.getHeight(null);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, alpha)));
        g2.drawImage(img, x - w / 2, floor - h, w, h, null);
        g2.dispose();
    }

    // one sheet frame centered on (x, y)
    private static void frame(Graphics g, int i, int x, int y, double scale, boolean flip, float alpha) {
        int[] f = F[i];
        int w = (int) ((f[2] - f[0]) * scale), h = (int) ((f[3] - f[1]) * scale);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, alpha)));
        g2.drawImage(SHEET, x - w / 2, y - h / 2, x + w / 2, y + h / 2,
                flip ? f[2] : f[0], f[1], flip ? f[0] : f[2], f[3], null);
        g2.dispose();
    }

    private static void aura(Graphics g, int x, int floor, int age) {
        for (int i = 0; i < 40; i++) {
            int rise = (age * (6 + i % 3) + i * 31) % 120;
            int px = x - 45 + (i * 29) % 90;
            int size = Math.max(2, 9 - rise / 16);
            g.setColor(i % 4 == 0 ? Color.BLACK : i % 2 == 0 ? RED : BLOOD);
            g.fillRect(px, floor - rise, size, size * 2);
        }
    }

    private static void cracks(Graphics g, int x, int y, int reach) {
        for (int i = 0; i < 9; i++) {
            double a = i * Math.PI * 2 / 9;
            int mx = x + (int) (Math.cos(a) * reach / 2), my = y + (int) (Math.sin(a) * reach / 9) + i % 2 * 7;
            line(g, x, y, mx, my, 4, RED);
            line(g, mx, my, x + (int) (Math.cos(a) * reach), y + (int) (Math.sin(a) * reach / 4), 2, RED);
        }
    }

    // jagged, uneven black lightning with a crimson edge and side branches
    private static void bolts(Graphics g, int x, int y, int reach, int seed) {
        if (reach <= 0) return;
        java.util.Random r = new java.util.Random(seed * 7919L);
        for (int i = 0; i < 7; i++) {
            double a = i * Math.PI * 2 / 7 + r.nextDouble() * 0.9;
            double len = reach * (0.6 + r.nextDouble() * 0.8);
            bolt(g, r, x, y, a, len, 13, true);
        }
    }

    // thick at the start, sharp at the tip
    private static void bolt(Graphics g, java.util.Random r, int x, int y, double a,
                             double len, int width, boolean branch) {
        int steps = 5;
        int[] px = new int[steps + 1], py = new int[steps + 1];
        px[0] = x;
        py[0] = y;
        for (int k = 1; k <= steps; k++) {
            double far = len * k / steps;
            double side = (k % 2 == 0 ? 1 : -1) * len * (0.03 + r.nextDouble() * 0.1);
            px[k] = x + (int) (Math.cos(a) * far - Math.sin(a) * side);
            py[k] = y + (int) (Math.sin(a) * far + Math.cos(a) * side);
        }
        Graphics2D g2 = (Graphics2D) g.create();
        for (int pass = 0; pass < 3; pass++) { // red glow, crimson edge, black middle
            g2.setColor(pass == 0 ? new Color(255, 20, 40, 70) : pass == 1 ? RED : Color.BLACK);
            for (int k = 0; k < steps; k++) {
                int w = Math.max(1, width * (steps - k) / steps);
                int size = pass == 0 ? w + 10 : pass == 1 ? w + 4 : w;
                g2.setStroke(new BasicStroke(size, BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER));
                g2.drawLine(px[k], py[k], px[k + 1], py[k + 1]);
            }
        }
        g2.dispose();
        for (int i = 0; i < 4; i++) { // tiny sparks crackling off the tip
            g.setColor(i % 2 == 0 ? Color.WHITE : RED);
            g.fillRect(px[steps] + r.nextInt(17) - 8, py[steps] + r.nextInt(17) - 8, 3, 3);
        }
        if (branch) {
            for (int k = 1; k <= 3; k += 2) {
                bolt(g, r, px[k], py[k], a + (r.nextBoolean() ? 0.9 : -0.9), len * 0.4, width / 2, false);
            }
        }
    }

    // sharp white star where the fist connects
    private static void starburst(Graphics g, int x, int y, int r) {
        int[] px = new int[16], py = new int[16];
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8;
            int far = i % 2 != 0 ? r / 10 : i % 4 == 0 ? r : r / 2;
            px[i] = x + (int) (Math.cos(a) * far);
            py[i] = y + (int) (Math.sin(a) * far);
        }
        g.setColor(Color.WHITE);
        g.fillPolygon(px, py, 16);
        g.setColor(RED);
        g.drawPolygon(px, py, 16);
    }

    // bolts bursting from a torn, spiky black core
    private static void blackFlash(Graphics g, int x, int y, int reach, int seed) {
        if (reach <= 0) return;
        bolts(g, x, y, reach, seed);
        java.util.Random r = new java.util.Random(seed * 31L);
        int[] px = new int[18], py = new int[18];
        for (int i = 0; i < 18; i++) {
            double a = i * Math.PI / 9;
            double far = reach * (i % 2 == 0 ? 0.2 + r.nextDouble() * 0.25 : 0.08);
            px[i] = x + (int) (Math.cos(a) * far);
            py[i] = y + (int) (Math.sin(a) * far);
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setStroke(new BasicStroke(6));
        g2.setColor(RED);
        g2.drawPolygon(px, py, 18);
        g2.setColor(Color.BLACK);
        g2.fillPolygon(px, py, 18);
        g2.dispose();
    }

    // a pointed slash line
    private static void cut(Graphics g, int x, int y, int half, double angle, int width, Color color) {
        if (width <= 0) return;
        double cos = Math.cos(angle), sin = Math.sin(angle);
        int[] px = {(int) (x - cos * half), (int) (x - sin * width / 2), (int) (x + cos * half), (int) (x + sin * width / 2)};
        int[] py = {(int) (y - sin * half), (int) (y + cos * width / 2), (int) (y + sin * half), (int) (y - cos * width / 2)};
        g.setColor(color);
        g.fillPolygon(px, py, 4);
    }

    private static void line(Graphics g, int x1, int y1, int x2, int y2, int width, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setStroke(new BasicStroke(width));
        g2.setColor(color);
        g2.drawLine(x1, y1, x2, y2);
        g2.dispose();
    }

    private static void text(Graphics g, String s, int x, int y) {
        g.setColor(Color.BLACK);
        g.drawString(s, x + 6, y + 6);
        g.setColor(RED);
        g.drawString(s, x + 3, y + 3);
        g.setColor(Color.WHITE);
        g.drawString(s, x, y);
    }

    // a black copy of a unit, standing where it stands
    private static void shadow(Graphics g, Image img, Unit u) {
        if (img == null) return;
        int h = u.getSpriteHeight();
        int w = img.getWidth(null) * h / img.getHeight(null);
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = out.createGraphics();
        p.drawImage(img, 0, 0, w, h, null);
        p.setComposite(AlphaComposite.SrcAtop);
        p.setColor(Color.BLACK);
        p.fillRect(0, 0, w, h);
        p.dispose();
        g.drawImage(out, u.getX() + 30 - w / 2, u.getY() + 60 - h, null);
    }
}