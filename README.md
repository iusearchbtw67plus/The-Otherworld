# Astōpia — The Otherworld

A Minecraft Java 1.20.1 dimension mod built for Minecraft Forge 47.2.0 and Java 17.

## Current milestone: 0.1.0 — dimension scaffold

This first milestone establishes the Forge project and registers the dimension through data-pack resources.

- Dimension ID: `astopia:astopia`
- Target: Minecraft Java 1.20.1
- Mod loader: Minecraft Forge 47.2.0
- Java: 17

### Entering the dimension

After launching a world with the mod installed, use:

```mcfunction
/execute in astopia:astopia run tp @s 0 100 0
```

Return to the Overworld with:

```mcfunction
/execute in minecraft:overworld run tp @s 0 100 0
```

### World-generation status

The current generator intentionally uses Minecraft's End noise settings as a temporary technical prototype. It provides an initial void-and-island environment, but it is **not** the final Astōpia terrain.

The following canon elements remain design requirements for future milestones:

- Fragmented astro-islands and separated landmasses.
- Natural towers, monumental caverns and vertical navigation.
- Small settlements integrated into unusual geology.
- A sky presentation that communicates the binary-star system.
- No assumptions about gravity, atmosphere, temperature, species or orbital mechanics until those systems are designed.

### Build

Requirements: JDK 17 and Gradle 8.x.

```bash
gradle build
```

The mod jar is produced in `build/libs/`.

For development, import this Gradle project into IntelliJ IDEA or Eclipse with the ForgeGradle plugin.

## Roadmap

1. **0.1.0** — Forge project and registered dimension scaffold.
2. **0.2.0** — original fragmented terrain generation.
3. **0.3.0** — Astōpia blocks, geology and environmental palette.
4. **0.4.0** — towers, caverns and modular settlements.
5. **0.5.0** — custom sky rendering and binary-star visual treatment.
6. **0.6.0** — exploration mechanics and inter-region traversal.

The specification supplied for Astōpia is the canon reference. Unspecified world properties are intentionally left open.
