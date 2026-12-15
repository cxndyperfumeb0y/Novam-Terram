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

## Golem trims, gourds, vanilla-biome revamps (added later)
- `golemtrim/`: iron golem trims (patterns rivet/band/chevron/plate; materials in `NTGolemTrims`), plating item, `GolemTrimRecipe` (stateless unit-codec recipe, so it needs `equals`/`hashCode`), events, shears dispenser, trades. Client code (layers, tint, item properties) lives in `NovamTerramClient` and `client/`. Config toggles under "features." in `Config`.
- Gourds: white pumpkin, striped squash, carved/jack-o'-lantern versions; they also make snow golem heads (attachment `GOURD_HEAD`).
- Vanilla biome revamps live in `worldgen/biome/features/` (`SavannaRevamp`, `DesertRevamp`, `TaigaRevamp`, `GloomRevamp` for Swamp/Dark Forest). Rule: KEEP the vanilla trees and add new shapes and understory on top; do not remove vanilla trees unless asked. Give every placed feature its own registry name per biome.
- Never mix two leaf types in one tree. Add-only advancements are hand-written JSON in `data/novamterram/advancement/`.

## Seals, songbird colours and biome rocks (update 29)
- Seals are the one explicitly requested exception to the "no new custom mobs" rule. Code is in `entities/custom/seal/` (entity, box-part model, renderer); textures `textures/entity/seal/seal_{grey,harbor,dark}.png` (64x64). The model, animations and sounds (vanilla dolphin/frog placeholders) have never been seen in game and may need proportion tweaks.
- Songbird colours: every Novam Terram biome and the common vanilla biomes have a line in `SongbirdColor.forBiome`. New colours must be appended at the END of the enum (birds are saved by index) and need `songbird_<name>.png` (32x32). WREN and JUNCO were added in update 29.
- Rock tags: `HAS_LIMESTONE` and `HAS_TRAVERTINE` must never share a biome. The natural-bridge feature is added once per tag, so a shared biome gets it twice and the world crashes with "Feature order cycle found". (Joshua Tree Mesa did this in updates 27-28.)
- Camel and bee are in biome spawn lists, so `NTEntityEvents` registers spawn placements for them (NeoForge logs an error otherwise).

## Plant uses and the llama/goat revamp (update 30)
- Every flower now has a use. Dyes: every flower of a colour has a `flowerToDye` recipe in `NTRecipeProvider` (check for a duplicate before adding one: a repeated save name crashes runData; tall flowers give 2). Flower honeys (honey bottle + 2 flowers: lavender, heather, goldenrod, columbine), berry pie, honeyed berries, forager's stew (tag `novamterram:forage_berries`, see `NTItemTags`), and three wreaths (8 flowers in a ring, `WreathBlock`, hung on walls). Bees already use all small and tall flowers through vanilla's flower tags. Brewing, tea and jewelry stay on hold.
- Llamas and goats: `entities/custom/herd/`. `HerdMarkingLayer` is a see-through patch layer picked from the UUID (no synced data); `NTHerdEvents` has biome coats for wild llamas, shears (llama wool, goat string, regrows in 10 minutes, stored in persistent data), feeding forage plants (tags `llama_forage`, `goat_forage`), leaping goat kids and herd defence. Spawn modifiers `goats_highlands` and `llamas_uplands`. Markings cannot be inherited, because they come from the UUID.
