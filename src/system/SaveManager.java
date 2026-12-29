package system;

import data.Gear;
import data.GearItem;
import data.HeroPool;
import data.PlayerData;
import entity.Hero;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class SaveManager {
    private static final File FILE = new File("saves/save.properties");

    public static void save(PlayerData player) {
        Properties p = new Properties();
        p.setProperty("gems", String.valueOf(player.getGems()));
        p.setProperty("ore", String.valueOf(player.getOre()));
        p.setProperty("bestWave", String.valueOf(player.getBestWave()));

        int i = 0;
        for (Hero h : player.getHeroes()) {
            p.setProperty("slot" + i++, h.getName());
            p.setProperty(h.getName() + ".level", String.valueOf(h.getLevel()));
        }

        List<GearItem> items = player.getItems();
        p.setProperty("items", String.valueOf(items.size()));
        for (int n = 0; n < items.size(); n++) {
            GearItem item = items.get(n);
            p.setProperty("item" + n, item.type.name());
            p.setProperty("item" + n + ".data", item.toData());

            Hero wearer = player.wearerOf(item);
            if (wearer != null) {
                int slot = wearer.getItem(0) == item ? 0 : 1;
                p.setProperty("item" + n + ".owner", wearer.getName() + ":" + slot);
            }
        }

        FILE.getParentFile().mkdirs();
        try (FileWriter out = new FileWriter(FILE)) {
            p.store(out, "Pixel Legends save");
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    public static void load(PlayerData player) {
        if (!FILE.exists()) return;

        Properties p = new Properties();
        try (FileReader in = new FileReader(FILE)) {
            p.load(in);
        } catch (IOException e) {
            System.out.println("Load failed: " + e.getMessage());
            return;
        }

        // replace the starting gems instead of adding on top of them
        player.addGems(Integer.parseInt(p.getProperty("gems", "0")) - player.getGems());
        player.addOre(Integer.parseInt(p.getProperty("ore", "0")));
        player.recordWave(Integer.parseInt(p.getProperty("bestWave", "1")));

        List<Hero> saved = new ArrayList<>();
        for (int i = 0; p.getProperty("slot" + i) != null; i++) {
            String name = p.getProperty("slot" + i);
            if (!HeroPool.exists(name)) continue;

            Hero h = HeroPool.create(name);
            int level = Integer.parseInt(p.getProperty(name + ".level", "1"));
            while (h.getLevel() < Math.min(level, Hero.MAX_LEVEL)) h.levelUp();
            saved.add(h);
        }
        player.restore(saved);

        if (p.getProperty("items") != null) loadItems(p, player);
        else loadOldGear(p, player);
    }

    private static void loadItems(Properties p, PlayerData player) {
        int count = Integer.parseInt(p.getProperty("items"));
        for (int n = 0; n < count; n++) {
            player.addGear(Gear.valueOf(p.getProperty("item" + n)), 1);
            GearItem item = player.getItems().get(player.getItems().size() - 1);
            item.fromData(p.getProperty("item" + n + ".data", "0,D,0,0,0"));

            String owner = p.getProperty("item" + n + ".owner");
            if (owner == null) continue;
            String[] part = owner.split(":");
            Hero h = player.find(part[0]);
            if (h != null) player.equip(h, Integer.parseInt(part[1]), item);
        }
    }

    // converts saves made before gear became separate items
    private static void loadOldGear(Properties p, PlayerData player) {
        for (Gear g : Gear.values()) {
            player.addGear(g, Integer.parseInt(p.getProperty("gear." + g.name(), "0")));
        }
        for (Hero h : player.getHeroes()) {
            for (int slot = 0; slot < 2; slot++) {
                String fallback = slot == 0
                        ? p.getProperty(h.getName() + ".gear", "NONE") : "NONE";
                String name = p.getProperty(h.getName() + ".gear" + slot, fallback);

                for (GearItem item : player.getItems()) {
                    if (item.type.name().equals(name) && player.wearerOf(item) == null) {
                        player.equip(h, slot, item);
                        break;
                    }
                }
            }
        }
    }
}