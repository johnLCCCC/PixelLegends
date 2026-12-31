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
        if (phase2) drawStorm(g, x, floor, targets, tx, ty, age);
        else drawOrbs(g, x, floor - boss.getSpriteHeight(), targets, age);
    }

    private static void drawOrbs(Graphics g, int x, int top, List<? extends Unit> targets, int age) {
        int gx = x - 20, gy = top - 25;
        dim(g, age < 24 ? Math.min(120, age * 12) : Math.max(0, 120 - (age - 24) * 11));

        if (age < 14) { // one galaxy grows above his head
            galaxy(g, gx, gy, 12 + age * 4, age * 0.5);
            return;
        }

        int i = 0;
        for (Unit u : targets) {
            int ux = u.getX() + 30;
            int uy = u.getY() + 60 - u.getSpriteHeight() / 2;
            if (age < 24) { // it splits and each piece arcs to a hero
                for (int back = 2; back >= 0; back--) {
                    double p = Math.max(0, (age - 14) / 10.0 - back * 0.09);
                    int px = (int) (gx + (ux - gx) * p);
                    int py = (int) (gy + (uy - gy) * p - Math.sin(Math.PI * p) * (30 + i * 22));
                    if (back == 0) galaxy(g, px, py, 24, age * 0.9 + i);
                    else block(g, px, py, 14 - back * 4, PURPLE);
                }
            } else { // small galaxy bursts
                int t = age - 24;
                if (t < 4) galaxy(g, ux, uy, 34 + t * 8, age);
                ring(g, ux, uy, 12 + t * 7, 8, t % 2 == 0 ? Color.WHITE : PURPLE);
                sparks(g, ux, uy, t, 14, 7);
            }
            i++;
        }
        if (age == 24 || age == 25) flash(g, 110);
    }

    private static void drawStorm(Graphics g, int x, int floor,
            List<? extends Unit> targets, int tx, int ty, int age) {
        int bx = x - 170, by = floor - 160; // where the galaxies are crushed

        if (age >= 20 && age < 32) { // close-up wind-up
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

        dim(g, age < 48 ? Math.min(175, age * 14) : Math.max(0, 175 - (age - 48) * 8));

        if (age < 20) { // two galaxies are dragged in
            int far = Math.max(0, 14 - age) * 14;
            galaxy(g, bx - 90 - far, by - 20, 62, age * 0.35);
            galaxy(g, bx + 120 + far, by - 60, 62, -age * 0.35);
        } else if (age < 38) { // crushed together
            int gap = Math.max(0, 37 - age) * 18;
            galaxy(g, bx - gap, by, 55, age * 0.8);
            galaxy(g, bx + gap, by, 55, -age * 0.8);
            sparks(g, bx, by, age - 32, 18, 9);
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