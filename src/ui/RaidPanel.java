package ui;

import data.Gear;
import data.PlayerData;
import data.RaidBoss;
import data.RaidMode;
import ui.Border.PixelBorder;

import java.awt.*;
import java.text.DecimalFormat;
import java.util.function.BiConsumer;
import javax.swing.*;
import util.SpriteLoader;

public class RaidPanel extends JPanel {
    private static final Color GRAY = new Color(80, 75, 105);
    private static final Color RED = new Color(190, 50, 60);
    private static final Color BLUE = new Color(55, 130, 210);
    private static final Color[] MODE_COLORS = {
        new Color(90, 220, 130), new Color(255, 160, 50), new Color(255, 70, 80)
    };
    private int rise = 0; // moves the embers

    private final PlayerData player;
    private final JButton prev = button("<", GRAY);
    private final JButton next = button(">", RED);
    private final JButton[] tabs = new JButton[RaidBoss.values().length];
    private final ImageIcon[] icons = new ImageIcon[RaidBoss.values().length];
    private final JLabel preview = label("", Color.WHITE, 13);
    private final JLabel bossName = label("", new Color(255, 90, 110), 20);
    private final JLabel details = label("", Color.WHITE, 12);
    private final JLabel power = label("", Color.WHITE, 13);
    private final JButton start = button("START RAID", new Color(215, 140, 30));
    private RaidBoss boss = RaidBoss.WARLORD; // selected boss
    private int index = 0; // selected difficulty
    private boolean showInfo = false;

    public RaidPanel(PlayerData player, BiConsumer<RaidBoss, RaidMode> onStart) {
        this.player = player;
        setLayout(null);
        setBackground(new Color(40, 32, 80));
        setBorder(new PixelBorder(new Color(255, 90, 70))); // red

        place(label("RAIDS", new Color(255, 210, 80), 22), 0, 8, 640, 28);
        JButton close = button("X", RED);
        close.addActionListener(e -> setVisible(false));
        place(close, 585, 8, 45, 28);

        // boss tabs
        for (RaidBoss b : RaidBoss.values()) {
            int i = b.ordinal();
            icons[i] = loadIcon(b.image);
            tabs[i] = button(b.label, GRAY);
            tabs[i].addActionListener(e -> {
                boss = b;
                showPreview();
                showMode();
            });
            place(tabs[i], 15 + i * 145, 42, 140, 30);
        }

        preview.setBorder(BorderFactory.createLineBorder(GRAY, 2));
        place(preview, 15, 80, 285, 200);
        place(bossName, 15, 284, 285, 26);

        JButton info = button("Boss Info + Drops", BLUE);
        info.addActionListener(e -> {
            showInfo = !showInfo;
            showPreview();
        });
        place(info, 60, 315, 195, 30);

        // difficulty
        place(label("DIFFICULTY", new Color(255, 210, 80), 16), 320, 44, 305, 24);
        prev.addActionListener(e -> changeMode(-1));
        place(prev, 320, 74, 40, 236);

        next.addActionListener(e -> changeMode(1));
        place(next, 585, 74, 40, 236);

        details.setVerticalAlignment(SwingConstants.TOP);
        place(details, 366, 74, 213, 236);
        place(power, 320, 316, 305, 30);

        start.setFont(util.GameFont.of(Font.BOLD, 18));
        start.addActionListener(e -> onStart.accept(boss, RaidMode.values()[index]));
        place(start, 170, 365, 300, 45);

        new Timer(50, e -> {
            if (isShowing()) {
                rise++;
                repaint();
            }
        }).start();
    }

    // called every time the menu opens
    public void refresh() {
        showInfo = false;
        showPreview();
        showMode();
    }

    private void changeMode(int step) {
        int last = RaidMode.values().length - 1;
        index = Math.max(0, Math.min(last, index + step));
        showMode();
    }

    private void showMode() {
        RaidMode mode = RaidMode.values()[index];
        int required = boss.requiredPower(mode);
        DecimalFormat number = new DecimalFormat("0.###");

        StringBuilder html = new StringBuilder("<html><center>");
        html.append("<h2>").append(mode.label.toUpperCase()).append("</h2>")
            .append("Required PWR: ").append(required).append("<br>")
            .append("Gems: ").append(mode.minGems).append("-").append(mode.maxGems)
            .append("<br><br>GEAR ODDS<br>");

        for (Gear g : Gear.values()) {
            if (g == Gear.NONE || mode.chance(g) == 0) continue;
            String hex = String.format("#%06X", g.rarity.color.getRGB() & 0xFFFFFF);
            html.append("<font color='").append(hex).append("'>").append(g.label)
                .append(" ").append(number.format(mode.chance(g)))
                .append("%</font><br>");
        }
        details.setText(html.append("</center></html>").toString());
        details.setBorder(BorderFactory.createLineBorder(MODE_COLORS[index], 3));

        boolean open = player.getTeamPower() >= required;
        power.setText("Your PWR: " + player.getTeamPower()
                + (open ? "  -  Ready" : "  -  Too low"));
        power.setForeground(open ? MODE_COLORS[0] : MODE_COLORS[2]);
        start.setEnabled(open);
        start.setText(open ? "START RAID" : "LOCKED");

        prev.setEnabled(index > 0);
        next.setEnabled(index < RaidMode.values().length - 1);
        prev.setBackground(prev.isEnabled() ? RED : GRAY);
        next.setBackground(next.isEnabled() ? RED : GRAY);
    }

    private void showPreview() {
        for (RaidBoss b : RaidBoss.values()) {
            tabs[b.ordinal()].setBackground(b == boss ? RED : GRAY);
        }
        bossName.setText(boss.label.toUpperCase());

        ImageIcon icon = icons[boss.ordinal()];
        preview.setIcon(showInfo ? null : icon);
        if (showInfo) {
            String text = boss == RaidBoss.WARLORD
                    ? "Hits your whole team at once.<br>Its Rage hits even harder."
                    : "Hits your whole team at once.<br>Stronger than the Warlord.";
            preview.setText("<html><center>" + text
                    + "<br><br>Drops one gear per win.</center></html>");
        } else {
            preview.setText(icon == null ? "No image" : "");
        }
    }

    // fits the boss inside the preview box
    private static ImageIcon loadIcon(String path) {
        Image img = SpriteLoader.load(path);
        if (img == null) return null;
        double scale = Math.min(275.0 / img.getWidth(null), 190.0 / img.getHeight(null));
        return new ImageIcon(img.getScaledInstance(
                (int) (img.getWidth(null) * scale),
                (int) (img.getHeight(null) * scale), Image.SCALE_REPLICATE));
    }

    private void place(JComponent c, int x, int y, int w, int h) {
        c.setBounds(x, y, w, h);
        add(c);
    }

    private static JLabel label(String text, Color color, int size) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setForeground(color);
        l.setFont(util.GameFont.of(Font.BOLD, size));
        return l;
    }

    private static JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(util.GameFont.of(Font.BOLD, 12));
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setFocusPainted(false);
        return b;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Theme.paint(g, getWidth(), getHeight(), new Color(110, 20, 30),
                new Color(15, 8, 15), new Color(255, 140, 40, 170), rise);
    }
}