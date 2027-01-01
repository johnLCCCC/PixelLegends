package entity;

public class AntiSpiral extends Enemy implements Awakening {
    private boolean awakened;

    public AntiSpiral(double scale, int x, int y) {
        super("AntiSpiral", (int) (5460 * scale), (int) (39 * scale), 60, x, y);
    }

    @Override
    public void awaken() {
        awakened = true;
        x = 520;                   // Granzeboma is wide, keep it on screen
        name = "AntiSpiralPhase2"; // the sprite is loaded by name
        hp = maxHp;                // full health again
        attack = attack * 6 / 5;   // 20% stronger
    }

    @Override
    public boolean isAwakened() { return awakened; }

    @Override
    public int getSpriteHeight() { return awakened ? 240 : 170; }

    @Override
    public int targetCount() { return 4; }

    @Override
    public int damagePercent() { return 500; }
}