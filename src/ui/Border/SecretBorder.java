
package ui.Border;

import java.awt.*;
import java.awt.geom.*;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.AbstractBorder;

public class SecretBorder extends AbstractBorder {

    private static float phase = 0f;

    private static final List<WeakReference<JComponent>> components =
            new ArrayList<>();

    static {
        Timer timer = new Timer(40, e -> {
            phase += 0.004f;

            if (phase >= 1f) {
                phase -= 1f;
            }

            components.removeIf(ref -> ref.get() == null);

            for (WeakReference<JComponent> ref : components) {
                JComponent component = ref.get();

                if (component != null) {
                    component.repaint();
                }
            }
        });

        timer.start();
    }

    public SecretBorder(JComponent component) {
        components.add(new WeakReference<>(component));
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(6, 6, 6, 6);
    }

    @Override
    public void paintBorder(
            Component c, Graphics g,
            int x, int y, int width, int height) {

        draw(g, x, y, width, height);
    }

    public static void draw(
            Graphics g, int x, int y,
            int width, int height) {

        if (width <= 10 || height <= 10) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY
        );

        RoundRectangle2D.Float shape =
                new RoundRectangle2D.Float(
                        x + 3, y + 3,
                        width - 7, height - 7,
                        14, 14
                );

        // 1. Restrained outer glow
        g2.setColor(new Color(190, 205, 225, 25));
        g2.setStroke(new BasicStroke(6f));
        g2.draw(shape);

        // 2. Dark metallic edge
        g2.setColor(new Color(75, 85, 105, 180));
        g2.setStroke(new BasicStroke(3.5f));
        g2.draw(shape);

        // 3. Permanent platinum base
        g2.setPaint(new LinearGradientPaint(
                x, y,
                x, y + height,
                new float[]{0f, 0.25f, 0.5f, 0.75f, 1f},
                new Color[]{
                    new Color(125, 135, 155),
                    new Color(225, 230, 240),
                    new Color(175, 185, 200),
                    new Color(245, 247, 255),
                    new Color(115, 125, 145)
                }
        ));

        g2.setStroke(new BasicStroke(2f));
        g2.draw(shape);

        // 4. Fine inner silver edge
        g2.setColor(new Color(255, 255, 255, 105));
        g2.setStroke(new BasicStroke(0.7f));
        g2.draw(new RoundRectangle2D.Float(
                x + 4, y + 4,
                width - 9, height - 9,
                12, 12
        ));

        // 5. Traveling perimeter reflection
        drawShimmer(g2, shape);

        g2.dispose();
    }

    private static void drawShimmer(
            Graphics2D g2, Shape shape) {

        List<Point2D.Float> points = new ArrayList<>();

        PathIterator iterator =
                new FlatteningPathIterator(
                        shape.getPathIterator(null),
                        0.5
                );

        float[] coords = new float[6];

        while (!iterator.isDone()) {
            int type = iterator.currentSegment(coords);

            if (type == PathIterator.SEG_MOVETO
                    || type == PathIterator.SEG_LINETO) {

                points.add(new Point2D.Float(
                        coords[0], coords[1]
                ));
            }

            iterator.next();
        }

        if (points.size() < 2) {
            return;
        }

        // Calculate perimeter distances
        double[] distances = new double[points.size() + 1];

        for (int i = 0; i < points.size(); i++) {
            Point2D.Float a = points.get(i);
            Point2D.Float b =
                    points.get((i + 1) % points.size());

            distances[i + 1] = distances[i]
                    + a.distance(b);
        }

        double perimeter = distances[points.size()];

        // Highlight length
        double length = perimeter * 0.12;

        double start = phase * perimeter - length / 2;

        Path2D.Float highlight = new Path2D.Float();

        // Follow the rounded rectangle perimeter
        int steps = 40;

        for (int i = 0; i <= steps; i++) {
            double distance =
                    start + length * i / steps;

            Point2D.Float point = pointAt(
                    points, distances, distance
            );

            if (i == 0) {
                highlight.moveTo(point.x, point.y);
            } else {
                highlight.lineTo(point.x, point.y);
            }
        }

        // Actual gradient endpoints
        Point2D.Float first = pointAt(
                points, distances, start
        );

        Point2D.Float last = pointAt(
                points, distances, start + length
        );

        // Soft reflection
        g2.setStroke(new BasicStroke(
                5f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        g2.setColor(new Color(220, 235, 255, 35));
        g2.draw(highlight);

        // Concentrated platinum-white highlight
        g2.setPaint(new LinearGradientPaint(
                first.x, first.y,
                last.x, last.y,
                new float[]{0f, 0.3f, 0.5f, 0.7f, 1f},
                new Color[]{
                    new Color(255, 255, 255, 0),
                    new Color(225, 240, 255, 90),
                    new Color(255, 255, 255, 255),
                    new Color(230, 240, 255, 90),
                    new Color(255, 255, 255, 0)
                }
        ));

        g2.setStroke(new BasicStroke(
                2.5f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        g2.draw(highlight);
    }

    private static Point2D.Float pointAt(
            List<Point2D.Float> points,
            double[] distances,
            double distance) {

        double perimeter = distances[points.size()];

        distance = ((distance % perimeter) + perimeter)
                % perimeter;

        for (int i = 0; i < points.size(); i++) {

            if (distance <= distances[i + 1]) {

                Point2D.Float a = points.get(i);
                Point2D.Float b =
                        points.get((i + 1) % points.size());

                double segmentLength =
                        distances[i + 1] - distances[i];

                double t = (distance - distances[i])
                        / segmentLength;

                return new Point2D.Float(
                        (float) (a.x + (b.x - a.x) * t),
                        (float) (a.y + (b.y - a.y) * t)
                );
            }
        }

        return points.get(0);
    }
}
