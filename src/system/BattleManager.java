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
import ui.RaidEffects.WarlordDeathEffect;
import ui.SpecialEffects;
import ui.RaidEffects.AwakenEffect;
import ui.RaidEffects.BeamEffect;
import ui.RaidEffects.AntiSpiralAwakenEffect;
import ui.RaidEffects.AntiSpiralAttackEffect;
import data.RaidBoss;
import entity.AntiSpiral;
import entity.Awakening;
import ui.RaidEffects.AntiSpiralDeathEffect;

public class BattleManager {
    private static final int TURN_DELAY = 14;
    private static final int SKILL_DELAY = 30;

    private int beamTimer = 0;
    private List<Unit> beamTargets = new ArrayList<>();
    private final PlayerData player;
    private final List<Hero> heroes;
    private final List<Enemy> enemies = new ArrayList<>();
    private int wave = 1;
    private int defeatTimer = 0;
    private int turnTimer = 0;
    private final List<Unit> heroLine = new ArrayList<>();   // heroes still waiting
    private final List<Unit> enemyLine = new ArrayList<>();  // enemies still waiting
    private boolean enemyNext = false;
    private int rewardOre;

    private RaidMode raid = null;   // null = Infinite
    private RaidBoss raidBoss = RaidBoss.WARLORD;
    private String raidResult = ""; // "VICTORY" or "DEFEAT"
    private int rewardGems;
    private Gear rewardGear;
    private int shakeTimer = 0;
    private Unit caster, casterTarget; // a hero waiting for the banner to finish
    private int effectTimer = -1;               // -1 = no effect playing
    private int effectActionTick = -1;
    private int waveBonus = 0;
    private int awakenTimer = 0;
    private int deathTimer = 0;
    private boolean deathDone = false;
    private int heroTurns = 0; // hero turns since the boss last acted (raids)
    private final SpecialDamage specialDamage = new SpecialDamage();

    public BattleManager(PlayerData player) {
        this.player = player;
        heroes = player.getTeam();
        spawnWave();
    }

    public void update() {
        // waits for the last attack or special to finish before he dies
        if (raid != null && !deathDone && caster == null
                && !specialDamage.isActive() && bossFinished()) {
            if (deathTimer == 0) deathTimer = deathTicks();
            else if (--deathTimer == 0) deathDone = true;
            for (Hero h : heroes) h.tick(); // so heroes don't freeze mid-attack
            for (Enemy e : enemies) e.tick();
            specialDamage.tickPopups();
            return;
        }
        if (shakeTimer > 0) shakeTimer--;
        payKills();
        if (awakenTimer > 0) { // battle pauses while he awakens
            awakenTimer--;
            return;
        }
        for (Hero h : heroes) h.tick();
        for (Enemy e : enemies) e.tick();
        specialDamage.tickPopups();

        if (!raidResult.isEmpty()) return; // raid is over

        if (defeatTimer > 0) {
            defeatTimer--;
            if (defeatTimer == 0) restart();
            return;
        }

        if (beamTimer > 0) {
            updateBeam();
            return;
        }

        if (specialDamage.isActive()) { // extra hits after a special
            specialDamage.update();
            return;
        }

        if (caster != null) {

            if (!heroes.contains(caster)) {

                // Caster is no longer available
                caster = null;
                effectTimer = -1;
                effectActionTick = -1;

            } else if (caster.getSkillTimer() == 0) {

                // Get this character's animation duration
                int duration = SpecialEffects.ticks(
                        caster.getName()
                );

                boolean hasEffect = duration > 0;

                // Initialize the special timing only once
                if (effectTimer < 0) {

                    effectTimer = duration;

                    effectActionTick = hasEffect
                            ? SpecialTiming.actionTick(
                                    caster.getName(),
                                    duration
                            )
                            : 0;
                }

                // Advance the animation timer
                if (effectTimer > 0) {
                    effectTimer--;
                }

                // Current animation age
                int currentAge = hasEffect
                        ? duration - effectTimer
                        : 0;

                // Extra hits that are timed to the animation
                specialDamage.onSpecialTick(caster, getEffectTargets(), enemies, currentAge);

                // Determine whether the gameplay action should happen
                boolean actionFrame = hasEffect
                        ? currentAge == effectActionTick
                        : effectTimer == 0;

                if (actionFrame) {

                 /*   System.out.println(
                                "[SPECIAL ACTION] "
                                + caster.getName()
                                + " | Animation Age: "
                                + currentAge
                                + " | Configured Frame: "
                                + effectActionTick
                        ); */
                    // if an earlier hit killed the target, use the next one
                    Unit victim = casterTarget;
                    if (!victim.isAlive() && firstAlive(enemies) != null) {
                        victim = firstAlive(enemies);
                    }
                    specialDamage.watch(caster, enemies);
                    castSkill(
                            caster,
                            Collections.singletonList(victim),
                            victim
                    );
                    specialDamage.report();

                    // Clear enemy projectiles for special animations
                    if (hasEffect) {
                        for (Enemy e : enemies) {
                            e.clearShot();
                        }
                    }
                } 

                // Finish the animation
                if (effectTimer == 0) {

                    startSpecialDamage();
                    caster = null;
                    effectTimer = -1;
                    effectActionTick = -1;
                }
            }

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
            if (raid != null && raid != RaidMode.NORMAL
                        && !((Awakening) enemies.get(0)).isAwakened()) awaken();
            else if (raid != null) winRaid();
            else nextWave();
        } else {
            takeTurn();
        }
    }

    private void startSpecialDamage() {
        List<Unit> hit = new ArrayList<>();
        if (caster.getSkill() == Skill.BLAST) hit.addAll(enemies);
        else if (casterTarget.isAlive()) hit.add(casterTarget);
        else if (firstAlive(enemies) != null) hit.add(firstAlive(enemies));
        specialDamage.start(caster, hit);
    }

    private void takeTurn() {
        if (raid != null) {
            heroLine.removeIf(u -> !u.isAlive() || !heroes.contains(u));
            long alive = heroes.stream().filter(h -> h.isAlive()).count();
            if (heroTurns >= Math.min(3, alive)) { // boss turn
                heroTurns = 0;
                act(enemies.get(0));
            } else {
                if (heroLine.isEmpty()) {
                    enemyLine.clear();
                    newRound();
                }
                heroTurns++;
                act(heroLine.remove(0));
            }
            return;
        }
        heroLine.removeIf(u -> !u.isAlive() || !heroes.contains(u));
        enemyLine.removeIf(u -> !u.isAlive());

        if (heroLine.isEmpty() && enemyLine.isEmpty()) newRound();

        // take turns: hero, enemy, hero, enemy...
        boolean heroGoes = !heroLine.isEmpty() && (!enemyNext || enemyLine.isEmpty());
        Unit u = heroGoes ? heroLine.remove(0) : enemyLine.remove(0);
        enemyNext = heroGoes;
        act(u);
    }

    private void newRound() {
        for (Hero h : heroes) {
            if (h.isAlive()) heroLine.add(h);
        }
        Collections.shuffle(heroLine);
        enemyLine.addAll(enemies);
        enemyNext = false;
    }

    private void act(Unit a) {
        List<Unit> picked = pickTargets(a, heroes.contains(a) ? enemies : heroes);
        if (picked.isEmpty()) return;
        Unit target = picked.get(0);

        if (a.getMana() >= 100 && !(a instanceof AntiSpiral)) {
            if (a.showsBanner()) {
                a.showSkill(a.getSpecialName());
                caster = a;
                casterTarget = target;

                // Prepare a fresh special animation
                effectTimer = -1;
                effectActionTick = -1;
            } else {
                castSkill(a, picked, target);
            }
            } else if (a instanceof AntiSpiral
                    || (a instanceof Warlord && ((Warlord) a).isAwakened())) {
                beamTimer = attackTicks();
                beamTargets = new ArrayList<>(picked);
        } else {
            if (a instanceof Boss || a instanceof Warlord) shakeTimer = 10;
            a.startAttack(target);
            for (Unit t : picked) {
                a.hit(t, a.getAttack() * a.damagePercent() / 100);
            }
            turnTimer = TURN_DELAY;
        }
    }

    private void castSkill(Unit a, List<Unit> picked, Unit target) {
        boolean isHero = heroes.contains(a);
        List<? extends Unit> allies = isHero ? heroes : enemies;
        List<? extends Unit> targets = isHero ? enemies : heroes;
        Skill skill = a.getSkill();

        shakeTimer = 10;
        if (skill.attacks) a.startAttack(target);
        a.resetMana();
        if (!a.showsBanner()) a.showSkill(skill.label);
        skill.use(a, allies, skill == Skill.RAGE ? picked : targets, target);
        turnTimer = a.showsBanner() ? TURN_DELAY : SKILL_DELAY;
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
        if (raid != RaidMode.NORMAL) rewardGems = rewardGems * 5 / 4; // two phases, +25%
        rewardGear = raid.rollGear();
        player.addGems(rewardGems);
        player.addGear(rewardGear, 1);
        rewardOre = raid.rollOre();
        player.addOre(rewardOre);
        SaveManager.save(player);
    }

    private void nextWave() {
        waveBonus = 30 + wave * 3;
        player.addGems(waveBonus);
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
        enemyLine.clear();
        enemies.clear();
        caster = null;
        effectTimer = -1;
        effectActionTick = -1;
        beamTimer = 0;
        deathTimer = 0;
        deathDone = false;
        specialDamage.reset();

        if (raid != null) {
            double scale = raid == RaidMode.NORMAL ? 1.0
                    : raid == RaidMode.HARD ? 1.6 : 2.4;
            enemies.add(raidBoss == RaidBoss.ANTI_SPIRAL
                    ? new AntiSpiral(scale, 560, 270)
                    : new Warlord(scale, 560, 270));
        } else if (wave % 10 == 0) {
            enemies.add(new Boss(wave, 500, 270));
        } else {
            enemies.add(new Enemy(wave, 490, 235));
            enemies.add(new Enemy(wave, 545, 305));
        }
        enemyNext = false;
        heroTurns = 0;
        if (!heroLine.isEmpty()) enemyLine.addAll(enemies); // round carries over
    }

    public void startRaid(RaidBoss boss, RaidMode mode) {
        raidBoss = boss;
        raid = mode;
        raidResult = "";
        defeatTimer = 0;
        turnTimer = 30;
        waveBonus = 0;
        awakenTimer = 0;
        heroLine.clear();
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
        waveBonus = 0;
        awakenTimer = 0;
        heroLine.clear();
        healHeroes();
        for (Hero h : heroes) h.resetMana();
        spawnWave();
    }

    private void payKills() {
        if (raid != null) return; // raids only pay when you win
        for (Enemy e : enemies) {
            if (e.isAlive() || e.getGems() > 0) continue; // already paid

            e.reward(e instanceof Boss ? 300 : 60 + wave);
            player.addGems(e.getGems());
            turnTimer = Math.max(turnTimer, 25); // time to see the text
        }
    }

    private void awaken() {
        ((Awakening) enemies.get(0)).awaken();
        for (Hero h : heroes) {
            if (h.isAlive()) h.healPercent(30);
        }
        awakenTimer = AwakenEffect.TICKS; // both cutscenes are 90 ticks
        heroTurns = 3;
    }

    public RaidBoss getRaidBoss() { return raidBoss; }

    public int getWaveBonus() { return waveBonus; }

    public int getRewardOre() { return rewardOre; }
    public List<Hero> getHeroes() { return heroes; }
    public List<Enemy> getEnemies() { return enemies; }
    public int getWave() { return wave; }
    public boolean isDefeated() { return defeatTimer > 0; }
    public int getDefeatTimer() { return defeatTimer; }
    public RaidMode getRaid() { return raid; }
    public String getRaidResult() { return raidResult; }
    public int getRewardGems() { return rewardGems; }
    public Gear getRewardGear() { return rewardGear; }
    public Unit getEffectCaster() { return effectTimer > 0 ? caster : null; }
    public Unit getEffectTarget() { return casterTarget; }

    // Blast hits every enemy, Group Heal covers your team, others hit one
    public List<? extends Unit> getEffectTargets() {
        if (caster != null && caster.getSkill() == Skill.GROUP_HEAL) return heroes;
        if (caster == null || caster.getSkill() == Skill.BLAST) return enemies;
        return Collections.singletonList(casterTarget);
    }
    public int getEffectAge() {
        return caster == null ? 0 : SpecialEffects.ticks(caster.getName()) - effectTimer;
    }
    public int getAwakenTimer() { return awakenTimer; }
    public SpecialDamage getSpecialDamage() { return specialDamage; }

    // how far to move the battlefield, 0 = still
    public int getShake() {
        if (deathTimer > 0) {
            return raidBoss == RaidBoss.ANTI_SPIRAL
                    ? AntiSpiralDeathEffect.shake(getDeathAge())
                    : WarlordDeathEffect.shake(getDeathAge());
        }
        if (beamTimer > 0) {
            return raidBoss == RaidBoss.ANTI_SPIRAL
                    ? AntiSpiralAttackEffect.shake(bossAwakened(), getBeamAge())
                    : BeamEffect.shake(getBeamAge());
        }
        if (awakenTimer > 0) {
            int age = AwakenEffect.TICKS - awakenTimer;
            return raidBoss == RaidBoss.ANTI_SPIRAL
                    ? AntiSpiralAwakenEffect.shake(age) : AwakenEffect.shake(age);
        }
        if (shakeTimer == 0 || shakeTimer > 6) return 0; // waits for the hit to land
        return shakeTimer % 2 == 0 ? 5 : -5;
    }

    private boolean bossAwakened() {
        return ((Awakening) enemies.get(0)).isAwakened();
    }

    // the boss's special attack: Warlord's beam or Anti Spiral's galaxies
    private int attackTicks() {
        return raidBoss == RaidBoss.ANTI_SPIRAL
                ? AntiSpiralAttackEffect.ticks(bossAwakened()) : BeamEffect.TICKS;
    }

    private void updateBeam() {
        beamTimer--;
        int hitTick = raidBoss == RaidBoss.ANTI_SPIRAL
                ? AntiSpiralAttackEffect.hitTick(bossAwakened()) : BeamEffect.HIT;

        if (beamTimer == attackTicks() - hitTick) { // the attack lands
            Unit boss = enemies.get(0);
            if (boss instanceof AntiSpiral) { // no dash
                if (boss.getMana() >= 100) boss.resetMana();
                else boss.gainMana(20);
            }
            else boss.startAttack(beamTargets.get(0));
            for (Unit t : beamTargets) {
                boss.hit(t, boss.getAttack() * boss.damagePercent() / 100);
                t.clearShot(); // no energy orb
            }
        }
        if (beamTimer == 0) turnTimer = TURN_DELAY;
    }

    public int getBeamAge() { return beamTimer > 0 ? attackTicks() - beamTimer : -1; }
    public List<Unit> getBeamTargets() { return beamTargets; }

    // keeps him on screen until the death animation takes over
    public boolean isBossStanding(Unit u) {
        return raid != null && !deathDone && u == enemies.get(0) && bossFinished();
    }

    private boolean bossFinished() {
        Enemy b = enemies.get(0);
        return b instanceof Awakening && !b.isAlive()
                && (raid == RaidMode.NORMAL || ((Awakening) b).isAwakened());
    }

    private int deathTicks() {
        return raidBoss == RaidBoss.ANTI_SPIRAL
                ? AntiSpiralDeathEffect.TICKS : WarlordDeathEffect.TICKS;
    }

    public int getDeathAge() {
        return deathTimer > 0 ? deathTicks() - deathTimer : -1;
    }

    // stops him from reappearing after the death animation
    public boolean isBossGone(Unit u) {
        return deathDone && u == enemies.get(0);
    }
}