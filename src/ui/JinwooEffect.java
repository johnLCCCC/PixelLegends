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

// Jinwoo: Ruler's Authority drags the enemies in, ARISE, shadows charge, the knight duels and cleaves
public class JinwooEffect {
    public static final int TICKS = 104;
    private static final int HIT = 88; // the finisher lands (damage is 16 ticks before the end)

    private static final Image HERO = SpriteLoader.load("assets/heroes/Jinwoo.png");
    private static final Image SHEET = SpriteLoader.load("assets/effects/jinwooAttack.png");
    private static final Image SHADOW = toShadow(SHEET);
    // 3 frames side by side: wind-up, slash, follow-through
    private static final int CELL_W = 347, CELL_H = 220;

    private static final Color PURPLE = new Color(150, 60, 255);
    private static final Color LIGHT = new Color(215, 170, 255);
    private static final Color DARK = new Color(45, 5, 100);

    public static void draw(Graphics g, Unit caster, List<? extends Unit> enemies, int age) {
        if (SHEET == null || enemies.isEmpty()) return;
        int ex = 0, ey = 0, floor = 0; // middle of the enemies
        for (Unit e : enemies) {
            ex += e.getX() + 30;
            ey += e.getY() + 60 - e.getSpriteHeight() / 2;
            floor += e.getY() + 60;
        }
        ex /= enemies.size();
        ey /= enemies.size();
        floor /= enemies.size();
        int homeX = caster.getX() + 150, homeY = caster.getY() + 100;

        if (age >= 16 && age < 34) {
            drawScene(g, age - 16);
            return;
        }

        int dim = age < HIT ? Math.min(215, age * 24) : Math.max(0, 215 - (age - HIT) * 14);
        g.setColor(new Color(6, 0, 18, dim));
        g.fillRect(-20, 0, 740, 450);

        // shadow flood under the caster
        if (age < 98) {
            int flood = Math.min(520, age * 36);
            g.setColor(new Color(40, 0, 90, 140));
            g.fillOval(homeX - flood / 2, homeY - flood / 12, flood, flood / 6);
            for (int i = 0; i < 3; i++) {
                int w = (age * 12 + i * 110) % 330;
                g.setColor(new Color(150, 60, 255, Math.max(0, 200 - w * 200 / 330)));
                g.drawOval(homeX - w, homeY - w / 5, w * 2, w * 2 / 5);
            }
        }

        if (age < 16) { // the knight rises with lightning
            drawRising(g, 0, homeX, homeY, age - 4, false);
            if (age >= 4) {
                for (int i = 0; i < 3; i++) bolt(g, homeX - 80 + i * 80, 0, homeY, age + i);
            }
            drawFlames(g, homeX, homeY, age);
            return;
        }

        // Ruler's Authority: enemies are outlined and dragged together
        double pull = Math.max(0, Math.min(1, Math.min((age - 38) / 8.0, (TICKS - 2 - age) / 8.0))) * 0.55;
        if (age < TICKS) {
            if (age < 48) { // Jinwoo raises his power
                int hx = caster.getX() + 30, hy = caster.getY() + 60;
                glow(g, hx, hy - 45, 50 + (age % 3) * 5);
                stand(g, HERO, hx, hy, caster.getSpriteHeight() * 4 / 3);
            }
            for (Unit e : enemies) {
                Image img = SpriteLoader.load(e.getSpriteFolder() + e.getName() + ".png");
                int cx = e.getX() + 30, feet = e.getY() + 60, h = e.getSpriteHeight();
                int x = (int) (cx + (ex - cx) * pull);
                int y = (int) (feet + (floor - feet) * pull)
                        - (age >= 36 && age < 48 ? (int) (Math.sin((age - 36) * Math.PI / 12) * 30) : 0);
                if (age < HIT) glow(g, x, y - h / 2, h / 2 + (age % 2) * 4);
                stand(g, img, x, y, h);
                if (age < 50) line(g, caster.getX() + 45, caster.getY() + 15, x, y - h / 2, 2, LIGHT);
            }
        }

        if (age < 58) { // knight waits while the shadow soldiers charge
            pose(g, SHEET, 0, homeX, homeY, 1f);
            drawFlames(g, homeX, homeY, age);
            for (int i = 0; i < 4; i++) {
                int t = age - 46 - i * 2;
                if (t < 0 || t >= 8) continue;
                double at = Math.min(1, t / 5.0);
                int sx = homeX - 30, sy = homeY - 70 + i * 40;
                int gx = ex - 70 + i % 2 * 30, gy = floor - 40 + i * 25;
                for (int k = 2; k >= 0; k--) {
                    double back = Math.max(0, at - k * 0.18);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.translate(sx + (gx - sx) * back, sy + (gy - sy) * back);
                    g2.scale(0.6, 0.6);
                    pose(g2, SHADOW, t < 4 ? 0 : 1, 0, 0, 1f - k * 0.3f);
                    g2.dispose();
                }
                if (t >= 5) slash(g, ex, ey - 30 + i * 20, 70, i % 2 == 0 ? 0.6 : -0.6, 24 - (t - 5) * 6);
            }
        } else if (age < 76) { // the knight dashes in: three slashes
            int n = (age - 58) / 6, t = (age - 58) % 6;
            int[] stopX = {ex - 130, ex - 90, ex - 110};
            int x = stopX[n], y = floor + 15;
            int fromX = n == 0 ? homeX : stopX[n - 1];
            if (t < 2) { // wind-up while dashing
                for (int k = 3; k >= 0; k--) {
                    double at = Math.max(0, (t + 1) / 2.0 - k * 0.2);
                    pose(g, k == 0 ? SHEET : SHADOW, 0, fromX + (int) ((x - fromX) * at), y, 1f - k * 0.2f);
                }
            } else {
                int frame = t < 4 ? 1 : 2;
                double a = n == 0 ? -0.35 : n == 1 ? 0.6 : -1.1;
                if (t < 4) { // impact frames: white, then inverted
                    impact(g, enemies, ex, ey, floor, pull, frame, x, y, t == 2);
                    slash(g, ex, ey, 380 + n * 100, a, 30 + n * 8);
                } else {
                    pose(g, SHEET, frame, x, y, 1f);
                    slash(g, ex, ey, 380 + n * 100, a, 46 - (t - 4) * 14);
                    sparks(g, ex, ey, 20 + (t - 2) * 28, 18);
                }
            }
        } else if (age < HIT) { // one arc: up, hang, then slam forward
            int t = age - 76; // 0 to 11
            int fromX = ex - 110, landX = ex - 131; // sword tip is 131 px in front of him
            if (t < 8) {
                double up = Math.sin(t / 7.0 * Math.PI / 2); // slows down at the top
                int x = (int) (fromX + (landX - 70 - fromX) * up);
                int y = (int) (floor + 15 - 120 * up);
                pose(g, SHEET, 0, x, y, 1f);
                glow(g, x + 60, y - 190, 20 + t * 7);
                sparks(g, x + 60, y - 190, 100 - t * 9, 14);
            } else {
                double down = (t - 7) / 4.0; // 0.25 to 1
                int x = (int) (landX - 70 + 70 * down);
                int y = (int) (floor + 15 - 120 * (1 - down * down));
                for (int k = 2; k >= 1; k--) {
                    pose(g, SHADOW, 1, x - k * 18, y - k * 28, 0.6f - k * 0.2f);
                }
                pose(g, SHEET, t < 10 ? 1 : 2, x, y, 1f);
                swing(g, x, y - 100, 140, (int) (100 * down));
            }
        } else {
            int t = age - HIT;
            if (t < 5) {
                drawFreeze(g, enemies, ex, ey, floor, pull, t);
                return;
            }
            drawCleave(g, ex, floor, floor, t);
            float alpha = t < 8 ? 1f : Math.max(0f, 1f - (t - 8) / 6f); // he fades away
            pose(g, SHEET, 2, ex - 131, floor + 15, alpha);
        }
    }

    // purple screen, black shapes and a grid of slashes, t goes 0 to 4
    private static void drawFreeze(Graphics g, List<? extends Unit> enemies, int ex, int ey,
                                   int floor, double pull, int t) {
        g.setColor(t < 1 ? Color.WHITE : t < 2 ? Color.BLACK : PURPLE);
        g.fillRect(-20, 0, 740, 450);

        // black shapes of the knight and the enemies
        BufferedImage layer = new BufferedImage(740, 450, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = layer.createGraphics();
        pose(p, SHEET, 2, ex - 131, floor + 15, 1f);
        for (Unit e : enemies) {
            Image img = SpriteLoader.load(e.getSpriteFolder() + e.getName() + ".png");
            int cx = e.getX() + 30, feet = e.getY() + 60;
            stand(p, img, (int) (cx + (ex - cx) * pull), (int) (feet + (floor - feet) * pull),
                    e.getSpriteHeight());
        }
        p.setComposite(AlphaComposite.SrcAtop);
        p.setColor(t == 1 ? Color.WHITE : Color.BLACK);
        p.fillRect(0, 0, 740, 450);
        p.dispose();
        g.drawImage(layer, 0, 0, null);
        if (t < 2) burstLines(g, ex, ey, t == 1 ? Color.WHITE : Color.BLACK);

        for (int i = 0; i < t * 3; i++) {
            Color c = i % 4 == 3 ? Color.WHITE : Color.BLACK;
            double a = i % 2 == 0 ? -0.55 - i * 0.04 : 0.55 + i * 0.04;
            int x = ex + (i * 67) % 200 - 100, y = ey + (i * 43) % 160 - 80;
            line(g, x - (int) (Math.cos(a) * 600), y - (int) (Math.sin(a) * 600),
                    x + (int) (Math.cos(a) * 600), y + (int) (Math.sin(a) * 600),
                    i % 3 == 0 ? 12 : 5, c);
        }
    }

    // one hard impact frame: black shapes on white, or white shapes on black
    private static void impact(Graphics g, List<? extends Unit> enemies, int ex, int ey, int floor,
                               double pull, int frame, int x, int y, boolean white) {
        Color ink = white ? Color.BLACK : Color.WHITE;
        g.setColor(white ? Color.WHITE : Color.BLACK);
        g.fillRect(-20, 0, 740, 450);
        burstLines(g, ex, ey, ink);

        BufferedImage layer = new BufferedImage(740, 450, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = layer.createGraphics();
        pose(p, SHEET, frame, x, y, 1f);
        for (Unit e : enemies) {
            Image img = SpriteLoader.load(e.getSpriteFolder() + e.getName() + ".png");
            int cx = e.getX() + 30, feet = e.getY() + 60;
            stand(p, img, (int) (cx + (ex - cx) * pull), (int) (feet + (floor - feet) * pull),
                    e.getSpriteHeight());
        }
        p.setComposite(AlphaComposite.SrcAtop);
        p.setColor(ink);
        p.fillRect(0, 0, 740, 450);
        p.dispose();
        g.drawImage(layer, 0, 0, null);
    }

    // spikes pointing in at the point of contact
    private static void burstLines(Graphics g, int x, int y, Color color) {
        g.setColor(color);
        for (int i = 0; i < 28; i++) {
            double a = i * Math.PI / 14;
            double near = 150 + i % 3 * 35, wide = 0.025 + i % 4 * 0.008;
            int[] px = {x + (int) (Math.cos(a) * near), x + (int) (Math.cos(a - wide) * 800),
                    x + (int) (Math.cos(a + wide) * 800)};
            int[] py = {y + (int) (Math.sin(a) * near), y + (int) (Math.sin(a - wide) * 800),
                    y + (int) (Math.sin(a + wide) * 800)};
            g.fillPolygon(px, py, 3);
        }
    }

    // the curved trail of the downward swing
    private static void swing(Graphics g, int x, int y, int r, int sweep) {
        Graphics2D g2 = (Graphics2D) g.create();
        Color[] colors = {DARK, PURPLE, Color.WHITE};
        for (int i = 0; i < 3; i++) {
            g2.setStroke(new BasicStroke(30 - i * 11, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(colors[i]);
            g2.drawArc(x - r, y - r, r * 2, r * 2, 70, -sweep);
        }
        g2.dispose();
    }

    // t goes 0 to 15
    private static void drawCleave(Graphics g, int tx, int ty, int floor, int t) {
        // pillar of shadow fire
        int wide = Math.max(0, 130 - t * 12);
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

        // the world is split, like a torn screen
        int width = Math.max(0, 76 - (t - 5) * 8);
        slash(g, tx, ty, 900, 0.5, width);
        slash(g, tx, ty, 900, -0.5, width);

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
            stand(g, HERO, 350, 440 + t * 3, 370 + t * 9);
        } else {
            int k = t - 7;
            glow(g, 250, 180, 150);
            g.drawImage(SHEET, 30 - k * 4, 45 - k * 3, 430 + k * 4, 405 + k * 3, 90, 25, 250, 169, null);
            int ex = 285 + k * 2, ey = 178;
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
        int power = age >= HIT ? Math.max(0, HIT + 18 - age)
                : age >= 76 ? 3
                : age >= 58 && (age - 58) % 6 >= 2 ? 14 - (age - 58) % 6 * 2
                : age >= 46 && age < 58 ? 4 : age >= 4 && age < 16 ? 2 : 0;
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

    // draws a picture standing on (x, floor)
    private static void stand(Graphics g, Image img, int x, int floor, int h) {
        if (img == null) return;
        int w = img.getWidth(null) * h / img.getHeight(null);
        g.drawImage(img, x - w / 2, floor - h, w, h, null);
    }

    // one knight frame, his feet on (x, floor)
    private static void pose(Graphics g, Image sheet, int frame, int x, int floor, float alpha) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, alpha)));
        g2.drawImage(sheet, x - CELL_W / 2, floor - CELL_H, x + CELL_W / 2, floor,
                frame * CELL_W, 0, (frame + 1) * CELL_W, CELL_H, null);
        g2.dispose();
    }

    // comes up out of the ground over 10 ticks
    private static void drawRising(Graphics g, int frame, int x, int y, int t, boolean shadow) {
        if (t <= 0) return;
        int hidden = CELL_H * Math.max(0, 10 - t) / 10;
        Graphics clip = g.create();
        clip.clipRect(-20, 0, 740, y);
        pose(clip, shadow ? SHADOW : SHEET, frame, x, y + hidden, 1f);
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