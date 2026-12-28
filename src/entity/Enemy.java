package entity;

public class Enemy extends Unit {
    public Enemy(int wave, int x, int y) {
        super("Enemy", 50 + wave * 15, 5 + wave * 2, 45, x, y);
    }

    protected Enemy(String name, int hp, int attack, int cooldown, int x, int y) {
        super(name, hp, attack, cooldown, x, y);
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
}