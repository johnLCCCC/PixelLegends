package system;

import data.PlayerData;
import entity.Enemy;
import entity.Hero;
import entity.Unit;
import java.util.ArrayList;
import java.util.List;
import entity.Boss;
import entity.Skill;

public class BattleManager {
    private final PlayerData player;
    private final List<Hero> heroes;
    private final List<Enemy> enemies = new ArrayList<>();
    private int wave = 1;
    private int defeatTimer = 0; // ticks left to show "Defeated"

    public BattleManager(PlayerData player) {
        this.player = player;
        heroes = player.getTeam();
        spawnWave();
    }

    public void update() {
        if (defeatTimer > 0) {
            defeatTimer--;
            if (defeatTimer == 0) restart();
            return;
        }

        attack(heroes, enemies);
        attack(enemies, heroes);

        if (firstAlive(heroes) == null) {
            defeatTimer = 60; // about 2 seconds
        } else if (firstAlive(enemies) == null) {
            player.addGems(20 + wave * 5);
            if (wave % 10 == 0) player.addGems(200);
            wave++;
            player.recordWave(wave);
            healHeroes();
            spawnWave();
        }
    }

    private void attack(List<? extends Unit> attackers, List<? extends Unit> targets) {
        for (Unit a : attackers) {
            if (!a.isAlive() || !a.isReady()) continue;
            Unit target = firstAlive(targets);
            if (target == null) continue;

            if (a.getMana() >= 100) {
                Skill skill = a.getSkill();
                if (skill.attacks) a.startAttack(target);
                a.resetMana();
                a.showSkill(skill.label);
                skill.use(a, attackers, targets, target);
            } else {
                a.startAttack(target);
                a.hit(target, a.getAttack());
            }
        }
    }

    private Unit firstAlive(List<? extends Unit> units) {
        for (Unit u : units) {
            if (u.isAlive()) return u;
        }
        return null;
    }

    private void spawnWave() {
        enemies.clear();
        if (wave % 10 == 0) {
            enemies.add(new Boss(wave, 500, 270));
        } else {
            enemies.add(new Enemy(wave, 490, 235));
            enemies.add(new Enemy(wave, 545, 305));
        }
    }

    private void healHeroes() {
        for (Hero h : heroes) h.heal();
    }

    private void restart() {
        wave = 1;
        healHeroes();
        spawnWave();
        for (Hero h : heroes) h.resetMana();
    }

    public List<Hero> getHeroes() { return heroes; }
    public List<Enemy> getEnemies() { return enemies; }
    public int getWave() { return wave; }
    public boolean isDefeated() { return defeatTimer > 0; }
}