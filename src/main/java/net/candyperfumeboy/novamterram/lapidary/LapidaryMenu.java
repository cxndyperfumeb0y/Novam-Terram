package net.candyperfumeboy.novamterram.lapidary;

import net.candyperfumeboy.novamterram.block.NTBlocks;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.Optional;

/**
 * The Lapidary Table's inventory: slot 0 holds the rough gem, slot 1 the abrasive, slot 2 is the result.
 * Slots 3 to 29 are the player's inventory and 30 to 38 the hotbar.
 */
public class LapidaryMenu extends AbstractContainerMenu {
    private static final int GEM_SLOT = 0;
    private static final int ABRASIVE_SLOT = 1;
    private static final int RESULT_SLOT = 2;
    private static final int INV_START = 3;
    private static final int INV_END = 30;
    private static final int HOTBAR_END = 39;

    private final ContainerLevelAccess access;
    private final Container inputs = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            LapidaryMenu.this.slotsChanged(this);
        }
    };
    private final ResultContainer result = new ResultContainer();

    /** Used on the client, where the server sends the contents. */
    public LapidaryMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public LapidaryMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(NTMenus.LAPIDARY.get(), containerId);
        this.access = access;

        addSlot(new Slot(inputs, GEM_SLOT, 56, 26));
        addSlot(new Slot(inputs, ABRASIVE_SLOT, 56, 48));
        addSlot(new Slot(result, 0, 116, 37) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                // Using the recipe uses up one rough gem and one abrasive
                inputs.getItem(GEM_SLOT).shrink(1);
                inputs.getItem(ABRASIVE_SLOT).shrink(1);
                inputs.setChanged();
                access.execute((level, pos) -> level.playSound(null, pos,
                        net.minecraft.sounds.SoundEvents.GRINDSTONE_USE, net.minecraft.sounds.SoundSource.BLOCKS, 0.6F, 1.1F));
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (container == inputs) {
            updateResult();
        }
    }

    private void updateResult() {
        access.execute((level, pos) -> {
            if (level.isClientSide) {
                return;
            }
            LapidaryRecipe.Input input = new LapidaryRecipe.Input(inputs.getItem(GEM_SLOT), inputs.getItem(ABRASIVE_SLOT));
            Optional<RecipeHolder<LapidaryRecipe>> recipe = level.getRecipeManager().getRecipeFor(NTRecipes.LAPIDARY_TYPE.get(), input, level);
            ItemStack output = recipe.map(holder -> holder.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
            result.setItem(0, output);
            broadcastChanges();
        });
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index == RESULT_SLOT) {
            if (!moveItemStackTo(stack, INV_START, HOTBAR_END, true)) {
                return ItemStack.EMPTY;
            }
        } else if (index < RESULT_SLOT) {
            if (!moveItemStackTo(stack, INV_START, HOTBAR_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(ItemTags.SAND)) {
            if (!moveItemStackTo(stack, ABRASIVE_SLOT, ABRASIVE_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, GEM_SLOT, GEM_SLOT + 1, false)) {
            // Not a gem: swap between the inventory and the hotbar
            if (index < INV_END) {
                if (!moveItemStackTo(stack, INV_END, HOTBAR_END, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(stack, INV_START, INV_END, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, NTBlocks.LAPIDARY_TABLE.get());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> clearContainer(player, inputs));
    }
}
