package entity;

import data.Gear;
import data.Rarity;
import data.GearItem;

public class Hero extends Unit {
    public static final int MAX_LEVEL = 50;

    private final Rarity rarity;
    private final String role, element;
    private int level = 1;
    private final GearItem[] gears = new GearItem[2]; // left, right

    public Hero(String name, Rarity rarity, String role, String element,
                int hp, int attack, int cooldown, int x, int y) {
        super(name, hp, attack, cooldown, x, y);
        this.rarity = rarity;
        this.role = role;
        this.element = element;
    }

    // stats including gear
    @Override
    public int getMaxHp() { return maxHp * (100 + boost()) / 100; }

    @Override
    public int getAttack() { return attack * (100 + boost()) / 100; }

    public int getPower() {
        return (int) ((getMaxHp() + getAttack() * 5) * rarity.powerMultiplier);
    }

    public GearItem getItem(int slot) { return gears[slot]; }

    public void equip(int slot, GearItem item) {
        gears[slot] = item;
        heal();
    }

    public boolean wears(Gear type) {
        for (GearItem i : gears) {
            if (i != null && i.type == type) return true;
        }
        return false;
    }

    public int getGearCount() {
        return (gears[0] == null ? 0 : 1) + (gears[1] == null ? 0 : 1);
    }

    private int boost() {
        int total = 0;
        for (GearItem i : gears) {
            if (i != null) total += i.boost();
        }
        return total;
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

    // only the name shown changes, the skill itself stays the same
    @Override
    public int introTicks() { return name.equals("Saitama") ? 10 : 0; } // flash step

    @Override
    public String getSpecialName() {
        switch (name) {
            case "Gojo":   return "Hollow Purple";
            case "Naruto": return "Rasenshuriken";
            case "Sukuna": return "World Slash";
            case "Goku":   return "Kamehameha";
            case "Jinwoo": return "Arise";
            case "Orihime": return "Soten Kisshun";
            case "Julius":  return "Chrono Stasis";
            case "Broly":   return "Gigantic Meteor";
            case "Saitama": return "Serious Punch";
            case "Vegeta":  return "Final Flash";
            case "Ichigo":  return "Getsuga Tensho";
            case "Jotaro":  return "Ora Ora Rush";
            case "Luffy":   return "Gear Second";
            case "Itachi":  return "Amaterasu";
            case "Makima":  return "Contract of Control";
            case "King":    return "Imperial Flame Dragon";
            default:       return super.getSpecialName();
        }
    }

    @Override
    public java.awt.Color getEffectColor() {
        switch (element) {
            case "Fire":   return new java.awt.Color(255, 90, 40);
            case "Water":  return new java.awt.Color(60, 160, 255);
            case "Nature": return new java.awt.Color(80, 220, 110);
            case "Light":  return new java.awt.Color(255, 220, 80);
            default:       return new java.awt.Color(175, 90, 255); // Dark
        }
    }
}