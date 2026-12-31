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

// Rimuru (Mythic): Beelzebub
public class RimuruEffect {

    public static final int HIT = 60;
    public static final int TICKS = HIT + 16;

    private static final Image HERO =
            SpriteLoader.load("assets/heroes/Rimuru.png");

    private static final Image SHEET =
            SpriteLoader.load("assets/effects/rimuru.png");

    private static final Image GLOW = violetCopy(SHEET);

    // left, top, right, bottom, anchor X, anchor Y
    private static final int[][] FRAMES = {
        {109, 28, 277, 187, 192, 107},     // 0 - Orb
        {109, 222, 407, 404, 190, 313},    // 1 - Claws
        {109, 429, 551, 612, 190, 522},    // 2 - Jaws
        {109, 632, 695, 826, 190, 728},    // 3 - Giant jaws
        {298, 845, 516, 1027, 407, 937},   // 4 - Vortex
        {149, 1064, 520, 1232, 380, 1148}  // 5 - Fading
    };

    private static final Color PURPLE =
            new Color(150, 60, 230);

    private static final Color SKY =
            new Color(130, 220, 255);

    private static final Color DARK =
            new Color(12, 0, 22);

    // =========================================================
    // MAIN EFFECT
    // =========================================================

    public static void draw(
            Graphics g,
            Unit me,
            List<? extends Unit> enemies,
            int age) {

        if (HERO == null || SHEET == null || me == null) {
            return;
        }

        // Cinematic introduction
        if (age < 18) {
            drawScene(g, age);
            return;
        }

        // Prevent division by zero
        if (enemies == null || enemies.isEmpty()) {
            return;
        }

        // -----------------------------------------------------
        // Calculate enemy group center
        // -----------------------------------------------------

        int endX = 0;
        int endY = 0;

        for (Unit e : enemies) {
            endX += e.getX() + 30;
            endY += e.getY() + 60 - e.getSpriteHeight() / 2;
        }

        endX /= enemies.size();
        endY /= enemies.size();

        // -----------------------------------------------------
        // Calculate Rimuru's position
        // -----------------------------------------------------

        int h = me.getSpriteHeight();

        int w = HERO.getWidth(null) * h / HERO.getHeight(null);

        int left = me.getX() + 30 - w / 2;
        int top = me.getY() + 60 - h;

        int handX = left + w * 9 / 10;
        int handY = top + h / 2;

        double angle = Math.atan2( endY - handY, endX - handX );

        int reach = (int) Math.hypot( endX - handX, endY - handY );

        int t = age - HIT;

        // =====================================================
        // GLUTTONY VOID
        // =====================================================

        if (t < 12) {
            drawVoid( g, me.getX() + 30, me.getY() + 30, endX, endY, age );
        }

        // Redraw enemies inside the void
        if (t < 0) {

            for (Unit e : enemies) {

                Image img = SpriteLoader.load( e.getSpriteFolder() + e.getName() + ".png" );

                if (img == null) {
                    continue;
                }

                int eh = e.getSpriteHeight();
                int ew = img.getWidth(null) * eh / img.getHeight(null);

                g.drawImage( img, e.getX() + 30 - ew / 2, e.getY() + 60 - eh, ew, eh, null );
            }
        }

        // Keep Rimuru visible inside the darkness
        if (t < 0) {

            g.drawImage( HERO, left, top, w, h, null );

            drawMotes( g, me.getX() + 30, me.getY() + 60, age );
        }

        // =====================================================
        // PHASE 1: GLUTTONY ORB
        // TICKS 18-33
        // =====================================================

        if (age < 34) {

            double size =
                    0.2
                    + (age - 18) * 0.025
                    + (age % 4 < 2 ? 0.05 : 0);

            drawFrame( g, 0, handX + 15, handY, size, 0 );

            drawPull( g, handX + 15, handY, age, 90 );

            drawBolts( g, handX + 15, handY, 20 + (age - 18) * 3, age );

        // =====================================================
        // PHASE 2: CLAWS
        // TICKS 34-41
        // =====================================================

        } else if (age < 42) {

            drawFrame( g, 1, handX, handY, 0.4 + (age - 34) * 0.04, angle );

            drawBolts( g, handX, handY, 60, age );

            drawTrail( g, handX, handY, angle, 30 + (age - 34) * 18, age );

        // =====================================================
        // PHASE 3: GIANT JAWS LUNGE
        // TICKS 42-59
        // =====================================================

        } else if (t < 0) {

            // Smooth acceleration toward the final bite
            double progress = Math.min( 1.0, (age - 41) / 18.0 );

            // Smoothstep easing
            double eased =
                    progress * progress * (3.0 - 2.0 * progress);

            // Transition from smaller jaws to giant jaws
            int frame = age < 48 ? 2 : 3;

            int[] f = FRAMES[frame];

            double full = (reach + 80.0) / (f[2] - f[4]);

            double size = full * (0.28 + 0.72 * eased);

            // Animated jaws
            drawFrame( g, frame, handX, handY, size + (age % 4 < 2 ? 0.02 : 0), angle );

            // Dark energy trailing the jaws
            drawTrail( g, handX, handY, angle, (int) (reach * (0.25 + 0.75 * eased)), age );

            drawBolts( g, handX, handY, 55, age );

            // Jaws progressively close
            if (age >= 52) {
                drawTeeth( g, (age - 51) * 225 / 8 );
            }

            // Energy seam before the final impact
            if (age >= 56) {
                drawBiteCharge(g, age);
            }

        // =====================================================
        // PHASE 4: BITE IMPACT
        // TICKS 60-63
        // =====================================================

        } else if (t < 4) {

            // Four-stage cinematic impact
            drawImpactBackdrop(g, t);

            if (t > 0) {

                // Enemies become purple silhouettes
                for (Unit e : enemies) {

                    Image img = SpriteLoader.load( e.getSpriteFolder() + e.getName() + ".png" );

                    drawShape( g, img, e, PURPLE );
                }

                // Rimuru retains a cyan silhouette
                drawShape( g, HERO, me, SKY );

                // Expanding impact shockwave
                drawImpactShockwave( g, endX, endY, t );

                // Fully closed jaws
                drawTeeth( g, 225 );

                // Collision sparks
                drawClash( g, t );
            }

        // =====================================================
        // PHASE 5: DEVOURING VORTEX
        // TICKS 64-70
        // =====================================================

        } else {

            if (t < 11) {

                // Expand first, then collapse
                double vortexScale;

                if (t < 7) {

                    vortexScale =
                            0.75 + (t - 4) * 0.28;

                } else {

                    vortexScale =
                            1.59 - (t - 7) * 0.20;
                }

                drawFrame( g, 4, endX, endY, vortexScale, age * 0.6 );

                // Pull everything toward the center
                drawPull( g, endX, endY, age * 2, 200 );

                drawBolts( g, endX, endY, 130 - (t - 4) * 10, age );

                // Rubble spiralling into the vortex
                for (int i = 0; i < 16; i++) {

                    double a = i * 2.4 + t * 0.5;

                    int far = Math.max( 0, 230 - (t - 4) * 30 - i * 5 );

                    int size = 6 + i % 3 * 4;

                    g.setColor( i % 2 == 0 ? DARK : new Color(90, 75, 110) );

                    g.fillRect(
                            endX + (int) (Math.cos(a) * far),
                            endY + (int) (Math.sin(a) * far * 0.7),
                            size,
                            size
                    );
                }

            } else {

                // Vortex disappears smoothly
                Graphics2D g2 = (Graphics2D) g.create();

                float alpha = Math.max( 0f, 1f - (t - 11) / 4f );

                g2.setComposite( AlphaComposite.getInstance( AlphaComposite.SRC_OVER, alpha ) );

                drawFrame( g2, 5, endX, endY, 0.8 + (t - 11) * 0.08, t * 0.1 );

                g2.dispose();
            }

            // -------------------------------------------------
            // Expanding shockwaves
            // -------------------------------------------------

            for (int ring = 0; ring < 3; ring++) {

                int r = (t - 3) * 30 - ring * 40;

                if (r <= 0) {
                    continue;
                }

                int alpha = Math.max( 0, 230 - t * 14 );

                g.setColor( new Color(180, 110, 255, alpha) );

                for (int k = 0; k < 4; k++) {

                    g.drawOval( endX - r - k, endY - r / 2 - k, (r + k) * 2, (r + k) * 2 );
                }
            }

            // -------------------------------------------------
            // Energy particles flying outward
            // -------------------------------------------------

            for (int i = 0; i < 36; i++) {

                double a = i * Math.PI / 18;

                int far = 20 + (t - 3) * (12 + i % 3 * 6);

                int size = Math.max( 2, 10 - t / 2 );

                g.setColor( i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? SKY : PURPLE );

                g.fillRect( endX + (int) (Math.cos(a) * far), endY + (int) (Math.sin(a) * far * 0.7), size, size );
            }

            // Jaws gradually open after the bite
            drawTeeth( g, 225 - (t - 3) * 45 );

            if (t < 12) {
                drawClash(g, t);
            }
        }
    }

    // =========================================================
    // GLUTTONY VOID
    // =========================================================

    private static void drawVoid(
            Graphics g,
            int x,
            int y,
            int cx,
            int cy,
            int age) {

        int r = (age - 17) * 85;

        int t = age - HIT;

        float alpha = t < 4
                ? 1f
                : Math.max(0f, (12 - t) / 8f);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setComposite( AlphaComposite.getInstance( AlphaComposite.SRC_OVER, alpha ) );

        // Expanding purple boundary
        if (r < 800) {

            g2.setStroke( new java.awt.BasicStroke(12) );

            g2.setColor(PURPLE);

            g2.drawOval( x - r, y - r, r * 2, r * 2 );

            g2.clip( new java.awt.geom.Ellipse2D.Float( x - r, y - r, r * 2, r * 2 ) );
        }

        // Dark environment
        g2.setColor( new Color(10, 0, 28, 225) );

        g2.fillRect( -20, -20, 740, 490 );

        // Twinkling stars
        for (int i = 0; i < 90; i++) {

            int size = (i + age / 3) % 7 == 0 ? 4 : 2;

            g2.setColor( i % 3 == 0 ? SKY : i % 3 == 1 ? Color.WHITE : PURPLE );

            g2.fillRect( (i * 137) % 700, (i * 71) % 370, size, size );
        }

        // Huge rotating spiral
        for (int arm = 0; arm < 4; arm++) {

            for (int i = 0; i < 40; i++) {

                double a =
                        arm * Math.PI / 2
                        + i * 0.13
                        - age * 0.05;

                int far = 25 + i * 11;

                int size = 6 + i / 2;

                int spiralAlpha = Math.max( 0, 110 - i * 2 );

                g2.setColor( new Color( 130, 50, 220, spiralAlpha ) );

                g2.fillOval(
                        cx + (int) (Math.cos(a) * far) - size / 2,
                        cy + (int) (Math.sin(a) * far * 0.6) - size / 2,
                        size,
                        size
                );
            }
        }

        // Violet mist along the battlefield floor
        for (int i = 0; i < 22; i++) {

            int mx =
                    (i * 83 + age * (2 + i % 3)) % 840 - 70;

            g2.setColor( new Color(120, 40, 200, 40) );

            g2.fillOval( mx, 345 + (i * 29) % 80, 130, 36 );
        }

        // Objects being pulled into the enemy center
        for (int i = 0; i < 40; i++) {

            double a = i * 2.4;

            int far =
                    460 - (age * 9 + i * 53) % 440;

            int size = 3 + far / 70;

            g2.setColor( i % 2 == 0 ? new Color(120, 100, 150) : SKY );

            g2.fillRect( cx + (int) (Math.cos(a) * far), cy + (int) (Math.sin(a) * far * 0.6), size, size );
        }

        g2.dispose();
    }

    // =========================================================
    // CINEMATIC INTRODUCTION
    // =========================================================

    private static void drawScene(Graphics g, int t) {

        g.setColor(DARK);

        g.fillRect( -20, -20, 740, 490 );

        // Rotating vortex behind Rimuru
        drawFrame( g, 4, 195, 225, 1 + t * 0.06, t * 0.25 );

        // Character zoom
        int height = 250 + t * 3;

        int width =
                HERO.getWidth(null) * height / HERO.getHeight(null);

        g.drawImage( HERO, 195 - width / 2, 365 - height + t * 2, width, height, null );

        // Floating energy particles
        drawMotes( g, 350, 440, t * 2 );

        // BEELZEBUB title
        if (t >= 7) {

            int size = Math.max( 46, 84 - (t - 7) * 14 );

            int shake = t < 12
                    ? (t % 2 == 0 ? 6 : -6)
                    : 0;

            g.setFont( util.GameFont.of(Font.BOLD, size) );

            String name = "BEELZEBUB";

            int tx =
                    530 - g.getFontMetrics().stringWidth(name) / 2
                    + shake;

            g.setColor(PURPLE);

            g.drawString( name, tx + 5, 255 );

            g.setColor(Color.WHITE);

            g.drawString( name, tx, 250 );
        }

        // Cinematic black bars
        int bar = Math.min( 50, (t + 1) * 17 );

        g.setColor(Color.BLACK);

        g.fillRect( -20, -20, 740, bar + 20 );

        g.fillRect( -20, 450 - bar, 740, bar + 20 );

        // Final intro flash
        if (t == 7 || t >= 16) {

            g.setColor( new Color(210, 180, 255, 150) );

            g.fillRect( -20, -20, 740, 490 );
        }
    }

    // =========================================================
    // IMPROVED BITE CHARGE
    // =========================================================

    private static void drawBiteCharge(Graphics g, int age) {

        float progress = Math.min( 1f, (age - 55) / 4f );

        int halfWidth = (int) ( 40 + 310 * progress );

        int alpha = Math.min( 255, 90 + (int) (145 * progress) );

        Graphics2D g2 = (Graphics2D) g.create();

        // Outer violet energy
        g2.setStroke( new java.awt.BasicStroke(7f) );

        g2.setColor( new Color(145, 60, 230, alpha) );

        g2.drawLine( 350 - halfWidth, 225, 350 + halfWidth, 225 );

        // Bright inner seam
        g2.setStroke( new java.awt.BasicStroke(2f) );

        g2.setColor( new Color( 245, 230, 255, Math.min(255, alpha + 25) ) );

        g2.drawLine( 350 - halfWidth, 225, 350 + halfWidth, 225 );

        g2.dispose();
    }

    // =========================================================
    // IMPACT BACKDROP
    // =========================================================

    private static void drawImpactBackdrop(
            Graphics g,
            int frame) {

        Color color;

        if (frame == 0) {

            // Tick 60: Blinding impact flash
            color = new Color(245, 240, 255);

        } else if (frame == 1) {

            // Tick 61: Sudden darkness
            color = new Color(7, 0, 16);

        } else if (frame == 2) {

            // Tick 62: Violet energy returns
            color = new Color(18, 0, 32);

        } else {

            // Tick 63: Gluttony's energy
            color = new Color(32, 4, 55);
        }

        g.setColor(color);

        g.fillRect( -20, -20, 740, 490 );
    }

    // =========================================================
    // IMPACT SHOCKWAVE
    // =========================================================

    private static void drawImpactShockwave(
            Graphics g,
            int cx,
            int cy,
            int frame) {

        int progress = frame - 1;

        Graphics2D g2 = (Graphics2D) g.create();

        // Three expanding shockwave rings
        for (int i = 0; i < 3; i++) {

            int radius =
                    35 + progress * 55 + i * 27;

            int alpha = Math.max( 35, 220 - progress * 65 - i * 45 );

            g2.setColor( new Color(185, 100, 255, alpha) );

            g2.setStroke( new java.awt.BasicStroke( i == 0 ? 5f : 2f ) );

            g2.drawOval( cx - radius, cy - radius / 2, radius * 2, radius );
        }

        // Radial energy rays
        for (int i = 0; i < 28; i++) {

            double angle =
                    i * Math.PI * 2 / 28.0;

            int inner = 12 + progress * 8;

            int outer =
                    105 + progress * 48 + (i % 4) * 13;

            int x1 = cx + (int) ( Math.cos(angle) * inner );

            int y1 = cy + (int) ( Math.sin(angle) * inner );

            int x2 = cx + (int) ( Math.cos(angle) * outer );

            int y2 = cy + (int) ( Math.sin(angle) * outer );

            g2.setColor( i % 4 == 0 ? Color.WHITE : i % 4 == 1 ? SKY : PURPLE );

            g2.setStroke( new java.awt.BasicStroke( i % 5 == 0 ? 3f : 1.5f ) );

            g2.drawLine( x1, y1, x2, y2 );

            // Small energy fragments
            g2.fillRect( x2 - 2, y2 - 2, 4, 4 );
        }

        g2.dispose();
    }

    // =========================================================
    // GIANT JAWS
    // =========================================================

    private static void drawTeeth(Graphics g, int depth) {

        if (depth <= 0) {
            return;
        }

        drawJaw(g, depth, 1);
        drawJaw(g, depth, -1);
    }

    private static void drawJaw(
            Graphics g,
            int depth,
            int way) {

        int edge = way == 1 ? 0 : 450;

        // Back row: small dim fangs
        for (int x = 15; x < 700; x += 55) {

            int base =
                    edge + way * (depth - 75 + curve(x));

            drawFang( g, x, base, way * 55, 20, new Color(90, 40, 140), new Color(50, 15, 85) );
        }

        // Curved gums
        int[] px = new int[19];
        int[] py = new int[19];

        for (int i = 0; i <= 16; i++) {

            px[i] = -30 + i * 48;

            py[i] =
                    edge + way * (depth - 75 + curve(px[i]));
        }

        px[17] = 740;
        py[17] = edge - way * 40;

        px[18] = -30;
        py[18] = edge - way * 40;

        g.setColor(DARK);

        g.fillPolygon( px, py, 19 );

        // Front row: giant fangs
        for (int i = 0; i < 9; i++) {

            int x = i * 85 + (way == 1 ? 0 : 42);

            int base =
                    edge + way * (depth - 82 + curve(x));

            int length =
                    i == 2 || i == (way == 1 ? 6 : 5)
                            ? 140
                            : i % 2 == 0
                                    ? 95
                                    : 70;

            drawFang( g, x, base, way * length, 27, Color.WHITE, new Color(170, 130, 230) );
        }

        // Glowing gum outline
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setStroke( new java.awt.BasicStroke(9) );

        g2.setColor(PURPLE);

        g2.drawPolyline( px, py, 17 );

        g2.setStroke( new java.awt.BasicStroke(3) );

        g2.setColor( new Color(220, 170, 255) );

        g2.drawPolyline( px, py, 17 );

        g2.dispose();
    }

    // Curved mouth geometry
    private static int curve(int x) {

        return (x - 350) * (x - 350) / 2600;
    }

    // Individual pointed fang
    private static void drawFang(
            Graphics g,
            int x,
            int base,
            int length,
            int half,
            Color light,
            Color shade) {

        int bend = x < 350 ? 10 : -10;

        int[] px = {
            x - half,
            x - half / 2 + bend / 2,
            x + bend,
            x + half / 2 + bend / 2,
            x + half
        };

        int[] py = {
            base,
            base + length * 3 / 5,
            base + length,
            base + length / 2,
            base
        };

        g.setColor(light);

        g.fillPolygon( px, py, 5 );

        g.setColor(shade);

        g.fillPolygon(
                new int[]{
                    x,
                    x + bend,
                    x + half / 2 + bend / 2,
                    x + half
                },
                new int[]{
                    base,
                    base + length,
                    base + length / 2,
                    base
                },
                4
        );

        g.setColor(DARK);

        g.drawPolygon( px, py, 5 );
    }

    // =========================================================
    // IMPACT SPARKS
    // =========================================================

    private static void drawClash(
            Graphics g,
            int t) {

        for (int i = 0; i < 70; i++) {

            int x =
                    (i * 67) % 700
                    + (i % 2 == 0 ? t : -t)
                    * (4 + i % 5 * 3);

            int y =
                    225
                    + (i % 2 == 0 ? 1 : -1)
                    * t * (3 + i % 4 * 4)
                    + (i * 13) % 30
                    - 15;

            int size = Math.max( 2, 11 - t - i % 3 * 2 );

            g.setColor( i % 3 == 0 ? Color.WHITE : i % 3 == 1 ? SKY : new Color(200, 120, 255) );

            g.fillRect( x, y, size, size );
        }
    }

    // =========================================================
    // ENERGY BOLTS
    // =========================================================

    private static void drawBolts(
            Graphics g,
            int x,
            int y,
            int reach,
            int age) {

        for (int i = 0; i < 5; i++) {

            double a =
                    i * Math.PI * 2 / 5
                    + age / 2 * 1.9;

            int midX =
                    x + (int) ( Math.cos(a + 0.4) * reach / 2 );

            int midY =
                    y + (int) ( Math.sin(a + 0.4) * reach / 2 );

            int tipX =
                    x + (int) ( Math.cos(a) * reach );

            int tipY =
                    y + (int) ( Math.sin(a) * reach );

            g.setColor( i % 2 == 0 ? SKY : Color.WHITE );

            g.drawLine( x, y, midX, midY );

            g.drawLine( midX, midY, tipX, tipY );

            g.drawLine( x, y + 1, midX, midY + 1 );

            g.drawLine( midX, midY + 1, tipX, tipY + 1 );
        }
    }

    // =========================================================
    // SHADOW TRAIL
    // =========================================================

    private static void drawTrail(
            Graphics g,
            int x,
            int y,
            double angle,
            int length,
            int age) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.translate(x, y);

        g2.rotate(angle);

        for (int i = 0; i < 46; i++) {

            int along =
                    (age * 23 + i * 47)
                    % Math.max(1, length);

            int side =
                    ((i * 31) % 120 - 60)
                    * (40 + along / 4) / 100;

            int size = 3 + i % 3 * 2;

            g2.setColor( i % 4 == 0 ? Color.WHITE : i % 4 == 1 ? SKY : i % 4 == 2 ? PURPLE : DARK );

            g2.fillRect( along, side, size * 3, size );
        }

        g2.dispose();
    }

    // =========================================================
    // PARTICLE PULL
    // =========================================================

    private static void drawPull(
            Graphics g,
            int x,
            int y,
            int age,
            int range) {

        for (int i = 0; i < 24; i++) {

            double a =
                    i * Math.PI / 12
                    + age * 0.08;

            int far =
                    range - (age * 6 + i * 29) % range;

            g.setColor( i % 3 == 0 ? SKY : PURPLE );

            g.fillRect( x + (int) (Math.cos(a) * far), y + (int) (Math.sin(a) * far), 5, 5 );
        }
    }

    // =========================================================
    // FLOATING MOTES
    // =========================================================

    private static void drawMotes(
            Graphics g,
            int x,
            int floor,
            int age) {

        for (int i = 0; i < 26; i++) {

            int rise =
                    (age * 5 + i * 37) % 130;

            g.setColor( i % 4 == 0 ? Color.WHITE : i % 2 == 0 ? SKY : PURPLE );

            g.fillRect( x - 50 + (i * 29) % 100, floor - rise, 4, 11 - rise / 15 );
        }
    }

    // =========================================================
    // SPRITE FRAME RENDERING
    // =========================================================

    private static void drawFrame(
            Graphics g,
            int frame,
            int x,
            int y,
            double scale,
            double angle) {

        // Multi-directional violet rim
        if (GLOW != null) {

            drawPicture( g, GLOW, frame, x - 3, y, scale, angle );

            drawPicture( g, GLOW, frame, x + 3, y, scale, angle );

            drawPicture( g, GLOW, frame, x, y - 3, scale, angle );

            drawPicture( g, GLOW, frame, x, y + 3, scale, angle );
        }

        // Original artwork
        drawPicture( g, SHEET, frame, x, y, scale, angle );
    }

    // Create a violet-tinted copy of the complete sprite sheet
    private static Image violetCopy(Image img) {

        if (img == null) {
            return null;
        }

        BufferedImage copy = new BufferedImage(
                img.getWidth(null),
                img.getHeight(null),
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = copy.createGraphics();

        g.drawImage( img, 0, 0, null );

        g.setComposite( AlphaComposite.SrcIn );

        g.setColor( new Color(185, 100, 255) );

        g.fillRect( 0, 0, copy.getWidth(), copy.getHeight() );

        g.dispose();

        return copy;
    }

    // Draw an individual sprite-sheet frame
    private static void drawPicture(
            Graphics g,
            Image img,
            int frame,
            int x,
            int y,
            double scale,
            double angle) {

        int[] f = FRAMES[frame];

        Graphics2D g2 = (Graphics2D) g.create();

        g2.translate(x, y);

        g2.rotate(angle);

        g2.drawImage(
                img,
                (int) ((f[0] - f[4]) * scale),
                (int) ((f[1] - f[5]) * scale),
                (int) ((f[2] - f[4]) * scale),
                (int) ((f[3] - f[5]) * scale),
                f[0],
                f[1],
                f[2],
                f[3],
                null
        );

        g2.dispose();
    }

    // =========================================================
    // COLORED UNIT SILHOUETTES
    // =========================================================

    private static void drawShape(
            Graphics g,
            Image img,
            Unit u,
            Color color) {
        if (img == null || u == null) {
            return;
        }
        int h = u.getSpriteHeight();
        int w =
                img.getWidth(null) * h / img.getHeight(null);
        BufferedImage shape = new BufferedImage( w, h, BufferedImage.TYPE_INT_ARGB );
        Graphics2D b = shape.createGraphics();
        b.drawImage( img, 0, 0, w, h, null );
        b.setComposite( AlphaComposite.SrcIn );
        b.setColor(color);
        b.fillRect( 0, 0, w, h );
        b.dispose();
        g.drawImage( shape, u.getX() + 30 - w / 2, u.getY() + 60 - h, null );
    }

    // =========================================================
    // SCREEN SHAKE
    // =========================================================

    public static int shake(int age) {
        int power =
                age >= 42 && age < HIT
                        ? 3
                        : age >= HIT && age < HIT + 14
                                ? HIT + 16 - age
                                : 0;

        return age % 2 == 0
                ? power
                : -power;
    }
}
