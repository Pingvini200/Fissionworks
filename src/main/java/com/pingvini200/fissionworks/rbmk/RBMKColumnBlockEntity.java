package com.pingvini200.fissionworks.rbmk;

import com.pingvini200.fissionworks.config.FissionworksConfig;
import com.pingvini200.fissionworks.radiation.ChunkRadiationData;
import com.pingvini200.fissionworks.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Base BlockEntity for all modular HBM-inspired RBMK columns.
 * Handles conductive heat diffusion, neutron flux reception, ambient cooling, and meltdown logic.
 */
public abstract class RBMKColumnBlockEntity extends BlockEntity {
    public static final float AMBIENT_TEMP = 20.0f;
    public static final float MELTDOWN_TEMP = 1500.0f;
    public static final Direction[] HORIZONTAL = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

    protected float temperature = AMBIENT_TEMP;
    protected float pendingFastFlux = 0.0f;
    protected float pendingThermalFlux = 0.0f;
    protected float lastFastFlux = 0.0f;
    protected float lastThermalFlux = 0.0f;

    public RBMKColumnBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public abstract String getColumnTag();

    /** Numeric column type code for RBMK Console 2D map rendering. */
    public abstract int getColumnTypeId();

    public float getTemperature() {
        return temperature;
    }

    public void addHeat(float delta) {
        this.temperature = Math.max(AMBIENT_TEMP, this.temperature + delta);
    }

    public void receiveNeutrons(float fast, float thermal) {
        this.pendingFastFlux += Math.max(0.0f, fast);
        this.pendingThermalFlux += Math.max(0.0f, thermal);
    }

    public float getLastTotalFlux() {
        return lastFastFlux + lastThermalFlux;
    }

    public void tickServer(ServerLevel level) {
        // Latch incoming neutron flux from last tick
        this.lastFastFlux = this.pendingFastFlux;
        this.lastThermalFlux = this.pendingThermalFlux;
        this.pendingFastFlux = 0.0f;
        this.pendingThermalFlux = 0.0f;

        // Column-specific behavior (fission, boiling, etc.)
        tickColumn(level);

        // Conductive heat transfer with adjacent horizontal RBMK columns
        equalizeHeatWithNeighbors(level);

        // Passive radiative / ambient air cooling (gentle so active water boilers are truly required!)
        if (this.temperature > AMBIENT_TEMP) {
            float diff = this.temperature - AMBIENT_TEMP;
            this.temperature = Math.max(AMBIENT_TEMP, this.temperature - (diff * 0.0012f + 0.015f));
        }

        // Check catastrophic meltdown
        if (this.temperature >= getMeltdownTemperature() && FissionworksConfig.ENABLE_MELTDOWNS.get()) {
            triggerMeltdown(level);
            return;
        }

        if (level.getGameTime() % 10 == 0) {
            setChanged();
        }
    }

    protected float getMeltdownTemperature() {
        return MELTDOWN_TEMP;
    }

    protected void tickColumn(ServerLevel level) {
        // Overridden by Fuel Rod & Boiler columns
    }

    private void equalizeHeatWithNeighbors(ServerLevel level) {
        float conductance = 0.16f;
        for (Direction dir : HORIZONTAL) {
            BlockEntity neighbor = level.getBlockEntity(worldPosition.relative(dir));
            if (neighbor instanceof RBMKColumnBlockEntity other) {
                float diff = this.temperature - other.temperature;
                if (diff > 0.25f) {
                    float transfer = diff * conductance;
                    this.temperature -= transfer;
                    other.temperature += transfer;
                }
            }
        }
    }

    protected void triggerMeltdown(ServerLevel level) {
        BlockPos pos = this.worldPosition;
        // Broadcast emergency warning to players within 128 blocks
        for (ServerPlayer player : level.players()) {
            if (player.blockPosition().distSqr(pos) < 128 * 128) {
                player.displayClientMessage(Component.translatable("message.fissionworks.rbmk.meltdown",
                        pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), false);
            }
        }

        // Massive radiation release into surrounding chunks
        ChunkRadiationData rad = ChunkRadiationData.get(level);
        rad.addRadiation(level.getChunkAt(pos).getPos(), 450.0f);

        // Replace melted core block with glowing Corium
        level.setBlock(pos, ModBlocks.CORIUM_BLOCK.get().defaultBlockState(), 3);

        // Trigger HBM-style steam/thermal explosion
        float radius = FissionworksConfig.MELTDOWN_EXPLOSION_RADIUS.get().floatValue();
        level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                radius, true, Level.ExplosionInteraction.BLOCK);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("Temp", temperature);
        tag.putFloat("PFast", pendingFastFlux);
        tag.putFloat("PTherm", pendingThermalFlux);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        temperature = Math.max(AMBIENT_TEMP, tag.getFloat("Temp"));
        pendingFastFlux = tag.getFloat("PFast");
        pendingThermalFlux = tag.getFloat("PTherm");
    }
}
