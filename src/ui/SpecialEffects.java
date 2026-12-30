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
    private static final int YUJI_SCENE = 20; // length of Yuji's cutscene
    private static final int ANOS_HIT = 88;   // tick when reason breaks

    private static class Effect {
        Image sheet;
        Color first, second, main;
        int[][] frames; // null = beam sheet like Gojo's
        boolean beam;   // true = the flying part stretches into a beam
        int cap = 22;    // width of the round end inside the PNG (beam sheets)
        int release = 20; // tick when the beam starts shooting, higher = faster beam
        double zoom = 1; // below 1 for sheets drawn bigger than Goku's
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
        add("Vegeta", "vegeta.png", Color.WHITE,
            new Color(255, 225, 40), new Color(255, 205, 30), new int[][] {
            {1, 0, 19, 19}, {1, 20, 31, 38}, {1, 39, 29, 64},        // charge
            {1, 65, 41, 83},                                          // beam starting
            {1, 85, 124, 104}, {0, 105, 103, 124}                    // full beam, fade
        });
        if (EFFECTS.containsKey("Vegeta")) {
            Effect vegeta = EFFECTS.get("Vegeta");
            vegeta.beam = true;
            vegeta.cap = 18;
            vegeta.release = 28; // reaches the enemies in 4 ticks
        }
        add("Saitama", "saitama.png", Color.WHITE,
            new Color(255, 205, 40), new Color(255, 190, 30), new int[][] {
            {0, 23, 28, 58}, {30, 16, 68, 64}, {69, 23, 115, 55},    // spark, fist, rush
            {115, 0, 160, 77},                                        // cone
            {161, 2, 209, 80}, {209, 8, 252, 68}                      // impact, dust
        });
        add("Ichigo", "ichigo.png", Color.WHITE,
            new Color(230, 20, 40), new Color(220, 10, 30), new int[][] {
            {2, 0, 20, 12}, {0, 14, 28, 30}, {2, 31, 14, 54},         // charge
            {2, 55, 39, 76},                                          // flying
            {2, 76, 53, 103}, {1, 105, 43, 123}                       // impact, shards
        });
        add("Jotaro", "jotaro.png", Color.WHITE,
            new Color(190, 90, 255), new Color(140, 40, 220), new int[][] {
            {0, 0, 50, 24}, {1, 28, 53, 80},                          // charge
            {4, 84, 73, 106}, {4, 111, 122, 155},                     // one fist, barrage
            {2, 156, 145, 207}, {1, 209, 106, 245}                    // finisher, sparks
        });
        add("Queen", "queen.png", Color.WHITE,
            new Color(60, 255, 60), new Color(40, 220, 40), new int[][] {
            {8, 0, 26, 10}, {7, 11, 26, 25}, {9, 25, 25, 43},         // rocks, ring forms
            {9, 43, 25, 64},                                          // ring glows
            {0, 64, 34, 84}, {4, 85, 27, 101}                         // flare, shatter
        });
        add("King", "king.png", Color.WHITE,
            new Color(255, 120, 20), new Color(255, 100, 20), new int[][] {
            {25, 0, 113, 36}, {24, 38, 115, 78}, {0, 77, 141, 123},    // smoke, swirl, phoenix
            {3, 118, 118, 181}, {1, 177, 138, 217}, {3, 219, 139, 252} // dive, ring, embers
        });
        // Divine and Secret: one picture each, animated in code, longer
        add("Broly", "broly.png", Color.WHITE,
            new Color(130, 255, 60), new Color(80, 230, 50), new int[][] {
            {56, 0, 94, 35}, {38, 46, 112, 94}, {22, 106, 126, 178},  // charge
            {11, 190, 135, 235},                                      // flying
            {0, 244, 146, 327}, {7, 332, 147, 388}                    // explosion, debris
        });

        add("Rimuru", "rimuru.png", Color.WHITE,
             new Color(150, 60, 230), new Color(150, 60, 230));
        if (EFFECTS.containsKey("Rimuru")) EFFECTS.get("Rimuru").ticks = RimuruEffect.TICKS;

        // Makima: the chains are drawn in code, the seal, rings and bursts come from her sheet
        Effect makima = new Effect();
        makima.main = new Color(220, 20, 50);
        makima.sheet = SpriteLoader.load("assets/effects/makima.png");
        makima.frames = new int[][] {
            {34, 0, 80, 35}, {13, 40, 116, 77},      // seal, chain burst
            {8, 80, 124, 115}, {3, 121, 124, 162},   // ring, glowing ring
            {0, 166, 124, 209}, {1, 211, 120, 250}   // heal burst, broken links
        };
        EFFECTS.put("Makima", makima);

        // Itachi: 6 flame pictures (24x32 each) and 2 crows under them
        add("Itachi", "itachi.png", Color.WHITE,
                new Color(230, 25, 45), new Color(230, 25, 45));

        // Luffy: drawn fully in code
        Effect luffy = new Effect();
        luffy.main = new Color(255, 80, 110);
        EFFECTS.put("Luffy", luffy);

        add("Jinwoo", "jinwoo.png", Color.WHITE,
                new Color(150, 60, 255), new Color(150, 60, 255));

        add("Orihime", "orihime.png", Color.WHITE,
                new Color(255, 200, 70), new Color(255, 200, 70));

        add("Frieren", "frieren.png", Color.WHITE,
                new Color(90, 190, 255), new Color(90, 190, 255));
        if (EFFECTS.containsKey("Frieren")) EFFECTS.get("Frieren").ticks = FrierenEffect.TICKS;


        add("Escanor", "escanor.png", Color.WHITE,
                new Color(255, 130, 20), new Color(255, 130, 20));
        if (EFFECTS.containsKey("Escanor")) EFFECTS.get("Escanor").ticks = EscanorEffect.TICKS;

        // Yuji: spark, slashes, cross, crescent, crescent burst, pieces
        add("Yuji", "yuji.png", Color.WHITE,
            new Color(255, 40, 50), new Color(220, 10, 30), new int[][] {
            {0, 7, 25, 45}, {33, 4, 65, 51}, {70, 2, 102, 50},
            {104, 0, 139, 53}, {141, 1, 178, 53}, {181, 5, 207, 50}
        });

        if (EFFECTS.containsKey("Yuji")) EFFECTS.get("Yuji").ticks = YujiEffect.TICKS;

        // Anos: anos.png is the Venuzdonoa sword
        add("Anos", "anos.png", Color.WHITE,
                new Color(170, 60, 255), new Color(170, 60, 255));
        if (EFFECTS.containsKey("Anos")) EFFECTS.get("Anos").ticks = ANOS_HIT + 16;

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
        if (caster != null && caster.getName().equals("Anos")) { // the world stops
            return age < 20 || age >= ANOS_HIT ? 0 : Math.min(1f, (age - 19) / 6f);
        }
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
            JinwooEffect.draw(g, caster, enemies, age);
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


        if (caster.getName().equals("Saitama")) {
            Unit target = enemies.get(0); // he already flash stepped in front of it
            drawSeriousPunch(g, fx, target.getX() + 10, target.getY() + 15, enemies, age);
            return;
        }

        if (caster.getName().equals("Ichigo")) {
            drawGetsuga(g, fx, x, y, enemies, age);
            return;
        }

        if (caster.getName().equals("Jotaro")) {
            drawOraRush(g, fx, x, y, enemies, age);
            return;
        }

        if (caster.getName().equals("Queen")) {
            drawQueenGuard(g, caster, age);
            return;
        }

        if (caster.getName().equals("Makima")) { // the targets are your heroes
            drawContract(g, fx, caster, enemies, age);
            return;
        }

        if (caster.getName().equals("Itachi")) {
            drawAmaterasu(g, fx, x, y, enemies, age);
            return;
        }

        if (caster.getName().equals("Luffy")) {
            drawSecondGear(g, caster, age);
            return;
        }

        if (caster.getName().equals("King")) {
            drawDragon(g, fx, caster, enemies.get(0), age);
            return;
        }

        if (caster.getName().equals("Anos")) {
            drawVenuzdonoa(g, fx, caster, enemies, age);
            return;
        }
        
        if (caster.getName().equals("Frieren")) {
            FrierenEffect.draw(g, caster, enemies, age);
            return;
        }

        if (caster.getName().equals("Escanor")) {
            EscanorEffect.draw(g, caster, enemies, age);
            return;
        }

        if (caster.getName().equals("Rimuru")) {
            RimuruEffect.draw(g, caster, enemies, age);
            return;
        }

        if (caster.getName().equals("Yuji")) {
            YujiEffect.draw(g, caster, enemies, age);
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
                case "Goku":   drawKi(g, x, y, enemies, age, new Color(180, 240, 255), fx.release); break;
                case "Vegeta": drawKi(g, x, y, enemies, age, new Color(255, 240, 120), fx.release); break;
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
            g.setFont(util.GameFont.of( Font.BOLD, size));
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
            g.setFont(util.GameFont.of( Font.BOLD, 34));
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
    private static void drawKi(Graphics g, int x, int y, List<? extends Unit> enemies, int age,
                               Color color, int release) {
        if (age <= release) {
            g.setColor(color);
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
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(),
                Math.max(0, 230 - t * 15)));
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
        if (age <= fx.release) {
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
        if (frame == 3) length = length * (age - fx.release) / (HIT - fx.release); // grows outward
        int[] f = fx.frames[frame];
        int half = (int) ((f[3] - f[1]) * 2 * fx.zoom);
        if (frame == 4 && age % 4 < 2) half += 8;          // the full beam pulses

        // half the drawn width of the round end; other sheets keep it round
        int r = fx.cap == 22 ? 33 : half;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.rotate(Math.atan2(endY - y, endX - x));
        // left part = round source, the rest is stretched to reach the enemies
        g2.drawImage(fx.sheet, -r, -half, r, half, f[0], f[1], f[0] + fx.cap, f[3], null);
        int tip = frame == 4 ? fx.cap : 0; // the full beam keeps its round end unstretched
        int end = Math.max(r + 1, length);
        g2.drawImage(fx.sheet, r, -half, end, half, f[0] + fx.cap, f[1], f[2] - tip, f[3], null);
        if (tip > 0) {
            g2.drawImage(fx.sheet, end, -half, end + r * 2, half, f[2] - tip, f[1], f[2], f[3], null);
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
    private static final Image KING = SpriteLoader.load("assets/heroes/King.png");

    // King: Lunarian flame wings burst out, then he sends a fire dragon at one enemy
    private static void drawDragon(Graphics g, Effect fx, Unit king, Unit target, int age) {
        int kx = king.getX() + 30, ky = king.getY() + 15; // middle of King
        int tx = target.getX() + 30;
        int ty = target.getY() + 60 - target.getSpriteHeight() / 2;

        // signature hit: orange screen, black shapes
        if (age >= HIT && age < HIT + 4) {
            g.setColor(age < HIT + 1 ? Color.WHITE : new Color(255, 120, 20));
            g.fillRect(-20, 0, 740, 450);
            drawFrame(g, fx, 4, tx, ty + 10);
            drawSilhouette(g, KING, king);
            drawSilhouette(g, SpriteLoader.load(target.getSpriteFolder() + target.getName() + ".png"), target);
            return;
        }

        g.setColor(new Color(60, 0, 0, 90)); // red heat over the dark
        g.fillRect(-20, 0, 740, 450);
        for (int i = 0; i < 40; i++) { // pointed flames along the bottom
            int tall = 25 + (i * 29 % 40) + (int) (Math.sin(age * 0.7 + i * 2.3) * 14);
            drawFlame(g, i * 19, 452, 30, tall, new Color(190, 30, 0, 170));
            drawFlame(g, i * 19 + 5, 452, 18, tall * 2 / 3, new Color(255, 120, 0, 200));
            drawFlame(g, i * 19 + 9, 452, 8, tall / 3, new Color(255, 220, 70, 220));
        }

        // wings burst out from tick 6, fold away after the hit
        double open = Math.max(0, Math.min(1, (age - 5) / 6.0));
        if (age > 40) open *= (48 - age) / 8.0;
        if (open > 0) {
            drawWing(g, kx - 8, ky - 8, -1, open, age);
            drawWing(g, kx + 2, ky - 8, 1, open * 0.75, age); // front wing is smaller
        } else if (age < 6) {
            drawCharge(g, fx, kx, ky, age);
        }
        if (age >= 6 && age < 14) { // shockwave ring as the wings open
            int r = (age - 5) * 22;
            g.setColor(new Color(255, 170, 40, 230 - (age - 6) * 28));
            for (int i = 0; i < 4; i++) g.drawOval(kx - r - i, ky - r / 2 - i, (r + i) * 2, r + i * 2);
        }

        // redraw King in front of his wings
        int h = king.getSpriteHeight();
        int w = KING.getWidth(null) * h / KING.getHeight(null);
        g.drawImage(KING, kx - w / 2, king.getY() + 60 - h, w, h, null);

        if (age >= 14 && age < 22) { // dragon rises
            drawFrame(g, fx, 2, kx + 30, ky - 70 - (age - 14) * 5);
        } else if (age >= 22 && age < HIT) { // dive, with two faded copies
            double done = (age - 22) / (double) (HIT - 22);
            for (int back = 2; back >= 0; back--) {
                double at = Math.max(0, done - back * 0.15);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f - back * 0.35f));
                drawFrame(g2, fx, 3, kx + 30 + (int) ((tx - kx - 30) * at),
                        ky - 105 + (int) ((ty - ky + 105) * at));
                g2.dispose();
            }
        } else if (age >= HIT) { // explosion, then embers
            drawImpact(g, fx, Collections.singletonList(target), age - HIT);
            drawFrame(g, fx, age < HIT + 9 ? 4 : 5, tx, ty + 10);
        }

        for (int i = 0; i < 45; i++) { // embers floating up the whole screen
            int x = (i * 97 + age * (i % 3 - 1) * 3 + 700) % 700;
            int y = 440 - (i * 53 + age * (5 + i % 4 * 2)) % 420;
            int size = 2 + i % 4;
            drawBlock(g, x, y, size, size, i % 3 == 0 ? new Color(255, 230, 90) : new Color(255, 100, 20));
        }
    }

    // one wing: feathers of square flames, side -1 = left, 1 = right
    private static void drawWing(Graphics g, int x, int y, int side, double open, int age) {
        Color[] colors = {new Color(150, 10, 0), new Color(255, 90, 0), new Color(255, 220, 70)};
        for (int layer = 0; layer < 3; layer++) { // dark outside, bright inside
            for (int f = 0; f < 6; f++) {
                double length = (135 - f * 15) * open * (1 - layer * 0.2);
                for (int i = 0; i <= 12; i++) {
                    double p = i / 12.0;
                    double flicker = Math.sin(age * 0.9 + i * 0.8 + f) * 5 * p;
                    int px = x + side * (int) (p * length);
                    int py = y + (int) ((-75 + f * 24) * open * p - Math.sin(p * Math.PI) * 25 * open + flicker);
                    int size = (int) ((24 - layer * 7) * (1 - p)) + 3;
                    drawBlock(g, px, py, size, size, colors[layer]);
                }
            }
        }
    }

    private static void drawBlock(Graphics g, int cx, int cy, int w, int h, Color color) {
        g.setColor(color);
        g.fillRect(cx - w / 2, cy - h / 2, w, h);
    }

    // a flame made of stacked blocks, narrower toward the tip, leaning as it rises
    private static void drawFlame(Graphics g, int x, int base, int width, int tall, Color color) {
        g.setColor(color);
        for (int up = 0; up < tall; up += 5) {
            int w = width * (tall - up) / tall;
            g.fillRect(x - w / 2 + up / 6, base - up - 5, w, 5);
        }
    }

    private static void drawSilhouette(Graphics g, Image img, Unit u) {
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

    private static void drawFrame(Graphics g, Effect fx, int frame, int cx, int cy) {
        int[] f = fx.frames[frame];
        double scale = (frame >= 4 ? 2.5 : 2) * fx.zoom;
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

    // Saitama: silent pause, close-up, one punch that splits the sky
    private static void drawSeriousPunch(Graphics g, Effect fx, int x, int y,
                                         List<? extends Unit> enemies, int age) {
        int endX = 0, endY = 0;
        for (Unit e : enemies) {
            endX += e.getX() + 30;
            endY += e.getY() + 60 - e.getSpriteHeight() / 2;
        }
        endX /= enemies.size();
        endY /= enemies.size();

        if (age >= 8 && age < 22) {
            drawSeriousScene(g, age - 8);
            return;
        }

        if (age < HIT) {
            g.setColor(new Color(0, 0, 0, Math.min(160, age * 20)));
            g.fillRect(-20, -20, 740, 490);
            if (age < 8) return; // silent pause
            if (age < 27) {      // power gathers in the fist
                drawCharge(g, fx, x, y, age);
                for (int i = 0; i < 20; i++) { // gold embers rising around him
                    int rise = (age * 6 + i * 23) % 110;
                    g.setColor(i % 4 == 0 ? Color.WHITE : new Color(255, 190, 30));
                    g.fillRect(x - 60 + (i * 31) % 90, y + 45 - rise, 5, 12 - rise / 14);
                }
                drawScaled(g, fx, 0, x, y, age % 4 < 2 ? 2 : 1.6);
                drawScaled(g, fx, 1, x, y, 1.6);
            } else {             // the punch, with speed lines
                for (int i = 0; i < 24; i++) {
                    g.setColor(new Color(255, 255, 255, 80 + i % 4 * 40));
                    g.fillRect((i * 131 + age * 90) % 700, 40 + (i * 47) % 370, 80 + i % 3 * 40, 3);
                }
                drawScaled(g, fx, 2, x + (age - 27) * 12, y, 2.5);
            }
            return;
        }

        int t = age - HIT;
        if (t < 2) { // white flash with black shapes
            g.setColor(Color.WHITE);
            g.fillRect(-20, -20, 740, 490);
            drawSilhouette(g, SAITAMA, x - 40, y + 45, 90);
            for (Unit e : enemies) {
                drawSilhouette(g, SpriteLoader.load(e.getSpriteFolder() + e.getName() + ".png"), e);
            }
            return;
        }

        // the screen splits, like the other strong specials
        drawCut(g, endX, endY, 800, 0, Math.max(2, 30 - (t - 2) * 3), new Color(255, 190, 30));

        Graphics2D g2 = (Graphics2D) g.create();
        if (t < 7) {          // huge cone bursting past the enemies
            double scale = 4 + Math.min(t - 2, 3);
            drawScaled(g2, fx, 3, endX - 70 + (int) (45 * scale / 2), endY, scale);
        } else if (t < 11) {  // impact rings
            drawScaled(g2, fx, 4, endX + 20, endY, 4 + (t - 7) * 0.5);
        } else {              // dust drifts away and fades
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                    Math.max(0f, 1f - (t - 11) / 5f)));
            drawScaled(g2, fx, 5, endX + 40 + (t - 11) * 10, endY + 10, 4);
        }
        g2.dispose();

        for (int i = 0; i < 30; i++) { // debris flies up, then falls
            int u = t - 2;
            int px = endX + ((i * 47) % 40 - 20) * u;
            int py = endY + 45 - u * (10 + i % 5 * 4) + u * u;
            int size = 4 + i % 3 * 4;
            g.setColor(i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? new Color(255, 190, 30)
                    : new Color(120, 110, 115));
            g.fillRect(px, py, size, size);
        }
        for (int i = 0; i < 32; i++) { // ring of square sparks blasting outward
            double a = i * Math.PI / 16;
            int far = 30 + t * 26;
            int size = Math.max(3, 12 - t / 2);
            g.setColor(i % 2 == 0 ? Color.WHITE : new Color(255, 205, 40));
            g.fillRect(endX + (int) (Math.cos(a) * far), endY + (int) (Math.sin(a) * far * 0.7),
                    size, size);
        }
        drawImpact(g, fx, enemies, t);
    }

    // close-up: Saitama gets serious, t goes 0 to 13
    private static void drawSeriousScene(Graphics g, int t) {
        g.setColor(new Color(25, 8, 0));
        g.fillRect(-20, -20, 740, 490);
        for (int i = 0; i < 30; i++) { // gold speed lines
            int lx = 700 - (t * 70 + i * 131) % 900;
            g.setColor(new Color(255, 190, 30, 70 + i % 4 * 45));
            g.fillRect(lx, 50 + (i * 47) % 350, 90 + i % 5 * 30, 2 + i % 3);
        }
        if (SAITAMA != null) { // the camera moves closer
            int h = 300 + t * 6;
            int w = SAITAMA.getWidth(null) * h / SAITAMA.getHeight(null);
            g.drawImage(SAITAMA, 190 - w / 2, 390 - h + t * 3, w, h, null);
        }
        if (t >= 4) { // the words slam in, then shake
            int size = Math.max(60, 100 - (t - 4) * 16);
            int shake = t < 10 ? (t % 2 == 0 ? 6 : -6) : 0;
            g.setFont(util.GameFont.of(Font.BOLD, size));
            String[] words = {"SERIOUS", "PUNCH"};
            for (int i = 0; i < 2; i++) {
                int tx = 515 - g.getFontMetrics().stringWidth(words[i]) / 2 + shake;
                int ty = 205 + i * 75;
                g.setColor(new Color(220, 40, 20));
                g.drawString(words[i], tx + 5, ty + 5);
                g.setColor(new Color(255, 220, 60));
                g.drawString(words[i], tx, ty);
            }
        }
        int bar = Math.min(55, (t + 1) * 18);
        g.setColor(Color.BLACK);
        g.fillRect(-20, -20, 740, bar + 20);
        g.fillRect(-20, 450 - bar, 740, bar + 20);
        if (t == 4 || t >= 12) {
            g.setColor(new Color(255, 230, 170, 150));
            g.fillRect(-20, -20, 740, 490);
        }
    }

    private static final Image SAITAMA = SpriteLoader.load("assets/heroes/Saitama.png");

    // a black shape of a picture standing on (x, floor)
    private static void drawSilhouette(Graphics g, Image img, int x, int floor, int h) {
        if (img == null) return;
        int w = img.getWidth(null) * h / img.getHeight(null);
        g.drawImage(tint(img, Color.BLACK), x - w / 2, floor - h, w, h, null);
    }

    // Ichigo: charge the blade, then a huge crescent that grows as it flies
    private static void drawGetsuga(Graphics g, Effect fx, int x, int y,
                                    List<? extends Unit> enemies, int age) {
        int endX = 0, endY = 0;
        for (Unit e : enemies) {
            endX += e.getX() + 30;
            endY += e.getY() + 60 - e.getSpriteHeight() / 2;
        }
        endX /= enemies.size();
        endY /= enemies.size();

        if (age < 26) {
            drawCharge(g, fx, x, y, age);
            double scale = age >= 18 && age % 4 < 2 ? 3.6 : 3;
            drawScaled(g, fx, Math.min(2, age / 9), x, y, scale);
            return;
        }

        if (age < HIT) { // fast slash, with two faded copies behind
            double done = (age - 25) / (double) (HIT - 25);
            for (int back = 2; back >= 0; back--) {
                double at = Math.max(0, done - back * 0.18);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f - back * 0.35f));
                drawScaled(g2, fx, 3, x + (int) ((endX - x) * at), y + (int) ((endY - y) * at),
                        3 + at * 2);
                g2.dispose();
            }
            return;
        }

        int t = age - HIT;
        drawImpact(g, fx, enemies, t);
        if (t < 10) {
            drawScaled(g, fx, 4, endX, endY, 3.5 + Math.min(t, 4) * 0.4);
            drawCut(g, endX, endY, 220 - t * 12, -0.6, Math.max(2, 14 - t), fx.main);
        } else {
            Graphics2D g2 = (Graphics2D) g.create();
            float alpha = Math.max(0f, 1f - (t - 10) / 6f);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            drawScaled(g2, fx, 5, endX + (t - 10) * 5, endY + (t - 10) * 2, 3.5);
            g2.dispose();
        }
    }

    private static final Image STAND = tint(SpriteLoader.load("assets/heroes/Jotaro.png"),
            new Color(150, 50, 255, 190));

    // a purple glowing copy of a picture, made once
    private static Image tint(Image img, Color color) {
        if (img == null) return null;
        BufferedImage out = new BufferedImage(img.getWidth(null), img.getHeight(null),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.drawImage(img, 0, 0, null);
        g2.setComposite(AlphaComposite.SrcAtop);
        g2.setColor(color);
        g2.fillRect(0, 0, out.getWidth(), out.getHeight());
        g2.dispose();
        return out;
    }

    // Jotaro: the Stand appears, throws a barrage, then one giant finisher
    private static void drawOraRush(Graphics g, Effect fx, int x, int y,
                                    List<? extends Unit> enemies, int age) {
        int endX = 0, endY = 0;
        for (Unit e : enemies) {
            endX += e.getX() + 30;
            endY += e.getY() + 60 - e.getSpriteHeight() / 2;
        }
        endX /= enemies.size();
        endY /= enemies.size();

        // the Stand rises behind him, then jumps to the enemy
        if (STAND != null && age >= 8 && age < 42) {
            int h = 150;
            int w = STAND.getWidth(null) * h / STAND.getHeight(null);
            double go = Math.max(0, Math.min(1, (age - 18) / 4.0)); // 0 = home, 1 = at enemy
            int sx = x - 60 + (int) ((endX - 130 - (x - 60)) * go);
            int sy = y + 45 + (int) ((endY - y - 15) * go) + (age % 6 < 3 ? 0 : 3);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                    Math.min(0.85f, (age - 7) / 8f)));
            g2.drawImage(STAND, sx - w / 2, sy - h, w, h, null);
            g2.dispose();
        }

        if (age < 20) {
            drawCharge(g, fx, x, y, age);
            drawScaled(g, fx, age < 8 ? 0 : 1, x - 30, y + (age < 8 ? 30 : 0), 2);
            return;
        }

        if (age < HIT) { // ORA ORA ORA
            drawScaled(g, fx, 3, endX - 40 + (age % 2) * 14, endY + (age % 3 - 1) * 8, 1.4);
            for (int i = 0; i < 3; i++) { // extra fists in changing spots
                int dx = (age * 37 + i * 53) % 60;
                int dy = (age * 29 + i * 41) % 110 - 55;
                drawScaled(g, fx, 2, endX - 50 + dx, endY + dy, 1.2);
                g.setColor(Color.WHITE);
                g.fillRect(endX + dx - 20, endY + dy - 3, 8, 8);
            }
            g.setFont(util.GameFont.of( Font.BOLD, 24));
            for (int i = 0; i <= (age - 20) / 3; i++) { // one more word every 3 ticks
                int tx = endX - 170 + i * 67 % 230;
                int ty = endY - 75 - i * 31 % 50;
                g.setColor(Color.BLACK);
                g.drawString("ORA!", tx + 2, ty + 2);
                g.setColor(i % 2 == 0 ? new Color(255, 215, 70) : new Color(220, 150, 255));
                g.drawString("ORA!", tx, ty);
            }
            return;
        }

        int t = age - HIT;
        drawImpact(g, fx, enemies, t);
        if (t < 10) { // giant fist, its burst lands on the enemy
            double scale = 1.6 + Math.min(t, 4) * 0.15;
            drawScaled(g, fx, 4, endX - (int) (40 * scale), endY, scale);
        } else {
            Graphics2D g2 = (Graphics2D) g.create();
            float alpha = Math.max(0f, 1f - (t - 10) / 6f);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            drawScaled(g2, fx, 5, endX, endY, 1.8 + (t - 10) * 0.1);
            g2.dispose();
        }
    }

    // Yuji: gathers energy, marks the enemies, throws a giant crescent, then Black Flash
    private static void drawMegaCleave(Graphics g, Effect fx, Unit yuji, int x, int y,
                                       List<? extends Unit> enemies, int age) {
        int endX = 0, endY = 0;
        for (Unit e : enemies) {
            endX += e.getX() + 30;
            endY += e.getY() + 60 - e.getSpriteHeight() / 2;
        }
        endX /= enemies.size();
        endY /= enemies.size();
        int t = age - HIT; // below 0 = before the hit
        Color red = new Color(220, 10, 30);

        // darker and darker until the hit
        if (t < 0) {
            g.setColor(new Color(0, 0, 0, Math.min(160, age * 10)));
            g.fillRect(-20, -20, 740, 490);
        }

        if (age < 20) { // red sparks pull into him
            drawCharge(g, fx, x - 45, y, age);
            drawScaled(g, fx, 0, x - 15, y, 1 + age * 0.08 + (age % 4 < 2 ? 0.3 : 0));
            if (age >= 12) drawLightning(g, x - 45, y, 55, age);
            return;
        }

        if (age < 26) { // warning slashes appear on the enemies
            drawScaled(g, fx, age < 23 ? 1 : 2, endX, endY, 4);
            return;
        }

        if (t < 0) { // the giant crescent flies, with two faded copies
            double done = (age - 25) / 7.0;
            for (int back = 2; back >= 0; back--) {
                double at = Math.max(0, done - back * 0.18);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f - back * 0.35f));
                drawFlipped(g2, fx, 3, x + (int) ((endX - x) * at), y + (int) ((endY - y) * at),
                        3 + at * 3);
                g2.dispose();
            }
            return;
        }

        // signature hit: white flash, then red screen with black shapes
        if (t < 4) {
            g.setColor(t < 1 ? Color.WHITE : red);
            g.fillRect(-20, -20, 740, 490);
            drawSilhouette(g, SpriteLoader.load(yuji.getSpriteFolder() + yuji.getName() + ".png"), yuji);
            for (Unit e : enemies) {
                drawSilhouette(g, SpriteLoader.load(e.getSpriteFolder() + e.getName() + ".png"), e);
            }
            if (t >= 1) drawCut(g, endX, endY, 700, -0.5, 30, Color.BLACK);
            return;
        }

        // the screen is split in two directions
        int width = Math.max(2, 30 - (t - 4) * 3);
        drawCut(g, endX, endY, 800, -0.5, width, red);
        if (t >= 6) drawCut(g, endX, endY, 800, 0.5, width, red);

        if (t < 11) {
            drawScaled(g, fx, 4, endX, endY, 5 + Math.min(t - 4, 3) * 0.4);
        } else {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                    Math.max(0f, 1f - (t - 11) / 6f)));
            drawScaled(g2, fx, 5, endX, endY, 4 + (t - 11) * 0.4);
            g2.dispose();
        }

        for (Unit e : enemies) { // Black Flash on every enemy
            if (t < 12) {
                drawLightning(g, e.getX() + 30, e.getY() + 60 - e.getSpriteHeight() / 2,
                        95 - t * 3, age + e.getX());
            }
        }

        for (int i = 0; i < 30; i++) { // debris flies up, then falls
            int u = t - 4;
            int px = endX + ((i * 47) % 40 - 20) * u;
            int py = endY + 45 - u * (10 + i % 5 * 4) + u * u;
            int size = 4 + i % 3 * 4;
            g.setColor(i % 3 == 0 ? Color.BLACK : i % 3 == 1 ? red : new Color(120, 110, 115));
            g.fillRect(px, py, size, size);
        }

        drawImpact(g, fx, enemies, t);
    }

    // close-up of Yuji: Black Flash, then the name slams in, t goes 0 to 19
    private static void drawCleaveScene(Graphics g, Unit yuji, int t) {
        g.setColor(new Color(18, 0, 4));
        g.fillRect(-20, -20, 740, 490);

        for (int i = 0; i < 30; i++) { // red speed lines
            int ly = 50 + (i * 47) % 350;
            int lx = 700 - (t * 70 + i * 131) % 900;
            g.setColor(new Color(230, 20, 40, 70 + i % 4 * 45));
            g.fillRect(lx, ly, 90 + i % 5 * 30, 2 + i % 3);
        }

        Image img = SpriteLoader.load(yuji.getSpriteFolder() + yuji.getName() + ".png");
        if (img != null) { // the camera slowly moves closer
            int h = 300 + t * 4;
            int w = img.getWidth(null) * h / img.getHeight(null);
            g.drawImage(img, 190 - w / 2, 390 - h + t * 2, w, h, null);
        }

        if (t >= 4) drawLightning(g, 265, 225, Math.min(130, (t - 3) * 30), t);

        if (t >= 8) { // the words slam in, then shake
            int size = Math.max(64, 100 - (t - 8) * 18);
            int shake = t < 15 ? (t % 2 == 0 ? 6 : -6) : 0;
            g.setFont(util.GameFont.of(Font.BOLD, size));
            String[] words = {"MEGA", "CLEAVE"};
            for (int i = 0; i < 2; i++) {
                int tx = 510 - g.getFontMetrics().stringWidth(words[i]) / 2 + shake;
                int ty = 205 + i * 80;
                g.setColor(new Color(230, 20, 40));
                g.drawString(words[i], tx + 5, ty + 5);
                g.setColor(Color.WHITE);
                g.drawString(words[i], tx, ty);
            }
        }

        int bar = Math.min(55, (t + 1) * 18); // black bars slide in
        g.setColor(Color.BLACK);
        g.fillRect(-20, -20, 740, bar + 20);
        g.fillRect(-20, 450 - bar, 740, bar + 20);

        if (t == 8 || t >= 18) { // flash on the slam and on the way out
            g.setColor(new Color(255, 200, 200, 150));
            g.fillRect(-20, -20, 740, 490);
        }
    }

    // Anos: demon eyes, seven steps of Nirvana, a giant Venuzdonoa, then reason breaks
    private static void drawVenuzdonoa(Graphics g, Effect fx, Unit anos,
                                       List<? extends Unit> enemies, int age) {
        if (age < 20) {
            drawAnosScene(g, fx, anos, age);
            return;
        }

        int endX = 0, endY = 0, floor = 0;
        for (Unit e : enemies) {
            endX += e.getX() + 30;
            endY += e.getY() + 60 - e.getSpriteHeight() / 2;
            floor = Math.max(floor, e.getY() + 66);
        }
        endX /= enemies.size();
        endY /= enemies.size();
        Color purple = new Color(170, 60, 255);
        Color light = new Color(225, 180, 255);
        int t = age - ANOS_HIT; // below 0 = before the break

        if (t < 0) {
            g.setColor(new Color(15, 0, 30, Math.min(150, (age - 19) * 20)));
            g.fillRect(-20, -20, 740, 490);
        }

        // seven magic circles stack up in the sky, one every 6 ticks
        int steps = Math.max(0, Math.min(7, (age - 18) / 6));
        if (t < 0) {
            drawAnosGround(g, fx, anos, enemies, endX, floor, age);
            // the summoning gate in the sky
            drawMagicCircle(g, endX, 8, 190 * Math.min(5, age - 19) / 5, age * 0.1, purple);
            for (int i = 0; i < steps; i++) {
                int since = age - (24 + i * 6);
                double left = 1 - Math.min(1, since / 5.0);
                double drop = 1 - left * left * left; // fast, then slows into place
                int y = 8 + (int) ((250 - i * 36 - 8) * drop);
                int r = (int) ((150 - i * 13) * (0.3 + 0.7 * drop));

                if (since < 8) { // beam of light from the gate
                    int fade = 8 - since;
                    g.setColor(new Color(170, 60, 255, 11 * fade));
                    g.fillRect(endX - r / 2, 8, r, y - 8);
                    g.setColor(new Color(230, 200, 255, 15 * fade));
                    g.fillRect(endX - r / 6, 8, r / 3, y - 8);
                }

                double spin = age * (i % 2 == 0 ? 0.12 : -0.12) + (1 - drop) * 4;
                        drawBreakingCircle(g, endX, y, r, spin, i % 2 == 0 ? purple : light, age, floor);

                if (since >= 5 && since < 11 && age < 66) { // shockwave when it lands
                    int wave = 30 + (since - 5) * 45;
                    g.setColor(new Color(200, 120, 255, 230 - (since - 5) * 38));
                    for (int k = 0; k < 4; k++) {
                        g.drawOval(endX - wave - k, floor - wave / 4 - k,
                                (wave + k) * 2, wave / 2 + k * 2);
                    }
                }
            }
        }

        if (age >= 24 && age < 66) { // step counter
            g.setFont(util.GameFont.of(Font.BOLD, 30 + steps * 3));
            g.setColor(purple);
            g.drawString("STEP " + steps, 43, 93);
            g.setColor(Color.WHITE);
            g.drawString("STEP " + steps, 40, 90);
        }

        // the giant sword drops and splits the circles
        int h = 520, w = fx.sheet.getWidth(null) * h / fx.sheet.getHeight(null);
        if (age >= 66 && t < 0) {
            double done = Math.min(1, (age - 65) / 9.0);
            int tip = (int) ((floor + h / 2) * done * done); // ends half underground
            drawPlanted(g, fx.sheet, endX, floor, tip);

            if (age >= 74 && age < 80) { // impact frames
                drawImpactFrame(g, fx, enemies, endX, floor, (age - 74) / 2);
            } else if (age >= 80) {      // shockwave after it lands
                drawGroundWave(g, endX, floor, age - 80);
            }
            return;
        }

        if (t < 0) return;

        if (t < 4) { // short impact frames as reason breaks
            drawImpactFrame(g, fx, enemies, endX, floor, t / 2);
            return;
        }

        int gap = t < 8 ? (t - 3) * 7 : t < 11 ? 34 : Math.max(0, 34 - (t - 10) * 12);
        if (gap > 0) drawShatter(g, endX, endY, gap, t);

        // the sword stays in the ground, then fades
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                Math.min(1f, Math.max(0f, 1f - (t - 10) / 6f))));
        drawPlanted(g2, fx.sheet, endX, floor, floor + h / 2);
        g2.dispose();

        // three circle shockwaves
        for (int i = 0; i < 3; i++) {
            int s = t - 4 - i * 2;
            if (s < 0) continue;
            drawMagicCircle(g, endX, floor - i * 60, 50 + s * 28, age * 0.2,
                    new Color(170, 60, 255, Math.max(0, 255 - s * 24)));
        }

        for (int i = 0; i < 40; i++) { // embers
            int rise = (age * 7 + i * 31) % 260;
            g.setColor(i % 4 == 0 ? Color.WHITE : purple);
            g.fillRect((i * 97) % 700, 430 - rise, 3 + i % 3 * 2, 3 + i % 3 * 2);
        }
        drawImpact(g, fx, enemies, t);
    }

    // only the part of the sword above the floor shows
    private static void drawPlanted(Graphics g, Image img, int x, int floor, int tip) {
        int h = 520, w = img.getWidth(null) * h / img.getHeight(null);
        Graphics clip = g.create();
        clip.clipRect(-20, -20, 740, floor + 20);
        clip.drawImage(img, x - w / 2, tip - h, w, h, null);
        clip.dispose();
    }

    // cracks, rings and flying dirt, s goes 0 to 7
    private static void drawGroundWave(Graphics g, int x, int floor, int s) {
        Color purple = new Color(170, 60, 255);
        drawCracks(g, x, floor, Math.min(140, 40 + s * 25), purple);
        g.setColor(new Color(8, 0, 16)); // the hole around the blade
        g.fillOval(x - 34, floor - 7, 68, 14);

        for (int ring = 0; ring < 3; ring++) {
            int r = 30 + s * 40 - ring * 35;
            if (r <= 0) continue;
            g.setColor(new Color(200, 120, 255, Math.max(0, 240 - s * 28)));
            for (int k = 0; k < 5; k++) {
                g.drawOval(x - r - k, floor - r / 4 - k, (r + k) * 2, r / 2 + k * 2);
            }
        }

        for (int i = 0; i < 30; i++) { // dirt flies up, then falls
            int px = x + ((i * 47) % 40 - 20) * (s + 1);
            int py = floor - (s + 1) * (10 + i % 5 * 4) + s * s * 2;
            int size = 4 + i % 3 * 4;
            g.setColor(i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? purple : new Color(45, 20, 70));
            g.fillRect(px, py, size, size);
        }
    }

    // a circle that splits in two once the sword tip reaches it
    private static void drawBreakingCircle(Graphics g, int x, int y, int r, double spin,
                                           Color c, int age, int floor) {
        double b = age - (65 + 9 * Math.sqrt(Math.max(0, y) / (floor + 260.0)));
        if (age < 66 || b < 0) {
            drawMagicCircle(g, x, y, r, spin, c);
            return;
        }
        if (b >= 12) return;
        Color fading = new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) (255 * (1 - b / 12)));
        for (int side = -1; side <= 1; side += 2) { // left half, right half
            Graphics2D half = (Graphics2D) g.create();
            half.translate(side * b * 9, b * b / 2);
            half.rotate(side * b * 0.04, x, y);
            half.clipRect(side < 0 ? x - r : x, y - r, r, r * 2);
            drawMagicCircle(half, x, y, r, spin, fading);
            half.dispose();
        }
    }

    // one impact frame: flat colors and speed lines, frame 0, 1 or 2
    private static void drawImpactFrame(Graphics g, Effect fx, List<? extends Unit> enemies,
                                        int x, int floor, int frame) {
        Color ink = new Color(8, 0, 16), violet = new Color(150, 50, 240);
        Color back = frame == 0 ? Color.WHITE : frame == 1 ? ink : violet;
        Color fore = frame == 1 ? Color.WHITE : ink;
        g.setColor(back);
        g.fillRect(-20, -20, 740, 490);

        g.setColor(frame == 0 ? ink : frame == 1 ? violet : Color.WHITE);
        for (int i = 0; i < 56; i++) { // speed lines pointing at the hit
            double a = i * Math.PI / 28, thin = 0.008 + i % 3 * 0.005;
            int far = 150 + (i * 47) % 110;
            g.fillPolygon(
                    new int[]{x + (int) (Math.cos(a) * far), x + (int) (Math.cos(a - thin) * 900),
                              x + (int) (Math.cos(a + thin) * 900)},
                    new int[]{floor + (int) (Math.sin(a) * far), floor + (int) (Math.sin(a - thin) * 900),
                              floor + (int) (Math.sin(a + thin) * 900)}, 3);
        }

        int h = 520, w = fx.sheet.getWidth(null) * h / fx.sheet.getHeight(null);
        drawPlanted(g, LIT.computeIfAbsent("hit" + frame, n -> tint(fx.sheet, fore)),
                x, floor, floor + h / 2);

        for (Unit e : enemies) {
            Image img = LIT.computeIfAbsent(e.getName() + "hit" + frame,
                    n -> tint(SpriteLoader.load(e.getSpriteFolder() + e.getName() + ".png"), fore));
            if (img == null) continue;
            drawFeet(g, img, e.getX() + 30, e.getY() + 60,
                    (double) e.getSpriteHeight() / img.getHeight(null));
        }
    }

    private static final Map<String, Image> LIT = new HashMap<>(); // purple enemies, made once

    // Anos: the sword's shadow slides over, then opens into a living pool
    private static void drawAnosGround(Graphics g, Effect fx, Unit anos, List<? extends Unit> enemies,
                                       int x, int floor, int age) {
        Color purple = new Color(170, 60, 255);
        Color black = new Color(8, 0, 16);

        // 1. a sword-shaped shadow stretches from Anos to the enemies
        int from = anos.getX() + 30;
        int length = (x - from) * Math.min(10, age - 19) / 10;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(from, floor);
        g2.rotate(-Math.PI / 2); // the blade points at the enemies
        g2.drawImage(LIT.computeIfAbsent("rim", n -> tint(fx.sheet, purple)), -34, -6, 68, length + 14, null);
        g2.drawImage(LIT.computeIfAbsent("sword", n -> tint(fx.sheet, black)), -26, 0, 52, length, null);
        g2.dispose();

        int reach = Math.min(190, (age - 28) * 8);
        if (reach <= 0) return;

        // 2. a smooth pool with soft edges and spreading ripples
        for (int i = 3; i >= 0; i--) {
            int r = reach + i * 9;
            g.setColor(new Color(150, 40, 255, 200 - i * 50));
            g.fillOval(x - r, floor - r / 5, r * 2, r * 2 / 5);
        }
        g.setColor(black);
        g.fillOval(x - reach + 6, floor - reach / 5 + 4, reach * 2 - 12, reach * 2 / 5 - 8);
        for (int i = 0; i < 3; i++) {
            int r = (age * 4 + i * 63) % 190 * reach / 190;
            g.setColor(new Color(190, 110, 255, 200 - r));
            g.drawOval(x - r, floor - r / 5, r * 2, r * 2 / 5);
        }

        // 3. a magic circle turning on the floor
        drawMagicCircle(g, x, floor, reach * 3 / 4, age * 0.08, new Color(190, 90, 255, 180));

        // 4. curling shadow tendrils around the edge
        for (int i = 0; i < 9; i++) {
            double a = i * Math.PI * 2 / 9;
            int bx = x + (int) (Math.cos(a) * reach * 0.85);
            int by = floor + (int) (Math.sin(a) * reach * 0.17);
            int tall = reach / 3 + i % 3 * 18;
            int sway = (int) (Math.sin(age * 0.25 + i) * 30);
            for (int layer = 0; layer < 2; layer++) { // purple outside, black inside
                g.setColor(layer == 0 ? purple : black);
                for (int s = 0; s <= 24; s++) {
                    double at = s / 24.0;
                    int size = (int) ((1 - at) * (layer == 0 ? 15 : 9)) + 2 - layer;
                    int px = curve(bx, bx + sway, bx - sway / 2, at);
                    int py = curve(by, by - tall * 2 / 3, by - tall, at);
                    g.fillOval(px - size / 2, py - size / 2, size, size);
                }
            }
        }

        // 5. small lights drifting up
        for (int i = 0; i < 30; i++) {
            int rise = (age * 3 + i * 29) % 110;
            int px = x - reach + (i * 67) % (reach * 2);
            int size = Math.max(2, 6 - rise / 22);
            g.setColor(i % 4 == 0 ? Color.WHITE : new Color(200, 140, 255));
            g.fillOval(px, floor - rise, size, size);
        }

        for (Unit e : enemies) { // enemies stand on top, lit purple
            Image img = LIT.computeIfAbsent(e.getName(), n -> {
                Image raw = SpriteLoader.load(e.getSpriteFolder() + n + ".png");
                return raw == null ? null : toShadow(raw);
            });
            if (img == null) continue;
            drawFeet(g, img, e.getX() + 30, e.getY() + 60,
                    (double) e.getSpriteHeight() / img.getHeight(null));
        }
    }

    // cracks from (x, y), black space inside, broken glass floating out
    private static void drawShatter(Graphics g, int x, int y, int gap, int t) {
        int[] px = new int[3], py = new int[3];
        for (int i = 0; i < 9; i++) {
            double a = i * Math.PI * 2 / 9 + 0.3;
            px[0] = x;
            py[0] = y;
            double wide = gap / 220.0;
            px[1] = x + (int) (Math.cos(a - wide) * 800);
            py[1] = y + (int) (Math.sin(a - wide) * 800);
            px[2] = x + (int) (Math.cos(a + wide) * 800);
            py[2] = y + (int) (Math.sin(a + wide) * 800);
            g.setColor(new Color(12, 0, 24));
            g.fillPolygon(px, py, 3);
            g.setColor(new Color(225, 180, 255));
            g.drawLine(x, y, px[1], py[1]);
            g.setColor(new Color(170, 60, 255));
            g.drawLine(x, y, px[2], py[2]);
        }
        for (int i = 0; i < 26; i++) { // stars in the void and flying glass
            double a = i * 2.4;
            int far = 30 + (i * 37) % 120 + t * (6 + i % 4 * 3);
            int sx = x + (int) (Math.cos(a) * far), sy = y + (int) (Math.sin(a) * far);
            int size = 8 + i % 4 * 6;
            g.setColor(new Color(200, 160, 255, 120));
            g.fillPolygon(new int[]{sx, sx + size, sx + size / 3},
                    new int[]{sy - size, sy, sy + size / 2}, 3);
            g.setColor(Color.WHITE);
            g.drawLine(sx, sy - size, sx + size, sy);
        }
    }

    private static final Image CIRCLE = SpriteLoader.load("assets/effects/anosCircle.png");

    // a flat spinning magic circle, the light color uses the bright half of the picture
    private static void drawMagicCircle(Graphics g, int x, int y, int r, double spin, Color color) {
        if (r < 8 || CIRCLE == null) return;
        int left = color.getRed() > 200 ? 736 : 32;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, color.getAlpha() / 255f));
        g2.translate(x, y);
        g2.scale(1, 0.28); // seen from below
        g2.rotate(spin);
        g2.drawImage(CIRCLE, -r, -r, r, r, left, 32, left + 640, 672, null);
        g2.dispose();
    }

    // close-up: Anos, his demon eyes, the sword, then its name, t goes 0 to 19
    private static void drawAnosScene(Graphics g, Effect fx, Unit anos, int t) {
        g.setColor(new Color(10, 0, 20));
        g.fillRect(-20, -20, 740, 490);
        drawMagicCircle(g, 200, 370, 40 + t * 9, t * 0.15, new Color(170, 60, 255));

        for (int i = 0; i < 36; i++) { // purple embers
            int rise = (t * 16 + i * 41) % 380;
            g.setColor(new Color(170, 60, 255, 90 + i % 4 * 40));
            g.fillRect((i * 89) % 700, 420 - rise, 3 + i % 3, 8 + i % 4 * 3);
        }

        int push = t * 2; // the sword stands behind him
        g.drawImage(fx.sheet, 330 - push / 4, 30 - push, 100 + push / 2, 350 + push * 2, null);

        Image img = SpriteLoader.load(anos.getSpriteFolder() + anos.getName() + ".png");
        if (img != null) {
            int h = 290 + t * 4;
            int w = img.getWidth(null) * h / img.getHeight(null);
            int left = 185 - w / 2, top = 385 - h + t * 2;
            g.drawImage(img, left, top, w, h, null);
            if (t >= 5) { // demon eyes: change 0.42 and 0.23 if the glow misses his eye
                int ex = left + (int) (w * 0.42), ey = top + (int) (h * 0.23);
                int glow = Math.min(70, (t - 4) * 18);
                drawCut(g, ex, ey, glow, 0, 6, new Color(190, 60, 255));
                drawCut(g, ex, ey, glow / 3, Math.PI / 2, 4, new Color(190, 60, 255));
            }
        }

        if (t >= 10) { // the name slams in
            int size = Math.max(40, 70 - (t - 10) * 10);
            int shake = t < 15 ? (t % 2 == 0 ? 6 : -6) : 0;
            g.setFont(util.GameFont.of(Font.BOLD, size));
            String name = "VENUZDONOA";
            int tx = 545 - g.getFontMetrics().stringWidth(name) / 2 + shake;
            g.setColor(new Color(170, 60, 255));
            g.drawString(name, tx + 4, 304);
            g.setColor(Color.WHITE);
            g.drawString(name, tx, 300);
        }

        int bar = Math.min(50, (t + 1) * 17);
        g.setColor(Color.BLACK);
        g.fillRect(-20, -20, 740, bar + 20);
        g.fillRect(-20, 450 - bar, 740, bar + 20);

        if (t == 10 || t >= 18) {
            g.setColor(new Color(220, 190, 255, 150));
            g.fillRect(-20, -20, 740, 490);
        }
    }

    // jagged black bolts with a red edge
    private static void drawLightning(Graphics g, int x, int y, int reach, int seed) {
        Graphics2D g2 = (Graphics2D) g.create();
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3 + seed * 0.7;
            int[] px = new int[4], py = new int[4];
            for (int k = 0; k < 4; k++) {
                double bend = k == 0 ? 0 : ((seed + i * 3 + k) % 2 == 0 ? 0.35 : -0.35);
                px[k] = x + (int) (Math.cos(a + bend) * reach * k / 3);
                py[k] = y + (int) (Math.sin(a + bend) * reach * k / 3);
            }
            g2.setStroke(new java.awt.BasicStroke(7));
            g2.setColor(new Color(230, 20, 40));
            g2.drawPolyline(px, py, 4);
            g2.setStroke(new java.awt.BasicStroke(3));
            g2.setColor(Color.BLACK);
            g2.drawPolyline(px, py, 4);
        }
        g2.dispose();
    }

    // like drawScaled, but mirrored so the crescent bulges forward
    private static void drawFlipped(Graphics g, Effect fx, int frame, int cx, int cy, double scale) {
        int[] f = fx.frames[frame];
        int w = (int) ((f[2] - f[0]) * scale / 2), h = (int) ((f[3] - f[1]) * scale / 2);
        g.drawImage(fx.sheet, cx - w, cy - h, cx + w, cy + h, f[2], f[1], f[0], f[3], null);
    }

    // Queen: armor plates fly in, lock into a hex shield, flare, then break
    private static void drawQueenGuard(Graphics g, Unit queen, int age) {
        // drawn 3x smaller, then stretched, so it looks like pixel art
        BufferedImage small = new BufferedImage(234, 150, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = small.createGraphics();
        int cx = (queen.getX() + 30) / 3;
        int cy = (queen.getY() + 12) / 3;
        Color lime = new Color(80, 255, 90);
        Color pale = new Color(220, 255, 200);
        int t = age - HIT; // below 0 = still building

        // glowing circle on the floor
        int floorW = Math.min(30, age * 2);
        p.setColor(new Color(60, 230, 80, age < 42 ? 120 : 60));
        p.fillOval(cx - floorW, cy + 13, floorW * 2, floorW / 2);

        // armor plates spiral in toward him
        if (age < 24) {
            for (int i = 0; i < 10; i++) {
                double a = i * Math.PI / 5 + age * 0.12;
                int far = Math.max(24, 75 - age * 3);
                int px = cx + (int) (Math.cos(a) * far);
                int py = cy + (int) (Math.sin(a) * far * 0.8);
                p.setColor(Color.BLACK);
                p.fillRect(px - 3, py - 3, 7, 7);
                p.setColor(new Color(70, 100, 115));
                p.fillRect(px - 2, py - 2, 5, 5);
                p.setColor(lime);
                p.fillRect(px - 2, py - 2, 2, 2);
            }
        }

        // the hex shield, built from the floor up
        for (int row = -3; row <= 3; row++) {
            for (int col = -3; col <= 3; col++) {
                int hx = col * 11 + (row % 2 == 0 ? 0 : 5);
                int hy = row * 9;
                double edge = Math.hypot(hx / 29.0, hy / 30.0); // 0 = middle, 1 = rim
                if (edge > 1.05 || age < 14 + (3 - row) * 2) continue;

                int x = cx + hx, y = cy + hy;
                if (t >= 10) { // breaking: pieces fly out and fade
                    x += hx * (t - 10) / 7;
                    y += hy * (t - 10) / 7 + (t - 10) * (t - 10) / 8;
                }
                int fade = t < 10 ? 255 : Math.max(0, 255 - (t - 10) * 42);

                int[] xs = {x, x + 5, x + 5, x, x - 5, x - 5};
                int[] ys = {y - 6, y - 3, y + 3, y + 6, y + 3, y - 3};

                // a shine that sweeps upward, and a white flash on the hit
                boolean shine = Math.abs(hy - (30 - age % 16 * 4)) < 5;
                boolean flash = t >= 0 && t < 3;

                // middle stays clear so Queen can be seen
                int fill = flash ? 170 : (int) (edge * edge * 90) + (shine ? 60 : 0);
                p.setColor(new Color(80, 255, 90, fill * fade / 255));
                p.fillPolygon(xs, ys, 6);

                int line = edge > 0.65 || shine || flash ? 230 : 70;
                Color c = shine || flash ? pale : lime;
                p.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), line * fade / 255));
                p.drawPolygon(xs, ys, 6);
            }
        }

        if (t >= 0 && t < 12) { // shockwave across the floor
            int r = 20 + t * 8;
            p.setColor(new Color(200, 255, 180, 255 - t * 20));
            p.drawOval(cx - r, cy + 17 - r / 4, r * 2, r / 2);
            p.drawOval(cx - r + 2, cy + 17 - r / 4 + 1, r * 2 - 4, r / 2 - 2);
        }

        drawQueenParticles(p, cx, cy, age);

        p.dispose();
        g.drawImage(small, 0, 0, 702, 450, null);

        if (t >= 0 && t < 4) { // short green screen flash
            g.setColor(new Color(120, 255, 120, 90 - t * 22));
            g.fillRect(-10, 0, 720, 450);
        }
    }

    // Queen's add-ons, drawn on the same small picture (1 pixel = 3 on screen)
    private static void drawQueenParticles(Graphics g, int cx, int cy, int age) {
        Color lime = new Color(80, 255, 90);
        int floor = cy + 18;
        int t = age - HIT;

        for (int i = 0; i < 22 && age >= 8 && age < 44; i++) { // embers floating up
            int rise = (age * 2 + i * 17) % 55;
            int size = rise < 25 ? 2 : 1;
            g.setColor(i % 4 == 0 ? Color.WHITE : lime);
            g.fillRect(cx - 32 + (i * 29) % 64, floor - rise, size, size);
        }

        if (age >= 14 && age < 28) { // dust kicked up as the shield locks in
            int out = age - 14;
            int size = Math.max(1, 6 - out / 3);
            g.setColor(new Color(150, 170, 150, 200 - out * 13));
            for (int i = 0; i < 4; i++) {
                int far = 18 + out * 2 + i * 5;
                g.fillRect(cx - far, floor - i % 2 * 3, size, size);
                g.fillRect(cx + far, floor - i % 2 * 3, size, size);
            }
        }

        if (t >= 0 && t < 12) { // sparks burst out and fall
            for (int i = 0; i < 26; i++) {
                double a = i * Math.PI / 13;
                int far = 24 + t * (3 + i % 3);
                int x = cx + (int) (Math.cos(a) * far);
                int y = cy + (int) (Math.sin(a) * far) + t * t / 5;
                g.setColor(i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? lime : new Color(240, 255, 90));
                g.fillRect(x, y, t < 6 ? 3 : 2, t < 6 ? 3 : 2);
            }
        }

        if (t >= 10) { // sharp shards as the shield breaks
            int far = 22 + (t - 10) * 8;
            g.setColor(new Color(180, 255, 170, Math.max(0, 255 - (t - 10) * 40)));
            for (int i = 0; i < 14; i++) {
                double a = i * Math.PI / 7 + 0.2;
                int x = cx + (int) (Math.cos(a) * far);
                int y = cy + (int) (Math.sin(a) * far) + (t - 10) * (t - 10) / 4;
                g.fillPolygon(new int[]{x, x + 5, x + 1}, new int[]{y - 3, y, y + 4}, 3);
            }
        }
    }

    // Makima: her eyes open, chains bind the team, then pulse with healing
    private static void drawContract(Graphics g, Effect fx, Unit makima, List<? extends Unit> team, int age) {
        // drawn 3x smaller, then stretched, so it looks like pixel art
        BufferedImage small = new BufferedImage(234, 150, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = small.createGraphics();
        int mx = (makima.getX() + 30) / 3;
        int my = (makima.getY() + 12) / 3;
        int t = age - HIT; // below 0 = before the heal
        Color red = new Color(220, 20, 50);
        Color pink = new Color(255, 130, 150);

        // red circle under Makima
        int wide = Math.min(30, age * 2);
        p.setColor(new Color(220, 20, 50, t < 10 ? 130 : 60));
        p.fillOval(mx - wide, my + 14, wide * 2, wide / 2);

        int lift = 0; // each chain arcs a bit higher, so they don't overlap
        for (Unit h : team) {
            if (!h.isAlive()) continue;
            if (h != makima) lift += 18;
            int hx = (h.getX() + 30) / 3;
            int hy = (h.getY() + 12) / 3;

            // the chain grows from Makima to the hero
            if (h != makima && age >= 16 && t < 10) {
                double reach = Math.min(1, (age - 15) / 8.0);
                int topX = (mx + hx) / 2;
                int topY = Math.min(my, hy) - lift;
                drawChain(p, mx, my, topX, topY, hx, hy, reach, t >= 0);

                // healing travels down the chain, arriving on the hit
                if (age >= 23 && t < 0) {
                    for (int back = 2; back >= 0; back--) { // back > 0 is the trail
                        double at = Math.max(0, (age - 23) / 9.0 - back * 0.1);
                        int ox = curve(mx, topX, hx, at);
                        int oy = curve(my, topY, hy, at);
                        int size = 7 - back * 2;
                        p.setColor(new Color(120, 255, 140, 255 - back * 80));
                        p.fillOval(ox - size / 2, oy - size / 2, size, size);
                    }
                }
            }

            if (t < 0) continue;
            int fade = Math.max(0, 255 - t * 14);

            p.setColor(new Color(255, 40, 70, fade / 3)); // pillar of light
            p.fillRect(hx - 8, hy - 24, 16, 42);

            for (int i = 0; i < 3; i++) { // green heal crosses float up
                int px = hx - 10 + i * 10;
                int py = hy + 6 - t - i * 5 % 9;
                p.setColor(new Color(120, 255, 140, fade));
                p.fillRect(px - 1, py - 3, 2, 7);
                p.fillRect(px - 3, py - 1, 6, 2);
            }

        }

        for (int i = 0; i < 26 && age >= 14 && age < 44; i++) { // red specks rising
            int rise = (age + i * 13) % 60;
            p.setColor(i % 4 == 0 ? pink : red);
            p.fillRect((i * 37) % 130, my + 45 - rise, 1 + i % 2, 1 + i % 2);
        }

        p.dispose();
        g.drawImage(small, 0, 0, 702, 450, null);

        if (fx.sheet != null) drawContractSprites(g, fx, makima, team, age);

        if (age < 15) drawEyes(g, age);

        if (t >= 0 && t < 5) { // red screen flash
            g.setColor(new Color(255, 40, 70, 110 - t * 22));
            g.fillRect(-10, 0, 720, 450);
        }
    }

    // the pictures from makima.png
    private static void drawContractSprites(Graphics g, Effect fx, Unit makima,
                                            List<? extends Unit> team, int age) {
        int t = age - HIT;
        int mx = makima.getX() + 30, my = makima.getY();

        if (age >= 12 && age < 24) { // seal under her, then chains burst out of it
            drawScaled(g, fx, 0, mx, my + 58, 1.6);
            if (age >= 16) drawScaled(g, fx, 1, mx, my + 20, 0.9);
        }

        for (Unit h : team) {
            if (!h.isAlive()) continue;
            int hx = h.getX() + 30, hy = h.getY() + 30;
            if (age >= 25 && t < 0) {          // ring closes around the hero
                drawScaled(g, fx, 2, hx, hy, Math.max(0.8, 1.4 - (age - 25) * 0.1));
            } else if (t >= 0 && t < 5) {      // ring glows
                drawScaled(g, fx, 3, hx, hy, 0.9);
            } else if (t >= 5 && t < 11) {     // heal burst, its star sits left of center
                drawScaled(g, fx, 4, hx + 20, hy - 10, 0.8);
            } else if (t >= 11) {              // broken links
                drawScaled(g, fx, 5, hx, hy + (t - 11) * 3, 0.8);
            }
        }
    }

    // a point on a curved line, at goes 0 to 1
    private static int curve(int from, int top, int to, double at) {
        double left = 1 - at;
        return (int) (left * left * from + 2 * left * at * top + at * at * to);
    }

    // a curved line of chain links, reach goes 0 to 1 as it shoots out
    private static void drawChain(Graphics2D g, int x1, int y1, int topX, int topY,
                                  int x2, int y2, double reach, boolean healing) {
        int links = 22;
        for (int i = 1; i <= links * reach; i++) {
            double at = i / (double) links;
            int x = curve(x1, topX, x2, at);
            int y = curve(y1, topY, y2, at);
            g.setColor(Color.BLACK);
            g.fillRect(x - 3, y - 3, 7, 7);
            g.setColor(healing ? new Color(150, 255, 160) : new Color(230, 25, 55));
            if (i % 2 == 0) g.drawRect(x - 2, y - 2, 4, 4); // link facing us
            else g.fillRect(x - 2, y - 1, 5, 2);            // link on its side
        }
    }

    // close-up of her ringed eyes, age goes 0 to 14
    private static void drawEyes(Graphics g, int age) {
        g.setColor(new Color(10, 0, 5));
        g.fillRect(-10, 150, 720, 130);
        g.setColor(new Color(220, 20, 50));
        g.fillRect(-10, 150, 720, 4);
        g.fillRect(-10, 276, 720, 4);

        int open = Math.min(30, age * 6); // the eyelids open
        for (int ex : new int[]{230, 470}) {
            Graphics eye = g.create();
            eye.clipRect(ex - 70, 215 - open, 140, open * 2);
            eye.setColor(new Color(235, 215, 200));
            eye.fillOval(ex - 65, 185, 130, 60);
            Color[] rings = {new Color(120, 40, 10), new Color(255, 185, 30)};
            for (int r = 30, i = 0; r > 4; r -= 5, i++) {
                eye.setColor(rings[i % 2]);
                eye.fillOval(ex - r, 215 - r, r * 2, r * 2);
            }
            eye.setColor(Color.BLACK);
            eye.fillOval(ex - 4, 211, 8, 8);
            eye.dispose();
        }
    }

    // Itachi: red glint, crows fly over, black flames swallow every enemy
    private static void drawAmaterasu(Graphics g, Effect fx, int x, int y,
                                      List<? extends Unit> enemies, int age) {
        int t = age - HIT; // below 0 = before the hit
        Color red = new Color(230, 25, 45);

        // the battlefield dims red, then slowly clears after the hit
        int dim = t < 10 ? Math.min(150, age * 15) : Math.max(0, 150 - (t - 10) * 25);
        g.setColor(new Color(100, 0, 12, dim));
        g.fillRect(-10, 0, 720, 450);

        if (age < 16) drawCrows(g, fx, age);

        if (age >= 10 && age < 24) { // the eye activates
            drawActivation(g, age - 10);
            drawFlameEye(g, fx, age - 10);
        }

        if (age < 24) return;

        for (int i = 0; i < enemies.size(); i++) {
            Unit e = enemies.get(i);
            int ex = e.getX() + 30;
            int floor = e.getY() + 68;

            // which flame picture, and how big
            int frame = (age / 2 + i) % 4;
            double scale = Math.min(3, 1 + (age - 24) * 0.25);    // catching fire
            if (t >= 0) scale = 5 - Math.min(t, 4) * 0.25;        // flare on the hit
            if (t >= 10) { frame = t < 13 ? 4 : 5; scale = 4; }   // burning out

            // red glow burning on the floor
            int glow = (int) (scale * 20) + age % 3 * 3;
            g.setColor(new Color(200, 0, 30, t < 10 ? 90 : 45));
            g.fillOval(ex - glow, floor - glow / 4, glow * 2, glow / 2);
            g.setColor(new Color(10, 0, 5, 170));
            g.fillOval(ex - glow * 2 / 3, floor - glow / 6, glow * 4 / 3, glow / 3);

            // one big flame, then a small one on each side
            drawBlackFlame(g, fx, frame, ex, floor, scale);
            int side = frame < 4 ? (frame + 2) % 4 : 5;
            drawBlackFlame(g, fx, side, ex - (int) (scale * 10), floor + 4, scale * 0.55);
            drawBlackFlame(g, fx, side, ex + (int) (scale * 10), floor + 4, scale * 0.45);

            for (int k = 0; k < 9; k++) { // black smoke rolling up
                int rise = (age * 4 + k * 19) % 110;
                int size = 6 + rise / 12;
                g.setColor(new Color(15, 0, 10, Math.max(0, 180 - rise * 3 / 2)));
                g.fillRect(ex - 30 + (k * 23 + i * 11) % 60, floor - 40 - rise, size, size);
            }

            for (int k = 0; k < 22; k++) { // embers that sway as they rise
                int rise = (age * (5 + k % 3) + k * 23) % 120;
                int px = ex - 40 + (k * 29 + i * 7) % 80
                        + (int) (Math.sin((age + k) * 0.6) * 6);
                int size = Math.max(2, 7 - rise / 22);
                g.setColor(k % 4 == 0 ? new Color(255, 140, 60)
                        : k % 4 == 1 ? Color.BLACK : red);
                g.fillRect(px, floor - rise, size, size);
            }

            if (t >= 0 && t < 12) { // fire sparks burst out on the hit
                for (int k = 0; k < 18; k++) {
                    double a = k * Math.PI / 9;
                    int far = 18 + t * (8 + k % 3 * 3);
                    int px = ex + (int) (Math.cos(a) * far);
                    int py = floor - 40 + (int) (Math.sin(a) * far) + t * t / 2;
                    int size = Math.max(2, 9 - t / 2);
                    g.setColor(k % 3 == 0 ? new Color(255, 170, 80)
                            : k % 3 == 1 ? red : Color.BLACK);
                    g.fillRect(px, py, size, size);
                }
            }
        }

        if (t >= 0 && t < 6) { // red flash
            g.setColor(new Color(230, 25, 45, 150 - t * 25));
            g.fillRect(-10, 0, 720, 450);
        }
    }

    // one black flame standing on (x, floor)
    private static void drawBlackFlame(Graphics g, Effect fx, int frame, int x, int floor,
                                       double scale) {
        int w = (int) (24 * scale), h = (int) (32 * scale);
        g.drawImage(fx.sheet, x - w / 2, floor - h, x + w / 2, floor,
                frame * 24, 0, frame * 24 + 24, 32, null);
    }

    // your own eye picture, null if the file isn't there
    private static final Image EYE = SpriteLoader.load("assets/effects/itachiEye.png");

    // a red eye with a black flame burning as its pupil, age goes 0 to 13
    private static void drawFlameEye(Graphics g, Effect fx, int age) {
        int open = Math.min(48, age * 10); // the eyelids open
        Graphics eye = g.create();
        eye.clipRect(230, 215 - open, 240, open * 2);
        if (EYE != null) { // fit your picture in a 340x140 box, same shape as the file
            double fit = Math.min(340.0 / EYE.getWidth(null), 140.0 / EYE.getHeight(null));
            int w = (int) (EYE.getWidth(null) * fit), h = (int) (EYE.getHeight(null) * fit);
            eye.dispose();
            Graphics pic = g.create();
            pic.clipRect(-10, 215 - open * h / 96, 720, open * h / 48); // eyelids open
            pic.drawImage(EYE, 350 - w / 2, 215 - h / 2, w, h, null);
            pic.dispose();
        } else {
            eye.setColor(new Color(225, 205, 200));
            eye.fillOval(235, 172, 230, 86);
            eye.setColor(new Color(90, 0, 15));
            eye.fillOval(302, 167, 96, 96);
            eye.setColor(new Color(230, 25, 45));
            eye.fillOval(309, 174, 82, 82);
            int frame = age / 2 % 4; // the flame flickers
            eye.drawImage(fx.sheet, 326, 180, 374, 244, frame * 24, 0, frame * 24 + 24, 32, null);
            eye.dispose();
        }

        for (int i = 0; i < 30 && age >= 4; i++) { // embers leaking from the eye
            int out = (age * 14 + i * 37) % 200;
            int way = i % 2 == 0 ? 1 : -1;
            g.setColor(i % 3 == 0 ? new Color(255, 120, 30) : new Color(230, 25, 45));
            g.fillRect(350 + way * (60 + out), 233 - out / 4 - i % 5 * 9, 6, 6);
        }
    }

    // a big flock sweeps over the whole screen, with loose feathers
    private static void drawCrows(Graphics g, Effect fx, int age) {
        for (int i = 0; i < 28; i++) {
            int cx = age * (60 + i % 4 * 10) - (i * 53) % 330;
            int cy = 30 + (i * 67) % 360 - age * 3;
            int size = 3 + i % 3 * 2; // near crows are bigger
            int wing = (age / 2 + i) % 2 * 16;
            g.drawImage(fx.sheet, cx, cy, cx + 16 * size, cy + 12 * size,
                    wing, 32, wing + 16, 44, null);
            g.setColor(Color.BLACK); // feather left behind
            g.fillRect(cx - 40, cy + 30 + age % 4 * 3, 10, 4);
        }
    }

    // rings burst out of the eye while broken arcs spin around it, t goes 0 to 13
    private static void drawActivation(Graphics g, int t) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setStroke(new java.awt.BasicStroke(5));
        for (int i = 0; i < 3; i++) { // expanding rings
            int r = 40 + ((t * 18 + i * 80) % 240);
            g2.setColor(new Color(255, 40, 50, Math.max(0, 255 - r)));
            g2.drawOval(350 - r, 215 - r, r * 2, r * 2);
        }
        for (int ring = 0; ring < 2; ring++) { // spinning, slowing down as it locks in
            int r = 105 + ring * 30;
            int turn = (int) (Math.sqrt(t) * 110) * (ring == 0 ? 1 : -1);
            g2.setStroke(new java.awt.BasicStroke(8 - ring * 4));
            g2.setColor(ring == 0 ? new Color(230, 25, 45) : new Color(15, 0, 8));
            for (int k = 0; k < 4; k++) {
                g2.drawArc(350 - r, 215 - r, r * 2, r * 2, turn + k * 90, 55);
            }
        }
        g2.dispose();
    }

    private static final Image HEATED = tint(SpriteLoader.load("assets/heroes/Luffy.png"),
            new Color(255, 70, 100, 150));

    // Luffy: his body heats up pink, steam pours off, then a shockwave
    private static void drawSecondGear(Graphics g, Unit luffy, int age) {
        int x = luffy.getX() + 30;
        int floor = luffy.getY() + 60;
        int t = age - HIT; // below 0 = still pumping

        // drawn 3x smaller, then stretched, so it looks like pixel art
        BufferedImage small = new BufferedImage(234, 150, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = small.createGraphics();
        int cx = x / 3, fy = floor / 3;

        int wide = Math.min(30, age * 2); // hot glow on the floor
        p.setColor(new Color(255, 70, 100, t < 10 ? 120 : 50));
        p.fillOval(cx - wide, fy - wide / 4, wide * 2, wide / 2);

        if (age >= 4 && t < 0) { // pumping: rings squeeze up his legs, faster and faster
            int beat = (age * age / 12) % 8;
            p.setColor(new Color(255, 130, 150, 220));
            p.drawOval(cx - 18 + beat, fy - 4 - beat * 3, 36 - beat * 2, 8);
        }

        p.dispose();
        g.drawImage(small, 0, 0, 702, 450, null);

        // his own sprite in pink, beating like a heart
        if (HEATED != null && age >= 6 && age < 44) {
            int h = 90, w = HEATED.getWidth(null) * h / HEATED.getHeight(null);
            float alpha = t >= 0 ? Math.max(0f, 1f - t / 12f)
                    : Math.min(1f, (age - 5) / 16f) * (age % 6 < 3 ? 1f : 0.6f);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.drawImage(HEATED, x - w / 2, floor - h, w, h, null);
            g2.dispose();
        }

        // steam puffs rising from his sides and shoulders
        for (int i = 0; i < 16 && age >= 10; i++) {
            int rise = (age * 4 + i * 29) % 100;
            int side = i % 2 == 0 ? -1 : 1;
            int px = x + side * (20 + i % 4 * 7 + rise / 6);
            int py = floor - 20 - rise;
            int fade = (100 - rise) * 2 * (t < 8 ? 100 : Math.max(0, 100 - (t - 8) * 12)) / 100;
            drawPuff(g, px, py, 6 + rise / 12, Math.min(200, fade));
        }

        if (t < 0) return;

        if (t < 12) {
            for (int i = 0; i < 10; i++) { // big steam blast outward
                double a = i * Math.PI / 5;
                int far = 30 + t * 9;
                drawPuff(g, x + (int) (Math.cos(a) * far), floor - 45 + (int) (Math.sin(a) * far * 0.7),
                        16 - t, 220 - t * 17);
            }
            g.setColor(new Color(255, 200, 210, 230 - t * 19)); // shockwave on the floor
            int r = 30 + t * 22;
            for (int thick = 0; thick < 5; thick++) {
                g.drawOval(x - r - thick, floor - r / 4 - thick, (r + thick) * 2, r / 2 + thick * 2);
            }
        }

        g.setColor(new Color(255, 90, 120)); // speed lines shooting up
        for (int i = 0; i < 8 && t < 14; i++) {
            int py = floor - (t * 16 + i * 31) % 130;
            g.fillRect(x - 46 + i * 13, py, 3, 18);
        }

        if (t < 4) { // short pink screen flash
            g.setColor(new Color(255, 120, 150, 110 - t * 25));
            g.fillRect(-10, 0, 720, 450);
        }
    }

    // a blocky cloud of steam
    private static void drawPuff(Graphics g, int x, int y, int r, int alpha) {
        if (r <= 0 || alpha <= 0) return;
        g.setColor(new Color(255, 205, 215, alpha));
        g.fillRect(x - r, y - r / 2, r * 2, r);
        g.fillRect(x - r / 2, y - r, r, r * 2);
        g.setColor(new Color(255, 255, 255, alpha));
        g.fillRect(x - r / 2, y - r / 2, r, r);
    }

    // extra screen shake: a rumble while Broly charges, a hard quake on impact
    public static int shake(Unit caster, int age) {
        if (caster == null) return 0;
        if (caster.getName().equals("Frieren")) return FrierenEffect.shake(age);
        if (caster.getName().equals("Escanor")) return EscanorEffect.shake(age);
        if (caster.getName().equals("Rimuru")) return RimuruEffect.shake(age);
        if (caster.getName().equals("Jinwoo")) return JinwooEffect.shake(age);
        if (caster.getName().equals("Vegeta") || caster.getName().equals("Ichigo")) { // quake on the hit
            int power = age >= HIT && age < HIT + 8 ? HIT + 8 - age : 0;
            return age % 2 == 0 ? power : -power;
        }
        if (caster.getName().equals("Saitama")) { // the hardest hit
            int power = age >= HIT && age < HIT + 16 ? HIT + 20 - age
                    : age >= 12 && age < 18 ? 4 : 0; // jolt when the name slams
            return age % 2 == 0 ? power : -power;
        }
        if (caster.getName().equals("Jotaro")) { // rattle during the rush, slam at the end
            int power = age >= 20 && age < HIT ? 3 : age >= HIT && age < HIT + 10 ? HIT + 11 - age : 0;
            return age % 2 == 0 ? power : -power;
        }
        if (caster.getName().equals("King")) { // slam on the dive
            int power = age >= HIT && age < HIT + 12 ? HIT + 14 - age
                    : age >= 6 && age < 14 ? 14 - age : age >= 22 && age < HIT ? 2 : 0;
            return age % 2 == 0 ? power : -power;
        }
        if (caster.getName().equals("Queen")) { // rumble while building, slam on the hit
            int power = age >= 14 && age < HIT ? 2 : age >= HIT && age < HIT + 10 ? HIT + 10 - age : 0;
            return age % 2 == 0 ? power : -power;
        }
        if (caster.getName().equals("Makima")) { // jolt when the chains pulse
            int power = age >= HIT && age < HIT + 8 ? HIT + 8 - age : 0;
            return age % 2 == 0 ? power : -power;
        }
        if (caster.getName().equals("Itachi")) { // slam when the flames flare
            int power = age >= HIT && age < HIT + 10 ? HIT + 10 - age : 0;
            return age % 2 == 0 ? power : -power;
        }
        if (caster.getName().equals("Luffy")) { // tremble while pumping, jolt on the hit
            int power = age >= 16 && age < HIT ? 2 : age >= HIT && age < HIT + 10 ? HIT + 10 - age : 0;
            return age % 2 == 0 ? power : -power;
        }
        if (caster.getName().equals("Anos")) { // each step is stronger, then the sword, then the break
            int power = 0;
            if (age >= 24 && age < 66 && (age - 24) % 6 < 3) power = 2 + (age - 24) / 6;
            if (age >= 74 && age < 82) power = 90 - age;
            if (age >= ANOS_HIT && age < ANOS_HIT + 14) power = ANOS_HIT + 18 - age;
            return age % 2 == 0 ? power : -power;
        }
        if (caster.getName().equals("Yuji")) return YujiEffect.shake(age);
        
        if (!caster.getName().equals("Broly")) return 0;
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