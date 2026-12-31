package ui.RaidEffects;

import entity.Unit;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.util.List;
import util.SpriteLoader;

// Phase 1: Galaxy Orb. Phase 2: Infinity Big Bang Storm. All chunky pixels.
public class AntiSpiralAttackEffect {
    private static final Image SLASH = SpriteLoader.load("assets/effects/AntiSpiralSlash.png");

    private static final Color RED = new Color(230, 30, 60);
    private static final Color PURPLE = new Color(140, 60, 230);
    private static final Color BLUE = new Color(130, 190, 255);
    private static final Color DARK = new Color(12, 0, 22);
    private static Unit seenBoss;       // boss whose close-up already played
    private static boolean showCloseUp;

    public static int ticks(boolean phase2) { return phase2 ? 72 : 36; }
    public static int hitTick(boolean phase2) { return phase2 ? 44 : 24; }

    public static void draw(Graphics g, Unit boss, boolean phase2,
            List<? extends Unit> targets, int age) {
        if (targets.isEmpty() || age < 0 || age >= ticks(phase2)) return;

        int tx = 0, ty = 0; // middle of the target team
        for (Unit u : targets) {
            tx += u.getX() + 30;
            ty += u.getY() + 60 - u.getSpriteHeight() / 2;
        }
        tx /= targets.size();
        ty /= targets.size();

        int x = boss.getX() + 30;
        int floor = boss.getY() + 60;
        if (phase2) {
            showCloseUp = boss != seenBoss;
            if (age >= 44) seenBoss = boss;
        }
        if (phase2) drawStorm(g, x, floor, boss.getSpriteHeight(), targets, tx, ty, age);
        else drawOrbs(g, x, floor, boss.getSpriteHeight(), targets, age);
    }

        private static void drawOrbs(Graphics g, int x, int floor, int h,
                List<? extends Unit> targets, int age) {
            int hx = x - h / 5, hy = floor - h * 3 / 5; // his hands in AntiSpiral.png
            dim(g, age < 24 ? Math.min(120, age * 12) : Math.max(0, 120 - (age - 24) * 11));

            if (age < 14) { // one galaxy spins up in his hands
                shuriken(g, hx, hy, 14 + age * 3, age * 0.6);
                return;
            }

            int i = 0;
            for (Unit u : targets) {
                int ux = u.getX() + 30;
                int uy = u.getY() + 60 - u.getSpriteHeight() / 2;
                if (age < 24) { // thrown: fans out, speeds up
                    for (int back = 3; back >= 0; back--) {
                        double p = Math.max(0, (age - 14) / 10.0 - back * 0.07);
                        p *= p;
                        int px = (int) (hx + (ux - hx) * p);
                        int py = (int) (hy + (uy - hy) * p
                                + Math.sin(Math.PI * p) * (i * 45 - 70));
                        if (back == 0) shuriken(g, px, py, 34, age * 0.6 + i);
                        else block(g, px, py, 20 - back * 4, PURPLE);
                    }
                } else { // slices through and leaves a cut
                    int t = age - 24;
                    if (t < 6) shuriken(g, ux - t * 34, uy, 34, age * 0.6 + i);
                    int tilt = i % 2 == 0 ? 1 : -1;
                    for (int k = -64; k <= 64 && t < 9; k += 4) {
                        int size = (18 - t * 2) * (80 - Math.abs(k)) / 80;
                        block(g, ux + k, uy + tilt * k / 2, size + 6, RED);
                        block(g, ux + k, uy + tilt * k / 2, size, Color.WHITE);
                    }
                    sparks(g, ux, uy, t, 12, 6);
                }
                i++;
            }
            if (age == 24 || age == 25) flash(g, 110);
        }

        // a flat four-blade galaxy with a dark outline
        private static void shuriken(Graphics g, int x, int y, int r, double spin) {
            for (int pass = 0; pass < 2; pass++) { // outline first, colors on top
                for (int blade = 0; blade < 4; blade++) {
                    for (int k = 1; k <= 10; k++) {
                        double a = blade * Math.PI / 2 + k * 0.12 + spin;
                        double d = r * k / 10.0;
                        int size = Math.max(4, r * (13 - k) / 30);
                        Color c = pass == 0 ? DARK : k < 4 ? Color.WHITE
                                : k < 7 ? BLUE : k < 9 ? PURPLE : RED;
                        block(g, x + (int) (Math.cos(a) * d), y + (int) (Math.sin(a) * d * 0.45),
                                pass == 0 ? size + 8 : size, c);
                    }
                }
            }
            block(g, x, y, Math.max(8, r / 3), Color.WHITE);
        }

    private static void drawStorm(Graphics g, int x, int floor, int h,
            List<? extends Unit> targets, int tx, int ty, int age) {
        int bx = x - 170, by = floor - 160; // where the galaxies are crushed

        if (showCloseUp && age >= 20 && age < 32) { // close-up wind-up
            drawCloseUp(g, age - 20);
            return;
        }
        if (age >= 44 && age < 48) { // impact frames: white, then black
            boolean white = age < 46;
            g.setColor(white ? Color.WHITE : Color.BLACK);
            g.fillRect(-20, 0, 740, 450);
            Color ink = white ? Color.BLACK : Color.WHITE;
            for (int i = 0; i < 24; i++) { // jagged spikes
                double a = i * Math.PI / 12;
                for (int r = 40; r < 200 + i % 4 * 90; r += 14) {
                    block(g, tx + (int) (Math.cos(a) * r), ty + (int) (Math.sin(a) * r),
                            Math.max(4, 26 - r / 18), ink);
                }
            }
            disc(g, tx, ty, 70 + (age - 44) * 12, ink);
            return;
        }

        if (age < 48) dim(g, Math.min(175, age * 14));
        else voidSky(g, age - 48);

        // his upper hands in AntiSpiralPhase2.png
        int lx = x - h * 36 / 100, rx = x + h * 38 / 100, hy = floor - h * 68 / 100;

        if (age < 20) { // his hands pull two galaxies in
            double p = Math.min(1, age / 14.0);
            int ax = (int) (-60 + (lx + 60) * p), cx = (int) (760 + (rx - 760) * p);
            int ay = (int) (60 + (hy - 60) * p);
            for (int k = 1; k < 8; k++) { // energy from each hand to its galaxy
                Color c = k % 2 == age % 2 ? RED : PURPLE;
                block(g, lx + (ax - lx) * k / 8, hy + (ay - hy) * k / 8, 12, c);
                block(g, rx + (cx - rx) * k / 8, hy + (ay - hy) * k / 8, 12, c);
            }
            galaxy(g, ax, ay, 48, age * 0.35);
            galaxy(g, cx, ay, 48, -age * 0.35);
        } else if (age < 38) { // slammed together in front of him
            double p = Math.max(0, Math.min(1, (age - 32) / 5.0));
            p *= p;
            int y = (int) (hy + (by - hy) * p);
            galaxy(g, (int) (lx + (bx - lx) * p), y, 52, age * 0.8);
            galaxy(g, (int) (rx + (bx - rx) * p), y, 52, -age * 0.8);
            if (age >= 36) sparks(g, bx, by, age - 36, 18, 9);
        } else if (age < 44) { // one ball, then thrown
            double p = Math.max(0, (age - 40) / 4.0);
            int px = (int) (bx + (tx - bx) * p);
            int py = (int) (by + (ty - by) * p);
            for (int back = 4; back >= 1 && p > 0; back--) {
                disc(g, px + back * (bx - tx) / 14, py + back * (by - ty) / 14,
                        48 - back * 8, back % 2 == 0 ? RED : PURPLE);
            }
            int r = 55 + (age % 2) * 8;
            disc(g, px, py, r + 10, PURPLE);
            disc(g, px, py, r - 4, DARK);
            galaxy(g, px, py, r, age * 1.2);
        } else { // the Big Bang: rings, galaxies flying out
            int t = age - 48;
            wave(g, bx, by, tx, ty, t);
            if (t < 8) disc(g, tx, ty, 90 - t * 11, t % 2 == 0 ? Color.WHITE : RED);
            for (int i = 0; i < 3; i++) {
                int r = t * 28 - i * 70;
                if (r > 0 && r < 600) ring(g, tx, ty, r, 14 - i * 3,
                        i == 0 ? Color.WHITE : i == 1 ? RED : PURPLE);
            }
            for (int i = 0; i < 9; i++) {
                double a = i * 0.7 + 0.2;
                int far = t * (14 + i % 3 * 5);
                int size = 34 - t;
                if (size > 6) galaxy(g, tx + (int) (Math.cos(a) * far),
                        ty + (int) (Math.sin(a) * far * 0.7), size, t * 0.6 + i);
            }
            if (t < 16) {
                for (Unit u : targets) {
                    sparks(g, u.getX() + 30, u.getY() + 60 - u.getSpriteHeight() / 2, t, 12, 8);
                }
            }
        }
    }   

    // Big Bang wave: a torn cone of space with galaxies riding inside, t goes 0 to 23
    private static void wave(Graphics g, int bx, int by, int tx, int ty, int t) {
        double len = Math.max(1, Math.hypot(tx - bx, ty - by));
        double ux = (tx - bx) / len, uy = (ty - by) / len; // forward
        double fade = Math.min(8, 24 - t) / 8.0;           // thins out at the end
        int head = Math.min(720, (t + 1) * 150);           // shoots out fast

        // body: jagged purple and red edges, a black void, a white core
        for (int s = 0; s <= head; s += 8) {
            int flow = s / 8 - t * 4; // makes the texture rush forward
            int half = (int) ((beamWidth(s) + Math.floorMod(flow * 37, 7) * 4) * fade);
            for (int o = -half; o <= half; o += 8) {
                double edge = Math.abs(o) / (double) Math.max(1, half);
                boolean streak = Math.floorMod(flow + o / 8 * 5, 13) < 3; // speed lines
                Color c = edge > 0.8 ? PURPLE
                        : edge > 0.62 ? RED
                        : edge > 0.24 ? (streak ? PURPLE : DARK) // the void
                        : Color.WHITE;
                block(g, (int) (bx + ux * s - uy * o), (int) (by + uy * s + ux * o), 12, c);
            }
        }

        // two strands twisting around the core
        for (int s = 0; s <= head; s += 6) {
            for (int side = -1; side <= 1; side += 2) {
                double o = side * Math.sin(s * 0.035 - t * 0.9) * beamWidth(s) * 0.45 * fade;
                block(g, (int) (bx + ux * s - uy * o), (int) (by + uy * s + ux * o), 12,
                        side < 0 ? Color.WHITE : BLUE);
            }
        }

        // shock rings racing down the beam
        for (int i = 0; i < 3; i++) {
            int s = (t * 34 + i * 240) % 720;
            if (s > head) continue;
            double wide = (beamWidth(s) + 40) * fade;
            for (int k = 0; k < 40; k++) {
                double a = k * Math.PI / 20;
                double o = Math.cos(a) * wide, f = Math.sin(a) * wide * 0.25;
                block(g, (int) (bx + ux * (s + f) - uy * o), (int) (by + uy * (s + f) + ux * o), 8,
                        k % 2 == 0 ? Color.WHITE : PURPLE);
            }
        }

        // galaxies carried along inside it
        for (int i = 0; i < 5; i++) {
            int s = (t * 26 + i * 140) % 700;
            if (s > head || s < 40) continue;
            double o = (i % 3 - 1) * beamWidth(s) * 0.6 * fade;
            int px = (int) (bx + ux * s - uy * o), py = (int) (by + uy * s + ux * o);
            int size = (int) ((36 + i % 3 * 8) * fade);
            disc(g, px, py, size * 3 / 4, DARK); // dark backing so it stands out
            galaxy(g, px, py, size, t * 0.8 + i);
        }

        // the source: a spinning galaxy pulling in sparks
        int r = (int) (62 * fade) + t % 2 * 8;
        disc(g, bx, by, r, PURPLE);
        disc(g, bx, by, r - 14, DARK);
        galaxy(g, bx, by, r, t * 1.3);
        for (int i = 0; i < 14; i++) {
            double a = i * Math.PI / 7 + t * 0.2;
            int far = (int) ((r + 50 - (t * 9 + i * 13) % 50) * fade);
            block(g, bx + (int) (Math.cos(a) * far), by + (int) (Math.sin(a) * far), 8,
                    i % 2 == 0 ? Color.WHITE : RED);
        }
    }

    // the arena turns into deep space while the beam fires, t goes 0 to 23
    private static void voidSky(Graphics g, int t) {
        double fade = Math.min(6, 24 - t) / 6.0; // lights come back at the end

        g.setColor(new Color(8, 0, 20, (int) (190 * fade)));
        g.fillRect(-20, 0, 740, 450);
        if (t % 6 < 2) { // red pulse
            g.setColor(new Color(230, 30, 60, (int) (50 * fade)));
            g.fillRect(-20, 0, 740, 450);
        }

        // stars streaking past
        for (int i = 0; i < 60; i++) {
            int speed = 14 + i % 4 * 10;
            int x = 720 - Math.floorMod(i * 97 + t * speed, 760);
            int y = Math.floorMod(i * 53 + t * speed / 2, 450);
            g.setColor(new Color(i % 5 == 0 ? 230 : 190, i % 5 == 0 ? 30 : 200,
                    255, (int) (220 * fade)));
            for (int k = 0; k < 2 + i % 4; k++) { // pixel tail
                g.fillRect((x + k * 8) / 4 * 4, (y - k * 4) / 4 * 4, 4, 4);
            }
        }

        // stepped dark edges, so the eye goes to the beam
        g.setColor(new Color(0, 0, 0, (int) (55 * fade)));
        for (int i = 1; i <= 4; i++) {
            int e = i * 18;
            g.fillRect(-20, 0, 740, e);
            g.fillRect(-20, 450 - e, 740, e);
            g.fillRect(-20, e, e + 20, 450 - e * 2);
            g.fillRect(720 - e - 20, e, e + 20, 450 - e * 2);
        }
    }

    // half the beam's thickness, s pixels away from the source
    private static int beamWidth(int s) {
        return Math.min(84, 22 + s / 4);
    }

    // the two slash pictures from the sheet, t goes 0 to 11
    private static void drawCloseUp(Graphics g, int t) {
        g.setColor(DARK);
        g.fillRect(-20, 0, 740, 450);
        for (int i = 0; i < 30; i++) {
            g.setColor(i % 2 == 0 ? RED : PURPLE);
            g.fillRect(700 - (t * 80 + i * 131) % 900, 50 + (i * 47) % 350,
                    70 + i % 5 * 30, 2 + i % 3);
        }
        if (SLASH != null) {
            double sx = SLASH.getWidth(null) / 1536.0, sy = SLASH.getHeight(null) / 1024.0;
            boolean second = t >= 6;
            int left = second ? 598 : 8, right = second ? 1532 : 534;
            int top = second ? 178 : 244, bottom = second ? 790 : 766;
            int h = 320 + t * 4;
            int w = (right - left) * h / (bottom - top);
            int cx = 350 + (second ? (t % 2 == 0 ? 7 : -7) : 0);
            g.drawImage(SLASH, cx - w / 2, 225 - h / 2, cx + w / 2, 225 + h / 2,
                    (int) (left * sx), (int) (top * sy),
                    (int) (right * sx), (int) (bottom * sy), null);
        }
        g.setColor(Color.BLACK);
        g.fillRect(-20, 0, 740, 50);
        g.fillRect(-20, 400, 740, 50);
        if (t == 6) flash(g, 160);
    }

    public static int shake(boolean phase2, int age) {
        int power;
        if (!phase2) power = age >= 24 && age < 32 ? 32 - age : 0;
        else power = age >= 44 && age < 62 ? 64 - age
                : age >= 32 && age < 44 ? 5 : age >= 8 && age < 20 ? 3 : 0;
        return age % 2 == 0 ? power : -power;
    }

    // a three-armed spiral of squares
    private static void galaxy(Graphics g, int x, int y, int r, double spin) {
        disc(g, x, y, r * 2 / 3, new Color(80, 30, 140, 110)); // body behind the arms
        for (int arm = 0; arm < 3; arm++) {
            for (int k = 1; k <= 16; k++) {
                double a = arm * Math.PI * 2 / 3 + k * 0.28 + spin;
                double d = r * k / 16.0;
                Color c = k < 5 ? Color.WHITE : k < 9 ? BLUE : k < 13 ? PURPLE : RED;
                block(g, x + (int) (Math.cos(a) * d), y + (int) (Math.sin(a) * d * 0.65),
                        Math.max(4, r / 6 - k / 4), c);
            }
        }
        block(g, x, y, Math.max(6, r / 4), Color.WHITE);
    }

    // snapped to a 4 pixel grid so it stays blocky
    private static void block(Graphics g, int x, int y, int size, Color color) {
        int s = Math.max(4, size / 4 * 4);
        g.setColor(color);
        g.fillRect((x - s / 2) / 4 * 4, (y - s / 2) / 4 * 4, s, s);
    }

    private static void disc(Graphics g, int x, int y, int r, Color color) {
        g.setColor(color);
        for (int dy = -r; dy < r; dy += 8) {
            int half = (int) Math.sqrt(Math.max(0, r * r - (dy + 4) * (dy + 4))) / 8 * 8;
            g.fillRect(x - half, y + dy, half * 2, 8);
        }
    }

    private static void ring(Graphics g, int x, int y, int r, int size, Color color) {
        int count = Math.max(12, r / 4);
        for (int i = 0; i < count; i++) {
            double a = i * Math.PI * 2 / count;
            block(g, x + (int) (Math.cos(a) * r), y + (int) (Math.sin(a) * r * 0.65), size, color);
        }
    }

    private static void sparks(Graphics g, int x, int y, int t, int count, int speed) {
        for (int i = 0; i < count; i++) {
            double a = i * Math.PI * 2 / count + i % 3;
            int far = Math.max(0, t) * (speed + i % 4 * 2);
            block(g, x + (int) (Math.cos(a) * far), y + (int) (Math.sin(a) * far), 12 - t,
                    i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? RED : PURPLE);
        }
    }

    private static void dim(Graphics g, int alpha) {
        g.setColor(new Color(15, 0, 25, Math.max(0, Math.min(255, alpha))));
        g.fillRect(-20, 0, 740, 450);
    }

    private static void flash(Graphics g, int alpha) {
        g.setColor(new Color(255, 255, 255, alpha));
        g.fillRect(-20, 0, 740, 450);
    }
}