package entity;

public class Warlord extends Enemy implements Awakening {
    public Warlord(double scale, int x, int y) {
        super("Warlord", (int) (4200 * scale), (int) (30 * scale), 60, x, y);
    }

    private boolean awakened;

    @Override
    public void awaken() {
        awakened = true;
        name = "WarlordPhase2"; // the sprite is loaded by name
        hp = maxHp;             // full health again
        attack = attack * 6 / 5; // 20% stronger
    }

    public boolean isEnraged() {
        return isAlive() && getHp() < getMaxHp() * 3 / 10; // below 30% HP
    }

    @Override
    public int getAttack() {
        int base = super.getAttack();
        return isEnraged() ? base * 5 / 4 : base; // +25%
    }

    @Override
    public boolean isAwakened() { return awakened; }

    @Override
    public int getSpriteHeight() { return awakened ? 240 : 200; } // phase 2 is bigger

    @Override
    public int targetCount() { return 4; }

    @Override
    public int damagePercent() { return 500; }
}