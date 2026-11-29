package com.pingvini200.fissionworks.rbmk;

import com.pingvini200.fissionworks.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * HBM RBMK Active Cryo / Emergency Cooler Column:
 * Consumes Water to rapidly strip extreme heat from itself & neighboring columns,
 * enabling safe high-flux HEU / MOX / Pu-239 reactor operation!
 */
public class RBMKCoolerBlockEntity extends RBMKColumnBlockEntity {
    private final FluidTank coolantTank = new FluidTank(16000, fs -> fs.getFluid().isSame(Fluids.WATER)) {
        @Override protected void onContentsChanged() { setChanged(); }
    };

    public RBMKCoolerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RBMK_COOLER.get(), pos, state);
    }

    @Override public String getColumnTag() { return "COOL"; }
    @Override public int getColumnTypeId() { return 8; }
    public FluidTank getCoolantTank() { return coolantTank; }
    public IFluidHandler getFluidHandler() { return coolantTank; }

    @Override
    protected void tickColumn(ServerLevel level) {
        if (coolantTank.getFluidAmount() < 4) return;

        float scale = getHeightScale();
        boolean cooledAny = false;

        // Strip heat aggressively from self + 4 orthogonal neighboring columns
        if (this.temperature > 45.0f) {
            float drop = Math.min(this.temperature - 40.0f, 10.0f * scale);
            this.temperature -= drop;
            cooledAny = true;
        }
        for (Direction dir : HORIZONTAL) {
            BlockEntity neighbor = level.getBlockEntity(worldPosition.relative(dir));
            if (neighbor instanceof RBMKColumnBlockEntity other && other.isColumnHead && other.temperature > 60.0f) {
                float drop = Math.min(other.temperature - 50.0f, 6.5f * scale);
                other.temperature -= drop;
                cooledAny = true;
            }
        }

        if (cooledAny) {
            coolantTank.drain(Math.min(coolantTank.getFluidAmount(), Math.round(4 * scale)), IFluidHandler.FluidAction.EXECUTE);
            if (level.getGameTime() % 5 == 0) {
                level.sendParticles(ParticleTypes.SNOWFLAKE,
                        worldPosition.getX() + 0.5, worldPosition.getY() + 1.12, worldPosition.getZ() + 0.5,
                        2, 0.2, 0.08, 0.2, 0.02);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Coolant", coolantTank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Coolant")) coolantTank.readFromNBT(registries, tag.getCompound("Coolant"));
    }
}
