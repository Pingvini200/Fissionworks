package com.pingvini200.fissionworks.machine;

import com.pingvini200.fissionworks.menu.FuelAssemblerMenu;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Nuclear Fuel Rod Assembler:
 * Combines 1x Empty Zircaloy Fuel Rod (slot 0) + 4x Nuclear Fuel Pellets (slot 1) -> Fresh RBMK Fuel Rod (slot 2).
 */
public class FuelAssemblerBlockEntity extends BlockEntity implements MenuProvider {
    private static final int PROCESS_TICKS = 80;
    private static final int FE_PER_TICK = 90;

    private final ItemStackHandler items = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final EnergyStorage energy = new EnergyStorage(32000, 1000, 0);
    private int progress = 0;

    public final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> PROCESS_TICKS;
                case 2 -> energy.getEnergyStored();
                case 3 -> energy.getMaxEnergyStored();
                default -> 0;
            };
        }

        @Override public void set(int index, int value) {}
        @Override public int getCount() { return 4; }
    };

    public FuelAssemblerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FUEL_ASSEMBLER.get(), pos, state);
    }

    public ItemStackHandler getItems() { return items; }
    public IEnergyStorage getEnergy() { return energy; }

    public void tickServer(ServerLevel level) {
        ItemStack result = resolveOutput();
        if (result.isEmpty() || !items.getStackInSlot(2).isEmpty() || energy.getEnergyStored() < FE_PER_TICK) {
            if (progress > 0) progress = Math.max(0, progress - 2);
            return;
        }

        energy.extractEnergy(FE_PER_TICK, false);
        progress++;
        if (progress >= PROCESS_TICKS) {
            progress = 0;
            items.getStackInSlot(0).shrink(1);
            items.getStackInSlot(1).shrink(4);
            items.setStackInSlot(2, result);
            setChanged();
        }
    }

    private ItemStack resolveOutput() {
        ItemStack cladding = items.getStackInSlot(0);
        ItemStack pellets = items.getStackInSlot(1);
        if (!cladding.is(ModItems.EMPTY_FUEL_ROD.get()) || pellets.getCount() < 4) return ItemStack.EMPTY;

        if (pellets.is(ModItems.LEU_235_PELLET.get())) return new ItemStack(ModItems.FUEL_ROD_LEU_235.get());
        if (pellets.is(ModItems.MEU_235_PELLET.get())) return new ItemStack(ModItems.FUEL_ROD_MEU_235.get());
        if (pellets.is(ModItems.HEU_235_PELLET.get())) return new ItemStack(ModItems.FUEL_ROD_HEU_235.get());
        if (pellets.is(ModItems.MOX_PELLET.get()))     return new ItemStack(ModItems.FUEL_ROD_MOX.get());
        if (pellets.is(ModItems.TH_232_PELLET.get()))  return new ItemStack(ModItems.FUEL_ROD_TH_232.get());
        if (pellets.is(ModItems.PU_239_PELLET.get()))  return new ItemStack(ModItems.FUEL_ROD_PU_239.get());
        if (pellets.is(ModItems.LITHIUM_DUST.get()))   return new ItemStack(ModItems.TARGET_ROD_LITHIUM.get());
        return ItemStack.EMPTY;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inv", items.serializeNBT(registries));
        tag.putInt("FE", energy.getEnergyStored());
        tag.putInt("Prog", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inv")) items.deserializeNBT(registries, tag.getCompound("Inv"));
        energy.receiveEnergy(tag.getInt("FE"), false);
        progress = tag.getInt("Prog");
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.fissionworks.fuel_assembler");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new FuelAssemblerMenu(id, inv, this, this.dataAccess);
    }
}
