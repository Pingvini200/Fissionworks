package com.pingvini200.fissionworks.machine;

import com.pingvini200.fissionworks.radiation.ChunkRadiationData;
import com.pingvini200.fissionworks.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Powered Radiation Scrubber / Decontaminator:
 * Consumes FE to actively scrub ambient radiation in a 3x3 chunk radius around the machine.
 */
public class DecontaminatorBlockEntity extends BlockEntity {
    private static final int FE_PER_SECOND = 2000;
    private final EnergyStorage energy = new EnergyStorage(64000, 1000, 0);

    public DecontaminatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DECONTAMINATOR.get(), pos, state);
    }

    public IEnergyStorage getEnergy() {
        return energy;
    }

    public void tickServer(ServerLevel level) {
        if (level.getGameTime() % 20 != 0) return;
        if (energy.getEnergyStored() < FE_PER_SECOND) return;

        ChunkRadiationData data = ChunkRadiationData.get(level);
        ChunkPos center = level.getChunkAt(worldPosition).getPos();
        float totalRemoved = 0.0f;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                totalRemoved += data.scrubRadiation(new ChunkPos(center.x + dx, center.z + dz), 2.5f);
            }
        }
        if (totalRemoved > 0.0f) {
            energy.extractEnergy(FE_PER_SECOND, false);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    worldPosition.getX() + 0.5, worldPosition.getY() + 1.1, worldPosition.getZ() + 0.5,
                    4, 0.3, 0.2, 0.3, 0.02);
            setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("FE", energy.getEnergyStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy.receiveEnergy(tag.getInt("FE"), false);
    }
}
