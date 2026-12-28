package data;

public enum Gear {
    // label, rarity, boost, level price, reroll ore, salvage gems, salvage ore
    NONE("None", null, 0, 0, 0, 0, 0),
    IRON("Iron", Rarity.RARE, 10, 5, 5, 10, 2),
    STEEL("Steel", Rarity.EPIC, 25, 10, 8, 25, 5),
    DRAGON_ARMOR("Dragon Armor", Rarity.LEGENDARY, 35, 20, 12, 100, 15),
    ONI_BLADE("Oni Blade", Rarity.MYTHIC, 50, 40, 20, 300, 40),
    CELESTIAL_RELIC("Celestial Relic", Rarity.SECRET, 80, 80, 30, 1000, 120);

    public final String label;
    public final Rarity rarity;
    public final int boost, levelPrice, rerollOre, salvageGems, salvageOre;

    Gear(String label, Rarity rarity, int boost, int levelPrice, int rerollOre,
         int salvageGems, int salvageOre) {
        this.label = label;
        this.rarity = rarity;
        this.boost = boost;
        this.levelPrice = levelPrice;
        this.rerollOre = rerollOre;
        this.salvageGems = salvageGems;
        this.salvageOre = salvageOre;
    }
}