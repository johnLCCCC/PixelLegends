package data;

import entity.Hero;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.EnumMap;
import java.util.Map;

public class PlayerData {
    private final List<Hero> heroes = new ArrayList<>();
    private final List<Hero> team = new ArrayList<>();
    private int gems = 1000;
    private int bestWave = 1;
    private final Map<Gear, Integer> gears = new EnumMap<>(Gear.class);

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

    public void addGear(Gear gear, int amount) {
        gears.put(gear, getGearCount(gear) + amount);
    }

    public int getGearCount(Gear gear) { return gears.getOrDefault(gear, 0); }

    // copies not worn by any hero
    public int getFreeGear(Gear gear) {
        int free = getGearCount(gear);
        for (Hero h : heroes) {
            if (h.getGear() == gear) free--;
        }
        return free;
    }

    public boolean equip(Hero hero, Gear gear) {
        if (gear != Gear.NONE && getFreeGear(gear) <= 0) return false;
        hero.equip(gear);
        return true;
    }

    public void addGems(int amount) { gems += amount; }
    public int getGems() { return gems; }
    public void recordWave(int wave) { bestWave = Math.max(bestWave, wave); }
    public int getBestWave() { return bestWave; }
    public List<Hero> getHeroes() { return heroes; }
    public List<Hero> getTeam() { return team; }
}