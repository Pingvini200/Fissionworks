package com.pingvini200.fissionworks.machine;

import com.pingvini200.fissionworks.menu.GasCentrifugeMenu;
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
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Cascading Isotopic Gas Centrifuge:
 * - UF6 Gas (1000 mB) -> LEU-235 Pellet + 2x Depleted Uranium-238 Dust
 * - 3x LEU-235 Pellet -> MEU-235 Pellet + U-238 Dust
 * - 3x MEU-235 Pellet -> HEU-235 Pellet + U-238 Dust
 * - Raw Thorium -> 2x Thorium-232 Dust
 * Adjacent Gas Centrifuges form a Cascade (+35% speed per horizontal neighbor, up to +140%!).
 */
public class GasCentrifugeBlockEntity extends BlockEntity implements MenuProvider {
    private static final int BASE_TICKS = 140;
    private static final int FE_PER_TICK = 180;

    private final ItemStackHandler items = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final FluidTank uf6Tank = new FluidTank(8000, fs -> fs.getFluid().isSame(ModFluids.UF6_SOURCE.get())) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private final EnergyStorage energy = new EnergyStorage(64000, 1500, 0);
    private int progress = 0;
    private int cascadeNeighbors = 0;

    public final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> BASE_TICKS;
                case 2 -> energy.getEnergyStored();
                case 3 -> energy.getMaxEnergyStored();
                case 4 -> uf6Tank.getFluidAmount();
                case 5 -> cascadeNeighbors;
                default -> 0;
            };
        }

        @Override public void set(int index, int value) {}
        @Override public int getCount() { return 6; }
    };

    public GasCentrifugeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GAS_CENTRIFUGE.get(), pos, state);
    }

    public ItemStackHandler getItems() { return items; }
    public IEnergyStorage getEnergy() { return energy; }
    public FluidTank getUf6Tank() { return uf6Tank; }

    public void tickServer(ServerLevel level) {
        // Count horizontal centrifuge cascade neighbors every 20 ticks
        if (level.getGameTime() % 20 == 0) {
            int n = 0;
            for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
                if (level.getBlockEntity(worldPosition.relative(dir)) instanceof GasCentrifugeBlockEntity) {
                    n++;
                }
            }
            cascadeNeighbors = n;
        }

        // Manual UF6 bucket input in slot 0
        ItemStack in = items.getStackInSlot(0);
        if (in.is(ModItems.UF6_GAS_BUCKET.get()) && uf6Tank.fill(new FluidStack(ModFluids.UF6_SOURCE.get(), 1000), IFluidHandler.FluidAction.SIMULATE) == 1000) {
            uf6Tank.fill(new FluidStack(ModFluids.UF6_SOURCE.get(), 1000), IFluidHandler.FluidAction.EXECUTE);
            items.setStackInSlot(0, new ItemStack(Items.BUCKET));
        }

        if (!canProcess() || energy.getEnergyStored() < FE_PER_TICK) {
            if (progress > 0) progress = Math.max(0, progress - 2);
            return;
        }

        energy.extractEnergy(FE_PER_TICK, false);
        int speedStep = 1 + (cascadeNeighbors > 0 ? Math.max(1, Math.round(cascadeNeighbors * 0.6f)) : 0);
        progress += speedStep;

        if (progress >= BASE_TICKS) {
            progress = 0;
            executeRecipe();
        }
    }

    private boolean canProcess() {
        ItemStack in = items.getStackInSlot(0);
        if (in.is(ModItems.LEU_235_PELLET.get()) && in.getCount() >= 3) {
            return canOutput(1, new ItemStack(ModItems.MEU_235_PELLET.get(), 1))
                    && canOutput(2, new ItemStack(ModItems.URANIUM_238_DUST.get(), 1));
        }
        if (in.is(ModItems.MEU_235_PELLET.get()) && in.getCount() >= 3) {
            return canOutput(1, new ItemStack(ModItems.HEU_235_PELLET.get(), 1))
                    && canOutput(2, new ItemStack(ModItems.URANIUM_238_DUST.get(), 1));
        }
        if (in.is(ModItems.RAW_THORIUM.get())) {
            return canOutput(1, new ItemStack(ModItems.THORIUM_232_DUST.get(), 2));
        }
        if (in.is(ModItems.TRITIUM_CAPSULE.get()) && in.getCount() >= 2) {
            return canOutput(1, new ItemStack(ModItems.HELIUM_3_CAPSULE.get(), 1));
        }
        if (uf6Tank.getFluidAmount() >= 1000) {
            return canOutput(1, new ItemStack(ModItems.LEU_235_PELLET.get(), 1))
                    && canOutput(2, new ItemStack(ModItems.URANIUM_238_DUST.get(), 2));
        }
        return false;
    }

    private void executeRecipe() {
        ItemStack in = items.getStackInSlot(0);
        if (in.is(ModItems.LEU_235_PELLET.get()) && in.getCount() >= 3) {
            in.shrink(3);
            insertOutput(1, new ItemStack(ModItems.MEU_235_PELLET.get(), 1));
            insertOutput(2, new ItemStack(ModItems.URANIUM_238_DUST.get(), 1));
        } else if (in.is(ModItems.MEU_235_PELLET.get()) && in.getCount() >= 3) {
            in.shrink(3);
            insertOutput(1, new ItemStack(ModItems.HEU_235_PELLET.get(), 1));
            insertOutput(2, new ItemStack(ModItems.URANIUM_238_DUST.get(), 1));
        } else if (in.is(ModItems.RAW_THORIUM.get())) {
            in.shrink(1);
            insertOutput(1, new ItemStack(ModItems.THORIUM_232_DUST.get(), 2));
        } else if (in.is(ModItems.TRITIUM_CAPSULE.get()) && in.getCount() >= 2) {
            in.shrink(2);
            insertOutput(1, new ItemStack(ModItems.HELIUM_3_CAPSULE.get(), 1));
        } else if (uf6Tank.getFluidAmount() >= 1000) {
            uf6Tank.drain(1000, IFluidHandler.FluidAction.EXECUTE);
            insertOutput(1, new ItemStack(ModItems.LEU_235_PELLET.get(), 1));
            insertOutput(2, new ItemStack(ModItems.URANIUM_238_DUST.get(), 2));
        }
        setChanged();
    }

    private boolean canOutput(int slot, ItemStack stack) {
        ItemStack existing = items.getStackInSlot(slot);
        return existing.isEmpty() || (ItemStack.isSameItemSameComponents(existing, stack)
                && existing.getCount() + stack.getCount() <= existing.getMaxStackSize());
    }

    private void insertOutput(int slot, ItemStack stack) {
        ItemStack existing = items.getStackInSlot(slot);
        if (existing.isEmpty()) items.setStackInSlot(slot, stack.copy());
        else existing.grow(stack.getCount());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inv", items.serializeNBT(registries));
        tag.put("UF6", uf6Tank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("FE", energy.getEnergyStored());
        tag.putInt("Prog", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inv")) items.deserializeNBT(registries, tag.getCompound("Inv"));
        if (tag.contains("UF6")) uf6Tank.readFromNBT(registries, tag.getCompound("UF6"));
        energy.receiveEnergy(tag.getInt("FE"), false);
        progress = tag.getInt("Prog");
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.fissionworks.gas_centrifuge");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new GasCentrifugeMenu(id, inv, this, this.dataAccess);
    }
}
