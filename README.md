# Pixel Legends

A 2D pixel-art idle auto-battler in Java Swing, inspired by the Roblox game Anime Pixel Legends. No external libraries.

## Run
Open the project folder in VS Code, open `src/Main.java` and click **Run**.
Run from the project root, because asset and save paths are relative.

Close the game with the window's **X** to save. VS Code's Stop button skips saving.

## Folders
```
src/
  Main.java
  ui/      GameFrame, BattlePanel, StoragePanel
  entity/  Unit, Hero, Enemy, Boss, Skill
  system/  BattleManager, SaveManager
  data/    PlayerData, Rarity
  util/    SpriteLoader
assets/
  heroes/       <hero name>.png
  enemies/      Enemy.png, Boss.png
  backgrounds/  battle.png
saves/          save.properties (created automatically)
```

## Features
- Auto-battle with infinite waves, a boss every 10th wave
- Melee units dash to the target, ranged units step forward
- Mana and special attacks, with a banner for hero specials
- Storage popup: view heroes, swap team, upgrade
- Gems, best wave, saving
- Pause and fast mode (1.5x)

## Add or rename content
- **Hero:** add one line in `PlayerData` with a unique name, then add `assets/heroes/<name>.png`.
- **Rename:** change the name in `PlayerData` and the PNG together. The save uses names, so a renamed hero returns to level 1.
- **Enemy type:** extend `Enemy` like `Boss` does, then spawn it in `BattleManager.spawnWave()`.
- **Special:** add an entry in `Skill`, then return it from a unit's `getSkill()`.

## Sprites
Transparent PNG, cropped tightly. Heroes face right, enemies face left. Match file names exactly, including capitals.
