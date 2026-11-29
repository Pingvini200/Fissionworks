package com.pingvini200.fissionworks.rbmk;

import com.pingvini200.fissionworks.menu.RBMKOutgasserMenu;
import com.pingvini200.fissionworks.registry.ModBlockEntities;
import com.pingvini200.fissionworks.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * HBM RBMK Irradiation / Outgasser Channel:
 * Absorbs neutron flux from neighboring fuel channels to transmute materials & breed isotopes
 * (Lithium-6 -> Tritium, U-238 -> Pu-239, Th-232 -> U-233, Lead -> Po-210, Graphite -> Diamond!).
 */
public class RBMKOutgasserBlockEntity extends RBMKColumnBlockEntity implements MenuProvider {
    public record Recipe(Item input, Item output, float requiredFlux) {}

    private final ItemStackHandler items = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && findRecipe(stack) != null;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final IItemHandler automationHandler = new IItemHandler() {
        @Override public int getSlots() { return 2; }
        @Override public ItemStack getStackInSlot(int slot) { return items.getStackInSlot(slot); }
        @Override public int getSlotLimit(int slot) { return items.getSlotLimit(slot); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return slot == 0 && findRecipe(stack) != null; }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == 0 ? items.insertItem(0, stack, simulate) : stack;
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 1 ? items.extractItem(1, amount, simulate) : ItemStack.EMPTY;
        }
    };

    private float progress = 0.0f;
    private float maxProgress = 1200.0f;

    public final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> Math.round(progress);
                case 1 -> Math.max(1, Math.round(maxProgress));
                case 2 -> Math.round(temperature * 10.0f);
                case 3 -> Math.round(getLastTotalFlux() * 10.0f);
                case 4 -> columnHeight;
                default -> 0;
            };
        }

        @Override public void set(int index, int value) {}
        @Override public int getCount() { return 5; }
    };

    public RBMKOutgasserBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RBMK_OUTGASSER.get(), pos, state);
    }

    public static @Nullable Recipe findRecipe(ItemStack input) {
        if (input.isEmpty()) return null;
        Item it = input.getItem();
        if (it == ModItems.LITHIUM_DUST.get()) return new Recipe(it, ModItems.TRITIUM_CAPSULE.get(), 900.0f);
        if (it == ModItems.URANIUM_238_DUST.get()) return new Recipe(it, ModItems.PLUTONIUM_239_DUST.get(), 1500.0f);
        if (it == ModItems.THORIUM_232_DUST.get()) return new Recipe(it, ModItems.URANIUM_233_DUST.get(), 1300.0f);
        if (it == ModItems.LEAD_INGOT.get()) return new Recipe(it, ModItems.POLONIUM_210_DUST.get(), 2000.0f);
        if (it == ModItems.NUCLEAR_GRAPHITE_INGOT.get() || it == Items.COAL) return new Recipe(it, Items.DIAMOND, 2800.0f);
        return null;
    }

    @Override public String getColumnTag() { return "OUTG"; }
    @Override public int getColumnTypeId() { return 7; }
    public ItemStackHandler getItems() { return items; }
    public IItemHandler getAutomationHandler() { return automationHandler; }

    @Override
    protected void tickColumn(ServerLevel level) {
        ItemStack in = items.getStackInSlot(0);
        Recipe rec = findRecipe(in);
        if (rec == null) {
            progress = 0.0f;
            maxProgress = 1200.0f;
            return;
        }
        maxProgress = rec.requiredFlux();

        ItemStack outSlot = items.getStackInSlot(1);
        boolean canOutput = outSlot.isEmpty() || (outSlot.is(rec.output()) && outSlot.getCount() < outSlot.getMaxStackSize());
        if (!canOutput) return;

        float effFlux = (this.lastThermalFlux * 1.15f + this.lastFastFlux * 0.55f) * getHeightScale();
        if (effFlux > 0.1f) {
            progress += effFlux;
            addHeat(effFlux * 0.08f);
            if (progress >= maxProgress) {
                progress -= maxProgress;
                in.shrink(1);
                if (outSlot.isEmpty()) {
                    items.setStackInSlot(1, new ItemStack(rec.output(), 1));
                } else {
                    outSlot.grow(1);
                }
                setChanged();
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inv", items.serializeNBT(registries));
        tag.putFloat("Prog", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inv")) items.deserializeNBT(registries, tag.getCompound("Inv"));
        progress = tag.getFloat("Prog");
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.fissionworks.rbmk_outgasser");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new RBMKOutgasserMenu(id, inv, this, this.dataAccess);
    }
}
