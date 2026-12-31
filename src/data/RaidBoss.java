package data;

public enum RaidBoss {
    // label, preview image, PWR for Normal, Hard, Nightmare
    WARLORD("Oni Warlord", "assets/enemies/Warlord.png", 4000, 8000, 14000),
    ANTI_SPIRAL("Anti Spiral", "assets/enemies/AntiSpiral.png", 6000, 11000, 18000);

    public final String label, image;
    private final int[] power;

    RaidBoss(String label, String image, int... power) {
        this.label = label;
        this.image = image;
        this.power = power;
    }

    public int requiredPower(RaidMode mode) { return power[mode.ordinal()]; }
}