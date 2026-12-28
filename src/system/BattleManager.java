package system;

import data.Gear;
import data.PlayerData;
import data.RaidMode;
import entity.Boss;
import entity.Enemy;
import entity.Hero;
import entity.Skill;
import entity.Unit;
import entity.Warlord;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BattleManager {
    private static final int TURN_DELAY = 14;
    private static final int SKILL_DELAY = 30;

    private final PlayerData player;
    private final List<Hero> heroes;
    private final List<Enemy> enemies = new ArrayList<>();
    private int wave = 1;
    private int defeatTimer = 0;
    private int turnTimer = 0;
    private int turn = 0;
    private int rewardOre;

    private RaidMode raid = null;   // null = Infinite
    private String raidResult = ""; // "VICTORY" or "DEFEAT"
    private int rewardGems;
    private Gear rewardGear;

    public BattleManager(PlayerData player) {
        this.player = player;
        heroes = player.getTeam();
        spawnWave();
    }

    public void update() {
        for (Hero h : heroes) h.tick();
        for (Enemy e : enemies) e.tick();

        if (!raidResult.isEmpty()) return; // raid is over

        if (defeatTimer > 0) {
            defeatTimer--;
            if (defeatTimer == 0) restart();
            return;
        }

        if (turnTimer > 0) {
            turnTimer--;
            return;
        }

        if (firstAlive(heroes) == null) {
            if (raid != null) raidResult = "DEFEAT";
            else defeatTimer = 60;
        } else if (firstAlive(enemies) == null) {
            if (raid != null) winRaid();
            else nextWave();
        } else {
            takeTurn();
        }
    }

    private void takeTurn() {
        List<Unit> order = new ArrayList<>();
        for (int i = 0; i < Math.max(heroes.size(), enemies.size()); i++) {
            if (i < heroes.size()) order.add(heroes.get(i));
            if (i < enemies.size()) order.add(enemies.get(i));
        }

        for (int n = 0; n < order.size(); n++) {
            Unit u = order.get(turn % order.size());
            turn++;
            if (u.isAlive()) {
                act(u);
                return;
            }
        }
    }

    private void act(Unit a) {
        boolean isHero = heroes.contains(a);
        List<? extends Unit> allies = isHero ? heroes : enemies;
        List<? extends Unit> targets = isHero ? enemies : heroes;
        List<Unit> picked = pickTargets(a, targets);
        if (picked.isEmpty()) return;
        Unit target = picked.get(0);

        if (a.getMana() >= 100) {
            Skill skill = a.getSkill();
            if (skill.attacks) a.startAttack(target);
            a.resetMana();
            a.showSkill(skill.label);
            skill.use(a, allies, skill == Skill.RAGE ? picked : targets, target);
            turnTimer = SKILL_DELAY;
        } else {
            a.startAttack(target);
            for (Unit t : picked) {
                a.hit(t, a.getAttack() * a.damagePercent() / 100);
            }
            turnTimer = TURN_DELAY;
        }
    }

    // heroes hit the first enemy, enemies pick at random
    private List<Unit> pickTargets(Unit attacker, List<? extends Unit> foes) {
        List<Unit> alive = new ArrayList<>();
        for (Unit u : foes) {
            if (u.isAlive()) alive.add(u);
        }
        if (heroes.contains(attacker)) {
            return alive.subList(0, Math.min(1, alive.size()));
        }
        Collections.shuffle(alive);
        return alive.subList(0, Math.min(attacker.targetCount(), alive.size()));
    }

    private void winRaid() {
        raidResult = "VICTORY";
        rewardGems = raid.rollGems();
        rewardGear = raid.rollGear();
        player.addGems(rewardGems);
        player.addGear(rewardGear, 1);
        rewardOre = raid.rollOre();
        player.addOre(rewardOre);
        SaveManager.save(player);
    }

    private void nextWave() {
        player.addGems(2 + wave / 5);
        if (wave % 10 == 0) player.addGems(30);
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
        turn = 0;
        enemies.clear();

        if (raid != null) {
            double scale = raid == RaidMode.NORMAL ? 1.0
                    : raid == RaidMode.HARD ? 1.6 : 2.4;
            enemies.add(new entity.Warlord(scale, 560, 270));
        } else if (wave % 10 == 0) {
            enemies.add(new Boss(wave, 500, 270));
        } else {
            enemies.add(new Enemy(wave, 490, 235));
            enemies.add(new Enemy(wave, 545, 305));
        }
    }

    public void startRaid(RaidMode mode) {
        raid = mode;
        raidResult = "";
        defeatTimer = 0;
        turnTimer = 30;
        healHeroes();
        for (Hero h : heroes) h.resetMana();
        spawnWave();
    }

    public void leaveRaid() {
        raid = null;
        raidResult = "";
        turnTimer = 0;
        restart();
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

    public int getRewardOre() { return rewardOre; }
    public List<Hero> getHeroes() { return heroes; }
    public List<Enemy> getEnemies() { return enemies; }
    public int getWave() { return wave; }
    public boolean isDefeated() { return defeatTimer > 0; }
    public RaidMode getRaid() { return raid; }
    public String getRaidResult() { return raidResult; }
    public int getRewardGems() { return rewardGems; }
    public Gear getRewardGear() { return rewardGear; }
}