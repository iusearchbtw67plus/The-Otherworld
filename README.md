# Astōpia — The Otherworld

A Minecraft Java 1.20.1 dimension and creature mod built for Minecraft Forge 47.2.0 and Java 17.

## Current status

**Development prototype — builds on GitHub Actions.** The repository contains the dimension scaffold, first-pass world generation, environmental structures, five custom creature registrations, basic behaviors, and spawn eggs. This is not yet a polished public release: custom entity textures/models, in-game QA, and balancing remain outstanding.

- Minecraft: Java Edition 1.20.1
- Forge: 47.2.0
- Java: 17
- Mod ID: `astopia`
- Dimension: `astopia:astopia`
- Main biome: `astopia:ashen_expanse`

## Installing / building

Use Java 17 and Gradle 8.8 (or a compatible Gradle 8.x installation).

```bash
gradle --no-daemon build
```

The mod JAR is produced in `build/libs/`. GitHub Actions builds every push to `main`; download the `astopia-forge-1.20.1` artifact from a successful workflow run. Install the resulting JAR in a Forge 1.20.1 instance.

## Entering Astōpia

After creating a world with the mod installed, use:

```mcfunction
/execute in astopia:astopia run tp @s 0 100 0
```

Return to the Overworld:

```mcfunction
/execute in minecraft:overworld run tp @s 0 100 0
```

The current dimension temporarily uses vanilla End noise as a floating-island/void foundation. The custom feature adds secondary rock masses and occasional spires. Ruined structures and surface deepslate hollows are procedural features in the Astōpia biome. The current rock palette is a prototype weighted selection, not a finished geological simulation.

## Creatures

Five custom entities are registered and have spawn eggs in the Creative Mode Spawn Eggs tab:

| Entity ID | Current behavior |
|---|---|
| `astopia:ghasth` | Peaceful flying mount; can be saddled and ridden. |
| `astopia:guardian_ghasth` | Ruin guardian; fires three Dragon Fireballs with a 15-second burst cooldown. Has a 1-in-8 chance to summon an Aggressive Ghasth when hurt. |
| `astopia:aggressive_ghasth` | Hostile Ghast-based creature using vanilla Ghast combat AI. |
| `astopia:skeleton_creeper` | Does not pursue; begins its fuse when a player is within 3 blocks. |
| `astopia:lost_soul` | Unarmed Vex-based spirit. Nearby creature kills awaken souls toward the player; five death-awakened souls become Vexes. Animal proximity can awaken five souls into Allays. |

Summon entities directly for testing:

```mcfunction
/summon astopia:ghasth ~ ~ ~
/summon astopia:guardian_ghasth ~ ~ ~
/summon astopia:aggressive_ghasth ~ ~ ~
/summon astopia:skeleton_creeper ~ ~ ~
/summon astopia:lost_soul ~ ~ ~
```

The spawn eggs are also available in Creative Mode. Ghasth can be saddled by using a saddle on it, then mounted by interacting again.

## World generation

- **Fragmented rock masses:** small satellite lobes and natural spires using an End Stone / Deepslate-centered palette.
- **Ruins:** small, incomplete building fragments with broken foundations, partial walls, exposed columns, and rubble.
- **Deepslate hollows:** rounded, partially buried surface shelters with sculk inside; a Warden is exceptionally rare.
- **Biome fauna:** Brown Mooshrooms, Endermites, Skeleton Horses, Phantoms, plus Astōpia creatures. Some vanilla mobs have special spawn conditions, so actual natural spawn rates should be verified in-game.

## Known limitations before a polished release

- Custom mob skins, models, and animations are not yet implemented; current entities use vanilla Ghast, Creeper, and Vex renderers.
- The dimension's terrain still relies on vanilla End noise; the planned original astro-island generator and binary-star sky are not implemented.
- Procedural structures and mob behavior have passed code compilation only; survival gameplay, multiplayer synchronization, and world-generation distribution still require in-game testing.
- Guardian placement and the rare Warden chance need gameplay balance checks.
- No dedicated quest progression, settlement system, or transport network is implemented.

## Development roadmap

1. Original Astōpia terrain and geological layers.
2. Monumental cave systems, larger formations, and modular settlements.
3. Custom binary-star sky and dimension atmosphere.
4. Exclusive entity textures, models, and animations.
5. In-game QA, spawn/balance tuning, and a tagged release.

The worldbuilding canon intentionally leaves unspecified planetary properties open. Astōpia is conceived as a vast, fragmented extraterrestrial landscape with two central stars, monumental natural forms, sparse settlements, and large stretches of empty space.
