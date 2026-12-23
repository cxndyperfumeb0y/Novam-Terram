package net.candyperfumeboy.novamterram.brewing;

import net.candyperfumeboy.novamterram.block.custom.KettleBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * The tea kettle's contents and brewing. It holds up to {@link #MAX_WATER} cups of water, four kinds of ingredient (16 of each),
 * and, once a pot has brewed, the finished cups until they are poured into glass bottles. While the block below is a lit heat
 * source (see NTBrewing.KETTLE_HEAT), water is in the kettle and the ingredients exactly fit one kettle recipe, progress builds;
 * when the heat goes away progress fades instead of resetting at once. A finished pot makes as many cups as the water and
 * ingredients allow, uses up that much water and those ingredients, and leaves the rest in the kettle.
 */
public class KettleBlockEntity extends BlockEntity {
    public static final int MAX_WATER = 4;
    public static final int SLOT_COUNT = 4;
    public static final int SLOT_LIMIT = 16;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private int water;
    private int progress;
    private int brewTime;
    private int cups;
    private ItemStack tea = ItemStack.EMPTY;

    private boolean heated;
    private boolean matchDirty = true;
    @Nullable
    private RecipeHolder<KettleRecipe> cached;

    public KettleBlockEntity(BlockPos pos, BlockState state) {
        super(NTBrewing.KETTLE.get(), pos, state);
    }

    // ---------------- contents ----------------

    public int getWater() {
        return this.water;
    }

    public int getCups() {
        return this.cups;
    }

    public boolean hasTea() {
        return this.cups > 0 && !this.tea.isEmpty();
    }

    /** Adds water; false if the kettle is already full. */
    public boolean addWater(int amount) {
        if (this.water >= MAX_WATER) return false;
        this.water = Math.min(MAX_WATER, this.water + amount);
        changed();
        return true;
    }

    /** Puts ONE item of the stack into the kettle (stacking with the same item); false if there is no room. */
    public boolean insertOne(ItemStack source) {
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack slot = this.items.get(i);
            if (!slot.isEmpty() && ItemStack.isSameItemSameComponents(slot, source)
                    && slot.getCount() < Math.min(SLOT_LIMIT, slot.getMaxStackSize())) {
                slot.grow(1);
                changed();
                return true;
            }
        }
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (this.items.get(i).isEmpty()) {
                this.items.set(i, source.copyWithCount(1));
                changed();
                return true;
            }
        }
        return false;
    }

    /** Takes the most recently filled ingredient slot back out (empty if the kettle holds no ingredients). */
    public ItemStack removeLastIngredient() {
        for (int i = SLOT_COUNT - 1; i >= 0; i--) {
            ItemStack slot = this.items.get(i);
            if (!slot.isEmpty()) {
                this.items.set(i, ItemStack.EMPTY);
                changed();
                return slot;
            }
        }
        return ItemStack.EMPTY;
    }

    /** One cup of the finished tea (as the item, to be handed over in place of an empty glass bottle). */
    public ItemStack takeTea() {
        if (!hasTea()) return ItemStack.EMPTY;
        ItemStack out = this.tea.copyWithCount(1);
        this.cups--;
        if (this.cups <= 0) {
            this.cups = 0;
            this.tea = ItemStack.EMPTY;
        }
        changed();
        return out;
    }

    public boolean hasIngredients() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) return true;
        }
        return false;
    }

    /** Comparator signal: 0 empty, 1 brewing or primed, and 3 to 15 for finished cups waiting. */
    public int comparatorLevel() {
        if (hasTea()) return Math.min(15, 3 + this.cups * 3);
        return this.progress > 0 ? 1 : 0;
    }

    private void changed() {
        this.matchDirty = true;
        setChanged();
    }

    // ---------------- brewing ----------------

    @Nullable
    private RecipeHolder<KettleRecipe> recipe(Level level) {
        if (this.matchDirty) {
            this.cached = level.getRecipeManager()
                    .getRecipeFor(NTBrewing.KETTLE_TYPE.get(), new KettleRecipeInput(this.items), level).orElse(null);
            this.matchDirty = false;
        }
        return this.cached;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, KettleBlockEntity kettle) {
        if (level instanceof ServerLevel serverLevel) {
            kettle.tick(serverLevel, pos, state);
        }
    }

    private void tick(ServerLevel level, BlockPos pos, BlockState state) {
        if (level.getGameTime() % 5 == 0) {
            this.heated = KettleBlock.isHeated(level, pos);
        }
        RecipeHolder<KettleRecipe> recipe = this.cups > 0 ? null : recipe(level);
        boolean brewing = recipe != null && this.water > 0 && this.heated;
        if (brewing) {
            if (this.progress == 0) this.brewTime = recipe.value().brewTime();
            this.progress++;
            if (this.progress >= this.brewTime) {
                finish(level, pos, recipe.value());
                brewing = false;
            } else if (this.progress % 40 == 0) {
                level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.3F, 1.3F);
            }
        } else if (this.progress > 0) {
            this.progress = Math.max(0, this.progress - 2);
        }
        if (state.getValue(KettleBlock.BREWING) != brewing) {
            level.setBlock(pos, state.setValue(KettleBlock.BREWING, brewing), 3);
        }
    }

    private void finish(ServerLevel level, BlockPos pos, KettleRecipe recipe) {
        this.progress = 0;
        int made = Math.min(this.water, recipe.cups(this.items));
        if (made <= 0) {
            changed();
            return;
        }
        recipe.consume(this.items, made);
        this.water -= made;
        this.tea = recipe.getResultItem(level.registryAccess()).copyWithCount(1);
        this.cups = made;
        changed();
        level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5D, pos.getY() + 0.7D, pos.getZ() + 0.5D, 8, 0.15D, 0.1D, 0.15D, 0.02D);
    }

    // ---------------- messages ----------------

    /** What the kettle shows when you click it with an empty hand (action bar). */
    public Component status(Level level, BlockPos pos) {
        MutableComponent line = Component.translatable("message.novamterram.kettle.water", this.water, MAX_WATER);
        if (hasIngredients()) {
            line.append(Component.literal("  |  "));
            boolean first = true;
            for (ItemStack stack : this.items) {
                if (stack.isEmpty()) continue;
                if (!first) line.append(Component.literal(", "));
                first = false;
                line.append(Component.literal(stack.getCount() + " ")).append(stack.getHoverName());
            }
        }
        line.append(Component.literal("  |  "));
        if (hasTea()) {
            line.append(Component.translatable("message.novamterram.kettle.ready", this.cups, this.tea.getHoverName()));
            return line;
        }
        RecipeHolder<KettleRecipe> recipe = recipe(level);
        if (recipe == null) {
            line.append(Component.translatable(hasIngredients() ? "message.novamterram.kettle.no_recipe" : "message.novamterram.kettle.empty"));
        } else if (this.water <= 0) {
            line.append(Component.translatable("message.novamterram.kettle.no_water"));
        } else if (!KettleBlock.isHeated(level, pos)) {
            line.append(Component.translatable("message.novamterram.kettle.no_heat"));
        } else {
            int percent = this.brewTime <= 0 ? 0 : Math.min(99, this.progress * 100 / this.brewTime);
            line.append(Component.translatable("message.novamterram.kettle.brewing",
                    recipe.value().result().getHoverName(), percent));
        }
        return line;
    }

    /** Drops everything the kettle holds (ingredients and any finished tea) when it is broken. */
    public void dropContents(Level level, BlockPos pos) {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, stack.copy());
        }
        if (hasTea()) {
            for (int i = 0; i < this.cups; i++) {
                Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, this.tea.copyWithCount(1));
            }
        }
    }

    // ---------------- saving ----------------

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        net.minecraft.world.ContainerHelper.saveAllItems(tag, this.items, registries);
        tag.putInt("Water", this.water);
        tag.putInt("Progress", this.progress);
        tag.putInt("BrewTime", this.brewTime);
        tag.putInt("Cups", this.cups);
        if (!this.tea.isEmpty()) {
            tag.put("Tea", this.tea.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        for (int i = 0; i < SLOT_COUNT; i++) this.items.set(i, ItemStack.EMPTY);
        net.minecraft.world.ContainerHelper.loadAllItems(tag, this.items, registries);
        this.water = tag.getInt("Water");
        this.progress = tag.getInt("Progress");
        this.brewTime = tag.getInt("BrewTime");
        this.cups = tag.getInt("Cups");
        this.tea = tag.contains("Tea") ? ItemStack.parseOptional(registries, tag.getCompound("Tea")) : ItemStack.EMPTY;
        if (this.tea.isEmpty()) this.cups = 0;
        this.matchDirty = true;
    }
}
