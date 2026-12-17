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

## Update 45: landmarks and animal routines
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
