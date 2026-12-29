package data;

import java.util.Random;

public enum RaidMode {
    // label, PWR, min gems, max gems, gear chances (Iron to Celestial)
    NORMAL("Normal", 4000, 2000, 2500, 70, 27.9, 2, 0.1, 0),
    HARD("Hard", 8000, 3500, 4000, 60, 34.495, 5, 0.5, 0.005),
    NIGHTMARE("Nightmare", 14000, 5500, 6000, 50, 38.99, 10, 1, 0.01);

    private static final Random RANDOM = new Random();

    public final String label;
    public final int requiredPower, minGems, maxGems;
    private final double[] chances;

    RaidMode(String label, int requiredPower, int minGems, int maxGems,
             double... chances) {
        this.label = label;
        this.requiredPower = requiredPower;
        this.minGems = minGems;
        this.maxGems = maxGems;
        this.chances = chances;
    }

    public int rollGems() {
        return minGems + RANDOM.nextInt(maxGems - minGems + 1);
    }

    public Gear rollGear() {
        double roll = RANDOM.nextDouble() * 100;
        double total = 0;
        for (int i = 0; i < chances.length; i++) {
            total += chances[i];
            if (roll < total) return Gear.values()[i + 1]; // skip NONE
        }
        return Gear.IRON;
    }

    public int rollOre() {
        int min = this == NORMAL ? 15 : this == HARD ? 30 : 60;
        int max = this == NORMAL ? 25 : this == HARD ? 45 : 80;
        return min + RANDOM.nextInt(max - min + 1);
    }

    public double chance(Gear gear) { return chances[gear.ordinal() - 1]; }
}