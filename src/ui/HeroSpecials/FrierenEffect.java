package ui.HeroSpecials;

import entity.Unit;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.List;
import util.SpriteLoader;

// Frieren (Divine): Zoltraak
public class FrierenEffect {
    public static final int HIT = 120;          // when the damage lands
    public static final int TICKS = HIT + 16;  // BattleManager hits 16 ticks before the end

    private static final Image HERO = SpriteLoader.load("assets/heroes/Frieren.png");
    private static final Image SHEET = SpriteLoader.load("assets/effects/frieren.png");
    private static final Image CIRCLE = SpriteLoader.load("assets/effects/frierenCircle.png");

    // left, top, right, bottom inside frieren.png
    private static final int[][] FRAMES = {
        {0, 0, 34, 38},     // 0 orb
        {0, 38, 243, 76},   // 1 thin beam
        {0, 77, 243, 116},  // 2 big beam
        {0, 119, 243, 159}, // 3 giant beam
        {0, 164, 235, 204}, // 4 breaking up
        {0, 208, 192, 246}  // 5 last sparks
    };

    private static final Color BLUE = new Color(90, 190, 255);
    private static final Color NAVY = new Color(5, 15, 50);

    public static void draw(Graphics g, Unit me, List<? extends Unit> enemies, int age) {
        if (HERO == null || SHEET == null) return;
        if (age < 20) {
            drawScene(g, age);
            return;
        }

        int h = me.getSpriteHeight();
        int w = HERO.getWidth(null) * h / HERO.getHeight(null);
        int x = me.getX() + 30, y = me.getY() + 15, feet = me.getY() + 60;
        int staffX = x - w / 2 + w * 63 / 65;   // where the magic comes out
        int staffY = feet - h + h * 17 / 51;

        int endX = 0, endY = 0, floor = 0;
        for (Unit e : enemies) {
            endX += e.getX() + 30;
            endY += e.getY() + 60 - e.getSpriteHeight() / 2;
            floor = Math.max(floor, e.getY() + 60);
        }
        endX /= enemies.size();
        endY /= enemies.size();
        int t = age - HIT; // below 0 = before the hit
        double angle = Math.atan2(endY - staffY, endX - staffX);
        int reach = (int) Math.hypot(endX - staffX, endY - staffY);

        // 1. the sky turns to night
        g.setColor(new Color(4, 8, 32, t < 8 ? Math.min(190, (age - 19) * 20) : 190 - (t - 8) * 20));
        g.fillRect(-20, -20, 740, 490);
        for (int i = 0; i < 90 && i < (age - 20) * 5; i++) {
            if ((age + i) % 9 == 0) continue; // twinkle
            g.setColor(new Color(220, 240, 255));
            g.fillRect(scatter(i, 700), scatter(i + 500, 260), 1 + i % 3, 1 + i % 3);
        }

        g.setColor(new Color(190, 220, 255, 35)); // moon with a soft halo
        g.fillOval(560, 25, 90, 90);
        g.setColor(new Color(235, 245, 255, 210));
        g.fillOval(580, 45, 50, 50);

        if (t >= 0 && t < 6) { // impact frames: white, navy, blue
            drawImpactFrame(g, me, enemies, staffX, staffY, endX, endY, t);
            return;
        }

        // 2. mana unsealed: a pillar and rings around her
        if (age < 40) {
            int wide = 70 * Math.min(6, age - 19) / 6 * Math.min(8, 40 - age) / 8;
            g.setColor(new Color(120, 200, 255, 60));
            g.fillRect(x - wide, -20, wide * 2, feet + 20);
            g.setColor(new Color(120, 200, 255, 120));
            g.fillRect(x - wide / 2, -20, wide, feet + 20);
            g.setColor(new Color(230, 250, 255, 210));
            g.fillRect(x - wide / 6, -20, wide / 3, feet + 20);
            for (int k = 0; k < 3; k++) {
                int r = (age * 14 + k * 60) % 180;
                drawRing(g, x, feet, r, r / 4, new Color(180, 230, 255, 255 - r));
            }
        }

        // enemy hits are drawn 3x smaller, then stretched, so they look like pixel art
        BufferedImage hits = new BufferedImage(234, 150, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = hits.createGraphics();

        // 3. five circles appear one by one in an arc.
        for (int i = 0; i < 5 && t < 12; i++) {
            int open = age - (36 + i * 6);
            if (open < 0) continue;
            double a = Math.toRadians(165 + i * 45);
            int cx = x + 15 + (int) (Math.cos(a) * 125);
            int cy = y - 10 + (int) (Math.sin(a) * 120);
            double grow = Math.min(1, (open + 1) / 10.0); // 0 to 1 in 10 ticks
            grow = 1 - (1 - grow) * (1 - grow);           // fast first, then settles
            int r = (int) ((39 + i % 2 * 6) * grow);
            if (t >= 6) { // shatter into shards
                for (int k = 0; k < 7; k++) {
                    double b = k * Math.PI * 2 / 7 + i;
                    int far = 8 + (t - 5) * 9;
                    int px = cx + (int) (Math.cos(b) * far);
                    int py = cy + (int) (Math.sin(b) * far) + (t - 6) * (t - 6);
                    g.setColor(k % 2 == 0 ? Color.WHITE : BLUE);
                    g.fillPolygon(new int[]{px, px + 7, px + 2}, new int[]{py - 6, py, py + 7}, 3);
                }
                continue;
            }
            Unit target = enemies.get(i % enemies.size());
            double aim = Math.atan2(target.getY() + 60 - target.getSpriteHeight() / 2 - cy,
                    target.getX() + 30 - cx);
            boolean firing = age >= 66 && age < 80 && (age + i) % 4 < 2;
            double twirl = (1 - grow) * 4; // extra spin while appearing
            drawDeep(g, cx, cy, r, aim, age * (i % 2 == 0 ? 0.1 : -0.1) + twirl, firing, (float) grow);

            

            // they all fire thin shots
            if (age >= 66 && age < 80 && (age + i) % 4 < 2) {
                Unit e = enemies.get(i % enemies.size());
                int tx = e.getX() + 30, ty = e.getY() + 60 - e.getSpriteHeight() / 2;
                drawRay(g, cx, cy, tx, ty);
                drawPixelHit(p, tx / 3, ty / 3, (age + i) % 4);
            }
        }

        p.dispose();
        g.drawImage(hits, 0, 0, 702, 450, null);

        if (t < 8) { // draw her again so the dark doesn't hide her
            g.drawImage(HERO, x - w / 2, feet - h, w, h, null);
        }

        int kick = age >= 80 && t < 0 ? Math.max(age % 4 < 2 ? 5 : 0, 30 - (age - 80) * 4) : 0;
        int mouth = 135 - kick; // beam starts just past the 3rd circle
        int bx = staffX + (int) (Math.cos(angle) * mouth);
        int by = staffY + (int) (Math.sin(angle) * mouth);

        
        // 4. the giant Zoltraak

        // main circles on the big beam, with kickback when it fires
        for (int k = 0; k < 3 && t < 0; k++) {
            int open = age - (68 + k * 3);
            if (open < 0) continue;
            double grow = Math.min(1, (open + 1) / 8.0); // small to full size
            int r = (int) ((120 - k * 20) * grow);       // big, medium, small
            int far = 20 + k * 25 - kick;                // close together

            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(staffX + Math.cos(angle) * far, staffY + Math.sin(angle) * far);
            g2.rotate(angle);
            g2.scale(0.45, 1); // seen from the side
            double spin = age * (k % 2 == 0 ? 0.15 : -0.2);
            drawCircle(g2, 0, 0, r, spin, false);    // dark copy, shows on the white beam
            drawCircle(g2, 0, 0, r - 6, spin, true); // bright copy on top
            g2.dispose();
        }

        if (age >= 80 && t < 0) {
            int length = (reach + 300) * Math.min(6, age - 79) / 6;
            drawBeam(g, age < 83 ? 2 : 3, staffX, staffY, angle, length, age % 4 < 2 ? 3.6 : 3.2);
        } else if (t >= 6 && t < 9) {
            drawBeam(g, 4, bx, by, angle, reach + 300, 3);
        } else if (t >= 9 && t < 12) {
            drawBeam(g, 5, bx, by, angle, reach + 300, 2.5);
        }

        if (age >= 83 && t < 0) { // two smooth ribbons spiraling around the beam
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(staffX, staffY);
            g2.rotate(angle);
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int side = -1; side <= 1; side += 2) {
                g2.setColor(side < 0 ? Color.WHITE : BLUE);
                for (int d = mouth; d < reach + 200; d += 10) {
                    g2.drawLine(d, (int) (side * Math.sin(d * 0.045 - age * 0.9) * 70),
                            d + 10, (int) (side * Math.sin((d + 10) * 0.045 - age * 0.9) * 70));
                }
            }
            g2.dispose();
        }

        if (age >= 83 && t < 0) { // gets stronger the longer it fires
            double power = (age - 83.0) / (HIT - 83); // 0 to 1
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(bx, by);
            g2.rotate(angle);

            int rings = 1 + (int) (power * 3); // shockwaves running down the beam
            int tall = 70 + (int) (power * 40);
            for (int k = 0; k < rings; k++) {
                int d = (age * 24 + k * 130) % 520 + 30;
                g2.setColor(k % 2 == 0 ? Color.WHITE : BLUE);
                for (int i = 0; i < 24; i++) {
                    double a = i * Math.PI / 12;
                    g2.fillRect(d + (int) (Math.cos(a) * 14), (int) (Math.sin(a) * tall), 6, 6);
                }
            }

            for (int i = 0; i < 6 + (int) (power * 30); i++) { // more and more sparks
                int d = (age * 35 + i * 97) % 560;
                int side = (i % 2 == 0 ? 1 : -1) * (55 + scatter(i, 50));
                g2.setColor(i % 3 == 0 ? Color.WHITE : BLUE);
                g2.fillRect(d, side, 10 + (int) (power * 20), 4);
            }
            g2.dispose();

            if (age % 8 < 2) { // soft pulse that grows
                g.setColor(new Color(200, 235, 255, (int) (60 * power)));
                g.fillRect(-20, -20, 740, 490);
            }
        }

        if (age >= 66 && age < 80) { // the orb grows on her staff
            drawOrb(g, staffX + 8, staffY, (age - 65) * 0.12 + (age % 4 < 2 ? 0.15 : 0));
            g.setColor(new Color(220, 245, 255)); // crackling around the orb
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 3 + age * 1.7;
                int mx = staffX + 8 + (int) (Math.cos(a) * 28), my = staffY + (int) (Math.sin(a) * 28);
                g.drawLine(staffX + 8, staffY, mx, my);
                g.drawLine(mx, my, staffX + 8 + (int) (Math.cos(a + 0.5) * 50),
                        staffY + (int) (Math.sin(a + 0.5) * 50));
            }
        }

        if (t < 6) return;

        // 5. a flower field blooms out from the enemies, petals rise
        drawFlowers(g, endX, floor, t - 6);
        drawSplit(g, enemies, endX, endY, t - 6);
        for (int i = 0; i < 70; i++) {
            int px = (i * 97 + t * 7) % 700;
            int py = Math.floorMod(i * 53 + 420 - t * (6 + i % 3 * 4), 430);
            g.setColor(i % 3 == 0 ? Color.WHITE : new Color(150, 200, 255));
            g.fillOval(px, py, 7, 4);
        }
    }

    // a messy but fixed number from 0 to max - 1, so stars and flowers look random
    private static int scatter(int i, int max) {
        return Math.floorMod((i + 1) * 0x9E3779B1, 100003) % max;
    }

    // the finish: the screen splits in an X, lightning, shockwaves and debris, s goes 0 to 9
    private static void drawSplit(Graphics g, List<? extends Unit> enemies, int x, int y, int s) {
        BufferedImage small = new BufferedImage(234, 150, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = small.createGraphics(); // 1 pixel here = 3 on screen
        int cx = x / 3, cy = y / 3;
        Color navy = new Color(20, 60, 160);

        int width = 16 - s * 2; // the cuts open wide, then close
        for (double a : new double[]{-0.5, 0.5}) {
            drawCut(p, cx, cy, a, width + 3, navy);
            drawCut(p, cx, cy, a, width, BLUE);
            drawCut(p, cx, cy, a, width / 3, Color.WHITE);
        }

        for (int i = 0; i < 3; i++) { // flat shockwaves
            int r = s * 15 - i * 20;
            if (r <= 0) continue;
            p.setColor(i == 1 ? Color.WHITE : BLUE);
            p.drawOval(cx - r, cy + 13 - r / 3, r * 2, r * 2 / 3);
            p.drawOval(cx - r, cy + 14 - r / 3, r * 2, r * 2 / 3);
        }

        for (Unit e : enemies) { // lightning bursting out of each enemy
            int ex = (e.getX() + 30) / 3, ey = (e.getY() + 60 - e.getSpriteHeight() / 2) / 3;
            int reach = 40 - s * 4;
            for (int i = 0; i < 6 && reach > 0; i++) {
                double a = i * Math.PI / 3 + s * 0.7 + ex;
                int px = ex, py = ey;
                for (int k = 1; k <= 3; k++) {
                    double bend = a + (k % 2 == 0 ? -0.35 : 0.35);
                    int nx = ex + (int) (Math.cos(bend) * reach * k / 3);
                    int ny = ey + (int) (Math.sin(bend) * reach * k / 3);
                    p.setColor(navy);
                    p.drawLine(px, py + 1, nx, ny + 1);
                    p.setColor(k == 1 ? Color.WHITE : BLUE);
                    p.drawLine(px, py, nx, ny);
                    px = nx;
                    py = ny;
                }
            }
        }

        for (int i = 0; i < 36; i++) { // debris flies up, then falls
            int px = cx + (scatter(i, 40) - 20) * (s + 1) / 3;
            int py = cy + 15 - (s + 1) * (3 + i % 5) + s * s / 2;
            int size = 2 + i % 3;
            p.setColor(i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? BLUE : navy);
            p.fillRect(px, py, size, size);
        }

        p.dispose();
        g.drawImage(small, 0, 0, 702, 450, null);
    }

    // a pointed slash across the whole small picture
    private static void drawCut(Graphics2D g, int x, int y, double angle, int width, Color color) {
        if (width <= 0) return;
        double cos = Math.cos(angle), sin = Math.sin(angle);
        g.setColor(color);
        g.fillPolygon(
                new int[]{x - (int) (cos * 270), x - (int) (sin * width / 2),
                          x + (int) (cos * 270), x + (int) (sin * width / 2)},
                new int[]{y - (int) (sin * 270), y + (int) (cos * width / 2),
                          y + (int) (sin * 270), y - (int) (cos * width / 2)}, 4);
    }

    // polished impact frames: white, navy, blue, t goes 0 to 5
    private static void drawImpactFrame(Graphics g, Unit me, List<? extends Unit> enemies,
                                        int sx, int sy, int x, int y, int t) {
        int frame = t / 2;
        Color back = frame == 0 ? Color.WHITE : frame == 1 ? NAVY : BLUE;
        Color fore = frame == 1 ? Color.WHITE : NAVY;
        Color accent = frame == 0 ? BLUE : frame == 1 ? new Color(40, 120, 230) : Color.WHITE;
        g.setColor(back);
        g.fillRect(-20, -20, 740, 490);

        for (int i = 0; i < 80; i++) { // speed lines, they jump every tick
            double a = i * Math.PI / 40 + t * 0.03;
            double thin = 0.004 + scatter(i + t * 7, 4) * 0.004;
            int far = 110 + scatter(i + t * 13, 150);
            g.setColor(i % 4 == 0 ? accent : fore);
            g.fillPolygon(
                    new int[]{x + (int) (Math.cos(a) * far), x + (int) (Math.cos(a - thin) * 900),
                              x + (int) (Math.cos(a + thin) * 900)},
                    new int[]{y + (int) (Math.sin(a) * far), y + (int) (Math.sin(a - thin) * 900),
                              y + (int) (Math.sin(a + thin) * 900)}, 3);
        }

        // the beam as one hard shape
        double angle = Math.atan2(y - sy, x - sx);
        int dx = (int) (-Math.sin(angle) * 55), dy = (int) (Math.cos(angle) * 55);
        int farX = x + (int) (Math.cos(angle) * 500), farY = y + (int) (Math.sin(angle) * 500);
        g.setColor(accent);
        g.fillPolygon(new int[]{sx, farX + dx, farX - dx}, new int[]{sy, farY + dy, farY - dy}, 3);

        drawStar(g, x, y, 230 + t * 16, t, fore);   // jagged burst on the hit
        drawStar(g, x, y, 195 + t * 14, t, back);

        // four-point glint
        int len = 330 - t * 25;
        g.setColor(accent);
        g.fillPolygon(new int[]{x - len, x, x + len, x}, new int[]{y, y - 9, y, y + 9}, 4);
        g.fillPolygon(new int[]{x, x + 9, x, x - 9}, new int[]{y - len, y, y + len, y}, 4);

        drawSolid(g, HERO, me, fore);
        for (Unit e : enemies) {
            drawSolid(g, SpriteLoader.load(e.getSpriteFolder() + e.getName() + ".png"), e, fore);
        }
    }

    private static void drawStar(Graphics g, int x, int y, int r, int turn, Color color) {
        int[] px = new int[28], py = new int[28];
        for (int i = 0; i < 28; i++) {
            double a = i * Math.PI / 14 + turn * 0.11;
            int far = i % 2 == 0 ? r - scatter(i + turn, 40) : r / 2;
            px[i] = x + (int) (Math.cos(a) * far);
            py[i] = y + (int) (Math.sin(a) * far * 0.7);
        }
        g.setColor(color);
        g.fillPolygon(px, py, 28);
    }

    // blue flowers, the ones near (x, floor) open first
    private static void drawFlowers(Graphics g, int x, int floor, int t) {
        for (int i = 0; i < 170; i++) {
            int px = scatter(i, 700);
            int py = floor - 15 + scatter(i + 900, Math.max(20, 460 - floor));
            int s = Math.min(5, t * 2 - Math.abs(px - x) / 60);
            if (s <= 0) continue;
            g.setColor(new Color(40, 120, 90));
            g.fillRect(px, py, 2, 9);
            g.setColor(i % 5 == 0 ? Color.WHITE : new Color(90, 150, 255));
            g.fillOval(px - s, py - s / 2, s, s);
            g.fillOval(px + 2, py - s / 2, s, s);
            g.fillOval(px + 1 - s / 2, py - s, s, s);
            g.fillOval(px + 1 - s / 2, py + 1, s, s);
            g.setColor(new Color(255, 230, 130));
            g.fillRect(px - 1, py - 1, 4, 4);
        }
    }

    // close-up: Frieren, a huge circle, then the name, t goes 0 to 19
    private static void drawScene(Graphics g, int t) {
        g.setColor(new Color(8, 12, 36));
        g.fillRect(-20, -20, 740, 490);
        drawCircle(g, 200, 230, 60 + Math.min(t, 10) * 14, t * 0.08, true);

        for (int i = 0; i < 36; i++) { // mana drifting up
            int rise = (t * 12 + i * 41) % 380;
            g.setColor(new Color(120, 200, 255, 90 + i % 4 * 40));
            g.fillRect((i * 89) % 700, 420 - rise, 3 + i % 3, 8 + i % 4 * 3);
        }

        int height = 260 + t * 3; // the camera slowly moves closer
        int width = HERO.getWidth(null) * height / HERO.getHeight(null);
        g.drawImage(HERO, 200 - width / 2, 370 - height + t * 2, width, height, null);

        if (t >= 8) { // the name slams in
            int size = Math.max(48, 90 - (t - 8) * 14);
            int shake = t < 13 ? (t % 2 == 0 ? 6 : -6) : 0;
            g.setFont(util.GameFont.of(Font.BOLD, size));
            String name = "ZOLTRAAK"; // her skill name
            int tx = 525 - g.getFontMetrics().stringWidth(name) / 2 + shake;
            g.setColor(new Color(40, 120, 230));
            g.drawString(name, tx + 5, 255);
            g.setColor(Color.WHITE);
            g.drawString(name, tx, 250);
        }

        int bar = Math.min(50, (t + 1) * 17); // black bars slide in
        g.setColor(Color.BLACK);
        g.fillRect(-20, -20, 740, bar + 20);
        g.fillRect(-20, 450 - bar, 740, bar + 20);

        if (t == 8 || t >= 18) {
            g.setColor(new Color(200, 235, 255, 150));
            g.fillRect(-20, -20, 740, 490);
        }
    }

    // two tilted layers facing the target; fades in and kicks back when firing
    private static void drawDeep(Graphics g, int x, int y, int r,
            double aim, double spin, boolean firing, float grow) {
        int kick = firing ? 10 : 0;
        int kx = x - (int) (Math.cos(aim) * kick);
        int ky = y - (int) (Math.sin(aim) * kick);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, grow)); // fade in
        g2.translate(kx, ky);
        g2.rotate(aim);
        g2.scale(0.5, 1); // tilted, so it faces the enemy
        drawCircle(g2, 0, 0, r, spin, true);                       // back layer
        drawCircle(g2, r * 2 / 3, 0, r * 3 / 5, -spin * 1.5, true); // front layer
        if (firing) { // flash on each shot
            g2.setColor(new Color(220, 245, 255, 90));
            g2.fillOval(-r, -r, r * 2, r * 2);
        }
        g2.dispose();

        if (firing) { // soft glow and a thin sparkle, only while shooting
            g.setColor(new Color(90, 190, 255, 90));
            g.fillOval(kx - 9, ky - 9, 18, 18);
            g.setColor(new Color(220, 245, 255, 180));
            g.fillOval(kx - 5, ky - 5, 10, 10);
            g.setColor(Color.WHITE);
            g.fillRect(kx - 12, ky - 1, 24, 2); // sideways ray
            g.fillRect(kx - 1, ky - 12, 2, 24); // up and down ray
        }
    }

    // her magic circle sprite, light = the bright half of the picture
    private static void drawCircle(Graphics g, int x, int y, int r, double spin, boolean light) {
        if (r < 6 || CIRCLE == null) return;
        int left = light ? 746 : 42;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.translate(x, y);
        g2.setColor(new Color(20, 90, 200, 70)); // soft glow so it shows on the night sky
        g2.fillOval(-r, -r, r * 2, r * 2);
        g2.rotate(spin);
        g2.drawImage(CIRCLE, -r, -r, r, r, left, 42, left + 620, 662, null);
        g2.dispose();
    }

    private static void drawRing(Graphics g, int x, int y, int rx, int ry, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setStroke(new BasicStroke(5));
        g2.setColor(color);
        g2.drawOval(x - rx, y - ry, rx * 2, ry * 2);
        g2.dispose();
    }

    private static void drawRay(Graphics g, int x1, int y1, int x2, int y2) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setStroke(new BasicStroke(9));
        g2.setColor(BLUE);
        g2.drawLine(x1, y1, x2, y2);
        g2.setStroke(new BasicStroke(3));
        g2.setColor(Color.WHITE);
        g2.drawLine(x1, y1, x2, y2);
        g2.dispose();
    }

    private static void drawOrb(Graphics g, int x, int y, double scale) {
        int[] f = FRAMES[0];
        int w = (int) (f[2] * scale / 2), h = (int) (f[3] * scale / 2);
        g.drawImage(SHEET, x - w, y - h, x + w, y + h, f[0], f[1], f[2], f[3], null);
    }

    // the round start keeps its shape, the rest stretches to the length
    private static void drawBeam(Graphics g, int frame, int x, int y, double angle,
                                 int length, double scale) {
        int[] f = FRAMES[frame];
        int cap = 34;
        int half = (int) ((f[3] - f[1]) * scale / 2);
        int head = (int) (cap * scale);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.rotate(angle);
        if (frame == 2 || frame == 3) { // trim the petals off the start
            int r = half * 6 / 10;      // size of the round start
            int c = head / 6;           // its center
            int flare = head;           // where the beam reaches full width

            java.awt.geom.Area shape = new java.awt.geom.Area(
                    new java.awt.geom.Ellipse2D.Double(c - r, -r, r * 2, r * 2));
            shape.add(new java.awt.geom.Area(new java.awt.Polygon(
                    new int[]{c, flare, length, length, flare, c},
                    new int[]{-r, -half, -half, half, half, r}, 6)));
            g2.clip(shape);
        }
        g2.drawImage(SHEET, -head / 3, -half, head * 2 / 3, half, f[0], f[1], cap, f[3], null);
        if (length > head) {
            g2.drawImage(SHEET, head * 2 / 3, -half, length, half, cap, f[1], f[2], f[3], null);
        }
        g2.dispose();
    }

    // one pixel hit: white core, four spikes and a growing rune ring, step 0 or 1
    private static void drawPixelHit(Graphics g, int x, int y, int step) {
        int r = 5 + step * 2;          // the ring grows
        int len = 11 - step * 2;       // the spikes shrink
        Color navy = new Color(20, 60, 160);

        for (int i = 0; i < 16; i++) { // ring of square runes, dark edge under it
            double a = i * Math.PI / 8;
            int px = x + (int) Math.round(Math.cos(a) * r);
            int py = y + (int) Math.round(Math.sin(a) * r);
            g.setColor(navy);
            g.fillRect(px, py + 1, 2, 2);
            g.setColor(i % 2 == 0 ? Color.WHITE : BLUE);
            g.fillRect(px, py, 2, 2);
        }

        g.setColor(navy);              // outline of the spikes
        g.fillRect(x - len - 1, y - 1, len * 2 + 3, 3);
        g.fillRect(x - 1, y - len - 1, 3, len * 2 + 3);
        g.setColor(BLUE);
        g.fillRect(x - len, y, len * 2 + 1, 1);
        g.fillRect(x, y - len, 1, len * 2 + 1);
        g.setColor(Color.WHITE);       // bright diamond core
        for (int row = -3; row <= 3; row++) {
            int half = 3 - Math.abs(row);
            g.fillRect(x - half, y + row, half * 2 + 1, 1);
        }
    }

    // a one-color copy of a sprite, standing where the unit stands
    private static void drawSolid(Graphics g, Image img, Unit u, Color color) {
        if (img == null) return;
        int h = u.getSpriteHeight();
        int w = img.getWidth(null) * h / img.getHeight(null);
        BufferedImage copy = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D b = copy.createGraphics();
        b.drawImage(img, 0, 0, w, h, null);
        b.setComposite(AlphaComposite.SrcIn);
        b.setColor(color);
        b.fillRect(0, 0, w, h);
        b.dispose();
        g.drawImage(copy, u.getX() + 30 - w / 2, u.getY() + 60 - h, null);
    }

    // rumble while the circles fire, hard slam on the hit
    public static int shake(int age) {
        int power = age >= 66 && age < 80 ? 2
                : age >= 80 && age < HIT ? 4 + (age - 80) / 7
                : age >= HIT && age < HIT + 14 ? HIT + 16 - age : 0;
        return age % 2 == 0 ? power : -power;
    }
}