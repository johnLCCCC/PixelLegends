package ui;

import data.PlayerData;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import system.SaveManager;

public class GameFrame extends JFrame {
    public GameFrame() {
        setTitle("Pixel Legends");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        PlayerData player = new PlayerData();
        SaveManager.load(player);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                SaveManager.save(player);
            }
        });

        add(new BattlePanel(player));
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
}