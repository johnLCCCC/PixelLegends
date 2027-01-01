package ui;

import data.PlayerData;
import data.Rarity;
import entity.Hero;
import entity.Unit;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;
import system.BattleManager;
import ui.Border.SecretBorder;
import ui.RaidEffects.AwakenEffect;
import ui.RaidEffects.BeamEffect;
import ui.RaidEffects.AntiSpiralAwakenEffect;
import ui.RaidEffects.AntiSpiralAttackEffect;
import util.SpriteLoader;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import entity.Enemy;
import java.awt.LinearGradientPaint;
import java.awt.geom.RoundRectangle2D;
import java.awt.RenderingHints;
import data.Rarity;
import java.awt.color.ColorSpace;
import java.awt.image.ColorConvertOp;
import java.awt.geom.Ellipse2D;
import java.awt.image.LookupOp;
import java.awt.image.ByteLookupTable;
import ui.RaidEffects.AntiSpiralDeathEffect;
import ui.RaidEffects.WarlordDeathEffect;
import ui.RaidEffects.StormSky;

public class BattlePanel extends JPanel {
    private final PlayerData player;
    private final BattleManager battle;
    private final Map<String, Image> sprites = new HashMap<>();
    private final Image background = SpriteLoader.load("assets/backgrounds/battle.png");
    private StoragePanel popup;
    private boolean paused = false;
    private double speed = 1;
    private int ticks = 0;
    private SummonPanel summonPopup;
    private int lastWave = 0;
    private int waveBannerTimer = 0;
    private PlayPanel playPopup;
    private RaidPanel raidPopup;
    private JButton playButton, storageButton, leaveButton;
    private RaidResultPanel resultPopup;
    private final Map<String, Image> tints = new HashMap<>();

    public BattlePanel(PlayerData player) {
        this.player = player;
        battle = new BattleManager(player);
        setPreferredSize(new Dimension(700, 450));
        setBackground(new Color(30, 30, 45));
        setLayout(null);
        
        resultPopup = new RaidResultPanel(
                () -> {
                    resultPopup.setVisible(false);
                    battle.startRaid(battle.getRaidBoss(), battle.getRaid());
                },
                () -> {
                    resultPopup.setVisible(false);
                    battle.leaveRaid();
                    setRaidControls(false);
                });
        resultPopup.setBounds(200, 60, 300, 280);
        add(resultPopup);

        // added first so it appears on top of the buttons
        popup = new StoragePanel(player, () -> popup.setVisible(false));
        popup.setBounds(30, 10, 640, 420);
        popup.setVisible(false);
        add(popup);

        summonPopup = new SummonPanel(player);
        summonPopup.setBounds(30, 10, 640, 420);
        summonPopup.setVisible(false);
        add(summonPopup);

        raidPopup = new RaidPanel(player, (boss, mode) -> {
            raidPopup.setVisible(false);
            popup.setVisible(false);
            summonPopup.setVisible(false);
            battle.startRaid(boss, mode);
            setRaidControls(true);
        });
        raidPopup.setBounds(30, 10, 640, 430);
        raidPopup.setVisible(false);
        add(raidPopup);

        playPopup = new PlayPanel(() -> {
            raidPopup.refresh();
            raidPopup.setVisible(true);
        });
        playPopup.setBounds(220, 90, 260, 250);
        playPopup.setVisible(false);
        add(playPopup);

        // stops clicks from passing through a panel to the buttons under it
        for (JPanel p : new JPanel[]{popup, summonPopup, raidPopup, playPopup, resultPopup}) {
            p.addMouseListener(new java.awt.event.MouseAdapter() {});
        }

        addMenuButtons();
        addSpeedButtons();

        new Timer(33, e -> {
        // the battle waits while the wave banner is showing
        if (!paused && waveBannerTimer == 0) {
            ticks += speed;
            // stop right away if a new wave just spawned
            while (ticks >= 1 && battle.getWave() == lastWave) {
                battle.update();
                ticks--;
            }
        }
            if(summonPopup.isVisible()) summonPopup.update();

            if (battle.getWave() != lastWave) {
                lastWave = battle.getWave();
                waveBannerTimer = 40; // about 1.3 seconds
            } else if (waveBannerTimer > 0 && !paused) {
                waveBannerTimer--;
            }

            if (!battle.getRaidResult().isEmpty() && !resultPopup.isVisible()) {
                resultPopup.open(battle);
            }
            repaint();
        }).start();
    }

    // closes every menu, then opens the chosen one (or leaves it closed if it was open)
    private void togglePanel(JPanel target) {
        boolean wasOpen = target.isVisible();
        for (JPanel p : new JPanel[]{popup, summonPopup, raidPopup, playPopup}) {
            p.setVisible(false);
        }
        target.setVisible(!wasOpen);
    }

    private void addMenuButtons() {
        JButton play = menuButton("PLAY", new Color(200, 65, 60), 10, 90, 70, 65);
        play.addActionListener(e -> togglePanel(playPopup));

        JButton storage = menuButton("STORAGE", new Color(125, 80, 200), 10, 165, 70, 65);
        storage.addActionListener(e -> {
            popup.refresh();
            togglePanel(popup);
        });

        // these two do nothing yet
        menuButton("SHOP", new Color(195, 60, 135), 10, 370, 70, 65);
        JButton summon = menuButton("SUMMON", new Color(215, 165, 40), 612, 375, 80, 65);
        summon.addActionListener(e -> {
            summonPopup.update();
            togglePanel(summonPopup);
        });

        playButton = play;
        storageButton = storage;

        leaveButton = menuButton("LEAVE", new Color(190, 50, 60), 600, 75, 90, 30);
        leaveButton.setVisible(false);
        leaveButton.addActionListener(e -> {
            battle.leaveRaid();
            resultPopup.setVisible(false);
            setRaidControls(false);
        });
    }

    private void addSpeedButtons() {
        JButton pause = menuButton("PAUSE", new Color(125, 80, 200), 260, 75, 85, 28);
        pause.addActionListener(e -> {
            paused = !paused;
            pause.setText(paused ? "RESUME" : "PAUSE");
        });

        JButton fast = menuButton("1x", new Color(55, 130, 210), 355, 75, 85, 28);
        fast.addActionListener(e -> {
            speed = (speed == 1) ? 2 : 1;
            fast.setText(speed == 1 ? "1x" : "2x");
        });
    }

    private JButton menuButton(String text, Color color, int x, int y, int w, int h) {
        JButton b = new JButton(text);
        b.setBounds(x, y, w, h);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setFont(util.GameFont.of(Font.BOLD, 11));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setFocusPainted(false);

        Color gold = new Color(215, 175, 55);
        b.setBorder(buttonBorder(gold, color, false));

        // runs whenever the mouse hovers, presses or leaves
        b.getModel().addChangeListener(e -> {
            javax.swing.ButtonModel m = b.getModel();
            boolean down = m.isPressed() && m.isArmed();
            boolean hover = m.isRollover() && m.isEnabled();
            b.setBackground(down ? color.darker() : hover ? color.brighter() : color);
            b.setBorder(buttonBorder(hover ? new Color(255, 240, 168) : gold, color, down));
        });

        add(b);
        return b;
    }

    // dark outline, gold ring, then a raised (or pushed in) edge
    private javax.swing.border.Border buttonBorder(Color ring, Color color, boolean down) {
        int type = down ? javax.swing.border.BevelBorder.LOWERED
                : javax.swing.border.BevelBorder.RAISED;
        return javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new Color(13, 10, 24), 2),
                javax.swing.BorderFactory.createCompoundBorder(
                        javax.swing.BorderFactory.createLineBorder(ring, 2),
                        javax.swing.BorderFactory.createBevelBorder(
                                type, color.brighter(), color.darker())));
    }
        
    // our panels overlap the buttons, so Swing must redraw them in the right order
    @Override
    public boolean isOptimizedDrawingEnabled() {
        return false;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Unit special = null;
        for (Unit u : battle.getHeroes()) {
            // above 30 = intro (Saitama's flash step), no cut-in yet
            if (u.isAlive() && u.getSkillTimer() > 0 && u.getSkillTimer() <= 30) special = u;
        }

        if (special == null) {
            drawScene(g);
            drawWaveBanner(g);
            drawDefeatBanner(g);
            return;
        }

        // pixel blur: draw the screen small, then stretch it back
        BufferedImage small = new BufferedImage(getWidth() / 4, getHeight() / 4,
                BufferedImage.TYPE_INT_RGB);
        Graphics2D sg = small.createGraphics();
        sg.scale(0.25, 0.25);
        drawScene(sg);
        sg.dispose();

        g.drawImage(small, 0, 0, getWidth(), getHeight(), null);
        g.setColor(new Color(0, 0, 0, 120)); // darken
        g.fillRect(0, 0, getWidth(), getHeight());
        drawSpecialBanner(g, special);
    }

    private void drawRGBBorder(Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        float phase = (System.currentTimeMillis() % 4000) / 4000f;

        Color[] colors = new Color[7];

        for (int i = 0; i < colors.length; i++) {
            float hue = (phase + i / 7f) % 1f;
            colors[i] = Color.getHSBColor(hue, 1f, 1f);
        }

        float[] fractions = {
            0f, 0.16f, 0.33f, 0.50f, 0.66f, 0.83f, 1f
        };

        g2.setStroke(new BasicStroke(
                2f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        g2.setPaint(new LinearGradientPaint(
                x, y, x + width, y + height,
                fractions, colors
        ));

        g2.draw(new RoundRectangle2D.Float(
                x + 2, y + 2,
                width - 5, height - 5,
                14, 14
        ));

        g2.dispose();
    }

    private void drawScene(Graphics g) {
        // time stop: draw into a picture first so it can be turned gray
        float gray = SpecialEffects.grayAmount(battle.getEffectCaster(), battle.getEffectAge());
        BufferedImage picture = null;
        Graphics2D field;

        if (gray > 0) {
            picture = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_RGB);
            field = picture.createGraphics();
            field.setFont(g.getFont());
        } else {
            field = (Graphics2D) g.create();
        }
        field.translate(battle.getShake()
            + SpecialEffects.shake(battle.getEffectCaster(), battle.getEffectAge()), 0);

        if (background != null) {
            field.drawImage(background, -8, 0, getWidth() + 16, getHeight(), null);
        }

        // the sky turns once the dragon appears in the cutscene
        if (battle.getRaid() != null && battle.getRaidBoss() == data.RaidBoss.WARLORD
                && ((entity.Awakening) battle.getEnemies().get(0)).isAwakened()
                && battle.getAwakenTimer() < 46) {
            StormSky.draw(field);
        }        

        List<Unit> units = new ArrayList<>(battle.getHeroes());
        units.addAll(battle.getEnemies());
        units.sort(Comparator.comparingInt(Unit::getDrawY));
        for (Unit u : units) {
            if (battle.isBossGone(u)
                    || battle.getDeathAge() >= 0 && u instanceof entity.Awakening) continue;
            if (battle.getAwakenTimer() > 0 && u instanceof entity.Awakening) continue;
            boolean warlord = u instanceof entity.Warlord && u.isAlive();
            boolean spiral = u instanceof entity.AntiSpiral && u.isAlive();
            if (warlord) AwakenEffect.drawAura(field, u, false); // behind him
            if (spiral) AntiSpiralAwakenEffect.drawAura(field, u, false);
            drawUnit(field, u);
            if (warlord) AwakenEffect.drawAura(field, u, true);  // in front
            if (spiral) AntiSpiralAwakenEffect.drawAura(field, u, true);
        }

        for (Unit u : units) drawShot(field, u); 

        for (Enemy e : battle.getEnemies()) {
            if (e.getGemTimer() == 0) continue;
            field.setFont(util.GameFont.of( Font.BOLD, 18));
            field.setColor(Color.YELLOW);
            field.drawString("+" + e.getGems(), e.getX(), e.getY() - 40 + e.getGemTimer());
        }
        boolean anosStop = picture != null && battle.getEffectCaster().getName().equals("Anos");
        if (!anosStop) { // Anos is drawn later, so he keeps his colors
            SpecialEffects.draw(field, battle.getEffectCaster(), battle.getEffectTargets(), battle.getEffectAge());
        }

        battle.getSpecialDamage().draw(field);

        boolean spiral = battle.getRaidBoss() == data.RaidBoss.ANTI_SPIRAL;

        if (battle.getAwakenTimer() > 0) {
            int age = AwakenEffect.TICKS - battle.getAwakenTimer();
            if (spiral) AntiSpiralAwakenEffect.draw(field, battle.getEnemies().get(0), age);
            else AwakenEffect.draw(field, battle.getEnemies().get(0), age);
        }

        if (battle.getBeamAge() >= 0) {
            Enemy boss = battle.getEnemies().get(0);
            if (spiral) {
                AntiSpiralAttackEffect.draw(field, boss, ((entity.Awakening) boss).isAwakened(),
                        battle.getBeamTargets(), battle.getBeamAge());
                int age = battle.getBeamAge();
                if (((entity.Awakening) boss).isAwakened() && age >= 48) { // Phase 2 hit
                    for (Unit u : battle.getBeamTargets()) {
                        Image img = sprite(u);
                        int h = u.getSpriteHeight();
                        int w = img != null ? img.getWidth(null) * h / img.getHeight(null) : 60;
                        int left = u.getDrawX() + 30 - w / 2;
                        int top = u.getDrawY() + 60 - h;

                        if (img != null) { // dark outline so they stand out
                            Image dark = tint(u, img, Color.BLACK);
                            field.drawImage(dark, left - 4, top, w, h, null);
                            field.drawImage(dark, left + 4, top, w, h, null);
                            field.drawImage(dark, left, top - 4, w, h, null);
                            field.drawImage(dark, left, top + 4, w, h, null);
                        }
                        drawUnit(field, u); // hero, HP bar and damage number
                        if (img != null && age / 3 % 2 == 0) { // red flash
                            field.drawImage(tint(u, img, Color.RED), left, top, w, h, null);
                        }
                    }
                }
                            } else {
                BeamEffect.draw(field, boss, battle.getBeamTargets(), battle.getBeamAge());
            }
        }

        if (battle.getDeathAge() >= 0) {
            Enemy boss = battle.getEnemies().get(0);
            if (boss instanceof entity.Warlord) {
                WarlordDeathEffect.draw(field, boss, battle.getDeathAge());
            } else {
                AntiSpiralDeathEffect.draw(field, boss, battle.getDeathAge());
            }
        }

        field.dispose();

        if (picture != null) { // time stop: gray wave from Julius, only he keeps his color
            Unit julius = battle.getEffectCaster();
            int cx = julius.getX() + 30, cy = julius.getY() + 30;
            int r = (int) (gray * 600); // grows, then shrinks back

            BufferedImage grayPicture = new BufferedImage(getWidth(), getHeight(),
                    BufferedImage.TYPE_BYTE_GRAY);
            Graphics2D gp = grayPicture.createGraphics();
            gp.drawImage(picture, 0, 0, null);
            gp.dispose();

            if (battle.getEffectAge() < 30) { // negative colors as the wave launches
                byte[] flip = new byte[256];
                for (int i = 0; i < 256; i++) flip[i] = (byte) (255 - i);
                grayPicture = new LookupOp(new ByteLookupTable(0, flip), null)
                    .filter(grayPicture, null);
            }

            g.drawImage(picture, 0, 0, null);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setClip(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));
            g2.drawImage(grayPicture, 0, 0, null);
            g2.dispose();

            if (anosStop) { // here "julius" is really Anos
                drawUnit(g, julius);
                Graphics2D top = (Graphics2D) g.create();
                top.translate(battle.getShake() + SpecialEffects.shake(julius, battle.getEffectAge()), 0);
                SpecialEffects.draw(top, julius, battle.getEffectTargets(), battle.getEffectAge());
                top.dispose();
            } else {
                SpecialEffects.drawWave(g, cx, cy, r, gray, battle.getEffectAge() >= 52);
                SpecialEffects.drawTicking(g, cx, cy, battle.getEffectAge());
                drawUnit(g, julius);
            }
        }

        drawHeader(g);
        drawTeamCards(g);
    }

    // short cut-in that replaces the banner, t counts 30 down to 0
        private void drawCutIn(Graphics g, Unit u, Color color, boolean detailed) {
        int age = 30 - u.getSkillTimer();
        int w = getWidth();
        g.setColor(new Color(10, 5, 20));
        g.fillRect(0, 95, w, 260);

        for (int i = 0; detailed && i < 22; i++) { // speed lines
            int ly = 100 + (i * 47) % 248;
            int lx = w - (age * 55 + i * 131) % 900;
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 60 + i % 4 * 45));
            g.fillRect(lx, ly, 80 + i % 5 * 30, 2 + i % 3);
        }

        Image img = sprite(u);
        if (img != null) { // close-up slides in, then slowly grows
            int iw = img.getWidth(null);
            int side = Math.min(iw, img.getHeight(null) * 6 / 10);
            int sx = (iw - side) / 2 + side / 6; // faces are right of center
            if (u.getName().equals("Goku")) sx = iw - side; // keeps his hands in
            int size = 260 + age;
            int x = 30 - Math.max(0, 5 - age) * 70;
            g.drawImage(img, x, 355 - size, x + size, 355, sx, 0, sx + side, side, null);
        }

        g.setColor(color); // colored edges
        g.fillRect(0, 89, w, 6);
        g.fillRect(0, 355, w, 6);

        if (age >= 7) { // the move name slams in
            int size = 40;
            String move = u.getSkillName().toUpperCase();
            g.setFont(util.GameFont.of( Font.BOLD, size));
            int x = 495 - g.getFontMetrics().stringWidth(move) / 2
                    + Math.max(0, 10 - age) * 90; // flies in from the right
            g.setColor(color);
            g.drawString(move, x + 4, 254);
            g.setColor(Color.WHITE);
            g.drawString(move, x, 250);
            g.setFont(util.GameFont.of( Font.BOLD, 22));
            g.drawString(u.getName().toUpperCase(), 420, 190);
        }

        if (detailed && (age == 10 || u.getSkillTimer() <= 2)) { // flash on the slam and the way out
            g.setColor(new Color(255, 255, 255, 140));
            g.fillRect(0, 0, w, getHeight());
        }
    }

    private void drawSpecialBanner(Graphics g, Unit u) {
        Rarity rarity = ((Hero) u).getRarity(); // only heroes get here

        // Mythic, Secret and Divine: full cut-in
        if (rarity == Rarity.MYTHIC || rarity == Rarity.SECRET || rarity == Rarity.DIVINE) {
            Color color;
            switch (u.getName()) {
                case "Saitama": color = new Color(255, 220, 40); break;
                case "Julius":  color = new Color(70, 200, 255); break;
                case "Broly":   color = new Color(50, 255, 85); break;
                case "Orihime": color = new Color(255, 195, 50); break;
                case "Jinwoo":  color = new Color(145, 45, 255); break;
                case "Goku":    color = new Color(40, 210, 255); break;
                case "Naruto":  color = new Color(60, 170, 255); break;
                case "Sukuna":  color = new Color(230, 20, 40); break;
                case "Gojo":    color = new Color(200, 60, 255); break;
                case "Frieren": color = new Color(90, 190, 255); break;
                case "Escanor": color = new Color(255, 150, 20); break;
                case "Rimuru": color = new Color(150, 80, 255); break;
                default:        color = u.getEffectColor(); // element color
            }
            drawCutIn(g, u, color, true);
            return;
        }

        // Legendary: same length, less detail
        if (rarity == Rarity.LEGENDARY) {
            drawCutIn(g, u, u.getEffectColor(), false);
            return;
        }

        // Epic and Rare: plain banner
        int t = u.getSkillTimer(); // counts 30 down to 0
        int w = getWidth();
        int x = 0;
        if (t > 24) x = -(t - 24) * w / 6;      // slide in from the left
        else if (t <= 6) x = (7 - t) * w / 6;   // slide out to the right

        int y = 150;
        Color color = u.getEffectColor(); // element color

        g.setColor(new Color(25, 18, 50));
        g.fillRect(x, y, w, 130);

        // clean frame: thick element bar with a thin white line inside
        g.setColor(color);
        g.fillRect(x, y, w, 6);
        g.fillRect(x, y + 124, w, 6);
        g.setColor(new Color(255, 255, 255, 180));
        g.fillRect(x, y + 9, w, 2);
        g.fillRect(x, y + 119, w, 2);

        // portrait border uses the element color too
        g.setColor(color);

        // big portrait
        g.fillRect(x + 58, y + 13, 108, 104);
        Image img = sprite(u);
        if (img != null) {
            int iw = img.getWidth(null);
            int side = Math.min(iw, img.getHeight(null) * 6 / 10);
            int sx = (iw - side) / 2;
            g.setColor(new Color(45, 35, 80));
            g.fillRect(x + 62, y + 15, 100, 100);
            g.drawImage(img, x + 62, y + 15, x + 162, y + 115, sx, 0, sx + side, side, null);
        }

        g.setFont(util.GameFont.of( Font.BOLD, 20));
        g.setColor(Color.WHITE);
        g.drawString(u.getName(), x + 200, y + 50);
        g.setFont(util.GameFont.of( Font.BOLD, 36));
        g.setColor(color);
        g.drawString(u.getSkillName().toUpperCase(), x + 200, y + 95);
    }

    private void drawHeader(Graphics g) {
        g.setColor(new Color(60, 50, 110));
        g.fillRect(230, 8, 240, 62);
        g.setColor(new Color(215, 175, 55));
        g.drawRect(230, 8, 240, 62);

        int left = 10 - battle.getWave() % 10;
        String bossText = (left == 10) ? "BOSS!" : "BOSS IN " + left;

        if (battle.getRaid() != null) {
            drawCentered(g, battle.getRaidBoss().label.toUpperCase(), 38, 24, new Color(255, 90, 90));
            drawCentered(g, battle.getRaid().label + "  |  PWR " + player.getTeamPower(),
                    60, 12, Color.LIGHT_GRAY);
            drawCentered(g, battle.getRaidResult(), 135, 30, Color.YELLOW);
        } else {
            drawCentered(g, "WAVE " + battle.getWave(), 40, 28, new Color(255, 210, 80));
            drawCentered(g, "BEST " + player.getBestWave() + "  |  " + bossText
                    + "  |  PWR " + player.getTeamPower(), 60, 12, Color.LIGHT_GRAY);
        }

        drawGemCounter(g);

    }

    // each letter is one 2x2 pixel: O outline, L light, M middle, D dark
    private static final String[] GEM = {
        "..OOOOOOO..",
        ".OLLOMMODO.",
        "OLLOMMMMODO",
        "OOOOOOOOOOO",
        ".OLOMMMODO.",
        "..OLOMODO..",
        "...OLODO...",
        "....OOO....",
        ".....O....."
    };

    // gold-framed box with a pixel diamond and the gem count
    private void drawGemCounter(Graphics g) {
        int x = 540, y = 18, w = 148, h = 36;

        g.setColor(new Color(215, 175, 55)); // gold frame
        g.fillRect(x, y, w, h);
        g.setColor(new Color(60, 50, 110));
        g.fillRect(x + 3, y + 3, w - 6, h - 6);

        for (int row = 0; row < GEM.length; row++) {
            for (int col = 0; col < GEM[row].length(); col++) {
                char c = GEM[row].charAt(col);
                if (c == '.') continue; // empty pixel
                g.setColor(c == 'O' ? new Color(14, 32, 64)
                        : c == 'L' ? new Color(150, 215, 255)
                        : c == 'M' ? new Color(70, 160, 230)
                        : new Color(40, 100, 180));
                g.fillRect(x + 11 + col * 2, y + 9 + row * 2, 2, 2);
            }
        }

        String text = String.format("%,d", player.getGems()); // 12,500
        g.setColor(Color.WHITE);
        g.setFont(util.GameFont.of(Font.BOLD, 18));
        g.drawString(text, x + w - 12 - g.getFontMetrics().stringWidth(text), y + 24);
    }

    private void drawCentered(Graphics g, String text, int y, int size, Color color) {
        g.setFont(util.GameFont.of( Font.BOLD, size));
        g.setColor(color);
        int x = (getWidth() - g.getFontMetrics().stringWidth(text)) / 2;
        g.drawString(text, x, y);
    }

    private Image sprite(Unit u) {
        return sprites.computeIfAbsent(u.getName(),
                n -> SpriteLoader.load(u.getSpriteFolder() + n + ".png"));
    }

    private void drawUnit(Graphics g, Unit u) {
        if (!u.isAlive() && !u.hasImpact() && !battle.isBossStanding(u)) return;

        int h = u.getSpriteHeight();
        boolean dragon = u instanceof entity.Awakening && ((entity.Awakening) u).isAwakened();
        int x = dragon ? u.getX() : u.getDrawX();
        int y = dragon ? u.getY() : u.getDrawY();
        double step = flashStep(u); // 0 = at home, 1 = in front of the enemy
        int stepX = 0, stepY = 0;
        if (step > 0) {
            stepX = battle.getEffectTarget().getX() - 70 - x;
            stepY = battle.getEffectTarget().getY() - y;
            x += (int) (stepX * step);
            y += (int) (stepY * step);
        }
        int top = y + 60 - h;
        int impact = u.getImpact();
        int shake = impact > 0 ? (impact % 2 == 0 ? 4 : -4) : 0;

        Image img = sprite(u);
        int w = img != null ? img.getWidth(null) * h / img.getHeight(null) : 60;
        int left = img != null ? x + 30 - w / 2 : x;

        if (u.isDashing() && step == 0 && !dragon) drawTrail(g, u, img, w, h);

        if (step > 0 && step < 1 && img != null) { // flash step afterimages
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
            for (int back = 1; back <= 3; back++) {
                int bx = left - (int) (stepX * step * back / 4);
                int by = top - (int) (stepY * step * back / 4);
                g2.drawImage(tint(u, img, Color.WHITE), bx, by, w, h, null);
            }
            g2.setColor(Color.WHITE); // speed lines
            for (int i = 0; i < 6; i++) {
                g2.fillRect(left - 90 - i * 23 % 60, top + 12 + i * 13, 80, 2);
            }
            g2.dispose();
        }

        boolean enraged = u instanceof entity.Warlord && ((entity.Warlord) u).isEnraged();
        if (enraged && img != null) { // pulsing red outline behind him
            int size = System.currentTimeMillis() / 150 % 2 == 0 ? 3 : 5;
            Image red = tint(u, img, new Color(255, 30, 40));
            g.drawImage(red, left + shake - size, top, w, h, null);
            g.drawImage(red, left + shake + size, top, w, h, null);
            g.drawImage(red, left + shake, top - size, w, h, null);
            g.drawImage(red, left + shake, top + size, w, h, null);
        }

        boolean hidden = u == battle.getEffectCaster() && u.getName().equals("Gojo")
        && !battle.getEffectTargets().isEmpty(); // GojoEffect draws him itself
        if (hidden) {
            // skip the sprite, HP and mana bars still draw
        } else if (img != null) {
            g.drawImage(img, left + shake, top, w, h, null);
            if (impact > 3) { // white blink
                g.drawImage(tint(u, img, Color.WHITE), left + shake, top, w, h, null);
            }
        } else {
            g.setColor(impact > 3 ? Color.WHITE : u.getColor());
            g.fillRect(left + shake, top, w, h);
        }

        if (impact > 0 && u.getSlashColor() != null) {
            drawSlash(g, u, x + 30, top + h / 2);
        }

        drawHpBar(g, u, x - 5, top - 22, 70);
        drawManaBar(g, u, x - 5, top - 8, 70);

        if (enraged) {
            g.setColor(new Color(255, 70, 70));
            g.setFont(util.GameFont.of(Font.BOLD, 14));
            g.drawString("ENRAGED", x - 5, top - 28);
        }

        if (u.getDamageTimer() > 0 && !battle.getSpecialDamage().hasPopup(u)) {
            boolean big = u.getLastDamage() >= u.getMaxHp() / 5;
            DamageText.draw(g, u.getLastDamage(), x + 65, y, 20 - u.getDamageTimer(), big);
        }

        if (u.getSkillTimer() > 0 && !u.showsBanner()) {
            g.setColor(Color.CYAN);
            g.setFont(util.GameFont.of( Font.BOLD, 14));
            g.drawString(u.getSkillName(), x - 5, top - 28);
        }
    }

    // Saitama jumps to the enemy before the cut-in and returns after the punch
    private double flashStep(Unit u) {
        if (!u.getName().equals("Saitama") || !u.isAlive()) return 0;
        int t = u.getSkillTimer();
        if (t > 30) return Math.min(1, (30 + u.introTicks() - t) / 6.0); // going
        if (t > 0) return 1; // cut-in
        if (battle.getEffectCaster() != u) return 0;
        return Math.min(1, (SpecialEffects.ticks("Saitama") - battle.getEffectAge()) / 6.0); // punch, then back
    }

    // faded colored copies behind a dashing unit
    private void drawTrail(Graphics g, Unit u, Image img, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        for (int back = 3; back >= 1; back--) {
            int x = u.getTrailX(back);
            int top = u.getTrailY(back) + 60 - h;
            g2.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER, 0.45f - back * 0.1f));
            if (img != null) {
                g2.drawImage(tint(u, img, u.getEffectColor()), x + 30 - w / 2, top, w, h, null);
            } else {
                g2.setColor(u.getEffectColor());
                g2.fillRect(x, top, w, h);
            }
        }
        g2.dispose();
    }

    private void drawSlash(Graphics g, Unit u, int cx, int cy) {
        Graphics2D g2 = (Graphics2D) g.create();
        int start = 100 - (6 - u.getImpact()) * 30; // the arc sweeps down

        g2.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(u.getSlashColor());
        g2.drawArc(cx - 45, cy - 45, 90, 90, start, 90);

        g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Color.WHITE);
        g2.drawArc(cx - 45, cy - 45, 90, 90, start, 90);
        g2.dispose();
    }

    // pixel orb flying from the shooter to the unit being hit
    private void drawShot(Graphics g, Unit target) {
        double p = target.getShotProgress();
        if (p < 0) return;

        int endX = target.getDrawX() + 30;
        int endY = target.getDrawY() + 60 - target.getSpriteHeight() / 2;
        int startX = target.getShotX() + (endX > target.getShotX() ? 54 : 6); // front of shooter
        int startY = target.getShotY() + 15; // middle of shooter

        // tail: small squares behind the orb
        g.setColor(target.getShotColor());
        for (int i = 1; i <= 3; i++) {
            double t = p - i * 0.12;
            if (t < 0) break;
            int tx = (int) (startX + (endX - startX) * t);
            int ty = (int) (startY + (endY - startY) * t);
            g.fillRect(tx - 3, ty - 3, 6, 6);
        }

        // orb: a chunky plus shape with a white center
        int x = (int) (startX + (endX - startX) * p);
        int y = (int) (startY + (endY - startY) * p);
        g.fillRect(x - 10, y - 5, 20, 10);
        g.fillRect(x - 5, y - 10, 10, 20);
        g.setColor(Color.WHITE);
        g.fillRect(x - 5, y - 5, 10, 10);
    }

    // a one-color silhouette of the sprite, made once and reused
    private Image tint(Unit u, Image img, Color color) {
        return tints.computeIfAbsent(u.getName() + color.getRGB(), key -> {
            BufferedImage out = new BufferedImage(img.getWidth(null),
                    img.getHeight(null), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = out.createGraphics();
            g2.drawImage(img, 0, 0, null);
            g2.setComposite(AlphaComposite.SrcAtop);
            g2.setColor(color);
            g2.fillRect(0, 0, out.getWidth(), out.getHeight());
            g2.dispose();
            return out;
        });
    }

    private void drawHpBar(Graphics g, Unit u, int x, int y, int width) {
        g.setColor(new Color(13, 10, 24)); // outline
        g.fillRect(x, y, width, 13);
        g.setColor(new Color(58, 34, 51)); // empty part
        g.fillRect(x + 1, y + 1, width - 2, 11);

        double part = Math.max(0, Math.min(1.0, (double) u.getHp() / u.getMaxHp()));
        Color color = part > 0.5 ? new Color(60, 190, 85)      // green
                : part > 0.25 ? new Color(224, 176, 44)        // yellow
                : new Color(216, 64, 64);                      // red
        int fill = (int) ((width - 2) * part);
        g.setColor(color);
        g.fillRect(x + 1, y + 1, fill, 11);
        g.setColor(color.brighter()); // light top
        g.fillRect(x + 1, y + 1, fill, 3);
        g.setColor(color.darker());   // dark bottom
        g.fillRect(x + 1, y + 10, fill, 2);

        g.setFont(util.GameFont.of(Font.BOLD, 10));
        String text = u.getHp() + " / " + u.getMaxHp();
        int tx = x + (width - g.getFontMetrics().stringWidth(text)) / 2;
        g.setColor(new Color(13, 10, 24)); // text shadow
        g.drawString(text, tx + 1, y + 11);
        g.setColor(Color.WHITE);
        g.drawString(text, tx, y + 10);
    }

    private void drawTeamCards(Graphics g) {
        int x = 90;
        for (Hero h : battle.getHeroes()) {
        // Rounded card background for all heroes
        g.setColor(new Color(60, 50, 110));
        g.fillRoundRect(x, 378, 125, 66, 14, 14);

        // Border based on rarity
        if (h.getRarity() == Rarity.DIVINE) {
            drawRGBBorder(g, x, 378, 125, 66);

        } else if (h.getRarity() == Rarity.SECRET) {
            SecretBorder.draw(g, x, 378, 125, 66);

        } else {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(h.getRarity().color);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(x + 1, 379, 123, 64, 14, 14);
            g2.dispose();
        }
            Image img = sprite(h);
            if (img != null) {
                int w = img.getWidth(null);
                int side = Math.min(w, img.getHeight(null) * 6 / 10);
                int sx = (w - side) / 2;
                g.drawImage(img, x + 4, 386, x + 54, 436, sx, 0, sx + side, side, null);
            } else {
                g.setColor(h.getColor());
                g.fillRect(x + 4, 386, 50, 50);
            }

            g.setFont(util.GameFont.of( Font.BOLD, 12));
            g.setColor(Color.WHITE);
            g.drawString(h.getName(), x + 58, 393);
            g.setFont(util.GameFont.of( Font.PLAIN, 11));
            g.setColor(Color.LIGHT_GRAY);
            g.drawString("Lv." + h.getLevel(), x + 58, 408);

            drawHpBar(g, h, x + 58, 415, 63);   // HP with numbers
            drawManaBar(g, h, x + 58, 431, 63); // blue bar below it

            if (!h.isAlive()) {
                g.setColor(new Color(0, 0, 0, 170)); // see-through black
                g.fillRect(x, 378, 126, 67);

                g.setColor(Color.RED);
                g.setFont(util.GameFont.of( Font.BOLD, 16));
                g.drawString("FALLEN", x + 35, 418);
            }

            x += 129;
        }
    }

    private void drawManaBar(Graphics g, Unit u, int x, int y, int width) {
        g.setColor(new Color(13, 10, 24)); // outline
        g.fillRect(x, y, width, 5);
        g.setColor(new Color(35, 42, 74)); // empty part
        g.fillRect(x + 1, y + 1, width - 2, 3);

        boolean full = u.getMana() >= 100;
        int fill = (width - 2) * Math.max(0, Math.min(100, u.getMana())) / 100;
        g.setColor(full ? new Color(150, 215, 255) : new Color(60, 150, 255));
        g.fillRect(x + 1, y + 1, fill, 3);
        g.setColor(full ? Color.WHITE : new Color(150, 215, 255)); // light top
        g.fillRect(x + 1, y + 1, fill, 1);

        g.setColor(new Color(13, 10, 24)); // split into 4 blocks
        for (int i = 1; i < 4; i++) {
            g.fillRect(x + width * i / 4, y + 1, 1, 3);
        }
    }

    private void drawWaveBanner(Graphics g) {
        if (waveBannerTimer <= 0) return;
        boolean boss = battle.getWave() % 10 == 0;

        int t = waveBannerTimer;   // counts 40 down to 0
        int age = 40 - t;
        int w = getWidth();
        int mid = w / 2;

        // 0 to 1, fast at first then slowing down
        float in = Math.min(1f, age / 8f);
        float ease = 1 - (1 - in) * (1 - in) * (1 - in);
        float alpha = Math.min(ease, t / 8f); // fades out at the end

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        Color accent = boss ? new Color(255, 75, 65) : new Color(255, 205, 80);
        Color dark = boss ? new Color(70, 5, 15, 235) : new Color(15, 10, 35, 225);
        Color clear = new Color(dark.getRed(), dark.getGreen(), dark.getBlue(), 0);
        float[] stops = {0f, 0.25f, 0.75f, 1f};

        // soft band that fades out at both sides
        g2.setPaint(new LinearGradientPaint(0, 0, w, 0, stops,
                new Color[]{clear, dark, dark, clear}));
        g2.fillRect(0, 142, w, 82);

        // thin lines that grow from the middle
        Color faded = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0);
        g2.setPaint(new LinearGradientPaint(0, 0, w, 0, stops,
                new Color[]{faded, accent, accent, faded}));
        int half = (int) (mid * ease);
        g2.fillRect(mid - half, 142, half * 2, 2);
        g2.fillRect(mid - half, 222, half * 2, 2);

        // title starts big and settles
        String title = boss ? "BOSS WAVE" : "WAVE " + battle.getWave();
        int size = 36 + (int) ((1 - ease) * 24);
        for (int dx = -2; dx <= 2; dx += 2) {      // dark outline
            for (int dy = -2; dy <= 2; dy += 2) {
                g2.translate(dx, dy);
                drawCentered(g2, title, 187, size, Color.BLACK);
                g2.translate(-dx, -dy);
            }
        }
        drawCentered(g2, title, 187, size, accent);

        String sub = boss ? "WAVE " + battle.getWave() : "";
        if (battle.getWaveBonus() > 0) {
            sub += (sub.isEmpty() ? "" : "   |   ") + "+" + battle.getWaveBonus() + " GEMS";
        }
        drawCentered(g2, sub, 211, 14, Color.WHITE);
        g2.dispose();
    }

    private void drawDefeatBanner(Graphics g) {
        if (!battle.isDefeated()) return;

        int age = 60 - battle.getDefeatTimer(); // counts up 0 to 59
        int w = getWidth();
        int mid = w / 2;

        // 0 to 1, fast at first then slowing down
        float in = Math.min(1f, age / 10f);
        float ease = 1 - (1 - in) * (1 - in) * (1 - in);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // the screen slowly darkens with a red tint
        g2.setColor(new Color(40, 0, 5, Math.min(170, age * 8)));
        g2.fillRect(0, 0, w, getHeight());

        // band opens from the middle
        int open = (int) (55 * ease);
        Color dark = new Color(60, 0, 10, 235);
        Color clear = new Color(60, 0, 10, 0);
        float[] stops = {0f, 0.25f, 0.75f, 1f};
        g2.setPaint(new LinearGradientPaint(0, 0, w, 0, stops,
                new Color[]{clear, dark, dark, clear}));
        g2.fillRect(0, 190 - open, w, open * 2);

        Color red = new Color(255, 65, 60);
        Color faded = new Color(255, 65, 60, 0);
        g2.setPaint(new LinearGradientPaint(0, 0, w, 0, stops,
                new Color[]{faded, red, red, faded}));
        int half = (int) (mid * ease);
        g2.fillRect(mid - half, 190 - open, half * 2, 2);
        g2.fillRect(mid - half, 188 + open, half * 2, 2);

        // title drops in, then shakes once it lands
        int drop = age < 10 ? (10 - age) * 5 : 0;
        int shake = age >= 10 && age < 18 ? (age % 2 == 0 ? 5 : -5) : 0;
        if (age >= 4) {
            g2.translate(shake, -drop);
            for (int dx = -2; dx <= 2; dx += 2) {      // dark outline
                for (int dy = -2; dy <= 2; dy += 2) {
                    g2.translate(dx, dy);
                    drawCentered(g2, "DEFEATED", 190, 46, Color.BLACK);
                    g2.translate(-dx, -dy);
                }
            }
            drawCentered(g2, "DEFEATED", 190, 46, red);
            g2.translate(-shake, drop);
        }

        if (age >= 18) {
            drawCentered(g2, "You reached Wave " + battle.getWave(), 218, 15, Color.WHITE);
        }
        if (age >= 30 && age / 6 % 2 == 0) { // blinks
            drawCentered(g2, "Restarting...", 236, 12, Color.LIGHT_GRAY);
        }
        g2.dispose();
    }

    // no team changes during a raid
    private void setRaidControls(boolean inRaid) {
        playButton.setEnabled(!inRaid);
        storageButton.setEnabled(!inRaid);
        leaveButton.setVisible(inRaid);
    }
}