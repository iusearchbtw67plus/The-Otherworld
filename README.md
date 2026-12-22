# Astōpia — The Otherworld

A Minecraft Java 1.20.1 dimension mod built for Minecraft Forge 47.2.0 and Java 17.

## Current milestone: 0.2.0 — hybrid fragmented terrain prototype

This milestone introduces Astōpia's first custom procedural terrain layer.

- Dimension ID: `astopia:astopia`
- Target: Minecraft Java 1.20.1
- Mod loader: Minecraft Forge 47.2.0
- Java: 17
- Custom biome: `astopia:ashen_expanse`

### Entering the dimension

After launching a world with the mod installed, use:

```mcfunction
/execute in astopia:astopia run tp @s 0 100 0
```

Return to the Overworld with:

```mcfunction
/execute in minecraft:overworld run tp @s 0 100 0
```

### Hybrid geography — implementation status

The current terrain architecture combines two layers:

1. Minecraft's End noise settings provide the large-scale floating-island and void foundation.
2. The custom `astopia:fragmented_rock` placed feature adds smaller satellite rock masses and occasional narrow natural spires in open air.

The custom biome `astopia:ashen_expanse` is assigned to the dimension and hosts the terrain and ruin features. A second procedural feature places small abandoned building attempts only when it finds a solid rock surface: broken 5–9 block footprints, partial wall runs, uneven corner columns, missing entrances, isolated roof/lintel remnants and scattered rubble. The structures deliberately vary in height and completeness, using cracked End Stone masonry with restrained Deepslate, Soul Soil and rare Magma accents. They are sparse and never form intact, repetitive houses. The feature now uses a first-pass vanilla geological palette: End Stone is the dominant rock, Deepslate is weighted toward lower elevations, Soul Sand and Soul Soil appear as uncommon deposits, Magma Blocks form sparse hot inclusions, and Ancient Debris is exceptionally rare. These are procedural material weights for the prototype, not yet a full layered geology or vein system.

**Known limitations:** this is an early procedural prototype, not the final geography. The current palette is distributed by weighted block selection rather than coherent geological strata or connected ore veins. It does not yet generate monumental cave networks, large connected astro-islands, designed settlements, custom planetary regions, or the binary-star sky. The ruins are environmental fragments, not populated towns or evidence of a defined civilization history. The End noise settings remain a temporary foundation and will be replaced as the original terrain system matures.

### Build

Requirements: JDK 17 and Gradle 8.x.

```bash
gradle build
```

The mod jar is produced in `build/libs/`.

GitHub Actions also builds the project on pushes and pull requests. Download the `astopia-forge-1.20.1` artifact from a successful workflow run.

For development, import this Gradle project into IntelliJ IDEA or Eclipse with the ForgeGradle plugin.

## Roadmap

1. **0.1.0** — Forge project and registered dimension scaffold.
2. **0.2.0** — hybrid fragmented terrain prototype: custom biome, satellite rock masses and natural spires.
3. **0.3.0** — original noise-based astro-islands and Astōpia geological palette.
4. **0.4.0** — monumental caverns, vertical formations and modular settlements.
5. **0.5.0** — custom sky rendering and binary-star visual treatment.
6. **0.6.0** — exploration mechanics and inter-region traversal.

The specification supplied for Astōpia is the canon reference. Unspecified world properties are intentionally left open.
