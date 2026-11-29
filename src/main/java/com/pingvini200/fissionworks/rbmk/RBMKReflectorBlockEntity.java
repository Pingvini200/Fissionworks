package com.pingvini200.fissionworks.rbmk;

import com.pingvini200.fissionworks.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Tungsten-Carbide / Beryllium Neutron Reflector Column. */
public class RBMKReflectorBlockEntity extends RBMKColumnBlockEntity {
    public RBMKReflectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RBMK_REFLECTOR.get(), pos, state);
    }

    @Override
    public String getColumnTag() {
        return "REFL";
    }

    @Override
    public int getColumnTypeId() {
        return 4;
    }
}
