package data;

import entity.Hero;
import java.util.ArrayList;
import java.util.List;

public class PlayerData {
    private final List<Hero> heroes = new ArrayList<>();
    private int gems = 0;
    private int bestWave = 1;

    public PlayerData() {
        // order: front, front, back, back
        heroes.add(new Hero("Luffy", Rarity.RARE, "Tank", "Water", 150, 10, 40, 250, 150));
        heroes.add(new Hero("Naruto", Rarity.RARE, "Fighter", "Fire", 150, 10, 40, 250, 300));
        heroes.add(new Hero("Zoro", Rarity.EPIC, "Ranged", "Nature", 80, 18, 50, 100, 150));
        heroes.add(new Hero("Goku", Rarity.EPIC, "Ranged", "Light", 80, 18, 50, 100, 300));
        heroes.add(new Hero("Gojo", Rarity.LEGENDARY, "Fighter", "Dark", 200, 22, 40, 0, 0));

        arrangeTeam();
    }

    public boolean upgrade(Hero hero) {
        if (hero.isMaxLevel() || gems < hero.getUpgradeCost()) return false;
        gems -= hero.getUpgradeCost();
        hero.levelUp();
        return true;
    }

    public void swapIn(Hero hero, int slot) {
        java.util.Collections.swap(heroes, heroes.indexOf(hero), slot);
        arrangeTeam();
        hero.heal();
    }

    private void arrangeTeam() {
        // top front, bottom front, top back, bottom back
        int[][] spots = {{275, 235}, {230, 305}, {150, 235}, {105, 305}};
        for (int i = 0; i < 4; i++) {
            heroes.get(i).setPosition(spots[i][0], spots[i][1]);
        }
    }

    public int getTeamPower() {
        int total = 0;
        for(Hero h : getTeam()) total += h.getPower();
        return total;
    }

    public int getBestWave() { return bestWave; }
    public void recordWave(int wave) { bestWave = Math.max(bestWave, wave); }
    public int getGems() { return gems; }
    public void addGems(int amount) { gems += amount; }
    public List<Hero> getHeroes() { return heroes; }
    public List<Hero> getTeam() { return heroes.subList(0, 4); }
}