package entity;

public class Enemy extends Unit {
    public Enemy(int wave, int x, int y) {
        super("Enemy", 50 + wave * 15, 5 + wave * 2, 45, x, y);
    }

    protected Enemy(String name, int hp, int attack, int cooldown, int x, int y) {
        super(name, hp, attack, cooldown, x, y);
    }

    private int gems, gemTimer; // reward and how long "+gems" shows

    public void reward(int amount) {
        gems = amount;
        gemTimer = 20;
    }

    @Override
    public void tick() {
        super.tick();
        if (gemTimer > 0) gemTimer--;
    }

    @Override
    public String getSpriteFolder() { return "assets/enemies/"; }

    @Override
    public java.awt.Color getColor() { return java.awt.Color.RED; }

    @Override
    public Skill getSkill() { return Skill.RAGE; }

    @Override
    public int targetCount() { return 2; }

    @Override
    public int damagePercent() { return 60; }

    public int getGems() { return gems; }
    public int getGemTimer() { return gemTimer; }
}