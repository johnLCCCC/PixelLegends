package entity;

import data.Rarity;
import data.Gear;

public class Hero extends Unit {
    private final Rarity rarity;
    private final String role, element;
    private int level = 1;
    public static final int MAX_LEVEL =  50;
    private Gear gear = Gear.NONE;

    public Hero(String name, Rarity rarity, String role, String element,
                int hp, int attack, int cooldown, int x, int y) {
        super(name, hp, attack, cooldown, x, y);
        this.rarity = rarity;
        this.role = role;
        this.element = element;
    }

    public int getUpgradeCost() { return level * 50; }

    public void levelUp() {

        if(isMaxLevel()) return;
        level++;
        maxHp += 15;
        hp = Math.min(maxHp, hp + 15);
        attack += 2;
        }   

    @Override
    public boolean isMelee() {
        return role.equals("Tank") || role.equals("Fighter");
    }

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

    @Override
    public boolean showsBanner() { return true; }
    
    public Gear getGear() { return gear; }
    public void equip(Gear gear) { this.gear = gear; }
    public boolean isMaxLevel() { return level >= MAX_LEVEL; }

    public int getPower() { 
        double base = maxHp + attack * 5;
        return (int) (base * rarity.powerMultiplier * gear.powerMultiplier); 
    }

    public Rarity getRarity() { return rarity; }
    public String getRole() { return role; }
    public String getElement() { return element; }
    public int getLevel() { return level; }
}