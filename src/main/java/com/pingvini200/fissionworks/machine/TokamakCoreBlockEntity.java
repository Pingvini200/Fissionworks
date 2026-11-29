package com.pingvini200.fissionworks.machine;

import com.pingvini200.fissionworks.config.FissionworksConfig;
import com.pingvini200.fissionworks.menu.TokamakCoreMenu;
import com.pingvini200.fissionworks.radiation.ChunkRadiationData;
import com.pingvini200.fissionworks.registry.ModBlockEntities;
import com.pingvini200.fissionworks.registry.ModBlocks;
import com.pingvini200.fissionworks.registry.ModFluids;
import com.pingvini200.fissionworks.registry.ModItems;
import com.pingvini200.fissionworks.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Endgame Tokamak Fusion Reactor Core (Tier 2):
 * - Multiblock requirement: a 5x5 horizontal ring of 16 Superconducting Magnet Coils (fusion_magnet)
 *   surrounding the Tokamak Core at radius 2 (x = +-2 or z = +-2 on the same Y plane).
 * - Accepts Deuterium (#c:deuterium) + Tritium (#c:tritium) -> 100,000 FE/t + Superheated Steam (slight neutron rad),
 *   OR Deuterium + Helium-3 (#c:helium_3) -> 220,000 FE/t aneutronic clean fusion!
 * - Also accepts Deuterium / Tritium / Helium-3 Capsules directly in item slots 0 & 1!
 */
public class TokamakCoreBlockEntity extends BlockEntity implements MenuProvider {
    public static final TagKey<Fluid> DEUTERIUM_TAG = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", "deuterium"));
    public static final TagKey<Fluid> TRITIUM_TAG = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", "tritium"));
    public static final TagKey<Fluid> HELIUM_3_TAG = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", "helium_3"));

    private static final int IGNITION_COST = 500_000;
    private static final int MAX_ENERGY = 20_000_000;

    private final ItemStackHandler items = new ItemStackHandler(2) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };

    private final FluidTank fuelA = new FluidTank(16000, fs -> fs.getFluid().isSame(ModFluids.DEUTERIUM_SOURCE.get()) || fs.getFluid().builtInRegistryHolder().is(DEUTERIUM_TAG)) {
        @Override protected void onContentsChanged() { setChanged(); }
    };

    private final FluidTank fuelB = new FluidTank(16000, fs ->
            fs.getFluid().isSame(ModFluids.TRITIUM_SOURCE.get()) || fs.getFluid().builtInRegistryHolder().is(TRITIUM_TAG)
                    || fs.getFluid().isSame(ModFluids.HELIUM_3_SOURCE.get()) || fs.getFluid().builtInRegistryHolder().is(HELIUM_3_TAG)) {
        @Override protected void onContentsChanged() { setChanged(); }
    };

    private final FluidTank steamOut = new FluidTank(32000) {
        @Override protected void onContentsChanged() { setChanged(); }
    };

    private final EnergyStorage energy = new EnergyStorage(MAX_ENERGY, 100_000, 500_000);

    private boolean structureValid = false;
    private int magnetCount = 0;
    private boolean ignited = false;
    private int plasmaTempMK = 0; // MegaKelvin (0..220 MK)
    private int lastFeOut = 0;

    private final IFluidHandler fluidHandler = new IFluidHandler() {
        @Override public int getTanks() { return 3; }
        @Override public FluidStack getFluidInTank(int t) { return t == 0 ? fuelA.getFluid() : (t == 1 ? fuelB.getFluid() : steamOut.getFluid()); }
        @Override public int getTankCapacity(int t) { return t == 2 ? 32000 : 16000; }
        @Override public boolean isFluidValid(int t, FluidStack s) { return (t == 0 && fuelA.isFluidValid(s)) || (t == 1 && fuelB.isFluidValid(s)); }
        @Override public int fill(FluidStack r, FluidAction a) {
            if (fuelA.isFluidValid(r)) return fuelA.fill(r, a);
            if (fuelB.isFluidValid(r)) return fuelB.fill(r, a);
            return 0;
        }
        @Override public FluidStack drain(FluidStack r, FluidAction a) { return steamOut.drain(r, a); }
        @Override public FluidStack drain(int m, FluidAction a) { return steamOut.drain(m, a); }
    };

    public final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> structureValid ? 1 : 0;
                case 1 -> magnetCount;
                case 2 -> ignited ? 1 : 0;
                case 3 -> plasmaTempMK;
                case 4 -> fuelA.getFluidAmount();
                case 5 -> fuelB.getFluidAmount();
                case 6 -> energy.getEnergyStored() / 1000; // kFE
                case 7 -> lastFeOut / 1000; // kFE/t
                default -> 0;
            };
        }

        @Override public void set(int index, int value) {}
        @Override public int getCount() { return 8; }
    };

    public TokamakCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TOKAMAK_CORE.get(), pos, state);
    }

    public ItemStackHandler getItems() { return items; }
    public IEnergyStorage getEnergy() { return energy; }
    public IFluidHandler getFluidHandler() { return fluidHandler; }

    public void toggleIgnition() {
        if (!structureValid) {
            ignited = false;
            return;
        }
        if (ignited) {
            ignited = false;
        } else if (energy.getEnergyStored() >= IGNITION_COST && fuelA.getFluidAmount() >= 50 && fuelB.getFluidAmount() >= 50) {
            energy.extractEnergy(IGNITION_COST, false);
            ignited = true;
            plasmaTempMK = Math.max(plasmaTempMK, 80);
            if (level != null) {
                level.playSound(null, worldPosition, ModSounds.TOKAMAK_IGNITE.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
            }
        }
        setChanged();
    }

    public void tickServer(ServerLevel level) {
        // Validate 5x5 Superconducting Magnet Ring every 20 ticks
        if (level.getGameTime() % 20 == 0) {
            int coils = 0;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) == 2 || Math.abs(dz) == 2) {
                        BlockState st = level.getBlockState(worldPosition.offset(dx, 0, dz));
                        if (st.is(ModBlocks.FUSION_MAGNET.get())) {
                            coils++;
                        }
                    }
                }
            }
            magnetCount = coils;
            structureValid = (coils == 16);
            if (!structureValid) {
                ignited = false;
            }
        }

        // Convert capsules placed in slots 0 & 1 directly into internal fusion gas tanks
        consumeCapsules();

        lastFeOut = 0;
        if (ignited && structureValid) {
            if (fuelA.getFluidAmount() >= 10 && fuelB.getFluidAmount() >= 10) {
                boolean isHe3 = fuelB.getFluid().getFluid().isSame(ModFluids.HELIUM_3_SOURCE.get())
                        || fuelB.getFluid().getFluid().builtInRegistryHolder().is(HELIUM_3_TAG);
                fuelA.drain(10, IFluidHandler.FluidAction.EXECUTE);
                fuelB.drain(10, IFluidHandler.FluidAction.EXECUTE);

                int targetMK = isHe3 ? 210 : 150;
                if (plasmaTempMK < targetMK) plasmaTempMK = Math.min(targetMK, plasmaTempMK + 2);
                else if (plasmaTempMK > targetMK) plasmaTempMK--;

                double mult = FissionworksConfig.TURBINE_FE_MULTIPLIER.get();
                int generated = (int) Math.round((isHe3 ? 220_000 : 100_000) * mult);
                addInternalEnergy(generated);
                lastFeOut = generated;

                // Bonus Superheated Steam for external GTCEu / Fissionworks turbines
                steamOut.fill(new FluidStack(ModFluids.SUPERHEATED_STEAM_SOURCE.get(), isHe3 ? 400 : 250), IFluidHandler.FluidAction.EXECUTE);

                // D-T fusion emits minor fast neutron radiation unless He-3 aneutronic mode is used
                if (!isHe3 && level.getGameTime() % 40 == 0 && FissionworksConfig.ENABLE_RADIATION.get()) {
                    ChunkRadiationData.get(level).addRadiation(level.getChunkAt(worldPosition).getPos(), 0.4f);
                }

                // Luminous star-plasma torus particles + magnetic hum along the ring!
                if (level.getGameTime() % 60 == 0) {
                    level.playSound(null, worldPosition, ModSounds.TOKAMAK_HUM.get(), SoundSource.BLOCKS, 0.55f, 1.0f);
                }
                if (level.getGameTime() % 3 == 0) {
                    double angle = (level.getGameTime() * 0.45) % (Math.PI * 2);
                    double px = worldPosition.getX() + 0.5 + Math.cos(angle) * 1.4;
                    double pz = worldPosition.getZ() + 0.5 + Math.sin(angle) * 1.4;
                    level.sendParticles(isHe3 ? ParticleTypes.END_ROD : ParticleTypes.ELECTRIC_SPARK,
                            px, worldPosition.getY() + 1.15, pz, 2, 0.08, 0.08, 0.08, 0.02);
                }
            } else {
                ignited = false;
            }
        } else if (plasmaTempMK > 0) {
            plasmaTempMK = Math.max(0, plasmaTempMK - 3);
        }

        // Auto-push FE to adjacent cables / machines
        if (energy.getEnergyStored() > 0) {
            for (Direction dir : Direction.values()) {
                if (energy.getEnergyStored() <= 0) break;
                IEnergyStorage neighbor = level.getCapability(Capabilities.EnergyStorage.BLOCK, worldPosition.relative(dir), dir.getOpposite());
                if (neighbor != null && neighbor.canReceive()) {
                    int maxSend = energy.extractEnergy(500_000, true);
                    int accepted = neighbor.receiveEnergy(maxSend, false);
                    if (accepted > 0) energy.extractEnergy(accepted, false);
                }
            }
        }

        // Auto-push Superheated Steam
        if (!steamOut.isEmpty()) {
            for (Direction dir : Direction.values()) {
                if (steamOut.isEmpty()) break;
                BlockPos target = worldPosition.relative(dir);
                IFluidHandler neighbor = level.getCapability(Capabilities.FluidHandler.BLOCK, target, dir.getOpposite());
                if (neighbor != null && !(level.getBlockEntity(target) instanceof TokamakCoreBlockEntity)) {
                    FluidStack sim = steamOut.drain(1000, IFluidHandler.FluidAction.SIMULATE);
                    if (!sim.isEmpty()) {
                        int filled = neighbor.fill(sim, IFluidHandler.FluidAction.EXECUTE);
                        if (filled > 0) steamOut.drain(filled, IFluidHandler.FluidAction.EXECUTE);
                    }
                }
            }
        }
    }

    private void consumeCapsules() {
        ItemStack s0 = items.getStackInSlot(0);
        if (s0.is(ModItems.DEUTERIUM_CAPSULE.get()) && fuelA.fill(new FluidStack(ModFluids.DEUTERIUM_SOURCE.get(), 1000), IFluidHandler.FluidAction.SIMULATE) == 1000) {
            fuelA.fill(new FluidStack(ModFluids.DEUTERIUM_SOURCE.get(), 1000), IFluidHandler.FluidAction.EXECUTE);
            s0.shrink(1);
        }
        ItemStack s1 = items.getStackInSlot(1);
        if (s1.is(ModItems.TRITIUM_CAPSULE.get()) && fuelB.fill(new FluidStack(ModFluids.TRITIUM_SOURCE.get(), 1000), IFluidHandler.FluidAction.SIMULATE) == 1000) {
            fuelB.fill(new FluidStack(ModFluids.TRITIUM_SOURCE.get(), 1000), IFluidHandler.FluidAction.EXECUTE);
            s1.shrink(1);
        } else if (s1.is(ModItems.HELIUM_3_CAPSULE.get()) && fuelB.fill(new FluidStack(ModFluids.HELIUM_3_SOURCE.get(), 1000), IFluidHandler.FluidAction.SIMULATE) == 1000) {
            fuelB.fill(new FluidStack(ModFluids.HELIUM_3_SOURCE.get(), 1000), IFluidHandler.FluidAction.EXECUTE);
            s1.shrink(1);
        }
    }

    private void addInternalEnergy(int amount) {
        if (amount <= 0 || level == null) return;
        int next = Math.min(MAX_ENERGY, energy.getEnergyStored() + amount);
        energy.deserializeNBT(level.registryAccess(), IntTag.valueOf(next));
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inv", items.serializeNBT(registries));
        tag.put("FuelA", fuelA.writeToNBT(registries, new CompoundTag()));
        tag.put("FuelB", fuelB.writeToNBT(registries, new CompoundTag()));
        tag.put("Steam", steamOut.writeToNBT(registries, new CompoundTag()));
        tag.putInt("FE", energy.getEnergyStored());
        tag.putBoolean("Ign", ignited);
        tag.putInt("MK", plasmaTempMK);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inv")) items.deserializeNBT(registries, tag.getCompound("Inv"));
        if (tag.contains("FuelA")) fuelA.readFromNBT(registries, tag.getCompound("FuelA"));
        if (tag.contains("FuelB")) fuelB.readFromNBT(registries, tag.getCompound("FuelB"));
        if (tag.contains("Steam")) steamOut.readFromNBT(registries, tag.getCompound("Steam"));
        energy.deserializeNBT(registries, IntTag.valueOf(tag.getInt("FE")));
        ignited = tag.getBoolean("Ign");
        plasmaTempMK = tag.getInt("MK");
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.fissionworks.tokamak_core");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new TokamakCoreMenu(id, inv, this.worldPosition, this, this.dataAccess);
    }
}
