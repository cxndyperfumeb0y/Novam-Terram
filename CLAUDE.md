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

## Placement and tree fixes (update 31)
- Fjord Coast spawns ONLY next to cold oceans: temperature band -0.80..-0.26 (`NTSpecialPlacement`) plus a matching `fjord_boost` mask; vanilla neighbours limited to taiga, snowy and stony/cold coast biomes. Joshua Tree Mesa now follows the mesa/badlands climate (`JOSHUA_T_MIN` hot and dry, vanilla badlands only) and is tagged `IS_BADLANDS`. Andean heights are ~10% lower.
- Cranberry Bog is flatter and wetter (`bog_boost` density function, more pools, fewer hummocks, thinner sphagnum) and has extra spiders. Meltwater Basin has kettle dips (`meltwater_boost`, noise `meltwater_kettles`). Both are added inside `terrain_boosts.json`.
- `ORANGE_AUTUMNAL_LEAVES` and `WILLOW_LEAVES` are no longer used in worldgen (weeping willow leaves replace them). The blocks are still registered but hidden from the creative tab; delete only if the user asks.
- Vanilla Swamp has no willows now: rare wisteria and rare huge red/brown mushrooms instead. Old-growth taigas get no red spruce or frost spruce. Blackwood Forest is named "The Blackwoods" in language and advancement text (registry ids unchanged).
- New tree classes: `MatorralTree` (dome, umbrella, column; replaces the olive shrubs in Matorral Hills), `KarstTree` (tower, terrace, leaner), `SaguaroCactus` (Joshua Tree Mesa; vanilla cactus blocks, 1.21.1 has no cactus flower).

## Herd, faun, bear and seal pass (update 34)
- Goats vs spectacled bears: `GoatCharge` (brain walk-target charge, goats have no goals). Bears never target goats (`LivingChangeTargetEvent`). Goat coats: `GoatCoatLayer` re-renders the vanilla goat texture tinted (about 4 in 10 stay vanilla), under `HerdMarkingLayer` (5 markings per species now; llama socks/mask are UV-aware, goat dapple/frost are blobs).
- Faun: coats DARK, DUN, SPOTTED, ASH appended to `FaunCoat` (append only). `FaunCoat.forBiome(..., random)`. Head turn limited (45 deg yaw, 25 pitch, slower speed) and eased in `FaunModel` via `FaunEntity.smoothLook`.
- Brown bears: coats 1-3 redrawn as chestnut, grizzly and blond (derived from brown_bear.png by `/home/claude/tex/bear.py`). Brown bear cubs now ride on an adult's back like polar/panda/spectacled cubs.
- Seals: 7 coats (grey, harbor, dark, ringed, leopard, sand, silver), `SealEntity.setCoat` mods by 7. Cheeks and whisker dots were removed from the texture (too cute).

## Goat behaviour, bell, spawns and golem trim art (update 36)
- `GoatBehaviours` (all timed checks, staggered per goat): dawn/dusk climbing and bedding down on high ground, rank-based herd leader (belled goat outranks), horned-goat duels (non-harmful butts; much more often in the rut = days 18-23 of every 24, when they also break leaves/snow), alarm bleats (horned goats charge monsters except creepers, everyone else runs), wheat trust (3 feedings), shelter from rain/snow, freeze immunity, half fall damage. `GoatCharge.charge(goat, target, harmful)`.
- Goat bell: item `goat_bell` (gold nuggets + iron nugget), synced attachment `NTGolemTrims.GOAT_BELL` (owner UUID), `GoatBellLayer` draws it (position set by eye, never seen), sneak + empty hand removes it. Shepherd villagers sell it. No handbuilt goat pens (rule: no handbuilt structures).
- Spawns: `goats_peaks` (Andean Hills, weight 12, 3-6) and `goats_fjord_karst` (Fjord Coast, Karst Jungle, weight 5, 2-3).
- Golem trim templates were redrawn in the vanilla style (tilted chipped tablet, cyan glyph, `/home/claude/tex/trims.py`), the trim overlay icons got lit/shaded edges, and the golem trim masks (`entity/golem_trim/*.png`) got noise.

## Biome coats, burrows, bees, villagers, terrain (update 37)
- `entities/custom/coats/`: pig, cow, chicken, turtle and wolf coats are vanilla textures tinted by `VanillaCoatLayer`; the coat number lives in the synced attachment `NTGolemTrims.MOB_COAT` (-1 unset, 0 vanilla), rolled by biome in `MobCoatEvents.onJoin`, inherited from a parent on breeding. Tamed wolves and saddled pigs skip the layer. Natural sheep get biome wool colours.
- Rabbit burrows: `RabbitBurrow` feature (fixed layout, east tunnel) added to rabbit biomes by `BurrowFeatures`; `NTRabbitEvents` sends hunted or sleepy rabbits into a burrow chamber (no-AI while hidden).
- Bees now also visit berry bushes (BUSH plants) and the blossoming leaves via `#minecraft:flowers`.
- Villager trades vary by village type (`NTTrades.biomeFlavour`).
- Terrain: karst, fjord, heath, chaparral, appalachian, royal noises got finer octaves; mesa tops flatter; muskeg smoother.

## Removals, taiga/fen/carr overhauls, tags (update 38)
- DROPPED, never bring back or mention: the spout and tree-sap system (SpoutBlock is an empty stub; MAPLE_SPOUT, all saps, all syrups and the syrup block are gone), jewelry (no further work), the Seagrass Shelf biome, thick great oaks in the plains, coats for pigs, cows and chickens (only turtle and wolf coats and biome sheep wool remain), red spruce anywhere in the vanilla Swamp or vanilla taigas.
- Vanilla taigas now use vanilla spruce fallen logs (`FALLEN_SPRUCE_KEY`) and spruce snags (`TAIGA_SNAG_KEY`). New `BlackSpruceTree` (ragged bare lower trunk, dense narrow club top) is added ONLY to vanilla Taiga and Snowy Taiga (plus a few in Silverbirch Taiga and Larch Muskeg).
- Fjord Coast: placement `FJORD_C_MIN/MAX = -0.19..0.03` and the `fjord_boost` continentalness ramps match it, so it is a thin coastal slice beside cold ocean only (no fjord terrain inland).
- Royal Forest is now a valley grove: it takes the temperate part of the vanilla cherry grove and meadow slots (`NTOverworldRegion`). Displayed as "Royal Grove"; Cypress Fen is displayed as "Cypress Swamp"; Amber Sands as "Amber Badlands". Registry ids never change.
- Cypress Fen: fewer bald cypresses, plus `FenTree` styles TUPELO, POND, BUTTONBUSH. Alder Carr: pools, hummocks, moss, hollow logs, fungi, flowers, and `FenTree` CLUMP (multi-stem alder) and sallow thickets. Cranberry Bog: `bog_boost` now flattens toward offset -0.525 with a small `bog_hummocks` noise (no spruce, fewer larches). Larch Muskeg restricted (erosion 0.72+, middle weirdness; `muskeg_boost` mask matches). Meltwater Basin widened (placement and `meltwater_boost` masks match). Karst Jungle placement and `karst_boost` masks widened together. Dark Forest: taller dark oaks added (`DARK_FOREST_TALL_OAK_KEY`), large ferns rarer. Silverbirch Taiga: frost/black spruces, snags, stumps, boulders, moss, berries, fungi, denser birches.
- Willow: `RiparianTree.coverBough` puts a leaf layer over every bough log so no log shows through the crown. Weeping willow leaf texture darkened and greened.
- Tags: language entries for `forage_berries`, `goat_forage`, `llama_forage` and `bear_prey`; every NT biome is in `IS_OVERWORLD` and `HAS_STRONGHOLD`, every land biome has mineshafts and ruined portals; Bluebell Woods (limestone), Mirror Mire (slate) and Coastal Dunes (travertine) now have rock homes. Remember HAS_LIMESTONE and HAS_TRAVERTINE must share no biome.
- Stale generated files of removed content are deleted by the user with `cleanup_update38.ps1`.

## Fjord rework, leaf retextures, seal and faun behaviour (update 39)
- Fjord Coast now spawns ONLY beside vanilla's COLD ocean band: `FJORD_T_MIN/MAX = -0.45..-0.16` (frozen ocean, colder, never gets one), `FJORD_C_MIN/MAX = -0.19..-0.04`. `fjord_boost.json` masks match (temperature ramps 0.45/-0.16 x50, continentalness ramps 0.17/-0.04 x25). It may replace any vanilla land or beach in that slice (plain beach is what vanilla puts beside cold ocean), so terrain and biome agree. Biome temperature 0.2 so its water no longer freezes.
- Textures: `weeping_willow_leaves` (hanging strands, sage green) and `miombo_leaves` (diagonal leaflet rows, olive) redrawn with `/home/claude/tex/leaves2.py`; faun textures got fur noise.
- Seals: drawn 1.35x, hitbox 1.35x0.95; whisker bar plane (texOffs 0,50, in every coat); white pup texture `seal_pup.png` for babies; FleeGoal (hit seal alarms the colony within 24 blocks, they run for water), HuntFishGoal (cod/salmon), HaulOutGoal (colonies bask on shores by day), belly slide on ice/snow (`DATA_SLIDING`), AvoidEntity polar and brown bears.
- Fauns: herd alarm radius 28, spook 140-180 ticks, flee 24 blocks at speed 2.0.
