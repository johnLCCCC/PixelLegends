# Pixel Legends

A 2D pixel-art idle auto-battler in Java Swing, inspired by the Roblox game Anime Pixel Legends. No external libraries.

## Run
Open the project folder in VS Code, open `src/Main.java` and click **Run**.
Run from the project root, because asset and save paths are relative.

The game saves every 30 seconds and when you close the window.

## Folders
```
src/
  Main.java
  ui/      GameFrame, BattlePanel, StoragePanel, SummonPanel, PlayPanel, RaidPanel
  entity/  Unit, Hero, Enemy, Boss, Skill
  system/  BattleManager, SaveManager, SummonSystem
  data/    PlayerData, HeroPool, Rarity, Gear, RaidMode
  util/    SpriteLoader
assets/
  heroes/       <hero name>.png
  enemies/      Enemy.png, Boss.png
  backgrounds/  battle.png
saves/          save.properties (created automatically)
```

## Features
- Turn-based auto-battle with endless waves and a boss every 10th wave
- Mana, specials and hero banners
- Summon x1, x10, x50 with a viewable pool
- Storage: heroes, team swap, upgrades, gear
- Play menu and raid menu (raid battle not built yet)

## Add content
- **Hero:** add a line in `HeroPool` with a unique name, then add `assets/heroes/<name>.png`.
- **Gear:** add an entry in `Gear`. Update the drop chances in `RaidMode` and the Gears tab grid.
- **Special:** add an entry in `Skill`, then return it from `getSkill()`.

## Reset your data
Close the game, then delete `saves/save.properties`.

## Before sharing publicly
Replace characters and art from existing series with original ones.
