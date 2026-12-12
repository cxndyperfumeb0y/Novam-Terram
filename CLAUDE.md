# Novam Terram: project notes

Minecraft 1.21.1 mod, NeoForge 21.1.268, TerraBlender 4.1.0.8. Package `net.candyperfumeboy.novamterram`.
Java root `src/main/java/...`, resources `src/main/resources`, generated data `src/generated/resources` (never hand-edit; run `.\gradlew runData`).

## How the user works
- The user applies delivered files, runs `.\gradlew runData`, tests in NEW worlds, pushes to GitHub.
- The assistant's sandbox cannot compile. Everything is checked statically only. Always say changes are untested.
- Every delivered file needs its exact destination folder in the caption. Java/JSON are sent individually; textures zipped with paths starting `src/main/resources/...`; cleanup is a PowerShell script (`powershell -ExecutionPolicy Bypass -File .\x.ps1` from the project root).
- If a file was also edited by the user, build from their GitHub version (stash, fetch, `git reset --hard origin/main`).
- Avoid unnecessary questions. Never send duplicate or unfinished classes.

## Standing rules
- No handbuilt structures, no new custom mobs, no ambient particles.
- No petals or leaf carpets for paulownia/wisteria. Do not re-add the maple bookshelf.
- DROPPED, never mention: Alps, Dry Forest, Cliffs/Steppe.
- ON HOLD: brewing/tea expansion, jewelry, curios, tools, gem lamps.
- Noise files go in `data/novamterram/worldgen/noise/`. Worldgen features are written in Java, not JSON.
- Textures: original pixel art in Mojang style. Script `tools/gen.py` (Python/PIL). Shape-heavy Larch assets are palette-remapped from the user's red_cedar textures. Only change the vanilla Forest biome's grass.

## Architecture
- `block/NTBlocks`: all blocks. `registerBlock(name, supplier)` also registers a BlockItem of the same name, so a standalone item must never share a block's name (crashes class init).
- `block/NTFlora`: registry of every plant (kinds: CROSS, CROSS_CUSTOM, TALL, BUSH, PETALS, LEAF_CARPET, TINTED_CARPET, SAPLING). One line in NTBlocks plus textures; datagen loops over `NTFlora.all()` for block state, item model, loot, tags, composter, creative tab. Texture names per kind are in NTFlora's comments.
- Wood sets: `NTWoodSet` / `WOOD_SETS`. Gems: `NTGem`. Rocks: `NTRockSet`.
- Datagen in `datagen/`: BlockState, ItemModel, LootTable, BlockTag, DataMap (composters, fuels), Recipe, Language (names auto-made from IDs).
- Worldgen: one feature class per biome (`AmberSands`, `OzarkForest`, `AutumnalTaiga`, `SaffronGrove`, `ThawMeadows`, `SilverbirchTaiga` (also `FallenLog`), `LarchMuskeg`, `CypressFen`, `BayouCypress`); `HighlandFeatures` is shared by two biomes. Trees via `Feature<HandTreeConfiguration>` / `TreeBuilder`. Placed features go through `NTPlacedFeatures.register(...)`; use unique placed features per biome (feature-order cycles). Biome slots via `NTSlotRules.give(...)`.
- Terrain: custom offset (`data/minecraft/worldgen/density_function/overworld/offset.json`) plus `novamterram:terrain_boosts` (e.g. `muskeg_boost`, `muskeg_swells`).
- Global loot modifiers: JSON in `data/novamterram/loot_modifiers/`, listed in `data/neoforge/loot_modifiers/global_loot_modifiers.json`.
- Gotcha: in 1.21.1 `BlockStateConfiguration` exposes the block as field `.state`, not `state()`.
- Fruit bushes: `FruitBushBlock` extends vanilla `SweetBerryBushBlock`.

## Cheap-token habits
- Prefer registries and loops over per-item lines. One file per biome. Split giant files when touched.
- Batch feedback; the assistant works best from a fresh GitHub checkout.
