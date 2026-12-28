package ui;

import data.PlayerData;
import data.RaidMode;
import java.awt.*;
import java.util.function.Consumer;
import javax.swing.*;

public class RaidPanel extends JPanel {
    private final PlayerData player;
    private final Consumer<RaidMode> onStart;

    public RaidPanel(PlayerData player, Consumer<RaidMode> onStart) {
        this.player = player;
        this.onStart = onStart;
        setLayout(new GridLayout(7, 1, 0, 6));
        setBackground(new Color(40, 32, 80));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 175, 55), 3),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
    }

    // rebuilt on every open, so locks match your current PWR
    public void refresh() {
        removeAll();
        int power = player.getTeamPower();

        add(label("RAIDS  |  Your PWR: " + power, new Color(255, 210, 80), 17));
        add(label("Oni Warlord", Color.WHITE, 15));

        for (RaidMode mode : RaidMode.values()) {
            boolean open = power >= mode.requiredPower;
            JButton b = button(mode.label + "  -  PWR " + mode.requiredPower
                    + "  -  " + mode.minGems + "-" + mode.maxGems + " gems"
                    + (open ? "" : "  (LOCKED)"),
                    open ? new Color(55, 130, 210) : new Color(80, 75, 105));
            b.setEnabled(open);
            b.addActionListener(e -> {
                b.setText("Raid battle comes in the next step");
                onStart.accept(mode);
            });
            add(b);
        }

        JButton second = button("Second boss - Coming soon", new Color(80, 75, 105));
        second.setEnabled(false);
        add(second);

        JButton close = button("Close", new Color(190, 50, 60));
        close.addActionListener(e -> setVisible(false));
        add(close);

        revalidate();
        repaint();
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