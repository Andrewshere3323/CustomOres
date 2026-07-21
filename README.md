# CustomOres

A Paper **1.21.1** plugin that adds configurable custom ores which generate in the world
and drop custom-textured items. Ore item textures **and** the resource pack are generated
automatically by the plugin.

## Features

- **Config-driven custom ores** — define ores in `config.yml` (block appearance, drop item,
  CustomModelData, color, Y-range, vein size, spawn chance, XP, replaceable blocks).
- **World generation for Iris worlds** — ores are injected by post-processing newly generated
  chunks in the configured world (default `IrisSigmaWorld`). This works with the Iris generator,
  which bypasses vanilla ore generation. Placed ore positions are stored in each chunk's
  persistent data container, so mined ores are identified reliably (no confusion with natural blocks).
- **Automatic resource pack generation** — `ResourcePackGenerator` procedurally draws a 16x16
  PNG gem texture per ore, writes the item model JSONs, and writes the vanilla item override
  files that wire up `CustomModelData`. Output goes to `plugins/CustomOres/resource_pack/`.
- **Manager framework** — `ModelManager`, `OreManager`, plus scaffolding `ArmorManager`,
  `WeaponManager`, and `ThemeManager` for future themed gear.

## Commands

`/customores` (aliases `/co`, `/ores`), permission `customores.admin`:

- `reload` — reload config and all managers.
- `genpack` — (re)generate the resource pack.
- `list` — list registered ores.
- `give <ore> [amount]` — give yourself a custom ore item (for testing).

## Building

Requires **JDK 21** and Maven:

```bash
mvn clean package
```

The plugin jar is produced at `target/CustomOres-1.0.0.jar`.

## Installation

1. Drop the jar into your server's `plugins/` folder and start the server (Paper 1.21.1).
2. Edit `plugins/CustomOres/config.yml` — set `generation.world` to your Iris world and tune ores.
3. Run `/customores reload`.
4. The resource pack is generated (by default on startup) at `plugins/CustomOres/resource_pack/`.
   Zip that folder and apply it as a server or client resource pack so the custom item textures show.

## Notes

- The ore's in-world block uses a vanilla block material (its appearance). The custom look is on
  the dropped item via `CustomModelData` + generated texture. Change `block-material` per ore to
  taste.
- Ores only generate in **newly generated** chunks after the plugin is installed.
