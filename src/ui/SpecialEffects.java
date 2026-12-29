package ui;

import entity.Unit;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import util.SpriteLoader;

public class SpecialEffects {
    public static final int TOTAL = 48; // whole effect, in ticks
    public static final int HIT = 32;   // when the damage lands
    private static final int LONG = 80; // Divine and Secret specials

    private static class Effect {
        Image sheet;
        Color first, second, main;
        int[][] frames; // null = beam sheet like Gojo's
        boolean beam;   // true = the flying part stretches into a beam
        int ticks = TOTAL;
    }

    private static final Map<String, Effect> EFFECTS = new HashMap<>();

    static {
        add("Gojo", "gojo.png", new Color(255, 50, 80),
                new Color(40, 150, 255), new Color(200, 60, 255));

        // each row is one frame: left, top, right, bottom inside the PNG
        add("Naruto", "naruto.png", Color.WHITE,
                new Color(80, 200, 255), new Color(60, 160, 255), new int[][] {
                {18, 1, 41, 23}, {13, 29, 46, 53}, {16, 57, 43, 85},  // charge
                {2, 89, 61, 112},                                     // flying
                {2, 115, 58, 163}, {1, 167, 59, 198}                  // explosion, rings
        });
        add("Sukuna", "sukuna.png", Color.WHITE,
                new Color(255, 40, 40), new Color(200, 0, 20), new int[][] {
                {52, 3, 70, 19}, {50, 28, 64, 49}, {45, 57, 70, 86},  // charge
                {27, 95, 95, 128},                                    // flying
                {1, 138, 123, 165}, {4, 177, 115, 209}                // big slash, pieces
        });
        add("Goku", "goku.png", Color.WHITE,
                new Color(80, 230, 255), new Color(40, 150, 255), new int[][] {
                {3, 1, 23, 18}, {2, 20, 24, 37}, {1, 38, 27, 62},     // charge
                {1, 63, 42, 82},                                      // beam starting
                {1, 83, 99, 103}, {1, 104, 65, 123}                   // full beam, fade
        });
        if (EFFECTS.containsKey("Goku")) EFFECTS.get("Goku").beam = true;

            add("Julius", "julius.png", Color.WHITE,
                new Color(80, 230, 255), new Color(255, 200, 60), new int[][] {
                {10, 0, 61, 30}, {5, 36, 65, 69}, {5, 72, 66, 119},    // book
                {0, 123, 71, 153},                                     // flying
                {0, 156, 70, 203}, {1, 206, 69, 245}                   // clock burst, frozen
            });
        // Divine and Secret: one picture each, animated in code, longer
        add("Broly", "broly.png", Color.WHITE,
            new Color(130, 255, 60), new Color(80, 230, 50), new int[][] {
            {56, 0, 94, 35}, {38, 46, 112, 94}, {22, 106, 126, 178},  // charge
            {11, 190, 135, 235},                                      // flying
            {0, 244, 146, 327}, {7, 332, 147, 388}                    // explosion, debris
        });

        add("Jinwoo", "jinwoo.png", Color.WHITE,
                new Color(150, 60, 255), new Color(150, 60, 255));

        add("Orihime", "orihime.png", Color.WHITE,
                new Color(255, 200, 70), new Color(255, 200, 70));

        if (EFFECTS.containsKey("Julius")) EFFECTS.get("Julius").ticks = 72; // 48 + 24 frozen
        for (String name : new String[]{"Jinwoo", "Orihime"}) {
            if (EFFECTS.containsKey(name)) EFFECTS.get(name).ticks = LONG;
        }
    }

    private static void add(String hero, String file, Color first, Color second, Color main) {
        add(hero, file, first, second, main, null);
    }

    private static void add(String hero, String file, Color first, Color second, Color main,
                            int[][] frames) {
        Effect fx = new Effect();
        fx.frames = frames;
        fx.sheet = SpriteLoader.load("assets/effects/" + file);
        fx.first = first;
        fx.second = second;
        fx.main = main;
        if (fx.sheet != null) EFFECTS.put(hero, fx);
    }

    // how long a hero's effect lasts, 0 = no effect
    public static int ticks(String hero) {
        Effect fx = EFFECTS.get(hero);
        return fx == null ? 0 : fx.ticks;
    }

    // how black and white the battlefield is, 0 = full color, 1 = no color
    public static float grayAmount(Unit caster, int age) {
        if (caster == null || !caster.getName().equals("Julius")) return 0;
        if (age < 24 || age >= 64) return 0;
        float p = 1f;                        // time is stopped
        if (age < 36) p = (age - 23) / 13f;  // wave going out
        if (age >= 52) p = (64 - age) / 13f; // wave coming back
        return p * p * (3 - 2 * p);          // slow, fast, slow
    }


    // the clock behind Julius that keeps ticking while time is stopped
    public static void drawTicking(Graphics g, int cx, int cy, int age) {
        if (age < 28 || age >= 52) return;
        g.setColor(new Color(255, 215, 90));
        for (int i = 0; i < 12; i++) { // hour marks
            double a = i * Math.PI / 6;
            g.fillRect(cx + (int) (Math.cos(a) * 70) - 4, cy + (int) (Math.sin(a) * 70) - 4, 8, 8);
        }
        int ticks = (int) Math.sqrt((age - 28) * 2); // ticking slows down
        drawHand(g, cx, cy, 60, ticks * Math.PI / 6 - Math.PI / 2, Color.WHITE);

        int beat = (age - 28) % 4; // a ring pulses with each tick
        int r = 75 + beat * 10;
        g.setColor(new Color(150, 240, 255, 220 - beat * 60));
        g.drawOval(cx - r, cy - r, r * 2, r * 2);
        g.drawOval(cx - r - 2, cy - r - 2, r * 2    + 4, r * 2 + 4);
    }

    // the edge of the time wave: a gold ring with echoes that stretch when it moves fast
    public static void drawWave(Graphics g, int cx, int cy, int r, float amount, boolean returning) {
        float speed = 4 * amount * (1 - amount); // 0 at both ends, 1 in the middle
        int gap = 10 + (int) (speed * 35);
        int way = returning ? 1 : -1;            // echoes trail behind

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setStroke(new java.awt.BasicStroke(4));
        for (int i = 1; i <= 3; i++) {           // fading echoes
            int e = r + way * i * gap;
            if (e <= 0) continue;
            g2.setColor(new Color(150, 240, 255, 200 - i * 50));
            g2.drawOval(cx - e, cy - e, e * 2, e * 2);
        }
        g2.setStroke(new java.awt.BasicStroke(14)); // main ring: glow, gold, white core
        g2.setColor(new Color(255, 215, 90, 90));
        g2.drawOval(cx - r, cy - r, r * 2, r * 2);
        g2.setStroke(new java.awt.BasicStroke(7));
        g2.setColor(new Color(255, 215, 90));
        g2.drawOval(cx - r, cy - r, r * 2, r * 2);
        g2.setStroke(new java.awt.BasicStroke(2));
        g2.setColor(Color.WHITE);
        g2.drawOval(cx - r, cy - r, r * 2, r * 2);
        g2.dispose();
    }

    public static void draw(Graphics g, Unit caster, List<? extends Unit> enemies, int age) {
        if (caster == null || enemies.isEmpty()) return;
        Effect fx = EFFECTS.get(caster.getName());
        if (fx == null) return;

        // Julius stops time: the animation holds still for 24 ticks
        if (caster.getName().equals("Julius") && age >= 28) age = Math.max(28, age - 24);

        // darken the battlefield so the effect stands out
        g.setColor(new Color(10, 0, 30, 110));
        g.fillRect(-10, 0, 720, 450);

        int x = caster.getX() + 80;
        int y = caster.getY() + 15;

        if (caster.getName().equals("Jinwoo")) {
            drawArise(g, fx, x, y, enemies.get(0), age);
            return;
        }
        if (caster.getName().equals("Orihime")) {
            drawShield(g, fx, enemies, age); // here the targets are your heroes
            return;
        }

        if (caster.getName().equals("Broly")) {
            drawGigantic(g, fx, x, y, enemies, age);
            return;
        }


        if (fx.frames != null) {
            if (fx.beam) drawBeam(g, fx, x, y, enemies, age);
            else drawThrown(g, fx, x, y, enemies, age);
            if (age >= HIT) drawImpact(g, fx, enemies, age - HIT);
            switch (caster.getName()) {
                case "Julius": drawTimeStop(g, enemies, age); break;
                case "Sukuna": drawWorldCut(g, enemies.get(0), age); break;
                case "Naruto": drawWindBlades(g, x, y, enemies.get(0), age); break;
                case "Goku":   drawKi(g, x, y, enemies, age); break;
            }
            return;
        }

        // frame:  red+blue, swirl, sphere, burst, full beam, fade
        int frame = age <= 10 ? 0 : age <= 20 ? 1 : age <= 28 ? 2
                : age < HIT ? 3 : age <= 42 ? 4 : 5;
        int sy = frame * 24;

        if (frame < 3) {
            drawCharge(g, fx, x, y, age);
            g.drawImage(fx.sheet, x - 30, y - 36, x + 66, y + 36, 0, sy, 32, sy + 24, null);
            drawMerge(g, x, y, age);
            return;
        }

        // aim at the middle of the enemies, then keep going past them
        int endX = 0, endY = 0;
        for (Unit e : enemies) {
            endX += e.getX() + 30;
            endY += e.getY() + 60 - e.getSpriteHeight() / 2;
        }
        endX /= enemies.size();
        endY /= enemies.size();
        int length = (int) Math.hypot(endX - x, endY - y) + 220;

        int half = (frame == 4 && age % 4 < 2) ? 44 : 36; // the full beam pulses
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.rotate(Math.atan2(endY - y, endX - x));
        g2.drawImage(fx.sheet, -30, -half, 30, half, 0, sy, 20, sy + 24, null);      // orb
        g2.drawImage(fx.sheet, 30, -half, length, half, 20, sy, 117, sy + 24, null); // beam
        g2.dispose();

        if (age >= HIT) {
            drawImpact(g, fx, enemies, age - HIT);
            for (Unit e : enemies) drawVoid(g, e, age - HIT);
        }
    }

    private static Image shadow; // purple copy of the knight, made once

    // Jinwoo: the knight rises, powers up, throws three sword waves, then the cleave (hit at 64)
    private static void drawArise(Graphics g, Effect fx, int x, int y, Unit target, int age) {
        if (shadow == null) shadow = toShadow(fx.sheet);
        int tx = target.getX() + 30;
        int ty = target.getY() + 60 - target.getSpriteHeight() / 2;
        int homeX = x - 20, homeY = y + 85; // the knight never leaves this spot
        Color purple = new Color(150, 60, 255);

        if (age >= 16 && age < 34) {
            drawAriseScene(g, fx, age - 16);
            return;
        }

        if (age >= 8 && age < 64) {
            g.setColor(new Color(0, 0, 0, age < 56 ? 140 : 190)); // darker before the cleave
            g.fillRect(-10, 0, 720, 450);
        }

        drawPool(g, homeX, homeY, Math.min(170, age * 10));

        if (age >= 34 && age < 64) { // a giant shadow of the knight looms behind
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
            drawRising(g2, shadow, homeX + 20, homeY + 25, 4, age - 30);
            g2.dispose();
        }

        if (age >= 34 && age < 40) { // power up: rings close in on the knight
            g.setColor(new Color(190, 120, 255));
            for (int ring = 0; ring < 3; ring++) {
                int r = 110 - (age * 7 + ring * 35) % 100;
                g.drawOval(homeX - r, homeY - 90 - r, r * 2, r * 2);
            }
            drawCharge(g, fx, homeX + 60, homeY - 50, age);
        }

        if (age < 18) {
            drawRising(g, fx.sheet, homeX, homeY, 2.4, age - 8);
        } else {
            drawFeet(g, fx.sheet, homeX, homeY, 2.4);
        }
        drawEmbers(g, homeX, homeY, 70, age);

        // the eye flares before the waves and before the cleave
        if ((age >= 36 && age < 42) || (age >= 56 && age < 64)) {
            int eyeX = homeX + 14, eyeY = homeY - 168;
            drawCut(g, eyeX, eyeY, 30, 0, 4, purple);
            drawCut(g, eyeX, eyeY, 14, Math.PI / 2, 3, purple);
        }

        // three sword waves, one every 5 ticks, each takes 6 ticks to arrive
        for (int i = 0; i < 3; i++) {
            int t = age - 40 - i * 5;
            int startX = homeX + 70, startY = homeY - 70;
            if (t >= 0 && t < 6) {
                drawWave(g, startX + (tx - startX) * t / 6, startY + (ty - startY) * t / 6,
                        Math.atan2(ty - startY, tx - startX), 34 + i * 8);
            } else if (t >= 6 && t < 11) {
                drawCut(g, tx, ty, 90, i == 0 ? -0.7 : i == 1 ? 0.7 : 0, 24 - t * 2, purple);
                drawSparks(g, tx, ty, t * 14 - 70, purple);
            }
        }

        if (age >= 60 && age < 64) { // warning line before the cleave
            g.setColor(Color.WHITE);
            g.fillRect(tx - 1, 0, 3, ty + 60);
        }
        if (age < 64) return;

        int t = age - 64;
        // draw the blast on a tiny picture, then stretch it so it turns into pixels
        BufferedImage small = new BufferedImage(140, 90, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = small.createGraphics();
        p.scale(0.2, 0.2); // 1 pixel here = 5 pixels on screen
        if (t < 7) drawCut(p, tx, ty - 30, 260, Math.PI / 2, 34 - t * 3, purple);
        drawExplosion(p, tx, ty + 60, t);
        p.dispose();
        g.drawImage(small, 0, 0, 700, 450, null);

        drawImpact(g, fx, Collections.singletonList(target), t);
    }

    // pixel blast where the cleave lands, t goes 0 to 15
    private static void drawExplosion(Graphics g, int x, int y, int t) {
        Color dark = new Color(60, 10, 130), mid = new Color(150, 60, 255);
        Color light = new Color(215, 170, 255);
        int r = 65 + Math.min(t, 8) * 18;

        if (t < 9) { // jagged fireball, biggest color first
            drawBurst(g, x, y, r + 35, dark, t);
            drawBurst(g, x, y, r, mid, t + 1);
            drawBurst(g, x, y, r * 2 / 3, light, t);
            drawBurst(g, x, y, r / 3, Color.WHITE, t + 1);
        }

        for (int i = 0; i < 28; i++) { // chunks flying out, falling and shrinking
            double a = i * Math.PI * 2 / 28;
            int far = 40 + t * (12 + i % 4 * 5);
            int size = 30 - t - i % 3 * 5;
            if (size <= 0) continue;
            g.setColor(i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? mid : dark);
            g.fillRect(x + (int) (Math.cos(a) * far) - size / 2,
                    y + (int) (Math.sin(a) * far * 0.8) + t * t / 2 - size / 2, size, size);
        }

        g.setColor(t < 6 ? light : mid); // flat shockwave of blocks on the floor
        for (int i = 0; i < 40; i++) {
            double a = i * Math.PI / 20;
            int wide = 40 + t * 23;
            if (t < 12) {
                g.fillRect(x + (int) (Math.cos(a) * wide) - 5,
                        y + (int) (Math.sin(a) * wide / 4) - 5, 10, 10);
            }
        }
    }

    // a spiky star shape, turn changes where the spikes point
    private static void drawBurst(Graphics g, int x, int y, int r, Color color, int turn) {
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

    // close-up of the knight with black bars, t goes 0 to 17
    private static void drawAriseScene(Graphics g, Effect fx, int t) {
        g.setColor(new Color(8, 0, 18));
        g.fillRect(-10, 0, 720, 450);

        for (int i = 0; i < 28; i++) { // speed lines
            int ly = 60 + (i * 47) % 330;
            int lx = 700 - (t * 60 + i * 131) % 900;
            g.setColor(new Color(150, 60, 255, 60 + i % 4 * 40));
            g.fillRect(lx, ly, 90 + i % 5 * 30, 2 + i % 3);
        }

        int push = t * 2; // the camera slowly moves closer
        int left = 20 - push, top = 70 - push;
        int w = 62 * 7 + push * 2, h = 44 * 7 + push * 2;
        g.drawImage(fx.sheet, left, top, left + w, top + h, 0, 0, 62, 44, null);

        if (t >= 4) { // the eye lights up
            int eyeX = left + 47 * w / 62, eyeY = top + 15 * h / 44;
            int glow = Math.min(120, (t - 4) * 30);
            drawCut(g, eyeX, eyeY, glow, 0, 8, new Color(150, 60, 255));
            drawCut(g, eyeX, eyeY, glow / 3, Math.PI / 2, 6, new Color(150, 60, 255));
        }

        if (t >= 7) { // the word slams in, then shakes
            int size = Math.max(88, 190 - (t - 7) * 34);
            int shake = t >= 10 && t < 14 ? (t % 2 == 0 ? 6 : -6) : 0;
            g.setFont(new Font("Arial", Font.BOLD, size));
            int tx = 525 - g.getFontMetrics().stringWidth("ARISE") / 2 + shake;
            g.setColor(new Color(150, 60, 255));
            g.drawString("ARISE", tx + 6, 336);
            g.setColor(Color.WHITE);
            g.drawString("ARISE", tx, 330);
        }

        int bar = Math.min(60, (t + 1) * 20); // black bars slide in
        g.setColor(Color.BLACK);
        g.fillRect(-10, 0, 720, bar);
        g.fillRect(-10, 450 - bar, 720, bar);

        if (t == 10 || t >= 16) { // flash on the slam and on the way out
            g.setColor(new Color(220, 190, 255, 150));
            g.fillRect(-10, 0, 720, 450);
        }
    }

    // a crescent of sword energy flying toward the enemy
    private static void drawWave(Graphics g, int x, int y, double angle, int size) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.rotate(angle);
        for (int back = 2; back >= 0; back--) { // back > 0 is the faded trail
            g2.setStroke(new java.awt.BasicStroke(14 - back * 4));
            g2.setColor(new Color(150, 60, 255, 255 - back * 90));
            g2.drawArc(-size - back * 18, -size, size * 2, size * 2, -70, 140);
        }
        g2.setStroke(new java.awt.BasicStroke(4));
        g2.setColor(Color.WHITE);
        g2.drawArc(-size + 3, -size, size * 2, size * 2, -60, 120);
        g2.dispose();
    }

    // purple particles floating up from the ground
    private static void drawEmbers(Graphics g, int x, int y, int spread, int age) {
        for (int i = 0; i < 24; i++) {
            int rise = (age * 5 + i * 37) % 130;
            int px = x - spread + (i * 29) % (spread * 2);
            int size = Math.max(2, 7 - rise / 22);
            g.setColor(i % 4 == 0 ? new Color(230, 200, 255) : new Color(150, 60, 255));
            g.fillRect(px, y - rise, size, size);
        }
    }

    // particles bursting out of a slash
    private static void drawSparks(Graphics g, int x, int y, int far, Color color) {
        for (int i = 0; i < 10; i++) {
            double a = i * Math.PI / 5 + 0.3;
            g.setColor(i % 2 == 0 ? Color.WHITE : color);
            g.fillRect(x + (int) (Math.cos(a) * far), y + (int) (Math.sin(a) * far), 5, 5);
        }
    }

    private static void drawPool(Graphics g, int x, int y, int width) {
        g.setColor(new Color(130, 40, 230, 180));
        g.fillOval(x - width / 2 - 4, y - width / 8 - 3, width + 8, width / 4 + 6);
        g.setColor(new Color(10, 0, 25));
        g.fillOval(x - width / 2, y - width / 8, width, width / 4);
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
        clip.clipRect(-10, 0, 720, y);
        drawFeet(clip, img, x, y + hidden, scale);
        clip.dispose();
    }

    // turns the red knight into a dark purple shadow
    private static Image toShadow(Image img) {
        BufferedImage copy = new BufferedImage(img.getWidth(null), img.getHeight(null),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = copy.createGraphics();
        g.drawImage(img, 0, 0, null);
        g.dispose();
        for (int x = 0; x < copy.getWidth(); x++) {
            for (int y = 0; y < copy.getHeight(); y++) {
                int argb = copy.getRGB(x, y);
                int r = (argb >> 16) & 255, b = argb & 255;
                int light = Math.max(r, b);
                copy.setRGB(x, y, (argb & 0xFF000000)
                        | (light * 2 / 5 << 16) | (light / 6 << 8) | light);
            }
        }
        return copy;
    }

    // Orihime: two fairies raise a golden dome over the team (heal at 64)
    private static void drawShield(Graphics g, Effect fx, List<? extends Unit> team, int age) {
        int cx = 0, cy = 0;
        for (Unit h : team) {
            cx += h.getX() + 30;
            cy += h.getY() + 15;
        }
        cx /= team.size();
        cy /= team.size();
        Color gold = new Color(255, 200, 70);

        if (age >= 6 && age < 24) {
            drawSotenScene(g, age - 6);
            return;
        }

        if (age >= 32 && age < 72) { // the dome grows, stays, then fades
            double grow = Math.min(1, (age - 31) / 8.0);
            float alpha = age < 64 ? 1f : (72 - age) / 8f;
            int w = (int) (270 * grow), h = (int) (240 * grow);
            int left = cx - w / 2, base = cy + 100;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(new Color(255, 190, 60, 45)); // thin glass, heroes stay visible
            g2.fillArc(left, base - h, w, h * 2, 0, 180);
            g2.fillOval(left, base - 18, w, 36);      // glowing floor
            g2.setStroke(new java.awt.BasicStroke(7));
            g2.setColor(new Color(255, 180, 40, 90));  // soft glow
            g2.drawArc(left, base - h, w, h * 2, 0, 180);
            g2.setStroke(new java.awt.BasicStroke(3));
            g2.setColor(new Color(255, 225, 120));     // bright edge
            g2.drawArc(left, base - h, w, h * 2, 0, 180);
            g2.drawOval(left, base - 18, w, 36);
            g2.setColor(new Color(255, 255, 255, 170)); // shine
            g2.drawArc(left + 14, base - h + 14, w - 28, h * 2 - 28, 105, 40);
            g2.dispose();
        }

        if (age < 20) { // fairies circle the team
            for (int back = 4; back >= 0; back--) { // back > 0 is the golden trail
                double a = (age - back) * 0.3;
                int dx = (int) (Math.cos(a) * 130), dy = (int) (Math.sin(a) * 55);
                drawFairy(g, cx + dx, cy + dy, back, age);
                drawFairy(g, cx - dx, cy - dy, back, age);
            }
        } else if (age < 64) { // then take both sides and link up
            int side = Math.min(165, 100 + (age - 20) * 6);
            int up = age < 32 ? 0 : Math.min(40, (age - 32) * 5);
            if (age < 34) drawCut(g, cx, cy, side, 0, 5, gold);
            drawFairy(g, cx - side, cy - up, 0, age);
            drawFairy(g, cx + side, cy - up, 0, age);
        }

        if (age >= 38 && age < 64) { // sparkles rise inside the dome
            for (int i = 0; i < 18; i++) {
                int px = cx - 120 + (i * 53) % 240;
                int py = cy + 100 - (age * 4 + i * 31) % 160;
                g.setColor(i % 3 == 0 ? new Color(255, 130, 200) : Color.WHITE);
                g.fillRect(px - 1, py - 5, 3, 11);
                g.fillRect(px - 5, py - 1, 11, 3);
            }
        }

        if (age < 64) return;
        int t = age - 64;
        for (int ring = 0; ring < 3; ring++) { // waves of light
            int r = t * 22 - ring * 40;
            if (r <= 0) continue;
            g.setColor(new Color(255, 220, 90, Math.max(0, 230 - t * 14)));
            for (int thick = 0; thick < 5; thick++) {
                g.drawOval(cx - r - thick, cy + 40 - r / 3 - thick, (r + thick) * 2, (r + thick) * 2 / 3);
            }
        }
        for (Unit h : team) {
            if (!h.isAlive()) continue;
            int hx = h.getX() + 30, hy = h.getY() + 30 - t * 2; // floats up
            g.setColor(new Color(255, 225, 100, Math.max(0, 130 - t * 8)));
            g.fillRect(hx - 22, h.getY() - 60, 44, 120); // light pillar
            g.setColor(new Color(120, 255, 140));
            g.fillRect(hx - 3, hy - 10, 7, 21);
            g.fillRect(hx - 10, hy - 3, 21, 7);
        }
        if (t < 6) {
            g.setColor(new Color(255, 230, 150, 170 - t * 28));
            g.fillRect(-10, 0, 720, 450);
        }
    }

    private static final Image ORIHIME = SpriteLoader.load("assets/heroes/Orihime.png");

    // calm close-up with gold bars and the two fairies, t goes 0 to 17
    private static void drawSotenScene(Graphics g, int t) {
        g.setColor(new Color(45, 25, 30));
        g.fillRect(-10, 0, 720, 450);

        for (int i = 0; i < 30; i++) { // light drifting upward
            int px = (i * 97) % 700;
            int py = 400 - (t * 7 + i * 53) % 350;
            int size = 3 + i % 3 * 2;
            g.setColor(new Color(255, 215, 110, 80 + i % 4 * 40));
            g.fillRect(px, py, size, size);
        }

        if (ORIHIME != null) { // the camera slowly moves closer
            int left = 30 - t, top = 80 - t;
            g.drawImage(ORIHIME, left, top, left + 384 + t * 2, top + 240 + t,
                    0, 0, 48, 30, null);
        }

        for (int back = 4; back >= 0; back--) { // fairies cross from both sides
            int x = (t - back) * 42;
            int wave = (int) (Math.sin((t - back) * 0.5) * 20);
            drawFairy(g, x, 105 + wave, back, t);
            drawFairy(g, 700 - x, 370 - wave, back, t);
        }

        if (t >= 6) { // the name fades in, no shake
            int alpha = Math.min(255, (t - 5) * 40);
            g.setFont(new Font("Arial", Font.BOLD, 34));
            int tx = 540 - g.getFontMetrics().stringWidth("SOTEN KISSHUN") / 2;
            g.setColor(new Color(230, 140, 30, alpha));
            g.drawString("SOTEN KISSHUN", tx + 3, 363);
            g.setColor(new Color(255, 255, 255, alpha));
            g.drawString("SOTEN KISSHUN", tx, 360);
        }

        int bar = Math.min(45, (t + 1) * 15); // gold-edged bars slide in
        g.setColor(Color.BLACK);
        g.fillRect(-10, 0, 720, bar);
        g.fillRect(-10, 450 - bar, 720, bar);
        g.setColor(new Color(255, 200, 70));
        g.fillRect(-10, bar, 720, 4);
        g.fillRect(-10, 446 - bar, 720, 4);

        if (t >= 16) { // soft flash on the way out
            g.setColor(new Color(255, 240, 200, 130));
            g.fillRect(-10, 0, 720, 450);
        }
    }

    // a glowing orb with flapping wings, back > 0 draws a smaller trail dot
    private static void drawFairy(Graphics g, int x, int y, int back, int age) {
        if (back > 0) {
            g.setColor(new Color(255, 210, 80, 200 - back * 40));
            g.fillOval(x - 6 + back, y - 6 + back, 12 - back * 2, 12 - back * 2);
            return;
        }
        int flap = age % 4 < 2 ? 6 : 0;
        g.setColor(new Color(255, 245, 230));
        g.fillPolygon(new int[]{x - 4, x - 22, x - 14}, new int[]{y, y - 16 + flap, y + 4}, 3);
        g.fillPolygon(new int[]{x + 4, x + 22, x + 14}, new int[]{y, y - 16 + flap, y + 4}, 3);
        drawOrb(g, x, y, new Color(255, 180, 30));
    }

    // Gojo: a Blue orb and a Red orb spiral together
    private static void drawMerge(Graphics g, int x, int y, int age) {
        if (age > 20) return;
        int far = 60 - age * 3; // gets closer every tick
        double angle = age * 0.35;
        int dx = (int) (Math.cos(angle) * far), dy = (int) (Math.sin(angle) * far);
        drawOrb(g, x + dx, y + dy, new Color(40, 150, 255));
        drawOrb(g, x - dx, y - dy, new Color(255, 50, 80));
    }

    private static void drawOrb(Graphics g, int x, int y, Color color) {
        g.setColor(color);
        g.fillOval(x - 10, y - 10, 20, 20);
        g.setColor(Color.WHITE);
        g.fillOval(x - 4, y - 4, 8, 8);
    }

    // Gojo: a shrinking black hole where the enemy was "erased"
    private static void drawVoid(Graphics g, Unit e, int t) {
        int r = 34 - t * 2;
        if (r <= 0) return;
        int x = e.getX() + 30;
        int y = e.getY() + 60 - e.getSpriteHeight() / 2;
        g.setColor(new Color(200, 60, 255));
        g.fillOval(x - r - 4, y - r - 4, (r + 4) * 2, (r + 4) * 2);
        g.setColor(Color.BLACK);
        g.fillOval(x - r, y - r, r * 2, r * 2);
    }

    // Naruto: wind blades spin around the orb, then burst into a dome
    private static void drawWindBlades(Graphics g, int x, int y, Unit target, int age) {
        int endX = target.getX() + 30;
        int endY = target.getY() + 60 - target.getSpriteHeight() / 2;
        g.setColor(new Color(200, 245, 255, 210));

        if (age < HIT) {
            double done = Math.max(0, (age - 20) / (double) (HIT - 20));
            int cx = x + (int) ((endX - x) * done), cy = y + (int) ((endY - y) * done);
            drawBlades(g, cx, cy, Math.min(34, 10 + age * 2), age * 0.7);
            return;
        }

        int t = age - HIT;
        drawBlades(g, endX, endY, 60 - t * 2, age * 0.7);
        int r = 20 + t * 5; // the dome grows
        g.setColor(new Color(150, 220, 255, Math.max(0, 220 - t * 14)));
        g.drawOval(endX - r, endY - r, r * 2, r * 2);
        g.drawOval(endX - r + 4, endY - r + 4, r * 2 - 8, r * 2 - 8);
        for (int i = 0; i < 10; i++) { // tiny cuts inside the dome
            double angle = i * 2.4 + t;
            int far = (i * 17 + t * 7) % r;
            int px = endX + (int) (Math.cos(angle) * far), py = endY + (int) (Math.sin(angle) * far);
            g.drawLine(px - 5, py + 3, px + 5, py - 3);
        }
    }

    private static void drawBlades(Graphics g, int x, int y, int size, double spin) {
        if (size <= 0) return;
        for (int i = 0; i < 4; i++) {
            double a = spin + i * Math.PI / 2;
            g.fillPolygon(
                    new int[]{x, x + (int) (Math.cos(a) * size), x + (int) (Math.cos(a + 0.6) * size / 2)},
                    new int[]{y, y + (int) (Math.sin(a) * size), y + (int) (Math.sin(a + 0.6) * size / 2)}, 3);
        }
    }

    // Goku: lightning while charging, shockwave rings when the beam hits
    private static void drawKi(Graphics g, int x, int y, List<? extends Unit> enemies, int age) {
        if (age <= 20) {
            g.setColor(new Color(180, 240, 255));
            for (int i = 0; i < 4; i++) {
                double a = i * Math.PI / 2 + (age / 2) * 1.3; // jumps every 2 ticks
                int midX = x + (int) (Math.cos(a) * 22), midY = y + (int) (Math.sin(a) * 22);
                g.drawLine(x, y, midX, midY);
                g.drawLine(midX, midY, x + (int) (Math.cos(a + 0.4) * 40), y + (int) (Math.sin(a + 0.4) * 40));
            }
            return;
        }
        int t = age - HIT;
        if (t < 0) return;
        g.setColor(new Color(180, 240, 255, Math.max(0, 230 - t * 15)));
        for (Unit e : enemies) {
            int cx = e.getX() + 30;
            int cy = e.getY() + 60 - e.getSpriteHeight() / 2;
            for (int ring = 0; ring < 2; ring++) {
                int r = 15 + t * 8 - ring * 18;
                if (r > 0) g.drawOval(cx - r, cy - r / 2, r * 2, r);
            }
        }
    }

    // charge at the hero, fly to the enemies, then play the hit frames there
    private static void drawThrown(Graphics g, Effect fx, int x, int y,
                                   List<? extends Unit> enemies, int age) {
        int endX = 0, endY = 0;
        for (Unit e : enemies) {
            endX += e.getX() + 30;
            endY += e.getY() + 60 - e.getSpriteHeight() / 2;
        }
        endX /= enemies.size();
        endY /= enemies.size();

        if (age <= 20) {
            drawCharge(g, fx, x, y, age);
            drawFrame(g, fx, Math.min(2, age / 7), x, y);
        } else if (age < HIT) {
            double done = (age - 20) / (double) (HIT - 20); // 0 to 1
            // two faded copies behind, then the real one
            for (int back = 2; back >= 0; back--) {
                double at = Math.max(0, done - back * 0.12);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f - back * 0.35f));
                drawFrame(g2, fx, 3, x + (int) ((endX - x) * at), y + (int) ((endY - y) * at));
                g2.dispose();
            }
        } else {
            int frame = Math.min(fx.frames.length - 1, 4 + (age - HIT) / 10);
            drawFrame(g, fx, frame, endX, endY);
        }
    }

    // charge at the hero, then stretch a beam through the enemies
    private static void drawBeam(Graphics g, Effect fx, int x, int y,
                                 List<? extends Unit> enemies, int age) {
        if (age <= 20) {
            drawCharge(g, fx, x, y, age);
            drawFrame(g, fx, Math.min(2, age / 7), x, y);
            return;
        }
        int endX = 0, endY = 0;
        for (Unit e : enemies) {
            endX += e.getX() + 30;
            endY += e.getY() + 60 - e.getSpriteHeight() / 2;
        }
        endX /= enemies.size();
        endY /= enemies.size();
        int length = (int) Math.hypot(endX - x, endY - y) + 100;

        int frame = age < HIT ? 3 : age <= 42 ? 4 : 5;
        if (frame == 3) length = length * (age - 20) / (HIT - 20); // grows outward
        int[] f = fx.frames[frame];
        int half = (f[3] - f[1]) * 2;                      // 3x size
        if (frame == 4 && age % 4 < 2) half += 8;          // the full beam pulses

        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.rotate(Math.atan2(endY - y, endX - x));
        // left part = round source, the rest is stretched to reach the enemies
        g2.drawImage(fx.sheet, -33, -half, 33, half, f[0], f[1], f[0] + 22, f[3], null);
        int tip = frame == 4 ? 22 : 0; // the full beam keeps its round end unstretched
        int end = Math.max(34, length);
        g2.drawImage(fx.sheet, 33, -half, end, half, f[0] + 22, f[1], f[2] - tip, f[3], null);
        if (tip > 0) {
            g2.drawImage(fx.sheet, end, -half, end + tip * 3, half, f[2] - tip, f[1], f[2], f[3], null);
        }
        g2.dispose();
    }

    // Sukuna only: two quick warning cuts, then the whole screen splits
    private static void drawWorldCut(Graphics g, Unit target, int age) {
        int x = target.getX() + 30;
        int y = target.getY() + 60 - target.getSpriteHeight() / 2;

        if (age >= 22 && age < HIT) {
            drawCut(g, x, y, 60, -0.8, 4, Color.RED);
            if (age >= 27) drawCut(g, x, y, 60, 0.8, 4, Color.RED);
        }

        int t = age - HIT;
        if (t < 0) return;
        // opens fast, then slowly closes
        int width = t < 4 ? 8 + t * 7 : Math.max(2, 29 - (t - 4) * 2);
        drawCut(g, x, y, 900, -0.35, width, new Color(220, 0, 30));
    }

    // a black slice with a colored edge and a white edge, centered on (x, y)
    private static void drawCut(Graphics g, int x, int y, int half, double angle, int width,
                                Color edge) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.rotate(angle);
        g2.setColor(edge);
        g2.fillPolygon(new int[]{-half, 0, half, 0}, new int[]{0, -width, 0, width}, 4);
        g2.setColor(Color.WHITE);
        g2.fillPolygon(new int[]{-half, 0, half, 0}, new int[]{0, -width * 2 / 3, 0, width * 2 / 3}, 4);
        g2.setColor(Color.BLACK);
        g2.fillPolygon(new int[]{-half, 0, half, 0}, new int[]{0, -width / 3, 0, width / 3}, 4);
        g2.dispose();
    }

    // colored squares get pulled into the hero's attack
    private static void drawCharge(Graphics g, Effect fx, int x, int y, int age) {
        for (int i = 0; i < 16; i++) {
            double angle = i * Math.PI / 8 + age * 0.05;
            int far = 70 - (age * 4 + i * 11) % 60;
            g.setColor(i % 2 == 0 ? fx.first : fx.second);
            g.fillRect(x + (int) (Math.cos(angle) * far),
                    y + (int) (Math.sin(angle) * far), 5, 5);
        }
    }

    // draws one frame centered on (cx, cy), hit frames are bigger
    private static void drawFrame(Graphics g, Effect fx, int frame, int cx, int cy) {
        int[] f = fx.frames[frame];
        double scale = frame >= 4 ? 2.5 : 2;
        int w = (int) ((f[2] - f[0]) * scale / 2), h = (int) ((f[3] - f[1]) * scale / 2);
        g.drawImage(fx.sheet, cx - w, cy - h, cx + w, cy + h, f[0], f[1], f[2], f[3], null);
    }

    // Julius: a giant clock ticks, time freezes, then shatters
    private static void drawTimeStop(Graphics g, List<? extends Unit> enemies, int age) {
        if (age < 16) return;

        int cx = 0, cy = 0;
        for (Unit e : enemies) {
            cx += e.getX() + 30;
            cy += e.getY() + 60 - e.getSpriteHeight() / 2;
        }
        cx /= enemies.size();
        cy /= enemies.size();

        Color gold = new Color(255, 215, 90);
        Color cyan = new Color(150, 240, 255);

        if (age < 40) {
            int r = Math.min(100, (age - 16) * 9); // the clock grows
            for (int i = 0; i < 60; i++) {         // blocky rim
                double a = i * Math.PI / 30;
                g.setColor(i % 5 == 0 ? Color.WHITE : gold);
                int size = i % 5 == 0 ? 8 : 4;
                g.fillRect(cx + (int) (Math.cos(a) * r) - size / 2,
                        cy + (int) (Math.sin(a) * r) - size / 2, size, size);
            }
            int tick = Math.min(age, 28);          // hands stop at 28
            drawHand(g, cx, cy, r * 3 / 4, tick * 0.9, cyan);
            drawHand(g, cx, cy, r / 2, tick * 0.25, Color.WHITE);

            for (int i = 0; i < 24; i++) {         // sparks hang still when frozen
                int px = cx - 130 + (i * 67) % 260;
                int py = cy + 90 - (i * 41 + tick * 6) % 180;
                g.setColor(i % 2 == 0 ? gold : cyan);
                g.fillRect(px, py, 4 + i % 3, 4 + i % 3);
            }
            return;
        }

        // time resumes: the clock breaks into falling shards
        int t = age - 40;
        int alpha = Math.max(0, 255 - t * 30);
        for (int i = 0; i < 20; i++) {
            double a = i * Math.PI / 10;
            int far = 100 + t * (8 + i % 3 * 4);
            int px = cx + (int) (Math.cos(a) * far);
            int py = cy + (int) (Math.sin(a) * far) + t * t; // gravity
            g.setColor(i % 2 == 0 ? new Color(255, 215, 90, alpha)
                                  : new Color(150, 240, 255, alpha));
            g.fillPolygon(new int[]{px, px + 14, px + 4}, new int[]{py - 10, py, py + 12}, 3);
        }
        int r = 40 + t * 22; // shockwave ring
        g.setColor(new Color(255, 255, 255, alpha));
        g.drawOval(cx - r, cy - r, r * 2, r * 2);
        g.drawOval(cx - r + 3, cy - r + 3, r * 2 - 6, r * 2 - 6);
    }

    // one clock hand made of square pixels
    private static void drawHand(Graphics g, int x, int y, int length, double angle, Color color) {
        g.setColor(color);
        for (int d = 0; d < length; d += 4) {
            g.fillRect(x + (int) (Math.cos(angle) * d) - 3,
                    y + (int) (Math.sin(angle) * d) - 3, 6, 6);
        }
    }


    // Broly: the ground cracks, a tiny orb swells into a meteor, then everything blows up
    private static void drawGigantic(Graphics g, Effect fx, int x, int y,
                                     List<? extends Unit> enemies, int age) {
        int endX = 0, endY = 0;
        for (Unit e : enemies) {
            endX += e.getX() + 30;
            endY += e.getY() + 60 - e.getSpriteHeight() / 2;
        }
        endX /= enemies.size();
        endY /= enemies.size();
        int floor = y + 45;
        Color lime = new Color(130, 255, 60);

        if (age < HIT) {
            drawCracks(g, x - 50, floor, Math.min(130, age * 7), lime);
            for (int i = 0; i < 20; i++) { // aura flames around Broly
                int rise = (age * 9 + i * 23) % 110;
                int px = x - 90 + (i * 31) % 80;
                g.setColor(i % 4 == 0 ? Color.WHITE : lime);
                g.fillRect(px, floor - rise, 5, 16 - rise / 10);
            }
        }

        if (age < 14) {          // spark, then orb
            drawScaled(g, fx, age < 7 ? 0 : 1, x, y, 1.5);
        } else if (age < 22) {   // power builds
            drawCharge(g, fx, x, y, age);
            drawScaled(g, fx, 2, x, y - (age - 14) * 4, 1.5);
        } else if (age < HIT) {  // tiny orb that keeps swelling as it flies
            double done = (age - 22) / (double) (HIT - 22);
            drawScaled(g, fx, 3, x + (int) ((endX - x) * done),
                    y - 30 + (int) ((endY - y + 30) * done), 0.4 + done * done * 2);
        } else {
            int t = age - HIT;
            drawCracks(g, endX, floor, 60 + t * 25, lime);

            int r = 40 + t * 24;              // green dome of energy
            int alpha = Math.max(0, 180 - t * 12);
            g.setColor(new Color(60, 220, 40, alpha));
            g.fillArc(endX - r, floor - r, r * 2, r * 2, 0, 180);
            g.setColor(new Color(220, 255, 180, alpha));
            g.drawArc(endX - r, floor - r, r * 2, r * 2, 0, 180);

            drawScaled(g, fx, t < 8 ? 4 : 5, endX, endY, 2 + Math.min(t, 6) * 0.15);

            for (int i = 0; i < 18; i++) {    // rocks fly up, then fall
                int px = endX + ((i * 47) % 36 - 18) * t;
                int py = floor - t * (14 + i % 5 * 4) + t * t;
                int size = 7 + i % 3 * 5;
                g.setColor(new Color(70, 95, 85));
                g.fillRect(px, py, size, size);
                g.setColor(new Color(130, 160, 140)); // lit corner
                g.fillRect(px, py, size / 2, size / 2);
            }
            drawImpact(g, fx, enemies, t);
        }
    }

    // jagged glowing cracks spreading along the floor
    private static void drawCracks(Graphics g, int x, int y, int reach, Color glow) {
        for (int i = 0; i < 6; i++) {
            int way = i % 2 == 0 ? 1 : -1;
            int px = x, py = y;
            for (int d = 20; d <= reach; d += 20) {
                int nx = x + way * d;
                int ny = y + (i / 2 - 1) * d / 5 + (d / 20 % 2 == 0 ? 7 : -7);
                g.setColor(Color.BLACK);
                g.drawLine(px, py + 3, nx, ny + 3);
                g.setColor(glow);
                g.drawLine(px, py, nx, ny);
                g.drawLine(px, py + 1, nx, ny + 1);
                px = nx;
                py = ny;
            }
        }
    }

    // one sprite frame centered on (cx, cy) at any size
    private static void drawScaled(Graphics g, Effect fx, int frame, int cx, int cy, double scale) {
        int[] f = fx.frames[frame];
        int w = (int) ((f[2] - f[0]) * scale / 2), h = (int) ((f[3] - f[1]) * scale / 2);
        g.drawImage(fx.sheet, cx - w, cy - h, cx + w, cy + h, f[0], f[1], f[2], f[3], null);
    }

    // extra screen shake: a rumble while Broly charges, a hard quake on impact
    public static int shake(Unit caster, int age) {
        if (caster == null || !caster.getName().equals("Broly")) return 0;
        int power = 0;
        if (age < 22) power = 3;
        if (age >= HIT && age < HIT + 12) power = HIT + 12 - age;
        return age % 2 == 0 ? power : -power;
    }

    // particles and color flash, used by every effect
    private static void drawImpact(Graphics g, Effect fx, List<? extends Unit> enemies, int t) {
        // particles bursting out of each enemy
        for (Unit e : enemies) {
            int cx = e.getX() + 30;
            int cy = e.getY() + 60 - e.getSpriteHeight() / 2;
            int size = Math.max(2, 9 - t / 2); // shrinks over time
            for (int i = 0; i < 12; i++) {
                double angle = i * Math.PI / 6;
                int far = t * (i % 2 == 0 ? 6 : 4);
                g.setColor(i % 3 == 0 ? Color.WHITE : fx.main);
                g.fillRect(cx + (int) (Math.cos(angle) * far),
                        cy + (int) (Math.sin(angle) * far), size, size);
            }
        }

        // color flash: white first, then purple, fading out
        if (t < 8) {
            Color c = t < 2 ? Color.WHITE : fx.main;
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 190 - t * 23));
            g.fillRect(-10, 0, 720, 450);
        }
    }
}