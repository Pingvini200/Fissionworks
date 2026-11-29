package com.pingvini200.fissionworks.rbmk;

import com.pingvini200.fissionworks.menu.RBMKBoilerMenu;
import com.pingvini200.fissionworks.registry.ModBlockEntities;
import com.pingvini200.fissionworks.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/**
 * RBMK Steam Boiler Channel:
 * Absorbs heat from adjacent fuel/moderator columns, boils Water into High-Pressure Steam (>100C)
 * or Superheated Steam (>550C), and auto-pushes steam to adjacent turbines/pipes (including GTCEu!).
 */
public class RBMKBoilerBlockEntity extends RBMKColumnBlockEntity implements MenuProvider {
    private final FluidTank waterTank = new FluidTank(16000, fs -> fs.getFluid().isSame(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private final FluidTank steamTank = new FluidTank(32000) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private final IFluidHandler combinedHandler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? waterTank.getFluid() : steamTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? waterTank.getCapacity() : steamTank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && waterTank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return waterTank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return steamTank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return steamTank.drain(maxDrain, action);
        }
    };

    public final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> Math.round(temperature * 10.0f);
                case 1 -> waterTank.getFluidAmount();
                case 2 -> steamTank.getFluidAmount();
                case 3 -> steamTank.getFluid().getFluid().isSame(ModFluids.SUPERHEATED_STEAM_SOURCE.get()) ? 1 : 0;
                default -> 0;
            };
        }

        @Override public void set(int index, int value) {}
        @Override public int getCount() { return 4; }
    };

    public RBMKBoilerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RBMK_BOILER.get(), pos, state);
    }

    @Override
    public String getColumnTag() {
        return "BOIL";
    }

    @Override
    public int getColumnTypeId() {
        return 5;
    }

    public FluidTank getWaterTank() {
        return waterTank;
    }

    public FluidTank getSteamTank() {
        return steamTank;
    }

    public IFluidHandler getFluidHandler() {
        return combinedHandler;
    }

    @Override
    protected void tickColumn(ServerLevel level) {
        if (this.temperature > 100.0f && waterTank.getFluidAmount() >= 5) {
            float hScale = getHeightScale();
            boolean superheated = this.temperature >= 550.0f;
            int waterUse = Math.min(waterTank.getFluidAmount(), Math.max(5, Math.round((this.temperature - 100.0f) * 0.14f * hScale)));
            int steamMult = this.temperature >= 800.0f ? 16 : (superheated ? 12 : 8);
            int steamOut = waterUse * steamMult;
            FluidStack produced = new FluidStack(
                    superheated ? ModFluids.SUPERHEATED_STEAM_SOURCE.get() : ModFluids.HP_STEAM_SOURCE.get(),
                    steamOut
            );

            // Switch steam type seamlessly if tank is empty or matches
            if (steamTank.isEmpty() || FluidStack.isSameFluidSameComponents(steamTank.getFluid(), produced)) {
                int filled = steamTank.fill(produced, IFluidHandler.FluidAction.EXECUTE);
                if (filled > 0) {
                    int actualWater = Math.max(1, (int) Math.ceil(filled / (double) steamMult));
                    waterTank.drain(actualWater, IFluidHandler.FluidAction.EXECUTE);
                    // Active evaporative cooling draws heat strongly out of the core!
                    float cool = actualWater * (superheated ? 1.55f : 1.0f);
                    this.temperature = Math.max(100.0f, this.temperature - cool);

                    // Visible rising steam wisps from active boiler pressure relief valve
                    if (level.getGameTime() % 6 == 0) {
                        level.sendParticles(ParticleTypes.CLOUD,
                                worldPosition.getX() + 0.5, worldPosition.getY() + 1.12, worldPosition.getZ() + 0.5,
                                superheated ? 2 : 1, 0.14, 0.04, 0.14, 0.03);
                    }
                }
            }
        }

        // Auto-push produced steam upward & sideways into turbines or pipes
        if (!steamTank.isEmpty()) {
            for (Direction dir : Direction.values()) {
                if (steamTank.isEmpty()) break;
                BlockPos target = worldPosition.relative(dir);
                IFluidHandler neighbor = level.getCapability(Capabilities.FluidHandler.BLOCK, target, dir.getOpposite());
                if (neighbor != null && !(level.getBlockEntity(target) instanceof RBMKBoilerBlockEntity)) {
                    FluidStack toPush = steamTank.drain(1000, IFluidHandler.FluidAction.SIMULATE);
                    if (!toPush.isEmpty()) {
                        int accepted = neighbor.fill(toPush, IFluidHandler.FluidAction.EXECUTE);
                        if (accepted > 0) {
                            steamTank.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
                        }
                    }
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Water", waterTank.writeToNBT(registries, new CompoundTag()));
        tag.put("Steam", steamTank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Water")) waterTank.readFromNBT(registries, tag.getCompound("Water"));
        if (tag.contains("Steam")) steamTank.readFromNBT(registries, tag.getCompound("Steam"));
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.fissionworks.rbmk_boiler");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new RBMKBoilerMenu(id, inv, this, this.dataAccess);
    }
}
