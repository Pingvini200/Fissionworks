package com.pingvini200.fissionworks.machine;

import com.pingvini200.fissionworks.registry.ModBlockEntities;
import com.pingvini200.fissionworks.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Hyperbolic Cooling Tower:
 * Condenses Exhaust Steam (8 mB -> 1 mB Water) back into distilled Water for closed-loop RBMK cooling,
 * emitting rising white steam plumes into the sky!
 */
public class CoolingTowerBlockEntity extends BlockEntity {
    private final FluidTank exhaustIn = new FluidTank(32000, fs -> fs.getFluid().isSame(ModFluids.EXHAUST_STEAM_SOURCE.get())) {
        @Override protected void onContentsChanged() { setChanged(); }
    };

    private final FluidTank waterOut = new FluidTank(32000) {
        @Override protected void onContentsChanged() { setChanged(); }
    };

    private final IFluidHandler fluidHandler = new IFluidHandler() {
        @Override public int getTanks() { return 2; }
        @Override public FluidStack getFluidInTank(int t) { return t == 0 ? exhaustIn.getFluid() : waterOut.getFluid(); }
        @Override public int getTankCapacity(int t) { return 32000; }
        @Override public boolean isFluidValid(int t, FluidStack s) { return t == 0 && exhaustIn.isFluidValid(s); }
        @Override public int fill(FluidStack r, FluidAction a) { return exhaustIn.fill(r, a); }
        @Override public FluidStack drain(FluidStack r, FluidAction a) { return waterOut.drain(r, a); }
        @Override public FluidStack drain(int m, FluidAction a) { return waterOut.drain(m, a); }
    };

    public CoolingTowerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COOLING_TOWER.get(), pos, state);
    }

    public IFluidHandler getFluidHandler() { return fluidHandler; }
    public FluidTank getExhaustIn() { return exhaustIn; }
    public FluidTank getWaterOut() { return waterOut; }

    public void tickServer(ServerLevel level) {
        if (exhaustIn.getFluidAmount() >= 8) {
            int waterMade = Math.min(exhaustIn.getFluidAmount() / 8, 50);
            int filled = waterOut.fill(new FluidStack(Fluids.WATER, waterMade), IFluidHandler.FluidAction.EXECUTE);
            if (filled > 0) {
                exhaustIn.drain(filled * 8, IFluidHandler.FluidAction.EXECUTE);
                if (level.getGameTime() % 4 == 0) {
                    level.sendParticles(ParticleTypes.CLOUD,
                            worldPosition.getX() + 0.5, worldPosition.getY() + 1.2, worldPosition.getZ() + 0.5,
                            2, 0.25, 0.1, 0.25, 0.06);
                }
            }
        }

        // Auto-push condensed water back into adjacent RBMK Boilers or fluid pipes
        if (!waterOut.isEmpty()) {
            for (Direction dir : Direction.values()) {
                if (waterOut.isEmpty()) break;
                BlockPos target = worldPosition.relative(dir);
                IFluidHandler neighbor = level.getCapability(Capabilities.FluidHandler.BLOCK, target, dir.getOpposite());
                if (neighbor != null && !(level.getBlockEntity(target) instanceof CoolingTowerBlockEntity)) {
                    FluidStack sim = waterOut.drain(500, IFluidHandler.FluidAction.SIMULATE);
                    if (!sim.isEmpty()) {
                        int filled = neighbor.fill(sim, IFluidHandler.FluidAction.EXECUTE);
                        if (filled > 0) waterOut.drain(filled, IFluidHandler.FluidAction.EXECUTE);
                    }
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Exh", exhaustIn.writeToNBT(registries, new CompoundTag()));
        tag.put("Water", waterOut.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Exh")) exhaustIn.readFromNBT(registries, tag.getCompound("Exh"));
        if (tag.contains("Water")) waterOut.readFromNBT(registries, tag.getCompound("Water"));
    }
}
