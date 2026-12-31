package ui.HeroSpecials;

import entity.Unit;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.util.List;
import util.SpriteLoader;

// Goku (Mythic): Kamehameha. Close-up, charge, giant beam, explosion
public class GokuEffect {
    public static final int HIT = 80;          // when the damage lands
    public static final int TICKS = HIT + 16;  // BattleManager hits 16 ticks before the end

    private static final Image HERO = SpriteLoader.load("assets/heroes/Goku.png");
    private static final Image SHEET = SpriteLoader.load("assets/effects/goku.png");

    // inside goku.png: left, top, right, bottom
    private static final int[][] FRAMES = {
        {3, 1, 23, 18}, {2, 20, 24, 37}, {1, 38, 27, 62}, // small orb, orb, big orb
        {1, 63, 42, 82}, {1, 83, 99, 103}                 // beam start, full beam
    };

    // where his palms are inside Goku.png (0 = left/top, 1 = right/bottom)
    private static final double HAND_X = 0.94, HAND_Y = 0.47;

    private static final Color BLUE = new Color(30, 110, 230);
    private static final Color CYAN = new Color(80, 200, 255);
    private static final Color PALE = new Color(190, 240, 255);
    private static final Color ROCK = new Color(115, 100, 90);

    public static void draw(Graphics g, Unit me, List<? extends Unit> enemies, int age) {
        if (HERO == null || SHEET == null || enemies.isEmpty()) return;
        if (age < 18) {
            drawScene(g, age);
            return;
        }

        int endX = 0, endY = 0;
        for (Unit e : enemies) {
            endX += e.getX() + 30;
            endY += e.getY() + 60 - e.getSpriteHeight() / 2;
        }
        endX /= enemies.size();
        endY /= enemies.size();

        int floor = me.getY() + 60;
        int h = me.getSpriteHeight();
        int w = HERO.getWidth(null) * h / HERO.getHeight(null);
        int left = me.getX() + 30 - w / 2;
        int x = left + (int) (w * HAND_X), y = floor - h + (int) (h * HAND_Y);

        g.setColor(new Color(5, 15, 60, age < HIT ? 120 : Math.max(0, 120 - (age - HIT) * 8)));
        g.fillRect(-20, -20, 740, 490);

        // draw him again so the dark doesn't hide him
        if (age < 56) {
            g.drawImage(HERO, left, floor - h, w, h, null);
            drawChargeUp(g, x, y, floor, age);
        } else if (age < HIT) {
            drawBeam(g, x, y, endX, endY, age);
            g.drawImage(HERO, left, floor - h, w, h, null); // in front of the aura
            orb(g, 1, x + 6, y, 18 + age % 4 * 2);          // energy at his palms
            words(g, "HAAAAA!", 350, 100, 64);
        } else {
            g.drawImage(HERO, left, floor - h, w, h, null);
            drawBlast(g, endX, endY, floor, age - HIT);
        }
    }

    // close-up, t goes 0 to 17
    private static void drawScene(Graphics g, int t) {
        g.setColor(new Color(5, 10, 35));
        g.fillRect(-20, -20, 740, 490);
        for (int i = 0; i < 30; i++) { // speed lines
            int lx = 700 - (t * 60 + i * 131) % 900;
            g.setColor(i % 3 == 0 ? PALE : BLUE);
            g.fillRect(lx, 55 + (i * 47) % 340, 70 + i % 5 * 35, 3);
        }

        int height = 340 + t * 3; // the camera slowly moves closer
        int width = HERO.getWidth(null) * height / HERO.getHeight(null);
        int left = 200 - width / 2, top = 440 - height + t * 2;
        g.drawImage(HERO, left, top, width, height, null);
        int size = 40 + t * 2;
        int ox = left + (int) (width * HAND_X) + size / 2, oy = top + (int) (height * HAND_Y);
        glow(g, ox, oy, size);
        orb(g, 1, ox, oy, size);

        if (t >= 4) words(g, t < 11 ? "KA..." : "KA... ME...", 530, 130, 44);

        int bar = Math.min(48, (t + 1) * 16);
        g.setColor(Color.BLACK);
        g.fillRect(-20, -20, 740, bar + 20);
        g.fillRect(-20, 450 - bar, 740, bar + 20);
        if (t >= 16) {
            g.setColor(new Color(200, 240, 255, 150));
            g.fillRect(-20, -20, 740, 490);
        }
    }

    // the orb swells, rocks float, lightning jumps
    private static void drawChargeUp(Graphics g, int x, int y, int floor, int age) {
        int t = age - 18; // 0 to 37

        for (int i = 0; i < 30; i++) { // rocks lift off the floor
            int rise = (t * (2 + i % 3) + i * 29) % 140;
            int size = 4 + i % 3 * 3;
            g.setColor(ROCK);
            g.fillRect((i * 97) % 700, floor + 30 - rise, size, size);
        }

        for (int i = 0; i < 16; i++) { // light pulled into his hands
            double a = i * Math.PI / 8 + t * 0.05;
            int far = 140 - (t * 8 + i * 23) % 110;
            g.setColor(i % 2 == 0 ? Color.WHITE : CYAN);
            g.fillRect(x + (int) (Math.cos(a) * far), y + (int) (Math.sin(a) * far), 5, 5);
        }

        int size = 10 + t * 3 / 4 + (age % 4 < 2 ? 4 : 0);
        int ox = x + size / 2; // just in front of his palms
        glow(g, ox, y, size);
        lightning(g, ox, y, 30 + t * 2, age);
        orb(g, t < 10 ? 0 : t < 22 ? 1 : 2, ox, y, size);

        if (t >= 8) words(g, t < 22 ? "HA..." : "HA... ME...", 350, 100, 48);
    }

    // the beam and everything around it, drawn pointing right then rotated
    private static void drawBeam(Graphics g, int x, int y, int endX, int endY, int age) {
        int t = age - 56; // 0 to 23
        int full = 900;                              // past the screen edge
        int length = full * Math.min(8, t + 1) / 8; // shoots out
        int half = 52 + (age % 4 < 2 ? 6 : 0);      // pulses

        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.rotate(Math.atan2(endY - y, endX - x));

        // soft aura, starting at his palms
        g2.setColor(new Color(50, 160, 255, 40));
        g2.fillRoundRect(0, -half - 32, length + 40, half * 2 + 64, half * 2, half * 2);
        g2.setColor(new Color(50, 160, 255, 60));
        g2.fillRoundRect(0, -half - 14, length + 30, half * 2 + 28, half * 2, half * 2);

        // the beam: round start, stretched middle, round tip
        int[] f = FRAMES[4];
        g2.drawImage(SHEET, -6, -half, 64, half, f[0], f[1], f[0] + 22, f[3], null);
        int end = Math.max(65, length);
        g2.drawImage(SHEET, 64, -half, end, half, f[0] + 22, f[1], f[2] - 22, f[3], null);
        g2.drawImage(SHEET, end, -half, end + 70, half, f[2] - 22, f[1], f[2], f[3], null);

        // spiral rings moving forward
        for (int rx = 90 + (t * 22) % 110; rx < length; rx += 110) {
            g2.setStroke(new BasicStroke(5));
            g2.setColor(Color.WHITE);
            g2.drawArc(rx - 18, -half - 20, 36, half * 2 + 40, -95, 190);
            g2.setStroke(new BasicStroke(3));
            g2.setColor(CYAN);
            g2.drawArc(rx - 30, -half - 30, 48, half * 2 + 60, -80, 160);
        }

        // lightning along the top and bottom
        for (int side = -1; side <= 1; side += 2) {
            int px = 30, py = side * half;
            for (int nx = 62; nx < length; nx += 32) {
                int ny = side * half + ((nx * 13 + age * 23) % 56) - 28;
                g2.setStroke(new BasicStroke(6));
                g2.setColor(BLUE);
                g2.drawLine(px, py, nx, ny);
                g2.setStroke(new BasicStroke(2));
                g2.setColor(Color.WHITE);
                g2.drawLine(px, py, nx, ny);
                px = nx;
                py = ny;
            }
        }

        // speed streaks
        g2.setColor(PALE);
        for (int i = 0; i < 26; i++) {
            int sx = (age * 40 + i * 97) % (length + 1);
            int sy = (i % 2 == 0 ? -1 : 1) * (half + 14 + (i * 13) % 40);
            g2.fillRect(sx, sy, 25 + i % 4 * 18, 3);
        }

        // shockwave ring at his hands
        int r = half + 12 + t % 6 * 8;
        g2.setStroke(new BasicStroke(4));
        g2.setColor(new Color(210, 250, 255, 240 - t % 6 * 35));
        g2.drawOval(-22, -r, 44, r * 2);
        g2.dispose();

        // torn-up ground under the beam
        for (int i = 0; i < length / 26; i++) {
            int px = x + 50 + i * 26;
            int tall = 10 + (i * 17 + age * 9) % 30;
            int base = Math.max(y, endY) + half + 35;
            g.setColor(ROCK);
            g.fillPolygon(new int[]{px - 11, px + (i % 3) * 5 - 5, px + 12},
                    new int[]{base, base - tall, base}, 3);
        }

        lightning(g, x, y, 60, age);
        if (t < 3) {
            g.setColor(new Color(200, 240, 255, 180 - t * 60));
            g.fillRect(-20, -20, 740, 490);
        }
    }

    // dome, light pillar, floor rings and debris, t goes 0 to 15
    private static void drawBlast(Graphics g, int x, int y, int floor, int t) {
        int fade = Math.max(0, 255 - t * 16);

        int r = 70 + t * 20; // energy dome
        g.setColor(new Color(90, 200, 255, fade / 3));
        g.fillArc(x - r, floor - r, r * 2, r * 2, 0, 180);

        int wide = Math.max(0, 110 - t * 8); // pillar of light
        g.setColor(new Color(150, 225, 255, 190));
        g.fillRect(x - wide / 2, -20, wide, floor + 20);
        g.setColor(Color.WHITE);
        g.fillRect(x - wide / 4, -20, wide / 2, floor + 20);

        g.setColor(new Color(210, 250, 255, fade)); // shockwaves on the floor
        for (int ring = 0; ring < 3; ring++) {
            int w = (t + 1) * 30 - ring * 45;
            if (w <= 0) continue;
            for (int k = 0; k < 4; k++) {
                g.drawOval(x - w - k, floor - w / 4 - k, (w + k) * 2, w / 2 + k * 2);
            }
        }

        if (t < 9) orb(g, 2, x, y, 90 + t * 12);

        for (int i = 0; i < 50; i++) { // debris flies up, then falls
            int px = x + ((i * 47) % 40 - 20) * (t + 1);
            int py = floor - (t + 1) * (10 + i % 5 * 4) + t * t;
            int size = Math.max(2, 11 - t / 2 - i % 3);
            g.setColor(i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? CYAN : ROCK);
            g.fillRect(px, py, size, size);
        }

        if (t < 4) { // white flash
            g.setColor(new Color(230, 250, 255, 220 - t * 55));
            g.fillRect(-20, -20, 740, 490);
        }
    }

    // one orb from the sheet, centered, "half" = half its drawn size
    private static void orb(Graphics g, int frame, int x, int y, int half) {
        int[] f = FRAMES[frame];
        g.drawImage(SHEET, x - half, y - half, x + half, y + half, f[0], f[1], f[2], f[3], null);
    }

    private static void glow(Graphics g, int x, int y, int r) {
        for (int i = 3; i >= 1; i--) {
            int size = r * (i + 2) / 3;
            g.setColor(new Color(60, 180, 255, 35));
            g.fillOval(x - size, y - size, size * 2, size * 2);
        }
    }

    // jagged bolts around a point, they change shape every tick
    private static void lightning(Graphics g, int x, int y, int reach, int age) {
        g.setColor(PALE);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4 + age * 0.9;
            int mx = x + (int) (Math.cos(a + 0.35) * reach / 2);
            int my = y + (int) (Math.sin(a + 0.35) * reach / 2);
            g.drawLine(x, y, mx, my);
            g.drawLine(mx, my, x + (int) (Math.cos(a) * reach), y + (int) (Math.sin(a) * reach));
        }
    }

    // big words with a blue shadow, centered on x
    private static void words(Graphics g, String text, int x, int y, int size) {
        g.setFont(util.GameFont.of(Font.BOLD, size));
        int left = x - g.getFontMetrics().stringWidth(text) / 2;
        g.setColor(BLUE);
        g.drawString(text, left + 4, y + 4);
        g.setColor(Color.WHITE);
        g.drawString(text, left, y);
    }

    // rumble while charging, shake during the beam, slam on the hit
    public static int shake(int age) {
        int power = age >= HIT && age < HIT + 14 ? HIT + 16 - age
                : age >= 56 && age < HIT ? 5
                : age >= 30 && age < 56 ? 2 : 0;
        return age % 2 == 0 ? power : -power;
    }
}