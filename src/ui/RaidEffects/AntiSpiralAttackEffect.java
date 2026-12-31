package ui.RaidEffects;

import entity.Unit;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import util.SpriteLoader;

// Phase 1: Galaxy Shuriken. Phase 2: Infinity Big Bang Storm. All chunky pixels.
public class AntiSpiralAttackEffect {
    private static final Image SLASH = SpriteLoader.load("assets/effects/AntiSpiralSlash.png");
    private static final Image CIRCLE = SpriteLoader.load("assets/effects/AntiSpiralMagicCircle.png");

    private static final Color RED = new Color(230, 30, 60);
    private static final Color PURPLE = new Color(140, 60, 230);
    private static final Color BLUE = new Color(130, 190, 255);
    private static final Color DARK = new Color(12, 0, 22);

    private static Unit lastBoss;       // used to alternate the Phase 2 attacks
    private static int lastAge, attack;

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
        if (!phase2) {
            drawOrbs(g, x, floor, boss.getSpriteHeight(), targets, age);
            return;
        }
        if (boss != lastBoss) { // new fight
            lastBoss = boss;
            attack = 0;
            lastAge = Integer.MAX_VALUE;
        }
        if (age < lastAge) attack++; // the age restarted, so this is a new attack
        lastAge = age;
        if (attack % 2 == 1) drawStorm(g, x, floor, boss.getSpriteHeight(), targets, tx, ty, age);
        else drawRain(g, x, floor, boss.getSpriteHeight(), targets, age);
    }

    // a circle splits above each hero, locks on, then fires straight down
    private static void drawRain(Graphics g, int x, int floor, int h,
            List<? extends Unit> targets, int age) {
        dim(g, age < 60 ? Math.min(150, age * 12) : (71 - age) * 12);
        int sx = x - h * 3 / 5, sy = floor - h * 7 / 10; // where the first circle opens

        if (age < 14) {
            sigil(g, sx, sy, 16 + age * 5, age * 0.2);
            return;
        }

        int mid = 0;
        for (Unit u : targets) mid += u.getX() + 30;
        mid /= targets.size();
        List<Unit> line = new ArrayList<>(targets); // left to right, so beams don't cross
        line.sort(Comparator.comparingInt(Unit::getX));

        int i = 0;
        for (Unit u : line) {
            int ux = u.getX() + 30, feet = u.getY() + 60;
            int cx = Math.max(60, mid - (line.size() - 1) * 50) + i * 100; // a row in the sky
            int cy = i % 2 == 0 ? 112 : 132;
            int hy = feet - u.getSpriteHeight() / 2;

            if (age < 26) { // splits off and flies over
                double p = (age - 14) / 11.0;
                p = 1 - (1 - p) * (1 - p);
                int px = (int) (sx + (cx - sx) * p), py = (int) (sy + (cy - sy) * p);
                sigil(g, px, py, (int) (80 - 42 * p), age * 0.3 + i);
            } else if (age < 44) { // lock on: faster spin, aim line, target on the floor
                int t = age - 26;
                for (int k = t % 3; k < 16; k += 3) {
                    block(g, cx + (ux - cx) * k / 16, cy + (hy - cy) * k / 16, 4, RED);
                }
                ring(g, ux, feet, Math.max(22, 60 - t * 3), t % 4 < 2 ? RED : Color.WHITE);
                sigil(g, cx, cy, 40, t * t * 0.03 + i);
                for (int k = 0; k < 6; k++) { // energy pulled into the circle
                    double a = k * Math.PI / 3 + t * 0.3;
                    int far = 66 - (t * 7 + k * 11) % 55;
                    block(g, cx + (int) (Math.cos(a) * far), cy + (int) (Math.sin(a) * far / 2),
                            8, k % 2 == 0 ? Color.WHITE : PURPLE);
                }
            } else { // fire
                int t = age - 44;
                double fade = Math.min(1, (18 - t) / 6.0); // beam thins out
                if (fade > 0) {
                    beam(g, cx, cy, ux, feet - 8, (int) (36 * fade), t);
                    ring(g, ux, feet, 20 + t % 6 * 10, t % 2 == 0 ? Color.WHITE : RED);
                    sparks(g, ux, feet, t % 8, 10, 6);
                }
                int r = t < 18 ? 44 : 44 - (t - 18) * 4; // circle closes after
                if (r > 0) sigil(g, cx, cy, r, t * 0.6 + i);
            }
            i++;
        }
        if (age == 44 || age == 45) flash(g, 150);
    }

    // both circle designs stacked, lying flat and spinning against each other
    private static void sigil(Graphics g, int x, int y, int r, double spin) {
        if (CIRCLE == null || r <= 0) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.scale(1, 0.5);
        g2.setColor(new Color(230, 30, 60, 140)); // glow so the black lines show
        g2.fillOval(-r, -r, r * 2, r * 2);
        double k = CIRCLE.getWidth(null) / 1774.0;
        for (int which = 1; which >= 0; which--) { // swirl behind, sigil on top
            int left = which == 0 ? 15 : 902, top = which == 0 ? 5 : 13;
            int size = which == 0 ? r : r * 5 / 4;
            Graphics2D g3 = (Graphics2D) g2.create();
            g3.rotate(which == 0 ? spin : -spin * 1.5);
            g3.drawImage(CIRCLE, -size, -size, size, size, (int) (left * k), (int) (top * k),
                    (int) ((left + 840) * k), (int) ((top + 840) * k), null);
            g3.dispose();
        }
        g2.dispose();
        for (int i = 0; i < 24; i++) { // bright rim so the dark art reads
            double a = i * Math.PI / 12 + spin;
            block(g, x + (int) (Math.cos(a) * r), y + (int) (Math.sin(a) * r / 2), 4,
                    i % 3 == 0 ? Color.WHITE : RED);
        }
    }

    // a straight beam: purple edge, red middle, white core, with bumps running down
    private static void beam(Graphics g, int x1, int y1, int x2, int y2, int width, int t) {
        Color[] colors = {PURPLE, RED, Color.WHITE};
        int steps = Math.max(1, (int) Math.hypot(x2 - x1, y2 - y1) / 8);
        for (int layer = 0; layer < 3; layer++) {
            for (int k = 0; k <= steps; k++) {
                int bump = layer < 2 ? Math.floorMod(k - t * 3, 4) * 3 : 0;
                block(g, x1 + (x2 - x1) * k / steps, y1 + (y2 - y1) * k / steps,
                        width * (3 - layer) / 3 + bump, colors[layer]);
            }
        }
    }

    // a flat ring of squares on the floor
    private static void ring(Graphics g, int x, int y, int r, Color color) {
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8;
            block(g, x + (int) (Math.cos(a) * r), y + (int) (Math.sin(a) * r * 0.35), 8, color);
        }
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

    private static void drawStorm(Graphics g, int x, int floor, int h,
            List<? extends Unit> targets, int tx, int ty, int age) {
        int bx = x - 170, by = floor - 160; // where the galaxies are crushed
        double aim = Math.atan2(ty - by, tx - bx);

        if (attack == 1 && age >= 20 && age < 32) { // close-up wind-up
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

        if (age >= 48) { // the Big Bang wave
            int t = age - 48;
            double fade = Math.min(8, 24 - t) / 8.0;
            voidSky(g, t);
            portal(g, 1, bx, by, (int) (125 * fade), aim, t * 0.6);
            wave(g, bx, by, tx, ty, t);
            hits(g, targets, bx, by, t);
            return;
        }

        dim(g, Math.min(175, age * 14));
        // his upper hands in AntiSpiralPhase2.png
        int lx = x - h * 36 / 100, rx = x + h * 38 / 100, hy = floor - h * 68 / 100;

        if (age < 32) { // his hands pull two galaxies in and hold them
            double p = Math.min(1, age / 14.0);
            int ax = (int) (-60 + (lx + 60) * p), cx = (int) (760 + (rx - 760) * p);
            int ay = (int) (60 + (hy - 60) * p);
            for (int k = 1; k < 8 && age < 20; k++) { // energy from each hand
                Color c = k % 2 == age % 2 ? RED : PURPLE;
                block(g, lx + (ax - lx) * k / 8, hy + (ay - hy) * k / 8, 12, c);
                block(g, rx + (cx - rx) * k / 8, hy + (ay - hy) * k / 8, 12, c);
            }
            galaxy(g, ax, ay, 48, age * 0.35);
            galaxy(g, cx, ay, 48, -age * 0.35);
            return;
        }

        // the sigil circle opens where the ball forms
        portal(g, 0, bx, by, Math.min(115, (age - 31) * 23), aim, age * 0.15);

        if (age < 38) { // slammed together in front of him
            double p = Math.min(1, (age - 32) / 5.0);
            p *= p;
            int y = (int) (hy + (by - hy) * p);
            galaxy(g, (int) (lx + (bx - lx) * p), y, 52, age * 0.8);
            galaxy(g, (int) (rx + (bx - rx) * p), y, 52, -age * 0.8);
            if (age >= 36) sparks(g, bx, by, age - 36, 18, 9);
        } else { // one ball, then thrown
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
        }
    }

    // one of the two magic circles (0 = sigil, 1 = swirl), turned to face the beam
    private static void portal(Graphics g, int which, int x, int y, int r,
            double aim, double spin) {
        if (CIRCLE == null || r <= 0) return;
        disc(g, x, y, r * 2 / 3, new Color(230, 30, 60, 70)); // glow so the black lines show
        double k = CIRCLE.getWidth(null) / 1774.0;
        int sx = which == 0 ? 15 : 902, sy = which == 0 ? 5 : 13; // 840 px squares
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.rotate(aim);
        g2.scale(0.55, 1); // squashed, so it looks like it stands in the beam's way
        g2.rotate(spin);
        g2.drawImage(CIRCLE, -r, -r, r, r, (int) (sx * k), (int) (sy * k),
                (int) ((sx + 840) * k), (int) ((sy + 840) * k), null);
        g2.dispose();
    }

    // Big Bang wave: passes through the team, t goes 0 to 23
    private static void wave(Graphics g, int bx, int by, int tx, int ty, int t) {
        double len = Math.max(1, Math.hypot(tx - bx, ty - by));
        double ux = (tx - bx) / len, uy = (ty - by) / len; // forward
        double fade = Math.min(8, 24 - t) / 8.0;           // thins out at the end
        int head = Math.min(720, (t + 1) * 150);           // shoots out fast

        for (int s = 0; s <= head; s += 8) {
            int flow = s / 8 - t * 4;
            int half = (int) ((beamWidth(s) + Math.floorMod(flow * 37, 7) * 3) * fade);
            for (int o = -half; o <= half; o += 8) {
                double edge = Math.abs(o) / (double) Math.max(1, half);
                Color c = edge > 0.75 ? PURPLE : edge > 0.45 ? RED : Color.WHITE;
                block(g, (int) (bx + ux * s - uy * o), (int) (by + uy * s + ux * o), 12, c);
            }
        }

        for (int i = 0; i < 3; i++) { // a few galaxies riding inside
            int s = (t * 26 + i * 230) % 690;
            if (s > head || s < 60) continue;
            int px = (int) (bx + ux * s), py = (int) (by + uy * s);
            int size = (int) (36 * fade);
            disc(g, px, py, size * 3 / 4, DARK);
            galaxy(g, px, py, size, t * 0.8 + i);
        }

        disc(g, bx, by, (int) ((30 + t % 2 * 6) * fade), Color.WHITE); // the source
    }

    // where the beam meets each hero: a jagged burst and debris thrown back
    private static void hits(Graphics g, List<? extends Unit> targets, int bx, int by, int t) {
        if (t < 1 || t > 21) return; // the beam needs a moment to arrive
        for (Unit u : targets) {
            int x = u.getX() + 30, y = u.getY() + 60 - u.getSpriteHeight() / 2;
            double back = Math.atan2(by - y, bx - x); // toward the source

            for (int i = 0; i < 12; i++) { // burst, flickers every tick
                double a = i * Math.PI / 6 + t % 2 * 0.26;
                int reach = i % 2 == 0 ? 58 : 36;
                for (int r = 12; r < reach; r += 6) {
                    block(g, x + (int) (Math.cos(a) * r), y + (int) (Math.sin(a) * r),
                            Math.max(4, 20 - r / 4), t % 2 == 0 ? Color.WHITE : RED);
                }
            }
            disc(g, x, y, 30 + t % 2 * 8, DARK); // dark ring so the hero stands out
            disc(g, x, y, 22 + t % 2 * 8, Color.WHITE);

            for (int i = 0; i < 8; i++) { // debris splashing back off them
                double a = back + (i % 2 == 0 ? 1 : -1) * (0.5 + i * 0.12);
                int far = (t * 11 + i * 17) % 90;
                block(g, x + (int) (Math.cos(a) * far),
                        y + (int) (Math.sin(a) * far) + far * far / 220,
                        16 - far / 8, i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? RED : PURPLE);
            }
        }
    }

    // half the beam's thickness, s pixels away from the source
    private static int beamWidth(int s) {
        return Math.min(84, 22 + s / 4);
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

        for (int i = 0; i < 60; i++) { // stars streaking past
            int speed = 14 + i % 4 * 10;
            int x = 720 - Math.floorMod(i * 97 + t * speed, 760);
            int y = Math.floorMod(i * 53 + t * speed / 2, 450);
            g.setColor(new Color(i % 5 == 0 ? 230 : 190, i % 5 == 0 ? 30 : 200,
                    255, (int) (220 * fade)));
            for (int k = 0; k < 2 + i % 4; k++) {
                g.fillRect((x + k * 8) / 4 * 4, (y - k * 4) / 4 * 4, 4, 4);
            }
        }

        g.setColor(new Color(0, 0, 0, (int) (55 * fade))); // stepped dark edges
        for (int i = 1; i <= 4; i++) {
            int e = i * 18;
            g.fillRect(-20, 0, 740, e);
            g.fillRect(-20, 450 - e, 740, e);
            g.fillRect(-20, e, e + 20, 450 - e * 2);
            g.fillRect(720 - e - 20, e, e + 20, 450 - e * 2);
        }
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