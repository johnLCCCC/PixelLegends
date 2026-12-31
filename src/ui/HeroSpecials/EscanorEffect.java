package ui.HeroSpecials;

import entity.Unit;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.List;
import util.SpriteLoader;

// Escanor (Mythic): Cruel Sun
public class EscanorEffect {
    public static final int HIT = 70;          // when the damage lands
    public static final int TICKS = HIT + 16;  // BattleManager hits 16 ticks before the end

    private static final Image HERO = SpriteLoader.load("assets/heroes/Escanor.png");
    private static final Image SHEET = SpriteLoader.load("assets/effects/escanor.png");

    private static final Image SUN = SpriteLoader.load("assets/effects/escanorSun.png");

    // inside escanor.png: left, top, right, bottom, then the middle (x, y)
    private static final int[][] FRAMES = {
        {23, 5, 35, 18, 29, 12},     // 0 spark
        {78, 0, 102, 23, 89, 12},    // 1 small sun
        {8, 27, 50, 66, 24, 48},     // 2 big sun
        {59, 33, 117, 64, 104, 48},  // 3 flying sun
        {0, 68, 58, 118, 29, 96},    // 4 explosion
        {66, 77, 120, 118, 93, 100}  // 5 burnt rocks
    };

    private static final Color ORANGE = new Color(255, 130, 20);
    private static final Color YELLOW = new Color(255, 220, 60);

    public static void draw(Graphics g, Unit me, List<? extends Unit> enemies, int age) {
        if (HERO == null || SHEET == null) return;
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

        int x = me.getX() + 30, floor = me.getY() + 60;
        int sunX = x + 15, sunY = Math.max(95, me.getY() - 75); // above his head
        int t = age - HIT; // below 0 = before the hit

        if (t < 10) { // hot orange sky
            g.setColor(new Color(150, 40, 0, Math.min(110, (age - 17) * 12)));
            g.fillRect(-20, -20, 740, 490);
        }

        if (t < 0) {
            // draw him again so the dark doesn't hide him
            int h = me.getSpriteHeight();
            int w = HERO.getWidth(null) * h / HERO.getHeight(null);
            g.drawImage(HERO, x - w / 2, floor - h, w, h, null);
            drawEmbers(g, x, floor, age, 55);
        }

        if (age < 46) { // the sun swells
            int grow = age - 18;
            double pulse = age % 4 < 2 ? 0.2 : 0;
            if (grow < 6) drawFrame(g, 0, sunX, sunY, 2 + grow * 0.3 + pulse);
            else if (grow < 12) drawFrame(g, 1, sunX, sunY, 2 + (grow - 6) * 0.3 + pulse);
            else {
                double size = 2 + (grow - 12) * 0.13 + pulse;
                drawGlow(g, sunX, sunY, (int) (size * 24));
                drawSun(g, sunX, sunY, size);
            }
            for (int i = 0; i < 14; i++) { // light pulled into the sun
                double a = i * Math.PI / 7;
                int far = 130 - (age * 7 + i * 23) % 100;
                g.setColor(i % 2 == 0 ? Color.WHITE : YELLOW);
                g.fillRect(sunX + (int) (Math.cos(a) * far), sunY + (int) (Math.sin(a) * far), 5, 5);
            }
            return;
        }

        if (age < 60) { // High Noon
            drawNoon(g, me, sunX, sunY, age - 46);
            return;
        }

        if (t < 0) { // the throw, speeding up
            double done = (age - 59) / (double) (HIT - 59);
            double move = done * done;
            int px = sunX + (int) ((endX - sunX) * move);
            int py = sunY + (int) ((endY - sunY) * move);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.rotate(Math.atan2(endY - sunY, endX - sunX), px, py);
            drawGlow(g2, px, py, 90);
            drawFrame(g2, 3, px, py, 4.5);
            g2.dispose();
            return;
        }

        if (t < 3) { // white flash with black shapes
            g.setColor(t < 1 ? Color.WHITE : ORANGE);
            g.fillRect(-20, -20, 740, 490);
            drawShadow(g, HERO, me);
            for (Unit e : enemies) {
                drawShadow(g, SpriteLoader.load(e.getSpriteFolder() + e.getName() + ".png"), e);
            }
            return;
        }

        // pillar of fire
        int wide = Math.max(0, 130 - (t - 3) * 10);
        g.setColor(new Color(255, 110, 0, 130));
        g.fillRect(endX - wide / 2, -20, wide, endY + 80);
        g.setColor(new Color(255, 230, 120, 180));
        g.fillRect(endX - wide / 4, -20, wide / 2, endY + 80);

        for (int ring = 0; ring < 3; ring++) { // shockwaves on the floor
            int r = (t - 2) * 28 - ring * 45;
            if (r <= 0) continue;
            g.setColor(new Color(255, 200, 80, Math.max(0, 240 - t * 15)));
            for (int k = 0; k < 4; k++) {
                g.drawOval(endX - r - k, endY + 45 - r / 4 - k, (r + k) * 2, r / 2 + k * 2);
            }
        }

        if (t < 9) {
            drawFrame(g, 4, endX, endY, 4 + Math.min(t - 3, 4) * 0.6);
        } else { // burnt rocks, fading
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                    Math.max(0f, Math.min(1f, (16 - t) / 5f))));
            drawFrame(g2, 5, endX, endY + 10, 3.5);
            g2.dispose();
        }

        for (int i = 0; i < 40; i++) { // sparks flying out
            double a = i * Math.PI / 20;
            int far = 30 + t * (14 + i % 3 * 6);
            int size = Math.max(2, 11 - t / 2);
            g.setColor(i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? YELLOW : ORANGE);
            g.fillRect(endX + (int) (Math.cos(a) * far),
                    endY + (int) (Math.sin(a) * far * 0.7), size, size);
        }
        drawEmbers(g, endX, endY + 50, age, 110);
    }

    // signature: a sun clock strikes 12 and his power peaks, t goes 0 to 13
    private static void drawNoon(Graphics g, Unit me, int sunX, int sunY, int t) {
        boolean noon = t >= 8;
        if (noon) { // long sun rays turning across the screen
            g.setColor(new Color(255, 200, 40, 90));
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI / 6 + t * 0.05;
                g.fillPolygon(new int[]{sunX, sunX + (int) (Math.cos(a - 0.09) * 800),
                                sunX + (int) (Math.cos(a + 0.09) * 800)},
                        new int[]{sunY, sunY + (int) (Math.sin(a - 0.09) * 800),
                                sunY + (int) (Math.sin(a + 0.09) * 800)}, 3);
            }
        }
        drawGlow(g, sunX, sunY, 100);
        drawSun(g, sunX, sunY, 4);

        for (int i = 0; i < 12; i++) { // hour marks, 12 is the big one
            double a = i * Math.PI / 6 - Math.PI / 2;
            int size = i == 0 ? 16 : 8;
            g.setColor(i == 0 && noon ? Color.WHITE : YELLOW);
            g.fillRect(sunX + (int) (Math.cos(a) * 88) - size / 2,
                    sunY + (int) (Math.sin(a) * 88) - size / 2, size, size);
        }
        double hand = Math.min(1, t / 8.0) * Math.PI * 2 - Math.PI / 2;
        g.setColor(Color.WHITE);
        for (int d = 0; d < 74; d += 4) { // the hand sweeps to 12
            g.fillRect(sunX + (int) (Math.cos(hand) * d) - 4,
                    sunY + (int) (Math.sin(hand) * d) - 4, 8, 8);
        }

        // he swells with power
        int h = me.getSpriteHeight() * (noon ? 135 : 100) / 100;
        int w = HERO.getWidth(null) * h / HERO.getHeight(null);
        int x = me.getX() + 30, floor = me.getY() + 60;
        if (noon) drawGlow(g, x, floor - h / 2, 70);
        g.drawImage(HERO, x - w / 2, floor - h, w, h, null);

        if (noon) {
            g.setFont(util.GameFont.of(Font.BOLD, 34));
            g.setColor(new Color(200, 40, 0));
            g.drawString("HIGH NOON", 383, 93);
            g.setColor(YELLOW);
            g.drawString("HIGH NOON", 380, 90);
        }
        if (t == 8 || t == 9) { // gold flash as it strikes 12
            g.setColor(new Color(255, 225, 90, t == 8 ? 210 : 110));
            g.fillRect(-20, -20, 740, 490);
        }
    }

    // close-up with a rising sun behind him, t goes 0 to 17
    private static void drawScene(Graphics g, int t) {
        g.setColor(new Color(40, 8, 0));
        g.fillRect(-20, -20, 740, 490);
        drawGlow(g, 190, 230, 130 + t * 6);
        drawSun(g, 190, 230 - t * 3, 7);

        int height = 280 + t * 3; // the camera slowly moves closer
        int width = HERO.getWidth(null) * height / HERO.getHeight(null);
        g.drawImage(HERO, 195 - width / 2, 390 - height + t * 2, width, height, null);
        drawEmbers(g, 350, 440, t, 360);

        if (t >= 6) { // the words slam in, then shake
            int size = Math.max(70, 120 - (t - 6) * 18);
            int shake = t < 12 ? (t % 2 == 0 ? 6 : -6) : 0;
            g.setFont(util.GameFont.of(Font.BOLD, size));
            String[] words = {"CRUEL", "SUN"}; // his skill name
            for (int i = 0; i < 2; i++) {
                int tx = 535 - g.getFontMetrics().stringWidth(words[i]) / 2 + shake;
                int ty = 205 + i * 80;
                g.setColor(new Color(200, 40, 0));
                g.drawString(words[i], tx + 5, ty + 5);
                g.setColor(YELLOW);
                g.drawString(words[i], tx, ty);
            }
        }

        int bar = Math.min(55, (t + 1) * 18); // black bars slide in
        g.setColor(Color.BLACK);
        g.fillRect(-20, -20, 740, bar + 20);
        g.fillRect(-20, 450 - bar, 740, bar + 20);

        if (t == 6 || t >= 16) {
            g.setColor(new Color(255, 230, 170, 150));
            g.fillRect(-20, -20, 740, 490);
        }
    }

    // the big round sun, same size as the old one on the sheet
    private static void drawSun(Graphics g, int x, int y, double scale) {
        if (SUN == null) { // no picture: use the one from the sheet
            drawFrame(g, 2, x, y, scale);
            return;
        }
        int r = (int) (22 * scale);
        g.drawImage(SUN, x - r, y - r, r * 2, r * 2, null);
    }

    private static void drawGlow(Graphics g, int x, int y, int r) {
        for (int i = 3; i >= 1; i--) {
            int size = r * (i + 2) / 4;
            g.setColor(new Color(255, 150, 20, 90 - i * 22));
            g.fillOval(x - size, y - size, size * 2, size * 2);
        }
    }

    private static void drawEmbers(Graphics g, int x, int floor, int age, int spread) {
        for (int i = 0; i < 34; i++) {
            int rise = (age * 6 + i * 37) % 150;
            g.setColor(i % 4 == 0 ? Color.WHITE : i % 4 == 1 ? YELLOW : ORANGE);
            g.fillRect(x - spread + (i * 61) % (spread * 2), floor - rise, 4, 12 - rise / 15);
        }
    }

    private static void drawFrame(Graphics g, int frame, int cx, int cy, double scale) {
        int[] f = FRAMES[frame];
        g.drawImage(SHEET, cx - (int) ((f[4] - f[0]) * scale), cy - (int) ((f[5] - f[1]) * scale),
                cx + (int) ((f[2] - f[4]) * scale), cy + (int) ((f[3] - f[5]) * scale),
                f[0], f[1], f[2], f[3], null);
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

    // rumble while the sun grows, huge slam on the hit
    public static int shake(int age) {
        int power = age >= 54 && age < 60 ? 62 - age // jolt at noon
                : age >= 30 && age < HIT ? 2
                : age >= HIT && age < HIT + 14 ? HIT + 16 - age : 0;
        return age % 2 == 0 ? power : -power;
    }
}