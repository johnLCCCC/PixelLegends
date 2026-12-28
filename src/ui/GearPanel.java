package ui;

import data.Gear;
import data.GearItem;
import data.PlayerData;
import entity.Hero;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import util.SpriteLoader;

public class GearPanel extends JPanel {
    private static final Color BG = new Color(40, 32, 80);
    private static final Color BOX = new Color(60, 50, 110);
    private static final Color BLUE = new Color(55, 130, 210);
    private static final Color PURPLE = new Color(125, 80, 200);

    private enum View { BAG, EQUIP , UPGRADE }

    private final PlayerData player;
    private final Runnable onChange;
    private final Map<Gear, Image> icons = new HashMap<>();
    private GearItem selected;
    private View view = View.BAG;
    private UpgradePanel upgrade;

    public GearPanel(PlayerData player, Runnable onChange) {
        this.player = player;
        this.onChange = onChange;
        setLayout(new BorderLayout(8, 0));
        setBackground(BG);
        upgrade = new UpgradePanel(player, onChange);
        refresh();
    }

    public void refresh() {
        removeAll();
        List<GearItem> items = player.getItems();

        if (items.isEmpty()) {
            add(label("No gears yet. Win raids to get some!", 16), BorderLayout.CENTER);
        } else {
            if (!items.contains(selected)) selected = items.get(0);

            String title = "BAG " + items.size() + "  |  Spirit Ore " + player.getOre();
            JComponent content;
            if (view == View.UPGRADE) {
                title = "UPGRADE " + selected.type.label;
                upgrade.open(selected);
                content = upgrade;
            } else {
                if (view == View.EQUIP) title = "EQUIP " + selected.type.label + " ON...";
                JPanel holder = new JPanel(new BorderLayout());
                holder.setBackground(BG);
                holder.add(view == View.BAG ? bag() : heroPicker(), BorderLayout.NORTH);
                JScrollPane scroll = new JScrollPane(holder);
                scroll.getVerticalScrollBar().setUnitIncrement(16);
                scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
                scroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0)); // thinner
                scroll.setBorder(null);
                content = scroll;
            }

            JPanel left = new JPanel(new BorderLayout(0, 4));
            left.setBackground(BG);
            left.add(label(title, 13), BorderLayout.NORTH);
            left.add(content, BorderLayout.CENTER);

            add(left, BorderLayout.CENTER);
            add(info(), BorderLayout.EAST);
        }
        Theme.seeThrough(this);
        revalidate();
        repaint();
    }

    // one square card per item, rarest first
    private JPanel bag() {
        List<GearItem> sorted = new ArrayList<>(player.getItems());
        sorted.sort((a, b) -> b.type.compareTo(a.type));

        JPanel grid = new JPanel(new GridLayout(0, 5, 5, 5));
        grid.setBackground(BG);
        for (GearItem item : sorted) grid.add(gearCard(item));

        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
        wrap.setBackground(BG);
        wrap.add(grid);
        return wrap;
    }

    private JButton gearCard(GearItem item) {
        JButton card = button("", BOX);
        card.setLayout(null);
        card.setPreferredSize(new Dimension(72, 72));
        card.setToolTipText(item.type.label);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(item == selected ? Color.WHITE : BG, 2),
                BorderFactory.createLineBorder(item.type.rarity.color, 3)));
        card.addActionListener(e -> {
            selected = item;
            refresh();
        });

        // face box is added first so it sits on top of the icon
        Hero wearer = player.wearerOf(item);
        if (wearer != null) card.add(wearerBox(wearer));

        JLabel tier = label(item.getTier().toString(), 11);
        tier.setForeground(item.getTier().color);
        tier.setBounds(42, 5, 26, 12); // top right
        card.add(tier);

        if (item.getLevel() > 0) {
            JLabel level = label("+" + item.getLevel(), 11);
            level.setBounds(42, 54, 26, 12); // bottom right
            card.add(level);
        }

        ImageIcon icon = gearIcon(item.type, 52);
        JLabel picture = icon != null ? new JLabel(icon)
                : label("<html><center>" + item.type.label + "</center></html>", 9);
        picture.setBounds(10, 8, 52, 52);
        card.add(picture);
        return card;
    }

    private JLabel wearerBox(Hero h) {
        JLabel box = new JLabel("", SwingConstants.CENTER);
        box.setOpaque(true);
        box.setBackground(BG);
        box.setBorder(BorderFactory.createLineBorder(h.getRarity().color, 2));

        ImageIcon icon = face(h, 24);
        if (icon != null) {
            box.setIcon(icon);
        } else {
            box.setForeground(Color.WHITE);
            box.setText(h.getName().substring(0, 1));
        }
        box.setBounds(5, 39, 28, 28); // bottom left
        return box;
    }

    private JPanel heroPicker() {
        JPanel grid = new JPanel(new GridLayout(0, 2, 6, 6));
        grid.setBackground(BG);
        for (Hero h : player.getHeroes()) {
            JPanel slots = new JPanel(new GridLayout(1, 2, 4, 0));
            slots.setOpaque(false);
            slots.add(slot(h, 0));
            slots.add(slot(h, 1));

            String team = player.getTeam().contains(h) ? "  (IN TEAM)" : "";
            JPanel card = new JPanel(new BorderLayout(4, 2));
            card.setBackground(BOX);
            card.setBorder(BorderFactory.createLineBorder(h.getRarity().color, 2));
            card.add(new JLabel(face(h, 44)), BorderLayout.WEST);
            card.add(label(h.getName() + team, 11), BorderLayout.NORTH);
            card.add(slots, BorderLayout.CENTER);
            card.setPreferredSize(new Dimension(190, 70));
            grid.add(card);
        }
        return grid;
    }

    private JButton slot(Hero h, int slot) {
        GearItem worn = h.getItem(slot);
        String text = worn == null ? (slot == 0 ? "Left" : "Right") : worn.type.label;
        JButton b = button("<html><center>" + text + "</center></html>", BG);
        b.setFont(new Font("Arial", Font.BOLD, 9));
        b.setBorder(BorderFactory.createLineBorder(
                worn == null ? Color.GRAY : worn.type.rarity.color, 2));

        // can't wear two of the same type
        GearItem other = h.getItem(1 - slot);
        boolean sameType = other != null && other != selected
                && other.type == selected.type;
        b.setEnabled(!sameType && worn != selected);
        b.addActionListener(e -> {
            if (player.equip(h, slot, selected)) {
                view = View.BAG;
                onChange.run();
            }
        });
        return b;
    }

    private JPanel info() {
        Hero wearer = player.wearerOf(selected);

        JLabel text = label("<html><center><h3>" + selected.type.label + "</h3>"
                + selected.type.rarity + "<br>Tier " + selected.getTier()
                + "  |  +" + selected.getLevel() + "<br>+" + selected.boost()
                + "% HP and ATK<br><br>"
                + (wearer == null ? "Not equipped" : "Worn by " + wearer.getName())
                + "</center></html>", 12);
        text.setIcon(gearIcon(selected.type, 96));
        text.setHorizontalTextPosition(SwingConstants.CENTER);
        text.setVerticalTextPosition(SwingConstants.BOTTOM);
        text.setBorder(BorderFactory.createLineBorder(selected.type.rarity.color, 3));

        JButton equip = button(view == View.EQUIP ? "BACK" : "EQUIP", BLUE);
        equip.addActionListener(e -> {
            view = view == View.EQUIP ? View.BAG : View.EQUIP;
            refresh();
        });

        JButton unequip = button("UNEQUIP", PURPLE);
        unequip.setEnabled(wearer != null);
        unequip.addActionListener(e -> {
            player.unequip(selected);
            view = View.BAG;
            onChange.run();
        });

        JButton up = button(view == View.UPGRADE ? "BACK" : "UPGRADE", new Color(215, 165, 40));
        up.addActionListener(e -> {
            view = view == View.UPGRADE ? View.BAG : View.UPGRADE;
            refresh();
        });

        JButton salvage = button("SALVAGE", new Color(190, 50, 60));
        salvage.setEnabled(wearer == null); // unequip it first
        salvage.addActionListener(e -> {
            if (salvage.getText().equals("SALVAGE")) {
                int ore = selected.type.salvageOre + selected.getOreSpent() / 2;
                salvage.setFont(new Font("Arial", Font.BOLD, 9));
                salvage.setText("<html><center>CONFIRM<br>+" + selected.type.salvageGems
                        + "g +" + ore + " ore</center></html>");
                return;
            }
            if (player.salvage(selected)) {
                view = View.BAG;
                onChange.run();
            }
        });

        JPanel buttons = new JPanel(new GridLayout(2, 2, 6, 6));
        buttons.setOpaque(false);
        buttons.setPreferredSize(new Dimension(0, 82));
        buttons.add(equip);
        buttons.add(unequip);
        buttons.add(up);
        buttons.add(salvage);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(BG);
        panel.setPreferredSize(new Dimension(190, 0));
        panel.add(text, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    // returns null if there is no PNG for this gear yet
    private ImageIcon gearIcon(Gear gear, int size) {
        if (!icons.containsKey(gear)) {
            String path = "assets/gear/" + gear.name() + ".png";
            icons.put(gear, new File(path).exists() ? SpriteLoader.load(path) : null);
        }
        Image img = icons.get(gear);
        if (img == null) return null;
        return new ImageIcon(img.getScaledInstance(size, size, Image.SCALE_REPLICATE));
    }

    private ImageIcon face(Hero h, int size) {
        Image img = SpriteLoader.load(h.getSpriteFolder() + h.getName() + ".png");
        if (img == null) return null;

        int w = img.getWidth(null);
        int side = Math.min(w, img.getHeight(null) * 6 / 10);
        int sx = (w - side) / 2;
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(img, 0, 0, size, size, sx, 0, sx + side, side, null);
        g.dispose();
        return new ImageIcon(out);
    }

    private static JLabel label(String s, int size) {
        JLabel l = new JLabel(s, SwingConstants.CENTER);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("Arial", Font.BOLD, size));
        return l;
    }

    private static JButton button(String s, Color color) {
        JButton b = new JButton(s);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setFocusPainted(false);
        return b;
    }
}