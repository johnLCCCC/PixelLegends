package entity;

import data.Rarity;

public class Hero extends Unit {
    private final Rarity rarity;
    private final String role, element;
    private int level = 1;

    public Hero(String name, Rarity rarity, String role, String element,
                int hp, int attack, int cooldown, int x, int y) {
        super(name, hp, attack, cooldown, x, y);
        this.rarity = rarity;
        this.role = role;
        this.element = element;
    }

    public int getUpgradeCost() { return level * 50; }

    public void levelUp() {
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
    
    public Rarity getRarity() { return rarity; }
    public String getRole() { return role; }
    public String getElement() { return element; }
    public int getLevel() { return level; }
}