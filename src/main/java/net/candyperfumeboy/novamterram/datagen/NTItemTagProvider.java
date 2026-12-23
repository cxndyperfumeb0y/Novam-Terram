package net.candyperfumeboy.novamterram.datagen;

import net.candyperfumeboy.novamterram.NovamTerram;
import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.candyperfumeboy.novamterram.block.NTRockSet;
import net.candyperfumeboy.novamterram.block.NTWoodSet;
import net.candyperfumeboy.novamterram.item.NTItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class NTItemTagProvider extends ItemTagsProvider {
    public NTItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                             CompletableFuture<TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, NovamTerram.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // ==========================================
        // COPY FROM BLOCK TAGS
        // ==========================================
        copy(BlockTags.STAIRS, ItemTags.STAIRS);
        copy(BlockTags.SLABS, ItemTags.SLABS);
        copy(BlockTags.FENCES, ItemTags.FENCES);
        copy(BlockTags.FENCE_GATES, ItemTags.FENCE_GATES);
        copy(BlockTags.WALLS, ItemTags.WALLS);
        copy(BlockTags.DOORS, ItemTags.DOORS);
        copy(BlockTags.TRAPDOORS, ItemTags.TRAPDOORS);
        copy(BlockTags.BUTTONS, ItemTags.BUTTONS);
        copy(BlockTags.SMALL_FLOWERS, ItemTags.SMALL_FLOWERS);
        copy(BlockTags.SAPLINGS, ItemTags.SAPLINGS);
        copy(BlockTags.LEAVES, ItemTags.LEAVES);
        copy(BlockTags.WOODEN_FENCES, ItemTags.WOODEN_FENCES);
        copy(BlockTags.WOODEN_STAIRS, ItemTags.WOODEN_STAIRS);
        copy(BlockTags.WOODEN_SLABS, ItemTags.WOODEN_SLABS);
        copy(BlockTags.WOODEN_DOORS, ItemTags.WOODEN_DOORS);
        copy(BlockTags.WOODEN_TRAPDOORS, ItemTags.WOODEN_TRAPDOORS);
        copy(BlockTags.WOODEN_PRESSURE_PLATES, ItemTags.WOODEN_PRESSURE_PLATES);
        copy(BlockTags.WOODEN_BUTTONS, ItemTags.WOODEN_BUTTONS);
        copy(Tags.Blocks.ORES, Tags.Items.ORES);
        copy(Tags.Blocks.ORES_IN_GROUND_STONE, Tags.Items.ORES_IN_GROUND_STONE);
        copy(Tags.Blocks.ORES_IN_GROUND_DEEPSLATE, Tags.Items.ORES_IN_GROUND_DEEPSLATE);
        copy(Tags.Blocks.ORES_IN_GROUND_NETHERRACK, Tags.Items.ORES_IN_GROUND_NETHERRACK);
        copy(Tags.Blocks.STORAGE_BLOCKS, Tags.Items.STORAGE_BLOCKS);
        copy(Tags.Blocks.STONES, Tags.Items.STONES);
        copy(Tags.Blocks.COBBLESTONES, Tags.Items.COBBLESTONES);

        // Cobbled rock works for stone tools and stone-style crafting, like cobblestone
        for (NTRockSet rock : NTBlocks.ROCK_SETS) {
            this.tag(ItemTags.STONE_TOOL_MATERIALS).add(rock.cobble.get().asItem());
            this.tag(ItemTags.STONE_CRAFTING_MATERIALS).add(rock.cobble.get().asItem());
        }

        // ==========================================
        // AEGEAN ITEMS (Olive)
        // ==========================================
        // fish buckets and spawn eggs (the table of extra fish lives in NTFish)
        var fishBuckets = this.tag(net.minecraft.tags.ItemTags.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("novamterram", "fish_buckets")));
        var fishEggs = this.tag(net.minecraft.tags.ItemTags.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("novamterram", "fish_spawn_eggs")));
        for (net.candyperfumeboy.novamterram.entities.custom.fish.NTFish.Species fish : net.candyperfumeboy.novamterram.entities.custom.fish.NTFish.ALL) {
            fishBuckets.add(fish.bucket.get());
            fishEggs.add(fish.egg.get());
            this.tag(Tags.Items.BUCKETS_ENTITY_WATER).add(fish.bucket.get());
        }
        this.tag(Tags.Items.FOODS).add(NTItems.OLIVE.get());

        // ---- Tea herbs: the plants each kettle tea takes (tags novamterram:tea_herbs/NAME) ----
        for (net.candyperfumeboy.novamterram.brewing.NTTeas.Herb herb : net.candyperfumeboy.novamterram.brewing.NTTeas.HERBS) {
            var herbTag = this.tag(herb.tag());
            for (java.util.function.Supplier<? extends net.minecraft.world.level.ItemLike> member : herb.members()) {
                herbTag.add(member.get().asItem());
            }
        }

        // ---- Forage: berries for cooking, and the plants goats and llamas graze ----
        this.tag(net.candyperfumeboy.novamterram.item.NTItemTags.FORAGE_BERRIES)
                .add(NTItems.BLUEBERRY.get(), NTItems.CRANBERRY.get(), NTItems.HUCKLEBERRY.get(),
                        net.minecraft.world.item.Items.SWEET_BERRIES, net.minecraft.world.item.Items.GLOW_BERRIES);
        this.tag(net.candyperfumeboy.novamterram.item.NTItemTags.GOAT_FORAGE)
                .add(NTBlocks.ALPINE_GENTIAN.get().asItem(), NTBlocks.YARETA.get().asItem(), NTBlocks.FROSTBELL.get().asItem(),
                        NTBlocks.GLACIER_LILY.get().asItem(), NTBlocks.THISTLE.get().asItem(),
                        NTBlocks.WILD_COLUMBINE.get().asItem(), NTBlocks.BRACKEN.get().asItem(), NTBlocks.SAGEBRUSH.get().asItem());
        this.tag(net.candyperfumeboy.novamterram.item.NTItemTags.LLAMA_FORAGE)
                .add(NTBlocks.PUYA.get().asItem(), NTBlocks.YARETA.get().asItem(), NTBlocks.BLUESTEM.get().asItem(),
                        NTBlocks.DRY_GRASS.get().asItem(), NTBlocks.PAMPAS_GRASS.get().asItem(),
                        NTBlocks.ALPINE_GENTIAN.get().asItem(), NTBlocks.THISTLE.get().asItem());
        this.tag(Tags.Items.SEEDS).add(NTItems.OLIVE.get());
        this.tag(Tags.Items.DYES_GREEN).add(NTItems.OLIVE.get()); // Olives make green dye!
        this.tag(ItemTags.TALL_FLOWERS).add(NTBlocks.IRIS.get().asItem(), NTBlocks.FROST_LUPINE.get().asItem());


        // --- Royal Forest Dye Mappings ---
        this.tag(Tags.Items.DYES_PURPLE).add(NTBlocks.IRIS.get().asItem());
        this.tag(Tags.Items.DYES_PINK).add(NTBlocks.BLEEDING_HEART.get().asItem());
        this.tag(Tags.Items.DYES_LIGHT_GRAY).add(NTBlocks.SILVER_SAGE.get().asItem());
        // ==========================================
        // THE WOOD LOOP
        // ==========================================
        for (NTWoodSet set : NTBlocks.WOOD_SETS) {
            this.tag(ItemTags.LOGS_THAT_BURN).add(
                    set.log.asItem(), set.wood.asItem(), set.strippedLog.asItem(), set.strippedWood.asItem());

            this.tag(ItemTags.LOGS).add(
                    set.log.asItem(), set.wood.asItem(), set.strippedLog.asItem(), set.strippedWood.asItem());
            this.tag(ItemTags.PLANKS).add(set.planks.asItem());
            this.tag(ItemTags.SIGNS).add(set.signItem.get());
            this.tag(ItemTags.HANGING_SIGNS).add(set.hangingSignItem.get());
            this.tag(ItemTags.BOATS).add(set.boat.get());
            this.tag(ItemTags.CHEST_BOATS).add(set.chestBoat.get());
        }

        // ==========================================
        // STANDALONE TREES & CARPETS
        // ==========================================
        this.tag(ItemTags.DECORATED_POT_INGREDIENTS).add(
                NTBlocks.ORANGE_AUTUMNAL_LEAF_CARPET.get().asItem(),
                NTBlocks.YELLOW_AUTUMNAL_LEAF_CARPET.get().asItem(),
                NTBlocks.MAPLE_LEAF_CARPET.get().asItem(),
                NTBlocks.PAULOWNIA_LEAF_CARPET.get().asItem(),
                NTBlocks.MYRTLE_LEAF_CARPET.get().asItem(),
                NTBlocks.RED_MYRTLE_LEAF_CARPET.get().asItem(),
                NTBlocks.PURPLE_MYRTLE_LEAF_CARPET.get().asItem()
        );

        // ==========================================
        // DYES & FLORA
        // ==========================================
        this.tag(Tags.Items.DYES_PURPLE).add(
                NTBlocks.LAVENDER.get().asItem(),
                NTBlocks.LAVENDER_PETALS.get().asItem(),
                NTBlocks.THISTLE.get().asItem(),
                NTBlocks.AUTUMN_CROCUS.get().asItem()
        );

        this.tag(Tags.Items.DYES_LIGHT_BLUE).add(
                NTBlocks.HEATHER.get().asItem(),
                NTBlocks.BLUEBELL.get().asItem(),

                NTBlocks.HEATHER_PETALS.get().asItem()
        );

        this.tag(Tags.Items.DYES_WHITE).add(
                NTBlocks.ASTER.get().asItem(),
                NTBlocks.ASTER_PETALS.get().asItem()
        );

        this.tag(Tags.Items.DYES_MAGENTA).add(
                NTBlocks.PAULOWNIA_LEAF_CARPET.get().asItem()
        );

        this.tag(Tags.Items.DYES_ORANGE).add(NTBlocks.ORANGE_AUTUMNAL_LEAF_CARPET.get().asItem(), NTBlocks.SAFFRON_CROCUS.get().asItem());
        this.tag(Tags.Items.DYES_YELLOW).add(NTBlocks.YELLOW_AUTUMNAL_LEAF_CARPET.get().asItem(), NTBlocks.GOLDENROD.get().asItem());
        this.tag(Tags.Items.DYES_RED).add(NTBlocks.MAPLE_LEAF_CARPET.get().asItem());

        this.tag(Tags.Items.DYES_LIGHT_GRAY).add(NTBlocks.TRILLIUM.get().asItem());
        this.tag(Tags.Items.DYES_RED).add(NTBlocks.BROMELIAD.get().asItem());

        // Interaction example
        this.tag(ItemTags.PIGLIN_FOOD).add(NTBlocks.LAVENDER.get().asItem());

        // --- NEW BLOCKS ---
        this.tag(ItemTags.DIRT).add(NTBlocks.SAFFRON_MOSS.get().asItem());
        this.tag(ItemTags.SAND).add(NTBlocks.AMBER_SAND.get().asItem());
        this.tag(ItemTags.SAND).add(NTBlocks.WHITE_SAND.get().asItem());
        this.tag(ItemTags.SAND).add(NTBlocks.OLIVINE_SAND.get().asItem());
    }
}
