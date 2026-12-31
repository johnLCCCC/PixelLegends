package ui.RaidEffects;

import entity.Unit;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import util.SpriteLoader;

// the Warlord cracks, overloads, then breaks into pixel pieces
public class WarlordDeathEffect {
    public static final int TICKS = 75; // about 2.5 seconds
    private static final int BURST = 42;

    private static final Image ONI = SpriteLoader.load("assets/enemies/Warlord.png");
    private static final Image DRAGON = SpriteLoader.load("assets/enemies/WarlordPhase2.png");
    private static final Image SHEET = SpriteLoader.load("assets/effects/WarlordEffects.png");

    // top and bottom of each frame: sparks, ignite, tornado, burst, pieces, fade
    private static final int[][] FRAMES = {
        {64, 176}, {216, 383}, {384, 573}, {589, 764}, {790, 939}, {984, 1132}
    };

    public static void draw(Graphics g, Unit boss, int age) {
        boolean dragon = ((entity.Warlord) boss).isAwakened();
        Image img = dragon ? DRAGON : ONI;
        Color main = dragon ? new Color(60, 160, 255) : new Color(230, 30, 50);
        Color light = dragon ? new Color(210, 240, 255) : new Color(255, 210, 80);

        int x = boss.getX() + 30;
        int floor = boss.getY() + 60;
        int h = boss.getSpriteHeight();

        int dim = Math.max(0, Math.min(150, Math.min(age * 15, (TICKS - age) * 15)));
        g.setColor(new Color(10, 0, 15, dim));
        g.fillRect(-20, 0, 740, 450);

        if (img != null && age < BURST) {
            int w = img.getWidth(null) * h / img.getHeight(null);
            int jolt = (age % 2 == 0 ? 1 : -1) * (2 + age / 10);
            g.drawImage(cracked(img, age, main, light), x - w / 2 + jolt, floor - h, w, h, null);
        }

        // energy pulled into him
        for (int i = 0; age >= 12 && age < BURST && i < 24; i++) {
            double a = i * Math.PI / 12;
            int far = 130 - (age * 8 + i * 17) % 120;
            g.setColor(i % 2 == 0 ? main : light);
            g.fillRect(x + (int) (Math.cos(a) * far), floor - h / 2 + (int) (Math.sin(a) * far), 6, 6);
        }

        if (dragon) { // blue frames from the sheet
            if (age >= 16 && age < 24) sheet(g, 0, x, floor - h / 4, h / 2, age);
            else if (age >= 24 && age < 30) sheet(g, 1, x, floor + 6, h / 2, age);
            else if (age >= 30 && age < BURST) sheet(g, 2, x, floor + 6, h * 3 / 5, age);
            else if (age >= BURST && age < BURST + 18) {
                sheet(g, 3 + (age - BURST) / 6, x, floor + 6, h * 3 / 5 + (age - BURST) * 3, age);
            }
        }

        if (img != null && age >= BURST) drawPieces(g, img, x, floor, h, age - BURST);

        for (int i = 0; age >= BURST && i < 30; i++) { // embers float up
            int rise = (age - BURST) * (3 + i % 3 * 2) + i * 7 % 40;
            int size = 3 + i % 3;
            g.setColor(i % 2 == 0 ? main : light);
            g.fillRect(x - h / 2 + (i * 53) % h, floor - rise, size, size);
        }

        if (age >= BURST + 8) drawBanner(g, age - BURST - 8, main);

        // white flash on the final hit and on the burst
        int flash = age < 6 ? 200 - age * 35
                : age >= BURST && age < BURST + 6 ? 230 - (age - BURST) * 40 : 0;
        if (flash > 0) {
            g.setColor(new Color(255, 255, 255, flash));
            g.fillRect(-20, 0, 740, 450);
        }
    }

    public static int shake(int age) {
        int power = age < 6 ? 8 : age < BURST ? 2 + age / 10
                : age < BURST + 14 ? BURST + 14 - age : 0;
        return age % 2 == 0 ? power : -power;
    }

    // a copy of the sprite with growing pixel cracks, turning white before the burst
    private static Image cracked(Image img, int age, Color main, Color light) {
        int w = img.getWidth(null), h = img.getHeight(null);
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(img, 0, 0, null);
        g.setComposite(AlphaComposite.SrcAtop); // only paint on top of his body

        int dot = Math.max(1, w / 60);
        int reach = Math.min(w / 2, Math.max(0, age - 6) * w / 50);
        for (int i = 0; i < 5; i++) {
            double a = i * Math.PI * 2 / 5 + 0.5;
            for (int r = 0; r < reach; r++) {
                int bend = (r / (dot * 5) + i) % 2 == 0 ? dot * 2 : -dot * 2;
                int px = w / 2 + (int) (Math.cos(a) * r - Math.sin(a) * bend);
                int py = h / 2 + (int) (Math.sin(a) * r + Math.cos(a) * bend);
                g.setColor(main);
                g.fillRect(px - dot, py - dot, dot * 2, dot * 2);
                g.setColor(light);
                g.fillRect(px, py, dot, dot);
            }
        }

        int white = age < 6 ? 255 : Math.max(0, age - 30) * 20; // hit blink, then overload
        if (white > 0) {
            g.setColor(new Color(255, 255, 255, Math.min(255, white)));
            g.fillRect(0, 0, w, h);
        }
        g.dispose();
        return out;
    }

    // the sprite cut into squares that fly out, fall and fade
    private static void drawPieces(Graphics g, Image img, int x, int floor, int h, int t) {
        int iw = img.getWidth(null), ih = img.getHeight(null);
        double scale = (double) h / ih;
        int tile = Math.max(2, iw / 9);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                Math.max(0f, Math.min(1f, (30 - t) / 14f))));

        for (int sy = 0; sy < ih; sy += tile) {
            for (int sx = 0; sx < iw; sx += tile) {
                double ox = (sx - iw / 2.0) * scale, oy = (sy - ih) * scale;
                int seed = sx * 7 + sy * 13;
                double vx = ox * 0.08 + seed % 5 - 2;
                double vy = (oy + h / 2.0) * 0.1 - 6 - seed % 5;
                int px = x + (int) (ox + vx * t);
                int size = (int) Math.ceil(tile * scale);
                int py = Math.min(floor - size / 2, floor + (int) (oy + vy * t + 0.7 * t * t));
                g2.drawImage(img, px, py, px + size, py + size,
                        sx, sy, Math.min(iw, sx + tile), Math.min(ih, sy + tile), null);
            }
        }
        g2.dispose();
    }

    private static void sheet(Graphics g, int frame, int x, int bottom, int size, int age) {
        if (SHEET == null) return;
        double scale = Math.max(1.2, size / 100.0);
        int[] f = FRAMES[frame];
        int half = (int) (140 * scale), tall = (int) ((f[1] - f[0]) * scale);
        boolean flip = age % 4 < 2;
        g.drawImage(SHEET, x - half, bottom - tall, x + half, bottom,
                flip ? 572 : 292, f[0], flip ? 292 : 572, f[1], null);
    }

    private static void drawBanner(Graphics g, int t, Color edge) {
        int slide = Math.max(0, 5 - t) * 140; // flies in from the right
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(-20 + slide, 110, 740, 56);
        g.setColor(edge);
        g.fillRect(-20 + slide, 110, 740, 3);
        g.fillRect(-20 + slide, 163, 740, 3);

        String text = "WARLORD DEFEATED";
        g.setFont(util.GameFont.of(Font.BOLD, 30));
        int tx = 350 + slide - g.getFontMetrics().stringWidth(text) / 2;
        g.setColor(edge);
        g.drawString(text, tx + 3, 152);
        g.setColor(Color.WHITE);
        g.drawString(text, tx, 149);
    }
}