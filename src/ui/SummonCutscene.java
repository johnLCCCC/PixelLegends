package ui;

import data.Rarity;
import ui.Border.SecretBorder;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import javax.swing.*;
import util.SpriteLoader;

// full-window reveal when a rare hero is summoned; stays until the player clicks to exit
public class SummonCutscene extends JComponent {
    private static final Color SILVER = new Color(225, 230, 240);
    private static final Color NIGHT = new Color(8, 10, 18);

    private int age;
    private boolean secret;
    private boolean divine;
    private int reveal; // tick where the heroes show
    private int ready;  // exit is allowed from here
    private final Timer timer = new Timer(33, e -> {
        age++;
        repaint();
    });
    // hero name -> how many were pulled
    private final Map<String, Integer> pulls = new LinkedHashMap<>();
    private final Map<String, Image> images = new HashMap<>();
    private Rarity rarity;
    private Runnable done;

    public SummonCutscene() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                click();
            }
        });
    }

    public void play(Map<String, Integer> heroes, Rarity rarity, Runnable done) {
        this.rarity = rarity;
        this.done = done;
        secret = rarity == Rarity.SECRET;
        divine = rarity == Rarity.DIVINE;
        reveal = divine ? 90 : 40;
        ready = reveal + (divine ? 30 : 20);
        pulls.clear();
        pulls.putAll(heroes);
        for (String name : pulls.keySet()) {
            String path = "assets/heroes/" + name + ".png";
            Image img = new File(path).exists() ? SpriteLoader.load(path) : null;
            images.put(name, img);
        }
        age = 0;
        setVisible(true);
        timer.start();
    }

    // clicks do nothing until "CLICK TO EXIT" shows
    private void click() {
        if (age >= ready) {
            timer.stop();
            setVisible(false);
            done.run();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(divine ? Color.BLACK : secret ? NIGHT : new Color(12, 6, 16));
        g.fillRect(0, 0, getWidth(), getHeight());
        if (age >= reveal) {
            drawReveal(g);
        } else if (divine) {
            drawAscension(g);
        } else {
            drawCracks(g);
        }
    }

    // cracks spread from a rotating star in the middle
    private void drawCracks(Graphics g) {
        for (int i = 0; i < 9; i++) {
            double a = i * Math.PI * 2 / 9 + 0.2;
            int far = Math.min(360, age * 9);
            for (int d = 0; d < far; d += 8) {
                int zig = (d / 24 % 2 == 0) ? 7 : -7;
                int x = 350 + (int) (Math.cos(a) * d - Math.sin(a) * zig);
                int y = 225 + (int) (Math.sin(a) * d + Math.cos(a) * zig);
                g.setColor(d < 60 ? Color.WHITE : secret ? platinum(i / 9f) : rarity.color);
                g.fillRect(x / 4 * 4, y / 4 * 4, 8, 8);
            }
        }
        // rotating star that grows until the reveal
        double size = 16 + age * 3;
        drawStar(g, size, secret ? platinum(0) : rarity.color);
        drawStar(g, size * 0.6, Color.WHITE);
    }

    private Color rainbow(float offset) {
        return Color.getHSBColor(offset + age * 0.02f, 0.8f, 1f);
    }

    // Divine build-up: pixel chains lock onto a star, then shatter
    private void drawAscension(Graphics g) {
        int snap = 70; // tick where the chains break
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4 + Math.PI / 8;
            int far = 432 - Math.min(384, age * 10); // grows inward from the edge
            int fly = Math.max(0, age - snap);       // how long since the break
            for (int d = 432, link = 0; d >= far; d -= 24, link++) {
                double out = d + fly * (8 + link % 3 * 4);
                double side = fly * ((link % 5) - 2) * 3; // pieces scatter
                int x = 350 + (int) (Math.cos(a) * out - Math.sin(a) * side);
                int y = 225 + (int) (Math.sin(a) * out + Math.cos(a) * side);
                // a bright pulse runs down each chain
                boolean pulse = (link + age / 2) % 6 == 0;
                drawLink(g, x, y, link % 2 == 0, pulse ? Color.WHITE : rainbow(i / 8f));
            }
        }
        int size = Math.min(72, 16 + age);
        if (age >= snap) size = 72 + (age - snap) * 4;
        drawPixelStar(g, 350, 225, size, age * 0.08, rainbow(0));
        drawPixelStar(g, 350, 225, size / 2, age * 0.08, Color.WHITE);
    }

    // one chain link made of 8px blocks: a hollow square or a small joint
    private void drawLink(Graphics g, int x, int y, boolean ring, Color color) {
        int px = Math.floorDiv(x, 8) * 8;
        int py = Math.floorDiv(y, 8) * 8;
        g.setColor(color);
        if (ring) {
            g.fillRect(px - 8, py - 8, 24, 8);
            g.fillRect(px - 8, py + 8, 24, 8);
            g.fillRect(px - 8, py, 8, 8);
            g.fillRect(px + 8, py, 8, 8);
        } else {
            g.fillRect(px, py, 8, 8);
        }
    }

    // fills every 8px block that falls inside a turning four-point star
    private void drawPixelStar(Graphics g, int cx, int cy, int size, double turn, Color color) {
        Polygon star = new Polygon();
        for (int i = 0; i < 8; i++) {
            double a = turn + i * Math.PI / 4;
            double d = i % 2 == 0 ? size : size * 0.3;
            star.addPoint(cx + (int) (Math.cos(a) * d), cy + (int) (Math.sin(a) * d));
        }
        g.setColor(color);
        for (int x = cx - size; x < cx + size; x += 8) {
            for (int y = cy - size; y < cy + size; y += 8) {
                if (star.contains(x + 4, y + 4)) g.fillRect(x, y, 8, 8);
            }
        }
    }

    // Divine reveal: rainbow rays, small pixel stars circling the hero, falling stars
    private void drawGlory(Graphics g) {
        for (int i = 0; i < 18; i++) {
            Color c = rainbow(i / 18f);
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 75));
            g.fillArc(-150, -300, 1000, 1000, i * 20 + age, 10);
        }
        for (int i = 0; i < 6; i++) {
            double a = age * 0.05 + i * Math.PI / 3;
            int x = 350 + (int) (Math.cos(a) * 180);
            int y = 210 + (int) (Math.sin(a) * 100);
            int px = x / 4 * 4;
            int py = y / 4 * 4;
            g.setColor(rainbow(i / 6f));
            g.fillRect(px - 2, py - 18, 4, 40); // long points
            g.fillRect(px - 18, py, 40, 4);
            g.fillRect(px - 6, py - 4, 12, 12); // body
            g.setColor(Color.WHITE);
            g.fillRect(px - 2, py, 4, 4);
        }

        drawComets(g);
    }

    // pixel comets in three depths: the bigger ones are closer and fall faster
    private void drawComets(Graphics g) {
        Random r = new Random(11); // same seed, so each comet keeps its place
        for (int i = 0; i < 60; i++) {
            int depth = i % 3; // 0 far, 1 middle, 2 near
            int size = 3 + depth * 2;
            int speed = 2 + depth * 3;
            int startX = r.nextInt(700);
            int startY = r.nextInt(500);
            int y = (startY + (age - reveal) * speed) % 500 - 25;
            int x = startX + (int) (Math.sin((age + i * 9) * 0.08) * 6 * (depth + 1));
            x = x / size * size; // snap to the pixel grid
            y = y / size * size;

            // trail: fainter blocks above the head
            Color c = rainbow(i / 60f);
            for (int t = 1; t <= 4; t++) {
                g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 160 - t * 35));
                g.fillRect(x, y - t * size, size, size);
            }
            g.setColor(c);
            g.fillRect(x - size, y, size * 3, size);
            g.fillRect(x, y - size, size, size * 3);

            // near comets twinkle white
            if (depth == 2 || (age / 4 + i) % 5 == 0) {
                g.setColor(Color.WHITE);
                g.fillRect(x, y, size, size);
            }
        }
    }

    // border for the top rarities
    private void frame(Graphics g, int x, int y, int w, int h) {
        if (secret) {
            SecretBorder.draw(g, x, y, w, h);
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(new LinearGradientPaint(x, y, x + w, y + h,
                new float[]{0f, 0.5f, 1f},
                new Color[]{rainbow(0), rainbow(0.33f), rainbow(0.66f)}));
        g2.setStroke(new BasicStroke(4));
        g2.drawRoundRect(x + 3, y + 3, w - 7, h - 7, 14, 14);
        g2.dispose();
    }

    // four long points with short corners between them
    private void drawStar(Graphics g, double size, Color color) {
        Polygon star = new Polygon();
        for (int i = 0; i < 8; i++) {
            double a = age * 0.12 + i * Math.PI / 4;
            double d = i % 2 == 0 ? size : size * 0.22;
            star.addPoint(350 + (int) (Math.cos(a) * d), 225 + (int) (Math.sin(a) * d));
        }
        g.setColor(color);
        g.fillPolygon(star);
    }

    private void drawReveal(Graphics g) {
        Color c = secret ? SILVER : rarity.color;

        // turning rays
        if (divine) {
            drawGlory(g);
        } else if (secret) {
            for (int i = 0; i < 12; i++) {
                Color p = platinum(i / 12f);
                g.setColor(new Color(p.getRed(), p.getGreen(), p.getBlue(), 55));
                g.fillArc(-150, -300, 1000, 1000, i * 30 + age, 12);
            }
            drawHalo(g);
            drawSparks(g, 14);
        } else {
            drawRays(g, new Color(c.getRed(), c.getGreen(), c.getBlue(), 70), 12, 12);
        }

        if (pulls.size() == 1) {
            drawOne(g);
        } else {
            drawMany(g);
        }

        if (secret || divine) frame(g, 12, 12, 676, 426);

        // blinks once the player is allowed to leave
        if (age >= ready && (age - ready) / 15 % 2 == 0) {
            center(g, "CLICK TO EXIT", 350, secret || divine ? 428 : 444, 14, Color.WHITE);
        }

        // white flash that fades out
        int flash = 255 - (age - reveal) * 32;
        if (flash > 0) {
            g.setColor(secret ? new Color(245, 248, 255, flash) : new Color(255, 230, 230, flash));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    private void drawRays(Graphics g, Color color, int count, int width) {
        g.setColor(color);
        for (int i = 0; i < count; i++) {
            g.fillArc(-150, -300, 1000, 1000, i * 360 / count + age, width);
        }
    }

    // platinum shades from SecretBorder, sliding slowly from one to the next
    private Color platinum(float offset) {
        double wave = (Math.sin((offset * 3 + age * 0.02) * Math.PI * 2) + 1) / 2; // 0 to 1
        return new Color(
                (int) (125 + 120 * wave),
                (int) (135 + 112 * wave),
                (int) (155 + 100 * wave));
    }

    // Secret signature: a platinum halo with a white shine circling it
    private void drawHalo(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int r = Math.min(126, (age - reveal) * 16); // opens up on reveal
        for (int i = 0; i < 36; i++) {
            Color p = platinum(i / 36f);
            g2.setColor(new Color(p.getRed(), p.getGreen(), p.getBlue(), 70));
            g2.setStroke(new BasicStroke(16));
            g2.drawArc(350 - r, 205 - r, r * 2, r * 2, i * 10, 11);
            g2.setColor(p);
            g2.setStroke(new BasicStroke(4));
            g2.drawArc(350 - r, 205 - r, r * 2, r * 2, i * 10, 11);
        }
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(350 - r, 205 - r, r * 2, r * 2, -age * 7, 40);
        g2.drawArc(350 - r, 205 - r, r * 2, r * 2, -age * 7 + 180, 40);
        g2.dispose();
    }

    // twinkling stars; the fixed seed keeps them in the same places
    private void drawSparks(Graphics g, int count) {
        Random r = new Random(7);
        for (int i = 0; i < count; i++) {
            int x = 30 + r.nextInt(640);
            int y = 30 + r.nextInt(390);
            int size = 2 + (age / 3 + i) % 6;
            g.setColor(new Color(255, 255, 255, 120 + r.nextInt(135)));
            g.fillPolygon(
                    new int[]{x, x + 2, x + size, x + 2, x, x - 2, x - size, x - 2},
                    new int[]{y - size, y - 2, y, y + 2, y + size, y + 2, y, y - 2}, 8);
        }
    }

    private void drawOne(Graphics g) {
        String name = pulls.keySet().iterator().next();
        if (secret || divine) {
            drawHero(g, name, 350, 65, 600, 265);
            g.setColor(new Color(0, 0, 0, 205));
            g.fillRoundRect(140, 336, 420, 62, 14, 14);
            frame(g, 140, 336, 420, 62);
            center(g, title(), 350, 54, 26, divine ? rainbow(0) : platinum(0));
            center(g, label(name), 350, 381, 38, Color.WHITE);
            return;
        }
        drawHero(g, name, 350, 50, 600, 270);

        g.setColor(new Color(0, 0, 0, 190));
        g.fillRect(0, 335, 700, 90);
        g.setColor(rarity.color);
        g.fillRect(0, 335, 700, 4);
        g.fillRect(0, 421, 700, 4);
        center(g, title(), 350, 364, 20, rarity.color);
        center(g, label(name), 350, 408, 40, Color.WHITE);
    }

    // everyone together: one row, or two rows if more than four
    private void drawMany(Graphics g) {
        center(g, title(), 350, secret ? 44 : 34, 22, secret ? SILVER : rarity.color);
        int rows = pulls.size() > 4 ? 2 : 1;
        int cols = (pulls.size() + rows - 1) / rows;
        int w = 700 / cols;
        int h = 370 / rows;
        int i = 0;
        for (String name : pulls.keySet()) {
            int row = i / cols;
            int inRow = Math.min(cols, pulls.size() - row * cols);
            int cx = 350 - inRow * w / 2 + (i % cols) * w + w / 2; // centered row
            int top = 50 + row * h;
            drawHero(g, name, cx, top, w - 10, h - 40);
            g.setColor(new Color(0, 0, 0, 190));
            g.fillRect(cx - w / 2 + 6, top + h - 34, w - 12, 28);
            g.setColor(secret ? SILVER : rarity.color);
            g.fillRect(cx - w / 2 + 6, top + h - 34, w - 12, 3);
            center(g, label(name), cx, top + h - 13, 16, Color.WHITE);
            i++;
        }
    }

    // fits the sprite inside the box, standing on its bottom edge
    private void drawHero(Graphics g, String name, int cx, int top, int boxW, int boxH) {
        Image img = images.get(name);
        if (img == null) return;
        double scale = Math.min((double) boxW / img.getWidth(null),
                (double) boxH / img.getHeight(null));
        int w = (int) (img.getWidth(null) * scale);
        int h = (int) (img.getHeight(null) * scale);
        g.drawImage(img, cx - w / 2, top + boxH - h, w, h, null);
    }

    private String title() {
        return rarity + "  " + "\u2605".repeat(rarity.stars);
    }

    private String label(String name) {
        int times = pulls.get(name);
        return name.toUpperCase() + (times > 1 ? " x" + times : "");
    }

    private void center(Graphics g, String s, int x, int y, int size, Color color) {
        Font font = util.GameFont.of(Font.BOLD, size);
        if (font.canDisplayUpTo(s) != -1) { // game font is missing a symbol
            font = new Font("Dialog", Font.BOLD, size);
        }
        g.setFont(font);
        g.setColor(color);
        g.drawString(s, x - g.getFontMetrics().stringWidth(s) / 2, y);
    }
}