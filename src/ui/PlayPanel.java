package ui;

import java.awt.*;
import javax.swing.*;

import ui.Border.PixelBorder;

public class PlayPanel extends JPanel {
    public PlayPanel(Runnable openRaids) {
        setLayout(new GridLayout(4, 1, 0, 8));
        setBackground(new Color(40, 32, 80));
        setBorder(BorderFactory.createCompoundBorder(
                new PixelBorder(new Color(79, 224, 200)), // teal
                BorderFactory.createEmptyBorder(2, 2, 4, 2)));

        JLabel title = new JLabel("SELECT MODE", SwingConstants.CENTER);
        title.setForeground(new Color(255, 210, 80));
        title.setFont(util.GameFont.of(Font.BOLD, 20));

        // small red X at the top right
        JButton close = button("X", new Color(190, 50, 60));
        close.setPreferredSize(new Dimension(36, 32));
        close.setMargin(new Insets(0, 0, 0, 0));
        close.addActionListener(e -> setVisible(false));

        JPanel corner = new JPanel(new BorderLayout());
        corner.setOpaque(false);
        corner.add(close, BorderLayout.NORTH);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Box.createHorizontalStrut(36), BorderLayout.WEST); // keeps title centered
        header.add(title, BorderLayout.CENTER);
        header.add(corner, BorderLayout.EAST);
        add(header);

        // Infinite is already running, so it just closes the menu
        JButton infinite = button("INFINITE", new Color(55, 130, 210));
        infinite.addActionListener(e -> setVisible(false));
        add(infinite);

        JButton story = button("STORY - Coming soon", new Color(80, 75, 105));
        story.setEnabled(false);
        add(story);

        JButton raids = button("RAIDS", new Color(200, 65, 60));
        raids.addActionListener(e -> {
            setVisible(false);
            openRaids.run();
        });
        add(raids);
        Theme.animate(this);
    }

    private JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(util.GameFont.of(Font.BOLD, 14));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setFocusPainted(false);
        return b;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Theme.paint(g, getWidth(), getHeight(), new Color(20, 95, 100),
                new Color(20, 30, 70), new Color(130, 255, 230, 140), Theme.rise());
    }
}