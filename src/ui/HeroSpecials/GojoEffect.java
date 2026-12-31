package ui.HeroSpecials;

import entity.Unit;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import util.SpriteLoader;

// Gojo (Mythic): Hollow Purple. Six Eyes, Blue and Red, the merge, the erasure
public class GojoEffect {
    public static final int HIT = 80;          // when the damage lands
    public static final int TICKS = HIT + 16;  // BattleManager hits 16 ticks before the end
    public static final int CONTACT = 72;      // sphere reaches the enemies, first extra damage

    private static final Image HERO = SpriteLoader.load("assets/heroes/Gojo.png");
    private static final Image BARE = removeOrb(HERO); // same sprite, no purple orb yet
    private static final Image SHEET = SpriteLoader.load("assets/effects/gojo.png");

    // optional extra art: if a file is missing, the old look is used
    private static final Image EYES = SpriteLoader.load("assets/heroes/GojoEyes.png");
    private static final BufferedImage RELEASE =
            trim(SpriteLoader.load("assets/heroes/GojoRelease.png"));
    private static final int POSE_AT = 50;      // swaps during the dark beat
    private static final double TALLER = 1.15;  // standing pose compared to the crouch
    private static BufferedImage pose, poseWhite, poseDark; // shrunk once, then reused

    // your orb and Hollow Purple art, if a file is missing the old look is used
    private static final BufferedImage ORBS = load("assets/effects/GojoRedBlue.png");
    private static final BufferedImage ART = load("assets/effects/GojoHollowPurple.png");
    // each: left, top, right, bottom, then the middle of the ball
    private static final int[] BLUE_ART = {120, 121, 583, 583, 351, 351},
            RED_ART = {808, 110, 1304, 594, 1055, 351};
    private static final int[][] PURPLE_ART = {
        {34, 200, 221, 376, 124, 287},     // Blue and Red circling
        {260, 183, 479, 394, 367, 289},    // collision
        {519, 199, 692, 372, 606, 287},    // born
        {733, 171, 995, 406, 861, 289},    // full sphere
        {1019, 171, 1365, 406, 1282, 288}, // flying
        {1401, 136, 1699, 444, 1548, 290}  // burst
    };
    private static final Map<String, Image> SHRUNK = new HashMap<>();

    // inside gojo.png: left, top, right, bottom
    private static final int[] RED_ORB = {3, 7, 11, 17}, BLUE_ORB = {10, 7, 18, 17},
            SWIRL = {0, 26, 30, 46}, SPHERE = {0, 49, 24, 70};

    // spots inside Gojo.png (0 = left/top, 1 = right/bottom)
    private static final double HAND_X = 0.81, HAND_Y = 0.54, EYE_X = 0.44, EYE_Y = 0.42;

    private static final Color BLUE = new Color(40, 150, 255);
    private static final Color RED = new Color(255, 45, 80);
    private static final Color PURPLE = new Color(160, 50, 255);
    private static final Color PINK = new Color(240, 120, 255);
    private static final Color VOID = new Color(10, 0, 20);

    private static final boolean IMPACT_FRAMES = true; // false = no flashing frames
    private static final int PIXEL = 3, OFF = 8; // big pixel size, border for screen shake
    private static final int INDIGO = 0xFF3C0F82, PALE = 0xFFFFC8FF, WHITE = 0xFFFFFFFF;
    private static final Color ROCK = new Color(80, 60, 100);

    private static final Map<String, Image> SILHOUETTES = new HashMap<>();

    public static void draw(Graphics g, Unit me, List<? extends Unit> enemies, int age) {
        if (HERO == null || SHEET == null || enemies.isEmpty()) return;
        if (age < 18) {
            drawScene(g, age);
            return;
        }

        int endX = 0, endY = 0;
        for (Unit e : enemies) {
            endX += e.getX() + 30;
            endY += e.getY() + 60 - e.getSpriteHeight() / 2;
        }
        endX /= enemies.size();
        endY /= enemies.size();

        int floor = me.getY() + 60;
        int h = me.getSpriteHeight();
        int w = HERO.getWidth(null) * h / HERO.getHeight(null);
        int left = me.getX() + 30 - w / 2;
        int x = left + (int) (w * HAND_X), y = floor - h + (int) (h * HAND_Y);

        g.setColor(new Color(10, 0, 30, age < HIT ? 150 : Math.max(0, 150 - (age - HIT) * 9)));
        g.fillRect(-20, -20, 740, 490);

        // draw him again so the dark doesn't hide him
        if (replacesSprite(age)) {
            prepare((int) (h * TALLER));
            int poseLeft = left + (int) (w * 0.34 - pose.getWidth() * 0.385); // feet stay put
            g.drawImage(pose, poseLeft, floor - pose.getHeight(), null);
            x = poseLeft + (int) (pose.getWidth() * 0.99); // his pinched fingers
            y = floor - pose.getHeight() + (int) (pose.getHeight() * 0.23);
        } else {
            g.drawImage(age < POSE_AT ? BARE : HERO, left, floor - h, w, h, null);
        }

        int fingers = x; // Purple forms just ahead of his hand, so he stays visible
        if (age >= 56) x += radius(age) * 9 / 10;
        else if (age >= 53) x += 40;

        // impact frames: when the sphere reaches them, and when space collapses
        if (IMPACT_FRAMES && age >= CONTACT && age < CONTACT + 3) {
            drawImpactFrame(g, me, enemies, endX, endY, age - CONTACT);
            return;
        }
        if (IMPACT_FRAMES && age >= HIT && age < HIT + 3) {
            drawImpactFrame(g, me, enemies, endX, endY, age - HIT);
            return;
        }

        // effects are drawn 3x smaller, then stretched, so they are real pixel art
        BufferedImage small = new BufferedImage(250, 168, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = small.createGraphics();
        p.translate(OFF, OFF);
        p.scale(1.0 / PIXEL, 1.0 / PIXEL);
        if (age < 56) drawMerge(p, x, y, floor, age);
        else if (age >= HIT) drawErasure(p, enemies, endX, endY, floor, age - HIT);
        p.dispose();
        if (age >= 56 && age < HIT) {
            drawPurple(small, x, y, endX, endY, age);
            drawTrail(small, x, y, endX, endY, age);
        }
        g.drawImage(small, -OFF * PIXEL, -OFF * PIXEL, 250 * PIXEL, 168 * PIXEL, null);

        drawArt(g, x, y, endX, endY, age);
        if (replacesSprite(age) && age >= 63 && age < HIT) { // he stays in front of the tail
            int poseLeft = left + (int) (w * 0.34 - pose.getWidth() * 0.385);
            g.drawImage(pose, poseLeft, floor - pose.getHeight(), null);
        }

        // things that stay sharp, on top
        int shake = age % 2 == 0 ? 3 : -3;
        if (age < 25) words(g, "LAPSE: BLUE", 350, 100, 44, BLUE);
        else if (age < 33) words(g, "REVERSAL: RED", 350, 100, 44, RED);
        else if (age >= 50 && age < 53) words(g, "IMAGINARY MASS", 350, 100, 40, PURPLE);
        else if (age >= 53 && age < 66) words(g, "HOLLOW PURPLE", 350 + shake, 100, 60, PURPLE);
        if (age >= 60 && age < 64) flick(g, fingers, y, age - 60);
        if (age >= 56 && age < HIT) swallow(g, enemies, x, y, endX, endY, age);
    }

    // true while the release pose stands in for his normal sprite
    public static boolean replacesSprite(int age) {
        return RELEASE != null && age >= POSE_AT;
    }

    // close-up: the Six Eyes light up, t goes 0 to 17
    private static void drawScene(Graphics g, int t) {
        g.setColor(VOID);
        g.fillRect(-20, -20, 740, 490);

        for (int i = 0; i < 60; i++) { // stars rushing outward
            double a = i * 2.4;
            int far = 40 + (i * 37 + t * (10 + i % 4 * 5)) % 440;
            int px = 350 + (int) (Math.cos(a) * far), py = 225 + (int) (Math.sin(a) * far * 0.7);
            g.setColor(i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? BLUE : PURPLE);
            g.fillRect(px, py, 2 + far / 90, 2 + far / 90);
        }

        if (EYES != null) {
            drawEyes(g, t);
            return;
        }

        int height = 390 + t * 5; // the camera moves closer
        int width = BARE.getWidth(null) * height / BARE.getHeight(null);
        int left = 210 - width / 2, top = 470 - height + t * 3;
        g.drawImage(BARE, left, top, width, height, null);

        if (t >= 6) { // eye flare
            int ex = left + (int) (width * EYE_X), ey = top + (int) (height * EYE_Y);
            int glow = Math.min(120, (t - 5) * 30) - Math.max(0, t - 11) * 10;
            circle(g, ex, ey, 16, new Color(80, 200, 255, 90));
            g.setColor(new Color(120, 220, 255));
            g.fillPolygon(new int[]{ex - glow, ex, ex + glow, ex}, new int[]{ey, ey - 6, ey, ey + 6}, 4);
            g.fillPolygon(new int[]{ex - 5, ex, ex + 5, ex}, new int[]{ey, ey - glow / 2, ey, ey + glow / 2}, 4);
            circle(g, ex, ey, 6, Color.WHITE);
        }

        if (t >= 9) words(g, "SIX EYES", 530, 140, 46, BLUE);
        bars(g, t);
    }

    // your eye art slides in, the camera pushes toward the iris, then it flares
    private static void drawEyes(Graphics g, int t) {
        int width = 690 + t * 9;
        int height = width * EYES.getHeight(null) / EYES.getWidth(null);
        int slide = Math.max(0, 4 - t) * 90;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(EYES, 350 - width / 2 - slide, 225 - height / 2, width, height, null);
        g2.dispose();

        if (t >= 8) { // glint from the iris
            int glow = Math.max(0, Math.min(330, (t - 7) * 90) - Math.max(0, t - 12) * 45);
            circle(g, 350, 225, 26 + t % 2 * 4, new Color(80, 220, 255, 80));
            g.setColor(new Color(170, 240, 255));
            g.fillPolygon(new int[]{350 - glow, 350, 350 + glow, 350}, new int[]{225, 219, 225, 231}, 4);
            g.fillPolygon(new int[]{345, 350, 355, 350},
                    new int[]{225, 225 - glow / 3, 225, 225 + glow / 3}, 4);
            circle(g, 350, 225, 7, Color.WHITE);
        }

        if (t >= 9) words(g, "SIX EYES", 350, 392, 40, BLUE);
        bars(g, t);
    }

    // black bars, then a flash on the way out
    private static void bars(Graphics g, int t) {
        int bar = Math.min(48, (t + 1) * 16);
        g.setColor(Color.BLACK);
        g.fillRect(-20, -20, 740, bar + 20);
        g.fillRect(-20, 450 - bar, 740, bar + 20);
        if (t >= 16) {
            g.setColor(new Color(220, 200, 255, 150));
            g.fillRect(-20, -20, 740, 490);
        }
    }

    // Blue, then Red, spiral together into Purple (ticks 18 to 55)
    private static void drawMerge(Graphics g, int x, int y, int floor, int age) {
        if (age < 46) {
            double close = Math.max(0, (age - 32) / 14.0); // 0 = apart, 1 = touching
            int far = (int) (55 * (1 - close * close));
            double spin = Math.PI / 2 + close * close * 9;
            int dx = (int) (Math.cos(spin) * far), dy = (int) (Math.sin(spin) * far);

            rubble(g, x - dx, y - dy, floor, age, true);
            attraction(g, x - dx, y - dy, age, BLUE, true);
            int blue = Math.min(18, (age - 17) * 3);
            halo(g, x - dx, y - dy, blue + 9, BLUE);
            if (ORBS == null) sprite(g, BLUE_ORB, x - dx, y - dy, blue, blue);

            if (age >= 25) {
                rubble(g, x + dx, y + dy, floor, age, false);
                attraction(g, x + dx, y + dy, age, RED, false);
                if (age < 31) { // Red arrives with a push
                    int ring = (age - 24) * 14;
                    g.setColor(RED);
                    for (int k = 0; k < 4; k++) {
                        g.drawOval(x + dx - ring - k, y + dy - ring - k, (ring + k) * 2, (ring + k) * 2);
                    }
                }
                int red = Math.min(18, (age - 24) * 3);
                halo(g, x + dx, y + dy, red + 9, RED);
                if (ORBS == null) sprite(g, RED_ORB, x + dx, y + dy, red, red);
            }
            return;
        }

        int shake = age % 2 == 0 ? 3 : -3;
        if (age < 50) { // the two colors grind into each other
            int size = 30 + (age - 46) * 4;
            halo(g, x, y, size + 15, PURPLE);
            if (ART == null) sprite(g, SWIRL, x + shake, y, size, size * 2 / 3);
            bolts(g, x, y, 90, age, RED);
            bolts(g, x, y, 90, age + 3, BLUE);
            return;
        }

        if (age < 53) { // imaginary mass: everything goes quiet around one point
            circle(g, 350, 225, 900, new Color(5, 0, 12, 210));
            int ring = 70 - (age - 50) * 24;
            circle(g, x, y, ring, Color.WHITE);
            circle(g, x, y, ring - 4, VOID);
            circle(g, x, y, 7, PINK);
            circle(g, x, y, 3, Color.WHITE);
            return;
        }

        int size = 32 + (age - 53) * 9; // Purple is born
        halo(g, x, y, size + 27, PURPLE);
        if (ART == null) sprite(g, SPHERE, x, y, size + age % 2 * 4, size);
        bolts(g, x, y, size + 60, age, PINK);
        if (age < 55) {
            g.setColor(new Color(240, 210, 255, 200 - (age - 53) * 90));
            g.fillRect(-20, -20, 740, 490);
        }
    }

    // how far the sphere has rolled: reaches the enemies exactly on CONTACT
    private static double rolled(int x, int y, int endX, int endY, int age) {
        double dist = Math.hypot(endX - x, endY - y);
        double reach = Math.max(0, dist - radius(CONTACT) / 2.0);
        if (age <= CONTACT) return reach * Math.max(0, age - 63) / (CONTACT - 63);
        return reach + (dist + 270 - reach) * (age - CONTACT) / (HIT - 1 - CONTACT);
    }

    private static int radius(int age) {
        return 55 + Math.min(age - 56, 8) * 7;
    }

    // the sphere and its trench, colored one big pixel at a time (ticks 56 to 79)
    private static void drawPurple(BufferedImage small, int x, int y, int endX, int endY, int age) {
        double angle = Math.atan2(endY - y, endX - x);
        double cos = Math.cos(angle), sin = Math.sin(angle);
        double at = rolled(x, y, endX, endY, age);
        double r = radius(age) + age % 2 * 4;

        for (int py = 0; py < small.getHeight(); py++) {
            for (int px = 0; px < small.getWidth(); px++) {
                double sx = (px - OFF) * PIXEL - x, sy = (py - OFF) * PIXEL - y;
                double u = sx * cos + sy * sin;   // along the path
                double v = -sx * sin + sy * cos;  // away from the path
                boolean dot = (px + py) % 2 == 0; // checkerboard for dithering

                double d = Math.hypot(u - at, v);
                double swirl = Math.sin(Math.atan2(v, u - at) * 5 + d / 11 - age * 1.4);
                double edge = ART == null ? d + swirl * 5 : 9999; // your art is the sphere

                int color = 0; // 0 = see-through
                if (edge < r * 0.22) color = WHITE;
                else if (edge < r * 0.36) color = swirl > 0 ? WHITE : PALE;
                else if (edge < r * 0.55) color = swirl > 0 ? PALE : PINK.getRGB();
                else if (edge < r * 0.75) color = swirl > 0 ? PINK.getRGB() : PURPLE.getRGB();
                else if (edge < r * 0.92) color = swirl > 0.3 ? PURPLE.getRGB() : INDIGO;
                else if (edge < r) color = VOID.getRGB();
                else if (edge < r + 9) color = PINK.getRGB();
                else if (edge < r + 24 && dot) color = PURPLE.getRGB();
                else if (ART == null && dot && ghost(u - at, v, r)) color = u < at - r * 1.6 ? INDIGO : PURPLE.getRGB();
                else if (u > 0 && u < at) { // the trench: empty space with torn edges
                    int block = (int) (u / 12);
                    double half = r * 0.62 + (block * 37 % 5) * 4;
                    double w = Math.abs(v);
                    if (w < half) color = VOID.getRGB();
                    else if (w < half + 6) color = (block + age) % 5 == 0 ? WHITE : PINK.getRGB();
                    else if (w < half + 12) color = PURPLE.getRGB();
                    else if (w < half + 21 && dot) color = INDIGO;
                }
                if (color != 0) small.setRGB(px, py, color);
            }
        }

        Graphics2D g = small.createGraphics();
        g.translate(OFF, OFF);
        g.scale(1.0 / PIXEL, 1.0 / PIXEL);
        g.translate(x, y);
        g.rotate(angle);
        for (int i = 0; i < 30; i++) { // square chunks of ground pulled in
            int far = (int) r + 110 - (age * 12 + i * 37) % 100;
            double a = i * 2.4 + age * 0.15;
            int size = 6 + i % 3 * 3;
            g.setColor(i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? PINK : ROCK);
            g.fillRect((int) (at + Math.cos(a) * far), (int) (Math.sin(a) * far), size, size);
        }
        if (ART == null) bolts(g, (int) at, 0, (int) r + 36, age, PINK);
        g.dispose();
    }

    // three fading copies of the rim behind the sphere
    private static boolean ghost(double du, double v, double r) {
        for (int i = 1; i <= 3; i++) {
            double size = r * (1 - i * 0.12);
            double d = Math.hypot(du + i * r * 0.7, v);
            if (du < -r * 0.5 && d < size && d > size - 12 + i * 2) return true;
        }
        return false;
    }

    // signature trail: Blue and Red twist behind the Purple, embers rise from the trench
    private static void drawTrail(BufferedImage small, int x, int y, int endX, int endY, int age) {
        double at = rolled(x, y, endX, endY, age);
        if (at < 30) return;
        int r = radius(age);

        Graphics2D g = small.createGraphics();
        g.translate(OFF, OFF);
        g.scale(1.0 / PIXEL, 1.0 / PIXEL);
        g.translate(x, y);
        g.rotate(Math.atan2(endY - y, endX - x));

        for (int u = 0; u < at - r; u += 6) {
            double wave = Math.sin(u / 34.0 - age * 0.9);
            int size = 6 + (int) (9 * u / at); // thicker near the sphere
            g.setColor(BLUE);
            g.fillRect(u, (int) (wave * r * 0.8), size, size);
            g.setColor(RED);
            g.fillRect(u, (int) (-wave * r * 0.8), size, size);
        }

        for (int i = 0; i < 40; i++) {
            int u = (i * 83) % (int) at;
            int rise = (age * 5 + i * 29) % 60;
            int v = (i % 2 == 0 ? -1 : 1) * (r * 2 / 3 + rise);
            g.setColor(i % 4 == 0 ? Color.WHITE : i % 4 == 1 ? PINK : PURPLE);
            g.fillRect(u, v, 9 - rise / 10, 9 - rise / 10);
        }
        g.dispose();
    }

    // flat colors, speed lines and silhouettes: frame 0 white, 1 black, 2 purple
    private static void drawImpactFrame(Graphics g, Unit me, List<? extends Unit> enemies,
                                        int x, int y, int frame) {
        Color back = frame == 0 ? Color.WHITE : frame == 1 ? VOID : PURPLE;
        Color fore = frame == 1 ? Color.WHITE : VOID;
        g.setColor(back);
        g.fillRect(-24, -24, 750, 504);

        BufferedImage small = new BufferedImage(250, 168, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = small.createGraphics();
        p.translate(OFF, OFF);
        p.scale(1.0 / PIXEL, 1.0 / PIXEL);
        p.setColor(frame == 0 ? VOID : frame == 1 ? PURPLE : Color.WHITE);
        for (int i = 0; i < 48; i++) { // speed lines pointing at the hit
            double a = i * Math.PI / 24, thin = 0.012 + i % 3 * 0.007;
            int far = 110 + (i * 47) % 100;
            p.fillPolygon(
                    new int[]{x + (int) (Math.cos(a) * far), x + (int) (Math.cos(a - thin) * 900),
                              x + (int) (Math.cos(a + thin) * 900)},
                    new int[]{y + (int) (Math.sin(a) * far), y + (int) (Math.sin(a - thin) * 900),
                              y + (int) (Math.sin(a + thin) * 900)}, 3);
        }
        circle(p, x, y, 60 + frame * 18, fore);
        circle(p, x, y, 46 + frame * 18, back);
        p.dispose();
        g.drawImage(small, -OFF * PIXEL, -OFF * PIXEL, 250 * PIXEL, 168 * PIXEL, null);

        if (replacesSprite(HIT) && pose != null) {
            int floor = me.getY() + 60;
            int h = me.getSpriteHeight();
            int w = HERO.getWidth(null) * h / HERO.getHeight(null);
            int left = me.getX() + 30 - w / 2 + (int) (w * 0.34 - pose.getWidth() * 0.385);
            g.drawImage(frame == 1 ? poseWhite : poseDark, left, floor - pose.getHeight(), null);
        } else {
            silhouette(g, me, fore);
        }
        for (Unit e : enemies) {
            if (e.isAlive()) silhouette(g, e, fore);
        }
    }

    // signature finish: the space Purple crossed cracks like glass, t goes 3 to 15
    private static void cracks(Graphics g, int x, int y, int t) {
        if (t > 13) return;
        for (int i = 0; i < 9; i++) {
            double a = i * Math.PI * 2 / 9 + 0.3;
            int px = x, py = y;
            for (int step = 1; step <= Math.min(7, t); step++) {
                double bend = a + (step % 2 == 0 ? 0.25 : -0.25);
                int nx = px + (int) (Math.cos(bend) * 34), ny = py + (int) (Math.sin(bend) * 28);
                for (int k = 0; k < 4; k++) {
                    g.setColor(k < 2 ? Color.WHITE : PURPLE);
                    g.drawLine(px, py + k * 2, nx, ny + k * 2);
                }
                px = nx;
                py = ny;
            }
        }
    }

    // enemies the sphere has reached turn into black silhouettes
    private static void swallow(Graphics g, List<? extends Unit> enemies,
                                int x, int y, int endX, int endY, int age) {
        double at = rolled(x, y, endX, endY, age);
        if (at == 0) return;
        double front = x + at * Math.cos(Math.atan2(endY - y, endX - x)) + radius(age) / 2.0;
        for (Unit e : enemies) {
            if (e.isAlive() && front >= e.getX() + 30) silhouette(g, e, VOID);
        }
    }

    // space collapses, then bursts (ticks 80 to 95)
    private static void drawErasure(Graphics g, List<? extends Unit> enemies,
                                    int x, int y, int floor, int t) {
        int fade = Math.max(0, 255 - t * 16);
        for (Unit e : enemies) { // the ground stays scorched, then fades
            int ex = e.getX() + 30, ey = e.getY() + 60;
            g.setColor(new Color(10, 0, 20, Math.min(220, fade + 40)));
            g.fillOval(ex - 42, ey - 9, 84, 18);
            g.setColor(new Color(240, 120, 255, fade));
            for (int i = 0; i < 9; i++) { // rising sparks
                int rise = (t * (4 + i % 3) + i * 11) % 60;
                g.fillRect(ex - 36 + i * 9, ey - rise, 6, 6);
            }
        }
        cracks(g, x, y, t);

        for (int ring = 0; ring < 3; ring++) { // shockwaves
            int r = t * 28 - ring * 45;
            if (r <= 0) continue;
            g.setColor(new Color(220, 150, 255, fade));
            for (int k = 0; k < 6; k++) {
                if (ART == null) g.drawOval(x - r - k, y - r / 2 - k, (r + k) * 2, r + k * 2);
                g.drawOval(x - r - k, floor - r / 4 - k, (r + k) * 2, r / 2 + k * 2);
            }
        }

        int hole = Math.max(0, 110 - t * 11); // the hole in space closes
        if (ART == null && hole > 0) {
            circle(g, x, y, hole + 10, PURPLE);
            circle(g, x, y, hole + 4, Color.WHITE);
            circle(g, x, y, hole, VOID);
        }

        for (Unit e : enemies) { // small holes closing on each enemy
            int r = ART == null ? 36 - t * 3 : 0;
            if (r <= 0) continue;
            int ex = e.getX() + 30, ey = e.getY() + 60 - e.getSpriteHeight() / 2;
            circle(g, ex, ey, r + 4, PINK);
            circle(g, ex, ey, r, VOID);
        }

        for (int i = 0; i < 48; i++) { // purple shards fly out
            double a = i * Math.PI / 24;
            int far = 20 + t * (12 + i % 4 * 5);
            int size = Math.max(2, 12 - t / 2 - i % 3 * 2);
            g.setColor(i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? PINK : PURPLE);
            g.fillRect(x + (int) (Math.cos(a) * far), y + (int) (Math.sin(a) * far * 0.7), size, size);
        }

        if (t >= 3 && t < 6) { // purple flash coming out of the impact frames
            g.setColor(new Color(160, 50, 255, 150 - (t - 3) * 45));
            g.fillRect(-20, -20, 740, 490);
        }
    }

    // stones from the floor: pulled into Blue, thrown off by Red
    private static void rubble(Graphics g, int x, int y, int floor, int age, boolean pull) {
        for (int i = 0; i < 12; i++) {
            double go = ((age * 2 + i * 7) % 24) / 24.0;
            double at = pull ? go * go : 1 - (1 - go) * (1 - go);
            int farX = x + (i * 53) % 220 - 110, farY = floor + (i % 3) * 5;
            int px = (int) (pull ? farX + (x - farX) * at : x + (farX - x) * at);
            int py = (int) (pull ? farY + (y - farY) * at : y + (farY - y) * at);
            g.setColor(i % 3 == 0 ? Color.WHITE : ROCK);
            g.fillRect(px, py, 6 + i % 2 * 3, 6 + i % 2 * 3);
        }
    }

    // your frames, drawn at full quality on top of the pixel effects
    private static void drawArt(Graphics g, int x, int y, int endX, int endY, int age) {
        if (ORBS != null && age < 46) { // same path as the rubble and lines
            double close = Math.max(0, (age - 32) / 14.0);
            int far = (int) (55 * (1 - close * close));
            double spin = Math.PI / 2 + close * close * 9;
            int dx = (int) (Math.cos(spin) * far), dy = (int) (Math.sin(spin) * far);
            stamp(g, ORBS, BLUE_ART, x - dx, y - dy, Math.min(18, (age - 17) * 3) / 140.0, 0);
            if (age >= 25) {
                stamp(g, ORBS, RED_ART, x + dx, y + dy, Math.min(18, (age - 24) * 3) / 140.0, 0);
            }
        }
        if (ART == null) return;
        int shake = age % 2 == 0 ? 3 : -3;
        double pulse = 1 + age % 2 * 0.06;

        if (age >= 46 && age < 48) {
            stamp(g, ART, PURPLE_ART[0], x + shake, y, 0.75, 0);
        } else if (age >= 48 && age < 50) {
            stamp(g, ART, PURPLE_ART[1], x + shake, y, 0.85, 0);
        } else if (age >= 53 && age < 56) {
            stamp(g, ART, PURPLE_ART[2], x, y, (34 + (age - 53) * 10) / 66.0, 0);
        } else if (age >= 56 && age < 63) {
            stamp(g, ART, PURPLE_ART[3], x, y, radius(age) * pulse / 80, 0);
        } else if (age >= 63 && age < HIT) {
            double angle = Math.atan2(endY - y, endX - x);
            double at = rolled(x, y, endX, endY, age);
            stamp(g, ART, PURPLE_ART[4], x + (int) (Math.cos(angle) * at),
                    y + (int) (Math.sin(angle) * at), radius(age) * pulse / 78, angle);
        } else if (age >= HIT + 3 && age < HIT + 15) {
            int t = age - HIT - 3;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f - t / 12f));
            stamp(g2, ART, PURPLE_ART[5], endX, endY, 0.9 + t * 0.09, 0);
            g2.dispose();
        }
    }

    // one frame with the middle of its ball at (x, y), shrunk smoothly and reused
    private static void stamp(Graphics g, BufferedImage sheet, int[] f, int x, int y,
                              double scale, double angle) {
        int w = Math.max(8, ((int) ((f[2] - f[0]) * scale) + 4) / 8 * 8); // steps of 8
        scale = w / (double) (f[2] - f[0]);
        int h = Math.max(1, (int) ((f[3] - f[1]) * scale));
        Image img = SHRUNK.computeIfAbsent(f[0] + " " + f[4] + " " + w, n -> copy(
                sheet.getSubimage(f[0], f[1], f[2] - f[0], f[3] - f[1])
                        .getScaledInstance(w, h, Image.SCALE_AREA_AVERAGING)));
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.rotate(angle);
        g2.drawImage(img, (int) ((f[0] - f[4]) * scale), (int) ((f[1] - f[5]) * scale), null);
        g2.dispose();
    }

    private static BufferedImage load(String path) {
        Image img = SpriteLoader.load(path);
        return img == null ? null : copy(img);
    }

    // the release: a sharp glint at his fingertips as he lets go
    private static void flick(Graphics g, int x, int y, int t) {
        int r = 170 - t * 30; // long enough to stick out of the sphere
        g.setColor(VOID);
        g.fillPolygon(new int[]{x - r - 6, x, x + r + 6, x}, new int[]{y, y - 11, y, y + 11}, 4);
        g.fillPolygon(new int[]{x - 11, x, x + 11, x}, new int[]{y, y - r - 6, y, y + r + 6}, 4);
        g.setColor(Color.WHITE);
        g.fillPolygon(new int[]{x - r, x, x + r, x}, new int[]{y, y - 7, y, y + 7}, 4);
        g.fillPolygon(new int[]{x - 7, x, x + 7, x}, new int[]{y, y - r, y, y + r}, 4);
    }

    // lines pulled in (Blue) or pushed out (Red)
    private static void attraction(Graphics g, int x, int y, int age, Color color, boolean pull) {
        g.setColor(color);
        for (int i = 0; i < 10; i++) {
            double a = i * Math.PI / 5;
            int step = (age * 5 + i * 13) % 40;
            int far = pull ? 62 - step : 22 + step;
            g.drawLine(x + (int) (Math.cos(a) * far), y + (int) (Math.sin(a) * far),
                    x + (int) (Math.cos(a) * (far + 10)), y + (int) (Math.sin(a) * (far + 10)));
        }
    }

    // jagged lightning, changes every tick
    private static void bolts(Graphics g, int x, int y, int reach, int age, Color color) {
        g.setColor(color);
        for (int i = 0; i < 7; i++) {
            double a = i * Math.PI * 2 / 7 + age * 1.3;
            int mx = x + (int) (Math.cos(a + 0.4) * reach / 2);
            int my = y + (int) (Math.sin(a + 0.4) * reach / 2);
            int tx = x + (int) (Math.cos(a) * reach), ty = y + (int) (Math.sin(a) * reach);
            g.drawLine(x, y, mx, my);
            g.drawLine(mx, my, tx, ty);
            g.drawLine(x, y + 1, mx, my + 1);
            g.drawLine(mx, my + 1, tx, ty + 1);
        }
    }

    // a checkerboard glow, the pixel art way of fading
    private static void halo(Graphics g, int x, int y, int r, Color color) {
        g.setColor(color);
        for (int dx = -r; dx < r; dx += PIXEL) {
            for (int dy = -r; dy < r; dy += PIXEL) {
                boolean dot = (Math.floorDiv(dx, PIXEL) + Math.floorDiv(dy, PIXEL)) % 2 == 0;
                if (dot && dx * dx + dy * dy < r * r) g.fillRect(x + dx, y + dy, PIXEL, PIXEL);
            }
        }
    }

    private static void circle(Graphics g, int x, int y, int r, Color color) {
        g.setColor(color);
        g.fillOval(x - r, y - r, r * 2, r * 2);
    }

    // one picture from the sheet, centered, with half width and half height
    private static void sprite(Graphics g, int[] f, int x, int y, int hw, int hh) {
        g.drawImage(SHEET, x - hw, y - hh, x + hw, y + hh, f[0], f[1], f[2], f[3], null);
    }

    private static void words(Graphics g, String text, int x, int y, int size, Color shadow) {
        g.setFont(util.GameFont.of(Font.BOLD, size));
        int left = x - g.getFontMetrics().stringWidth(text) / 2;
        g.setColor(shadow);
        g.drawString(text, left + 4, y + 4);
        g.setColor(Color.WHITE);
        g.drawString(text, left, y);
    }

    private static void silhouette(Graphics g, Unit e, Color color) {
        String key = e.getName() + color.getRGB();
        Image img = SILHOUETTES.computeIfAbsent(key, n -> {
            Image raw = SpriteLoader.load(e.getSpriteFolder() + e.getName() + ".png");
            if (raw == null) return null;
            BufferedImage out = copy(raw);
            Graphics2D g2 = out.createGraphics();
            g2.setComposite(AlphaComposite.SrcAtop);
            g2.setColor(color);
            g2.fillRect(0, 0, out.getWidth(), out.getHeight());
            g2.dispose();
            return out;
        });
        if (img == null) return;
        int h = e.getSpriteHeight();
        int w = img.getWidth(null) * h / img.getHeight(null);
        g.drawImage(img, e.getX() + 30 - w / 2, e.getY() + 60 - h, w, h, null);
    }

    // cuts away the empty space around a picture
    private static BufferedImage trim(Image img) {
        if (img == null) return null;
        BufferedImage all = copy(img);
        int left = all.getWidth(), top = all.getHeight(), right = 0, bottom = 0;
        for (int x = 0; x < all.getWidth(); x++) {
            for (int y = 0; y < all.getHeight(); y++) {
                if ((all.getRGB(x, y) >>> 24) < 40) continue;
                left = Math.min(left, x);
                right = Math.max(right, x);
                top = Math.min(top, y);
                bottom = Math.max(bottom, y);
            }
        }
        if (right < left) return null;
        return all.getSubimage(left, top, right - left + 1, bottom - top + 1);
    }

    // shrinks the release pose smoothly, only when the size changes
    private static void prepare(int height) {
        if (pose != null && pose.getHeight() == height) return;
        int width = RELEASE.getWidth() * height / RELEASE.getHeight();
        pose = copy(RELEASE.getScaledInstance(width, height, Image.SCALE_AREA_AVERAGING));
        poseWhite = paint(pose, Color.WHITE);
        poseDark = paint(pose, VOID);
    }

    // a one color copy of a picture
    private static BufferedImage paint(Image img, Color color) {
        BufferedImage out = copy(img);
        Graphics2D g = out.createGraphics();
        g.setComposite(AlphaComposite.SrcAtop);
        g.setColor(color);
        g.fillRect(0, 0, out.getWidth(), out.getHeight());
        g.dispose();
        return out;
    }

    private static BufferedImage copy(Image img) {
        // wait until a scaled picture is ready before drawing it
        img = new javax.swing.ImageIcon(img).getImage();
        BufferedImage out = new BufferedImage(img.getWidth(null), img.getHeight(null),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(img, 0, 0, null);
        g.dispose();
        return out;
    }

    // erases the orb painted on Gojo.png: right of his arm, only the hand stays
    private static Image removeOrb(Image img) {
        if (img == null) return null;
        BufferedImage from = copy(img), out = copy(img);
        int w = from.getWidth(), h = from.getHeight();
        for (int x = w * 60 / 100; x < w; x++) {
            for (int y = 0; y < h * 3 / 4; y++) { // lower part is his leg
                if (!skin(from.getRGB(x, y)) && !outline(from, x, y)) out.setRGB(x, y, 0);
            }
        }
        return out;
    }

    private static boolean skin(int argb) {
        int r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
        return (argb >>> 24) > 0 && r > 90 && r > b + 15 && r >= g;
    }

    // a dark pixel touching the hand
    private static boolean outline(BufferedImage img, int x, int y) {
        int argb = img.getRGB(x, y);
        if (((argb >> 16) & 255) > 80 || (argb & 255) > 80) return false;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                int nx = x + dx, ny = y + dy;
                if (nx >= 0 && ny >= 0 && nx < img.getWidth() && ny < img.getHeight()
                        && skin(img.getRGB(nx, ny))) return true;
            }
        }
        return false;
    }

    // hum while merging, rumble while the sphere rolls, slam on the hit
    public static int shake(int age) {
        int power = age >= HIT && age < HIT + 14 ? HIT + 16 - age
                : age >= 63 && age < HIT ? 6
                : age >= 46 && age < 63 && (age < 50 || age >= 53) ? 3 : 0;
        return age % 2 == 0 ? power : -power;
    }
}