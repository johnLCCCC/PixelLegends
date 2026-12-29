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
- Keep replies short and relevant
- For effects, show a preview picture when possible
- For specials: draw it in code first. If I don't like it, we make a sprite sheet and build around it

## Design
- `GameFrame` loads and saves, `BattlePanel` draws and holds popups, `BattleManager` runs turns
- Each round, living heroes go in shuffled order, alternating with enemies
- Heroes hit one target (Blast hits all). Enemies hit 2 random heroes (60% each). Bosses hit all
- Mana: +20 per attack. When hit, heroes +25, enemies +20. Special at 100
- Battle pauses while a hero's banner and special effect play, and during the wave banner
- Wave banner is `drawWaveBanner` in `ui/BattlePanel.java` (40 ticks, gold for waves, red for bosses)

## Economy
| Item | Value |
|---|---|
| Enemy kill | 60 + wave gems (boss 300) |
| Wave clear | 30 + wave x 3 gems |
| Hero upgrade | level x 10 gems, max 50 |
| Summon | 100 per pull, start with 1000 gems |
| Summon rates (%) | Divine 0.01, Secret 0.05, Mythic 0.5, Legendary 4, Epic 30, Rare 65.44 (from `SummonSystem.rate()`) |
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

## Specials
| Hero | Rarity | Name | Intro | Effect |
|---|---|---|---|---|
| Jinwoo | Divine | Arise | banner, then cutscene | knight stays beside him, three sword waves, cleave, pixel explosion |
| Orihime | Secret | Soten Kisshun | banner, then calm cutscene | fairies, glass dome drawn in code, heal |
| Gojo | Mythic | Hollow Purple | cut-in (purple) | Blue and Red merge, beam, voids |
| Sukuna | Mythic | World Slash | cut-in (red) | crescent, then a cut across the screen |
| Naruto | Mythic | Rasenshuriken | cut-in (blue) | thrown orb, wind blades and dome |
| Goku | Mythic | Kamehameha | cut-in (cyan) | lightning, beam, shockwaves |
| Julius | Mythic | Chrono Stasis | cut-in (light blue) | time stops, gray wave, giant clock shatters |
| Broly | Mythic | Gigantic Meteor | cut-in (green) | ground cracks, orb grows into a meteor, explosion, quake |
| Saitama | Mythic | Serious Punch | flash step, then cut-in (gold) | silent pause, jab, shockwave, dust, flashes back |
| Vegeta | Legendary | Final Flash | simple cut-in (yellow) | golden lightning, fast beam, shockwaves, shake |
| Ichigo | Legendary | Getsuga Tensho | simple cut-in | growing red crescent, slash, shake |
| Jotaro | Legendary | Ora Ora Rush | simple cut-in | Stand, punch barrage, giant fist, shake |
| Queen | Legendary | Iron Guard | simple cut-in | hex shield, particles, shake; heal and reflect |
| Makima | Legendary | Contract of Control | simple cut-in, then eye close-up | chains to the whole team, rings, heal bursts |
| Itachi | Legendary | Amaterasu | simple cut-in, then crows and eye | red dim, activation rings, black flames on all enemies |
| Luffy | Legendary | Gear Second | simple cut-in | pink body glow, steam, shockwave, shake; heal and reflect |
| King | Legendary | Imperial Flame Dragon | simple cut-in | flame wings, fire dragon dives on one enemy, orange silhouette hit, shake |

- Effects are in `ui/SpecialEffects.java`, sprites in `assets/effects/`. Cut-ins are `drawCutIn` in `ui/BattlePanel.java` and replace the banner.
- Normal effects last 48 ticks and land at 32. Julius lasts 72 (24 frozen). Jinwoo and Orihime last 80 and land at 64.
- Vegeta uses Goku's `drawBeam`. `release`, `cap` and `zoom` in `Effect` tune speed and sprite size.
- Saitama: `Hero.introTicks()` adds 10 ticks before the cut-in, `flashStep()` in `BattlePanel` moves him, `drawSeriousPunch` draws the hit.
- `saitama.png` was re-spaced so frames don't overlap. Don't replace it with the original image.
- Jinwoo and Orihime cutscenes are `drawAriseScene` and `drawSotenScene`.
- Keep `jinwoo.png` and `orihime.png`: the effect is only registered if its file loads.
- Jinwoo uses one knight sprite on purpose. Extra generated sprites did not match.
- Names are in `Hero.getSpecialName()`. Targets are in `BattleManager.getEffectTargets()`.
- All sheets except Gojo, Jinwoo, Orihime and Itachi use frame positions written in the code, so a new sheet needs new positions. Itachi's are in his drawing methods (flames 24x32, crows 16x12).
- Queen: `drawQueenGuard`, `drawQueenParticles`. `queen.png` isn't drawn, but the effect only registers if it loads.
- Makima: `drawContract`, `drawContractSprites`, `drawChain`, `drawEyes`. Sheet is `assets/effects/makima.png`; chains are code.
- Itachi: `drawAmaterasu`, `drawCrows`, `drawActivation`, `drawFlameEye`. `itachiEye.png` is optional; without it a code-drawn flame eye shows.
- Luffy: `drawSecondGear`, `drawPuff`. All code, no sheet.
- King: `drawDragon`, `drawWing`, `drawFlame`, `drawSilhouette`. Sheet is `assets/effects/king.png`; wings are code.
- Style: pixel look (blocky shapes, solid colors). Intro strength goes Mythic < Secret < Divine.

## Status
**Confirmed working:** gems, Warlord phase 2, Gojo/Naruto/Goku upgrades, Gojo cut-in, new wave banner, Vegeta Final Flash, Orihime base stats (`SECRET` boost 2.00).

**To test:** Saitama's flash step and Serious Punch (compiled and checked as still frames only).

**Not yet confirmed in game:** Itachi (latest crows, rings and eye), Makima with her new sheet, Luffy, King.

**Known issues:**
- Makima's chains and rings look crowded. Offered fix: thinner chains, smaller rings around the waist.
- `Denji.png` and `KAIDO.png` exist but those heroes are not in `HeroPool`.

**Next:** test the items above, then balance raid PWR and boss damage.

**Later:** story mode, second raid boss, pets and shop, original characters before sharing, bigger window.