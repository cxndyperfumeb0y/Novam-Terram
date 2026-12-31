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
- ON HOLD: jewelry, curios, tools, gem lamps. (Tea brewing was un-held in update 83.)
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
- `entities/NTAttachments`: the synced entity attachments (GOURD_HEAD, GOAT_BELL, MOB_COAT). The golem trim system is gone; shears/dispenser/gourd-head logic lives in `NTEntityEvents.GameBusEvents` (the dispenser hook is in `ModBusEvents.onCommonSetup`). Client code (layers) lives in `client/`. Config toggles under "features." in `Config`.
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
- Goat bell: item `goat_bell` (gold nuggets + iron nugget), synced attachment `NTAttachments.GOAT_BELL` (owner UUID), `GoatBellLayer` draws it (position set by eye, never seen), sneak + empty hand removes it. Shepherd villagers sell it. No handbuilt goat pens (rule: no handbuilt structures).
- Spawns: `goats_peaks` (Andean Hills, weight 12, 3-6) and `goats_fjord_karst` (Fjord Coast, Karst Jungle, weight 5, 2-3).
- Golem trim templates were redrawn in the vanilla style (tilted chipped tablet, cyan glyph, `/home/claude/tex/trims.py`), the trim overlay icons got lit/shaded edges, and the golem trim masks (`entity/golem_trim/*.png`) got noise.

## Biome coats, burrows, bees, villagers, terrain (update 37)
- `entities/custom/coats/`: pig, cow, chicken, turtle and wolf coats are vanilla textures tinted by `VanillaCoatLayer`; the coat number lives in the synced attachment `NTAttachments.MOB_COAT` (-1 unset, 0 vanilla), rolled by biome in `MobCoatEvents.onJoin`, inherited from a parent on breeding. Tamed wolves and saddled pigs skip the layer. Natural sheep get biome wool colours.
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

## Config switches, tags and food textures (update 40)
- Config sections: `mobs.*` (natural spawn switch per new mob, checked in the spawn placement predicates in `NTEntityEvents`; behaviour switches per vanilla mob family, each a guard at the top of the `@SubscribeEvent` handlers), `rocks.enable_<rock>` (10 rocks) and `ores.enable_<gem>` (11 gems + lignite). `Config.featureEnabled(group)` accepts "a+b" compound groups; `NTPlacedFeatures.groupFor` adds `rock_<name>` / `gem_<name>` / `lignite` to rock bodies, boulders, dikes, terraces, spires of one rock and every gem ore (so datagen must be re-run after changing it). In surface rules a disabled rock becomes plain stone (`NTSurfaceRules.rock`).
- Tags added: `animals/foxes/wolves/rabbits/goats_spawnable_on` for our soils and rocks, `c:ores/<gem>`, `c:gems/<gem>`, `c:raw_materials/<gem>` (block and item), petals in `minecraft:flowers`, climate/tree-type biome tags for Prairie Scrub, Matorral, Karst, Monsoon, Miombo, Sahel and more.
- Food textures: see "Vanilla texture reference" below.

## Vanilla texture reference (update 41)
- The real vanilla 1.21.1 textures are available from GitHub (raw.githubusercontent.com / git work from the sandbox): `git clone --depth 1 --branch 1.21.1 --filter=blob:none --sparse https://github.com/InventivetalentDev/minecraft-assets.git mc && cd mc && git sparse-checkout set assets/minecraft/textures/item assets/minecraft/textures/block assets/minecraft/textures/entity` (kept in `/home/claude/vanilla/mc`). ALWAYS look at the matching vanilla texture before drawing any new item/block/entity texture, and build from it where possible instead of inventing a style.
- Method used so far: recolour a vanilla template by exact colour map. Soups = `mushroom_stew` with only the broth colours (#be785e/#cd8c6f/#cc9978) swapped plus a few specks; teas = `glass_bottle` + `potion_overlay` multiplied by a tint (this is how vanilla tints potions); honeys = `honey_bottle` with the fill colours (#ffd32d/#ff9116/#d76f18/#ba5f1b) swapped; roasted squash seeds = `pumpkin_seeds`; berry pie = `pumpkin_pie`. Berries/nuts/olives/chanterelle are drawn in vanilla's outlined 3-4 tone style from ASCII grids. Script: `/home/claude/tex/foods4.py`.

## Update 42: golem trims removed, one creative tab, vanilla-based wood and item textures
- The iron golem trim system (plating item, 4 templates, smithing recipe, loot, trades, advancements, iron golem layer, `features.enable_golem_trims`) is gone. `golemtrim/NTGolemTrims` now only holds the attachments (gourd head, goat bell, mob coat); `GolemTrim`, `GolemTrimRecipe`, `GolemPlatingItem` and `client/GolemTrimLayer` are empty stubs. Hand-written data files for the old recipe/advancements/loot modifiers are replaced by `neoforge:false` condition stubs; `cleanup_update42.ps1` deletes the stale files.
- ONE creative tab (`novam_terram_tab`, "Novam Terram"): geology, wood, leaves and saplings, ground cover and flora, food and drink, drops, spawn eggs, then a catch-all. The geology tab is gone.
- Textures are built from the vanilla files (see "Vanilla texture reference"): saplings from the vanilla oak/spruce/birch/acacia/cherry saplings (`/home/claude/tex/saplings.py`); planks, doors, trapdoors, signs, hanging signs, boats, chest boats and their item icons from the vanilla templates of a matching family, tinted per wood (`woods.py`: the template's colours are scaled to the wood's base colour and keep vanilla contrast); bell, claw, cone, nut, pomegranate (from apple), peat turf (from brick) and wreaths in `items2.py`.

## Update 43: camels (first of the horse-family work: camels, then horses, donkeys, mules)
- Coats: `MobCoats.CAMEL` (4 new coats: cream, chestnut, dark, grey; biome-weighted via `CAMEL_W`) are whole redrawn camel textures `textures/entity/camel/camel_<name>.png` made from the vanilla camel texture with the saddle/bridle region (y >= 64, or x > 84 and y >= 56) left untouched; `VanillaCoatLayer` draws them (all tints white). Markings: `HerdMarkingLayer(renderer, "camel")` with `markings/camel_socks_dark.png` and `_socks_pale.png` (leg nets at (0,0), (0,26), (58,16), (94,16), lower 8 side rows). Script: `/home/claude/tex/camels.py`.
- `entities/custom/camel/CamelBehaviours` (config `mobs.enable_camel_behaviours`): leader = lowest UUID within 24 blocks, herd drifts back; a hurt camel (attacker present) makes every wild camel within 24 blocks flee ~8s via the WALK_TARGET memory; midday rest in hot biomes using `sitDown()/standUp()`; 0-2 leather drops. Wild means not saddled, not ridden, not leashed.
- Habitat: biome modifier `camels_dry_lands` (vanilla desert, badlands, eroded badlands; weight 4, groups 2-4); config `mobs.enable_wild_camels` gates the spawn predicate.
- Not done yet for the horse family: gear/armour looks, horse/donkey/mule coats and behaviours, habitat.

## Update 44: camel gear and the horse family
- Camel armour (`entities/custom/camel/CamelGear` + `CamelArmorLayer`, config `mobs.enable_camel_gear`): a saddled adult camel wears vanilla leather/iron/gold/diamond horse armour in its BODY slot (right click; sneak + empty hand takes it off); the slot saves with the camel, adds the armour points and drops on death. The look is `textures/entity/camel/camel_armor_<material>.png`, plates painted on the camel texture nets (body 0,25,68x34; hump 74,0,40x16; neck 21,0,28x21; head 60,24,52x27); leather is grey and tinted by the dye. Script `/home/claude/tex/equines.py`.
- Donkey and mule coats: `MobCoats.DONKEY` / `MULE` (4 new each, biome weighted) are whole recoloured textures `textures/entity/horse/donkey_<name>.png` / `mule_<name>.png` (chest rect x26-48, y21-32 and the saturated bridle/saddle browns are left alone), drawn by `VanillaCoatLayer` through the generic helper `equineCoats` in `NovamTerramClient` (donkey and mule share `DonkeyRenderer`). The donkey/mule/horse saddle is a separate inflated model, so it stays visible over the coat.
- `entities/custom/horse/EquineHerdBehaviours` (config `mobs.enable_equine_behaviours`): wild (untamed, unridden, unleashed) horses, donkeys and mules herd behind the lowest-UUID adult of their own kind within 24 blocks and the whole herd bolts when one is hurt by an attacker (navigation based, unlike the camel which uses the brain's WALK_TARGET). Natural horses get a biome variant: vanilla finalizeSpawn picks the colour after FinalizeSpawnEvent, so the event only sets a persistent-data flag and `EntityJoinLevelEvent` applies the variant. NOTE: the older llama coat code in `NTHerdEvents.onFinalizeSpawn` has the same ordering problem and probably does not take effect.
- Habitat modifiers `horses_open_lands` (prairie scrub, matorral hills; horse 6, 2-5) and `donkeys_dry_lands` (matorral hills, badlands, eroded badlands; donkey 3, 1-3).

## Update 45: landmarks and animal routines (HISTORICAL: the whole landmark system was removed in update 161)
- `worldgen/biome/features/Landmarks.java`: seven landform features, all using `SpireConfiguration` (so a new variety is only a new config): StandingStones (ring, or lone menhir when `satellites` is 0), BalancedRock, Butte, RockFin, Crater, Cleft, Playa. 16 configured/placed varieties (names in `Landmarks.NAMES`, rarities in `RARITY`). Registered in `NTFeatures`, hooked into `NTConfiguredFeatures.bootstrap`, `NTPlacedFeatures.bootstrap` (gate "terrain", so they fall under the `features.enable_landforms` switch) and `NTBiomeModifiers.bootstrap`.
- Their biome modifiers are named `zzz_landmark_<name>` on purpose: modifiers run in name order, so these come last and cannot cause feature-order cycles. Each variety has its own modifier and its own biome set; keep it that way.
- Nothing reaches more than 15 blocks from the start, every feature refuses to begin on or next to water, and Cleft scans its whole path for water or caves before cutting.
- No arches in this update on purpose (user: "more physical landmarks in general, not arches").
- `entities/custom/routine/AnimalRoutines.java` (`mobs.enable_animal_routines`): wild cows, sheep, goats, pigs, horses and camels shelter from rain, walk to water at dusk, and goats climb to high rock at dawn. Navigation only, nothing is placed or broken.

## Update 46: Sparse Jungle overhaul
- Direction chosen by the user: a mix of dry tropical woodland and flowering jungle meadow, new tree shapes for jungle and teak trees, NO limestone karst features, no mob changes.
- `worldgen/tree/SparseJungleTree.java` (one Feature class, five `Style`s: EMERGENT, BENT, THICKET, TEAK, GIANT), registered in `NTFeatures` as `sparse_jungle_<style>`.
- `worldgen/biome/features/SparseJungleOverhaul.java`: configured/placed/modifiers for the trees (vanilla jungle logs and leaves; teak from `NTBlocks.TEAK`), blooms, tall grass, ferns, bushes, laterite (coarse dirt) patches, mud pools, forest streams, mossy boulders, fallen jungle logs. Modifiers are named `zzz_sparse_jungle_*`. It sets `NTPlacedFeatures.gate(...)` itself: trees, plants, then terrain.
- `SparseJungleJacaranda` is unchanged: it still removes the vanilla jungle trees and adds jacarandas.
- `NTPlacedTrees.spacedDryGround` is now public (the overhaul uses it).
- Colours: `src/main/resources/data/minecraft/worldgen/biome/sparse_jungle.json` is the vanilla 1.21.1 file with grass 0x74BC46 (half way between our muted 0x8FAE50 and vanilla jungle green 0x59C93C), foliage 0x68A038, water 0x2FBFB0. Only `effects` differ from vanilla.
- `Landmarks` now also puts standing stones, grey balanced rocks and grey rock fins in the Sparse Jungle.

## Update 48: wild cat coats
- Ocelot variants 5 to 11 are wild-cat coats: serval, sand cat, snow leopard, bobcat, jaguar, jaguarundi, caracal (`textures/entity/ocelot/ocelot_<name>.png`, made by recolouring the vanilla ocelot texture through a dark/base/light ramp with a per-cat contrast; script lives outside the repo, see git history of this note). Append-only: do not renumber.
- `NTOcelotEvents.pickVariant` chooses the coat by biome (jungle, savanna/badlands, desert, snow, mountain/hill, forest/taiga, swamp/river, other) using the `COATS` weight tables; it replaces the old 60/10/10/10/10 hash roll. Existing ocelots keep their saved variant.
- `mobs.enable_wild_cats`: ocelots also spawn (via biome modifiers `wild_cats_*`) in savanna, badlands, desert, cold lands, woods and wetlands, and the ocelot spawn placement (`NTEntityEvents`) allows sand, terracotta, snow, stone and gravel as ground. When off, the vanilla placement rule is used; the extra spawns should be removed by hand since modifiers cannot be switched by config.

## Update 49: ocelot overhaul
- New synced pose (`OcelotMixin`/`IOcelotMixin` `novamterram$get/setPose`: 0 none, 1 grooming, 2 curled up). `NTOcelotModel` draws any pose on top of the sitting transform, and sways the tail when the cat stands still.
- Wild goals (NTOcelotGoals, untamed only): HuntRabbitGoal (readier for serval, bobcat, jaguarundi, caracal), AvoidWolfGoal (not bobcat or jaguar), RestGoal (naps in shade at midday; sand cats nap all day). GroomGoal runs for every ocelot.
- Coat traits (`NTOcelotEvents.applyTraits`, permanent attribute modifiers named `ocelot_trait_*`): serval and caracal jump higher, jaguar and jaguarundi swim better, snow leopard and white cat resist knockback and ignore freezing and keep a nearby owner from freezing, bobcat +4 health, sand cat ignores cactus and sweet berry damage. Coat gifts (`coatGift`) are 25% of morning gifts.
- Vanilla ocelots already ignore fall damage, so no safe-fall modifiers.
- All of it sits under `mobs.enable_ocelot_behaviours`.

## Update 51: more cat coats (normal cats, not ocelots)
- 20 new `CatVariant`s registered in a loop in `NTEntities` (`MORE_CAT_COATS`, id = name, texture `textures/entity/cat/cat_<name>.png`) and added to `data/minecraft/tags/cat_variant/default_spawns.json`, so wild and village cats come in these coats and taming keeps them. Textures are recolours of the vanilla cat textures (tabby, red, british shorthair, persian, calico, siamese, black), built by class (white / dark / warm / mid) with an eye-pixel guard; script `cats.py` is not in the repo.
- To add another: drop a 64x32 `cat_<name>.png` in the folder, add its name to `MORE_CAT_COATS` and the tag.

## Update 52: coat names
- `CatMixin` (new, in `novamterram.mixins.json`) and `OcelotMixin.getTypeName` override the entity type name so our coats show as "Silver Tabby Cat", "Serval" and so on (death messages, Jade-style overlays). Lang keys `cat_coat.novamterram.<variant id>` and `ocelot_coat.novamterram.<variant number>` are written by `NTLanguageProvider`. Vanilla cat coats keep "Cat". New cat coats get a name automatically from `NTEntities.MORE_CAT_COATS`; new ocelot variants need an entry in `ocelotCoats`.

## Update 53: Jungle overhaul (enhance, vanilla stays)
- `worldgen/biome/features/JungleOverhaul.java`: adds on top of the vanilla Jungle (all vanilla features and trees untouched). Kapok = `SJ_GIANT` at height 30 / radius 9.5 (1 in 14 chunks), tall emergent = `SJ_EMERGENT` height 21 (1 in 3), extra bushes, large ferns, tropical blooms, podzol and moss disks, mud ponds (`SEALED_POOL`), forest streams, mossy boulders, fallen jungle logs. Trees use plain `onDryGround` (not `spacedDryGround`: the dense canopy would reject nearly every spot).
- Modifiers `zzz_jungle_<name>` (Jungle) and `zzz_jungle_bamboo_<name>` (Bamboo Jungle: stream, boulder, fallen log, ferns only). `Landmarks` also puts standing stones, grey rock fins and mossy clefts in the Jungle.
- `data/minecraft/worldgen/biome/jungle.json` is the vanilla file with only the water changed (0x2AA8B0, fog 0x0A4A55); grass and foliage stay vanilla.

## Update 54: tropical fruit, cacao, rare jungle jacarandas, less tall grass, Amber Sands cacti
- Fruit plants `pineapple_plant`, `banana_plant`, `papaya_plant`, `passion_fruit_vine` are `NTFlora.bush` (sweet-berry-bush behaviour, like the pomegranate shrub); stage and item textures are recolours of the pomegranate shrub (`/home/claude/tex/tropical.py`, not in the repo). Wild patches (`jungle_fruit`) in Jungle, Bamboo Jungle and Sparse Jungle (modifiers `zzz_jungle_fruit`, `zzz_jungle_bamboo_fruit`, `zzz_jungle_sparse_fruit`).
- Items: pineapple, banana, papaya, passion fruit, chocolate bar (speed), chocolate banana, tropical fruit bowl, hot chocolate, pineapple juice (tea-style bottles). Recipes in `NTRecipeProvider` ("CACAO AND TROPICAL FRUIT").
- Cacao: `SparseJungleTree.cocoa` puts cocoa pods on the straight lower trunk of jungle-log trees (12% per side block, so the Sparse Jungle trees and the new kapok/emergent trees carry pods like vanilla jungle trees).
- Rare jacarandas (`jungle_jacaranda`, 1 in 10 chunks) in the Jungle and Bamboo Jungle.
- Tall grass and large ferns everywhere: vanilla configured features `patch_tall_grass` and `patch_large_fern` are overridden in `data/minecraft/worldgen/configured_feature/` with 30 tries instead of 96 (affects every biome that uses them, ours included). Our own mixed ground patches that contain a small share of tall grass/large fern are unchanged.
- Amber Sands: `AMBER_CACTUS_PLACED` removed from the biome (the placed feature still exists); only petrified cacti remain.

## Update 55: banana tree, proper pineapple/banana silhouettes, vanilla-style food textures
- Banana tree: `BananaTree` feature (`worldgen/tree`, registered `banana_tree`), blocks `banana_stem` (pillar, no wood family, not in the logs tag), `banana_leaves` (`BananaLeavesBlock`, persistent leaves, shears-only loot, grows a blossom under itself only beside a stem) and `banana_hanging` (`BananaHangingBlock`, age 0 blossom, 1 green, 2 ripe; right-click ripe = 2-4 bananas and back to blossom, bone meal speeds it; hangs from banana leaves or stem). A clump = one main stem plus 0-3 suckers; placed by `JungleOverhaul` (`banana`: Jungle 1 in 4, Bamboo Jungle and Sparse Jungle via `zzz_jungle_bamboo_banana` / `zzz_jungle_sparse_banana`).
- The small `banana_plant` and `pineapple_plant` bushes now have real silhouettes (a pineapple rosette with a fruit and crown; a banana plant with a stem, arching leaves, blossom, then bunch).
- Texture rule reinforced: tropical foods are drawn with colours taken from real vanilla textures (carrot, golden carrot, chorus fruit, cocoa beans, melon, honeycomb), vanilla's outline-in-a-darker-shade-of-the-same-hue style, and the vanilla bottle/bowl templates for drinks. Script `/home/claude/tex/tropical2.py` (not in the repo): look at the vanilla item first, then build.

## Update 56: ocelot tail fix
- The vanilla ocelot's `tail1` and `tail2` are separate parts with their own pivots (not parent and child), so turning each by its own yRot tore the tail in two. `NTOcelotModel.swayTail(yaw, bend)` now turns tail1 and moves tail2 round tail1's pivot by the same angle, then bends tail2 a bit more.

## Update 57: sun bear, and every bear looks different
- `SunBearEntity` (extends `AbstractNTBear`, so it shares standing, sleeping, climbing flag, the `NTBearModel` and `BabyScavengerGoal`): small jungle bear, health 22. Behaviours: `SipHoneyGoal` (licks two honey levels out of a hive, leaves it standing, 1 in 4 times a few bees get angry), `PickFruitGoal` (eats ripe sweet berries, cocoa pods, banana bunches, our tropical fruit plants), `TearLogGoal` (rears up at a fallen log, sometimes drops a stick), `TrunkNapGoal` (naps by day at the foot of a trunk), wall/trunk climbing with an energy meter. Food (breeding/taming lure): honeycomb, banana, pineapple, papaya, passion fruit. Coats: black (variant 0) and chestnut (1, one in four), golden chest crescent, tan muzzle, tongue (textures `sun_bear_0/1.png`, built from the spectacled bear textures by `sunbear.py`).
- Registered like the other bears: `NTEntities.SUN_BEAR`, attributes + spawn placement (no light requirement) in `NTEntityEvents`, `NTModelLayers.SUN_BEAR_LAYER`, renderer, spawn egg, config `mobs.enable_sun_bear`, biome modifier `sun_bears_jungles` (Jungle, Bamboo Jungle, Sparse Jungle, Rainforest, Karst Jungle, weight 5, groups 1-2).
- Telling the bears apart: `NTBearModel` now has three builders: `createBodyLayer` (spectacled: lean, drawn 0.92 wide and 1.04 tall, white face rings), `createBrownBodyLayer` (shoulder hump cube painted at 0,51 on the four brown textures; drawn at 1.25), `createSunBodyLayer` (tongue cube painted at 0,51 on the sun textures; drawn 0.74 x 0.66 x 0.76, golden chest crescent). Keep the part names unchanged: `setupAnim` and the sleeping/standing poses use them.

## Update 58 - spectacled bear riding overhaul
- `SpectacledBearEntity` now implements `PlayerRideableJumping`: hold space for the vanilla jump bar, release for a leap (`jumpCharge`).
- Synced `DATA_STAMINA` (max 300, below 0 = resting). Sprint (needs `canSprint()` true) gallops at 1.5x and wall climbing drain it; refills on the ground; action-bar readout. Treats (bromeliad) heal 6 and refill it for a trusting bear.
- Ridden speed 0.85x/1.5x attribute (was ~0.4x, slower than walking). Rider seat y +0.6 (was +1.1, floated), cub y +1.1 (was inside the body). Smooth turning, swims with rider, hops onto the ledge at the top of a climb.
- `DefendTrustedPlayerGoal`: a fully trusting, un-ridden bear fights `Enemy` mobs that hurt, or are hurt by, its player.
- Unverified API: `Entity.canSprint()`, `PlayerRideableJumping` method set, `Vec3.directionFromRotation`, `Mth.rotLerp`, `getFluidHeight(FluidTags.WATER)`, `SoundEvents.POLAR_BEAR_WARNING`.

## Update 59 - fixes from play-testing
- Fjord Coast rarer: biome band (`NTSpecialPlacement` FJORD_T -0.42..-0.27, FJORD_C -0.14..-0.08) and the terrain gate in `density_function/fjord_boost.json` (continents -0.15..-0.07, temperature -0.42..-0.26) were narrowed together; they must stay in step.
- Landmarks: `RARITY_SCALE = 4` multiplies every `RARITY` entry in `Landmarks`.
- Bears: sun bear model no longer has the tongue (`createSunBodyLayer` = plain build), eyes redrawn, `sun_bear_spawn_egg.json` item model added (it was missing); brown bear `JUMP_STRENGTH 0.3` and denoised textures; spectacled bears are all black (0 classic spectacles, 1 brow arcs, 2 masked face + big bib, 3 near plain) - script `/home/claude/tex/bears3.py`.
- Jungle: datapack overrides `configured_feature/jungle_tree.json` (base height 6, was 4) and `trees_jungle.json` (own fancy oak with base 5, no oak shrub); the shrubs return as `JungleOverhaul` placed feature `bush` using `NoiseThresholdCountPlacement.of(0.3, 22, 0)` so broad patches are clearings.
- Camel coats re-tinted muted (`camels.py`); six wild cat skins painted from scratch (`wildcats3.py`: bobcat, caracal, jaguar, jaguarundi, serval, snow).
- `NTOcelotModel` now blends sit/groom/rest poses (WeakHashMap of per-cat blend values) and the tail always sways, keeping time with the stride.
- Unverified API: `NoiseThresholdCountPlacement.of`, `Attributes.JUMP_STRENGTH`.

## Update 60 - EMI tag names
- `NTLanguageProvider` adds `tag.item.c.gems.<gem>`, `tag.item.c.ores.<gem>` and `tag.item.c.raw_materials.<gem>` for every gem (EMI logged them as untranslated).

## Update 61
- Crash fix: `GoatBehaviours.bellFollow` called `goat.getData(GOAT_BELL)` on goats without a bell, which stored a null String attachment (NPE in AttachmentSync, "Failed to serialize data attachment"). Now guarded with `hasData`. Never call `getData` on an attachment with a null default without checking `hasData` first.
- Spectacled bear: stamina/gallop removed entirely. Riding needs a saddle (synced `DATA_SADDLED`, a trusted player right-clicks with a saddle, it drops on death, saved as "Saddled"). Ridden speed is 0.5x the attribute. In water the bear heaves out onto banks when pushed at them (y 0.36). Leaves have no collision for a ridden bear (`mixin/BlockBehaviourMixin`, uses `SpectacledBearEntity.canPassLeaves()`).
- `SpectacledSaddleLayer` + `NTBearModel.createSaddleLayer()` (inflated torso, `spectacled_saddle.png`), layer `NTModelLayers.SPECTACLED_SADDLE_LAYER`.
- Spectacled bear messages are translatable (`message.novamterram.spectacled_bear.*`).
- Bear textures: eyes are 2 pixels (outer white, inner iris) at row 10 of the head front; sun bear iris amber, outer cream. Spectacled variants 1-3 got eyes back and keep distinct face marks (`/tex/bears4.py` was the patch script).
- Brown bear hump shrunk to a 4x5x2 box.
- Llama coats: `FinalizeSpawnEvent` only flags the llama, the coat is applied on `EntityJoinLevelEvent` (vanilla picks colour after the finalize event). Same pattern as horses.

## Update 62: Emerald Rainforest rebuilt as an Amazon lowland forest
- Direction (user): Amazon lowland for the Rainforest; the Karst Jungle will become the Southeast Asian dipterocarp forest (update 63) and a NEW temperate misty rainforest biome comes after (update 64). Do not mix these looks.
- Colours (`NTBiomeFactory.createRainforest`): water 0x2FA39A, water fog 0x0F4A48, fog 0xBCD6C4 (pale humid mist, was a dark green), sky 0x7FB2F0, grass 0x5FA838, foliage 0x3F8E2C.
- `worldgen/tree/RainforestTree.java` (Feature, 4 `Style`s registered in `NTFeatures` as `rainforest_giant/canopy/understory/palm`): GIANT (2x2 trunk, buttress fins, several leaf lobes, heavy vines), CANOPY (lumpy roof of limb lobes), UNDERSTORY, PALM (stripped jungle log trunk, 8 drooping fronds).
- `worldgen/biome/features/RainforestOverhaul.java`: configured (`rf_*`), placed (`rf_*_placed`) and modifiers (`zzz_rainforest_*`) for kapok and mahogany giants, teak/jungle/balsa canopy, understory, palms, ferns, noise-patched azalea shrubs, blooms (bromeliad, orchid, tulips), podzol/moss disks. It also reuses `jungle_boulder/fallen_log/banana/bush/fruit/jacaranda_placed` from JungleOverhaul for the rainforest biome.
- `createRainforest` now only keeps melon, waterlily, grass patch, stream, sugar cane and vines (old teak/balsa/giant/mahogany-shrub and vanilla FLOWER_MEADOW removed from it; those keys remain for other biomes).
- Surface (`NTSurfaceRules.rainforest`): podzol leaf mould and rooted-dirt patches on grass, mud/clay river banks kept; the grey tuff layer under the soil is now plain dirt.

## Update 63: Karst Jungle as a dipterocarp forest, new Misty Rainforest biome, saddle layer import fix
- Fix: `SpectacledSaddleLayer` imported `RenderLayer` from the wrong package; it is `net.minecraft.client.renderer.entity.layers.RenderLayer`.
- Karst Jungle (Southeast Asian dipterocarp): `worldgen/tree/DipterocarpTree.java` (COLUMN: dead-straight branch-free trunk with thin buttress fins and a small crown only at the top, 2x2 when height >= 26; STRANGLER: hollow lattice of root columns, aerial roots, mangrove wood). `KarstOverhaul` (`kj_*` features, `zzz_karst_*` modifiers) adds columns (jungle, teak, mahogany giant), stranglers, understory and palms (reusing `RainforestTree` styles), ferns, blooms, moss. `createKarstJungle` no longer lists K_JUNGLE/K_TOWER/K_TERRACE/K_LEANER/K_MEGA/K_TEAK (the keys still exist). Towers, sinkholes, pools, boulders, bush, tree fern, vines unchanged.
- New biome `novamterram:misty_rainforest` (display "Misty Rainforest", config `biomes.enable_misty_rainforest`): cool (0.45), downfall 0.95, pale fog 0xD3DCD9. Placement: `NTOverworldRegion` takes OLD_GROWTH_SPRUCE_TAIGA and DARK_FOREST at humidity >= 0.55, continentalness -0.2..0.3 (before the Autumnal Taiga rules). Surface `mistyRainforest()` (moss, podzol, rooted dirt, muddy banks). Trees: `worldgen/tree/MistyTree.java` (SITKA giant conifer, HEMLOCK, CEDAR with flared foot, MAPLE hung with vine moss); `MistyOverhaul` (`misty_*`, modifiers `zzz_misty_*`) adds trees, ferns, moss carpet, mushrooms, berries, vines, moss/podzol disks, mossy boulders, fallen spruce logs, streams. Tags added at the end of `NTBiomeTagsProvider`. Spawns: wolf, fox, rabbit, brown bear, songbird, squid.
- Phases of the user's rainforest request are now all done: Amazon (62), dipterocarp Karst (63), Misty (63).

## Update 64
- Spawn guard `entities/NTDaylightSpawnEvents` (FinalizeSpawnEvent): no natural daytime hostile spawns on the surface of Rainforest, Karst Jungle, Misty Rainforest.
- Rainforest/Karst: fewer trees, more open lobes, lighter grass/foliage; ponds + lakes (`rf_pond`, `rf_lake`, SEALED_POOL, LAKES step); lowland basins deeper, rivers wider; ground plants moved to LOCAL_MODIFICATIONS with `onGround` (before trees).
- Misty Rainforest: own flora (`SWORD_FERN`, `SKUNK_CABBAGE`, `WOOD_SORREL`), `NurseLog` feature, trees attached/sparser, moss blocks mostly removed, no generic moss carpet.
- Matorral Hills: gentler ramp in `andean_boost.json`, MATORRAL_E_MAX -0.02, Andean sky/water colours. Brown bear hump removed. Sun bear pupils black. Spectacled bears: 8 variants (0 = user's original, 1-7 patterns, same eyes).

## Update 65
- Misty Rainforest has its own woods: `SITKA_SPRUCE`, `HEMLOCK` wood sets (Update 66: bigleaf maple dropped, existing MAPLE used; its textures may linger unused) (NTWoodTypes, NTBoatEntities, NTTreeGrowers -> `misty_sitka/hemlock/maple` configured keys, NTBlocks, WOOD_SETS). Textures generated by recolouring (`/home/claude/tex/woods.py`). Red cedar kept. MistyOverhaul trees and nurse logs use them.

## Update 68
- Custom door/trapdoor/sapling art for every mod wood that was only a vanilla recolour (generator `/home/claude/tex/woods3.py`: 15 door styles, 15 trapdoor styles, 16 sapling silhouettes; palettes sampled from each wood's own planks/leaves/log). Red cedar and larch keep their doors/trapdoors, baobab keeps its sapling. Door ITEM icons follow the vanilla layout: the door downscaled to 10x14 at (3,2), outer ring darkened.

## Update 69
- Five new fish (user lifted the no-new-mobs rule for aquatic life/animals): pike, perch, arapaima, sardine, clownfish. One class `entities/custom/fish/NTFishEntity` (AbstractSchoolingFish, WATER_AMBIENT) + `NTFishRenderer` (vanilla CodModel / SalmonModel + own texture `textures/entity/fish/<name>.png`). Buckets (`<name>_bucket`, MobBucketItem), spawn eggs (item model JSONs handwritten), loot tables in `data/novamterram/loot_table/entities/`. Config `mobs.enable_new_fish`.
- Spawn rules are custom (`NTEntityEvents.fishSpawn`): need 2 blocks of water, any height (our ponds/lakes sit above sea level), biome rule per fish. Spawn lists via `NTBiomeModifiers.fishSpawns` (freshwater fish on #is_overworld, sea fish on #is_ocean, extra vanilla salmon/cod). Frogs in the three rainforests, pandas in Karst Jungle.
- Textures generated by `/home/claude/tex/fish.py` (recoloured vanilla cod/salmon + stripes/spots).
- Still to do from the user's "aquatic life + animals" ask: otter and other new land/river mobs, aquatic plants/blocks.

## Update 70
- Otter (`entities/custom/otter/`): `OtterEntity extends SealEntity` (reuses seal AI, coats 0 river / 1 dark / 2 sea), own `OtterModel` (layer `NTModelLayers.OTTER_LAYER`), `OtterRenderer`, textures `entity/otter/otter_{river,dark,sea}.png` (painted by `/home/claude/tex/otter_dolphin.py` using box-UV layout). Config `mobs.enable_otter`. Spawns along banks (water within 6) in forests/taigas/jungles/swamps/coasts/Rainforest/Misty.
- Dolphins: `NTDolphinRenderer` replaces the vanilla dolphin renderer (4 skins by UUID: vanilla, slate, silver, spotted); bigger pods in oceans (`dolphin_pods`); rare pink river dolphin `RiverDolphinEntity extends Dolphin` (`river_dolphin`, weight 1, deep fresh water in jungles/Rainforest/Karst; config `mobs.enable_river_dolphin`).
- `ShoreFlora` (marsh marigold, pickerelweed: placed only beside water in every overworld biome; modifiers `zzz_shore_*`).

## Update 71
- `entities/custom/dolphin/DolphinBehaviours` (config `mobs.enable_dolphin_behaviours`): goals added to every Dolphin on join (vanilla and river): pod following (lowest id leads; calves stay with an adult), synchronised leaps, rescue of swimmers with air < 60, hunting wild fish/squid (not bucketed fish), and gifts after being fed fish (30% chance, 3-minute cooldown, via persistent data + EntityTickEvent). Vanilla already has FollowBoatGoal, so no bow-riding was added.

## Update 72
- `MistyTree` rebuilt: conifers grow from real log boughs (face-connected, whorls on the golden angle) and leaves are only placed hugging boughs/trunk, so no crown can float; hemlock has a bent, nodding leader; maple forks into limbs + twigs with leaf clumps centred on log tips (`connectedLine` = 6-connected logs). Old disc-based crowns (the cause of detached leaves) are gone.

## Update 73
- Misty Rainforest now follows the Olympic (Hoh/Quinault) rainforest: terrain via `density_function/misty_valley_boost.json` (noise `misty_valley`; masked by cool/wet/near-coast climate window; |noise| spline = river channel -> flat floodplain -> terraces -> ridges; hooked into `terrain_boosts.json`), glacial gravel bars on the shore surface rule, moss-carpet epiphytes on maple limbs. Valley depths/heights are guesses and may need tuning.

## Update 75
- Misty Rainforest trees rebuilt again (`MistyTree`): smooth solid tiered crowns (no random speckle), ring underside, log spokes (4 cardinal + 4 diagonal) through each tier, `TreeBuilder.finish(4)` discards any leaf more than 4 leaves from wood. Maple removed from the biome (feature class kept so the registry stays valid). More trees per chunk. Moss-curtain vines hang only from the crown underside.
- Otter model rebuilt (`OtterModel`): hierarchical spine (chest -> hips -> 3 tail segments), neck/head with muzzle and ears, webbed feet; textures from `/home/claude/tex/otter2.py`. Animations are a first guess.

## Update 76
- 22 new regional fish, all driven by the table in `entities/custom/fish/NTFish.java` (entity types, spawn eggs, buckets, attributes, spawn rules, renderers, biome spawns, bucket models all loop over `NTFish.ALL`; registered from `NTEntities.register`/`NTItems.register`). Adding a fish = one `add(...)` row + `/home/claude/tex/fish2.py` entry (texture, bucket, egg model, loot). Fish live only in the biomes listed in their row (tags/keys).

## Update 77
- Every fish now has its own hand-shaped model instead of recoloured cod/salmon: `entities/custom/fish/NTFishModels.java` is GENERATED by `/home/claude/tex/fishgen.py` (27 species table: body/head/snout/jaw/bill/barbels/fins/finlets/scutes, UV packed automatically, textures painted by the same script). `NTFishModel` animates (sway, tail wave, forked tails, pectoral flaps). Layers registered in `NovamTerramClient.registerLayerDefinitions` from `NTFishModels.NAMES`.
- Tags: entity types `novamterram:fish, freshwater_fish, saltwater_fish, schooling_fish, big_fish, small_fish, reef_fish, cold_water_fish, rainforest_fish, swamp_fish, seal_prey, otter_prey` (handwritten JSON in `data/novamterram/tags/entity_type`), plus fish added to `minecraft:aquatic, can_breathe_under_water, not_scary_for_pufferfish, axolotl_hunt_targets` and `bear_prey`; item tags `novamterram:fish_buckets, fish_spawn_eggs` and `c:buckets/entity_water` (NTItemTagProvider). Seals/otters hunt by tag (`SealEntity.preyTag()`).

## Update 78
- The Misty Rainforest is REMOVED (biome key, factory, region slot, surface rule, biome tags, lang, config toggle, biome modifiers, terrain boost). `misty_valley_boost.json` / `misty_valley.json` neutralised (not deleted); `MistyOverhaul` now only registers the `misty_sitka`/`misty_hemlock` configured features so Sitka spruce / hemlock saplings still grow (`MistyTree` kept). Sitka/hemlock wood sets, sword fern, wood sorrel, skunk cabbage remain as plain content.
- Fish sizes: each fish has a target length in pixels in `/home/claude/tex/fishgen.py` (`TARGET`), turned into `NTFishModels.scale(name)`; hitboxes in `NTFish`/`NTEntities` follow. Fish textures got fur-free noise: low/mid-frequency tone, scale lattice, speckles, fin rays.
- Otter model regenerated by `/home/claude/tex/ottergen.py` (chest/waist/hips, thicker tapered tail, whisker pad, nose, ears, webbed paws) with fur-noise textures. The Sketchfab reference could not be read (only metadata, NoAI notice), so it is an original design.

## Update 79
- Sitka spruce and hemlock wood sets REMOVED (blocks, wood types, boats, tree growers, features). `MistyTree.java` is now unused (kept, not deleted); `MistyOverhaul` is an empty stub. Old `sitka_spruce_*` / `hemlock_*` textures may linger on disk and can be deleted by hand.
- Otter: the second Sketchfab link returned an empty page, so no model could be read; the update-78 otter stays.

## Update 80
- Otter model now comes from the player-supplied Blockbench glTF (`otter.gltf`, skin `nutria_skin.png`): geometry/UVs extracted by `/home/claude/tex/otter_gltf.py` (head with snout, whisker plane and ears; 5x5x13 body; 4 legs; 10-block tail). The supplied skin is the river coat; dark and sea coats are recolours. Animation (swim ripple, lope, sit-up) is new and a first guess.

## Update 81
- Otter revamped into an original design on top of the supplied nutria model's proportions and palette (`/home/claude/tex/ottergen2.py`): three-section spine (chest/waist/hips), neck, raised broad head with muzzle, nose, chin, ears, eyes and two angled whisker plates, three-segment tail, webbed paws; own fur-noise textures in the supplied skin's plum-brown palette (river/dark/sea). Replaces the update-80 straight import.

## Update 82-83: fish model fix, named cats, softer otter, creative tab, Labrador tea
- Update 82: `fishgen.py` had the `scale` and `create` switch bodies swapped in `NTFishModels.java` (compile error); fixed in the generator.
- Named cats: `mixin/CatRendererMixin` (CLIENT mixin, listed under `"client"` in `novamterram.mixins.json`) swaps the texture of any `Cat` whose custom name is Bulleit, Saleem, Goji or Pickles (case-insensitive) for `textures/entity/cat/<name>.png`. Purely visual; renaming restores the real coat. The four coats were removed from `data/minecraft/tags/cat_variant/default_spawns.json` (they only exist by name now; the variants are still registered).
- Cat textures: eye row y=6, x=5..9 must be symmetric `outer,inner,centre,inner,outer` (calico-derived coats are deliberately odd-eyed). `/home/claude/tex/catfix.py` fixed broken eyes and softened noise/contrast on every custom cat texture (local 5x5 mean, stripe contrast x0.72, named coats x0.5).
- Otter (generator `/home/claude/tex/ottergen3.py` + `otter_template.java`): parts body (chest) > rump > tail > tail2, head (skull, muzzle, ears; no neck) with whisker plates, four legs; slightly inflated cubes (`CubeDeformation`) instead of stepped boxes. Animation blends rest/swim/land poses with smoothed values stored on `OtterEntity` (`moveAmount`, `swimBlend`, `restBlend`) so nothing snaps. Seven coats (`SealEntity.setCoat` is floorMod 7): 0 river, 1 dark, 2 sea, 3 giant, 4 small_clawed, 5 ginger, 6 cream; textures `otter_<name>.png`, spawn rolls in `OtterEntity.finalizeSpawn` (coast, jungle/swamp, elsewhere; 2% cream anywhere).
- Creative tab regrouped: fruit/nuts/berries, gourds, cooking, honey, drinks/teas, mob drops, spawn eggs (land, birds, water), then every fish egg and bucket (`NTFish.ALL`).
- Labrador tea block texture redrawn (`/home/claude/tex/labrador.py`).
- Brewing/tea is NO LONGER on hold: the user asked for a kettle block over a fire that brews the mod's teas (update 84).

### Update 83 addendum: tea kettle, fireplace, sphagnum removal
- **Sphagnum moss carpet removed** (block, patch feature, Cranberry Bog entry). `textures/block/sphagnum.png` may linger; delete by hand.
- **Tea brewing** lives in `brewing/`: `NTBrewing` (block entity, recipe type/serializer `novamterram:kettle_brewing`, block tag `novamterram:kettle_heat`), `KettleRecipe` (parts = ingredient + count per cup; a stray item that belongs to no part blocks the brew), `KettleBlockEntity` (4 water, 4 ingredient slots of 16, brew progress, finished cups), `NTTeas` (the ONE table of herb tags `novamterram:tea_herbs/NAME` and brews; datagen builds recipes and item tags from it).
- Blocks: `copper_kettle` (`block/custom/KettleBlock`: water bucket/bottle fill it, ingredients go in one per click, empty hand shows status, sneak+empty hand takes the last ingredient back, glass bottle pours tea; TRIPOD state on campfires) and `fireplace` (`FireplaceBlock`, LIT+FACING, light 14, flint and steel / fire charge / flaming arrow, shovel douses). Heat sources are the tag `kettle_heat` (fireplace, campfires, furnaces, smoker, blast furnace, magma); blocks with LIT only heat while lit.
- All teas are now brewed ONLY in the kettle (old crafting-table tea recipes removed). New teas: labrador_infusion, wintergreen, rosemary, gentian, poppy, thistle (cleansing), spruce_tip, marsh, berry, meadow_blend, highland_blend. Teas show a description tooltip: lang key = item key + `.desc` (every `ContainerFoodItem.tea(...)` item needs one).
- Kettle recipe ids: `novamterram:kettle/<name>`; datagen builder `datagen/KettleRecipeBuilder` (saves with a null advancement). EMI has no plugin for the kettle recipe type, so those recipes are not shown in EMI.
- Textures: `block/kettle_copper.png`, 11 new tea item textures (`/tex/kettle_tex.py`). Kettle/fireplace models are built in `NTBlockStateProvider` (`box(...)` helper with explicit UVs).

## Update 84
- **EMI plugin** (`compat/emi/NTEmiPlugin` + `KettleEmiRecipe`): optional; EMI is a `compileOnly` API dependency (`dev.emi:emi-neoforge:1.1.23+1.21.1:api` from the Sleeping Town repo in build.gradle). Nothing else references these classes, so the mod runs without EMI. Herb tags have lang keys `tag.item.novamterram.tea_herbs.<name>`.
- **Named cats** (Saleem, Goji, Pickles, Bulleit) spawn naturally again (added to `cat_variant/default_spawns.json`) AND still get their texture when a cat is named that.
- **Dolphin breeding** (`entities/custom/dolphin/`): vanilla dolphins have no baby form, so `DolphinCalfEntity` (type `dolphin_calf`, extends Dolphin, `isBaby()` true) is born from two adults; grows up in 12000 ticks into a vanilla or (river parents) a river dolphin. `DolphinBehaviours` adds: feed fish -> love 600 ticks (persistent data `NTLoveUntil`, cooldown `NTBreedCool` 6000), `MateGoal`, pod cap 14 within 48 blocks, fish feed calves (+1200 growth), `JoinHuntGoal` (pod hunts together), calf protection (`LivingDamageEvent.Post`), `BubbleRingGoal`. All under `mobs.enable_dolphin_behaviours`.

## Update 86 (cleanup — removals; untested, sandbox cannot compile)
- Removed: biome-discovery advancements (kept root, petrified_cactus, geologist); the whole gemstone/trim/ore system (NTGem, gem ores, trim materials, armor trim atlas, gem trades/loot/config toggles) and lignite; rocks and their per-biome generation are kept (chiseled rock = two brick slabs stacked, plus stonecutting); bird feeders; the cat-name coat mixin (CatMixin); otters; Tidal Flats and Coastal Dunes biomes; frosted spruce from vanilla taiga/snowy taiga (TaigaRevamp; custom biomes still use it).
- Fish: exactly ONE new fish per biome. NTFish.ALL now has disjoint biome lists (16 species: trout, steelhead, arctic_char, bass, catfish, gar, carp, koi, piranha, tilapia, pupfish, tuna, mackerel, herring, grouper, blue_tang). First-gen PIKE/PERCH/ARAPAIMA/SARDINE/CLOWNFISH and sturgeon/snakehead/neon_tetra/angelfish/mahi_mahi/swordfish removed. Keep new fish biome lists disjoint.
- Stubs left (installer cannot delete): block/NTGem, block/custom/BirdFeederBlock, mixin/CatMixin, worldgen/NTTrimMaterials, client/TrimmedArmorModels, entities/custom/otter/*. Safe to delete by hand, plus orphan textures/loot tables for removed things. Golem trims (golemtrim/) and the PERIDOT_SPRING geothermal feature are kept. DUNE_*/FLATS_* placed/configured features remain defined but unused.

## Update 87 (untested; sandbox cannot compile)
- Golem trims were already gone (code stubs from update 86's predecessor); NTGolemTrims now only holds attachments (gourd head, goat bell, mob coat). Orphan golem textures/loot_modifier/recipe JSON are neutralised/unused and can be deleted by hand.
- ALL advancements removed: NTAdvancements is a stub, its provider is gone from DataGenerators, carve_* advancement JSON neutralised. Recipe-unlock advancements (recipes/…) still generate automatically; they are not shown.
- Named cats (Bulleit, Saleem, Goji, Pickles) keep their coat (CatRendererMixin + cat variants); only the coat-name mixin (CatMixin) is gone.
- Seal eye pixels redrawn on all 8 seal textures (2x2 dark eye + one dim gloss pixel).
- Doors/trapdoors: /home/claude/tex/doorgen.py generates a unique pattern per wood (20 kinds), vanilla grain/hinge/handle layout, trapdoor from the door's top half, flat 10x14 vanilla-style door items. Palette comes from <wood>_planks.png.
- Food: saturation modifiers brought near vanilla (stews/soups 0.6, fruits 0.3, pie 0.3); the most vivid food textures desaturated to ~0.72 mean HSV saturation.
- Plants removed as redundant: wild_lavender, purple_bluebell, golden_crocus, golden_broom, twinflower, coltsfoot, siberian_squill, blanket_flower, elephant_grass (spawns, dye recipes, tea herb members and tags updated). Their textures/models/loot may remain as orphans.

## Update 88 (untested)
- More plant pruning: removed lingonberry (+ its placed features), violet crocus, pasqueflower, sword fern, frost fern, wood sorrel, skunk cabbage, marsh marigold, prickly pear, cardinal flower. Thaw Meadows now uses snowdrop + vanilla azure bluet; nurse logs only grow moss and mushrooms.
- cleanup_update88.ps1 deletes every stub/orphan file left by updates 86-88 (gem/ore/trim/lignite/otter/feeder/golem-trim/advancement files, removed fish and plant textures). It only deletes the listed paths.

## Update 91
- Merged `golemtrim/GolemDispenser`, `GolemTrimEvents` and `NTDaylightSpawnEvents` into `NTEntityEvents` (`ModBusEvents` + new `GameBusEvents`); `NTGolemTrims` renamed `entities/NTAttachments`. Old files are empty stubs (deletable; see cleanup_update91.ps1).
- `OliveItem` removed: `OLIVE` is a plain `ItemNameBlockItem` for `OLIVE_HANGING` (same behaviour: right-click the underside of olive leaves).
- Config: removed dead `features.enable_ores` (+ "ores" gate group and Ores config section); fixed descriptions (trees, landforms, fish).
- Stale gem/ore comments cleaned. Tag JSONs verified against current fish/mob ids.

## Update 92
- Willows (tree and willow shrub) now only generate in Willow Bottomland; removed from Thaw Meadows, Meltwater Basin, Alder Carr and vanilla Swamp.
- Miombo copper-coloured stand used willow leaves; now orange autumnal leaves (gold stand uses yellow).
- Update 93: willow leaves only on willow trees; orange/yellow autumnal leaves only in the Autumnal Taiga (Miombo stands use miombo leaves, Piedmont/Appalachian maples are red, Piedmont poplars are oak, golden leaf litter removed from birch forests).

## Update 94
- Reverted maples: Appalachian Highlands and Piedmont use `MAPLE_SELECTOR` again (user decision: orange/yellow maples there are fine).
- **Poplar** wood set (`NTBlocks.POPLAR`, `RiparianTree.Kind.POPLAR`, tall bare trunk + high oval crown; textures from `/home/claude/tex/poplar_gen.py` + `doorgen_poplar.py`, door pattern "diamond").
- **Piedmont** is now a standalone biome: a slot on vanilla FOREST in `NTOverworldRegion` (temperate, inland, rolling), the foothill rule in `NTSpecialPlacement` is gone. Signature trees are poplars; hickory, post oak, maple, a little birch, laurel thickets, tall-grass meadow, horses.
- Blue Grove: surface is now mostly grass with blue podzol and coarse dirt patches; blue lichen (hanging + carpet) fully removed (`HangingBlueLichenBlock` is a stub); denser stands with wider glades, fewer giants, more pools.
- Birch forests: fewer golden aspens.

## Update 95
- Poplar log/tops are remapped red spruce textures (`poplar_gen.py`); poplar leaves are the vanilla oak leaves recoloured yellow-green.
- Royal Forest moss-block surface patches are narrower. Miombo: gold/copper stands removed, fewer trees, rounded canopy mounds (`SavannaTree.miombo`).
- Blue Grove: no mega spruces (the 2x2 sapling grower now grows a blue fir). Main tree is `BLUE_FIR_SELECTOR_KEY`: `FrostSpruceTree` shape in blue spruce wood and leaves (tall/medium/small), rare frosted-tip spruce, silver aspens, rhododendron thickets, large ferns, less blue podzol.

## Update 97
- Removed agave (block, Matorral/Chaparral patch entries, texture) and the three wreaths (blocks, tab, shepherd trades, datagen, recipes; `WreathBlock` is an empty stub, textures deleted). Flowers themselves stay.
- Banana textures redrawn (leaves, stem, plant stages, hanging bunch stages, item, chocolate banana).
- Seal head textures: front face and snout repainted on all 8 variants (eyes set in, pale muzzle). UVs unchanged.

## Update 98
- Removed: bunchberry, flame azalea, labrador tea, wintergreen, bracken, pickerelweed (and the ShoreFlora class, now a stub), blue moss block, regular `willow_leaves` (the Thaw Meadows shrub leaves), spruce cone, labrador infusion, wintergreen tea, spruce tip tea. Highland Blend is now heather + gentian + rosemary. Orange autumnal leaves are still used (autumn pines, maples, Autumnal Taiga) so they stay and are now in the creative tab.
- Mushrooms: `PORCINI` is no longer an `NTFlora` plant (so no longer a "small flower"); it is registered like glowcap/chanterelle. All three are in `c:mushrooms`; a bowl + any two mushrooms makes mushroom stew (`mushroom_stew_from_wild_mushrooms`); Forager's stew is now porcini + chanterelle + berries. Creative tab: porcini, chanterelle, glowcap together; red podzol and peat sit with the soils.
- Glowcap `mayPlaceOn` = blue podzol only (and `GlowGardenDecorator` checks it). Saffron crocus `mayPlaceOn` = saffron moss only.
- Fallen red spruce logs use `BARE_FALLEN_LOG` (no snow).
- Blue Grove: mega blue spruces are back (`MEGA_BLUE_*`, 1 + 25% extra per chunk), glades removed (fixed `CountPlacement.of(11)` fir stand), own aspen shape (`RiparianTree.Kind.BLUE_ASPEN`, `BLUE_ASPEN_PLACED`), blue moss hollows removed from the surface rule (the pool banks use vanilla moss).
- Textures: glowcap/chanterelle/porcini redrawn, saffron moss top/side redrawn, red podzol recoloured to the red maple leaf ramp.

## Update 100 (config overhaul)
- `Config.java` sections: `biomes` (master `enable_new_biomes` + one per biome, applied in `NTSlotRules.give`), `vanilla_biomes` (master + 14 family switches), `rocks` (biome/vanilla rocks + one per rock), `features`, `landmarks`, `new_mobs` (master + per mob), `mob_improvements` (master + per behaviour).
- Mob checks go through `Config.newMob(x)` / `Config.improved(x)` so the masters apply everywhere; `spawnOn` takes a `BooleanSupplier`.
- Vanilla-biome additions are gated by `NTPlacementFilter.vanilla()` (added to every gated placed feature in `NTPlacedFeatures.register`), which maps the biome at the position to a family via `Config.additionsEnabledIn`. Vanilla tree removals use `NTBiomeModifierTypes.GatedRemove` (our own modifier type) so turning a family off also restores vanilla trees.
- (update 161: the `landmarks` group no longer exists; formations a biome adds itself are in `landforms`.) Formerly the `landmarks` placement group: Landmarks.java features plus any placed feature named like arch/hoodoo/spire/butte/tor/column/dome/umbrella/cairn/stack/pinnacle/giant_bones/cliff_spike.
- Changing config paths resets saved values for moved options (mobs.*, terrain.*), all default true.
- Delivery rule (user, Update 99): send only files changed since the last update, plus an installer; cleanup script only when files must be deleted. Baseline now = pushed GitHub state (origin/main, update 99).

## Update 101 (Blue Grove trees, Silverbirch Taiga overhaul)
- Blue Grove: `MEGA_BLUE_ELDER` is no longer in the mega selector; it has its own `MEGA_BLUE_ELDER_PLACED_KEY` (1 in 60 chunks). Mega blue spruce `countExtra(1, 0.1f, 1)` (was 0.25). New `BLUE_SPRUCE_SHRUB_KEY/PLACED` (rhododendron-thicket shape in blue spruce wood, 1 in 3).
- Silverbirch Taiga is no longer frozen: temperature 0.35 (rain, no snow, water doesn't freeze), green grass colours, no snow-block surface, `SB_SNOW`/`SB_FROST` removed from the biome, not tagged IS_SNOWY. New placement: `SILVERBIRCH_GROVE_PLACED` (dense noise groves, scale 28) + thin scatter (`SILVERBIRCH_TREES_PLACED`), black spruce in noise stands, `SILVERBIRCH_GLADE_PLACED`/`MEADOW_PLACED` on open ground. Also takes the hillier part of vanilla Taiga (rule listed after Blackwood).

## Update 102 (cleanup + vanilla fit)
- Removed 76 unreferenced textures (sitka/hemlock/bigleaf maple sets, spout/sap/syrup, old sapling/leaf duplicates, white_suspicious_sand_*, blank, songbird_blue) and 24 orphan placed features + 14 orphan configured features (dunes, tidal flats, golden birch, great plains oaks, teak/balsa/mahogany/cloud-giant placements, amber cactus, fallen aspen, silver aspen, etc.). Nothing in a biome used them.
- Villager clothing now follows climate for every custom biome (`NovamTerram.registerVillagerTypes`); unlisted biomes stay plains.
- Dye recipes added: iris (2 blue), red aloe (orange), yucca (white).

## Update 103 (perf trims, biome gaps, plant uses)
- `NTPlacedFeatures.cheapestFirst`: for gated features the BiomeFilter moves ahead of the first BlockPredicateFilter (when InSquare + heightmap come first) and `NTPlacementFilter.vanilla()` goes right after it, so it tests the real position (before, it ran at the chunk corner). The config filter stays first. `spaced()`/`spacedWide()` test overhead leaves first (anyOf short-circuits).
- `NTSurfaceRules.biomeRules`: two grouped tests (any NT biome / listed vanilla biomes) instead of ~50 separate isBiome checks per surface block.
- Biome gaps fixed: `colors()` now sets the vanilla cave ambient mood sound; `addDefaultSoftDisks` moved into `baseGen` (19 biomes lacked sand/clay/gravel disks).
- Grasses/sedges/reeds (dry grass, cotton grass, bluestem, pampas grass, cattail, yareta) are no longer tagged flowers (bees ignore them). New recipes: 2 cotton grass -> string, 3 cattail -> 3 paper.

## Update 104 (more plant uses, biome villages, rosewood canopy)
- Dyes for sagebrush, sundew, puya, yareta, rosemary, pampas grass, bluestem, cattail; dry plants burn (100 ticks, data map); brewing: red aloe -> fire resistance, sundew -> poison, puya -> leaping (`NTBrewing`); trades: cartographers buy cattail, clerics buy sundew and red aloe, shepherds buy cotton grass, the wandering trader sells sagebrush/pampas/yareta/puya/sundew.
- Villages in our biomes, built from vanilla pieces with a wood swap (`VillageWoodProcessor`, type `novamterram:village_wood`, JSON `{from:[vanilla woods], to:<NTWoodSet name>}`): Blackwood (red spruce, taiga base), Autumnal Taiga (maple, taiga), Miombo Woodland (miombo, savanna), Piedmont (poplar, plains), Ozark Forest (hickory, plains), Willow Bottomland (weeping_willow, plains). Data in `resources/data/novamterram/worldgen/{structure,structure_set,template_pool/village,processor_list/village}`, generated by a script from vanilla 1.21.1 JSON; each vanilla processor list is copied with the wood swap appended. Registered in the `minecraft:village` structure tag. Spacing 40/20, exclusion zone from vanilla villages (10 chunks).
- Rosewood canopy: crowns are now domed blobs (`crownDome`) with undersides and rim clumps, two lower limbs with smaller domes, and a two-tier main crown, instead of single-layer discs.

## Update 105
- Climate ladder for taiga country: snowy tier (temperature below -0.45: snowy taiga, Larch Muskeg, Blue Grove, Thaw Meadows, frozen rivers) vs cool tier (-0.45 to -0.15: taiga, Blackwood, Silverbirch, Alder Carr, ordinary rivers). Rainy biomes must not take snowy-tier slots (rivers there freeze). Silverbirch no longer replaces SNOWY_TAIGA; Alder Carr only takes TAIGA/OLD_GROWTH_PINE at temperature -0.45..-0.1.
- Blue Grove elder spruce: one in ~200 chunks.
- Landmarks: RARITY_SCALE 4 -> 7; terrain landmarks (tors, buttes, spikes, arches, bones, vents) roughly halved in frequency; six new variants (standing_stones_dark, lone_menhir_mossy, balanced_rock_pale, butte_banded, rock_fin_slate, cleft_ice); Andean spires now four shapes (spire, needle, stub, twin), each rarer.
- Landmark loot: standing stones sometimes have a suspicious gravel block at the middle (`loot_table/archaeology/landmark_stones`), balanced rocks sometimes a chest buried 3 blocks under the neck (`loot_table/chests/landmark_rock`).
- Alder Carr is now IS_TAIGA and cold-variant frogs (with Silverbirch); it also spawns rabbits and a few wolves. Neither is IS_SNOWY.

## Update 107
- Cartographers (level 3) sell a "Village Map" to the nearest of our villages (structure tag `novamterram:on_village_maps`; lang `filled_map.novamterram.village`). Landmarks are features, not structures, so they cannot be located by a map.
- Buttes and arches (amber, karst, forest) sometimes have a suspicious sand/gravel block at their foot (`Landmarks.buriedFind`; sand uses vanilla `archaeology/desert_well`, gravel our `archaeology/landmark_stones`).
- Fletchers sell the local wood by villager type: taiga/snow = red spruce + maple, swamp = willow + alder, savanna = miombo, plains = poplar + hickory.

## Update 108
- Poplar leaves texture redrawn from the vanilla dark oak leaf pattern (baked green, no tint).
- Wolf variants `novamterram:blackwood` and `novamterram:silverbirch` (data/novamterram/wolf_variant, textures entity/wolf/*, recoloured from vanilla ashen) spawn only in those biomes.
- `BuriedFind` feature (land + lake): suspicious gravel/sand with `archaeology/landmark_stones` loot beside Alder Carr pools and in shallow Blackwood/Alder Carr water.
- Wanderers sell mossy cobbled slate and limestone.
- Audited: every wood set has boat + chest boat (entity, texture, renderer); fuels/compost/flammability are covered by tags and the wood-set loop. No change needed.

## Update 110
- `VillageWoodProcessor` (`novamterram:village_wood`) now also takes optional `frame` (logs), `trim` (fences, doors, trapdoors, buttons, plates), `rock` (cobblestone/mossy/stone bricks/stone/smooth stone become our rock), `sandstone` (amber/white/olivine) and `pots` (our potted saplings replace vanilla flower pots). Generated from `/tmp/gen_villages.py`-style data: village id, vanilla base, biomes, woods, rock, pots, tree features.
- Villages now: blackwood (red spruce, slate), autumnal (maple/larch, slate), miombo (miombo/baobab, serpentinite), piedmont (poplar/hickory, gneiss), ozark (hickory, limestone), willow (willow/alder, shale), jungle (teak/mahogany/balsa, limestone; jungle, bamboo jungle, karst jungle), rainforest (mahogany/teak/balsa, shale), sparse_jungle (teak/balsa, limestone), monsoon (rosewood/teak, shale), amber_sands (desert base, amber sandstone), blue spruce (slate). Salts 71230011-21. Village trees are placed features `village_tree_<wood>` (NTPlacedFeatures.VILLAGE_TREES), registered unmodified by the gate.
- Every one of our biomes has a dominant rock that covers the ground everywhere (the `when(blotch, ...)` wrappers were removed, except Cypress Fen).
- Landmark gate regex now includes andean needle/stub/twin.
- Villages have config switches (`villages.*`): a `novamterram:config` data condition (`ConfigCondition`, registered under CONDITION_CODECS) in each village structure_set JSON via `neoforge:conditions`. Master `villages.enable_villages` plus one per village.

## Update 111 (reverted in 112)
- A bad duplicate check (Pillow `getbbox` on RGBA looks at alpha only) wrongly reported the stripped logs identical to the logs, and they were redrawn. They were already distinct; update 112 restores the originals.

## Update 113
- Village config toggles (see Update 110 note): `Config.villageEnabled(id)`, `ConfigCondition`, `neoforge:conditions` on the 12 village structure sets. Lang section "Villages".
- Wood texture audit (correct RGB comparison): no wood part is a copy of a vanilla texture, no duplicate parts within a wood, every wood has door, trapdoor, sign, hanging sign, boat, chest boat and sapling textures. Close to vanilla (mean difference under 12): teak planks (oak), pistachio/hickory/almond/maple logs (acacia), mahogany logs and planks (dark oak, mangrove), balsa log (dark oak), red cedar planks (jungle), red spruce planks (spruce), alder planks (oak). Orphan sign textures from removed woods: bigleaf_maple, sitka_spruce, hemlock (signs and hanging).

## Update 114 (bundles 110-114 for the user)
- Redrawn: `item/banana`, `item/chocolate_banana`, `block/banana_leaves` (procedural, pixel art; leaf has a midrib, slanting veins and torn slits).
- Huckleberry bush stages 0-2 now differ from blueberry (same bush; stage 0-1 bronze new growth, stage 2 pink flowers). Stage 3 berries already differed.
- Wood identity pass (colour only, shape and grain kept): planks family recoloured for teak, alder, mahogany, red cedar, red spruce (planks, doors, trapdoors, stripped logs, signs, hanging signs, boats, chest boats, item icons, gui hanging sign). Logs of almond, hickory, pistachio, maple, red cedar, teak, mahogany, balsa re-ramped to their own palette and flipped/offset so they no longer share a pattern with acacia/dark oak. Mahogany log top too.
- Per user review: pistachio and maple logs reverted to the originals; balsa log, and all teak and mahogany textures, are a 50% blend of old and new.
- Removed (user-approved cleanup script): stale sign textures for bigleaf_maple, sitka_spruce, hemlock (plain and hanging). Only comments still mention those names.

## Update 115
- Village banners: 12 data banner patterns (`data/novamterram/banner_pattern/<id>.json`, one per village family, ids = `VillageBanners.IDS`), pattern items `<id>_banner_pattern` (component `provides_banner_patterns` -> tag `novamterram:pattern_item/<id>`), textures `entity/banner/<id>.png` + `entity/shield/<id>.png` (64x64, white mask; front at (1,1), back at (22,1)), item icons. Lang: `block.novamterram.banner.<id>.<color>` and `item.novamterram.<id>_banner_pattern.desc` (generated in NTLanguageProvider.addText).
- `VillageBanner` feature (`novamterram:village_banner`, config pattern/base/color/post) places a 2-block post with the banner; hand-written configured+placed features `village_banner_<id>` are listed as `feature_pool_element` (weight 3) in each village's `decor.json`.
- Trades (NTTrades.villageTrades): villagers are matched by the BIOME they stand in (`inBiomes`) since families share vanilla villager types. Masons: local cobble/polished/bricks/chiseled (amber sandstone for Amber Sands); shepherds: two regional dyes, the village banner (3 emeralds) and the crest pattern item (8); farmers: blueberry/huckleberry buy, berry jam, berry pie, banana buy and banana bread/chocolate banana/tropical bowl.
- New foods: `banana_bread` (shaped), `berry_jam` (bowl food). Composter values added for berry pie, bread, jam, chocolate banana, honeyed berries.
- Tags: all edible items of ours go in `c:foods`; plus `c:foods/{berry,fruit,pie,bread,soup,candy,jam}`, `c:nuts`, `c:crops/banana`, `novamterram:village_banner_patterns`; blocks and items `c:stripped_logs`, `c:stripped_woods`, `c:fences(/wooden)`, `c:fence_gates(/wooden)`, `c:cobblestones/{normal,mossy}`, `c:sands`, `c:sandstone/{blocks,slabs,stairs}` (block tags defined in NTBlockTagProvider.commonBlock, copied to items).
- Textures redrawn to sit beside vanilla (loaf, bowl seen from above, banner cloth item).

## Update 116 (swamps overhaul; includes update 115)
- Climate split: Cypress Fen ("Cypress Bayou" in lang) takes the warm half of the vanilla Swamp slot (`NTOverworldRegion`: `.temperature(-0.15, 1.0)`), the cool half stays vanilla Swamp. `density_function/bayou_channel_boost.json` temperature spline moved to match (-0.2/-0.15).
- New wood: cypress (`NTBlocks.CYPRESS`, `NTWoodTypes.CYPRESS`, tree grower, boats, trades, all textures). Fen trees (`NTConfiguredTrees` FEN_*, bayou cypress) use it; `CYPRESS_TREE_KEY` is also the sapling tree and the `village_tree_cypress` feature. The Cypress Fen's sunken log is cypress (Mirror Mire keeps stripped oak).
- Spanish moss: `SpanishMossBlock` (vine-like, climbable, random-tick growth, TIP property), `SpanishMossFeature` (hangs from leaves/logs), `TreeBuilder.hangMoss` used by `BayouCypress`.
- Mushrooms: `INKCAP`, `DEATHCAP` (small; deathcap poisons, deliberately NOT in `c:mushrooms`), `INKCAP_BLOCK`, `DEATHCAP_BLOCK` (huge, `HugeMushroomBlock`, multipart blockstate generated in `NTBlockStateProvider.hugeMushroom`). Inkcap crafts black dye.
- `SwampOverhaul` (worldgen/biome/features): configured + placed features for bayou and vanilla Swamp (alder, big/small mushrooms, moss, mud). Two biome modifiers on `Biomes.SWAMP`. GloomRevamp no longer adds wisteria or red/brown shrooms to the Swamp.
- Owl (`OwlEntity`, barred/screech, night hunter, perches by day, `Config.ENABLE_OWL`), spawns in the bayou (biome factory) and the Swamp (`owls_swamp` modifier). No custom sounds: vanilla flute pitched down.
- Frogs: variants `bullfrog`, `treefrog` (bayou), `bog_frog`, `leopard_frog` (Swamp) in `NTEntities.FROG_VARIANTS`; assigned by `FrogMixin` (`Frog.finalizeSpawn`) through `FrogVariants`, switch `mob_improvements.enable_swamp_frogs`; frogs also spawn more often (`frogs_swamp`).
- Witch huts: custom structure `novamterram:witch_hut` (`WoodenWitchHut`, wrapper piece `WoodenWitchHutPiece` holding a vanilla `SwampHutPiece` and re-skinning spruce/oak to cypress (bayou, with hanging moss) or alder (Swamp)). Structure sets spacing 26/8, salts 71230031/32, switch `villages.enable_swamp_witch_huts` (condition key `witch_huts`). `minecraft:worldgen/biome/has_structure/swamp_hut` is replaced so only the mangrove swamp keeps the vanilla hut.
- Villages: `bayou` (cypress, travertine, biome cypress_fen) and `swamp` (alder, soapstone, biome minecraft:swamp), cloned from the willow village JSON; salts 71230022/23; ids added to `Config.VILLAGE_IDS`, `VillageBanners`, `NTTrades.families`, village tags; banner crests drawn (`entity/banner/{bayou,swamp}.png`, item icons).
- Update 115 (banners, trades, berry/banana uses, common tags) is merged into this package.

## Update 117
- Fix: `FrogVariant` lives in `net.minecraft.world.entity.animal` (not `.frog`).
- Vanilla huge red/brown mushrooms are back in the Swamp (`SWAMP_BIG_RED/BROWN`, vanilla `TreeFeatures.HUGE_*`).
- Frog mechanics: variants have a temperature class (bullfrog warm -> pearlescent froglight, tree/leopard frog temperate -> ochre, bog frog cold -> verdant); `FrogVariants.onFroglightDropped` recolours a froglight item dropped next to our frog. `minecraft:frog_food` also holds silverfish and endermites; owls hunt frogs and tadpoles.

## Update 118
- Fix: `FlyingAnimal` is `net.minecraft.world.entity.animal.FlyingAnimal`.
- Owl mechanics: feed raw rabbit/chicken (heals, trust for 10 min); trusted owl drops feathers and gives its player night vision at night within 8 blocks; roosting owls shed feathers and wake when a non-sneaking player comes within 3 blocks; owls roost in thunderstorms too. Slow work runs once a second (`slowTick`).

## Update 119
- Fix: 1.21.1 has no `PROVIDES_BANNER_PATTERNS` component; village pattern items are `BannerPatternItem(TagKey, props)` (tag `novamterram:pattern_item/<id>`, desc key `item.novamterram.<id>_banner_pattern.desc`).

## Update 120
- Fix: duplicate `swamp_hut.json` (hand-written vs generated). The vanilla `has_structure/swamp_hut` tag is now replaced in `NTBiomeTagsProvider` (mangrove swamp, Mirror Mire, muskeg); the hand-written file was deleted.

## Update 121
- Fix: configured feature key `cypress_tree` already existed; the new bayou cypress (sapling tree, village tree) is `bayou_cypress_tree` (`CYPRESS_TREE_KEY`).

## Update 122
- Fix: the huge mushroom item models now use `block/cube_all` directly (datagen could not find the `<name>_inventory` block model while generating item models).

## Update 123
- Owl textures redrawn by hand (palette per kind, belly streaks, facial disc); owl spawn egg model added (`models/item/owl_spawn_egg.json`).
- New `SwampAlder` tree feature (`swamp_alder_tree`, leaning forked trunk, broad lumpy crown) replaces the conical carr alder in the vanilla Swamp (`SwampOverhaul.SWAMP_ALDER`). The old alder tree (`RiparianTree.ALDER`) is narrow and conical and looked like a larch or spruce.
- `alder_leaves` and `cypress_leaves` are now drawn from scratch (alder: rounded leaf clusters; cypress: calm feathery fronds), not recolours of spruce leaves.
- Spanish moss: redrawn (3 wavy sage strands that tile vertically; tip tapers), far sparser (feature config, bayou tree chance 0.05, max length 5).
- Fewer bayou cypresses (bald cypress countExtra 1/0.25, pond cypress 1 in 2, ghost cypress 1 in 9).
- Lang: `tag.item.c.*` for crops/banana, nuts, foods/{jam,berry,fruit,pie,bread,soup,candy} and `tag.item.novamterram.village_banner_patterns` (EMI replaces the slash of a tag path with a dot).
- All vanilla textures (1.21.1) are mirrored for reference with `git clone --depth 1 --branch 1.21.1 --filter=blob:none --sparse https://github.com/InventivetalentDev/minecraft-assets.git` + `git sparse-checkout set assets/minecraft/textures` (3070 PNGs). Vanilla leaf textures are ~30-45% see-through (77-112 of 256 pixels) with 4-6 colours; ours must be too (never solid). Our leaves are baked-colour (only baobab/myrtle are tinted), so bake colours to the biome foliage: Swamp foliage is olive (0x6A7039), Cypress Bayou foliage 0x4F6A2C.
- Update 123b: `alder_leaves` (olive ramp for the Swamp) and `cypress_leaves` (yellow-olive for the Bayou) regenerated with vanilla-like holes (about 36% transparent).

## Update 124
- Owl: new model (8x6x6 head, broad ear tufts on both kinds, folded wings, fanned tail, feet) and four redrawn textures (`/tmp/w/owl3.py`); `isFlying()` now needs >6 ticks airborne (no fly pose on egg spawn); own sounds (`NTSounds`, `sounds.json`, synthesised ogg in `sounds/entity/owl`), subtitles in `NTLanguageProvider.addText`.
- Vanilla Swamp: `SwampLook` biome modifier (`NTBiomeModifierTypes`) sets water/fog/foliage/grass colours; nightshade + belladonna (`NTFlora`), witch garden, glowcaps, rare wisteria (1 in 70), alder snag replaces the larch `SWAMP_SNAG` (removed from `GloomRevamp` ADD_SWAMP). No red spruce source found in the Swamp.
- Mangrove swamp: vanilla `trees_mangrove` removed (RemoveFeaturesBiomeModifier), sparse mangroves, `MangroveShoal` mud banks, clay beds, mud banks, reeds, lilies, glowcaps, nightshade, inkcaps, Spanish moss, owl spawns, own colours.

## Update 125
- Vanilla Swamp foliage/grass now a mix of old and new (`0x638036` / `0x6A8639`). Swamp, Cypress Fen (bayou) and Mirror Mire get `LAKE` pools (`SwampOverhaul.SWAMP_POOL`, rarity 2/3/3), Karst Jungle moss-edged pools.
- Mangrove: shoals stay submerged (top = water surface − 1, crown flush), vanilla-like density (3 mangroves + 17 tall, vs vanilla 25), grass, tall grass, ferns, flowers added. Hand-built new tree shapes NOT done yet.
- Meltwater Basin removed everywhere (config toggle, placement, biome, surface rules, tags, mobs). `cleanup_update125.ps1` deletes the stale generated biome json.
- Mirror Mire: pools, inkcaps, glowcaps; Karst Jungle: pools (first steps only).

## Update 126
- Mirror Mire (still only inside the Blue Grove): cypress/ghost-cypress trees and dead bush removed from the biome factory; now silver aspens, drowned aspen snags, frost spruce, frost-flower beds (frostbell, glacier lily), blue mushrooms, glowcaps, inkcaps, snow hummocks and pools (`SwampOverhaul` mire keys).
- Karst Jungle: tree density cut (~5.8 -> ~2.8 per chunk) and five own shapes in `KarstTree` (tower, terrace, leaner, new UMBRELLA and CLOUD) using existing woods (jungle, teak, mahogany).

## Update 127
- Mangrove swamp: own tree shapes in `tree/MangroveTree` (STILT on prop roots, LEANER, THICKET), vanilla mangrove wood, hanging propagules; counts 5/4/3 plus 2 vanilla + 6 tall vanilla (20 total). Extra frog spawns.

## Update 128
- Owl nests: `OwlNestBlock` (half-height twig nest, slab model), crafted from 5 sticks + feather, generated atop tree crowns in Swamp/Mangrove/Cypress Fen (TOP_LAYER_MODIFICATION, `SwampOverhaul` *_NESTS). Owls prefer to roost on a nest (`PerchGoal.findPerch`) and shed feathers 3x as often there.
- Brewing (`NTPotionMixes`, `RegisterBrewingRecipesEvent`): nightshade->poison, belladonna->weakness, deathcap->harming, glowcap->night vision, feather->slow falling (all from awkward).
- Item tag `novamterram:witch_herbs`; trades: swamp-biome clerics buy nightshade/belladonna, sell glowcap/deathcap; fletchers sell nests, leatherworkers buy feathers; wandering trader sells herbs and (rare) nests.

## Update 129
- Fix: owl nest recipe used a save name equal to the default (datagen crash) -> `.save(recipeOutput)`. `SwampOverhaul` nest registration moved into a typed helper (`registerNest`) so there is no unchecked cast.

## Update 132
- `LakeFeature` is deprecated in 1.21.1 (found with lint_deprecation.gradle): swamp/fen/mire/karst pools now use own `SurfacePool` feature (config = rim block; digs flat dirt/sand only). Other deprecation notes in the build (isSolid, hasChunkAt, getSeaLevel, ...) are in older files, not SwampOverhaul.

## Update 133
- Every deprecation warning of the build removed (verified against NeoForge 1.21.1 sources on GitHub): isSolid -> blocksMotion; hasChunkAt -> Level.isLoaded; getSeaLevel -> chunk generator (`NTEntityEvents.seaLevel`); getFluidHeight -> getFluidTypeHeight(WATER_TYPE); canBreatheUnderwater -> !canDrownInFluidType(WATER_TYPE); growCrop -> applyBonemeal(..., null); builtInRegistryHolder -> BLOCK::wrapAsHolder; FoodProperties effect supplier; getCloneItemStack(state, hit, level, pos, player); StructureProcessor.process(..., template); BoatRenderer no longer overrides getTextureLocation; Kettle mirror without BlockState.rotate; PetrifiedCactus liquid() -> fluid state.
- Owl kind chosen on its first tick (no deprecated finalizeSpawn override). Villager types now a NeoForge data map (`NovamTerram.villagerTypes()` -> `NTDataMapProvider`), BY_BIOME no longer touched.

## Update 134
- Audit of the pushed repo (update 133 compiled). Removed 43 unused imports in 22 files. Per-entity tick handlers now test the entity type before reading the config switches (every entity in the world passes through them). `BlockBehaviourMixin` (runs for every collision shape) does the cheap type checks before the leaves tag lookup. `NTBiomePlacementMixin` skips sampling the climate for rivers/caves (`NTSpecialPlacement.keeps`).
- Bug: the removed Meltwater Basin's terrain dips (`meltwater_boost` density function + `meltwater_kettles` noise) were still added in `terrain_boosts.json`, carving odd basins in cold inland land with no biome there. Both files deleted, reference removed.
- `build.gradle` now always passes `-Xlint:deprecation -Xlint:unchecked` (lint_deprecation.gradle is no longer needed).

## Update 135
- Log review: `blocksMotion()` (my 133 replacement for `isSolid()`) is deprecated too. All callers now use `util/Ground.solid(level, pos)` (block has a collision shape). Update 132 had never reached the repo, so `SurfacePool` + the `LakeFeature` replacement + retuned pool placement were re-delivered (`SwampOverhaul`, `NTFeatures`, `SurfacePool`). The remaining WARN lines of a run (mixin refmaps, Sodium/Iris rules, class-version 65, the lithium/modernfix `getTemperature` overwrite, `.mcassetsroot` schema) come from the dev environment or other mods, not from this mod.
- `gradle.properties`: `org.gradle.warning.mode=all` so the "Deprecated Gradle features" note lists its sources.

## Update 136
- Rivers: `minecraft:overworld/offset` is now `novamterram:offset_raw` (the old content, cached) minus a river dip: where |ridges| < 0.05 (fading out by 0.09) and the ground is lowland (offset below -0.22, fading out) the ground is pulled down toward offset -0.545 (bed about y 58), so river biome is always under water. Mountains (offset above -0.22) are not cut.
- Willow Bottomland and Alder Carr bands narrowed to weirdness 0.05..0.095 (was 0.05..0.12): thinner strips along rivers.
- Mirror Mire: `density_function/mire_boost.json` (added in `terrain_boosts.json`, masks equal `NTSpecialPlacement`'s MIRE_* limits) flattens it to offset -0.522 (a block or two under the water, no hummock noise). Its hummocks are now 4 mud humps per chunk (2-4 radius, placed in the LAKES step, replacing water) that just break the surface, so trees and flowers root there; the old pools are not used in the mire.
- `SurfacePool` now calls `FeatureUtil.sealWater` (walls every open side, plugs holes) and no longer leaves a one-block island in its middle: no more water running off pools.
- Owl: new smaller round head (7x5x5), tufts only on screech owls, new body/wing/tail proportions and hand-painted textures (`/tmp/w/owl4.py` generator logic: face disc, barred chest, streaked belly). Hyena: head 7x6x5 and narrower snout, neck+head now turn by the full yaw/pitch, new textures (tan with a few clear spots, dark legs/muzzle/mane). Seal: body 9 long (was 11), land movement = both front flippers push together and the rump follows, swimming = hind flippers sweep with a body ripple; textures redrawn per coat (countershaded bands + regular markings, no random noise).

## Update 137
- Owl kind is now picked in `finalizeSpawn` (fallback in `tick`), so the coat no longer swaps after spawning.
- Karst Jungle trees: `TreeBuilder.bridge()` joins every separate leaf clump to the wood-connected mass before `finish()`; called from `KarstTree`.
- Mirror Mire: `MireFrost` feature (ice sheets with open leads, single-layer snow on humps, rare blue-ice spire) added to the mire's LAKES modifier; the biome no longer uses the blanket vanilla freeze, so part of the water stays open and part is iced.
- Thaw Meadows: grass/foliage colours changed to spring yellow-green (no SWAMP modifier), added birch scatter, willow thickets, tall grass, ferns, plain flowers, more grass and flower counts; old snow is exactly one layer and the snow feature runs once per chunk.
- Hyena and seal textures regenerated (noise-driven fur and countershading, kept at 64x64 because the model UVs are 1 texel per unit). Seal model slimmed (body 7x6x9, rump 5x5x7, head 5x5x5).

## Update 138
- Thaw Meadows now mixes both climates by the same slow map the old snow uses (`ThawMeadows.wave`, `FROZEN_BELOW`/`OPEN_ABOVE`): new `NTPlacementFilter` modes `thawFrozen()` / `thawOpen()`. Frozen drifts get snowy/frost spruce and frost flowers; thawed stretches get birch; larch, gnarled krummholz birch, birch and willow shrubs are everywhere.
- `ColdCoastRevamp` (new): additions-only overhaul of vanilla Stony Shore (sea stacks, tall banded towers, rare sea arch, tide pools, pebble beds, scree boulders, moss, stunted spruce/birch) and Ice Spikes (needle spires, banded glacier pillars, shard clusters, rare ice arch, frozen tarns, powder-snow pits, frost flowers, frost-bitten spruce). All placed features have their own `cold_coast_*` keys. Wired into NTConfiguredFeatures / NTPlacedFeatures / NTBiomeModifiers next to SwampOverhaul.

## Update 139 (includes everything from 138)
- Ice Spikes terrain: `ice_boost` density function (added to `terrain_boosts` next to bog/mire): where temperature <= -0.5, humidity <= -0.38, raw weirdness > 0, inland and low erosion, it adds glacial-shelf terraces (spline of noise `ice_shelf`, treads 0/4/8 blocks), low sastrugi dunes (`ice_dunes`) and rare frozen-lake basins (`ice_basins`, dip up to ~12 blocks; they flood and freeze). The mask only approximates vanilla's Ice Spikes climate cell, so the terrain may also appear in cold plains next to it.
- New features: `IceCrevasse`, `ShoreBlowhole`. New spire/arch variants (all `SpireConfiguration` presets): ice twins, serac (mushroom cap), cairns, deep-blue spires, banded tiers; shore skerries, wave-cut plinth, banded tuff needle. Moraine boulders, frost flora, snow rime, large ferns and rabbit burrows + extra rabbit spawns in Ice Spikes; thrift, heath (heather + sweet berry), kelp wrack and driftwood on Stony Shore. Only existing blocks and mobs are used.

## Update 140 (Mushroom Fields overhaul, Fungal Reach cave, includes the 139 crash fix)
- **Fix:** `NTPlacedTrees` `countExtra(1, 0.3f, 1)` crashed datagen ("Chance data cannot be represented as list weight"); chances must be 0.05/0.1/0.2/0.25/0.5/0.75. Changed to 0.25.
- **Mushrooms:** four new small mushrooms (`amber_cap`, `violet_cap`, `pearl_cap`, `wisp_cap`: vanilla `MushroomBlock`, so they spread and bone-meal into giants; items registered next to the blocks like inkcap) and four giant cap blocks (`*_cap_block`, HugeMushroomBlock). Plants `spore_sprout` (NTFlora cross) and `pale_stalks` (NTFlora tall). Datagen wiring: block states, item models, loot, axe tag, composters, stew tag, creative tab.
- **Giants:** `GiantMushroom` feature (+ `GiantMushroomConfiguration`, shapes DOME / PARASOL / PAGODA / CROOK / CLUSTER / PUFFBALL) plans stem and cap position sets, rejects if the stem is blocked or >30% of the cap is, then writes with correct face properties. `FairyRing` feature. All registered in `NTFeatures`.
- **MushroomFieldsRevamp** (new, same pattern as ColdCoastRevamp): configured/placed/modifiers wired in NTConfiguredFeatures/NTPlacedFeatures/NTBiomeModifiers. Surface additions use `gate("mushroom")` (config `features`-style switch = `biomes.enable_mushroom_overhaul`, see `Config.featureEnabled`); cave features are ungated (the biome is the switch). Adds dappled mooshroom spawns to `Biomes.MUSHROOM_FIELDS`.
- **Mooshroom:** `DappledMooshroom extends Cow` (kinds amber/violet/pearl/wisp, synched int, breeding inherits, shear -> Cow + 5 mushrooms, bowl -> stew); renderer = vanilla `CowModel`/`ModelLayers.COW` + custom `MushroomLayer`; textures `entity/dappled_mooshroom/*.png`; egg, loot, config `new_mobs.enable_dappled_mooshroom`, spawn rule = mycelium below, any light.
- **Fungal Reach is now a cave biome:** surface slot removed from `NTOverworldRegion`; a climate point (continentalness -1.2..-1.0, depth 0.2..0.9, offset 0) puts it under the islands; `createFungalReach` rewritten (VEGETATION_PATCH floor/ceiling, giants, fairy rings, no particles); `fungalReach()` surface rule is now cave floor/ceiling; removed from surface-biome tags, added to `IS_CAVE`.
- **Islands:** slot rule gives `MUSHROOM_FIELDS` to deep ocean at continentalness -1.05..-1.025; `vanilla_offset.json` island hump plateau extended (-1.1 -> -1.06, slope ends -1.0 instead of -1.02).
- Untested: nothing compiled. Needs runData then a NEW world; check the cave depth window (0.2..0.9) and the island size.

## Update 141 (merge of 136-140 plus fixes)
- Package carries every file changed in updates 136-140, so it can be applied on its own over update 135.
- Signs atlases (`assets/minecraft/atlases/signs.json`, `hanging_signs.json`): the key of a `single` source is `resource`, not `sprite` (wrong key = "No key resource in MapLike" and the blue spruce sign texture is lost).
- Missing models for the new mushroom blocks came from an incomplete runData (the 139 countExtra crash). Their blockstates/models/item models are now also written by hand into `src/generated` in datagen's exact format; runData overwrites them with identical output.
- Mushroom Fields: three more ground disks (grass, moss, coarse dirt) besides podzol hollows; cave placements have BiomeFilter before the environment scan and lower counts.
- Dappled mooshroom skins redrawn (bold patches, cow-UV face with muzzle/eyes), script was /tmp/w/moo141.py.
- Hyena: DATA_VARIANT (tawny, ash, russet, smoke, pale), picked in finalizeSpawn, saved as `Variant`; textures `hyena_ash/russet/smoke/pale.png` are recolours of `hyena.png`.
- Owl model: trailing primaries on each wing and a fanned tail (same UV regions reused). OwlEntity no longer overrides finalizeSpawn (Mob.finalizeSpawn is deprecated to call; the kind is picked in tick).
- DappledMooshroomRenderer uses the 7-argument `renderSingleBlock(..., ModelData.EMPTY, null)`.

## Update 142
- Mushroom Fields: giants made sparse (rarity 6-10 each, no more 0-2 per chunk); six new shapes use vanilla red/brown caps (TOADSTOOL, LEANER, BELL added to `GiantMushroomConfiguration.Shape` / `GiantMushroom`); extra ground disks (rooted dirt, dirt) and a grass/fern/sprout lawn patch.
- Islands wider: `vanilla_offset.json` plateau now runs to continentalness -1.0 (slope to -0.93); mushroom slot -1.05..-0.99; Fungal Reach climate point to -0.99.
- Fungal Reach is a lush cave: surface rule = grass floor with mycelium/moss/podzol/mud patches, moss + mycelium ceiling; features add lawn, jungle bushes, cave vines (glow berries), spore blossoms, rooted azaleas, glow lichen.
- DappledMooshroomRenderer: bigger mushrooms (1.35-1.5x) plus three that hang off flank and belly.
- Thaw Meadows trees thinned (rarity filters instead of countExtra).
- Owl: kind picked in onAddedToLevel (before the first sync) so no wrong-coat flash.
- Cap dyes (orange/purple/white/cyan) and enderman-holdable tag for the four small caps; compost and mushroom tag were already in 140.

## Update 143: ten cave biomes (`worldgen/biome/features/CaveBiomes.java`)
- Biomes (keys in NTBiomes): crystal_hollows, ember_caverns, dustvault, ossuary, flooded_grotto, glacial_cavern, slate_galleries, rootmire, honeycomb_hollow, salt_cavern. One config switch `biomes.enable_cave_biomes`.
- Data-driven: the `FEATS` list (static block) builds configured features, placed features (own keys `cave_<biome>_<name>[_placed]`, never shared between biomes) and each biome's decoration (`featuresOf`). Add a feature = one `own(...)`/`vanilla(...)` line.
- Climate boxes in `addPoints` never overlap each other, keep humidity < 0.7 (vanilla lush) and continentalness < 0.8 (vanilla dripstone) and start above -0.98 (Fungal Reach ends at -0.99). Shallow layer depth 0.2-0.55 split by temperature/humidity; deep layer 0.55-0.9 split by temperature/continentalness.
- Surface rules: `NTSurfaceRules.caveBiomes()` (floor/ceiling blocks; never put falling blocks on a ceiling).
- Placement order: BiomeFilter before EnvironmentScan so attempts outside the biome stop early.
- All are in IS_OVERWORLD etc. via the NTBiomes.ALL loop in NTBiomeTagsProvider; also `c:is_cave` and some climate tags.

## Update 144: rock formations and richer cave biomes
- New feature `worldgen/biome/features/CaveFormation` + `CaveFormationConfiguration` (registered as `NTFeatures.CAVE_FORMATION`): shapes SPIKE, LEAN, COLUMN (floor to ceiling, flared ends), CLUSTER, CURTAIN (wavy hanging wall) and HOODOO (stem + wide cap); `hanging` picks ceiling or floor. Origin = free block next to the floor/ceiling (use `floorAir`/`ceilingAir`); it checks it is anchored on a sturdy face and drops itself if more than a quarter is blocked.
- New blocks `rock_salt`, `emberstone` (light 7), `fossil_stone` (textures hand-drawn, full datagen wiring, pickaxe + needs-stone-tool); used in surface rules and formations.
- `CaveBiomes` feature list is now built lazily in `build()` (needs NTBlocks); every biome has its own formations. A `GENERAL` set (plain stone spires, hangers, pillars, hoodoos) is added to every overworld biome by `CaveBiomes.modifiers` (biome modifier `cave_formations_everywhere`).

## Update 145: bigger, distinct cave biomes; landmarks spaced; mushroom and island fixes
- Removed: Salt Cavern, rock salt, fossil stone (blocks, textures, biome, surface rules, tags). Emberstone stays. Stale generated files for them must be deleted by hand (cleanup script in the update) because runData does not delete.
- `CaveChamber` (+ `CaveChamberConfiguration`, `NTFeatures.CAVE_CHAMBER`): grand caverns (up to four overlapping rounded chambers, flat floor, wobbly edge) cut from solid rock in the UNDERGROUND_STRUCTURES step (`early(...)` entries in `CaveBiomes`), dressed with floor/roof/wall palettes and optional lake (water, lava, ice-topped water). Aborts if it would cut liquid. Reach is capped at 15 blocks (a feature may only touch the neighbouring chunks).
- Each cave biome has its own chamber, e.g. Ember = lava lake, Flooded = deep lake, Glacial = frozen lake, Slate = ore-studded walls, Dustvault = banded sandstone walls and cacti, Ossuary = skulls/bone/webs, Rootmire = mud pond, Honeycomb = grass and honeycomb hall, Crystal = budding amethyst walls and amethyst spears.
- Cave climate boxes re-split into big regions (shallow: cold / mild by humidity / warm by humidity; deep: by temperature only).
- Landmarks: `NTPlacementFilter.landmark(index,count)` (one landmark per 6x6-chunk cell, hash picks the chunk and kind) and `.site()` (dry, level, same biome all round, above sea level) via `NTPlacedFeatures.landmarkSpot`. Used for `Landmarks` and the Ice Spikes rock features.
- GiantMushroom refuses to touch another mushroom; Mushroom Fields giants rarity doubled, small plants thinned.
- vanilla_offset.json: mushroom island terrain now ends (-1.03 plateau, -0.99 shore) inside the mushroom biome slot; before, terrain rose past the biome edge and made islands with cold-ocean biome.

## Update 146: more cave variety (merged with 145)
- Every cave biome now has three cavern kinds (`early(...)`): hall (rarity 4), tall narrow chasm (6) and dome (7), same palette, different shapes.
- `CaveFormation` shapes ARCH and BRIDGE (two feet on the floor, curved/flat span; needs floor at the far end, else it fails quietly).
- Waterfalls/lavafalls: `spring(fluid)` = `Feature.SPRING` with our rock list as valid blocks (Flooded, Glacial meltwater, Ember lava).
- Per-biome ores (coal/gold/copper/iron/lapis/redstone veins), mushroom patches (Ossuary, Rootmire), spore blossoms (Honeycomb), cave spiders (Ossuary), silverfish (Slate).
- Per-biome sound: ambient loop/additions and music chosen in `make` by biome id.
- Not done: sinkhole entrances from the surface and buried finds (handbuilt-structure rule / surface biome differs from the cave biome).

## Update 147: cave mouths (merged with 145 and 146)
- `CaveEntrance` feature (`NTFeatures.CAVE_ENTRANCE`, configured/placed/modifiers in the same class): a slanted funnel-shaped sinkhole dug from the surface down to the first open dry cave block within 30 blocks along its slant; refuses if it would cut liquid; walls dressed (earth / sand / ice kinds), glow lichen, ragged rim. Reach capped at 14 blocks.
- Placement: `NTPlacementFilter.entrance()` (own 8-chunk cell grid and hash, so never in a landmark's cell) + 4 tries + `site()`. Biomes: plains/forests/taigas/hills/savanna/jungles (earth), desert/badlands (sand), snowy plains/snowy taiga/grove (ice).

## Update 148 (merged with 145-147)
- Cattail is now `CattailBlock` (TallFlowerBlock + waterlogged lower half, roots in dirt/sand/gravel/clay/mud; factory `NTFlora.reed`). `ShoreGrowth.WaterReeds` plants it in one-block-deep water (placed in swamp 1/2, mangrove swamp 1/3, river 1/5 per chunk); the bank feature `ShoreReeds` is unchanged, so a biome can use either or both.
- New `beach_grass` (`SandGrassBlock`, `NTFlora.sandGrass`, hand-drawn texture): rare tuft patches on vanilla beaches (`ShoreGrowth`, rarity 3, 7 tries). Not in the flower tags; burns/compost like dry grass.
- Birch forest trees 10→13 per chunk (noise count), flower forest 6→8. Dark forest: vanilla `dark_forest_vegetation` is REMOVED (GatedRemove, family dark_forest) and replaced by `dark_forest_woods` (same count 16 and odds, configured `dark_forest_vegetation`) whose dark oaks are 10-13 tall (vanilla 6-9) and birches are super birches; the extra tall oak is now 3 per chunk.
- Savanna, savanna plateau, windswept savanna: grass/foliage colour shifted slightly towards orange (0xB2AF56 / 0xA4A540); baobab 1/11→1/14, umbrella trees 2→1+50%, scrub 2-3→1-3.
- Faun: fuller rump and chest boxes, slimmer legs (x/z -0.3), spine stripe and lighter belly shading painted into every faun texture.
- Display names: Rootmire cave = "Root Hollows", Riverine Oasis = "Oasis Riverlands" (lang only; ids unchanged).

## Update 149
- `NTPlacementFilter.goodSite` uses `context.generator().getSeaLevel()` (LevelReader.getSeaLevel is deprecated).
- Dark Forest revamp: `dark_forest_woods` now uses noise-based count (20, 160, 0.6) so there are deep stands and glades; dark oaks drop an occasional hanging vine (`LeaveVineDecorator(0.04)`); new ground features `dark_podzol` (disk, radius 2-4, 1 in 2 chunks) and `dark_coarse_dirt` (radius 1-3, 1 in 4); `disk(...)` helper in GloomRevamp builds inline configured features.
- Dark Forest full overhaul (all in `GloomRevamp` + `NTConfiguredTrees`): elder dark oak (`elderDarkOak()`, 15-20 tall, 6% of the mix); every dark oak gets `AlterGroundDecorator` podzol roots and `LeaveVineDecorator(0.04)`; hanging Spanish moss (`dark_hanging_moss`, SpanishMossFeature Config(8,5,1,3,0.07), 2 per chunk); sweet berry thickets (1 in 6), taiga grass/fern (1 in 2), cobwebs near the ground (1 in 5), a toadstool ring (own placed key `dark_toadstool_ring`, 1 in 14; do not share `forest_ring_placed`, feature-order cycles); vanilla wolves (weight 5, 3-5) via `dark_forest_wolves`. `inline(...)` helper builds inline configured features.

## Update 150
- Meadow revamp (`worldgen/biome/features/MeadowRevamp.java`, hooked after ShoreGrowth in NTPlacedFeatures/NTBiomeModifiers): vanilla meadow features stay. Added, all with own `meadow_*` keys: five wildflower drifts (coneflower/clover/bluestem, lavender/allium, alpine gentian/thistle/columbine, daisy/cornflower/bluet, aster/dandelion; 1 in 3-4 chunks, 26-34 tries), bluestem stands (1 in 2), sweet berry thickets (1 in 9), mountain tarns (BLUEBELL_POND config, 1 in 16), mossy boulders (1 in 10), gravel scree discs (1 in 6), hollow fallen logs (1 in 14); vanilla horses (weight 4, 2-4) via `meadow_horses`. Inline configured features via `inline(...)`.

## Update 151
- Meadow pass 2 (`MeadowRevamp`, new `MeadowBuilds`): altitude zones via `zone(...)` using `NTPlacementFilter.below(96)` / `atOrAbove(112)` (lush: daisy, clover, bluestem, berries, hedgerows of rose/lilac/peony/berry, bee trees `beeTree` with `BeehiveDecorator(0.35)`, fallen logs; alpine: gentian/thistle/columbine drift 1 in 2, scree, high boulders, cairns 1 in 8). Hillside water springs (`Feature.SPRING`, count 14, y 80-150), tarn cattails (`SHORE_REEDS_KEY` + `ShoreGrowth.waterReedsKey()`). Code-built ruins: `Sheepfold` (ring of fieldstone wall r 5-7, ragged, gateway, hay; rarity 30 with `site()`) and `Cairn` (3-5 high; 1 in 22 anywhere, 1 in 8 alpine). `SwampLook` reused for meadow colours (water 0x2F8FE6, grass 0x7DC24D, foliage 0x6FB84A); vanilla foxes weight 3. Skipped: ambient sound additions (needs a new modifier type), terraces/ledges (surface-rule risk).

## Update 152
- **Sparse Jungle / Jungle trees:** `NTPlacedTrees.spacedTallDryGround(...)` (dry ground + spacing + clear of canopy) now used for sparse-jungle emergent/bent/teak/giant trees; counts lowered. Jacaranda: sparse jungle 1 in 5, jungle/bamboo rarity 10 -> 28.
- **Landmarks:** `NTPlacementFilter` grid cell 6 -> 10 chunks, usage threshold 150 -> 110, `goodSite` rewritten (dry, open, no water/leaves/logs on ring samples, level, same biome, uses `context.generator().getSeaLevel()`). `NTPlacedFeatures.register` makes every surface feature in group "landmarks" that is not already on the grid/site rarer (1 in 3) and adds `site()`. Cause of "sudden" frequency not proven: the old ~66 landmark-group features had no `site()`.
- **Meadow colours:** `SwampLook(meadow, ...)` now near-vanilla (foliage 0x66AC48, grass 0x88BF66).
- **Faun:** removed update-148 rump/chest boxes and restored leg deformation; no particles; sounds are random goat/sheep (ambient/hurt/death/alarm). Crown is now its own model `FaunCrownModel` (layer `FAUN_CROWN_LAYER`, 32x32 sheet) rendered by `FaunCrownLayer`: untinted `faun_crown_leaves.png` ring + tinted `faun_crown.png` blossoms; pose copied from `FaunModel.copyPoseTo`.
- **Songbirds:** new model (longer body, breast bulge, crest, longer tail, new 32x32 UV layout), all textures regenerated (script `songbirds.py` style: palette per species). 17 new species appended to `SongbirdColor` (order matters for saved indexes), strict per-biome flocks in `forBiome` (fallback by climate, never the full palette). Females: `DATA_FEMALE` synced, saved as `SongbirdFemale`; `hasFemaleTexture()` lists species with `songbird_<id>_female.png`.

## Update 153
- **Songbird sounds:** each species has a `Timbre` (vanilla note block instrument: flute, bit, chime, xylophone, bell, pling; green parakeet keeps the vanilla parrot call). Songs use it; a new short per-species call (`SongbirdColor.call()/callBeat()`, played by `callNextNote`) replaces the parrot ambient (`playAmbientSound` override, `getAmbientSound` null). Alarm = higher louder call (`alarmCall`). Per-bird pitch shift from UUID, chicks higher. Hurt/death parrot sounds, near-silent steps. No sound files needed.

## Update 154
- **Process fixes (user complaint: missing imports every update):** before every update, re-clone GitHub and copy any file the user changed back into the working copy (they had hand-added `BlockStateProvider` imports in GloomRevamp/MeadowRevamp, `NTRockSet` in MeadowBuilds and a sound fix in CaveBiomes, which my files kept overwriting). Then run `/home/claude/gen152/imports.py` (missing-import check built from every import in the repo, plus unused-import and balance check). Only `FollowOwnerGoal` is reported and is a false positive (vanilla `goal.*`).
- **Stone totems on the surface (screenshots):** `CaveBiomes` "general" cave formations (spires, hangers, pillars, hoodoos) are added to every overworld biome and their height range reached y=256, so they stood on desert and badlands surfaces. `underground(...)` adds a `SurfaceRelativeThresholdFilter(OCEAN_FLOOR_WG, MIN, -16)`.
- **Dark Forest:** woods noise count 20 -> 7 and placed with `spacedDryGround` (no tree over water: a tree on water got a dirt block and floated); tall oak 1 in 2 chunks; no podzol anywhere (disk, tree decorator, toadstool ring removed; `ForestDetails.podzolFor` gives coarse dirt in the Dark Forest; hollow logs/stumps there are dark oak). Own dead snags (`DARK_FOREST_SNAG_KEY`, dark oak) replace the borrowed spruce and red spruce snags. Mushrooms: wisp patches, wisp crooks/clusters, red and brown toadstool/leaner/bell giants (keys in `MushroomFieldsRevamp` made package-visible) and vanilla huge mushrooms.
- **Red spruce audit:** a script walked every biome modifier -> placed -> configured feature and listed log/leaf blocks per vanilla biome. The only leak was the Dark Forest red spruce snag (above); swamps, forests, plains, jungles, savannas were clean.
- **Monsoon Forest:** new `MonsoonRevamp` class (hooks in NTConfiguredFeatures, NTPlacedFeatures, NTBiomeModifiers). `RiparianTree` kinds ROSEWOOD_TALL / ROSEWOOD_LEANER / ROSEWOOD_YOUNG (features `rosewood_tall_tree` etc.); umbrella rosewood now 1 per chunk; teak, banana, vines, boulders, pandas.
- **Faun crown:** only a rare crown-bearer (1 in 12 fauns spawned in the Royal Forest, saved as `CrownBearer`) wears the crown and does the crowned blessing; other fauns just heal when they eat a flower.
- Stale generated files to delete: `gloom_revamp_dark_podzol.json`, `gloom_revamp_dark_toadstool_ring.json`, `gloom_revamp_dark_black_snag.json` (cleanup_update154.ps1).

## Update 155: the features package is reorganised (earlier entries use the OLD class names; map below)
- **Layout** of `worldgen/biome/features/`: one sub-package per biome (e.g. `darkforest`, `monsoon`, `sahel`, `miombo`, `prairie`, `moraine`, `piedmont`, `bottomland`, `carr`, `fjord`, `joshua`, `cranberrybog`, `karst`, `thawmeadows`, `silverbirch`, `larchmuskeg`, `jungle`, `rainforest`, `savanna`, `swamp`, `taiga`, `meadow`, `mushroomfields`, `ozark`, `bluebell`, `blackwood`, `autumnaltaiga`, `ambersands`, `saffrongrove`, `cypressfen`, `desert`, `coldcoast`, `highland`, `thawmeadows`); shared pieces: `shape` (spires, arches, pools, bones, vents...), `plant` (giant mushrooms, vines, moss, rings), `den` (bear/fox dens, burrows), `forest` (ForestDetails), `shore` (ShoreGrowth), `landmark` (Landmarks), `cave` (the cave biome engine `CaveBiomes`, `CaveFeatureKit`, `CaveFeatures`, chambers, formations, entrances, and `cave/biome/<Name>Features` = one class per cave biome), `util` (`FeatureUtil`, `BiomeFeatureKit`).
- **Rule:** every biome's features live in that biome's own class (`<Biome>Features`: keys + `configured` + `placed` + `modifiers`). Never put two biomes in one class and never share a placed-feature key. Shared builders (`mix`, `patch`, `shrub`, `spaced`, `gate`, `inline`, `ground`) are static imports from `util/BiomeFeatureKit`; do not copy them into a biome class.
- **Renames (old -> new):** AmberSands->ambersands.AmberSandsFeatures, AutumnalTaiga->AutumnalTaigaFeatures, BlackwoodForest->BlackwoodForestFeatures, BluebellWoods->BluebellWoodsFeatures, CypressFen->CypressFenFeatures, DesertRevamp->DesertFeatures, GloomRevamp->darkforest.DarkForestFeatures, JungleOverhaul->JungleFeatures, SparseJungleOverhaul->SparseJungleFeatures, SparseJungleJacaranda->SparseJungleJacarandaFeatures, RainforestOverhaul->RainforestFeatures, KarstOverhaul->KarstJungleFeatures, LarchMuskeg->LarchMuskegFeatures, MeadowRevamp->MeadowFeatures, MeadowBuilds->MeadowRuins, MonsoonRevamp->MonsoonCanopyFeatures, MushroomFieldsRevamp->MushroomFieldsFeatures, OzarkForest->OzarkForestFeatures, SaffronGrove->SaffronGroveFeatures, SavannaRevamp->SavannaFeatures, SilverbirchTaiga->SilverbirchTaigaFeatures, SwampOverhaul->SwampFeatures, TaigaRevamp->TaigaFeatures, MistyOverhaul->taiga.ConiferSaplingFeatures, ThawMeadows->ThawMeadowsFeatures, ColdCoastRevamp->ColdCoastFeatures. Unchanged names only moved: Spire, SpireConfiguration, NaturalArch, Cairn, GiantBones, IceCrevasse, GeothermalVent, ShoreBlowhole, PeridotSpring, SealedPool, SurfacePool, MireFrost, BuriedFind (shape); GiantMushroom(+Configuration), CanopyVines, SpanishMossFeature, NurseLog, GreatOakRing, FairyRing, MangroveShoal (plant); BearDen, SilverFoxDen, BurrowFeatures (den); CaveFeatures, CaveChamber, CaveFormation, CaveEntrance (cave); HighlandFeatures (highland); ForestDetails; ShoreGrowth; Landmarks; FeatureUtil (util). `GlowGardenDecorator` now sits in `worldgen/tree` (its declared package, it was in the wrong folder).
- **Split grab-bags:** `NTTransitional` -> SahelFeatures, MiomboFeatures, PrairieScrubFeatures, MonsoonForestFeatures, MoraineHillsFeatures, PiedmontFeatures, WillowBottomlandFeatures (also owns `FLATS_REEDS_KEY`), AlderCarrFeatures; its Silverbirch and Muskeg parts went into SilverbirchTaigaFeatures and LarchMuskegFeatures. `NewBiomeFeatures` -> KarstJungleFeatures (`placedScenery`), FjordCoastFeatures, ThawMeadowsFeatures, JoshuaTreeMesaFeatures, CranberryBogFeatures. `CaveBiomes` -> `cave/CaveBiomes` (registry, biome looks, climate points) + `cave/CaveFeatureKit` + ten `cave/biome/*Features`. Feature keys and registry names did not change, so generated data and old worlds are unaffected.
- **Dedupe:** 12 copies of private helpers removed (trees/spaced x4, patch x6, inline x2, ground x2, between x3) in favour of `BiomeFeatureKit` and `FeatureUtil.between`.
- **Checks now run on every update (all in /home/claude/gen152 and gen155; gen155/jc.sh and jc2.sh are the javac pass):** `imports.py` (missing/unused imports, balance), `access.py` (cross-package access of non-public members), `static_check.py` (static imports resolve and are used), and a `javac` run without the Minecraft jars compared against the previous tree: it cannot judge Minecraft types but it does catch every unresolved repo class, member or package (the only expected noise is `CaveFeatures` where the file imports the vanilla class of that name).
- Landmarks stays one class (the shared landform system, intentionally). ColdCoast, Swamp and Taiga were split in 157-158.

## Update 156
- `GlowGardenDecorator` renamed `GlowGardenTreeDecorator` (worldgen/tree) after the user build kept reporting the old class missing (stale file on their disk); cleanup deletes both old copies.

## Update 157: Ice Spikes split out, ForestDetails split, Landmarks overhaul (registry names changed: see below)
- **ColdCoastFeatures is gone.** `stonyshore/StonyShoreFeatures` (Stony Shore only, keys `stony_shore_*`, modifiers `stony_shore_rocks/water/plants`) and `icespikes/IceSpikesFeatures` (Ice Spikes only, keys `ice_spikes_*`, modifiers `ice_spikes_rocks/water/plants/hares`). The Ice Spikes moraine stones now have their own configured keys instead of borrowing Stony Shore's. Old generated `cold_coast_*` files (configured_feature, placed_feature, biome_modifier) are stale and deleted by the cleanup script.
- **ForestDetails is gone.** One class per feature in `forest/`: `HollowLog`, `Stump`, `Apiary`, `MushroomRing`, `ForestStream` (was `Stream`), `FlowerArch` (was `Arch`); shared helpers (`logFor`, `podzolFor`, `dryDirt`, `clearAndSet`, `within`, flower palettes) live in `forest/ForestGround`. Feature registry names (`forest_hollow_log` etc.) unchanged.
- **Landmarks overhaul** (`worldgen/biome/features/landmark/`): the seven features are top-level classes (`StandingStones`, `BalancedRock`, `Butte`, `RockFin`, `Crater`, `Cleft`, `Playa`); shared surface/rock/buried-find code is `LandmarkGround` (`buriedFind` moved there, NaturalArch updated). `Landmarks` is now ONE table of `Variant` rows (name, feature, rock config, biomes) that drives the configured feature, the placed feature and the biome modifier; add a variety by adding a row (row order = grid index). Names unchanged (`<name>`, `<name>_placed`, `zzz_landmark_<name>`).
- **Rarer:** landmark grid cell 10 -> 16 chunks and occupied cells 110/256 -> 70/256 (about 2.5x fewer landmarks per area on top of the wider spacing); the other surface landmarks (buttes, arches, spires, tors...) placed through `NTPlacedFeatures.register` are 5x rarer instead of 3x. Cave mouths keep their own 8-chunk grid.
- Checks run: imports.py, access.py, static_check.py, javac repo-symbol diff (only the known `CaveFeatures` noise).
- Still not split: `SwampFeatures` (Swamp + Mangrove Swamp + bayou), `TaigaFeatures` (four taigas).

## Update 158: Forest and Birch Forest classes, vanilla structures reskinned for our biomes, structure package reorganised
- **New feature classes (same shape as every other biome: keys + `placed` + `modifiers`):** `forest/ForestFeatures` (Forest + Flower Forest: trees, shrubs, clearings, ferns, berries, mushrooms, meadows, logs, boulders, ancient oaks, enchanted flora, magical geology), `forest/WoodlandFeatures` (the ground details shared by all four vanilla woodlands: hollow log, stump, pond, ring, stream, arch, apiary; arches/apiaries are common in Flower Forest and rare elsewhere), `birch/BirchForestFeatures` (Birch + Old Growth Birch: tall birches, shrubs, silver flowers/undergrowth, golden aspens, bamboo, mossy boulders). Their registrations were removed from `NTPlacedTrees/Plants/Terrain`, their keys from `NTPlacedFeatures`, their modifiers (and `registerForestRevampModifiers`/`registerBirchRevampModifiers`/`registerFlowerForestExclusives`) from `NTBiomeModifiers`. All registry names and modifier names are unchanged (modifiers run in name order). The configured selectors (`FOREST_TREE_SELECTOR`, `BIRCH_FOREST_SELECTOR`, `OLD_BIRCH_SELECTOR`...) still live in NTConfiguredFeatures/NTConfiguredTrees. `BiomeFeatureKit` gained `underCanopy`, `biomeSet`, `featureSet`, `addFeatures`; the shared forest tree rules are `ForestFeatures.trees(...)`.
- **Structure package layout** (`worldgen/structure/`): `NTStructureTypes` + `ConfigCondition` (root), `palette/StructurePalette` (the ONE description of vanilla -> our block swaps: woods `from/to/frame/trim`, `rock`, `sandstone`, `pots`, `weather` mixes), `village/` (`VillageWoodProcessor` now wraps a palette, `BlueSpruceVillageProcessor`, `VillageBanner`), `reskin/` (`ReskinStructure`, `ReskinBase`, `HangingMoss`; the old `ReskinPiece` wrapper was removed in update 159).
- **Reskin structures** (`type: novamterram:reskin`): the structure generates the real vanilla structure (`base`: desert_pyramid, jungle_temple, woodland_mansion, swamp_hut, igloo), then every block of every piece is passed through the palette as the piece is placed (weathering by position hash, gravity blocks never placed over air, natural stone never swapped). JSON: `structure/<name>.json` (`biomes` + `base` + `palette` + optional `decor`) and `structure_set/<name>.json` (random_spread + `novamterram:config` condition). New: mansions in Blue Grove (blue spruce/slate), Blackwood (red spruce/slate), Autumnal Taiga (maple, larch frame/slate), Ozark (hickory/limestone); desert temples in Amber Sands (amber sandstone), Joshua Tree Mesa (red sandstone), Sahel (sand/sandstone/dirt/grass mix); jungle temples in Monsoon Forest (shale), Rainforest (serpentinite, very mossy), Karst Jungle (limestone). The two witch huts are now reskins of the vanilla swamp hut (`WoodenWitchHut*` classes deleted; old-world witch huts will not load).
- **`StructureCatalog`** (`worldgen/structure/`, names only): the ONE list of every structure we add (14 villages, 4 mansions, 3 desert temples, 3 jungle temples, 2 witch huts): id, kind, config key, biome ids. Config switches, the biome tags and the lookups are all built from it. To add a structure: add a row, add its structure + structure_set JSON (set condition `novamterram:config` key = the row's `key`), run datagen.
- **Villages and the reskin system:** villages stay `minecraft:jigsaw` (wrapping jigsaw pieces would hide them from the vanilla Beardifier, so terrain adaptation and roads would break), but they share the reskin system's `StructurePalette` (via `VillageWoodProcessor`), the catalog, per-structure config and the generated biome tags.
- **Config:** master `structures.enable_structures`; groups `structures.enable_mansions/desert_temples/jungle_temples` and `villages.enable_swamp_witch_huts` (witch huts); one switch per structure: `villages.enable_<key>_village` (14) and `structures.enable_<key>` (`mansion_*`, `desert_temple_*`, `jungle_temple_*`, `swamp_witch_hut`, `bayou_witch_hut`). `Config.villageEnabled(key)` = own && group && master (villages: own && `villages.enable_villages`). The lang provider needs a `structures` section (added).
- **Biome tags:** every structure's `biomes` is `#novamterram:has_structure/<id>`, generated in `NTBiomeTagsProvider` from the catalog (the two hand-written `has_structure/*_witch_hut.json` were deleted). Vanilla `HAS_DESERT_PYRAMID` and `HAS_JUNGLE_TEMPLE` no longer list Amber Sands / Rainforest (our reskinned temples generate there). `HAS_SWAMP_HUT` is replaced (mangrove swamp, Mirror Mire, muskeg keep the vanilla hut). Structure tags in `minecraft/tags/worldgen/structure/`: `village`, `cats_spawn_in`, `cats_spawn_as_black`, `on_swamp_explorer_maps`, `on_woodland_explorer_maps`, `on_jungle_explorer_maps` (all with `required:false` entries); `novamterram/tags/worldgen/structure/on_village_maps`.
- **Swamp split (registry/modifier names unchanged):** `swamp/WetlandKit` (shared configured features: moss, inkcaps, deathcaps, nightshade, belladonna, glowcaps, pools, mud disk, owl nest), `swamp/SwampFeatures` (vanilla Swamp), `mangrove/MangroveSwampFeatures`, `bayou/CypressBayouFeatures`, `mire/MirrorMireFeatures`; the karst pool moved to `KarstJungleFeatures`, the fen pools/nests to `CypressFenFeatures`.
- **Taiga split:** `taiga/TaigaUnderstory` (shared builder `placed(context, prefix, mild)` / `modifiers(...)`), `taiga/TaigaFeatures` (plain Taiga, prefix `taiga_revamp_`, keeps every old key), `snowytaiga/SnowyTaigaFeatures`, `pinetaiga/OldGrowthPineTaigaFeatures`, `sprucetaiga/OldGrowthSpruceTaigaFeatures` (new prefixes `snowy_taiga_`, `old_growth_pine_taiga_`, `old_growth_spruce_taiga_` for their own understory; their tree/spire keys keep the old `taiga_revamp_*` names). Modifier names are unchanged for existing ones, so nothing stale is left over.
- **Update 158 was merged:** the first 158 package and the structure/swamp/taiga/config work were combined into one `novamterram_update158.zip` and one cleanup script (deletes the 5 old structure-root classes and the 2 hand-written tag files).
- **Unverified (can't compile here):** `Structure.generate(...)` signature, `StructurePieceType` as `(context, tag)`, `StructureStart.getPieces()`, the vanilla structure constructors, `MapCodec.xmap`. If a compile error appears, it will be in `reskin/` or `palette/`.
- Checks run: imports.py, access.py, static_check.py, javac repo-symbol diff (only the known `CaveFeatures` noise).

## Update 159: dark forest, mansions and temples reworked, Aegean Coast and Maquis overhauled, Honeycomb Hollow removed
- **Dark Forest:** `tallDarkOak()` = `darkOak(7, 4, 4)` (7-15 tall, so the old height is now the maximum), `elderDarkOak()` = `darkOak(12, 4, 4)`; `DARK_WOODS` count 7 -> 9, `DARK_TALL` rarity 2 -> 1. Cobwebs are no longer a placed feature (`DARK_WEBS` removed): the dark oak decorator list has `AttachedToLeavesDecorator(0.015, ... COBWEB, DOWN)`, so webs only hang under canopy leaves. Wisp caps: 60 / 90 / 90 (super rare).
- **Stony Shore** formation rarities about 1.7x rarer. **Myrtle Fields** grass `0x7CC464`, foliage `0x6CB85A` (less blue). **Golden aspen** leaf texture recoloured more golden. **Adirondack** under-floor is the same gneiss rule as the surface (no dirt under the gneiss part).
- **Plains:** hand-written `plains.json` / `sunflower_plains.json` lost `grass_color`/`foliage_color` (vanilla again) and `flower_plains`; `PLAINS_WILDFLOWERS_PLACED` is once every 3. Flatness: `density_function/plains_flat_mask.json` (temperature, vegetation, ridges and continents bands) blends `offset_unflattened` (the old `offset_raw`) towards -0.4575 (about y 69) by 0.92; the new `offset_raw` is the blend. Approximate and untested; it can flatten neighbouring terrain of the same climate cell slightly.
- **Honeycomb Hollow removed** (biome, features class, surface rule, tags, config text). `DUSTVAULT` humidity box widened to fill the gap. Stale generated files must be deleted by the cleanup script (datagen never deletes).
- **Structure rework:** `ReskinPiece` is gone. `ReskinStructure` adds the vanilla pieces directly and overrides `afterPlace`: (1) the mansion's cobblestone foundation (vanilla does this in `afterPlace`, which the wrapper skipped, so mansions floated) from `ReskinBase.foundation()`, (2) the palette swap over chunk box x whole structure box, from `floor - reachBelow` (32) because scatter pieces fill columns below their box, (3) hanging moss. New codec field `max_slope` (default -1 = off) rejects a start whose 3x3 footprint height difference is too big (mansions 12, temples 6). `StructurePalette` gained `other_from` / `other_to` (vanilla wood to vanilla wood, e.g. birch and oak -> spruce).
- **Mansions:** blue grove, blackwood and autumnal swap birch and oak to spruce; Ozark mansion removed (`mansion_ozark`, `mansions_ozark`) and `mansion_piedmont` added (poplar, hickory, gneiss; config `structures.enable_mansion_piedmont`; salt 71230104). Desert temples got terracotta mixes (Amber Sands yellow/brown, Joshua Tree red/brown, Sahel plain/green). Karst trees use teak, not mahogany.
- **Aegean Coast / Maquis:** new `aegean/AegeanFeatures`, `aegean/MediterraneanKit` (cypress, olive-leaf scrub, holm oak, wildflowers, ruin), `aegean/MarbleRuin` (code-only broken colonnade, `NTFeatures.MARBLE_RUIN`), `maquis/MaquisFeatures`. No sunflowers or sugar cane (`AEGEAN_SUGAR_CANE`, `MAQUIS_SUNFLOWER`, `MAQUIS_SUGAR_CANE`, `MAQUIS_SHRUB_*` removed; `AEGEAN_SUNFLOWER` stays for the Caldera Grotto). The scrub uses OLIVE leaves (never tinted oak). Biome foliage colour `0x7F9A6C` matches the olive leaf texture.
- **Unverified (can't compile here):** `Structure.afterPlace` override signature and visibility, `PiecesContainer.calculateBoundingBox()/pieces()`, `ChunkGenerator.getFirstOccupiedHeight`, `AttachedToLeavesDecorator` constructor, `NoiseBasedCountPlacement` use in the new classes.
- Checks run: imports.py, access.py, static_check.py, javac repo-symbol diff (only the 15 `CaveFeatures` noise entries), JSON validation, structure/structure_set cross-checks.

## Update 160: bigger islands, the volcanic island (White Sand Shore, Cloud Forest, Caldera), Aegean undersea features
- **Island noise** `novamterram:island` now `firstOctave -11`, amplitudes `[1,1,1,0.5,0.25]` (lobes about twice as wide). Island ground starts at island_noise about 0.04 (the undersea shelf) instead of 0.2.
- **Dry islands** (`offset_unflattened.json`): the old spline is now `island_mask * (1 - island_wet) * (dry profile + knolls)`; profile points (noise: lift) 0.04:0, 0.09:0.10, 0.14:0.17, 0.18:0.215 (sea level), 0.24:0.24, 0.34:0.285, 0.46:0.345, 0.60:0.405, 0.80:0.45. Knolls = erosion noise (xz_scale 4) * 0.07 * fade.
- **Wet islands are volcanoes** (`tropical_island_boost.json` is now the WHOLE wet-island profile, not a boost): 0.04:0, 0.08:0.10, 0.13:0.17, 0.17:0.215, 0.22:0.245 (beach), 0.28:0.31, 0.35:0.46, 0.41:0.60, 0.46:0.67 (rim crest, about y121), 0.52:0.50, 0.58:0.38, 0.64:0.335 (crater floor, about y78), flat after. Gully noise on the flanks. `jaggedness.json`'s island term now roughens only the rim (wet) and very slightly the dry hills. lift -> y: y = 35 + 128 * lift. Splines have Catmull-Rom derivatives (generated by script, not hand-tuned).
- **Biome order on a wet island** (`NTSpecialPlacement.pick`): lift < 0.265 -> `whitesand_shore` (new biome; falls back to Caldera Grotto if `biomes.enable_whitesand_shore` is off); else the crater (`inCrater`) -> `caldera_grotto`; else `cloud_forest`. `inCrater`: in all 8 directions, at 16, 40 or 72 blocks, ground at least 0.05 lift higher exists; cached per column and world; needs the `Climate.Sampler`, so `apply(...)` and the mixin now pass the sampler and the quart x/z. Only runs for wet-island columns above the beach and below lift 0.60. Islands with no crater (small peaks) are cloud-forest cones.
- **Dry biome thresholds:** shore lift 0.10 (the underwater shelf is Aegean now), Maquis from lift 0.31.
- **New biome** `whitesand_shore` (White Sand Shore): white sand over white sandstone, a few basalt stones, warm seagrass and sea pickles, turtles, tropical fish; tags: is_beach (vanilla and c:), hot, sandy, no mineshafts.
- **Volcanic features** (`features/volcanic/VolcanicIslandFeatures`, `ScoriaCone`): shore shingle, cloud-forest scoria cones / lava rock / fumaroles (a copy of the geothermal vent under its own placed key), crater lakes (`SEALED_POOL`, basalt rim), crater cones and lava rock. Cloud Forest surface is basalt and tuff on the cone, rim and cliffs (underground rock stays serpentinite so ores still replace it); the Caldera floor has basalt flows and tuff patches.
- **Aegean undersea:** `aegean/SunkenRuin` (broken marble columns on the sea floor), warm seagrass and sea pickles.
- **Unverified (can't compile here):** the density splines and noise numbers (island size, crater existence and its detection) are untested in game; `Climate.Sampler.sample` use for the crater test; `PlacementUtils.HEIGHTMAP_OCEAN_FLOOR`; `AquaticPlacements.SEAGRASS_WARM` / `SEA_PICKLE`.

## Update 161: landmark system removed, palm and sporewood, White Sand Shore and Mushroom Fields overhauled, mooshroom kinds, ocean climates, flatter plains
- **Landmarks removed entirely:** the `worldgen/biome/features/landmark/` package (9 classes), `Landmarks.modifiers/configured/placed`, the 22 `zzz_landmark_*` modifiers, `Config.ENABLE_LANDMARKS`, the `landmarks` group and `loot_table/chests/landmark_rock.json`. Kept: `archaeology/landmark_stones` (used by `BuriedFind`, which gained a static `buriedFind(level, random, pos)`; `NaturalArch` calls it). Biome-added surface formations (names matching `NTPlacedFeatures.FORMATION`: arch, hoodoo, spire, butte, tor, cairn...) still get the x5 rarity filter and `NTPlacementFilter.site()`; they now gate under `landforms`. `NTPlacedFeatures.formationSpot(...)` replaces `landmarkSpot`. `NTPlacementFilter`: `isSite()`, `entranceChunk()`, no LANDMARK mode. A biome that wants a landmark adds its own placed feature.
- **Volcanic:** `volcanic/LavaPool` (sealed lava pool: rim of basalt/blackstone/tuff/magma, bare-rock apron, clears flammables above, refuses near logs/leaves) and `volcanic/BasaltColumns`; keys `cloud_magma_well`, `cloud_basalt_pillars`, `crater_magma_well`, `crater_basalt_pillars` in `VolcanicIslandFeatures`, listed in `LOCAL_MODIFICATIONS` of Cloud Forest and Caldera Grotto.
- **Caldera Grotto / Maquis spawning:** the old neighbour-height crater test almost never matched. `NTSpecialPlacement` now reads the world's own `novamterram:island` noise (found once per sampler by walking `sampler.depth()` with a `DensityFunction.Visitor`, cached by identity hash) and picks the crater where island noise >= `CRATER_MIN_NOISE` (0.54). Maquis = dry island lift >= `ISLAND_CENTRE_LIFT` (0.285). `ISLAND_C_MIN` -0.88; `island_mask.json` continents -0.88..-0.48; `island_climate.json` ramps 0.17..0.27 / -0.25..-0.17; `island_wet.json` ramps 0.33..0.43 / 0.15..0.23 (the ramps now match the biome picker's thresholds so no raised ground is labelled ocean, and islands start away from the mushroom fields).
- **Ocean climates:** `Config.ENABLE_OCEAN_CLIMATES` (`vanilla_biomes.enable_ocean_climates`); `NTSpecialPlacement.warmerOcean` makes ocean -> lukewarm and lukewarm -> warm (deep too), cold/frozen unchanged.
- **New woods** `palm` (White Sand Shore) and `sporewood` (mushroom islands): full `NTWoodSet`s (`NTWoodTypes`, `NTTreeGrowers`, boats and chest boats in `NTBoatEntities`, keys `PALM_TREE_KEY`/`SPOREWOOD_TREE_KEY`, registrations in `NTConfiguredTrees`), features `worldgen/tree/PalmTree` (leaning curved trunk, drooping fronds) and `SporeTree` (toadstool-cap crown), `NTFeatures.PALM_TREE/SPORE_TREE`, village tree placed features `village_tree_palm/sporewood`. 42 textures were recoloured from balsa/teak (palm) and aspen (sporewood) with a luminance ramp.
- **White Sand Shore:** `whitesand/WhiteSandShoreFeatures` (palms, palm groves, shore flora, beach grass, a second reef pass of vanilla `WARM_OCEAN_VEGETATION`), vanilla warm ocean vegetation, seagrass and pickles; more fish (blue tang added in `NTFish`, pufferfish, squid); grassy dunes above y67 in the surface rule; village `village_whitesand` (savanna pieces, palm + balsa trim, limestone, white sandstone; config key `whitesand`; spacing 30/12).
- **Mushroom Fields:** surface = mycelium with moss block / coarse dirt noise only (`NTSurfaceRules.mushroomFields`); the grass disk and grass lawn are gone from the islands (the cave keeps its lawn); new plants `sporebell`, `pearl_clover`, `ghost_fern` (cross plants, root in mycelium because it is in `#dirt`), sporewood trees, soapstone boulders (`mushroom_soapstone_boulder`), village `village_sporewood` (sporewood + aspen trim, soapstone; key `sporewood`; spacing 22/8).
- **Mooshroom kinds:** the separate Dappled Mooshroom is gone (entity, renderer, egg, loot, config). The vanilla mooshroom now has `NTAttachments.MOOSHROOM_KIND` (-1 plain, 0 amber, 1 violet, 2 pearl, 3 wisp), set on spawn in the Mushroom Fields (`MooshroomEvents`, `MooshroomKinds`), inherited by calves, sheared into a cow with 5 mushrooms of its kind; `MooshroomRenderer` replaces the vanilla renderer (coat textures `textures/entity/dappled_mooshroom/*.png`, mushrooms on its back/head). Config `mob_improvements.enable_mooshroom_kinds`.
- **Plains:** `plains_flat_mask.json` rebuilt (cold + temperate plains climates, |ridges| 0.05..0.55, erosion ramp from -0.375, continents), `offset_raw` pulls 0.97 of the way to the flat height, and `minecraft/worldgen/density_function/overworld/base_3d_noise.json` overrides vanilla's `old_blended_noise` (smear 8, xz 80/0.25, y 160/0.125) times `1 - 0.9 * mask`.
- **Colours:** Aegean grass `0x99AC5C`, foliage `0x7E9C6B` (Maquis foliage the same); `olive_leaves.png` rescaled so its average equals that foliage colour; Cloud Forest sky `0x58B8F2`, fog `0xB8E6EC`, water `0x2FA8B5`; Cloud Forest trees/ferns/undergrowth about a quarter thinner.
- **Stale generated files** (cleanup script deletes): landmark configured/placed features and `zzz_landmark_*` modifiers, `mushroom_fields_mooshrooms.json`, `mushroom_grass_ground(_placed)`, `mushroom_lawn_placed`, dappled mooshroom assets.
- **Unverified (can't compile here):** the `DensityFunction.Visitor`/`NoiseHolder` use in `NTSpecialPlacement`, the attachment sync and `MushroomCowRenderer` subclass, the density override of `base_3d_noise`, the new tree features, every texture and village (vanilla savanna NBT reused with new processors).

## Update 163: island kinds and separate calderas, colours, mushroom fields, basalt, dark oak, plains, koi gone, Aegean temple and reef, mobs
- **Islands:** new noise `novamterram:island_kind` (`island_kind.json`, firstOctave -10). `island_wet.json` = kind > 0.14 (wet volcano), `island_climate.json` = temperature x |kind| ramp 0.14..0.22, so wet and dry islands are separate with open sea (|kind| < 0.14) between them; `island.json` firstOctave -12 (about twice as big again). `NTSpecialPlacement` (`IslandNoise(sampler, noise, kind)`, `islandKindAt`): wet = `t >= 0.28ish && kind >= 0.14`, dry = `kind <= -0.14`; the Caldera Grotto needs island noise >= 0.54 AND kind >= 0.24, temperature >= 0.28 and continentalness in [-0.78, -0.60] (the full-strength volcano), so it is only inside the Cloud Forest, which is only ringed by White Sand Shore.
- **Ember Caverns under every volcanic island:** `NTSpecialPlacement.emberUnderVolcano` (depth >= 0.25, wet island kind, island noise >= 0.12) forces `ember_caverns` underground. Needs `biomes.enable_ember_caverns`, `enable_cave_biomes`, `enable_caldera_grotto`. Lava pools: `LavaPool` no longer refuses near trees (they were burning); it clears 14 blocks above instead, and `CLOUD_LAVA_POOLS` is twice as common (1/7).
- **Config/tags for every biome:** new `biomes.enable_<cave biome>` switches (crystal_hollows, ember_caverns, dustvault, ossuary, flooded_grotto, glacial_cavern, slate_galleries, rootmire) used by `CaveBiomes.addPoints`; cave biomes (and the Fungal Reach) are also tagged `c:is_underground` and `c:is_cave`.
- **Colours:** palm leaves desaturated; Aegean grass `0xA0B258` / foliage `0x7E9C6B`; Maquis grass `0x7C9E50` / foliage `0x5E8A58` (darker, deeper); Cloud Forest grass `0x78C060` / foliage `0x5FAE50` (lighter).
- **Mushroom Fields:** surface rule is now ribbons: moss block (surface noise 0.42..1), podzol (0.08..0.2), rooted dirt (secondary noise 0.28..0.42), coarse dirt (patch noise -0.04..0.1), else mycelium. Disk ground features removed (`mushroom_{podzol_hollow,rooted,dirt,moss,coarse}_ground` + `_placed`, stale files in cleanup). New: soapstone spires, spore basins (water ponds with moss rims), fallen sporewood logs; giants and flora rarer (about 1.6x sparser).
- **Mooshroom:** spawn types SPAWN_EGG / SPAWNER / MOB_SUMMONED roll a kind anywhere (plain ones are brown one time in three, via NBT `Type`), NATURAL / CHUNK_GENERATION only in the Mushroom Fields; coat textures regenerated from the vanilla cow UV layout (face intact); mushrooms drawn smaller.
- **Floating basalt:** `BiomeFeatureKit.groundedPatch` (needs solid support below) for the volcanic shingle / lava rock.
- **Dark oak forest:** vanilla tree count (16), more short grass and small ferns. **Plains:** wildflower patches ~1/3 as common, sunflowers only in Sunflower Plains via their own modifier (`sunflower_plains_sunflowers`).
- **Koi removed** (NTFish entry and species models, 9 entity tags, loot, egg model, bucket and fish textures). **Pink river dolphin is now a variant of the vanilla dolphin:** attachment `NTAttachments.RIVER_DOLPHIN` (boolean, synced); `RiverDolphinEvents` sets it on natural spawns in river, jungles and mangrove swamps (spawn lists `river_dolphins` weight 3 in the river, `river_dolphins_jungle` weight 1); `DolphinCalfEntity` passes it on; `NTDolphinRenderer` shows the pink skin (regenerated from the vanilla dolphin). Entity, egg, loot and placement removed.
- **Aegean:** jungle-temple-style marble temple (`jungle_temple_aegean`, reskin of the jungle temple with `rock: marble`, structure set spacing 20/7, salt 71230141, `StructureCatalog` row, added to `on_jungle_explorer_maps`); aquatic overhaul (`WARM_OCEAN_VEGETATION`, own `aegean_reef` placement, more fish/squid spawns).
- **Mobs:** seal land speed is a separate attribute value (0.17, 1.0 in water) instead of clamping velocity; seal spotted coats redrawn (denoised, spaced spots); owl textures redrawn, owl nest is a 12x5 bowl (shape and model), roost no longer flickers (needs 20 ticks off the ground to wake); polar bear swim boost no longer compounds 1.18x every tick; polar bear and panda cubs sit on the back (`PolarBearMixin`, `PandaMixin` override `getVehicleAttachmentPoint`), cubs dismount in water; NT bears water drag 0.9; spectacled bear log scratching is rare (adults, 1 try in 10, one bear in three, 9600 tick wait); `NTBiomeModifiers.vanillaWildlife`: silver foxes, owls, spectacled bears, desert foxes, hyenas, seals in vanilla biomes.
- **Mega jungle canopies:** `TreeBuilder.bridge()` now drops clumps too far to join (were left floating, persistent) and is called in Rainforest, SparseJungle, Canopy, Dipterocarp, CalderaBanyan, Cloud, Mangrove and Jacaranda trees.
- **Unverified (can't compile here):** island kind noise numbers and the new caldera / ember conditions, the two mixins (added overrides of `getVehicleAttachmentPoint`), mooshroom NBT brown trick, surface-rule bands, marble temple, spawn placements of dolphins in rivers.
- Note: `prune.py` replaces `import net.minecraft.world.level.block.*;` with a fixed list; run `imports.py` afterwards and restore missing imports.

## Update 164: seal eyes, owl flicker, camel coats removed, smaller goat bell, bear audit
- Seal spotted coats: the median filter in update 163 had wiped the faces; the original head-front (eyes, nose) is restored on harbor/grey/ringed/leopard, so all eight coats share the same eyes.
- Owl: `OwlEntity.isAsleepForRender()` (roosting for 10 ticks in a row) drives the sleeping skin in `OwlRenderer`, so a roost state that flips never flashes the other texture.
- Camel coats removed (`MobCoats.CAMEL*`, the layer in `NovamTerramClient`, the four `camel_*.png` coats); camels are vanilla again (armor and herd markings stay).
- `GoatBellLayer`: collar 4x1x3, bell 2x2x2 pixels.
- Bears: Sun bear gained follow-the-mother and cubs riding on the back (same rules as brown); spectacled gained follow-the-mother; cubs never mount a mother in the water and dismount when she swims (all four bears plus panda).

## Update 165: teak, balsa and mahogany back to the rainforest
- Non-rainforest biomes no longer use them: Sparse Jungle, Karst Jungle (vanilla jungle wood; new configured `karst canopy`), Cloud Forest (`CLOUD_SLIM_KEY`, jungle-wood giants and elfin trees), Monsoon Forest (rosewood instead of teak), jungle and sparse jungle villages (vanilla jungle wood via `other_from/other_to`, `village_tree_jungle` from `VILLAGE_JUNGLE_KEY`), monsoon village (rosewood only), White Sand village (no balsa trim), village banner posts. Rainforest keeps teak/balsa/mahogany; their saplings, growers and the rainforest village are unchanged.

## Update 166: Volcanic Jungle, rare Cloud Forest, caldera overhaul, taller volcano
- New biome `volcanic_jungle` (`NTBiomes.VOLCANIC_JUNGLE`, `createVolcanicJungle`, config `biomes.enable_volcanic_jungle`, surface rule `volcanicJungle()` = the old Cloud Forest rule with bands at y 96/104, rhyolite under it, serpentinite no longer). It is the green flank of the wet volcanic island (what Cloud Forest was): shore, then Volcanic Jungle, then the Caldera Grotto in the middle (`NTSpecialPlacement.pick`, needs the volcanic jungle switch). It keeps the scoria cones, magma wells, basalt pillars, lava rock and fumaroles. All biome tags/modifiers that listed Cloud Forest also list it.
- Cloud Forest is now a very rare variant of the vanilla JUNGLE, like windswept savanna: `NTSpecialPlacement.cloudOverJungle` turns jungle into Cloud Forest where `island_kind` >= `CLOUD_MIN_KIND` (0.38, about 8% of the land; tune it if too common or missing). It lost the volcanic features, its surface rule is wet mud/moss/podzol, and it is tagged `is_rare`.
- Caldera Grotto overhauled: bare volcanic ground (magma, moss and grass only as oases round the pools, white sand, tuff, blackstone, basalt), lava lakes (`CRATER_LAVA_LAKES`, a sealed pool of lava in a basalt rim) next to the water lakes, more fumaroles (`CRATER_FUMAROLES`), no ambient ash particles, climate 1.1/0.6, redder sky and fog. It is no longer tagged lush, dense vegetation or jungle tree.
- Terrain (`tropical_island_boost.json`): rim crest 0.67 -> 0.80, steeper flanks, deeper crater (floor 0.33 -> 0.26), erosion gullies on the flanks 0.09 -> 0.14.
- Unverified (can't compile here): the spline numbers (cone height, whether the crater reaches below the caldera biome threshold 0.54), `CLOUD_MIN_KIND`, the surface-rule bands for the taller cone.

## Update 167: real volcanoes, volcanic jungle ground, fewer palms, palm log retexture
- Why no volcano appeared: the crater needed island noise >= 0.54 on top of other gates, which almost never coincides with an island. Now the cone is shaped by `volcano_coord.json` = 0.7 x island noise + 1.6 x (continentalness + 0.78); `tropical_island_boost.json` splines (profile and gully window) use it: rim crest 0.96 at coord 0.33, inner wall to 0.50, crater floor 0.40. `NTSpecialPlacement` puts the Caldera Grotto where coord >= `CRATER_MIN_COORD` (0.44) on a wet island (kind >= 0.24, temp >= 0.28); the c-band condition is gone; Ember Caverns need coord >= 0. Tune the 0.7 / 1.6 weights and 0.44 if volcanoes are too rare/common/small.
- Volcanic Jungle: surface is mostly basalt, tuff, blackstone, magma (high), coarse dirt/rooted dirt (flanks), mud/moss at the foot (bands 88 / 100); cones 1/12, magma wells 1/5, basalt pillars 1/8, lava rock 1/1, fumaroles 1/14.
- White Sand Shore palms: `PALMS` countExtra(0, 0.5), `PALM_GROVES` count 2 (was 2+0.25 and 5). Palm log textures redrawn: dark, calm, with ring scars; stripped and top versions to match.
- Unverified (can't compile here): all the numbers above.

## Update 168: brown bear has two coats (brown, black)
- `BrownBearEntity` coats are 0 brown, 1 black (NBT key `BearCoat`; old `Coat` ignored). `coatForBiome`: black 85% in dark/southern woods, bog, royal, ozark, blackwood; 60% in forest/birch; 25-35% in taiga/myrtle; 10-15% in snowy/highland/meadow. Textures `brown_bear.png` (the former cinnamon coat) and new `black_bear.png`; `brown_bear_1/2/3.png` deleted (cleanup script).

## Update 169: Ember Caverns overhaul, coconuts and coconut milk
- Ember Caverns (`EmberCavernsFeatures`): four chambers (furnace, chasm, dome, new caldera) more often with deeper lava (depth 4-5), obsidian in the floor mix; bigger lava pools and rare lava lakes; basalt and blackstone veins; floor/roof basalt patches; ash patches with cave mushrooms; more spires, pillars and hangers; shroomlight and glowstone in the roof; glow-berry vines (`CaveFeatureKit.glowVines()`, vanilla lush-cave shape); more lavafalls; copper. Surface rule floor has obsidian and more blackstone.
- Coconuts (sneak + use throws one: `CoconutItem`, `ThrownCoconut`, entity `thrown_coconut`, 3 damage, drops 1-2 `coconut_flesh` on impact): block `coconut_hanging` (`CoconutHangingBlock`, age 0-2, hangs under palm leaves or palm logs, right-click ripe to pick 1-3 coconuts, resets), items `coconut` (food) and `coconut_milk` (`ContainerFoodItem.milk`, clears all effects, returns the glass bottle; only recipe: coconut flesh + glass bottle, `coconut_milk_from_flesh`). `PalmTree` hangs up to four clusters under the crown fronds (70% ripe). Textures `coconut_stage0-2`, `coconut`, `coconut_milk`. Palms do not grow new coconuts on their own (leaf block is the shared `NTParticleLeavesBlock`), only the picked ones regrow.
