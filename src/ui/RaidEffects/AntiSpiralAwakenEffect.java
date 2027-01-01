package ui.RaidEffects;

import entity.Awakening;
import entity.Unit;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Polygon;
import java.awt.image.BufferedImage;
import util.SpriteLoader;

// Anti Spiral calls the Granzeboma: charge, rift close-up, flash, landing
public class AntiSpiralAwakenEffect {
    public static final int TICKS = 90; // same length as the Warlord's

    private static final Image BEFORE = SpriteLoader.load("assets/enemies/AntiSpiral.png");
    private static final Image AFTER = SpriteLoader.load("assets/enemies/AntiSpiralPhase2.png");
    private static final Image SHEET = SpriteLoader.load("assets/effects/AntiSpiralRift.png");
    private static final Image SHADOW = silhouette(AFTER, Color.BLACK);
    private static final Image GLARE = silhouette(AFTER, Color.WHITE);

    // left and right of each frame, measured on a 1344 x 756 sheet
    private static final int[][] FRAMES = {
        {18, 210}, {235, 440}, {458, 668}, {670, 894}, {896, 1121}, {1135, 1322}
    };
    private static final int TOP = 186, BOTTOM = 570;

    private static final Color RED = new Color(230, 30, 60);
    private static final Color PURPLE = new Color(140, 60, 230);

    // moving particles around him while he fights; call with front = false, then true
    public static void drawAura(Graphics g, Unit boss, boolean front) {
        boolean big = ((Awakening) boss).isAwakened();
        int x = (big ? boss.getX() : boss.getDrawX()) + 30;
        int floor = (big ? boss.getY() : boss.getDrawY()) + 60;
        int h = boss.getSpriteHeight();
        int half = big ? h * 5 / 8 : h * 2 / 5; // about half his width
        int time = (int) (System.currentTimeMillis() / 33 % 100000);

        if (!front) { // pulsing glow on the floor
            int r = half + 6 + Math.abs(time % 24 - 12);
            g.setColor(new Color(140, 60, 230, 70));
            blockOval(g, x, floor, r, r / 5);
            if (big) {
                g.setColor(new Color(230, 30, 60, 90));
                blockOval(g, x, floor, r * 2 / 3, r / 8);
            }
        }

        // rising pixels: every third one passes in front of him
        int count = big ? 28 : 24;
        int rise = h + (big ? 30 : 0);
        for (int i = 0; i < count; i++) {
            if ((i % 3 == 0) != front) continue;
            int up = (time * (2 + i % 3) + i * 37) % rise;
            int px = x + (i * 53) % (half * 2 + 20) - half - 10 + (up / 12 % 2) * 4;
            int size = (big ? 4 + i % 3 * 2 : 6) * (rise - up / 2) / rise;
            g.setColor(i % 5 == 0 ? Color.WHITE : big && i % 2 == 0 ? RED : PURPLE);
            g.fillRect(px, floor - up, Math.max(2, size), Math.max(2, size * (big ? 2 : 1)));
        }

        // sparks circling him, hidden side drawn behind
        int orbs = big ? 4 : 3;
        for (int i = 0; i < orbs; i++) {
            double a = time * (big ? 0.14 : 0.09) + i * Math.PI * 2 / orbs;
            if ((Math.sin(a) > 0) != front) continue;
            for (int tail = big ? 3 : 1; tail >= 0; tail--) {
                double b = a - tail * 0.17;
                int size = (big ? 10 : 6) - tail * 2;
                g.setColor(tail == 0 ? Color.WHITE : tail == 1 && big ? RED : PURPLE);
                g.fillRect(x + (int) (Math.cos(b) * (half + 14)) - size / 2,
                        floor - h / 3 + (int) (Math.sin(b) * h / 8) - size / 2, size, size);
            }
        }

        if (big && !front && time % 10 < 4) { // red lightning behind him
            int seed = time / 10;
            for (int side = -1; side <= 1; side += 2) {
                int px = x + side * half / 2, py = floor - h / 2;
                for (int i = 0; i < 6; i++) {
                    int nx = px + side * (10 + (seed + i) % 3 * 4);
                    int ny = py - 8 - (seed * 7 + i * 13) % 17 + (i % 2) * 20;
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setStroke(new BasicStroke(6, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
                    g2.setColor(RED);
                    g2.drawLine(px, py, nx, ny);
                    g2.setStroke(new BasicStroke(2));
                    g2.setColor(Color.WHITE);
                    g2.drawLine(px, py, nx, ny);
                    g2.dispose();
                    px = nx;
                    py = ny;
                }
            }
        }
    }

    // a flat oval built from 4 pixel rows, so its edge is stepped
    private static void blockOval(Graphics g, int x, int y, int rx, int ry) {
        for (int dy = -ry / 4 * 4; dy < ry; dy += 4) {
            double n = (dy + 2) / (double) Math.max(1, ry);
            int half = (int) (rx * Math.sqrt(Math.max(0, 1 - n * n))) / 8 * 8;
            g.fillRect(x - half, y + dy, half * 2, 4);
        }
    }

    // age goes 0 to TICKS - 1
    public static void draw(Graphics g, Unit boss, int age) {
        int x = boss.getDrawX() + 30;
        int floor = boss.getDrawY() + 60;
        int h = boss.getSpriteHeight();

        if (age >= 20 && age < 50) {
            drawRift(g, age - 20);
            return;
        }
        if (age >= 50 && age < 54) { // flash with a black Granzeboma
            g.setColor(age < 52 ? Color.WHITE : RED);
            g.fillRect(-20, 0, 740, 450);
            drawStanding(g, SHADOW, x, floor - 150, h); // black shape in the sky
            return;
        }

        // darken the arena, then brighten at the end
        int dim = Math.max(0, Math.min(180, Math.min(age * 14, (TICKS - 1 - age) * 18)));
        g.setColor(new Color(15, 0, 25, dim));
        g.fillRect(-20, 0, 740, 450);

        if (age < 20) { // charging
            int mid = floor - 85;
            for (int i = 0; i < 28; i++) { // pixels pulled into him
                double a = i * Math.PI / 14;
                int far = 130 - (age * 8 + i * 19) % 115;
                int size = i % 3 == 0 ? 8 : 5;
                g.setColor(i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? RED : PURPLE);
                g.fillRect(x + (int) (Math.cos(a) * far), mid + (int) (Math.sin(a) * far), size, size);
            }
            drawStanding(g, BEFORE, x + (age % 2 == 0 ? 4 : -4), floor, 170);
            return;
        }

        int t = age - 54;

        // the torn space stays behind him and shrinks away
        int rift = 300 - Math.max(0, t - 20) * 16;
        if (rift > 0) drawFrame(g, 5, x, floor - h / 2, rift);

        int fall = t < 6 ? (6 - t) * 25 : 0; // drops from where the flash showed him
        drawStanding(g, AFTER, x, floor - fall, h);

        int land = t - 6;
        if (land >= 0 && land < 14) { // shockwave rings and rocks
            for (int i = 0; i < 3; i++) {
                int r = land * 32 - i * 55;
                if (r <= 0) continue;
                g.setColor(i == 0 ? Color.WHITE : i == 1 ? RED : PURPLE);
                int dots = Math.max(24, r * 3 / 5);
                for (int k = 0; k < dots; k++) { // ring made of squares
                    double d = k * Math.PI * 2 / dots;
                    int px = x + (int) (Math.cos(d) * r), py = floor + (int) (Math.sin(d) * r / 5);
                    g.fillRect((px - 4) / 4 * 4, (py - 4) / 4 * 4, 8, 8);
                }
            }

            for (int i = 0; i < 22; i++) {
                int px = x + ((i * 47) % 30 - 15) * land;
                int py = floor - land * (12 + i % 5 * 3) + land * land;
                int size = 6 + i % 3 * 4;
                g.setColor(i % 4 == 0 ? RED : new Color(70, 55, 90));
                g.fillRect(px, py, size, size);
            }
        }

        if (t >= 10 && age < 86) drawBanner(g, t - 10);

        if (land >= 0 && land < 4) drawImpact(g, x, floor, h, land);
    }

    // impact frames on landing: black on white, then white on black
    private static void drawImpact(Graphics g, int x, int floor, int h, int land) {
        boolean white = land < 2;
        g.setColor(white ? Color.WHITE : Color.BLACK);
        g.fillRect(-20, 0, 740, 450);
        Color ink = white ? Color.BLACK : Color.WHITE;
        for (int i = 0; i < 28; i++) { // jagged spikes out from his feet
            double a = i * Math.PI / 14 + land * 0.1;
            g.setColor(i % 4 == 0 ? RED : ink);
            for (int r = 190; r < 320 + i % 4 * 100; r += 12) {
                int size = Math.max(4, 30 - r / 20);
                g.fillRect(x + (int) (Math.cos(a) * r), floor + (int) (Math.sin(a) * r * 0.6),
                        size, size);
            }
        }
        drawStanding(g, white ? SHADOW : GLARE, x, floor, h);
    }

    // screen shake: rumble, then a hard slam when it lands
    public static int shake(int age) {
        int power = age < 20 ? 2 + age / 6
                : age >= 37 && age < 50 ? 6
                : age >= 60 && age < 76 ? 76 - age : 0;
        return age % 2 == 0 ? power : -power;
    }

    // close-up of the rift opening, t goes 0 to 29
    private static void drawRift(Graphics g, int t) {
        g.setColor(new Color(10, 0, 18));
        g.fillRect(-20, 0, 740, 450);

        for (int i = 0; i < 30; i++) { // speed lines
            int lx = 700 - (t * 60 + i * 131) % 900;
            g.setColor(i % 2 == 0 ? RED : PURPLE);
            g.fillRect(lx, 50 + (i * 47) % 350, 70 + i % 5 * 30, 2 + i % 3);
        }

        // slit, face, teeth, rage, shatter
        int frame = t < 5 ? 0 : t < 11 ? 1 : t < 17 ? 2 : t < 24 ? 3 : 4;
        int jolt = t >= 17 ? (t % 2 == 0 ? 6 : -6) : 0;
        if (frame == 4) drawTorn(g, 350 + jolt, 330 + t * 3, t);
        else drawFrame(g, frame, 350 + jolt, 225, 330 + t * 3);

        int bar = Math.min(50, (t + 1) * 15);
        g.setColor(Color.BLACK);
        g.fillRect(-20, 0, 740, bar);
        g.fillRect(-20, 450 - bar, 740, bar);
    }

    // the shatter frame cut into a jagged shape, so its flat sides never show
    private static void drawTorn(Graphics g, int cx, int h, int t) {
        int half = (FRAMES[4][1] - FRAMES[4][0]) * h / (BOTTOM - TOP) / 2;
        Polygon torn = new Polygon();
        for (int i = 0; i < 40; i++) {
            double a = i * Math.PI / 20;
            double reach = i % 2 == 0 ? 1.0 : 0.62 + Math.floorMod(i * 7, 5) * 0.05;
            torn.addPoint(cx + (int) (Math.cos(a) * half * reach),
                    225 + (int) (Math.sin(a) * h / 2 * reach));
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.clip(torn);
        drawFrame(g2, 4, cx, 225, h);
        g2.dispose();

        Color[] colors = {PURPLE, RED, Color.WHITE};
        for (int i = 0; i < 40; i++) { // shards flying out of the tear
            double a = i * 2.4;
            int far = half - 10 + Math.floorMod(i * 29 + t * 22, 110);
            int size = 4 + i % 3 * 4;
            g.setColor(colors[i % 3]);
            g.fillRect(cx + (int) (Math.cos(a) * far), 225 + (int) (Math.sin(a) * far * 1.3),
                    size, size);
        }
    }

    // one sheet frame centered on (cx, cy), h pixels tall
    private static void drawFrame(Graphics g, int i, int cx, int cy, int h) {
        if (SHEET == null) return;
        double sx = SHEET.getWidth(null) / 1344.0, sy = SHEET.getHeight(null) / 756.0;
        int w = (FRAMES[i][1] - FRAMES[i][0]) * h / (BOTTOM - TOP);
        g.drawImage(SHEET, cx - w / 2, cy - h / 2, cx + w / 2, cy + h / 2,
                (int) (FRAMES[i][0] * sx), (int) (TOP * sy),
                (int) (FRAMES[i][1] * sx), (int) (BOTTOM * sy), null);
    }

    private static void drawBanner(Graphics g, int t) {
        int slide = Math.max(0, 6 - t) * 120; // flies in from the right
        g.setColor(new Color(0, 0, 0, 210));
        g.fillRect(-20 + slide, 110, 740, 56);
        g.setColor(RED);
        g.fillRect(-20 + slide, 110, 740, 3);
        g.fillRect(-20 + slide, 163, 740, 3);

        String text = "THE ANTI-SPIRAL DESCENDS";
        g.setFont(util.GameFont.of(Font.BOLD, 28));
        int x = 350 - g.getFontMetrics().stringWidth(text) / 2 + slide;
        g.setColor(PURPLE);
        g.drawString(text, x + 4, 152);
        g.setColor(Color.WHITE);
        g.drawString(text, x, 148);
    }

    private static void drawStanding(Graphics g, Image img, int x, int floor, int h) {
        if (img == null) return;
        int w = img.getWidth(null) * h / img.getHeight(null);
        g.drawImage(img, x - w / 2, floor - h, w, h, null);
    }

    // a one-color copy of a picture, made once
    private static Image silhouette(Image img, Color color) {
        if (img == null) return null;
        BufferedImage out = new BufferedImage(img.getWidth(null), img.getHeight(null),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(img, 0, 0, null);
        g.setComposite(AlphaComposite.SrcAtop);
        g.setColor(color);
        g.fillRect(0, 0, out.getWidth(), out.getHeight());
        g.dispose();
        return out;
    }
}