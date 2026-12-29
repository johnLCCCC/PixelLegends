package data;

import java.awt.Color;

public enum Rarity {
    RARE(3, 1.0, new Color(70, 150, 255)),
    EPIC(4, 1.2, new Color(180, 90, 255)),
    LEGENDARY(5, 1.5, new Color(255, 195, 40)),
    MYTHIC(6, 1.9, new Color(255, 60, 70)),
    SECRET(8, 2.5, new Color(235, 245, 255)),
    DIVINE(9, 3.2, new Color(128, 0, 255));
    //DIVINE(9, 3.2, new Color(153, 50, 204));

    public final int stars;
    public final double powerMultiplier;
    public final Color color;

    Rarity(int stars, double powerMultiplier, Color color) {
        this.stars = stars;
        this.powerMultiplier = powerMultiplier;
        this.color = color;
    }
}