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
        int refund;
        switch (owned.getRarity()) {
            case DIVINE:    refund = 1000; break;
            case SECRET:    refund = 500; break;
            case MYTHIC:    refund = 100; break;
            case LEGENDARY: refund = 25;  break;
            case EPIC:      refund = 10;  break;
            default:        refund = 5;
        }
        player.addGems(refund);
        return new Result(owned, "+" + refund + " gems");
    }

    public static double rate(Rarity r) {
        switch (r) {
            case DIVINE:    return 0.01;
            case SECRET:    return 0.49;
            case MYTHIC:    return 1.5;
            case LEGENDARY: return 5;
            case EPIC:      return 28;
            case RARE:      return 65;
            default:        return 0;
        }
    }

    private static Rarity rollRarity() {
        double roll = RANDOM.nextDouble() * 100;
        double total = 0;
        for (Rarity r : Rarity.values()) {
            total += rate(r);
            if (roll < total) return r;
        }
        return Rarity.RARE;
    }
}