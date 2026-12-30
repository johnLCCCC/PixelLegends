package entity;

public class Warlord extends Enemy {
    public Warlord(double scale, int x, int y) {
        super("Warlord", (int) (1400 * scale), (int) (30 * scale), 60, x, y);
    }

    private boolean awakened;

    public void awaken() {
        awakened = true;
        name = "WarlordPhase2"; // the sprite is loaded by name
        hp = maxHp;             // full health again
        attack = attack * 6 / 5; // 20% stronger
    }

    public boolean isAwakened() { return awakened; }

    @Override
    public int getSpriteHeight() { return awakened ? 240 : 200; } // phase 2 is bigger

    @Override
    public int targetCount() { return 4; }

    @Override
    public int damagePercent() { return 500; }

}