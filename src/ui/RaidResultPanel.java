package ui;

import data.Gear;
import java.awt.*;
import javax.swing.*;
import system.BattleManager;

public class RaidResultPanel extends JPanel {
    private final Runnable again, exit;

    public RaidResultPanel(Runnable again, Runnable exit) {
        this.again = again;
        this.exit = exit;
        setLayout(new GridLayout(5, 1, 0, 6));
        setBackground(new Color(40, 32, 80));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 175, 55), 3),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));
        setVisible(false);
    }

    public void open(BattleManager battle) {
        removeAll();
        boolean win = battle.getRaidResult().equals("VICTORY");

        add(label(win ? "RAID CLEARED!" : "RAID FAILED",
                win ? new Color(255, 210, 80) : Color.RED, 22));
        add(label("Oni Warlord - " + battle.getRaid().label, Color.WHITE, 14));

        if (win) {
            add(label("+" + battle.getRewardGems() + " Gems  |  +"
                    + battle.getRewardOre() + " Spirit Ore", Color.CYAN, 14));

            Gear gear = battle.getRewardGear();
            JLabel drop = label(gear.label + "  |  " + gear.rarity + "  |  +"
                    + gear.boost + "%", Color.WHITE, 13);
            drop.setBorder(BorderFactory.createLineBorder(gear.rarity.color, 3));
            add(drop);
        } else {
            add(label("Your team was defeated.", Color.WHITE, 14));
            add(label("Upgrade or equip gear.", Color.LIGHT_GRAY, 13));
        }

        JPanel buttons = new JPanel(new GridLayout(1, 2, 8, 0));
        buttons.setOpaque(false);
        buttons.add(button(win ? "Raid Again" : "Retry",
                new Color(55, 130, 210), again));
        buttons.add(button(win ? "Claim" : "Leave",
                new Color(190, 50, 60), exit));
        add(buttons);

        setVisible(true);
        revalidate();
        repaint();
    }

    private JLabel label(String text, Color color, int size) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setForeground(color);
        l.setFont(new Font("Arial", Font.BOLD, size));
        return l;
    }

    private JButton button(String text, Color color, Runnable action) {
        JButton b = new JButton(text);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.addActionListener(e -> action.run());
        return b;
    }
}