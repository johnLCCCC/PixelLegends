package ui;

import data.Gear;
import java.awt.*;
import javax.swing.*;
import system.BattleManager;
import ui.Border.PixelBorder;

public class RaidResultPanel extends JPanel {
    private final Runnable again, exit;
    private final JLabel countdownText = label("", Color.LIGHT_GRAY, 12);
    private final Timer countdown = new Timer(1000, e -> tick());
    private int seconds;
    private boolean win;

    public RaidResultPanel(Runnable again, Runnable exit) {
        this.again = again;
        this.exit = exit;
        setLayout(new GridLayout(0, 1, 0, 6));
        setBackground(new Color(40, 32, 80));
        setBorder(BorderFactory.createCompoundBorder(
                new PixelBorder(new Color(255, 240, 168)), // pale gold
                BorderFactory.createEmptyBorder(0, 0, 5, 10)));
        setVisible(false);
    }

    public void open(BattleManager battle) {
        removeAll();
        win = battle.getRaidResult().equals("VICTORY");

        JButton close = button("X", new Color(190, 50, 60), exit);
        close.setPreferredSize(new Dimension(36, 32));
        close.setMargin(new Insets(0, 0, 0, 0));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Box.createHorizontalStrut(36), BorderLayout.WEST); // keeps title centered
        header.add(label(win ? "RAID CLEARED!" : "RAID FAILED",
                win ? new Color(255, 210, 80) : Color.RED, 20), BorderLayout.CENTER);
        header.add(close, BorderLayout.EAST);
        add(header);
        add(label(battle.getRaidBoss().label + " - " + battle.getRaid().label, Color.WHITE, 14));

        if (win) {
            add(label("+" + battle.getRewardGems() + " Gems  |  +"
                    + battle.getRewardOre() + " Spirit Ore", Color.CYAN, 14));

            Gear gear = battle.getRewardGear();
            JLabel drop = label(gear.label + "  |  " + gear.rarity + "  |  +"
                    + gear.boost + "%", Color.WHITE, 13);
            drop.setBorder(BorderFactory.createLineBorder(gear.rarity.color, 3));
            add(drop);

            add(button("Raid Again", new Color(55, 130, 210), again));

            seconds = 5;
            countdownText.setText("Returning in " + seconds + "s");
            add(countdownText);
            countdown.restart();
        } else {
            add(label("Your team was defeated.", Color.WHITE, 14));
            add(label("Upgrade or equip gear.", Color.LIGHT_GRAY, 13));

            JPanel buttons = new JPanel(new GridLayout(1, 2, 8, 0));
            buttons.setOpaque(false);
            buttons.add(button("Retry", new Color(55, 130, 210), again));
            buttons.add(button("Leave", new Color(190, 50, 60), exit));
            add(buttons);
        }

        setVisible(true);
        revalidate();
        repaint();
    }

    private void tick() {
        if (!isVisible()) { // already closed another way
            countdown.stop();
            return;
        }
        seconds--;
        if (seconds <= 0) {
            countdown.stop();
            exit.run();
        } else {
            countdownText.setText("Returning in " + seconds + "s");
        }
    }

    private JLabel label(String text, Color color, int size) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setForeground(color);
        l.setFont(util.GameFont.of(Font.BOLD, size));
        return l;
    }

    private JButton button(String text, Color color, Runnable action) {
        JButton b = new JButton(text);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.addActionListener(e -> {
            countdown.stop();
            action.run();
        });
        return b;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (win) {
            Theme.paint(g, getWidth(), getHeight(), new Color(120, 85, 25),
                    new Color(55, 25, 90), new Color(255, 215, 90, 170), 0);
        } else {
            Theme.paint(g, getWidth(), getHeight(), new Color(60, 60, 70),
                    new Color(75, 15, 20), null, 0);
        }
    }
}