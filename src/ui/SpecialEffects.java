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

        // Divine and Secret: one picture each, animated in code, longer
        add("Jinwoo", "jinwoo.png", Color.WHITE,
                new Color(150, 60, 255), new Color(150, 60, 255));
        add("Orihime", "orihime.png", Color.WHITE,
                new Color(255, 200, 70), new Color(255, 200, 70));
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

    public static void draw(Graphics g, Unit caster, List<? extends Unit> enemies, int age) {
        if (caster == null || enemies.isEmpty()) return;
        Effect fx = EFFECTS.get(caster.getName());
        if (fx == null) return;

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

        if (fx.frames != null) {
            if (fx.beam) drawBeam(g, fx, x, y, enemies, age);
            else drawThrown(g, fx, x, y, enemies, age);
            if (age >= HIT) drawImpact(g, fx, enemies, age - HIT);
            switch (caster.getName()) {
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

    // Jinwoo: shadow pools, army rises, charges, cross slash, eruption (hit at 64)
    private static void drawArise(Graphics g, Effect fx, int x, int y, Unit target, int age) {
        if (shadow == null) shadow = toShadow(fx.sheet);
        int tx = target.getX() + 30;
        int ty = target.getY() + 60 - target.getSpriteHeight() / 2;
        // where each shadow soldier stands: x, y of the feet
        int[][] spots = {{70, 300}, {170, 250}, {120, 400}, {330, 400}};

        if (age >= 12 && age < 64) {
            g.setColor(new Color(0, 0, 0, 140));
            g.fillRect(-10, 0, 720, 450);
        }

        if (age < 40) {
            int grow = Math.min(60, age * 5);
            for (int[] s : spots) drawPool(g, s[0], s[1], grow);
            drawPool(g, x - 40, y + 85, grow * 2);
            for (int i = 0; i < spots.length; i++) { // soldiers rise one after another
                drawRising(g, shadow, spots[i][0], spots[i][1], 1.3, age - 18 - i * 3);
            }
            drawRising(g, fx.sheet, x - 40, y + 85, 2.4, age - 10); // the commander
            if (age >= 26) {
                g.setFont(new Font("Arial", Font.BOLD, 60));
                g.setColor(new Color(150, 60, 255));
                g.drawString("ARISE", 254, 104);
                g.setColor(Color.WHITE);
                g.drawString("ARISE", 250, 100);
            }
        } else if (age < 56) {
            double done = (age - 40) / 16.0;
            for (int[] s : spots) {
                drawDash(g, shadow, s[0], s[1], tx - 40, ty + 50, done, 1.3);
            }
            drawDash(g, fx.sheet, x - 40, y + 85, tx - 50, ty + 80, done, 2.4);
        } else if (age < 64) {
            drawFeet(g, fx.sheet, tx - 50, ty + 80, 2.4);
            Color purple = new Color(150, 60, 255);
            drawCut(g, tx, ty, 200, -0.6, 4 + (age - 56) * 3, purple);
            if (age >= 59) drawCut(g, tx, ty, 200, 0.6, 4 + (age - 59) * 4, purple);
        } else {
            int t = age - 64;
            for (int i = -4; i <= 4; i++) { // shadow spikes shoot up
                int tall = Math.max(0, (260 - Math.abs(i) * 45) * Math.min(t + 2, 6) / 6 - t * 6);
                int bx = tx + i * 30, base = ty + 60;
                g.setColor(i % 2 == 0 ? new Color(120, 40, 220) : new Color(40, 10, 80));
                g.fillPolygon(new int[]{bx - 19, bx + i * 12, bx + 19},
                        new int[]{base, base - tall, base}, 3);
            }
            drawImpact(g, fx, Collections.singletonList(target), t);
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

    // slides toward the enemy with two faded copies behind
    private static void drawDash(Graphics g, Image img, int x, int y, int toX, int toY,
                                 double done, double scale) {
        for (int back = 2; back >= 0; back--) {
            double at = Math.max(0, done - back * 0.12);
            at = at * at; // starts slow, ends fast
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f - back * 0.35f));
            drawFeet(g2, img, x + (int) ((toX - x) * at), y + (int) ((toY - y) * at), scale);
            g2.dispose();
        }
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

        if (age >= 32 && age < 72) { // the dome grows, stays, then fades
            double grow = Math.min(1, (age - 31) / 8.0);
            float alpha = age < 64 ? 0.55f : 0.55f * (72 - age) / 8;
            int w = (int) (320 * grow), h = (int) (230 * grow);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.drawImage(fx.sheet, cx - w / 2, cy + 115 - h, w, h, null);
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
                int r = 10 + t * 5 - ring * 12;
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
        int half = (f[3] - f[1]) * 3 / 2;                  // 3x size
        if (frame == 4 && age % 4 < 2) half += 6;          // the full beam pulses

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