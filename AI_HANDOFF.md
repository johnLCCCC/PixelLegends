# AI Handoff: Pixel Legends

Give this file to an AI assistant before asking for help. Attach the current source files too. They are the truth if they differ from this.

## Project
Java Swing idle auto-battler (VS Code, no libraries), modeled on the game system of Roblox's Anime Pixel Legends.

## How I want help
- Short answers, no overengineering
- Plan first, then one step at a time
- Say exactly which file and where code goes
- Give the full file when edits get confusing

## Flow
`Main` -> `GameFrame` (loads save, saves on close) -> `BattlePanel` (33 ms timer, drawing, buttons, popup) -> `BattleManager` (combat, waves)

`PlayerData` is shared by battle and `StoragePanel`.

## Design
- `Unit` (abstract) -> `Hero`, `Enemy` -> `Boss`
- Units supply `getSpriteFolder()`, `getColor()`, `getSpriteHeight()`, `isMelee()`, `getSkill()`, `showsBanner()`
- `Skill` enum: each entry has its own `use()`
- Melee = enemies, Tank and Fighter heroes. Other hero roles are ranged.
- Team = first 4 heroes. Index 0 front top, 1 front bottom, 2 back top, 3 back bottom (UI names: Front L, Front R, Back L, Back R)
- Targeting: first living unit in the opposing list

## Current values
These are the values from the guide. I may have tuned some.

| Item | Value |
|---|---|
| Enemy | HP 50+15w, ATK 5+2w, cooldown 45 ticks |
| Boss (every 10th wave) | HP x5, ATK x1.5, cooldown 60 |
| Wave clear | 20+5w gems, boss +200 |
| Upgrade | costs level x50, +15 HP, +2 ATK |
| Dash length | `DASH = 8` ticks |
| Mana | +20 attacking, +10 when hit, special at 100 |

| Role | Special |
|---|---|
| Fighter | Power Strike: 2x damage |
| Ranged | Blast: 1.5x damage to all enemies |
| Tank | Iron Guard: heals 10%, reflects 50% for about 3 s |
| Healer | Group Heal: heals living allies 15% |
| Enemies | Rage: 1.5x damage |

## Heroes
I am renaming them, so check `PlayerData.java` for current names, roles and stats. Names must be unique and match the PNG names.

## Status
- **Working earlier:** auto-battle, waves, boss, dash animation, HP bars, team cards, Storage, saving, background, pause
- **Added recently, confirm they run:** mana bar, specials, hero banner, 1.5x speed
- **Placeholders:** Summon and Shop buttons, Story and Raids modes, Pets and Gears tabs
- **Next:** Summon (see `ROADMAP.md`)
