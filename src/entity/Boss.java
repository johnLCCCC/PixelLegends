package entity;

public class Boss extends Enemy {
    public Boss(int wave, int x, int y) {
        super("Boss", (50 + wave * 15) * 5, (5 + wave * 2) * 3 / 2, 60, x, y);
    }

    @Override
    public int getSpriteHeight() { return 200; }

    @Override
    public int targetCount() { return 4; }

    @Override
    public int damagePercent() { return 50; }
}