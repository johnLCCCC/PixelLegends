package ui;

import data.PlayerData;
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
import util.SpriteLoader;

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

    public BattlePanel(PlayerData player) {
        this.player = player;
        battle = new BattleManager(player);
        setPreferredSize(new Dimension(700, 450));
        setBackground(new Color(30, 30, 45));
        setLayout(null);
        
        resultPopup = new RaidResultPanel(
                () -> {
                    resultPopup.setVisible(false);
                    battle.startRaid(battle.getRaid());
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
        popup.setBounds(5, 5, 690, 440);
        popup.setVisible(false);
        add(popup);

        summonPopup = new SummonPanel(player);
        summonPopup.setBounds(30, 10, 640, 420);
        summonPopup.setVisible(false);
        add(summonPopup);

        raidPopup = new RaidPanel(player, mode -> {
            raidPopup.setVisible(false);
            popup.setVisible(false);
            summonPopup.setVisible(false);
            battle.startRaid(mode);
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

        addMenuButtons();
        addSpeedButtons();

        new Timer(33, e -> {
            if (!paused) {
                ticks += speed;
                while (ticks >= 1) {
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

    private void addMenuButtons() {
        JButton play = menuButton("PLAY", new Color(200, 65, 60), 10, 90, 70, 65);
        play.addActionListener(e -> {
            popup.setVisible(false);
            summonPopup.setVisible(false);
            playPopup.setVisible(!playPopup.isVisible());
            raidPopup.setVisible(false);
        });

        JButton storage = menuButton("STORAGE", new Color(125, 80, 200), 10, 165, 70, 65);
        storage.addActionListener(e -> {
            popup.refresh();
            popup.setVisible(!popup.isVisible());
            summonPopup.setVisible(false);
            raidPopup.setVisible(false);
        });

        // these two do nothing yet
        menuButton("SHOP", new Color(195, 60, 135), 10, 370, 70, 65);
        JButton summon = menuButton("SUMMON", new Color(215, 165, 40), 612, 375, 80, 65);
        summon.addActionListener(e -> {
            popup.setVisible(false);
            summonPopup.update();
            summonPopup.setVisible(true);
            raidPopup.setVisible(false);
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
        b.setFont(new Font("Arial", Font.BOLD, 11));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setFocusPainted(false);
        add(b);
        return b;
    }

    private void drawBanners(Graphics g) {
        int y = 110;
        for (Unit u : battle.getHeroes()) {
            if (!u.isAlive() || !u.showsBanner() || u.getSkillTimer() <= 0) continue;

            int age = 30 - u.getSkillTimer();
            int x = 90 - Math.max(0, 5 - age) * 60; // slide in

            g.setColor(new Color(30, 20, 60, 230));
            g.fillRect(x, y, 220, 46);
            g.setColor(new Color(215, 175, 55));
            g.drawRect(x, y, 220, 46);

            Image img = sprite(u);
            if (img != null) {
                int w = img.getWidth(null);
                int side = Math.min(w, img.getHeight(null) * 6 / 10);
                int sx = (w - side) / 2;
                g.drawImage(img, x + 3, y + 3, x + 43, y + 43, sx, 0, sx + side, side, null);
            } else {
                g.setColor(u.getColor());
                g.fillRect(x + 3, y + 3, 40, 40);
            }

            g.setFont(new Font("Arial", Font.PLAIN, 11));
            g.setColor(Color.LIGHT_GRAY);
            g.drawString(u.getName(), x + 52, y + 18);
            g.setFont(new Font("Arial", Font.BOLD, 16));
            g.setColor(new Color(255, 210, 80));
            g.drawString(u.getSkillName().toUpperCase(), x + 52, y + 37);

            y += 52; // stack if several fire together
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), null);
        }

        // lower units are drawn last, so they appear in front
        List<Unit> units = new ArrayList<>(battle.getHeroes());
        units.addAll(battle.getEnemies());
        units.sort(Comparator.comparingInt(Unit::getDrawY));
        for (Unit u : units) drawUnit(g, u);

        drawHeader(g);
        drawTeamCards(g);
        drawWaveBanner(g);
        drawBanners(g);
    }

    private void drawHeader(Graphics g) {
        g.setColor(new Color(60, 50, 110));
        g.fillRect(230, 8, 240, 62);
        g.setColor(new Color(215, 175, 55));
        g.drawRect(230, 8, 240, 62);

        int left = 10 - battle.getWave() % 10;
        String bossText = (left == 10) ? "BOSS!" : "BOSS IN " + left;

        if (battle.getRaid() != null) {
            drawCentered(g, "ONI WARLORD", 38, 24, new Color(255, 90, 90));
            drawCentered(g, battle.getRaid().label + "  |  PWR " + player.getTeamPower(),
                    60, 12, Color.LIGHT_GRAY);
            drawCentered(g, battle.getRaidResult(), 135, 30, Color.YELLOW);
        } else {
            drawCentered(g, "WAVE " + battle.getWave(), 40, 28, new Color(255, 210, 80));
            drawCentered(g, "BEST " + player.getBestWave() + "  |  " + bossText
                    + "  |  PWR " + player.getTeamPower(), 60, 12, Color.LIGHT_GRAY);
        }

        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.setColor(Color.WHITE);
        g.drawString("Gems: " + player.getGems(), 560, 35);

        if (battle.isDefeated()) {
            drawCentered(g, "DEFEATED", 135, 24, Color.RED);
        }
    }

    private void drawCentered(Graphics g, String text, int y, int size, Color color) {
        g.setFont(new Font("Arial", Font.BOLD, size));
        g.setColor(color);
        int x = (getWidth() - g.getFontMetrics().stringWidth(text)) / 2;
        g.drawString(text, x, y);
    }

    private Image sprite(Unit u) {
        return sprites.computeIfAbsent(u.getName(),
                n -> SpriteLoader.load(u.getSpriteFolder() + n + ".png"));
    }

    private void drawUnit(Graphics g, Unit u) {
        if (!u.isAlive()) return;

        int h = u.getSpriteHeight();
        int x = u.getDrawX();
        int y = u.getDrawY();
        int top = y + 60 - h;

        Image img = sprite(u);
        if (img != null) {
            int w = img.getWidth(null) * h / img.getHeight(null);
            g.drawImage(img, x + 30 - w / 2, top, w, h, null);
        } else {
            g.setColor(u.getColor());
            g.fillRect(x, top, 60, h);
        }

        drawHpBar(g, u, x - 5, top - 22, 70);
        drawManaBar(g, u, x - 5, top - 8, 70);

        if (u.getDamageTimer() > 0) {
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 18));
            int rise = 20 - u.getDamageTimer();
            g.drawString("-" + u.getLastDamage(), x + 65, y - rise);
        }

        if (u.getSkillTimer() > 0 && !u.showsBanner()) {
            g.setColor(Color.CYAN);
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString(u.getSkillName(), x - 5, top - 28);
        }
    }

    private void drawHpBar(Graphics g, Unit u, int x, int y, int width) {
        g.setColor(Color.DARK_GRAY);
        g.fillRect(x, y, width, 13);
        g.setColor(new Color(40, 150, 60));
        g.fillRect(x, y, width * u.getHp() / u.getMaxHp(), 13);

        g.setFont(new Font("Arial", Font.BOLD, 10));
        g.setColor(Color.WHITE);
        String text = u.getHp() + " / " + u.getMaxHp();
        int tx = x + (width - g.getFontMetrics().stringWidth(text)) / 2;
        g.drawString(text, tx, y + 10);
    }

    private void drawTeamCards(Graphics g) {
        int x = 90;
        for (Hero h : battle.getHeroes()) {
            g.setColor(new Color(60, 50, 110));
            g.fillRect(x, 378, 125, 66);
            g.setColor(h.getRarity().color);
            g.drawRect(x, 378, 125, 66);
            g.drawRect(x + 1, 379, 123, 64);
            g.drawRect(x + 2, 380, 121, 62); // 3px thick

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

            g.setFont(new Font("Arial", Font.BOLD, 12));
            g.setColor(Color.WHITE);
            g.drawString(h.getName(), x + 58, 393);
            g.setFont(new Font("Arial", Font.PLAIN, 11));
            g.setColor(Color.LIGHT_GRAY);
            g.drawString("Lv." + h.getLevel(), x + 58, 408);

            drawHpBar(g, h, x + 58, 415, 63);   // HP with numbers
            drawManaBar(g, h, x + 58, 431, 63); // blue bar below it

            if (!h.isAlive()) {
                g.setColor(new Color(0, 0, 0, 170)); // see-through black
                g.fillRect(x, 378, 126, 67);

                g.setColor(Color.RED);
                g.setFont(new Font("Arial", Font.BOLD, 16));
                g.drawString("FALLEN", x + 35, 418);
            }

            x += 129;
        }
    }

        private void drawManaBar(Graphics g, Unit u, int x, int y, int width) {
        g.setColor(Color.DARK_GRAY);
        g.fillRect(x, y, width, 5);
        g.setColor(new Color(60, 150, 255));
        g.fillRect(x, y, width * u.getMana() / 100, 5);
    }

    private void drawWaveBanner(Graphics g) {
        if (waveBannerTimer <= 0) return;
        boolean boss = battle.getWave() % 10 == 0;

        g.setColor(boss ? new Color(120, 20, 30, 210) : new Color(30, 20, 60, 190));
        g.fillRect(0, 145, getWidth(), 55);

        drawCentered(g, boss ? "BOSS WAVE!" : "WAVE " + battle.getWave(),
                183, 30, new Color(255, 210, 80));
    }

    // no team changes during a raid
    private void setRaidControls(boolean inRaid) {
        playButton.setEnabled(!inRaid);
        storageButton.setEnabled(!inRaid);
        leaveButton.setVisible(inRaid);
    }
}