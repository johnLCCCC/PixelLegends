package entity;

public class Warlord extends Enemy {
    public Warlord(double scale, int x, int y) {
        super("Warlord", (int) (1400 * scale), (int) (30 * scale), 60, x, y);
    }

    @Override
    public int getSpriteHeight() { return 200; }

    @Override
    public int targetCount() { return 4; }

    @Override
    public int damagePercent() { return 500; }
}