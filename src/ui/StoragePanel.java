package ui;

import data.PlayerData;
import entity.Hero;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import util.SpriteLoader;
import data.Gear;
import java.util.List;

public class StoragePanel extends JPanel {
    private static final Color BG = new Color(40, 32, 80);
    private static final Color BOX = new Color(60, 50, 110);
    private static final Color BLUE = new Color(55, 130, 210);
    private static final Color GOLD = new Color(215, 175, 55);

    private final PlayerData player;
    private final JPanel details = new JPanel();
    private final JPanel holder = new JPanel(new BorderLayout());
    private final Map<String, Image> sprites = new HashMap<>();
    private Hero selected;
    private final JPanel gearHolder = new JPanel(new BorderLayout());
    private Hero gearTarget;

    public StoragePanel(PlayerData player, Runnable goBack) {
        this.player = player;
        setLayout(new BorderLayout(8, 8));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        CardLayout cards = new CardLayout();
        JPanel pages = new JPanel(cards);
        pages.setOpaque(false);
        holder.setOpaque(false);
        holder.add(heroesPage());
        pages.add(holder, "Heroes");
        pages.add(label("No pets yet", 18), "Pets");
        gearHolder.setOpaque(false);
        gearHolder.add(gearsPage());
        pages.add(gearHolder, "Gears");

        JPanel tabs = new JPanel(new GridLayout(1, 4, 8, 0));
        tabs.setOpaque(false);
        for (String name : new String[]{"Heroes", "Pets", "Gears"}) {
            JButton tab = button(name, BLUE);
            tab.addActionListener(e -> cards.show(pages, name));
            tabs.add(tab);
        }
        JButton close = button("X", new Color(190, 50, 60));
        close.addActionListener(e -> goBack.run());
        tabs.add(close);

        add(tabs, BorderLayout.NORTH);
        add(pages, BorderLayout.CENTER);
    }

    public void refresh() {
        Hero keep = selected;
        holder.removeAll();
        holder.add(heroesPage());
        showHero(keep);
        holder.revalidate();
        holder.repaint();
        refreshGears();
    }

    private JPanel heroesPage() {
        // slot order: Back L, Back R, Front R, Front L
        int[] order = {2, 3, 1, 0};
        String[] slots = {"BACK L", "BACK R", "FRONT R", "FRONT L"};

        JPanel team = new JPanel(new GridLayout(1, 4, 6, 0));
        team.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            Hero h = player.getTeam().get(order[i]);
            JButton card = heroCard(h, 70);
            card.setText("<html><center>" + slots[i] + "<br>" + h.getName()
                    + " Lv." + h.getLevel() + "</center></html>");
            team.add(card);
        }
        team.setPreferredSize(new Dimension(0, 130));

        JPanel grid = new JPanel(new GridLayout(0, 5, 6, 6));
        grid.setBackground(BG);
        for (Hero h : player.getHeroes()) {
            JButton card = heroCard(h, 55);
            card.setPreferredSize(new Dimension(80, 90));
            grid.add(card);
        }
        JPanel gridHolder = new JPanel(new BorderLayout());
        gridHolder.setBackground(BG);
        gridHolder.add(grid, BorderLayout.NORTH);

        JPanel left = new JPanel(new BorderLayout(0, 8));
        left.setOpaque(false);
        left.add(team, BorderLayout.NORTH);
        left.add(new JScrollPane(gridHolder), BorderLayout.CENTER);

        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setBackground(BOX);
        details.setPreferredSize(new Dimension(200, 0));
        showHero(player.getHeroes().get(0));

        JPanel page = new JPanel(new BorderLayout(8, 0));
        page.setOpaque(false);
        page.add(left, BorderLayout.CENTER);
        page.add(details, BorderLayout.EAST);
        return page;
    }

    private JButton heroCard(Hero h, int size) {
        JButton card = button(h.getName() + " Lv." + h.getLevel(), BOX);
        card.setIcon(icon(h, size));
        card.setHorizontalTextPosition(SwingConstants.CENTER);
        card.setVerticalTextPosition(SwingConstants.BOTTOM);
        card.setMargin(new Insets(2, 2, 2, 2));
        card.setBorder(BorderFactory.createLineBorder(h.getRarity().color, 3));
        card.addActionListener(e -> showHero(h));
        return card;
    }

    private void showHero(Hero h) {
        selected = h;
        details.removeAll();
        JLabel portrait = label("", 12);
        portrait.setIcon(icon(h, 70));

        JComponent[] items = {
            label(h.getName(), 20),
            portrait,
            label("\u2605".repeat(h.getRarity().stars), 16),
            label("Lv." + h.getLevel() + "  " + h.getRole(), 14),
            label(h.getElement() + " | " + h.getGear().label, 13),
            label("HP: " + h.getMaxHp(), 14),
            label("ATK: " + h.getAttack(), 14),
            label("PWR: " + h.getPower(), + 14),
            swapButton(h),
            upgradeButton(h),
            label("Gems: " + player.getGems(), 14)
        };
        for (JComponent item : items) {
            item.setAlignmentX(Component.CENTER_ALIGNMENT);
            details.add(Box.createVerticalStrut(2));
            details.add(item);
        }
        details.revalidate();
        details.repaint();
    }

    private JButton swapButton(Hero h) {
        JButton b = button("Swap In", BLUE);
        b.addActionListener(e -> showSlotPicker(h));
        return b;
    }

    private void showSlotPicker(Hero h) {
        String[] slots = {"FRONT L", "FRONT R", "BACK L", "BACK R"};
        details.removeAll();

        JLabel title = label("Put " + h.getName() + " where?", 14);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        details.add(Box.createVerticalStrut(10));
        details.add(title);

        for (int i = 0; i < slots.length; i++) {
            int slot = i;
            Hero current = player.getTeam().get(i);
            JButton choice = button(slots[i] + ": " + current.getName(),
                    current.getRarity().color.darker().darker());
            choice.setAlignmentX(Component.CENTER_ALIGNMENT);
            choice.addActionListener(e -> {
                player.swapIn(h, slot);
                refresh();
            });
            details.add(Box.createVerticalStrut(8));
            details.add(choice);
        }

        JButton cancel = button("Cancel", new Color(190, 50, 60));
        cancel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cancel.addActionListener(e -> showHero(h));
        details.add(Box.createVerticalStrut(14));
        details.add(cancel);

        details.revalidate();
        details.repaint();
    }

    private JButton upgradeButton(Hero h) {
        JButton b = button("Upgrade (" + h.getUpgradeCost() + ")", GOLD);
        b.addActionListener(e -> {
            if (player.upgrade(h)) refresh();
            else b.setText("Not enough gems");
        });

        if(h.isMaxLevel()) {
            b.setText("MAX LEVEL");
            b.setEnabled(false);
        }
        return b;
    }

    private ImageIcon icon(Hero h, int size) {
        Image img = sprites.computeIfAbsent(h.getName(),
                n -> SpriteLoader.load("assets/heroes/" + n + ".png"));
        if (img == null) return null;

        int w = img.getWidth(null);
        int side = Math.min(w, img.getHeight(null) * 6 / 10);
        int sx = (w - side) / 2;

        java.awt.image.BufferedImage face = new java.awt.image.BufferedImage(
                size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = face.createGraphics();
        g.drawImage(img, 0, 0, size, size, sx, 0, sx + side, side, null);
        g.dispose();
        return new ImageIcon(face);
    }

    private JLabel label(String text, int size) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("SansSerif", Font.BOLD, size));
        return l;
    }

    private JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setContentAreaFilled(false);
        b.setBorderPainted(true);
        b.setFocusPainted(false);
        return b;
    }
        private void refreshGears() {
        gearHolder.removeAll();
        gearHolder.add(gearsPage());
        gearHolder.revalidate();
        gearHolder.repaint();
    }

    private JPanel gearsPage() {
        List<Hero> heroes = player.getHeroes();
        if (!heroes.contains(gearTarget)) gearTarget = heroes.get(0);

        JComboBox<String> picker = new JComboBox<>();
        for (Hero h : heroes) picker.addItem(h.getName());
        picker.setSelectedIndex(heroes.indexOf(gearTarget));
        picker.addActionListener(e -> {
            gearTarget = heroes.get(picker.getSelectedIndex());
            refreshGears();
        });

        JButton remove = button("Remove gear", new Color(190, 50, 60));
        remove.setEnabled(gearTarget.getGear() != Gear.NONE);
        remove.addActionListener(e -> {
            player.equip(gearTarget, Gear.NONE);
            refresh();
        });

        JPanel top = new JPanel();
        top.setBackground(BG);
        top.add(label("Equip on:", 14));
        top.add(picker);
        top.add(label("Wearing: " + gearTarget.getGear().label, 14));
        top.add(remove);

        JPanel grid = new JPanel(new GridLayout(2, 3, 8, 8));
        grid.setBackground(BG);
        for (Gear g : Gear.values()) {
            if (g == Gear.NONE || player.getGearCount(g) == 0) continue;
            int free = player.getFreeGear(g);

            JButton card = button("<html><center><b>" + g.label + "</b><br>"
                    + g.rarity + "<br>+" + g.boost + "% HP/ATK<br>Owned "
                    + player.getGearCount(g) + " | Free " + free
                    + "</center></html>", BOX);
            card.setBorder(BorderFactory.createLineBorder(g.rarity.color, 3));
            card.setEnabled(free > 0 && gearTarget.getGear() != g);
            card.addActionListener(e -> {
                if (player.equip(gearTarget, g)) refresh();
            });
            grid.add(card);
        }

        JPanel page = new JPanel(new BorderLayout(0, 8));
        page.setBackground(BG);
        page.add(top, BorderLayout.NORTH);
        if (grid.getComponentCount() == 0) {
            page.removeAll(); // hide the hero picker too
            page.add(label("No gears yet. Win raids to get some!", 16),
                    BorderLayout.CENTER);
        } else {
            page.add(grid, BorderLayout.CENTER);
        }
        return page;
    }
}