package com.pingvini200.fissionworks.machine;

import com.pingvini200.fissionworks.config.FissionworksConfig;
import com.pingvini200.fissionworks.menu.SteamTurbineMenu;
import com.pingvini200.fissionworks.registry.ModBlockEntities;
import com.pingvini200.fissionworks.registry.ModFluids;
import com.pingvini200.fissionworks.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/**
 * Industrial Steam Turbine:
 * Accepts Fissionworks HP Steam (280 FE/mB), Superheated Steam (620 FE/mB),
 * OR ANY #c:steam fluid (including GregTech CEu Modern Steam at 160 FE/mB!).
 * Outputs Forge Energy (FE) + Exhaust Steam for closed-loop Cooling Towers.
 */
public class SteamTurbineBlockEntity extends BlockEntity implements MenuProvider {
    public static final TagKey<Fluid> STEAM_TAG =
            TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", "steam"));

    private final FluidTank steamIn = new FluidTank(32000, SteamTurbineBlockEntity::isValidSteam) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private final FluidTank exhaustOut = new FluidTank(32000) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private final EnergyStorage energy = new EnergyStorage(2_000_000, 0, 65_536) {
        public int addGenerated(int amount) {
            int added = Math.min(capacity - energy, amount);
            energy += added;
            return added;
        }
    };

    private int lastFePerTick = 0;

    private final IFluidHandler fluidHandler = new IFluidHandler() {
        @Override public int getTanks() { return 2; }
        @Override public FluidStack getFluidInTank(int t) { return t == 0 ? steamIn.getFluid() : exhaustOut.getFluid(); }
        @Override public int getTankCapacity(int t) { return 32000; }
        @Override public boolean isFluidValid(int t, FluidStack s) { return t == 0 && isValidSteam(s); }
        @Override public int fill(FluidStack r, FluidAction a) { return steamIn.fill(r, a); }
        @Override public FluidStack drain(FluidStack r, FluidAction a) { return exhaustOut.drain(r, a); }
        @Override public FluidStack drain(int m, FluidAction a) { return exhaustOut.drain(m, a); }
    };

    public final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> steamIn.getFluidAmount();
                case 1 -> exhaustOut.getFluidAmount();
                case 2 -> energy.getEnergyStored() / 100; // scaled by 100 to fit 16-bit sync cleanly
                case 3 -> energy.getMaxEnergyStored() / 100;
                case 4 -> lastFePerTick;
                default -> 0;
            };
        }

        @Override public void set(int index, int value) {}
        @Override public int getCount() { return 5; }
    };

    public SteamTurbineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STEAM_TURBINE.get(), pos, state);
    }

    public static boolean isValidSteam(FluidStack stack) {
        if (stack.isEmpty()) return false;
        Fluid f = stack.getFluid();
        return f.isSame(ModFluids.HP_STEAM_SOURCE.get())
                || f.isSame(ModFluids.SUPERHEATED_STEAM_SOURCE.get())
                || f.builtInRegistryHolder().is(STEAM_TAG);
    }

    public IEnergyStorage getEnergy() { return energy; }
    public IFluidHandler getFluidHandler() { return fluidHandler; }

    public void tickServer(ServerLevel level) {
        lastFePerTick = 0;
        if (!steamIn.isEmpty() && energy.getEnergyStored() < energy.getMaxEnergyStored()) {
            FluidStack fluid = steamIn.getFluid();
            int consume = Math.min(fluid.getAmount(), 120);
            int fePerMb = fluid.getFluid().isSame(ModFluids.SUPERHEATED_STEAM_SOURCE.get()) ? 620
                    : (fluid.getFluid().isSame(ModFluids.HP_STEAM_SOURCE.get()) ? 280 : 160);
            double mult = FissionworksConfig.TURBINE_FE_MULTIPLIER.get();
            int generated = (int) Math.round(consume * fePerMb * mult);

            FluidStack exhaust = new FluidStack(ModFluids.EXHAUST_STEAM_SOURCE.get(), consume);
            if (exhaustOut.fill(exhaust, IFluidHandler.FluidAction.SIMULATE) == consume) {
                steamIn.drain(consume, IFluidHandler.FluidAction.EXECUTE);
                exhaustOut.fill(exhaust, IFluidHandler.FluidAction.EXECUTE);
                // Directly add generated FE
                int free = energy.getMaxEnergyStored() - energy.getEnergyStored();
                int added = Math.min(free, generated);
                // EnergyStorage doesn't allow receive when maxReceive=0, so update via internal helper
                addInternalEnergy(added);
                lastFePerTick = added;
                if (added > 0 && level.getGameTime() % 40 == 0) {
                    level.playSound(null, worldPosition, ModSounds.TURBINE_HUM.get(), SoundSource.BLOCKS, 0.45f, 1.0f);
                }
            }
        }

        // Auto-push FE to adjacent cables / machines / GTCEu Energy Converters
        if (energy.getEnergyStored() > 0) {
            for (Direction dir : Direction.values()) {
                if (energy.getEnergyStored() <= 0) break;
                IEnergyStorage neighbor = level.getCapability(Capabilities.EnergyStorage.BLOCK, worldPosition.relative(dir), dir.getOpposite());
                if (neighbor != null && neighbor.canReceive()) {
                    int maxSend = energy.extractEnergy(65_536, true);
                    int accepted = neighbor.receiveEnergy(maxSend, false);
                    if (accepted > 0) {
                        energy.extractEnergy(accepted, false);
                    }
                }
            }
        }

        // Auto-push Exhaust Steam to adjacent Cooling Towers / pipes
        if (!exhaustOut.isEmpty()) {
            for (Direction dir : Direction.values()) {
                if (exhaustOut.isEmpty()) break;
                BlockPos target = worldPosition.relative(dir);
                IFluidHandler neighbor = level.getCapability(Capabilities.FluidHandler.BLOCK, target, dir.getOpposite());
                if (neighbor != null && !(level.getBlockEntity(target) instanceof SteamTurbineBlockEntity)) {
                    FluidStack sim = exhaustOut.drain(1000, IFluidHandler.FluidAction.SIMULATE);
                    if (!sim.isEmpty()) {
                        int filled = neighbor.fill(sim, IFluidHandler.FluidAction.EXECUTE);
                        if (filled > 0) exhaustOut.drain(filled, IFluidHandler.FluidAction.EXECUTE);
                    }
                }
            }
        }
    }

    private void addInternalEnergy(int amount) {
        if (amount <= 0) return;
        CompoundTag tmp = new CompoundTag();
        int next = Math.min(energy.getMaxEnergyStored(), energy.getEnergyStored() + amount);
        energy.deserializeNBT(level.registryAccess(), net.minecraft.nbt.IntTag.valueOf(next));
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Steam", steamIn.writeToNBT(registries, new CompoundTag()));
        tag.put("Exh", exhaustOut.writeToNBT(registries, new CompoundTag()));
        tag.putInt("FE", energy.getEnergyStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Steam")) steamIn.readFromNBT(registries, tag.getCompound("Steam"));
        if (tag.contains("Exh")) exhaustOut.readFromNBT(registries, tag.getCompound("Exh"));
        energy.deserializeNBT(registries, net.minecraft.nbt.IntTag.valueOf(tag.getInt("FE")));
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.fissionworks.steam_turbine");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new SteamTurbineMenu(id, inv, this, this.dataAccess);
    }
}
