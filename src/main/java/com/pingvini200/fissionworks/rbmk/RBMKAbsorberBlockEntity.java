package com.pingvini200.fissionworks.rbmk;

import com.pingvini200.fissionworks.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Boron Neutron Absorber Column: terminates stray neutrons safely at core edges. */
public class RBMKAbsorberBlockEntity extends RBMKColumnBlockEntity {
    public RBMKAbsorberBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RBMK_ABSORBER.get(), pos, state);
    }

    @Override
    public String getColumnTag() {
        return "ABS";
    }

    @Override
    public int getColumnTypeId() {
        return 6;
    }
}
