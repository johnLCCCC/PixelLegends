package entity;

import data.Gear;
import data.Rarity;

public class Hero extends Unit {
    public static final int MAX_LEVEL = 50;

    private final Rarity rarity;
    private final String role, element;
    private int level = 1;
    private Gear gear = Gear.NONE;

    public Hero(String name, Rarity rarity, String role, String element,
                int hp, int attack, int cooldown, int x, int y) {
        super(name, hp, attack, cooldown, x, y);
        this.rarity = rarity;
        this.role = role;
        this.element = element;
    }

    // stats including gear
    @Override
    public int getMaxHp() { return maxHp * (100 + gear.boost) / 100; }

    @Override
    public int getAttack() { return attack * (100 + gear.boost) / 100; }

    public int getPower() {
        return (int) ((getMaxHp() + getAttack() * 5) * rarity.powerMultiplier);
    }

    public Gear getGear() { return gear; }

    public void equip(Gear gear) {
        this.gear = gear;
        heal();
    }

    public boolean isMaxLevel() { return level >= MAX_LEVEL; }
    public int getUpgradeCost() { return level * 10; }

    public void levelUp() {
        if (isMaxLevel()) return;
        level++;
        maxHp += 15;
        attack += 2;
        hp = Math.min(getMaxHp(), hp + 15);
    }

    public Rarity getRarity() { return rarity; }
    public String getRole() { return role; }
    public String getElement() { return element; }
    public int getLevel() { return level; }

    @Override
    public boolean isMelee() { return role.equals("Tank") || role.equals("Fighter"); }

    @Override
    public boolean showsBanner() { return true; }

    @Override
    public String getSpriteFolder() { return "assets/heroes/"; }

    @Override
    public java.awt.Color getColor() { return java.awt.Color.BLUE; }

    @Override
    public Skill getSkill() {
        switch (role) {
            case "Tank":   return Skill.IRON_GUARD;
            case "Ranged": return Skill.BLAST;
            case "Healer": return Skill.GROUP_HEAL;
            default:       return Skill.POWER_STRIKE;
        }
    }
}