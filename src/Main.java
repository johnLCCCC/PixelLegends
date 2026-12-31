import javax.swing.SwingUtilities;

import ui.GameFrame;

public class Main {
    public static void main(String[] args) {
        util.GameFont.install();
        SwingUtilities.invokeLater(() -> new GameFrame());
    }
}