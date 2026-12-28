package ui;

import data.HeroPool;
import data.PlayerData;
import data.Rarity;
import entity.Hero;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import system.SummonSystem;
import util.SpriteLoader;

public class SummonPanel extends JPanel {
    private static final Color BG = new Color(40, 32, 80);

    private final PlayerData player;
    private final JLabel gems = text("", 15, Color.WHITE);
    private final CardLayout cards = new CardLayout();
    private final JPanel center = new JPanel(cards);
    private final JPanel results = new JPanel();
    private final JPanel pool = new JPanel();
    private final JButton one = button("x1 - " + SummonSystem.COST, new Color(215, 165, 40));
    private final JButton ten = button("x10 - " + SummonSystem.COST * 10, new Color(215, 120, 30));
    private final JButton show = button("Pool", new Color(55, 130, 210));
    private final Timer clearTimer = new Timer(4000, e -> clearResults());
    private final JButton fifty = button("x50 - " + SummonSystem.COST * 50, new Color(190, 70, 50));

    public SummonPanel(PlayerData player) {
        this.player = player;
        setLayout(new BorderLayout(0, 4));
        setBackground(BG);
        setBorder(BorderFactory.createLineBorder(new Color(215, 175, 55), 3));

        results.setBackground(BG);
        results.add(text("Summon a hero!", 18, Color.WHITE));

        pool.setLayout(new BoxLayout(pool, BoxLayout.Y_AXIS));
        pool.setBackground(BG);
        JScrollPane scroll = new JScrollPane(pool);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        center.setOpaque(false);
        JScrollPane resultScroll = new JScrollPane(results);
        resultScroll.getVerticalScrollBar().setUnitIncrement(16);
        center.add(resultScroll, "results");
        center.add(scroll, "pool");

        one.addActionListener(e -> doSummon(1));
        ten.addActionListener(e -> doSummon(10));
        fifty.addActionListener(e -> doSummon(50));

        show.addActionListener(e -> {
            if (show.getText().equals("Pool")) {
                fillPool();
                cards.show(center, "pool");
                show.setText("Back");
            } else {
                showResults();
            }
        });
        
        JButton close = button("Close", new Color(190, 50, 60));
        close.addActionListener(e -> {
            showResults();
            setVisible(false);
        });

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        for (JButton b : new JButton[]{one, ten, fifty, show, close}) buttons.add(b);

        add(gems, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        clearTimer.setRepeats(false);
    }

    public void update() {
        gems.setText("Gems: " + player.getGems());
        one.setEnabled(player.getGems() >= SummonSystem.COST);
        ten.setEnabled(player.getGems() >= SummonSystem.COST * 10);
        fifty.setEnabled(player.getGems() >= SummonSystem.COST * 50);
    }

    private void doSummon(int count) {
        if (player.getGems() < SummonSystem.COST * count) return;

        // group repeats by hero name
        java.util.Map<String, Hero> heroes = new java.util.HashMap<>();
        java.util.Map<String, Integer> times = new java.util.HashMap<>();
        java.util.Map<String, Integer> refunds = new java.util.HashMap<>();
        java.util.Set<String> fresh = new java.util.HashSet<>();

        for (int i = 0; i < count; i++) {
            SummonSystem.Result r = SummonSystem.summon(player);
            String name = r.hero.getName();
            heroes.put(name, r.hero);
            times.merge(name, 1, Integer::sum);
            if (r.note.startsWith("NEW")) fresh.add(name);
            else refunds.merge(name,
                    Integer.parseInt(r.note.replaceAll("\\D", "")), Integer::sum);
        }

        // rarest first
        java.util.List<Hero> sorted = new java.util.ArrayList<>(heroes.values());
        sorted.sort((a, b) -> b.getRarity() != a.getRarity()
                ? b.getRarity().compareTo(a.getRarity())
                : a.getName().compareTo(b.getName()));

        results.removeAll();
        results.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 8));

        // always 5 per row; fewer than 5 cards stay centered
        int columns = Math.min(5, sorted.size());
        JPanel grid = new JPanel(new GridLayout(0, columns, 6, 4));
        grid.setOpaque(false);

        for (Hero h : sorted) {
            String name = h.getName();
            String title = times.get(name) > 1 ? name + " x" + times.get(name) : name;
            String note = fresh.contains(name) ? "NEW!" : "+" + refunds.get(name) + " gems";
            grid.add(resultCard(h, title, note));
        }
        results.add(grid);

        showResults();
        results.revalidate();
        results.repaint();
        update();
        clearTimer.setInitialDelay(count == 1 ? 4000 : count == 10 ? 7000 : 15000);
        clearTimer.restart();
    }

    private JLabel resultCard(Hero h, String title, String note) {
        JLabel card = text("<html><center>" + title + "<br>" + note
                + "</center></html>", 10, Color.WHITE);
        card.setIcon(faceIcon(h, 30));
        card.setIconTextGap(1);
        card.setHorizontalTextPosition(SwingConstants.CENTER);
        card.setVerticalTextPosition(SwingConstants.BOTTOM);
        card.setPreferredSize(new Dimension(98, 62));
        card.setBorder(BorderFactory.createLineBorder(h.getRarity().color, 2));
        return card;
    }

    private void fillPool() {
        pool.removeAll();
        Rarity[] order = {Rarity.MYTHIC, Rarity.LEGENDARY, Rarity.EPIC, Rarity.RARE};

        for (Rarity r : order) {
            java.util.List<String> names = HeroPool.names(r);
            String each = String.format("%.2f", (double) SummonSystem.rate(r) / names.size());

            JLabel title = text(r + "  " + SummonSystem.rate(r) + "%  (" + each
                    + "% each)", 14, r.color);
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            pool.add(Box.createVerticalStrut(6));
            pool.add(title);

            JPanel grid = new JPanel(new GridLayout(0, 5, 4, 4));
            grid.setBackground(BG);
            for (String name : names) {
                String owned = player.find(name) != null ? " \u2713" : "";
                JLabel item = text(name + owned, 12, Color.WHITE);
                item.setBorder(BorderFactory.createLineBorder(r.color, 2));
                item.setPreferredSize(new Dimension(95, 28));
                grid.add(item);
            }
            pool.add(grid);
        }
        pool.revalidate();
        pool.repaint();
    }

    private ImageIcon faceIcon(Hero h, int size) {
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

    private static JLabel text(String s, int size, Color color) {
        JLabel l = new JLabel(s, SwingConstants.CENTER);
        l.setForeground(color);
        l.setFont(new Font("SansSerif", Font.BOLD, size));
        return l;
    }

    private static JButton button(String s, Color color) {
        JButton b = new JButton(s);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setFocusPainted(false);
        return b;
    }

    private void showResults() {
        cards.show(center, "results");
        show.setText("Pool");
    }

    private void clearResults() {
        results.removeAll();
        results.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 50));
        results.add(text("Summon a hero!", 18, Color.WHITE));
        results.revalidate();
        results.repaint();
    }
}