package data;

public enum Rarity {
    RARE(3), EPIC(4), LEGENDARY(5), MYTHIC(6), SECRET(8), DIVINE(9);

    public final int stars;

    Rarity(int stars) { this.stars = stars; }
}