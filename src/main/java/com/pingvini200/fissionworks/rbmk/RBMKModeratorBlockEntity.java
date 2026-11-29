package com.pingvini200.fissionworks.rbmk;

import com.pingvini200.fissionworks.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Graphite Moderator Column: thermalizes passing fast neutrons (boosts fission efficiency). */
public class RBMKModeratorBlockEntity extends RBMKColumnBlockEntity {
    public RBMKModeratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RBMK_MODERATOR.get(), pos, state);
    }

    @Override
    public String getColumnTag() {
        return "MOD";
    }

    @Override
    public int getColumnTypeId() {
        return 2;
    }
}
