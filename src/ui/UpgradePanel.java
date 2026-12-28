package ui;

import data.GearItem;
import data.PlayerData;
import data.Tier;
import java.awt.*;
import java.io.File;
import javax.swing.*;
import util.SpriteLoader;

public class UpgradePanel extends JPanel {
    private static final Color BG = new Color(40, 32, 80);
    private static final Color GOLD = new Color(215, 165, 40);
    private static final Color PURPLE = new Color(160, 90, 230);
    private static final Color GRAY = new Color(80, 75, 105);
    private static final Color WARN = new Color(255, 210, 80);
    private static final Color SHORT = new Color(255, 90, 90);

    private final PlayerData player;
    private final Runnable onChange;
    private final JPanel box = new JPanel(null); // fixed-size drawing area
    private GearItem item;
    private boolean tierTab = false;
    private String message = " ";

    public UpgradePanel(PlayerData player, Runnable onChange) {
        this.player = player;
        this.onChange = onChange;
        setLayout(new GridBagLayout()); // keeps the box centered
        setBackground(BG);
        box.setBackground(BG);
        box.setPreferredSize(new Dimension(400, 336));
        box.setMinimumSize(new Dimension(400, 336)); // stops it from collapsing
        add(box);
    }

    public void open(GearItem next) {
        if (item != next) message = " ";
        item = next;
        box.removeAll();

        place(tab("LEVEL", false), 0, 0, 196, 32);
        place(tab("TIER", true), 204, 0, 196, 32);
        place(icon(), 160, 40, 80, 80);
        if (tierTab) tierBody();
        else levelBody();

        box.revalidate();
        box.repaint();
        Theme.seeThrough(this);
    }

    private void levelBody() {
        boolean max = item.isMaxLevel();
        int level = item.getLevel();
        GearItem dup = item.needsDuplicate() ? player.duplicateOf(item) : null;
        boolean missing = item.needsDuplicate() && dup == null;

        line(max ? "+10  MAX" : "+" + level + "  \u2192  +" + (level + 1),
                Color.WHITE, 22, 124, 28);

        // 10 boxes: gold uses gems, purple needs duplicates
        for (int i = 0; i < GearItem.MAX_LEVEL; i++) {
            Color color = i < 5 ? GOLD : PURPLE;
            JPanel cell = new JPanel();
            cell.setBackground(i < level ? color : BG);
            cell.setBorder(BorderFactory.createLineBorder(color, 2));
            place(cell, 52 + i * 30, 162, 26, 22);        }

        line(max ? "Boost: +" + item.boost() + "%"
                : "Boost: +" + item.boost() + "%  \u2192  +" + item.boostAt(level + 1) + "%",
                Color.WHITE, 14, 196, 22);

        if (item.needsDuplicate()) {
            line(missing ? "Needs an unworn duplicate " + item.type.label
                    : "Uses 1 duplicate: Tier " + dup.getTier() + " +" + dup.getLevel(),
                    missing ? SHORT : WARN, 12, 222, 20);
        }

        if (!max) {
            line("Gems: " + player.getGems() + " / " + item.levelCost(),
                    player.getGems() >= item.levelCost() ? Color.CYAN : SHORT,
                    14, 246, 20);
        }

        JButton up = action(max ? "MAX LEVEL" : "LEVEL UP");
        up.setEnabled(!max && !missing && player.getGems() >= item.levelCost());
        up.addActionListener(e -> {
            if (dup != null && !up.getText().startsWith("CONFIRM")) {
                up.setText("CONFIRM - destroy 1 " + item.type.label);
                return;
            }
            if (player.levelGear(item)) onChange.run();
        });
    }

    private void tierBody() {
        boolean max = item.getTier() == Tier.SSS;
        line("Tier " + item.getTier(), item.getTier().color, 22, 124, 28);

        // 7 odds boxes, the current tier is filled
        Tier[] tiers = Tier.values();
        for (int i = 0; i < tiers.length; i++) {
            Tier t = tiers[i];
            boolean current = t == item.getTier();
            JLabel cell = label("<html><center>" + t + "<br>" + t.chance
                    + "%</center></html>", current ? Color.BLACK : t.color, 10);
            cell.setOpaque(true);
            cell.setBackground(current ? t.color : BG);
            cell.setBorder(BorderFactory.createLineBorder(t.color, 2));
            place(cell, 2 + i * 57, 156, 54, 34);
        }

        line("Boost: +" + item.boost() + "%", Color.WHITE, 14, 196, 22);
        line("Guaranteed S in " + (150 - item.getPityS()) + "  |  SSS in "
                + (1000 - item.getPitySSS()), Color.LIGHT_GRAY, 11, 222, 20);

        boolean enough = player.getOre() >= item.type.rerollOre;
        if (!max) {
            line("Spirit Ore: " + player.getOre() + " / " + item.type.rerollOre,
                    enough ? Color.CYAN : SHORT, 14, 246, 20);
        }
        line(message, WARN, 13, 268, 20);

        JButton roll = action(max ? "MAX TIER" : "REROLL");
        roll.setEnabled(!max && enough);
        roll.addActionListener(e -> {
            Tier before = item.getTier();
            Tier rolled = player.rerollGear(item);
            if (rolled == null) return;

            message = "Rolled " + rolled + (item.getTier() != before
                    ? " - Upgraded!" : " - kept " + before);
            onChange.run();
        });
    }

    private JButton tab(String text, boolean isTier) {
        JButton b = button(text, tierTab == isTier ? GOLD : GRAY);
        b.addActionListener(e -> {
            tierTab = isTier;
            message = " ";
            open(item);
        });
        return b;
    }

    // the main button, always in the same spot
    private JButton action(String text) {
        JButton b = button(text, GOLD);
        place(b, 90, 292, 220, 40);
        return b;
    }

    private JLabel icon() {
        String path = "assets/gear/" + item.type.name() + ".png";
        JLabel l = label("", Color.WHITE, 12);
        Image img = new File(path).exists() ? SpriteLoader.load(path) : null;
        if (img != null) {
            l.setIcon(new ImageIcon(img.getScaledInstance(72, 72, Image.SCALE_REPLICATE)));
        } else {
            l.setText(item.type.label);
        }
        l.setBorder(BorderFactory.createLineBorder(item.type.rarity.color, 3));
        return l;
    }

    private void line(String text, Color color, int size, int y, int h) {
        place(label(text, color, size), 0, y, 400, h);
    }

    private void place(JComponent c, int x, int y, int w, int h) {
        c.setBounds(x, y, w, h);
        box.add(c);
    }

    private JLabel label(String text, Color color, int size) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setForeground(color);
        l.setFont(new Font("Arial", Font.BOLD, size));
        return l;
    }

    private JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setFocusPainted(false);
        return b;
    }
}