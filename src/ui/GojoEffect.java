package ui;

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

    private static final Image HERO = SpriteLoader.load("assets/heroes/Gojo.png");
    private static final Image BARE = removeOrb(HERO); // same sprite, no purple orb yet
    private static final Image SHEET = SpriteLoader.load("assets/effects/gojo.png");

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
        g.drawImage(age < 50 ? BARE : HERO, left, floor - h, w, h, null);

        // impact frames: when the sphere reaches them, and when space collapses
        int hitAge = contact(x, y, endX, endY);
        if (IMPACT_FRAMES && age >= hitAge && age < hitAge + 3) {
            drawImpactFrame(g, me, enemies, endX, endY, age - hitAge);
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
        if (age < 56) drawMerge(p, x, y, age);
        else if (age >= HIT) drawErasure(p, enemies, endX, endY, floor, age - HIT);
        p.dispose();
        if (age >= 56 && age < HIT) {
            drawPurple(small, x, y, endX, endY, age);
            drawTrail(small, x, y, endX, endY, age);
        }
        g.drawImage(small, -OFF * PIXEL, -OFF * PIXEL, 250 * PIXEL, 168 * PIXEL, null);

        // things that stay sharp, on top
        int shake = age % 2 == 0 ? 3 : -3;
        if (age >= 25 && age < 33) words(g, "RED", 350, 100, 48, RED);
        else if (age < 25) words(g, "BLUE", 350, 100, 48, BLUE);
        if (age >= 50 && age < 64) words(g, "HOLLOW PURPLE", 350 + shake, 100, 60, PURPLE);
        if (age >= 56 && age < HIT) swallow(g, enemies, x, y, endX, endY, age);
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
    private static void drawMerge(Graphics g, int x, int y, int age) {
        if (age < 46) {
            double close = Math.max(0, (age - 32) / 14.0); // 0 = apart, 1 = touching
            int far = (int) (55 * (1 - close * close));
            double spin = Math.PI / 2 + close * close * 9;
            int dx = (int) (Math.cos(spin) * far), dy = (int) (Math.sin(spin) * far);

            attraction(g, x - dx, y - dy, age, BLUE, true);
            int blue = Math.min(18, (age - 17) * 3);
            halo(g, x - dx, y - dy, blue + 9, BLUE);
            sprite(g, BLUE_ORB, x - dx, y - dy, blue, blue);

            if (age >= 25) {
                attraction(g, x + dx, y + dy, age, RED, false);
                int red = Math.min(18, (age - 24) * 3);
                halo(g, x + dx, y + dy, red + 9, RED);
                sprite(g, RED_ORB, x + dx, y + dy, red, red);
            }
            return;
        }

        int shake = age % 2 == 0 ? 3 : -3;
        if (age < 50) { // the two colors grind into each other
            int size = 30 + (age - 46) * 4;
            halo(g, x, y, size + 15, PURPLE);
            sprite(g, SWIRL, x + shake, y, size, size * 2 / 3);
            bolts(g, x, y, 90, age, RED);
            bolts(g, x, y, 90, age + 3, BLUE);
            return;
        }

        int size = 26 + (age - 50) * 5; // Purple is born
        halo(g, x, y, size + 27, PURPLE);
        sprite(g, SPHERE, x, y, size + age % 2 * 4, size);
        bolts(g, x, y, size + 60, age, PINK);
        if (age < 53) {
            g.setColor(new Color(240, 210, 255, 200 - (age - 50) * 60));
            g.fillRect(-20, -20, 740, 490);
        }
    }

    // how far the sphere has rolled, and how big it is (screen pixels)
    private static double rolled(int x, int y, int endX, int endY, int age) {
        double go = Math.max(0, (age - 63) / 16.0); // swells first, then rolls
        return (Math.hypot(endX - x, endY - y) + 270) * go;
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
                double edge = d + swirl * 5;

                int color = 0; // 0 = see-through
                if (edge < r * 0.22) color = WHITE;
                else if (edge < r * 0.36) color = swirl > 0 ? WHITE : PALE;
                else if (edge < r * 0.55) color = swirl > 0 ? PALE : PINK.getRGB();
                else if (edge < r * 0.75) color = swirl > 0 ? PINK.getRGB() : PURPLE.getRGB();
                else if (edge < r * 0.92) color = swirl > 0.3 ? PURPLE.getRGB() : INDIGO;
                else if (edge < r) color = VOID.getRGB();
                else if (edge < r + 9) color = PINK.getRGB();
                else if (edge < r + 24 && dot) color = PURPLE.getRGB();
                else if (dot && ghost(u - at, v, r)) color = u < at - r * 1.6 ? INDIGO : PURPLE.getRGB();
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
        bolts(g, (int) at, 0, (int) r + 36, age, PINK);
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

    // the first tick the sphere touches the middle of the enemies
    private static int contact(int x, int y, int endX, int endY) {
        for (int age = 63; age < HIT - 3; age++) {
            if (rolled(x, y, endX, endY, age) + radius(age) / 2.0 >= Math.hypot(endX - x, endY - y)) {
                return age;
            }
        }
        return HIT - 4;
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

        silhouette(g, me, fore);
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
        cracks(g, x, y, t);

        for (int ring = 0; ring < 3; ring++) { // shockwaves
            int r = t * 28 - ring * 45;
            if (r <= 0) continue;
            g.setColor(new Color(220, 150, 255, fade));
            for (int k = 0; k < 6; k++) {
                g.drawOval(x - r - k, y - r / 2 - k, (r + k) * 2, r + k * 2);
                g.drawOval(x - r - k, floor - r / 4 - k, (r + k) * 2, r / 2 + k * 2);
            }
        }

        int hole = Math.max(0, 110 - t * 11); // the hole in space closes
        if (hole > 0) {
            circle(g, x, y, hole + 10, PURPLE);
            circle(g, x, y, hole + 4, Color.WHITE);
            circle(g, x, y, hole, VOID);
        }

        for (Unit e : enemies) { // small holes closing on each enemy
            int r = 36 - t * 3;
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

    private static BufferedImage copy(Image img) {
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
                : age >= 46 && age < 63 ? 3 : 0;
        return age % 2 == 0 ? power : -power;
    }
}