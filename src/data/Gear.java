package data;

public enum Gear {
    NONE(1.0), IRON(1.1), STEEL(1.25), DIVINE_BLADE(1.5);

    public final double powerMultiplier;

    Gear(double powerMultiplier) { this.powerMultiplier = powerMultiplier; }
}