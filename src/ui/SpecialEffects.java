package ui;

import entity.Unit;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import util.SpriteLoader;

public class SpecialEffects {
    public static final int TOTAL = 48; // whole effect, in ticks
    public static final int HIT = 32;   // when the damage lands

    private static class Effect {
        Image sheet;
        Color first, second, main;
    }

    private static final Map<String, Effect> EFFECTS = new HashMap<>();

    static {
        add("Gojo", "gojo.png", new Color(255, 50, 80),
                new Color(40, 150, 255), new Color(200, 60, 255));
    }

    private static void add(String hero, String file, Color first, Color second, Color main) {
        Effect fx = new Effect();
        fx.sheet = SpriteLoader.load("assets/effects/" + file);
        fx.first = first;
        fx.second = second;
        fx.main = main;
        if (fx.sheet != null) EFFECTS.put(hero, fx);
    }

    public static boolean has(String hero) {
        return EFFECTS.containsKey(hero);
    }

    public static void draw(Graphics g, Unit caster, List<? extends Unit> enemies, int age) {
        if (caster == null || enemies.isEmpty()) return;
        Effect fx = EFFECTS.get(caster.getName());
        if (fx == null) return;

        // darken the battlefield so the effect stands out
        g.setColor(new Color(10, 0, 30, 110));
        g.fillRect(-10, 0, 720, 450);

        int x = caster.getX() + 80;
        int y = caster.getY() + 15;

        // frame:  red+blue, swirl, sphere, burst, full beam, fade
        int frame = age <= 10 ? 0 : age <= 20 ? 1 : age <= 28 ? 2
                : age < HIT ? 3 : age <= 42 ? 4 : 5;
        int sy = frame * 24;

        if (frame < 3) {
            // charging: colored squares get pulled into the orb
            for (int i = 0; i < 16; i++) {
                double angle = i * Math.PI / 8 + age * 0.05;
                int far = 70 - (age * 4 + i * 11) % 60;
                g.setColor(i % 2 == 0 ? fx.first : fx.second);
                g.fillRect(x + (int) (Math.cos(angle) * far),
                        y + (int) (Math.sin(angle) * far), 5, 5);
            }
            g.drawImage(fx.sheet, x - 30, y - 36, x + 66, y + 36, 0, sy, 32, sy + 24, null);
            return;
        }

        // aim at the middle of the enemies, then keep going past them
        int endX = 0, endY = 0;
        for (Unit e : enemies) {
            endX += e.getX() + 30;
            endY += e.getY() + 60 - e.getSpriteHeight() / 2;
        }
        endX /= enemies.size();
        endY /= enemies.size();
        int length = (int) Math.hypot(endX - x, endY - y) + 220;

        int half = (frame == 4 && age % 4 < 2) ? 44 : 36; // the full beam pulses
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.rotate(Math.atan2(endY - y, endX - x));
        g2.drawImage(fx.sheet, -30, -half, 30, half, 0, sy, 20, sy + 24, null);      // orb
        g2.drawImage(fx.sheet, 30, -half, length, half, 20, sy, 117, sy + 24, null); // beam
        g2.dispose();

        if (age < HIT) return;
        int t = age - HIT; // ticks since the hit

        // particles bursting out of each enemy
        for (Unit e : enemies) {
            int cx = e.getX() + 30;
            int cy = e.getY() + 60 - e.getSpriteHeight() / 2;
            int size = Math.max(2, 9 - t / 2); // shrinks over time
            for (int i = 0; i < 12; i++) {
                double angle = i * Math.PI / 6;
                int far = t * (i % 2 == 0 ? 6 : 4);
                g.setColor(i % 3 == 0 ? Color.WHITE : fx.main);
                g.fillRect(cx + (int) (Math.cos(angle) * far),
                        cy + (int) (Math.sin(angle) * far), size, size);
            }
        }

        // color flash: white first, then purple, fading out
        if (t < 8) {
            Color c = t < 2 ? Color.WHITE : fx.main;
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 190 - t * 23));
            g.fillRect(-10, 0, 720, 450);
        }
    }
}