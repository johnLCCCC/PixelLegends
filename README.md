# Pixel Legends

A 2D pixel-art idle auto-battler in Java Swing, inspired by the Roblox game Anime Pixel Legends. No external libraries.

## Run
Open the project folder in VS Code, open `src/Main.java` and click **Run**.
Run from the project root, because asset and save paths are relative.

The game saves every 30 seconds, after a raid win and when you close the window.

## Folders
```
src/
  Main.java
  ui/      GameFrame, BattlePanel, StoragePanel, GearPanel, UpgradePanel,
           SummonPanel, PlayPanel, RaidPanel, RaidResultPanel, Theme,
           SpecialEffects
  entity/  Unit, Hero, Enemy, Boss, Warlord, Minion, Skill
  system/  BattleManager, SaveManager, SummonSystem
  data/    PlayerData, HeroPool, Rarity, Gear, GearItem, Tier, RaidMode
  util/    SpriteLoader
assets/
  heroes/       <hero name>.png
  enemies/      Enemy.png, Boss.png, Warlord.png, WarlordPhase2.png
  effects/      gojo, naruto, sukuna, goku, julius, broly, saitama, vegeta,
                jinwoo, orihime, sukunaSpecial2, ichigo, jotaro, queen,
                makima, itachi, itachiEye (.png)
  gear/         IRON.png, STEEL.png, DRAGON_ARMOR.png, ONI_BLADE.png, CELESTIAL_RELIC.png
  backgrounds/  battle.png
saves/          save.properties (created automatically)
```

## Features
- Turn-based auto-battle, endless waves, boss every 10th wave
- Mana, specials, hero banners, dash effects
- Summon x1, x10, x50 with featured banner and picture pool
- Storage: heroes, team swap, upgrades, gear
- Gear: two slots, levels, tier rerolls, salvage
- Raids: one boss, three difficulties, second phase on Hard and Nightmare
- Animated specials for Gojo, Naruto, Sukuna, Goku, Julius, Broly, Saitama, Vegeta, Jinwoo, Orihime, Ichigo,
  Jotaro, Queen, Makima, Itachi and Luffy
- Special intros: cut-ins for Legendary and up
- Animated wave and boss banners

## Add content
- 
- 
- 

## Reset your data
Close the game, then delete `saves/save.properties`.

## Before sharing publicly
Replace characters and art from existing series with original ones.
