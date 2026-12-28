package data;

import entity.Hero;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import data.Tier;

public class PlayerData {
    private final List<Hero> heroes = new ArrayList<>();
    private final List<Hero> team = new ArrayList<>();
    private int gems = 1000;
    private int bestWave = 1;

    public PlayerData() {
        // order: front, front, back, back, then reserves
        for (String name : new String[]{"Tanjiro", "Killua", "Gon", "Light", "L"}) {
            heroes.add(HeroPool.create(name));
        }
        arrangeTeam();
    }

    private void arrangeTeam() {
        int[][] spots = {{275, 235}, {230, 305}, {150, 235}, {105, 305}};
        team.clear();
        for (int i = 0; i < 4; i++) {
            heroes.get(i).setPosition(spots[i][0], spots[i][1]);
            team.add(heroes.get(i));
        }
    }

    public void swapIn(Hero hero, int slot) {
        Collections.swap(heroes, heroes.indexOf(hero), slot);
        arrangeTeam();
        hero.heal();
    }

    public Hero find(String name) {
        for (Hero h : heroes) {
            if (h.getName().equals(name)) return h;
        }
        return null; // not owned
    }

    public void addHero(Hero hero) { heroes.add(hero); }

    public boolean spendGems(int amount) {
        if (gems < amount) return false;
        gems -= amount;
        return true;
    }

    public boolean upgrade(Hero hero) {
        if (hero.isMaxLevel() || !spendGems(hero.getUpgradeCost())) return false;
        hero.levelUp();
        return true;
    }

    public int getTeamPower() {
        int total = 0;
        for (Hero h : team) total += h.getPower();
        return total;
    }

    public void restore(List<Hero> saved) {
    // keep any starter that the save doesn't have
        for (Hero starter : heroes) {
            boolean found = false;
            for (Hero h : saved) {
                if (h.getName().equals(starter.getName())) found = true;
            }
            if (!found) saved.add(starter);
        }
        heroes.clear();
        heroes.addAll(saved);
        arrangeTeam();
    }  

    private final List<GearItem> items = new ArrayList<>();

    public void addGear(Gear type, int amount) {
        if (type == Gear.NONE) return;
        for (int i = 0; i < amount; i++) items.add(new GearItem(type));
    }

    public List<GearItem> getItems() { return items; }

    public Hero wearerOf(GearItem item) {
        for (Hero h : heroes) {
            if (h.getItem(0) == item || h.getItem(1) == item) return h;
        }
        return null;
    }

    public void unequip(GearItem item) {
        for (Hero h : heroes) {
            for (int slot = 0; slot < 2; slot++) {
                if (h.getItem(slot) == item) h.equip(slot, null);
            }
        }
    }

    public boolean equip(Hero hero, int slot, GearItem item) {
        GearItem other = hero.getItem(1 - slot);
        if (other != null && other != item && other.type == item.type) return false;
        unequip(item); // moves it if someone else wears it
        hero.equip(slot, item);
        return true;
    }

    private int ore = 0;

    public int getOre() { return ore; }
    public void addOre(int amount) { ore += amount; }

// the weakest unworn copy, or null if there is none
public GearItem duplicateOf(GearItem item) {
    GearItem weakest = null;
    for (GearItem other : items) {
        if (other == item || other.type != item.type || wearerOf(other) != null) continue;

        if (weakest == null) {
            weakest = other;
        } else {
            int tier = other.getTier().compareTo(weakest.getTier());
            if (tier < 0 || (tier == 0 && other.getLevel() < weakest.getLevel())) {
                weakest = other;
            }
        }
    }
    return weakest;
}

    public boolean levelGear(GearItem item) {
        if (item.isMaxLevel()) return false;

        GearItem duplicate = null;
        if (item.needsDuplicate()) {
            duplicate = duplicateOf(item);
            if (duplicate == null) return false;
        }
        if (!spendGems(item.levelCost())) return false;

        if (duplicate != null) items.remove(duplicate);
        item.levelUp();
        return true;
    }

    // null if maxed or not enough ore
    public Tier rerollGear(GearItem item) {
        if (item.getTier() == Tier.SSS || ore < item.type.rerollOre) return null;
        ore -= item.type.rerollOre;
        return item.reroll();
    }

    public boolean salvage(GearItem item) {
        if (wearerOf(item) != null) return false;
        addGems(item.type.salvageGems);
        addOre(item.type.salvageOre + item.getOreSpent() / 2);
        items.remove(item);
        return true;
    }

    public void addGems(int amount) { gems += amount; }
    public int getGems() { return gems; }
    public void recordWave(int wave) { bestWave = Math.max(bestWave, wave); }
    public int getBestWave() { return bestWave; }
    public List<Hero> getHeroes() { return heroes; }
    public List<Hero> getTeam() { return team; }
}