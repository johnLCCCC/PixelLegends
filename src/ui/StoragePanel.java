package ui;

import data.PlayerData;
import data.Rarity;
import entity.Hero;
import ui.Border.DivineBorder;
import ui.Border.PixelBorder;
import ui.Border.RoundedBorder;
import ui.Border.SecretBorder;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import util.SpriteLoader;
import data.Rarity;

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
    private GearPanel gearPanel;

    public StoragePanel(PlayerData player, Runnable goBack) {
        this.player = player;
        setLayout(new BorderLayout(8, 8));
        setBackground(BG);
        setBorder(BorderFactory.createCompoundBorder(
                new PixelBorder(new Color(106, 168, 255)), // blue
                BorderFactory.createEmptyBorder(6, 6, 6, 6))); // space inside the frame

        CardLayout cards = new CardLayout();
        JPanel pages = new JPanel(cards);
        pages.setOpaque(false);
        holder.setOpaque(false);
        holder.add(heroesPage());
        pages.add(holder, "Heroes");
        pages.add(label("No pets yet", 18), "Pets");
        gearPanel = new GearPanel(player, this::refresh);
        pages.add(gearPanel, "Gears");

        JPanel tabs = new JPanel(new GridLayout(1, 3, 8, 0));
        tabs.setOpaque(false);
        for (String name : new String[]{"Heroes", "Pets", "Gears"}) {
            JButton tab = button(name, BLUE);
            tab.addActionListener(e -> cards.show(pages, name));
            tabs.add(tab);
        }

        JButton close = button("X", new Color(190, 50, 60));
        close.setPreferredSize(new Dimension(36, 32));
        close.setMargin(new Insets(0, 0, 0, 0));
        close.addActionListener(e -> goBack.run());

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        header.add(tabs, BorderLayout.CENTER);
        header.add(close, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        add(pages, BorderLayout.CENTER);
        Theme.animate(this);
        Theme.seeThrough(this);
    }

    public void refresh() {
        Hero keep = selected;
        holder.removeAll();
        holder.add(heroesPage());
        showHero(keep);
        holder.revalidate();
        holder.repaint();
        gearPanel.refresh();
        Theme.seeThrough(this);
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

        java.util.List<Hero> sorted = new java.util.ArrayList<>(player.getHeroes());
        sorted.sort((a, b) -> b.getRarity().compareTo(a.getRarity()));

        JPanel grid = new JPanel(new GridLayout(0, 5, 5, 5)); // 5 per row
        grid.setOpaque(false);
        for (Hero h : sorted) {
            JButton card = heroCard(h, 36);
            card.setText("<html><center>" + h.getName() + "<br>Lv." + h.getLevel()
                    + "</center></html>");
            card.setFont(util.GameFont.of(Font.BOLD, 9));
            card.setIconTextGap(1);
            card.setPreferredSize(new Dimension(72, 72)); // same as gear cards
            grid.add(card);
        }

        // FlowLayout stops the cards from stretching
        JPanel gridHolder = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
        gridHolder.setOpaque(false);
        gridHolder.add(grid);

        JPanel left = new JPanel(new BorderLayout(0, 8));
        left.setOpaque(false);
        left.add(team, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(gridHolder);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0)); // hidden
        scroll.getVerticalScrollBar().setUnitIncrement(16); // smoother scrolling
        left.add(scroll, BorderLayout.CENTER);

        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setBackground(BG); // Changed from BOX to match GearPanel's info box shade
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
        card.setContentAreaFilled(false);
        card.setOpaque(false);
        card.setBorderPainted(false);

        if (h.getRarity() == Rarity.DIVINE) {
            card.setBorder(new DivineBorder(card));

        } else if (h.getRarity() == Rarity.SECRET) {
            card.setBorder(new SecretBorder(card));

        } else {
            card.setBorder(new RoundedBorder(
                    h.getRarity().color, 3, 15
            ));
        }

        card.setBorderPainted(true);

        card.addActionListener(e -> showHero(h));
        return card;
    }

    private void showHero(Hero h) {
        selected = h;
        details.removeAll();
        details.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(h.getRarity().color, 3),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        JLabel portrait = label("", 12);
        portrait.setIcon(icon(h, 70));

        JLabel stars = label("\u2605".repeat(h.getRarity().stars), 16);
        stars.setFont(new Font("Dialog", Font.BOLD, 16)); // game font has no star

        JComponent[] items = {
            label(h.getName(), 20),
            portrait,
            stars,
            label("Lv." + h.getLevel() + "  " + h.getRole(), 14),
            label(h.getElement() + " | Gear " + h.getGearCount() + "/2", 13),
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
        l.setFont(util.GameFont.of(Font.BOLD, size));
        return l;
    }

    private JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setBorderPainted(true);
        b.setFocusPainted(false);
        return b;
    }
    @Override
    protected void paintComponent(Graphics g) {
        Theme.paint(g, getWidth(), getHeight(), new Color(55, 40, 120),
                new Color(15, 18, 50), new Color(170, 200, 255, 140), Theme.rise());
    }
}