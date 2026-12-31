package ui.RaidEffects;

import entity.Unit;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import util.SpriteLoader;

// the Warlord turns into a dragon: charge, close-up, flash, burst
public class AwakenEffect {
    public static final int TICKS = 90; // about 3 seconds

    private static final Image BEFORE = SpriteLoader.load("assets/enemies/Warlord.png");
    private static final Image AFTER = SpriteLoader.load("assets/enemies/WarlordPhase2.png");
    private static final Image SHADOW = shadow(AFTER);
    private static final Image SHEET = SpriteLoader.load("assets/effects/WarlordEffects.png");

    // top and bottom of each frame in the sheet: sparks, ignite, tornado, burst, pieces, fade
    private static final int[][] FRAMES = {
        {64, 176}, {216, 383}, {384, 573}, {589, 764}, {790, 939}, {984, 1132}
    };

    private static final Color RED = new Color(230, 30, 50);
    private static final Color BLUE = new Color(60, 160, 255);
    private static final Color GOLD = new Color(255, 210, 80);

    // age goes 0 to TICKS - 1
    public static void draw(Graphics g, Unit boss, int age) {
        int x = boss.getDrawX() + 30;
        int floor = boss.getDrawY() + 60;
        int h = boss.getSpriteHeight();
        int mid = floor - h / 2;

        if (age >= 20 && age < 40) {
            drawCloseUp(g, age - 20);
            return;
        }
        if (age >= 40 && age < 44) { // flash with a black dragon shape
            g.setColor(age < 41 ? Color.WHITE : RED);
            g.fillRect(-20, 0, 740, 450);
            drawStanding(g, SHADOW, x, floor, h * 8 / 5);
            return;
        }

        // darken the battlefield, then brighten again at the end
        int dim = Math.max(0, Math.min(170, Math.min(age * 12, (TICKS - 1 - age) * 17)));
        g.setColor(new Color(30, 0, 10, dim));
        g.fillRect(-20, 0, 740, 450);

        if (age < 20) { // charging
            drawCracks(g, x, floor, age * 12);
            for (int i = 0; i < 24; i++) { // energy pulled into him
                double a = i * Math.PI / 12;
                int far = 110 - (age * 7 + i * 17) % 100;
                g.setColor(i % 2 == 0 ? RED : GOLD);
                g.fillRect(x + (int) (Math.cos(a) * far), mid + (int) (Math.sin(a) * far), 6, 6);
            }
            drawStanding(g, BEFORE, x + (age % 2 == 0 ? 3 : -3), floor, 200);
            if (age >= 4) { // sparks, then the flames ignite
                int frame = age < 12 ? 0 : 1;
                drawSheet(g, frame, x, frame == 0 ? mid + h / 2 : floor + 6, h, age % 4 < 2);
            }
            return;
        }

        int t = age - 44;
        drawCracks(g, x, floor, 240);

        if (t < 20) { // shockwave rings on the floor
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setStroke(new BasicStroke(5));
            for (int i = 0; i < 3; i++) {
                int r = t * 24 - i * 45;
                if (r <= 0) continue;
                g2.setColor(i == 0 ? GOLD : BLUE);
                g2.drawOval(x - r, floor - r / 4, r * 2, r / 2);
            }
            g2.dispose();
        }

        // the dragon starts big and settles into its normal size
        drawStanding(g, AFTER, x, floor, h + Math.max(0, 8 - t) * h / 12);

        // tornado hides the change, then bursts apart and fades
        if (t < 36) {
            int frame = t < 12 ? 2 : t < 20 ? 3 : t < 28 ? 4 : 5;
            drawSheet(g, frame, x, floor + 6, h + Math.max(0, t - 12) * 3, t % 4 < 2);
        }

        if (t < 24) {
            for (int i = 0; i < 24; i++) { // rocks fly up, then fall
                int px = x + ((i * 47) % 30 - 15) * t;
                int py = floor - t * (10 + i % 5 * 3) + t * t;
                int size = 5 + i % 3 * 4;
                g.setColor(new Color(120, 90, 100));
                g.fillRect(px, py, size, size);
            }
        }

        for (int i = 0; i < 40 && age < 80; i++) { // embers over the whole screen
            int rise = (age * (5 + i % 3 * 2) + i * 53) % 420;
            int size = 3 + i % 3;
            g.setColor(i % 3 == 0 ? GOLD : i % 3 == 1 ? RED : BLUE);
            g.fillRect((i * 97) % 700, 440 - rise, size, size);
        }

        if (t >= 4 && age < 84) drawBanner(g, t - 4);

        if (t < 6) { // fading white flash
            g.setColor(new Color(255, 255, 255, 180 - t * 30));
            g.fillRect(-20, 0, 740, 450);
        }
    }

    // moving particles around the dragon; front = the layer drawn over him
    public static void drawAura(Graphics g, Unit boss, boolean front) {
        boolean still = ((entity.Warlord) boss).isAwakened();
        int x = (still ? boss.getX() : boss.getDrawX()) + 30;
        int floor = (still ? boss.getY() : boss.getDrawY()) + 60;
        int h = boss.getSpriteHeight();
        long t = System.currentTimeMillis() / 33; // keeps them moving
        Color purple = new Color(150, 80, 255);
        boolean dragon = ((entity.Warlord) boss).isAwakened();

        for (int i = 0; i < (dragon ? 36 : 18); i++) { // rising embers
            if ((i % 3 == 0) != front) continue;
            int rise = (int) ((t * (2 + i % 3) + i * 37) % h);
            int px = x - h / 2 + (i * 53) % h + (int) (Math.sin((t + i * 9) * 0.15) * 8);
            int size = 7 - rise * 5 / h; // shrinks as it rises
            g.setColor(!dragon ? (i % 2 == 0 ? RED : Color.ORANGE)
                    : i % 4 == 0 ? Color.WHITE : i % 2 == 0 ? BLUE : purple);
            g.fillRect(px, floor - rise, size, size);
        }

        for (int i = 0; dragon && i < 6; i++) { // wisps circling him, with short tails
            double a = t * 0.12 + i * Math.PI / 3;
            if ((Math.sin(a) > 0) != front) continue;
            for (int back = 3; back >= 0; back--) {
                double b = a - back * 0.15;
                g.setColor(back == 0 ? Color.WHITE : new Color(60, 160, 255, 200 - back * 50));
                g.fillRect(x + (int) (Math.cos(b) * h * 0.45),
                        floor - h / 3 + (int) (Math.sin(b) * 22), 8 - back, 8 - back);
            }
        }

        if (dragon && front && t % 20 < 6) { // lightning flickers now and then
            int px = x - h / 3 + (int) (t / 20 * 71 % (h * 2 / 3));
            int py = floor - h * 3 / 4;
            g.setColor(purple);
            for (int i = 0; i < 4; i++) {
                int nx = px + (i % 2 == 0 ? 14 : -10);
                g.drawLine(px, py, nx, py + 18);
                g.drawLine(px + 1, py, nx + 1, py + 18);
                px = nx;
                py += 18;
            }
        }
    }


    // one sheet frame standing on (x, bottom); flip mirrors it so it looks like it spins
    private static void drawSheet(Graphics g, int frame, int x, int bottom, int size, boolean flip) {
        if (SHEET == null) return;
        double scale = Math.max(1.2, size / 100.0);
        int[] f = FRAMES[frame];
        int half = (int) (140 * scale), tall = (int) ((f[1] - f[0]) * scale);
        g.drawImage(SHEET, x - half, bottom - tall, x + half, bottom,
                flip ? 572 : 292, f[0], flip ? 292 : 572, f[1], null);
    }

    // screen shake: rumble while charging, hard slam on the transformation
    public static int shake(int age) {
        int power = age < 20 ? 2 + age / 6 : age >= 40 && age < 56 ? 56 - age : 0;
        return age % 2 == 0 ? power : -power;
    }

    // black bars, speed lines, and the old form up close, t goes 0 to 19
    private static void drawCloseUp(Graphics g, int t) {
        g.setColor(new Color(20, 0, 6));
        g.fillRect(-20, 0, 740, 450);
        for (int i = 0; i < 30; i++) {
            int lx = 700 - (t * 70 + i * 131) % 900;
            g.setColor(new Color(230, 30, 50, 70 + i % 4 * 45));
            g.fillRect(lx, 50 + (i * 47) % 350, 90 + i % 5 * 30, 2 + i % 3);
        }
        if (t >= 4) drawLightning(g, 200, 220, Math.min(170, (t - 3) * 30), t, RED); // behind him
        drawStanding(g, BEFORE, 190, 400 + t * 2, 290 + t * 4);

        if (t >= 8) { // the words slam in, then shake
            int size = Math.max(56, 96 - (t - 8) * 18);
            int jolt = t < 15 ? (t % 2 == 0 ? 6 : -6) : 0;
            g.setFont(util.GameFont.of(Font.BOLD, size));
            drawWord(g, "DRAGON", 510 + jolt, 205, BLUE);
            drawWord(g, "FORM", 510 + jolt, 285, BLUE);
        }

        int bar = Math.min(55, (t + 1) * 18);
        g.setColor(Color.BLACK);
        g.fillRect(-20, 0, 740, bar);
        g.fillRect(-20, 450 - bar, 740, bar);
    }

    private static void drawBanner(Graphics g, int t) {
        int slide = Math.max(0, 6 - t) * 120; // flies in from the right
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(-20 + slide, 110, 740, 56);
        g.setColor(RED);
        g.fillRect(-20 + slide, 110, 740, 3);
        g.fillRect(-20 + slide, 163, 740, 3);
        g.setFont(util.GameFont.of(Font.BOLD, 30));
        drawWord(g, "THE WARLORD AWAKENS", 350 + slide, 149, GOLD);
    }

    // centered text with a colored shadow
    private static void drawWord(Graphics g, String text, int cx, int y, Color color) {
        int x = cx - g.getFontMetrics().stringWidth(text) / 2;
        g.setColor(Color.BLACK);
        g.drawString(text, x + 6, y + 6);
        g.setColor(color);
        g.drawString(text, x + 3, y + 3);
        g.setColor(Color.WHITE);
        g.drawString(text, x, y);
    }

    private static void drawStanding(Graphics g, Image img, int x, int floor, int h) {
        if (img == null) return;
        int w = img.getWidth(null) * h / img.getHeight(null);
        g.drawImage(img, x - w / 2, floor - h, w, h, null);
    }

    // scorched ground with ripples (red while charging, blue with flames as a dragon)
    private static void drawCracks(Graphics g, int x, int y, int reach) {
        if (reach <= 0) return;
        boolean dragon = reach >= 240; // charging never goes that far
        int r = Math.min(reach, 180);
        long t = System.currentTimeMillis() / 33; // keeps it moving
        Color main = dragon ? BLUE : RED;
        Color light = dragon ? new Color(210, 240, 255) : GOLD;

        for (int i = 0; i < 5; i++) { // soft glow, brighter toward the middle
            int w = r - i * r / 7;
            g.setColor(new Color(main.getRed(), main.getGreen(), main.getBlue(), 40 + i * 15));
            g.fillOval(x - w, y - w / 5, w * 2, w * 2 / 5);
        }
        g.setColor(new Color(25, 5, 30, 200)); // scorched center
        g.fillOval(x - r / 3, y - r / 15, r * 2 / 3, r * 2 / 15);

        for (int i = 0; i < 3; i++) { // ripples spreading out
            int w = (int) ((t * 4 + i * r / 3) % r);
            g.setColor(new Color(light.getRed(), light.getGreen(), light.getBlue(), 220 - w * 220 / r));
            g.drawOval(x - w, y - w / 5, w * 2, w * 2 / 5);
            g.drawOval(x - w, y - w / 5 + 1, w * 2, w * 2 / 5);
        }

        if (dragon && SHEET != null) { // the low flames from your sheet, flickering
            boolean flip = t % 6 < 3;
            g.drawImage(SHEET, x - r, y - 75, x + r, y + r / 8,
                    flip ? 572 : 292, 690, flip ? 292 : 572, 764, null);
        }
    }

    // jagged black bolts with a colored edge
    private static void drawLightning(Graphics g, int x, int y, int reach, int seed, Color edge) {
        Graphics2D g2 = (Graphics2D) g.create();
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3 + seed * 0.7;
            int[] px = new int[4], py = new int[4];
            for (int k = 0; k < 4; k++) {
                double bend = k == 0 ? 0 : ((seed + i * 3 + k) % 2 == 0 ? 0.35 : -0.35);
                px[k] = x + (int) (Math.cos(a + bend) * reach * k / 3);
                py[k] = y + (int) (Math.sin(a + bend) * reach * k / 3);
            }
            g2.setStroke(new BasicStroke(7));
            g2.setColor(edge);
            g2.drawPolyline(px, py, 4);
            g2.setStroke(new BasicStroke(3));
            g2.setColor(Color.BLACK);
            g2.drawPolyline(px, py, 4);
        }
        g2.dispose();
    }

    // a black copy of a picture, made once
    private static Image shadow(Image img) {
        if (img == null) return null;
        BufferedImage out = new BufferedImage(img.getWidth(null), img.getHeight(null),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(img, 0, 0, null);
        g.setComposite(AlphaComposite.SrcAtop);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, out.getWidth(), out.getHeight());
        g.dispose();
        return out;
    }
}