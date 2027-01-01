package ui.RaidEffects;

import entity.Awakening;
import entity.Unit;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.Random;
import util.SpriteLoader;

// Anti Spiral's death: red cracks, white flash, then a spiral pixel burst
public class AntiSpiralDeathEffect {
    public static final int TICKS = 46;
    private static final int BREAK = 20; // tick when he shatters

    private static final Image SMALL = SpriteLoader.load("assets/enemies/AntiSpiral.png");
    private static final Image BIG = SpriteLoader.load("assets/enemies/AntiSpiralPhase2.png");

    private static final Color RED = new Color(230, 30, 60);
    private static final Color PURPLE = new Color(140, 60, 230);
    

    // age goes 0 to TICKS - 1
    public static void draw(Graphics g, Unit boss, int age) {
        boolean big = ((Awakening) boss).isAwakened();
        Image img = big ? BIG : SMALL;
        if (img == null) return;

        int h = boss.getSpriteHeight();
        int w = img.getWidth(null) * h / img.getHeight(null);
        int x = (big ? boss.getX() : boss.getDrawX()) + 30;
        int floor = (big ? boss.getY() : boss.getDrawY()) + 60;
        int left = x - w / 2, top = floor - h;

        // where the cracks start: the G emblem, or his chest when small
        int cx = w * (big ? 46 : 55) / 100, cy = h * (big ? 30 : 42) / 100;

        int dim = Math.max(0, Math.min(170, Math.min(age * 10, (TICKS - 1 - age) * 14)));
        g.setColor(new Color(15, 0, 25, dim));
        g.fillRect(-20, 0, 740, 450);

        if (age < BREAK) {
            boolean white = age >= BREAK - 6 || (age > 14 && age % 7 == 0);
            int jolt = (age % 2 == 0 ? 1 : -1) * (1 + age / 8);
            g.drawImage(cracked(img, w, h, cx, cy, age, white), left + jolt, top, null);
            return;
        }

        int t = age - BREAK;
        shatter(g, cracked(img, w, h, cx, cy, BREAK, t < 3), left, top, cx, cy, t);
        spiral(g, left + cx, top + cy, t);
        if (t < 3) {
            g.setColor(new Color(255, 255, 255, 200 - t * 60));
            g.fillRect(-20, 0, 740, 450);
        }
    }

    // a copy of the sprite with cracks painted only on his body
    private static BufferedImage cracked(Image img, int w, int h, int cx, int cy,
            int age, boolean white) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(img, 0, 0, w, h, null);
        g.setComposite(AlphaComposite.SrcAtop);

        if (white) {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, w, h);
        } else {
            Random r = new Random(7); // same cracks every tick
            int length = Math.min(24, age);
            for (int arm = 0; arm < 9; arm++) {
                double a = arm * Math.PI * 2 / 9;
                double px = cx, py = cy;
                for (int k = 0; k < length; k++) {
                    double bend = a + (r.nextDouble() - 0.5) * 1.8;
                    px += Math.cos(bend) * 5;
                    py += Math.sin(bend) * 5;
                    block(g, (int) px, (int) py, 8, RED);
                    block(g, (int) px, (int) py, 4, Color.WHITE);
                }
            }
            block(g, cx, cy, 8 + age / 2, Color.WHITE); // glowing core
        }
        g.dispose();
        return out;
    }

    // the body breaks into squares that swirl away from the core
    private static void shatter(Graphics g, BufferedImage body, int left, int top,
            int cx, int cy, int t) {
        int tile = 10;
        for (int ty = 0; ty < body.getHeight(); ty += tile) {
            for (int tx = 0; tx < body.getWidth(); tx += tile) {
                int tw = Math.min(tile, body.getWidth() - tx);
                int th = Math.min(tile, body.getHeight() - ty);
                double dx = tx + tw / 2.0 - cx, dy = ty + th / 2.0 - cy;
                double a = Math.atan2(dy, dx) + t * 0.09;
                int n = (tx * 7 + ty * 13) / tile % 5; // some fly faster
                double d = Math.hypot(dx, dy) + t * (2 + n) + t * t * 0.25;
                int size = tile - Math.max(0, t - 8 - n * 2);
                if (size < 2) continue;
                int px = left + cx + (int) (Math.cos(a) * d);
                int py = top + cy + (int) (Math.sin(a) * d);
                g.drawImage(body, px, py, px + size, py + size,
                        tx, ty, tx + tw, ty + th, null);
            }
        }
    }

    // two-color spiral arms and a shrinking core
    private static void spiral(Graphics g, int x, int y, int t) {
        for (int arm = 0; arm < 4; arm++) {
            for (int k = 0; k < 22; k++) {
                double a = arm * Math.PI / 2 + k * 0.22 + t * 0.3;
                double d = k * t * 0.75;
                int size = 16 - t / 2 - k / 3;
                if (size >= 4) {
                    block(g, x + (int) (Math.cos(a) * d), y + (int) (Math.sin(a) * d), size,
                            k < 4 ? Color.WHITE : arm % 2 == 0 ? RED : PURPLE);
                }
            }
        }
        int core = 56 - t * 3;
        if (core >= 4) {
            block(g, x, y, core, PURPLE);
            block(g, x, y, core * 2 / 3, Color.WHITE);
        }
    }

    // rumble while cracking, hard slam when he shatters
    public static int shake(int age) {
        int power = age < BREAK ? age / 8 : Math.max(0, BREAK + 14 - age);
        return age % 2 == 0 ? power : -power;
    }

    // snapped to a 4 pixel grid so it stays blocky
    private static void block(Graphics g, int x, int y, int size, Color color) {
        int s = Math.max(4, size / 4 * 4);
        g.setColor(color);
        g.fillRect((x - s / 2) / 4 * 4, (y - s / 2) / 4 * 4, s, s);
    }
}