package com.pingvini200.fissionworks.rbmk;

import com.pingvini200.fissionworks.config.FissionworksConfig;
import com.pingvini200.fissionworks.radiation.ChunkRadiationData;
import com.pingvini200.fissionworks.registry.ModBlocks;
import com.pingvini200.fissionworks.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Base BlockEntity for all HBM-style modular RBMK columns:
 * - Stackable 1..5 blocks vertically (top segment is Master Head; height scales power, steam & thermal mass!).
 * - Supports removable Shield Lids (0=Open, 1=Lead/Concrete Shield Lid, 2=Lead-Glass Lid).
 * - Conductive heat diffusion, neutron flux reception, passive cooling, and HBM-grade Corium crater meltdowns!
 */
public abstract class RBMKColumnBlockEntity extends BlockEntity {
    public static final float AMBIENT_TEMP = 20.0f;
    public static final float MELTDOWN_TEMP = 1500.0f;
    public static final int MAX_COLUMN_HEIGHT = 5;
    public static final Direction[] HORIZONTAL = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

    protected float temperature = AMBIENT_TEMP;
    protected float pendingFastFlux = 0.0f;
    protected float pendingThermalFlux = 0.0f;
    protected float lastFastFlux = 0.0f;
    protected float lastThermalFlux = 0.0f;
    protected int columnHeight = 1;
    protected boolean isColumnHead = true;

    public RBMKColumnBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public abstract String getColumnTag();

    /**
     * Numeric column type code for RBMK Console 7x7 heatmap:
     * 1=Fuel, 2=Moderator, 3=Control Rod, 4=Reflector, 5=Boiler, 6=Absorber,
     * 7=Outgasser, 8=Cryo Cooler, 9=Auto Control Rod
     */
    public abstract int getColumnTypeId();

    public float getTemperature() {
        return temperature;
    }

    public int getColumnHeight() {
        return columnHeight;
    }

    public boolean isColumnHead() {
        return isColumnHead;
    }

    /** Power & throughput scaling factor for tall stacked HBM columns (1.0x at height 1 up to 3.6x at height 5!). */
    public float getHeightScale() {
        return 1.0f + (Math.max(1, columnHeight) - 1) * 0.65f;
    }

    /** Returns 0 = Open, 1 = Concrete/Lead Shield Lid, 2 = Lead-Glass Viewing Lid. */
    public int getLidType() {
        BlockState st = getBlockState();
        return st.hasProperty(RBMKColumnBlock.LID) ? st.getValue(RBMKColumnBlock.LID) : 0;
    }

    public void addHeat(float delta) {
        // Taller columns have greater thermal inertia (smoother temperature ramp)
        float inertia = 1.0f + (Math.max(1, columnHeight) - 1) * 0.35f;
        this.temperature = Math.max(AMBIENT_TEMP, this.temperature + (delta / inertia));
    }

    public void receiveNeutrons(float fast, float thermal) {
        this.pendingFastFlux += Math.max(0.0f, fast);
        this.pendingThermalFlux += Math.max(0.0f, thermal);
    }

    public float getLastFastFlux() {
        return lastFastFlux;
    }

    public float getLastThermalFlux() {
        return lastThermalFlux;
    }

    public float getLastTotalFlux() {
        return lastFastFlux + lastThermalFlux;
    }

    public void tickServer(ServerLevel level) {
        // Re-evaluate vertical column stack every 10 ticks
        if (level.getGameTime() % 10 == 0) {
            refreshColumnStack(level);
        }

        // Lower stacked shaft segments mirror temperature from the column head and skip duplicate ticking
        if (!isColumnHead) {
            if (level.getBlockEntity(worldPosition.above()) instanceof RBMKColumnBlockEntity above) {
                this.temperature = above.temperature;
            }
            return;
        }

        // Latch incoming neutron flux from last tick
        this.lastFastFlux = this.pendingFastFlux;
        this.lastThermalFlux = this.pendingThermalFlux;
        this.pendingFastFlux = 0.0f;
        this.pendingThermalFlux = 0.0f;

        // Column-specific behavior (fission, boiling, outgassing, cryo cooling, auto-rod, etc.)
        tickColumn(level);

        // Conductive heat transfer with adjacent horizontal RBMK column heads (tolerates +/-1 Y offset cleanly)
        equalizeHeatWithNeighbors(level);

        // Passive radiative / ambient air cooling (gentle so active water boilers/coolers are required!)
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

    private void refreshColumnStack(ServerLevel level) {
        BlockState self = getBlockState();
        boolean sameAbove = level.getBlockState(worldPosition.above()).is(self.getBlock());
        this.isColumnHead = !sameAbove;

        if (self.hasProperty(RBMKColumnBlock.STACKED) && self.getValue(RBMKColumnBlock.STACKED) != sameAbove) {
            level.setBlock(worldPosition, self.setValue(RBMKColumnBlock.STACKED, sameAbove)
                    .setValue(RBMKColumnBlock.LID, sameAbove ? 0 : self.getValue(RBMKColumnBlock.LID)), 3);
        }

        if (isColumnHead) {
            int h = 1;
            while (h < MAX_COLUMN_HEIGHT && level.getBlockState(worldPosition.below(h)).is(self.getBlock())) {
                h++;
            }
            this.columnHeight = h;
        } else {
            this.columnHeight = 1;
        }
    }

    protected float getMeltdownTemperature() {
        return MELTDOWN_TEMP;
    }

    protected void tickColumn(ServerLevel level) {
        // Overridden by specialized HBM columns
    }

    private void equalizeHeatWithNeighbors(ServerLevel level) {
        float conductance = 0.16f;
        for (Direction dir : HORIZONTAL) {
            BlockEntity neighbor = level.getBlockEntity(worldPosition.relative(dir));
            if (neighbor instanceof RBMKColumnBlockEntity other && other.isColumnHead) {
                float diff = this.temperature - other.temperature;
                if (diff > 0.25f) {
                    float transfer = diff * conductance;
                    this.temperature -= transfer;
                    other.temperature += transfer;
                }
            }
        }
    }

    /**
     * HBM-grade Catastrophic RBMK Meltdown:
     * Blasts a radioactive crater, flings glowing Corium slag blocks around the core,
     * sends a towering Chernobyl ash/lava plume, sounds emergency siren, and irradiates a 3x3 chunk Exclusion Zone!
     */
    protected void triggerMeltdown(ServerLevel level) {
        BlockPos pos = this.worldPosition;
        for (ServerPlayer player : level.players()) {
            if (player.blockPosition().distSqr(pos) < 160 * 160) {
                player.displayClientMessage(Component.translatable("message.fissionworks.rbmk.meltdown",
                        pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), false);
            }
        }

        level.playSound(null, pos, ModSounds.MELTDOWN_SIREN.get(), SoundSource.BLOCKS, 2.0f, 0.7f);

        // 3x3 Chunk Exclusion Zone radiation fallout!
        ChunkRadiationData rad = ChunkRadiationData.get(level);
        ChunkPos centerChunk = level.getChunkAt(pos).getPos();
        for (int cx = -1; cx <= 1; cx++) {
            for (int cz = -1; cz <= 1; cz++) {
                float dose = (cx == 0 && cz == 0) ? 550.0f : 180.0f;
                rad.addRadiation(new ChunkPos(centerChunk.x + cx, centerChunk.z + cz), dose);
            }
        }

        // Trigger HBM-style thermal/steam core explosion (scaled slightly by column height!)
        float radius = FissionworksConfig.MELTDOWN_EXPLOSION_RADIUS.get().floatValue() * (1.0f + (columnHeight - 1) * 0.15f);
        level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                radius, true, Level.ExplosionInteraction.BLOCK);

        // Place glowing molten Corium at center & scatter Corium slag blocks around crater
        level.setBlock(pos, ModBlocks.CORIUM_BLOCK.get().defaultBlockState(), 3);
        var rng = level.getRandom();
        for (int i = 0; i < 6; i++) {
            int ox = rng.nextIntBetweenInclusive(-3, 3);
            int oy = rng.nextIntBetweenInclusive(-2, 1);
            int oz = rng.nextIntBetweenInclusive(-3, 3);
            BlockPos slagPos = pos.offset(ox, oy, oz);
            if (level.getBlockState(slagPos).isAir() && !level.getBlockState(slagPos.below()).isAir()) {
                level.setBlock(slagPos, ModBlocks.CORIUM_BLOCK.get().defaultBlockState(), 3);
            }
        }

        // Towering Chernobyl smoke & ember plume
        for (int y = 0; y < 14; y++) {
            level.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE,
                    pos.getX() + 0.5, pos.getY() + 1.0 + y * 0.9, pos.getZ() + 0.5,
                    4, 0.5 + y * 0.12, 0.3, 0.5 + y * 0.12, 0.04);
        }
        level.sendParticles(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5,
                32, 1.8, 1.5, 1.8, 0.15);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("Temp", temperature);
        tag.putFloat("PFast", pendingFastFlux);
        tag.putFloat("PTherm", pendingThermalFlux);
        tag.putInt("ColH", columnHeight);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        temperature = Math.max(AMBIENT_TEMP, tag.getFloat("Temp"));
        pendingFastFlux = tag.getFloat("PFast");
        pendingThermalFlux = tag.getFloat("PTherm");
        columnHeight = Math.max(1, Math.min(MAX_COLUMN_HEIGHT, tag.getInt("ColH")));
    }
}
