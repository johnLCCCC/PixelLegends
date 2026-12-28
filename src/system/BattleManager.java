package system;

import data.PlayerData;
import entity.Boss;
import entity.Enemy;
import entity.Hero;
import entity.Skill;
import entity.Unit;
import java.util.ArrayList;
import java.util.List;

public class BattleManager {
    private static final int TURN_DELAY = 14;  // ticks after an attack
    private static final int SKILL_DELAY = 30; // ticks after a special

    private final PlayerData player;
    private final List<Hero> heroes;
    private final List<Enemy> enemies = new ArrayList<>();
    private int wave = 1;
    private int defeatTimer = 0;
    private int turnTimer = 0;
    private int turn = 0;

    public BattleManager(PlayerData player) {
        this.player = player;
        heroes = player.getTeam();
        spawnWave();
    }

    public void update() {
        for (Hero h : heroes) h.tick();
        for (Enemy e : enemies) e.tick();

        if (defeatTimer > 0) {
            defeatTimer--;
            if (defeatTimer == 0) restart();
            return;
        }

        // wait for the current turn to finish
        if (turnTimer > 0) {
            turnTimer--;
            return;
        }

        if (firstAlive(heroes) == null) {
            defeatTimer = 60;
        } else if (firstAlive(enemies) == null) {
            nextWave();
        } else {
            takeTurn();
        }
    }

    private void takeTurn() {
        // alternate hero and enemy, by position
        List<Unit> order = new ArrayList<>();
        for (int i = 0; i < Math.max(heroes.size(), enemies.size()); i++) {
            if (i < heroes.size()) order.add(heroes.get(i));
            if (i < enemies.size()) order.add(enemies.get(i));
        }

        for (int n = 0; n < order.size(); n++) {
            Unit u = order.get(turn % order.size());
            turn++;
            if (u.isAlive()) { // fallen units are skipped
                act(u);
                return;
            }
        }
    }

    private void act(Unit a) {
        boolean isHero = heroes.contains(a);
        List<? extends Unit> allies = isHero ? heroes : enemies;
        List<? extends Unit> targets = isHero ? enemies : heroes;
        Unit target = firstAlive(targets);
        if (target == null) return;

        if (a.getMana() >= 100) {
            Skill skill = a.getSkill();
            if (skill.attacks) a.startAttack(target);
            a.resetMana();
            a.showSkill(skill.label);
            skill.use(a, allies, targets, target);
            turnTimer = SKILL_DELAY;
        } else {
            a.startAttack(target);
            a.hit(target, a.getAttack());
            turnTimer = TURN_DELAY;
        }
    }

    private void nextWave() {
        player.addGems(2 + wave * 5);
        if (wave % 10 == 0) player.addGems(100);
        wave++;
        player.recordWave(wave);
        healHeroes();
        spawnWave();
    }

    private Unit firstAlive(List<? extends Unit> units) {
        for (Unit u : units) {
            if (u.isAlive()) return u;
        }
        return null;
    }

    private void spawnWave() {
        turn = 0; // Front L always starts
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
        for (Hero h : heroes) h.resetMana();
        spawnWave();
    }

    public List<Hero> getHeroes() { return heroes; }
    public List<Enemy> getEnemies() { return enemies; }
    public int getWave() { return wave; }
    public boolean isDefeated() { return defeatTimer > 0; }
}