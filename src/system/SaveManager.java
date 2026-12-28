package system;

import data.HeroPool;
import data.PlayerData;
import entity.Hero;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import data.HeroPool;
import java.util.ArrayList;
import java.util.List;
import data.Gear;


public class SaveManager {
    private static final File FILE = new File("saves/save.properties");

    public static void save(PlayerData player) {
        Properties p = new Properties();
        p.setProperty("gems", String.valueOf(player.getGems()));

        int i = 0;
        for (Hero h : player.getHeroes()) {
            p.setProperty("slot" + i++, h.getName());
            p.setProperty(h.getName() + ".level", String.valueOf(h.getLevel()));
            p.setProperty("bestWave", String.valueOf(player.getBestWave()));
            p.setProperty(h.getName() + ".gear", h.getGear().name());
        }

        for (Gear g : Gear.values()) {
            p.setProperty("gear." + g.name(), String.valueOf(player.getGearCount(g)));
        }

        FILE.getParentFile().mkdirs();
        try (FileWriter out = new FileWriter(FILE)) {
            p.store(out, "Pixel Legends save");
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    public static void load(PlayerData player) {
        if (!FILE.exists()) return; // first time playing

        Properties p = new Properties();
        try (FileReader in = new FileReader(FILE)) {
            p.load(in);
        } catch (IOException e) {
            System.out.println("Load failed: " + e.getMessage());
            return;
        }

        player.addGems(Integer.parseInt(p.getProperty("gems", "0")));
        player.recordWave(Integer.parseInt(p.getProperty("bestWave", "1")));

        List<Hero> saved = new ArrayList<>();
        for (int i = 0; p.getProperty("slot" + i) != null; i++) {
            String name = p.getProperty("slot" + i);
            if (!HeroPool.exists(name)) continue; // old or renamed hero

            Hero h = HeroPool.create(name);
            int level = Integer.parseInt(p.getProperty(name + ".level", "1"));
            while (h.getLevel() < Math.min(level, Hero.MAX_LEVEL)) h.levelUp();
            h.equip(Gear.valueOf(p.getProperty(name + ".gear", "NONE")));
            saved.add(h);
        }
        for (Gear g : Gear.values()) {
            player.addGear(g, Integer.parseInt(p.getProperty("gear." + g.name(), "0")));
        }
        player.restore(saved);
    }
}