package ui.Border;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.lang.ref.WeakReference;
import javax.swing.*;
import javax.swing.border.AbstractBorder;

public class DivineBorder extends AbstractBorder {

    private static float phase = 0f;
    private static final List<WeakReference<JComponent>> components =
            new ArrayList<>();

    static {
        Timer timer = new Timer(40, e -> {
            phase += 0.012f;
            if (phase >= 1f) phase -= 1f;

            components.removeIf(ref -> ref.get() == null);

            for (WeakReference<JComponent> ref : components) {
                JComponent component = ref.get();
                if (component != null) component.repaint();
            }
        });

        timer.start();
    }

    public DivineBorder(JComponent component) {
        components.add(new WeakReference<>(component));
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(5, 5, 5, 5);
    }

    @Override
    public void paintBorder(
            Component c, Graphics g, int x, int y, int width, int height) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        Color[] colors = new Color[7];

        for (int i = 0; i < colors.length; i++) {
            float hue = (phase + i / 7f) % 1f;
            colors[i] = Color.getHSBColor(hue, 1f, 1f);
        }

        float[] fractions = {
            0f, 0.16f, 0.33f, 0.50f, 0.66f, 0.83f, 1f
        };

        g2.setStroke(new BasicStroke(
                3f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        g2.setPaint(new LinearGradientPaint(
                x, y, x + width, y + height,
                fractions, colors
        ));

        g2.draw(new RoundRectangle2D.Float(
                x + 2, y + 2,
                width - 5, height - 5,
                14, 14
        ));

        g2.dispose();
    }
}