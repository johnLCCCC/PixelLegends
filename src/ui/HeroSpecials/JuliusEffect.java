package ui.HeroSpecials;

import entity.Unit;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.util.List;
import util.SpriteLoader;

/**
 * Julius's time-magic special effect.
 * Draw-only class: SpecialEffects supplies age and keeps its existing time-stop hold.
 */
public final class JuliusEffect {
    public static final int TICKS = 72;

    private static final Image MAGIC_CIRCLE =
            SpriteLoader.load("assets/effects/juliusMagicCircle.png");
    private static final Image CLOCK_SHEET =
            SpriteLoader.load("assets/effects/juliusClock.png");

    private static final int CIRCLE_CELL = 704;
    private static final int CLOCK_CELL = 416;
    private static final Color CYAN = new Color(100, 225, 255);
    private static final Color PALE_CYAN = new Color(205, 250, 255);
    private static final Color GOLD = new Color(255, 205, 75);

    private JuliusEffect() { }

    public static void draw(Graphics g, Unit caster, List<? extends Unit> enemies, int age) {
        if (caster == null || enemies == null || enemies.isEmpty()) return;

        int[] center = getEnemyCenter(enemies);
        int cx = center[0];
        int cy = center[1];
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            // CAST: rune circle opens, with small motes gathering toward its center.
            if (age < 11) {
                float p = ease(age / 10.0f);
                drawRotated(g2, MAGIC_CIRCLE, 0, 0, CIRCLE_CELL,
                        cx, cy, (int) (35 + 230 * p), age * 1.8, 0.82f);
                drawClockCell(g2, 0, cx, cy, 90 + (int) (100 * p), -age * 2.0, 0.75f * p);
                drawParticles(g2, cx, cy, age, 10, 105, 0.9f, false);
                return;
            }

            // FORMATION: clock face and orbiting ring lock into place.
            if (age < 21) {
                float p = ease((age - 11) / 9.0f);
                drawRotated(g2, MAGIC_CIRCLE, 0, 0, CIRCLE_CELL,
                        cx, cy, 265, age * 1.15, 0.60f);
                drawClockCell(g2, 2, cx, cy, 180 + (int) (75 * p), age * 1.5, 0.95f);
                drawClockCell(g2, 0, cx, cy, 135, -age * 1.5, 0.65f);
                drawClockGears(g2, cx, cy, age, 0.9f);
                drawCasterAfterimages(g2, caster, age, 0.38f);
                drawParticles(g2, cx, cy, age, 18, 150, 0.85f, false);
                return;
            }

            // CHARGE: switch to the energized cyan circle and compress the energy.
            if (age < 28) {
                float p = (float) Math.sin((age - 21) / 7.0 * Math.PI);
                drawRotated(g2, MAGIC_CIRCLE, CIRCLE_CELL, 0, CIRCLE_CELL,
                        cx, cy, 300, age * 0.35, 0.72f + p * 0.25f);
                drawClockCell(g2, 2, cx, cy, 205, age * 0.8, 0.85f);
                drawClockCell(g2, 0, cx, cy, 155, -age, 0.55f);
                drawClockCell(g2, 4, cx, cy, 75 + (int) (55 * p), 0, 0.35f + p * 0.55f);
                drawClockGears(g2, cx, cy, age, 1f);
                drawCasterAfterimages(g2, caster, age, 0.55f);
                drawParticles(g2, cx, cy, age, 26, 185, 1f, true);
                drawChargeArcs(g2, cx, cy, age, 0.7f + p * 0.3f);
                return;
            }

            // IMPACT / TIME STOP: freeze the battlefield, then hold the impact pose.
            if (age == 28) {
                drawFrozenBattlefield(g2, enemies, 1.0f);
                drawRotated(g2, MAGIC_CIRCLE, CIRCLE_CELL, 0, CIRCLE_CELL,
                        cx, cy, 300, 0, 0.82f);
                drawClockCell(g2, 2, cx, cy, 245, 0, 0.95f);
                drawClockCell(g2, 0, cx, cy, 165, 0, 0.70f);
                drawClockGears(g2, cx, cy, age, 0.82f);
                drawShockwaves(g2, cx, cy, 0, 1f);
                drawImpactFrame(g2, cx, cy, 285, 1f);
                drawParticles(g2, cx, cy, 28, 34, 205, 1f, true);
                return;
            }

            // RELEASE: expanding time ripples, clock fragments, and outward energy.
            if (age < 37) {
                int t = age - 28;
                float p = Math.max(0f, 1f - t / 9.0f);

                // Slowly remove the temporal freeze as time resumes.
                drawFrozenBattlefield(g2, enemies, p * 0.62f);

                drawShockwaves(g2, cx, cy, t, p);
                drawClockCell(g2, 4, cx, cy, 115 + t * 24, 0, p);
                drawClockCell(g2, 3, cx, cy, 190 + t * 10, t * 5, p * 0.9f);
                drawClockGears(g2, cx, cy, age, p * 0.65f);
                drawCasterAfterimages(g2, caster, age, p * 0.45f);
                drawImpactFrame(g2, cx, cy, 285 + t * 25, p * 0.75f);
                drawParticles(g2, cx, cy, age, 38, 245, p, true);
                drawRotated(g2, MAGIC_CIRCLE, CIRCLE_CELL, 0, CIRCLE_CELL,
                        cx, cy, 300 + t * 16, t * 1.4, 0.48f * p);
                return;
            }

            // AFTERGLOW: cracked clock and drifting fragments fade away.
            int t = age - 37;
            float alpha = Math.max(0f, 1f - t / 34.0f);
            drawClockCell(g2, 3, cx, cy + t * 3, 240 + t * 9, t * 4, alpha);
            drawClockCell(g2, 5, cx, cy + t * 2, 210 + t * 8, -t * 3, alpha * 0.75f);
            drawParticles(g2, cx, cy, age, 32, 285, alpha, true);
            drawRotated(g2, MAGIC_CIRCLE, CIRCLE_CELL, 0, CIRCLE_CELL,
                    cx, cy, 300 + t * 12, t * 1.2, alpha * 0.25f);
        } finally {
            g2.dispose();
        }
    }

    private static int[] getEnemyCenter(List<? extends Unit> enemies) {
        int x = 0;
        int y = 0;
        for (Unit enemy : enemies) {
            x += enemy.getX() + 30;
            y += enemy.getY() + 60 - enemy.getSpriteHeight() / 2;
        }
        return new int[]{x / enemies.size(), y / enemies.size()};
    }

    /** Clock atlas: 0=orbit ring, 1=clock beam, 2=clock face, 3=shattered face, 4=burst, 5=crack. */
    private static void drawClockCell(Graphics2D g, int index, int cx, int cy,
                                      int size, double angle, float alpha) {
        if (CLOCK_SHEET == null || alpha <= 0f) return;
        int sx = (index % 3) * CLOCK_CELL;
        int sy = (index / 3) * CLOCK_CELL;
        drawRotated(g, CLOCK_SHEET, sx, sy, CLOCK_CELL, cx, cy, size, angle, alpha);
    }

    private static void drawRotated(Graphics2D g, Image image, int sx, int sy,
                                    int sourceSize, int cx, int cy, int size,
                                    double angle, float alpha) {
        if (image == null || size <= 0 || alpha <= 0f) return;
        float safeAlpha = Math.max(0f, Math.min(1f, alpha));
        Graphics2D layer = (Graphics2D) g.create();
        try {
            layer.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, safeAlpha));
            layer.rotate(Math.toRadians(angle), cx, cy);
            int half = size / 2;
            layer.drawImage(image, cx - half, cy - half, cx + half, cy + half,
                    sx, sy, sx + sourceSize, sy + sourceSize, null);
        } finally {
            layer.dispose();
        }
    }

    /**
     * Darkens the battlefield and marks each target as caught in stopped time.
     * This is visual-only; it does not alter Unit state or combat timing.
     */
/**
 * Battlefield-wide time-stop visual.
 * Dark temporal overlay, scanlines and geometric restraints around enemies.
 * Visual-only: does not modify Unit state or combat timing.
 */
private static void drawFrozenBattlefield(
        Graphics2D g, List<? extends Unit> enemies, float alpha) {

    if (alpha <= 0f) return;

    Graphics2D fx = (Graphics2D) g.create();

    try {
        java.awt.Rectangle clip = fx.getClipBounds();

        int x = clip == null ? 0 : clip.x;
        int y = clip == null ? 0 : clip.y;
        int w = clip == null ? 720 : clip.width;
        int h = clip == null ? 450 : clip.height;

        float a = Math.max(0f, Math.min(1f, alpha));

        // 1. Deep blue temporal overlay.
        fx.setComposite(AlphaComposite.getInstance(
                AlphaComposite.SRC_OVER, a * 0.75f));

        fx.setColor(new Color(3, 12, 35));
        fx.fillRect(x, y, w, h);

        // 2. Subtle horizontal time-distortion scanlines.
        fx.setComposite(AlphaComposite.getInstance(
                AlphaComposite.SRC_OVER, a * 0.16f));

        fx.setColor(PALE_CYAN);

        for (int line = y + 5; line < y + h; line += 9) {
            fx.drawLine(x, line, x + w, line);
        }

        // 3. Frozen enemy restraints.
        if (enemies == null) return;

        for (Unit enemy : enemies) {
            if (enemy == null) continue;

            int ex = enemy.getX() + 30;
            int ey = enemy.getY() + 60
                    - enemy.getSpriteHeight() / 2;

            int ew = 48;
            int eh = Math.max(66, enemy.getSpriteHeight() + 8);

            fx.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER, a * 0.65f));

            // Outer temporal containment ring.
            fx.setStroke(new BasicStroke(2f));
            fx.setColor(CYAN);

            fx.drawOval(
                    ex - ew / 2 - 9,
                    ey - eh / 2 - 9,
                    ew + 18,
                    eh + 18
            );

            // Inner containment ring.
            fx.setStroke(new BasicStroke(1.5f));
            fx.setColor(PALE_CYAN);

            fx.drawOval(
                    ex - ew / 2,
                    ey - eh / 2,
                    ew,
                    eh
            );

            // Diamond-shaped time restraint.
            int halfW = ew / 2 + 15;
            int halfH = eh / 2 + 17;

            int[] diamondX = {
                ex,
                ex + halfW,
                ex,
                ex - halfW
            };

            int[] diamondY = {
                ey - halfH,
                ey,
                ey + halfH,
                ey
            };

            fx.setStroke(new BasicStroke(2f));
            fx.setColor(new Color(130, 235, 255));

            fx.drawPolygon(diamondX, diamondY, 4);

            // Horizontal and vertical temporal restraints.
            fx.setStroke(new BasicStroke(1.5f));

            fx.drawLine(ex - 22, ey - 12, ex + 22, ey - 12);
            fx.drawLine(ex - 17, ey + 10, ex + 17, ey + 10);
            fx.drawLine(ex, ey - eh / 2, ex, ey + eh / 2);

            // Small time-lock symbol above the enemy.
            int lockY = ey - eh / 2 - 23;

            fx.setStroke(new BasicStroke(2f));
            fx.setColor(Color.WHITE);

            fx.drawArc(ex - 4, lockY - 7, 8, 10, 0, 180);
            fx.drawRect(ex - 6, lockY, 12, 9);

            fx.fillRect(ex - 1, lockY + 3, 2, 3);

            // Bright temporal anchor points.
            fx.setColor(PALE_CYAN);

            fx.fillRect(ex - 2, ey - eh / 2 - 5, 4, 10);
            fx.fillRect(ex - 2, ey + eh / 2 - 5, 4, 10);
        }

    } finally {
        fx.dispose();
    }
}

/** Layered temporal shockwaves expanding from the impact point. */
private static void drawShockwaves(
        Graphics2D g, int cx, int cy, int age, float alpha) {

    if (alpha <= 0f) return;

    Graphics2D fx = (Graphics2D) g.create();

    try {
        float a = Math.max(0f, Math.min(1f, alpha));

        // Three independently expanding rings.
        int[] radii = {
            24 + age * 27,
            48 + age * 36,
            16 + age * 19
        };

        Color[] colors = {
            PALE_CYAN,
            CYAN,
            GOLD
        };

        float[] strengths = {
            0.95f,
            0.65f,
            0.45f
        };

        for (int i = 0; i < radii.length; i++) {

            int r = radii[i];

            fx.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER,
                    a * strengths[i]));

            fx.setStroke(new BasicStroke(
                    i == 0 ? 4f : i == 1 ? 2.5f : 1.5f
            ));

            fx.setColor(colors[i]);

            fx.drawOval(
                    cx - r,
                    cy - r,
                    r * 2,
                    r * 2
            );
        }

    } finally {
        fx.dispose();
    }
}

    /** Screen shake hook. Call from SpecialEffects.shake(Unit, int) using raw age. */
    public static int shake(int age) {
        int elapsed = age - 28;
        if (elapsed < 0 || elapsed >= 8) return 0;
        int power = elapsed < 2 ? 9 : Math.max(1, 8 - elapsed);
        return (age % 2 == 0) ? power : -power;
    }

    /**
     * High-impact temporal explosion.
     * Layered rings, sharp radial rays and a bright central energy core.
     */
    private static void drawImpactFrame(
            Graphics2D g, int cx, int cy, int radius, float alpha) {

        if (alpha <= 0f) return;

        Graphics2D fx = (Graphics2D) g.create();

        try {
            float a = Math.max(0f, Math.min(1f, alpha));

            // 1. Central white flash.
            int coreRadius = Math.max(20, radius / 4);

            fx.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER, a * 0.22f));

            fx.setColor(PALE_CYAN);

            fx.fillOval(
                    cx - coreRadius,
                    cy - coreRadius,
                    coreRadius * 2,
                    coreRadius * 2
            );

            // 2. Three layered impact rings.
            for (int i = 0; i < 3; i++) {

                int ringRadius = radius * (45 + i * 22) / 100;

                fx.setComposite(AlphaComposite.getInstance(
                        AlphaComposite.SRC_OVER,
                        a * (0.85f - i * 0.18f)));

                fx.setStroke(new BasicStroke(
                        i == 0 ? 4f : i == 1 ? 2.5f : 1.5f
                ));

                fx.setColor(i == 1 ? CYAN : PALE_CYAN);

                fx.drawOval(
                        cx - ringRadius,
                        cy - ringRadius,
                        ringRadius * 2,
                        ringRadius * 2
                );
            }

            // 3. Sixteen radial energy rays.
            for (int i = 0; i < 16; i++) {

                double angle = Math.PI * 2 * i / 16.0;

                int inner = radius / 3 + (i % 3) * 5;

                int outer = radius + (i % 2 == 0 ? 30 : -12);

                int x1 = cx + (int) (Math.cos(angle) * inner);
                int y1 = cy + (int) (Math.sin(angle) * inner);

                int x2 = cx + (int) (Math.cos(angle) * outer);
                int y2 = cy + (int) (Math.sin(angle) * outer);

                fx.setComposite(AlphaComposite.getInstance(
                        AlphaComposite.SRC_OVER,
                        a * (i % 4 == 0 ? 1f : 0.72f)));

                fx.setStroke(new BasicStroke(
                        i % 4 == 0 ? 3.5f : 1.5f
                ));

                fx.setColor(i % 3 == 0
                        ? Color.WHITE
                        : i % 2 == 0 ? PALE_CYAN : CYAN);

                fx.drawLine(x1, y1, x2, y2);
            }

            // 4. Sharp diamond-shaped energy core.
            fx.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER, a));

            fx.setColor(Color.WHITE);

            int d = 15;

            int[] coreX = {
                cx,
                cx + d,
                cx,
                cx - d
            };

            int[] coreY = {
                cy - d,
                cy,
                cy + d,
                cy
            };

            fx.fillPolygon(coreX, coreY, 4);

            // 5. Bright central point.
            fx.setColor(PALE_CYAN);
            fx.fillRect(cx - 3, cy - 3, 6, 6);

        } finally {
            fx.dispose();
        }
    }

    /** Deterministic particles: no Random, so frames do not flicker between repaints. */
    private static void drawParticles(Graphics2D g, int cx, int cy, int age,
                                      int count, int spread, float alpha, boolean outward) {
        if (alpha <= 0f) return;
        Graphics2D fx = (Graphics2D) g.create();
        try {
            fx.setStroke(new BasicStroke(2f));
            for (int i = 0; i < count; i++) {
                double angle = i * 2.399963229728653 + (i % 5) * 0.13;
                double phase = (age * (outward ? 0.115 : 0.045) + i * 0.173) % 1.0;
                double distance = outward
                        ? 22 + phase * spread
                        : spread * (0.28 + 0.12 * Math.sin(i * 1.7 + age * 0.08));
                int x = cx + (int) (Math.cos(angle) * distance);
                int y = cy + (int) (Math.sin(angle) * distance);
                int size = 2 + (i % 4);
                float flicker = 0.55f + 0.45f * (float) Math.abs(Math.sin(age * 0.22 + i * 1.9));
                fx.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                        Math.min(1f, alpha * flicker)));
                fx.setColor(i % 4 == 0 ? Color.WHITE : (i % 2 == 0 ? GOLD : CYAN));
                if (i % 3 == 0) {
                    int tailX = x - (int) (Math.cos(angle) * (size * 3));
                    int tailY = y - (int) (Math.sin(angle) * (size * 3));
                    fx.drawLine(tailX, tailY, x, y);
                }
                fx.fillRect(x, y, size, size);
            }
        } finally {
            fx.dispose();
        }
    }

    private static void drawChargeArcs(Graphics2D g, int cx, int cy, int age, float alpha) {
        Graphics2D fx = (Graphics2D) g.create();
        try {
            fx.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                    Math.max(0f, Math.min(1f, alpha))));
            fx.setStroke(new BasicStroke(2f));
            for (int i = 0; i < 4; i++) {
                int r = 95 + i * 24;
                fx.setColor(i % 2 == 0 ? CYAN : GOLD);
                fx.drawArc(cx - r, cy - r, r * 2, r * 2,
                        age * 7 + i * 90, 34 + (i % 2) * 18);
            }
        } finally {
            fx.dispose();
        }
    }


    /** Decorative clockwork gears orbit the main clock using pixel-friendly geometry. */
    private static void drawClockGears(Graphics2D g, int cx, int cy, int age, float alpha) {
        if (alpha <= 0f) return;
        Graphics2D fx = (Graphics2D) g.create();
        try {
            fx.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                    Math.max(0f, Math.min(1f, alpha))));
            for (int i = 0; i < 3; i++) {
                double orbit = age * (i % 2 == 0 ? 0.035 : -0.027) + i * 2.094;
                int orbitRadius = 116 + i * 23;
                int gx = cx + (int) (Math.cos(orbit) * orbitRadius);
                int gy = cy + (int) (Math.sin(orbit) * orbitRadius);
                int radius = 13 + (i % 2) * 4;
                double spin = age * (i % 2 == 0 ? 0.12 : -0.16) + i;
                fx.setStroke(new BasicStroke(2f));
                fx.setColor(i == 1 ? CYAN : GOLD);
                fx.drawOval(gx - radius, gy - radius, radius * 2, radius * 2);
                for (int tooth = 0; tooth < 8; tooth++) {
                    double a = spin + tooth * Math.PI / 4.0;
                    int x1 = gx + (int) (Math.cos(a) * (radius - 2));
                    int y1 = gy + (int) (Math.sin(a) * (radius - 2));
                    int x2 = gx + (int) (Math.cos(a) * (radius + 5));
                    int y2 = gy + (int) (Math.sin(a) * (radius + 5));
                    fx.drawLine(x1, y1, x2, y2);
                }
                fx.setColor(PALE_CYAN);
                fx.fillOval(gx - 3, gy - 3, 6, 6);
            }
        } finally { fx.dispose(); }
    }

    /** Small cyan caster afterimages based on the Unit's known bounds. */
    private static void drawCasterAfterimages(Graphics2D g, Unit caster, int age, float alpha) {
        if (caster == null || alpha <= 0f) return;
        Graphics2D fx = (Graphics2D) g.create();
        try {
            int x = caster.getX(), y = caster.getY();
            int h = Math.max(36, caster.getSpriteHeight());
            int w = Math.max(24, h * 2 / 3);
            float fade = Math.max(0f, Math.min(1f, alpha));
            for (int i = 2; i >= 1; i--) {
                int offset = (age * (i + 1) % 9) * (i == 1 ? -1 : 1);
                fx.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                        fade * (i == 1 ? 0.55f : 0.30f)));
                fx.setColor(i == 1 ? PALE_CYAN : CYAN);
                int gx = x - offset, gy = y + (i == 1 ? 0 : 2);
                int head = Math.max(8, w / 3);
                fx.fillRect(gx + (w - head) / 2, gy, head, head);
                fx.fillRect(gx + w / 4, gy + head, w / 2, h / 3);
                fx.fillRect(gx + w / 5, gy + head + h / 3, w * 3 / 5, h / 3);
            }
        } finally { fx.dispose(); }
    }




    private static float ease(float value) {
        float p = Math.max(0f, Math.min(1f, value));
        return p * p * (3f - 2f * p);
    }
}
