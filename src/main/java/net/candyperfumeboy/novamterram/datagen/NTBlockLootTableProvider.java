package net.candyperfumeboy.novamterram.datagen;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTRockSet;
import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.block.custom.OliveHangingBlock;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.List;
import java.util.Set;

public class NTBlockLootTableProvider extends BlockLootSubProvider {
    protected NTBlockLootTableProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        // ==========================================
        // MINERALS & SANDSTONE
        // ==========================================
        dropSelf(NTBlocks.LIGNITE_BLOCK.get());

        // Olivine Set
        dropSelf(NTBlocks.OLIVINE_SAND.get());
        dropSelf(NTBlocks.OLIVINE_SANDSTONE.get());
        dropSelf(NTBlocks.CHISELED_OLIVINE_SANDSTONE.get());
        dropSelf(NTBlocks.CUT_OLIVINE_SANDSTONE.get());
        dropSelf(NTBlocks.OLIVINE_SANDSTONE_STAIRS.get());
        add(NTBlocks.OLIVINE_SANDSTONE_SLAB.get(), block -> createSlabItemTable(NTBlocks.OLIVINE_SANDSTONE_SLAB.get()));
        dropSelf(NTBlocks.OLIVINE_SANDSTONE_WALL.get());
        dropSelf(NTBlocks.SMOOTH_OLIVINE_SANDSTONE.get());
        dropSelf(NTBlocks.SMOOTH_OLIVINE_SANDSTONE_STAIRS.get());
        add(NTBlocks.SMOOTH_OLIVINE_SANDSTONE_SLAB.get(), block -> createSlabItemTable(NTBlocks.SMOOTH_OLIVINE_SANDSTONE_SLAB.get()));
        add(NTBlocks.CUT_OLIVINE_SANDSTONE_SLAB.get(), block -> createSlabItemTable(NTBlocks.CUT_OLIVINE_SANDSTONE_SLAB.get()));

        // Amber Set
        dropSelf(NTBlocks.AMBER_SAND.get());
        dropSelf(NTBlocks.AMBER_SANDSTONE.get());
        dropSelf(NTBlocks.CHISELED_AMBER_SANDSTONE.get());
        dropSelf(NTBlocks.CUT_AMBER_SANDSTONE.get());
        dropSelf(NTBlocks.AMBER_SANDSTONE_STAIRS.get());
        add(NTBlocks.AMBER_SANDSTONE_SLAB.get(), block -> createSlabItemTable(NTBlocks.AMBER_SANDSTONE_SLAB.get()));
        dropSelf(NTBlocks.AMBER_SANDSTONE_WALL.get());
        dropSelf(NTBlocks.SMOOTH_AMBER_SANDSTONE.get());
        dropSelf(NTBlocks.SMOOTH_AMBER_SANDSTONE_STAIRS.get());
        add(NTBlocks.SMOOTH_AMBER_SANDSTONE_SLAB.get(), block -> createSlabItemTable(NTBlocks.SMOOTH_AMBER_SANDSTONE_SLAB.get()));
        add(NTBlocks.CUT_AMBER_SANDSTONE_SLAB.get(), block -> createSlabItemTable(NTBlocks.CUT_AMBER_SANDSTONE_SLAB.get()));

        // White Sandstone Set
        dropSelf(NTBlocks.WHITE_SAND.get());
        dropSelf(NTBlocks.WHITE_SANDSTONE.get());
        dropSelf(NTBlocks.CHISELED_WHITE_SANDSTONE.get());
        dropSelf(NTBlocks.CUT_WHITE_SANDSTONE.get());
        dropSelf(NTBlocks.WHITE_SANDSTONE_STAIRS.get());
        add(NTBlocks.WHITE_SANDSTONE_SLAB.get(), block -> createSlabItemTable(NTBlocks.WHITE_SANDSTONE_SLAB.get()));
        dropSelf(NTBlocks.WHITE_SANDSTONE_WALL.get());
        dropSelf(NTBlocks.SMOOTH_WHITE_SANDSTONE.get());
        dropSelf(NTBlocks.SMOOTH_WHITE_SANDSTONE_STAIRS.get());
        add(NTBlocks.SMOOTH_WHITE_SANDSTONE_SLAB.get(), block -> createSlabItemTable(NTBlocks.SMOOTH_WHITE_SANDSTONE_SLAB.get()));
        add(NTBlocks.CUT_WHITE_SANDSTONE_SLAB.get(), block -> createSlabItemTable(NTBlocks.CUT_WHITE_SANDSTONE_SLAB.get()));

        // New Blocks
        dropSelf(NTBlocks.SAFFRON_MOSS.get());
        dropSelf(NTBlocks.PETRIFIED_CACTUS.get());

        // ==========================================
        // ORES
        // ==========================================
        add(NTBlocks.LIGNITE_ORE.get(), block -> createOreDrop(block, NTItems.LIGNITE_COAL.get()));
        add(NTBlocks.DEEPSLATE_LIGNITE_ORE.get(), block -> createOreDrop(block, NTItems.LIGNITE_COAL.get()));
        add(NTBlocks.LIGNITE_NETHER_ORE.get(), block -> createOreDrop(block, NTItems.LIGNITE_COAL.get()));
        add(NTBlocks.LIGNITE_END_ORE.get(), block -> createOreDrop(block, NTItems.LIGNITE_COAL.get()));

        // Every ore that holds a gem drops that gem's raw form (stone, deepslate and rock hosts alike)
        for (net.candyperfumeboy.novamterram.block.NTGem gem : NTBlocks.GEMS) {
            gem.ores.values().forEach(ore -> add(ore.get(), block -> createMultipleOreDrops(block, gem.raw.get(), 1, 3)));
        }

        // Rocks: mining the rock gives cobbled rock (silk touch gives the rock itself), like stone
        for (NTRockSet rock : NTBlocks.ROCK_SETS) {
            add(rock.rock.get(), block -> createSingleItemTableWithSilkTouch(block, rock.cobble.get()));
            for (DeferredBlock<? extends Block> block : List.<DeferredBlock<? extends Block>>of(
                    rock.cobble, rock.cobbleStairs, rock.cobbleWall,
                    rock.mossyCobble, rock.mossyStairs, rock.mossyWall,
                    rock.polished, rock.polishedStairs,
                    rock.bricks, rock.brickStairs, rock.brickWall,
                    rock.stairs, rock.wall, rock.chiseled, rock.pillar,
                    rock.tiles, rock.tileStairs, rock.tileWall, rock.polishedWall,
                    rock.crackedBricks, rock.crackedTiles,
                    rock.mossyBricks, rock.mossyBrickStairs, rock.mossyBrickWall,
                    rock.button, rock.pressurePlate, rock.polishedButton, rock.polishedPressurePlate)) {
                dropSelf(block.get());
            }
            for (DeferredBlock<SlabBlock> slab : List.of(rock.slab, rock.cobbleSlab, rock.mossySlab,
                    rock.polishedSlab, rock.brickSlab, rock.tileSlab, rock.mossyBrickSlab)) {
                add(slab.get(), this::createSlabItemTable);
            }
        }

        // ==========================================
        // WOODS & FLORA
        // ==========================================
        for (NTWoodSet set : NTBlocks.WOOD_SETS) {
            dropSelf(set.log.get());
            dropSelf(set.wood.get());
            dropSelf(set.strippedLog.get());
            dropSelf(set.strippedWood.get());
            dropSelf(set.planks.get());
            dropSelf(set.sapling.get());
            dropSelf(set.stairs.get());
            dropSelf(set.button.get());
            dropSelf(set.trapdoor.get());
            dropSelf(set.fence.get());
            dropSelf(set.fenceGate.get());
            dropSelf(set.pressurePlate.get());
            add(set.slab.get(), this::createSlabItemTable);
            add(set.door.get(), this::createDoorTable);
            add(set.leaves.get(), block -> createLeavesDrops(block, set.sapling.get(), NORMAL_LEAVES_SAPLING_CHANCES));
            add(set.sign.get(), block -> createSingleItemTable(set.signItem.get()));
            add(set.wallSign.get(), block -> createSingleItemTable(set.signItem.get()));
            add(set.hangingSign.get(), block -> createSingleItemTable(set.hangingSignItem.get()));
            add(set.wallHangingSign.get(), block -> createSingleItemTable(set.hangingSignItem.get()));
        }

        add(NTBlocks.OLIVE_LEAVES.get(), block -> createLeavesDrops(block, Blocks.OAK_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.OLIVE_HANGING.get(), block -> LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(LootItem.lootTableItem(NTItems.OLIVE.get()).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(OliveHangingBlock.AGE, 2)))).apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(OliveHangingBlock.AGE, 0)))).apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(OliveHangingBlock.AGE, 1)))))));

        add(NTBlocks.ORANGE_AUTUMNAL_LEAVES.get(), block -> createLeavesDrops(block, NTBlocks.ORANGE_AUTUMNAL_PINE_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.YELLOW_AUTUMNAL_LEAVES.get(), block -> createLeavesDrops(block, NTBlocks.YELLOW_AUTUMNAL_PINE_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.GOLDEN_ASPEN_LEAVES.get(), block -> createLeavesDrops(block, NTBlocks.ASPEN.sapling.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.FROSTED_SPRUCE_LEAVES.get(), block -> createLeavesDrops(block, net.minecraft.world.level.block.Blocks.SPRUCE_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.FRASER_FIR_LEAVES.get(), block -> createLeavesDrops(block, net.minecraft.world.level.block.Blocks.SPRUCE_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.RHODODENDRON_LEAVES.get(), block -> createLeavesDrops(block, net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA, NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.WILLOW_LEAVES.get(), block -> createLeavesDrops(block, net.minecraft.world.level.block.Blocks.OAK_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
        dropSelf(NTBlocks.SILVERBIRCH_SAPLING.get());
        // Peat gives four peat items; only a silk touch tool gets the block itself
        add(NTBlocks.PEAT.get(), block -> createSingleItemTableWithSilkTouch(block, NTItems.PEAT.get(), net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly(4.0F)));
        dropSelf(NTBlocks.COTTON_GRASS.get());
        dropSelf(NTBlocks.SUNDEW.get());
        dropSelf(NTBlocks.SNOWDROP.get());
        dropSelf(NTBlocks.VIOLET_CROCUS.get());
        dropSelf(NTBlocks.GOLDEN_CROCUS.get());
        dropSelf(NTBlocks.PASQUEFLOWER.get());
        dropSelf(NTBlocks.SIBERIAN_SQUILL.get());
        dropSelf(NTBlocks.COLTSFOOT.get());
        dropSelf(NTBlocks.RED_BANEBERRY.get());
        dropSelf(NTBlocks.LABRADOR_TEA.get());
        dropSelf(NTBlocks.BUNCHBERRY.get());
        dropSelf(NTBlocks.LINGONBERRY.get());
        dropSelf(NTBlocks.FLAME_AZALEA.get());
        dropSelf(NTBlocks.ORANGE_AUTUMNAL_PINE_SAPLING.get());
        dropSelf(NTBlocks.YELLOW_AUTUMNAL_PINE_SAPLING.get());
        dropSelf(NTBlocks.ORANGE_AUTUMNAL_LEAF_CARPET.get());
        dropSelf(NTBlocks.MAPLE_LEAF_CARPET.get());
        dropSelf(NTBlocks.YELLOW_AUTUMNAL_LEAF_CARPET.get());
        add(NTBlocks.PAULOWNIA_LEAVES.get(), block -> createLeavesDrops(block, NTBlocks.PAULOWNIA_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        dropSelf(NTBlocks.PAULOWNIA_SAPLING.get());
        add(NTBlocks.WHITE_PAULOWNIA_LEAVES.get(), block -> createLeavesDrops(block, NTBlocks.WHITE_PAULOWNIA_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        dropSelf(NTBlocks.WHITE_PAULOWNIA_SAPLING.get());
        add(NTBlocks.VIOLET_PAULOWNIA_LEAVES.get(), block -> createLeavesDrops(block, NTBlocks.VIOLET_PAULOWNIA_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        dropSelf(NTBlocks.VIOLET_PAULOWNIA_SAPLING.get());
        add(NTBlocks.WISTERIA_LEAVES.get(), block -> createLeavesDrops(block, NTBlocks.WISTERIA_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        dropSelf(NTBlocks.WISTERIA_SAPLING.get());
        dropSelf(NTBlocks.PAULOWNIA_LEAF_CARPET.get());
        add(NTBlocks.WHITE_MYRTLE_LEAVES.get(), block ->
                withBerries(block, createLeavesDrops(block, NTBlocks.WHITE_MYRTLE_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES)));
        dropSelf(NTBlocks.WHITE_MYRTLE_SAPLING.get());

// --- RED MYRTLE ---
        add(NTBlocks.RED_MYRTLE_LEAVES.get(), block ->
                withBerries(block, createLeavesDrops(block, NTBlocks.RED_MYRTLE_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES)));
        dropSelf(NTBlocks.RED_MYRTLE_SAPLING.get());

// --- PURPLE MYRTLE ---
        add(NTBlocks.PURPLE_MYRTLE_LEAVES.get(), block ->
                withBerries(block, createLeavesDrops(block, NTBlocks.PURPLE_MYRTLE_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES)));
        dropSelf(NTBlocks.PURPLE_MYRTLE_SAPLING.get());
        // potted saplings drop an empty pot and the sapling
        for (DeferredBlock<net.minecraft.world.level.block.FlowerPotBlock> pot : NTBlocks.POTTED_SAPLINGS) {
            add(pot.get(), block -> createPotFlowerItemTable(((net.minecraft.world.level.block.FlowerPotBlock) block).getPotted()));
        }
        dropSelf(NTBlocks.MYRTLE_LEAF_CARPET.get());
        dropSelf(NTBlocks.RED_MYRTLE_LEAF_CARPET.get());
        dropSelf(NTBlocks.PURPLE_MYRTLE_LEAF_CARPET.get());

        dropSelf(NTBlocks.HEATHER.get());
        dropSelf(NTBlocks.LAVENDER.get());
        dropSelf(NTBlocks.ASTER.get());
        dropSelf(NTBlocks.THISTLE.get());
        dropSelf(NTBlocks.GOLDENROD.get());
        dropSelf(NTBlocks.SAFFRON_CROCUS.get());
        dropSelf(NTBlocks.POMEGRANATE_SHRUB.get());
        dropSelf(NTBlocks.BLUE_MOSS_BLOCK.get());
        dropSelf(NTBlocks.BLUE_LICHEN.get());
        dropSelf(NTBlocks.HANGING_BLUE_LICHEN.get());
        dropSelf(NTBlocks.GLACIER_LILY.get());
        dropSelf(NTBlocks.FROSTBELL.get());
        dropSelf(NTBlocks.FROST_FERN.get());
        dropSelf(NTBlocks.GLOWCAP.get());
        dropSelf(NTBlocks.BLUEBERRY_BUSH.get());
        add(NTBlocks.FROST_LUPINE.get(), block -> createDoublePlantWithSeedDrops(block, block));
        dropSelf(NTBlocks.CHANTERELLE.get());
        dropSelf(NTBlocks.MAPLE_SPOUT.get());
        NTBlocks.BIRD_FEEDERS.values().forEach(feeder -> dropSelf(feeder.get()));
        dropSelf(NTBlocks.MAPLE_SYRUP_BLOCK.get());
        dropSelf(NTBlocks.WHITE_PUMPKIN.get());
        dropSelf(NTBlocks.STRIPED_SQUASH.get());
        dropSelf(NTBlocks.AUTUMN_CROCUS.get());
        dropSelf(NTBlocks.BRACKEN.get());
        dropSelf(NTBlocks.GORSE.get());
        dropSelf(NTBlocks.CALIFORNIA_POPPY.get());
        dropSelf(NTBlocks.SAGEBRUSH.get());
        dropSelf(NTBlocks.AGAVE.get());
        dropSelf(NTBlocks.DRY_GRASS.get());
        dropSelf(NTBlocks.TRILLIUM.get());
        dropSelf(NTBlocks.BROMELIAD.get());
        dropSelf(NTBlocks.BLUEBELL.get());
        dropSelf(NTBlocks.PURPLE_BLUEBELL.get());

        add(NTBlocks.HEATHER_PETALS.get(), this::createPetalsDrops);
        add(NTBlocks.LAVENDER_PETALS.get(), this::createPetalsDrops);
        add(NTBlocks.ASTER_PETALS.get(), this::createPetalsDrops);

        dropOther(NTBlocks.BLUE_PODZOL.get(), Blocks.DIRT);
        dropSelf(NTBlocks.SILVER_SAGE.get());
        dropSelf(NTBlocks.BLEEDING_HEART.get());
        dropSelf(NTBlocks.PURPLE_CONEFLOWER.get());
        dropSelf(NTBlocks.WILD_COLUMBINE.get());
        dropSelf(NTBlocks.CARDINAL_FLOWER.get());

        add(NTBlocks.IRIS.get(), block -> createDoublePlantWithSeedDrops(block, block));
    }

    protected LootTable.Builder createPetalsDrops(Block block) {
        LootTable.Builder builder = LootTable.lootTable();
        for (int i = 1; i <= 4; i++) {
            builder.withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(PinkPetalsBlock.AMOUNT, i))).add(LootItem.lootTableItem(block).apply(SetItemCountFunction.setCount(ConstantValue.exactly(i)))));
        }
        return builder;
    }

    protected LootTable.Builder createMultipleOreDrops(Block pBlock, Item item, float minDrops, float maxDrops) {
        HolderLookup.RegistryLookup<Enchantment> registrylookup = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
        return this.createSilkTouchDispatchTable(pBlock, this.applyExplosionDecay(pBlock, LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(UniformGenerator.between(minDrops, maxDrops))).apply(ApplyBonusCount.addOreBonusCount(registrylookup.getOrThrow(Enchantments.FORTUNE)))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return NTBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }

    /** Myrtle leaves sometimes drop myrtle berries (not when sheared or silk-touched). */
    private LootTable.Builder withBerries(Block leaves, LootTable.Builder drops) {
        return drops.withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F))
                .when(net.minecraft.world.level.storage.loot.predicates.MatchTool.toolMatches(
                        net.minecraft.advancements.critereon.ItemPredicate.Builder.item().of(net.minecraft.world.item.Items.SHEARS)).invert())
                .when(this.hasSilkTouch().invert())
                .add(this.applyExplosionCondition(leaves, LootItem.lootTableItem(NTItems.MYRTLE_BERRY.get()))
                        .when(net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition.randomChance(0.04F))));
    }
}
