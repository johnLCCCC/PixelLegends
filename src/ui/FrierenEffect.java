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

// Frieren (Divine): Zoltraak
public class FrierenEffect {
    public static final int HIT = 80;          // when the damage lands
    public static final int TICKS = HIT + 16;  // BattleManager hits 16 ticks before the end

    private static final Image HERO = SpriteLoader.load("assets/heroes/Frieren.png");
    private static final Image SHEET = SpriteLoader.load("assets/effects/frieren.png");

    // left, top, right, bottom inside frieren.png
    private static final int[][] FRAMES = {
        {0, 0, 34, 38},     // 0 orb
        {0, 38, 243, 76},   // 1 thin beam
        {0, 77, 243, 116},  // 2 big beam
        {0, 119, 243, 159}, // 3 giant beam
        {0, 164, 235, 204}, // 4 breaking up
        {0, 208, 192, 246}  // 5 last sparks
    };

    private static final Color BLUE = new Color(90, 190, 255);
    private static final Color GOLD = new Color(255, 215, 110);

    // circles behind her: x and y from her middle, then size
    private static final int[][] CIRCLES = {
        {-55, -75, 34}, {35, -125, 30}, {-70, 30, 26},
        {105, -90, 24}, {-20, -160, 22}, {95, 85, 26}
    };

    public static void draw(Graphics g, Unit me, List<? extends Unit> enemies, int age) {
        if (HERO == null || SHEET == null) return;
        if (age < 20) {
            drawScene(g, age);
            return;
        }

        // her staff tip, where the magic comes out
        int h = me.getSpriteHeight();
        int w = HERO.getWidth(null) * h / HERO.getHeight(null);
        int x = me.getX() + 30, y = me.getY() + 15;
        int staffX = x - w / 2 + w * 63 / 65;
        int staffY = me.getY() + 60 - h + h * 17 / 51;

        int endX = 0, endY = 0;
        for (Unit e : enemies) {
            endX += e.getX() + 30;
            endY += e.getY() + 60 - e.getSpriteHeight() / 2;
        }
        endX /= enemies.size();
        endY /= enemies.size();
        int t = age - HIT; // below 0 = before the hit

        if (t < 0) {
            g.setColor(new Color(0, 5, 30, Math.min(120, (age - 19) * 15)));
            g.fillRect(-20, -20, 740, 490);
        }

        // magic circles open one by one, then close after the beam
        for (int i = 0; i < CIRCLES.length; i++) {
            int open = age - (22 + i * 5);
            if (open < 0) continue;
            int r = CIRCLES[i][2] * Math.min(6, open + 1) / 6;
            if (t > 6) r -= (t - 6) * 5;
            drawCircle(g, x + CIRCLES[i][0], y + CIRCLES[i][1], r, age * (i % 2 == 0 ? 0.1 : -0.1));
        }

        if (t < 0) { // draw her again so the dark doesn't hide her
            g.drawImage(HERO, x - w / 2, me.getY() + 60 - h, w, h, null);
            drawMana(g, x, me.getY() + 60, age);
        }

        // thin beams fire from the circles
        if (age >= 52 && age < 72) {
            for (int i = 0; i < CIRCLES.length; i++) {
                int shot = (age - 52 - i * 2) % 8;
                if (age < 52 + i * 2 || shot > 3) continue;
                Unit e = enemies.get(i % enemies.size());
                int tx = e.getX() + 30, ty = e.getY() + 60 - e.getSpriteHeight() / 2;
                drawRay(g, x + CIRCLES[i][0], y + CIRCLES[i][1], tx, ty, 9 - shot * 2);
                drawSparks(g, tx, ty, 8 + shot * 9, 5);
            }
        }

        double angle = Math.atan2(endY - staffY, endX - staffX);
        int reach = (int) Math.hypot(endX - staffX, endY - staffY);

        if (age < 66) {        // the orb grows on her staff
            double size = Math.min(1.6, (age - 19) * 0.05) + (age % 4 < 2 ? 0.15 : 0);
            drawOrb(g, staffX + 8, staffY, size);
        } else if (age < 72) { // thin aiming beam
            drawBeam(g, 1, staffX, staffY, angle, reach + 250, 1.6);
        } else if (t < 0) {    // the big one shoots out
            int length = (reach + 280) * Math.min(8, age - 71) / 8;
            drawBeam(g, age < 75 ? 2 : 3, staffX, staffY, angle, length, age % 4 < 2 ? 3.6 : 3.2);
        } else if (t >= 3 && t < 8) {
            drawBeam(g, 3, staffX, staffY, angle, reach + 280, age % 4 < 2 ? 3.6 : 3.2);
        } else if (t >= 8 && t < 12) {
            drawBeam(g, 4, staffX, staffY, angle, reach + 280, 3);
        } else if (t >= 12) {
            drawBeam(g, 5, staffX, staffY, angle, reach + 280, 2.5);
        }

        if (t < 0) return;

        if (t < 3) { // white flash with black shapes
            g.setColor(t < 1 ? Color.WHITE : BLUE);
            g.fillRect(-20, -20, 740, 490);
            drawShadow(g, HERO, me);
            for (Unit e : enemies) {
                drawShadow(g, SpriteLoader.load(e.getSpriteFolder() + e.getName() + ".png"), e);
            }
            return;
        }

        for (int ring = 0; ring < 3; ring++) { // shockwaves
            int r = (t - 2) * 26 - ring * 40;
            if (r <= 0) continue;
            g.setColor(new Color(200, 240, 255, Math.max(0, 230 - t * 15)));
            for (int k = 0; k < 4; k++) {
                g.drawOval(endX - r - k, endY - r * 3 / 5 - k, (r + k) * 2, (r * 3 / 5 + k) * 2);
            }
        }
        for (Unit e : enemies) {
            drawSparks(g, e.getX() + 30, e.getY() + 60 - e.getSpriteHeight() / 2, t * 9, 9 - t / 2);
        }
        drawPetals(g, endX, endY, t);
    }

    // close-up: Frieren, a huge circle, then the name, t goes 0 to 19
    private static void drawScene(Graphics g, int t) {
        g.setColor(new Color(8, 12, 36));
        g.fillRect(-20, -20, 740, 490);
        drawCircle(g, 200, 230, 40 + Math.min(t, 10) * 12, t * 0.08);

        for (int i = 0; i < 36; i++) { // mana drifting up
            int rise = (t * 12 + i * 41) % 380;
            g.setColor(new Color(120, 200, 255, 90 + i % 4 * 40));
            g.fillRect((i * 89) % 700, 420 - rise, 3 + i % 3, 8 + i % 4 * 3);
        }

        int height = 260 + t * 3; // the camera slowly moves closer
        int width = HERO.getWidth(null) * height / HERO.getHeight(null);
        g.drawImage(HERO, 200 - width / 2, 370 - height + t * 2, width, height, null);

        if (t >= 8) { // the name slams in
            int size = Math.max(48, 90 - (t - 8) * 14);
            int shake = t < 13 ? (t % 2 == 0 ? 6 : -6) : 0;
            g.setFont(util.GameFont.of(Font.BOLD, size));
            String name = "ZOLTRAAK"; // her skill name
            int tx = 525 - g.getFontMetrics().stringWidth(name) / 2 + shake;
            g.setColor(new Color(40, 120, 230));
            g.drawString(name, tx + 5, 255);
            g.setColor(Color.WHITE);
            g.drawString(name, tx, 250);
        }

        int bar = Math.min(50, (t + 1) * 17); // black bars slide in
        g.setColor(Color.BLACK);
        g.fillRect(-20, -20, 740, bar + 20);
        g.fillRect(-20, 450 - bar, 740, bar + 20);

        if (t == 8 || t >= 18) {
            g.setColor(new Color(200, 235, 255, 150));
            g.fillRect(-20, -20, 740, 490);
        }
    }

    private static void drawCircle(Graphics g, int x, int y, int r, double spin) {
        if (r < 6) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setStroke(new BasicStroke(Math.max(2, r / 14)));
        g2.setColor(BLUE);
        g2.drawOval(x - r, y - r, r * 2, r * 2);
        g2.setColor(Color.WHITE);
        g2.drawOval(x - r * 4 / 5, y - r * 4 / 5, r * 8 / 5, r * 8 / 5);
        g2.setColor(GOLD);
        g2.drawOval(x - r / 2, y - r / 2, r, r);
        g2.setColor(new Color(190, 235, 255));
        for (int i = 0; i < 6; i++) { // two triangles make a star
            double a = spin + i * Math.PI / 3, b = a + Math.PI * 2 / 3;
            g2.drawLine(x + (int) (Math.cos(a) * r * 4 / 5), y + (int) (Math.sin(a) * r * 4 / 5),
                    x + (int) (Math.cos(b) * r * 4 / 5), y + (int) (Math.sin(b) * r * 4 / 5));
        }
        g2.setColor(Color.WHITE);
        for (int i = 0; i < 16; i++) { // rune blocks
            double a = -spin + i * Math.PI / 8;
            g2.fillRect(x + (int) (Math.cos(a) * r * 9 / 10) - 2,
                    y + (int) (Math.sin(a) * r * 9 / 10) - 2, 4, 4);
        }
        g2.dispose();
    }

    private static void drawMana(Graphics g, int x, int floor, int age) {
        for (int i = 0; i < 28; i++) {
            int rise = (age * 5 + i * 37) % 130;
            g.setColor(i % 4 == 0 ? Color.WHITE : BLUE);
            g.fillRect(x - 50 + (i * 29) % 100, floor - rise, 4, 12 - rise / 14);
        }
    }

    private static void drawRay(Graphics g, int x1, int y1, int x2, int y2, int width) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setStroke(new BasicStroke(width + 4));
        g2.setColor(BLUE);
        g2.drawLine(x1, y1, x2, y2);
        g2.setStroke(new BasicStroke(Math.max(1, width / 2)));
        g2.setColor(Color.WHITE);
        g2.drawLine(x1, y1, x2, y2);
        g2.dispose();
    }

    private static void drawOrb(Graphics g, int x, int y, double scale) {
        int[] f = FRAMES[0];
        int w = (int) (f[2] * scale / 2), h = (int) (f[3] * scale / 2);
        g.drawImage(SHEET, x - w, y - h, x + w, y + h, f[0], f[1], f[2], f[3], null);
    }

    // the round start keeps its shape, the rest stretches to the length
    private static void drawBeam(Graphics g, int frame, int x, int y, double angle,
                                 int length, double scale) {
        int[] f = FRAMES[frame];
        int cap = 34;
        int half = (int) ((f[3] - f[1]) * scale / 2);
        int head = (int) (cap * scale);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.rotate(angle);
        g2.drawImage(SHEET, -head / 3, -half, head * 2 / 3, half, f[0], f[1], cap, f[3], null);
        if (length > head) {
            g2.drawImage(SHEET, head * 2 / 3, -half, length, half, cap, f[1], f[2], f[3], null);
        }
        g2.dispose();
    }

    private static void drawSparks(Graphics g, int x, int y, int far, int size) {
        if (size < 2) return;
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6 + 0.2;
            g.setColor(i % 3 == 0 ? Color.WHITE : BLUE);
            g.fillRect(x + (int) (Math.cos(a) * far), y + (int) (Math.sin(a) * far), size, size);
        }
    }

    // blue flower petals drifting down
    private static void drawPetals(Graphics g, int x, int y, int t) {
        Graphics2D g2 = (Graphics2D) g.create();
        float alpha = Math.max(0.2f, Math.min(1f, (16 - t) / 6f));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        for (int i = 0; i < 60; i++) {
            double a = i * 2.4;
            int far = 20 + (i * 37) % 130 + t * (5 + i % 4 * 2);
            int px = x + (int) (Math.cos(a) * far) + (int) (Math.sin((t + i) * 0.5) * 8);
            int py = y + (int) (Math.sin(a) * far * 0.7) + t * t / 6;
            int s = 4 + i % 3 * 2;
            g2.setColor(i % 4 == 0 ? Color.WHITE : new Color(90, 140, 255));
            g2.fillPolygon(new int[]{px - s, px, px + s, px},
                    new int[]{py, py - s / 2, py, py + s / 2}, 4);
        }
        g2.dispose();
    }

    // a black copy of a sprite, standing where the unit stands
    private static void drawShadow(Graphics g, Image img, Unit u) {
        if (img == null) return;
        int h = u.getSpriteHeight();
        int w = img.getWidth(null) * h / img.getHeight(null);
        BufferedImage black = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D b = black.createGraphics();
        b.drawImage(img, 0, 0, w, h, null);
        b.setComposite(AlphaComposite.SrcIn);
        b.setColor(Color.BLACK);
        b.fillRect(0, 0, w, h);
        b.dispose();
        g.drawImage(black, u.getX() + 30 - w / 2, u.getY() + 60 - h, null);
    }

    // rumble while the circles fire, hard slam on the hit
    public static int shake(int age) {
        int power = age >= 52 && age < 72 ? 2
                : age >= 72 && age < HIT ? 4
                : age >= HIT && age < HIT + 14 ? HIT + 16 - age : 0;
        return age % 2 == 0 ? power : -power;
    }
}