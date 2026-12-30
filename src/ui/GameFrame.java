package ui;

import data.PlayerData;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.Timer;
import system.SaveManager;

public class GameFrame extends JFrame {
    public GameFrame() {
        setTitle("Pixel Legends");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        PlayerData player = new PlayerData();
        SaveManager.load(player);

        // save when the window closes
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                SaveManager.save(player);
            }
        });

        // autosave every 30 seconds
        new Timer(30_000, e -> SaveManager.save(player)).start();

        BattlePanel panel = new BattlePanel(player);
        add(panel);
        pack();
        setLocationRelativeTo(null);
        setBackground(java.awt.Color.BLACK);
        getContentPane().setBackground(java.awt.Color.BLACK);

        // draw one hidden frame first, so images and effects load before the window shows
        java.awt.image.BufferedImage warmUp = new java.awt.image.BufferedImage(
                panel.getWidth(), panel.getHeight(), java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = warmUp.createGraphics();
        panel.paint(g);
        g.dispose();

        setVisible(true);
    }
}