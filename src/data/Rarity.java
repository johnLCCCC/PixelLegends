package data;

public enum Rarity {
    RARE(3, 1.0), EPIC(4, 1.2), LEGENDARY(5, 1.5),
    MYTHIC(6, 1.9), SECRET(8, 2.5), DIVINE(9, 3.2);

    public final int stars;
    public final double powerMultiplier;

    Rarity(int stars, double powerMultiplier) {
        this.stars = stars;
        this.powerMultiplier = powerMultiplier;
    }
}