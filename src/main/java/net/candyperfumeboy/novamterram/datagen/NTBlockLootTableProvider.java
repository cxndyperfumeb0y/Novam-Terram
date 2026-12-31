package net.candyperfumeboy.novamterram.datagen;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTFlora;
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
        // Olivine Set
        dropSelf(NTBlocks.OLIVINE_SAND.get());
        dropSelf(NTBlocks.EMBERSTONE.get());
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

        add(NTBlocks.BANANA_LEAVES.get(), block -> createShearsOnlyDrop(block));
        dropSelf(NTBlocks.BANANA_STEM.get());
        add(NTBlocks.BANANA_HANGING.get(), block -> LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(NTItems.BANANA.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 4.0F)))
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(
                                StatePropertiesPredicate.Builder.properties().hasProperty(net.candyperfumeboy.novamterram.block.custom.BananaHangingBlock.AGE, 2))))));
        add(NTBlocks.COCONUT_HANGING.get(), block -> LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(NTItems.COCONUT.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(
                                StatePropertiesPredicate.Builder.properties().hasProperty(net.candyperfumeboy.novamterram.block.custom.CoconutHangingBlock.AGE, 2))))));
        add(NTBlocks.OLIVE_LEAVES.get(), block -> createLeavesDrops(block, Blocks.OAK_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.OLIVE_HANGING.get(), block -> LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(LootItem.lootTableItem(NTItems.OLIVE.get()).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(OliveHangingBlock.AGE, 2)))).apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(OliveHangingBlock.AGE, 0)))).apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(OliveHangingBlock.AGE, 1)))))));

        add(NTBlocks.ORANGE_AUTUMNAL_LEAVES.get(), block -> createLeavesDrops(block, NTBlocks.ORANGE_AUTUMNAL_PINE_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.YELLOW_AUTUMNAL_LEAVES.get(), block -> createLeavesDrops(block, NTBlocks.YELLOW_AUTUMNAL_PINE_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.GOLDEN_ASPEN_LEAVES.get(), block -> createLeavesDrops(block, NTBlocks.ASPEN.sapling.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.FROSTED_SPRUCE_LEAVES.get(), block -> createLeavesDrops(block, net.minecraft.world.level.block.Blocks.SPRUCE_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.FRASER_FIR_LEAVES.get(), block -> createLeavesDrops(block, net.minecraft.world.level.block.Blocks.SPRUCE_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.RHODODENDRON_LEAVES.get(), block -> createLeavesDrops(block, net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA, NORMAL_LEAVES_SAPLING_CHANCES));
        // Peat gives four peat items; only a silk touch tool gets the block itself
        add(NTBlocks.PEAT.get(), block -> createSingleItemTableWithSilkTouch(block, NTItems.PEAT_TURF.get(), net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly(4.0F)));
        add(NTBlocks.PAULOWNIA_LEAVES.get(), block -> createLeavesDrops(block, NTBlocks.PAULOWNIA_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.WHITE_PAULOWNIA_LEAVES.get(), block -> createLeavesDrops(block, NTBlocks.WHITE_PAULOWNIA_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.VIOLET_PAULOWNIA_LEAVES.get(), block -> createLeavesDrops(block, NTBlocks.VIOLET_PAULOWNIA_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.JACARANDA_LEAVES.get(), block -> createLeavesDrops(block, NTBlocks.JACARANDA_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.WISTERIA_LEAVES.get(), block -> createLeavesDrops(block, NTBlocks.WISTERIA_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        add(NTBlocks.WHITE_MYRTLE_LEAVES.get(), block ->
                withBerries(block, createLeavesDrops(block, NTBlocks.WHITE_MYRTLE_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES)));

// --- RED MYRTLE ---
        add(NTBlocks.RED_MYRTLE_LEAVES.get(), block ->
                withBerries(block, createLeavesDrops(block, NTBlocks.RED_MYRTLE_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES)));

// --- PURPLE MYRTLE ---
        add(NTBlocks.PURPLE_MYRTLE_LEAVES.get(), block ->
                withBerries(block, createLeavesDrops(block, NTBlocks.PURPLE_MYRTLE_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES)));
        // potted saplings drop an empty pot and the sapling
        for (DeferredBlock<net.minecraft.world.level.block.FlowerPotBlock> pot : NTBlocks.POTTED_SAPLINGS) {
            add(pot.get(), block -> createPotFlowerItemTable(((net.minecraft.world.level.block.FlowerPotBlock) block).getPotted()));
        }

        // every plant of NTFlora: tall plants and petals have their own tables, the rest drop themselves
        for (NTFlora.Plant plant : NTFlora.all()) {
            Block plantBlock = plant.block().get();
            switch (plant.kind()) {
                case TALL -> add(plantBlock, block -> createDoublePlantWithSeedDrops(block, block));
                case PETALS -> add(plantBlock, this::createPetalsDrops);
                default -> dropSelf(plantBlock);
            }
        }
        dropSelf(NTBlocks.COPPER_KETTLE.get());
        dropSelf(NTBlocks.FIREPLACE.get());
        dropSelf(NTBlocks.GLOWCAP.get());
        dropSelf(NTBlocks.OWL_NEST.get());
        dropSelf(NTBlocks.CHANTERELLE.get());
        dropSelf(NTBlocks.PORCINI.get());
        dropSelf(NTBlocks.INKCAP.get());
        dropSelf(NTBlocks.DEATHCAP.get());
        dropSelf(NTBlocks.AMBER_CAP.get());
        dropSelf(NTBlocks.VIOLET_CAP.get());
        dropSelf(NTBlocks.PEARL_CAP.get());
        dropSelf(NTBlocks.WISP_CAP.get());
        dropSelf(NTBlocks.SPANISH_MOSS.get());
        add(NTBlocks.INKCAP_BLOCK.get(), block -> createMushroomBlockDrop(block, NTBlocks.INKCAP.get()));
        add(NTBlocks.DEATHCAP_BLOCK.get(), block -> createMushroomBlockDrop(block, NTBlocks.DEATHCAP.get()));
        add(NTBlocks.AMBER_CAP_BLOCK.get(), block -> createMushroomBlockDrop(block, NTBlocks.AMBER_CAP.get()));
        add(NTBlocks.VIOLET_CAP_BLOCK.get(), block -> createMushroomBlockDrop(block, NTBlocks.VIOLET_CAP.get()));
        add(NTBlocks.PEARL_CAP_BLOCK.get(), block -> createMushroomBlockDrop(block, NTBlocks.PEARL_CAP.get()));
        add(NTBlocks.WISP_CAP_BLOCK.get(), block -> createMushroomBlockDrop(block, NTBlocks.WISP_CAP.get()));
        dropSelf(NTBlocks.WHITE_PUMPKIN.get());
        dropSelf(NTBlocks.STRIPED_SQUASH.get());
        dropSelf(NTBlocks.STRIPED_JACK_O_LANTERN.get());
        dropSelf(NTBlocks.CARVED_STRIPED_SQUASH.get());
        dropSelf(NTBlocks.WHITE_JACK_O_LANTERN.get());
        dropSelf(NTBlocks.CARVED_WHITE_PUMPKIN.get());


        dropOther(NTBlocks.BLUE_PODZOL.get(), Blocks.DIRT);
        dropOther(NTBlocks.RED_PODZOL.get(), Blocks.DIRT);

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
