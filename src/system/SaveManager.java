package system;

import data.PlayerData;
import entity.Hero;
import java.io.*;
import java.util.Properties;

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

        for (Hero h : player.getHeroes()) {
            int level = Integer.parseInt(p.getProperty(h.getName() + ".level", "1"));
            while (h.getLevel() < Math.min(level, Hero.MAX_LEVEL)) h.levelUp();
        }

        for (int i = 0; i < player.getHeroes().size(); i++) {
            String name = p.getProperty("slot" + i);
            for (Hero h : player.getHeroes()) {
                if (h.getName().equals(name)) {
                    player.swapIn(h, i);
                    break;
                }
            }
        }
    }
}