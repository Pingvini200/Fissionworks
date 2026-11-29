package com.pingvini200.fissionworks.rbmk;

import com.pingvini200.fissionworks.menu.RBMKConsoleMenu;
import com.pingvini200.fissionworks.registry.ModBlockEntities;
import com.pingvini200.fissionworks.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * RBMK Control Console:
 * Links to a 7x7 RBMK core area centered on coreAnchor, displays live 2D heatmap & flux telemetry,
 * provides batch control rod withdrawal/insertion, and the iconic red AZ-5 (SCRAM) emergency button!
 */
public class RBMKConsoleBlockEntity extends BlockEntity implements MenuProvider {
    public static final int GRID_SIZE = 7;
    public static final int GRID_HALF = GRID_SIZE / 2;
    public static final int CELLS = GRID_SIZE * GRID_SIZE; // 49 cells

    @Nullable
    private BlockPos coreAnchor;

    /**
     * Packed ContainerData synced to the Console Screen:
     * 0..48   : column type (0=empty, 1=fuel, 2=mod, 3=ctrl, 4=refl, 5=boiler, 6=abs)
     * 49..97  : cell temperature in °C (int)
     * 98      : max temperature °C
     * 99      : total neutron flux * 10
     * 100     : average control rod insertion % (0..100)
     * 101     : total active fuel rods
     */
    public final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            if (level == null) return 0;
            BlockPos center = resolveAnchor();
            if (center == null) return 0;

            if (index < CELLS) {
                RBMKColumnBlockEntity col = getColumnAtCell(center, index);
                return col != null ? col.getColumnTypeId() : 0;
            }
            if (index < CELLS * 2) {
                RBMKColumnBlockEntity col = getColumnAtCell(center, index - CELLS);
                return col != null ? Math.round(col.getTemperature()) : 0;
            }
            return switch (index) {
                case 98 -> computeMaxTemp(center);
                case 99 -> computeTotalFluxTen(center);
                case 100 -> computeAvgRodPercent(center);
                case 101 -> computeFuelCount(center);
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return 102;
        }
    };

    public RBMKConsoleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RBMK_CONSOLE.get(), pos, state);
    }

    public void setCoreAnchor(BlockPos anchor) {
        this.coreAnchor = anchor.immutable();
        setChanged();
    }

    @Nullable
    public BlockPos resolveAnchor() {
        if (coreAnchor != null) return coreAnchor;
        if (level == null) return null;
        // Auto-discover all nearby RBMK columns within 8 blocks and center the 7x7 heatmap on their bounding box!
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
        boolean found = false;
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                BlockPos p = worldPosition.offset(dx, 0, dz);
                if (level.getBlockEntity(p) instanceof RBMKColumnBlockEntity) {
                    if (dx < minX) minX = dx;
                    if (dx > maxX) maxX = dx;
                    if (dz < minZ) minZ = dz;
                    if (dz > maxZ) maxZ = dz;
                    found = true;
                }
            }
        }
        if (!found) return null;
        return worldPosition.offset((minX + maxX) / 2, 0, (minZ + maxZ) / 2);
    }

    @Nullable
    private RBMKColumnBlockEntity getColumnAtCell(BlockPos center, int cellIndex) {
        if (level == null) return null;
        int gx = (cellIndex % GRID_SIZE) - GRID_HALF;
        int gz = (cellIndex / GRID_SIZE) - GRID_HALF;
        BlockEntity be = level.getBlockEntity(center.offset(gx, 0, gz));
        return be instanceof RBMKColumnBlockEntity col ? col : null;
    }

    private List<RBMKControlRodBlockEntity> getAllControlRods() {
        List<RBMKControlRodBlockEntity> list = new ArrayList<>();
        BlockPos center = resolveAnchor();
        if (center == null || level == null) return list;
        for (int i = 0; i < CELLS; i++) {
            RBMKColumnBlockEntity col = getColumnAtCell(center, i);
            if (col instanceof RBMKControlRodBlockEntity ctrl) {
                list.add(ctrl);
            }
        }
        return list;
    }

    public void triggerAz5Scram(ServerPlayer player) {
        // Check Chernobyl / HBM Graphite-Tip positive reactivity spike on hot Xenon-poisoned fuel channels!
        int tipSpikes = 0;
        BlockPos center = resolveAnchor();
        if (center != null && level != null) {
            for (int i = 0; i < CELLS; i++) {
                if (getColumnAtCell(center, i) instanceof RBMKFuelRodBlockEntity fuel) {
                    if (fuel.triggerGraphiteTipSpike()) tipSpikes++;
                }
            }
        }

        List<RBMKControlRodBlockEntity> rods = getAllControlRods();
        for (RBMKControlRodBlockEntity rod : rods) {
            rod.scram();
        }
        if (level != null) {
            level.playSound(null, worldPosition, ModSounds.AZ5_ALARM.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
        }
        if (tipSpikes > 0) {
            player.displayClientMessage(Component.translatable("message.fissionworks.rbmk.az5_tip_spike", tipSpikes)
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), false);
        }
        player.displayClientMessage(Component.translatable("message.fissionworks.rbmk.az5_triggered", rods.size())
                .withStyle(ChatFormatting.RED, ChatFormatting.BOLD), true);
    }

    public void adjustAllControlRods(float delta) {
        for (RBMKControlRodBlockEntity rod : getAllControlRods()) {
            rod.setTargetInsertion(rod.getTargetInsertion() + delta);
        }
    }

    public void setAllControlRods(float value) {
        for (RBMKControlRodBlockEntity rod : getAllControlRods()) {
            rod.setTargetInsertion(value);
        }
    }

    private int computeMaxTemp(BlockPos center) {
        int max = 20;
        for (int i = 0; i < CELLS; i++) {
            RBMKColumnBlockEntity col = getColumnAtCell(center, i);
            if (col != null) max = Math.max(max, Math.round(col.getTemperature()));
        }
        return max;
    }

    private int computeTotalFluxTen(BlockPos center) {
        float sum = 0;
        for (int i = 0; i < CELLS; i++) {
            if (getColumnAtCell(center, i) instanceof RBMKFuelRodBlockEntity fuel) {
                sum += fuel.getLastEmittedFlux();
            }
        }
        return Math.round(sum * 10.0f);
    }

    private int computeAvgRodPercent(BlockPos center) {
        float sum = 0;
        int count = 0;
        for (int i = 0; i < CELLS; i++) {
            if (getColumnAtCell(center, i) instanceof RBMKControlRodBlockEntity ctrl) {
                sum += ctrl.getInsertion() * 100.0f;
                count++;
            }
        }
        return count > 0 ? Math.round(sum / count) : 0;
    }

    private int computeFuelCount(BlockPos center) {
        int count = 0;
        for (int i = 0; i < CELLS; i++) {
            if (getColumnAtCell(center, i) instanceof RBMKFuelRodBlockEntity fuel && !fuel.getInventory().getStackInSlot(0).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (coreAnchor != null) {
            tag.putInt("AnchorX", coreAnchor.getX());
            tag.putInt("AnchorY", coreAnchor.getY());
            tag.putInt("AnchorZ", coreAnchor.getZ());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("AnchorX")) {
            coreAnchor = new BlockPos(tag.getInt("AnchorX"), tag.getInt("AnchorY"), tag.getInt("AnchorZ"));
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.fissionworks.rbmk_console");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
        return new RBMKConsoleMenu(containerId, playerInv, this.worldPosition, this.dataAccess);
    }
}
