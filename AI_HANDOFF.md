# AI Handoff: Pixel Legends

Give this to an AI assistant with the current source files. The code is the truth if it differs from this.

## Project
Java Swing idle auto-battler (VS Code, no libraries). Window is fixed at 700x450. Swing timers only, no multithreading. A personal game, not for publishing.

## How I want help
- Beginner friendly and short
- Plan first, then one step at a time
- No overcoding (YAGNI): reuse existing code and built-in Java, keep error handling
- Say exactly which file and where code goes
- Give the full file when edits get confusing, and don't leave out lines

## Design
- `GameFrame` loads and saves, `BattlePanel` draws and holds popups, `BattleManager` runs turns
- Each round, living heroes go in shuffled order, alternating with enemies
- Heroes hit one target (Blast hits all). Enemies hit 2 random heroes (60% each). Bosses hit all
- Mana: +20 per attack. When hit, heroes +25, enemies +20. Special at 100
- Battle pauses while a hero's banner and special effect play

## Economy
| Item | Value |
|---|---|
| Enemy kill | 60 + wave gems (boss 300) |
| Wave clear | 30 + wave x 3 gems |
| Hero upgrade | level x 10 gems, max 50 |
| Summon | 100 per pull, start with 1000 gems |
| Summon rates (%) | Divine 0.01, Secret 0.49, Mythic 1.5, Legendary 5, Epic 28, Rare 65 |
| Duplicate refund | Rare 5, Epic 10, Legendary 25, Mythic 100, Secret 500, Divine 1000 |

## Gear
Each copy is a separate item. Two slots per hero, no two of the same type.

| Gear | Boost | Level price | Reroll ore | Salvage gems/ore |
|---|---|---|---|---|
| Iron | 10% | 5 | 5 | 10 / 2 |
| Steel | 25% | 10 | 8 | 25 / 5 |
| Dragon Armor | 35% | 20 | 12 | 100 / 15 |
| Oni Blade | 50% | 40 | 20 | 300 / 40 |
| Celestial Relic | 80% | 80 | 30 | 1000 / 120 |

Level and tier rules are in `GearItem.java` and `Tier.java`.

## Raids (Oni Warlord, `RaidMode.java`)
| Mode | PWR | Gems | Ore | Enemy scale | Phase 2 |
|---|---|---|---|---|---|
| Normal | 4000 | 2000-2500 | 15-25 | 1.0 | no |
| Hard | 8000 | 4375-5000 | 30-45 | 1.6 | yes |
| Nightmare | 14000 | 6875-7500 | 60-80 | 2.4 | yes |

Hard and Nightmare gems include the +25%. Phase 2 refills HP and adds 20% attack. Warlord damage is 500% (`Warlord.damagePercent()`).

## Specials (`ui/SpecialEffects.java`, sprites in `assets/effects/`)
| Hero | Name | Effect |
|---|---|---|
| Gojo | Hollow Purple | Blue and Red merge, beam, voids |
| Naruto | Rasenshuriken | thrown orb, wind blades and dome |
| Sukuna | World Slash | crescent, then a cut across the screen |
| Goku | Kamehameha | lightning, stretched beam, shockwaves |
| Jinwoo | Arise | red knight plus purple shadow copies, cross slash, spikes |
| Orihime | Soten Kisshun | fairies, golden dome over the team, heal |

- Normal effects last 48 ticks and land at 32. Jinwoo and Orihime last 80 and land at 64.
- Names are in `Hero.getSpecialName()`. Targets are in `BattleManager.getEffectTargets()`.
- `gojo`, `naruto`, `sukuna`, `goku` use frame positions written in the code, so a new sheet needs new positions. `jinwoo.png` and `orihime.png` are single pictures.

## Status
**Confirmed working:** gems, Warlord phase 2, Gojo/Naruto/Goku upgrades.

**To test:** latest Jinwoo and Orihime specials.

**Known issues:**
- `HeroPool.create()` has no `SECRET` case, so Orihime gets Rare base HP and ATK.
- `Denji.png` and `KAIDO.png` exist but those heroes are not in `HeroPool`.

**Next:** balance raid PWR and boss damage, more hero specials.

**Later:** story mode, second raid boss, pets and shop, original characters before sharing, bigger window.
