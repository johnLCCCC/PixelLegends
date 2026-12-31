package ui;

import data.HeroPool;
import data.PlayerData;
import data.Rarity;
import entity.Hero;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.*;
import system.SummonSystem;
import ui.Border.DivineBorder;
import ui.Border.PixelBorder;
import ui.Border.RoundedBorder;
import ui.Border.SecretBorder;
import util.SpriteLoader;

public class SummonPanel extends JPanel {
    private static final Color BG = new Color(40, 32, 80);
    private static final Color GOLD = new Color(255, 210, 80);

    private final PlayerData player;
    private final Map<String, Image> sprites = new HashMap<>();
    private final JLabel gems = text("", 14, Color.CYAN);
    private final CardLayout cards = new CardLayout();
    private final JPanel center = new JPanel(cards);
    private final JPanel results = new JPanel(new GridBagLayout());
    private final JPanel pool = new JPanel();
    private final JScrollPane poolScroll = new JScrollPane(pool);
    private final JButton one = button("x1 - " + SummonSystem.COST, new Color(215, 165, 40));
    private final JButton ten = button("x10 - " + SummonSystem.COST * 10, new Color(215, 120, 30));
    private final JButton fifty = button("x50 - " + SummonSystem.COST * 50, new Color(190, 70, 50));
    private final JButton show = button("Pool", new Color(55, 130, 210));
    private final Timer clearTimer = new Timer(4000, e -> showBanner());
    private boolean bannerShown = true;
    private int featured = 0;
    private final SummonCutscene cutscene = new SummonCutscene();

    public SummonPanel(PlayerData player) {
        this.player = player;
        setLayout(new BorderLayout(0, 4));
        setBorder(new PixelBorder(new Color(176, 108, 255))); // purple
        clearTimer.setRepeats(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(5, 12, 0, 5));
        header.add(text("SUMMON", 20, GOLD), BorderLayout.WEST);

        results.setOpaque(false);
        pool.setLayout(new BoxLayout(pool, BoxLayout.Y_AXIS));
        pool.setBackground(BG);
        poolScroll.getVerticalScrollBar().setUnitIncrement(16);
        poolScroll.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0)); // hidden

        center.setOpaque(false);
        center.add(results, "results");
        center.add(poolScroll, "pool");

        one.addActionListener(e -> doSummon(1));
        ten.addActionListener(e -> doSummon(10));
        fifty.addActionListener(e -> doSummon(50));
        show.addActionListener(e -> {
            if (show.getText().equals("Pool")) {
                openPool();
            } else {
                showResults();
            }
        });

        JButton close = button("X", new Color(190, 50, 60));
        close.setPreferredSize(new Dimension(36, 32));
        close.setMargin(new Insets(0, 0, 0, 0));
        close.addActionListener(e -> {
            clearTimer.stop();
            showResults();
            showBanner();
            setVisible(false);
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(gems);
        right.add(Box.createHorizontalStrut(12)); // gap between gems and X
        right.add(close);
        header.add(right, BorderLayout.EAST);

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        for (JButton b : new JButton[]{one, ten, fifty, show}) buttons.add(b);

        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        showBanner();

        // rotates the featured heroes while the banner is on screen
        new Timer(3000, e -> {
            if (isShowing() && bannerShown) {
                featured++;
                showBanner();
            }
        }).start();
        Theme.animate(this);
        Theme.seeThrough(this);
    }

    // gradient background with stars
    @Override
    protected void paintComponent(Graphics g) {
        Theme.paint(g, getWidth(), getHeight(), new Color(70, 30, 110),
                new Color(20, 35, 80), new Color(255, 190, 255, 150), Theme.rise());
    }

    public void update() {
        gems.setText("Gems: " + player.getGems());
        one.setEnabled(player.getGems() >= SummonSystem.COST);
        ten.setEnabled(player.getGems() >= SummonSystem.COST * 10);
        fifty.setEnabled(player.getGems() >= SummonSystem.COST * 50);
    }

    private void showBanner() {
        bannerShown = true;
        List<String> mythics = HeroPool.names(Rarity.MYTHIC);

        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        row.setOpaque(false);
        for (int i = 0; i < 3; i++) {
            Hero h = HeroPool.create(mythics.get((featured + i) % mythics.size()));
            row.add(bigCard(h, h.getName(),
                    "<font face='Dialog'>" + "\u2605".repeat(h.getRarity().stars) + "</font>"));
        }

        JPanel banner = new JPanel(new BorderLayout(0, 10));
        banner.setOpaque(false);
        banner.add(text("FEATURED MYTHICS", 18, Rarity.MYTHIC.color), BorderLayout.NORTH);
        banner.add(row, BorderLayout.CENTER);
        banner.add(text("Divine " + SummonSystem.rate(Rarity.DIVINE) + "%  | Secret " + SummonSystem.rate(Rarity.SECRET) + "%   |   Mythic " + SummonSystem.rate(Rarity.MYTHIC) + "%   |   Legendary "
                + SummonSystem.rate(Rarity.LEGENDARY) + "%", 13, Color.WHITE),
                BorderLayout.SOUTH);
        setContent(banner);
    }

    private void doSummon(int count) {
        if (cutscene.isShowing()) return;
        if (player.getGems() < SummonSystem.COST * count) return;
        bannerShown = false;

        // group repeats by hero name
        Map<String, Hero> heroes = new HashMap<>();
        Map<String, Integer> times = new HashMap<>();
        Map<String, Integer> refunds = new HashMap<>();
        Set<String> fresh = new HashSet<>();

        for (int i = 0; i < count; i++) {
            SummonSystem.Result r = SummonSystem.summon(player);
            String name = r.hero.getName();
            heroes.put(name, r.hero);
            times.merge(name, 1, Integer::sum);
            if (r.note.startsWith("NEW")) {
                fresh.add(name);
            } else {
                refunds.merge(name,
                        Integer.parseInt(r.note.replaceAll("\\D", "")), Integer::sum);
            }
        }

        // rarest first
        List<Hero> sorted = new ArrayList<>(heroes.values());
        sorted.sort((a, b) -> b.getRarity() != a.getRarity()
                ? b.getRarity().compareTo(a.getRarity())
                : a.getName().compareTo(b.getName()));

        JPanel grid = new JPanel(new GridLayout(0, Math.min(5, sorted.size()), 6, 4));
        grid.setOpaque(false);
        for (Hero h : sorted) {
            String name = h.getName();
            String title = times.get(name) > 1 ? name + " x" + times.get(name) : name;
            String note = fresh.contains(name) ? "NEW!" : "+" + refunds.get(name) + " gems";
            grid.add(count == 1 ? bigCard(h, title, note) : smallCard(h, title, note));
        }
        setContent(grid);
        showResults();
        update();

        clearTimer.setInitialDelay(count == 1 ? 4000 : count == 10 ? 7000 : 15000);
        clearTimer.restart();

        // one cutscene per top rarity: Mythic, then Secret, then Divine
        Map<String, Integer> mythics = new LinkedHashMap<>();
        Map<String, Integer> secrets = new LinkedHashMap<>();
        Map<String, Integer> divines = new LinkedHashMap<>();
        for (Hero h : sorted) {
            String name = h.getName();
            if (h.getRarity() == Rarity.MYTHIC) mythics.put(name, times.get(name));
            if (h.getRarity() == Rarity.SECRET) secrets.put(name, times.get(name));
            if (h.getRarity() == Rarity.DIVINE) divines.put(name, times.get(name));
        }

        Runnable last = () -> {
            if (divines.isEmpty()) clearTimer.restart();
            else playCutscene(divines, Rarity.DIVINE, clearTimer::restart);
        };
        Runnable next = () -> {
            if (secrets.isEmpty()) last.run();
            else playCutscene(secrets, Rarity.SECRET, last);
        };
        if (mythics.isEmpty()) next.run();
        else playCutscene(mythics, Rarity.MYTHIC, next);
    }

    // shown on the glass pane, so it covers the whole window
    private void playCutscene(Map<String, Integer> heroes, Rarity rarity, Runnable after) {
        JRootPane root = SwingUtilities.getRootPane(this);
        if (root == null) return;
        clearTimer.stop(); // results stay until the cutscene ends
        root.setGlassPane(cutscene);
        cutscene.play(heroes, rarity, after);
    }

    private void setContent(JComponent content) {
        results.removeAll();
        results.add(content);
        results.revalidate();
        results.repaint();
        repaint();
    }

    private JLabel bigCard(Hero h, String title, String note) {
        JLabel card = card(
                "<html><center>" + title + "<br>" + note + "</center></html>",
                faceIcon(h.getName(), 120, false),
                13,
                h.getRarity().color,
                h.getRarity() == Rarity.DIVINE
        );

        card.setPreferredSize(new Dimension(160, 190));
        return card;
    }

    private JLabel smallCard(Hero h, String title, String note) {
        JLabel card = card(
                "<html><center>" + title + "<br>" + note + "</center></html>",
                faceIcon(h.getName(), 30, false),
                10,
                h.getRarity().color,
                h.getRarity() == Rarity.DIVINE
        );

        card.setIconTextGap(1);
        card.setPreferredSize(new Dimension(98, 62));
        return card;
    }

    private JLabel card(String title, ImageIcon icon, int size,
                        Color border, boolean divine) {

        JLabel card = text(title, size, Color.WHITE);
        card.setIcon(icon);
        card.setOpaque(false);
        card.setHorizontalTextPosition(SwingConstants.CENTER);
        card.setVerticalTextPosition(SwingConstants.BOTTOM);

        if (divine) {
            card.setBorder(new DivineBorder(card));
        } else {
            card.setBorder(new RoundedBorder(border, 3, 15));
        }

        return card;
    }

    private void openPool() {
        clearTimer.stop();
        fillPool();
        cards.show(center, "pool");
        show.setText("Back");
        SwingUtilities.invokeLater(() -> poolScroll.getVerticalScrollBar().setValue(0));
    }

    private void showResults() {
        cards.show(center, "results");
        show.setText("Pool");
        if (!bannerShown) clearTimer.restart();
    }

    private void fillPool() {
        pool.removeAll();
        Rarity[] order = {Rarity.DIVINE, Rarity.SECRET, Rarity.MYTHIC, Rarity.LEGENDARY, Rarity.EPIC, Rarity.RARE};

        for (Rarity r : order) {
            JLabel title = text(r + "  " + SummonSystem.rate(r) + "%", 15, r.color);
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            pool.add(Box.createVerticalStrut(8));
            pool.add(title);

            JPanel grid = new JPanel(new GridLayout(0, 6, 6, 6));
            grid.setBackground(BG);
            for (String name : HeroPool.names(r)) {
                boolean owned = player.find(name) != null;
                JLabel item = card(
                    owned ? "<html>" + name + " <font face='Dialog'>\u2713</font></html>" : name,
                    faceIcon(name, 64, !owned),
                    11,
                    r.color,
                    r == Rarity.DIVINE
                );

                if (r == Rarity.SECRET) {
                    item.setBorder(new SecretBorder(item));
                }
                if (!owned) item.setForeground(Color.GRAY);
                item.setPreferredSize(new Dimension(92, 92));
                grid.add(item);
            }

            JPanel wrap = new JPanel();
            wrap.setBackground(BG);
            wrap.add(grid);
            pool.add(wrap);
        }
        pool.revalidate();
        pool.repaint();
    }

    // cropped face; darkened if not owned, first letter if there's no PNG
    private ImageIcon faceIcon(String name, int size, boolean dim) {
        if (!sprites.containsKey(name)) {
            String path = "assets/heroes/" + name + ".png";
            sprites.put(name, new File(path).exists() ? SpriteLoader.load(path) : null);
        }
        Image img = sprites.get(name);

        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        if (img != null) {
            int w = img.getWidth(null);
            int side = Math.min(w, img.getHeight(null) * 6 / 10);
            int sx = (w - side) / 2;
            g.drawImage(img, 0, 0, size, size, sx, 0, sx + side, side, null);
        } else {
            g.setColor(Color.WHITE);
            g.setFont(util.GameFont.of(Font.BOLD, size / 2));
            g.drawString(name.substring(0, 1), size / 3, size * 2 / 3);
        }
        if (dim) {
            g.setComposite(AlphaComposite.SrcAtop); // only darkens the drawn pixels
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRect(0, 0, size, size);
        }
        g.dispose();
        return new ImageIcon(out);
    }

    private static JLabel text(String s, int size, Color color) {
        JLabel l = new JLabel(s, SwingConstants.CENTER);
        l.setForeground(color);
        l.setFont(util.GameFont.of(Font.BOLD, size));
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
}