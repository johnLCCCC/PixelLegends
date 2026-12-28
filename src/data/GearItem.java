package data;

import java.util.Random;

public class GearItem {
    public static final int MAX_LEVEL = 10;
    private static final Random RANDOM = new Random();

    public final Gear type;
    private int level = 0;
    private Tier tier = Tier.D;
    private int pityS = 0, pitySSS = 0, oreSpent = 0;

    public GearItem(Gear type) { this.type = type; }

    public int boost() { return boostAt(level); }

    public int boostAt(int lvl) {
        double bonus = 0.05 * Math.min(lvl, 5)
                + duplicateStep() * Math.max(0, lvl - 5);
        return (int) Math.round(type.boost * (1 + bonus) * tier.multiplier);
    }

    private double duplicateStep() {
        switch (type) {
            case IRON:            return 0.06;
            case STEEL:           return 0.08;
            case DRAGON_ARMOR:    return 0.10;
            case ONI_BLADE:       return 0.14;
            case CELESTIAL_RELIC: return 0.20;
            default:              return 0;
        }
    }

    public boolean needsDuplicate() { return level >= 5 && !isMaxLevel(); }

    public int levelCost() {
        int cost = (level + 1) * type.levelPrice;
        return needsDuplicate() ? cost * 4 : cost;
    }
    public boolean isMaxLevel() { return level >= MAX_LEVEL; }
    public void levelUp() { if (!isMaxLevel()) level++; }

    // returns what was rolled; the tier never goes down
    public Tier reroll() {
        pityS++;
        pitySSS++;
        oreSpent += type.rerollOre;

        Tier rolled = Tier.roll(RANDOM);
        if (pitySSS >= 1000) rolled = Tier.SSS;
        else if (pityS >= 150 && rolled.compareTo(Tier.S) < 0) rolled = Tier.S;

        if (rolled.compareTo(Tier.S) >= 0) pityS = 0;
        if (rolled == Tier.SSS) pitySSS = 0;
        if (rolled.compareTo(tier) > 0) tier = rolled;
        return rolled;
    }

    public int getLevel() { return level; }
    public Tier getTier() { return tier; }
    public int getPityS() { return pityS; }
    public int getPitySSS() { return pitySSS; }
    public int getOreSpent() { return oreSpent; }

    public String toData() {
        return level + "," + tier + "," + pityS + "," + pitySSS + "," + oreSpent;
    }

    public void fromData(String data) {
        String[] d = data.split(",");
        level = Integer.parseInt(d[0]);
        tier = Tier.valueOf(d[1]);
        pityS = Integer.parseInt(d[2]);
        pitySSS = Integer.parseInt(d[3]);
        oreSpent = Integer.parseInt(d[4]);
    }
}