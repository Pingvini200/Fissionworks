package com.pingvini200.fissionworks.machine;

import com.pingvini200.fissionworks.menu.ChemicalConverterMenu;
import com.pingvini200.fissionworks.registry.ModBlockEntities;
import com.pingvini200.fissionworks.registry.ModFluids;
import com.pingvini200.fissionworks.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Nuclear Chemical Converter:
 * - Fluorite + Water -> Hydrofluoric Acid (HF)
 * - Raw Uraninite -> 2x Yellowcake Dust
 * - Yellowcake + HF -> UF6 Gas
 * - PUREX Reprocessing of Spent Fuel Rods -> Pu-239 / U-233 / Np-237 / Am-241 + Nuclear Waste
 */
public class ChemicalConverterBlockEntity extends BlockEntity implements MenuProvider {
    private static final int PROCESS_TICKS = 100;
    private static final int FE_PER_TICK = 120;

    private final ItemStackHandler items = new ItemStackHandler(4) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final FluidTank inputFluid = new FluidTank(8000) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private final FluidTank outputFluid = new FluidTank(8000) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private final EnergyStorage energy = new EnergyStorage(64000, 1000, 0);
    private int progress = 0;

    private final IFluidHandler fluidHandler = new IFluidHandler() {
        @Override public int getTanks() { return 2; }
        @Override public FluidStack getFluidInTank(int t) { return t == 0 ? inputFluid.getFluid() : outputFluid.getFluid(); }
        @Override public int getTankCapacity(int t) { return 8000; }
        @Override public boolean isFluidValid(int t, FluidStack s) { return t == 0; }
        @Override public int fill(FluidStack r, FluidAction a) { return inputFluid.fill(r, a); }
        @Override public FluidStack drain(FluidStack r, FluidAction a) { return outputFluid.drain(r, a); }
        @Override public FluidStack drain(int m, FluidAction a) { return outputFluid.drain(m, a); }
    };

    public final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> PROCESS_TICKS;
                case 2 -> energy.getEnergyStored();
                case 3 -> energy.getMaxEnergyStored();
                case 4 -> inputFluid.getFluidAmount();
                case 5 -> outputFluid.getFluidAmount();
                default -> 0;
            };
        }

        @Override public void set(int index, int value) {}
        @Override public int getCount() { return 6; }
    };

    public ChemicalConverterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CHEMICAL_CONVERTER.get(), pos, state);
    }

    public ItemStackHandler getItems() { return items; }
    public IEnergyStorage getEnergy() { return energy; }
    public IFluidHandler getFluidHandler() { return fluidHandler; }
    public FluidTank getInputFluid() { return inputFluid; }
    public FluidTank getOutputFluid() { return outputFluid; }

    public void tickServer(ServerLevel level) {
        // Handle manual bucket input in slot 1 (Water / HF bucket)
        ItemStack bucketSlot = items.getStackInSlot(1);
        if (bucketSlot.is(Items.WATER_BUCKET) && inputFluid.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.SIMULATE) == 1000) {
            inputFluid.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
            items.setStackInSlot(1, new ItemStack(Items.BUCKET));
        } else if (bucketSlot.is(ModItems.HYDROFLUORIC_ACID_BUCKET.get())
                && inputFluid.fill(new FluidStack(ModFluids.HF_SOURCE.get(), 1000), IFluidHandler.FluidAction.SIMULATE) == 1000) {
            inputFluid.fill(new FluidStack(ModFluids.HF_SOURCE.get(), 1000), IFluidHandler.FluidAction.EXECUTE);
            items.setStackInSlot(1, new ItemStack(Items.BUCKET));
        } else if (bucketSlot.is(Items.BUCKET) && outputFluid.getFluidAmount() >= 1000) {
            FluidStack out = outputFluid.getFluid();
            ItemStack filledBucket = ItemStack.EMPTY;
            if (out.getFluid().isSame(ModFluids.HF_SOURCE.get())) {
                filledBucket = new ItemStack(ModItems.HYDROFLUORIC_ACID_BUCKET.get());
            } else if (out.getFluid().isSame(ModFluids.UF6_SOURCE.get())) {
                filledBucket = new ItemStack(ModItems.UF6_GAS_BUCKET.get());
            }
            if (!filledBucket.isEmpty() && bucketSlot.getCount() == 1) {
                outputFluid.drain(1000, IFluidHandler.FluidAction.EXECUTE);
                items.setStackInSlot(1, filledBucket);
            }
        }

        // Auto-push output fluid to adjacent Gas Centrifuges or pipes
        if (!outputFluid.isEmpty()) {
            for (Direction dir : Direction.values()) {
                if (outputFluid.isEmpty()) break;
                BlockPos target = worldPosition.relative(dir);
                IFluidHandler neighbor = level.getCapability(Capabilities.FluidHandler.BLOCK, target, dir.getOpposite());
                if (neighbor != null && !(level.getBlockEntity(target) instanceof ChemicalConverterBlockEntity)) {
                    FluidStack sim = outputFluid.drain(500, IFluidHandler.FluidAction.SIMULATE);
                    if (!sim.isEmpty()) {
                        int filled = neighbor.fill(sim, IFluidHandler.FluidAction.EXECUTE);
                        if (filled > 0) outputFluid.drain(filled, IFluidHandler.FluidAction.EXECUTE);
                    }
                }
            }
        }

        if (!canProcess() || energy.getEnergyStored() < FE_PER_TICK) {
            if (progress > 0) progress = Math.max(0, progress - 2);
            return;
        }

        energy.extractEnergy(FE_PER_TICK, false);
        progress++;
        if (progress >= PROCESS_TICKS) {
            progress = 0;
            executeRecipe();
        }
    }

    private boolean canProcess() {
        ItemStack in = items.getStackInSlot(0);
        if (in.isEmpty()) return false;

        if (in.is(ModItems.FLUORITE_GEM.get())) {
            return inputFluid.getFluid().getFluid().isSame(Fluids.WATER)
                    && inputFluid.getFluidAmount() >= 500
                    && outputFluid.fill(new FluidStack(ModFluids.HF_SOURCE.get(), 1000), IFluidHandler.FluidAction.SIMULATE) == 1000;
        }
        if (in.is(ModItems.RAW_URANINITE.get())) {
            return canOutput(2, new ItemStack(ModItems.YELLOWCAKE_DUST.get(), 2));
        }
        if (in.is(ModItems.YELLOWCAKE_DUST.get())) {
            return inputFluid.getFluid().getFluid().isSame(ModFluids.HF_SOURCE.get())
                    && inputFluid.getFluidAmount() >= 500
                    && outputFluid.fill(new FluidStack(ModFluids.UF6_SOURCE.get(), 1000), IFluidHandler.FluidAction.SIMULATE) == 1000;
        }
        // Heavy Water Deuterium Extraction: Beryllium Ingot + Water -> Deuterium Capsule
        if (in.is(ModItems.BERYLLIUM_INGOT.get())) {
            return inputFluid.getFluid().getFluid().isSame(Fluids.WATER)
                    && inputFluid.getFluidAmount() >= 1000
                    && canOutput(2, new ItemStack(ModItems.DEUTERIUM_CAPSULE.get(), 2));
        }
        // PUREX Spent Fuel Reprocessing
        ItemStack[] purex = getPurexOutputs(in);
        if (purex != null) {
            return canOutput(2, purex[0]) && canOutput(3, purex[1]);
        }
        return false;
    }

    private void executeRecipe() {
        ItemStack in = items.getStackInSlot(0);
        if (in.is(ModItems.FLUORITE_GEM.get())) {
            in.shrink(1);
            inputFluid.drain(500, IFluidHandler.FluidAction.EXECUTE);
            outputFluid.fill(new FluidStack(ModFluids.HF_SOURCE.get(), 1000), IFluidHandler.FluidAction.EXECUTE);
        } else if (in.is(ModItems.RAW_URANINITE.get())) {
            in.shrink(1);
            insertOutput(2, new ItemStack(ModItems.YELLOWCAKE_DUST.get(), 2));
        } else if (in.is(ModItems.YELLOWCAKE_DUST.get())) {
            in.shrink(1);
            inputFluid.drain(500, IFluidHandler.FluidAction.EXECUTE);
            outputFluid.fill(new FluidStack(ModFluids.UF6_SOURCE.get(), 1000), IFluidHandler.FluidAction.EXECUTE);
        } else if (in.is(ModItems.BERYLLIUM_INGOT.get())) {
            in.shrink(1);
            inputFluid.drain(1000, IFluidHandler.FluidAction.EXECUTE);
            insertOutput(2, new ItemStack(ModItems.DEUTERIUM_CAPSULE.get(), 2));
        } else {
            ItemStack[] purex = getPurexOutputs(in);
            if (purex != null) {
                in.shrink(1);
                insertOutput(2, purex[0]);
                insertOutput(3, purex[1]);
            }
        }
        setChanged();
    }

    @Nullable
    private ItemStack[] getPurexOutputs(ItemStack in) {
        if (in.is(ModItems.SPENT_FUEL_ROD_LEU.get()))
            return new ItemStack[]{new ItemStack(ModItems.PLUTONIUM_239_DUST.get(), 1), new ItemStack(ModItems.NUCLEAR_WASTE.get(), 1)};
        if (in.is(ModItems.SPENT_FUEL_ROD_MEU.get()))
            return new ItemStack[]{new ItemStack(ModItems.PLUTONIUM_239_DUST.get(), 2), new ItemStack(ModItems.NUCLEAR_WASTE.get(), 1)};
        if (in.is(ModItems.SPENT_FUEL_ROD_HEU.get()))
            return new ItemStack[]{new ItemStack(ModItems.PLUTONIUM_239_DUST.get(), 3), new ItemStack(ModItems.AMERICIUM_241_DUST.get(), 1)};
        if (in.is(ModItems.SPENT_FUEL_ROD_MOX.get()))
            return new ItemStack[]{new ItemStack(ModItems.AMERICIUM_241_DUST.get(), 2), new ItemStack(ModItems.NUCLEAR_WASTE.get(), 2)};
        if (in.is(ModItems.SPENT_FUEL_ROD_TH.get()))
            return new ItemStack[]{new ItemStack(ModItems.URANIUM_233_DUST.get(), 3), new ItemStack(ModItems.NUCLEAR_WASTE.get(), 1)};
        if (in.is(ModItems.SPENT_FUEL_ROD_PU.get()))
            return new ItemStack[]{new ItemStack(ModItems.NEPTUNIUM_237_DUST.get(), 2), new ItemStack(ModItems.AMERICIUM_241_DUST.get(), 2)};
        return null;
    }

    private boolean canOutput(int slot, ItemStack stack) {
        ItemStack existing = items.getStackInSlot(slot);
        return existing.isEmpty() || (ItemStack.isSameItemSameComponents(existing, stack)
                && existing.getCount() + stack.getCount() <= existing.getMaxStackSize());
    }

    private void insertOutput(int slot, ItemStack stack) {
        ItemStack existing = items.getStackInSlot(slot);
        if (existing.isEmpty()) {
            items.setStackInSlot(slot, stack.copy());
        } else {
            existing.grow(stack.getCount());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inv", items.serializeNBT(registries));
        tag.put("InF", inputFluid.writeToNBT(registries, new CompoundTag()));
        tag.put("OutF", outputFluid.writeToNBT(registries, new CompoundTag()));
        tag.putInt("FE", energy.getEnergyStored());
        tag.putInt("Prog", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inv")) items.deserializeNBT(registries, tag.getCompound("Inv"));
        if (tag.contains("InF")) inputFluid.readFromNBT(registries, tag.getCompound("InF"));
        if (tag.contains("OutF")) outputFluid.readFromNBT(registries, tag.getCompound("OutF"));
        energy.receiveEnergy(tag.getInt("FE"), false);
        progress = tag.getInt("Prog");
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.fissionworks.chemical_converter");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ChemicalConverterMenu(id, inv, this, this.dataAccess);
    }
}
