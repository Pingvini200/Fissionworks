package com.pingvini200.fissionworks.rbmk;

import com.pingvini200.fissionworks.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * HBM RBMK Automatic Control Rod:
 * Continuously monitors local & adjacent column temperature and smoothly drives its own boron rod
 * between 0% and 100% insertion to hold the reactor right at the chosen setpoint (450/650/850/1050°C)!
 * Still immediately responds to Console AZ-5 SCRAM!
 */
public class RBMKAutoControlRodBlockEntity extends RBMKControlRodBlockEntity {
    private static final int[] PRESETS = {450, 650, 850, 1050};
    private int targetTempC = 650;
    private boolean scramLocked = false;

    public RBMKAutoControlRodBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RBMK_CONTROL_ROD_AUTO.get(), pos, state);
    }

    @Override public String getColumnTag() { return "AUTO"; }
    @Override public int getColumnTypeId() { return 9; }

    public int getTargetTempC() {
        return targetTempC;
    }

    public int cycleTargetTemp() {
        scramLocked = false;
        for (int i = 0; i < PRESETS.length; i++) {
            if (PRESETS[i] == targetTempC) {
                targetTempC = PRESETS[(i + 1) % PRESETS.length];
                setChanged();
                return targetTempC;
            }
        }
        targetTempC = PRESETS[1];
        setChanged();
        return targetTempC;
    }

    @Override
    public void scram() {
        scramLocked = true;
        super.scram();
    }

    @Override
    public void setTargetInsertion(float target) {
        if (target < 0.99f) scramLocked = false;
        super.setTargetInsertion(target);
    }

    @Override
    protected void tickColumn(ServerLevel level) {
        if (!scramLocked) {
            float maxLocal = this.temperature;
            for (Direction dir : HORIZONTAL) {
                BlockEntity nb = level.getBlockEntity(worldPosition.relative(dir));
                if (nb instanceof RBMKColumnBlockEntity col) {
                    maxLocal = Math.max(maxLocal, col.getTemperature());
                }
            }
            // Proportional auto-governor: 0% below (target - 180C), 100% above (target + 120C)
            float desired = Mth.clamp((maxLocal - (targetTempC - 180.0f)) / 300.0f, 0.0f, 1.0f);
            this.targetInsertion = desired;
        }
        super.tickColumn(level);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("TargetC", targetTempC);
        tag.putBoolean("ScramLock", scramLocked);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("TargetC")) targetTempC = tag.getInt("TargetC");
        scramLocked = tag.getBoolean("ScramLock");
    }
}
