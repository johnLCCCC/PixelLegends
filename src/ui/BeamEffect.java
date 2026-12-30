package ui;

import entity.Unit;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.util.List;
import util.SpriteLoader;

// Boro Breath: smoothly animates all 6 sprite frames from charge -> blast -> dissipation
public class BeamEffect {
    public static final int TICKS = 48; // 6 frames paced cleanly across 48 ticks
    public static final int HIT = 22;   // tick when full beam impacts the team

    private static final Image SHEET = SpriteLoader.load("assets/effects/WarlordBeam.png");

    // Normalized frame bounds (left%, top%, right%, bottom%) for all 6 rows
    private static final double[][] NORM_FRAMES = {
        {0.790, 0.028, 0.985, 0.134}, // 0: small orb (ticks 0–7)
        {0.610, 0.173, 0.988, 0.309}, // 1: big orb (ticks 8–15)
        {0.000, 0.329, 0.988, 0.495}, // 2: shooting burst beam (ticks 16–21)
        {0.000, 0.507, 0.988, 0.658}, // 3: full sustained beam (ticks 22–34)
        {0.000, 0.685, 0.988, 0.807}, // 4: breaking / sputtering beam (ticks 35–41)
        {0.050, 0.845, 0.988, 0.956}  // 5: smoke & fading embers (ticks 42–47)
    };

    public static void draw(Graphics g, Unit dragon, List<? extends Unit> targets, int age) {
        if (SHEET == null || targets.isEmpty() || age < 0 || age >= TICKS) return;

        int sheetW = SHEET.getWidth(null);
        int sheetH = SHEET.getHeight(null);
        if (sheetW <= 0 || sheetH <= 0) return;

        // Mouth position inside the dragon sprite: 14% from left, 43% from top
        int h = dragon.getSpriteHeight();
        int w = h * 83 / 76;
        int mx = dragon.getX() + 30 - w / 2 + w * 14 / 100;
        int my = dragon.getY() + 60 - h + h * 43 / 100;

        // Average center of the target team
        int tx = 0, ty = 0;
        for (Unit u : targets) {
            tx += u.getX() + 30;
            ty += u.getY() + 60 - u.getSpriteHeight() / 2;
        }
        tx /= targets.size();
        ty /= targets.size();

        // Smoothly ramp up and fade out the arena darken tint
        int bgAlpha = age < 16 ? age * 7
                : age < 35 ? 115
                : Math.max(0, 115 - (age - 35) * 9);
        g.setColor(new Color(40, 5, 0, bgAlpha));
        g.fillRect(-20, 0, 740, 450);

        // =========================================================================
        // FRAMES 0 & 1 (Ticks 0–15): Charging Orbs at the Dragon's Mouth
        // =========================================================================
        if (age < 16) {
            // Inward-pulling energy particles
            for (int i = 0; i < 20; i++) {
                double a = i * Math.PI / 10 + age * 0.08;
                int far = 95 - (age * 7 + i * 13) % 85;
                g.setColor(i % 3 == 0 ? Color.WHITE : new Color(255, 140, 30));
                g.fillRect(mx + (int) (Math.cos(a) * far), my + (int) (Math.sin(a) * far), 5, 5);
            }

            // Frame 0 for ticks 0–7, Frame 1 for ticks 8–15
            int idx = (age < 8) ? 0 : 1;
            double localProgress = (age % 8) / 8.0; // 0.0 -> 1.0 within each frame

            int sx1 = (int) (NORM_FRAMES[idx][0] * sheetW);
            int sy1 = (int) (NORM_FRAMES[idx][1] * sheetH);
            int sx2 = (int) (NORM_FRAMES[idx][2] * sheetW);
            int sy2 = (int) (NORM_FRAMES[idx][3] * sheetH);

            // Smoothly grow from small spark (0.28) to full charged orb (0.58) with rapid vibration
            double baseScale = (idx == 0)
                    ? (0.28 + localProgress * 0.14)
                    : (0.42 + localProgress * 0.16);
            double pulse = (age % 2 == 0) ? 0.025 : -0.015;
            double s = baseScale + pulse;

            int half = (int) ((sy2 - sy1) * s / 2);
            int len = (int) ((sx2 - sx1) * s);

            g.drawImage(SHEET,
                    mx - len + half / 3, my - half,
                    mx + half / 3, my + half,
                    sx1, sy1, sx2, sy2, null);
            return;
        }

        // =========================================================================
        // FRAMES 2, 3, 4 & 5 (Ticks 16–47): Firing, Sustaining, Breaking, Smoke
        // =========================================================================
        int frame;
        if (age < HIT) {
            frame = 2; // Ticks 16–21: Burst beam shooting out
        } else if (age < 35) {
            frame = 3; // Ticks 22–34: Full sustained beam
        } else if (age < 42) {
            frame = 4; // Ticks 35–41: Breaking / sputtering beam
        } else {
            frame = 5; // Ticks 42–47: Smoke & fading embers
        }

        int sx1 = (int) (NORM_FRAMES[frame][0] * sheetW);
        int sy1 = (int) (NORM_FRAMES[frame][1] * sheetH);
        int sx2 = (int) (NORM_FRAMES[frame][2] * sheetW);
        int sy2 = (int) (NORM_FRAMES[frame][3] * sheetH);

        int fullLength = (int) Math.hypot(tx - mx, ty - my) + 400;

        // Frame 2 shoots outward from 15% -> 100% length; Frames 3–5 hold full reach
        double shootProgress = (frame == 2)
                ? 0.15 + 0.85 * ((double) (age - 16) / (HIT - 16))
                : 1.0;
        int length = Math.max(30, (int) (fullLength * shootProgress));

        // Thickness transitions smoothly: widens on impact, narrows as it breaks apart
        double heightScale = 0.38;
        if (frame == 2) {
            heightScale = 0.30 + 0.08 * shootProgress;
        } else if (frame == 3) {
            heightScale = 0.40 + ((age % 2 == 0) ? 0.03 : -0.02); // high-energy flicker
        } else if (frame == 4) {
            double breakProgress = (age - 35) / 7.0;
            heightScale = 0.38 - breakProgress * 0.08;
        } else if (frame == 5) {
            heightScale = 0.32;
        }
        int half = (int) ((sy2 - sy1) * heightScale);

        // Smooth alpha fade-out during Frame 5 (smoke)
        float alpha = 1.0f;
        if (frame == 5) {
            alpha = Math.max(0.0f, 1.0f - (age - 42) / 6.0f);
        }

        Graphics2D g2 = (Graphics2D) g.create();
        Composite oldComp = g2.getComposite();
        if (alpha < 1.0f) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        }

        g2.translate(mx, my);
        g2.rotate(Math.atan2(ty - my, tx - mx) - Math.PI);

        // Slight horizontal UV/offset jitter during Frame 3 so the fire feels alive and roaring
        int jitterX = (frame == 3 && age % 2 == 0) ? -12 : 0;
        g2.drawImage(SHEET,
                -length + jitterX, -half,
                15, half,
                sx1, sy1, sx2, sy2, null);

        g2.setComposite(oldComp);
        g2.dispose();

        // Add-on 1: Muzzle shockwave rings when the beam first erupts (ticks 16–24)
        if (age >= 16 && age < 25) {
            int mAge = age - 16;
            int ringW = 24 + mAge * 12;
            int ringH = 50 + mAge * 22;
            int ringAlpha = Math.max(0, 220 - mAge * 24);
            g.setColor(new Color(255, 220, 120, ringAlpha));
            g.drawOval(mx - ringW / 2, my - ringH / 2, ringW, ringH);
            g.drawOval(mx - ringW / 2 - 2, my - ringH / 2 - 2, ringW + 4, ringH + 4);
        }

        // Add-on 2: Stray sparks rising along the beam body while firing (ticks 16–38)
        if (age >= 16 && age < 39) {
            for (int i = 0; i < 14; i++) {
                double ratio = ((age * 19 + i * 37) % 100) / 100.0;
                if (ratio > shootProgress) continue; // only spawn sparks where the beam has reached
                int bx = mx + (int) ((tx - mx) * ratio);
                int by = my + (int) ((ty - my) * ratio) - ((age * 3 + i * 11) % 35);
                g.setColor(i % 2 == 0 ? new Color(255, 230, 100) : new Color(255, 110, 30));
                g.fillRect(bx, by, 4, 4);
            }
        }

        if (age < HIT) return;
        int t = age - HIT;

        // Add-on 3: Scorch marks and individual hit sparks on every target unit
        for (Unit u : targets) {
            int ux = u.getX() + 30;
            int uy = u.getY() + 60;
            int groundAlpha = Math.max(0, 160 - t * 6);
            g.setColor(new Color(20, 10, 10, groundAlpha));
            g.fillRect(ux - 28, uy - 6, 56, 10);

            if (t < 12) {
                int uHitY = uy - u.getSpriteHeight() / 2;
                g.setColor(new Color(255, 240, 180, Math.max(0, 230 - t * 19)));
                g.fillRect(ux - 12 - t * 2, uHitY - 4, 6, 6);
                g.fillRect(ux + 8 + t * 2, uHitY + 6, 6, 6);
            }
        }

        // Phase 3: Impact explosion and embers on the target team
        if (t < 15) {
            int r = 35 + t * 10;
            int fade = Math.max(0, 230 - t * 15);
            g.setColor(new Color(220, 50, 10, fade * 2 / 3));
            g.fillOval(tx - r, ty - r * 3 / 4, r * 2, r * 3 / 2);
            g.setColor(new Color(255, 160, 30, fade));
            g.fillOval(tx - r * 2 / 3, ty - r / 2, r * 4 / 3, r);
            g.setColor(new Color(255, 245, 200, fade));
            g.fillOval(tx - r / 3, ty - r / 4, r * 2 / 3, r / 2);
        }
        for (int i = 0; i < 40; i++) {
            double a = i * Math.PI / 20;
            int far = 20 + t * (5 + i % 4 * 2);
            int size = Math.max(0, 8 - t / 3);
            g.setColor(i % 3 == 0 ? new Color(255, 230, 90) : new Color(255, 100, 20));
            g.fillRect(tx + (int) (Math.cos(a) * far),
                    ty + (int) (Math.sin(a) * far * 0.7) + t * t / 5, size, size);
        }
        if (t < 4) {
            g.setColor(new Color(255, 190, 90, 160 - t * 40));
            g.fillRect(-20, 0, 740, 450);
        }
    }

    public static int shake(int age) {
        int power = age >= HIT && age < HIT + 14 ? HIT + 14 - age : age >= 8 && age < 16 ? 2 : 0;
        return age % 2 == 0 ? power : -power;
    }
}
