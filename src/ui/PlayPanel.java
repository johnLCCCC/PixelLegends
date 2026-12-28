package ui;

import java.awt.*;
import javax.swing.*;

public class PlayPanel extends JPanel {
    public PlayPanel(Runnable openRaids) {
        setLayout(new GridLayout(5, 1, 0, 8));
        setBackground(new Color(40, 32, 80));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 175, 55), 3),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));

        JLabel title = new JLabel("SELECT MODE", SwingConstants.CENTER);
        title.setForeground(new Color(255, 210, 80));
        title.setFont(new Font("Arial", Font.BOLD, 20));
        add(title);

        // Infinite is already running, so it just closes the menu
        JButton infinite = button("INFINITE", new Color(55, 130, 210));
        infinite.addActionListener(e -> setVisible(false));
        add(infinite);

        add(locked("STORY - Coming soon"));
        JButton raids = button("RAIDS", new Color(200, 65, 60));
        raids.addActionListener(e -> {
            setVisible(false);
            openRaids.run();
        });
        add(raids);

        JButton close = button("Close", new Color(190, 50, 60));
        close.addActionListener(e -> setVisible(false));
        add(close);
    }

    private JButton locked(String text) {
        JButton b = button(text, new Color(80, 75, 105));
        b.setEnabled(false);
        return b;
    }

    private JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 14));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setFocusPainted(false);
        return b;
    }
}