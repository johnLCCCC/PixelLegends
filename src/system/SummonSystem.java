package system;

import data.HeroPool;
import data.PlayerData;
import data.Rarity;
import entity.Hero;
import java.util.List;
import java.util.Random;

public class SummonSystem {
    public static final int COST = 100;
    private static final Random RANDOM = new Random();

    public static class Result {
        public final Hero hero;
        public final String note;

        Result(Hero hero, String note) {
            this.hero = hero;
            this.note = note;
        }
    }

    // returns null if there are not enough gems
    public static Result summon(PlayerData player) {
        if (!player.spendGems(COST)) return null;

        List<String> names = HeroPool.names(rollRarity());
        String name = names.get(RANDOM.nextInt(names.size()));
        Hero owned = player.find(name);

        if (owned == null) {
            Hero hero = HeroPool.create(name);
            player.addHero(hero);
            return new Result(hero, "NEW!");
        }
        if (owned.isMaxLevel()) {
            player.addGems(50);
            return new Result(owned, "MAX LEVEL: +50 gems");
        }
        owned.levelUp();
        return new Result(owned, "DUPLICATE: level up!");
    }

    public static int rate(Rarity r) {
        switch (r) {
            case MYTHIC:    return 2;
            case LEGENDARY: return 10;
            case EPIC:      return 28;
            case RARE:      return 60;
            default:        return 0;
        }
    }

    private static Rarity rollRarity() {
        int roll = RANDOM.nextInt(100);
        int total = 0;
        for (Rarity r : Rarity.values()) {
            total += rate(r);
            if (roll < total) return r;
        }
        return Rarity.RARE;
    }
}