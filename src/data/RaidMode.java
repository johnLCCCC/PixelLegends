package data;

import java.util.Random;

public enum RaidMode {
    // label, PWR, min gems, max gems, gear chances (Iron to Celestial)
    NORMAL("Normal", 2500, 450, 500, 70, 27.9, 2, 0.1, 0),
    HARD("Hard", 4500, 700, 750, 60, 34.495, 5, 0.5, 0.005),
    NIGHTMARE("Nightmare", 7000, 950, 1000, 50, 38.99, 10, 1, 0.01);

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
}