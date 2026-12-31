package ui.HeroSpecials;

import entity.Unit;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.List;
import util.SpriteLoader;

// Saitama: Serious Punch
public class SaitamaEffect {
    private static final int HIT = 44;   // the punch connects
    public static final int TICKS = 142; // damage lands 16 ticks before this (tick 126)

    private static final Image HERO = SpriteLoader.load("assets/heroes/Saitama.png");
    private static final Image SHEET = SpriteLoader.load("assets/effects/saitama.png");

    // six poses side by side, each cell 208 x 188, back foot at x = 32
    private static final Image MOVES =
            SpriteLoader.load("assets/effects/saitamaSixFrameAnimationMovement.png");
    private static final Image[] POSE = cutPoses(); // stand, wind-up, punch, smear, burst, recover

    // frames in saitama.png: spark, burst, lance, cone, ring, dust
    private static final int[][] F = {
        {0, 58, 93, 157}, {111, 40, 191, 176}, {211, 84, 347, 132},
        {369, 0, 547, 216}, {576, 5, 652, 211}, {659, 139, 835, 216}
    };

    public static void draw(Graphics g, Unit me, List<? extends Unit> enemies, int age) {
        if (HERO == null || SHEET == null || MOVES == null || enemies.isEmpty()) return;
        if (age < 20) {
            drawEyes(g, age);
            return;
        }

        // BattlePanel has already moved him in front of the first enemy
        Unit target = enemies.get(0);
        int h = me.getSpriteHeight();
        int w = HERO.getWidth(null) * h / HERO.getHeight(null);
        int x = target.getX() - 40, floor = target.getY() + 60;
        double k = h / 150.0; // size of the pose pictures in game
        int fistX = x + w / 2 - 12, fistY = floor - (int) (95 * k);
        int foot = fistX - (int) (155 * k); // so the punching pose ends at fistX

        if (age >= HIT && age < HIT + 12) {
            drawImpactFrame(g, enemies, foot, floor, k, fistX, fistY, age - HIT);
            return;
        }
        if (age >= HIT) age -= 6; // the timings below start right after the impact frames

        if (age >= 76 && age < 96) { // look up: the sky rips open
            drawSkyTear(g, age - 76);
            return;
        }
        if (age >= 96) age -= 20; // the timings below continue after the sky shot
        if (age >= 76 && age < 100) { // cut to space: the whole planet's sky splits
            drawPlanet(g, age - 76);
            return;
        }

        // the world goes quiet and gray
        int dim = age < 104 ? 150 : Math.max(0, 150 - (age - 104) * 13);
        g.setColor(new Color(50, 54, 66, dim));
        g.fillRect(-20, -20, 740, 490);

        // small picture, stretched 3x so it stays pixel art
        BufferedImage small = new BufferedImage(234, 150, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = small.createGraphics();
        int sx = x / 3, sf = floor / 3;

        drawSky(p, sx, age, dim);

        if (age < HIT) { // cracked ground and floating pebbles
            int reach = Math.min(50, (age - 19) * 4);
            p.setColor(new Color(10, 8, 12));
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4;
                int mx = sx + (int) (Math.cos(a) * reach / 2), my = sf + (int) (Math.sin(a) * reach / 8) + 2;
                p.drawLine(sx, sf, mx, my);
                p.drawLine(mx, my, sx + (int) (Math.cos(a) * reach), sf + (int) (Math.sin(a) * reach / 5));
            }
            for (int i = 0; i < 26; i++) {
                int px = sx - 40 + (i * 37) % 90;
                int py = sf - (i * 17) % 30 * Math.min(12, age - 20) / 12 - (age % 4 < 2 ? 1 : 0);
                p.setColor(new Color(130, 112, 100));
                p.fillRect(px, py, 2 + i % 3, 2 + i % 3);
            }
        }

        if (age >= 50 && age < 76) { // wind lines
            p.setColor(new Color(215, 238, 255));
            for (int i = 0; i < 30; i++) {
                int lx = (i * 53 + age * 22) % 260 - 20, ly = (i * 29 + 7) % 150;
                p.drawLine(lx, ly, lx + 22, ly);
            }
        }

        if (age >= 100) { // the ground is torn open
            drawAftermath(p, sx, sf, age - 100);
        }
        if (age >= 52 && age < 76) { // the punch: a wall of air
            drawBlast(p, fistX / 3, fistY / 3, age - 52);
            for (int i = 0; i < 14; i++) { // chunks of ground ripped forward
                int d = (i * 29 + (age - 52) * 13) % 190;
                rock(p, sx + d, sf - (d * (i % 5 + 2) / 9) + i % 4, 3 + i % 4);
            }
        }
        p.dispose();
        g.drawImage(small, 0, 0, 702, 450, null);

        // draw his current pose in front of the dark
        int pose = age < 30 ? 0 : age < 40 ? 1 : age < 42 ? 2 : age < HIT ? 3
                : age < 100 ? 4 : age < 104 ? 5 : 0;
        g.drawImage(POSE[pose], foot - (int) (32 * k), floor - (int) (188 * k),
                (int) (208 * k), (int) (188 * k), null);

        if (age >= 30 && age < HIT) { // one small spark at his fist
            // on his pulled-back fist while he winds up, then in front of the punch
            int size = 24 + (age % 3) * 8 + (age - 30) * 3;
            boolean windUp = age < 40;
            frame(g, 0, windUp ? foot + (int) (43 * k) - size / 4 : fistX - 14,
                    windUp ? floor - (int) (106 * k) : fistY, size, 1f);
        }
        for (int i = 0; i < 4; i++) { // huge rings race away
            int t = age - 56 - i * 4;
            if (t >= 0 && t < 10) {
                frame(g, 4, fistX + 20 + t * 55, fistY, 160 + t * 45, 1f - t / 10f);
            }
        }
        if (age >= 52 && age < 56) { // white flash
            g.setColor(new Color(255, 255, 255, 230 - (age - 52) * 55));
            g.fillRect(-20, -20, 740, 490);
        }
        if (age >= 100) { // dust drifts away
            frame(g, 5, target.getX() + (age - 100) * 8, floor - 55, 130, Math.max(0f, 1f - (age - 100) / 14f));
        }

        // Raw animation age 126 becomes visual age 100 after the two
        // cinematic offsets above. This is the actual gameplay action frame.
        if (age >= 100 && age < 108) {
            drawFinalImpact(g, me, enemies, age - 100);
        }

        if (age >= 104) { // "OK."
            int head = foot + (int) (43 * k), top = floor - (int) (188 * k);
            g.setColor(Color.BLACK);
            g.fillRect(head - 35, top - 40, 70, 34);
            g.setColor(Color.WHITE);
            g.fillRect(head - 32, top - 37, 64, 28);
            g.setColor(Color.BLACK);
            g.setFont(util.GameFont.of(Font.BOLD, 20));
            g.drawString("OK.", head - g.getFontMetrics().stringWidth("OK.") / 2, top - 16);
        }
    }

    // Final impact at raw animation age 126, when the shared timing system
    // applies Saitama's skill. Frame 0 is a hard whiteout; later frames are
    // the expanding shockwave and fragments left by the planetary punch.
    private static void drawFinalImpact(
            Graphics g,
            Unit me,
            List<? extends Unit> enemies,
            int t) {

        if (me == null || enemies == null || enemies.isEmpty() || t < 0 || t >= 8) {
            return;
        }

        Unit target = enemies.get(0);
        int cx = target.getX() + 30;
        int cy = target.getY() + 60 - target.getSpriteHeight() / 2;

        Graphics2D fx = (Graphics2D) g.create();
        try {
            if (t == 0) {
                // The exact action frame: a clean white impact cut with
                // black silhouettes and a sharp radial burst.
                fx.setColor(new Color(245, 248, 255, 238));
                fx.fillRect(-20, -20, 740, 490);

                solid(
                        fx,
                        HERO,
                        me.getX() + 30,
                        me.getY() + 60,
                        me.getSpriteHeight(),
                        Color.BLACK
                );

                for (Unit enemy : enemies) {
                    if (enemy == null) {
                        continue;
                    }

                    Image enemyImage = SpriteLoader.load(
                            enemy.getSpriteFolder() + enemy.getName() + ".png"
                    );

                    solid(
                            fx,
                            enemyImage,
                            enemy.getX() + 30,
                            enemy.getY() + 60,
                            enemy.getSpriteHeight(),
                            Color.BLACK
                    );
                }

                burstLines(fx, cx, cy, 0, Color.BLACK);

                fx.setColor(Color.WHITE);
                fx.fillOval(cx - 9, cy - 9, 18, 18);
                fx.setColor(new Color(115, 195, 255));
                fx.setStroke(new java.awt.BasicStroke(3f));
                fx.drawOval(cx - 17, cy - 17, 34, 34);
                return;
            }

            // Frames 1-7: layered shockwaves expand and lose intensity.
            int baseAlpha = Math.max(0, 225 - (t - 1) * 32);

            for (int ring = 0; ring < 3; ring++) {
                int radius = 24 + t * 39 + ring * 27;
                int alpha = Math.max(0, baseAlpha - ring * 48);
                if (alpha == 0) {
                    continue;
                }

                fx.setComposite(AlphaComposite.getInstance(
                        AlphaComposite.SRC_OVER,
                        alpha / 255f
                ));
                fx.setStroke(new java.awt.BasicStroke(
                        ring == 0 ? 5f : ring == 1 ? 3f : 1.5f
                ));
                fx.setColor(ring == 1
                        ? new Color(110, 185, 255)
                        : Color.WHITE);

                fx.drawOval(
                        cx - radius,
                        cy - radius / 2,
                        radius * 2,
                        radius
                );
            }

            // Radial streaks reinforce the force of the final hit.
            for (int i = 0; i < 28; i++) {
                double angle = i * Math.PI * 2 / 28.0;
                int inner = 12 + t * 4;
                int outer = 75 + t * (17 + i % 4 * 6);

                int x1 = cx + (int) (Math.cos(angle) * inner);
                int y1 = cy + (int) (Math.sin(angle) * inner);
                int x2 = cx + (int) (Math.cos(angle) * outer);
                int y2 = cy + (int) (Math.sin(angle) * outer * 0.72);

                int alpha = Math.max(0, baseAlpha - (i % 3) * 28);
                fx.setComposite(AlphaComposite.getInstance(
                        AlphaComposite.SRC_OVER,
                        alpha / 255f
                ));
                fx.setStroke(new java.awt.BasicStroke(
                        i % 5 == 0 ? 3f : 1.5f
                ));
                fx.setColor(i % 3 == 0
                        ? Color.WHITE
                        : new Color(125, 195, 255));
                fx.drawLine(x1, y1, x2, y2);
            }

            // Deterministic square fragments; positions are stable per frame.
            for (int i = 0; i < 24; i++) {
                double angle = i * 2.399963229728653 + t * 0.11;
                int distance = 22 + t * (11 + i % 4 * 4);
                int px = cx + (int) (Math.cos(angle) * distance);
                int py = cy + (int) (Math.sin(angle) * distance * 0.72);
                int size = Math.max(2, 8 - t / 2);

                fx.setComposite(AlphaComposite.getInstance(
                        AlphaComposite.SRC_OVER,
                        Math.max(0.15f, baseAlpha / 255f)
                ));
                fx.setColor(i % 3 == 0
                        ? Color.WHITE
                        : i % 3 == 1
                                ? new Color(125, 195, 255)
                                : new Color(35, 75, 145));
                fx.fillRect(px, py, size, size);
            }
        } finally {
            fx.dispose();
        }
    }

    // a huge ragged blast that fills everything in front of him, t goes 0 to 23
    private static void drawBlast(Graphics2D p, int fx, int fy, int t) {
        double grow = Math.min(1, 0.3 + t * 0.12);
        int reach = 30 + t * 45;
        int alpha = t < 18 ? 255 : (24 - t) * 40;
        Color[] colors = {new Color(30, 60, 140, alpha), new Color(105, 190, 255, alpha),
                          new Color(255, 255, 255, alpha)};
        double[] slopes = {0.8, 0.58, 0.38};
        for (int i = 0; i < 3; i++) {
            p.setColor(colors[i]);
            for (int x = fx; x < Math.min(234, fx + reach); x += 3) {
                int d = x - fx;
                int half = 4 + (int) (d * slopes[i] * grow);
                int up = half + Math.abs((d * 7 - t * 29 + i * 11) % 13);
                int down = half + Math.abs((d * 5 - t * 23 + i * 17) % 13);
                p.fillRect(x, fy - up, 3, up + down);
            }
        }
        p.setColor(new Color(20, 30, 70, alpha)); // streaks show the speed
        for (int i = 0; i < 16; i++) {
            int d = (i * 47 + t * 31) % 180;
            int y = fy + (int) (d * (i - 7.5) / 14 * grow);
            p.drawLine(fx + d, y, fx + d + 18, y + (int) ((i - 7.5) * 1.3));
        }
    }

    // seen from the ground: his punch rips the clouds apart, t goes 0 to 19
    private static void drawSkyTear(Graphics g, int t) {
        BufferedImage small = new BufferedImage(234, 150, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = small.createGraphics();
        for (int y = 0; y < 150; y += 10) { // clear sky hiding behind the clouds
            p.setColor(new Color(40 + y, 110 + y * 3 / 4, 235));
            p.fillRect(0, y, 234, 10);
        }
        p.setColor(new Color(255, 255, 255, 45)); // sun rays
        for (int i = -4; i <= 4; i++) {
            p.fillPolygon(new int[]{117, 117 + i * 34 - 7, 117 + i * 34 + 7}, new int[]{-20, 150, 150}, 3);
        }

        java.util.Random spot = new java.util.Random(3); // same clouds every frame
        Color[] shades = {new Color(62, 66, 86), new Color(94, 100, 122), new Color(132, 139, 162)};
        for (int i = 0; i < 750; i++) {
            int x = spot.nextInt(264) - 25, y = spot.nextInt(140) - 12;
            int passed = t * 24 - (140 - y); // the tear climbs from the bottom
            int open = Math.max(0, Math.min(75 - y / 4, passed / 4));
            x += x + 10 < 117 ? -open : open;
            if (Math.abs(x + 10 - 117) < open) continue;
            p.setColor(shades[i * 3 / 750]);
            p.fillOval(x, y, 16 + i % 13, 8 + i % 6);
            if (open > 0 && Math.abs(x + 10 - 117) < open + 12) { // lit edge of the tear
                p.setColor(new Color(235, 245, 255));
                p.fillRect(x + (x + 10 < 117 ? 14 + i % 13 : 0), y + 3, 3, 3);
            }
        }

        int top = Math.max(-10, 140 - t * 24); // the pillar of air shooting up
        int wide = Math.max(1, 16 - t);
        p.setColor(new Color(140, 205, 255));
        p.fillRect(117 - wide, top, wide * 2, 140 - top);
        p.setColor(Color.WHITE);
        p.fillRect(117 - wide / 2, top, Math.max(1, wide), 140 - top);

        p.setColor(new Color(12, 10, 18)); // hill and a tiny Saitama
        p.fillOval(20, 136, 194, 50);
        solid(p, POSE[2], 112, 140, 32, new Color(12, 10, 18));
        p.dispose();
        g.drawImage(small, -12, -8, 726, 466, null); // a bit bigger, so shake shows no edges
    }

    // the planet seen from space as the clouds are torn in two, t goes 0 to 23
    private static void drawPlanet(Graphics g, int t) {
        BufferedImage small = new BufferedImage(234, 150, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = small.createGraphics();
        p.setColor(new Color(6, 8, 20));
        p.fillRect(0, 0, 234, 150);
        p.setColor(Color.WHITE);
        for (int i = 0; i < 60; i++) {
            p.fillRect((i * 97) % 234, (i * 61) % 150, 1, 1);
        }
        p.setColor(new Color(110, 185, 255, 90));
        p.fillOval(49, 7, 136, 136);
        p.setColor(new Color(35, 105, 200));
        p.fillOval(53, 11, 128, 128);
        p.clipRect(53, 11, 128, 128);
        p.setClip(new java.awt.geom.Ellipse2D.Double(53, 11, 128, 128));
        p.setColor(new Color(70, 155, 90));
        p.fillOval(68, 30, 46, 34);
        p.fillOval(95, 48, 24, 40);
        p.fillOval(128, 78, 42, 30);
        p.fillOval(82, 108, 30, 18);

        int front = 53 + t * 16; // how far the split has travelled
        p.setColor(new Color(240, 245, 255, 235));
        java.util.Random spot = new java.util.Random(7); // same clouds every frame
        for (int i = 0; i < 420; i++) {
            int x = 42 + spot.nextInt(145), y = 6 + spot.nextInt(134);
            if (x < front) { // shove the cloud away from the split
                int push = Math.min(Math.min(22, t * 3), (front - x) / 2);
                y += y + 3 < 75 ? -push : push;
                if (Math.abs(y + 3 - 75) < push) continue;
            }
            p.fillOval(x, y, 9 + i % 8, 4 + i % 3);
        }
        p.setClip(null);
        p.setColor(new Color(180, 225, 255));
        p.fillRect(40, 75, Math.min(180, t * 16), 1); // thin trail of the punch
        if (t > 6) { // shockwave leaving the planet
            int r = 64 + (t - 6) * 5;
            p.setColor(new Color(200, 230, 255, Math.max(0, 220 - (t - 6) * 13)));
            p.drawOval(117 - r, 75 - r, r * 2, r * 2);
        }
        if (t > 10) { // a second, slower shockwave
            int r = 64 + (t - 10) * 4;
            p.setColor(new Color(255, 255, 255, Math.max(0, 180 - (t - 10) * 13)));
            p.drawOval(117 - r, 75 - r, r * 2, r * 2);
        }
        p.dispose();
        int zoom = Math.max(0, 8 - t) * 14; // the camera pulls back
        g.drawImage(small, -12 - zoom, -8 - zoom * 9 / 14, 726 + zoom * 2, 466 + zoom * 9 / 7, null);
        if (t < 3) {
            g.setColor(new Color(255, 255, 255, 220 - t * 70));
            g.fillRect(-20, -20, 740, 490);
        }
    }

    // a sky full of clouds that the punch splits in two
    private static void drawSky(Graphics2D p, int sx, int age, int dim) {
        int front = age < 50 ? -100 : sx + (age - 49) * 40; // how far the split has reached
        for (int x = 0; x < 234; x += 2) {
            int gap = 0;
            if (x < front) {
                gap = Math.min(22, (front - x) / 6 + 2) + Math.max(0, x - sx) / 12;
            }
            int lump = (int) (Math.sin(x * 0.21) * 3 + Math.sin(x * 0.57) * 2);
            int top = Math.max(0, 28 - gap + lump), bottom = 28 + gap + lump;
            if (gap > 0) { // clear blue sky in the opening
                p.setColor(new Color(110, 185, 255, dim));
                p.fillRect(x, top, 2, bottom - top);
            }
            p.setColor(new Color(128, 134, 156, dim));
            p.fillRect(x, 0, 2, top);
            p.fillRect(x, bottom, 2, Math.max(0, 54 + lump - bottom + gap));
            if (gap > 0) { // bright torn edges
                p.setColor(new Color(240, 248, 255, dim));
                p.fillRect(x, top - 2, 2, 2);
                p.fillRect(x, bottom, 2, 2);
            }
        }
    }

    // splits the pose sheet into its six pictures
    private static Image[] cutPoses() {
        Image[] poses = new Image[6];
        if (MOVES == null) return poses;
        if (MOVES.getWidth(null) != 1248) {
            System.out.println("saitamaSixFrameAnimationMovement.png should be 1248 x 188");
        }
        for (int i = 0; i < 6; i++) {
            BufferedImage one = new BufferedImage(208, 188, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = one.createGraphics();
            g.drawImage(MOVES, -i * 208, 0, null);
            g.dispose();
            poses[i] = one;
        }
        return poses;
    }

    // silent close-up, his eyes open, t goes 0 to 19
    private static void drawEyes(Graphics g, int t) {
        g.setColor(Color.BLACK);
        g.fillRect(-20, -20, 740, 490);
        int iw = HERO.getWidth(null), ih = HERO.getHeight(null);
        int left = iw * 3 / 10, right = iw * 7 / 10, top = ih * 8 / 100, bottom = ih * 36 / 100;
        int w = 450 + t * 3, h = w * (bottom - top) / (right - left);
        int open = Math.min(100, Math.max(6, (t - 4) * 12));
        Graphics clip = g.create();
        clip.clipRect(-20, 225 - open, 740, open * 2);
        clip.drawImage(HERO, 350 - w / 2, 225 - h / 2, 350 + w / 2, 225 + h / 2,
                left, top, right, bottom, null);
        clip.dispose();
        g.setColor(new Color(255, 200, 40));
        g.fillRect(-20, 219 - open, 740, 6);
        g.fillRect(-20, 225 + open, 740, 6);
    }

    // six hard cuts, 2 ticks each, t goes 0 to 11
    private static void drawImpactFrame(Graphics g, List<? extends Unit> enemies,
                                        int foot, int floor, double k, int fx, int fy, int t) {
        int cut = t / 2;
        if (cut == 2) {
            drawSeriousEyes(g);
        } else if (cut == 3 || cut == 4) {
            drawFist(g, t - 6);
        } else {
            Color back = cut == 0 ? Color.WHITE : cut == 1 ? Color.BLACK : new Color(225, 40, 25);
            Color fore = cut == 1 ? Color.WHITE : Color.BLACK;
            g.setColor(back);
            g.fillRect(-20, -20, 740, 490);
            burstLines(g, fx, fy, t, fore);
            solid(g, POSE[cut == 5 ? 4 : 2], foot + (int) (72 * k), floor, (int) (188 * k), fore);
            for (Unit e : enemies) {
                solid(g, SpriteLoader.load(e.getSpriteFolder() + e.getName() + ".png"),
                        e.getX() + 30, e.getY() + 60, e.getSpriteHeight(), fore);
            }
            if (cut == 1) { // the screen cracks from his fist
                Graphics2D c = (Graphics2D) g.create();
                c.setColor(Color.WHITE);
                for (int i = 0; i < 9; i++) {
                    int px = fx, py = fy;
                    for (int j = 1; j <= 7; j++) {
                        double a = i * 0.7 + (j % 2 == 0 ? 0.22 : -0.22);
                        int nx = px + (int) (Math.cos(a) * 75), ny = py + (int) (Math.sin(a) * 75);
                        c.setStroke(new java.awt.BasicStroke(Math.max(1, 9 - j * 2)));
                        c.drawLine(px, py, nx, ny);
                        px = nx;
                        py = ny;
                    }
                }
                c.dispose();
            }
        }
    }

    // thick spikes pointing at (x, y)
    private static void burstLines(Graphics g, int x, int y, int t, Color color) {
        g.setColor(color);
        for (int i = 0; i < 56; i++) {
            double a = i * Math.PI / 28 + t * 0.05;
            int far = 110 + (i * 31) % 130;
            double wide = i % 4 == 0 ? 0.035 : 0.012;
            g.fillPolygon(
                    new int[]{x + (int) (Math.cos(a) * far), x + (int) (Math.cos(a - wide) * 960),
                              x + (int) (Math.cos(a + wide) * 960)},
                    new int[]{y + (int) (Math.sin(a) * far * 0.7), y + (int) (Math.sin(a - wide) * 960),
                              y + (int) (Math.sin(a + wide) * 960)}, 3);
        }
    }

    // his serious face in pure black and white
    private static void drawSeriousEyes(Graphics g) {
        BufferedImage face = new BufferedImage(234, 150, BufferedImage.TYPE_INT_ARGB);
        Graphics2D f = face.createGraphics();
        f.setColor(Color.WHITE);
        f.fillRect(0, 0, 234, 150);
        for (int side = -1; side <= 1; side += 2) { // left eye, then its mirror
            f.setColor(Color.BLACK);
            poly(f, side, new int[]{8, 14, 82, 86}, new int[]{62, 52, 34, 45});   // brow
            poly(f, side, new int[]{15, 30, 68, 80, 66, 30},
                          new int[]{73, 62, 54, 60, 82, 84});                     // eye
            f.setColor(Color.WHITE);
            poly(f, side, new int[]{21, 33, 66, 73, 63, 33},
                          new int[]{73, 66, 59, 62, 78, 80});
            f.setColor(Color.BLACK);
            f.fillOval(117 + side * 42 - 4, 66, 8, 9);                            // pupil
            for (int i = 0; i < 6; i++) {                                         // shading
                f.drawLine(117 + side * (32 + i * 7), 92, 117 + side * (26 + i * 7), 101);
            }
        }
        f.drawLine(120, 78, 112, 108); // nose
        f.drawLine(112, 108, 118, 110);
        f.fillRect(98, 128, 40, 3);    // straight mouth
        f.fillRect(0, 0, 234, 16);     // black movie bars
        f.fillRect(0, 134, 234, 16);
        f.dispose();
        g.drawImage(face, -1, 0, 702, 450, null);
    }

    // a shape measured from the middle of the face, side -1 is left, 1 is right
    private static void poly(Graphics2D p, int side, int[] fromMiddle, int[] y) {
        int[] x = new int[fromMiddle.length];
        for (int i = 0; i < x.length; i++) x[i] = 117 + side * fromMiddle[i];
        p.fillPolygon(x, y, x.length);
    }

    // the glove coming straight at the screen, t goes 0 to 3
    private static void drawFist(Graphics g, int t) {
        g.setColor(t < 2 ? new Color(255, 214, 40) : Color.WHITE);
        g.fillRect(-20, -20, 740, 490);
        burstLines(g, 350, 225, t, Color.BLACK);

        // his air lances (3rd picture in the sheet) flying out around the fist
        for (int i = 0; i < 8; i++) {
            Graphics2D r = (Graphics2D) g.create();
            r.rotate(i * Math.PI / 4 + 0.35, 350, 225);
            frame(r, 2, 480 + t * 25, 225, 80, 1f);
            r.dispose();
        }

        BufferedImage small = new BufferedImage(150, 130, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = small.createGraphics();
        p.rotate(-0.2, 75, 65); // tilted, so it looks like it is moving
        Color red = new Color(215, 30, 35), dark = new Color(125, 10, 30), shine = new Color(255, 170, 130);

        shape(p, red, 22, 48, 34, 34, 116, 30, 134, 52, 128, 96, 100, 116, 46, 112, 24, 88); // palm
        shape(p, dark, 100, 116, 128, 96, 134, 52, 116, 64, 108, 98);                        // side shadow
        int[] tops = {24, 10, 12, 22};
        for (int i = 0; i < 4; i++) { // fingers with hard, flat knuckles
            int x = 26 + i * 25, y = tops[i];
            shape(p, red, x, y + 12, x + 7, y, x + 21, y - 2, x + 26, y + 9, x + 24, y + 46,
                    x + 12, y + 54, x + 1, y + 45);
            shape(p, dark, x + 1, y + 30, x + 25, y + 27, x + 24, y + 46, x + 12, y + 54, x + 1, y + 45);
            p.setColor(shine);
            p.fillPolygon(new int[]{x + 6, x + 19, x + 8}, new int[]{y + 7, y + 3, y + 19}, 3);
        }
        shape(p, red, 18, 76, 38, 66, 90, 72, 108, 86, 94, 100, 46, 98, 26, 92);             // thumb
        shape(p, dark, 26, 92, 46, 98, 94, 100, 108, 86, 86, 88, 50, 87);
        p.setColor(shine);
        p.fillPolygon(new int[]{34, 82, 42}, new int[]{72, 76, 78}, 3);
        p.dispose();

        double k = 2.9 + t * 0.6; // it rushes closer
        int w = (int) (150 * k), h = (int) (130 * k);
        g.drawImage(small, 350 - w / 2, 215 - h / 2, w, h, null);

        g.setFont(util.GameFont.of(Font.BOLD, 54));
        String name = "SERIOUS PUNCH";
        int left = 350 - g.getFontMetrics().stringWidth(name) / 2;
        g.setColor(Color.BLACK);
        for (int dx = -4; dx <= 4; dx += 4) {
            for (int dy = -4; dy <= 4; dy += 4) {
                g.drawString(name, left + dx, 420 + dy);
            }
        }
        g.setColor(Color.WHITE);
        g.drawString(name, left, 420);
    }

    // a sharp-cornered shape with a thick dark outline, xy is x, y, x, y ...
    private static void shape(Graphics2D p, Color fill, int... xy) {
        java.awt.Polygon s = new java.awt.Polygon();
        for (int i = 0; i < xy.length; i += 2) s.addPoint(xy[i], xy[i + 1]);
        p.setColor(fill);
        p.fillPolygon(s);
        p.setStroke(new java.awt.BasicStroke(2));
        p.setColor(new Color(25, 3, 10));
        p.drawPolygon(s);
    }

    // one outlined chunk of ground
    private static void rock(Graphics2D p, int x, int y, int size) {
        int[] xs = {x, x + size, x + size + 2, x + size / 2, x - 1};
        int[] ys = {y + 1, y - 1, y + size - 1, y + size + 1, y + size - 1};
        p.setColor(new Color(150, 128, 112));
        p.fillPolygon(xs, ys, 5);
        p.setColor(new Color(35, 25, 22));
        p.drawPolygon(xs, ys, 5);
    }

    // trench, ground shockwaves and falling rocks, t starts at 0
    private static void drawAftermath(Graphics2D p, int sx, int sf, int t) {
        int length = Math.min(234, t * 30);
        for (int d = 0; d < length; d += 3) {
            int half = 2 + d / 16;
            int jag = (d * 7) % 5;
            p.setColor(new Color(35, 22, 18));
            p.fillRect(sx + 8 + d, sf - half + jag - 2, 3, half * 2);
            p.setColor(new Color(150, 128, 112));
            p.fillRect(sx + 8 + d, sf - half + jag - 4, 3, 2);
            p.fillRect(sx + 8 + d, sf + half + jag - 2, 3, 2);
        }
        for (int i = 0; i < 3; i++) { // flat rings rolling out along the floor
            int r = (t - i * 3) * 11;
            if (r > 0 && r < 150) {
                p.setColor(new Color(255, 255, 255, 220 - r));
                p.drawOval(sx - r, sf - r / 5, r * 2, r * 2 / 5);
            }
        }
        for (int i = 0; i < 18; i++) { // rocks thrown up, then falling
            int y = sf - (i % 5 + 4) * t + t * t / 2;
            if (y < sf + 8) {
                rock(p, sx + 10 + (i * 37) % 130 + t * (i % 3), y, 3 + i % 4);
            }
        }
    }

    // a one-color copy of a picture standing on (x, floor)
    private static void solid(Graphics g, Image img, int x, int floor, int h, Color color) {
        if (img == null) return;
        int w = img.getWidth(null) * h / img.getHeight(null);
        BufferedImage copy = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D b = copy.createGraphics();
        b.drawImage(img, 0, 0, w, h, null);
        b.setComposite(AlphaComposite.SrcIn);
        b.setColor(color);
        b.fillRect(0, 0, w, h);
        b.dispose();
        g.drawImage(copy, x - w / 2, floor - h, null);
    }

    // a sheet frame whose LEFT edge is at x, centered on y, "height" pixels tall
    private static void frame(Graphics g, int i, int x, int y, int height, float alpha) {
        int[] f = F[i];
        int h = height, w = (f[2] - f[0]) * h / (f[3] - f[1]);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.drawImage(SHEET, x, y - h / 2, x + w, y + h / 2, f[0], f[1], f[2], f[3], null);
        g2.dispose();
    }

    // still during the silence, a rumble, then the hardest hits
    public static int shake(int age) {
        int power;
        if (age >= HIT && age < HIT + 12) {
            power = 18;
        } else if (age >= 82 && age < 102) { // the sky tearing
            power = 14;
        } else if (age >= 102 && age < 122) { // space shot, a jolt as it starts
            power = Math.max(0, 8 - (age - 102));
        } else {
            if (age >= 122) age -= 20;
            if (age >= HIT) age -= 6;
            power = age >= 30 && age < HIT ? 2
                    : age >= 50 && age < 76 ? 22
                    : age >= 100 && age < 114 ? (114 - age) * 2 : 0;
        }
        return age % 2 == 0 ? power : -power;
    }
}