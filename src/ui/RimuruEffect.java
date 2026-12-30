package ui;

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

// Rimuru (Mythic): Beelzebub
public class RimuruEffect {
    public static final int HIT = 60;          // when the damage lands
    public static final int TICKS = HIT + 16;  // BattleManager hits 16 ticks before the end

    private static final Image HERO = SpriteLoader.load("assets/heroes/Rimuru.png");
    private static final Image SHEET = SpriteLoader.load("assets/effects/rimuru.png");

    private static final Image GLOW = violetCopy(SHEET); // bright rim for the dark art

    // inside rimuru.png: left, top, right, bottom, then the anchor (x, y)
    private static final int[][] FRAMES = {
        {109, 28, 277, 187, 192, 107},     // 0 orb
        {109, 222, 407, 404, 190, 313},    // 1 claws
        {109, 429, 551, 612, 190, 522},    // 2 jaws
        {109, 632, 695, 826, 190, 728},    // 3 giant jaws
        {298, 845, 516, 1027, 407, 937},   // 4 vortex
        {149, 1064, 520, 1232, 380, 1148}  // 5 fading
    };

    private static final Color PURPLE = new Color(150, 60, 230);
    private static final Color SKY = new Color(130, 220, 255);
    private static final Color DARK = new Color(12, 0, 22);

    public static void draw(Graphics g, Unit me, List<? extends Unit> enemies, int age) {
        if (HERO == null || SHEET == null) return;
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

        int h = me.getSpriteHeight();
        int w = HERO.getWidth(null) * h / HERO.getHeight(null);
        int left = me.getX() + 30 - w / 2, top = me.getY() + 60 - h;
        int handX = left + w * 9 / 10, handY = top + h / 2;
        double angle = Math.atan2(endY - handY, endX - handX);
        int reach = (int) Math.hypot(endX - handX, endY - handY);
        int t = age - HIT; // below 0 = before the hit

        // signature: the world becomes the inside of Gluttony
        if (t < 12) drawVoid(g, me.getX() + 30, me.getY() + 30, endX, endY, age);
        if (t < 0) { // draw the enemies again so they stand in the void
            for (Unit e : enemies) {
                Image img = SpriteLoader.load(e.getSpriteFolder() + e.getName() + ".png");
                if (img == null) continue;
                int eh = e.getSpriteHeight();
                int ew = img.getWidth(null) * eh / img.getHeight(null);
                g.drawImage(img, e.getX() + 30 - ew / 2, e.getY() + 60 - eh, ew, eh, null);
            }
        }
        if (t < 0) { // draw him again so the dark doesn't hide him
            g.drawImage(HERO, left, top, w, h, null);
            drawMotes(g, me.getX() + 30, me.getY() + 60, age);
        }

        if (age < 34) {        // the orb swells in front of him
            double size = 0.2 + (age - 18) * 0.025 + (age % 4 < 2 ? 0.05 : 0);
            drawFrame(g, 0, handX + 15, handY, size, 0);
            drawPull(g, handX + 15, handY, age, 90);
            drawBolts(g, handX + 15, handY, 20 + (age - 18) * 3, age);
        } else if (age < 42) { // claws reach out
            drawFrame(g, 1, handX, handY, 0.4 + (age - 34) * 0.04, angle);
            drawBolts(g, handX, handY, 60, age);
            drawTrail(g, handX, handY, angle, 30 + (age - 34) * 18, age);
        } else if (t < 0) {    // the jaws lunge at the enemies
            double done = Math.min(1, (age - 41) / 11.0);
            int frame = age < 46 ? 2 : 3;
            int[] f = FRAMES[frame];
            double full = (reach + 80.0) / (f[2] - f[4]); // the mouth ends past the enemies
            double size = full * (0.35 + 0.65 * done * done);
            drawFrame(g, frame, handX, handY, size + (age % 4 < 2 ? 0.02 : 0), angle);
            drawTrail(g, handX, handY, angle, (int) (reach * (0.4 + 0.6 * done)), age);
            drawBolts(g, handX, handY, 55, age);
            if (age >= 52) drawTeeth(g, (age - 51) * 225 / 8); // signature: the bite
        } else if (t < 4) {    // swallowed whole
            g.setColor(t < 1 ? Color.WHITE : DARK);
            g.fillRect(-20, -20, 740, 490);
            for (Unit e : enemies) {
                drawShape(g, SpriteLoader.load(e.getSpriteFolder() + e.getName() + ".png"), e, PURPLE);
            }
            drawShape(g, HERO, me, SKY);
            if (t >= 1) { // the jaws stay shut for a moment
                drawTeeth(g, 225);
                drawClash(g, t);
            }
        } else {
            if (t < 11) {      // the vortex devours what is left
                drawFrame(g, 4, endX, endY, 0.9 + Math.min(t - 4, 3) * 0.2, age * 0.6);
                drawPull(g, endX, endY, age * 2, 200);
                drawBolts(g, endX, endY, 130 - (t - 4) * 10, age);
                for (int i = 0; i < 16; i++) { // rubble spiralling in
                    double a = i * 2.4 + t * 0.5;
                    int far = Math.max(0, 230 - (t - 4) * 30 - i * 5);
                    int size = 6 + i % 3 * 4;
                    g.setColor(i % 2 == 0 ? DARK : new Color(90, 75, 110));
                    g.fillRect(endX + (int) (Math.cos(a) * far),
                            endY + (int) (Math.sin(a) * far * 0.7), size, size);
                }
            } else {           // it fades away
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                        Math.max(0f, 1f - (t - 11) / 5f)));
                drawFrame(g2, 5, endX, endY, 0.8 + (t - 11) * 0.08, t * 0.1);
                g2.dispose();
            }
            for (int ring = 0; ring < 3; ring++) { // shockwaves
                int r = (t - 3) * 30 - ring * 40;
                if (r <= 0) continue;
                g.setColor(new Color(180, 110, 255, Math.max(0, 230 - t * 14)));
                for (int k = 0; k < 4; k++) {
                    g.drawOval(endX - r - k, endY - r / 2 - k, (r + k) * 2, r + k * 2);
                }
            }
            for (int i = 0; i < 36; i++) { // sparks flying out
                double a = i * Math.PI / 18;
                int far = 20 + (t - 3) * (12 + i % 3 * 6);
                int size = Math.max(2, 10 - t / 2);
                g.setColor(i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? SKY : PURPLE);
                g.fillRect(endX + (int) (Math.cos(a) * far),
                        endY + (int) (Math.sin(a) * far * 0.7), size, size);
            }
            drawTeeth(g, 225 - (t - 3) * 45); // jaws open again
            if (t < 12) drawClash(g, t);
        }
    }

    // a dark wave spreads from (x, y), then a slow spiral turns around (cx, cy)
    private static void drawVoid(Graphics g, int x, int y, int cx, int cy, int age) {
        int r = (age - 17) * 85;  // the wave grows
        int t = age - HIT;
        float alpha = t < 4 ? 1f : Math.max(0f, (12 - t) / 8f); // fades after the bite

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        if (r < 800) { // ring on the edge of the wave
            g2.setStroke(new java.awt.BasicStroke(12));
            g2.setColor(PURPLE);
            g2.drawOval(x - r, y - r, r * 2, r * 2);
            g2.clip(new java.awt.geom.Ellipse2D.Float(x - r, y - r, r * 2, r * 2));
        }
        g2.setColor(new Color(10, 0, 28, 225));
        g2.fillRect(-20, -20, 740, 490);

        for (int i = 0; i < 90; i++) { // stars that twinkle
            int size = (i + age / 3) % 7 == 0 ? 4 : 2;
            g2.setColor(i % 3 == 0 ? SKY : i % 3 == 1 ? Color.WHITE : PURPLE);
            g2.fillRect((i * 137) % 700, (i * 71) % 370, size, size);
        }

        for (int arm = 0; arm < 4; arm++) { // huge faint spiral
            for (int i = 0; i < 40; i++) {
                double a = arm * Math.PI / 2 + i * 0.13 - age * 0.05;
                int far = 25 + i * 11;
                int size = 6 + i / 2;
                g2.setColor(new Color(130, 50, 220, 110 - i * 2));
                g2.fillOval(cx + (int) (Math.cos(a) * far) - size / 2,
                        cy + (int) (Math.sin(a) * far * 0.6) - size / 2, size, size);
            }
        }

        for (int i = 0; i < 22; i++) { // violet mist rolling along the floor
            int mx = (i * 83 + age * (2 + i % 3)) % 840 - 70;
            g2.setColor(new Color(120, 40, 200, 40));
            g2.fillOval(mx, 345 + (i * 29) % 80, 130, 36);
        }

        for (int i = 0; i < 40; i++) { // the world being pulled into the enemies
            double a = i * 2.4;
            int far = 460 - (age * 9 + i * 53) % 440;
            int size = 3 + far / 70;
            g2.setColor(i % 2 == 0 ? new Color(120, 100, 150) : SKY);
            g2.fillRect(cx + (int) (Math.cos(a) * far), cy + (int) (Math.sin(a) * far * 0.6),
                    size, size);
        }
        g2.dispose();
    }

    // close-up with a spinning vortex behind him, t goes 0 to 17
    private static void drawScene(Graphics g, int t) {
        g.setColor(DARK);
        g.fillRect(-20, -20, 740, 490);
        drawFrame(g, 4, 195, 225, 1 + t * 0.06, t * 0.25);

        int height = 250 + t * 3; // the camera slowly moves closer
        int width = HERO.getWidth(null) * height / HERO.getHeight(null);
        g.drawImage(HERO, 195 - width / 2, 365 - height + t * 2, width, height, null);
        drawMotes(g, 350, 440, t * 2);

        if (t >= 7) { // the name slams in, then shakes
            int size = Math.max(46, 84 - (t - 7) * 14);
            int shake = t < 12 ? (t % 2 == 0 ? 6 : -6) : 0;
            g.setFont(util.GameFont.of(Font.BOLD, size));
            String name = "BEELZEBUB"; // his skill name
            int tx = 530 - g.getFontMetrics().stringWidth(name) / 2 + shake;
            g.setColor(PURPLE);
            g.drawString(name, tx + 5, 255);
            g.setColor(Color.WHITE);
            g.drawString(name, tx, 250);
        }

        int bar = Math.min(50, (t + 1) * 17); // black bars slide in
        g.setColor(Color.BLACK);
        g.fillRect(-20, -20, 740, bar + 20);
        g.fillRect(-20, 450 - bar, 740, bar + 20);

        if (t == 7 || t >= 16) {
            g.setColor(new Color(210, 180, 255, 150));
            g.fillRect(-20, -20, 740, 490);
        }
    }

    // giant jaws closing from the top and bottom, depth 225 = shut
    private static void drawTeeth(Graphics g, int depth) {
        if (depth <= 0) return;
        drawJaw(g, depth, 1);  // top
        drawJaw(g, depth, -1); // bottom
    }

    // way 1 = top jaw, -1 = bottom jaw
    private static void drawJaw(Graphics g, int depth, int way) {
        int edge = way == 1 ? 0 : 450;

        // back row: small dim fangs
        for (int x = 15; x < 700; x += 55) {
            int base = edge + way * (depth - 75 + curve(x));
            drawFang(g, x, base, way * 55, 20, new Color(90, 40, 140), new Color(50, 15, 85));
        }

        // gums: a curved dark shape with a glowing lip
        int[] px = new int[19], py = new int[19];
        for (int i = 0; i <= 16; i++) {
            px[i] = -30 + i * 48;
            py[i] = edge + way * (depth - 75 + curve(px[i]));
        }
        px[17] = 740;  py[17] = edge - way * 40;
        px[18] = -30;  py[18] = edge - way * 40;
        g.setColor(DARK);
        g.fillPolygon(px, py, 19);

        // front row: big fangs, the bottom ones fit between the top ones
        for (int i = 0; i < 9; i++) {
            int x = i * 85 + (way == 1 ? 0 : 42);
            int base = edge + way * (depth - 82 + curve(x));
            int length = i == 2 || i == (way == 1 ? 6 : 5) ? 140 : i % 2 == 0 ? 95 : 70;
            drawFang(g, x, base, way * length, 27, Color.WHITE, new Color(170, 130, 230));
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setStroke(new java.awt.BasicStroke(9));
        g2.setColor(PURPLE);
        g2.drawPolyline(px, py, 17);
        g2.setStroke(new java.awt.BasicStroke(3));
        g2.setColor(new Color(220, 170, 255));
        g2.drawPolyline(px, py, 17);
        g2.dispose();
    }

    // the mouth is curved: the corners reach further than the middle
    private static int curve(int x) {
        return (x - 350) * (x - 350) / 2600;
    }

    // a curved pointed fang with a shaded side and a dark outline
    private static void drawFang(Graphics g, int x, int base, int length, int half,
                                 Color light, Color shade) {
        int bend = x < 350 ? 10 : -10;
        int[] px = {x - half, x - half / 2 + bend / 2, x + bend, x + half / 2 + bend / 2, x + half};
        int[] py = {base, base + length * 3 / 5, base + length, base + length / 2, base};
        g.setColor(light);
        g.fillPolygon(px, py, 5);
        g.setColor(shade);
        g.fillPolygon(new int[]{x, x + bend, x + half / 2 + bend / 2, x + half},
                new int[]{base, base + length, base + length / 2, base}, 4);
        g.setColor(DARK);
        g.drawPolygon(px, py, 5);
    }

    // sparks where the fangs clash
    private static void drawClash(Graphics g, int t) {
        for (int i = 0; i < 70; i++) {
            int x = (i * 67) % 700 + (i % 2 == 0 ? t : -t) * (4 + i % 5 * 3);
            int y = 225 + (i % 2 == 0 ? 1 : -1) * t * (3 + i % 4 * 4) + (i * 13) % 30 - 15;
            int size = Math.max(2, 11 - t - i % 3 * 2);
            g.setColor(i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? SKY : new Color(200, 120, 255));
            g.fillRect(x, y, size, size);
        }
    }

    // jagged bolts jumping around a point
    private static void drawBolts(Graphics g, int x, int y, int reach, int age) {
        for (int i = 0; i < 5; i++) {
            double a = i * Math.PI * 2 / 5 + age / 2 * 1.9;
            int midX = x + (int) (Math.cos(a + 0.4) * reach / 2);
            int midY = y + (int) (Math.sin(a + 0.4) * reach / 2);
            int tipX = x + (int) (Math.cos(a) * reach), tipY = y + (int) (Math.sin(a) * reach);
            g.setColor(i % 2 == 0 ? SKY : Color.WHITE);
            g.drawLine(x, y, midX, midY);
            g.drawLine(midX, midY, tipX, tipY);
            g.drawLine(x, y + 1, midX, midY + 1);
            g.drawLine(midX, midY + 1, tipX, tipY + 1);
        }
    }

    // shadow flecks streaming off the jaws as they lunge
    private static void drawTrail(Graphics g, int x, int y, double angle, int length, int age) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.rotate(angle);
        for (int i = 0; i < 46; i++) {
            int along = (age * 23 + i * 47) % Math.max(1, length);
            int side = ((i * 31) % 120 - 60) * (40 + along / 4) / 100;
            int size = 3 + i % 3 * 2;
            g2.setColor(i % 4 == 0 ? Color.WHITE : i % 4 == 1 ? SKY : i % 4 == 2 ? PURPLE : DARK);
            g2.fillRect(along, side, size * 3, size);
        }
        g2.dispose();
    }

    // bits being sucked into a point
    private static void drawPull(Graphics g, int x, int y, int age, int range) {
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12 + age * 0.08;
            int far = range - (age * 6 + i * 29) % range;
            g.setColor(i % 3 == 0 ? SKY : PURPLE);
            g.fillRect(x + (int) (Math.cos(a) * far), y + (int) (Math.sin(a) * far), 5, 5);
        }
    }

    private static void drawMotes(Graphics g, int x, int floor, int age) {
        for (int i = 0; i < 26; i++) {
            int rise = (age * 5 + i * 37) % 130;
            g.setColor(i % 4 == 0 ? Color.WHITE : i % 2 == 0 ? SKY : PURPLE);
            g.fillRect(x - 50 + (i * 29) % 100, floor - rise, 4, 11 - rise / 15);
        }
    }

    // one picture with a violet rim, its anchor on (x, y), turned by angle
    private static void drawFrame(Graphics g, int frame, int x, int y, double scale, double angle) {
        if (GLOW != null) {
            drawPicture(g, GLOW, frame, x - 3, y, scale, angle);
            drawPicture(g, GLOW, frame, x + 3, y, scale, angle);
            drawPicture(g, GLOW, frame, x, y - 3, scale, angle);
            drawPicture(g, GLOW, frame, x, y + 3, scale, angle);
        }
        drawPicture(g, SHEET, frame, x, y, scale, angle);
    }

    private static Image violetCopy(Image img) {
        if (img == null) return null;
        BufferedImage copy = new BufferedImage(img.getWidth(null), img.getHeight(null),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = copy.createGraphics();
        g.drawImage(img, 0, 0, null);
        g.setComposite(AlphaComposite.SrcIn);
        g.setColor(new Color(185, 100, 255));
        g.fillRect(0, 0, copy.getWidth(), copy.getHeight());
        g.dispose();
        return copy;
    }

    private static void drawPicture(Graphics g, Image img, int frame, int x, int y,
                                    double scale, double angle) {
        int[] f = FRAMES[frame];
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.rotate(angle);
        g2.drawImage(img, (int) ((f[0] - f[4]) * scale), (int) ((f[1] - f[5]) * scale),
                (int) ((f[2] - f[4]) * scale), (int) ((f[3] - f[5]) * scale),
                f[0], f[1], f[2], f[3], null);
        g2.dispose();
    }

    // a one-color copy of a sprite, standing where the unit stands
    private static void drawShape(Graphics g, Image img, Unit u, Color color) {
        if (img == null) return;
        int h = u.getSpriteHeight();
        int w = img.getWidth(null) * h / img.getHeight(null);
        BufferedImage shape = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D b = shape.createGraphics();
        b.drawImage(img, 0, 0, w, h, null);
        b.setComposite(AlphaComposite.SrcIn);
        b.setColor(color);
        b.fillRect(0, 0, w, h);
        b.dispose();
        g.drawImage(shape, u.getX() + 30 - w / 2, u.getY() + 60 - h, null);
    }

    // rumble while the jaws lunge, huge slam on the bite
    public static int shake(int age) {
        int power = age >= 42 && age < HIT ? 3
                : age >= HIT && age < HIT + 14 ? HIT + 16 - age : 0;
        return age % 2 == 0 ? power : -power;
    }
}