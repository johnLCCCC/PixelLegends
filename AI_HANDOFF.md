# AI Handoff: Pixel Legends

Give this to an AI assistant with the current source files. The code is the truth if it differs from this.

## Project
Java Swing idle auto-battler (VS Code, no libraries). Window is fixed at 700x450; resize or full screen is left for final polish. No multithreading (Swing timers only).

## How I want help
- Short answers, no overengineering
- Plan first, then one step at a time
- Say exactly which file and where code goes
- Give the full file when edits get confusing
- Be careful: don't leave out lines

## Design
- `GameFrame` loads and saves, `BattlePanel` draws and holds popups, `BattleManager` runs turns
- Turn order: Front L, Enemy 1, Front R, Enemy 2, Back L, Back R
- Heroes hit one target. Enemies hit 2 random heroes (60% each). Bosses hit all.
- `PlayerData`: heroes, team, gems, ore, best wave, gear items
- Popups share a gradient and particle style from `Theme`; close button is a small red X top right

## Economy
| Item | Value |
|---|---|
| Wave clear | 2 + wave/5 gems, boss +30 |
| Hero upgrade | level x10 gems, max 50 |
| Summon | 100 per pull |
| Summon rates (%) | Mythic 0.5, Legendary 5, Epic 28, Rare 66.5 |
| Duplicate refund | Rare 5, Epic 10, Legendary 25, Mythic 100 |

## Gear
Each copy is a separate item. Two slots per hero, no two of the same type. Gear raises HP, ATK and so PWR.

| Gear | Boost | Level price | Reroll ore | Salvage gems/ore | Step +6 to +10 |
|---|---|---|---|---|---|
| Iron | 10% | 5 | 5 | 10 / 2 | 6% |
| Steel | 25% | 10 | 8 | 25 / 5 | 8% |
| Dragon Armor | 35% | 20 | 12 | 100 / 15 | 10% |
| Oni Blade | 50% | 40 | 20 | 300 / 40 | 14% |
| Celestial Relic | 80% | 80 | 30 | 1000 / 120 | 20% |

- **Level (max 10):** costs next level x price. Levels 1-5 add 5% of base each.
- **Levels 6-10:** cost x4, plus one unworn duplicate.
- **Tier reroll:** never goes down. Guaranteed S at 150 rerolls, SSS at 1000.

| Tier | D | C | B | A | S | SS | SSS |
|---|---|---|---|---|---|---|---|
| Chance % | 55 | 28 | 10.7 | 5 | 1 | 0.25 | 0.05 |
| Multiplier | 1 | 1.1 | 1.2 | 1.35 | 1.5 | 1.75 | 2 |

- **Salvage:** unworn only, also returns half the ore spent on rerolls.

## Raids (Oni Warlord)
| Mode | PWR | Gems | Ore | Iron / Steel / Armor / Blade / Relic (%) |
|---|---|---|---|---|
| Normal | 2500 | 450-500 | 15-25 | 70 / 27.9 / 2 / 0.1 / 0 |
| Hard | 4500 | 700-750 | 30-45 | 60 / 34.495 / 5 / 0.5 / 0.005 |
| Nightmare | 7000 | 950-1000 | 60-80 | 50 / 38.99 / 10 / 1 / 0.01 |

- No cooldown. Win returns to Infinite after 5 s, or Raid Again.
- Enemy scale 1.0 / 1.6 / 2.4. I set Warlord damage to 500% for now.
- Minions were to be removed (Warlord HP 1400). Check the code.

## Status
**Confirm these run:** dash effects, raid win auto-return and X, moving backgrounds on all panels, Upgrade screen width fix, raid arrow limits.

**Placeholders:** Shop, Pets, Story, second raid boss.
