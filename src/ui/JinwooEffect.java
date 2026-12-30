package ui;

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

// Jinwoo: shadows flood the field, ARISE, the knight slashes, then the monarch's cleave
public class JinwooEffect {
    private static final int HIT = 64; // the cleave lands here, the whole effect is 80 ticks

    private static final Image HERO = SpriteLoader.load("assets/heroes/Jinwoo.png");
    private static final Image KNIGHT = SpriteLoader.load("assets/effects/jinwoo.png");
    private static final Image SHADOW = toShadow(KNIGHT);

    private static final Color PURPLE = new Color(150, 60, 255);
    private static final Color LIGHT = new Color(215, 170, 255);
    private static final Color DARK = new Color(45, 5, 100);

    public static void draw(Graphics g, Unit caster, List<? extends Unit> enemies, int age) {
        if (KNIGHT == null || enemies.isEmpty()) return;
        Unit target = enemies.get(0);
        int tx = target.getX() + 30;
        int ty = target.getY() + 60 - target.getSpriteHeight() / 2;
        int homeX = caster.getX() + 60, homeY = caster.getY() + 100; // the knight stays here

        if (age >= 16 && age < 34) {
            drawScene(g, age - 16);
            return;
        }

        int dim = age < 64 ? Math.min(190, age * 24) : Math.max(0, 190 - (age - 64) * 12);
        g.setColor(new Color(6, 0, 18, dim));
        g.fillRect(-20, 0, 740, 450);

        // shadow flood on the floor, with ripples
        int flood = Math.min(1, age / 16) == 1 ? 700 : age * 44;
        for (int i = 0; i < 3 && age < 74; i++) {
            int w = (age * 14 + i * 160) % 480;
            g.setColor(new Color(150, 60, 255, Math.max(0, 200 - w * 200 / 480)));
            g.drawOval(homeX - w, homeY - w / 5, w * 2, w * 2 / 5);
        }
        if (age < 74) {
            g.setColor(new Color(20, 0, 45, 170));
            g.fillOval(homeX - flood / 2, homeY - flood / 12, flood, flood / 6);
        }

        // giant shadow looming behind, with a burning eye
        if (age >= 34 && age < 70) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
            drawRising(g2, SHADOW, homeX + 10, homeY + 20, 4.6, age - 33);
            g2.dispose();
            glow(g, homeX + 35, homeY - 302, 14 + (age % 2) * 4);
        }

        // shadow soldiers climbing out around the knight
        if (age >= 36 && age < 72) {
            int[][] spots = {{-85, -35}, {120, -45}, {-70, 40}, {140, 30}};
            for (int i = 0; i < spots.length; i++) {
                drawRising(g, SHADOW, homeX + spots[i][0], homeY + spots[i][1], 1.2, age - 36 - i * 3);
            }
        }

        drawFlames(g, homeX, homeY, age);
        if (age < 16) drawRising(g, KNIGHT, homeX, homeY, 2.4, age - 4);
        else drawFeet(g, KNIGHT, homeX, homeY, 2.4);

        if (age >= 4 && age < 16) { // lightning as he rises
            for (int i = 0; i < 3; i++) bolt(g, homeX - 80 + i * 80, 0, homeY, age + i);
        }

        if (age >= 34 && age < 64) { // eye flare
            int size = 26 + (age % 3) * 6;
            line(g, homeX + 13 - size, homeY - 168, homeX + 13 + size, homeY - 168, 3, LIGHT);
            line(g, homeX + 13, homeY - 168 - size / 3, homeX + 13, homeY - 168 + size / 3, 3, LIGHT);
        }

        // three sword waves with trails, each leaves a slash mark that stays
        for (int i = 0; i < 3; i++) {
            int t = age - 38 - i * 6;
            int sx = homeX + 80, sy = homeY - 70;
            if (t >= 0 && t < 5) {
                double angle = Math.atan2(ty - sy, tx - sx);
                drawWave(g, sx + (tx - sx) * t / 5, sy + (ty - sy) * t / 5, angle, 44 + i * 14);
            } else if (t >= 5 && age < 64) {
                double a = i == 0 ? -0.7 : i == 1 ? 0.7 : 0.05;
                int k = t - 5;
                slash(g, tx, ty, 80 + i * 20, a, Math.max(3, 26 - k * 5));
                if (k < 6) sparks(g, tx, ty, 20 + k * 16, 16);
            }
        }

        if (age >= 56 && age < 64) { // a giant blade of shadow comes down
            int tip = (age - 55) * (ty + 40) / 8;
            int[] px = {tx - 34, tx + 34, tx + 34, tx, tx - 34};
            int[] py = {tip - 420, tip - 420, tip - 60, tip, tip - 60};
            glow(g, tx, tip, 50);
            g.setColor(DARK);
            g.fillPolygon(px, py, 5);
            line(g, tx - 34, tip - 60, tx, tip, 5, PURPLE);
            line(g, tx + 34, tip - 60, tx, tip, 5, PURPLE);
            line(g, tx, tip - 420, tx, tip - 20, 8, LIGHT);
        }

        if (age >= HIT) drawCleave(g, tx, ty, target.getY() + 60, age - HIT);
    }

    // t goes 0 to 15
    private static void drawCleave(Graphics g, int tx, int ty, int floor, int t) {
        // pillar of shadow fire
        int wide = Math.max(0, 130 - t * 9);
        g.setColor(new Color(90, 20, 200, 150));
        g.fillRect(tx - wide / 2, 0, wide, floor);
        g.setColor(new Color(215, 170, 255, 200));
        g.fillRect(tx - wide / 5, 0, wide * 2 / 5, floor);

        // pixel fireball: drawn tiny, then stretched
        BufferedImage small = new BufferedImage(140, 90, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = small.createGraphics();
        p.scale(0.2, 0.2);
        if (t < 10) {
            int r = 80 + t * 18;
            burst(p, tx, ty, r + 35, DARK, t);
            burst(p, tx, ty, r, PURPLE, t + 1);
            burst(p, tx, ty, r * 2 / 3, LIGHT, t);
            burst(p, tx, ty, r / 3, Color.WHITE, t + 1);
        }
        p.dispose();
        g.drawImage(small, 0, 0, 700, 450, null);

        // cracks in the floor
        for (int i = 0; i < 10; i++) {
            double a = i * Math.PI / 5;
            int mx = tx + (int) (Math.cos(a) * 80), my = floor + (int) (Math.sin(a) * 18) + i % 2 * 8;
            line(g, tx, floor, mx, my, 4, PURPLE);
            line(g, mx, my, tx + (int) (Math.cos(a) * 150), floor + (int) (Math.sin(a) * 36), 2, LIGHT);
        }

        // huge cross slash over the whole screen
        if (t < 10) {
            slash(g, tx, ty, 700, 0.62, 44 - t * 4);
            slash(g, tx, ty, 700, -0.62, 44 - t * 4);
        }

        // shockwave rings and flying rocks
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setStroke(new BasicStroke(5));
        for (int i = 0; i < 3; i++) {
            int r = t * 34 - i * 55;
            if (r <= 0 || r > 420) continue;
            g2.setColor(new Color(215, 170, 255, 220 - r / 2));
            g2.drawOval(tx - r, floor - r / 4, r * 2, r / 2);
        }
        g2.dispose();
        for (int i = 0; i < 40; i++) {
            double a = i * Math.PI / 20;
            int far = 30 + t * (11 + i % 4 * 5);
            int size = Math.max(0, 18 - t - i % 3 * 3);
            g.setColor(i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? PURPLE : DARK);
            g.fillRect(tx + (int) (Math.cos(a) * far),
                    ty + (int) (Math.sin(a) * far * 0.8) + t * t / 2, size, size);
        }

        if (t < 5) { // white, then purple flash
            g.setColor(t < 2 ? new Color(255, 255, 255, 200 - t * 60)
                    : new Color(150, 60, 255, 130 - t * 25));
            g.fillRect(-20, 0, 740, 450);
        }
    }

    // cutscene: Jinwoo first, then the knight and ARISE, t goes 0 to 17
    private static void drawScene(Graphics g, int t) {
        g.setColor(new Color(8, 0, 18));
        g.fillRect(-20, 0, 740, 450);
        for (int i = 0; i < 34; i++) { // speed lines
            int lx = 700 - (t * 70 + i * 131) % 900;
            g.setColor(new Color(150, 60, 255, 50 + i % 4 * 45));
            g.fillRect(lx, 60 + (i * 47) % 330, 90 + i % 5 * 30, 2 + i % 3);
        }

        if (t < 7) {
            glow(g, 350, 230, 180 + t * 10);
            if (HERO != null) drawFeet(g, HERO, 350, 440 + t * 3, 6.2 + t * 0.15);
        } else {
            int k = t - 7;
            glow(g, 250, 180, 150);
            g.drawImage(KNIGHT, 20 - k * 4, 50 - k * 3, 452 + k * 4, 386 + k * 3, 0, 0, 72, 56, null);
            int ex = 302 + k, ey = 140;
            slash(g, ex, ey, Math.min(230, 60 + k * 40), 0, 10);
            slash(g, ex, ey, Math.min(60, 20 + k * 8), Math.PI / 2, 6);

            if (k >= 2) { // the word slams in, then shakes
                int size = Math.max(84, 180 - (k - 2) * 40);
                int jolt = k >= 4 && k < 9 ? (k % 2 == 0 ? 7 : -7) : 0;
                g.setFont(util.GameFont.of(Font.BOLD, size));
                int x = 520 - g.getFontMetrics().stringWidth("ARISE") / 2 + jolt;
                g.setColor(PURPLE);
                g.drawString("ARISE", x + 6, 336);
                g.setColor(Color.WHITE);
                g.drawString("ARISE", x, 330);
            }
        }

        for (int i = 0; i < 40; i++) { // embers rising
            int rise = (t * (12 + i % 3 * 5) + i * 53) % 420;
            g.setColor(i % 3 == 0 ? LIGHT : PURPLE);
            g.fillRect((i * 97) % 700, 440 - rise, 4 + i % 3, 4 + i % 3);
        }

        int bar = Math.min(55, (t + 1) * 18);
        g.setColor(Color.BLACK);
        g.fillRect(-20, 0, 740, bar);
        g.fillRect(-20, 450 - bar, 740, bar);

        if (t == 7 || t == 9 || t >= 16) {
            g.setColor(new Color(220, 190, 255, 150));
            g.fillRect(-20, 0, 740, 450);
        }
    }

    public static int shake(int age) {
        int power = age >= HIT ? Math.max(0, HIT + 16 - age)
                : age >= 56 ? 3
                : (age >= 43 && age < 46) || (age >= 49 && age < 52) || (age >= 55 && age < 56) ? 6
                : age >= 4 && age < 16 ? 2 : 0;
        return age % 2 == 0 ? power : -power;
    }

    private static void drawFlames(Graphics g, int x, int floor, int age) {
        for (int i = 0; i < 46; i++) {
            int rise = (age * (5 + i % 3) + i * 37) % 160;
            int px = x - 80 + (i * 29) % 160 + (int) (Math.sin((age + i) * 0.5) * 6);
            int size = Math.max(2, 10 - rise / 18);
            g.setColor(i % 5 == 0 ? LIGHT : i % 2 == 0 ? PURPLE : DARK);
            g.fillRect(px, floor - rise, size, size * 2);
        }
    }

    private static void drawWave(Graphics g, int x, int y, double angle, int size) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.rotate(angle);
        for (int back = 4; back >= 0; back--) { // back > 0 is the faded trail
            g2.setStroke(new BasicStroke(22 - back * 4));
            g2.setColor(new Color(150, 60, 255, 255 - back * 50));
            g2.drawArc(-size - back * 24, -size, size * 2, size * 2, -70, 140);
        }
        g2.setStroke(new BasicStroke(6));
        g2.setColor(Color.WHITE);
        g2.drawArc(-size + 4, -size, size * 2, size * 2, -60, 120);
        g2.dispose();
    }

    // a pointed slash: dark edge, purple body, white middle
    private static void slash(Graphics g, int x, int y, int half, double angle, int width) {
        if (width <= 0) return;
        double cos = Math.cos(angle), sin = Math.sin(angle);
        Color[] colors = {DARK, PURPLE, Color.WHITE};
        for (int i = 0; i < 3; i++) {
            double w = width * (3 - i) / 3.0;
            int[] px = {(int) (x - cos * half), (int) (x - sin * w), (int) (x + cos * half), (int) (x + sin * w)};
            int[] py = {(int) (y - sin * half), (int) (y + cos * w), (int) (y + sin * half), (int) (y - cos * w)};
            g.setColor(colors[i]);
            g.fillPolygon(px, py, 4);
        }
    }

    private static void sparks(Graphics g, int x, int y, int far, int count) {
        for (int i = 0; i < count; i++) {
            double a = i * Math.PI * 2 / count + 0.3;
            int d = far + i % 3 * 10;
            g.setColor(i % 2 == 0 ? Color.WHITE : PURPLE);
            g.fillRect(x + (int) (Math.cos(a) * d), y + (int) (Math.sin(a) * d), 6, 6);
        }
    }

    private static void burst(Graphics g, int x, int y, int r, Color color, int turn) {
        int[] px = new int[24], py = new int[24];
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12 + turn * 0.13;
            int far = i % 2 == 0 ? r : r * 3 / 5;
            px[i] = x + (int) (Math.cos(a) * far);
            py[i] = y + (int) (Math.sin(a) * far * 0.8);
        }
        g.setColor(color);
        g.fillPolygon(px, py, 24);
    }

    private static void bolt(Graphics g, int x, int top, int bottom, int seed) {
        int px = x, py = top;
        for (int i = 1; i <= 6; i++) {
            int nx = x + ((seed * 31 + i * i * 17 + x) % 45) - 22, ny = top + (bottom - top) * i / 6;
            line(g, px, py, nx, ny, 6, PURPLE);
            line(g, px, py, nx, ny, 2, Color.WHITE);
            px = nx;
            py = ny;
        }
    }

    private static void line(Graphics g, int x1, int y1, int x2, int y2, int width, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setStroke(new BasicStroke(width));
        g2.setColor(color);
        g2.drawLine(x1, y1, x2, y2);
        g2.dispose();
    }

    private static void glow(Graphics g, int x, int y, int r) {
        for (int i = 3; i >= 1; i--) {
            int k = r * (i + 1) / 4;
            g.setColor(new Color(150, 60, 255, 50));
            g.fillOval(x - k, y - k, k * 2, k * 2);
        }
    }

    // draws a picture standing on (x, y)
    private static void drawFeet(Graphics g, Image img, int x, int y, double scale) {
        int w = (int) (img.getWidth(null) * scale), h = (int) (img.getHeight(null) * scale);
        g.drawImage(img, x - w / 2, y - h, w, h, null);
    }

    // comes up out of the ground over 10 ticks
    private static void drawRising(Graphics g, Image img, int x, int y, double scale, int t) {
        if (t <= 0) return;
        int hidden = (int) (img.getHeight(null) * scale) * Math.max(0, 10 - t) / 10;
        Graphics clip = g.create();
        clip.clipRect(-20, 0, 740, y);
        drawFeet(clip, img, x, y + hidden, scale);
        clip.dispose();
    }

    // a dark purple copy of the knight, made once
    private static Image toShadow(Image img) {
        if (img == null) return null;
        BufferedImage copy = new BufferedImage(img.getWidth(null), img.getHeight(null),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = copy.createGraphics();
        g.drawImage(img, 0, 0, null);
        g.dispose();
        for (int x = 0; x < copy.getWidth(); x++) {
            for (int y = 0; y < copy.getHeight(); y++) {
                int argb = copy.getRGB(x, y);
                int light = Math.max((argb >> 16) & 255, argb & 255);
                copy.setRGB(x, y, (argb & 0xFF000000)
                        | (light * 2 / 5 << 16) | (light / 6 << 8) | light);
            }
        }
        return copy;
    }
}