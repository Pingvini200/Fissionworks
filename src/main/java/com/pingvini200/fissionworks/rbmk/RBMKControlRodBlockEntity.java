package com.pingvini200.fissionworks.rbmk;

import com.pingvini200.fissionworks.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * RBMK Boron-Carbide Control Rod Column:
 * Insertion in [0.0 = fully withdrawn (max power), 1.0 = fully inserted (SCRAM / 0 flux)].
 * Supports live adjustment via right-click, Redstone analog strength, or RBMK Control Console / AZ-5!
 */
public class RBMKControlRodBlockEntity extends RBMKColumnBlockEntity {
    protected float insertion = 0.5f;
    protected float targetInsertion = 0.5f;

    public RBMKControlRodBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.RBMK_CONTROL_ROD.get(), pos, state);
    }

    protected RBMKControlRodBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public String getColumnTag() {
        return "CTRL";
    }

    @Override
    public int getColumnTypeId() {
        return 3;
    }

    public float getInsertion() {
        return insertion;
    }

    public float getTargetInsertion() {
        return targetInsertion;
    }

    public void setTargetInsertion(float target) {
        this.targetInsertion = Mth.clamp(target, 0.0f, 1.0f);
        setChanged();
    }

    public void scram() {
        this.targetInsertion = 1.0f;
        this.insertion = 1.0f;
        setChanged();
    }

    @Override
    protected void tickColumn(ServerLevel level) {
        // Redstone signal overrides rod insertion (15 = full SCRAM 100%)
        int signal = level.getBestNeighborSignal(worldPosition);
        if (signal > 0) {
            targetInsertion = signal / 15.0f;
        }
        // Smooth mechanical rod drive speed (5% per tick)
        if (Math.abs(targetInsertion - insertion) > 0.005f) {
            float step = Math.signum(targetInsertion - insertion) * 0.05f;
            insertion = Mth.clamp(insertion + step, 0.0f, 1.0f);
        } else {
            insertion = targetInsertion;
        }

        // Sync physical 3D rod visual state (0 = raised, 1 = mid, 2 = inserted)
        int visLevel = insertion >= 0.75f ? 2 : (insertion <= 0.25f ? 0 : 1);
        BlockState st = getBlockState();
        if (st.hasProperty(RBMKControlRodBlock.LEVEL) && st.getValue(RBMKControlRodBlock.LEVEL) != visLevel) {
            level.setBlock(worldPosition, st.setValue(RBMKControlRodBlock.LEVEL, visLevel), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("Ins", insertion);
        tag.putFloat("TargetIns", targetInsertion);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        insertion = Mth.clamp(tag.getFloat("Ins"), 0.0f, 1.0f);
        targetInsertion = Mth.clamp(tag.getFloat("TargetIns"), 0.0f, 1.0f);
    }
}
