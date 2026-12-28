package data;

public enum Gear {
    NONE("None", null, 0),
    IRON("Iron", Rarity.RARE, 10),
    STEEL("Steel", Rarity.EPIC, 25),
    DRAGON_ARMOR("Dragon Armor", Rarity.LEGENDARY, 35),
    ONI_BLADE("Oni Blade", Rarity.MYTHIC, 50),
    CELESTIAL_RELIC("Celestial Relic", Rarity.SECRET, 80);

    public final String label;
    public final Rarity rarity; // gives the border color
    public final int boost;     // percent added to HP and ATK

    Gear(String label, Rarity rarity, int boost) {
        this.label = label;
        this.rarity = rarity;
        this.boost = boost;
    }
}