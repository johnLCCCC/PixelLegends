# AI Handoff: Pixel Legends

Give this to an AI assistant with the current source files. The code is the truth if it differs from this.

## Project
Java Swing idle auto-battler (VS Code, no libraries).

## How I want help
- Short answers, no overengineering
- Plan first, then one step at a time
- Say exactly which file and where code goes
- Give the full file when edits get confusing
- Be careful: don't leave out lines

## Design
- `GameFrame` loads and saves, `BattlePanel` draws and holds popups, `BattleManager` runs turns
- Turn order: Front L, Enemy 1, Front R, Enemy 2, Back L, Back R
- `Unit` -> `Hero`, `Enemy` -> `Boss`; specials in the `Skill` enum
- `PlayerData`: heroes, team, gems, best wave, gear counts

## Economy
| Item | Value |
|---|---|
| Wave clear | 2 + wave/5 gems, boss +30 |
| Upgrade | level x10 gems, max level 50 |
| Summon | 100 per pull (x1, x10, x50) |
| Summon rates | Mythic 0.5, Legendary 5, Epic 28, Rare 66.5 (%) |
| Duplicate refund | Rare 5, Epic 10, Legendary 25, Mythic 100 |

## Gear (boosts HP and ATK)
| Gear | Rarity | Boost |
|---|---|---|
| Iron | Rare | 10% |
| Steel | Epic | 25% |
| Dragon Armor | Legendary | 35% |
| Oni Blade | Mythic | 50% |
| Celestial Relic | Secret | 80% |

The Gears tab shows only owned gear.

## Raids
Boss: Oni Warlord with two minions. A second boss shows "Coming soon". No cooldown.

| Mode | PWR | Gems per win | Iron / Steel / Armor / Blade / Relic (%) |
|---|---|---|---|
| Normal | 2500 | 450-500 | 70 / 27.9 / 2 / 0.1 / 0 |
| Hard | 4500 | 700-750 | 60 / 34.495 / 5 / 0.5 / 0.005 |
| Nightmare | 7000 | 950-1000 | 50 / 38.99 / 10 / 1 / 0.01 |

## Status
- **Built:** battle, specials, storage, summon, saving, background, polish popups
- **Given but not yet confirmed:** gear stats and saving, Gears tab (owned only), raid menu
- **Next:** raid battle and reward popups

## Planned raid popups
- **Win:** raid name and mode, gems, gear with rarity border; buttons Raid Again and Claim
- **Lose:** defeat message; buttons Retry and Leave
- Reward is saved as soon as you win. Leaving returns to Infinite at Wave 1.
