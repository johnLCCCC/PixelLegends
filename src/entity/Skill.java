package entity;

import java.util.List;

public enum Skill {
    POWER_STRIKE("Power Strike", true) {
        public void use(Unit user, List<? extends Unit> allies,
                        List<? extends Unit> foes, Unit target) {
            user.hit(target, user.getAttack() * 2);
        }
    },
    BLAST("Blast", true) {
        public void use(Unit user, List<? extends Unit> allies,
                        List<? extends Unit> foes, Unit target) {
            for (Unit f : foes) {
                if (f.isAlive()) user.hit(f, user.getAttack() * 3 / 2);
            }
        }
    },
    IRON_GUARD("Iron Guard", false) {
        public void use(Unit user, List<? extends Unit> allies,
                        List<? extends Unit> foes, Unit target) {
            user.healPercent(10);
            user.startReflect(90); // about 3 seconds
        }
    },
    GROUP_HEAL("Group Heal", false) {
        public void use(Unit user, List<? extends Unit> allies,
                        List<? extends Unit> foes, Unit target) {
            for (Unit a : allies) {
                if (a.isAlive()) a.healPercent(15);
            }
        }
    },
    RAGE("Rage", true) {
        public void use(Unit user, List<? extends Unit> allies,
                        List<? extends Unit> foes, Unit target) {
            for (Unit f : foes) {
                user.hit(f, user.getAttack() * user.damagePercent() * 3 / 200);
            }
        }
    };

    public final String label;
    public final boolean attacks; // does it move toward the enemy?

    Skill(String label, boolean attacks) {
        this.label = label;
        this.attacks = attacks;
    }

    public abstract void use(Unit user, List<? extends Unit> allies,
                             List<? extends Unit> foes, Unit target);
}