package data;

import entity.Hero;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HeroPool {
    // name -> role, element
    private static final Map<String, String[]> INFO = new LinkedHashMap<>();
    private static final Map<String, Rarity> RARITY = new LinkedHashMap<>();

    static {
  
        add("Saitama", Rarity.DIVINE, "Fighter", "Nature");  
         
        add("Jinwoo", Rarity.SECRET, "Fighter", "Dark");
        add("Anos", Rarity.SECRET, "Fighter", "Dark");
        add("Yuji", Rarity.SECRET, "Fighter", "Dark");
        add("Frieren", Rarity.SECRET, "Fighter", "Light");
        add("Gojo", Rarity.SECRET, "Ranged", "Light");
        
        add("Rimuru", Rarity.MYTHIC, "Range", "Dark");
        add("Julius", Rarity.MYTHIC, "Ranged", "Light");    
        add("Goku", Rarity.MYTHIC, "Ranged", "Light");
        add("Sukuna", Rarity.MYTHIC, "Fighter", "Dark");
        add("Naruto", Rarity.MYTHIC, "Fighter", "Fire");
        add("Escanor", Rarity.MYTHIC, "Fighter", "Fire");
        add("Broly", Rarity.MYTHIC, "Fighter", "Nature");
        add("Vegeta", Rarity.LEGENDARY, "Ranged", "Light");
        
        add("Orihime", Rarity.LEGENDARY, "Healer", "Light");
        add("Ichigo", Rarity.LEGENDARY, "Fighter", "Dark");
        add("Itachi", Rarity.LEGENDARY, "Ranged", "Fire");
        add("Luffy", Rarity.LEGENDARY, "Tank", "Fire");
        add("King", Rarity.LEGENDARY, "Fighter", "Fire");
        add("Queen", Rarity.LEGENDARY, "Tank", "Fire");
        add("Makima", Rarity.LEGENDARY, "Healer", "Dark");
        add("Jotaro", Rarity.LEGENDARY, "Fighter", "Water");

        add("Zoro", Rarity.EPIC, "Fighter", "Nature");
        add("Kakashi", Rarity.EPIC, "Ranged", "Light");
        add("Levi", Rarity.EPIC, "Fighter", "Dark");
        add("Eren", Rarity.EPIC, "Tank", "Nature");
        add("Rengoku", Rarity.EPIC, "Fighter", "Fire");
        add("Natsu", Rarity.EPIC, "Fighter", "Fire");
        add("Edward", Rarity.EPIC, "Tank", "Light");
        
        add("Sasuke", Rarity.RARE, "Fighter", "Dark");
        add("Sanji", Rarity.RARE, "Fighter", "Fire");
        add("Ulti", Rarity.RARE, "Fighter", "Dark");
        add("Black Maria", Rarity.RARE, "Ranged", "Dark");
        add("Tanjiro", Rarity.RARE, "Fighter", "Water");
        add("Killua", Rarity.RARE, "Fighter", "Light");
        add("Gon", Rarity.RARE, "Fighter", "Nature");
        add("Light", Rarity.RARE, "Ranged", "Dark");
        add("L", Rarity.RARE, "Healer", "Water");
    }

    private static void add(String name, Rarity rarity, String role, String element) {
        INFO.put(name, new String[]{role, element});
        RARITY.put(name, rarity);
    }

    public static Hero create(String name) {
        Rarity rarity = RARITY.get(name);
        String role = INFO.get(name)[0];

        int hp, attack, cooldown;
        switch (role) {
            case "Tank":   hp = 150; attack = 10; cooldown = 40; break;
            case "Ranged": hp = 80;  attack = 18; cooldown = 50; break;
            case "Healer": hp = 100; attack = 8;  cooldown = 45; break;
            default:       hp = 120; attack = 14; cooldown = 40; // Fighter
        }

        double boost;
        switch (rarity) {
            case EPIC:      boost = 1.2;  break;
            case LEGENDARY: boost = 1.45; break;
            case MYTHIC:    boost = 1.75; break;
            case SECRET:    boost = 2.00; break; 
            case DIVINE:    boost = 2.20; break;
            default:        boost = 1.0;
        }

        return new Hero(name, rarity, role, INFO.get(name)[1],
                (int) (hp * boost), (int) (attack * boost), cooldown, 0, 0);
    }

    public static List<String> names(Rarity rarity) {
        List<String> result = new ArrayList<>();
        for (String name : RARITY.keySet()) {
            if (RARITY.get(name) == rarity) result.add(name);
        }
        return result;
    }

    public static boolean exists(String name) { return RARITY.containsKey(name); }
}