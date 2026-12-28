package data;

import java.awt.Color;
import java.util.Random;

public enum Tier {
    D(55, 1.0, Color.LIGHT_GRAY),
    C(28, 1.1, new Color(90, 220, 130)),
    B(10.7, 1.2, new Color(70, 150, 255)),
    A(5, 1.35, new Color(180, 90, 255)),
    S(1, 1.5, new Color(255, 195, 40)),
    SS(0.25, 1.75, new Color(255, 120, 40)),
    SSS(0.05, 2.0, new Color(255, 60, 70));

    public final double chance, multiplier;
    public final Color color;

    Tier(double chance, double multiplier, Color color) {
        this.chance = chance;
        this.multiplier = multiplier;
        this.color = color;
    }

    public static Tier roll(Random random) {
        double roll = random.nextDouble() * 100;
        double total = 0;
        for (Tier t : values()) {
            total += t.chance;
            if (roll < total) return t;
        }
        return D;
    }
}